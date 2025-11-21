package com.example.englishfalshcard.Viewmodel;

import android.app.Application;

import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import com.example.englishfalshcard.Model.Vocabulary;
import com.example.englishfalshcard.Data.repository.VocabularyRepository;
import com.google.android.gms.tasks.Task;

import java.util.List;

public class VocabularyViewModel extends AndroidViewModel {
    private VocabularyRepository repository;
    public VocabularyViewModel(Application application) {
        super(application);
        repository = new VocabularyRepository(application); // Tạo một đối tượng VocabularyRepository
    }
//    // Lấy tất cả từ vựng từ Room
//    public LiveData<List<Vocabulary>> getAllVocabulariesFromRoom() {
//        return repository.getAllVocabulariesFromRoom();
//    }
    // Lấy tất cả từ vựng từ Firestore
    public Task<List<Vocabulary>> getAllVocabulariesFromFirestore() {
        return repository.getAllVocabulariesFromFirestore();
    }
//    // Thêm từ vựng vào Room
//    public void insertVocabulary(Vocabulary vocabulary) {
//        repository.insertVocabulary(vocabulary);
//    }
    // Thêm từ vựng vào Firestore
    public Task<Void> addVocabularyToFirestore(Vocabulary vocabulary) {
        return repository.addVocabularyToFirestore(vocabulary);
    }
    // Cập nhật từ vựng vào Firestore
    public Task<Void> updateVocabularyInFirestore(String vocabularyId, Vocabulary vocabulary) {
        return repository.updateVocabularyInFirestore(vocabularyId, vocabulary);
    }
    // Xóa từ vựng từ Firestore
    public Task<Void> deleteVocabularyFromFirestore(String vocabularyId) {
        return repository.deleteVocabularyFromFirestore(vocabularyId);
    }
}
