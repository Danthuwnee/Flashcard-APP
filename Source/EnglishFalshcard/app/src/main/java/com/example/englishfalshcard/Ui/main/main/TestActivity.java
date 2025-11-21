package com.example.englishfalshcard.Ui.main.main;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.englishfalshcard.Model.Participant;
import com.example.englishfalshcard.Model.Vocabulary;
import com.example.englishfalshcard.R;
import com.example.englishfalshcard.Viewmodel.TopicViewModel;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.Collections;

public class TestActivity extends AppCompatActivity {

    private TextView questionTextView, countAnswerText;
    private Button answerA, answerB, answerC, answerD;
    private ArrayList<Vocabulary> vocabularyList = new ArrayList<>();
    private TopicViewModel topicViewModel;
    ImageView btnBack;
    private int numberOfQuestions = 20;
    private boolean showInEnglish = false;
    private boolean showInVietnamese = true;
    private int currentQuestionIndex = 0;
    private int score = 0;

    private String topicId;
    private String userId;
    private String userName;

    private FirebaseFirestore db;
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.kiemtr_tracnghiem);

        // Ánh xạ giao diện
        questionTextView = findViewById(R.id.questionTextView);
        countAnswerText = findViewById(R.id.countanswer);
        answerA = findViewById(R.id.answerA);
        answerB = findViewById(R.id.answerB);
        answerC = findViewById(R.id.answerC);
        answerD = findViewById(R.id.answerD);
        btnBack = findViewById(R.id.close_button);
        btnBack.setOnClickListener(View -> onBackPressed());

        // Firebase
        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();
        if (mAuth.getCurrentUser() != null) {
            userId = mAuth.getCurrentUser().getUid();
            db.collection("users").document(userId).get().addOnSuccessListener(documentSnapshot -> {
                userName = documentSnapshot.getString("name");
                if (userName == null || userName.isEmpty()) {
                    userName = "Người dùng ẩn danh";
                }
            }).addOnFailureListener(e -> Log.e("TestActivity", "Không lấy được tên người dùng", e));
        }

        // Nhận dữ liệu từ Intent
        loadSettingsFromIntent();

        // Khởi tạo ViewModel để lấy danh sách từ vựng
        topicViewModel = new ViewModelProvider(this).get(TopicViewModel.class);
        topicViewModel.getVocabularyListByTopicID(topicId).observe(this, vocabList -> {
            if (vocabList != null && !vocabList.isEmpty()) {
                // Lấy toàn bộ danh sách từ vựng từ Firestore
                vocabularyList = new ArrayList<>(vocabList);

                // Nếu số lượng câu hỏi nhỏ hơn số từ vựng, chọn ngẫu nhiên `numberOfQuestions` từ danh sách
                if (numberOfQuestions < vocabularyList.size()) {
                    Collections.shuffle(vocabularyList); // Trộn ngẫu nhiên danh sách từ vựng
                    vocabularyList = new ArrayList<>(vocabularyList.subList(0, numberOfQuestions)); // Lấy số câu hỏi cần thiết
                }

                // Tải câu hỏi đầu tiên
                loadQuestion(currentQuestionIndex);
            } else {
                Toast.makeText(this, "Không có từ vựng nào trong chủ đề này!", Toast.LENGTH_SHORT).show();
                finish();
            }
        });

        // Gắn sự kiện cho các nút trả lời
        answerA.setOnClickListener(v -> checkAnswer(answerA.getText().toString()));
        answerB.setOnClickListener(v -> checkAnswer(answerB.getText().toString()));
        answerC.setOnClickListener(v -> checkAnswer(answerC.getText().toString()));
        answerD.setOnClickListener(v -> checkAnswer(answerD.getText().toString()));
    }

    private void loadSettingsFromIntent() {
        Intent intent = getIntent();
        topicId = intent.getStringExtra("topicId");
        numberOfQuestions = intent.getIntExtra("numberOfQuestions", 20);
        showInEnglish = intent.getBooleanExtra("showInEnglish", false);
        showInVietnamese = intent.getBooleanExtra("showInVietnamese", true);

        Log.d("TestActivity", "Cài đặt nhận được - Topic ID: " + topicId + ", Số câu hỏi: " + numberOfQuestions);
    }

    private void loadQuestion(int index) {
        if (index >= vocabularyList.size()) return;

        Vocabulary currentFlashcard = vocabularyList.get(index);
        ArrayList<String> options = new ArrayList<>();
        // Hiển thị câu hỏi dựa trên ngôn ngữ
        if (showInEnglish && showInVietnamese) {
            questionTextView.setText(currentFlashcard.getWord() + " - " + currentFlashcard.getDefinition());
        } else if (showInEnglish) {
            questionTextView.setText(currentFlashcard.getWord());
            options.add(currentFlashcard.getDefinition());
            while (options.size() < 4) {
                Vocabulary randomFlashcard = vocabularyList.get((int) (Math.random() * vocabularyList.size()));
                if (!options.contains(randomFlashcard.getDefinition())) {
                    options.add(randomFlashcard.getDefinition());
                }
            }
        } else if (showInVietnamese) {
            questionTextView.setText(currentFlashcard.getDefinition());
            options.add(currentFlashcard.getWord());
            while (options.size() < 4) {
                Vocabulary randomFlashcard = vocabularyList.get((int) (Math.random() * vocabularyList.size()));
                if (!options.contains(randomFlashcard.getWord())) {
                    options.add(randomFlashcard.getWord());
                }
            }
        } else {
            questionTextView.setText("Không có ngôn ngữ nào được chọn!");
        }
        countAnswerText.setText((index + 1) + " / " + vocabularyList.size());
        Collections.shuffle(options);
        answerA.setText(options.get(0));
        answerB.setText(options.get(1));
        answerC.setText(options.get(2));
        answerD.setText(options.get(3));
    }

    private void checkAnswer(String selectedAnswer) {
        if (currentQuestionIndex >= vocabularyList.size()) return;

        Vocabulary currentFlashcard = vocabularyList.get(currentQuestionIndex);
        if(showInEnglish) {
            if (selectedAnswer.equals(currentFlashcard.getDefinition())) {
                score++;
                Toast.makeText(this, "Đúng!", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Sai!", Toast.LENGTH_SHORT).show();
            }
        }
        else if(showInVietnamese) {
            if (selectedAnswer.equals(currentFlashcard.getWord())) {
                score++;
                Toast.makeText(this, "Đúng!", Toast.LENGTH_SHORT).show();
            }
            else {
                Toast.makeText(this, "Sai!", Toast.LENGTH_SHORT).show();
            }
        }
        currentQuestionIndex++;
        if (currentQuestionIndex < vocabularyList.size()) {
            loadQuestion(currentQuestionIndex);
        } else {
            showResults();
        }
    }
    private void showResults() {
        // Lưu điểm vào Firestore
        Participant participant = new Participant(userId, userName, score);
        db.collection("topics").document(topicId).collection("participants").document(userId)
                .set(participant)
                .addOnSuccessListener(aVoid -> Log.d("TestActivity", "Điểm đã được lưu."))
                .addOnFailureListener(e -> Log.e("TestActivity", "Lỗi khi lưu điểm: ", e));

        // Hiển thị thống kê kết quả
        int wrongAnswers = vocabularyList.size() - score;
        String resultMessage = "Thống kê bài kiểm tra:\n" +
                "- Số câu đúng: " + score + "\n" +
                "- Số câu sai: " + wrongAnswers + "\n" +
                "- Tổng điểm: " + score;

        // Hiển thị Dialog kết quả
        new AlertDialog.Builder(this)
                .setTitle("Kết quả kiểm tra")
                .setMessage(resultMessage)
                .setPositiveButton("OK", (dialog, which) -> {
                    // Quay lại màn hình chi tiết chủ đề
                    Intent intent = new Intent(TestActivity.this, InfomationTopic.class);
                    intent.putExtra("topicId", topicId);
                    intent.putExtra("isScoreSaved", true);
                    startActivity(intent);
                    finish();
                })
                .setCancelable(false)
                .show();
    }
}
