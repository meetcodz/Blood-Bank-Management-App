package com.bloodbank.app;

import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.bloodbank.app.utils.SharedPrefManager;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class SplashActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        View iconView = findViewById(R.id.tv_icon);
        TextView tvAppName = findViewById(R.id.tv_app_name);
        TextView tvTagline = findViewById(R.id.tv_tagline);

        // Animate logo
        iconView.setAlpha(0f);
        iconView.setScaleX(0.5f);
        iconView.setScaleY(0.5f);
        tvAppName.setAlpha(0f);
        tvTagline.setAlpha(0f);

        ObjectAnimator scaleX = ObjectAnimator.ofFloat(iconView, "scaleX", 0.5f, 1f);
        ObjectAnimator scaleY = ObjectAnimator.ofFloat(iconView, "scaleY", 0.5f, 1f);
        ObjectAnimator fadeIcon = ObjectAnimator.ofFloat(iconView, "alpha", 0f, 1f);
        ObjectAnimator fadeName = ObjectAnimator.ofFloat(tvAppName, "alpha", 0f, 1f);
        ObjectAnimator fadeTagline = ObjectAnimator.ofFloat(tvTagline, "alpha", 0f, 1f);

        AnimatorSet set = new AnimatorSet();
        set.playTogether(scaleX, scaleY, fadeIcon);
        set.setDuration(700);
        set.start();

        new Handler().postDelayed(() -> {
            fadeName.setDuration(400);
            fadeName.start();
        }, 400);
        new Handler().postDelayed(() -> {
            fadeTagline.setDuration(400);
            fadeTagline.start();
        }, 700);

        new Handler().postDelayed(this::navigateNext, 2500);
    }

    private void navigateNext() {
        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        SharedPrefManager prefs = SharedPrefManager.getInstance(this);

        Intent intent;
        if (currentUser != null && prefs.isLoggedIn()) {
            if (prefs.isAdmin()) {
                intent = new Intent(this, AdminActivity.class);
            } else {
                intent = new Intent(this, MainActivity.class);
            }
        } else {
            intent = new Intent(this, LoginActivity.class);
        }
        startActivity(intent);
        finish();
    }
}
