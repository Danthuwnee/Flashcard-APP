package com.example.englishfalshcard.Data.firestore;
import com.example.englishfalshcard.Model.User;
import com.google.android.gms.tasks.TaskCompletionSource;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.android.gms.tasks.Task;

public class FirestoreUserRepository {
    private FirebaseFirestore db;

    public FirestoreUserRepository() {
        db = FirebaseFirestore.getInstance();
    }
    // Add user to Firestore
    public Task<Void> addUser(User user) {
        // Convert Long to String for document ID
        return db.collection("users")
                .document(user.getUserId())  // Convert userId from Long to String
                .set(user);
    }
    // In FirestoreUserRepository.java
    public Task<User> getUserById(String userId) {
        TaskCompletionSource<User> tcs = new TaskCompletionSource<>();
        db.collection("users").document(userId)
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        User user = documentSnapshot.toObject(User.class); // Convert to User object
                        tcs.setResult(user);
                    } else {
                        tcs.setException(new Exception("User not found"));
                    }
                })
                .addOnFailureListener(tcs::setException);

        return tcs.getTask();
    }
    // Update user information on Firestore
    public Task<Void> updateUser(String userId, User user) {
        // Ensure userId is a String
        return db.collection("users")
                .document(userId)  // userId here should be String
                .set(user);
    }
}
