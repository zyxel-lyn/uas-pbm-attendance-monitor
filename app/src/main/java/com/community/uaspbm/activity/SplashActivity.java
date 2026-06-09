package com.community.uaspbm.activity;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import androidx.appcompat.app.AppCompatActivity;

import com.community.uaspbm.R;
import com.community.uaspbm.database.SessionManager;

public class SplashActivity extends AppCompatActivity {
    private static final long SPLASH_DELAY = 1400L;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        SessionManager sessionManager = new SessionManager(this);
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            Class<?> destination = sessionManager.isLoggedIn() ? HomeActivity.class : LandingActivity.class;
            startActivity(new Intent(SplashActivity.this, destination));
            finish();
        }, SPLASH_DELAY);
    }
}
