package com.example.englishfalshcard.Ui.main.main;
import android.app.Dialog;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.LinearLayout;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;
import androidx.fragment.app.FragmentManager;
import androidx.media3.ui.PlayerView;
import androidx.media3.common.MediaItem;
import androidx.media3.exoplayer.ExoPlayer;

import com.example.englishfalshcard.Data.firebase.FirebaseAuthService;
import com.example.englishfalshcard.Ui.main.fragments.Home_fragment;
import com.example.englishfalshcard.Ui.main.fragments.Library_fragment;
import com.example.englishfalshcard.Ui.auth.LoginActivity;
import com.example.englishfalshcard.Ui.main.fragments.ProfileFragment;
import com.example.englishfalshcard.Ui.main.fragments.Translate_fragment;
import com.example.englishfalshcard.R;
import com.example.englishfalshcard.databinding.ActivityMainBinding;

public class MainActivity extends AppCompatActivity {
    ActivityMainBinding binding;
    FirebaseAuthService auth;
    private ExoPlayer exoPlayer;
    private PlayerView playerView;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        binding.bottomNav.setBackground(null);
        replaceFragment(new Home_fragment());
        binding.bottomNav.setOnItemSelectedListener(item -> {
                   if (item.getItemId() == R.id.home) {
                       replaceFragment(new Home_fragment());
                   } else if (item.getItemId() == R.id.rank) {
                       replaceFragment(new Translate_fragment());
                   } else if (item.getItemId() == R.id.library) {
                       replaceFragment(new Library_fragment());
                   }
                   else if (item.getItemId() == R.id.profile) {
                       replaceFragment(new ProfileFragment());
                   }
                   return true;
        });
        auth = new FirebaseAuthService();
        if (!auth.isLoggedIn()) {
            Intent intent = new Intent(getApplicationContext(), LoginActivity.class);
            startActivity(intent);
            finish();
        }
        binding.fab.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                showBottomDialog();
            }
        });

//        View headerView = navigationView.getHeaderView(0);
//        TextView txtName = headerView.findViewById(R.id.txtName);
//        TextView txtUsername = headerView.findViewById(R.id.txtUsername);
//        ImageView avatar = headerView.findViewById(R.id.avatar);
//        User usernew = new User( user.getUid(),user.getDisplayName(),user.getEmail(),user.getPhoneNumber(),user.getUid());
//        txtName.setText(usernew.getName());
//        txtUsername.setText(usernew.getEmail());
//      avatar.setImageResource(R.drawable.logo);
//    }
//    @Override
//    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
//        if (item.getItemId() == R.id.home) {
//            getSupportFragmentManager().beginTransaction().replace(R.id.fragment_container, new Home_fragment()).commit();
//        } else if (item.getItemId() == R.id.DoiMatKhau) {
//            Intent intent = new Intent(getApplicationContext(), ChangepassActivity.class);
//            startActivity(intent);
//        } else if (item.getItemId() == R.id.DangXuat) {
//            FirebaseAuth.getInstance().signOut();
//            Intent intent = new Intent(getApplicationContext(), LoginActivity.class);
//            startActivity(intent);
//            finish();
//        }
//        drawerLayout.closeDrawer(GravityCompat.START);
//        return true;

   // Khởi tạo ExoPlayer
        ExoPlayer exoPlayer = new ExoPlayer.Builder(this).build();
        // Tạo MediaItem từ nhạc
        MediaItem mediaItem = MediaItem.fromUri("android.resource://" + getPackageName() + "/" + R.raw.megalovania);
        // Cài đặt MediaItem và phát nhạc
        exoPlayer.setMediaItem(mediaItem);
        exoPlayer.prepare();
        exoPlayer.setPlayWhenReady(true);
        // Gắn ExoPlayer vào PlayerView để hiển thị
        PlayerView playerView = findViewById(R.id.player_view);
        playerView.setPlayer(exoPlayer);
    }
    private void showBottomDialog() {
        final Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.bottomsheetlayout);
        LinearLayout CreateTopic = dialog.findViewById(R.id.createTopic);
        LinearLayout createFolder = dialog.findViewById(R.id.createFolder);
        CreateTopic.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(getApplicationContext(), CreateTopicActivity.class);
                startActivity(intent);
            }
        });
        createFolder.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(getApplicationContext(), CreateFolder.class);
                startActivity(intent);
            }
        });
        dialog.show();
        dialog.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        dialog.getWindow().getAttributes().windowAnimations = R.style.DialogAnimation;
        dialog.getWindow().setGravity(Gravity.BOTTOM);

    }
    private void replaceFragment(Fragment fragment) {
        FragmentManager fragmentmanger = getSupportFragmentManager();
        FragmentTransaction fragmentTransaction = fragmentmanger.beginTransaction();
        fragmentTransaction.replace(R.id.frame_layout,fragment);
        fragmentTransaction.commit();
    }
    @Override
    protected void onPause() {
        super.onPause();
        // Dừng nhạc khi ứng dụng không hiển thị
        if (exoPlayer != null) {
            exoPlayer.pause();
        }
    }
    @Override
    protected void onResume() {
        super.onResume();
        // Tiếp tục phát nhạc khi ứng dụng quay lại foreground
        if (exoPlayer != null && !exoPlayer.isPlaying()) {
            exoPlayer.play();
        }
    }
    @Override
    protected void onDestroy() {
        super.onDestroy();
        // Giải phóng tài nguyên ExoPlayer
        if (exoPlayer != null) {
            exoPlayer.release();
        }
    }
}
