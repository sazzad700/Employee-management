package com.example.employemanagement.ui.splash;

import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.view.animation.AnimationUtils;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.view.WindowCompat;

import com.example.employemanagement.R;
import com.example.employemanagement.ui.dashboard.DashboardActivity;
import com.example.employemanagement.ui.login.LoginActivity;
import com.example.employemanagement.utils.SessionManager;


public class SplashActivity extends AppCompatActivity {

    private static final int SPLASH_DURATION = 3000; // 3 seconds for beautiful animation
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        // Initialize SessionManager
        sessionManager = new SessionManager(this);
        
        // Professional fullscreen setup - hide all system UI
        setupFullscreen();
        
        setContentView(R.layout.activity_splash);
        
        // CRITICAL: Set decor view background to gradient to cover status bar area
        Drawable gradientDrawable = ContextCompat.getDrawable(this, R.drawable.splash_background);
        if (gradientDrawable != null) {
            getWindow().getDecorView().setBackground(gradientDrawable);
        }

        // Lottie Animation is configured in XML and will autoplay
        // The animation is set to loop infinitely via XML attributes

        // Start fade-in animations for text elements
        TextView appName = findViewById(R.id.appName);
        TextView appSubtitle = findViewById(R.id.appSubtitle);
        TextView loadingText = findViewById(R.id.loadingText);
        
        // Animate app name with fade-in
        appName.startAnimation(
                AnimationUtils.loadAnimation(this, R.anim.fade_in_slow)
        );
        
        // Animate subtitle with slight delay
        appSubtitle.startAnimation(
                AnimationUtils.loadAnimation(this, R.anim.fade_in_slow)
        );
        
        // Animate loading text with fade-in
        if (loadingText != null) {
            loadingText.startAnimation(
                    AnimationUtils.loadAnimation(this, R.anim.fade_in)
            );
        }

        // Navigate based on session status after delay
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            Intent intent;
            
            // Check if user is already logged in with valid token
            if (sessionManager.isLoggedIn() && sessionManager.isTokenValid()) {
                // User is logged in, navigate to dashboard
                intent = new Intent(SplashActivity.this, DashboardActivity.class);
            } else {
                // User is not logged in, navigate to login
                intent = new Intent(SplashActivity.this, LoginActivity.class);
            }
            
            startActivity(intent);
            finish();
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        }, SPLASH_DURATION);
    }

    /**
     * Professional fullscreen implementation - hides status bar and navigation bar
     * Based on Android best practices for splash screens
     * Must be called BEFORE setContentView()
     */
    private void setupFullscreen() {
        // Request no title bar - MUST be called before setContentView()
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        
        // Enable edge-to-edge display FIRST - allows content to extend behind system bars
        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
        
        // Set status bar and navigation bar to TRANSPARENT so window background shows through
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            getWindow().setStatusBarColor(Color.TRANSPARENT);
            getWindow().setNavigationBarColor(Color.TRANSPARENT);
            
            // Enable drawing system bar backgrounds
            getWindow().addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
        }
        
        // Hide system UI bars using immersive sticky mode
        applyImmersiveMode();
    }
    
    /**
     * Apply immersive mode flags - can be called after setContentView()
     */
    private void applyImmersiveMode() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            View decorView = getWindow().getDecorView();
            int uiOptions = View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                    | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                    | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                    | View.SYSTEM_UI_FLAG_FULLSCREEN
                    | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                    | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY;
            
            // For white background, use light status bar (dark icons) on API 23+
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                uiOptions |= View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
            }
            
            decorView.setSystemUiVisibility(uiOptions);
        }
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        // Maintain fullscreen when window gains focus
        // Only apply immersive mode, NOT requestWindowFeature (which must be before setContentView)
        if (hasFocus) {
            applyImmersiveMode();
        }
    }
}

