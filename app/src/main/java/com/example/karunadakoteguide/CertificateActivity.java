package com.example.karunadakoteguide;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class CertificateActivity extends Activity {

    TextView certificateText, certificateStatus;
    Button shareBtn, backBtn;

    SharedPreferences challengePrefs;
    SharedPreferences visitedPrefs;

    FirebaseAuth auth;

    String certificateMessage = "";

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
        setContentView(R.layout.activity_certificate);

        auth = FirebaseAuth.getInstance();

        challengePrefs = getSharedPreferences("ChallengeData", MODE_PRIVATE);
        visitedPrefs = getSharedPreferences("VisitedData", MODE_PRIVATE);

        // ✅ FIXED IDs
        certificateText = findViewById(R.id.certificateText);
        certificateStatus = findViewById(R.id.certificateStatus);
        shareBtn = findViewById(R.id.shareBtn);
        backBtn = findViewById(R.id.backBtn);

        loadCertificate();

        shareBtn.setOnClickListener(v -> shareCertificate());
        backBtn.setOnClickListener(v -> finish());
    }

    private void loadCertificate() {
        int challengeCompleted = 0;

        if (challengePrefs.getBoolean("ch1", false)) challengeCompleted++;
        if (challengePrefs.getBoolean("ch2", false)) challengeCompleted++;
        if (challengePrefs.getBoolean("ch3", false)) challengeCompleted++;
        if (challengePrefs.getBoolean("ch4", false)) challengeCompleted++;
        if (challengePrefs.getBoolean("ch5", false)) challengeCompleted++;

        int visited = 0;

        for (String name : poiNames) {
            if (visitedPrefs.getBoolean(name, false)) {
                visited++;
            }
        }

        FirebaseUser user = auth.getCurrentUser();

        String email = "Explorer";
        if (user != null && user.getEmail() != null) {
            email = user.getEmail();
        }

        int challengePercent = (challengeCompleted * 100) / 5;
        int visitedPercent = (visited * 100) / poiNames.length;

        certificateMessage =
                "This certificate is proudly awarded to\n\n" +
                        email + "\n\n" +
                        "for exploring Karnataka forts using\n" +
                        "Karunada Kote Guide.\n\n" +
                        "Visited Forts: " + visited + "/5 (" + visitedPercent + "%)\n" +
                        "Photo Challenges: " + challengeCompleted + "/5 (" + challengePercent + "%)\n\n" +
                        "Walk through the stones. Hear the stories. Relive Karnataka’s glory.";

        certificateText.setText(certificateMessage);

        if (challengeCompleted == 5 && visited >= 3) {
            certificateStatus.setText("Status: 🏆 Certified Heritage Explorer");
        } else if (challengeCompleted >= 3 || visited >= 2) {
            certificateStatus.setText("Status: 🥇 Active Fort Explorer");
        } else {
            certificateStatus.setText("Status: 🌱 Beginner Explorer");
        }
    }

    private void shareCertificate() {
        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_SUBJECT, "Karunada Kote Guide Certificate");
        shareIntent.putExtra(Intent.EXTRA_TEXT, certificateMessage);

        startActivity(Intent.createChooser(shareIntent, "Share Certificate"));
    }
}