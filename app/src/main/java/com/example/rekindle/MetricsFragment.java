package com.example.rekindle;

import android.os.Bundle;
import androidx.fragment.app.Fragment;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import com.github.mikephil.charting.charts.HorizontalBarChart;
import com.github.mikephil.charting.charts.LineChart;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.LineData;
import com.github.mikephil.charting.data.LineDataSet;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.data.BarEntry;
import java.util.ArrayList;

public class MetricsFragment extends Fragment {

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_metrics, container, false);

        // Declare and initialize the charts and text views as local variables
        LineChart lineChart = view.findViewById(R.id.line_chart);
        HorizontalBarChart wordsPerMinuteChart = view.findViewById(R.id.words_per_minute_chart);
        HorizontalBarChart totalWordsChart = view.findViewById(R.id.total_words_chart);
        HorizontalBarChart promptsPerMinuteChart = view.findViewById(R.id.prompts_per_minute_chart);
        HorizontalBarChart totalPromptsChart = view.findViewById(R.id.total_prompts_chart);
        TextView finalizedScoreText = view.findViewById(R.id.finalized_score_text);

        // Example session data for line chart (scores over time)
        ArrayList<Float> sessionScores = new ArrayList<>();
        sessionScores.add(12.5f);  // Example score
        sessionScores.add(14.0f);  // Example score
        sessionScores.add(13.0f);  // Example score
        sessionScores.add(15.5f);  // Example score
        sessionScores.add(16.0f);  // Example score

        // Update the LineChart with session scores
        updateLineChart(lineChart, sessionScores);

        // Example session data for words and prompts
        int wordsSpokenPerMinute = 50;
        int totalWordsSpoken = 1000;
        int promptsSpokenPerMinute = 20;
        int totalPromptsSpoken = 400;

        // Update the HorizontalBarCharts with these values
        updateHorizontalBarChart(wordsPerMinuteChart, 100, wordsSpokenPerMinute);
        updateHorizontalBarChart(totalWordsChart, 2000, totalWordsSpoken);
        updateHorizontalBarChart(promptsPerMinuteChart, 100, promptsSpokenPerMinute);
        updateHorizontalBarChart(totalPromptsChart, 1000, totalPromptsSpoken);


        // Calculate and display the finalized score
        int sessionLengthMinutes = 30; // Example session length
        float finalizedScore = calculateFinalizedScore(totalPromptsSpoken, totalWordsSpoken, sessionLengthMinutes);

        // Set the Finalized Score with the string resource
        finalizedScoreText.setText(getString(R.string.finalized_score_label, finalizedScore));

        return view;
    }

    // Update the LineChart with session scores
    private void updateLineChart(LineChart lineChart, ArrayList<Float> scores) {
        ArrayList<Entry> entries = new ArrayList<>();
        for (int i = 0; i < scores.size(); i++) {
            entries.add(new Entry(i, scores.get(i)));
        }

        LineDataSet dataSet = new LineDataSet(entries, "Session Scores");
        LineData lineData = new LineData(dataSet);
        lineChart.setData(lineData);
        lineChart.invalidate(); // Refresh the chart
    }

    // Update the Horizontal Bar Chart with a range and a value
    private void updateHorizontalBarChart(HorizontalBarChart chart, float maxValue, float currentValue) {
        // Create two BarEntries for the range (0, max) and the current value
        ArrayList<BarEntry> entries = new ArrayList<>();
        entries.add(new BarEntry(0f, 0f));  // Starting point (min is 0)
        entries.add(new BarEntry(0f, maxValue));  // Ending point (max)
        entries.add(new BarEntry(1f, currentValue)); // Current value

        // Set the data
        BarDataSet dataSet = new BarDataSet(entries, "Metric");
        BarData barData = new BarData(dataSet);
        chart.setData(barData);

        // Customize chart appearance (optional)
        chart.getXAxis().setEnabled(false);  // Disable X axis (only need Y)
        chart.getAxisLeft().setEnabled(false);  // Disable Y axis
        chart.getAxisRight().setEnabled(false);  // Disable Y axis
        chart.setFitBars(true);  // Fit the bars within the chart
        chart.invalidate(); // Refresh the chart
    }


    // Calculate finalized score
    private float calculateFinalizedScore(int k, int w, int m) {
        return (2 * k + w) / (30f * m);
    }
}