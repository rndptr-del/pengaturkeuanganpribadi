package com.randi.managementuang;

import android.os.Bundle;
import android.widget.Toast;
import android.content.Intent;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.auth.FirebaseAuth;



public class MainActivity extends AppCompatActivity {

    private BottomNavigationView bottomNavigationView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        bottomNavigationView = findViewById(R.id.bottom_navigation);

        // Tampilkan fragment Home pertama kali
        loadFragment(new HomeFragment());

        // Listener navigasi bawah
        bottomNavigationView.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            Fragment selectedFragment = null;

            if (id == R.id.nav_home) {
                selectedFragment = new HomeFragment();
            } else if (id == R.id.nav_history) {
                selectedFragment = new HistoryFragment();
            } else if (id == R.id.nav_profile) {
                Toast.makeText(this, "Fitur Profil belum tersedia", Toast.LENGTH_SHORT).show();
            }
            else if (id == R.id.nav_debt) {
                selectedFragment = new DebtFragment();
            }
            else if (id == R.id.nav_logout) {
                FirebaseAuth.getInstance().signOut(); // Proses logout Firebase
                Intent intent = new Intent(MainActivity.this, LoginActivity.class); // Kembali ke login
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK); // Hapus history
                startActivity(intent);
                finish(); // Tutup activity utama
                return true;
            }


            if (selectedFragment != null) {
                loadFragment(selectedFragment);
                return true;
            } else {
                return false;
            }
        });
    }

    private void loadFragment(Fragment fragment) {
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragment_container, fragment)
                .commit();
    }
}
