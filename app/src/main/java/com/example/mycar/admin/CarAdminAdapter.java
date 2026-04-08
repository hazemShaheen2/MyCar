package com.example.mycar.admin;

import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.mycar.R;
import com.example.mycar.database.Car;

import java.util.ArrayList;
import java.util.List;

public class CarAdminAdapter extends RecyclerView.Adapter<CarAdminAdapter.CarVH> {

    public interface Listener {
        void onEdit(Car car);
        void onDelete(Car car);
    }

    private Listener listener;
    private final List<Car> list = new ArrayList<>();

    public void setListener(Listener listener) {
        this.listener = listener;
    }

    public void submitList(List<Car> cars) {
        list.clear();
        if (cars != null) list.addAll(cars);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public CarVH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_car_admin, parent, false);
        return new CarVH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull CarVH h, int position) {
        Car car = list.get(position);

        h.tvName.setText(car.getName());
        h.tvModel.setText("الموديل: " + car.getModel());
        h.tvPrice.setText("السعر اليومي: " + car.getPricePerDay() + " ₪");


        if (car.isAvailable()) {
            h.tvAvailability.setText("متاحة");
            h.tvAvailability.setBackgroundResource(R.drawable.bg_badge_available);
        } else {
            h.tvAvailability.setText("محجوزة");
            h.tvAvailability.setBackgroundResource(R.drawable.bg_badge_unavailable);
        }


        if (car.getImagePath() != null && !car.getImagePath().isEmpty()) {
            try {
                h.imgCar.setImageURI(Uri.parse(car.getImagePath()));
            } catch (Exception e) {
                h.imgCar.setImageResource(R.drawable.car);
            }
        } else {
            h.imgCar.setImageResource(R.drawable.car);
        }

        h.btnEdit.setOnClickListener(v -> {
            if (listener != null) listener.onEdit(car);
        });

        h.btnDelete.setOnClickListener(v -> {
            if (listener != null) listener.onDelete(car);
        });
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    static class CarVH extends RecyclerView.ViewHolder {

        ImageView imgCar, btnEdit, btnDelete;
        TextView tvName, tvModel, tvPrice, tvAvailability;

        public CarVH(@NonNull View itemView) {
            super(itemView);

            imgCar = itemView.findViewById(R.id.imgCar);
            btnEdit = itemView.findViewById(R.id.btnEdit);
            btnDelete = itemView.findViewById(R.id.btnDelete);

            tvName = itemView.findViewById(R.id.tvName);
            tvModel = itemView.findViewById(R.id.tvModel);
            tvPrice = itemView.findViewById(R.id.tvPrice);
            tvAvailability = itemView.findViewById(R.id.tvAvailability);
        }
    }
}