package com.example.mycar.database;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

@Dao
public interface UserDao {

    @Insert
    void insert(User user);

    @Update
    void update(User user);

    @Query("SELECT * FROM users WHERE email = :email LIMIT 1")
    User getUserByEmail(String email);

    @Query("SELECT * FROM users WHERE nationalId = :nationalId LIMIT 1")
    User getUserByNationalId(String nationalId);

    @Query("SELECT * FROM users WHERE email = :email AND password = :password LIMIT 1")
    User login(String email, String password);

    @Query("SELECT * FROM users WHERE role = 'admin' LIMIT 1")
    User getAdmin();

    @Query("SELECT COUNT(*) FROM users WHERE role = 'admin'")
    int adminCount();

    @Query("SELECT * FROM users WHERE id = :id LIMIT 1")
    User getUserById(int id);

    @Query("SELECT * FROM users WHERE id = :id LIMIT 1")
    LiveData<User> observeUserById(int id);
}
