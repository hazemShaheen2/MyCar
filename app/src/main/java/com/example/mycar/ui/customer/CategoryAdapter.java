package com.example.mycar.ui.customer;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.mycar.R;

import java.util.ArrayList;
import java.util.List;

public class CategoryAdapter extends RecyclerView.Adapter<CategoryAdapter.VH> {

    public interface Listener { void onCategoryClick(String category); }

    private final List<String> list = new ArrayList<>();
    private Listener listener;

    public void setListener(Listener l) { listener = l; }

    public void submit(List<String> categories) {
        list.clear();
        if (categories != null) list.addAll(categories);
        notifyDataSetChanged();
    }

    @NonNull @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_category, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        String cat = list.get(position);
        h.tv.setText(cat);
        h.itemView.setOnClickListener(v -> { if (listener != null) listener.onCategoryClick(cat); });
    }

    @Override public int getItemCount() { return list.size(); }

    static class VH extends RecyclerView.ViewHolder {
        TextView tv;
        VH(@NonNull View itemView) {
            super(itemView);
            tv = itemView.findViewById(R.id.tvCategory);
        }
    }
}