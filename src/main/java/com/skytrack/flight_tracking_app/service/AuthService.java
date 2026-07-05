package com.skytrack.flight_tracking_app.service;

import org.springframework.stereotype.Service;

@Service
public class AuthService {

    public String login(String username, String password) {

        // temporary hardcoded check
        if ("admin".equals(username) && "admin123".equals(password)) {
            return "LOGIN SUCCESS";
        }

        return "INVALID CREDENTIALS";
    }
}