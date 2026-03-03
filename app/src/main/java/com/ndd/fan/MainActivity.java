package com.ndd.fan;

import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.view.View;
import android.view.animation.LinearInterpolator;
import android.widget.ImageView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import club.cred.neopop.PopFrameLayout;

public class MainActivity extends AppCompatActivity {

    private ImageView fanBlade;
    private ObjectAnimator fanAnimator;
    private MediaPlayer mediaPlayer;
    private MediaPlayer clickPlayer;
    private PopFrameLayout selectedButton = null;
    PopFrameLayout firstButton;
    PopFrameLayout secondButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        addViews();
    }

    private void addViews() {
        fanBlade = findViewById(R.id.fanBlade);
        firstButton = findViewById(R.id.first_button);
        secondButton = findViewById(R.id.second_button);

        fanAnimator = ObjectAnimator.ofFloat(fanBlade, "rotation", 0f, 360f);
        fanAnimator.setDuration(1000);
        fanAnimator.setRepeatCount(ValueAnimator.INFINITE);
        fanAnimator.setInterpolator(new LinearInterpolator());
    }

    public void handlePower(View view) {
        PopFrameLayout button = (PopFrameLayout) view;
        if (button == selectedButton) return;

        if (selectedButton != null) {
            selectedButton.setAlpha(1f);
        }

        button.setAlpha(0.6f);
        selectedButton = button;
        playClick(R.raw.minecraft_click_cropped);

        if (button.equals(firstButton)) {
            fanAnimator.setDuration(1200);
            playSound(R.raw.an_do_mixi, 0.8f);
        } else if (button.equals(secondButton)) {
            fanAnimator.setDuration(600);
            playSound(R.raw.an_do_mixi, 1.5f);
        }

        if (!fanAnimator.isRunning()) {
            fanAnimator.start();
        }
    }

    public void handleOff(View view) {
        if (selectedButton != null) {
            selectedButton.setAlpha(1f);
        }
        playClick(R.raw.classic_hurt);
        selectedButton = null;
        fanAnimator.cancel();
        fanBlade.setRotation(0f);
        stopSound();
    }

    private void playClick(int soundResId) {
        if (clickPlayer != null) {
            clickPlayer.release();
            clickPlayer = null;
        }
        clickPlayer = MediaPlayer.create(this, soundResId);
        clickPlayer.setLooping(false);

        clickPlayer.setOnCompletionListener(mp -> {
            mp.release();
            clickPlayer = null;
        });

        clickPlayer.start();
    }

    private void playSound(int soundResId, float speed) {
        if (mediaPlayer != null)
            mediaPlayer.release();

        mediaPlayer = MediaPlayer.create(this, soundResId);
        mediaPlayer.setLooping(true);
        mediaPlayer.setPlaybackParams(
                mediaPlayer.getPlaybackParams().setSpeed(speed)
        );
        mediaPlayer.start();
    }

    private void stopSound() {
        if (mediaPlayer != null) {
            try {
                if (mediaPlayer.isPlaying())
                    mediaPlayer.stop();
            } catch (IllegalStateException ex) {
                ex.printStackTrace();
            }
            mediaPlayer.release();
            mediaPlayer = null;
        }
    }
}