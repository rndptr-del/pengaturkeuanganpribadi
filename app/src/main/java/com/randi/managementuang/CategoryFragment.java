package com.randi.managementuang;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.database.*;
import com.randi.managementuang.adapter.CategoryAdapter;
import com.randi.managementuang.models.Category;

import java.util.ArrayList;

public class CategoryFragment extends Fragment {

    private RecyclerView rvCategories;
    private Button btnAddCategory;
    private ArrayList<Category> categoryList;
    private CategoryAdapter adapter;
    private DatabaseReference dbRef;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_category, container, false);

        rvCategories = view.findViewById(R.id.rvCategories);
        btnAddCategory = view.findViewById(R.id.btnAddCategory);

        dbRef = FirebaseDatabase.getInstance().getReference("categories");
        categoryList = new ArrayList<>();
        adapter = new CategoryAdapter(getContext(), categoryList, dbRef);

        rvCategories.setLayoutManager(new LinearLayoutManager(getContext()));
        rvCategories.setAdapter(adapter);

        loadCategories();

        btnAddCategory.setOnClickListener(v -> showAddCategoryDialog());

        return view;
    }

    private void loadCategories() {
        dbRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                categoryList.clear();
                for (DataSnapshot data : snapshot.getChildren()) {
                    Category category = data.getValue(Category.class);
                    if (category != null) {
                        categoryList.add(category);
                    }
                }
                adapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(getContext(), "Gagal memuat kategori", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showAddCategoryDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        builder.setTitle("Tambah Kategori");

        View viewInflated = LayoutInflater.from(getContext()).inflate(R.layout.dialog_add_category, null, false);
        final EditText etCategoryName = viewInflated.findViewById(R.id.etNewCategoryName);

        builder.setView(viewInflated);

        builder.setPositiveButton("Tambah", (dialog, which) -> {
            String name = etCategoryName.getText().toString().trim();
            if (!name.isEmpty()) {
                String id = dbRef.push().getKey();
                Category category = new Category(id, name);
                dbRef.child(id).setValue(category);
                Toast.makeText(getContext(), "Kategori ditambahkan", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(getContext(), "Nama kategori tidak boleh kosong", Toast.LENGTH_SHORT).show();
            }
        });

        builder.setNegativeButton("Batal", (dialog, which) -> dialog.cancel());

        builder.show();
    }
}
