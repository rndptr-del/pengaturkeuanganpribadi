package com.randi.managementuang;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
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

public class DebtFragment extends Fragment {

    private RecyclerView rvDebtList;
    private Button btnAddDebt;
    private DebtAdapter debtAdapter;
    private List<Debt> debtList;
    private FirebaseUser currentUser;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_debt, container, false);

        rvDebtList = view.findViewById(R.id.rvDebtList);
        btnAddDebt = view.findViewById(R.id.btnAddDebt);

        debtList = new ArrayList<>();

        // Adapter baru dengan interface callback
        debtAdapter = new DebtAdapter(getContext(), debtList, (debtId, amount) -> {
            payDebt(debtId, amount);
        });

        rvDebtList.setLayoutManager(new LinearLayoutManager(getContext()));
        rvDebtList.setAdapter(debtAdapter);

        currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser == null) {
            Toast.makeText(getContext(), "User belum login", Toast.LENGTH_SHORT).show();
            return view;
        }

        fetchDebts();

        btnAddDebt.setOnClickListener(v -> showAddDebtDialog());

        return view;
    }

    private void fetchDebts() {
        String uid = currentUser.getUid();
        DatabaseReference debtRef = FirebaseDatabase.getInstance()
                .getReference("users")
                .child(uid)
                .child("debts");

        debtRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                debtList.clear();
                for (DataSnapshot data : snapshot.getChildren()) {
                    Debt debt = data.getValue(Debt.class);
                    if (debt != null) {
                        debt.setId(data.getKey());
                        debt.setUid(uid);
                        debtList.add(debt);
                    }
                }
                debtAdapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(getContext(), "Gagal mengambil data hutang", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showAddDebtDialog() {
        AddDebtDialog dialog = new AddDebtDialog(getContext(), currentUser.getUid(), () -> {
            fetchDebts(); // Refresh list setelah menambahkan hutang
        });
        dialog.show();
    }

    // Fungsi untuk melunasi hutang
    private void payDebt(String debtId, double amount) {
        // Logika pelunasan hutang
        DatabaseReference debtRef = FirebaseDatabase.getInstance()
                .getReference("users")
                .child(currentUser.getUid())
                .child("debts")
                .child(debtId);

        debtRef.removeValue()
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(getContext(), "Hutang lunas: Rp " + amount, Toast.LENGTH_SHORT).show();
                    fetchDebts(); // refresh list
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(getContext(), "Gagal melunasi hutang", Toast.LENGTH_SHORT).show();
                });
    }
}
