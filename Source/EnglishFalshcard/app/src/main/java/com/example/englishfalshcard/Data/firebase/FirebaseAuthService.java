package com.example.englishfalshcard.Data.firebase;

import com.example.englishfalshcard.Model.User;
import com.example.englishfalshcard.Data.firestore.FirestoreUserRepository;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.android.gms.tasks.Task;
import com.google.firebase.firestore.FirebaseFirestore;

public class FirebaseAuthService {
    private FirebaseAuth auth;
    private FirestoreUserRepository firestore;
    public FirebaseAuthService() {
        auth = FirebaseAuth.getInstance();
        firestore = new FirestoreUserRepository();
    }
    // Tạo người dùng mới trong Firebase Authentication và lưu thông tin vào Firestore
    public Task<AuthResult> createUser(String fullName, String email, String password,String phone) {
        return auth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        FirebaseUser firebaseUser = auth.getCurrentUser();
                        if (firebaseUser != null) {
                            // Tạo đối tượng User và lưu vào Firestore
                            User user = new User(firebaseUser.getUid(),fullName,phone, email,0, null, null, null);
                            firestore.addUser(user);
                        }
                    } else {
                        // Xử lý khi đăng ký thất bạia
                        throw new RuntimeException("User registration failed: " + task.getException().getMessage());
                    }
                });
    }
    // Đăng nhập người dùng
    public Task<FirebaseUser> login(String email, String password) {
        return auth.signInWithEmailAndPassword(email, password)
                .continueWith(task -> auth.getCurrentUser());
    }
    // Lấy người dùng hiện tại
    public FirebaseUser getCurrentUser() {
        return auth.getCurrentUser();
    }
    // Kiểm tra xem người dùng đã đăng nhập hay chưa
    public boolean isLoggedIn() {
        return auth.getCurrentUser() != null;
    }
    // Đăng xuất người dùng
    public void logout() {
        auth.signOut();
    }
}
