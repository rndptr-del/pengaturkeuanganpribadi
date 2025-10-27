package com.randi.managementuang;

import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.*;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class DetailTransaksiHarianActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private TransactionAdapter adapter;
    private List<Transaction> transaksiList = new ArrayList<>();
    private String tanggal;
    private TextView tvTanggalDipilih, tvTotalPengeluaran;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail_transaksi_harian);

        recyclerView = findViewById(R.id.recyclerViewDetail);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        tvTanggalDipilih = findViewById(R.id.tvTanggalDipilih);
        tvTotalPengeluaran = findViewById(R.id.tvTotalPengeluaran);

        adapter = new TransactionAdapter(transaksiList, this::deleteTransaction); // ✅ listener diterapkan
        recyclerView.setAdapter(adapter);

        tanggal = getIntent().getStringExtra("tanggal");
        tvTanggalDipilih.setText(tanggal);

        loadTransaksiHarian();
    }

    private void loadTransaksiHarian() {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) {
            Toast.makeText(this, "User belum login", Toast.LENGTH_SHORT).show();
            return;
        }

        String uid = user.getUid();
        DatabaseReference ref = FirebaseDatabase.getInstance()
                .getReference("users")
                .child(uid)
                .child("transactions");

        ref.orderByChild("tanggalString").equalTo(tanggal)
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        transaksiList.clear();
                        double total = 0;

                        for (DataSnapshot snap : snapshot.getChildren()) {
                            Transaction t = snap.getValue(Transaction.class);
                            if (t != null) {
                                t.setId(snap.getKey()); // Penting agar bisa dihapus
                                transaksiList.add(t);
                                if ("Pengeluaran".equalsIgnoreCase(t.getType())) {
                                    total += t.getAmount();
                                }
                            }
                        }

                        NumberFormat formatRupiah = NumberFormat.getCurrencyInstance(new Locale("in", "ID"));
                        tvTotalPengeluaran.setText("Total Pengeluaran: " + formatRupiah.format(total));
                        adapter.notifyDataSetChanged();
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        Toast.makeText(DetailTransaksiHarianActivity.this, "Gagal memuat data", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    // ✅ Fungsi hapus transaksi
    private void deleteTransaction(String transactionId) {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) {
            Toast.makeText(this, "User belum login", Toast.LENGTH_SHORT).show();
            return;
        }

        String uid = user.getUid();
        DatabaseReference dbRef = FirebaseDatabase.getInstance()
                .getReference("users")
                .child(uid)
                .child("transactions")
                .child(transactionId);

        dbRef.removeValue()
                .addOnSuccessListener(unused -> {
                    Toast.makeText(this, "Transaksi berhasil dihapus", Toast.LENGTH_SHORT).show();
                    loadTransaksiHarian(); // refresh ulang
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Gagal menghapus transaksi", Toast.LENGTH_SHORT).show();
                });
    }
}
