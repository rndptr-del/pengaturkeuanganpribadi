package com.randi.managementuang;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Spinner;
import android.widget.ArrayAdapter;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.*;
import com.randi.managementuang.adapter.CategoryReportAdapter;
import java.util.*;

public class MonthlyReportFragment extends Fragment {

    private Spinner spinnerMonth;
    private TextView tvTotalIncome, tvTotalExpense, tvBalance;
    private RecyclerView rvCategoryReport;
    private DatabaseReference dbRef;
    private FirebaseUser currentUser;

    private Map<String, List<Transaction>> categoryMap = new HashMap<>();
    private CategoryReportAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_monthly_report, container, false);

        spinnerMonth = view.findViewById(R.id.spinnerMonth);
        tvTotalIncome = view.findViewById(R.id.tvTotalIncome);
        tvTotalExpense = view.findViewById(R.id.tvTotalExpense);
        tvBalance = view.findViewById(R.id.tvBalance);
        rvCategoryReport = view.findViewById(R.id.rvCategoryReport);

        rvCategoryReport.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new CategoryReportAdapter(categoryMap);
        rvCategoryReport.setAdapter(adapter);

        currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser == null) return view;

        dbRef = FirebaseDatabase.getInstance()
                .getReference("monthlySummary")
                .child(currentUser.getUid());

        setupMonthSpinner();

        return view;
    }

    private void setupMonthSpinner() {
        dbRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                List<String> months = new ArrayList<>();
                for (DataSnapshot ds : snapshot.getChildren()) {
                    months.add(ds.getKey());
                }

                if (months.isEmpty()) {
                    Toast.makeText(getContext(), "Belum ada laporan bulanan", Toast.LENGTH_SHORT).show();
                    return;
                }

                ArrayAdapter<String> adapter = new ArrayAdapter<>(getContext(),
                        android.R.layout.simple_spinner_item, months);
                adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                spinnerMonth.setAdapter(adapter);

                // Load bulan pertama secara default
                loadReport(months.get(0));
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        });

        spinnerMonth.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(android.widget.AdapterView<?> parent, View view, int position, long id) {
                String month = parent.getItemAtPosition(position).toString();
                loadReport(month);
            }
            @Override
            public void onNothingSelected(android.widget.AdapterView<?> parent) {}
        });
    }

    private void loadReport(String monthKey) {
        dbRef.child(monthKey).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                Double income = snapshot.child("income").getValue(Double.class);
                Double expense = snapshot.child("expense").getValue(Double.class);
                if (income == null) income = 0.0;
                if (expense == null) expense = 0.0;

                tvTotalIncome.setText("Total Pemasukan: Rp " + income);
                tvTotalExpense.setText("Total Pengeluaran: Rp " + expense);
                tvBalance.setText("Saldo Akhir: Rp " + (income - expense));

                // Map untuk tampilan detail
                Map<String, List<Transaction>> categoryMap = new LinkedHashMap<>();

                // 🔹 Jika ada struktur baru (categoriesDetail)
                if (snapshot.hasChild("categoriesDetail")) {
                    for (DataSnapshot catSnap : snapshot.child("categoriesDetail").getChildren()) {
                        String category = catSnap.getKey();
                        List<Transaction> transactions = new ArrayList<>();
                        for (DataSnapshot tSnap : catSnap.getChildren()) {
                            Transaction t = tSnap.getValue(Transaction.class);
                            if (t != null) transactions.add(t);
                        }
                        categoryMap.put(category, transactions);
                    }
                }

                // 🔹 Jika cuma punya struktur lama (categories)
                else if (snapshot.hasChild("categories")) {
                    for (DataSnapshot cat : snapshot.child("categories").getChildren()) {
                        String category = cat.getKey();
                        Double total = cat.getValue(Double.class);

                        Transaction dummy = new Transaction();
                        dummy.setTitle("Total " + category);
                        dummy.setAmount(total != null ? total : 0.0);
                        dummy.setKategori(category);

                        categoryMap.put(category, Collections.singletonList(dummy));
                    }
                }

                // 🔹 Update adapter
                adapter = new CategoryReportAdapter(categoryMap);
                rvCategoryReport.setAdapter(adapter);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(getContext(), "Gagal memuat laporan", Toast.LENGTH_SHORT).show();
            }
        });
    }


}
