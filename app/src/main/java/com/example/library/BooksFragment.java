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
import android.widget.EditText;
import android.widget.Toast;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class BooksFragment extends Fragment {

    private RecyclerView recyclerView;
    private BookAdapter adapter;
    private List<Book> bookList;
    private FirebaseFirestore db;
    private FloatingActionButton fabAddBook;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_books, container, false);

        db = FirebaseFirestore.getInstance();

        recyclerView = view.findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        bookList = new ArrayList<>();
        adapter = new BookAdapter(bookList, book -> showDeleteDialog(book));
        recyclerView.setAdapter(adapter);

        fabAddBook = view.findViewById(R.id.fab_add_book);
        fabAddBook.setOnClickListener(v -> showAddBookDialog());

        loadBooks();

        return view;
    }

    private void loadBooks() {
        db.collection("books")
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        bookList.clear();
                        for (QueryDocumentSnapshot document : task.getResult()) {
                            Book book = new Book();
                            book.setId(document.getId());
                            book.setTitle(document.getString("title"));
                            book.setAuthor(document.getString("author"));
                            book.setStatus(document.getString("status"));
                            bookList.add(book);
                        }
                        adapter.notifyDataSetChanged();
                    }
                });
    }

    private void showAddBookDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        builder.setTitle("Добавить книгу");

        View dialogView = LayoutInflater.from(getContext()).inflate(R.layout.dialog_add_book, null);
        EditText etTitle = dialogView.findViewById(R.id.et_title);
        EditText etAuthor = dialogView.findViewById(R.id.et_author);

        builder.setView(dialogView);

        builder.setPositiveButton("Добавить", (dialog, which) -> {
            String title = etTitle.getText().toString().trim();
            String author = etAuthor.getText().toString().trim();

            if (title.isEmpty() || author.isEmpty()) {
                Toast.makeText(getContext(), "Заполните все поля", Toast.LENGTH_SHORT).show();
                return;
            }

            addBook(title, author);
        });

        builder.setNegativeButton("Отмена", null);
        builder.show();
    }

    private void addBook(String title, String author) {
        Map<String, Object> book = new HashMap<>();
        book.put("title", title);
        book.put("author", author);
        book.put("status", "available"); // Все новые книги сразу доступны

        db.collection("books")
                .add(book)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(getContext(), "Книга добавлена", Toast.LENGTH_SHORT).show();
                    loadBooks();
                });
    }

    private void showDeleteDialog(Book book) {
        new AlertDialog.Builder(getContext())
                .setTitle("Удаление книги")
                .setMessage("Удалить книгу \"" + book.getTitle() + "\"?")
                .setPositiveButton("Удалить", (dialog, which) -> {
                    // Проверяем, не забронирована ли книга
                    if ("reserved".equals(book.getStatus())) {
                        Toast.makeText(getContext(), "Нельзя удалить забронированную книгу", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    deleteBook(book);
                })
                .setNegativeButton("Отмена", null)
                .show();
    }

    private void deleteBook(Book book) {
        db.collection("books").document(book.getId())
                .delete()
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(getContext(), "Книга удалена", Toast.LENGTH_SHORT).show();
                    loadBooks();
                });
    }
}