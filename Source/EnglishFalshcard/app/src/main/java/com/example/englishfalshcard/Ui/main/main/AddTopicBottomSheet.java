package com.example.englishfalshcard.Ui.main.main;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.FragmentManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.englishfalshcard.R;
import com.example.englishfalshcard.Model.Topic;
import com.example.englishfalshcard.Ui.adapter.TopicAdapter2;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class AddTopicBottomSheet extends BottomSheetDialogFragment {

    private String folderId; // ID của Folder
    private RecyclerView recyclerView;
    private TopicAdapter2 topicAdapter2;
    private ImageView addButton;
    private List<Topic> topicList = new ArrayList<>();
    private Set<String> existingTopicIds = new HashSet<>(); // Set để lưu các topicId đã tồn tại trong folder
    public AddTopicBottomSheet(String folderId) {
        this.folderId = folderId;
    }
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.bottomsheetlayout2, container, false);

        // Khởi tạo RecyclerView và Button
        recyclerView = view.findViewById(R.id.recyclerViewTopics);
        addButton = view.findViewById(R.id.addfolder);

        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        topicAdapter2 = new TopicAdapter2(topicList, getContext(), false, folderId);
        recyclerView.setAdapter(topicAdapter2);

        // Lấy danh sách Topic từ Firestore
        fetchExistingTopics();

        // Xử lý sự kiện nhấn nút thêm
        addButton.setOnClickListener(v -> addSelectedTopicsToFolder());

        return view;
    }

    private void fetchExistingTopics() {
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        db.collection("folders")
                .document(folderId)
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        List<String> topicIds = (List<String>) documentSnapshot.get("topicIds");
                        if (topicIds != null) {
                            existingTopicIds.addAll(topicIds);
                        }
                    }
                    fetchTopics(); // Chỉ gọi fetchTopics sau khi danh sách topic đã tồn tại được lấy
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(getContext(), "Failed to load existing topics.", Toast.LENGTH_SHORT).show();
                });
    }

    private void fetchTopics() {
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        db.collection("topics")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    topicList.clear(); // Đảm bảo danh sách luôn mới
                    for (com.google.firebase.firestore.QueryDocumentSnapshot document : queryDocumentSnapshots) {
                        Topic topic = document.toObject(Topic.class);
                        // Chỉ thêm topic chưa có trong folder
                        if (!existingTopicIds.contains(topic.getId()) && !topic.isLocked()) {
                            topicList.add(topic);
                        }
                    }
                    topicAdapter2.setTopics(topicList); // Cập nhật adapter
                    topicAdapter2.notifyDataSetChanged();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(getContext(), "Failed to load topics.", Toast.LENGTH_SHORT).show();
                });
    }
    private void addSelectedTopicsToFolder() {
        List<Topic> selectedTopics = topicAdapter2.getSelectedTopics(); // Lấy danh sách topic được chọn
        if (selectedTopics.isEmpty()) {
            Toast.makeText(getContext(), "Please select at least one topic.", Toast.LENGTH_SHORT).show();
            return;
        }

        // Lấy topicIds từ các topic được chọn
        List<String> newTopicIds = new ArrayList<>(existingTopicIds); // Duy trì các topic đã có
        for (Topic topic : selectedTopics) {
            newTopicIds.add(topic.getId());
        }

        // Cập nhật danh sách topicIds trong Firestore
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        db.collection("folders")
                .document(folderId)
                .update("topicIds", newTopicIds)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(getContext(), "Topics added successfully.", Toast.LENGTH_SHORT).show();
                    dismiss(); // Đóng BottomSheet
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(getContext(), "Failed to add topics to folder.", Toast.LENGTH_SHORT).show();
                });
    }
}
