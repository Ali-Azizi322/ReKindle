package com.example.rekindle;

import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.UUID;

public class AddPatientActivity extends AppCompatActivity {

    private EditText editTextPatientName;
    private EditText editTextPatientAge;
    private Button buttonAddPatient;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_patient);

        editTextPatientName = findViewById(R.id.editTextPatientName);
        editTextPatientAge = findViewById(R.id.editTextPatientAge);
        buttonAddPatient = findViewById(R.id.buttonAddPatient);

        db = FirebaseFirestore.getInstance();

        buttonAddPatient.setOnClickListener(v -> addPatient());
    }

    private void addPatient() {
        String patientName = editTextPatientName.getText().toString().trim();
        String patientAgeString = editTextPatientAge.getText().toString().trim();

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

        db.collection("users").document(userId).collection("patients")
                .document(patientId).set(patient)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(this, "Patient added successfully!", Toast.LENGTH_SHORT).show();
                    finish(); // Return to the previous screen
                })
                .addOnFailureListener(e -> {
                    Log.e("AddPatientActivity", "Error adding patient", e);
                    Toast.makeText(this, "Failed to add patient", Toast.LENGTH_SHORT).show();
                });
    }
}
