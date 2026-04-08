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
import java.util.HashSet;
import java.util.List;

public class CarCustomerAdapter extends RecyclerView.Adapter<CarCustomerAdapter.CarVH> {

    public interface Listener {
        void onOpenDetails(Car car);
        void onBook(Car car);


        void onToggleFavorite(Car car, boolean willBeFavorite);

        void onShare(Car car);
    }

    private final List<Car> list = new ArrayList<>();
    private final HashSet<Integer> favIds = new HashSet<>();
    private Listener listener;

    public void setListener(Listener listener) {
        this.listener = listener;
    }

    public void submitList(List<Car> cars) {
        list.clear();
        if (cars != null) list.addAll(cars);
        notifyDataSetChanged();
    }


    public void setFavoriteIds(List<Integer> ids) {
        favIds.clear();
        if (ids != null) favIds.addAll(ids);
        notifyDataSetChanged();
    }

    private boolean isFav(int carId) {
        return favIds.contains(carId);
    }
    public boolean isFavoriteLocal(int carId){
        return favIds.contains(carId);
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

        // Brand small
        h.tvBrandSmall.setText(safe(car.getName()));

        // Title: model + year
        String title = safe(car.getModel());
        if (car.getYear() > 0) title += " " + car.getYear();
        h.tvTitle.setText(title);

        // Price
        h.tvPrice.setText(String.format("%s ₪", formatPrice(car.getPricePerDay())));

        // Image
        if (car.getImagePath() != null && !car.getImagePath().trim().isEmpty()) {
            try {
                h.imgCar.setImageURI(Uri.parse(car.getImagePath().trim()));
            } catch (Exception e) {
                h.imgCar.setImageResource(R.drawable.car);
            }
        } else {
            h.imgCar.setImageResource(R.drawable.car);
        }

        // ✅ Status badge + Book button state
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

        // ✅ Favorite UI
        boolean fav = isFav(car.getId());
        h.btnFav.setImageResource(fav ? R.drawable.ic_favorite_filled : R.drawable.ic_favorite);

        // Open details
        h.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onOpenDetails(car);
        });

        // Book
        h.btnBook.setOnClickListener(v -> {
            if (!car.isAvailable()) return;
            if (listener != null) listener.onBook(car);
        });

        // ✅ Toggle favorite (UI instant + DB via listener)
        h.btnFav.setOnClickListener(v -> {
            int id = car.getId();
            boolean willBeFavorite;

            if (favIds.contains(id)) {
                favIds.remove(id);
                h.btnFav.setImageResource(R.drawable.ic_favorite);
                willBeFavorite = false;
            } else {
                favIds.add(id);
                h.btnFav.setImageResource(R.drawable.ic_favorite);
                willBeFavorite = true;
            }

            if (listener != null) listener.onToggleFavorite(car, willBeFavorite);
        });

        // Share
        h.btnShare.setOnClickListener(v -> {
            if (listener != null) listener.onShare(car);
        });
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    static class CarVH extends RecyclerView.ViewHolder {

        ImageView imgCar, btnFav, btnShare;
        TextView tvBrandSmall, tvTitle, tvStatus, tvPrice;
        Button btnBook;

        CarVH(@NonNull View itemView) {
            super(itemView);

            imgCar = itemView.findViewById(R.id.imgCar);
            btnFav = itemView.findViewById(R.id.btnFav);
            btnShare = itemView.findViewById(R.id.btnShare);

            tvBrandSmall = itemView.findViewById(R.id.tvBrandSmall);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvStatus = itemView.findViewById(R.id.tvStatus);
            tvPrice = itemView.findViewById(R.id.tvPrice);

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