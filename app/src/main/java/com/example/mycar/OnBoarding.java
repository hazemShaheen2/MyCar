package com.example.mycar;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.ProgressBar;

import androidx.appcompat.app.AppCompatActivity;
import androidx.viewpager2.widget.ViewPager2;

import com.tbuonomo.viewpagerdotsindicator.DotsIndicator;

public class OnBoarding extends AppCompatActivity {

    private ViewPager2 viewPager;
    private OnBoardingAdapter adapter;

    private ProgressBar progressCircular;
    private ImageView btnArrow;

    private final int TOTAL_PAGES = 3;
    private final int PROGRESS_STEP = 100 / TOTAL_PAGES;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_on_boarding);


        viewPager = findViewById(R.id.viewPager);
        progressCircular = findViewById(R.id.progressCircular);
        btnArrow = findViewById(R.id.btnArrow);

        // Adapter
        adapter = new OnBoardingAdapter(this);
        viewPager.setAdapter(adapter);

        // Dots
        DotsIndicator dotsIndicator = findViewById(R.id.dotsIndicator);
        dotsIndicator.setViewPager2(viewPager);


        viewPager.setPageTransformer(new DepthPageTransformer());


        progressCircular.setProgress(PROGRESS_STEP);


        btnArrow.setOnClickListener(v -> {
            int currentPage = viewPager.getCurrentItem();

            if (currentPage < TOTAL_PAGES - 1) {
                viewPager.setCurrentItem(currentPage + 1);
            } else {
                startActivity(new Intent(OnBoarding.this, LoginActivity.class));
                finish();
            }
        });


        viewPager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                progressCircular.setProgress((position + 1) * PROGRESS_STEP);
            }
        });
    }
}
