package com.example.real_time_database;

import android.Manifest; // Make sure to select the Android one if asked
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.widget.Button;
import android.widget.LinearLayout;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.analytics.FirebaseAnalytics;

public class DashboardActivity extends AppCompatActivity {

    private FirebaseAnalytics mFirebaseAnalytics;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        // --- 1. Notification Setup (NEW) ---
        // Create the Notification Channel immediately
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    "fcm_default_channel", // Must match the ID in your MessagingService
                    "Default Channel",
                    NotificationManager.IMPORTANCE_HIGH
            );
            NotificationManager manager = getSystemService(NotificationManager.class);
            if (manager != null) {
                manager.createNotificationChannel(channel);
            }
        }

        // Ask for Permission (Android 13+)
        if (Build.VERSION.SDK_INT >= 33) { // Android 13 is SDK 33
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED) {
                // This will pop up the system dialog
                ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.POST_NOTIFICATIONS}, 101);
            }
        }

        // --- 2. Analytics Setup ---
        mFirebaseAnalytics = FirebaseAnalytics.getInstance(this);
        Bundle bundle = new Bundle();
        bundle.putString(FirebaseAnalytics.Param.SCREEN_NAME, "Dashboard");
        mFirebaseAnalytics.logEvent(FirebaseAnalytics.Event.SCREEN_VIEW, bundle);

        // --- 3. UI Initialization ---
        LinearLayout cardProfile = findViewById(R.id.cardProfile);
        LinearLayout cardSettings = findViewById(R.id.cardSettings);
        LinearLayout cardAnalytics = findViewById(R.id.cardAnalytics);
        LinearLayout cardAlerts = findViewById(R.id.cardAlerts);
        Button btnLogout = findViewById(R.id.btnLogout);

        // --- 4. Button Logic ---
        cardProfile.setOnClickListener(v -> startActivity(new Intent(this, ProfileActivity.class)));

        cardSettings.setOnClickListener(v -> startActivity(new Intent(this, EditProfileActivity.class)));

        cardAnalytics.setOnClickListener(v -> startActivity(new Intent(this, AnalyticsActivity.class)));

        cardAlerts.setOnClickListener(v -> startActivity(new Intent(this, AlertsActivity.class)));

        btnLogout.setOnClickListener(v -> {
            FirebaseAuth.getInstance().signOut();
            Intent intent = new Intent(DashboardActivity.this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        });
    }
}