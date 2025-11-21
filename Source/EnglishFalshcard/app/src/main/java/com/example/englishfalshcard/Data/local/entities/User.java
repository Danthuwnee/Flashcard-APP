package com.example.englishfalshcard.Data.local.entities;

import androidx.room.Entity;
import androidx.room.Ignore; // Import @Ignore
import androidx.room.PrimaryKey;
import androidx.room.TypeConverters;
import org.checkerframework.checker.nullness.qual.NonNull; // Import @NonNull
import com.example.englishfalshcard.Data.local.AchievementListConverter;
import com.example.englishfalshcard.Data.local.FolderListConverter;
import com.example.englishfalshcard.Data.local.TopicListConverter;
import java.util.ArrayList;  // Add this import for ArrayList

import java.util.List;
@Entity(tableName = "users")
public class User {
    @PrimaryKey(autoGenerate = true)
    @NonNull// Ensure userId is non-null
    private Long userId; // Use Long for userId
    private String name;
    private String phone;
    private String email;
    private int score;
    @TypeConverters(TopicListConverter.class)
    private List<Topic> topics;

    @TypeConverters(FolderListConverter.class)
    private List<Folder> folders;

    @TypeConverters(AchievementListConverter.class)
    private List<Achievement> achievements;

    // Empty constructor required by Room
    public User() {

    }
    @Ignore
    // Constructor with only necessary fields for registration
    public User( Long userId, String name, String email, String phone) {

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
    public User(Long userId, String name, String phone, String email, int score, List<Topic> topics, List<Folder> folders, List<Achievement> achievements) {
        this.userId = userId;
        this.name = name;
        this.phone = phone;
        this.email = email;
        this.score = score;
        this.topics = topics;
        this.folders = folders;
        this.achievements = achievements;
    }
    @Ignore
    public User(String uid, String email, String phone, int i, Object o, Object o1, Object o2) {
    }

    // Getter and Setter methods
    public Long getUserId() {
        return userId;
    }
    public void setUserId(Long userId) {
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

    public List<Topic> getTopics() {
        return topics;
    }

    public void setTopics(List<Topic> topics) {
        this.topics = topics;
    }

    public List<Folder> getFolders() {
        return folders;
    }

    public void setFolders(List<Folder> folders) {
        this.folders = folders;
    }

    public List<Achievement> getAchievements() {
        return achievements;
    }

    public void setAchievements(List<Achievement> achievements) {
        this.achievements = achievements;
    }
}
