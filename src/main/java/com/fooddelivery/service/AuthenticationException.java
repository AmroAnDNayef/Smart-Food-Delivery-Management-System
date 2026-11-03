package com.fooddelivery.service;

/** Thrown when login credentials are invalid. */
public class AuthenticationException extends RuntimeException {
    public AuthenticationException(String message) {
        super(message);
    }
}