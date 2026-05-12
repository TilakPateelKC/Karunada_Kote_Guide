package com.example.karunadakoteguide;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class ProfileActivity extends Activity {

    TextView profileEmail, visitedCount, visitedPercent, badgeText, featuresText;
    Button backBtn, logoutBtn, resetBtn;

    FirebaseAuth auth;
    SharedPreferences prefs;

    String[] poiNames = {
            "Chitradurga Gate",
            "Bidar Gate",
            "Gulbarga Gate",
            "Manjarabad Gate",
            "Badami Gate"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        ThemeManager.applyTheme(this);
        UserActivityLogger.logActivity(this, "Opened Profile Screen", "ProfileActivity");

        auth = FirebaseAuth.getInstance();
        prefs = getSharedPreferences("VisitedData", MODE_PRIVATE);

        profileEmail = findViewById(R.id.profileEmail);
        visitedCount = findViewById(R.id.visitedCount);
        visitedPercent = findViewById(R.id.visitedPercent);
        badgeText = findViewById(R.id.badgeText);
        featuresText = findViewById(R.id.featuresText);
        backBtn = findViewById(R.id.backBtn);
        logoutBtn = findViewById(R.id.logoutBtn);
        resetBtn = findViewById(R.id.resetBtn);

        loadProfileData();

        featuresText.setText(
                "App Features:\n\n" +
                        "• Firebase Login\n" +
                        "• Realtime User Activity Tracking\n" +
                        "• Google Maps Fort Markers\n" +
                        "• Live Location Tracking\n" +
                        "• Auto Fort Detection\n" +
                        "• Audio Guide\n" +
                        "• Fort History\n" +
                        "• Best Route Guide\n" +
                        "• Visited Progress\n" +
                        "• Dark Theme Support\n" +
                        "• Language Support"
        );

        backBtn.setOnClickListener(v -> finish());

        resetBtn.setOnClickListener(v -> {
            prefs.edit().clear().apply();
            UserActivityLogger.logActivity(this, "Reset Visited Progress From Profile", "ProfileActivity");

            AlertDialog.Builder builder = new AlertDialog.Builder(this);
            builder.setTitle("Reset Done");
            builder.setMessage("Visited progress has been reset.");
            builder.setPositiveButton("OK", (dialog, which) -> loadProfileData());
            builder.show();
        });

        logoutBtn.setOnClickListener(v -> {
            UserActivityLogger.logActivity(this, "User Logged Out From Profile", "ProfileActivity");

            auth.signOut();
            Intent intent = new Intent(ProfileActivity.this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        ThemeManager.applyTheme(this);
        loadProfileData();
    }

    private void loadProfileData() {
        FirebaseUser user = auth.getCurrentUser();

        if (user != null && user.getEmail() != null) {
            profileEmail.setText("Logged in as:\n" + user.getEmail());
        } else {
            profileEmail.setText("No user found");
        }

        int visited = 0;

        for (String name : poiNames) {
            if (prefs.getBoolean(name, false)) {
                visited++;
            }
        }

        int total = poiNames.length;
        int percent = (visited * 100) / total;

        visitedCount.setText("Visited Forts: " + visited + "/" + total);
        visitedPercent.setText("Completion: " + percent + "%");

        if (percent == 100) {
            badgeText.setText("Badge: 🏆 Karnataka Fort Master");
        } else if (percent >= 60) {
            badgeText.setText("Badge: 🥇 Heritage Explorer");
        } else if (percent >= 20) {
            badgeText.setText("Badge: 🥈 Fort Traveller");
        } else {
            badgeText.setText("Badge: 🌱 New Explorer");
        }
    }
}