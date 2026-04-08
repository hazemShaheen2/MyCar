package com.example.mycar.database;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import java.util.List;

public class AppViewModel extends AndroidViewModel {

    private final AppRepository repo;

    public AppViewModel(@NonNull Application application) {
        super(application);
        repo = new AppRepository(application);
    }

    // =========================
    // USER
    // =========================

    public LiveData<Boolean> emailExists(String email) {
        return repo.emailExists(email);
    }

    public LiveData<Boolean> nationalIdExists(String nationalId) {
        return repo.nationalIdExists(nationalId);
    }

    public void insertUser(User user) {
        repo.insertUser(user);
    }

    public void updateUser(User user) {
        repo.updateUser(user);
    }

    public LiveData<User> login(String email, String password) {
        return repo.login(email, password);
    }

    public LiveData<User> getAdmin() {
        return repo.getAdmin();
    }

    public void ensureDefaultAdmin() {
        repo.ensureDefaultAdmin();
    }

    public LiveData<User> getUserByIdLive(int id) {
        return repo.getUserByIdLive(id);
    }

    // =========================
    // CARS
    // =========================

    public LiveData<List<Car>> getAllCars() {
        return repo.getAllCars();
    }

    public LiveData<List<Car>> getActiveCars() {
        return repo.getActiveCars();
    }

    public LiveData<List<Car>> getCarsByCategory(String category) {
        return repo.getCarsByCategory(category);
    }

    public LiveData<List<Car>> filterCarsByPrice(double min, double max) {
        return repo.filterByPrice(min, max);
    }

    public LiveData<List<Car>> searchCars(String query) {
        return repo.searchCars(query);
    }

    public LiveData<List<Car>> getAvailableCarsInPeriod(long startDate, long endDate) {
        return repo.getAvailableCarsInPeriod(startDate, endDate);
    }

    public void insertCar(Car car) {
        repo.insertCar(car);
    }

    public void updateCar(Car car) {
        repo.updateCar(car);
    }

    public void deleteCar(Car car) {
        repo.deleteCar(car);
    }

    public void setCarAdminAvailability(int carId, boolean status) {
        repo.setCarAdminAvailability(carId, status);
    }

    public LiveData<Car> getCarByIdLive(int id) {
        return repo.getCarByIdLive(id);
    }

    // =========================
    // BOOKINGS
    // =========================
    public void insertBookingReturnIdAsync(Booking booking, AppRepository.LongCallback cb) {
        repo.insertBookingReturnIdAsync(booking, cb);
    }



    public LiveData<List<Booking>> getAllBookings() {
        return repo.getAllBookings();
    }

    public LiveData<List<Booking>> getBookingsByUser(int userId) {
        return repo.getBookingsByUser(userId);
    }

    public LiveData<List<Booking>> getBookingsByCar(int carId) {
        return repo.getBookingsByCar(carId);
    }

    public LiveData<Boolean> hasBookingConflict(int carId, long startDate, long endDate) {
        return repo.hasBookingConflict(carId, startDate, endDate);
    }
   /* public LiveData<Boolean> hasActiveBookingNow(int carId, long now) {
        return repo.hasActiveBookingNow(carId, now);
    }*/

    public void insertBooking(Booking booking) {
        repo.insertBooking(booking);
    }

    public LiveData<Boolean> hasActiveBookingNow(int carId, long now) {
        return repo.hasActiveBookingNow(carId, now);
    }


    public LiveData<List<Booking>> getMyBookings(int userId){
        return repo.getBookingsForUser(userId);
    }

    public LiveData<List<Booking>> getMyActiveBookings(int userId){
        return repo.getActiveBookingsForUser(userId, System.currentTimeMillis());
    }

    public LiveData<List<Booking>> getMyPastBookings(int userId){
        return repo.getPastBookingsForUser(userId, System.currentTimeMillis());
    }

    public LiveData<List<BookingWithCar>> getMyBookingsActive(int userId) {
        return repo.getMyBookingsActive(userId, System.currentTimeMillis());
    }

    public LiveData<List<BookingWithCar>> getMyBookingsPast(int userId) {
        return repo.getMyBookingsPast(userId, System.currentTimeMillis());
    }

    public LiveData<List<BookingWithCar>> getMyBookingsAll(int userId) {
        return repo.getMyBookingsAll(userId);
    }

    public void cancelBooking(int bookingId) {
        repo.cancelBooking(bookingId);
    }




  /*  public void updateBookingStatus(int bookingId, String status) {
        repo.updateBookingStatus(bookingId, status);
    }*/

    // =========================
    // FAVORITES
    // =========================

    public void addToFavorites(int userId, int carId) {
        repo.addToFavorites(userId, carId);
    }

    public void removeFromFavorites(int userId, int carId) {
        repo.removeFromFavorites(userId, carId);
    }

    public LiveData<Boolean> isFavorite(int userId, int carId) {
        return repo.isFavorite(userId, carId);
    }

    public LiveData<List<Car>> getFavoriteCars(int userId) {
        return repo.getFavoriteCars(userId);
    }
    public LiveData<List<Integer>> getFavoriteCarIds(int userId) {
        return repo.getFavoriteCarIds(userId);
    }


    // =========================
    // RATINGS
    // =========================

    public void insertRating(Rating rating) {
        repo.insertRating(rating);
    }

    public LiveData<List<Rating>> getRatingsForCar(int carId) {
        return repo.getRatingsForCar(carId);
    }

    public LiveData<Double> getAverageRating(int carId) {
        return repo.getAverageRating(carId);
    }

    public LiveData<Integer> getRatingsCount(int carId) {
        return repo.getRatingsCount(carId);
    }
}
