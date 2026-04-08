package com.example.mycar.database;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import java.util.List;

@Dao
public interface RatingDao {

    @Insert
    void insert(Rating rating);


    @Query("SELECT * FROM ratings WHERE carId = :carId ORDER BY createdAt DESC")
    LiveData<List<Rating>> getRatingsForCar(int carId);


    @Query("SELECT AVG(stars) FROM ratings WHERE carId = :carId")
    LiveData<Double> getAverageRating(int carId);


    @Query("SELECT COUNT(*) FROM ratings WHERE carId = :carId")
    LiveData<Integer> getRatingsCount(int carId);


    @Query("SELECT * FROM ratings WHERE userId = :userId AND carId = :carId LIMIT 1")
    Rating getUserRatingForCar(int userId, int carId);
}
