package com.example.library;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import java.util.List;

public class BookAdapter extends RecyclerView.Adapter<BookAdapter.ViewHolder> {

    private List<Book> books;
    private OnBookLongClickListener listener;

    public interface OnBookLongClickListener {
        void onBookLongClick(Book book);
    }

    public BookAdapter(List<Book> books, OnBookLongClickListener listener) {
        this.books = books;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_book, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Book book = books.get(position);

        holder.tvTitle.setText(book.getTitle());
        holder.tvAuthor.setText("Автор: " + book.getAuthor());

        // Отображаем статус книги
        String status = "В наличии";
        int color = 0xFF4CAF50; // Зеленый

        if ("reserved".equals(book.getStatus())) {
            status = "В брони";
            color = 0xFFF44336; // Красный
        }

        holder.tvStatus.setText(status);
        holder.tvStatus.setTextColor(color);

        // Долгое нажатие для удаления
        holder.itemView.setOnLongClickListener(v -> {
            listener.onBookLongClick(book);
            return true;
        });
    }

    @Override
    public int getItemCount() {
        return books.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvAuthor, tvStatus;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tv_title);
            tvAuthor = itemView.findViewById(R.id.tv_author);
            tvStatus = itemView.findViewById(R.id.tv_status);
        }
    }
}