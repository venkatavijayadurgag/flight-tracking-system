package com.skytrack.flight_tracking_app.config;

import com.skytrack.flight_tracking_app.entity.Flight;
import com.skytrack.flight_tracking_app.repository.FlightRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.ArrayList;
import java.util.List;

@Configuration
public class DataLoader {

    @Bean
    CommandLineRunner loadData(FlightRepository repo) {
        return args -> {
            if (repo.count() > 0) return;

            List<Flight> flights = new ArrayList<>();
            flights.add(flight("AI101", "Air India", "AI", "Airbus A321neo", "VT-EXU",
                    "DEL", "Delhi", "Indira Gandhi Intl", 28.5562, 77.1000,
                    "BOM", "Mumbai", "Chhatrapati Shivaji Maharaj Intl", 19.0887, 72.8679,
                    "EN_ROUTE", "10:15 IST", "10:15 IST", "10:22 IST", "12:05 IST", "12:00 IST", null,
                    "3", "22", "2", "41", "3C", 62, 707, 105));

            flights.add(flight("6E202", "IndiGo", "6E", "Airbus A320neo", "VT-IDQ",
                    "HYD", "Hyderabad", "Rajiv Gandhi Intl", 17.2403, 78.4294,
                    "BLR", "Bangalore", "Kempegowda Intl", 13.1989, 77.7068,
                    "DELAYED", "08:30 IST", "09:20 IST", null, "09:35 IST", "10:25 IST", null,
                    "1", "14", "1", "5", "-", 0, 310, 55));

            flights.add(flight("EK501", "Emirates", "EK", "Boeing 777-300ER", "A6-ENQ",
                    "DXB", "Dubai", "Dubai Intl", 25.2532, 55.3657,
                    "MAA", "Chennai", "Chennai Intl", 12.9941, 80.1709,
                    "EN_ROUTE", "03:40 GST", "03:40 GST", "03:47 GST", "08:30 IST", "08:22 IST", null,
                    "3", "18", "1", "3", "4", 40, 2070, 230));

            flights.add(flight("UA890", "United Airlines", "UA", "Boeing 787-9", "N38950",
                    "SFO", "San Francisco", "San Francisco Intl", 37.6213, -122.3790,
                    "NRT", "Tokyo", "Narita Intl", 35.7720, 140.3929,
                    "EN_ROUTE", "11:05 PST", "11:05 PST", "11:18 PST", "14:55+1 JST", "14:40+1 JST", null,
                    "3", "G102", "1", "22", "-", 75, 5150, 630));

            flights.add(flight("DL106", "Delta Air Lines", "DL", "Airbus A330-900neo", "N401DX",
                    "JFK", "New York", "John F. Kennedy Intl", 40.6413, -73.7781,
                    "LHR", "London", "Heathrow", 51.4700, -0.4543,
                    "LANDED", "21:15 EST", "21:15 EST", "21:24 EST", "09:05+1 GMT", "08:57+1 GMT", "08:59+1 GMT",
                    "4", "42", "3", "B45", "12", 100, 3450, 415));

            flights.add(flight("BA117", "British Airways", "BA", "Boeing 777-200ER", "G-YMMK",
                    "LHR", "London", "Heathrow", 51.4700, -0.4543,
                    "JFK", "New York", "John F. Kennedy Intl", 40.6413, -73.7781,
                    "DEPARTED", "12:30 GMT", "12:30 GMT", "12:41 GMT", "15:20 EST", "15:10 EST", null,
                    "5", "23", "7", "8", "-", 10, 3450, 480));

            flights.add(flight("LH760", "Lufthansa", "LH", "Airbus A350-900", "D-AIXK",
                    "FRA", "Frankfurt", "Frankfurt am Main", 50.0379, 8.5622,
                    "DEL", "Delhi", "Indira Gandhi Intl", 28.5562, 77.1000,
                    "SCHEDULED", "22:10 CET", "22:10 CET", null, "10:05+1 IST", "10:05+1 IST", null,
                    "1", "A15", "3", "6", "-", 0, 3900, 480));

            flights.add(flight("AF228", "Air France", "AF", "Boeing 777-300ER", "F-GSQD",
                    "CDG", "Paris", "Charles de Gaulle", 49.0097, 2.5479,
                    "JFK", "New York", "John F. Kennedy Intl", 40.6413, -73.7781,
                    "CANCELLED", "13:45 CET", "13:45 CET", null, "16:30 EST", null, null,
                    "2E", "E32", "1", "4", "-", 0, 3630, 465));

            flights.add(flight("QF9", "Qantas", "QF", "Airbus A380-800", "VH-OQI",
                    "PER", "Perth", "Perth Airport", -31.9403, 115.9669,
                    "LHR", "London", "Heathrow", 51.4700, -0.4543,
                    "EN_ROUTE", "19:45 AWST", "19:45 AWST", "19:58 AWST", "05:10+1 GMT", "04:50+1 GMT", null,
                    "1", "12", "3", "B44", "-", 88, 9009, 1035));

            flights.add(flight("SQ423", "Singapore Airlines", "SQ", "Airbus A350-900", "9V-SME",
                    "SIN", "Singapore", "Changi", 1.3644, 103.9915,
                    "BOM", "Mumbai", "Chhatrapati Shivaji Maharaj Intl", 19.0887, 72.8679,
                    "LANDED", "23:55 SGT", "23:55 SGT", "00:05+1 SGT", "03:35+1 IST", "03:20+1 IST", "03:24+1 IST",
                    "3", "G3", "2", "1B", "4", 100, 2440, 305));

            flights.add(flight("TK1", "Turkish Airlines", "TK", "Boeing 777-300ER", "TC-JJU",
                    "IST", "Istanbul", "Istanbul Airport", 41.2753, 28.7519,
                    "JFK", "New York", "John F. Kennedy Intl", 40.6413, -73.7781,
                    "DELAYED", "13:15 TRT", "15:40 TRT", null, "17:35 EST", "20:00 EST", null,
                    "I", "241", "1", "1", "-", 0, 4980, 590));

            flights.add(flight("AA100", "American Airlines", "AA", "Boeing 777-300ER", "N727AN",
                    "JFK", "New York", "John F. Kennedy Intl", 40.6413, -73.7781,
                    "LHR", "London", "Heathrow", 51.4700, -0.4543,
                    "SCHEDULED", "18:35 EST", "18:35 EST", null, "06:35+1 GMT", "06:35+1 GMT", null,
                    "8", "42", "3", "B32", "-", 0, 3450, 415));

            flights.add(flight("CX888", "Cathay Pacific", "CX", "Boeing 777-300ER", "B-KQD",
                    "HKG", "Hong Kong", "Hong Kong Intl", 22.3080, 113.9185,
                    "LAX", "Los Angeles", "Los Angeles Intl", 33.9416, -118.4085,
                    "EN_ROUTE", "01:20 HKT", "01:20 HKT", "01:29 HKT", "20:45 PST", "20:30 PST", null,
                    "1", "63", "B", "157", "-", 55, 7240, 810));

            flights.add(flight("VS3", "Virgin Atlantic", "VS", "Airbus A350-1000", "G-VLUX",
                    "LHR", "London", "Heathrow", 51.4700, -0.4543,
                    "JFK", "New York", "John F. Kennedy Intl", 40.6413, -73.7781,
                    "EN_ROUTE", "10:50 GMT", "10:50 GMT", "11:02 GMT", "13:45 EST", "13:35 EST", null,
                    "3", "20", "4", "4", "-", 30, 3450, 500));

            repo.saveAll(flights);
        };
    }

    private Flight flight(String flightNo, String airline, String airlineCode, String aircraftType, String registration,
                           String originCode, String originCity, String originAirport, double originLat, double originLng,
                           String destCode, String destCity, String destAirport, double destLat, double destLng,
                           String status, String schedDep, String estDep, String actDep, String schedArr, String estArr, String actArr,
                           String terminalOrigin, String gateOrigin, String terminalDest, String gateDest, String baggageClaim,
                           int progressPercent, int distanceMiles, int durationMinutes) {

        Flight f = new Flight();
        f.setFlightNo(flightNo);
        f.setAirline(airline);
        f.setAirlineCode(airlineCode);
        f.setAircraftType(aircraftType);
        f.setRegistration(registration);

        f.setOriginCode(originCode);
        f.setOriginCity(originCity);
        f.setOriginAirport(originAirport);
        f.setOriginLat(originLat);
        f.setOriginLng(originLng);

        f.setDestCode(destCode);
        f.setDestCity(destCity);
        f.setDestAirport(destAirport);
        f.setDestLat(destLat);
        f.setDestLng(destLng);

        f.setStatus(status);
        f.setScheduledDeparture(schedDep);
        f.setEstimatedDeparture(estDep);
        f.setActualDeparture(actDep);
        f.setScheduledArrival(schedArr);
        f.setEstimatedArrival(estArr);
        f.setActualArrival(actArr);

        f.setTerminalOrigin(terminalOrigin);
        f.setGateOrigin(gateOrigin);
        f.setTerminalDest(terminalDest);
        f.setGateDest(gateDest);
        f.setBaggageClaim(baggageClaim);

        f.setProgressPercent(progressPercent);
        f.setDistanceMiles(distanceMiles);
        f.setDurationMinutes(durationMinutes);

        // interpolate current position along the great-circle-ish straight line based on progress
        double p = progressPercent / 100.0;
        f.setLat(originLat + (destLat - originLat) * p);
        f.setLng(originLng + (destLng - originLng) * p);

        double heading = Math.toDegrees(Math.atan2(destLng - originLng, destLat - originLat));
        if (heading < 0) heading += 360;
        f.setHeading(heading);

        if ("EN_ROUTE".equals(status) || ("DEPARTED".equals(status) && progressPercent > 0)) {
            f.setAltitude(33000 + (progressPercent % 7) * 800);
            f.setSpeed(460 + (progressPercent % 9) * 6);
        } else if ("DEPARTED".equals(status)) {
            f.setAltitude(9000);
            f.setSpeed(280);
        } else {
            f.setAltitude(0);
            f.setSpeed(0);
        }

        return f;
    }
}
