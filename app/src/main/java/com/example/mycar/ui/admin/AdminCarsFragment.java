package com.example.mycar.ui.admin;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.mycar.AdminCarsAdapter;
import com.example.mycar.R;
import com.example.mycar.admin.AddEditCarActivity;
import com.example.mycar.ui.admin.AdminCarsFragment;
import com.example.mycar.database.AppViewModel;

public class AdminCarsFragment extends Fragment {

    private AppViewModel viewModel;
    private AdminCarsAdapter adapter;

    public AdminCarsFragment() {}

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_admin_cars, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(requireActivity()).get(AppViewModel.class);

        RecyclerView rv = view.findViewById(R.id.rvCars);
        rv.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new AdminCarsAdapter(requireContext(), viewModel);
        rv.setAdapter(adapter);

        view.findViewById(R.id.btnAddCar).setOnClickListener(v ->
                startActivity(new Intent(requireContext(), AddEditCarActivity.class))
        );

        viewModel.getAllCars().observe(getViewLifecycleOwner(), cars -> adapter.submitList(cars));
    }
}
