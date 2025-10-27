package com.randi.managementuang;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class DebtAdapter extends RecyclerView.Adapter<DebtAdapter.DebtViewHolder> {

    private List<Debt> debtList;

    public DebtAdapter(List<Debt> debtList) {
        this.debtList = debtList;
    }

    @NonNull
    @Override
    public DebtViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_debt, parent, false);
        return new DebtViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull DebtViewHolder holder, int position) {
        Debt debt = debtList.get(position);
        holder.tvTitle.setText(debt.getTitle());
        holder.tvAmount.setText("Rp " + debt.getAmount());
        holder.tvStatus.setText(debt.isPaid() ? "Status: Lunas" : "Status: Belum Lunas");
    }

    @Override
    public int getItemCount() {
        return debtList.size();
    }

    static class DebtViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvAmount, tvStatus;

        public DebtViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvDebtTitle);
            tvAmount = itemView.findViewById(R.id.tvDebtAmount);
            tvStatus = itemView.findViewById(R.id.tvDebtStatus);
        }
    }
}
