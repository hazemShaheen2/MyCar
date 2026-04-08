package com.example.mycar.ui.customer;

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

import com.example.mycar.DetailsCarActivity;
import com.example.mycar.R;
import com.example.mycar.SessionManager;
import com.example.mycar.database.AppViewModel;
import com.example.mycar.database.Car;
import com.google.android.material.snackbar.Snackbar;

import java.util.ArrayList;
import java.util.List;

public class FavoritesFragment   extends Fragment {

    private AppViewModel viewModel;
    private CarCustomerAdapter adapter;

    private androidx.recyclerview.widget.RecyclerView rvFav;
    private View emptyView;
    private View progress;

    private int userId = -1;


    private final List<Car> favCache = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_favorites, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View v, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(v, savedInstanceState);

        viewModel = new ViewModelProvider(requireActivity()).get(AppViewModel.class);

        rvFav = v.findViewById(R.id.rvFavorites);
        emptyView = v.findViewById(R.id.emptyView);
        progress = v.findViewById(R.id.progress);

        // Session
        SessionManager sm = new SessionManager(requireContext());
        userId = sm.getUserId();
        if (userId == -1) {
            showLoading(false);
            showEmpty(true);
            Snackbar.make(v, "سجّل الدخول لعرض المفضلة", Snackbar.LENGTH_LONG).show();
            return;
        }


        adapter = new CarCustomerAdapter();
        rvFav.setLayoutManager(new LinearLayoutManager(requireContext()));
        rvFav.setAdapter(adapter);

        adapter.setListener(new CarCustomerAdapter.Listener() {
            @Override
            public void onOpenDetails(Car car) {
                Intent i = new Intent(requireContext(), DetailsCarActivity.class);
                i.putExtra(DetailsCarActivity.EXTRA_CAR_ID, car.getId());
                startActivity(i);
            }

            @Override
            public void onBook(Car car) {

                Intent i = new Intent(requireContext(), DetailsCarActivity.class);
                i.putExtra(DetailsCarActivity.EXTRA_CAR_ID, car.getId());
                startActivity(i);
            }

            @Override
            public void onToggleFavorite(Car car, boolean willBeFavorite) {

                if (userId == -1) return;

                if (willBeFavorite) {
                    viewModel.addToFavorites(userId, car.getId());
                } else {
                    viewModel.removeFromFavorites(userId, car.getId());
                }
            }

            @Override
            public void onShare(Car car) {
                String text = (car == null) ? "" : (safe(car.getName()) + " - " + safe(car.getModel()));
                Intent share = new Intent(Intent.ACTION_SEND);
                share.setType("text/plain");
                share.putExtra(Intent.EXTRA_TEXT, text);
                startActivity(Intent.createChooser(share, "مشاركة"));
            }
        });


        viewModel.getFavoriteCarIds(userId).observe(getViewLifecycleOwner(), ids -> {
            adapter.setFavoriteIds(ids);
        });


        showLoading(true);
        viewModel.getFavoriteCars(userId).observe(getViewLifecycleOwner(), cars -> {
            showLoading(false);

            favCache.clear();
            if (cars != null) favCache.addAll(cars);

            adapter.submitList(new ArrayList<>(favCache));
            showEmpty(favCache.isEmpty());
        });
    }

    private void showLoading(boolean show) {
        if (progress != null) progress.setVisibility(show ? View.VISIBLE : View.GONE);
    }

    private void showEmpty(boolean show) {
        if (emptyView != null) emptyView.setVisibility(show ? View.VISIBLE : View.GONE);
        if (rvFav != null) rvFav.setVisibility(show ? View.GONE : View.VISIBLE);
    }

    private String safe(String s) {
        return s == null ? "" : s;
    }
}