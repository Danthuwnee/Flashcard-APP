package com.example.englishfalshcard.Data.repository;
import android.content.Context;
import androidx.lifecycle.LiveData;
import com.example.englishfalshcard.Data.local.AppDatabase;
import com.example.englishfalshcard.Data.local.dao.UserDao;
import com.example.englishfalshcard.Model.User;
import com.example.englishfalshcard.Data.firestore.FirestoreUserRepository;
import com.google.android.gms.tasks.Task;
public class UserRepository {
//    private UserDao userDao;
    private FirestoreUserRepository firestoreUserRepository;
    public UserRepository(Context context) {
        AppDatabase db = AppDatabase.getInstance(context);
//        userDao = db.userDao();
        firestoreUserRepository = new FirestoreUserRepository();
    }
    // Get User from Room by userId
//    public LiveData<User> getUserFromRoom(String userId) {
//        return userDao.getUserById(userId);
//    }
    // Get User from Firestore by userId
    public Task<User> getUserFromFirestore(String userId) {
        return firestoreUserRepository.getUserById(userId);  // Firestore repository interaction
    }
    // Insert user into Room
//    public void insertUser(User user) {
//        new Thread(() -> userDao.insert(user)).start();
//    }
    // Update User in Firestore
    public Task<Void> updateUserInFirestore(String userId, User user) {
        return firestoreUserRepository.updateUser(userId, user);
    }
    // Add User to Firestore
    public Task<Void> addUserToFirestore(User user) {
        return firestoreUserRepository.addUser(user);
    }
}
