package com.example.englishfalshcard.Ui.main.main;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Switch;

import androidx.appcompat.app.AppCompatActivity;

import com.example.englishfalshcard.R;

public class Settingflashcard extends AppCompatActivity {
    private Switch switchShuffle, switchAutoSpeak, switchSwapLanguages, switchStarred;
    private Button btnSaveSettings;
    private SharedPreferences sharedPreferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settingflashcard);

        // Initialize views
        switchShuffle = findViewById(R.id.switch_shuffle);
        switchAutoSpeak = findViewById(R.id.switch_auto_speak);
        switchSwapLanguages = findViewById(R.id.switch_swap_languages);
        switchStarred = findViewById(R.id.switch_starred);
        btnSaveSettings = findViewById(R.id.btn_save_settings);

        // Load saved preferences
        sharedPreferences = getSharedPreferences("FlashcardSettings", MODE_PRIVATE);
        loadSettings();

        // Save settings on button click
        btnSaveSettings.setOnClickListener(v -> {
            saveSettings();
            Intent intent = new Intent(this, LearnFlashcard.class);
            startActivity(intent);
            finish();
        });
    }

    private void loadSettings() {
        switchShuffle.setChecked(sharedPreferences.getBoolean("shuffle", false));
        switchAutoSpeak.setChecked(sharedPreferences.getBoolean("autoSpeak", true));
        switchSwapLanguages.setChecked(sharedPreferences.getBoolean("swapLanguages", false));
        switchStarred.setChecked(sharedPreferences.getBoolean("starredOnly", false));
    }

    private void saveSettings() {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putBoolean("shuffle", switchShuffle.isChecked());
        editor.putBoolean("autoSpeak", switchAutoSpeak.isChecked());
        editor.putBoolean("swapLanguages", switchSwapLanguages.isChecked());
        editor.putBoolean("starredOnly", switchStarred.isChecked());
        editor.apply();
    }
}
