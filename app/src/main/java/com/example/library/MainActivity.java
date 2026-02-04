package com.example.library;

import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        Button btnReader = findViewById(R.id.btn_reader);
        Button btnLibrarian = findViewById(R.id.btn_librarian);

        btnReader.setOnClickListener(v -> {
            startActivity(new Intent(MainActivity.this, ReaderLoginActivity.class));
        });

        btnLibrarian.setOnClickListener(v -> {
            startActivity(new Intent(MainActivity.this, LibrarianLoginActivity.class));
        });
    }
}