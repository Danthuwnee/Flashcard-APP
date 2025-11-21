package com.example.englishfalshcard.Ui.main.main;

import android.os.Bundle;
import android.util.Log;
import android.widget.ImageView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.englishfalshcard.Model.Participant;
import com.example.englishfalshcard.Model.RankingAdapter;
import com.example.englishfalshcard.R;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;

import java.util.ArrayList;
import java.util.List;

public class Bangxephang extends AppCompatActivity {
    private ImageView btnBack;
    private RecyclerView recyclerView;
    private FirebaseFirestore db;
    private static final String TAG = "Bangxephang";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_bangxephang);

        recyclerView = findViewById(R.id.recyclerrank);
        recyclerView.setLayoutManager(new LinearLayoutManager(this)); // Cài đặt layout cho RecyclerView
        btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> onBackPressed()); // Đóng activity khi nút Back được nhấn
        db = FirebaseFirestore.getInstance(); // Khởi tạo Firestore

        // Lấy topicId từ Intent
        String topicId = getIntent().getStringExtra("topicId");

        if (topicId != null) {
            loadRankingsFromFirestore(topicId); // Gọi hàm tải bảng xếp hạng
        } else {
            Toast.makeText(this, "Không tìm thấy chủ đề!", Toast.LENGTH_SHORT).show();
            finish(); // Đóng activity nếu không có topicId
        }
    }

    private void loadRankingsFromFirestore(String topicId) {
        db.collection("topics")
                .document(topicId)
                .collection("participants")
                .orderBy("score", Query.Direction.DESCENDING) // Sắp xếp theo điểm giảm dần
                .get()
                .addOnSuccessListener(querySnapshot -> {
                    List<Participant> participants = new ArrayList<>();
                    querySnapshot.forEach(document -> {
                        String userId = document.getString("userId");
                        String name = document.getString("name");
                        int score = document.getLong("score").intValue();
                        ArrayList<String> vocabularies = (ArrayList<String>) document.get("vocabularies");
                        participants.add(new Participant(userId, name, score));
                    });

                    // Gán dữ liệu cho adapter
                    if (!participants.isEmpty()) {
                        RankingAdapter adapter = new RankingAdapter(participants); // Truyền danh sách vào adapter
                        recyclerView.setAdapter(adapter);
                    } else {
                        Toast.makeText(this, "Không có người tham gia!", Toast.LENGTH_SHORT).show();
                    }
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Lỗi khi tải bảng xếp hạng: " + e.getMessage());
                    Toast.makeText(this, "Lỗi khi tải dữ liệu!", Toast.LENGTH_SHORT).show();
                });
    }
}
