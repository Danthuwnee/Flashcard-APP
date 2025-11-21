package com.example.englishfalshcard.Data.local.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import com.example.englishfalshcard.Data.local.entities.User;

@Dao
public interface UserDao {
    // Insert a new user into the 'users' table
    @Insert
    void insert(User user);
    // Retrieve a user by their unique ID
    @Query("SELECT * FROM users WHERE userId = :userId LIMIT 1")
    LiveData<User> getUserById(String userId);
    // Update the score of a user based on their userId
    @Query("UPDATE users SET score = :score WHERE userId = :userId")
    void updateScore(String userId, int score);
    // Delete a user based on their userId
    @Query("DELETE FROM users WHERE userId = :userId")
    void deleteUserById(String userId);
}
