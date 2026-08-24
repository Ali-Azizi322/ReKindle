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
import com.google.api.gax.core.CredentialsProvider;
import com.google.api.gax.core.FixedCredentialsProvider;
import com.google.auth.oauth2.GoogleCredentials;
import com.google.cloud.speech.v1.RecognitionAudio;
import com.google.cloud.speech.v1.RecognitionConfig;
import com.google.cloud.speech.v1.RecognizeRequest;
import com.google.cloud.speech.v1.RecognizeResponse;
import com.google.cloud.speech.v1.SpeechClient;
import com.google.cloud.speech.v1.SpeechRecognitionResult;
import com.google.cloud.speech.v1.SpeechSettings;
import com.google.firebase.Firebase;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageMetadata;
import com.google.firebase.storage.StorageReference;
import com.google.protobuf.ByteString;

import java.io.BufferedInputStream;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

public class SessionEndActivity extends AppCompatActivity {

    private ActivitySessionEndBinding binding;
    private SpeechClient speechClient;
    private List<String> tokens = new ArrayList<String>();
    private int wordCount = 0;
    private int tokenCount = 0;
    private float score = 0;
    private float WPS = 0;
    private float TPS = 0;
    private Long duration = 0L;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivitySessionEndBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        Toast.makeText(this, "Evaluating results...", Toast.LENGTH_SHORT).show();
        try {
            initializeClient();
        } catch (Exception e) {
            binding.transcriptText.setText(e.toString());
        }
        MediaMetadataRetriever retriever = new MediaMetadataRetriever();
        Bundle extras = getIntent().getExtras();
        String filePath = "";
        try {
            if (extras != null) {
                filePath = extras.getString("filePath");
                for (String token : extras.getStringArray("tokens")) {
                    tokens.add(token);
                }
            }
            if (filePath != "") {
                for (File file : new File(filePath).listFiles()) {
                    retriever.setDataSource(file.getAbsolutePath());
                    String timeString = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION);
                    duration += Long.parseLong(timeString) / 1000;
                }
                transcribeRecording(filePath);
            }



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

                    setFinalScore(wordCount, tokenCount, duration);
                    uploadTranscript(transcription);

                } catch (FileNotFoundException e) {
                    throw new RuntimeException(e);
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
            }
        } catch (Exception e) {
            binding.wordCount.setText(e.toString());
        }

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
        score = 0;
        WPS = 0;
        TPS = 0;
        try {
            score = Math.min((2 * tokenCount + wordCount) / (30f * (duration.floatValue() / 60f)), 10);
            WPS = wordCount / (duration.floatValue() / 60f);
            TPS = tokenCount / (duration.floatValue() / 60f);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        binding.wordsPerMinute.setText("Words / minute: " + WPS);
        binding.tokensPerMinute.setText("Tokens / minute: " + TPS);
        binding.scoreBar.setProgress((int) (score*10));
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
            //item.delete();
        }
        try {
            for (ByteString data : datas) {
                RecognitionConfig config = RecognitionConfig.newBuilder()
                        .setEncoding(RecognitionConfig.AudioEncoding.AMR_WB)
                        .setLanguageCode("en-us")
                        .setSampleRateHertz(16000)
                        .build();
                RecognitionAudio audio = RecognitionAudio.newBuilder()
                        .setContent(data).build();

                RecognizeRequest req = RecognizeRequest.newBuilder().
                        setConfig(
                                config
                        )
                        .setAudio(
                                audio
                        ).build();
                RecognizeResponse response = speechClient.recognize(req);
                for (SpeechRecognitionResult result : response.getResultsList()) {
                    String transcript = result.getAlternatives(0).getTranscript();
                    binding.transcriptText.setText(binding.transcriptText.getText() +" "+ transcript);
                    writer.write(transcript.getBytes());
                    writer.write(" ".getBytes());
                }
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        try {
            writer.close();
            //file.delete();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private void uploadTranscript(File transcript){
        // Generate a unique file name for the uploaded media

        try {
            StorageReference mediaRef = FirebaseStorage.getInstance().getReference().child(Info.getInstance().getCurrentPatient().getName())
                    .child("sessions/" + transcript.getName());

            // Upload the media file to Firebase Storage
            mediaRef.putFile(Uri.fromFile(transcript))
                    .addOnSuccessListener(taskSnapshot -> {
                        // Get the download URL after the upload completes successfully
                        mediaRef.getDownloadUrl().addOnSuccessListener(uri -> {
                                    String downloadUrl = uri.toString();
                                    StorageMetadata data = new StorageMetadata.Builder()
                                            .setCustomMetadata("word count", String.valueOf(wordCount))
                                            .setCustomMetadata("token count", String.valueOf(tokenCount))
                                            .setCustomMetadata("wps", String.valueOf(WPS))
                                            .setCustomMetadata("score", String.valueOf(score))
                                            .setCustomMetadata("tps", String.valueOf(TPS)).build();
                                    mediaRef.updateMetadata(data);
                                })
                                .addOnFailureListener(e -> {
                                    Toast.makeText(this, "Failed to get download URL: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                                });
                    })
                    .addOnFailureListener(e -> {
                        Toast.makeText(this, "Upload failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    });
        } catch (Exception e) {
            binding.wordCount.setText(e.toString());
        }
    }
}