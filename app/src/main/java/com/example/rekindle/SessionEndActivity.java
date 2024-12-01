package com.example.rekindle;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.media.MediaMetadataRetriever;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.rekindle.databinding.ActivitySessionEndBinding;
import com.google.api.gax.core.FixedCredentialsProvider;
import com.google.api.gax.longrunning.OperationFuture;
import com.google.api.gax.longrunning.OperationTimedPollAlgorithm;
import com.google.api.gax.retrying.RetrySettings;
import com.google.api.gax.retrying.TimedRetryAlgorithm;
import com.google.auth.Credentials;
import com.google.auth.oauth2.GoogleCredentials;
import com.google.cloud.speech.v1.LongRunningRecognizeMetadata;
import com.google.cloud.speech.v1.LongRunningRecognizeRequest;
import com.google.cloud.speech.v1.LongRunningRecognizeResponse;
import com.google.cloud.speech.v1.RecognitionAudio;
import com.google.cloud.speech.v1.RecognitionConfig;
import com.google.cloud.speech.v1.RecognizeRequest;
import com.google.cloud.speech.v1.RecognizeResponse;
import com.google.cloud.speech.v1.SpeechClient;
import com.google.cloud.speech.v1.SpeechRecognitionResult;
import com.google.cloud.speech.v1.SpeechSettings;
import com.google.cloud.storage.Blob;
import com.google.cloud.storage.BlobId;
import com.google.cloud.storage.BlobInfo;
import com.google.cloud.storage.Storage;
import com.google.cloud.storage.StorageOptions;
import com.google.protobuf.ByteString;

import java.io.BufferedInputStream;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Paths;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.TimeUnit;

public class SessionEndActivity extends AppCompatActivity {

    private ActivitySessionEndBinding binding;
    private SpeechClient speechClient;
    private List<String> tokens = new ArrayList<String>();
    private int wordCount = 0;
    private int tokenCount = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivitySessionEndBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        Toast.makeText(this, "Evaluating results...", Toast.LENGTH_SHORT).show();
        initializeClient();
        String filePath = "";
        MediaMetadataRetriever retriever = new MediaMetadataRetriever();
        Long duration = 0L;
        Bundle extras = getIntent().getExtras();
        if (extras != null) {
            filePath = extras.getString("filePath");
        }
        if (filePath != "") {
            for (File file : new File(filePath).listFiles()) {
                retriever.setDataSource(file.getAbsolutePath());
                String timeString = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION);
                duration += Long.parseLong(timeString) / 1000;
            }
            transcribeRecording(filePath);
        }

        tokens.add("hello"); tokens.add("how");

        File transcription = new File(filePath + ".txt");
        if (!transcription.exists()) {
            wordCount = -1;
            tokenCount = -1;
        } else {
            try {
                FileReader reader = new FileReader(transcription);
                BufferedReader buf = new BufferedReader(reader);
                String line = buf.readLine();
                wordCount = 0;
                tokenCount = 0;
                while (line != null) {
                    String[] words = line.split("\\s+");
                    wordCount += words.length;
                    for (String word : words) {
                        if (tokens.contains(word.toLowerCase())) {
                            tokenCount++;
                        }
                    }
                    line = buf.readLine();
                }

            } catch (FileNotFoundException e) {
                throw new RuntimeException(e);
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }
        setFinalScore(wordCount, tokenCount, duration);

        binding.continueButton.setOnClickListener((View v) -> {
            Intent i = new Intent(SessionEndActivity.this, MainActivity.class);
            startActivity(i);
        });
    }

    private void setFinalScore(int wordCount, int tokenCount, Long duration) {
        binding.wordCount.setText(String.format("Word Count: %d", wordCount));
        binding.tokenCount.setText(String.format("Token Count: %d", tokenCount));
        binding.duration.setText(String.format("%02d:%02d:%02d",
                TimeUnit.SECONDS.toHours(duration),
                TimeUnit.SECONDS.toMinutes(duration) -
                        TimeUnit.HOURS.toMinutes(TimeUnit.SECONDS.toHours(duration)), // The change is in this line
                TimeUnit.SECONDS.toSeconds(duration) -
                        TimeUnit.MINUTES.toSeconds(TimeUnit.SECONDS.toMinutes(duration))));
        float score = 0;
        float WPS = 0;
        float TPS = 0;
        try {
            score = Math.min((2 * tokenCount + wordCount) / (30f * (duration.floatValue() / 60f)), 10);
            WPS = wordCount / (duration.floatValue() / 60f);
            TPS = tokenCount / (duration.floatValue() / 60f);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        binding.wordsPerMinute.setText("Words / minute: " + WPS);
        binding.tokensPerMinute.setText("Tokens / minute: " + TPS);
    }

    private void initializeClient() {
        try {
            GoogleCredentials credentials = GoogleCredentials.fromStream(getResources().openRawResource(R.raw.credentials));
            FixedCredentialsProvider credentialsProvider = FixedCredentialsProvider.create(credentials);
            speechClient = SpeechClient.create(SpeechSettings.newBuilder().setCredentialsProvider(credentialsProvider).build());
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    //code here was modified from tutorial by Android in Flow https://github.com/satyendrababu/SpeechToTextUsingGoogleCloudAPI
    private void transcribeRecording(String filePath) {
        File file = new File(filePath);
        File output = new File(filePath + ".txt");
        FileOutputStream writer = null;
        try {
            if (!output.exists()) {
                output.getParentFile().mkdir();
            }
            writer = new FileOutputStream(output);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        List<ByteString> datas = new ArrayList<ByteString>();
        for (File item : file.listFiles()) {
            int size = (int) item.length();
            byte[] bytes = new byte[size];
            try {
                BufferedInputStream buf = new BufferedInputStream(new FileInputStream(item));
                buf.read(bytes, 0, bytes.length);
                buf.close();
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
            datas.add(ByteString.copyFrom(bytes));
            item.delete();
        }
        try {
            for (ByteString data : datas) {
                RecognizeRequest req = RecognizeRequest.newBuilder().
                        setConfig(
                                RecognitionConfig.newBuilder()
                                        .setEncoding(RecognitionConfig.AudioEncoding.AMR_WB)
                                        .setLanguageCode("en-us")
                                        .setSampleRateHertz(16000)
                                        .build()
                        )
                        .setAudio(
                                RecognitionAudio.newBuilder()
                                        .setContent(data)
                                        .build()
                        ).build();
                RecognizeResponse response = speechClient.recognize(req);
                for (SpeechRecognitionResult result : response.getResultsList()) {
                    String transcript = result.getAlternatives(0).getTranscript();
                    binding.transcriptText.setText(binding.transcriptText.getText() +" "+ transcript);
                    writer.write(transcript.getBytes());
                    writer.write(" ".getBytes());
                }
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        try {
            writer.close();
            file.delete();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

}