package com.example.englishfalshcard.Data.firestore;
import androidx.lifecycle.LiveData;

import com.example.englishfalshcard.Model.Achievement;
import com.google.firebase.firestore.FirebaseFirestore;

import com.google.android.gms.tasks.Task;

import java.util.List;

public class FirestoreAchievementRepository {

    private FirebaseFirestore db;

    public FirestoreAchievementRepository() {
        db = FirebaseFirestore.getInstance();
    }

    // Thêm thành tựu vào Firestore
    public Task<Void> addAchievement(Achievement achievement) {
        return db.collection("achievements").document(achievement.getId()).set(achievement);
    }

    // Lấy thành tựu từ Firestore theo ID
    public Task<Achievement> getAchievementById(String achievementId) {
        return db.collection("achievements").document(achievementId).get()
                .continueWith(task -> {
                    if (task.isSuccessful()) {
                        return task.getResult().toObject(Achievement.class);
                    }
                    return null;
                });
    }
    public LiveData<List<Achievement>> getAllAchievements() {
      return null ; // sua lai sau
    }
    public Task<Void> updateAchievement(String achievementId, Achievement achievement) {
        return db.collection("achievements").document(achievementId).set(achievement);
    }
}
