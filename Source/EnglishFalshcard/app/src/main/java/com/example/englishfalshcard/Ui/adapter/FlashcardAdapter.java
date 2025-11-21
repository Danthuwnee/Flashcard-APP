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

public class FlashcardAdapter extends RecyclerView.Adapter<FlashcardAdapter.FlashcardViewHolder> {
    private List<Vocabulary> vocabularies;
    private OnFlashcardClickListener listener;

    public FlashcardAdapter(List<Vocabulary> vocabularies, OnFlashcardClickListener listener) {
        this.vocabularies = vocabularies;
        this.listener = listener;
    }

    @Override
    public FlashcardViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.flashcard, parent, false);
        return new FlashcardViewHolder(view);
    }

    @Override
    public void onBindViewHolder(FlashcardViewHolder holder, int position) {
        Vocabulary vocabulary = vocabularies.get(position);
        holder.wordTextView.setText(vocabulary.getWord());
        holder.definitionTextView.setText(vocabulary.getDefinition());
        holder.iconPronunciation.setOnClickListener(v -> listener.onPronunciationClick(vocabulary));

        holder.itemView.setOnClickListener(v -> listener.onFlashcardClick(position));
    }

    @Override
    public int getItemCount() {
        return vocabularies.size();
    }

    public static class FlashcardViewHolder extends RecyclerView.ViewHolder {
        TextView wordTextView, definitionTextView;
        ImageView iconPronunciation;

        public FlashcardViewHolder(View itemView) {
            super(itemView);
            wordTextView = itemView.findViewById(R.id.flashcardText);
            definitionTextView = itemView.findViewById(R.id.flashcardText); // Update to reflect proper definition view
            iconPronunciation = itemView.findViewById(R.id.btnPronunciation);
        }
    }

    public interface OnFlashcardClickListener {
        void onFlashcardClick(int position);
        void onPronunciationClick(Vocabulary vocabulary);
    }

    public void updateData(List<Vocabulary> newData) {
        vocabularies = newData;
        notifyDataSetChanged();
    }
}
