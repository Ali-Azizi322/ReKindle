package com.example.rekindle;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.rekindle.databinding.ActivityAddPatientBinding;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;

import java.util.UUID;

public class AddPatientActivity extends AppCompatActivity {

    private ActivityAddPatientBinding binding;
    private StorageReference storageReference;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityAddPatientBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        try {
            storageReference = FirebaseStorage.getInstance().getReference();

            binding.buttonAddPatient.setOnClickListener(v -> {
                addPatient();
                Intent intent = new Intent(AddPatientActivity.this, MainActivity.class);
                startActivity(intent);
            });
        } catch (Exception e) {
            binding.textView2.setText(e.toString());
        }
    }

    private void addPatient() {
        String patientName = binding.editTextPatientName.getText().toString().trim().replace(" ","_");
        String patientAgeString = binding.editTextPatientAge.getText().toString().trim();

        if (patientName.isEmpty() || patientAgeString.isEmpty()) {
            Toast.makeText(this, "Please fill in all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        int patientAge;
        try {
            patientAge = Integer.parseInt(patientAgeString);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Please enter a valid age", Toast.LENGTH_SHORT).show();
            return;
        }

        FirebaseAuth auth = FirebaseAuth.getInstance();
        if (auth.getCurrentUser() == null) {
            Toast.makeText(this, "User not authenticated", Toast.LENGTH_SHORT).show();
            return;
        }

        String userId = auth.getCurrentUser().getUid();
        String patientId = UUID.randomUUID().toString();

        Patient patient = new Patient(patientId, patientName, patientAge);

        StorageReference patientRef = storageReference.child("patients");

        //ignore this for now
        Info.getInstance().AddPatient(patient.getName());
    }
}
