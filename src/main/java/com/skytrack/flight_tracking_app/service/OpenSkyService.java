package com.skytrack.flight_tracking_app.service;

import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class OpenSkyService {

    private final RestTemplate restTemplate = new RestTemplate();

    @SuppressWarnings("unchecked")
    public List<Map<String, Object>> getLiveFlights() {

        String url = "https://opensky-network.org/api/states/all";

        ResponseEntity<Map> responseEntity =
                restTemplate.getForEntity(url, Map.class);

        Map<String, Object> response = responseEntity.getBody();

        List<Map<String, Object>> flights = new ArrayList<>();

        if (response == null) {
            return flights;
        }

        Object statesObject = response.get("states");

        if (!(statesObject instanceof List<?> states)) {
            return flights;
        }

        for (Object obj : states) {

            if (!(obj instanceof List<?> s)) {
                continue;
            }

            if (s.size() < 11) {
                continue;
            }

            Object lat = s.get(6);
            Object lon = s.get(5);

            if (lat == null || lon == null) {
                continue;
            }

            Map<String, Object> flight = new HashMap<>();

            flight.put("icao24", s.get(0));
            flight.put("callsign", s.get(1));
            flight.put("country", s.get(2));
            flight.put("longitude", lon);
            flight.put("latitude", lat);
            flight.put("altitude", s.get(7));
            flight.put("onGround", s.get(8));
            flight.put("velocity", s.get(9));
            flight.put("heading", s.get(10));
            flight.put("verticalRate", s.size() > 11 ? s.get(11) : null);

            flights.add(flight);
        }

        return flights;
    }
}