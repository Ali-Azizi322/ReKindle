package com.example.rekindle;

import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class AddPatientActivity extends AppCompatActivity {

    private static final String TAG = "AddPatientActivity"; // For logging
    private EditText editTextPatientName;
    private EditText editTextPatientAge;
    private Button buttonAddPatient;
    private DatabaseHelper databaseHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_patient);

        Log.d(TAG, "Activity created");

        // Initialize the database helper
        databaseHelper = new DatabaseHelper(this);

        // Initialize the views
        editTextPatientName = findViewById(R.id.editTextPatientName);
        editTextPatientAge = findViewById(R.id.editTextPatientAge);
        buttonAddPatient = findViewById(R.id.buttonAddPatient);

        buttonAddPatient.setOnClickListener(v -> {
            String patientName = editTextPatientName.getText().toString().trim();
            String patientAgeString = editTextPatientAge.getText().toString().trim();

            if (patientName.isEmpty() || patientAgeString.isEmpty()) {
                Toast.makeText(this, "Please fill in all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            try {
                int patientAge = Integer.parseInt(patientAgeString);
                Patient newPatient = new Patient(patientName, patientAge);
                boolean success = databaseHelper.addPatient(newPatient);

                if (success) {
                    Toast.makeText(this, "Patient added successfully!", Toast.LENGTH_SHORT).show();
                    editTextPatientName.setText("");
                    editTextPatientAge.setText("");
                    finish();
                } else {
                    Toast.makeText(this, "Failed to add patient", Toast.LENGTH_SHORT).show();
                }
            } catch (NumberFormatException e) {
                Toast.makeText(this, "Please enter a valid age", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (databaseHelper != null) {
            databaseHelper.close();
        }
    }
}
