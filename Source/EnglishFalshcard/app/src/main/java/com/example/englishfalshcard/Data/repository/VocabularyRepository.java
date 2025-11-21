package com.example.englishfalshcard.Data.repository;

import android.content.Context;

import androidx.lifecycle.LiveData;

import com.example.englishfalshcard.Data.local.AppDatabase;
import com.example.englishfalshcard.Data.local.dao.VocabularyDao;
import com.example.englishfalshcard.Model.Participant;
import com.example.englishfalshcard.Model.Vocabulary;
import com.example.englishfalshcard.Data.firestore.FirestoreVocabularyRepository;
import com.google.android.gms.tasks.Task;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.List;
public class VocabularyRepository {
    private VocabularyDao vocabularyDao;
    private FirestoreVocabularyRepository firestoreVocabularyRepository;
    private FirebaseFirestore db = FirebaseFirestore.getInstance();
    public VocabularyRepository(Context context) {
        AppDatabase db = AppDatabase.getInstance(context);
        vocabularyDao = db.vocabularyDao();
        firestoreVocabularyRepository = new FirestoreVocabularyRepository();
    }
    // Lấy tất cả từ vựng từ Room
//    public LiveData<List<Vocabulary>> getAllVocabulariesFromRoom() {
//        return vocabularyDao.getAllVocabularies();
//    }
    // Lấy tất cả từ vựng từ Firestore
    public Task<List<Vocabulary>> getAllVocabulariesFromFirestore() {
        return firestoreVocabularyRepository.getAllVocabularies().continueWith(task -> {
            if (task.isSuccessful()) {
                return task.getResult().toObjects(Vocabulary.class); // Chuyển đổi dữ liệu trả về thành List<Vocabulary>
            } else {
                return null;
            }
        });
    }
    public Task<QuerySnapshot> getDescriptionByWord(String word) {
        return firestoreVocabularyRepository.getDescriptionByWord(word);
    }
    // Cập nhật trạng thái yêu thích của từ vựng trong topic
    // Thêm từ vựng vào Room
//    public void insertVocabulary(Vocabulary vocabulary) {
//        new Thread(() -> vocabularyDao.insert(vocabulary)).start();
//    }
    // Thêm từ vựng vào Firestore
    public Task<Void> addVocabularyToFirestore(Vocabulary vocabulary) {
        return firestoreVocabularyRepository.addVocabulary(vocabulary);
    }
    // Cập nhật từ vựng vào Firestore
    public Task<Void> updateVocabularyInFirestore(String vocabularyId, Vocabulary vocabulary) {
        return firestoreVocabularyRepository.updateVocabulary(vocabularyId, vocabulary);
    }
    // Xóa từ vựng từ Firestore
    public Task<Void> deleteVocabularyFromFirestore(String vocabularyId) {
        return firestoreVocabularyRepository.deleteVocabulary(vocabularyId);
    }

}
