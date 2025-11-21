package com.example.englishfalshcard.Data.firestore;
import com.example.englishfalshcard.Model.Vocabulary;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QuerySnapshot;
import com.google.android.gms.tasks.Task;

public class FirestoreVocabularyRepository {
    private FirebaseFirestore db;

    public FirestoreVocabularyRepository() {
        db = FirebaseFirestore.getInstance();
    }

    // Thêm từ vựng vào Firestore
    public Task<Void> addVocabulary(Vocabulary vocabulary) {
        // Convert Long to String
        return db.collection("vocabularies").document(String.valueOf(vocabulary.getId())).set(vocabulary);
    }

    // Lấy tất cả từ vựng từ Firestore
    public Task<QuerySnapshot> getAllVocabularies() {
        return db.collection("vocabularies").get();
    }

    // Cập nhật từ vựng trên Firestore
    public Task<Void> updateVocabulary(String vocabularyId, Vocabulary vocabulary) {
        return db.collection("vocabularies").document(vocabularyId).set(vocabulary);
    }

    // Xóa từ vựng từ Firestore
    public Task<Void> deleteVocabulary(String vocabularyId) {
        return db.collection("vocabularies").document(vocabularyId).delete();
    }
    public Task<QuerySnapshot> getDescriptionByWord(String word) {
        // Truy vấn dữ liệu từ Firestore
        return db.collection("vocabularies")
                .whereEqualTo("word", word)
                .get();
    }
}
