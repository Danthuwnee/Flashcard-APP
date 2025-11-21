package com.example.englishfalshcard.Ui.auth;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import com.example.englishfalshcard.R;
import com.google.firebase.auth.AuthCredential;
import com.google.firebase.auth.EmailAuthProvider;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import android.widget.Toast;
public class ChangepassActivity extends AppCompatActivity {
    EditText passOld, passNew, cofirmPassNew;
    Button buttonDoiMatKhau, buttonHuy;
    TextView btnQuenMK;
    public FirebaseAuth mAuth;
    ProgressBar progressBar;
    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.fragment_change_pass);

        passOld = findViewById(R.id.passOld);
        passNew = findViewById(R.id.passNew);
        cofirmPassNew = findViewById(R.id.cofirmPassNew);
        buttonDoiMatKhau = findViewById(R.id.buttonDoiMatKhau);
        buttonHuy = findViewById(R.id.buttonHuy);
        mAuth = FirebaseAuth.getInstance();
        buttonHuy.setOnClickListener(view -> onBackPressed());
        buttonDoiMatKhau.setOnClickListener(view -> {
            String oldPass = passOld.getText().toString().trim();
            String newPass = passNew.getText().toString().trim();
            String confirmPass = cofirmPassNew.getText().toString().trim();

            if (oldPass.isEmpty() || newPass.isEmpty() || confirmPass.isEmpty()) {
                Toast.makeText(ChangepassActivity.this, "Please fill in all fields", Toast.LENGTH_SHORT).show();
                return;
            }
            if (!newPass.equals(confirmPass)) {
                Toast.makeText(ChangepassActivity.this, "New passwords do not match", Toast.LENGTH_SHORT).show();
                return;
            }
            // Kiểm tra mật khẩu cũ và thay đổi mật khẩu mới
            progressBar.setVisibility(View.VISIBLE);
            FirebaseUser user = mAuth.getCurrentUser();
            if (user != null) {
                // Xác thực mật khẩu cũ
                user.reauthenticate(firebaseAuthCredential(oldPass)).addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        // Thay đổi mật khẩu
                        user.updatePassword(newPass).addOnCompleteListener(updateTask -> {
                            progressBar.setVisibility(View.GONE);
                            if (updateTask.isSuccessful()) {
                                Toast.makeText(ChangepassActivity.this, "Password updated successfully", Toast.LENGTH_SHORT).show();
                            } else {
                                Toast.makeText(ChangepassActivity.this, "Error updating password", Toast.LENGTH_SHORT).show();
                            }
                        });
                    } else {
                        progressBar.setVisibility(View.GONE);
                        Toast.makeText(ChangepassActivity.this, "Old password is incorrect", Toast.LENGTH_SHORT).show();
                    }
                });
            }
        });
    }
    private AuthCredential firebaseAuthCredential(String password) {
        FirebaseUser user = mAuth.getCurrentUser();
        if (user != null) {
            return EmailAuthProvider.getCredential(user.getEmail(), password); // Tạo credential từ email và mật khẩu cũ
        }
        return null;
    }
}
