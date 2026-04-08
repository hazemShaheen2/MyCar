package com.example.mycar;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.SeekBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.mycar.R;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.google.android.material.textfield.MaterialAutoCompleteTextView;

public class BottomSheetFilters extends BottomSheetDialogFragment {

    public interface Callback {
        void onApply(Filters f);
        void onReset();
    }

    public static class Filters {
        public int minPrice;
        public int maxPrice;
        public Integer year;
        public Integer seats;
        public String transmission;
        public String fuel;
        public boolean availableOnly;
    }

    private Callback callback;

    public void setCallback(Callback callback) {
        this.callback = callback;
    }

    private TextView tvPriceRange, tvMinLabel, tvMaxLabel;
    private SeekBar sbMinPrice, sbMaxPrice;
    private EditText etYear, etSeats;
    private MaterialAutoCompleteTextView actTransmission, actFuel;
    private CheckBox cbAvailableOnly;
    private Button btnReset, btnApply;

    private int maxRange = 500;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.bottomsheet_filters, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View v, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(v, savedInstanceState);

        tvPriceRange = v.findViewById(R.id.tvPriceRange);
        tvMinLabel = v.findViewById(R.id.tvMinLabel);
        tvMaxLabel = v.findViewById(R.id.tvMaxLabel);

        sbMinPrice = v.findViewById(R.id.sbMinPrice);
        sbMaxPrice = v.findViewById(R.id.sbMaxPrice);

        etYear = v.findViewById(R.id.etYear);
        etSeats = v.findViewById(R.id.etSeats);

        actTransmission = v.findViewById(R.id.actTransmission);
        actFuel = v.findViewById(R.id.actFuel);

        cbAvailableOnly = v.findViewById(R.id.cbAvailableOnly);

        btnReset = v.findViewById(R.id.btnReset);
        btnApply = v.findViewById(R.id.btnApply);

        // init seekbars
        sbMinPrice.setMax(maxRange);
        sbMaxPrice.setMax(maxRange);
        sbMinPrice.setProgress(0);
        sbMaxPrice.setProgress(maxRange);

        updatePriceTexts();

        sbMinPrice.setOnSeekBarChangeListener(new SimpleSeekListener() {
            @Override public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {

                if (progress > sbMaxPrice.getProgress()) {
                    sbMaxPrice.setProgress(progress);
                }
                updatePriceTexts();
            }
        });

        sbMaxPrice.setOnSeekBarChangeListener(new SimpleSeekListener() {
            @Override public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {

                if (progress < sbMinPrice.getProgress()) {
                    sbMinPrice.setProgress(progress);
                }
                updatePriceTexts();
            }
        });

        btnReset.setOnClickListener(view -> {
            sbMinPrice.setProgress(0);
            sbMaxPrice.setProgress(maxRange);
            etYear.setText("");
            etSeats.setText("");
            actTransmission.setText("", false);
            actFuel.setText("", false);
            cbAvailableOnly.setChecked(false);
            updatePriceTexts();

            if (callback != null) callback.onReset();
            dismiss();
        });

        btnApply.setOnClickListener(view -> {
            Filters f = new Filters();
            f.minPrice = sbMinPrice.getProgress();
            f.maxPrice = sbMaxPrice.getProgress();

            String y = etYear.getText().toString().trim();
            f.year = y.isEmpty() ? null : safeInt(y);

            String s = etSeats.getText().toString().trim();
            f.seats = s.isEmpty() ? null : safeInt(s);

            String tr = actTransmission.getText() == null ? "" : actTransmission.getText().toString().trim();
            f.transmission = tr.isEmpty() ? null : tr;

            String fu = actFuel.getText() == null ? "" : actFuel.getText().toString().trim();
            f.fuel = fu.isEmpty() ? null : fu;

            f.availableOnly = cbAvailableOnly.isChecked();

            if (callback != null) callback.onApply(f);
            dismiss();
        });
    }

    private void updatePriceTexts() {
        int min = sbMinPrice.getProgress();
        int max = sbMaxPrice.getProgress();
        tvMinLabel.setText("الحد الأدنى: " + min);
        tvMaxLabel.setText("الحد الأعلى: " + max);
        tvPriceRange.setText(min + " - " + max);
    }

    private Integer safeInt(String s) {
        try { return Integer.parseInt(s); } catch (Exception e) { return null; }
    }

    private abstract static class SimpleSeekListener implements SeekBar.OnSeekBarChangeListener {
        @Override public void onStartTrackingTouch(SeekBar seekBar) {}
        @Override public void onStopTrackingTouch(SeekBar seekBar) {}
    }
}