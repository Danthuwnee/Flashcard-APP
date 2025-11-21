package com.example.englishfalshcard.Ui.main.main;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import com.example.englishfalshcard.Model.vocaluuthich;
import com.example.englishfalshcard.R;
import com.example.englishfalshcard.Ui.main.fragments.AllVocaFragment;
import com.example.englishfalshcard.Ui.main.fragments.ChuahocFragment;
import com.example.englishfalshcard.Ui.main.fragments.DahocFragment;
import com.example.englishfalshcard.Ui.main.fragments.DathuocFragment;
import com.example.englishfalshcard.Ui.main.fragments.UathichFragment;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.auth.FirebaseUser;

public class Vocaburalyacty extends AppCompatActivity {
    private ImageView btnBack;
    private BottomNavigationView bottomNav;
    private FirebaseUser currentUser;
    private String userId;
    private vocaluuthich vocal;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_vocaburalyacty);
        Intent intent = getIntent();
        String topicId = intent.getStringExtra("topicId");
        // Khởi tạo nút Back
        btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(view -> onBackPressed());

        // Khởi tạo BottomNavigationView
        bottomNav = findViewById(R.id.topnav);
        // Fragment mặc định
        replaceFragment(new AllVocaFragment(topicId));
        // Sự kiện chọn mục trên BottomNavigationView
        // Sự kiện chọn mục trên BottomNavigationView
        bottomNav.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.tatca) {
                replaceFragment(new AllVocaFragment(topicId));
            } else if (itemId == R.id.chuahoc) {
                replaceFragment(new ChuahocFragment());
            } else if (itemId == R.id.dahoc) {
                replaceFragment(new DahocFragment());
            } else if (itemId == R.id.dathuoc) {
                replaceFragment(new DathuocFragment());
            } else if (itemId == R.id.uuthich) {
                replaceFragment(new UathichFragment());
            }
            return true;
        });

    }
    private void replaceFragment(Fragment fragment) {
        FragmentManager fragmentManager = getSupportFragmentManager();
        FragmentTransaction fragmentTransaction = fragmentManager.beginTransaction();
        fragmentTransaction.replace(R.id.frame_layoutvoca, fragment);
        fragmentTransaction.commit();
    }
}
