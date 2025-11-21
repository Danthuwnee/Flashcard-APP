package com.example.englishfalshcard.Data.repository;

import android.content.Context;

import androidx.lifecycle.LiveData;

import com.example.englishfalshcard.Data.local.AppDatabase;
import com.example.englishfalshcard.Data.local.dao.FolderDao;
import com.example.englishfalshcard.Model.Folder;
import com.example.englishfalshcard.Data.firestore.FirestoreFolderRepository;
import com.google.android.gms.tasks.Task;

import java.util.List;

public class FolderRepository {
//    private FolderDao folderDao;
    private FirestoreFolderRepository firestoreFolderRepository;

    public FolderRepository(Context context) {
        AppDatabase db = AppDatabase.getInstance(context);
//        folderDao = db.folderDao();
        firestoreFolderRepository = new FirestoreFolderRepository();
    }

    // Lấy tất cả thư mục từ Room
//    public LiveData<List<Folder>> getAllFoldersFromRoom() {
//        return folderDao.getAllFolders();
//    }
//
//    // Thêm thư mục vào Room
//    public void insertFolder(Folder folder) {
//        new Thread(() -> folderDao.insert(folder)).start();
//    }

    // Thêm thư mục vào Firestore
    public Task<Void> addFolderToFirestore(Folder folder) {
        return firestoreFolderRepository.addFolder(folder);
    }

    // Lấy thư mục từ Firestore theo ID
    public Task<Folder> getFolderFromFirestore(String folderId) {
        return firestoreFolderRepository.getFolderById(folderId);
    }

    // Cập nhật thư mục trong Firestore
    public Task<Void> updateFolderInFirestore(String folderId, Folder folder) {
        return firestoreFolderRepository.updateFolder(folderId, folder);
    }
}
