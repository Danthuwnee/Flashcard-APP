package com.example.englishfalshcard.Data.repository;

import android.content.Context;

import androidx.lifecycle.LiveData;
import com.example.englishfalshcard.Data.local.AppDatabase;
import com.example.englishfalshcard.Data.local.dao.TopicDao;
import com.example.englishfalshcard.Model.Topic;
import com.example.englishfalshcard.Data.firestore.FirestoreTopicRepository;
import com.google.android.gms.tasks.Task;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.QuerySnapshot;
import java.util.List;

public class TopicRepository {
//    private TopicDao topicDao;
    private FirestoreTopicRepository firestoreTopicRepository;

    public TopicRepository(Context context) {
        AppDatabase db = AppDatabase.getInstance(context);
//        topicDao = db.topicDao();
        firestoreTopicRepository = new FirestoreTopicRepository();
    }

//    // Thêm Topic vào Room
//    public void insertTopic(Topic topic) {
//        new Thread(() -> topicDao.insert(topic)).start();
//    }
//
//    // Lấy tất cả Topics từ Room sắp xếp theo ngày tạo
//    public LiveData<List<Topic>> getAllTopicsSortedByDate() {
//        return topicDao.getAllTopicsSortedByDate();
//    }

    // Thêm Topic vào Firestore
    public Task<DocumentReference> addTopicToFirestore(Topic topic) {
        return firestoreTopicRepository.addTopic(topic);
    }

    // Lấy tất cả Topics từ Firestore
//    public Task<List<Topic>> getAllTopicsFromFirestore() {
//        return firestoreTopicRepository.getAllTopics().continueWith(task -> {
//            if (task.isSuccessful()) {
//                QuerySnapshot snapshot = task.getResult();
//                return snapshot.toObjects(Topic.class); // Chuyển đổi dữ liệu trả về thành list Topic
//            } else {
//                return null;
//            }
//        });
//    }

    // Cập nhật Topic trên Firestore
    public Task<Void> updateTopicOnFirestore(String topicId, Topic topic) {
        return firestoreTopicRepository.updateTopic(topicId, topic);
    }

    // Xóa Topic từ Firestore
    public Task<Void> deleteTopicFromFirestore(String topicId) {
        return firestoreTopicRepository.deleteTopic(topicId);
    }


    public LiveData<List<Topic>> getAllTopicsFromFirestore() {
        return firestoreTopicRepository.getAllTopics();
    }
}



