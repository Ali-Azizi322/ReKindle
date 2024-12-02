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

import com.example.rekindle.databinding.FragmentMediaBinding;
import com.example.rekindle.databinding.FragmentSwitchBinding;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.storage.StorageReference;

import java.util.ArrayList;
import java.util.List;

public class SwitchFragment extends Fragment {
    private PatientAdapter adapter;
    private List<Patient> patientList;
    //private FirebaseFirestore db;
    private FragmentSwitchBinding binding;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentSwitchBinding.inflate(inflater, container, false);

        // Initialize views

        binding.recyclerViewPatients.setLayoutManager(new LinearLayoutManager(getContext()));
        patientList = new ArrayList<>();
        adapter = new PatientAdapter(patientList);
        binding.recyclerViewPatients.setAdapter(adapter);

        //db = FirebaseFirestore.getInstance();

        // Set onClickListener for the FloatingActionButton
        binding.buttonAddPatient.setOnClickListener(v -> {
            Intent intent = new Intent(getContext(), AddPatientActivity.class);
            startActivity(intent);
        });

        // Load patient data
        loadPatients();

        return binding.getRoot();
    }

    private void loadPatients() {

        patientList.addAll(Info.getInstance().getPatients());

        adapter.notifyDataSetChanged();
    }
}

