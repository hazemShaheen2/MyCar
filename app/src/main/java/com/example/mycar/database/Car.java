package com.example.mycar.database;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(
        tableName = "cars",
        indices = {
                @Index("category")
        }
)
public class Car {

    @PrimaryKey(autoGenerate = true)
    private int id;

    @NonNull
    private String name;

    @NonNull
    private String model;

    @NonNull
    private String category;

    private int year;

    private double pricePerDay;

    private int seats;

    @NonNull
    private String transmission;

    @NonNull
    private String fuelType;

    private String description;

    private String imagePath;


    private boolean isAvailable = true;


    public Car() {
    }


    public Car(@NonNull String name,
               @NonNull String model,
               @NonNull String category,
               int year,
               double pricePerDay,
               int seats,
               @NonNull String transmission,
               @NonNull String fuelType,
               String description,
               String imagePath) {

        this.name = name;
        this.model = model;
        this.category = category;
        this.year = year;
        this.pricePerDay = pricePerDay;
        this.seats = seats;
        this.transmission = transmission;
        this.fuelType = fuelType;
        this.description = description;
        this.imagePath = imagePath;
    }

    // =========================
    // Getters & Setters
    // =========================

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    @NonNull
    public String getName() {
        return name;
    }

    public void setName(@NonNull String name) {
        this.name = name;
    }

    @NonNull
    public String getModel() {
        return model;
    }

    public void setModel(@NonNull String model) {
        this.model = model;
    }

    @NonNull
    public String getCategory() {
        return category;
    }

    public void setCategory(@NonNull String category) {
        this.category = category;
    }

    public int getYear() {
        return year;
    }

    public void setYear(int year) {
        this.year = year;
    }

    public double getPricePerDay() {
        return pricePerDay;
    }

    public void setPricePerDay(double pricePerDay) {
        this.pricePerDay = pricePerDay;
    }

    public int getSeats() {
        return seats;
    }

    public void setSeats(int seats) {
        this.seats = seats;
    }

    @NonNull
    public String getTransmission() {
        return transmission;
    }

    public void setTransmission(@NonNull String transmission) {
        this.transmission = transmission;
    }

    @NonNull
    public String getFuelType() {
        return fuelType;
    }

    public void setFuelType(@NonNull String fuelType) {
        this.fuelType = fuelType;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getImagePath() {
        return imagePath;
    }

    public void setImagePath(String imagePath) {
        this.imagePath = imagePath;
    }

    public boolean isAvailable() {
        return isAvailable;
    }

    public void setAvailable(boolean available) {
        isAvailable = available;
    }
}
