package com.example.mycar;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;

import com.example.mycar.ui.admin.AdminBookingsFragment;
import com.example.mycar.ui.admin.AdminCarsFragment;

public class AdminPagerAdapter extends FragmentStateAdapter {

    public AdminPagerAdapter(@NonNull FragmentActivity fragmentActivity) {
        super(fragmentActivity);
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        if (position == 0) return new AdminCarsFragment();
        return new AdminBookingsFragment();
    }

    @Override
    public int getItemCount() {
        return 2;
    }
}
