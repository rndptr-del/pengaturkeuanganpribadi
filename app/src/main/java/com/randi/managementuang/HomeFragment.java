package com.randi.managementuang;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.appcompat.app.AlertDialog;
import androidx.core.content.ContextCompat;

import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.data.PieEntry;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieData;
import android.graphics.Color;

import com.randi.managementuang.models.Category;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.*;

import java.text.SimpleDateFormat;
import java.util.*;

public class HomeFragment extends Fragment {

    private PieChart pieChart;
    private DatabaseReference database;
    private Button btnAddTransaction, btnResetMonth, btnViewReport;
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
        btnResetMonth = view.findViewById(R.id.btnResetMonth);
        Button btnAddCategory = view.findViewById(R.id.btnAddCategory);
        btnViewReport = view.findViewById(R.id.btnViewReport); // Tombol lihat laporan baru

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

        btnAddCategory.setOnClickListener(v -> showAddCategoryDialog());

        btnResetMonth.setOnClickListener(v -> {
            new AlertDialog.Builder(getContext())
                    .setTitle("Reset Bulanan")
                    .setMessage("Apakah kamu yakin ingin reset bulan ini? Semua transaksi akan tersimpan ke arsip dan halaman akan kosong untuk bulan baru.")
                    .setPositiveButton("Ya", (dialogInterface, i) -> resetMonth())
                    .setNegativeButton("Batal", null)
                    .show();
        });

        // 🔹 Tombol Lihat Laporan
        btnViewReport.setOnClickListener(v -> {
            getParentFragmentManager()
                    .beginTransaction()
                    .replace(R.id.fragment_container, new MonthlyReportFragment())
                    .addToBackStack(null)
                    .commit();
        });

        return view;
    }

    // ======= fetchTransactions, showTransactionPieChart, showAddCategoryDialog, addCategoryToFirebase, resetMonth =======
    // Tetap sama seperti kode sebelumnya, tidak ada perubahan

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
                            if (transactionMonth.equals(currentMonth)) monthlyExpense += transaction.getAmount();
                            if (transactionDate.equals(todayDate)) todayExpense += transaction.getAmount();

                            double current = pengeluaranPerTanggal.getOrDefault(transactionDate, 0.0);
                            pengeluaranPerTanggal.put(transactionDate, current + transaction.getAmount());
                        }
                    }
                }

                double balance = income - monthlyExpense;

                tvTotalIncome.setText("Rp " + income);
                tvTotalExpense.setText("Rp " + monthlyExpense);
                tvTotalBalance.setText("Rp " + balance);
                tvDailyExpense.setText("Rp " + todayExpense);

                DatabaseReference dailyExpenseRef = FirebaseDatabase.getInstance()
                        .getReference("users").child(uid).child("dailyExpenses");

                for (Map.Entry<String, Double> entry : pengeluaranPerTanggal.entrySet()) {
                    dailyExpenseRef.child(entry.getKey()).child("total").setValue(entry.getValue());
                }

                showTransactionPieChart(transactionList);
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
            double current = typeTotals.getOrDefault(t.getType(), 0.0);
            typeTotals.put(t.getType(), current + t.getAmount());
        }

        List<PieEntry> entries = new ArrayList<>();
        for (Map.Entry<String, Double> entry : typeTotals.entrySet()) {
            if (entry.getValue() > 0) entries.add(new PieEntry(entry.getValue().floatValue(), entry.getKey()));
        }

        PieDataSet dataSet = new PieDataSet(entries, "Tipe Transaksi");
        dataSet.setColors(
                ContextCompat.getColor(requireContext(), R.color.green_500),
                ContextCompat.getColor(requireContext(), R.color.red_500)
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

    private void showAddCategoryDialog() {
        final EditText etCategoryName = new EditText(getContext());
        etCategoryName.setHint("Nama Kategori");
        etCategoryName.setPadding(16,16,16,16);

        AlertDialog dialog = new AlertDialog.Builder(getContext())
                .setTitle("Tambah Kategori")
                .setView(etCategoryName)
                .setPositiveButton("Tambah", (dialogInterface, i) -> {
                    String name = etCategoryName.getText().toString().trim();
                    if (!name.isEmpty()) addCategoryToFirebase(name);
                    else Toast.makeText(getContext(), "Nama kategori tidak boleh kosong", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Batal", null)
                .create();
        dialog.show();
    }

    private void addCategoryToFirebase(String name) {
        DatabaseReference dbRef = FirebaseDatabase.getInstance().getReference("categories");
        String id = dbRef.push().getKey();
        Category category = new Category(id, name);
        dbRef.child(id).setValue(category)
                .addOnSuccessListener(aVoid -> Toast.makeText(getContext(), "Kategori berhasil ditambahkan", Toast.LENGTH_SHORT).show())
                .addOnFailureListener(e -> Toast.makeText(getContext(), "Gagal menambahkan kategori", Toast.LENGTH_SHORT).show());
    }

    private void resetMonth() {
        if (currentUser == null) return;

        String uid = currentUser.getUid();
        DatabaseReference transactionRef = FirebaseDatabase.getInstance()
                .getReference("users").child(uid).child("transactions");
        DatabaseReference archiveRef = FirebaseDatabase.getInstance()
                .getReference("archivedTransactions").child(uid);
        DatabaseReference summaryRef = FirebaseDatabase.getInstance()
                .getReference("monthlySummary").child(uid);

        transactionRef.get().addOnSuccessListener(snapshot -> {
            if (!snapshot.exists()) {
                Toast.makeText(getContext(), "Tidak ada transaksi untuk di-reset.", Toast.LENGTH_SHORT).show();
                return;
            }

            String monthYear = new SimpleDateFormat("MM-yyyy", Locale.getDefault())
                    .format(new Date());

            double totalIncome = 0;
            double totalExpense = 0;

            for (DataSnapshot data : snapshot.getChildren()) {
                Transaction t = data.getValue(Transaction.class);
                if (t == null) continue;

                if ("Pemasukan".equalsIgnoreCase(t.getType())) totalIncome += t.getAmount();
                else if ("Pengeluaran".equalsIgnoreCase(t.getType())) totalExpense += t.getAmount();

                archiveRef.child(monthYear).child(data.getKey()).setValue(t);
            }

            Map<String, Object> summary = new HashMap<>();
            summary.put("income", totalIncome);
            summary.put("expense", totalExpense);
            summary.put("balance", totalIncome - totalExpense);

            summaryRef.child(monthYear).setValue(summary);

            transactionRef.removeValue().addOnSuccessListener(aVoid -> {
                tvTotalIncome.setText("Rp 0");
                tvTotalExpense.setText("Rp 0");
                tvTotalBalance.setText("Rp 0");
                tvDailyExpense.setText("Rp 0");
                pieChart.clear();

                Toast.makeText(getContext(), "Reset bulan selesai! Mulai transaksi baru.", Toast.LENGTH_SHORT).show();
            });
        });
    }
}
