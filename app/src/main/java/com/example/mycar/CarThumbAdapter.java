package com.example.mycar;

import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class CarThumbAdapter extends RecyclerView.Adapter<CarThumbAdapter.VH> {

    public interface Listener {
        void onClick(int position);
    }

    private final List<String> images = new ArrayList<>();
    private Listener listener;
    private int selected = 0;

    public void setListener(Listener listener) {
        this.listener = listener;
    }

    public void submit(List<String> list) {
        images.clear();
        if (list != null) images.addAll(list);
        notifyDataSetChanged();
    }

    public void setSelected(int position) {
        selected = Math.max(0, position);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_car_thumb, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        String path = images.get(position);

        if (path == null || path.trim().isEmpty()) {
            h.img.setImageResource(R.drawable.car);
        } else {
            try {
                h.img.setImageURI(Uri.parse(path));
            } catch (Exception e) {
                h.img.setImageResource(R.drawable.car);
            }
        }


        h.itemView.setAlpha(position == selected ? 1f : 0.55f);
        h.itemView.setScaleX(position == selected ? 1.0f : 0.95f);
        h.itemView.setScaleY(position == selected ? 1.0f : 0.95f);

        h.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onClick(position);
        });
    }

    @Override
    public int getItemCount() {
        return images.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        ImageView img;
        VH(@NonNull View itemView) {
            super(itemView);
            img = itemView.findViewById(R.id.imgThumb);
        }
    }
}