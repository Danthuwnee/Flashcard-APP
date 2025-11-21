package com.example.englishfalshcard.Data.local.entities;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "folders")
public class Folder {

    @PrimaryKey
    @NonNull
    private String folderId; // ID duy nhất của Folder
    private String name; // Tên của Folder
    private String userId; // ID của người sở hữu Folder
    private String topicIds; // Chuỗi JSON chứa danh sách ID của các Topic

    // Constructor
    public Folder(@NonNull String folderId, String name, String userId, String topicIds) {
        this.folderId = folderId;
        this.name = name;
        this.userId = userId;
        this.topicIds = topicIds;
    }

    // Getters & Setters
    @NonNull
    public String getFolderId() {
        return folderId;
    }

    public void setFolderId(@NonNull String folderId) {
        this.folderId = folderId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getTopicIds() {
        return topicIds;
    }

    public void setTopicIds(String topicIds) {
        this.topicIds = topicIds;
    }
}
