package com.example.mycar.ui.customer;

import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.mycar.R;

import java.util.ArrayList;
import java.util.List;

public class CarImagesAdapter extends RecyclerView.Adapter<CarImagesAdapter.VH> {

    private final List<String> images = new ArrayList<>();

    public void submit(List<String> list) {
        images.clear();
        if (list != null) images.addAll(list);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_car_image, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        String path = images.get(position);
        if (path != null && !path.isEmpty()) {
            try {
                h.image.setImageURI(Uri.parse(path));
            } catch (Exception e) {
                h.image.setImageResource(R.drawable.car);
            }
        } else {
            h.image.setImageResource(R.drawable.car);
        }
    }

    @Override
    public int getItemCount() {
        return images.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        ImageView image;
        VH(@NonNull View itemView) {
            super(itemView);
            image = itemView.findViewById(R.id.img);
        }
    }
}