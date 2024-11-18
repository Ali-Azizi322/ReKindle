package com.example.rekindle;

import android.annotation.SuppressLint;

import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.Nullable;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import android.Manifest;

import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.res.ColorStateList;
import android.graphics.PorterDuff;
import android.graphics.drawable.Drawable;
import android.media.MediaPlayer;
import android.media.MediaRecorder;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.provider.MediaStore;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowInsets;

import com.example.rekindle.databinding.ActivitySessionBinding;

import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;
import java.util.Objects;

/**
 * An example full-screen activity that shows and hides the system UI (i.e.
 * status bar and navigation/system bar) with user interaction.
 */
public class SessionActivity extends AppCompatActivity {
    private ActivitySessionBinding binding;
    private String path;
    private String filename;
    private File file;
    private MediaRecorder recorder;
    private boolean isGranted = false;
    private boolean isRecording = false;
    private boolean isPaused = false;
    ActivityResultLauncher<String> requestPermissionLauncher;
    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
         requestPermissionLauncher = registerForActivityResult(new ActivityResultContracts.RequestPermission(),
            b -> {
                SessionActivity.this.isGranted = b;
            });
        binding = ActivitySessionBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.recordButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if(isRecording){
                    if(isPaused) {
                        if(resumeRecording()) {
                            isPaused = false;
                            binding.recordButton.setImageTintList(ColorStateList.valueOf(getResources().getColor(R.color.white)));
                        }
                    }
                    else {
                        if(pauseRecording()) {
                            isPaused = true;
                            binding.recordButton.setImageTintList(ColorStateList.valueOf(getResources().getColor(R.color.black)));
                        }
                    }
                } else {
                    requestPermission();
                    if (isGranted) {
                        binding.recordButton.setImageTintList(ColorStateList.valueOf(getResources().getColor(R.color.white)));
                        startRecording();
                        isRecording = true;
                        isPaused = false;
                    }
                }
            }
        });

        binding.stopButton.setOnClickListener(v -> {
            if(isRecording) {
                stopRecording();
            }
            Intent i = new Intent(SessionActivity.this, SessionEndActivity.class);
            i.putExtra("filePath", file.getAbsolutePath());
            startActivity(i);

        });

        File mediaPath = new File (getExternalCacheDir().getAbsolutePath() + "/media");
        if(mediaPath.exists()) {
            File[] files = mediaPath.listFiles();

            if (files.length > 0) {
                binding.imageView.setImageDrawable(Drawable.createFromPath(files[0].getPath()));
            }

            if (files.length > 1) {
                binding.imageView4.setImageDrawable(Drawable.createFromPath(files[1].getPath()));
            }

            if (files.length > 2) {
                binding.imageView6.setImageDrawable(Drawable.createFromPath(files[2].getPath()));
            }
        }
    }

    private void requestPermission() {
        if(ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
        ) {
            isGranted = true;
        }
        else if (ActivityCompat.shouldShowRequestPermissionRationale(
                this,
                Manifest.permission.RECORD_AUDIO
        )) {
            requestPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO);
        }
        else {
            requestPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO);
        }
    }

    private void startRecording() {
        recorder = new MediaRecorder();

        String absolutePath = Objects.requireNonNull(getExternalCacheDir()).getAbsolutePath();
        path = String.format("%s/sessions",absolutePath);
        File pathCheck = new File(path);
        if(!(pathCheck.exists() && pathCheck.isDirectory())) {
            pathCheck.mkdir();
        }

        Calendar calendar = Calendar.getInstance();
        SimpleDateFormat format = new SimpleDateFormat("yyyy_MM_dd");
        String date = format.format(Calendar.getInstance().getTime());
        int counter = 1;
        do {
            String fileName = String.format("/session_%s_%d", date,counter);
            file = new File(String.format("%s%s.mp3",path,fileName));
            if(file.exists()) {
                counter++;
            }
        } while (file.exists());


        recorder.setAudioSource(MediaRecorder.AudioSource.MIC);
        recorder.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4);
        recorder.setAudioEncoder(MediaRecorder.AudioEncoder.AAC);
        recorder.setMaxDuration(58000);
        recorder.setOutputFile(file.getAbsolutePath());
        recorder.setOnInfoListener((mr, what, extra) -> {
            if(what == MediaRecorder.MEDIA_RECORDER_INFO_MAX_DURATION_REACHED) {
                isRecording = false;
                binding.stopButton.performClick();
            }
        });

        try{
            recorder.prepare();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        recorder.start();

    }

    private boolean pauseRecording() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            recorder.pause();
            return true;
        }
        else {
            return false;
        }
    }

    private boolean resumeRecording() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            recorder.resume();
            return true;
        }
        else {
            return false;
        }
    }

    private void stopRecording() {
        recorder.stop();
    }
}