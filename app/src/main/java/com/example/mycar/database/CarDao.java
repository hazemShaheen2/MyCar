package com.example.mycar.database;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface CarDao {

    @Insert
    void insert(Car car);

    @Update
    void update(Car car);

    @Delete
    void delete(Car car);


    @Query("SELECT * FROM cars ORDER BY id DESC")
    LiveData<List<Car>> getAllCars();


    @Query("SELECT * FROM cars WHERE isAvailable = 1 ORDER BY id DESC")
    LiveData<List<Car>> getActiveCars();

    @Query("SELECT * FROM cars WHERE category = :category ORDER BY id DESC")
    LiveData<List<Car>> getCarsByCategory(String category);

    @Query("SELECT * FROM cars WHERE pricePerDay BETWEEN :min AND :max ORDER BY pricePerDay ASC")
    LiveData<List<Car>> filterByPrice(double min, double max);

    @Query("SELECT * FROM cars WHERE name LIKE '%' || :query || '%' ORDER BY id DESC")
    LiveData<List<Car>> searchByName(String query);

    @Query("SELECT * FROM cars WHERE id = :carId LIMIT 1")
    Car getCarById(int carId);


    @Query("UPDATE cars SET isAvailable = :status WHERE id = :carId")
    void updateAvailability(int carId, boolean status);


    @Query(
            "SELECT * FROM cars " +
                    "WHERE isAvailable = 1 " +
                    "AND id NOT IN ( " +
                    "   SELECT carId FROM bookings " +
                    "   WHERE status != 'CANCELLED' " +
                    "   AND :startDate < endDate " +
                    "   AND :endDate > startDate " +
                    ") " +
                    "ORDER BY id DESC"
    )
    LiveData<List<Car>> getAvailableCarsInPeriod(long startDate, long endDate);


    @Query("SELECT * FROM cars WHERE id = :id LIMIT 1")
    androidx.lifecycle.LiveData<Car> observeCarById(int id);
}
