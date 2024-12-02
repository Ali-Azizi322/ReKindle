package com.example.rekindle;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.RequiresApi;
import androidx.fragment.app.Fragment;

import com.example.rekindle.databinding.FragmentMetricsBinding;
import com.github.mikephil.charting.charts.LineChart;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.components.YAxis;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.data.LineData;
import com.github.mikephil.charting.data.LineDataSet;
import com.github.mikephil.charting.formatter.ValueFormatter;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.Task;
import com.google.android.gms.tasks.Tasks;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageMetadata;
import com.google.firebase.storage.StorageReference;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;

public class MetricsFragment extends Fragment {

    private StorageReference storageReference;
    private HashMap<String, SessionData> sessionDataMap;
    private FragmentMetricsBinding binding;

    @RequiresApi(api = Build.VERSION_CODES.UPSIDE_DOWN_CAKE)
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment

        binding = FragmentMetricsBinding.inflate(inflater, container, false);

        // Initialize UI components

        // Initialize Firebase Database reference
        storageReference = FirebaseStorage.getInstance().getReference();

        // Initialize session data map
        sessionDataMap = new HashMap<>();

        // Load sessions from Firebase
        loadSessionData();

        return binding.getRoot();
    }

    @RequiresApi(api = Build.VERSION_CODES.UPSIDE_DOWN_CAKE)
    private void loadSessionData() {
        // Fetch sessions data from Firebase
        StorageReference databaseReference = storageReference.child(Info.getInstance().getCurrentPatient().getName())
                        .child("sessions");

        List<Entry> chartEntries = new ArrayList<Entry>();
        databaseReference.listAll().onSuccessTask((listResult)-> {
            sessionDataMap.clear(); // Clear previous data
            List<Task<Entry>> getTasks = listResult.getItems()
                .stream()
                .map(item -> {

                    Task<Uri> downloadURLTask = item.getDownloadUrl();
                    Task<StorageMetadata> metadataTask = item.getMetadata();
                    return Tasks.whenAll(new Task[]{downloadURLTask, metadataTask})
                        .onSuccessTask( (x) -> {
                            String sessionId = item.getName().replace("_", " ");
                            sessionId = sessionId.substring(0, sessionId.length() - 4);
                            String[] sessionInfo = sessionId.split(" ");
                            SessionData sessionData = new SessionData();
                            StorageMetadata metadata = metadataTask.getResult();
                            sessionData.setFinalScore(Float.parseFloat(metadata.getCustomMetadata("score")));
                            sessionData.setTotalPrompts(Integer.parseInt(metadata.getCustomMetadata("token count")));
                            sessionData.setPromptsPerMin(Float.parseFloat(metadata.getCustomMetadata("tps")));
                            sessionData.setTotalWords(Integer.parseInt(metadata.getCustomMetadata("word count")));
                            sessionData.setWordsPerMin(Float.parseFloat(metadata.getCustomMetadata("wps")));

                            item.getBytes(1024*1024).addOnSuccessListener((bytes) -> {
                                sessionData.setTranscript(new String(bytes));
                            });

                            // Add session data to the map
                            sessionDataMap.put(sessionId, sessionData);
                             Entry entry = new Entry(0f,0f);
                            // Extract year and final score for LineChart
                            if (sessionData != null) {
                                Calendar cal = Calendar.getInstance();
                                cal.setTimeInMillis(metadata.getCreationTimeMillis());
                                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
                                String[] date = sdf.format(cal.getTime()).split("-");
                                int year = Integer.parseInt(date[0]);
                                int month = Integer.parseInt(date[1]);
                                int day = Integer.parseInt(date[2]);
                                int sessionNumber = Math.min(Integer.parseInt(sessionInfo[sessionInfo.length - 1])
                                        , 99);
                                entry.setX((year*1000000f + month*10000f + day*100f + sessionNumber) / 10000f);
                                entry.setY(sessionData.getFinalScore());
                                chartEntries.add(entry);
                            }

                            return Tasks.forResult(entry);
                        });
            }).toList();
            return Tasks.whenAll(getTasks);
        }).addOnSuccessListener( (x) -> {
            populateSpinner();

            // Update LineChart with extracted data
            updateLineChart(chartEntries);
        }).addOnFailureListener(new OnFailureListener() {
            @Override
            public void onFailure(@NonNull Exception e) {
                binding.timelineLabel.setText(e.toString());
            }
        });
    }

    private void populateSpinner() {
        // Populate the spinner with session IDs
        String[] sessionIds = sessionDataMap.keySet().toArray(new String[0]);

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                requireContext(),
                android.R.layout.simple_spinner_item,
                sessionIds
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        binding.sessionSpinner.setAdapter(adapter);

        // Set listener for spinner selection
        binding.sessionSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                String selectedSessionId = sessionIds[position];
                updateUI(selectedSessionId);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                // Handle no selection case
            }
        });
    }

    private void updateUI(String sessionId) {
        // Retrieve session data for the selected session
        SessionData selectedSession = sessionDataMap.get(sessionId);

        if (selectedSession != null) {
            // Update progress bars and final score value
            binding.wordsPerMinProgress.setProgress((int) selectedSession.getWordsPerMin());
            binding.totalWordsProgress.setProgress(selectedSession.getTotalWords());
            binding.wordsText.setText("words:" + selectedSession.getTotalWords());
            binding.promptsPerMinProgress.setProgress((int) selectedSession.getPromptsPerMin());
            binding.totalPromptsProgress.setProgress(selectedSession.getTotalPrompts());
            binding.promptsText.setText("tokens:" + selectedSession.getTotalWords());
            binding.finalScoreValue.setText(String.valueOf(selectedSession.getFinalScore()));

            binding.transcriptText.setText(selectedSession.getTranscript());
        }
    }

    private void updateLineChart(List<Entry> chartEntries) {
        // Sort entries by x-axis (year)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            chartEntries.sort((entry1, entry2) -> Float.compare(entry1.getX(), entry2.getX()));
        }

        // Create LineDataSet
        LineDataSet lineDataSet = new LineDataSet(chartEntries, "Scores by session");
        lineDataSet.setLineWidth(2f);
        lineDataSet.setCircleRadius(5f);
        lineDataSet.setColor(getResources().getColor(R.color.green_700));
        lineDataSet.setCircleColor(getResources().getColor(R.color.green_700));
        lineDataSet.setValueTextSize(10f);
        //lineChart.setVisibleXRangeMinimum();

        // Create LineData
        LineData lineData = new LineData(lineDataSet);

        // Configure x-axis and y-axis
        XAxis xAxis = binding.lineChart.getXAxis();
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        //binding.lineChart.setVisibleXRange(9999999999L,9999999999L);
        xAxis.setLabelCount(chartEntries.size(), true);
        xAxis.setValueFormatter(new MyValueFormatter());

        YAxis leftAxis = binding.lineChart.getAxisLeft();
        leftAxis.setGranularity(10f); // Set steps for y-axis (optional)

        YAxis rightAxis = binding.lineChart.getAxisRight();
        rightAxis.setEnabled(false); // Disable right y-axis

        binding.lineChart.getLegend().setEnabled(false);
        binding.lineChart.getDescription().setEnabled(false);

        // Set data and refresh the chart
        binding.lineChart.setData(lineData);
        binding.lineChart.invalidate(); // Refresh chart
    }

    // Inner class to represent session data structure
    public static class SessionData {
        private float wordsPerMin;
        private int totalWords;
        private float promptsPerMin;
        private int totalPrompts;
        private float finalScore;
        private String transcript;

        // Default constructor required for Firebase
        public SessionData() {}

        // Getters and setters
        public float getWordsPerMin() {
            return wordsPerMin;
        }

        public void setWordsPerMin(float wordsPerMin) {
            this.wordsPerMin = wordsPerMin;
        }

        public int getTotalWords() {
            return totalWords;
        }

        public void setTotalWords(int totalWords) {
            this.totalWords = totalWords;
        }

        public float getPromptsPerMin() {
            return promptsPerMin;
        }

        public void setPromptsPerMin(float promptsPerMin) {
            this.promptsPerMin = promptsPerMin;
        }

        public int getTotalPrompts() {
            return totalPrompts;
        }

        public void setTotalPrompts(int totalPrompts) {
            this.totalPrompts = totalPrompts;
        }

        public float getFinalScore() {
            return finalScore;
        }

        public void setFinalScore(float finalScore) {
            this.finalScore = finalScore;
        }

        public String getTranscript() {
            return transcript;
        }

        public void setTranscript(String transcript) {
            this.transcript = transcript;
        }
    }

    private class MyValueFormatter extends ValueFormatter {
        @Override
        public String getFormattedValue(float value) {
            value *= 10000;
            int year = (int) Math.floor(value / 1000000);
            int month = (int) Math.floor((value % 1000000) / 10000);
            int day = (int) Math.floor((value % 10000) / 100);
            int sessionNumber = (int) Math.floor(value % 100);

            return String.format("%4d-%2d-%2d-%2d", year, month, day, sessionNumber);
        }
    }
}
