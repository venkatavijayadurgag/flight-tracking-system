package com.skytrack.flight_tracking_app.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    @GetMapping("/")
    public String home() {

        // Loads:
        // src/main/resources/static/index.html

        return "forward:/index.html";
    }
}