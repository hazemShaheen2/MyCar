package com.example.mycar.admin;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.mycar.R;
import com.example.mycar.database.AppViewModel;
import com.example.mycar.database.Car;
import com.google.android.material.textfield.MaterialAutoCompleteTextView;

public class AddEditCarActivity extends AppCompatActivity {

    private AppViewModel viewModel;

    private EditText etName, etModel, etYear, etPrice, etSeats, etDescription;
    private MaterialAutoCompleteTextView etCategory, etTransmission, etFuel;
    private TextView tvTitle;
    private Button btnSave, btnPickImage;
    private ImageView imgPreview;

    private boolean isEditMode = false;
    private int carId = -1;

    private Car currentCar = null;

    private String selectedImagePath = null;


    private final ActivityResultLauncher<String[]> pickImageLauncher =
            registerForActivityResult(new ActivityResultContracts.OpenDocument(), uri -> {
                if (uri != null) {
                    try {
                        getContentResolver().takePersistableUriPermission(
                                uri,
                                Intent.FLAG_GRANT_READ_URI_PERMISSION
                        );
                    } catch (Exception ignored) {}

                    selectedImagePath = uri.toString();
                    imgPreview.setImageURI(uri);
                }
            });

    // ===================================================

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit_car);

        viewModel = new ViewModelProvider(this).get(AppViewModel.class);

        initViews();
        setupDropdowns();

        btnPickImage.setOnClickListener(v -> pickImage());

        carId = getIntent().getIntExtra("carId", -1);

        if (carId != -1) {
            isEditMode = true;
            tvTitle.setText("تعديل سيارة");
            btnSave.setText("تحديث");


            viewModel.getCarByIdLive(carId).observe(this, car -> {
                if (car != null) {
                    currentCar = car;
                    fillData(car);
                }
            });

        } else {
            isEditMode = false;
            tvTitle.setText("إضافة سيارة");
            btnSave.setText("حفظ");
            imgPreview.setImageResource(R.drawable.ic_image_placeholder);
        }

        btnSave.setOnClickListener(v -> saveCar());
    }

    // ================== Init ==================

    private void initViews() {
        tvTitle = findViewById(R.id.tvTitle);
        btnSave = findViewById(R.id.btnSave);

        etName = findViewById(R.id.etName);
        etModel = findViewById(R.id.etModel);
        etYear = findViewById(R.id.etYear);
        etPrice = findViewById(R.id.etPrice);
        etSeats = findViewById(R.id.etSeats);

        etCategory = findViewById(R.id.etCategory);
        etTransmission = findViewById(R.id.etTransmission);
        etFuel = findViewById(R.id.etFuel);

        etDescription = findViewById(R.id.etDescription);

        imgPreview = findViewById(R.id.imgPreview);
        btnPickImage = findViewById(R.id.btnPickImage);
    }

    private void setupDropdowns() {
        setupDropdown(etCategory, R.array.car_categories);
        setupDropdown(etTransmission, R.array.car_transmission);
        setupDropdown(etFuel, R.array.car_fuel);
    }

    private void setupDropdown(MaterialAutoCompleteTextView view, int arrayRes) {
        String[] items = getResources().getStringArray(arrayRes);
        ArrayAdapter<String> adapter =
                new ArrayAdapter<>(this,
                        android.R.layout.simple_list_item_1,
                        items);
        view.setAdapter(adapter);
    }

    // ================== Fill Data ==================

    private void fillData(Car car) {
        etName.setText(car.getName());
        etModel.setText(car.getModel());
        etYear.setText(String.valueOf(car.getYear()));
        etPrice.setText(String.valueOf(car.getPricePerDay()));
        etSeats.setText(String.valueOf(car.getSeats()));

        etCategory.setText(car.getCategory(), false);
        etTransmission.setText(car.getTransmission(), false);
        etFuel.setText(car.getFuelType(), false);

        etDescription.setText(car.getDescription());

        selectedImagePath = car.getImagePath();

        if (car.getImagePath() != null && !car.getImagePath().isEmpty()) {
            try {
                imgPreview.setImageURI(Uri.parse(car.getImagePath()));
            } catch (Exception e) {
                imgPreview.setImageResource(R.drawable.ic_image_placeholder);
            }
        } else {
            imgPreview.setImageResource(R.drawable.ic_image_placeholder);
        }
    }

    // ================== Save ==================

    private void saveCar() {

        String name = etName.getText().toString().trim();
        String model = etModel.getText().toString().trim();
        String category = etCategory.getText().toString().trim();
        String transmission = etTransmission.getText().toString().trim();
        String fuel = etFuel.getText().toString().trim();
        String description = etDescription.getText().toString().trim();

        if (name.isEmpty() || model.isEmpty() || category.isEmpty()
                || transmission.isEmpty() || fuel.isEmpty()) {
            Toast.makeText(this, "أكمل الحقول الأساسية", Toast.LENGTH_SHORT).show();
            return;
        }

        int year = parseIntSafe(etYear.getText().toString().trim());
        double price = parseDoubleSafe(etPrice.getText().toString().trim());
        int seats = parseIntSafe(etSeats.getText().toString().trim());

        if (!isEditMode) {

            Car car = new Car(
                    name, model, category,
                    year, price, seats,
                    transmission, fuel,
                    description,
                    selectedImagePath
            );

            car.setAvailable(true);

            viewModel.insertCar(car);

            Toast.makeText(this, "تمت الإضافة بنجاح", Toast.LENGTH_SHORT).show();

        } else {

            if (currentCar == null) return;

            currentCar.setName(name);
            currentCar.setModel(model);
            currentCar.setCategory(category);
            currentCar.setYear(year);
            currentCar.setPricePerDay(price);
            currentCar.setSeats(seats);
            currentCar.setTransmission(transmission);
            currentCar.setFuelType(fuel);
            currentCar.setDescription(description);
            currentCar.setImagePath(selectedImagePath);

            viewModel.updateCar(currentCar);

            Toast.makeText(this, "تم التحديث بنجاح", Toast.LENGTH_SHORT).show();
        }

        finish();
    }



    private int parseIntSafe(String s) {
        try { return Integer.parseInt(s); }
        catch (Exception e) { return 0; }
    }

    private double parseDoubleSafe(String s) {
        try { return Double.parseDouble(s); }
        catch (Exception e) { return 0; }
    }

    private void pickImage() {
        pickImageLauncher.launch(new String[]{"image/*"});
    }
}