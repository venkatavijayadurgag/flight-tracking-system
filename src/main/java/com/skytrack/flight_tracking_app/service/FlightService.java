package com.skytrack.flight_tracking_app.service;

import com.skytrack.flight_tracking_app.entity.Flight;
import com.skytrack.flight_tracking_app.repository.FlightRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class FlightService {

    private final FlightRepository repo;

    public FlightService(FlightRepository repo) {
        this.repo = repo;
    }

    public Flight getFlight(String flightNo) {
        return repo.findByFlightNoIgnoreCase(flightNo).orElse(null);
    }

    public List<Flight> getAllFlights() {
        return repo.findAll();
    }

    public List<Flight> search(String term) {
        if (term == null || term.isBlank()) return List.of();
        return repo.findByFlightNoContainingIgnoreCaseOrAirlineContainingIgnoreCaseOrOriginCityContainingIgnoreCaseOrDestCityContainingIgnoreCaseOrOriginCodeContainingIgnoreCaseOrDestCodeContainingIgnoreCase(
                term, term, term, term, term, term);
    }
}
