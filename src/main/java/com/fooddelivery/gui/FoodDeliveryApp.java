package com.fooddelivery.gui;

import com.fooddelivery.domain.BicycleDriver;
import com.fooddelivery.domain.CarDriver;
import com.fooddelivery.domain.Driver;
import com.fooddelivery.domain.ElectricVehicleDriver;
import com.fooddelivery.domain.Location;
import com.fooddelivery.domain.MenuItem;
import com.fooddelivery.domain.MotorcycleDriver;
import com.fooddelivery.domain.Order;
import com.fooddelivery.domain.OrderItem;
import com.fooddelivery.domain.OrderStatus;
import com.fooddelivery.domain.OrderType;
import com.fooddelivery.domain.Restaurant;
import com.fooddelivery.domain.Role;
import com.fooddelivery.domain.User;
import com.fooddelivery.notification.CustomerNotificationObserver;
import com.fooddelivery.notification.DriverNotificationObserver;
import com.fooddelivery.notification.NotificationService;
import com.fooddelivery.notification.OrderStatusPublisher;
import com.fooddelivery.notification.RestaurantNotificationObserver;
import com.fooddelivery.repository.OrderRepository;
import com.fooddelivery.repository.RestaurantRepository;
import com.fooddelivery.repository.UserRepository;
import com.fooddelivery.service.AuthService;
import com.fooddelivery.service.AuthenticationException;
import com.fooddelivery.service.BillingService;
import com.fooddelivery.service.DeliveryFeeCalculator;
import com.fooddelivery.service.DriverAssignmentService;
import com.fooddelivery.service.DriverSelectionStrategy;
import com.fooddelivery.service.FastestDriverStrategy;
import com.fooddelivery.service.InvalidOrderException;
import com.fooddelivery.service.NearestDriverStrategy;
import com.fooddelivery.service.OrderService;
import com.fooddelivery.service.PaymentService;
import com.fooddelivery.service.RestaurantService;
import com.fooddelivery.service.SystemTimeProvider;
import com.fooddelivery.strategy.ExpressPricing;
import com.fooddelivery.strategy.NormalPricing;
import com.fooddelivery.strategy.PeakHourPricing;
import com.fooddelivery.strategy.PricingStrategy;
import com.fooddelivery.strategy.PromotionalPricing;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JSplitPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.table.DefaultTableModel;

public class FoodDeliveryApp {
    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final UserRepository userRepository = new UserRepository();
    private final RestaurantRepository restaurantRepository = new RestaurantRepository();
    private final OrderRepository orderRepository = new OrderRepository();

    private final JTextArea notificationArea = new JTextArea();
    private final NotificationService notificationService = this::showNotification;
    private final OrderStatusPublisher publisher = new OrderStatusPublisher();

    private final AuthService authService = new AuthService(userRepository);
    private final RestaurantService restaurantService = new RestaurantService(restaurantRepository);
    private final OrderService orderService =
            new OrderService(orderRepository, restaurantRepository, new SystemTimeProvider(), publisher);
    private final DriverAssignmentService driverService = new DriverAssignmentService(notificationService);
    private final BillingService billingService =
            new BillingService(new DeliveryFeeCalculator(2.0, 1.0), new PaymentService(notificationService));

    private final List<Driver> drivers = new ArrayList<>();
    private final List<OrderItem> cart = new ArrayList<>();
    private Restaurant cartRestaurant;
    private User currentUser;

    private JFrame frame;
    private final DefaultListModel<Restaurant> restaurantModel = new DefaultListModel<>();
    private final JList<Restaurant> restaurantList = new JList<>(restaurantModel);
    private final DefaultTableModel menuModel = readOnlyModel("Item", "Price");
    private final JTable menuTable = new JTable(menuModel);
    private final DefaultTableModel cartModel = readOnlyModel("Item", "Qty", "Subtotal");
    private final JLabel cartTotalLabel = new JLabel("Total: 0.00");
    private final DefaultTableModel ordersModel = readOnlyModel(
            "Id", "Restaurant", "Type", "Status", "Items total", "Delivery fee", "Final price", "Payment", "Driver");
    private final JTable ordersTable = new JTable(ordersModel);
    private final DefaultTableModel driversModel = readOnlyModel("Id", "Name", "Vehicle", "Status", "Location");
    private List<MenuItem> currentMenu = new ArrayList<>();

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new FoodDeliveryApp().start());
    }

    public FoodDeliveryApp() {
        publisher.addObserver(new CustomerNotificationObserver(notificationService));
        publisher.addObserver(new RestaurantNotificationObserver(notificationService));
        publisher.addObserver(new DriverNotificationObserver(notificationService));
        loadData();
    }

    private void loadData() {
        userRepository.save(new User("sara", "1234", Role.CUSTOMER));
        userRepository.save(new User("admin", "admin", Role.MANAGER));

        Restaurant pizza = new Restaurant("r1", "Pizza Place", true);
        pizza.setLocation(new Location(0, 0));
        pizza.setDeliveryRadius(10);
        pizza.setMinimumOrderValue(10);
        pizza.addMenuItem(new MenuItem("Pizza", 20.0, true));
        pizza.addMenuItem(new MenuItem("Pasta", 15.0, true));
        pizza.addMenuItem(new MenuItem("Salad", 9.5, true));
        pizza.addMenuItem(new MenuItem("Cake", 8.0, false));
        restaurantRepository.save(pizza);

        Restaurant shawarma = new Restaurant("r2", "Shawarma House", true);
        shawarma.setLocation(new Location(4, 3));
        shawarma.setDeliveryRadius(8);
        shawarma.setMinimumOrderValue(5);
        shawarma.addMenuItem(new MenuItem("Chicken Shawarma", 12.0, true));
        shawarma.addMenuItem(new MenuItem("Falafel Wrap", 6.0, true));
        shawarma.addMenuItem(new MenuItem("Fries", 4.0, true));
        restaurantRepository.save(shawarma);

        Restaurant burger = new Restaurant("r3", "Burger House", false);
        burger.addMenuItem(new MenuItem("Burger", 12.0, true));
        restaurantRepository.save(burger);

        drivers.add(new BicycleDriver("d1", "Sam", new Location(2, 0)));
        drivers.add(new MotorcycleDriver("d2", "Lina", new Location(1, 4)));
        drivers.add(new CarDriver("d3", "Omar", new Location(6, 0)));
        drivers.add(new ElectricVehicleDriver("d4", "Noor", new Location(3, 3), 60));
    }

    private void start() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            System.out.println("Using default look and feel");
        }
        showLoginDialog();
    }

    private void showLoginDialog() {
        JTextField usernameField = new JTextField(15);
        JPasswordField passwordField = new JPasswordField(15);
        JPanel panel = new JPanel(new GridLayout(0, 1, 4, 4));
        panel.add(new JLabel("Demo users: sara / 1234 (customer), admin / admin (manager)"));
        panel.add(new JLabel("Username:"));
        panel.add(usernameField);
        panel.add(new JLabel("Password:"));
        panel.add(passwordField);

        for (int attempt = 1; attempt <= 3; attempt++) {
            int result = JOptionPane.showConfirmDialog(null, panel, "Smart Food Delivery - Login",
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (result != JOptionPane.OK_OPTION) {
                return;
            }
            try {
                currentUser = authService.login(usernameField.getText().trim(),
                        new String(passwordField.getPassword()));
                showMainWindow();
                return;
            } catch (AuthenticationException e) {
                JOptionPane.showMessageDialog(null, e.getMessage(), "Login failed", JOptionPane.ERROR_MESSAGE);
                passwordField.setText("");
            }
        }
        JOptionPane.showMessageDialog(null, "Too many failed attempts.", "Login", JOptionPane.ERROR_MESSAGE);
    }

    private void showMainWindow() {
        frame = new JFrame("Smart Food Delivery - " + currentUser.getUsername() + " (" + currentUser.getRole() + ")");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Order food", createOrderPanel());
        tabs.addTab(isManager() ? "All orders" : "My orders", createOrdersPanel());
        if (isManager()) {
            tabs.addTab("Drivers", createDriversPanel());
        }

        notificationArea.setEditable(false);
        notificationArea.setRows(6);
        notificationArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        JScrollPane notificationScroll = new JScrollPane(notificationArea);
        notificationScroll.setBorder(BorderFactory.createTitledBorder("Notifications"));

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, tabs, notificationScroll);
        split.setResizeWeight(0.8);
        frame.add(split);

        refreshRestaurants();
        refreshOrders();
        refreshDrivers();

        frame.setSize(1000, 680);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    private JPanel createOrderPanel() {
        restaurantList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        restaurantList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                showMenu(restaurantList.getSelectedValue());
            }
        });
        restaurantList.setCellRenderer((list, value, index, selected, focus) -> {
            JLabel label = new JLabel(value.getName() + "  (min order " + String.format("%.2f", value.getMinimumOrderValue()) + ")");
            label.setOpaque(true);
            label.setBorder(BorderFactory.createEmptyBorder(4, 6, 4, 6));
            label.setBackground(selected ? list.getSelectionBackground() : list.getBackground());
            label.setForeground(selected ? list.getSelectionForeground() : list.getForeground());
            return label;
        });
        JScrollPane restaurantScroll = new JScrollPane(restaurantList);
        restaurantScroll.setBorder(BorderFactory.createTitledBorder("Open restaurants"));

        menuTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane menuScroll = new JScrollPane(menuTable);
        menuScroll.setBorder(BorderFactory.createTitledBorder("Available menu"));

        JSpinner quantitySpinner = new JSpinner(new SpinnerNumberModel(1, 1, 50, 1));
        JButton addButton = new JButton("Add to cart");
        addButton.addActionListener(e -> addToCart((Integer) quantitySpinner.getValue()));
        JPanel addPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        addPanel.add(new JLabel("Quantity:"));
        addPanel.add(quantitySpinner);
        addPanel.add(addButton);

        JPanel menuPanel = new JPanel(new BorderLayout());
        menuPanel.add(menuScroll, BorderLayout.CENTER);
        menuPanel.add(addPanel, BorderLayout.SOUTH);

        JPanel left = new JPanel(new GridLayout(2, 1, 0, 6));
        left.add(restaurantScroll);
        left.add(menuPanel);

        return withRight(left, createCartPanel());
    }

    private JPanel createCartPanel() {
        JScrollPane cartScroll = new JScrollPane(new JTable(cartModel));
        cartScroll.setBorder(BorderFactory.createTitledBorder("Cart"));

        JButton clearButton = new JButton("Clear cart");
        clearButton.addActionListener(e -> {
            cart.clear();
            cartRestaurant = null;
            refreshCart();
        });

        JTextField addressField = new JTextField("Street 1, Nablus", 16);
        JTextField xField = new JTextField("3", 4);
        JTextField yField = new JTextField("4", 4);
        JComboBox<OrderType> typeBox = new JComboBox<>(OrderType.values());
        JTextField timeField = new JTextField(LocalDateTime.now().plusHours(2).withMinute(0).format(TIME_FORMAT), 14);
        timeField.setEnabled(false);
        typeBox.addActionListener(e -> timeField.setEnabled(typeBox.getSelectedItem() == OrderType.SCHEDULED));

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createTitledBorder("Delivery details"));
        addRow(form, 0, "Address:", addressField);
        JPanel locationPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        locationPanel.add(new JLabel("x"));
        locationPanel.add(xField);
        locationPanel.add(new JLabel("y"));
        locationPanel.add(yField);
        addRow(form, 1, "Location:", locationPanel);
        addRow(form, 2, "Order type:", typeBox);
        addRow(form, 3, "Scheduled for:", timeField);

        JButton placeButton = new JButton("Place order");
        placeButton.setFont(placeButton.getFont().deriveFont(Font.BOLD));
        placeButton.addActionListener(e -> placeOrder(addressField.getText(), xField.getText(), yField.getText(),
                (OrderType) typeBox.getSelectedItem(), timeField.getText()));

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttons.add(cartTotalLabel);
        buttons.add(clearButton);
        buttons.add(placeButton);

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.add(form, BorderLayout.CENTER);
        bottom.add(buttons, BorderLayout.SOUTH);

        JPanel panel = new JPanel(new BorderLayout(0, 6));
        panel.add(cartScroll, BorderLayout.CENTER);
        panel.add(bottom, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel createOrdersPanel() {
        ordersTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scroll = new JScrollPane(ordersTable);

        JButton cancelButton = new JButton("Cancel order");
        cancelButton.addActionListener(e -> cancelOrder());

        JComboBox<String> pricingBox = new JComboBox<>(
                new String[] {"Normal", "Peak hour", "Express", "Promotion (10% off)"});
        JButton billButton = new JButton("Show bill");
        billButton.addActionListener(e -> showBill(pricingBox.getSelectedIndex()));
        JButton payButton = new JButton("Pay cash");
        payButton.addActionListener(e -> payOrder(pricingBox.getSelectedIndex()));

        JPanel customerActions = new JPanel(new FlowLayout(FlowLayout.LEFT));
        customerActions.add(cancelButton);
        customerActions.add(new JLabel("   Pricing:"));
        customerActions.add(pricingBox);
        customerActions.add(billButton);
        customerActions.add(payButton);

        JPanel actions = new JPanel(new GridLayout(0, 1));
        actions.add(customerActions);

        if (isManager()) {
            JComboBox<OrderStatus> statusBox = new JComboBox<>(OrderStatus.values());
            JButton statusButton = new JButton("Update status");
            statusButton.addActionListener(e -> updateStatus((OrderStatus) statusBox.getSelectedItem()));

            JComboBox<String> strategyBox = new JComboBox<>(new String[] {"Nearest driver", "Fastest driver"});
            JButton assignButton = new JButton("Assign driver");
            assignButton.addActionListener(e -> assignDriver(strategyBox.getSelectedIndex()));

            JPanel managerActions = new JPanel(new FlowLayout(FlowLayout.LEFT));
            managerActions.add(new JLabel("Manager:"));
            managerActions.add(statusBox);
            managerActions.add(statusButton);
            managerActions.add(new JLabel("   "));
            managerActions.add(strategyBox);
            managerActions.add(assignButton);
            actions.add(managerActions);
        }

        JPanel panel = new JPanel(new BorderLayout());
        panel.add(scroll, BorderLayout.CENTER);
        panel.add(actions, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel createDriversPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.add(new JScrollPane(new JTable(driversModel)), BorderLayout.CENTER);
        return panel;
    }

    private void showMenu(Restaurant restaurant) {
        menuModel.setRowCount(0);
        currentMenu = new ArrayList<>();
        if (restaurant == null) {
            return;
        }
        if (cartRestaurant != null && cartRestaurant != restaurant) {
            cart.clear();
            cartRestaurant = null;
            refreshCart();
        }
        currentMenu = restaurantService.getAvailableMenu(restaurant.getId());
        for (MenuItem item : currentMenu) {
            menuModel.addRow(new Object[] {item.getName(), String.format("%.2f", item.getPrice())});
        }
    }

    private void addToCart(int quantity) {
        int row = menuTable.getSelectedRow();
        if (row < 0) {
            showError("Select an item from the menu first.");
            return;
        }
        cart.add(new OrderItem(currentMenu.get(row), quantity));
        cartRestaurant = restaurantList.getSelectedValue();
        refreshCart();
    }

    private void placeOrder(String address, String xText, String yText, OrderType type, String timeText) {
        Restaurant restaurant = restaurantList.getSelectedValue();
        if (restaurant == null) {
            showError("Select a restaurant first.");
            return;
        }
        try {
            Location location = new Location(Double.parseDouble(xText.trim()), Double.parseDouble(yText.trim()));
            LocalDateTime scheduledTime = null;
            if (type == OrderType.SCHEDULED) {
                scheduledTime = LocalDateTime.parse(timeText.trim(), TIME_FORMAT);
            }
            Order order = orderService.placeOrder(currentUser, restaurant.getId(), new ArrayList<>(cart),
                    address, location, type, scheduledTime);
            cart.clear();
            cartRestaurant = null;
            refreshCart();
            refreshOrders();
            JOptionPane.showMessageDialog(frame, "Order " + order.getId() + " placed. Status: " + order.getStatus()
                    + "\nItems total: " + String.format("%.2f", order.getTotal()));
        } catch (NumberFormatException e) {
            showError("Location x and y must be numbers.");
        } catch (DateTimeParseException e) {
            showError("Scheduled time must look like 2026-12-20 18:00");
        } catch (InvalidOrderException e) {
            showError("Order rejected: " + e.getMessage());
        }
    }

    private void cancelOrder() {
        Order order = selectedOrder();
        if (order == null) {
            return;
        }
        try {
            orderService.cancelOrder(order.getId());
            refreshOrders();
        } catch (InvalidOrderException e) {
            showError(e.getMessage());
        }
    }

    private void showBill(int pricingIndex) {
        Order order = selectedOrder();
        if (order == null) {
            return;
        }
        billingService.calculateBill(order, pricingFor(pricingIndex));
        refreshOrders();
        JOptionPane.showMessageDialog(frame, "Items total: " + String.format("%.2f", order.getTotal())
                + "\nDelivery fee: " + String.format("%.2f", order.getDeliveryFee())
                + "\nFinal bill: " + String.format("%.2f", order.getFinalPrice()), "Bill for " + order.getId(),
                JOptionPane.INFORMATION_MESSAGE);
    }

    private void payOrder(int pricingIndex) {
        Order order = selectedOrder();
        if (order == null) {
            return;
        }
        PricingStrategy strategy = pricingFor(pricingIndex);
        double bill = billingService.calculateBill(order, strategy);
        String input = JOptionPane.showInputDialog(frame,
                "Final bill is " + String.format("%.2f", bill) + ". Cash amount:", String.format("%.2f", bill));
        if (input == null) {
            refreshOrders();
            return;
        }
        try {
            boolean paid = billingService.checkout(order, strategy, Double.parseDouble(input.trim()));
            if (!paid) {
                showError("Payment rejected. Status: " + order.getPaymentStatus());
            }
        } catch (NumberFormatException e) {
            showError("Amount must be a number.");
        } catch (InvalidOrderException e) {
            showError(e.getMessage());
        }
        refreshOrders();
    }

    private void updateStatus(OrderStatus newStatus) {
        Order order = selectedOrder();
        if (order == null) {
            return;
        }
        try {
            orderService.updateStatus(order.getId(), newStatus);
            refreshOrders();
        } catch (InvalidOrderException e) {
            showError(e.getMessage());
        }
    }

    private void assignDriver(int strategyIndex) {
        Order order = selectedOrder();
        if (order == null) {
            return;
        }
        if (order.getDriver() != null) {
            showError("This order already has a driver.");
            return;
        }
        DriverSelectionStrategy strategy =
                strategyIndex == 1 ? new FastestDriverStrategy() : new NearestDriverStrategy();
        try {
            driverService.assignDriver(order, drivers, order.getRestaurant().getLocation(), strategy);
            refreshOrders();
            refreshDrivers();
        } catch (IllegalStateException e) {
            showError(e.getMessage());
        }
    }

    private Order selectedOrder() {
        int row = ordersTable.getSelectedRow();
        if (row < 0) {
            showError("Select an order first.");
            return null;
        }
        String id = (String) ordersModel.getValueAt(row, 0);
        return orderRepository.findById(id).orElse(null);
    }

    private PricingStrategy pricingFor(int index) {
        switch (index) {
            case 1:
                return new PeakHourPricing();
            case 2:
                return new ExpressPricing();
            case 3:
                return new PromotionalPricing(10);
            default:
                return new NormalPricing();
        }
    }

    private void refreshRestaurants() {
        restaurantModel.clear();
        for (Restaurant restaurant : restaurantService.getOpenRestaurants()) {
            restaurantModel.addElement(restaurant);
        }
    }

    private void refreshCart() {
        cartModel.setRowCount(0);
        double total = 0;
        for (OrderItem item : cart) {
            cartModel.addRow(new Object[] {item.getMenuItem().getName(), item.getQuantity(),
                    String.format("%.2f", item.getSubtotal())});
            total += item.getSubtotal();
        }
        cartTotalLabel.setText("Total: " + String.format("%.2f", total));
    }

    private void refreshOrders() {
        int selected = ordersTable.getSelectedRow();
        ordersModel.setRowCount(0);
        for (Order order : orderRepository.findAll()) {
            if (!isManager() && order.getCustomer() != currentUser) {
                continue;
            }
            ordersModel.addRow(new Object[] {
                order.getId(),
                order.getRestaurant().getName(),
                order.getType(),
                order.getStatus(),
                String.format("%.2f", order.getTotal()),
                String.format("%.2f", order.getDeliveryFee()),
                String.format("%.2f", order.getFinalPrice()),
                order.getPaymentStatus(),
                order.getDriver() == null ? "-" : order.getDriver().getName()
            });
        }
        if (selected >= 0 && selected < ordersModel.getRowCount()) {
            ordersTable.setRowSelectionInterval(selected, selected);
        }
    }

    private void refreshDrivers() {
        driversModel.setRowCount(0);
        for (Driver driver : drivers) {
            driversModel.addRow(new Object[] {
                driver.getId(),
                driver.getName(),
                driver.getClass().getSimpleName().replace("Driver", ""),
                driver.getStatus(),
                "(" + driver.getLocation().getX() + ", " + driver.getLocation().getY() + ")"
            });
        }
    }

    private void showNotification(String message) {
        String time = LocalTime.now().withNano(0).toString();
        notificationArea.append("[" + time + "] " + message + "\n");
        notificationArea.setCaretPosition(notificationArea.getDocument().getLength());
    }

    private boolean isManager() {
        return currentUser.getRole() == Role.MANAGER;
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(frame, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    private JPanel withRight(JPanel left, JPanel right) {
        JPanel panel = new JPanel(new GridLayout(1, 2, 8, 0));
        panel.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        panel.add(left);
        panel.add(right);
        return panel;
    }

    private void addRow(JPanel form, int row, String label, java.awt.Component field) {
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(3, 4, 3, 4);
        c.gridy = row;
        c.gridx = 0;
        c.anchor = GridBagConstraints.WEST;
        form.add(new JLabel(label), c);
        c.gridx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.weightx = 1;
        form.add(field, c);
    }

    private static DefaultTableModel readOnlyModel(String... columns) {
        return new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }
}
