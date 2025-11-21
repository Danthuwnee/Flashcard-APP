package com.example.englishfalshcard.Model;
import java.util.ArrayList;
public class Folder {
    private String folderId; // ID duy nhất của Folder
    private String name; // Tên của Folder
    private String userId; // ID của người sở hữu Folder
    private ArrayList<String> topicIds; // Danh sách ID của các Topic trong FolderString topicIds; // Chuỗi JSON chứa danh sách ID của các Topic
    // Constructor
    public Folder(String folderId, String name, String userId, ArrayList<String> topicIds) {
        this.folderId = folderId;
        this.name = name;
        this.userId = userId;
        this.topicIds = topicIds;
    }
    public Folder() {
    }
    // Getters & Setters
    public String getFolderId() {
        return folderId;
    }
    public void setFolderId(String folderId) {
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

    public ArrayList<String> getTopicIds() {
        return topicIds;
    }

    public void setTopicIds(ArrayList<String> topicIds ) {
        this.topicIds = topicIds;
    }
}
