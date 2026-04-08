package com.example.mycar;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.mycar.R;
import com.example.mycar.admin.AddEditCarActivity;
import com.example.mycar.admin.CarAdminAdapter;
import com.example.mycar.database.AppViewModel;
import com.example.mycar.database.Car;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

public class ManageCarsActivity extends AppCompatActivity {

    private AppViewModel viewModel;
    private CarAdminAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage_cars);

        viewModel = new ViewModelProvider(this).get(AppViewModel.class);

        RecyclerView rv = findViewById(R.id.recyclerCars);
        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new CarAdminAdapter();
        rv.setAdapter(adapter);


        viewModel.getAllCars().observe(this, cars -> adapter.submitList(cars));


        FloatingActionButton fab = findViewById(R.id.fabAddCar);
        fab.setOnClickListener(v -> startActivity(new Intent(this, AddEditCarActivity.class)));


        adapter.setListener(new CarAdminAdapter.Listener() {
            @Override
            public void onEdit(Car car) {
                Intent i = new Intent(ManageCarsActivity.this, AddEditCarActivity.class);
                i.putExtra("carId", car.getId());
                startActivity(i);
            }

            @Override
            public void onDelete(Car car) {
                showDeleteDialog(car);
            }
        });
    }

    private void showDeleteDialog(Car car) {
        new AlertDialog.Builder(this)
                .setTitle("حذف السيارة")
                .setMessage("هل أنت متأكد من حذف السيارة؟ لا يمكن التراجع عن هذا الإجراء.")
                .setPositiveButton("حذف", (d, w) -> viewModel.deleteCar(car))
                .setNegativeButton("إلغاء", (d, w) -> d.dismiss())
                .show();
    }
}