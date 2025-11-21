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
import com.example.englishfalshcard.Model.Topic;
import com.example.englishfalshcard.R;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.UUID;
public class CreateFolder extends AppCompatActivity {

    private EditText etFolderName;
    private ImageView btnBack,btnConfirm;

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

        // Xử lý nút Back
        btnBack.setOnClickListener(view -> finish());

        // Xử lý nút Xác nhận
        btnConfirm.setOnClickListener(view -> {
            String folderName = etFolderName.getText().toString().trim();

            if (TextUtils.isEmpty(folderName)) {
                Toast.makeText(this, "Vui lòng nhập tên folder", Toast.LENGTH_SHORT).show();
                return;
            }
            createFolder(folderName);
        });
    }
    private void createFolder(String folderName) {
        String userId = firebaseAuth.getCurrentUser().getUid();
        String folderId = UUID.randomUUID().toString();
        ArrayList<String> topicIds = new ArrayList<>();
        Folder folder = new Folder(folderId, folderName, userId, topicIds);
        db.collection("folders").document(folderId)
                .set(folder)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(this, "Tạo folder thành công!", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Không thể tạo folder. Vui lòng thử lại.", Toast.LENGTH_SHORT).show();
                });
    }
}
