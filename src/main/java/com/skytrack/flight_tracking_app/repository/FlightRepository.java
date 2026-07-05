package com.skytrack.flight_tracking_app.repository;

import com.skytrack.flight_tracking_app.entity.Flight;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FlightRepository extends JpaRepository<Flight, String> {

    Optional<Flight> findByFlightNoIgnoreCase(String flightNo);

    List<Flight> findByFlightNoContainingIgnoreCaseOrAirlineContainingIgnoreCaseOrOriginCityContainingIgnoreCaseOrDestCityContainingIgnoreCaseOrOriginCodeContainingIgnoreCaseOrDestCodeContainingIgnoreCase(
            String flightNo, String airline, String originCity, String destCity, String originCode, String destCode);
}
