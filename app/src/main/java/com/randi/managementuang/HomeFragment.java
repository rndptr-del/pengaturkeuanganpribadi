package com.randi.managementuang;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.data.PieEntry;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieData;
import android.graphics.Color;
import androidx.core.content.ContextCompat;



import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.*;

import java.text.SimpleDateFormat;
import java.util.*;

public class HomeFragment extends Fragment {

    private PieChart pieChart;
    private DatabaseReference database;
    private Button btnAddTransaction;
    private TextView tvTotalIncome, tvTotalExpense, tvTotalBalance, tvDailyExpense;
    private FirebaseUser currentUser;
    private List<Transaction> transactionList;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_home, container, false);

        // Inisialisasi view
        pieChart = view.findViewById(R.id.pieChart);
        tvTotalIncome = view.findViewById(R.id.tvTotalIncome);
        tvTotalExpense = view.findViewById(R.id.tvTotalExpense);
        tvTotalBalance = view.findViewById(R.id.tvTotalBalance);
        tvDailyExpense = view.findViewById(R.id.tvDailyExpense);
        btnAddTransaction = view.findViewById(R.id.btnAddTransaction);

        transactionList = new ArrayList<>();

        currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser == null) {
            Toast.makeText(getContext(), "User belum login", Toast.LENGTH_SHORT).show();
            return view;
        }

        String uid = currentUser.getUid();
        database = FirebaseDatabase.getInstance().getReference("users").child(uid).child("transactions");

        fetchTransactions();

        btnAddTransaction.setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), AddTransactionActivity.class);
            startActivity(intent);
        });

        return view;
    }

    private void fetchTransactions() {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) {
            Toast.makeText(getContext(), "User belum login", Toast.LENGTH_SHORT).show();
            return;
        }

        String uid = user.getUid();
        database = FirebaseDatabase.getInstance().getReference("users").child(uid).child("transactions");

        database.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                transactionList.clear();
                double income = 0, monthlyExpense = 0, todayExpense = 0;

                SimpleDateFormat dateFormat = new SimpleDateFormat("dd MMM yyyy", Locale.getDefault());
                SimpleDateFormat monthFormat = new SimpleDateFormat("MM-yyyy", Locale.getDefault());
                String todayDate = dateFormat.format(new Date());
                String currentMonth = monthFormat.format(new Date());

                Map<String, Double> pengeluaranPerTanggal = new HashMap<>();

                for (DataSnapshot data : snapshot.getChildren()) {
                    Transaction transaction = data.getValue(Transaction.class);
                    if (transaction != null) {
                        transaction.setId(data.getKey());
                        transactionList.add(transaction);

                        String transactionDate = dateFormat.format(new Date(transaction.getTimestamp()));
                        String transactionMonth = monthFormat.format(new Date(transaction.getTimestamp()));

                        if ("Pemasukan".equalsIgnoreCase(transaction.getType())) {
                            income += transaction.getAmount();
                        } else if ("Pengeluaran".equalsIgnoreCase(transaction.getType())) {
                            if (transactionMonth.equals(currentMonth)) {
                                monthlyExpense += transaction.getAmount();
                            }
                            if (transactionDate.equals(todayDate)) {
                                todayExpense += transaction.getAmount();
                            }

                            // Simpan pengeluaran per tanggal
                            double current = pengeluaranPerTanggal.containsKey(transactionDate) ? pengeluaranPerTanggal.get(transactionDate) : 0.0;
                            pengeluaranPerTanggal.put(transactionDate, current + transaction.getAmount());
                        }
                    }
                }

                double balance = income - monthlyExpense;

                tvTotalIncome.setText("Rp " + income);
                tvTotalExpense.setText("Rp " + monthlyExpense);
                tvTotalBalance.setText("Rp " + balance);
                tvDailyExpense.setText("Rp " + todayExpense);

                // Simpan pengeluaran harian berdasarkan tanggal transaksi (bukan hari ini)
                DatabaseReference dailyExpenseRef = FirebaseDatabase.getInstance()
                        .getReference("users").child(uid).child("dailyExpenses");

                for (Map.Entry<String, Double> entry : pengeluaranPerTanggal.entrySet()) {
                    dailyExpenseRef.child(entry.getKey()).child("total").setValue(entry.getValue());
                }

                showTransactionPieChart(transactionList); // atau showTransactionChart() kalau kamu pakai grafik batang
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(getContext(), "Gagal mengambil data!", Toast.LENGTH_SHORT).show();
            }
        });
    }


    private void showTransactionPieChart(List<Transaction> transactions) {
        if (pieChart == null || getContext() == null) return;

        Map<String, Double> typeTotals = new HashMap<>();
        typeTotals.put("Pemasukan", 0.0);
        typeTotals.put("Pengeluaran", 0.0);

        for (Transaction t : transactions) {
            if (t == null || t.getType() == null) continue;

            double current = typeTotals.containsKey(t.getType()) ? typeTotals.get(t.getType()) : 0.0;
            typeTotals.put(t.getType(), current + t.getAmount());
        }

        List<PieEntry> entries = new ArrayList<>();
        for (Map.Entry<String, Double> entry : typeTotals.entrySet()) {
            if (entry.getValue() > 0) {
                entries.add(new PieEntry(entry.getValue().floatValue(), entry.getKey()));
            }
        }

        PieDataSet dataSet = new PieDataSet(entries, "Tipe Transaksi");
        dataSet.setColors(
                ContextCompat.getColor(requireContext(), R.color.green_500),   // pemasukan
                ContextCompat.getColor(requireContext(), R.color.red_500)     // pengeluaran
        );
        dataSet.setValueTextSize(12f);
        dataSet.setValueTextColor(Color.BLACK);

        PieData pieData = new PieData(dataSet);
        pieChart.setData(pieData);
        pieChart.setUsePercentValues(true);
        pieChart.setDrawHoleEnabled(true);
        pieChart.setHoleRadius(40f);
        pieChart.setTransparentCircleRadius(45f);
        pieChart.setCenterText("Ringkasan");
        pieChart.setCenterTextSize(14f);
        pieChart.getDescription().setEnabled(false);
        pieChart.getLegend().setEnabled(true);
        pieChart.animateY(1000);
        pieChart.invalidate();
    }

}

