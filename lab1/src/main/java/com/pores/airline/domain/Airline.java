package com.pores.airline.domain;

public class Airline {
    private Long id;
    private String name;
    private String iataCode;
    private String country;
    private int foundedYear;
    private String hubAirport;

    public Airline() {
    }

    public Airline(Long id, String name, String iataCode, String country, int foundedYear, String hubAirport) {
        this.id = id;
        this.name = name;
        this.iataCode = iataCode;
        this.country = country;
        this.foundedYear = foundedYear;
        this.hubAirport = hubAirport;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getIataCode() {
        return iataCode;
    }

    public void setIataCode(String iataCode) {
        this.iataCode = iataCode;
    }

    public String getCountry() {
        return country;
    }

    public void setCountry(String country) {
        this.country = country;
    }

    public int getFoundedYear() {
        return foundedYear;
    }

    public void setFoundedYear(int foundedYear) {
        this.foundedYear = foundedYear;
    }

    public String getHubAirport() {
        return hubAirport;
    }

    public void setHubAirport(String hubAirport) {
        this.hubAirport = hubAirport;
    }
}
