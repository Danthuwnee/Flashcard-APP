package com.example.englishfalshcard.Ui.main.main;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.englishfalshcard.Model.Folder;
import com.example.englishfalshcard.R;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

public class EditFolder extends AppCompatActivity {

    private EditText etFolderName;
    private ImageView btnBack, btnConfirm;
    private String folderId;
    private FirebaseAuth firebaseAuth;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_folder);

        // Ánh xạ View
        etFolderName = findViewById(R.id.folderName);
        btnConfirm = findViewById(R.id.btnadd);
        btnBack = findViewById(R.id.btnBack);

        // Khởi tạo Firebase
        firebaseAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        // Lấy thông tin folder từ Intent
        folderId = getIntent().getStringExtra("folderId");
        String folderName = getIntent().getStringExtra("folderName");
        etFolderName.setText(folderName);

        // Xử lý nút Back
        btnBack.setOnClickListener(view -> finish());

        // Xử lý nút Xác nhận
        btnConfirm.setOnClickListener(view -> {
            String newFolderName = etFolderName.getText().toString().trim();
            if (TextUtils.isEmpty(newFolderName)) {
                Toast.makeText(this, "Vui lòng nhập tên folder", Toast.LENGTH_SHORT).show();
                return;
            }
            updateFolder(folderId, newFolderName);
        });
    }

    private void updateFolder(String folderId, String newFolderName) {
        db.collection("folders").document(folderId)
                .update("name", newFolderName)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(EditFolder.this, "Cập nhật tên folder thành công!", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .addOnFailureListener(e -> Toast.makeText(EditFolder.this, "Cập nhật thất bại!", Toast.LENGTH_SHORT).show());
    }
}
