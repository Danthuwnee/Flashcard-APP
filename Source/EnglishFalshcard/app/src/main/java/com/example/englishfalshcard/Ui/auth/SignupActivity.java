package com.example.englishfalshcard.Ui.auth;
import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.ProgressBar;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import com.example.englishfalshcard.Data.firebase.FirebaseAuthService;
import com.example.englishfalshcard.R;
import com.example.englishfalshcard.Ui.main.main.MainActivity;
import com.example.englishfalshcard.Viewmodel.UserViewModel;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseUser;
public class SignupActivity extends AppCompatActivity {
    EditText emailDK, matkhau, hoteDK, soDTDK,Confmatkhau;
    TextView btnDangNhap;
    Button btnDK;
    ImageView seepassword, seepasswordcheck;
    ProgressBar progressBar;
    FirebaseAuthService authService;
    UserViewModel userViewModel;
    boolean check = false;
    boolean check2 = false;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.fragment_register);
        emailDK = findViewById(R.id.emailDK);
        matkhau = findViewById(R.id.matkhau);
        hoteDK = findViewById(R.id.hoteDK);
        soDTDK = findViewById(R.id.soDTDK);
        btnDK = findViewById(R.id.btnDK);
        Confmatkhau = findViewById(R.id.Confmatkhau);
        seepassword = findViewById(R.id.seepassword);
        seepasswordcheck = findViewById(R.id.seepasswordcheck);
        btnDangNhap = findViewById(R.id.btnDangNhap);
        progressBar = findViewById(R.id.progressBar);
        authService = new FirebaseAuthService();
        btnDangNhap.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                onBackPressed();
            }
        });
        seepassword.setOnClickListener(view ->{
            if (check){
                matkhau.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
                seepassword.setImageResource(R.drawable.eyeofff);
            } else {
                matkhau.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD);
                seepassword.setImageResource(R.drawable.password_show);
            }
            check = !check;
        });
        seepasswordcheck.setOnClickListener(view ->{
            if (check2){
                matkhau.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
                seepasswordcheck.setImageResource(R.drawable.eyeofff);
            } else {
                matkhau.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD);
                seepasswordcheck.setImageResource(R.drawable.password_show);
            }
            check2 = !check2;
        });
        btnDK.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                progressBar.setVisibility(View.VISIBLE);
                String email = emailDK.getText().toString().trim();
                String password = matkhau.getText().toString().trim();
                String passwordcheck = Confmatkhau.getText().toString().trim();
                String fullName = hoteDK.getText().toString().trim();
                String phone = soDTDK.getText().toString().trim();
                if (TextUtils.isEmpty(email) || TextUtils.isEmpty(password) || TextUtils.isEmpty(fullName) || TextUtils.isEmpty(phone)) {
                    Toast.makeText(SignupActivity.this, "Vui lòng nhập đầy đủ thông tin", Toast.LENGTH_SHORT).show();
                    progressBar.setVisibility(View.GONE);
                    return;
                }
                if(!password.equals(passwordcheck)){
                    Toast.makeText(SignupActivity.this, "Mật khẩu không khớp, vui lòng kiểm tra lại!!", Toast.LENGTH_SHORT).show();
                    progressBar.setVisibility(View.GONE);
                    return;
                }
                // Tạo người dùng mới
                authService.createUser(fullName,email,password,phone)
                        .addOnCompleteListener(new OnCompleteListener<AuthResult>() {
                            @Override
                            public void onComplete(@NonNull Task<AuthResult> task) {
                                progressBar.setVisibility(View.GONE);
                                if (task.isSuccessful()) {
                                    if (authService.isLoggedIn()) {
                                        // Chuyển đến màn hình chính sau khi đăng ký thành công
                                        Toast.makeText(SignupActivity.this, "Đăng ký thành công", Toast.LENGTH_SHORT).show();
                                        startActivity(new Intent(SignupActivity.this, MainActivity.class));
                                        finish();
                                    }
                                } else {
                                    Toast.makeText(SignupActivity.this, "Đăng ký thất bại", Toast.LENGTH_SHORT).show();
                                }
                            }
                        });
            }
        });
    }
}
