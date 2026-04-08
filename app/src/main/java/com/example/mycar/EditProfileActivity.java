package com.example.mycar;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.mycar.R;
import com.example.mycar.database.AppViewModel;
import com.example.mycar.database.User;

public class EditProfileActivity extends AppCompatActivity {

    private AppViewModel viewModel;

    private EditText etUsername, etEmail, etPhone, etNationalId, etCity;
    private ImageView imgPreview;

    private int userId;
    private User currentUser;

    private String selectedPhotoPath = null;

    private final ActivityResultLauncher<String[]> pickImageLauncher =
            registerForActivityResult(new ActivityResultContracts.OpenDocument(), uri -> {
                if (uri != null) {
                    try {
                        getContentResolver().takePersistableUriPermission(
                                uri,
                                Intent.FLAG_GRANT_READ_URI_PERMISSION
                        );
                    } catch (Exception ignored) {}

                    selectedPhotoPath = uri.toString();
                    imgPreview.setImageURI(uri);
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_profile);

        viewModel = new ViewModelProvider(this).get(AppViewModel.class);

        userId = getIntent().getIntExtra("userId", -1);
        if (userId == -1) {
            finish();
            return;
        }

        etUsername = findViewById(R.id.etUsername);
        etEmail = findViewById(R.id.etEmail);
        etPhone = findViewById(R.id.etPhone);
        etNationalId = findViewById(R.id.etNationalId);
        etCity = findViewById(R.id.etCity);
        imgPreview = findViewById(R.id.imgPreview);

        findViewById(R.id.btnPickImage).setOnClickListener(v -> pickImageLauncher.launch(new String[]{"image/*"}));
        findViewById(R.id.btnSave).setOnClickListener(v -> save());


        viewModel.getUserByIdLive(userId).observe(this, user -> {
            if (user == null) return;
            currentUser = user;

            etUsername.setText(user.getUsername());
            etEmail.setText(user.getEmail());
            etPhone.setText(user.getPhone());
            etNationalId.setText(user.getNationalId());
            etCity.setText(user.getCity());

            selectedPhotoPath = user.getPhotoPath();

            if (selectedPhotoPath != null && !selectedPhotoPath.isEmpty()) {
                try {
                    imgPreview.setImageURI(Uri.parse(selectedPhotoPath));
                } catch (Exception e) {
                    imgPreview.setImageResource(R.drawable.ic_user);
                }
            } else {
                imgPreview.setImageResource(R.drawable.ic_user);
            }
        });
    }

    private void save() {
        if (currentUser == null) return;

        String username = etUsername.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String phone = etPhone.getText().toString().trim();
        String nationalId = etNationalId.getText().toString().trim();
        String city = etCity.getText().toString().trim();

        if (username.isEmpty() || email.isEmpty() || phone.isEmpty() || nationalId.isEmpty() || city.isEmpty()) {
            Toast.makeText(this, "أكمل جميع الحقول", Toast.LENGTH_SHORT).show();
            return;
        }


        currentUser.setUsername(username);
        currentUser.setEmail(email);
        currentUser.setPhone(phone);
        currentUser.setNationalId(nationalId);
        currentUser.setCity(city);
        currentUser.setPhotoPath(selectedPhotoPath);

        viewModel.updateUser(currentUser);

        Toast.makeText(this, "تم تحديث البيانات", Toast.LENGTH_SHORT).show();
        finish();
    }
}
