package com.randi.managementuang;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Button;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;
import java.text.NumberFormat;
import java.util.Locale;

public class DailyExpenseAdapter extends RecyclerView.Adapter<DailyExpenseAdapter.ViewHolder> {

    private final List<DailyExpense> expenses;

    public DailyExpenseAdapter(List<DailyExpense> expenses) {
        this.expenses = expenses;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_daily_expense, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        DailyExpense data = expenses.get(position);

        holder.tvDate.setText(data.getDate());

        NumberFormat formatRupiah = NumberFormat.getCurrencyInstance(new Locale("in", "ID"));
        holder.tvTotal.setText(formatRupiah.format(data.getTotal()));

        holder.btnDetail.setOnClickListener(v -> {
            Context context = v.getContext();
            Intent intent = new Intent(context, DetailTransaksiHarianActivity.class);
            intent.putExtra("tanggal", data.getDate()); // kirim tanggal
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return expenses.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvDate, tvTotal;
        Button btnDetail;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvDate = itemView.findViewById(R.id.tvTanggalHarian);
            tvTotal = itemView.findViewById(R.id.tvTotalHarian);
            btnDetail = itemView.findViewById(R.id.btnDetail);
        }
    }
}
