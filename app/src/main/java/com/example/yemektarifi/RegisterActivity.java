package com.example.yemektarifi;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

public class RegisterActivity extends AppCompatActivity {

    private EditText etUsername, etPassword;
    private Button btnRegister;
    private TextView tvLoginLink;
    private DB db; // DB sınıfını burada kullanıyoruz

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        etUsername = findViewById(R.id.et_username_register);
        etPassword = findViewById(R.id.et_password_register);
        btnRegister = findViewById(R.id.btn_register);
        tvLoginLink = findViewById(R.id.tv_login_link);

        db = new DB(this);

        btnRegister.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String username = etUsername.getText().toString().trim();
                String password = etPassword.getText().toString().trim();

                if (username.isEmpty() || password.isEmpty()) {
                    Toast.makeText(RegisterActivity.this, "Lütfen tüm alanları doldurun.", Toast.LENGTH_SHORT).show();
                } else {
                    boolean isRegistered = db.registerUser(username, password);

                    if (isRegistered) {
                        Toast.makeText(RegisterActivity.this, "Kayıt Başarılı!", Toast.LENGTH_LONG).show();
                        // Giriş ekranına yönlendir
                        startActivity(new Intent(RegisterActivity.this, LoginActivity.class));
                        finish();
                    } else {
                        Toast.makeText(RegisterActivity.this, "Hata: Kullanıcı adı zaten mevcut veya kayıt başarısız.", Toast.LENGTH_LONG).show();
                    }
                }
            }
        });

        tvLoginLink.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                // Giriş ekranına yönlendir
                startActivity(new Intent(RegisterActivity.this, LoginActivity.class));
            }
        });
    }
}