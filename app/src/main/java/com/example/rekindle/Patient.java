package com.example.rekindle;

public class Patient {
    private String name;
    private String bio;
    private int age;

    // Constructor
    public Patient(String name, int age) {
        this.name = name;
        this.age = age;
    }

    // Getters
    public String getName() {
        return name;
    }

    public int getAge() {
        return age;
    }

    // Optional: toString method for easy logging or displaying
    @Override
    public String toString() {
        return "Patient{name='" + name + "', age=" + age + "}";
    }

    public String getBio() {
        return bio;
    }
}
