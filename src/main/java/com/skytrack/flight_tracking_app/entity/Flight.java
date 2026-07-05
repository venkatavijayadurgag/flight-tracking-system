package com.skytrack.flight_tracking_app.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;

@Entity
public class Flight {

    @Id
    private String flightNo;

    private String airline;
    private String airlineCode;
    private String aircraftType;
    private String registration;

    private String originCode;
    private String originCity;
    private String originAirport;
    private double originLat;
    private double originLng;

    private String destCode;
    private String destCity;
    private String destAirport;
    private double destLat;
    private double destLng;

    // SCHEDULED, DEPARTED, EN_ROUTE, LANDED, DELAYED, CANCELLED, DIVERTED
    private String status;

    private String scheduledDeparture;
    private String estimatedDeparture;
    private String actualDeparture;

    private String scheduledArrival;
    private String estimatedArrival;
    private String actualArrival;

    private String terminalOrigin;
    private String gateOrigin;
    private String terminalDest;
    private String gateDest;
    private String baggageClaim;

    private int progressPercent;
    private double lat;
    private double lng;
    private double altitude;
    private double speed;
    private double heading;

    private int distanceMiles;
    private int durationMinutes;

    public Flight() {
    }

    // getters & setters
    public String getFlightNo() { return flightNo; }
    public void setFlightNo(String flightNo) { this.flightNo = flightNo; }

    public String getAirline() { return airline; }
    public void setAirline(String airline) { this.airline = airline; }

    public String getAirlineCode() { return airlineCode; }
    public void setAirlineCode(String airlineCode) { this.airlineCode = airlineCode; }

    public String getAircraftType() { return aircraftType; }
    public void setAircraftType(String aircraftType) { this.aircraftType = aircraftType; }

    public String getRegistration() { return registration; }
    public void setRegistration(String registration) { this.registration = registration; }

    public String getOriginCode() { return originCode; }
    public void setOriginCode(String originCode) { this.originCode = originCode; }

    public String getOriginCity() { return originCity; }
    public void setOriginCity(String originCity) { this.originCity = originCity; }

    public String getOriginAirport() { return originAirport; }
    public void setOriginAirport(String originAirport) { this.originAirport = originAirport; }

    public double getOriginLat() { return originLat; }
    public void setOriginLat(double originLat) { this.originLat = originLat; }

    public double getOriginLng() { return originLng; }
    public void setOriginLng(double originLng) { this.originLng = originLng; }

    public String getDestCode() { return destCode; }
    public void setDestCode(String destCode) { this.destCode = destCode; }

    public String getDestCity() { return destCity; }
    public void setDestCity(String destCity) { this.destCity = destCity; }

    public String getDestAirport() { return destAirport; }
    public void setDestAirport(String destAirport) { this.destAirport = destAirport; }

    public double getDestLat() { return destLat; }
    public void setDestLat(double destLat) { this.destLat = destLat; }

    public double getDestLng() { return destLng; }
    public void setDestLng(double destLng) { this.destLng = destLng; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getScheduledDeparture() { return scheduledDeparture; }
    public void setScheduledDeparture(String scheduledDeparture) { this.scheduledDeparture = scheduledDeparture; }

    public String getEstimatedDeparture() { return estimatedDeparture; }
    public void setEstimatedDeparture(String estimatedDeparture) { this.estimatedDeparture = estimatedDeparture; }

    public String getActualDeparture() { return actualDeparture; }
    public void setActualDeparture(String actualDeparture) { this.actualDeparture = actualDeparture; }

    public String getScheduledArrival() { return scheduledArrival; }
    public void setScheduledArrival(String scheduledArrival) { this.scheduledArrival = scheduledArrival; }

    public String getEstimatedArrival() { return estimatedArrival; }
    public void setEstimatedArrival(String estimatedArrival) { this.estimatedArrival = estimatedArrival; }

    public String getActualArrival() { return actualArrival; }
    public void setActualArrival(String actualArrival) { this.actualArrival = actualArrival; }

    public String getTerminalOrigin() { return terminalOrigin; }
    public void setTerminalOrigin(String terminalOrigin) { this.terminalOrigin = terminalOrigin; }

    public String getGateOrigin() { return gateOrigin; }
    public void setGateOrigin(String gateOrigin) { this.gateOrigin = gateOrigin; }

    public String getTerminalDest() { return terminalDest; }
    public void setTerminalDest(String terminalDest) { this.terminalDest = terminalDest; }

    public String getGateDest() { return gateDest; }
    public void setGateDest(String gateDest) { this.gateDest = gateDest; }

    public String getBaggageClaim() { return baggageClaim; }
    public void setBaggageClaim(String baggageClaim) { this.baggageClaim = baggageClaim; }

    public int getProgressPercent() { return progressPercent; }
    public void setProgressPercent(int progressPercent) { this.progressPercent = progressPercent; }

    public double getLat() { return lat; }
    public void setLat(double lat) { this.lat = lat; }

    public double getLng() { return lng; }
    public void setLng(double lng) { this.lng = lng; }

    public double getAltitude() { return altitude; }
    public void setAltitude(double altitude) { this.altitude = altitude; }

    public double getSpeed() { return speed; }
    public void setSpeed(double speed) { this.speed = speed; }

    public double getHeading() { return heading; }
    public void setHeading(double heading) { this.heading = heading; }

    public int getDistanceMiles() { return distanceMiles; }
    public void setDistanceMiles(int distanceMiles) { this.distanceMiles = distanceMiles; }

    public int getDurationMinutes() { return durationMinutes; }
    public void setDurationMinutes(int durationMinutes) { this.durationMinutes = durationMinutes; }
}
