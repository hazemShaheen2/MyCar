package com.example.mycar;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.mycar.R;
import com.example.mycar.EditProfileActivity;
import com.example.mycar.database.AppViewModel;
import com.example.mycar.database.User;
import com.example.mycar.SessionManager;

public class AdminProfileFragment extends Fragment {

    private AppViewModel viewModel;

    private ImageView imgProfile;
    private TextView tvUsername, tvEmail, tvPhone;

    public AdminProfileFragment() {}

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_admin_profile, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(requireActivity()).get(AppViewModel.class);

        imgProfile = view.findViewById(R.id.imgProfile);
        tvUsername = view.findViewById(R.id.tvUsername);
        tvEmail = view.findViewById(R.id.tvEmail);
        tvPhone = view.findViewById(R.id.tvPhone);

        int userId = new SessionManager(requireContext()).getUserId();

        viewModel.getUserByIdLive(userId).observe(getViewLifecycleOwner(), user -> {
            if (user == null) return;

            tvUsername.setText(user.getUsername());
            tvEmail.setText(user.getEmail());
            tvPhone.setText(user.getPhone());

            if (user.getPhotoPath() != null && !user.getPhotoPath().isEmpty()) {
                try {
                    imgProfile.setImageURI(Uri.parse(user.getPhotoPath()));
                } catch (Exception e) {
                    imgProfile.setImageResource(R.drawable.ic_user);
                }
            } else {
                imgProfile.setImageResource(R.drawable.ic_user);
            }

            view.findViewById(R.id.btnEdit).setOnClickListener(v -> {
                Intent i = new Intent(requireContext(), EditProfileActivity.class);
                i.putExtra("userId", user.getId());
                startActivity(i);
            });
        });
    }
}
