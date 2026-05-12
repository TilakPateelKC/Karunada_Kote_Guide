package com.example.karunadakoteguide;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import com.google.firebase.auth.FirebaseAuth;

public class LoginActivity extends Activity {

    EditText email, password;
    Button login, register;
    FirebaseAuth auth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        ThemeManager.applyTheme(this);

        auth = FirebaseAuth.getInstance();

        email = findViewById(R.id.email);
        password = findViewById(R.id.password);
        login = findViewById(R.id.loginBtn);
        register = findViewById(R.id.registerBtn);

        login.setOnClickListener(v -> loginUser());
        register.setOnClickListener(v -> registerUser());
    }

    @Override
    protected void onResume() {
        super.onResume();
        ThemeManager.applyTheme(this);
    }

    private void loginUser() {
        String e = email.getText().toString().trim();
        String p = password.getText().toString().trim();

        if (TextUtils.isEmpty(e)) {
            email.setError("Enter email");
            return;
        }

        if (TextUtils.isEmpty(p)) {
            password.setError("Enter password");
            return;
        }

        auth.signInWithEmailAndPassword(e, p)
                .addOnSuccessListener(authResult -> {
                    UserActivityLogger.saveUserLogin(LoginActivity.this);
                    Toast.makeText(this, "Login Success", Toast.LENGTH_SHORT).show();
                    startActivity(new Intent(LoginActivity.this, MainActivity.class));
                    finish();
                })
                .addOnFailureListener(error ->
                        Toast.makeText(this, "Login Error: " + error.getMessage(), Toast.LENGTH_LONG).show()
                );
    }

    private void registerUser() {
        String e = email.getText().toString().trim();
        String p = password.getText().toString().trim();

        if (TextUtils.isEmpty(e)) {
            email.setError("Enter email");
            return;
        }

        if (TextUtils.isEmpty(p)) {
            password.setError("Enter password");
            return;
        }

        if (p.length() < 6) {
            password.setError("Password must be 6 characters");
            return;
        }

        auth.createUserWithEmailAndPassword(e, p)
                .addOnSuccessListener(authResult -> {
                    UserActivityLogger.saveUserLogin(LoginActivity.this);
                    UserActivityLogger.logActivity(LoginActivity.this, "New Account Created", "Register Screen");

                    Toast.makeText(this, "Account Created", Toast.LENGTH_SHORT).show();
                    startActivity(new Intent(LoginActivity.this, MainActivity.class));
                    finish();
                })
                .addOnFailureListener(error ->
                        Toast.makeText(this, "Register Error: " + error.getMessage(), Toast.LENGTH_LONG).show()
                );
    }
}