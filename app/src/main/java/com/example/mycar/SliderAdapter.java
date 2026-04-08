package com.example.mycar;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.mycar.R;

public class SliderAdapter extends RecyclerView.Adapter<SliderAdapter.SliderVH> {

    private final Context context;


    private final int[] slides = {
            R.drawable.car_baackground,
            R.drawable.ic_launcher,
            R.drawable.ic_user
    };

    public SliderAdapter(Context context) {
        this.context = context;
    }

    @NonNull
    @Override
    public SliderVH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(context).inflate(R.layout.item_slider, parent, false);
        return new SliderVH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull SliderVH holder, int position) {
        holder.imgSlide.setImageResource(slides[position]);
    }

    @Override
    public int getItemCount() {
        return slides.length;
    }

    static class SliderVH extends RecyclerView.ViewHolder {
        ImageView imgSlide;

        public SliderVH(@NonNull View itemView) {
            super(itemView);
            imgSlide = itemView.findViewById(R.id.imgSlide);
        }
    }
}
