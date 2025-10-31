package com.randi.managementuang.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.randi.managementuang.R;
import com.randi.managementuang.Transaction;
import java.util.*;

public class CategoryReportAdapter extends RecyclerView.Adapter<CategoryReportAdapter.ViewHolder> {

    private Map<String, List<Transaction>> categoryDetails;
    private List<String> categoryNames;
    private Set<String> expandedCategories = new HashSet<>();

    public CategoryReportAdapter(Map<String, List<Transaction>> categoryDetails) {
        this.categoryDetails = categoryDetails;
        this.categoryNames = new ArrayList<>(categoryDetails.keySet());
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_category_report, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        String category = categoryNames.get(position);
        List<Transaction> transactions = categoryDetails.get(category);

        double total = 0;
        for (Transaction t : transactions) total += t.getAmount();

        holder.tvCategory.setText(category);
        holder.tvAmount.setText("Rp " + total);

        boolean isExpanded = expandedCategories.contains(category);
        holder.detailLayout.setVisibility(isExpanded ? View.VISIBLE : View.GONE);

        // Bersihkan detail sebelum diisi ulang
        holder.detailLayout.removeAllViews();

        // Tambahkan semua transaksi per kategori
        for (Transaction t : transactions) {
            TextView tv = new TextView(holder.itemView.getContext());
            tv.setText("- " + t.getTitle() + " : Rp " + t.getAmount());
            tv.setTextSize(14f);
            tv.setPadding(32, 4, 0, 4);
            holder.detailLayout.addView(tv);
        }

        // Klik kategori → expand/collapse
        holder.itemView.setOnClickListener(v -> {
            if (isExpanded) expandedCategories.remove(category);
            else expandedCategories.add(category);
            notifyItemChanged(position);
        });
    }

    @Override
    public int getItemCount() {
        return categoryNames.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvCategory, tvAmount;
        LinearLayout detailLayout;
        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvCategory = itemView.findViewById(R.id.tvCategoryName);
            tvAmount = itemView.findViewById(R.id.tvCategoryAmount);
            detailLayout = itemView.findViewById(R.id.detailLayout);
        }
    }
}
