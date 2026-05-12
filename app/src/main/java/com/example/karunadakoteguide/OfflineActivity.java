package com.example.karunadakoteguide;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

public class OfflineActivity extends Activity {

    TextView offlineStatus, offlineDetails;
    Button downloadPackBtn, removePackBtn, backBtn;

    SharedPreferences prefs;

    private static final String PREF_NAME = "OfflinePack";
    private static final String PACK_DOWNLOADED = "pack_downloaded";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_offline);

        ThemeManager.applyTheme(this);
        UserActivityLogger.logActivity(this, "Opened Offline Mode Screen", "OfflineActivity");

        prefs = getSharedPreferences(PREF_NAME, MODE_PRIVATE);

        offlineStatus = findViewById(R.id.offlineStatus);
        offlineDetails = findViewById(R.id.offlineDetails);
        downloadPackBtn = findViewById(R.id.downloadPackBtn);
        removePackBtn = findViewById(R.id.removePackBtn);
        backBtn = findViewById(R.id.backBtn);

        updateUI();

        downloadPackBtn.setOnClickListener(v -> {
            prefs.edit().putBoolean(PACK_DOWNLOADED, true).apply();
            UserActivityLogger.logActivity(this, "Downloaded Offline Pack", "OfflineActivity");

            AlertDialog.Builder builder = new AlertDialog.Builder(this);
            builder.setTitle("Offline Pack Ready");
            builder.setMessage("Fort images, audio, history, route guide, and visited progress are now marked as available offline.");
            builder.setPositiveButton("OK", (dialog, which) -> updateUI());
            builder.show();
        });

        removePackBtn.setOnClickListener(v -> {
            prefs.edit().putBoolean(PACK_DOWNLOADED, false).apply();
            UserActivityLogger.logActivity(this, "Removed Offline Pack", "OfflineActivity");

            AlertDialog.Builder builder = new AlertDialog.Builder(this);
            builder.setTitle("Offline Pack Removed");
            builder.setMessage("Offline fort pack status has been removed.");
            builder.setPositiveButton("OK", (dialog, which) -> updateUI());
            builder.show();
        });

        backBtn.setOnClickListener(v -> finish());
    }

    @Override
    protected void onResume() {
        super.onResume();
        ThemeManager.applyTheme(this);
        updateUI();
    }

    private void updateUI() {
        boolean downloaded = prefs.getBoolean(PACK_DOWNLOADED, false);

        if (downloaded) {
            offlineStatus.setText("✅ Offline Pack Downloaded");
            offlineDetails.setText(
                    "Available Offline:\n\n" +
                            "✅ Fort History\n" +
                            "✅ Guide Route\n" +
                            "✅ Fort Images\n" +
                            "✅ Audio Narration\n" +
                            "✅ Visited Progress\n" +
                            "✅ Profile Progress\n\n" +
                            "Note:\nGoogle Map tiles may still need internet unless the map area is already cached by Google Maps."
            );
        } else {
            offlineStatus.setText("❌ Offline Pack Not Downloaded");
            offlineDetails.setText(
                    "Offline pack is not enabled yet.\n\n" +
                            "Click DOWNLOAD OFFLINE PACK to make your local fort content available for offline demo.\n\n" +
                            "This app already stores images in drawable, audio in raw, and fort history inside the app, so these parts can work without internet."
            );
        }

        ThemeManager.applyTheme(this);
    }
}