package com.example.englishfalshcard.Ui.main.main;

import android.os.Bundle;
import android.util.Log;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.englishfalshcard.Model.Topic;
import com.example.englishfalshcard.R;
import com.example.englishfalshcard.Ui.adapter.TopicAdapter2;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.List;

public class Folderacty extends AppCompatActivity {
    private static final String TAG = "Folderacty";

    private String folderId;
    private String folderName2;
    private TextView folderName;
    private RecyclerView recyclerView;
    private TopicAdapter2 topicAdapter2;
    private List<Topic> topicList = new ArrayList<>();
    private ImageView btnBack, addtopic;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_folder);

        // Get folderId and folderName from Intent
        folderId = getIntent().getStringExtra("folderId");
        folderName2 = getIntent().getStringExtra("folderName");

        // Initialize views
        btnBack = findViewById(R.id.btnBack);
        addtopic = findViewById(R.id.addtopic);
        folderName = findViewById(R.id.folderNamef);
        recyclerView = findViewById(R.id.recyclerViewTopics);

        // Set folder name
        folderName.setText(folderName2);

        // Set up RecyclerView
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        topicAdapter2 = new TopicAdapter2(topicList, this, true, folderId);
        recyclerView.setAdapter(topicAdapter2);

        // Fetch topics for the folder
        fetchTopics();

        // Back button functionality
        btnBack.setOnClickListener(v -> onBackPressed());

        // Open BottomSheet to add a new topic
        addtopic.setOnClickListener(v -> {
            AddTopicBottomSheet bottomSheet = new AddTopicBottomSheet(folderId);
            bottomSheet.show(getSupportFragmentManager(), bottomSheet.getTag());
        });
    }

    private void fetchTopics() {
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        db.collection("folders")
                .document(folderId)
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        List<String> topicIds = (List<String>) documentSnapshot.get("topicIds");
                        if (topicIds != null && !topicIds.isEmpty()) {
                            // Clear old data and load new topics
                            topicList.clear();
                            loadTopicsInBatches(topicIds);
                        }
                    }
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error fetching folder topics: " + e.getMessage());
                });
    }

    private void loadTopicsInBatches(List<String> topicIds) {
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        int batchSize = 10; // Firestore supports a maximum of 10 items in a "whereIn" query

        for (int i = 0; i < topicIds.size(); i += batchSize) {
            int end = Math.min(i + batchSize, topicIds.size());
            List<String> batch = topicIds.subList(i, end);

            db.collection("topics")
                    .whereIn("id", batch)
                    .get()
                    .addOnSuccessListener(queryDocumentSnapshots -> {
                        for (com.google.firebase.firestore.QueryDocumentSnapshot document : queryDocumentSnapshots) {
                            Topic topic = document.toObject(Topic.class);
                            topicList.add(topic);
                        }
                        // Notify the adapter to update the UI
                        topicAdapter2.notifyDataSetChanged();
                    })
                    .addOnFailureListener(e -> {
                        Log.e(TAG, "Error loading topics: " + e.getMessage());
                    });
        }
    }

    // Hàm reload để tải lại danh sách các chủ đề
    public void reloadTopics() {
        fetchTopics();  // Gọi lại phương thức fetchTopics để tải lại chủ đề
    }
}
