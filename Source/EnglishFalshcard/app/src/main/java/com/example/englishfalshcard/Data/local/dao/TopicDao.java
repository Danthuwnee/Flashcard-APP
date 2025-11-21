package com.example.englishfalshcard.Data.local.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import com.example.englishfalshcard.Data.local.entities.Topic;

import java.util.List;

@Dao
public interface TopicDao {
    @Insert
    void insert(Topic topic);
    @Query("SELECT * FROM topics WHERE id IN (:topicIds)")
    List<Topic> getTopicsByIds(List<String> topicIds);
    @Query("SELECT * FROM topics")
    LiveData<List<Topic>> getAllTopics();
    @Query("SELECT * FROM topics ORDER BY createdDate DESC")
    LiveData<List<Topic>> getAllTopicsSortedByDate();
    @Query("SELECT * FROM topics WHERE id = :topicId")
    LiveData<Topic> getTopicById(String topicId);
}
