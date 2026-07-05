package com.skytrack.flight_tracking_app.controller;

import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/radar")
@CrossOrigin(origins = "*")
public class RadarController {

    @GetMapping("/flights")
    public List<Map<String, Object>> getFlights() {

        Map<String, Object> f1 = new HashMap<>();
        f1.put("flightNo", "AI101");
        f1.put("airline", "Air India");
        f1.put("source", "Delhi");
        f1.put("destination", "Mumbai");
        f1.put("status", "ON_TIME");
        f1.put("lat", 28.61);
        f1.put("lng", 77.20);

        Map<String, Object> f2 = new HashMap<>();
        f2.put("flightNo", "6E202");
        f2.put("airline", "IndiGo");
        f2.put("source", "Hyderabad");
        f2.put("destination", "Bangalore");
        f2.put("status", "ON_TIME");
        f2.put("lat", 17.38);
        f2.put("lng", 78.48);

        return List.of(f1, f2);
    }
}