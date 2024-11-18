package com.example.rekindle;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.rekindle.databinding.ActivitySessionEndBinding;
import com.google.api.gax.core.FixedCredentialsProvider;
import com.google.auth.oauth2.GoogleCredentials;
import com.google.cloud.speech.v1.RecognitionAudio;
import com.google.cloud.speech.v1.RecognitionConfig;
import com.google.cloud.speech.v1.RecognizeRequest;
import com.google.cloud.speech.v1.RecognizeResponse;
import com.google.cloud.speech.v1.SpeechClient;
import com.google.cloud.speech.v1.SpeechRecognitionResult;
import com.google.cloud.speech.v1.SpeechSettings;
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

public class SessionEndActivity extends AppCompatActivity {

    private ActivitySessionEndBinding binding;
    private SpeechClient speechClient;
    private Thread recordingThread;
    private int wordCount = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivitySessionEndBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        initializeClient();
        String filePath = "";
        Bundle extras = getIntent().getExtras();
        if(extras != null) {
            filePath = extras.getString("filePath");
        }
        if (filePath != ""){
            transcribeRecording(filePath);
        }
        File transcription = new File(filePath.substring(0,filePath.length()-4) + ".txt");
        if(!transcription.exists()) {
            wordCount = -1;
        }

        else{
            try {
                FileReader reader = new FileReader(transcription);
                BufferedReader buf = new BufferedReader(reader);
                String line = buf.readLine();
                wordCount = 0;
                while(line != null){
                    wordCount += line.split("\\s+").length;
                    line = buf.readLine();
                }

            } catch (FileNotFoundException e) {
                throw new RuntimeException(e);
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }

        binding.wordCount.setText(String.format("Word Count: %d", wordCount));

        binding.continueButton.setOnClickListener((View v) -> {
            Intent i = new Intent(SessionEndActivity.this, MainActivity.class);
            startActivity(i);
        });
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
        File output = new File(filePath.substring(0,filePath.length() - 4) + ".txt");
        FileOutputStream writer = null;
        try {
            if (!output.exists()) {
                output.getParentFile().mkdir();
            }
            writer = new FileOutputStream(output);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        int size = (int) file.length();
        byte[] bytes = new byte[size];
        try {
            BufferedInputStream buf = new BufferedInputStream(new FileInputStream(file));
            buf.read(bytes, 0, bytes.length);
            buf.close();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        ByteString data = ByteString.copyFrom(bytes);
        try {
            FileOutputStream finalWriter = writer;
            recordingThread = new Thread(new Runnable() {
                @Override
                public void run() {
                    try {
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
                            finalWriter.write(transcript.getBytes());
                        }
                    } catch (Exception e) {
                        binding.wordCount.setText(e.toString());
                    }
                }
            });
            recordingThread.start();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        try{
            writer.close();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

//    private RecognizeRequest createRecognizeRequestFromVoice(ByteString audioData) {
//        RecognitionAudio audioBytes = RecognitionAudio.newBuilder().setContent(audioData).build();
//        RecognitionConfig config = RecognitionConfig.newBuilder()
//                .setEncoding(RecognitionConfig.AudioEncoding.AMR_WB)
//                .setSampleRateHertz(16000)
//                .setLanguageCode("en-US")
//                .build();
//        RecognizeRequest req = RecognizeRequest.newBuilder()
//                .setConfig(config)
//                .setAudio(audioBytes)
//                .build();
//        if(req == null) {
//            binding.wordCount.setTextColor(getResources().getColor(R.color.green_700));
//        }
//        return req;
//    }
}