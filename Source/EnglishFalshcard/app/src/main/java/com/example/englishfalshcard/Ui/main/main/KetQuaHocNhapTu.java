package com.example.englishfalshcard.Ui.main.main;


import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.englishfalshcard.R;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.List;

public class KetQuaHocNhapTu extends AppCompatActivity {
    private static final String TAG = "KetQuaHocNhapTu";
    String topicId;
    private TextView tvResult;
    Button button_quayvechitietTopic;
    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ket_qua_hoc_nhap_tu);



        topicId = getIntent().getStringExtra("topicId");
        if (topicId != null) {
            // Xử lý topicId (ví dụ: tải dữ liệu liên quan đến topicId từ Firestore)
            loadTopicFromFirestore(topicId);
        } else {
            Toast.makeText(this, "Không có dữ liệu topicId", Toast.LENGTH_SHORT).show();
        }
        tvResult = findViewById(R.id.tvResult);
        button_quayvechitietTopic = findViewById(R.id.button_quayvechitietTopic);
        // Lấy số câu đúng từ Intent
        int correctAnswers = getIntent().getIntExtra("correctAnswers", 0);
        // Hiển thị kết quả
        tvResult.setText("Bạn đã trả lời đúng " + correctAnswers + " câu!");

        button_quayvechitietTopic.setOnClickListener(view -> {
            // Tạo một Intent mới để mở InfomationTopic
            Intent openTopicIntent = new Intent(KetQuaHocNhapTu.this, InfomationTopic.class);

            // Thêm dữ liệu vào Intent
            openTopicIntent.putExtra("topicId", topicId);

            // Khởi tạo Activity mới
            startActivity(openTopicIntent);

            // Kết thúc Activity hiện tại (nếu cần)
            finish();
        });
    }
    private void loadTopicFromFirestore(String topicId) {
        FirebaseFirestore.getInstance()
                .collection("topics")  // Truy vấn collection "topics"
                .document(topicId)     // Truy vấn document theo topicId
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        // Lấy dữ liệu từ Firestore
                        String titleText = documentSnapshot.getString("name");
                        String authorText = documentSnapshot.getString("createdByName");
                        List<String> vocabularyIds = (List<String>) documentSnapshot.get("vocabularyIds");

                        // Cập nhật giao diện với dữ liệu lấy từ Firestore
                        // Bạn có thể cập nhật một TextView hoặc các trường khác ở đây

                        Log.d(TAG, "Topic loaded successfully with " + (vocabularyIds != null ? vocabularyIds.size() : 0) + " terms.");
                    } else {
                        Log.d(TAG, "Topic does not exist!");
                    }
                })
                .addOnFailureListener(e -> Log.e(TAG, "Failed to load topic: " + e.getMessage()));
    }

}
