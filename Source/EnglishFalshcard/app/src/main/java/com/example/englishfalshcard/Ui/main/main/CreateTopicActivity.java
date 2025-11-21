package com.example.englishfalshcard.Ui.main.main;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.ImageView;
import android.widget.EditText;
import android.widget.Switch;
import android.widget.Toast;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.appcompat.app.AppCompatActivity;
import com.example.englishfalshcard.Model.Topic;
import com.example.englishfalshcard.Model.User;
import com.example.englishfalshcard.Model.Vocabulary;
import com.example.englishfalshcard.R;
import com.example.englishfalshcard.Ui.adapter.VocabularyTermAdapter;
import com.example.englishfalshcard.Viewmodel.UserViewModel;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.WriteBatch;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;

public class CreateTopicActivity extends AppCompatActivity {

    private EditText editTextTopicTitle, editTextTopicDescription;
    private ImageView btnSaveTopic, btnback, buttonAddVocabularyTerm, btninputcsv;
    private Switch islock;
    private RecyclerView recyclerView;
    private FirebaseAuth firebaseAuth;
    private VocabularyTermAdapter adapter;
    private ArrayList<Vocabulary> vocabularyList;
    private FirebaseFirestore db = FirebaseFirestore.getInstance();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_topic);

        // Ánh xạ view
        recyclerView = findViewById(R.id.recyclerViewVocabularyTerms);
        editTextTopicTitle = findViewById(R.id.editTextTopicTitle);
        editTextTopicDescription = findViewById(R.id.editTextTopicDescription);
        btnSaveTopic = findViewById(R.id.btnSaveTopic);
        btnback = findViewById(R.id.btnBack);
        islock = findViewById(R.id.islock);
        btninputcsv = findViewById(R.id.btninputcsv);
        buttonAddVocabularyTerm = findViewById(R.id.buttonAddWord);

        // Khởi tạo danh sách từ vựng
        vocabularyList = new ArrayList<>();
        vocabularyList.add(new Vocabulary("", "")); // Thêm một mục trống vào danh sách

        // Cấu hình RecyclerView
        adapter = new VocabularyTermAdapter(vocabularyList);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        // Xử lý sự kiện khi nhấn nút "Quay lại"
        btnback.setOnClickListener(view -> onBackPressed());

        // Xử lý khi nhấn nút "Thêm từ vựng"
        buttonAddVocabularyTerm.setOnClickListener(v -> {
            vocabularyList.add(new Vocabulary("", "")); // Thêm mục trống
            adapter.notifyItemInserted(vocabularyList.size() - 1);
            recyclerView.scrollToPosition(vocabularyList.size() - 1);
        });

        // Xử lý khi chọn file CSV
        btninputcsv.setOnClickListener(view -> {
            Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
            intent.setType("text/csv");
            startActivityForResult(intent, 1); // Gửi yêu cầu chọn file
        });

        // Firebase Auth
        firebaseAuth = FirebaseAuth.getInstance();
        UserViewModel userViewModel = new UserViewModel(getApplication());

        // Lưu topic
        btnSaveTopic.setOnClickListener(view -> {
            String topicTitle = editTextTopicTitle.getText().toString().trim();
            String topicDescription = editTextTopicDescription.getText().toString().trim();
            boolean islockChecked = islock.isChecked();

            if (TextUtils.isEmpty(topicTitle) || TextUtils.isEmpty(topicDescription)) {
                Toast.makeText(this, "Please fill in all fields", Toast.LENGTH_SHORT).show();
                return;
            }
            if (vocabularyList.isEmpty()) {
                Toast.makeText(this, "Please add at least one vocabulary term", Toast.LENGTH_SHORT).show();
                return;
            }

            FirebaseUser currentUser = firebaseAuth.getCurrentUser();
            if (currentUser == null) {
                Toast.makeText(this, "You must be logged in to create a topic", Toast.LENGTH_SHORT).show();
                return;
            }

            userViewModel.getUserFromFirestore(currentUser.getUid()).addOnCompleteListener(task -> {
                if (task.isSuccessful() && task.getResult() != null) {
                    User user = task.getResult();

                    // Lưu danh sách từ vựng
                    saveVocabularyList(vocabularyList, vocabularyIds -> {
                        if (vocabularyIds != null) {
                            saveTopic(topicTitle, topicDescription, islockChecked, vocabularyIds, user);
                        } else {
                            Toast.makeText(this, "Failed to save vocabulary list", Toast.LENGTH_SHORT).show();
                        }
                    });
                } else {
                    Toast.makeText(this, "Failed to fetch user data", Toast.LENGTH_SHORT).show();
                }
            });
        });
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (resultCode == RESULT_OK && data != null) {
            Uri uri = data.getData();
            if (uri != null) {
                if (requestCode == 1) {
                    readCsvFile(uri);
                } else if (requestCode >= 0 && requestCode < vocabularyList.size()) {
                    adapter.handleAudioResult(requestCode, uri, this); // Xử lý âm thanh
                }
            }
        }
    }

    private void readCsvFile(Uri uri) {
        try {
            // Đọc file CSV
            InputStream inputStream = getContentResolver().openInputStream(uri);
            BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream));
            String line;
            List<Vocabulary> vocabList = new ArrayList<>();
            while ((line = reader.readLine()) != null) {
                String[] columns = line.split(",");
                if (columns.length == 2) {
                    Vocabulary vocabulary = new Vocabulary(columns[0].trim(), columns[1].trim());
                    vocabList.add(vocabulary);
                }
            }
            reader.close();

            // Cập nhật RecyclerView với từ vựng mới
            vocabularyList.clear();
            vocabularyList.addAll(vocabList);
            adapter.notifyDataSetChanged();
            Toast.makeText(this, "CSV file imported successfully", Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Failed to import CSV", Toast.LENGTH_SHORT).show();
        }
    }

    private void saveVocabularyList(ArrayList<Vocabulary> vocabularyList, VocabularySaveCallback callback) {
        ArrayList<String> vocabularyIds = new ArrayList<>();
        WriteBatch batch = db.batch();
        for (Vocabulary vocab : vocabularyList) {
            if (!TextUtils.isEmpty(vocab.getWord())) {
                DocumentReference docRef = db.collection("vocabularies").document(vocab.getId());
                batch.set(docRef, vocab);
                vocabularyIds.add(vocab.getId());
            }
        }
        batch.commit().addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                callback.onComplete(vocabularyIds);
            } else {
                callback.onComplete(null);
            }
        });
    }

    private void saveTopic(String title, String description, Boolean islock, ArrayList<String> vocabularyIds, User user) {
        FirebaseUser currentUser = firebaseAuth.getCurrentUser();
        if (currentUser == null) {
            Toast.makeText(this, "User is not logged in", Toast.LENGTH_SHORT).show();
            return;
        }

        // Tạo Topic mới
        Topic newTopic = new Topic(
                title,
                description,
                user.getName(),
                "", // URL ảnh nếu có
                islock,
                vocabularyIds,
                System.currentTimeMillis()
        );

        // Sử dụng WriteBatch để lưu đồng bộ
        WriteBatch batch = db.batch();
        DocumentReference topicRef = db.collection("topics").document(newTopic.getId());
        batch.set(topicRef, newTopic);

        // Cập nhật danh sách topicIds trong tài liệu người dùng
        DocumentReference userRef = db.collection("users").document(currentUser.getUid());
        batch.update(userRef, "topics", FieldValue.arrayUnion(topicRef.getId()));

        batch.commit().addOnSuccessListener(aVoid -> {
            Toast.makeText(this, "Topic created successfully", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(this, MainActivity.class);
            startActivity(intent);
            finish();
        }).addOnFailureListener(e -> {
            Toast.makeText(this, "Failed to create topic", Toast.LENGTH_SHORT).show();
        });
    }

    // Interface callback cho kết quả lưu danh sách từ vựng
    public interface VocabularySaveCallback {
        void onComplete(ArrayList<String> vocabularyIds);
    }
}
