package com.example.mycar.database;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface BookingDao {

    @Insert
    long insert(Booking booking);






    @Update
    void update(Booking booking);

    @Delete
    void delete(Booking booking);


    @Query("SELECT * FROM bookings ORDER BY createdAt DESC")
    LiveData<List<Booking>> getAllBookings();


    @Query("SELECT * FROM bookings WHERE userId = :userId ORDER BY createdAt DESC")
    LiveData<List<Booking>> getBookingsByUser(int userId);


    @Query("SELECT * FROM bookings WHERE carId = :carId ORDER BY startDate ASC")
    LiveData<List<Booking>> getBookingsByCar(int carId);


    @Query("UPDATE bookings SET status = :status, updatedAt = :updatedAt WHERE id = :bookingId")
    void updateStatus(int bookingId, String status, long updatedAt);


    @Query(
            "SELECT COUNT(*) FROM bookings " +
                    "WHERE carId = :carId " +
                    "AND status != 'CANCELLED' " +
                    "AND :startDate < endDate " +
                    "AND :endDate > startDate"
    )
 int hasDateConflict(int carId, long startDate, long endDate);

    @Query("SELECT COUNT(*) FROM bookings " +
            "WHERE carId = :carId " +
            "AND status != 'CANCELLED' " +
            "AND :now >= startDate " +
            "AND :now < endDate")
    int hasActiveBookingNow(int carId, long now);


    @Query("SELECT * FROM bookings WHERE userId = :userId ORDER BY startDate DESC")
    LiveData<List<Booking>> getBookingsForUser(int userId);

    @Query("SELECT * FROM bookings " +
            "WHERE userId = :userId " +
            "AND status != 'CANCELLED' " +
            "AND :now >= startDate " +
            "AND :now < endDate " +
            "ORDER BY startDate DESC")
    LiveData<List<Booking>> getActiveBookingsForUser(int userId, long now);

    @Query("SELECT * FROM bookings " +
            "WHERE userId = :userId " +
            "AND (status = 'CANCELLED' OR :now >= endDate) " +
            "ORDER BY startDate DESC")
    LiveData<List<Booking>> getPastBookingsForUser(int userId, long now);

     /*  @Query("SELECT COUNT(*) FROM bookings " +
            "WHERE carId=:carId AND status='CONFIRMED' " +
            "AND :now >= startDate AND :now < endDate")
    int hasActiveBookingNow(int carId, long now);
    */



    @Query("SELECT (COUNT(*) > 0) FROM bookings " +
            "WHERE carId = :carId " +
            "AND status != 'CANCELLED' " +
            "AND :startDate < endDate " +
            "AND :endDate > startDate")
    LiveData<Boolean> hasDateConflictLive(int carId, long startDate, long endDate);






    @Query("SELECT " +
            "b.id AS bookingId, " +
            "b.userId AS userId, " +
            "b.carId AS carId, " +
            "b.startDate AS startDate, " +
            "b.endDate AS endDate, " +
            "b.totalPrice AS total, " +
            "b.status AS status, " +
            "c.name AS carName, " +
            "c.model AS carModel, " +
            "c.year AS carYear, " +
            "c.imagePath AS carImagePath, " +
            "c.pricePerDay AS carPricePerDay, " +
            "c.isAvailable AS available " +
            "FROM bookings b " +
            "INNER JOIN cars c ON c.id = b.carId " +
            "WHERE b.userId = :userId " +
            "ORDER BY b.startDate DESC")
    LiveData<List<BookingWithCar>> getMyBookingsAll(int userId);

    @Query("SELECT " +
            "b.id AS bookingId, " +
            "b.userId AS userId, " +
            "b.carId AS carId, " +
            "b.startDate AS startDate, " +
            "b.endDate AS endDate, " +
            "b.totalPrice AS total, " +
            "b.status AS status, " +
            "c.name AS carName, " +
            "c.model AS carModel, " +
            "c.year AS carYear, " +
            "c.imagePath AS carImagePath, " +
            "c.pricePerDay AS carPricePerDay, " +
            "c.isAvailable AS available " +
            "FROM bookings b " +
            "INNER JOIN cars c ON c.id = b.carId " +
            "WHERE b.userId = :userId " +
            "AND b.status != 'CANCELLED' " +
            "AND :now >= b.startDate AND :now < b.endDate " +
            "ORDER BY b.startDate DESC")
    LiveData<List<BookingWithCar>> getMyBookingsActive(int userId, long now);

    @Query("SELECT " +
            "b.id AS bookingId, " +
            "b.userId AS userId, " +
            "b.carId AS carId, " +
            "b.startDate AS startDate, " +
            "b.endDate AS endDate, " +
            "b.totalPrice AS total, " +
            "b.status AS status, " +
            "c.name AS carName, " +
            "c.model AS carModel, " +
            "c.year AS carYear, " +
            "c.imagePath AS carImagePath, " +
            "c.pricePerDay AS carPricePerDay, " +
            "c.isAvailable AS available " +
            "FROM bookings b " +
            "INNER JOIN cars c ON c.id = b.carId " +
            "WHERE b.userId = :userId " +
            "AND (b.status = 'CANCELLED' OR :now >= b.endDate) " +
            "ORDER BY b.startDate DESC")
    LiveData<List<BookingWithCar>> getMyBookingsPast(int userId, long now);


    @Query("UPDATE bookings SET status='CANCELLED', updatedAt=:now WHERE id=:bookingId")
    void cancelBooking(int bookingId, long now);
}




