package com.example.englishfalshcard.Ui.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import com.example.englishfalshcard.Model.Vocabulary;
import com.example.englishfalshcard.R;

import java.util.List;

public class Vocabularyadapter extends RecyclerView.Adapter<Vocabularyadapter.VocabularyViewHolder> {
    private List<Vocabulary> vocabularies;
    private String topicId;
    public Vocabularyadapter(List<Vocabulary> vocabularies) {
        this.vocabularies = vocabularies;
    }

    @Override
    public VocabularyViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.itemvoca, parent, false);
        return new VocabularyViewHolder(view);
    }

    @Override
    public void onBindViewHolder(VocabularyViewHolder holder, int position) {
        Vocabulary vocabulary = vocabularies.get(position);
        holder.wordTextView.setText(vocabulary.getWord());
        holder.definitionTextView.setText(vocabulary.getDefinition());
    }

    @Override
    public int getItemCount() {
        return vocabularies.size();
    }

    public void updateData(List<Vocabulary> newVocabularies) {
        this.vocabularies = newVocabularies;
        notifyDataSetChanged();  // Notify the adapter that the data has changed
    }

    public static class VocabularyViewHolder extends RecyclerView.ViewHolder {
        TextView wordTextView;
        TextView definitionTextView;
        ImageView iconPronunciation, iconFavorite;

        public VocabularyViewHolder(View itemView) {
            super(itemView);
            wordTextView = itemView.findViewById(R.id.tvEnglishWord);
            definitionTextView = itemView.findViewById(R.id.tvVietnameseWord);
            iconPronunciation = itemView.findViewById(R.id.iconPronunciation);
            iconFavorite = itemView.findViewById(R.id.iconFavorite);
        }
    }
}
