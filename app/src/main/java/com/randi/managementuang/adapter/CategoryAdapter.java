package com.randi.managementuang.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.randi.managementuang.R;
import com.randi.managementuang.models.Category;
import com.google.firebase.database.DatabaseReference;

import java.util.ArrayList;

public class CategoryAdapter extends RecyclerView.Adapter<CategoryAdapter.ViewHolder> {

    private Context context;
    private ArrayList<Category> categoryList;
    private DatabaseReference dbRef;

    public CategoryAdapter(Context context, ArrayList<Category> categoryList, DatabaseReference dbRef) {
        this.context = context;
        this.categoryList = categoryList;
        this.dbRef = dbRef;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_category, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Category category = categoryList.get(position);
        holder.tvName.setText(category.getName());

        holder.btnEdit.setOnClickListener(v -> {
            String newName = holder.etEditName.getText().toString().trim();
            if (!newName.isEmpty()) {
                dbRef.child(category.getId()).child("name").setValue(newName);
                Toast.makeText(context, "Kategori diubah", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(context, "Nama kategori tidak boleh kosong", Toast.LENGTH_SHORT).show();
            }
        });

        holder.btnDelete.setOnClickListener(v -> {
            dbRef.child(category.getId()).removeValue();
            Toast.makeText(context, "Kategori dihapus", Toast.LENGTH_SHORT).show();
        });
    }

    @Override
    public int getItemCount() {
        return categoryList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvName;
        EditText etEditName;
        ImageButton btnEdit, btnDelete;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvCategoryName);
            etEditName = itemView.findViewById(R.id.etEditCategory);
            btnEdit = itemView.findViewById(R.id.btnEditCategory);
            btnDelete = itemView.findViewById(R.id.btnDeleteCategory);
        }
    }
}
