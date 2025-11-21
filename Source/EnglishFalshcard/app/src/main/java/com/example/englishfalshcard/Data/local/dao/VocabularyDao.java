//package com.example.englishfalshcard.Data.local.dao;
//
//import androidx.lifecycle.LiveData;
//import androidx.room.Dao;
//import androidx.room.Insert;
//import androidx.room.Query;
//
//import com.example.englishfalshcard.Data.local.entities.Vocabulary;
//
//import java.util.List;
//
//@Dao
//public interface VocabularyDao {
//    @Insert
//    void insert(Vocabulary vocabulary);
//    @Query("SELECT * FROM vocabularies WHERE topicId = :topicId")
//    LiveData<List<Vocabulary>> getAllVocabulariesByTopic(String topicId);
//    @Query("SELECT * FROM vocabularies")
//    LiveData<List<Vocabulary>> getAllVocabularies();
//}

package com.example.englishfalshcard.Data.local.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import com.example.englishfalshcard.Data.local.entities.Vocabulary;

import java.util.List;

@Dao
public interface VocabularyDao {

    @Insert
    void insert(Vocabulary vocabulary);

    // Update query to use the correct table name "vocabulary"
    @Query("SELECT * FROM vocabulary WHERE topicId = :topicId")
    LiveData<List<Vocabulary>> getAllVocabulariesByTopic(String topicId);

    // Update query to use the correct table name "vocabulary"
    @Query("SELECT * FROM vocabulary")
    LiveData<List<Vocabulary>> getAllVocabularies();
}

