package com.skytrack.flight_tracking_app.controller;

import com.skytrack.flight_tracking_app.service.OpenSkyService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/opensky")
@CrossOrigin(origins = "*")
public class OpenSkyController {

    @Autowired
    private OpenSkyService openSkyService;

    @GetMapping("/live")
    public List<Map<String, Object>> getLiveFlights() {
        return openSkyService.getLiveFlights();
    }
}