package com.example.englishfalshcard.Ui.main.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;

import com.example.englishfalshcard.R;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class Library_fragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        // Inflate layout cho Fragment
        View view = inflater.inflate(R.layout.fragment_mylibary, container, false);
        // Ánh xạ BottomNavigationView
        BottomNavigationView bottomNavigationView = view.findViewById(R.id.bottom_nav);
        loadFragment(new MytopicFragment());
        // Gán sự kiện cho BottomNavigationView
        bottomNavigationView.setOnItemSelectedListener(item -> {
            if (item.getItemId() == R.id.mytopic) {
                loadFragment(new MytopicFragment());
            } else if (item.getItemId() == R.id.myfolder) {
                loadFragment(new MyfolderFragment()); // Đổi từ ProfileFragment nếu cần
            }
            // Nếu fragment được chọn không phải null thì load fragment đó vào FrameLayout
            return true;
        });
        // Load Fragment mặc định khi lần đầu tiên vào Library
        return view;
    }

    // Phương thức thay thế Fragment trong container
    private void loadFragment(Fragment fragment) {
        // Dùng getChildFragmentManager() để quản lý Fragment con
        FragmentTransaction transaction = getChildFragmentManager().beginTransaction();
        transaction.replace(R.id.fragment_container, fragment);  // Đảm bảo rằng R.id.frame_layout là ID của FrameLayout trong layout
        transaction.commit();
    }
}
