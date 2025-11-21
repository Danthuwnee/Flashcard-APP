package com.example.englishfalshcard.Ui.main.main;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.preference.PreferenceManager;
import android.widget.Button;
import android.widget.NumberPicker;
import android.widget.Switch;
import androidx.appcompat.app.AppCompatActivity;
import com.example.englishfalshcard.R;

public class settingtest extends AppCompatActivity {

    private int numberOfQuestions;
    private int difficultyLevel;
    private boolean showInEnglish;
    private boolean showInVietnamese;
    String topicId;
    private NumberPicker numberPicker;
    private Switch switchShowInEnglish;
    private Switch switchShowInVietnamese;
    private Button saveButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.caidattest);

        // Ánh xạ các thành phần giao diện
        numberPicker = findViewById(R.id.question_count_value);
        switchShowInEnglish = findViewById(R.id.switch_show_in_english);
        switchShowInVietnamese = findViewById(R.id.switch_show_in_vietnamese);
        saveButton = findViewById(R.id.start_test_button);

        // Thiết lập giá trị mặc định cho NumberPicker
        numberPicker.setMinValue(1);
        numberPicker.setMaxValue(40);
        numberPicker.setValue(20);

        // Tải dữ liệu cài đặt đã lưu
        loadSettings();

        // Gán trạng thái mặc định cho các Switch
        switchShowInEnglish.setChecked(showInEnglish);
        switchShowInVietnamese.setChecked(showInVietnamese);

        // Xử lý sự kiện nút "Bắt đầu kiểm tra"
        saveButton.setOnClickListener(v -> {
            // Lưu lại cài đặt của người dùng
            setNumberOfQuestions(numberPicker.getValue());
            setLanguagePreferences(switchShowInEnglish.isChecked(), switchShowInVietnamese.isChecked());
            saveSettings();
            Intent intent = getIntent();
            topicId = intent.getStringExtra("topicId");

            // Truyền thông tin cài đặt qua Intent
            Intent testIntent = new Intent(settingtest.this, TestActivity.class);
            testIntent.putExtra("numberOfQuestions", numberOfQuestions);
            testIntent.putExtra("difficultyLevel", difficultyLevel);
            testIntent.putExtra("showInEnglish", showInEnglish);
            testIntent.putExtra("showInVietnamese", showInVietnamese);
            testIntent.putExtra("topicId", topicId);
            startActivity(testIntent);
        });
    }

    private void loadSettings() {
        SharedPreferences preferences = PreferenceManager.getDefaultSharedPreferences(this);
        numberOfQuestions = preferences.getInt("numberOfQuestions", 20);
        difficultyLevel = preferences.getInt("difficultyLevel", 1);
        showInEnglish = preferences.getBoolean("showInEnglish", false);
        showInVietnamese = preferences.getBoolean("showInVietnamese", true);
    }

    private void saveSettings() {
        SharedPreferences preferences = PreferenceManager.getDefaultSharedPreferences(this);
        SharedPreferences.Editor editor = preferences.edit();
        editor.putInt("numberOfQuestions", numberOfQuestions);
        editor.putInt("difficultyLevel", difficultyLevel);
        editor.putBoolean("showInEnglish", showInEnglish);
        editor.putBoolean("showInVietnamese", showInVietnamese);
        editor.apply();
    }

    private void setNumberOfQuestions(int number) {
        this.numberOfQuestions = number;
    }

    private void setLanguagePreferences(boolean showInEnglish, boolean showInVietnamese) {
        this.showInEnglish = showInEnglish;
        this.showInVietnamese = showInVietnamese;
    }
}
