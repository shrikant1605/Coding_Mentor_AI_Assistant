package com.example.shrikant;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class LoginActivity extends AppCompatActivity {
    private EditText etUsername, etPassword;
    private Button btnLogin, btnSignup;
    private SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        etUsername = findViewById(R.id.etUsername);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);
        btnSignup = findViewById(R.id.btnSignup); // New signup button
        prefs = getSharedPreferences("app_prefs", MODE_PRIVATE);

        // Check if already logged in
        if (prefs.getBoolean("isLoggedIn", false)) {
            startMainActivity();
            return;
        }

        btnLogin.setOnClickListener(v -> {
            String username = etUsername.getText().toString().trim();
            String password = etPassword.getText().toString().trim();

            // Check stored users (from signup)
            SharedPreferences usersPrefs = getSharedPreferences("users", MODE_PRIVATE);
            String storedPass = usersPrefs.getString(username, null);
            if (storedPass != null && storedPass.equals(password)) {
                prefs.edit().putBoolean("isLoggedIn", true).apply();
                startMainActivity();
            } else {
                Toast.makeText(this, "Invalid credentials! Signup first or try 'user' / 'pass'", Toast.LENGTH_SHORT).show();
            }
        });

        // New: Signup button listener
        btnSignup.setOnClickListener(v -> {
            Intent intent = new Intent(this, SignupActivity.class);
            startActivity(intent);
        });
    }

    private void startMainActivity() {
        Intent intent = new Intent(this, MainActivity.class);
        startActivity(intent);
        finish();
    }
}