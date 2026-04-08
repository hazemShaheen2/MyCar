package com.example.mycar.ui.customer;

import android.net.Uri;
import android.text.format.DateFormat;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.mycar.R;
import com.example.mycar.database.BookingWithCar;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

public class MyBookingsAdapter extends RecyclerView.Adapter<MyBookingsAdapter.VH> {

    public interface Listener {
        void onOpenCar(int carId);
        void onCancelClick(BookingWithCar booking);
    }

    private final List<BookingWithCar> list = new ArrayList<>();
    private Listener listener;

    public void setListener(Listener l) { this.listener = l; }

    public void submit(List<BookingWithCar> data) {
        list.clear();
        if (data != null) list.addAll(data);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_booking, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        BookingWithCar b = list.get(position);

        String title = safe(b.carModel);
        if (b.carYear > 0) title += " " + b.carYear;
        h.tvCarTitle.setText(title);


        if (b.carImagePath != null && !b.carImagePath.trim().isEmpty()) {
            try { h.imgCar.setImageURI(Uri.parse(b.carImagePath)); }
            catch (Exception e) { h.imgCar.setImageResource(R.drawable.car); }
        } else {
            h.imgCar.setImageResource(R.drawable.car);
        }


        String from = formatDateTime(b.startDate);
        String to = formatDateTime(b.endDate);
        h.tvDates.setText(from + "  →  " + to);

        h.tvTotal.setText("الإجمالي: " + formatPrice(b.total) + " ₪");


        long now = System.currentTimeMillis();
        boolean cancelled = "CANCELLED".equalsIgnoreCase(safe(b.status));
        boolean active = !cancelled && now >= b.startDate && now < b.endDate;

        if (cancelled) {
            h.tvStatus.setText("ملغي");
            h.tvStatus.setBackgroundResource(R.drawable.bg_badge_unavailable);
            h.tvStatus.setTextColor(0xFFFFFFFF);
        } else if (active) {
            h.tvStatus.setText("نشط");
            h.tvStatus.setBackgroundResource(R.drawable.bg_badge_available);
            h.tvStatus.setTextColor(0xFF1B5E20);
        } else {
            h.tvStatus.setText("منتهي");
            h.tvStatus.setBackgroundResource(R.drawable.bg_circle_light);
            h.tvStatus.setTextColor(0xFF444444);
        }


        h.btnCancel.setVisibility(active ? View.VISIBLE : View.GONE);

        h.btnOpenCar.setOnClickListener(v -> {
            if (listener != null) listener.onOpenCar(b.carId);
        });

        h.btnCancel.setOnClickListener(v -> {
            if (listener != null) listener.onCancelClick(b);
        });
    }

    @Override
    public int getItemCount() { return list.size(); }

    static class VH extends RecyclerView.ViewHolder {
        ImageView imgCar;
        TextView tvCarTitle, tvStatus, tvDates, tvTotal;
        Button btnOpenCar, btnCancel;

        VH(@NonNull View itemView) {
            super(itemView);
            imgCar = itemView.findViewById(R.id.imgCar);
            tvCarTitle = itemView.findViewById(R.id.tvCarTitle);
            tvStatus = itemView.findViewById(R.id.tvStatus);
            tvDates = itemView.findViewById(R.id.tvDates);
            tvTotal = itemView.findViewById(R.id.tvTotal);
            btnOpenCar = itemView.findViewById(R.id.btnOpenCar);
            btnCancel = itemView.findViewById(R.id.btnCancel);
        }
    }

    private String formatDateTime(long millis) {
        Calendar c = Calendar.getInstance();
        c.setTimeInMillis(millis);
        return DateFormat.format("yyyy/MM/dd  hh:mm a", c).toString();
    }

    private String safe(String s) { return s == null ? "" : s; }

    private String formatPrice(double p) {
        if (p == (long) p) return String.valueOf((long) p);
        return String.valueOf(p);
    }
}