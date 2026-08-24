package com.example.rekindle;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class PatientAdapter extends RecyclerView.Adapter<PatientAdapter.PatientViewHolder> {

    private List<Patient> patientList;

    // Constructor
    public PatientAdapter(List<Patient> patientList) {
        this.patientList = patientList;
    }

    // Create a new view holder to hold the patient item views
    @Override
    public PatientViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        // Inflate the layout for each item in the RecyclerView
        View itemView = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_patient, parent, false);
        return new PatientViewHolder(itemView);
    }

    // Bind the patient data to the views
    @Override
    public void onBindViewHolder(PatientViewHolder holder, int position) {
        // Get the patient at the current position
        Patient patient = patientList.get(position);

        // Set the patient data to the corresponding TextViews
        holder.nameTextView.setText(patient.getName());
    }

    // Return the number of patients in the list
    @Override
    public int getItemCount() {
        return patientList.size();
    }

    // Method to add a new patient to the list and notify the RecyclerView
    public void addPatient(Patient patient) {
        patientList.add(patient);
        notifyItemInserted(patientList.size() - 1);  // Notify that an item was inserted
    }

    // ViewHolder to hold each item view (for better performance)
    public static class PatientViewHolder extends RecyclerView.ViewHolder {
        TextView nameTextView;
        Button setButton;

        public PatientViewHolder(View itemView) {
            super(itemView);
            nameTextView = itemView.findViewById(R.id.patient_name);
            setButton = itemView.findViewById(R.id.setButton);
            setButton.setOnClickListener( (v) -> {
                Info.getInstance().setCurrentPatient(nameTextView.getText().toString());
            });
        }
    }
}
