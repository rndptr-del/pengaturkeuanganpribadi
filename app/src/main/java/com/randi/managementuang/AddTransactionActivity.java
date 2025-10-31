package com.randi.managementuang;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.*;
import com.randi.managementuang.models.Category;

import java.text.SimpleDateFormat;
import java.util.*;

public class AddTransactionActivity extends AppCompatActivity {

    EditText edtTitle, edtAmount, edtDate, edtTime;
    RadioGroup radioGroupType;
    Button btnSaveTransaction, btnAddCategory;
    DatabaseReference database, categoryRef;
    FirebaseUser currentUser;
    Spinner spinnerKategori;

    Calendar calendar;
    SimpleDateFormat dateFormat, timeFormat;

    List<String> categoryList = new ArrayList<>();
    ArrayAdapter<String> categoryAdapter;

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
        btnAddCategory = findViewById(R.id.btnAddCategory);

        currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser == null) {
            Toast.makeText(this, "User belum login", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        String uid = currentUser.getUid();
        database = FirebaseDatabase.getInstance().getReference("users").child(uid).child("transactions");
        categoryRef = FirebaseDatabase.getInstance().getReference("users").child(uid).child("categories");

        // Setup calendar & formatter
        calendar = Calendar.getInstance();
        dateFormat = new SimpleDateFormat("dd-MM-yyyy", Locale.getDefault());
        timeFormat = new SimpleDateFormat("HH:mm", Locale.getDefault());

        // Set default tanggal & jam
        edtDate.setText(dateFormat.format(calendar.getTime()));
        edtTime.setText(timeFormat.format(calendar.getTime()));

        // Setup spinner kategori
        categoryAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, categoryList);
        categoryAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerKategori.setAdapter(categoryAdapter);

        loadCategoriesFromFirebase();

        // DatePicker
        edtDate.setOnClickListener(v -> {
            new DatePickerDialog(this, (view, year, month, dayOfMonth) -> {
                calendar.set(Calendar.YEAR, year);
                calendar.set(Calendar.MONTH, month);
                calendar.set(Calendar.DAY_OF_MONTH, dayOfMonth);
                edtDate.setText(dateFormat.format(calendar.getTime()));
            }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH)).show();
        });

        // TimePicker
        edtTime.setOnClickListener(v -> {
            int hour = calendar.get(Calendar.HOUR_OF_DAY);
            int minute = calendar.get(Calendar.MINUTE);

            new TimePickerDialog(this, (view, selectedHour, selectedMinute) -> {
                calendar.set(Calendar.HOUR_OF_DAY, selectedHour);
                calendar.set(Calendar.MINUTE, selectedMinute);
                edtTime.setText(String.format(Locale.getDefault(), "%02d:%02d", selectedHour, selectedMinute));
            }, hour, minute, true).show();
        });

        // Tombol tambah kategori
        btnAddCategory.setOnClickListener(v -> showAddCategoryDialog());

        // Tombol simpan transaksi
        btnSaveTransaction.setOnClickListener(view -> saveTransaction());
    }

    private void loadCategoriesFromFirebase() {
        categoryRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                categoryList.clear();
                for (DataSnapshot data : snapshot.getChildren()) {
                    Category category = data.getValue(Category.class);
                    if (category != null && category.getName() != null) {
                        categoryList.add(category.getName());
                    }
                }
                categoryAdapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(DatabaseError error) {
                Toast.makeText(AddTransactionActivity.this, "Gagal memuat kategori", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showAddCategoryDialog() {
        EditText input = new EditText(this);
        input.setHint("Nama Kategori");

        new android.app.AlertDialog.Builder(this)
                .setTitle("Tambah Kategori")
                .setView(input)
                .setPositiveButton("Simpan", (dialog, which) -> {
                    String categoryName = input.getText().toString().trim();
                    if (!categoryName.isEmpty()) {
                        String id = categoryRef.push().getKey();
                        Category category = new Category(id, categoryName);
                        categoryRef.child(id).setValue(category)
                                .addOnSuccessListener(unused -> Toast.makeText(this, "Kategori ditambahkan", Toast.LENGTH_SHORT).show())
                                .addOnFailureListener(e -> Toast.makeText(this, "Gagal menambahkan kategori", Toast.LENGTH_SHORT).show());
                    } else {
                        Toast.makeText(this, "Nama kategori tidak boleh kosong", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Batal", null)
                .show();
    }

    private void saveTransaction() {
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
                .addOnFailureListener(e -> Toast.makeText(this, "Gagal menyimpan transaksi", Toast.LENGTH_SHORT).show());
    }
}
