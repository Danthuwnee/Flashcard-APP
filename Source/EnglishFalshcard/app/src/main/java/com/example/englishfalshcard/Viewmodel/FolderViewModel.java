package com.example.englishfalshcard.Viewmodel;

import android.app.Application;

import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.example.englishfalshcard.Model.Folder;
import com.example.englishfalshcard.Data.repository.FolderRepository;
import com.google.android.gms.tasks.Task;

import java.util.List;

public class FolderViewModel extends AndroidViewModel {
    private FolderRepository folderRepository;

    public FolderViewModel(Application application) {
        super(application);
        folderRepository = new FolderRepository(application); // Kết nối với FolderRepository
    }

//    // Lấy tất cả các thư mục từ Room
//    public LiveData<List<Folder>> getAllFoldersFromRoom() {
//        return folderRepository.getAllFoldersFromRoom();
//    }

//    // Thêm một thư mục mới vào Room
//    public void insertFolder(Folder folder) {
//        folderRepository.insertFolder(folder);
//    }

    // Thêm thư mục vào Firestore
    public Task<Void> addFolderToFirestore(Folder folder) {
        return folderRepository.addFolderToFirestore(folder);
    }

    // Lấy thư mục từ Firestore theo ID
    public Task<Folder> getFolderFromFirestore(String folderId) {
        return folderRepository.getFolderFromFirestore(folderId);
    }

    // Cập nhật thư mục trên Firestore
    public Task<Void> updateFolderInFirestore(String folderId, Folder folder) {
        return folderRepository.updateFolderInFirestore(folderId, folder);
    }
}
