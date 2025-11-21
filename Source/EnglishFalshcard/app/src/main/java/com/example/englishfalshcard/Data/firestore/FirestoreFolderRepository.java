package com.example.englishfalshcard.Data.firestore;

import com.example.englishfalshcard.Model.Folder;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.android.gms.tasks.Task;

public class FirestoreFolderRepository {
    private FirebaseFirestore db = FirebaseFirestore.getInstance();
    public FirestoreFolderRepository() {
        db = FirebaseFirestore.getInstance();
    }
    // Thêm thư mục vào Firestore
    public Task<Void> addFolder(Folder folder) {
        return db.collection("folders").document(folder.getFolderId()).set(folder);
    }
    // Lấy thư mục từ Firestore theo ID
    public Task<Folder> getFolderById(String folderId) {
        return db.collection("folders").document(folderId).get()
                .continueWith(task -> {
                    DocumentSnapshot documentSnapshot = task.getResult();
                    if (documentSnapshot.exists()) {
                        return documentSnapshot.toObject(Folder.class);
                    } else {
                        return null;
                    }
                });
    }

    // Cập nhật thư mục trong Firestore
    public Task<Void> updateFolder(String folderId, Folder folder) {
        return db.collection("folders").document(folderId).set(folder);
    }
}
