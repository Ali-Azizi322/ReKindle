package com.example.rekindle;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class LoginActivity extends AppCompatActivity {
    private EditText loginIdInput;
    private EditText passwordInput;
    private Button loginButton;
    private ProgressBar progressBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        loginIdInput = findViewById(R.id.loginIdInput);
        passwordInput = findViewById(R.id.passwordInput);
        loginButton = findViewById(R.id.loginButton);
        progressBar = findViewById(R.id.progressBar);

        loginButton.setOnClickListener(v -> attemptLogin());
    }

    private void attemptLogin() {
        String loginId = loginIdInput.getText().toString().trim();
        String password = passwordInput.getText().toString().trim();

        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(loginId).matches() && loginId.length() < 4) {
            loginIdInput.setError("Please enter a valid email or username");
            return;
        }
        if (password.isEmpty()) {
            passwordInput.setError("Password is required");
            return;
        }

        progressBar.setVisibility(View.VISIBLE);
        loginButton.setEnabled(false);

        new Handler().postDelayed(() -> {
            if (isValidUser(loginId, password)) {
                startMainActivity();
            } else {
                showError("Incorrect username or password");
            }
            progressBar.setVisibility(View.GONE);
            loginButton.setEnabled(true);
        }, 1000);
    }

    private boolean isValidUser(String loginId, String password) {
        return loginId.equals("testinguser") && password.equals("password123");
    }

    private void startMainActivity() {
        Intent intent = new Intent(this, MainActivity.class);
        startActivity(intent);
        finish();
    }

    private void showError(String message) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show();
    }
}
