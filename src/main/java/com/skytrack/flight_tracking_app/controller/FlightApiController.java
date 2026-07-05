package com.skytrack.flight_tracking_app.controller;

import com.skytrack.flight_tracking_app.entity.Flight;
import com.skytrack.flight_tracking_app.repository.FlightRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/flights")
@CrossOrigin(origins = "*")
public class FlightApiController {

    private final FlightRepository repo;

    public FlightApiController(FlightRepository repo) {
        this.repo = repo;
    }

    // GET ALL FLIGHTS
    @GetMapping
    public List<Flight> getAllFlights() {
        return repo.findAll();
    }

    // SEARCH — partial match on flight number, airline, city, or airport code
    // e.g. /api/flights/search?q=AI101   or   ?q=indigo   or   ?q=delhi
    @GetMapping("/search")
    public List<Flight> search(@RequestParam String q) {
        String term = q == null ? "" : q.trim();
        if (term.isEmpty()) return List.of();
        return repo.findByFlightNoContainingIgnoreCaseOrAirlineContainingIgnoreCaseOrOriginCityContainingIgnoreCaseOrDestCityContainingIgnoreCaseOrOriginCodeContainingIgnoreCaseOrDestCodeContainingIgnoreCase(
                term, term, term, term, term, term);
    }

    // GET BY EXACT FLIGHT NO (case-insensitive)
    @GetMapping("/{flightNo}")
    public ResponseEntity<Flight> getFlight(@PathVariable String flightNo) {
        return repo.findByFlightNoIgnoreCase(flightNo)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}
