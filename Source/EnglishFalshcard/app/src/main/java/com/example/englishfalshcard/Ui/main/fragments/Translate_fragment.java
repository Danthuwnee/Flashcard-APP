package com.example.englishfalshcard.Ui.main.fragments;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.fragment.app.Fragment;

import com.example.englishfalshcard.Data.repository.VocabularyRepository;
import com.example.englishfalshcard.R;

public class Translate_fragment extends Fragment {
    private EditText inputText;
    private TextView resultText;
    private Button translateButton;
    private VocabularyRepository vocabularyRepository;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_translate, container, false);

        // Khởi tạo các view
        inputText = view.findViewById(R.id.edit_text_source);
        resultText = view.findViewById(R.id.ngonngusaudich);
        translateButton = view.findViewById(R.id.button_transl);

        // Khởi tạo từ điển
        vocabularyRepository = new VocabularyRepository(getContext());

        // Cài đặt sự kiện click cho nút dịch
        translateButton.setOnClickListener(v -> {
            String word = inputText.getText().toString().trim();
            if (!word.isEmpty()) {
                vocabularyRepository.getDescriptionByWord(word).addOnSuccessListener(queryDocumentSnapshots -> {
                    if (!queryDocumentSnapshots.isEmpty()) {
                        // Lấy kết quả từ Firestore và xử lý
                        String description = queryDocumentSnapshots.getDocuments().get(0).getString("description");

                        // Kiểm tra nếu description không phải là null
                        if (description != null) {
                            resultText.setText(description); // Hiển thị mô tả của từ
                            Log.d("Description", description); // Log mô tả của từ
                        } else {
                            resultText.setText("Mô tả không có sẵn.");
                            Log.d("Description", "Mô tả không có sẵn.");
                        }
                    } else {
                        resultText.setText("Không tìm thấy từ này.");
                        Log.d("Description", "No word found.");
                    }
                }).addOnFailureListener(e -> {
                    resultText.setText("Có lỗi khi tìm từ.");
                    Log.e("Firestore Error", e.getMessage());
                });
            } else {
                resultText.setText("Vui lòng nhập từ cần dịch.");
            }
        });

        // Nếu bạn muốn tự động dịch khi người dùng nhập
        inputText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence charSequence, int start, int before, int count) {}

            @Override
            public void afterTextChanged(Editable editable) {
                String word = editable.toString().trim();
                if (!word.isEmpty()) {
                    vocabularyRepository.getDescriptionByWord(word).addOnSuccessListener(queryDocumentSnapshots -> {
                        if (!queryDocumentSnapshots.isEmpty()) {
                            String description = queryDocumentSnapshots.getDocuments().get(0).getString("description");
                            // Kiểm tra nếu description không phải là null
                            if (description != null) {
                                resultText.setText(description); // Hiển thị mô tả của từ
                            } else {
                                resultText.setText("Mô tả không có sẵn.");
                            }
                        } else {
                            resultText.setText("Không tìm thấy từ này.");
                        }
                    }).addOnFailureListener(e -> {
                        resultText.setText("Có lỗi khi tìm từ.");
                        Log.e("Firestore Error", e.getMessage());
                    });
                } else {
                    resultText.setText(""); // Xóa kết quả khi người dùng xóa từ
                }
            }
        });

        return view;
    }
}
