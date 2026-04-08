package com.example.mycar;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;


import com.example.mycar.R;
import com.example.mycar.admin.AddEditCarActivity;




public class AdminHomeFragment extends Fragment {

    public AdminHomeFragment() {}

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_admin_home, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);


        view.findViewById(R.id.cardAddCar).setOnClickListener(v ->
                startActivity(new Intent(requireContext(), AddEditCarActivity.class))
        );


        view.findViewById(R.id.cardManageCars).setOnClickListener(v ->
                startActivity(new Intent(requireContext(), ManageCarsActivity.class))
        );


        view.findViewById(R.id.cardBookings).setOnClickListener(v -> {

        });
    }
}
