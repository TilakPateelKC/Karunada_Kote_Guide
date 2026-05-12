package com.example.karunadakoteguide;

import android.content.Context;
import android.provider.Settings;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.FirebaseDatabase;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;

public class UserActivityLogger {

    private static final String DATABASE_URL =
            "https://karunadakoteguide-a5173-default-rtdb.asia-southeast1.firebasedatabase.app";

    public static void logActivity(Context context, String action, String screenName) {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();

        if (user == null) {
            return;
        }

        String uid = user.getUid();
        String email = user.getEmail();

        String time = new SimpleDateFormat("dd-MM-yyyy hh:mm:ss a", Locale.getDefault())
                .format(new Date());

        String deviceId = Settings.Secure.getString(
                context.getContentResolver(),
                Settings.Secure.ANDROID_ID
        );

        HashMap<String, Object> data = new HashMap<>();
        data.put("email", email);
        data.put("action", action);
        data.put("screen", screenName);
        data.put("time", time);
        data.put("deviceId", deviceId);

        FirebaseDatabase.getInstance(DATABASE_URL)
                .getReference("UserActivity")
                .child(uid)
                .push()
                .setValue(data);
    }

    public static void saveUserLogin(Context context) {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();

        if (user == null) {
            return;
        }

        String uid = user.getUid();
        String email = user.getEmail();

        String time = new SimpleDateFormat("dd-MM-yyyy hh:mm:ss a", Locale.getDefault())
                .format(new Date());

        HashMap<String, Object> data = new HashMap<>();
        data.put("email", email);
        data.put("lastLogin", time);
        data.put("status", "Active User");

        FirebaseDatabase.getInstance(DATABASE_URL)
                .getReference("Users")
                .child(uid)
                .updateChildren(data);

        logActivity(context, "User Logged In", "Login Screen");
    }
}