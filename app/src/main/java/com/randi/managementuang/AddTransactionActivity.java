package com.randi.managementuang;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.*;

import java.text.SimpleDateFormat;
import java.util.*;

public class AddTransactionActivity extends AppCompatActivity {

    EditText edtTitle, edtAmount, edtDate, edtTime;
    RadioGroup radioGroupType;
    Button btnSaveTransaction;
    DatabaseReference database;
    FirebaseUser currentUser;
    Spinner spinnerKategori;

    Calendar calendar;
    SimpleDateFormat dateFormat, timeFormat;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_transaction);

        edtTitle = findViewById(R.id.edtTitle);
        edtAmount = findViewById(R.id.edtAmount);
        edtDate = findViewById(R.id.edtDate);
        edtTime = findViewById(R.id.edtTime);
        radioGroupType = findViewById(R.id.radioGroupType);
        btnSaveTransaction = findViewById(R.id.btnSaveTransaction);
        spinnerKategori = findViewById(R.id.spinnerKategori);

        currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser == null) {
            Toast.makeText(this, "User belum login", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        String uid = currentUser.getUid();
        database = FirebaseDatabase.getInstance().getReference("users").child(uid).child("transactions");

        // Setup calendar & formatter
        calendar = Calendar.getInstance();
        dateFormat = new SimpleDateFormat("dd-MM-yyyy", Locale.getDefault());
        timeFormat = new SimpleDateFormat("HH:mm", Locale.getDefault());

        // Set default tanggal & jam
        edtDate.setText(dateFormat.format(calendar.getTime()));
        edtTime.setText(timeFormat.format(calendar.getTime()));

        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                this,
                R.array.kategori_array,
                android.R.layout.simple_spinner_item
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerKategori.setAdapter(adapter);

        // Tampilkan DatePickerDialog saat klik tanggal
        edtDate.setOnClickListener(v -> {
            new DatePickerDialog(this, (view, year, month, dayOfMonth) -> {
                calendar.set(Calendar.YEAR, year);
                calendar.set(Calendar.MONTH, month);
                calendar.set(Calendar.DAY_OF_MONTH, dayOfMonth);
                edtDate.setText(dateFormat.format(calendar.getTime()));
            }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH)).show();
        });

        // Tampilkan TimePickerDialog saat klik waktu
        edtTime.setOnClickListener(v -> {
            int hour = calendar.get(Calendar.HOUR_OF_DAY);
            int minute = calendar.get(Calendar.MINUTE);

            new TimePickerDialog(this, (view, selectedHour, selectedMinute) -> {
                calendar.set(Calendar.HOUR_OF_DAY, selectedHour);
                calendar.set(Calendar.MINUTE, selectedMinute);
                edtTime.setText(String.format(Locale.getDefault(), "%02d:%02d", selectedHour, selectedMinute));
            }, hour, minute, true).show();
        });

        btnSaveTransaction.setOnClickListener(view -> {
            String title = edtTitle.getText().toString().trim();
            String amountText = edtAmount.getText().toString().trim();
            int selectedTypeId = radioGroupType.getCheckedRadioButtonId();

            if (title.isEmpty()) {
                edtTitle.setError("Judul tidak boleh kosong");
                return;
            }

            if (title.length() > 30) {
                edtTitle.setError("Judul maksimal 30 karakter");
                return;
            }

            if (amountText.isEmpty()) {
                edtAmount.setError("Jumlah tidak boleh kosong");
                return;
            }

            if (selectedTypeId == -1) {
                Toast.makeText(this, "Pilih tipe transaksi", Toast.LENGTH_SHORT).show();
                return;
            }

            if (spinnerKategori.getSelectedItem() == null) {
                Toast.makeText(this, "Pilih kategori", Toast.LENGTH_SHORT).show();
                return;
            }


            double amount;
            try {
                amount = Double.parseDouble(amountText);
            } catch (NumberFormatException e) {
                Toast.makeText(this, "Jumlah tidak valid!", Toast.LENGTH_SHORT).show();
                return;
            }

            RadioButton selectedType = findViewById(selectedTypeId);
            String type = selectedType.getText().toString();
            String kategori = spinnerKategori.getSelectedItem().toString();

            long timestamp = calendar.getTimeInMillis();
            String id = database.push().getKey();

            Transaction transaction = new Transaction(id, title, amount, type, timestamp, kategori);

            // Tambahkan tanggal string
            SimpleDateFormat formatTanggal = new SimpleDateFormat("dd MMM yyyy", Locale.getDefault());
            transaction.setTanggalString(formatTanggal.format(new Date(timestamp)));

            database.child(id).setValue(transaction)
                    .addOnSuccessListener(unused -> {
                        Toast.makeText(this, "Transaksi disimpan", Toast.LENGTH_SHORT).show();
                        finish();
                    })
                    .addOnFailureListener(e -> {
                        Toast.makeText(this, "Gagal menyimpan transaksi", Toast.LENGTH_SHORT).show();
                    });
        });

    }
}
