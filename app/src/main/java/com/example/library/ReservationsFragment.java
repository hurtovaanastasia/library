package com.example.library;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.app.AlertDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.Timestamp;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ReservationsFragment extends Fragment {

    private RecyclerView recyclerView;
    private LibrarianReservationAdapter adapter;
    private List<Reservation> reservationList;
    private FirebaseFirestore db;
    private FloatingActionButton fabAddReservation;

    // Списки для хранения данных
    private List<String> availableBookTitles = new ArrayList<>();
    private List<Book> availableBooks = new ArrayList<>(); // Храним книги для доступа к ID

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_reservations, container, false);

        db = FirebaseFirestore.getInstance();

        recyclerView = view.findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        reservationList = new ArrayList<>();
        adapter = new LibrarianReservationAdapter(reservationList, this::completeReservation);
        recyclerView.setAdapter(adapter);

        fabAddReservation = view.findViewById(R.id.fab_add_reservation);
        fabAddReservation.setOnClickListener(v -> {
            // Сначала загружаем доступные книги
            loadAvailableBooks();
        });

        // Загружаем текущие брони
        loadReservations();

        return view;
    }

    private void loadAvailableBooks() {
        db.collection("books")
                .whereEqualTo("status", "available")
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        // Очищаем списки
                        availableBookTitles.clear();
                        availableBooks.clear();

                        int bookCount = task.getResult().size();

                        if (bookCount == 0) {
                            Toast.makeText(getContext(), "Нет доступных книг для бронирования", Toast.LENGTH_SHORT).show();
                            return;
                        }

                        // Заполняем списки
                        for (QueryDocumentSnapshot document : task.getResult()) {
                            Book book = new Book();
                            book.setId(document.getId());
                            book.setTitle(document.getString("title"));
                            book.setAuthor(document.getString("author"));
                            book.setStatus(document.getString("status"));

                            availableBooks.add(book);
                            availableBookTitles.add(book.getTitle() + " - " + book.getAuthor());
                        }

                        // Показываем диалог с книгами
                        showAddReservationDialog();

                    } else {
                        Toast.makeText(getContext(), "Ошибка загрузки книг", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void showAddReservationDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        builder.setTitle("Добавить бронирование");

        View dialogView = LayoutInflater.from(getContext()).inflate(R.layout.dialog_add_reservation, null);
        EditText etReaderLogin = dialogView.findViewById(R.id.et_reader_login);
        Spinner spinnerBooks = dialogView.findViewById(R.id.spinner_books);

        // Настраиваем Spinner
        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(
                getContext(),
                android.R.layout.simple_spinner_item,
                availableBookTitles
        );
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerBooks.setAdapter(spinnerAdapter);

        builder.setView(dialogView);

        builder.setPositiveButton("Добавить", (dialog, which) -> {
            String readerLogin = etReaderLogin.getText().toString().trim();
            int selectedPosition = spinnerBooks.getSelectedItemPosition();

            if (readerLogin.isEmpty()) {
                Toast.makeText(getContext(), "Введите логин читателя", Toast.LENGTH_SHORT).show();
                return;
            }

            if (selectedPosition < 0 || selectedPosition >= availableBooks.size()) {
                Toast.makeText(getContext(), "Выберите книгу", Toast.LENGTH_SHORT).show();
                return;
            }

            // Получаем выбранную книгу
            Book selectedBook = availableBooks.get(selectedPosition);

            // Создаем бронирование
            createReservation(readerLogin, selectedBook.getTitle(), selectedBook.getAuthor(), selectedBook.getId());
        });

        builder.setNegativeButton("Отмена", null);

        AlertDialog dialog = builder.create();
        dialog.show();
    }

    private void createReservation(String readerLogin, String bookTitle, String bookAuthor, String bookId) {
        // Сначала проверяем существование читателя
        db.collection("users")
                .whereEqualTo("login", readerLogin)
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        if (task.getResult().isEmpty()) {
                            // Создаем нового читателя
                            createNewReader(readerLogin, bookTitle, bookAuthor, bookId);
                        } else {
                            // Читатель уже существует
                            saveReservation(readerLogin, bookTitle, bookAuthor, bookId);
                        }
                    }
                });
    }

    private void createNewReader(String readerLogin, String bookTitle, String bookAuthor, String bookId) {
        Map<String, Object> user = new HashMap<>();
        user.put("login", readerLogin);
        user.put("userType", "reader");

        db.collection("users")
                .add(user)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(getContext(), "Создан новый читатель: " + readerLogin, Toast.LENGTH_SHORT).show();
                    saveReservation(readerLogin, bookTitle, bookAuthor, bookId);
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(getContext(), "Ошибка создания читателя", Toast.LENGTH_SHORT).show();
                });
    }

    private void saveReservation(String readerLogin, String bookTitle, String bookAuthor, String bookId) {
        // Создаем бронирование (срок 2 недели)
        Calendar calendar = Calendar.getInstance();
        calendar.add(Calendar.DAY_OF_MONTH, 14);
        Date dueDate = calendar.getTime();

        Map<String, Object> reservation = new HashMap<>();
        reservation.put("readerLogin", readerLogin);
        reservation.put("bookTitle", bookTitle);
        reservation.put("bookAuthor", bookAuthor);
        reservation.put("dueDate", new Timestamp(dueDate));
        reservation.put("status", "active");
        reservation.put("extended", false);

        db.collection("reservations")
                .add(reservation)
                .addOnSuccessListener(documentReference -> {
                    // Обновляем статус книги на "reserved"
                    db.collection("books").document(bookId)
                            .update("status", "reserved")
                            .addOnSuccessListener(aVoid -> {
                                Toast.makeText(getContext(),
                                        "Бронирование создано!\nКнига: " + bookTitle +
                                                "\nЧитатель: " + readerLogin,
                                        Toast.LENGTH_LONG).show();

                                // Обновляем оба списка
                                loadReservations();
                            });
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(getContext(), "Ошибка создания бронирования", Toast.LENGTH_SHORT).show();
                });
    }

    private void loadReservations() {
        db.collection("reservations")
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

                            Timestamp timestamp = document.getTimestamp("dueDate");
                            if (timestamp != null) {
                                reservation.setDueDate(timestamp.toDate());
                            } else {
                                // Если дата не установлена, ставим текущую + 14 дней
                                Calendar calendar = Calendar.getInstance();
                                calendar.add(Calendar.DAY_OF_MONTH, 14);
                                reservation.setDueDate(calendar.getTime());
                            }

                            reservationList.add(reservation);
                        }
                        adapter.notifyDataSetChanged();
                    }
                });
    }

    private void completeReservation(Reservation reservation) {
        // Завершаем бронирование
        db.collection("reservations").document(reservation.getId())
                .update("status", "completed")
                .addOnSuccessListener(aVoid -> {
                    // Ищем ID книги для обновления статуса
                    db.collection("books")
                            .whereEqualTo("title", reservation.getBookTitle())
                            .whereEqualTo("author", reservation.getBookAuthor())
                            .get()
                            .addOnCompleteListener(task -> {
                                if (task.isSuccessful() && !task.getResult().isEmpty()) {
                                    String bookId = task.getResult().getDocuments().get(0).getId();
                                    // Возвращаем книгу в доступные
                                    db.collection("books").document(bookId)
                                            .update("status", "available")
                                            .addOnSuccessListener(aVoid2 -> {
                                                Toast.makeText(getContext(), "Бронирование завершено", Toast.LENGTH_SHORT).show();
                                                loadReservations(); // Обновляем список
                                            });
                                }
                            });
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(getContext(), "Ошибка завершения бронирования", Toast.LENGTH_SHORT).show();
                });
    }
}