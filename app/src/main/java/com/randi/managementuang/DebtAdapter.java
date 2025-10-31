package com.randi.managementuang;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class DebtAdapter extends RecyclerView.Adapter<DebtAdapter.DebtViewHolder> {

    private List<Debt> debtList;
    private OnDebtPayListener listener;
    private Context context;

    // Interface callback untuk tombol lunasi
    public interface OnDebtPayListener {
        void onPayDebt(String debtId, double amount);
    }

    public DebtAdapter(Context context, List<Debt> debtList, OnDebtPayListener listener) {
        this.context = context;
        this.debtList = debtList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public DebtViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context)
                .inflate(R.layout.item_debt, parent, false);
        return new DebtViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull DebtViewHolder holder, int position) {
        Debt debt = debtList.get(position);
        holder.tvDebtName.setText(debt.getName());
        holder.tvDebtAmount.setText("Rp " + debt.getAmount());

        holder.btnPayDebt.setOnClickListener(v -> {
            if (listener != null) {
                listener.onPayDebt(debt.getId(), debt.getAmount());
            }
        });
    }

    @Override
    public int getItemCount() {
        return debtList.size();
    }

    public static class DebtViewHolder extends RecyclerView.ViewHolder {
        TextView tvDebtName, tvDebtAmount;
        Button btnPayDebt;

        public DebtViewHolder(@NonNull View itemView) {
            super(itemView);
            tvDebtName = itemView.findViewById(R.id.tvDebtName);
            tvDebtAmount = itemView.findViewById(R.id.tvDebtAmount);
            btnPayDebt = itemView.findViewById(R.id.btnPayDebt);
        }
    }
}
