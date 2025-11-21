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

import com.example.englishfalshcard.Data.repository.VocabularyRepository;
import com.example.englishfalshcard.Model.Vocabulary;
import com.example.englishfalshcard.R;
import com.example.englishfalshcard.Ui.adapter.Vocabularyadapter;
import com.example.englishfalshcard.Viewmodel.TopicViewModel;

import java.util.ArrayList;
import java.util.List;

public class AllVocaFragment extends Fragment {
    private String topicID;
    String userId;
    private TopicViewModel topicViewModel;
    private VocabularyRepository vocabularyRepository;
    private RecyclerView recyclerView;
    private Vocabularyadapter vocaAdapter;
    private TextView emptyMessage;
    // Constructor to pass topicID when creating the fragment
    public AllVocaFragment(String topicID) {
        this.topicID = topicID;

    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_all_voca, container, false);

        // Initialize the RecyclerView and TextView
        recyclerView = view.findViewById(R.id.recyclerViewvoca);
        emptyMessage = view.findViewById(R.id.emptyMessage);

        // Set up the RecyclerView
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.VERTICAL, false));

        // Initialize the adapter
        vocaAdapter = new Vocabularyadapter(new ArrayList<>());
        recyclerView.setAdapter(vocaAdapter);

        // Initialize the ViewModel
        topicViewModel = new ViewModelProvider(requireActivity()).get(TopicViewModel.class);

        // Observe the vocabulary data from the ViewModel
        topicViewModel.getVocabularyListByTopicID(topicID).observe(getViewLifecycleOwner(), vocabularies -> {
            // Check if the list is not null and not empty
            if (vocabularies != null && !vocabularies.isEmpty()) {
                // Update the adapter with the vocabulary list
                vocaAdapter.updateData(vocabularies);
                emptyMessage.setVisibility(View.GONE);  // Hide the empty message
            } else {
                emptyMessage.setVisibility(View.VISIBLE);  // Show the empty message
            }
        });
        return view;
    }
    @Override
    public void onResume() {
        super.onResume();
        // Refresh data if necessary
        topicViewModel.getVocabularyListByTopicID(topicID).observe(getViewLifecycleOwner(), vocabularies -> {
            if (vocabularies != null && !vocabularies.isEmpty()) {
                vocaAdapter.updateData(vocabularies);
            }
        });
    }
}
