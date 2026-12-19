package com.fooddelivery;

import com.fooddelivery.domain.BicycleDriver;
import com.fooddelivery.domain.CarDriver;
import com.fooddelivery.domain.Driver;
import com.fooddelivery.domain.Location;
import com.fooddelivery.domain.MenuItem;
import com.fooddelivery.domain.Order;
import com.fooddelivery.domain.OrderItem;
import com.fooddelivery.domain.OrderStatus;
import com.fooddelivery.domain.Restaurant;
import com.fooddelivery.domain.Role;
import com.fooddelivery.domain.User;
import com.fooddelivery.notification.ConsoleNotificationService;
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
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;


public class Main {
    private final Scanner scanner = new Scanner(System.in);

    private final UserRepository userRepository = new UserRepository();
    private final RestaurantRepository restaurantRepository = new RestaurantRepository();
    private final OrderRepository orderRepository = new OrderRepository();

    private final AuthService authService = new AuthService(userRepository);
    private final RestaurantService restaurantService = new RestaurantService(restaurantRepository);

    private final NotificationService notificationService = new ConsoleNotificationService();
    private final OrderStatusPublisher publisher = new OrderStatusPublisher();
    private final OrderService orderService =
            new OrderService(orderRepository, restaurantRepository, new SystemTimeProvider(), publisher);
    private final DriverAssignmentService driverService = new DriverAssignmentService(notificationService);
    private final BillingService billingService =
            new BillingService(new DeliveryFeeCalculator(2.0, 1.0), new PaymentService(notificationService));

    private final List<Driver> drivers = new ArrayList<>();
    private User currentUser;

    public static void main(String[] args) {
        new Main().run();
    }

    public Main() {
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
        pizza.addMenuItem(new MenuItem("Cake", 8.0, false));
        restaurantRepository.save(pizza);

        Restaurant burger = new Restaurant("r2", "Burger House", false);
        burger.addMenuItem(new MenuItem("Burger", 12.0, true));
        restaurantRepository.save(burger);

        drivers.add(new BicycleDriver("d1", "Sam", new Location(2, 0)));
        drivers.add(new CarDriver("d2", "Omar", new Location(6, 0)));
    }

    private void run() {
        System.out.println("=== Smart Food Delivery ===");
        System.out.println("Demo users: sara / 1234 (customer), admin / admin (manager)");

        for (int attempt = 0; attempt < 3 && currentUser == null; attempt++) {
            login();
        }
        if (currentUser == null) {
            System.out.println("Too many failed attempts. Goodbye.");
            return;
        }

        boolean running = true;
        while (running) {
            printMenu();
            int choice = readInt("Choose: ");
            switch (choice) {
                case 1:
                    viewRestaurants();
                    break;
                case 2:
                    viewMenu();
                    break;
                case 3:
                    placeOrder();
                    break;
                case 4:
                    cancelOrder();
                    break;
                case 5:
                    payOrder();
                    break;
                case 6:
                    if (isManager()) {
                        updateStatus();
                    } else {
                        System.out.println("Managers only.");
                    }
                    break;
                case 7:
                    if (isManager()) {
                        assignDriver();
                    } else {
                        System.out.println("Managers only.");
                    }
                    break;
                case 0:
                    running = false;
                    break;
                default:
                    System.out.println("Invalid choice.");
            }
        }
        System.out.println("Goodbye.");
    }

    private void login() {
        String username = readText("Username: ");
        String password = readText("Password: ");
        try {
            currentUser = authService.login(username, password);
            System.out.println("Login successful. Welcome " + currentUser.getUsername()
                    + " (" + currentUser.getRole() + ")");
        } catch (AuthenticationException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private boolean isManager() {
        return currentUser.getRole() == Role.MANAGER;
    }

    private void printMenu() {
        System.out.println();
        System.out.println("1. View open restaurants");
        System.out.println("2. View restaurant menu");
        System.out.println("3. Place order");
        System.out.println("4. Cancel order");
        System.out.println("5. Pay for order");
        if (isManager()) {
            System.out.println("6. Update order status");
            System.out.println("7. Assign driver");
        }
        System.out.println("0. Exit");
    }

    private void viewRestaurants() {
        List<Restaurant> open = restaurantService.getOpenRestaurants();
        if (open.isEmpty()) {
            System.out.println("No open restaurants.");
        }
        for (Restaurant restaurant : open) {
            System.out.println(restaurant.getId() + " - " + restaurant.getName());
        }
    }

    private void viewMenu() {
        String restaurantId = readText("Restaurant id: ");
        try {
            printItems(restaurantService.getAvailableMenu(restaurantId));
        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private void printItems(List<MenuItem> menu) {
        if (menu.isEmpty()) {
            System.out.println("No available items.");
        }
        for (int i = 0; i < menu.size(); i++) {
            MenuItem item = menu.get(i);
            System.out.println((i + 1) + ". " + item.getName()
                    + " - " + String.format("%.2f", item.getPrice()));
        }
    }

    private void placeOrder() {
        String restaurantId = readText("Restaurant id: ");
        List<MenuItem> menu;
        try {
            menu = restaurantService.getAvailableMenu(restaurantId);
        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
            return;
        }
        printItems(menu);

        List<OrderItem> items = new ArrayList<>();
        while (true) {
            int number = readInt("Item number (0 to finish): ");
            if (number == 0) {
                break;
            }
            if (number < 0 || number > menu.size()) {
                System.out.println("Invalid item number.");
                continue;
            }
            int quantity = readInt("Quantity: ");
            items.add(new OrderItem(menu.get(number - 1), quantity));
        }

        String address = readText("Delivery address: ");
        double x = readDouble("Location x: ");
        double y = readDouble("Location y: ");

        try {
            Order order = orderService.placeOrder(currentUser, restaurantId, items,
                    address, new Location(x, y));
            System.out.println("Order placed: " + order.getId()
                    + " | status " + order.getStatus()
                    + " | total " + String.format("%.2f", order.getTotal()));
        } catch (InvalidOrderException e) {
            System.out.println("Order rejected: " + e.getMessage());
        }
    }

    private void cancelOrder() {
        String orderId = readText("Order id: ");
        try {
            Order order = orderService.cancelOrder(orderId);
            System.out.println("Order " + order.getId() + " is now " + order.getStatus());
        } catch (InvalidOrderException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private void payOrder() {
        Order order = findOrder();
        if (order == null) {
            return;
        }
        PricingStrategy strategy = choosePricing();
        double bill = billingService.calculateBill(order, strategy);
        System.out.println("Items total: " + String.format("%.2f", order.getTotal()));
        System.out.println("Delivery fee: " + String.format("%.2f", order.getDeliveryFee()));
        System.out.println("Final bill: " + String.format("%.2f", bill));

        double amount = readDouble("Cash amount: ");
        try {
            boolean paid = billingService.checkout(order, strategy, amount);
            System.out.println(paid ? "Payment accepted." : "Payment rejected.");
        } catch (InvalidOrderException e) {
            System.out.println("Error: " + e.getMessage());
        }
        System.out.println("Payment status: " + order.getPaymentStatus());
    }

    private void updateStatus() {
        Order order = findOrder();
        if (order == null) {
            return;
        }
        System.out.println("Current status: " + order.getStatus());
        String text = readText("New status (for example CONFIRMED, PREPARING, READY): ");
        OrderStatus newStatus;
        try {
            newStatus = OrderStatus.valueOf(text.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            System.out.println("Unknown status.");
            return;
        }
        try {
            orderService.updateStatus(order.getId(), newStatus);
            System.out.println("Order " + order.getId() + " is now " + order.getStatus());
        } catch (InvalidOrderException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private void assignDriver() {
        Order order = findOrder();
        if (order == null) {
            return;
        }
        System.out.println("1. Nearest driver");
        System.out.println("2. Fastest driver");
        int choice = readInt("Choose strategy: ");
        DriverSelectionStrategy strategy =
                choice == 2 ? new FastestDriverStrategy() : new NearestDriverStrategy();
        try {
            Driver driver = driverService.assignDriver(order, drivers,
                    order.getRestaurant().getLocation(), strategy);
            System.out.println("Assigned driver: " + driver.getName());
        } catch (IllegalStateException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private PricingStrategy choosePricing() {
        System.out.println("1. Normal  2. Peak hour  3. Express  4. Promotion (10% off)");
        int choice = readInt("Choose pricing: ");
        switch (choice) {
            case 2:
                return new PeakHourPricing();
            case 3:
                return new ExpressPricing();
            case 4:
                return new PromotionalPricing(10);
            default:
                return new NormalPricing();
        }
    }

    private Order findOrder() {
        String orderId = readText("Order id: ");
        Order order = orderRepository.findById(orderId).orElse(null);
        if (order == null) {
            System.out.println("Order not found.");
        }
        return order;
    }

    private String readText(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    private int readInt(String prompt) {
        while (true) {
            try {
                return Integer.parseInt(readText(prompt));
            } catch (NumberFormatException e) {
                System.out.println("Please enter a whole number.");
            }
        }
    }

    private double readDouble(String prompt) {
        while (true) {
            try {
                return Double.parseDouble(readText(prompt));
            } catch (NumberFormatException e) {
                System.out.println("Please enter a number.");
            }
        }
    }
}