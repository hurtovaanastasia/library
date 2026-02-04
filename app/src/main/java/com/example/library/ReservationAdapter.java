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

public class ReservationAdapter extends RecyclerView.Adapter<ReservationAdapter.ViewHolder> {

    private List<Reservation> reservations;
    private OnExtendClickListener listener;

    public interface OnExtendClickListener {
        void onExtendClick(Reservation reservation);
    }

    public ReservationAdapter(List<Reservation> reservations, OnExtendClickListener listener) {
        this.reservations = reservations;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_reservation, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Reservation reservation = reservations.get(position);

        holder.tvBookTitle.setText(reservation.getBookTitle());
        holder.tvBookAuthor.setText(reservation.getBookAuthor());

        SimpleDateFormat sdf = new SimpleDateFormat("dd.MM.yyyy", Locale.getDefault());
        holder.tvDueDate.setText("Срок сдачи: " + sdf.format(reservation.getDueDate()));

        if (reservation.isExtended()) {
            holder.btnExtend.setEnabled(false);
            holder.btnExtend.setText("Продлено");
        } else {
            holder.btnExtend.setEnabled(true);
            holder.btnExtend.setText("Продлить на 2 недели");
            holder.btnExtend.setOnClickListener(v -> listener.onExtendClick(reservation));
        }
    }

    @Override
    public int getItemCount() {
        return reservations.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvBookTitle, tvBookAuthor, tvDueDate;
        Button btnExtend;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvBookTitle = itemView.findViewById(R.id.tv_book_title);
            tvBookAuthor = itemView.findViewById(R.id.tv_book_author);
            tvDueDate = itemView.findViewById(R.id.tv_due_date);
            btnExtend = itemView.findViewById(R.id.btn_extend);
        }
    }
}