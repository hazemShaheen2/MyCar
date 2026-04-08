package com.example.mycar;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.mycar.LoginActivity;
import com.example.mycar.database.AppViewModel;
import com.example.mycar.database.User;
import com.example.mycar.databinding.ActivityRegisterBinding;

public class RegisterActivity extends AppCompatActivity {

    private ActivityRegisterBinding binding;
    private AppViewModel viewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityRegisterBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        viewModel = new ViewModelProvider(this).get(AppViewModel.class);

        binding.btnRegister.setOnClickListener(v -> {
            String username = binding.etUsername.getText().toString().trim();
            String phone = binding.etPhone.getText().toString().trim();
            String email = binding.etEmail.getText().toString().trim();
            String nationalId = binding.etNationalId.getText().toString().trim();
            String password = binding.etPassword.getText().toString().trim();
            String city = binding.etCity.getText().toString().trim();

            if (username.isEmpty() || phone.isEmpty() || email.isEmpty() ||
                    nationalId.isEmpty() || password.isEmpty() || city.isEmpty()) {
                Toast.makeText(this, "أكمل جميع الحقول", Toast.LENGTH_SHORT).show();
                return;
            }

            if (!binding.checkTerms.isChecked()) {
                Toast.makeText(this, "يجب الموافقة على الشروط", Toast.LENGTH_SHORT).show();
                return;
            }


            viewModel.emailExists(email).observe(this, existsEmail -> {
                if (Boolean.TRUE.equals(existsEmail)) {
                    Toast.makeText(this, "البريد مستخدم مسبقًا", Toast.LENGTH_SHORT).show();
                    return;
                }


                viewModel.nationalIdExists(nationalId).observe(this, existsId -> {
                    if (Boolean.TRUE.equals(existsId)) {
                        Toast.makeText(this, "رقم الهوية مستخدم مسبقًا", Toast.LENGTH_SHORT).show();
                        return;
                    }


                    User user = new User();
                    user.setUsername(username);
                    user.setPhone(phone);
                    user.setEmail(email);
                    user.setNationalId(nationalId);
                    user.setPassword(password);
                    user.setCity(city);
                    user.setRole("customer");

                    viewModel.insertUser(user);

                    Toast.makeText(this, "تم إنشاء الحساب بنجاح", Toast.LENGTH_SHORT).show();
                    startActivity(new Intent(this, LoginActivity.class));
                    finish();
                });
            });
        });

        binding.tvLogin.setOnClickListener(v -> {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
        });
    }
}
