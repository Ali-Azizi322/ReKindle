package com.example.rekindle;

import android.annotation.SuppressLint;

import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;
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
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.provider.MediaStore;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.view.WindowInsets;
import android.webkit.MimeTypeMap;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.MediaController;
import android.widget.Toast;
import android.widget.VideoView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.Priority;
import com.bumptech.glide.load.DataSource;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.bumptech.glide.load.engine.GlideException;
import com.bumptech.glide.request.RequestListener;
import com.bumptech.glide.request.RequestOptions;
import com.bumptech.glide.request.target.Target;
import com.example.rekindle.databinding.ActivitySessionBinding;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.android.gms.tasks.Tasks;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.ListResult;
import com.google.firebase.storage.StorageMetadata;
import com.google.firebase.storage.StorageReference;

import androidx.appcompat.widget.Toolbar;

import java.io.File;
import java.io.IOException;
import java.net.URLConnection;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.List;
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
    private StorageReference storage;
    ActivityResultLauncher<String> requestPermissionLauncher;

    @RequiresApi(api = Build.VERSION_CODES.UPSIDE_DOWN_CAKE)
    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestPermissionLauncher = registerForActivityResult(new ActivityResultContracts.RequestPermission(),
                b -> {
                    SessionActivity.this.isGranted = b;
                });

        storage = FirebaseStorage.getInstance().getReference();
        binding = ActivitySessionBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        Toolbar toolbar = findViewById(R.id.toolbar);
        if (toolbar != null) {
            setSupportActionBar(toolbar);
            getSupportActionBar().setTitle("Press record to start");
        }

        getSupportActionBar().setTitle("Press record to start");

        binding.recordButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if(isRecording){
                    if(isPaused) {
                        if(resumeRecording()) {
                            isPaused = false;
                            binding.recordButton.setImageTintList(ColorStateList.valueOf(getResources().getColor(R.color.white)));
                            getSupportActionBar().setTitle("Recording");
                        }
                    }
                    else {
                        if(pauseRecording()) {
                            isPaused = true;
                            binding.recordButton.setImageTintList(ColorStateList.valueOf(getResources().getColor(R.color.black)));
                            getSupportActionBar().setTitle("Paused");
                        }
                    }
                } else {
                    requestPermission();
                    if (isGranted) {
                        binding.recordButton.setImageTintList(ColorStateList.valueOf(getResources().getColor(R.color.white)));
                        startRecording();
                        isRecording = true;
                        isPaused = false;
                        getSupportActionBar().setTitle("Recording");
                    }
                }
            }
        });

        binding.stopButton.setOnClickListener(v -> {
            if(isRecording) {
                stopRecording();
                Intent i = new Intent(SessionActivity.this, SessionEndActivity.class);
                i.putExtra("filePath", file.getAbsolutePath());
                startActivity(i);
            }
            else {
                Toast.makeText(this, "Session cannot end without recording", Toast.LENGTH_SHORT)
                        .show();
            }

        });


        setMedia();
    }

    @RequiresApi(api = Build.VERSION_CODES.UPSIDE_DOWN_CAKE)
    private void setMedia() {
        StorageReference mediaRef = storage.child("media");
        mediaRef.listAll().onSuccessTask(listResult -> {
            List<Task<View>> getTasks = listResult.getItems()
                    .stream()
                    .map(item -> {
                        Task<Uri> downloadURLTask = item.getDownloadUrl();
                        Task<StorageMetadata> metadataTask = item.getMetadata();

                        return Tasks.whenAll(new Task[]{downloadURLTask, metadataTask})
                                .onSuccessTask((x) -> {
                                    if(metadataTask.getResult().getContentType().startsWith("image")) {
                                        ImageView view = new ImageView(SessionActivity.this);
                                        view.setLayoutParams(binding.imageView.getLayoutParams());
                                        RequestOptions requestOption = new RequestOptions()
                                                .placeholder(R.drawable.baseline_account_box_24)
                                                .error(R.drawable.baseline_add_24)
                                                .diskCacheStrategy(DiskCacheStrategy.ALL)
                                                .priority(Priority.HIGH)
                                                .dontAnimate()
                                                .dontTransform();

                                        try {
                                            Glide
                                                    .with(SessionActivity.this)
                                                    .load(downloadURLTask.getResult())
                                                    .apply(requestOption)
                                                    .thumbnail(0.1f)
                                                    .into(view);
                                            binding.mediaHolder.addView(view);
                                        } catch (Exception e) {
                                            binding.textView.setText(e.toString());
                                        }
                                        return Tasks.forResult(view.getRootView());
                                    }
                                    if(metadataTask.getResult().getContentType().startsWith("video")) {
                                        VideoView view = new VideoView(SessionActivity.this);
                                        view.setLayoutParams(binding.imageView.getLayoutParams());
                                        view.setVideoURI(downloadURLTask.getResult());

                                        MediaController mc = new MediaController(SessionActivity.this);
                                        view.setMediaController(mc);
                                        mc.setMediaPlayer(view);
                                        view.setOnPreparedListener( (mp) -> {
                                            mp.setOnVideoSizeChangedListener( (mp2, width, height) -> {
                                                mc.setAnchorView(view);
                                            } );

                                        } );
                                        binding.scrollView.getViewTreeObserver().addOnScrollChangedListener(
                                                () -> mc.hide());
                                        view.start();
                                        binding.mediaHolder.addView(view);
                                        return Tasks.forResult(view.getRootView());
                                    } else {
                                        return Tasks.forResult(new View(SessionActivity.this));
                                    }
                                });
                    }).toList();

            return Tasks.whenAllSuccess(getTasks);
        });
    }

    private void getTokens() {
        StorageReference tokenRef = storage.child("media/meta");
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
            file = new File(String.format("%s%s.awb",path,fileName));
            if(file.exists()) {
                counter++;
            }
        } while (file.exists());


        recorder.setAudioSource(MediaRecorder.AudioSource.MIC);
        recorder.setOutputFormat(MediaRecorder.OutputFormat.AMR_WB);
        recorder.setAudioEncoder(MediaRecorder.AudioEncoder.AMR_WB);
        recorder.setAudioSamplingRate(16000);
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