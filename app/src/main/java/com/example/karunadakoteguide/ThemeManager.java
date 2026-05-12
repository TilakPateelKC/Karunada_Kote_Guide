package com.example.karunadakoteguide;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Switch;
import android.widget.TextView;

public class ThemeManager {

    private static final String PREF_NAME = "AppTheme";
    private static final String KEY_DARK = "dark_mode";

    public static void setDarkMode(Context context, boolean enabled) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        prefs.edit().putBoolean(KEY_DARK, enabled).apply();
    }

    public static boolean isDarkMode(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        return prefs.getBoolean(KEY_DARK, false);
    }

    public static void applyTheme(Activity activity) {
        View root = activity.getWindow().getDecorView().getRootView();
        applyToView(activity, root);
    }

    private static void applyToView(Context context, View view) {
        boolean dark = isDarkMode(context);

        if (dark) {
            view.setBackgroundColor(Color.parseColor("#121212"));

            if (view instanceof TextView) {
                ((TextView) view).setTextColor(Color.WHITE);
            }

            if (view instanceof EditText) {
                EditText editText = (EditText) view;
                editText.setTextColor(Color.WHITE);
                editText.setHintTextColor(Color.parseColor("#BDBDBD"));
                editText.setBackgroundColor(Color.parseColor("#2C2C2C"));
            }

            if (view instanceof Button) {
                Button button = (Button) view;
                button.setTextColor(Color.WHITE);
                button.setBackgroundColor(Color.parseColor("#5D4037"));
            }

            if (view instanceof CheckBox) {
                ((CheckBox) view).setTextColor(Color.WHITE);
            }

            if (view instanceof Switch) {
                ((Switch) view).setTextColor(Color.WHITE);
            }

        } else {
            if (view instanceof TextView) {
                ((TextView) view).setTextColor(Color.parseColor("#3E2723"));
            }
        }

        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;

            for (int i = 0; i < group.getChildCount(); i++) {
                applyToView(context, group.getChildAt(i));
            }
        }
    }
}