package com.example.rekindle;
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
import androidx.fragment.app.Fragment;

import com.github.mikephil.charting.charts.LineChart;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.components.YAxis;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.data.LineData;
import com.github.mikephil.charting.data.LineDataSet;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class MetricsFragment extends Fragment {

    private Spinner session_spinner;
    private ProgressBar wordsPerMinProgress, totalWordsProgress, promptsPerMinProgress, totalPromptsProgress;
    private TextView finalScoreValue;
    private LineChart lineChart;
    private DatabaseReference databaseReference;
    private HashMap<String, SessionData> sessionDataMap;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_metrics, container, false);

        // Initialize UI components
        session_spinner = view.findViewById(R.id.session_spinner);
        wordsPerMinProgress = view.findViewById(R.id.words_per_min_progress);
        totalWordsProgress = view.findViewById(R.id.total_words_progress);
        promptsPerMinProgress = view.findViewById(R.id.prompts_per_min_progress);
        totalPromptsProgress = view.findViewById(R.id.total_prompts_progress);
        finalScoreValue = view.findViewById(R.id.final_score_value);
        lineChart = view.findViewById(R.id.line_chart);

        // Initialize Firebase Database reference
        databaseReference = FirebaseDatabase.getInstance().getReference("sessions");

        // Initialize session data map
        sessionDataMap = new HashMap<>();

        // Load sessions from Firebase
        loadSessionData();

        return view;
    }

    private void loadSessionData() {
        // Fetch sessions data from Firebase
        databaseReference.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                sessionDataMap.clear(); // Clear previous data
                List<Entry> chartEntries = new ArrayList<>(); // Data for LineChart

                for (DataSnapshot sessionSnapshot : snapshot.getChildren()) {
                    String sessionId = sessionSnapshot.getKey(); // Session key (e.g., "2024-11-30 / 17:20")
                    SessionData sessionData = sessionSnapshot.getValue(SessionData.class);

                    // Add session data to the map
                    sessionDataMap.put(sessionId, sessionData);

                    // Extract year and final score for LineChart
                    if (sessionData != null) {
                        String[] sessionDateParts = sessionId.split(" ")[0].split("-");
                        int year = Integer.parseInt(sessionDateParts[0]);
                        chartEntries.add(new Entry(year, sessionData.getFinalScore()));
                    }
                }

                // Populate spinner with session IDs
                populateSpinner();

                // Update LineChart with extracted data
                updateLineChart(chartEntries);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                // Handle database error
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
        session_spinner.setAdapter(adapter);

        // Set listener for spinner selection
        session_spinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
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
            wordsPerMinProgress.setProgress(selectedSession.getWordsPerMin());
            totalWordsProgress.setProgress(selectedSession.getTotalWords());
            promptsPerMinProgress.setProgress(selectedSession.getPromptsPerMin());
            totalPromptsProgress.setProgress(selectedSession.getTotalPrompts());
            finalScoreValue.setText(String.valueOf(selectedSession.getFinalScore()));
        }
    }

    private void updateLineChart(List<Entry> chartEntries) {
        // Sort entries by x-axis (year)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            chartEntries.sort((entry1, entry2) -> Float.compare(entry1.getX(), entry2.getX()));
        }

        // Create LineDataSet
        LineDataSet lineDataSet = new LineDataSet(chartEntries, "Scores by Year");
        lineDataSet.setLineWidth(2f);
        lineDataSet.setCircleRadius(5f);
        lineDataSet.setColor(getResources().getColor(R.color.green_700));
        lineDataSet.setCircleColor(getResources().getColor(R.color.green_700));
        lineDataSet.setValueTextSize(10f);

        // Create LineData
        LineData lineData = new LineData(lineDataSet);

        // Configure x-axis and y-axis
        XAxis xAxis = lineChart.getXAxis();
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setGranularity(1f); // Ensure only integer years are displayed
        xAxis.setLabelCount(chartEntries.size(), true);

        YAxis leftAxis = lineChart.getAxisLeft();
        leftAxis.setGranularity(10f); // Set steps for y-axis (optional)

        YAxis rightAxis = lineChart.getAxisRight();
        rightAxis.setEnabled(false); // Disable right y-axis

        // Set data and refresh the chart
        lineChart.setData(lineData);
        lineChart.invalidate(); // Refresh chart
    }

    // Inner class to represent session data structure
    public static class SessionData {
        private int wordsPerMin;
        private int totalWords;
        private int promptsPerMin;
        private int totalPrompts;
        private int finalScore;

        // Default constructor required for Firebase
        public SessionData() {}

        // Getters and setters
        public int getWordsPerMin() {
            return wordsPerMin;
        }

        public void setWordsPerMin(int wordsPerMin) {
            this.wordsPerMin = wordsPerMin;
        }

        public int getTotalWords() {
            return totalWords;
        }

        public void setTotalWords(int totalWords) {
            this.totalWords = totalWords;
        }

        public int getPromptsPerMin() {
            return promptsPerMin;
        }

        public void setPromptsPerMin(int promptsPerMin) {
            this.promptsPerMin = promptsPerMin;
        }

        public int getTotalPrompts() {
            return totalPrompts;
        }

        public void setTotalPrompts(int totalPrompts) {
            this.totalPrompts = totalPrompts;
        }

        public int getFinalScore() {
            return finalScore;
        }

        public void setFinalScore(int finalScore) {
            this.finalScore = finalScore;
        }
    }
}
