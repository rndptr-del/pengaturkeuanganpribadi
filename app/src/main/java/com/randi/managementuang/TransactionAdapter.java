package com.randi.managementuang;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class TransactionAdapter extends RecyclerView.Adapter<TransactionAdapter.ViewHolder> {

    public interface OnDeleteClickListener {
        void onDelete(String transactionId);
    }

    private List<Transaction> transactionList;
    public OnDeleteClickListener deleteClickListener;

    public TransactionAdapter(List<Transaction> transactionList, OnDeleteClickListener listener) {
        this.transactionList = transactionList;
        this.deleteClickListener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_transaction, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Transaction transaction = transactionList.get(position);

        holder.txtTitle.setText(transaction.getTitle());
        holder.txtAmount.setText("Rp " + transaction.getAmount());
        holder.txtType.setText(transaction.getType());

        // Warna dinamis untuk nominal
        if (transaction.getType().equalsIgnoreCase("Pengeluaran")) {
            holder.txtAmount.setTextColor(Color.parseColor("#F44336")); // Merah
        } else {
            holder.txtAmount.setTextColor(Color.parseColor("#4CAF50")); // Hijau
        }

        // Format waktu
        long timestamp = transaction.getTimestamp();
        String dateStr = new SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault())
                .format(new Date(timestamp));
        holder.txtDate.setText(dateStr);

        // Tampilkan kategori dengan ikon
        String kategori = transaction.getKategori();
        String ikon = "";

        switch (kategori.toLowerCase()) {
            case "makanan":
                ikon = "\uD83C\uDF7D️ "; // 🍽️
                break;
            case "transportasi":
                ikon = "\uD83D\uDE8C "; // 🚌
                break;
            case "belanja":
                ikon = "\uD83D\uDED2 "; // 🛒
                break;
            case "tagihan":
                ikon = "\uD83D\uDCB3 "; // 💳
                break;
            default:
                ikon = "\uD83D\uDCC5 "; // 📅
                break;
        }

        holder.txtKategori.setText("Kategori: " + ikon + kategori);

        // Tombol hapus
        holder.btnDelete.setOnClickListener(v -> {
            if (deleteClickListener != null) {
                deleteClickListener.onDelete(transaction.getId());
            }
        });
    }

    @Override
    public int getItemCount() {
        return transactionList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView txtTitle, txtAmount, txtType, txtDate, txtKategori;
        Button btnDelete;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            txtTitle = itemView.findViewById(R.id.tvJudul);
            txtAmount = itemView.findViewById(R.id.tvNominal);
            txtType = itemView.findViewById(R.id.tvTipe);
            txtDate = itemView.findViewById(R.id.tvDate);
            txtKategori = itemView.findViewById(R.id.tvKategori);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
    }
}
