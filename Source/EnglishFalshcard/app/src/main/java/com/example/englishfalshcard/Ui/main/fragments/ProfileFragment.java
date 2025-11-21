package com.example.englishfalshcard.Ui.main.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.util.Base64;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.bumptech.glide.Glide;
import com.example.englishfalshcard.R;
import com.example.englishfalshcard.Ui.auth.LoginActivity;
import com.example.englishfalshcard.Ui.settings.Setting;
import com.example.englishfalshcard.Viewmodel.UserViewModel;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import org.checkerframework.checker.nullness.qual.NonNull;

public class ProfileFragment extends Fragment {

    private FirebaseUser firebaseUser;
    private TextView txtName, txtUsername;
    private Button yourSettings;
    private ProgressBar progressBar;
    private ImageView imgProfileAvatar; // ImageView để hiển thị avatar
    private UserViewModel userViewModel;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_profile, container, false);

        // Khởi tạo UI
        txtName = view.findViewById(R.id.txtNameprofile);
        txtUsername = view.findViewById(R.id.txtUsernameprofilegmail);
        yourSettings = view.findViewById(R.id.yoursettings);
        progressBar = view.findViewById(R.id.profileProgressBar);
        imgProfileAvatar = view.findViewById(R.id.imageViewProfilePicture); // Lấy reference của ImageView

        // Kiểm tra người dùng hiện tại
        firebaseUser = FirebaseAuth.getInstance().getCurrentUser();
        if (firebaseUser == null) {
            Toast.makeText(getActivity(), "Bạn chưa đăng nhập", Toast.LENGTH_SHORT).show();
            redirectToLogin();
            return view;
        }

        // Khởi tạo ViewModel để lấy dữ liệu người dùng
        userViewModel = new ViewModelProvider(this).get(UserViewModel.class);

        // Tải thông tin người dùng và avatar
        loadUserProfile();

        // Xử lý khi nhấn nút "Cài đặt"
        yourSettings.setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), Setting.class);
            startActivity(intent);
        });

        return view;
    }

    private void loadUserProfile() {
        progressBar.setVisibility(View.VISIBLE);

        // Lấy thông tin người dùng từ Firestore
        userViewModel.getUserFromFirestore(firebaseUser.getUid()).addOnSuccessListener(user -> {
            if (user != null) {
                // Hiển thị thông tin người dùng
                txtName.setText(user.getName());
                txtUsername.setText(user.getEmail());

                // Tải avatar từ Firebase
                loadAvatar(user.getUserId());

                progressBar.setVisibility(View.GONE);
            }
        }).addOnFailureListener(e -> {
            Toast.makeText(getActivity(), "Lỗi khi tải thông tin người dùng", Toast.LENGTH_SHORT).show();
            progressBar.setVisibility(View.GONE);
        });
    }

    private void loadAvatar(String userId) {
        DatabaseReference userRef = FirebaseDatabase.getInstance().getReference("users").child(userId);

        // Lấy avatar của người dùng từ Firebase Realtime Database
        userRef.child("profilePicture").get().addOnCompleteListener(task -> {
            if (task.isSuccessful() && task.getResult().getValue() != null) {
                String encodedImage = task.getResult().getValue(String.class);

                if (encodedImage != null && !encodedImage.isEmpty()) {
                    byte[] decodedString = Base64.decode(encodedImage, Base64.DEFAULT);

                    // Kiểm tra xem fragment có được gắn vào Activity không
                    if (isAdded() && getContext() != null) {
                        Glide.with(getContext())  // Thay đổi từ 'this' thành 'getContext()'
                                .load(decodedString)
                                .circleCrop() // Tùy chọn: Cắt hình ảnh thành hình tròn
                                .into(imgProfileAvatar); // Hiển thị ảnh vào ImageView
                    }
                }
            } else {
                // Nếu không có ảnh đại diện trong Firebase, có thể sử dụng một hình ảnh mặc định
                if (isAdded() && getContext() != null) {
                    Glide.with(getContext()).load(R.drawable.logo).into(imgProfileAvatar);
                }
            }
        });
    }
    private void redirectToLogin() {
        Intent intent = new Intent(getActivity(), LoginActivity.class);
        startActivity(intent);
        getActivity().finish();
    }

    @Override
    public void onResume() {
        super.onResume();
        // Tải lại thông tin người dùng khi quay lại màn hình
        loadUserProfile();
    }
}
