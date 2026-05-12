package com.example.karunadakoteguide;

import android.app.Activity;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

public class SettingsActivity extends Activity {

    TextView titleText, themeText, languageText;
    Switch darkSwitch;
    Button englishBtn, kannadaBtn, backBtn;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        titleText = findViewById(R.id.titleText);
        themeText = findViewById(R.id.themeText);
        languageText = findViewById(R.id.languageText);
        darkSwitch = findViewById(R.id.darkSwitch);
        englishBtn = findViewById(R.id.englishBtn);
        kannadaBtn = findViewById(R.id.kannadaBtn);
        backBtn = findViewById(R.id.backBtn);

        applyLanguageTexts();

        darkSwitch.setChecked(ThemeManager.isDarkMode(this));
        ThemeManager.applyTheme(this);

        darkSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> {
            ThemeManager.setDarkMode(SettingsActivity.this, isChecked);
            UserActivityLogger.logActivity(SettingsActivity.this, "Changed Dark Theme: " + isChecked, "SettingsActivity");

            ThemeManager.applyTheme(SettingsActivity.this);

            Toast.makeText(
                    this,
                    LanguageManager.text(this, "Dark theme applied", "ಡಾರ್ಕ್ ಥೀಮ್ ಅನ್ವಯಿಸಲಾಗಿದೆ"),
                    Toast.LENGTH_SHORT
            ).show();
        });

        englishBtn.setOnClickListener(v -> {
            LanguageManager.setLanguage(this, "en");
            UserActivityLogger.logActivity(this, "Selected English Language", "SettingsActivity");
            Toast.makeText(this, "English selected", Toast.LENGTH_SHORT).show();
            LanguageManager.restartApp(this);
        });

        kannadaBtn.setOnClickListener(v -> {
            LanguageManager.setLanguage(this, "kn");
            UserActivityLogger.logActivity(this, "Selected Kannada Language", "SettingsActivity");
            Toast.makeText(this, "ಕನ್ನಡ ಆಯ್ಕೆ ಮಾಡಲಾಗಿದೆ", Toast.LENGTH_SHORT).show();
            LanguageManager.restartApp(this);
        });

        backBtn.setOnClickListener(v -> finish());
    }

    private void applyLanguageTexts() {
        titleText.setText(LanguageManager.text(this, "⚙ Settings", "⚙ ಸೆಟ್ಟಿಂಗ್ಸ್"));
        themeText.setText(LanguageManager.text(this, "Theme Settings", "ಥೀಮ್ ಸೆಟ್ಟಿಂಗ್ಸ್"));
        languageText.setText(LanguageManager.text(this, "Language Settings", "ಭಾಷೆ ಸೆಟ್ಟಿಂಗ್ಸ್"));
        darkSwitch.setText(LanguageManager.text(this, "Enable Dark Theme", "ಡಾರ್ಕ್ ಥೀಮ್ ಸಕ್ರಿಯಗೊಳಿಸಿ"));
        englishBtn.setText("ENGLISH");
        kannadaBtn.setText("ಕನ್ನಡ");
        backBtn.setText(LanguageManager.text(this, "BACK TO MAP", "ನಕ್ಷೆಗೆ ಹಿಂದಿರುಗಿ"));
    }

    @Override
    protected void onResume() {
        super.onResume();
        applyLanguageTexts();
        ThemeManager.applyTheme(this);
    }
}