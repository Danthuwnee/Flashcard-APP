package com.example.englishfalshcard.Data.local.entities;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;
import androidx.room.TypeConverters;

import com.example.englishfalshcard.Data.local.StringListConverter;

import java.util.List;

@Entity(tableName = "topics")
public class Topic {

    @PrimaryKey
    @NonNull
    private String id;           // ID duy nhất của Topic

    private String name;         // Tên của Topic
    private String description;  // Mô tả
    private String createdByName; // Tên người tạo
    private String imageUrl;     // URL ảnh
    private boolean isLocked;    // Trạng thái khóa/mở

    @TypeConverters(StringListConverter.class)
    private List<String> vocabularyIds; // Danh sách ID từ vựng

    private long createdDate;    // Ngày tạo (timestamp)

    // Default constructor for Room (empty constructor for entity mapping)
    public Topic() {}

    // Constructor for creating Topic objects (to be used outside Room, marked with @Ignore)
    @Ignore
    public Topic(String name, String description, String createdByName, String imageUrl, boolean isLocked, List<String> vocabularyIds, long createdDate) {
        this.id = generateId(); // Generate or provide unique ID (you can use Firebase ID or UUID)
        this.name = name;
        this.description = description;
        this.createdByName = createdByName;
        this.imageUrl = imageUrl;
        this.isLocked = isLocked;
        this.vocabularyIds = vocabularyIds;
        this.createdDate = createdDate;
    }

    // Generate unique ID (you could replace this with UUID or Firebase ID generation)
    private String generateId() {
        return "topic_" + System.currentTimeMillis();  // Just an example, you can use your own logic for ID
    }

    // Getters and Setters
    @NonNull
    public String getId() {
        return id;
    }

    public void setId(@NonNull String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getCreatedByName() {
        return createdByName;
    }

    public void setCreatedByName(String createdByName) {
        this.createdByName = createdByName;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public boolean isLocked() {
        return isLocked;
    }

    public void setLocked(boolean locked) {
        isLocked = locked;
    }

    public List<String> getVocabularyIds() {
        return vocabularyIds;
    }

    public void setVocabularyIds(List<String> vocabularyIds) {
        this.vocabularyIds = vocabularyIds;
    }

    public long getCreatedDate() {
        return createdDate;
    }

    public void setCreatedDate(long createdDate) {
        this.createdDate = createdDate;
    }
}
