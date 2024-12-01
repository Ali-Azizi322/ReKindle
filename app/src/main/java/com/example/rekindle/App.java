package com.example.rekindle;

import android.app.Application;

import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.ListResult;
import com.google.firebase.storage.StorageReference;

import java.util.List;

public class App extends Application {
    private Patient currentPatient = null;
    private List<Patient> patients;
    private StorageReference storage;

    @Override
    public void onCreate() {
        super.onCreate();
        storage.listAll().addOnSuccessListener( (listResult) -> {
            for (StorageReference folder : listResult.getPrefixes()) {
                String name = folder.getName();
                folder.listAll().addOnSuccessListener( (ListResult) -> {

                });
            }
        });
    }
    public Patient getCurrentPatient() {
        return currentPatient;
    }

    public void setCurrentPatient(Patient currentPatient) {

        if (findPatient(currentPatient.getName()) != null) {
            this.currentPatient = currentPatient;
        } else {
            throw new RuntimeException("patient not found in list");
        }
    }

    public boolean addPatient(Patient newPatient) {
        if(findPatient(newPatient.getName()) == null) {
            patients.add(newPatient);
            return true;
        } else {
            return false;
        }
    }

    public Patient findPatient(String name) {
        Patient patient = null;
        for (Patient item : patients) {
            if(item.getName() == name) {
                patient = item;
            }
        }
        return patient;
    }
}
