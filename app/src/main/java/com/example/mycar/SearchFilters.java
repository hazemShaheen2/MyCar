package com.example.mycar;

public class SearchFilters {
    public boolean onlyAvailable = false;


    public Double minPrice = null;
    public Double maxPrice = null;

    public Integer minSeats = null;

    public String transmission = null;
    public String fuel = null;

    public Integer yearFrom = null;
    public Integer yearTo = null;

    public void reset() {
        onlyAvailable = false;
        minPrice = null;
        maxPrice = null;
        minSeats = null;
        transmission = null;
        fuel = null;
        yearFrom = null;
        yearTo = null;
    }
}