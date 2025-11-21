package com.example.englishfalshcard.Model;

import androidx.room.Ignore;
import androidx.room.PrimaryKey;
import androidx.room.TypeConverters;

import com.example.englishfalshcard.Data.local.AchievementListConverter;
import com.example.englishfalshcard.Data.local.FolderListConverter;
import com.example.englishfalshcard.Data.local.TopicListConverter;
import com.example.englishfalshcard.Data.local.entities.Achievement;
import com.example.englishfalshcard.Data.local.entities.Folder;
import com.example.englishfalshcard.Data.local.entities.Topic;

import org.checkerframework.checker.nullness.qual.NonNull;

import java.util.ArrayList;
import java.util.List;

public class User {
    private String userId; // Use Long for userId
    private String name;
    private String phone;
    private String email;
    private int score;
    private List<String> topics;
    private List<String> folders;
    private List<Achievement> achievements;
    // Empty constructor required by Room
    public User() {

    }
    // Constructor with only necessary fields for registration
    public User( String userId, String name, String email, String phone) {
        this.userId = userId;  // Assuming userId from Firebase is a String, and converting it to Long
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.score = 0;  // You can set a default value for score
        this.topics = new ArrayList<>();
        this.folders = new ArrayList<>();
        this.achievements = new ArrayList<>();
    }

    // Constructor with all fields (for internal use)
    @Ignore
    public User(String userId, String name, String phone, String email, int score, List<String> topics, List<String> folders, List<com.example.englishfalshcard.Data.local.entities.Achievement> achievements) {
        this.userId = userId;
        this.name = name;
        this.phone = phone;
        this.email = email;
        this.score = score;
        this.topics = topics;
        this.folders = folders;
        this.achievements = achievements;
    }
    // Getter and Setter methods
    public String getUserId() {
        return userId;
    }
    public void setUserId(String userId) {
        this.userId = userId;
    }
    public String getName() {
        return name;
    }
    public void setName(String name) {
        this.name = name;
    }
    public String getPhone() {
        return phone;
    }
    public void setPhone(String phone) {
        this.phone = phone;
    }
    public String getEmail() {
        return email;
    }
    public void setEmail(String email) {
        this.email = email;
    }
    public int getScore() {
        return score;
    }
    public void setScore(int score) {
        this.score = score;
    }

    public List<String> getTopics() {
        return topics;
    }

    public void setTopics(List<String> topics) {
        this.topics = topics;
    }

    public List<String> getFolders() {
        return folders;
    }

    public void setFolders(List<String> folders) {
        this.folders = folders;
    }

    public List<com.example.englishfalshcard.Data.local.entities.Achievement> getAchievements() {
        return achievements;
    }

    public void setAchievements(List<Achievement> achievements) {
        this.achievements = achievements;
    }
}

