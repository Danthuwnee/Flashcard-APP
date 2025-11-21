package com.example.englishfalshcard.Ui.main.main;



import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.SeekBar;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.Spinner;
import android.widget.ArrayAdapter;
import androidx.appcompat.app.AppCompatActivity;
import com.example.englishfalshcard.R;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.List;

public class CaiDatHocNhapTu extends AppCompatActivity {
    private static final String TAG = "CaiDatHocNhapTu";
    private Spinner spinnerDifficulty;
    private SeekBar seekBarQuestions;
    private EditText tvQuestionsCount;
    private Button btn_batdau;
    String topicId;
private ImageView image_close1;
    private SharedPreferences sharedPreferences;
    private static final String PREF_NAME = "appSettings";
    private static final String SOUND_KEY = "soundEnabled";
    private static final String DIFFICULTY_KEY = "difficultyLevel";
    private static final String QUESTIONS_KEY = "questionsCount";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.caidathocnhaptu);

        // Khởi tạo các thành phần UI
        image_close1 = findViewById(R.id.image_close1);

        spinnerDifficulty = findViewById(R.id.spinner_difficulty);
        seekBarQuestions = findViewById(R.id.seekbar_questions);
        tvQuestionsCount = findViewById(R.id.tv_questions_count);
        btn_batdau = findViewById(R.id.btn_batdau);

        image_close1.setOnClickListener(view -> {
            // Tạo một Intent mới để mở InfomationTopic
            Intent openTopicIntent = new Intent(CaiDatHocNhapTu.this, InfomationTopic.class);

            // Thêm dữ liệu vào Intent
            openTopicIntent.putExtra("topicId", topicId);

            // Khởi tạo Activity mới
            startActivity(openTopicIntent);

            // Kết thúc Activity hiện tại (nếu cần)
            finish();
        });
        // Khởi tạo SharedPreferences để lưu cài đặt
        sharedPreferences = getSharedPreferences(PREF_NAME, MODE_PRIVATE);

        // Đọc cài đặt đã lưu từ SharedPreferences
        loadSettings();

        // Thiết lập sự kiện thay đổi giá trị SeekBar
        seekBarQuestions.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                // Cập nhật số câu hỏi trong EditText
                tvQuestionsCount.setText(String.valueOf(progress));
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        // Cài đặt Spinner cho độ khó
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(this,
                R.array.difficulty_levels, android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerDifficulty.setAdapter(adapter);




        topicId = getIntent().getStringExtra("topicId");
        if (topicId != null) {
            // Xử lý topicId (ví dụ: tải dữ liệu liên quan đến topicId từ Firestore)
            loadTopicFromFirestore(topicId);
        } else {
            Toast.makeText(this, "Không có dữ liệu topicId", Toast.LENGTH_SHORT).show();
        }


        // Xử lý sự kiện khi người dùng nhấn nút lưu cài đặt
        btn_batdau.setOnClickListener(View->{
                    Intent intent = new Intent(CaiDatHocNhapTu.this, HocNhapTu.class);
                    intent.putExtra("topicId", topicId);
            int questionsCount = Integer.parseInt(tvQuestionsCount.getText().toString());
            intent.putExtra("totalQuestions", questionsCount); // Truyền qua Intent
                    startActivity(intent);
                    finish();
                });
    }

    // Đọc cài đặt đã lưu từ SharedPreferences
    private void loadSettings() {
        boolean soundEnabled = sharedPreferences.getBoolean(SOUND_KEY, true); // Mặc định bật âm thanh
        int difficultyLevel = sharedPreferences.getInt(DIFFICULTY_KEY, 0); // Mặc định độ khó là 0 (độ khó dễ nhất)
        int questionsCount = sharedPreferences.getInt(QUESTIONS_KEY, 44); // Mặc định 10 câu hỏi

        // Thiết lập trạng thái ban đầu
        spinnerDifficulty.setSelection(difficultyLevel);
        seekBarQuestions.setProgress(questionsCount);
        tvQuestionsCount.setText(String.valueOf(questionsCount));
    }

    // Lưu cài đặt vào SharedPreferences
    private void saveSettings() {
        // Lấy dữ liệu từ UI
        int difficultyLevel = spinnerDifficulty.getSelectedItemPosition();
        int questionsCount = seekBarQuestions.getProgress();

        // Lưu các giá trị vào SharedPreferences
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putInt(DIFFICULTY_KEY, difficultyLevel);
        editor.putInt(QUESTIONS_KEY, questionsCount);
        editor.apply();

        // Thông báo người dùng đã lưu cài đặt
        Toast.makeText(this, "Cài đặt đã được lưu!", Toast.LENGTH_SHORT).show();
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
