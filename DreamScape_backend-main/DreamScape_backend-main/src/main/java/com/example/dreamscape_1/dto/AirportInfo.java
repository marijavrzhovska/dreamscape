package com.example.dreamscape_1.dto;

import lombok.Data;

@Data
public class AirportInfo {
    private String iata;
    private String city;
    private String country;
    private String timezone;

    public String getIata() { return iata; }
    public void setIata(String iata) { this.iata = iata; }

    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }

    public String getCountry() { return country; }
    public void setCountry(String country) { this.country = country; }

    public String getTimezone() { return timezone; }
    public void setTimezone(String timezone) { this.timezone = timezone; }
}