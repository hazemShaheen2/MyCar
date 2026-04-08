
package com.example.mycar.ui.customer;

import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.mycar.R;
import com.example.mycar.database.Car;

import java.util.ArrayList;
import java.util.List;

public class CarsAdapter extends RecyclerView.Adapter<CarsAdapter.CarVH> {

    public interface Listener {
        void onOpenDetails(Car car);
        void onBook(Car car);
        void onToggleFavorite(Car car);
        void onShare(Car car);
    }

    private final List<Car> list = new ArrayList<>();
    private Listener listener;

    public void setListener(Listener listener) {
        this.listener = listener;
    }

    public void submit(List<Car> cars) {
        list.clear();
        if (cars != null) list.addAll(cars);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public CarVH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_car_customer, parent, false);
        return new CarVH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull CarVH h, int position) {
        Car car = list.get(position);
        if (car == null) return;


        h.tvBrandSmall.setText(safe(car.getName()));


        String title = safe(car.getModel());
        if (car.getYear() > 0) title += " " + car.getYear();
        h.tvTitle.setText(title);

        h.tvPrice.setText(formatPrice(car.getPricePerDay()) + " ₪");


        bindImage(h.imgCar, car.getImagePath());

        bindAvailability(h, car);

        h.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onOpenDetails(car);
        });

        h.btnBook.setOnClickListener(v -> {
            if (listener != null && car.isAvailable()) {
                listener.onBook(car);
            }
        });

        h.btnFav.setOnClickListener(v -> {
            if (listener != null) listener.onToggleFavorite(car);
        });

        h.btnShare.setOnClickListener(v -> {
            if (listener != null) listener.onShare(car);
        });
    }

    private void bindAvailability(@NonNull CarVH h, @NonNull Car car) {
        if (car.isAvailable()) {
            h.tvStatus.setText("متاحة");
            h.tvStatus.setBackgroundResource(R.drawable.bg_badge_available);

            h.btnBook.setEnabled(true);
            h.btnBook.setAlpha(1f);
            h.btnBook.setText("احجز السيارة");
        } else {
            h.tvStatus.setText("محجوزة");
            h.tvStatus.setBackgroundResource(R.drawable.bg_badge_unavailable);

            h.btnBook.setEnabled(false);
            h.btnBook.setAlpha(0.6f);
            h.btnBook.setText("غير متاحة");
        }
    }

    private void bindImage(ImageView img, String imagePath) {
        if (imagePath != null && !imagePath.trim().isEmpty()) {
            try {
                img.setImageURI(Uri.parse(imagePath.trim()));
                return;
            } catch (Exception ignored) { }
        }
        img.setImageResource(R.drawable.car);
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    static class CarVH extends RecyclerView.ViewHolder {
        ImageView imgCar, btnFav, btnShare;
        TextView tvBrandSmall, tvTitle, tvPrice, tvStatus;
        Button btnBook;

        CarVH(@NonNull View itemView) {
            super(itemView);
            imgCar = itemView.findViewById(R.id.imgCar);
            btnFav = itemView.findViewById(R.id.btnFav);
            btnShare = itemView.findViewById(R.id.btnShare);

            tvBrandSmall = itemView.findViewById(R.id.tvBrandSmall);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvPrice = itemView.findViewById(R.id.tvPrice);

            tvStatus = itemView.findViewById(R.id.tvStatus);
            btnBook = itemView.findViewById(R.id.btnBook);
        }
    }

    private String safe(String s) {
        return s == null ? "" : s;
    }

    private String formatPrice(double p) {
        if (p == (long) p) return String.valueOf((long) p);
        return String.valueOf(p);
    }
}