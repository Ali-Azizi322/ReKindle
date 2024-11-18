package com.example.rekindle;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.Toast;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;
import com.example.rekindle.MediaAdapter;
public class MediaFragment extends Fragment {

    private static final int PICK_MEDIA_REQUEST = 1; // Code for media picker
    private RecyclerView recyclerView;
    private MediaAdapter mediaAdapter;
    private List<MediaItem> mediaList = new ArrayList<>(); // List to hold media URIs

    public MediaFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View rootView = inflater.inflate(R.layout.fragment_media, container, false);

        // Initialize RecyclerView and set LayoutManager
        recyclerView = rootView.findViewById(R.id.mediaRecyclerView);
        recyclerView.setLayoutManager(new GridLayoutManager(getContext(), 3)); // 3 columns for media items
        mediaAdapter = new MediaAdapter(mediaList);
        recyclerView.setAdapter(mediaAdapter);

        // Set up upload button to open media picker
        Button uploadButton = rootView.findViewById(R.id.uploadButton);
        uploadButton.setOnClickListener(v -> openMediaPicker());

        return rootView;
    }

    private void openMediaPicker() {
        // Intent to pick images and videos from external storage
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        intent.setType("image/* video/*"); // Allows both images and videos
        startActivityForResult(intent, PICK_MEDIA_REQUEST); // Start activity for result
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == PICK_MEDIA_REQUEST && resultCode == getActivity().RESULT_OK) {
            if (data != null) {
                Uri mediaUri = data.getData(); // Get URI of selected media
                if (mediaUri != null) {
                    // Add selected media to the list
                    mediaList.add(new MediaItem(mediaUri.toString()));
                    mediaAdapter.notifyDataSetChanged(); // Notify adapter to refresh the view
                }
            }
        } else {
            Toast.makeText(getContext(), "Failed to pick media", Toast.LENGTH_SHORT).show();
        }
    }
}
