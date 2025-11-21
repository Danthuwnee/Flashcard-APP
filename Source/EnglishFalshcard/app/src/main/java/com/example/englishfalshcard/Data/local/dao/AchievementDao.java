package com.example.englishfalshcard.Data.local.dao;
import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.example.englishfalshcard.Data.local.entities.Achievement;

import java.util.List;

@Dao
public interface AchievementDao {

    // Thêm Achievement mới vào cơ sở dữ liệu
    @Insert
    void insert(Achievement achievement);

    // Cập nhật Achievement
    @Update
    void update(Achievement achievement);

    // Xóa Achievement
    @Delete
    void delete(Achievement achievement);

    // Lấy tất cả các Achievement từ cơ sở dữ liệu
    @Query("SELECT * FROM  achievements")
    LiveData<List<Achievement>> getAllAchievements();
    // Lấy Achievement theo ID
    @Query("SELECT * FROM achievements WHERE id = :achievementId LIMIT 1")
    LiveData<Achievement> getAchievementById(String achievementId);
    // Lấy Achievement theo tên (nếu có)
    @Query("SELECT * FROM achievements WHERE name LIKE :name")
    LiveData<List<Achievement>> getAchievementsByName(String name);
}
