package com.example.englishfalshcard.Data.repository;

import android.content.Context;

import androidx.lifecycle.LiveData;

import com.example.englishfalshcard.Data.local.AppDatabase;
import com.example.englishfalshcard.Data.local.dao.AchievementDao;
import com.example.englishfalshcard.Model.Achievement;
import com.example.englishfalshcard.Data.firestore.FirestoreAchievementRepository;

import com.google.android.gms.tasks.Task;

import java.util.List;

public class AchievementRepository {
//    private AchievementDao achievementDao;
    private FirestoreAchievementRepository firestoreAchievementRepository;

    public AchievementRepository(Context context) {
        AppDatabase db = AppDatabase.getInstance(context);
//        achievementDao = db.achievementDao();
        firestoreAchievementRepository = new FirestoreAchievementRepository();
    }

//    // Thêm thành tựu vào Room
//    public void insertAchievement(Achievement achievement) {
//        new Thread(() -> achievementDao.insert(achievement)).start();
//    }
//
//    // Lấy tất cả thành tựu từ Room
//    public LiveData<List<Achievement>> getAllAchievementsFromRoom() {
//        return achievementDao.getAllAchievements();
//    }

    // Thêm thành tựu vào Firestore
    public Task<Void> addAchievementToFirestore(Achievement achievement) {
        return firestoreAchievementRepository.addAchievement(achievement);
    }
    // Lấy tất cả thành tựu từ Firestore
    public LiveData<List<Achievement>> getAllAchievementsFromFirestore() {
        return firestoreAchievementRepository.getAllAchievements();
    }

    public Task<Void> updateAchievementInFirestore(String achievementId, Achievement achievement) {
        return firestoreAchievementRepository.updateAchievement(achievementId, achievement);
    }
}
