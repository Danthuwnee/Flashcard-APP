package com.example.englishfalshcard.Ui.main.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.englishfalshcard.R;
import com.example.englishfalshcard.Model.Topic;
import com.example.englishfalshcard.Ui.adapter.TopicAdapter;
import com.example.englishfalshcard.Viewmodel.TopicViewModel;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.auth.FirebaseAuth;

import java.util.ArrayList;

public class MytopicFragment extends Fragment {
    private RecyclerView recyclerView;
    private TopicAdapter adapter;
    private ArrayList<Topic> topicList;
    private FirebaseFirestore db;
    private FirebaseAuth firebaseAuth;
    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Khởi tạo Firestore và FirebaseAuth
        db = FirebaseFirestore.getInstance();
        firebaseAuth = FirebaseAuth.getInstance();
    }
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_mytopic, container, false);
        // Ánh xạ RecyclerView
        recyclerView = view.findViewById(R.id.recyclerViewTopics);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.VERTICAL, false));
        // Kiểm tra điều kiện hiển thị nút Settings (true/false)
        boolean isInCreateMode = true;  // Chuyển giá trị tùy theo trang (tạo topic hay không)
        // Khởi tạo adapter và gán cho RecyclerView
        adapter = new TopicAdapter(new ArrayList<>(), new TopicAdapter.OnTopicClickListener() {
            @Override
            public void onTopicClick(Topic topic) {
                // Xử lý sự kiện click vào topic
            }
        }, isInCreateMode, getContext());  // Truyền giá trị boolean vào constructor adapter
        recyclerView.setAdapter(adapter);
        // Khởi tạo ViewModel
        TopicViewModel topicViewModel = new ViewModelProvider(this).get(TopicViewModel.class);

        // Lắng nghe dữ liệu từ ViewModel
        topicViewModel.getTopicsforuseridFromFirestore().observe(getViewLifecycleOwner(), topics -> {
            if (topics != null && !topics.isEmpty()) {
                adapter.setTopics(topics);
                recyclerView.setVisibility(View.VISIBLE);
            } else {
                recyclerView.setVisibility(View.GONE);
            }
        });

        return view;
    }
}

