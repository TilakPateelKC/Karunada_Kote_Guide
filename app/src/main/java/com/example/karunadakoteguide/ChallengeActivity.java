package com.example.karunadakoteguide;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.TextView;

public class ChallengeActivity extends Activity {

    TextView challengeProgress;
    CheckBox ch1, ch2, ch3, ch4, ch5;
    Button certificateBtn, resetChallengeBtn, backBtn;

    SharedPreferences prefs;

    private static final String PREF_NAME = "ChallengeData";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_challenge);

        prefs = getSharedPreferences(PREF_NAME, MODE_PRIVATE);

        challengeProgress = findViewById(R.id.challengeProgress);

        ch1 = findViewById(R.id.ch1);
        ch2 = findViewById(R.id.ch2);
        ch3 = findViewById(R.id.ch3);
        ch4 = findViewById(R.id.ch4);
        ch5 = findViewById(R.id.ch5);

        certificateBtn = findViewById(R.id.certificateBtn);
        resetChallengeBtn = findViewById(R.id.resetChallengeBtn);
        backBtn = findViewById(R.id.backBtn);

        loadChallengeState();

        ch1.setOnCheckedChangeListener((buttonView, isChecked) -> saveState());
        ch2.setOnCheckedChangeListener((buttonView, isChecked) -> saveState());
        ch3.setOnCheckedChangeListener((buttonView, isChecked) -> saveState());
        ch4.setOnCheckedChangeListener((buttonView, isChecked) -> saveState());
        ch5.setOnCheckedChangeListener((buttonView, isChecked) -> saveState());

        certificateBtn.setOnClickListener(v -> {
            startActivity(new Intent(ChallengeActivity.this, CertificateActivity.class));
        });

        resetChallengeBtn.setOnClickListener(v -> {
            prefs.edit().clear().apply();
            ch1.setChecked(false);
            ch2.setChecked(false);
            ch3.setChecked(false);
            ch4.setChecked(false);
            ch5.setChecked(false);
            updateProgress();

            AlertDialog.Builder builder = new AlertDialog.Builder(this);
            builder.setTitle("Reset Done");
            builder.setMessage("Photo challenge progress has been reset.");
            builder.setPositiveButton("OK", null);
            builder.show();
        });

        backBtn.setOnClickListener(v -> finish());
    }

    private void loadChallengeState() {
        ch1.setChecked(prefs.getBoolean("ch1", false));
        ch2.setChecked(prefs.getBoolean("ch2", false));
        ch3.setChecked(prefs.getBoolean("ch3", false));
        ch4.setChecked(prefs.getBoolean("ch4", false));
        ch5.setChecked(prefs.getBoolean("ch5", false));

        updateProgress();
    }

    private void saveState() {
        prefs.edit()
                .putBoolean("ch1", ch1.isChecked())
                .putBoolean("ch2", ch2.isChecked())
                .putBoolean("ch3", ch3.isChecked())
                .putBoolean("ch4", ch4.isChecked())
                .putBoolean("ch5", ch5.isChecked())
                .apply();

        updateProgress();
    }

    private void updateProgress() {
        int completed = 0;

        if (ch1.isChecked()) completed++;
        if (ch2.isChecked()) completed++;
        if (ch3.isChecked()) completed++;
        if (ch4.isChecked()) completed++;
        if (ch5.isChecked()) completed++;

        int percent = (completed * 100) / 5;

        challengeProgress.setText("Completed: " + completed + "/5 (" + percent + "%)");
    }
}