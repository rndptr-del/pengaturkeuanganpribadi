package com.randi.managementuang;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.*;

import java.util.ArrayList;
import java.util.List;

public class HistoryFragment extends Fragment {

    private RecyclerView historyRecyclerView;
    private DailyExpenseAdapter adapter;
    private List<DailyExpense> expenseList;
    private ImageButton btnFilterBulan;
    private String bulanDipilih = "Semua";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_history, container, false);

        historyRecyclerView = view.findViewById(R.id.historyRecyclerView);
        historyRecyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        btnFilterBulan = view.findViewById(R.id.btnFilterBulan);

        expenseList = new ArrayList<>();
        adapter = new DailyExpenseAdapter(expenseList);
        historyRecyclerView.setAdapter(adapter);

        btnFilterBulan.setOnClickListener(v -> showFilterDialog());

        // Load awal dengan filter default
        loadDailyExpenses(bulanDipilih);

        return view;
    }

    private void showFilterDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        builder.setTitle("Pilih Bulan");

        String[] bulanArray = getResources().getStringArray(R.array.bulan_array);
        builder.setItems(bulanArray, (dialog, which) -> {
            bulanDipilih = bulanArray[which];
            loadDailyExpenses(bulanDipilih);
        });

        builder.show();
    }

    private void loadDailyExpenses(String filterBulan) {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) {
            Toast.makeText(getContext(), "User belum login", Toast.LENGTH_SHORT).show();
            return;
        }
        String uid = user.getUid();
        DatabaseReference ref = FirebaseDatabase.getInstance().getReference("users").child(uid).child("dailyExpenses");


        ref.orderByKey().addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                expenseList.clear();
                for (DataSnapshot data : snapshot.getChildren()) {
                    String tanggalKey = data.getKey(); // contoh: 21 Jun 2025
                    double total = 0;

                    if (data.child("total").getValue() != null) {
                        total = data.child("total").getValue(Double.class);
                    }

                    // Ambil "Jun 2025"
                    String[] parts = tanggalKey.split(" ");
                    if (parts.length < 3) continue;
                    String bulanTahun = parts[1] + " " + parts[2];

                    if (filterBulan.equals("Semua") || bulanTahun.equals(filterBulan)) {
                        expenseList.add(new DailyExpense(tanggalKey, total));
                    }
                }

                adapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(getContext(), "Gagal memuat riwayat!", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
