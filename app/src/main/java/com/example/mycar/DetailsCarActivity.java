package com.example.mycar;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.mycar.database.AppViewModel;
import com.example.mycar.database.Car;
import com.example.mycar.databinding.ActivityDetailsCarBinding;
import com.google.android.material.snackbar.Snackbar;

import java.util.ArrayList;
import java.util.List;

public class DetailsCarActivity extends AppCompatActivity {

    public static final String EXTRA_CAR_ID = "extra_car_id";

    private ActivityDetailsCarBinding binding;
    private AppViewModel viewModel;

    private CarImagesPagerAdapter pagerAdapter;
    private CarThumbAdapter thumbAdapter;

    private int carId;


    private int userId = -1;
    private boolean isFav = false;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivityDetailsCarBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        viewModel = new ViewModelProvider(this).get(AppViewModel.class);

        setLoading(true);

        carId = getIntent().getIntExtra(EXTRA_CAR_ID, -1);
        if (carId == -1) {
            Snackbar.make(binding.getRoot(), "خطأ: لم يتم تحديد السيارة", Snackbar.LENGTH_LONG).show();
            finish();
            return;
        }


        SessionManager sm = new SessionManager(this);
        userId = sm.getUserId();

        binding.btnBack.setOnClickListener(v -> finish());

        pagerAdapter = new CarImagesPagerAdapter();
        binding.vpImages.setAdapter(pagerAdapter);

        thumbAdapter = new CarThumbAdapter();
        binding.rvThumbs.setLayoutManager(
                new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, true)
        );
        binding.rvThumbs.setAdapter(thumbAdapter);

        thumbAdapter.setListener(position -> binding.vpImages.setCurrentItem(position, true));

        binding.vpImages.registerOnPageChangeCallback(new androidx.viewpager2.widget.ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                super.onPageSelected(position);
                thumbAdapter.setSelected(position);
            }
        });


        viewModel.getCarByIdLive(carId).observe(this, car -> {
            if (car == null) return;
            bindCar(car);
            showContentSmooth();
        });


        setupFavoriteUI();

        binding.btnShare.setOnClickListener(v -> {
            String text = binding.tvTitle.getText().toString() + "\n" + binding.tvPrice.getText().toString();
            Intent share = new Intent(Intent.ACTION_SEND);
            share.setType("text/plain");
            share.putExtra(Intent.EXTRA_TEXT, text);
            startActivity(Intent.createChooser(share, "مشاركة"));
        });

        binding.btnBook.setOnClickListener(v -> {
            Intent i = new Intent(this, BookingActivity.class);
            i.putExtra(BookingActivity.EXTRA_CAR_ID, carId);
            startActivity(i);
        });
    }

    private void setupFavoriteUI() {

        if (userId == -1) {
            setFavIcon(false);
            binding.btnFav.setOnClickListener(v ->
                    Snackbar.make(binding.getRoot(), "سجّل دخولك لاستخدام المفضلة", Snackbar.LENGTH_SHORT).show()
            );
            return;
        }


        viewModel.isFavorite(userId, carId).observe(this, fav -> {
            isFav = fav != null && fav;
            setFavIcon(isFav);
        });


        binding.btnFav.setOnClickListener(v -> {
            boolean willBeFav = !isFav;


            isFav = willBeFav;
            setFavIcon(isFav);

            if (willBeFav) {
                viewModel.addToFavorites(userId, carId);
                Snackbar.make(binding.getRoot(), "تمت الإضافة للمفضلة ⭐", Snackbar.LENGTH_SHORT).show();
            } else {
                viewModel.removeFromFavorites(userId, carId);
                Snackbar.make(binding.getRoot(), "تمت الإزالة من المفضلة", Snackbar.LENGTH_SHORT).show();
            }
        });
    }

    private void setFavIcon(boolean fav) {

        if (fav) {
            binding.btnFav.setImageResource(R.drawable.ic_favorite_filled);
        } else {
            binding.btnFav.setImageResource(R.drawable.ic_favorite);
        }
    }

    private void setLoading(boolean loading) {
        binding.progress.setVisibility(loading ? View.VISIBLE : View.GONE);
        binding.contentContainer.setVisibility(loading ? View.INVISIBLE : View.VISIBLE);
    }

    private void showContentSmooth() {
        binding.progress.setVisibility(View.GONE);
        binding.contentContainer.setVisibility(View.VISIBLE);
        binding.contentContainer.setAlpha(0f);
        binding.contentContainer.animate().alpha(1f).setDuration(180).start();
    }

    private void bindCar(Car car) {
        String title = safe(car.getModel());
        if (car.getYear() > 0) title += " " + car.getYear();
        binding.tvTitle.setText(title);

        binding.tvBrand.setText(safe(car.getName()));
        binding.tvPrice.setText(formatPrice(car.getPricePerDay()) + " ₪");

        binding.tvSeats.setText(car.getSeats() + " مقاعد");
        binding.tvTransmission.setText(safe(car.getTransmission()));
        binding.tvFuel.setText(safe(car.getFuelType()));

        String desc = safe(car.getDescription());
        if (desc.trim().isEmpty()) desc = "لا يوجد وصف حالياً.";
        binding.tvDescription.setText(desc);

        List<String> images = new ArrayList<>();
        if (car.getImagePath() != null && !car.getImagePath().trim().isEmpty()) {
            images.add(car.getImagePath().trim());
        }
        if (images.isEmpty()) images.add("");

        pagerAdapter.submit(images);
        thumbAdapter.submit(images);
        thumbAdapter.setSelected(0);


        binding.tvBadge.setVisibility(View.VISIBLE);
        binding.tvBadge.setText("جارٍ التحقق...");
        binding.btnBook.setEnabled(false);
        binding.btnBook.setAlpha(0.6f);

        long now = System.currentTimeMillis();

        viewModel.hasActiveBookingNow(car.getId(), now).observe(this, activeNow -> {
            boolean active = activeNow != null && activeNow;

            if (!active) {
                binding.tvBadge.setText("متاحة");
                binding.tvBadge.setBackgroundResource(R.drawable.bg_badge_available);
                binding.btnBook.setEnabled(true);
                binding.btnBook.setAlpha(1f);
            } else {
                binding.tvBadge.setText("محجوزة");
                binding.tvBadge.setBackgroundResource(R.drawable.bg_badge_unavailable);
                binding.btnBook.setEnabled(false);
                binding.btnBook.setAlpha(0.6f);
            }
        });
    }

    private String safe(String s) {
        return s == null ? "" : s;
    }

    private String formatPrice(double p) {
        if (p == (long) p) return String.valueOf((long) p);
        return String.valueOf(p);
    }
}