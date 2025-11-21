package com.example.englishfalshcard.Data.firestore;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.englishfalshcard.Model.Topic;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QuerySnapshot;
import com.google.android.gms.tasks.Task;

import java.util.ArrayList;
import java.util.List;

public class FirestoreTopicRepository {
    private FirebaseFirestore db;

    public FirestoreTopicRepository() {
        db = FirebaseFirestore.getInstance();
    }
    // Thêm Topic vào Firestore
    public Task<DocumentReference> addTopic(Topic topic) {
        return db.collection("topics").document(topic.getId()).set(topic)
                .continueWith(task -> {
                    if (task.isSuccessful()) {
                        // Trả về DocumentReference nếu thêm thành công
                        return db.collection("topics").document(topic.getId());
                    } else {
                        // Trả về null nếu có lỗi
                        return null;
                    }
                });
    }

    // Lấy tất cả Topics từ Firestore
    public LiveData<List<Topic>> getAllTopics() {
        MutableLiveData<List<Topic>> topicsLiveData = new MutableLiveData<>();
        db.collection("topics")
                .whereEqualTo("locked", false) // Lọc các Topic có isLocked = false
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        QuerySnapshot querySnapshot = task.getResult();
                        if (querySnapshot != null) {
                            List<Topic> topics = new ArrayList<>();
                            querySnapshot.getDocuments().forEach(document -> {
                                Topic topic = document.toObject(Topic.class); // Chuyển đổi từ DocumentSnapshot
                                if (topic != null) {
                                    topics.add(topic);
                                }
                            });
                            topicsLiveData.setValue(topics);
                        }
                    } else {
                        topicsLiveData.setValue(null); // Đặt null nếu có lỗi
                    }
                });
        return topicsLiveData;
    }

    // Cập nhật Topic trên Firestore
    public Task<Void> updateTopic(String topicId, Topic topic) {
        return db.collection("topics").document(topicId).set(topic);
    }
    // Xóa Topic từ Firestore
    public Task<Void> deleteTopic(String topicId) {
        return db.collection("topics").document(topicId).delete();
    }

}
