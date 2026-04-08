package com.example.mycar.database;

import androidx.room.Entity;
import androidx.room.Index;
import androidx.room.PrimaryKey;

import androidx.annotation.NonNull;

@Entity(
        tableName = "users",
        indices = {
                @Index(value = {"email"}, unique = true),
                @Index(value = {"nationalId"}, unique = true)
        }
)
public class User {

    @PrimaryKey(autoGenerate = true)
    public int id;

    @NonNull
    public String username;

    @NonNull
    public String email;

    @NonNull
    public String phone;

    @NonNull
    public String password;

    @NonNull
    public String nationalId;

    @NonNull
    public String city;

    public String photoPath;

    @NonNull
    public String role;

    public User() {
    }

    public User( @NonNull String username, @NonNull String email, @NonNull String phone, @NonNull String password, @NonNull String nationalId, @NonNull String city, String photoPath, @NonNull String role) {

        this.username = username;
        this.email = email;
        this.phone = phone;
        this.password = password;
        this.nationalId = nationalId;
        this.city = city;
        this.photoPath = photoPath;
        this.role = role;
    }



    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public @NonNull String getUsername() {
        return username;
    }

    public void setUsername(@NonNull String username) {
        this.username = username;
    }

    public @NonNull String getEmail() {
        return email;
    }

    public void setEmail(@NonNull String email) {
        this.email = email;
    }

    public @NonNull String getPhone() {
        return phone;
    }

    public void setPhone(@NonNull String phone) {
        this.phone = phone;
    }

    public @NonNull String getPassword() {
        return password;
    }

    public void setPassword(@NonNull String password) {
        this.password = password;
    }

    public @NonNull String getNationalId() {
        return nationalId;
    }

    public void setNationalId(@NonNull String nationalId) {
        this.nationalId = nationalId;
    }

    public @NonNull String getCity() {
        return city;
    }

    public void setCity(@NonNull String city) {
        this.city = city;
    }

    public String getPhotoPath() {
        return photoPath;
    }

    public void setPhotoPath(String image) {
        this.photoPath = image;
    }

    public @NonNull String getRole() {
        return role;
    }

    public void setRole(@NonNull String role) {
        this.role = role;
    }
}
