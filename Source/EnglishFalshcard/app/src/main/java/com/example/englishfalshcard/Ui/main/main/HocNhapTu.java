package com.example.englishfalshcard.Ui.main.main;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.englishfalshcard.R;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class HocNhapTu extends AppCompatActivity {
    private static final String TAG = "HocNhapTu";
    private TextView tvCountAnswers, tvTuVung;
    private EditText edtNhapDapAn;
    private Button btnTiepTheo;
    private ImageView image_close;
    private int currentQuestionIndex = 0;
    private int correctAnswers = 0;
    String topicId;
    private ArrayList<String> questions = new ArrayList<>();
    private ArrayList<String> answers = new ArrayList<>();

    private int totalQuestions = 0;
    // Khởi tạo Firestore
    private FirebaseFirestore db;
    private SharedPreferences sharedPreferences;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.hocnhaptu);
        // Khởi tạo SharedPreferences
        sharedPreferences = getSharedPreferences("appSettings", MODE_PRIVATE);

        // Lấy độ khó từ SharedPreferences
        int difficultyLevel = sharedPreferences.getInt("difficultyLevel", 0); // Mặc định độ khó dễ nhất


        Intent intent = getIntent();
        totalQuestions = intent.getIntExtra("totalQuestions", 10); // Mặc định là 10 nếu không có giá trị


        topicId = getIntent().getStringExtra("topicId");
        if (topicId != null) {
            // Xử lý topicId (ví dụ: tải dữ liệu liên quan đến topicId từ Firestore)
            loadTopicFromFirestore(topicId);
        } else {
            Toast.makeText(this, "Không có dữ liệu topicId", Toast.LENGTH_SHORT).show();
        }
        // Kết nối với giao diện người dùng
        tvCountAnswers = findViewById(R.id.countanswers);
        tvTuVung = findViewById(R.id.ediext_tu_vung);
        edtNhapDapAn = findViewById(R.id.edittext_ketqua);
        btnTiepTheo = findViewById(R.id.tiep_theo);
        image_close = findViewById(R.id.image_close);

        // Khởi tạo Firestore
        db = FirebaseFirestore.getInstance();

        // Lấy dữ liệu từ Firestore
        getDataFromFirestore();

        image_close.setOnClickListener(view -> {
            // Tạo một Intent mới để mở InfomationTopic
            Intent openTopicIntent = new Intent(HocNhapTu.this, InfomationTopic.class);

            // Thêm dữ liệu vào Intent
            openTopicIntent.putExtra("topicId", topicId);

            // Khởi tạo Activity mới
            startActivity(openTopicIntent);

            // Kết thúc Activity hiện tại (nếu cần)
            finish();
        });



        // Xử lý sự kiện khi người dùng nhấn nút "Next"
        btnTiepTheo.setOnClickListener(v -> {
            String userAnswer = edtNhapDapAn.getText().toString().trim();

            if (TextUtils.isEmpty(userAnswer)) {
                Toast.makeText(HocNhapTu.this, "Bạn chưa nhập đáp án!", Toast.LENGTH_SHORT).show();
                return;
            }

            if (userAnswer.equalsIgnoreCase(answers.get(currentQuestionIndex))) {
                correctAnswers++;
            }

            tvCountAnswers.setText(String.valueOf(correctAnswers));
            currentQuestionIndex++;

            if (currentQuestionIndex < questions.size()) {
                showQuestion();
            } else {
                // Chuyển sang Activity kết quả
                Intent openTopicIntent = new Intent(HocNhapTu.this, KetQuaHocNhapTu.class);
                openTopicIntent.putExtra("correctAnswers", correctAnswers);
                startActivity(openTopicIntent);

                // Reset trạng thái ban đầu
                currentQuestionIndex = 0;
                correctAnswers = 0;
                tvCountAnswers.setText("0");
//                showQuestion();
                finish();
            }

            edtNhapDapAn.setText("");
        });
    }

    private void getDataFromFirestore() {
        db.collection("vocabularies")
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        // Xử lý dữ liệu trả về từ Firestore
                        int count = 0;  // Biến đếm số câu hỏi đã tải
                        for (QueryDocumentSnapshot document : task.getResult()) {
                            String question = document.getString("definition");
                            String answer = document.getString("word");

                            // Thêm câu hỏi và đáp án vào danh sách nếu chưa đủ số câu hỏi
                            if (question != null && answer != null && count < totalQuestions) {
                                questions.add(question);
                                answers.add(answer);
                                count++;
                            }

                            // Nếu đã đủ số câu hỏi, thoát khỏi vòng lặp
                            if (count >= totalQuestions) {
                                break;
                            }
                        }

                        // Kiểm tra nếu dữ liệu đã được tải thành công, mới hiển thị câu hỏi
                        if (!questions.isEmpty()) {
                            showQuestion();
                        } else {
                            Toast.makeText(HocNhapTu.this, "Không có dữ liệu câu hỏi!", Toast.LENGTH_SHORT).show();
                        }
                    } else {
                        Toast.makeText(HocNhapTu.this, "Lỗi khi lấy dữ liệu từ Firestore", Toast.LENGTH_SHORT).show();
                    }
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

    private void showQuestion() {
        // Kiểm tra tránh lỗi IndexOutOfBoundsException
        if (currentQuestionIndex < questions.size()) {
            tvTuVung.setText(questions.get(currentQuestionIndex));
            tvCountAnswers.setText(String.valueOf(currentQuestionIndex + 1));
        }
    }
}
