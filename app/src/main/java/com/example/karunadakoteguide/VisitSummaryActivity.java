package com.example.karunadakoteguide;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class VisitSummaryActivity extends Activity {

    TextView summaryTitle, userEmailText, visitedSummaryText, challengeSummaryText;
    TextView badgeSummaryText, finalMessageText;
    Button shareSummaryBtn, backBtn;

    FirebaseAuth auth;
    SharedPreferences visitedPrefs, challengePrefs;

    String summaryMessage = "";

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
        setContentView(R.layout.activity_visit_summary);

        ThemeManager.applyTheme(this);
        UserActivityLogger.logActivity(this, "Opened Visit Summary Screen", "VisitSummaryActivity");

        auth = FirebaseAuth.getInstance();
        visitedPrefs = getSharedPreferences("VisitedData", MODE_PRIVATE);
        challengePrefs = getSharedPreferences("ChallengeData", MODE_PRIVATE);

        summaryTitle = findViewById(R.id.summaryTitle);
        userEmailText = findViewById(R.id.userEmailText);
        visitedSummaryText = findViewById(R.id.visitedSummaryText);
        challengeSummaryText = findViewById(R.id.challengeSummaryText);
        badgeSummaryText = findViewById(R.id.badgeSummaryText);
        finalMessageText = findViewById(R.id.finalMessageText);
        shareSummaryBtn = findViewById(R.id.shareSummaryBtn);
        backBtn = findViewById(R.id.backBtn);

        loadSummary();

        shareSummaryBtn.setOnClickListener(v -> shareSummary());
        backBtn.setOnClickListener(v -> finish());
    }

    @Override
    protected void onResume() {
        super.onResume();
        ThemeManager.applyTheme(this);
        loadSummary();
    }

    private void loadSummary() {
        FirebaseUser user = auth.getCurrentUser();

        String email = "Explorer";
        if (user != null && user.getEmail() != null) {
            email = user.getEmail();
        }

        int visited = 0;
        for (String name : poiNames) {
            if (visitedPrefs.getBoolean(name, false)) {
                visited++;
            }
        }

        int challengeCompleted = 0;
        if (challengePrefs.getBoolean("ch1", false)) challengeCompleted++;
        if (challengePrefs.getBoolean("ch2", false)) challengeCompleted++;
        if (challengePrefs.getBoolean("ch3", false)) challengeCompleted++;
        if (challengePrefs.getBoolean("ch4", false)) challengeCompleted++;
        if (challengePrefs.getBoolean("ch5", false)) challengeCompleted++;

        int visitedPercent = (visited * 100) / poiNames.length;
        int challengePercent = (challengeCompleted * 100) / 5;

        String badge;

        if (visitedPercent == 100 && challengeCompleted == 5) {
            badge = "🏆 Karnataka Heritage Champion";
        } else if (visitedPercent >= 60 || challengeCompleted >= 3) {
            badge = "🥇 Active Heritage Explorer";
        } else if (visitedPercent >= 20 || challengeCompleted >= 1) {
            badge = "🥈 Fort Traveller";
        } else {
            badge = "🌱 Beginner Explorer";
        }

        userEmailText.setText("Explorer:\n" + email);
        visitedSummaryText.setText("Visited Forts: " + visited + "/5 (" + visitedPercent + "%)");
        challengeSummaryText.setText("Photo Challenges: " + challengeCompleted + "/5 (" + challengePercent + "%)");
        badgeSummaryText.setText("Badge Earned:\n" + badge);

        summaryMessage =
                "Karunada Kote Guide Visit Summary\n\n" +
                        "Explorer: " + email + "\n" +
                        "Visited Forts: " + visited + "/5 (" + visitedPercent + "%)\n" +
                        "Photo Challenges: " + challengeCompleted + "/5 (" + challengePercent + "%)\n" +
                        "Badge: " + badge + "\n\n" +
                        "Walk through the stones. Hear the stories. Relive Karnataka’s glory.";

        finalMessageText.setText(
                "Your exploration progress has been successfully generated.\n\n" +
                        "This summary shows your fort visit completion, photo challenge progress, and explorer badge."
        );
    }

    private void shareSummary() {
        UserActivityLogger.logActivity(this, "Shared Visit Summary", "VisitSummaryActivity");

        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_SUBJECT, "Karunada Kote Guide Visit Summary");
        shareIntent.putExtra(Intent.EXTRA_TEXT, summaryMessage);

        startActivity(Intent.createChooser(shareIntent, "Share Visit Summary"));
    }
}