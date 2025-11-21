package com.example.englishfalshcard.Ui.main.main;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.ImageView;
import android.widget.EditText;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.englishfalshcard.Model.Topic;
import com.example.englishfalshcard.Model.Vocabulary;
import com.example.englishfalshcard.R;
import com.example.englishfalshcard.Ui.adapter.VocabularyTermAdapter;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.WriteBatch;
import java.util.ArrayList;

public class EditTopic extends AppCompatActivity {

    private TextView header_title;
    private EditText editTextTopicTitle, editTextTopicDescription;
    private ImageView btnSaveTopic, btnBack, buttonAddVocabularyTerm;
    private RecyclerView recyclerView;
    private Switch islock;
    private FirebaseAuth firebaseAuth;
    private FirebaseFirestore db;

    private VocabularyTermAdapter adapter;
    private ArrayList<Vocabulary> vocabularyList;
    private boolean isEditMode = false;
    private Topic currentTopic;

    private String topicId; // ID của Topic cần chỉnh sửa

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_topic);

        // Ánh xạ View
        recyclerView = findViewById(R.id.recyclerViewVocabularyTerms);
        editTextTopicTitle = findViewById(R.id.editTextTopicTitle);
        editTextTopicDescription = findViewById(R.id.editTextTopicDescription);
        btnSaveTopic = findViewById(R.id.btnSaveTopic);
        btnBack = findViewById(R.id.btnBack);
        islock = findViewById(R.id.islock);
        buttonAddVocabularyTerm = findViewById(R.id.buttonAddWord);
        header_title = findViewById(R.id.header_title);
        header_title.setText("Sửa Topic");

        firebaseAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();
        vocabularyList = new ArrayList<>();

        // Kiểm tra Intent để lấy topicId
        Intent intent = getIntent();
        if (intent != null && intent.hasExtra("topicId")) {
            isEditMode = true;
            topicId = intent.getStringExtra("topicId");
            loadTopicFromFirestore(topicId);
        } else {
            Toast.makeText(this, "Không tìm thấy Topic để chỉnh sửa", Toast.LENGTH_SHORT).show();
            finish();
        }

        // Cấu hình RecyclerView
        adapter = new VocabularyTermAdapter(vocabularyList);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        // Xử lý sự kiện khi nhấn nút "Quay lại"
        btnBack.setOnClickListener(view -> onBackPressed());

        // Xử lý sự kiện "Thêm từ vựng"
        buttonAddVocabularyTerm.setOnClickListener(v -> {
            vocabularyList.add(new Vocabulary("", "")); // Thêm mục trống
            adapter.notifyItemInserted(vocabularyList.size() - 1);
            recyclerView.scrollToPosition(vocabularyList.size() - 1);
        });

        // Xử lý sự kiện khi lưu Topic
        btnSaveTopic.setOnClickListener(view -> saveTopicData());
    }

    // Phương thức lưu danh sách từ vựng vào Firestore
    private void saveVocabularyList(ArrayList<Vocabulary> vocabularyList, final VocabularySaveCallback callback) {
        ArrayList<String> vocabularyIds = new ArrayList<>();
        WriteBatch batch = db.batch();

        for (Vocabulary vocab : vocabularyList) {
            if (TextUtils.isEmpty(vocab.getWord())) {
                continue; // Bỏ qua từ vựng rỗng
            }

            // Nếu từ vựng chưa có ID, tạo mới
            if (TextUtils.isEmpty(vocab.getId())) {
                DocumentReference newVocabRef = db.collection("vocabularies").document();
                vocab.setId(newVocabRef.getId()); // Tạo ID mới cho từ vựng
                batch.set(newVocabRef, vocab);
            } else {
                DocumentReference existingVocabRef = db.collection("vocabularies").document(vocab.getId());
                batch.set(existingVocabRef, vocab); // Cập nhật từ vựng
            }

            vocabularyIds.add(vocab.getId()); // Thêm ID từ vựng vào danh sách
        }

        // Commit batch
        batch.commit().addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                callback.onComplete(vocabularyIds);
            } else {
                callback.onComplete(null);
            }
        });
    }

    // Phương thức tải Topic từ Firestore
    private void loadTopicFromFirestore(String topicId) {
        db.collection("topics").document(topicId)
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        currentTopic = documentSnapshot.toObject(Topic.class);
                        if (currentTopic != null) {
                            editTextTopicTitle.setText(currentTopic.getName());
                            editTextTopicDescription.setText(currentTopic.getDescription());
                            islock.setChecked(currentTopic.isLocked());
                            if (currentTopic.getVocabularyIds() != null) {
                                // Tải danh sách từ vựng từ Firestore
                                for (String vocabId : currentTopic.getVocabularyIds()) {
                                    db.collection("vocabularies").document(vocabId)
                                            .get()
                                            .addOnSuccessListener(vocabDoc -> {
                                                if (vocabDoc.exists()) {
                                                    Vocabulary vocab = vocabDoc.toObject(Vocabulary.class);
                                                    if (vocab != null) {
                                                        vocabularyList.add(vocab);
                                                        adapter.notifyDataSetChanged();
                                                    }
                                                }
                                            });
                                }
                            }
                        }
                    } else {
                        Toast.makeText(this, "Topic không tồn tại", Toast.LENGTH_SHORT).show();
                        finish();
                    }
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Không thể tải dữ liệu Topic", Toast.LENGTH_SHORT).show();
                    finish();
                });
    }

    // Phương thức lưu dữ liệu topic vào Firestore
    private void saveTopicData() {
        String topicTitle = editTextTopicTitle.getText().toString().trim();
        String topicDescription = editTextTopicDescription.getText().toString().trim();

        if (TextUtils.isEmpty(topicTitle) || TextUtils.isEmpty(topicDescription)) {
            Toast.makeText(this, "Vui lòng điền đủ thông tin", Toast.LENGTH_SHORT).show();
            return;
        }

        if (vocabularyList.isEmpty()) {
            Toast.makeText(this, "Vui lòng thêm ít nhất một từ vựng", Toast.LENGTH_SHORT).show();
            return;
        }

        // Cập nhật topic
        currentTopic.setName(topicTitle);
        currentTopic.setDescription(topicDescription);
        currentTopic.setLocked(islock.isChecked());

        // Lưu danh sách từ vựng
        saveVocabularyList(vocabularyList, vocabularyIds -> {
            if (vocabularyIds != null) {
                // Cập nhật lại danh sách từ vựng trong topic
                currentTopic.setVocabularyIds(vocabularyIds);

                // Cập nhật topic vào Firestore
                db.collection("topics").document(currentTopic.getId())
                        .set(currentTopic)
                        .addOnSuccessListener(aVoid -> {
                            Toast.makeText(this, "Cập nhật Topic thành công", Toast.LENGTH_SHORT).show();
                            finish();
                        })
                        .addOnFailureListener(e -> {
                            Toast.makeText(this, "Không thể cập nhật Topic", Toast.LENGTH_SHORT).show();
                        });
            } else {
                Toast.makeText(this, "Không thể lưu từ vựng", Toast.LENGTH_SHORT).show();
            }
        });
    }

    // Interface Callback để nhận kết quả từ phương thức saveVocabularyList
    public interface VocabularySaveCallback {
        void onComplete(ArrayList<String> vocabularyIds);
    }
}
