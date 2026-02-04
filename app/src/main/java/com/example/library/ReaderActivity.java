package com.example.library;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;
import com.google.firebase.Timestamp;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ReaderActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private ReservationAdapter adapter;
    private List<Reservation> reservationList;
    private FirebaseFirestore db;
    private String readerLogin;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reader);

        db = FirebaseFirestore.getInstance();

        // Получаем логин читателя
        SharedPreferences prefs = getSharedPreferences("library", MODE_PRIVATE);
        readerLogin = prefs.getString("reader_login", "");

        recyclerView = findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        reservationList = new ArrayList<>();
        adapter = new ReservationAdapter(reservationList, this::extendReservation);
        recyclerView.setAdapter(adapter);

        loadReservations();

        // Кнопка выхода
        Button btnLogout = findViewById(R.id.btn_logout);
        btnLogout.setOnClickListener(v -> {
            prefs.edit().remove("reader_login").apply();
            startActivity(new Intent(this, MainActivity.class));
            finish();
        });
    }

    private void loadReservations() {
        db.collection("reservations")
                .whereEqualTo("readerLogin", readerLogin)
                .whereEqualTo("status", "active")
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        reservationList.clear();
                        for (QueryDocumentSnapshot document : task.getResult()) {
                            Reservation reservation = new Reservation();
                            reservation.setId(document.getId());
                            reservation.setReaderLogin(document.getString("readerLogin"));
                            reservation.setBookTitle(document.getString("bookTitle"));
                            reservation.setBookAuthor(document.getString("bookAuthor"));
                            reservation.setDueDate(document.getTimestamp("dueDate").toDate());
                            reservationList.add(reservation);
                        }
                        adapter.notifyDataSetChanged();
                    }
                });
    }

    private void extendReservation(Reservation reservation) {
        // Проверяем, не было ли уже продления
        if (reservation.isExtended()) {
            Toast.makeText(this, "Бронирование уже было продлено", Toast.LENGTH_SHORT).show();
            return;
        }

        // Добавляем 2 недели к текущей дате
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(reservation.getDueDate());
        calendar.add(Calendar.DAY_OF_MONTH, 14);
        Date newDueDate = calendar.getTime();

        // Обновляем в базе данных
        Map<String, Object> updates = new HashMap<>();
        updates.put("dueDate", new Timestamp(newDueDate));
        updates.put("extended", true);

        db.collection("reservations").document(reservation.getId())
                .update(updates)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(this, "Бронирование продлено на 2 недели", Toast.LENGTH_SHORT).show();
                    loadReservations();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Ошибка продления", Toast.LENGTH_SHORT).show();
                });
    }
}