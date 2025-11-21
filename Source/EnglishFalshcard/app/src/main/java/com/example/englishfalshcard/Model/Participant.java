package com.example.englishfalshcard.Model;
public class Participant {
    private String userId;
    private String name;
    private int score;// Danh sách các từ vựng yêu thích

    public Participant(String userId, String name, int score) {
        this.userId = userId;
        this.name = name;
        this.score = score;
    }

    public String getUserId() {
        return userId;
    }

    public String getName() {
        return name;
    }

    public int getScore() {
        return score;
    }

}
