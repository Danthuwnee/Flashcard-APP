package com.example.englishfalshcard.Data.local.entities;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(
        tableName = "vocabulary",
        foreignKeys = @ForeignKey(entity = Topic.class, parentColumns = "id", childColumns = "topicId"),
        indices = @Index(value = "topicId") // Tạo chỉ mục cho cột topicId
)
public class Vocabulary {
    @PrimaryKey(autoGenerate = true)
    private Long id; // Sử dụng Long cho autoGenerate
    private String topicId; // Cột khóa ngoại, tham chiếu đến Topic
    private String word; // Từ vựng
    private String definition; // Định nghĩa của từ vựng

    // Getter và Setter
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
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

    public void setDefinition(String definition) {
        this.definition = definition;
    }
}
