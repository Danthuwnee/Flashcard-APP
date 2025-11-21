package com.example.englishfalshcard.Ui.main.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.englishfalshcard.Model.Topic;
import com.example.englishfalshcard.R;
import com.example.englishfalshcard.Ui.adapter.TopicAdapter;
import com.example.englishfalshcard.Viewmodel.TopicViewModel;

import java.util.ArrayList;

public class Home_fragment extends Fragment {
    private TopicViewModel topicViewModel;
    private RecyclerView recyclerView;
    private TopicAdapter topicAdapter;
    private Boolean issetting = false;
    TextView emptyMessage;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_home, container, false);

        // Ánh xạ RecyclerView và TextView
        recyclerView = view.findViewById(R.id.recyclerView);
        emptyMessage = view.findViewById(R.id.emptyMessage);

        // Khởi tạo RecyclerView
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.VERTICAL, false));
        topicAdapter = new TopicAdapter(new ArrayList<>(), new TopicAdapter.OnTopicClickListener() {
            @Override
            public void onTopicClick(Topic topic) {
                // Xử lý sự kiện click vào topic
            }
        }, issetting, getContext());
        recyclerView.setAdapter(topicAdapter);

        // Khởi tạo ViewModel
        topicViewModel = new ViewModelProvider(this).get(TopicViewModel.class);
        // Lắng nghe dữ liệu từ ViewModel
        topicViewModel.getTopicsFromFirestore().observe(getViewLifecycleOwner(), topics -> {
            if (topics != null && !topics.isEmpty()) {
                topicAdapter.setTopics(topics);
                recyclerView.setVisibility(View.VISIBLE);
            } else {
                emptyMessage.setVisibility(View.VISIBLE);
                recyclerView.setVisibility(View.GONE);
            }
        });
        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        // Khi quay lại trang này, gọi lại phương thức lấy dữ liệu từ ViewModel
        topicViewModel.getTopicsFromFirestore().observe(getViewLifecycleOwner(), topics -> {
            if (topics != null && !topics.isEmpty()) {
                topicAdapter.setTopics(topics);
                recyclerView.setVisibility(View.VISIBLE);
                emptyMessage.setVisibility(View.GONE);
            } else {
                emptyMessage.setVisibility(View.VISIBLE);
                recyclerView.setVisibility(View.GONE);
            }
        });
    }
}
