package com.example.mycar;

import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.mycar.R;
import com.example.mycar.admin.AddEditCarActivity;
import com.example.mycar.database.Car;
import com.example.mycar.database.AppViewModel;

import java.util.ArrayList;
import java.util.List;

public class AdminCarsAdapter extends RecyclerView.Adapter<AdminCarsAdapter.VH> {

    private final Context context;
    private final AppViewModel viewModel;

    private final List<Car> list = new ArrayList<>();

    public AdminCarsAdapter(Context context, AppViewModel viewModel) {
        this.context = context;
        this.viewModel = viewModel;
    }

    public void submitList(List<Car> newList) {
        list.clear();
        if (newList != null) list.addAll(newList);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(context).inflate(R.layout.item_admin_car, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        Car car = list.get(position);

        h.tvName.setText(car.getName());
        h.tvInfo.setText(car.getCategory() + " • " + car.getModel() + " • " + car.getPricePerDay() + " / يوم");


        h.btnEdit.setOnClickListener(v -> {
            Intent i = new Intent(context, AddEditCarActivity.class);
            i.putExtra("mode", "edit");
            i.putExtra("carId", car.getId());
            i.putExtra("name", car.getName());
            i.putExtra("model", car.getModel());
            i.putExtra("category", car.getCategory());
            i.putExtra("year", car.getYear());
            i.putExtra("price", car.getPricePerDay());
            i.putExtra("seats", car.getSeats());
            i.putExtra("transmission", car.getTransmission());
            i.putExtra("fuel", car.getFuelType());


            i.putExtra("description", car.getDescription());
            i.putExtra("imagePath", car.getImagePath());
            i.putExtra("isAvailable", car.isAvailable());

            context.startActivity(i);
        });


        h.btnDelete.setOnClickListener(v -> showDeleteDialog(car));
    }

    private void showDeleteDialog(Car car) {
        new AlertDialog.Builder(context)
                .setTitle("تأكيد الحذف")
                .setMessage("هل أنت متأكد أنك تريد حذف السيارة: " + car.getName() + " ؟")
                .setIcon(R.drawable.ic_launcher)
                .setPositiveButton("نعم، احذف", (dialog, which) -> viewModel.deleteCar(car))
                .setNegativeButton("إلغاء", (dialog, which) -> dialog.dismiss())
                .show();
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        TextView tvName, tvInfo;
        ImageButton btnDelete, btnEdit;

        VH(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvName);
            tvInfo = itemView.findViewById(R.id.tvInfo);
            btnDelete = itemView.findViewById(R.id.btnDelete);
            btnEdit = itemView.findViewById(R.id.btnEdit);
        }
    }
}
