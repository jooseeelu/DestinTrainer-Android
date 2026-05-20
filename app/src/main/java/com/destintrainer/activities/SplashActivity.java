package com.destintrainer.activities;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ObjectAnimator;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.widget.ImageView;

import androidx.appcompat.app.AppCompatActivity;

import com.destintrainer.MainActivity;
import com.destintrainer.R;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class SplashActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        ImageView logo = findViewById(R.id.imgLogo);
        logo.setAlpha(0f);



        //Fade in del logo

        ObjectAnimator fadeIn = ObjectAnimator.ofFloat(logo, "alpha", 0f, 1f);
        fadeIn.setDuration(900);
        fadeIn.start();

        new Handler().postDelayed(() -> {


            //Fade out antes de navegar
            ObjectAnimator fadeOut = ObjectAnimator.ofFloat(logo, "alpha", 1f, 0f);
            fadeOut.setDuration(400);
            fadeOut.addListener(new AnimatorListenerAdapter() {
                @Override
                public void onAnimationEnd(Animator animation) {
                    FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
                    startActivity(new Intent(SplashActivity.this,
                            user != null ? MainActivity.class : LoginActivity.class));
                    finish();
                }
            });
            fadeOut.start();
        }, 1800);
    }
}