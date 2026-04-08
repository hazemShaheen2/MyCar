package com.example.mycar.ui.customer;

import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.mycar.R;
import com.example.mycar.database.Car;

import java.util.ArrayList;
import java.util.List;

public class FeaturedCarsAdapter extends RecyclerView.Adapter<FeaturedCarsAdapter.VH> {

    private final List<Car> list = new ArrayList<>();

    public void submit(List<Car> cars) {
        list.clear();
        if (cars != null) list.addAll(cars);
        notifyDataSetChanged();
    }

    @NonNull @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_featured_car, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        Car car = list.get(position);

        if (car.getImagePath() != null && !car.getImagePath().isEmpty()) {
            try { h.img.setImageURI(Uri.parse(car.getImagePath())); }
            catch (Exception e) { h.img.setImageResource(R.drawable.car); }
        } else {
            h.img.setImageResource(R.drawable.car);
        }
    }

    @Override public int getItemCount() { return list.size(); }

    static class VH extends RecyclerView.ViewHolder {
        ImageView img;
        VH(@NonNull View itemView) {
            super(itemView);
            img = itemView.findViewById(R.id.imgFeatured);
        }
    }
}