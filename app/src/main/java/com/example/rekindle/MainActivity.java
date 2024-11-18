package com.example.rekindle;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.annotation.Nullable;
import android.view.MenuItem;
import android.view.View;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.example.rekindle.databinding.ActivityMainBinding;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {
    private ActivityMainBinding binding;
    private ArrayList<Patient> patientList;
    private PatientAdapter patientAdapter;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot()); // Set your main activity layout here

        // Initialize RecyclerView
        patientList = new ArrayList<>();
        patientAdapter = new PatientAdapter(patientList);
        binding.recyclerView.setLayoutManager(new LinearLayoutManager(this));
        binding.recyclerView.setAdapter(patientAdapter);

        // Set default fragment (e.g., UserFragment)
        loadFragment(new UserFragment());

        // Set up bottom navigation
        binding.bottomNavigationView.setOnItemSelectedListener(new BottomNavigationView.OnItemSelectedListener() {
            @Override
            public boolean onNavigationItemSelected(@NonNull MenuItem item) {
                Fragment selectedFragment = null;
                int itemId = item.getItemId();

                if (itemId == R.id.nav_user) {
                    selectedFragment = new UserFragment();
                    binding.fabAddPatient.setVisibility(View.GONE); // Hide FAB
                } else if (itemId == R.id.nav_switch) {
                    selectedFragment = new SwitchFragment();
                    binding.fabAddPatient.setVisibility(View.VISIBLE); // Show FAB
                } else if (itemId == R.id.nav_check) {
                    Intent i = new Intent(MainActivity.this,SessionActivity.class);
                    startActivity(i);

                } else if (itemId == R.id.nav_metrics) {
                    selectedFragment = new MetricsFragment();
                    binding.fabAddPatient.setVisibility(View.GONE); // Hide FAB
                } else if (itemId == R.id.nav_media) {
                    selectedFragment = new MediaFragment();
                    binding.fabAddPatient.setVisibility(View.GONE); // Hide FAB
                }

                if (selectedFragment != null) {
                    loadFragment(selectedFragment);
                    return true;
                }
                return false;
            }
        });

        // FAB click listener (opens AddPatientActivity)
        binding.fabAddPatient.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainActivity.this, AddPatientActivity.class);
                startActivity(intent);
            }
        });
    }

    // Helper method to load a fragment
    private void loadFragment(Fragment fragment) {
        getSupportFragmentManager().beginTransaction()
                .replace(R.id.frame_layout, fragment)
                .commit();
    }


    // Method to add a new patient to the list and notify the adapter
    public void addPatient(Patient patient) {
        patientList.add(patient);
        patientAdapter.notifyItemInserted(patientList.size() - 1);  // Notify adapter of the new item
    }
}
