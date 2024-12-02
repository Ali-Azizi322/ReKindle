package com.example.rekindle;

import android.app.Application;

import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class Info {

    private static Patient currentPatient = new Patient("nicole_harris", "nicole_harris", 65);
    private static List<Patient> patients = new ArrayList<Patient>();
    private static Info instance;
    public static Info getInstance() {
        if(instance == null) {
            instance = new Info();
            loadPatients();
        }
        return instance;
    }

    public Patient getCurrentPatient() {
        return currentPatient;
    }
    public void setCurrentPatient(String patientName) {
        Patient newPatient = null;
        for (Patient patient : patients) {
            if (patient.getName() == patientName) {
                newPatient = patient;
            }
        }
        if(newPatient != null) {
            currentPatient = newPatient;
        } else {
            throw new RuntimeException("patient not found: " + patientName);
        }
    }

    public void AddPatient (String patientName) {
        boolean isAlready = false;
        for(Patient patient : patients) {
            if(Objects.equals(patient.getName(), patientName)) {
                isAlready = true;
            }
        }

        if(!isAlready) {
            StorageReference ref = FirebaseStorage.getInstance().getReference().child(
                    patientName + "/file.txt"
            );
            ref.putBytes("ihih".toString().getBytes());

            Patient newPatient = new Patient("", patientName, 65);
            patients.add(newPatient);
            currentPatient = newPatient;
        }
    }

    private static void loadPatients() {
        StorageReference ref = FirebaseStorage.getInstance().getReference();
        ref.listAll().addOnSuccessListener( (listResult) -> {
           for (StorageReference patient : listResult.getPrefixes()) {
               String name = patient.getName();
               patients.add(new Patient("", name, 65));
           }
           currentPatient = patients.get(0);
        });
    }

    public List<Patient> getPatients(){
        return  patients;
    }
}
