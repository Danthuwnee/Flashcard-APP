package com.example.englishfalshcard.Ui.adapter;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Base64;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.englishfalshcard.Model.Vocabulary;
import com.example.englishfalshcard.R;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;

public class VocabularyTermAdapter extends RecyclerView.Adapter<VocabularyTermAdapter.VocabularyTermViewHolder> {

    private final ArrayList<Vocabulary> vocabularyList;

    public VocabularyTermAdapter(ArrayList<Vocabulary> vocabularyList) {
        this.vocabularyList = vocabularyList;
    }

    @NonNull
    @Override
    public VocabularyTermViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.items_vocaburary, parent, false);
        return new VocabularyTermViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull VocabularyTermViewHolder holder, int position) {
        Vocabulary vocabulary = vocabularyList.get(position);

        holder.editTextVocabulary.setText(vocabulary.getWord());
        holder.editTextMeaning.setText(vocabulary.getDefinition());

        if (holder.editTextVocabulary.getTag() instanceof TextWatcher) {
            holder.editTextVocabulary.removeTextChangedListener((TextWatcher) holder.editTextVocabulary.getTag());
        }
        if (holder.editTextMeaning.getTag() instanceof TextWatcher) {
            holder.editTextMeaning.removeTextChangedListener((TextWatcher) holder.editTextMeaning.getTag());
        }

        TextWatcher wordWatcher = new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                vocabulary.setWord(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        };
        holder.editTextVocabulary.addTextChangedListener(wordWatcher);
        holder.editTextVocabulary.setTag(wordWatcher);

        TextWatcher meaningWatcher = new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                vocabulary.setMeaning(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        };
        holder.editTextMeaning.addTextChangedListener(meaningWatcher);
        holder.editTextMeaning.setTag(meaningWatcher);

        holder.btnAddVoice.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
            intent.setType("audio/*");
            ((Activity) holder.itemView.getContext()).startActivityForResult(intent, holder.getAdapterPosition());
        });

        holder.btnRemove.setOnClickListener(v -> {
            int currentPosition = holder.getAdapterPosition();
            if (currentPosition != RecyclerView.NO_POSITION) {
                Vocabulary vocabToDelete = vocabularyList.get(currentPosition);
                deleteVocabularyFromFirestore(vocabToDelete);
                vocabularyList.remove(currentPosition);
                notifyItemRemoved(currentPosition);
                notifyItemRangeChanged(currentPosition, vocabularyList.size());
            }
        });
    }

    private void deleteVocabularyFromFirestore(Vocabulary vocabulary) {
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        DocumentReference vocabDocRef = db.collection("vocabularies").document(vocabulary.getId());
        vocabDocRef.delete();
    }

    public void handleAudioResult(int position, Uri audioUri, Context context) {
        try {
            InputStream inputStream = context.getContentResolver().openInputStream(audioUri);
            byte[] audioBytes = readBytes(inputStream);
            String audioBase64 = Base64.encodeToString(audioBytes, Base64.DEFAULT);

            Vocabulary vocabulary = vocabularyList.get(position);
            vocabulary.setAudioUrl(audioBase64);

            FirebaseFirestore db = FirebaseFirestore.getInstance();
            DocumentReference vocabDocRef = db.collection("vocabularies").document(vocabulary.getId());
            vocabDocRef.update("audio", audioBase64).addOnSuccessListener(aVoid -> {
                Toast.makeText(context, "Audio saved successfully!", Toast.LENGTH_SHORT).show();
            }).addOnFailureListener(e -> {
                Toast.makeText(context, "Failed to save audio.", Toast.LENGTH_SHORT).show();
            });

        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(context, "Error reading audio file.", Toast.LENGTH_SHORT).show();
        }
    }

    private byte[] readBytes(InputStream inputStream) throws IOException {
        ByteArrayOutputStream byteBuffer = new ByteArrayOutputStream();
        int bufferSize = 1024;
        byte[] buffer = new byte[bufferSize];
        int len;
        while ((len = inputStream.read(buffer)) != -1) {
            byteBuffer.write(buffer, 0, len);
        }
        return byteBuffer.toByteArray();
    }

    @Override
    public int getItemCount() {
        return vocabularyList.size();
    }

    static class VocabularyTermViewHolder extends RecyclerView.ViewHolder {
        EditText editTextVocabulary;
        EditText editTextMeaning;
        ImageView btnAddVoice, btnRemove;

        public VocabularyTermViewHolder(@NonNull View itemView) {
            super(itemView);
            editTextVocabulary = itemView.findViewById(R.id.tv_word);
            editTextMeaning = itemView.findViewById(R.id.tv_set_description);
            btnAddVoice = itemView.findViewById(R.id.btn_add_voice);
            btnRemove = itemView.findViewById(R.id.btnRemove);
        }
    }
}
