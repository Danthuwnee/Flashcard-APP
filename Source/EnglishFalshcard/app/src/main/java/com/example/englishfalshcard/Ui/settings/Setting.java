package com.example.englishfalshcard.Ui.settings;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.media.AudioManager;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.text.TextUtils;
import android.util.Base64;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.example.englishfalshcard.Data.firebase.FirebaseAuthService;
import com.example.englishfalshcard.Data.firestore.FirestoreUserRepository;
import com.example.englishfalshcard.Model.User;
import com.example.englishfalshcard.R;
import com.example.englishfalshcard.Ui.auth.ChangepassActivity;
import com.example.englishfalshcard.Ui.auth.LoginActivity;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.io.ByteArrayOutputStream;
import java.io.IOException;

public class Setting extends AppCompatActivity {

    private static final int REQUEST_CODE_PICK_IMAGE = 1001;

    private ImageView settingImageViewProfilePicture;
    private Button btn_LuuThayDoi, logout, btn_DoiMatKhau;
    Switch switch_DarkMode, switch_music;
    private TextView hoteDK, emailDK, soDTDK, backk;
    private FirebaseAuthService firebaseAuthService;
    private FirestoreUserRepository firestore;
    private FirebaseUser firebaseUser;
    private DatabaseReference databaseReference;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_setting);

        // Initialize Firebase services
        firebaseAuthService = new FirebaseAuthService();
        firestore = new FirestoreUserRepository();
        firebaseUser = firebaseAuthService.getCurrentUser();

        // Initialize database reference
        if (firebaseUser != null) {
            databaseReference = FirebaseDatabase.getInstance().getReference("users").child(firebaseUser.getUid());
        }

        // Find views by ID
        btn_LuuThayDoi = findViewById(R.id.btn_LuuThayDoi);
        btn_DoiMatKhau = findViewById(R.id.btnDoiMatKhau);
        logout = findViewById(R.id.logout);
        hoteDK = findViewById(R.id.hoteDK);
        emailDK = findViewById(R.id.emailDK);
        soDTDK = findViewById(R.id.soDTDK);
        backk = findViewById(R.id.backk);
        switch_DarkMode = findViewById(R.id.switch_DarkMode);
        switch_music = findViewById(R.id.switch_music);
// Khởi tạo AudioManager để điều khiển âm lượng hệ thống
        AudioManager audioManager = (AudioManager) getSystemService(AUDIO_SERVICE);
// Đặt trạng thái ban đầu cho Switch
        switch_music.setChecked(true); // Ví dụ: ban đầu bật nhạc
        switch_music.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                // Bật nhạc khi Switch bật (set true)
                audioManager.setStreamMute(AudioManager.STREAM_MUSIC, false); // Bật nhạc nền
            } else {
                // Tắt nhạc khi Switch tắt (set false)
                audioManager.setStreamMute(AudioManager.STREAM_MUSIC, true); // Tắt nhạc nền
            }
        });
        settingImageViewProfilePicture = findViewById(R.id.settingimageViewProfilePicture);

        // Populate user data if logged in
        if (firebaseUser != null) {
            emailDK.setText(firebaseUser.getEmail());
            fetchUserData();
        } else {
            Toast.makeText(this, "User is not logged in", Toast.LENGTH_SHORT).show();
        }

        // Set listeners
        btn_DoiMatKhau.setOnClickListener(v -> startActivity(new Intent(this, ChangepassActivity.class)));
        logout.setOnClickListener(v -> {
            firebaseAuthService.logout();
            startActivity(new Intent(this, LoginActivity.class));
            finish();
        });

        backk.setOnClickListener(v -> onBackPressed());

        settingImageViewProfilePicture.setOnClickListener(v -> openImagePicker());

        btn_LuuThayDoi.setOnClickListener(v -> saveUserData());
    }

    private void fetchUserData() {
        firestore.getUserById(firebaseUser.getUid()).addOnCompleteListener(task -> {
            if (task.isSuccessful() && task.getResult() != null) {
                User user = task.getResult();
                hoteDK.setText(TextUtils.isEmpty(user.getName()) ? "Chưa có tên" : user.getName());
                soDTDK.setText(TextUtils.isEmpty(user.getPhone()) ? "Chưa có số điện thoại" : user.getPhone());

                // Tải ảnh từ Firebase Realtime Database
                databaseReference.child("profilePicture").get().addOnCompleteListener(imageTask -> {
                    if (imageTask.isSuccessful() && imageTask.getResult().getValue() != null) {
                        String encodedImage = imageTask.getResult().getValue(String.class);
                        if (!TextUtils.isEmpty(encodedImage)) {
                            Bitmap bitmap = decodeBase64ToImage(encodedImage);
                            settingImageViewProfilePicture.setImageBitmap(bitmap);
                        }
                    } else {
                        Toast.makeText(this, "No profile picture found", Toast.LENGTH_SHORT).show();
                    }
                });
            } else {
                Toast.makeText(this, "Error fetching user data", Toast.LENGTH_SHORT).show();
            }
        });
    }
    private void openImagePicker() {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        startActivityForResult(intent, REQUEST_CODE_PICK_IMAGE);
    }
    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_CODE_PICK_IMAGE && resultCode == RESULT_OK && data != null) {
            Uri selectedImageUri = data.getData();
            try {
                Bitmap bitmap = MediaStore.Images.Media.getBitmap(getContentResolver(), selectedImageUri);
                settingImageViewProfilePicture.setImageBitmap(bitmap);
                String encodedImage = encodeImageToBase64(bitmap);
                saveImageToFirebase(encodedImage);
            } catch (IOException e) {
                e.printStackTrace();
                Toast.makeText(this, "Error loading image", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private String encodeImageToBase64(Bitmap bitmap) {
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        bitmap.compress(Bitmap.CompressFormat.JPEG, 80, byteArrayOutputStream);
        return Base64.encodeToString(byteArrayOutputStream.toByteArray(), Base64.DEFAULT);
    }

    private Bitmap decodeBase64ToImage(String encodedImage) {
        byte[] decodedBytes = Base64.decode(encodedImage, Base64.DEFAULT);
        return BitmapFactory.decodeByteArray(decodedBytes, 0, decodedBytes.length);
    }

    private void saveImageToFirebase(String encodedImage) {
        if (databaseReference != null) {
            databaseReference.child("profilePicture").setValue(encodedImage)
                    .addOnCompleteListener(task -> {
                        if (task.isSuccessful()) {
                            Toast.makeText(this, "Profile picture updated!", Toast.LENGTH_SHORT).show();
                        } else {
                            Toast.makeText(this, "Failed to update profile picture.", Toast.LENGTH_SHORT).show();
                        }
                    });
        }
    }
    private void saveUserData() {
        String name = hoteDK.getText().toString();
        String phone = soDTDK.getText().toString();
        if (TextUtils.isEmpty(name) || TextUtils.isEmpty(phone)) {
            Toast.makeText(this, "Vui lòng nhập đầy đủ thông tin", Toast.LENGTH_SHORT).show();
            return;
        }
        User updatedUser = new User(firebaseUser.getUid(), name, phone, firebaseUser.getEmail(), 0, null, null, null);
        firestore.updateUser(firebaseUser.getUid(), updatedUser).addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                Toast.makeText(this, "Cập nhật thông tin thành công", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Cập nhật thông tin thất bại", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
