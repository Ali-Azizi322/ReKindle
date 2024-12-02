package com.example.rekindle;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.content.Intent;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class UserFragment extends Fragment {

    private FirebaseAuth mAuth;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_user, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Initialize Firebase Auth
        mAuth = FirebaseAuth.getInstance();

        // Fetch views
        TextView emailTextView = view.findViewById(R.id.emailTextView);
        TextView passwordTextView = view.findViewById(R.id.passwordTextView);
        ImageView profileImage = view.findViewById(R.id.profileImage);
        Button logoutButton = view.findViewById(R.id.logoutButton);

        // Get current user
        FirebaseUser user = mAuth.getCurrentUser();
        if (user != null) {
            // Set email and placeholder for password
            emailTextView.setText(user.getEmail());
            passwordTextView.setText("********"); // Do not display actual passwords
        } else {
            emailTextView.setText("No user signed in");
            passwordTextView.setText("");
        }

        // Set up logout button click listener
        logoutButton.setOnClickListener(v -> {
            // Sign out the user from Firebase
            mAuth.signOut();

            // Optionally, navigate to a different screen or show a message
            // For example, go back to the login screen
            startActivity(new Intent(getActivity(), LoginActivity.class));
            // Optionally, show a toast message
            // Toast.makeText(getContext(), "Logged out successfully", Toast.LENGTH_SHORT).show();
        });

        // Set a placeholder profile image (already set in XML)
    }
}
