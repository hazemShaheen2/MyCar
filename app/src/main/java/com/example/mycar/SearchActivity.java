package com.example.mycar;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.SeekBar;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.mycar.database.AppViewModel;
import com.example.mycar.database.Car;
import com.example.mycar.databinding.ActivitySearchBinding;
import com.example.mycar.ui.customer.CarCustomerAdapter;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.chip.Chip;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.MaterialAutoCompleteTextView;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class SearchActivity extends AppCompatActivity {

    private ActivitySearchBinding binding;
    private AppViewModel viewModel;
    private CarCustomerAdapter adapter;

    private final List<Car> allCarsCache = new ArrayList<>();

    private String selectedCategory = "الكل";

    private int userId = -1;


    private static class AdvancedFilterState {
        boolean enabled = false;

        int minPrice = 0;
        int maxPrice = 500;

        Integer year = null;
        Integer seats = null;

        String transmission = "";
        String fuel = "";

        boolean availableOnly = false;

        void reset() {
            enabled = false;
            minPrice = 0;
            maxPrice = 500;
            year = null;
            seats = null;
            transmission = "";
            fuel = "";
            availableOnly = false;
        }
    }

    private final AdvancedFilterState adv = new AdvancedFilterState();


    private static final int PRICE_MAX = 500;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivitySearchBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        viewModel = new ViewModelProvider(this).get(AppViewModel.class);


        SessionManager sm = new SessionManager(this);
        userId = sm.getUserId();

        binding.btnBack.setOnClickListener(v -> finish());


        adapter = new CarCustomerAdapter();
        binding.rvCars.setLayoutManager(new LinearLayoutManager(this));
        binding.rvCars.setAdapter(adapter);

        adapter.setListener(new CarCustomerAdapter.Listener() {
            @Override
            public void onOpenDetails(Car car) {
                Intent i = new Intent(SearchActivity.this, DetailsCarActivity.class);
                i.putExtra(DetailsCarActivity.EXTRA_CAR_ID, car.getId());
                startActivity(i);
            }

            @Override
            public void onBook(Car car) {
                if (car == null || !car.isAvailable()) return;

                Intent i = new Intent(SearchActivity.this, BookingActivity.class);
                i.putExtra(BookingActivity.EXTRA_CAR_ID, car.getId());
                startActivity(i);
            }

            @Override
            public void onToggleFavorite(Car car, boolean willBeFavorite) {
                if (userId == -1) {
                    Snackbar.make(binding.getRoot(), "سجّل دخولك لاستخدام المفضلة", Snackbar.LENGTH_SHORT).show();
                    return;
                }

                if (willBeFavorite) {
                    viewModel.addToFavorites(userId, car.getId());
                    Snackbar.make(binding.getRoot(), "تمت الإضافة للمفضلة ⭐", Snackbar.LENGTH_SHORT).show();
                } else {
                    viewModel.removeFromFavorites(userId, car.getId());
                    Snackbar.make(binding.getRoot(), "تمت الإزالة من المفضلة", Snackbar.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onShare(Car car) {
                String text = safe(car.getName()) + " - " + safe(car.getModel());
                Intent share = new Intent(Intent.ACTION_SEND);
                share.setType("text/plain");
                share.putExtra(Intent.EXTRA_TEXT, text);
                startActivity(Intent.createChooser(share, "مشاركة"));
            }
        });


        if (userId != -1) {
            viewModel.getFavoriteCarIds(userId).observe(this, ids -> adapter.setFavoriteIds(ids));
        }


        setupChips();


        binding.etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                applyFilters();
            }
            @Override public void afterTextChanged(Editable s) {}
        });


        binding.tilSearch.setEndIconOnClickListener(v -> openFiltersBottomSheet());


        viewModel.getAllCars().observe(this, cars -> {
            allCarsCache.clear();
            if (cars != null) allCarsCache.addAll(cars);
            applyFilters();
        });


        binding.etSearch.requestFocus();
    }

    private void setupChips() {
        binding.chipGroup.removeAllViews();

        List<String> categories = new ArrayList<>();
        categories.add("الكل");
        categories.addAll(Arrays.asList(getResources().getStringArray(R.array.car_categories)));

        for (String cat : categories) {
            Chip chip = new Chip(this);
            chip.setText(cat);
            chip.setCheckable(true);
            chip.setClickable(true);


            try {
                chip.setChipBackgroundColorResource(R.color.chip_bg_selector);
                chip.setTextColor(getResources().getColorStateList(R.color.chip_text_selector, null));
            } catch (Exception ignored) { }

            if ("الكل".equals(cat)) chip.setChecked(true);

            chip.setOnClickListener(v -> {
                selectedCategory = cat;


                if ("الكل".equals(selectedCategory)) {
                    adv.reset();
                }

                applyFilters();
            });

            binding.chipGroup.addView(chip);
        }
    }

    private void openFiltersBottomSheet() {
        BottomSheetDialog dialog = new BottomSheetDialog(this);
        View sheet = LayoutInflater.from(this).inflate(R.layout.bottomsheet_filters, null, false);
        dialog.setContentView(sheet);

        TextView tvPriceRange = sheet.findViewById(R.id.tvPriceRange);
        TextView tvMinLabel = sheet.findViewById(R.id.tvMinLabel);
        TextView tvMaxLabel = sheet.findViewById(R.id.tvMaxLabel);

        SeekBar sbMin = sheet.findViewById(R.id.sbMinPrice);
        SeekBar sbMax = sheet.findViewById(R.id.sbMaxPrice);

        EditText etYear = sheet.findViewById(R.id.etYear);
        EditText etSeats = sheet.findViewById(R.id.etSeats);

        MaterialAutoCompleteTextView actTransmission = sheet.findViewById(R.id.actTransmission);
        MaterialAutoCompleteTextView actFuel = sheet.findViewById(R.id.actFuel);

        CheckBox cbAvailableOnly = sheet.findViewById(R.id.cbAvailableOnly);

        Button btnReset = sheet.findViewById(R.id.btnReset);
        Button btnApply = sheet.findViewById(R.id.btnApply);


        setupDropdown(actTransmission, R.array.car_transmission);
        setupDropdown(actFuel, R.array.car_fuel);


        sbMin.setMax(PRICE_MAX);
        sbMax.setMax(PRICE_MAX);

        sbMin.setProgress(adv.minPrice);
        sbMax.setProgress(adv.maxPrice);

        etYear.setText(adv.year == null ? "" : String.valueOf(adv.year));
        etSeats.setText(adv.seats == null ? "" : String.valueOf(adv.seats));

        actTransmission.setText(adv.transmission == null ? "" : adv.transmission, false);
        actFuel.setText(adv.fuel == null ? "" : adv.fuel, false);

        cbAvailableOnly.setChecked(adv.availableOnly);

        updatePriceLabels(tvPriceRange, tvMinLabel, tvMaxLabel, sbMin.getProgress(), sbMax.getProgress());

        sbMin.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if (progress > sbMax.getProgress()) sbMax.setProgress(progress);
                updatePriceLabels(tvPriceRange, tvMinLabel, tvMaxLabel, sbMin.getProgress(), sbMax.getProgress());
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        sbMax.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if (progress < sbMin.getProgress()) sbMin.setProgress(progress);
                updatePriceLabels(tvPriceRange, tvMinLabel, tvMaxLabel, sbMin.getProgress(), sbMax.getProgress());
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        btnReset.setOnClickListener(v -> {
            adv.reset();

            sbMin.setProgress(adv.minPrice);
            sbMax.setProgress(adv.maxPrice);
            etYear.setText("");
            etSeats.setText("");
            actTransmission.setText("", false);
            actFuel.setText("", false);
            cbAvailableOnly.setChecked(false);

            updatePriceLabels(tvPriceRange, tvMinLabel, tvMaxLabel, sbMin.getProgress(), sbMax.getProgress());

            applyFilters();
        });

        btnApply.setOnClickListener(v -> {
            adv.enabled = true;

            adv.minPrice = sbMin.getProgress();
            adv.maxPrice = sbMax.getProgress();

            String yearStr = etYear.getText() == null ? "" : etYear.getText().toString().trim();
            String seatsStr = etSeats.getText() == null ? "" : etSeats.getText().toString().trim();

            adv.year = yearStr.isEmpty() ? null : parseIntSafe(yearStr);
            adv.seats = seatsStr.isEmpty() ? null : parseIntSafe(seatsStr);

            adv.transmission = actTransmission.getText() == null ? "" : actTransmission.getText().toString().trim();
            adv.fuel = actFuel.getText() == null ? "" : actFuel.getText().toString().trim();

            adv.availableOnly = cbAvailableOnly.isChecked();

            applyFilters();
            dialog.dismiss();
        });

        dialog.show();
    }

    private void updatePriceLabels(TextView tvPriceRange, TextView tvMinLabel, TextView tvMaxLabel,
                                   int min, int max) {
        tvPriceRange.setText(min + " - " + max);
        tvMinLabel.setText("الحد الأدنى: " + min);
        tvMaxLabel.setText("الحد الأعلى: " + max);
    }

    private void applyFilters() {
        String q = binding.etSearch.getText() == null ? "" :
                binding.etSearch.getText().toString().trim().toLowerCase();

        ArrayList<Car> filtered = new ArrayList<>();

        for (Car c : allCarsCache) {
            if (c == null) continue;

            String carCat = c.getCategory() == null ? "" : c.getCategory().trim();
            String name = safe(c.getName()).toLowerCase();
            String model = safe(c.getModel()).toLowerCase();


            boolean okCategory = "الكل".equals(selectedCategory)
                    || normalizeCategory(carCat).equalsIgnoreCase(normalizeCategory(selectedCategory));


            boolean okSearch = q.isEmpty() || name.contains(q) || model.contains(q);


            boolean okAdvanced = true;
            if (adv.enabled) {
                double price = c.getPricePerDay();
                okAdvanced = price >= adv.minPrice && price <= adv.maxPrice;

                if (okAdvanced && adv.year != null) okAdvanced = (c.getYear() == adv.year);
                if (okAdvanced && adv.seats != null) okAdvanced = (c.getSeats() == adv.seats);

                if (okAdvanced && adv.transmission != null && !adv.transmission.isEmpty()) {
                    okAdvanced = safe(c.getTransmission()).equalsIgnoreCase(adv.transmission);
                }

                if (okAdvanced && adv.fuel != null && !adv.fuel.isEmpty()) {
                    okAdvanced = safe(c.getFuelType()).equalsIgnoreCase(adv.fuel);
                }

                if (okAdvanced && adv.availableOnly) {
                    okAdvanced = c.isAvailable();
                }
            }

            if (okCategory && okSearch && okAdvanced) {
                filtered.add(c);
            }
        }

        adapter.submitList(filtered);
    }

    private void setupDropdown(MaterialAutoCompleteTextView view, int arrayRes) {
        String[] items = getResources().getStringArray(arrayRes);
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_list_item_1,
                items
        );
        view.setAdapter(adapter);
    }

    private int parseIntSafe(String s) {
        try { return Integer.parseInt(s); } catch (Exception e) { return 0; }
    }

    private String safe(String s) {
        return s == null ? "" : s;
    }

    private String normalizeCategory(String s) {
        if (s == null) return "";
        s = s.trim();

        if (s.equalsIgnoreCase("Sports")) return "Sport";
        return s;
    }
}