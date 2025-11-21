package com.example.englishfalshcard.Model;

import androidx.room.PrimaryKey;

public class Vocabulary {
    private String id; // Sử dụng Long cho autoGenerate
    private String topicId; // Cột khóa ngoại, tham chiếu đến Topic
    private String word; // Từ vựng   get answer
    private String definition;
    private String audioUrl;
    private boolean isFavorite; // Trạng thái yêu thích
   // Định nghĩa của từ vựng get vocabulary
    // Getter và Setter
    public String getId() {
        return id;
    }
    public Vocabulary() {
        // Empty constructor needed for Firebase
    }
    public Vocabulary(String word, String definition) {
        this.word = word;
        this.definition = definition;
        this.id = generateId(); // Generate or provide unique ID (you can use Firebase ID or UUID)
    }

    public boolean isFavorite() {
        return isFavorite;
    }
    public void setFavorite(boolean favorite) {
        isFavorite = favorite;
    }
    // Generate unique ID (you could replace this with UUID or Firebase ID generation)
    private String generateId() {
        return "vocabulary_" + System.currentTimeMillis();
    }
    public void setId(String id) {
        this.id = id;
    }
    public String getTopicId() {
        return topicId;
    }
    public void setTopicId(String topicId) {
        this.topicId = topicId;
    }
    public String getWord() {
        return word;
    }

    public void setWord(String word) {
        this.word = word;
    }

    public String getDefinition() {
        return definition;
    }
    public String getAudioUrl() {
        return audioUrl;
    }

    public void setAudioUrl(String audioUrl) {
        this.audioUrl = audioUrl;
    }

    public void setDefinition(String definition) {
        this.definition = definition;
    }
    public void setMeaning(String string) {
        this.definition = string;
    }

}
