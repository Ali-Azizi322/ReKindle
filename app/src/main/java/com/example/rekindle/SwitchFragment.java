package com.example.rekindle;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.List;

public class SwitchFragment extends Fragment {

    private RecyclerView recyclerView;
    private PatientAdapter adapter;
    private List<Patient> patientList;
    private FirebaseFirestore db;
    private TextView errorTextView; // TextView to display errors

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_switch, container, false);

        // Initialize views
        errorTextView = view.findViewById(R.id.errorTextView);
        recyclerView = view.findViewById(R.id.recyclerViewPatients);

        try {
            recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
            patientList = new ArrayList<>();
            adapter = new PatientAdapter(patientList);
            recyclerView.setAdapter(adapter);

            db = FirebaseFirestore.getInstance();

            // Set onClickListener for the FloatingActionButton
            view.findViewById(R.id.buttonAddPatient).setOnClickListener(v -> {
                Intent intent = new Intent(getContext(), AddPatientActivity.class);
                startActivity(intent);
            });

            // Load patient data
            loadPatients();

        } catch (Exception e) {
            // Display the error in the TextView
            errorTextView.setVisibility(View.VISIBLE);
            errorTextView.setText(e.toString());
            e.printStackTrace();
        }

        return view;
    }

    private void loadPatients() {
        FirebaseAuth auth = FirebaseAuth.getInstance();
        if (auth.getCurrentUser() == null) {
            // Handle unauthenticated user
            startActivity(new Intent(getContext(), LoginActivity.class));
            requireActivity().finish();
            return;
        }

        String userId = auth.getCurrentUser().getUid();

        db.collection("users").document(userId).collection("patients")
                .addSnapshotListener((queryDocumentSnapshots, e) -> {
                    if (e != null) {
                        Toast.makeText(getContext(), "Failed to load patients.", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    if (queryDocumentSnapshots != null && !queryDocumentSnapshots.isEmpty()) {
                        patientList.clear();
                        patientList.addAll(queryDocumentSnapshots.toObjects(Patient.class));
                        adapter.notifyDataSetChanged();
                    }
                });
    }
}

