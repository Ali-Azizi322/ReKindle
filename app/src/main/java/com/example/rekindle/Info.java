package com.example.rekindle;

import android.app.Application;

import java.util.ArrayList;
import java.util.List;

public class Info {

    private Patient currentPatient;
    private List<Patient> patients = new ArrayList<Patient>();
    private static Info instance;
    public static Info getInstance() {
        if(instance == null) {
            instance = new Info();
        }
        return instance;
    }
}
