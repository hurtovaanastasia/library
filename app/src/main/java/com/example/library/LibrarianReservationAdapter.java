package com.example.library;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Locale;

public class LibrarianReservationAdapter extends RecyclerView.Adapter<LibrarianReservationAdapter.ViewHolder> {

    private List<Reservation> reservations;
    private OnCompleteClickListener listener;

    public interface OnCompleteClickListener {
        void onCompleteClick(Reservation reservation);
    }

    public LibrarianReservationAdapter(List<Reservation> reservations, OnCompleteClickListener listener) {
        this.reservations = reservations;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_reservation_librarian, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Reservation reservation = reservations.get(position);

        holder.tvReaderLogin.setText("Читатель: " + reservation.getReaderLogin());
        holder.tvBookTitle.setText(reservation.getBookTitle());
        holder.tvBookAuthor.setText(reservation.getBookAuthor());

        SimpleDateFormat sdf = new SimpleDateFormat("dd.MM.yyyy", Locale.getDefault());
        holder.tvDueDate.setText("Срок: " + sdf.format(reservation.getDueDate()));

        holder.btnComplete.setOnClickListener(v -> listener.onCompleteClick(reservation));
    }

    @Override
    public int getItemCount() {
        return reservations.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvReaderLogin, tvBookTitle, tvBookAuthor, tvDueDate;
        Button btnComplete;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvReaderLogin = itemView.findViewById(R.id.tv_reader_login);
            tvBookTitle = itemView.findViewById(R.id.tv_book_title);
            tvBookAuthor = itemView.findViewById(R.id.tv_book_author);
            tvDueDate = itemView.findViewById(R.id.tv_due_date);
            btnComplete = itemView.findViewById(R.id.btn_complete);
        }
    }
}