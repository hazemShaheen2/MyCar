package com.example.mycar;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;

public class OnBoardingAdapter extends FragmentStateAdapter {

    public OnBoardingAdapter(@NonNull FragmentActivity fa) {
        super(fa);
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        switch (position) {
            case 0: return new OnBoardingFragment(R.drawable.fragment_onbording1, "اختر سيارة", "نوفر لك تشكيلة واسعة من المركبات التي تلبي كل احتياجاتك");
            case 1: return new OnBoardingFragment(R.drawable.map111, "معك في اي مكان", "تابع تقدمك خطوة بخطوة");
            default:return new OnBoardingFragment(R.drawable.on_boarding3, "ابدأ الآن", "انضم إلينا اليوم");
        }
    }

    @Override
    public int getItemCount() {
        return 3;
    }
}