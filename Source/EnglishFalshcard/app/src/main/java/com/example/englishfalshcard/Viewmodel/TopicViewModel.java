package com.example.englishfalshcard.Viewmodel;
import android.app.Application;
import android.text.TextUtils;

import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.englishfalshcard.Model.Topic;
import com.example.englishfalshcard.Data.repository.TopicRepository;
import com.example.englishfalshcard.Model.Vocabulary;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class TopicViewModel extends AndroidViewModel {
    private final MutableLiveData<List<Topic>> topicsLiveData = new MutableLiveData<>();
    private final MutableLiveData<List<Vocabulary>> vocabularyLiveData = new MutableLiveData<>();
    private final FirebaseFirestore db = FirebaseFirestore.getInstance();
    private final FirebaseAuth firebaseAuth = FirebaseAuth.getInstance();
    private TopicRepository repository;
    public TopicViewModel(Application application) {
        super(application);
        repository = new TopicRepository(application);
    }

//    public LiveData<List<Topic>> getTopicsFromRoom() {
//        return repository.getAllTopicsSortedByDate();
//    }

    public LiveData<List<Topic>> getTopicsFromFirestore() {
        return repository.getAllTopicsFromFirestore();
    }
    public LiveData<List<Topic>> getTopicsforuseridFromFirestore() {
        loadTopicsForCurrentUser(); // Chỉ tải topic của người dùng hiện tại
        return topicsLiveData;
    }

    private void loadTopicsForCurrentUser() {
        String currentUserId = firebaseAuth.getCurrentUser().getUid();

        // Bước 1: Lấy thông tin người dùng hiện tại (để lấy tên)
        db.collection("users").document(currentUserId)
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        String creatorName = documentSnapshot.getString("name"); // Lấy tên người dùng
                        if (!TextUtils.isEmpty(creatorName)) {
                            fetchTopicsByCreatorName(creatorName); // Bước 2: Tìm các topic theo tên
                        } else {
                            topicsLiveData.setValue(new ArrayList<>()); // Nếu không có tên
                        }
                    } else {
                        topicsLiveData.setValue(new ArrayList<>()); // Không tìm thấy người dùng
                    }
                })
                .addOnFailureListener(e -> {
                    topicsLiveData.setValue(null); // Xử lý lỗi
                });
    }

    // Bước 2: Lấy danh sách các topic dựa trên topicId
    // Lấy danh sách các topic được tạo bởi tên người dùng
    private void fetchTopicsByCreatorName(String creatorName) {
        db.collection("topics")
                .whereEqualTo("createdByName", creatorName) // Lọc theo trường creatorName
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    List<Topic> topics = new ArrayList<>();
                    queryDocumentSnapshots.forEach(document -> {
                        Topic topic = document.toObject(Topic.class);
                        topics.add(topic);
                    });
                    topicsLiveData.setValue(topics); // Cập nhật LiveData với danh sách topic
                })
                .addOnFailureListener(e -> {
                    topicsLiveData.setValue(null); // Xử lý lỗi
                });
    }
//    public void insertTopic(Topic topic) {
//        repository.insertTopic(topic);
//    }
    public LiveData<List<Vocabulary>> getVocabularyListByTopicID(String topicID) {
        loadVocabularyForTopic(topicID);
        return vocabularyLiveData;
    }

    private void loadVocabularyForTopic(String topicID) {
        db.collection("topics")
                .document(topicID)  // Truy vấn tài liệu topic theo topicID
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        // Lấy mảng vocabularies từ tài liệu
                        List<String> vocabularyIds = (List<String>) documentSnapshot.get("vocabularyIds");
                        if (vocabularyIds != null && !vocabularyIds.isEmpty()) {
                            // Gọi phương thức để lấy từ vựng chi tiết từ vocabularies
                            loadVocabularyDetails(vocabularyIds);
                        }
                    }
                })
                .addOnFailureListener(e -> {
                    vocabularyLiveData.setValue(null); // Xử lý lỗi
                });
    }

    private void loadVocabularyDetails(List<String> vocabularyIds) {
        // Truy vấn các từ vựng dựa trên danh sách ID
        db.collection("vocabularies")
                .whereIn("id", vocabularyIds) // Lọc theo các ID từ vựng
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    List<Vocabulary> vocabularies = new ArrayList<>();
                    for (DocumentSnapshot document : queryDocumentSnapshots) {
                        Vocabulary vocabulary = document.toObject(Vocabulary.class);
                        vocabularies.add(vocabulary);
                    }
                    vocabularyLiveData.setValue(vocabularies); // Cập nhật LiveData với từ vựng
                })
                .addOnFailureListener(e -> vocabularyLiveData.setValue(null)); // Xử lý lỗi
    }

    public Task<com.google.firebase.firestore.DocumentReference> addTopicToFirestore(Topic topic) {
        return repository.addTopicToFirestore(topic);
    }

    public Task<Void> updateTopicOnFirestore(String topicId, Topic topic) {
        return repository.updateTopicOnFirestore(topicId, topic);
    }

    public Task<Void> deleteTopicFromFirestore(String topicId) {
        return repository.deleteTopicFromFirestore(topicId);
    }

}
