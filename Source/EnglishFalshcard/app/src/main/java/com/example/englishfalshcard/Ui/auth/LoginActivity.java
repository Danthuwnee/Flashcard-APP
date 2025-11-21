package com.example.englishfalshcard.Ui.auth;
import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.text.TextUtils;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.example.englishfalshcard.Data.firebase.FirebaseAuthService;
import com.example.englishfalshcard.R;
import com.example.englishfalshcard.Ui.main.main.MainActivity;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import org.checkerframework.checker.nullness.qual.NonNull;
public class LoginActivity extends AppCompatActivity {
    EditText tenDN,matkhau;
    TextView btnQuenMK,btnDangNhap,btnDangKy;
    ImageView unseepasswpord;
    boolean check = false;
    FirebaseAuthService auth = new FirebaseAuthService();
    ProgressBar progressBar;
    @Override
    public void onStart() {
        super.onStart();
        if(auth.isLoggedIn()){
            Intent intent = new Intent( LoginActivity.this, MainActivity.class);
            startActivity(intent);
            finish();
        }
    }
    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.fragment_login);
        tenDN = findViewById(R.id.tenDN);
        matkhau = findViewById(R.id.matkhau);
        btnQuenMK = findViewById(R.id.btnQuenMK);
        btnDangNhap = findViewById(R.id.btnDN);
        btnDangKy = findViewById(R.id.btnDangKy);
        unseepasswpord = findViewById(R.id.unseepasswpord);
        progressBar = findViewById(R.id.progressBar);
        btnDangKy.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(LoginActivity.this, SignupActivity.class);
                startActivity(intent);
            }
        });
        btnQuenMK.setOnClickListener(view -> {
            Intent intent = new Intent(LoginActivity.this, ForgotPasswordActivity.class);
            startActivity(intent);
        });
        unseepasswpord.setOnClickListener(view ->{
            if (check){
                matkhau.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
                unseepasswpord.setImageResource(R.drawable.eyeofff);
            } else {
                matkhau.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD);
                unseepasswpord.setImageResource(R.drawable.password_show);
            }
            check = !check;
        });
        btnDangNhap.setOnClickListener(view -> {
            progressBar.setVisibility(View.VISIBLE);
            String email = tenDN.getText().toString();
            String password = matkhau.getText().toString();

            if (TextUtils.isEmpty(email) || TextUtils.isEmpty(password)) {
                Toast.makeText(LoginActivity.this, "Vui lòng nhập đầy đủ thông tin", Toast.LENGTH_SHORT).show();
                progressBar.setVisibility(View.GONE);
                return;
            }
            auth.login(email, password).addOnCompleteListener(new OnCompleteListener<FirebaseUser>() {
                @Override
                public void onComplete(@androidx.annotation.NonNull Task<FirebaseUser> task) {
                    progressBar.setVisibility(View.GONE);
                    if (task.isSuccessful()) {
//                      FirebaseUser user = task.getResult();
                        Intent intent = new Intent(LoginActivity.this, MainActivity.class);
                        startActivity(intent);
                        Toast.makeText(LoginActivity.this, "Đăng nhập thành công", Toast.LENGTH_SHORT).show();
                        finish();
                    } else {
                        Toast.makeText(LoginActivity.this, "Đăng nhập thất bại", Toast.LENGTH_SHORT).show();
                    }
                }
            });
        });
    }
}
