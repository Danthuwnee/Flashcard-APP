package com.example.englishfalshcard.Ui.main.main;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.example.englishfalshcard.R;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.auth.FirebaseAuth;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class InfomationTopic extends AppCompatActivity {
    private static final String TAG = "InfomationTopic";

    TextView title, author, termsCount, flashcard, learn, test, bangxephang, dictionary;
    String topicId;
    ImageView btnBack;
    FirebaseAuth firebaseAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_infomation_topic);

        // Khởi tạo view
        title = findViewById(R.id.title);
        author = findViewById(R.id.author);
        termsCount = findViewById(R.id.terms_count);
        flashcard = findViewById(R.id.flashcard);
        learn = findViewById(R.id.learn);
        test = findViewById(R.id.test);
        bangxephang = findViewById(R.id.bangxephang);
        dictionary = findViewById(R.id.dictionary);
        btnBack = findViewById(R.id.btnBack);

        firebaseAuth = FirebaseAuth.getInstance();

        btnBack.setOnClickListener(view -> onBackPressed());

        // Lấy topicId từ Intent
        topicId = getIntent().getStringExtra("topicId");

        // Load dữ liệu từ Firestore
        if (topicId != null) {
            loadTopicFromFirestore(topicId);
        }

        // Các sự kiện khác
        dictionary.setOnClickListener(View -> {
            Intent intent = new Intent(InfomationTopic.this, Vocaburalyacty.class);
            intent.putExtra("topicId", topicId);
            startActivity(intent);
        });
        flashcard.setOnClickListener(View -> {
            Intent intent = new Intent(InfomationTopic.this, LearnFlashcard.class);
            intent.putExtra("topicId", topicId);
            startActivity(intent);
        });

        test.setOnClickListener(View -> {
            Intent intent = new Intent(InfomationTopic.this, settingtest.class);
            intent.putExtra("topicId", topicId);
            startActivityForResult(intent, 1); // Gửi yêu cầu tham gia bài kiểm tra
        });
        bangxephang.setOnClickListener(View -> {
            Intent intent = new Intent(InfomationTopic.this, Bangxephang.class);
            intent.putExtra("topicId", topicId);
            startActivity(intent);
        });
        learn.setOnClickListener(View->{
            Intent intent = new Intent(InfomationTopic.this, CaiDatHocNhapTu.class);
            intent.putExtra("topicId", topicId);
            startActivity(intent);
        });

    }

    private void loadTopicFromFirestore(String topicId) {
        FirebaseFirestore.getInstance()
                .collection("topics")
                .document(topicId)
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        // Lấy dữ liệu từ Firestore
                        String titleText = documentSnapshot.getString("name");
                        String authorText = documentSnapshot.getString("createdByName");
                        // Lấy danh sách vocabularyIds
                        List<String> vocabularyIds = (List<String>) documentSnapshot.get("vocabularyIds");
                        // Cập nhật giao diện
                        title.setText(titleText != null ? titleText : "No Title");
                        author.setText(authorText != null ? "Author: " + authorText : "Unknown Author");
                        termsCount.setText(vocabularyIds != null ? vocabularyIds.size() + " terms" : "0 terms");

                        Log.d(TAG, "Topic loaded successfully with " + (vocabularyIds != null ? vocabularyIds.size() : 0) + " terms.");
                    } else {
                        Log.d(TAG, "Topic does not exist!");
                    }
                })
                .addOnFailureListener(e -> Log.e(TAG, "Failed to load topic: " + e.getMessage()));
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 1 && resultCode == RESULT_OK) {
            // Nhận điểm từ TestActivity
            int score = data.getIntExtra("score", 0);
            String userId = firebaseAuth.getCurrentUser().getUid();
            saveParticipantInfo(userId, score);
        }
    }

    private void saveParticipantInfo(String userId, int score) {
        // Lưu điểm và userId của người tham gia vào topic
        FirebaseFirestore.getInstance()
                .collection("topics")
                .document(topicId)
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        // Lấy danh sách hiện tại các người tham gia
                        List<Map<String, Object>> participants = (List<Map<String, Object>>) documentSnapshot.get("participants");

                        // Tạo bản ghi mới cho người tham gia
                        Map<String, Object> participantInfo = new HashMap<>();
                        participantInfo.put("userId", userId);
                        participantInfo.put("score", score);

                        // Thêm thông tin vào danh sách người tham gia
                        if (participants != null) {
                            participants.add(participantInfo);
                        } else {
                            participants = new ArrayList<>();
                            participants.add(participantInfo);
                        }
                        // Cập nhật lại danh sách người tham gia vào Firestore
                        FirebaseFirestore.getInstance()
                                .collection("topics")
                                .document(topicId)
                                .update("participants", participants)
                                .addOnSuccessListener(aVoid -> Log.d(TAG, "Participant info saved successfully"))
                                .addOnFailureListener(e -> Log.e(TAG, "Failed to save participant info: " + e.getMessage()));
                    }
                })
                .addOnFailureListener(e -> Log.e(TAG, "Failed to load topic for saving participant info: " + e.getMessage()));
    }
}
