package com.example.englishfalshcard.Data.local.dao;
import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import com.example.englishfalshcard.Data.local.entities.Folder;
import java.util.List;
@Dao
public interface FolderDao {
    @Insert
    void insert(Folder folder);
    @Query("SELECT * FROM folders WHERE userId = :userId")
    LiveData<List<Folder>> getFoldersByUserId(String userId);
    @Query("SELECT * FROM folders WHERE folderId = :folderId")
    LiveData<Folder> getFolderById(String folderId);
    @Query("DELETE FROM folders WHERE folderId = :folderId")
    void deleteFolderById(String folderId);
    @Query("SELECT * FROM folders")
    LiveData<List<Folder>> getAllFolders();
}
