package com.example.library;

import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import com.google.firebase.firestore.FirebaseFirestore;

public class ReaderLoginActivity extends AppCompatActivity {

    private EditText etLogin;
    private Button btnLogin;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reader_login);

        db = FirebaseFirestore.getInstance();

        etLogin = findViewById(R.id.et_login);
        btnLogin = findViewById(R.id.btn_login);

        btnLogin.setOnClickListener(v -> {
            String login = etLogin.getText().toString().trim();
            if (login.isEmpty()) {
                Toast.makeText(this, "Введите логин", Toast.LENGTH_SHORT).show();
                return;
            }

            // Проверяем существование читателя
            db.collection("users")
                    .whereEqualTo("login", login)
                    .get()
                    .addOnCompleteListener(task -> {
                        if (task.isSuccessful() && !task.getResult().isEmpty()) {
                            // Сохраняем логин читателя
                            SharedPreferences prefs = getSharedPreferences("library", MODE_PRIVATE);
                            prefs.edit().putString("reader_login", login).apply();

                            // Переходим к активити читателя
                            Intent intent = new Intent(ReaderLoginActivity.this, ReaderActivity.class);
                            startActivity(intent);
                            finish();
                        } else {
                            Toast.makeText(this, "Читатель не найден", Toast.LENGTH_SHORT).show();
                        }
                    });
        });

        // Кнопка назад
        findViewById(R.id.btn_back).setOnClickListener(v -> finish());
    }
}