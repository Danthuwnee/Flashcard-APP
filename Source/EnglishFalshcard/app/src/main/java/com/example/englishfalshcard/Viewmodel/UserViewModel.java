package com.example.englishfalshcard.Viewmodel;

import android.app.Application;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import com.example.englishfalshcard.Model.Achievement;
import com.example.englishfalshcard.Model.User;
import com.example.englishfalshcard.Data.repository.AchievementRepository;
import com.example.englishfalshcard.Data.repository.UserRepository;
import com.google.android.gms.tasks.Task;
import java.util.List;
public class UserViewModel extends AndroidViewModel {
    private UserRepository repository;
    private AchievementRepository achievementRepository;
    public UserViewModel(Application application) {
        super(application);
        // Initialize repositories
        repository = new UserRepository(application);
        achievementRepository = new AchievementRepository(application); // Create AchievementRepository
    }

//    // Get User from Room by userId
//    public LiveData<User> getUserFromRoom(String userId) {
//        return repository.getUserFromRoom(userId);
//    }

    // Get User from Firestore by userId
    public Task<User> getUserFromFirestore(String userId) {
        return repository.getUserFromFirestore(userId);  // Firestore repository interaction
    }

//    // Insert user into Room
//    public void insertUser(User user) {
//        repository.insertUser(user);
//    }

    // Update User in Firestore
    public Task<Void> updateUserInFirestore(String userId, User user) {
        return repository.updateUserInFirestore(userId, user);
    }

    // Add User to Firestore
    public Task<Void> addUserToFirestore(User user) {
        return repository.addUserToFirestore(user);
    }

//    // Get all Achievements from Room
//    public LiveData<List<Achievement>> getAllAchievements() {
//        return achievementRepository.getAllAchievementsFromRoom();
//    }
//
//    // Insert Achievement into Room
//    public void insertAchievement(Achievement achievement) {
//        achievementRepository.insertAchievement(achievement);
//    }
    // Add Achievement to Firestore
    public Task<Void> addAchievementToFirestore(Achievement achievement) {
        return achievementRepository.addAchievementToFirestore(achievement);
    }
    // Update Achievement in Firestore
    public Task<Void> updateAchievementInFirestore(String achievementId, Achievement achievement) {
        return achievementRepository.updateAchievementInFirestore(achievementId, achievement);
    }

}
