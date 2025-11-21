package com.example.englishfalshcard.Ui.main.fragments;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.englishfalshcard.Model.Folder;
import com.example.englishfalshcard.R;
import com.example.englishfalshcard.Ui.adapter.FolderAdapter;
import com.example.englishfalshcard.Ui.main.main.EditFolder;
import com.example.englishfalshcard.Ui.main.main.Folderacty;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;

import java.util.ArrayList;
public class MyfolderFragment extends Fragment {
    private RecyclerView recyclerViewFolders;
    private TextView emptyView;
    private FolderAdapter folderAdapter;
    private ArrayList<Folder> folderList;
    private FirebaseFirestore db;
    private FirebaseAuth firebaseAuth;

    public MyfolderFragment() {
        // Required empty public constructor
    }

    public static MyfolderFragment newInstance() {
        return new MyfolderFragment();
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_myfolder, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        recyclerViewFolders = view.findViewById(R.id.recyclerViewFolder);
        emptyView = view.findViewById(R.id.emptyView);

        recyclerViewFolders.setLayoutManager(new LinearLayoutManager(getContext()));
        folderList = new ArrayList<>();
        folderAdapter = new FolderAdapter(folderList, new FolderAdapter.OnFolderActionListener() {
            @Override
            public void onFolderClick(Folder folder) {
                Intent intent = new Intent(getContext(), Folderacty.class);
                intent.putExtra("folderId", folder.getFolderId());
                intent.putExtra("folderName", folder.getName());
                startActivity(intent);
            }
            @Override
            public void onEditFolder(Folder folder) {
                Intent intent = new Intent(getContext(), EditFolder.class);
                intent.putExtra("folderId", folder.getFolderId());
                intent.putExtra("folderName", folder.getName());
                startActivity(intent);
            }
            @Override
            public void onDeleteFolder(Folder folder) {
                AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
                builder.setTitle("Xóa Folder")
                        .setMessage("Bạn có chắc chắn muốn xóa folder \"" + folder.getName() + "\" không?")
                        .setPositiveButton("Xóa", (dialog, which) -> deleteFolder(folder))
                        .setNegativeButton("Hủy", (dialog, which) -> dialog.dismiss()) // Đóng dialog nếu chọn hủy
                        .setIcon(android.R.drawable.ic_dialog_alert) // Thêm icon cảnh báo
                        .show();
            }
        });
        recyclerViewFolders.setAdapter(folderAdapter);

        db = FirebaseFirestore.getInstance();
        firebaseAuth = FirebaseAuth.getInstance();

        loadUserFolders();
    }

    private void loadUserFolders() {
        String userId = firebaseAuth.getCurrentUser().getUid();
        db.collection("folders")
                .whereEqualTo("userId", userId)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    folderList.clear();
                    folderList.addAll(queryDocumentSnapshots.toObjects(Folder.class));
                    folderAdapter.notifyDataSetChanged();
                    if (folderList.isEmpty()) {
                        recyclerViewFolders.setVisibility(View.GONE);
                        emptyView.setVisibility(View.VISIBLE);
                    } else {
                        recyclerViewFolders.setVisibility(View.VISIBLE);
                        emptyView.setVisibility(View.GONE);
                    }
                })
                .addOnFailureListener(e -> Toast.makeText(getContext(), "Không thể tải danh sách folder", Toast.LENGTH_SHORT).show());
    }

    private void deleteFolder(Folder folder) {
        db.collection("folders").document(folder.getFolderId())
                .delete()
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(getContext(), "Đã xóa folder \"" + folder.getName() + "\" thành công!", Toast.LENGTH_SHORT).show();
                    folderList.remove(folder);
                    folderAdapter.notifyDataSetChanged();
                    // Kiểm tra danh sách có trống sau khi xóa không
                    if (folderList.isEmpty()) {
                        recyclerViewFolders.setVisibility(View.GONE);
                        emptyView.setVisibility(View.VISIBLE);
                    }
                    // Gọi lại phương thức reload để làm mới danh sách thư mục
                    reloadFolders();
                })
                .addOnFailureListener(e -> Toast.makeText(getContext(), "Không thể xóa folder. Vui lòng thử lại!", Toast.LENGTH_SHORT).show());
    }

    // Hàm reload để tải lại danh sách thư mục
    public void reloadFolders() {
        loadUserFolders();
    }
}
