package com.randi.managementuang;

import android.os.Bundle;
import android.text.TextUtils;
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

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class DebtFragment extends Fragment {

    private EditText etTitle, etAmount;
    private Button btnAdd;
    private RecyclerView rvDebts;
    private DatabaseReference dbRef;
    private List<Debt> debtList;
    private DebtAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_debt, container, false);

        etTitle = view.findViewById(R.id.etDebtTitle);
        etAmount = view.findViewById(R.id.etDebtAmount);
        btnAdd = view.findViewById(R.id.btnAddDebt);
        rvDebts = view.findViewById(R.id.rvDebts);
        rvDebts.setLayoutManager(new LinearLayoutManager(getContext()));

        debtList = new ArrayList<>();
        adapter = new DebtAdapter(debtList);
        rvDebts.setAdapter(adapter);

        dbRef = FirebaseDatabase.getInstance().getReference("debts");

        btnAdd.setOnClickListener(v -> addDebt());

        loadDebts();

        return view;
    }

    private void addDebt() {
        String title = etTitle.getText().toString();
        String amtStr = etAmount.getText().toString();

        if (TextUtils.isEmpty(title) || TextUtils.isEmpty(amtStr)) {
            Toast.makeText(getContext(), "Isi semua field!", Toast.LENGTH_SHORT).show();
            return;
        }

        int amount = Integer.parseInt(amtStr);
        String id = dbRef.push().getKey();

        Debt debt = new Debt(id, title, amount, System.currentTimeMillis(), false);
        dbRef.child(id).setValue(debt);

        etTitle.setText("");
        etAmount.setText("");
    }

    private void loadDebts() {
        dbRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                debtList.clear();
                for (DataSnapshot data : snapshot.getChildren()) {
                    Debt debt = data.getValue(Debt.class);
                    if (debt != null) {
                        debtList.add(debt);
                    }
                }
                adapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(getContext(), "Gagal memuat data", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
