package com.example.mycar;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.example.mycar.ui.customer.BookingsFragment;
import com.example.mycar.ui.customer.FavoritesFragment;
import com.example.mycar.ui.customer.HomeFragment;
import com.example.mycar.ui.customer.ProfileFragment;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class MainActivity extends AppCompatActivity {

    private BottomNavigationView bottomNav;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        bottomNav = findViewById(R.id.bottomNav);

        if (savedInstanceState == null) {
            open(new HomeFragment());
            bottomNav.setSelectedItemId(R.id.nav_home);
        }

        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_home) open(new HomeFragment());
            else if (id == R.id.nav_fav) open(new FavoritesFragment());
            else if (id == R.id.nav_bookings) open(new BookingsFragment());
            else if (id == R.id.nav_profile) open(new ProfileFragment());
            return true;
        });
    }

    private void open(Fragment f) {
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.mainContainer, f)
                .commit();
    }
}