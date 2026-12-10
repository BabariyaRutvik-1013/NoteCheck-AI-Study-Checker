package com.rutvik.notecheck;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.analytics.FirebaseAnalytics;
import com.rutvik.notecheck.databinding.ActivitySplashBinding;

public class SplashActivity extends AppCompatActivity {

    private ActivitySplashBinding binding;
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private final Runnable navigateRunnable = this::navigateNext;

    private static final long SPLASH_DELAY_MS = 3000L;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        binding = ActivitySplashBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ViewCompat.setOnApplyWindowInsetsListener(binding.main, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // log app open event to firebase Analytics
        FirebaseAnalytics.getInstance(this)
                .logEvent(FirebaseAnalytics.Event.APP_OPEN, null);

        // Schedule navigation after MotionLayout animation finishes
        mainHandler.postDelayed(navigateRunnable,SPLASH_DELAY_MS);
    }
    /**
     * Routes user to onBoarding, Auth, or main screen.
     *
     */
    private void navigateNext(){
        if (isFinishing() || isDestroyed()) return;
        Intent intent = new Intent(SplashActivity.this, OnBoardingActivity.class);
        startActivity(intent);
        finish();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // prevent memory leaks (LeakCanery safe) if user closes app before 2 seconds
        mainHandler.removeCallbacks(navigateRunnable);
        binding = null;
    }
}