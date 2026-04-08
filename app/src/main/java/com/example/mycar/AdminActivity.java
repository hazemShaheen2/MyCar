package com.example.mycar;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.fragment.app.Fragment;


import com.example.mycar.AdminProfileFragment;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.navigation.NavigationView;

public class AdminActivity extends AppCompatActivity {

    private DrawerLayout drawerLayout;
    private NavigationView navView;
    private MaterialToolbar toolbar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin);

        drawerLayout = findViewById(R.id.drawerLayout);
        navView = findViewById(R.id.navigationView);
        toolbar = findViewById(R.id.toolbar);

        setSupportActionBar(toolbar);

        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(
                this, drawerLayout, toolbar,
                R.string.app_name, R.string.app_name
        );
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();


        if (savedInstanceState == null) {
            openFragment(new AdminHomeFragment(), "لوحة تحكم الأدمن");
            navView.setCheckedItem(R.id.nav_admin_home);
        }

        navView.setNavigationItemSelectedListener(item -> {
            int id = item.getItemId();

            if (id == R.id.nav_admin_home) {
                openFragment(new AdminHomeFragment(), "لوحة تحكم الأدمن");
            } else if (id == R.id.nav_profile) {
                openFragment(new AdminProfileFragment(), "الملف الشخصي");
            } else if (id == R.id.nav_settings) {
                openFragment(new AdminSettingsFragment(), "الإعدادات");
            } else if (id == R.id.nav_logout) {
                showLogoutDialog();

            }

            drawerLayout.closeDrawer(GravityCompat.START);
            return true;
        });
    }

    private void openFragment(Fragment fragment, String title) {
        toolbar.setTitle(title);
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragmentContainerAdmin, fragment)
                .commit();
    }
    private void showLogoutDialog() {
        new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("تسجيل الخروج")
                .setMessage("هل تريد تسجيل الخروج من الحساب؟")
                .setPositiveButton("نعم", (d, w) -> {
                    new SessionManager(this).clear();
                    startActivity(new Intent(this, LoginActivity.class));
                    finish();
                })
                .setNegativeButton("إلغاء", (d, w) -> d.dismiss())
                .show();
    }

}
