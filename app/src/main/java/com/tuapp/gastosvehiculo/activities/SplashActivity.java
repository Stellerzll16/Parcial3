package com.tuapp.gastosvehiculo.activities;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.tuapp.gastosvehiculo.R;

public class SplashActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        TextView tvNombre = findViewById(R.id.tv_app_name);
        TextView tvSlogan = findViewById(R.id.tv_slogan);
        ImageView ivIcon  = findViewById(R.id.iv_icon);

        Animation fadeIn  = AnimationUtils.loadAnimation(this, R.anim.fade_in);
        Animation slideUp = AnimationUtils.loadAnimation(this, R.anim.slide_up);

        ivIcon.startAnimation(fadeIn);
        tvNombre.startAnimation(slideUp);
        tvSlogan.startAnimation(slideUp);

        new Handler().postDelayed(() -> {
            Intent intent = new Intent(SplashActivity.this, MainActivity.class);
            startActivity(intent);
            overridePendingTransition(R.anim.fade_in, android.R.anim.fade_out);
            finish();
        }, 2000);
    }
}