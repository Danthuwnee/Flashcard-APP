package com.example.englishfalshcard.Ui.main.fragments;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;

import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.englishfalshcard.Ui.adapter.TopicAdapter;
import com.example.englishfalshcard.Model.Topic;
import com.example.englishfalshcard.R;
import com.example.englishfalshcard.Viewmodel.TopicViewModel;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
public class TimKiem_header extends Fragment {
    private EditText searchEditText;
    private RecyclerView searchResultsRecyclerView;
    private TopicAdapter topicAdapter;
    private TopicViewModel topicViewModel;
    private List<Topic> allTopics = new ArrayList<>();
    private List<Topic> filteredTopics = new ArrayList<>();
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_home, container, false);

        // Ánh xạ các view
        searchEditText = view.findViewById(R.id.timkiem_header);
        searchResultsRecyclerView = view.findViewById(R.id.searchResultsRecyclerView);
        searchResultsRecyclerView.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.VERTICAL, false));

        // Khởi tạo RecyclerView và adapter
        topicAdapter = new TopicAdapter(new ArrayList<>(), null, false, getContext());
        searchResultsRecyclerView.setAdapter(topicAdapter);

        // Khởi tạo ViewModel và lấy dữ liệu từ Firestore
        topicViewModel = new ViewModelProvider(this).get(TopicViewModel.class);
        topicViewModel.getTopicsFromFirestore().observe(getViewLifecycleOwner(), topics -> {
            if (topics != null) {
                allTopics = topics;
                filteredTopics = new ArrayList<>(allTopics);
                topicAdapter.setTopics(filteredTopics);  // Cập nhật adapter với tất cả các topic
            }
        });
        // Lắng nghe sự thay đổi trong EditText để tìm kiếm
        searchEditText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence charSequence, int start, int before, int count) {
                filterTopics(charSequence.toString());
            }

            @Override
            public void afterTextChanged(Editable editable) {
            }
        });

        return view;
    }

    // Phương thức lọc danh sách topic dựa trên từ khóa tìm kiếm
    private void filterTopics(String query) {
        if (query.isEmpty()) {
            filteredTopics = new ArrayList<>(allTopics); // Nếu không có từ khóa tìm kiếm, hiển thị tất cả
        } else {
            filteredTopics = allTopics.stream()
                    .filter(topic -> topic.getName().toLowerCase().startsWith(query.toLowerCase()))  // Lọc topic bắt đầu bằng query
                    .collect(Collectors.toList()); // Lọc topic theo tên
        }
        // Cập nhật lại adapter với danh sách đã lọc
        topicAdapter.setTopics(filteredTopics);
    }
}
