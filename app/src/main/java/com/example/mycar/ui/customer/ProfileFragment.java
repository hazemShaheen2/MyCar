package com.example.mycar.ui.customer;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.mycar.EditProfileActivity;
import com.example.mycar.LoginActivity;
import com.example.mycar.R;
import com.example.mycar.SessionManager;
import com.example.mycar.database.AppViewModel;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.imageview.ShapeableImageView;
import com.google.android.material.snackbar.Snackbar;

public class ProfileFragment extends Fragment {

    private AppViewModel viewModel;

    private ShapeableImageView imgAvatar;

    private TextView tvUserName;
    private TextView tvUserEmail;
    private TextView tvBookingsCount;
    private TextView tvFavoritesCount;

    private MaterialButton btnEditProfile;
    private MaterialButton btnMyBookings;
    private MaterialButton btnMyFavorites;
    private MaterialButton btnLogout;

    private int userId = -1;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_profile, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View v, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(v, savedInstanceState);

        viewModel = new ViewModelProvider(requireActivity()).get(AppViewModel.class);


        imgAvatar = v.findViewById(R.id.imgAvatar);

        tvUserName = v.findViewById(R.id.tvUserName);
        tvUserEmail = v.findViewById(R.id.tvUserEmail);
        tvBookingsCount = v.findViewById(R.id.tvBookingsCount);
        tvFavoritesCount = v.findViewById(R.id.tvFavoritesCount);

        btnEditProfile = v.findViewById(R.id.btnEditProfile);
        btnMyBookings = v.findViewById(R.id.btnMyBookings);
        btnMyFavorites = v.findViewById(R.id.btnMyFavorites);
        btnLogout = v.findViewById(R.id.btnLogout);

        SessionManager sm = new SessionManager(requireContext());
        userId = sm.getUserId();


        if (!sm.isLoggedIn() || userId == -1) {
            tvUserName.setText("زائر");
            tvUserEmail.setText("غير مسجل دخول");

            tvBookingsCount.setText("0");
            tvFavoritesCount.setText("0");

            imgAvatar.setImageResource(R.drawable.ic_user);

            btnEditProfile.setEnabled(false);
            btnEditProfile.setAlpha(0.6f);

            btnMyBookings.setEnabled(false);
            btnMyFavorites.setEnabled(false);
            btnMyBookings.setAlpha(0.6f);
            btnMyFavorites.setAlpha(0.6f);

            btnLogout.setText("تسجيل الدخول");
            btnLogout.setOnClickListener(vv ->
                    startActivity(new Intent(requireContext(), LoginActivity.class))
            );
            return;
        }


        String username = sm.getUsername();
        String role = sm.getRole();
        tvUserName.setText(!TextUtils.isEmpty(username) ? username : "مستخدم");
        tvUserEmail.setText(!TextUtils.isEmpty(role) ? role : "USER");


        viewModel.getUserByIdLive(userId).observe(getViewLifecycleOwner(), user -> {
            if (user == null) return;


            String uName = user.getUsername();
            tvUserName.setText(!TextUtils.isEmpty(uName) ? uName : "مستخدم");


            String email = user.getEmail();
            if (!TextUtils.isEmpty(email)) tvUserEmail.setText(email);
            else tvUserEmail.setText(!TextUtils.isEmpty(role) ? role : "USER");


            String photoPath = user.getPhotoPath();
            if (photoPath != null && !photoPath.trim().isEmpty()) {
                try {
                    imgAvatar.setImageURI(Uri.parse(photoPath.trim()));
                } catch (Exception e) {
                    imgAvatar.setImageResource(R.drawable.ic_user);
                }
            } else {
                imgAvatar.setImageResource(R.drawable.ic_user);
            }
        });

        observeCounts();


        btnEditProfile.setOnClickListener(vv -> {
            Intent i = new Intent(requireContext(), EditProfileActivity.class);
            i.putExtra("userId", userId);
            startActivity(i);
        });


        btnMyBookings.setOnClickListener(vv ->
                Snackbar.make(requireView(), "افتح تبويب حجوزاتي من الـ BottomNav", Snackbar.LENGTH_SHORT).show()
        );

        btnMyFavorites.setOnClickListener(vv ->
                Snackbar.make(requireView(), "افتح تبويب المفضلة من الـ BottomNav", Snackbar.LENGTH_SHORT).show()
        );


        btnLogout.setOnClickListener(vv -> showLogoutDialog());
    }

    private void observeCounts() {

        viewModel.getMyBookingsAll(userId).observe(getViewLifecycleOwner(), list -> {
            int count = (list == null) ? 0 : list.size();
            tvBookingsCount.setText(String.valueOf(count));
        });


        viewModel.getFavoriteCarIds(userId).observe(getViewLifecycleOwner(), ids -> {
            int count = (ids == null) ? 0 : ids.size();
            tvFavoritesCount.setText(String.valueOf(count));
        });
    }

    private void showLogoutDialog() {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("تسجيل الخروج")
                .setMessage("هل تريد تسجيل الخروج من الحساب؟")
                .setNegativeButton("إلغاء", (d, w) -> d.dismiss())
                .setPositiveButton("نعم", (d, w) -> {
                    new SessionManager(requireContext()).clear();

                    Snackbar.make(requireView(), "تم تسجيل الخروج ✅", Snackbar.LENGTH_SHORT).show();

                    startActivity(new Intent(requireContext(), LoginActivity.class));
                    requireActivity().finish();
                })
                .show();
    }
}