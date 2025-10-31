package com.randi.managementuang;

import android.app.Dialog;
import android.content.Context;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class AddDebtDialog extends Dialog {

    public AddDebtDialog(Context context, String uid, Runnable onDebtAdded) {
        super(context);
        setContentView(R.layout.dialog_add_debt);
        setCancelable(true);

        EditText etDebtName = findViewById(R.id.etDebtName);
        EditText etDebtAmount = findViewById(R.id.etDebtAmount);
        Button btnAddDebt = findViewById(R.id.btnAddDebt);

        btnAddDebt.setOnClickListener(v -> {
            String name = etDebtName.getText().toString().trim();
            String amountStr = etDebtAmount.getText().toString().trim();

            if (name.isEmpty() || amountStr.isEmpty()) {
                Toast.makeText(context, "Isi semua field!", Toast.LENGTH_SHORT).show();
                return;
            }

            double amount;
            try {
                amount = Double.parseDouble(amountStr);
            } catch (NumberFormatException e) {
                Toast.makeText(context, "Jumlah hutang tidak valid!", Toast.LENGTH_SHORT).show();
                return;
            }

            DatabaseReference debtRef = FirebaseDatabase.getInstance()
                    .getReference("users")
                    .child(uid)
                    .child("debts");

            String id = debtRef.push().getKey();
            long timestamp = System.currentTimeMillis();
            Debt debt = new Debt(id, uid, name, amount, timestamp);
            debtRef.child(id).setValue(debt)
                    .addOnSuccessListener(aVoid -> {
                        Toast.makeText(context, "Hutang berhasil ditambahkan!", Toast.LENGTH_SHORT).show();
                        onDebtAdded.run();
                        dismiss();
                    })
                    .addOnFailureListener(e -> Toast.makeText(context, "Gagal menambahkan hutang", Toast.LENGTH_SHORT).show());
        });
    }
}
