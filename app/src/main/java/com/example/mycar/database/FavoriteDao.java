package com.example.mycar.database;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import java.util.List;

@Dao
public interface FavoriteDao {


    @Insert(onConflict = OnConflictStrategy.IGNORE)
    void addToFavorites(Favorite favorite);


    @Query("DELETE FROM favorites WHERE userId = :userId AND carId = :carId")
    void removeFromFavorites(int userId, int carId);


    @Query("SELECT EXISTS(SELECT 1 FROM favorites WHERE userId = :userId AND carId = :carId)")
    LiveData<Boolean> isFavorite(int userId, int carId);


    @Query(
            "SELECT c.* FROM cars c " +
                    "INNER JOIN favorites f ON c.id = f.carId " +
                    "WHERE f.userId = :userId " +
                    "ORDER BY c.id DESC"
    )
    LiveData<List<Car>> getFavoriteCars(int userId);


    @Query("SELECT carId FROM favorites WHERE userId = :userId")
    LiveData<List<Integer>> getFavoriteCarIds(int userId);




}
