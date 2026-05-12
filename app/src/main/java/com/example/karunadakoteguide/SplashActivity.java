package com.example.karunadakoteguide;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;

import com.google.firebase.auth.FirebaseAuth;

public class SplashActivity extends Activity {

    FirebaseAuth auth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        ThemeManager.applyTheme(this);

        auth = FirebaseAuth.getInstance();

        new Handler().postDelayed(() -> {

            if (auth.getCurrentUser() != null) {
                startActivity(new Intent(SplashActivity.this, MainActivity.class));
            } else {
                startActivity(new Intent(SplashActivity.this, LoginActivity.class));
            }

            finish();

        }, 2500);
    }

    @Override
    protected void onResume() {
        super.onResume();
        ThemeManager.applyTheme(this);
    }
}