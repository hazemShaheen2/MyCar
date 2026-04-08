package com.example.mycar.ui.customer;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.viewpager2.widget.ViewPager2;

import com.example.mycar.BookingActivity;
import com.example.mycar.DetailsCarActivity;
import com.example.mycar.R;
import com.example.mycar.SearchActivity;
import com.example.mycar.SessionManager;
import com.example.mycar.database.AppViewModel;
import com.example.mycar.database.Car;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputEditText;
import com.tbuonomo.viewpagerdotsindicator.DotsIndicator;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class HomeFragment extends Fragment {

    private AppViewModel viewModel;

    private TextView tvUserName;
    private TextInputEditText etSearch;

    private ViewPager2 vpFeatured;
    private DotsIndicator dotsFeatured;

    private androidx.recyclerview.widget.RecyclerView rvCategories, rvCars;

    private FeaturedCarsAdapter featuredAdapter;
    private CategoryAdapter categoryAdapter;
    private CarCustomerAdapter carsAdapter;

    private String selectedCategory = "الكل";
    private String currentQuery = "";

    private final List<Car> allCarsCache = new ArrayList<>();

    private int userId = -1;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_home, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View v, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(v, savedInstanceState);

        viewModel = new ViewModelProvider(requireActivity()).get(AppViewModel.class);

        bindViews(v);
        setupSessionAndUserName();
        setupFeatured();
        setupCategories();
        setupCarsList();
        setupSearchBox();

        observeCars();
        observeFavorites();
    }

    @Override
    public void onResume() {
        super.onResume();

        if (!allCarsCache.isEmpty()) {
            syncCarsAvailabilityOnce();
        }
    }

    private void bindViews(View v) {
        tvUserName = v.findViewById(R.id.tvUserName);
        etSearch = v.findViewById(R.id.etSearch);

        vpFeatured = v.findViewById(R.id.vpFeatured);
        dotsFeatured = v.findViewById(R.id.dotsFeatured);

        rvCategories = v.findViewById(R.id.rvCategories);
        rvCars = v.findViewById(R.id.rvCars);
    }

    private void setupSessionAndUserName() {
        SessionManager sm = new SessionManager(requireContext());
        userId = sm.getUserId();

        if (userId == -1) {
            tvUserName.setText("زائر");
            return;
        }

        viewModel.getUserByIdLive(userId).observe(getViewLifecycleOwner(), user -> {
            if (user != null && !TextUtils.isEmpty(user.getUsername())) {
                tvUserName.setText(user.getUsername());
            } else {
                tvUserName.setText("مستخدم");
            }
        });
    }

    private void setupFeatured() {
        featuredAdapter = new FeaturedCarsAdapter();
        vpFeatured.setAdapter(featuredAdapter);
        dotsFeatured.setViewPager2(vpFeatured);
    }

    private void setupCategories() {
        categoryAdapter = new CategoryAdapter();
        rvCategories.setLayoutManager(
                new LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, true)
        );
        rvCategories.setAdapter(categoryAdapter);

        List<String> categories = new ArrayList<>();
        categories.add("الكل");
        categories.addAll(Arrays.asList(getResources().getStringArray(R.array.car_categories)));
        categoryAdapter.submit(categories);

        categoryAdapter.setListener(category -> {
            selectedCategory = (category == null) ? "الكل" : category.trim();
            if ("الكل".equals(selectedCategory)) currentQuery = "";
            applyFiltersAndRender();
        });
    }

    private void setupCarsList() {
        carsAdapter = new CarCustomerAdapter();
        rvCars.setLayoutManager(new LinearLayoutManager(requireContext()));
        rvCars.setAdapter(carsAdapter);

        carsAdapter.setListener(new CarCustomerAdapter.Listener() {
            @Override
            public void onOpenDetails(Car car) {
                if (car == null) return;

                Intent i = new Intent(requireContext(), DetailsCarActivity.class);
                i.putExtra(DetailsCarActivity.EXTRA_CAR_ID, car.getId());
                startActivity(i);
            }

            @Override
            public void onBook(Car car) {
                if (car == null || !car.isAvailable()) return;

                Intent i = new Intent(requireContext(), BookingActivity.class);
                i.putExtra(BookingActivity.EXTRA_CAR_ID, car.getId());
                startActivity(i);
            }

            @Override
            public void onToggleFavorite(Car car, boolean willBeFavorite) {
                if (car == null) return;

                if (userId == -1) {
                    Snackbar.make(requireView(), "سجّل دخولك لاستخدام المفضلة", Snackbar.LENGTH_SHORT).show();
                    return;
                }

                if (willBeFavorite) {
                    viewModel.addToFavorites(userId, car.getId());
                    Snackbar.make(requireView(), "تمت الإضافة للمفضلة ⭐", Snackbar.LENGTH_SHORT).show();
                } else {
                    viewModel.removeFromFavorites(userId, car.getId());
                    Snackbar.make(requireView(), "تمت الإزالة من المفضلة", Snackbar.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onShare(Car car) {
                if (car == null) return;

                String text = safe(car.getName()) + " - " + safe(car.getModel());

                Intent share = new Intent(Intent.ACTION_SEND);
                share.setType("text/plain");
                share.putExtra(Intent.EXTRA_TEXT, text);
                startActivity(Intent.createChooser(share, "مشاركة"));
            }
        });
    }

    private void setupSearchBox() {
        etSearch.setOnClickListener(view ->
                startActivity(new Intent(requireContext(), SearchActivity.class))
        );
        etSearch.setFocusable(false);
        etSearch.setFocusableInTouchMode(false);
    }

    private void observeCars() {
        viewModel.getAllCars().observe(getViewLifecycleOwner(), cars -> {
            allCarsCache.clear();
            if (cars != null) allCarsCache.addAll(cars);

            syncCarsAvailabilityOnce();
            loadFeaturedFromCache();
            applyFiltersAndRender();
        });
    }

    private void observeFavorites() {
        if (userId == -1) return;

        viewModel.getFavoriteCarIds(userId).observe(getViewLifecycleOwner(), ids -> {
            if (carsAdapter != null) {
                carsAdapter.setFavoriteIds(ids);
            }
        });
    }

    private void syncCarsAvailabilityOnce() {
        long now = System.currentTimeMillis();

        for (Car car : allCarsCache) {
            if (car == null) continue;

            observeOnce(viewModel.hasActiveBookingNow(car.getId(), now), activeNow -> {
                boolean isBookedNow = activeNow != null && activeNow;
                boolean shouldBeAvailable = !isBookedNow;


                if (car.isAvailable() != shouldBeAvailable) {
                    viewModel.setCarAdminAvailability(car.getId(), shouldBeAvailable);
                }
            });
        }
    }

    private void loadFeaturedFromCache() {
        if (allCarsCache.isEmpty()) {
            featuredAdapter.submit(new ArrayList<>());
            return;
        }

        int end = Math.min(5, allCarsCache.size());
        featuredAdapter.submit(new ArrayList<>(allCarsCache.subList(0, end)));
    }

    private void applyFiltersAndRender() {
        ArrayList<Car> filtered = new ArrayList<>();

        String q = (currentQuery == null) ? "" : currentQuery.trim().toLowerCase();
        String selCat = (selectedCategory == null) ? "الكل" : selectedCategory.trim();

        for (Car c : allCarsCache) {
            if (c == null) continue;

            String name = safeLower(c.getName());
            String model = safeLower(c.getModel());
            String carCat = safeTrim(c.getCategory());

            boolean okCategory = "الكل".equals(selCat) || carCat.equalsIgnoreCase(selCat);
            boolean okSearch = q.isEmpty() || name.contains(q) || model.contains(q);

            if (okCategory && okSearch) {
                filtered.add(c);
            }
        }

        carsAdapter.submitList(filtered);
    }

    private <T> void observeOnce(androidx.lifecycle.LiveData<T> liveData, Observer<T> observer) {
        liveData.observe(getViewLifecycleOwner(), new Observer<T>() {
            @Override
            public void onChanged(T t) {
                liveData.removeObserver(this);
                observer.onChanged(t);
            }
        });
    }

    private String safeLower(String s) {
        return s == null ? "" : s.trim().toLowerCase();
    }

    private String safeTrim(String s) {
        return s == null ? "" : s.trim();
    }

    private String safe(String s) {
        return s == null ? "" : s;
    }
}