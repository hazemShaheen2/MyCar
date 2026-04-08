package com.example.mycar.database;

import android.app.Application;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import java.util.List;

public class AppRepository {

    private final UserDao userDao;
    private final CarDao carDao;
    private final BookingDao bookingDao;
    private final FavoriteDao favoriteDao;
    private final RatingDao ratingDao;

    public AppRepository(Application application) {
        AppDatabase db = AppDatabase.getInstance(application);

        userDao = db.userDao();
        carDao = db.carDao();
        bookingDao = db.bookingDao();
        favoriteDao = db.favoriteDao();
        ratingDao = db.ratingDao();
    }

    // =========================
    // USER
    // =========================

    public LiveData<Boolean> emailExists(String email) {
        MutableLiveData<Boolean> result = new MutableLiveData<>();
        AppExecutors.io().execute(() -> result.postValue(userDao.getUserByEmail(email) != null));
        return result;
    }

    public LiveData<Boolean> nationalIdExists(String nationalId) {
        MutableLiveData<Boolean> result = new MutableLiveData<>();
        AppExecutors.io().execute(() -> result.postValue(userDao.getUserByNationalId(nationalId) != null));
        return result;
    }

    public void insertUser(User user) {
        AppExecutors.io().execute(() -> userDao.insert(user));
    }

    public void updateUser(User user) {
        AppExecutors.io().execute(() -> userDao.update(user));
    }

    public LiveData<User> login(String email, String password) {
        MutableLiveData<User> result = new MutableLiveData<>();
        AppExecutors.io().execute(() -> result.postValue(userDao.login(email, password)));
        return result;
    }

    public LiveData<User> getAdmin() {
        MutableLiveData<User> result = new MutableLiveData<>();
        AppExecutors.io().execute(() -> result.postValue(userDao.getAdmin()));
        return result;
    }

    public void ensureDefaultAdmin() {
        AppExecutors.io().execute(() -> {
            int count = userDao.adminCount();
            if (count == 0) {
                User admin = new User();
                admin.setUsername("Admin");
                admin.setEmail("admin");
                admin.setPhone("0000000000");
                admin.setPassword("admin");
                admin.setNationalId("ADMIN-0001");
                admin.setCity("غزة");
                admin.setRole("admin");
                admin.setPhotoPath(null);
                userDao.insert(admin);
            }
        });
    }

    public LiveData<User> getUserByIdLive(int id) {
        return userDao.observeUserById(id);
    }

    // =========================
    // CARS
    // =========================

    public LiveData<List<Car>> getAllCars() {
        return carDao.getAllCars();
    }

    public LiveData<List<Car>> getActiveCars() {
        return carDao.getActiveCars();
    }

    public LiveData<List<Car>> getCarsByCategory(String category) {
        return carDao.getCarsByCategory(category);
    }

    public LiveData<List<Car>> filterByPrice(double min, double max) {
        return carDao.filterByPrice(min, max);
    }

    public LiveData<List<Car>> searchCars(String query) {
        return carDao.searchByName(query);
    }

    public LiveData<List<Car>> getAvailableCarsInPeriod(long start, long end) {
        return carDao.getAvailableCarsInPeriod(start, end);
    }

    public void insertCar(Car car) {
        AppExecutors.io().execute(() -> carDao.insert(car));
    }

    public void updateCar(Car car) {
        AppExecutors.io().execute(() -> carDao.update(car));
    }

    public void deleteCar(Car car) {
        AppExecutors.io().execute(() -> carDao.delete(car));
    }

    public void setCarAdminAvailability(int carId, boolean status) {
        AppExecutors.io().execute(() -> carDao.updateAvailability(carId, status));
    }
    public LiveData<Car> getCarByIdLive(int id) {
        return carDao.observeCarById(id);
    }



    public LiveData<List<Booking>> getAllBookings() {
        return bookingDao.getAllBookings();
    }

    //55

    public interface LongCallback { void onResult(long id); }

    public void insertBookingReturnIdAsync(Booking booking, LongCallback cb) {
        AppExecutors.io().execute(() -> {
            long id = bookingDao.insert(booking);
            if (cb != null) cb.onResult(id);
        });
    }

    //99
    public LiveData<List<Booking>> getBookingsByUser(int userId) {
        return bookingDao.getBookingsByUser(userId);
    }

    public LiveData<List<Booking>> getBookingsByCar(int carId) {
        return bookingDao.getBookingsByCar(carId);
    }

    public LiveData<Boolean> hasBookingConflict(int carId, long start, long end) {
        MutableLiveData<Boolean> result = new MutableLiveData<>();
        AppExecutors.io().execute(() -> result.postValue(bookingDao.hasDateConflict(carId, start, end) > 0));
        return result;
    }

    public void insertBooking(Booking booking) {
        AppExecutors.io().execute(() -> bookingDao.insert(booking));
    }

    public LiveData<Boolean> hasActiveBookingNow(int carId, long now) {
        MutableLiveData<Boolean> result = new MutableLiveData<>();
        AppExecutors.io().execute(() -> result.postValue(bookingDao.hasActiveBookingNow(carId, now) > 0));
        return result;
    }

    public boolean hasActiveBookingNowSync(int carId, long now) {
        return bookingDao.hasActiveBookingNow(carId, now) > 0;
    }

    public LiveData<List<Booking>> getBookingsForUser(int userId) {
        return bookingDao.getBookingsForUser(userId);
    }


    public LiveData<List<Booking>> getActiveBookingsForUser(int userId, long now) {
        return bookingDao.getActiveBookingsForUser(userId, now);
    }


    public LiveData<List<Booking>> getPastBookingsForUser(int userId, long now) {
        return bookingDao.getPastBookingsForUser(userId, now);
    }

    public LiveData<List<BookingWithCar>> getMyBookingsActive(int userId, long now) {
        return bookingDao.getMyBookingsActive(userId, now);
    }

    public LiveData<List<BookingWithCar>> getMyBookingsPast(int userId, long now) {
        return bookingDao.getMyBookingsPast(userId, now);
    }

    public LiveData<List<BookingWithCar>> getMyBookingsAll(int userId) {
        return bookingDao.getMyBookingsAll(userId);
    }

    public void cancelBooking(int bookingId) {
        new Thread(() -> bookingDao.cancelBooking(bookingId, System.currentTimeMillis())).start();
    }






    public void addToFavorites(int userId, int carId) {
        AppExecutors.io().execute(() -> favoriteDao.addToFavorites(new Favorite(userId, carId)));
    }

    public void removeFromFavorites(int userId, int carId) {
        AppExecutors.io().execute(() -> favoriteDao.removeFromFavorites(userId, carId));
    }

    public LiveData<Boolean> isFavorite(int userId, int carId) {
        return favoriteDao.isFavorite(userId, carId);
    }

    public LiveData<List<Car>> getFavoriteCars(int userId) {
        return favoriteDao.getFavoriteCars(userId);
    }
    public LiveData<List<Integer>> getFavoriteCarIds(int userId) {
        return favoriteDao.getFavoriteCarIds(userId);
    }


    public void insertRating(Rating rating) {
        AppExecutors.io().execute(() -> ratingDao.insert(rating));
    }

    public LiveData<List<Rating>> getRatingsForCar(int carId) {
        return ratingDao.getRatingsForCar(carId);
    }

    public LiveData<Double> getAverageRating(int carId) {
        return ratingDao.getAverageRating(carId);
    }

    public LiveData<Integer> getRatingsCount(int carId) {
        return ratingDao.getRatingsCount(carId);
    }
}
