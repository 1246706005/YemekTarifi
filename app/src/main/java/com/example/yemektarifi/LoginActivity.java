package com.example.yemektarifi;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

// NOT: Artık SharedPreferences kullanılmıyor, her açılışta giriş istenir.

public class LoginActivity extends AppCompatActivity {

    private EditText etUsername, etPassword;
    private Button btnLogin;
    private TextView tvRegisterLink;
    private DB db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Uygulama her açıldığında giriş ekranını göstermeye devam et.
        setContentView(R.layout.activity_login);

        etUsername = findViewById(R.id.et_username_login);
        etPassword = findViewById(R.id.et_password_login);
        btnLogin = findViewById(R.id.btn_login);
        tvRegisterLink = findViewById(R.id.tv_register_link);

        db = new DB(this);

        btnLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String username = etUsername.getText().toString().trim();
                String password = etPassword.getText().toString().trim();

                if (username.isEmpty() || password.isEmpty()) {
                    Toast.makeText(LoginActivity.this, "Lütfen tüm alanları doldurun.", Toast.LENGTH_SHORT).show();
                } else {
                    boolean isValid = db.checkUser(username, password);

                    if (isValid) {
                        Toast.makeText(LoginActivity.this, "Giriş Başarılı!", Toast.LENGTH_LONG).show();

                        // Başarılı girişte ana sayfaya (Yemek Listesi) yönlendir.
                        startActivity(new Intent(LoginActivity.this, MainActivity.class));
                        // Giriş ekranını kapat ki, ana sayfadan geri tuşuna basınca uygulama kapansın.
                        finish();
                    } else {
                        Toast.makeText(LoginActivity.this, "Kullanıcı adı veya şifre hatalı.", Toast.LENGTH_LONG).show();
                    }
                }
            }
        });

        tvRegisterLink.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                // Kaydol ekranına yönlendir
                startActivity(new Intent(LoginActivity.this, RegisterActivity.class));
            }
        });
    }
}