package com.example.englishfalshcard.Ui.main.main;

import android.animation.ObjectAnimator;
import android.content.Intent;
import android.os.Bundle;
import android.speech.tts.TextToSpeech;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.LinearLayout;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.lifecycle.ViewModelProvider;
import com.example.englishfalshcard.Model.Vocabulary;
import com.example.englishfalshcard.R;
import com.example.englishfalshcard.Viewmodel.TopicViewModel;

import java.util.List;

public class LearnFlashcard extends AppCompatActivity {
    private List<Vocabulary> vocabularies;
    private int currentPosition = 0;
    private int correctCount = 0;
    private int wrongCount = 0;

    private TextView tvWord, tvMeaning, progressText;
    private LinearLayout frontCard, backCard;
    private CardView cardView;
    private ImageView btndung, btnsai;
    private TextToSpeech textToSpeech;
    private TopicViewModel topicViewModel;
    private String topicId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_learn_flashcard);
        topicId = getIntent().getStringExtra("topicId");
        // Initialize views
        tvWord = findViewById(R.id.tvEnglishWord);
        tvMeaning = findViewById(R.id.tvVietnameseWord);
        progressText = findViewById(R.id.progressText);
        frontCard = findViewById(R.id.frontCard);
        backCard = findViewById(R.id.backCard);
        cardView = findViewById(R.id.cardView);
        btndung = findViewById(R.id.btndung);
        btnsai = findViewById(R.id.btnsai);
        // Initialize TextToSpeech
        textToSpeech = new TextToSpeech(this, status -> {
            if (status == TextToSpeech.SUCCESS) {
                textToSpeech.setLanguage(java.util.Locale.ENGLISH);
            }
        });
        // ViewModel setup
        topicViewModel = new ViewModelProvider(this).get(TopicViewModel.class);
        topicViewModel.getVocabularyListByTopicID(topicId).observe(this, vocabList -> {
            if (vocabList != null && !vocabList.isEmpty()) {
                vocabularies = vocabList;
                updateFlashcardView();
                updateProgress();
            }
        });
        // Add listeners for buttons
        btndung.setOnClickListener(v -> handleAnswer(true));
        btnsai.setOnClickListener(v -> handleAnswer(false));
        // Add click listener to flip the card
        frontCard.setOnClickListener(v -> flipCard());
        backCard.setOnClickListener(v -> flipCard());
    }
    private void handleAnswer(boolean isCorrect) {
        // Cập nhật số lượng câu đúng/sai
        if (isCorrect) {
            correctCount++;
        } else {
            wrongCount++;
        }
        // Chuyển sang flashcard tiếp theo
        currentPosition++;
        if (currentPosition < vocabularies.size()) {
            updateFlashcardView();
            updateProgress();
        } else {
            // Nếu đã hoàn thành, hiển thị thông báo
            showCompletionDialog();
        }
    }

    private void updateFlashcardView() {
        Vocabulary currentVoca = vocabularies.get(currentPosition);
        tvWord.setText(currentVoca.getWord());
        tvMeaning.setText(currentVoca.getDefinition());
        backCard.setVisibility(View.GONE); // Ban đầu chỉ hiển thị mặt trước
        frontCard.setVisibility(View.VISIBLE);
    }

    private void flipCard() {
        if (frontCard.getVisibility() == View.VISIBLE) {
            ObjectAnimator rotation = ObjectAnimator.ofFloat(frontCard, "rotationY", 0f, 90f);
            rotation.setDuration(300);
            rotation.start();

            rotation.addListener(new android.animation.AnimatorListenerAdapter() {
                @Override
                public void onAnimationEnd(android.animation.Animator animation) {
                    frontCard.setVisibility(View.GONE);
                    backCard.setVisibility(View.VISIBLE);

                    ObjectAnimator rotationBack = ObjectAnimator.ofFloat(backCard, "rotationY", -90f, 0f);
                    rotationBack.setDuration(300);
                    rotationBack.start();
                }
            });
        } else {
            ObjectAnimator rotation = ObjectAnimator.ofFloat(backCard, "rotationY", 0f, -90f);
            rotation.setDuration(300);
            rotation.start();

            rotation.addListener(new android.animation.AnimatorListenerAdapter() {
                @Override
                public void onAnimationEnd(android.animation.Animator animation) {
                    backCard.setVisibility(View.GONE);
                    frontCard.setVisibility(View.VISIBLE);

                    ObjectAnimator rotationBack = ObjectAnimator.ofFloat(frontCard, "rotationY", 90f, 0f);
                    rotationBack.setDuration(300);
                    rotationBack.start();
                }
            });
        }
    }

    private void updateProgress() {
        String progress = (currentPosition + 1) + "/" + vocabularies.size();
        progressText.setText(progress);
    }

    private void showCompletionDialog() {
        // Tạo thông báo hoàn thành
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Hoàn thành");
        builder.setMessage("Bạn đã hoàn thành học flashcard.\n" +
                "Số câu đúng: " + correctCount + "\n" +
                "Số câu sai: " + wrongCount);

        builder.setPositiveButton("OK", (dialog, which) -> {
            // Quay lại màn hình chi tiết topic
            finish(); // Kết thúc activity hiện tại
        });
        builder.setCancelable(false); // Không cho hủy bỏ bằng cách nhấn ra ngoài
        builder.show();
    }
    @Override
    protected void onDestroy() {
        if (textToSpeech != null) {
            textToSpeech.shutdown();
        }
        super.onDestroy();
    }
}
