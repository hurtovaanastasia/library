package com.example.library;

import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

public class LibrarianLoginActivity extends AppCompatActivity {

    private EditText etLibrarianId;
    private Button btnLogin;
    private FirebaseFirestore db;
    private static final String TAG = "LibrarianLogin";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_librarian_login);

        db = FirebaseFirestore.getInstance();

        etLibrarianId = findViewById(R.id.et_librarian_id);
        btnLogin = findViewById(R.id.btn_login);

        btnLogin.setOnClickListener(v -> {
            String librarianId = etLibrarianId.getText().toString().trim();
            if (librarianId.isEmpty()) {
                Toast.makeText(this, "Введите ID библиотекаря", Toast.LENGTH_SHORT).show();
                return;
            }

            authenticateLibrarian(librarianId);
        });

        // Кнопка назад
        findViewById(R.id.btn_back).setOnClickListener(v -> finish());
    }

    private void authenticateLibrarian(String librarianId) {
        Log.d(TAG, "Проверяем библиотекаря с ID: " + librarianId);

        db.collection("librarians").document(librarianId)
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        DocumentSnapshot document = task.getResult();

                        if (document.exists()) {
                            Intent intent = new Intent(LibrarianLoginActivity.this, LibrarianActivity.class);
                            startActivity(intent);
                            finish();
                        } else {
                            tryAlternativeSearch(librarianId);
                        }
                    }
                });
    }

    private void tryAlternativeSearch(String librarianId) {
        db.collection("librarians")
                .whereEqualTo("id", librarianId)
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful() && !task.getResult().isEmpty()) {
                        Toast.makeText(this, "Успешный вход", Toast.LENGTH_SHORT).show();

                        Intent intent = new Intent(LibrarianLoginActivity.this, LibrarianActivity.class);
                        startActivity(intent);
                        finish();
                    } else {
                        Log.d(TAG, "Библиотекарь не найден.");
                        Toast.makeText(this,
                                "Библиотекарь не найден. Проверьте ID или обратитесь к администратору",
                                Toast.LENGTH_LONG).show();
                    }
                });
    }
}