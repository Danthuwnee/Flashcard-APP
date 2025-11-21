package com.example.englishfalshcard.Model;

public class vocaluuthich {
    private String userId;
    private String wordId;
    private boolean isFavorite;

    // Constructor mặc định (bắt buộc cho Firestore)
    public vocaluuthich() {}

    public vocaluuthich(String userId, String wordId, boolean isFavorite) {
        this.userId = userId;
        this.wordId = wordId;
        this.isFavorite = isFavorite;
    }

    public String getUserId() {
        return userId;
    }

    public String getWordId() {
        return wordId;
    }

    public boolean isFavorite() {
        return isFavorite;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public void setWordId(String wordId) {
        this.wordId = wordId;
    }

    public void setFavorite(boolean favorite) {
        isFavorite = favorite;
    }
}
