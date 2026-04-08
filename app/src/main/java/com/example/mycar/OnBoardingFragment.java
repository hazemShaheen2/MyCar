package com.example.mycar;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

public class OnBoardingFragment extends Fragment {

    private int image;
    private String title, desc;

    public OnBoardingFragment(int image, String title, String desc) {
        this.image = image;
        this.title = title;
        this.desc = desc;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_on_boarding, container, false);

        ((ImageView) view.findViewById(R.id.image)).setImageResource(image);
        ((TextView) view.findViewById(R.id.title)).setText(title);
        ((TextView) view.findViewById(R.id.desc)).setText(desc);

        return view;
    }
}