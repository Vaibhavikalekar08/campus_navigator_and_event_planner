package com.example.waste_recycling_system;

import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    TextView waste, classify, andText, recycle, system;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main); // Your splash screen layout

        // Bind views
        waste = findViewById(R.id.waste);
        classify = findViewById(R.id.classify);
        andText = findViewById(R.id.and);
        recycle = findViewById(R.id.recyle);
        system = findViewById(R.id.system);

        // Start animation sequence
        animateSplash();

        // Move to next activity after animation completes (e.g., after 3.5 seconds)
        new Handler().postDelayed(() -> {
            Intent intent = new Intent(MainActivity.this, Home_page.class); // Replace with your actual next activity
            startActivity(intent);
            finish(); // Close splash screen
        }, 3500);
    }

    private void animateSplash() {
        animateText(waste, 0);
        animateText(classify, 500);
        animateText(andText, 1000);
        animateText(recycle, 1500);
        animateText(system, 2000);
    }

    private void animateText(View view, long delay) {
        view.setAlpha(0f); // start invisible
        view.setScaleX(0.8f); // slightly smaller
        view.setScaleY(0.8f);

        ObjectAnimator fadeIn = ObjectAnimator.ofFloat(view, "alpha", 0f, 1f);
        ObjectAnimator scaleX = ObjectAnimator.ofFloat(view, "scaleX", 0.8f, 1f);
        ObjectAnimator scaleY = ObjectAnimator.ofFloat(view, "scaleY", 0.8f, 1f);

        AnimatorSet animatorSet = new AnimatorSet();
        animatorSet.setStartDelay(delay);
        animatorSet.setDuration(600);
        animatorSet.playTogether(fadeIn, scaleX, scaleY);
        animatorSet.start();
    }
}
