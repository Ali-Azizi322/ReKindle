package com.example.rekindle;

import static android.app.Activity.RESULT_OK;

import android.content.Context;
import android.content.Intent;
import androidx.core.content.ContextCompat;
import java.util.UUID;

import android.database.Cursor;
import android.media.MediaRecorder;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.provider.OpenableColumns;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.Toast;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.annotation.NonNull;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import com.example.rekindle.MediaAdapter;
import com.example.rekindle.MediaItem;

import com.example.rekindle.databinding.FragmentMediaBinding;

import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.ValueEventListener;


public class MediaFragment extends Fragment {
    private FragmentMediaBinding binding;
    private static final int PICK_MEDIA_REQUEST = 1;
    private RecyclerView recyclerView;
    private MediaAdapter mediaAdapter;
    private List<MediaItem> mediaList = new ArrayList<>();
    private FirebaseStorage firebaseStorage;
    private DatabaseReference databaseReference;

    public MediaFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentMediaBinding.inflate(inflater, container, false);

        // Initialize Firebase
        firebaseStorage = FirebaseStorage.getInstance();
        databaseReference = FirebaseDatabase.getInstance().getReference("media");

        // Initialize RecyclerView and set LayoutManager
        binding.mediaRecyclerView.setLayoutManager(new GridLayoutManager(getContext(), 3));
        mediaAdapter = new MediaAdapter(mediaList);
        binding.mediaRecyclerView.setAdapter(mediaAdapter);

        // Set up upload button to open media picker
        binding.uploadButton.setOnClickListener(v -> openMediaPicker());

        // Fetch media from database
        fetchMediaFromDatabase();

        return binding.getRoot();
    }

    private void openMediaPicker() {
        // Intent to open the UploadMediaActivity
        Intent intent = new Intent(getContext(), UploadMediaActivity.class);
        startActivity(intent);
    }


    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == PICK_MEDIA_REQUEST && resultCode == RESULT_OK && data != null) {
            Uri mediaUri = data.getData();
            if (mediaUri != null) {
                uploadMediaToFirebase(mediaUri);
            }
        } else {
            Toast.makeText(getContext(), "Failed to pick media", Toast.LENGTH_SHORT).show();
        }
    }

    private void uploadMediaToFirebase(Uri mediaUri) {
        String fileName = UUID.randomUUID().toString();
        StorageReference mediaRef = firebaseStorage.getReference().child("media/" + fileName);

        mediaRef.putFile(mediaUri)
                .addOnSuccessListener(taskSnapshot -> mediaRef.getDownloadUrl().addOnSuccessListener(uri -> {
                    String downloadUrl = uri.toString();
                    saveMediaUrlToDatabase(downloadUrl);
                    Toast.makeText(getContext(), "Upload successful!", Toast.LENGTH_SHORT).show();
                }))
                .addOnFailureListener(e -> Toast.makeText(getContext(), "Upload failed: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }

    private void saveMediaUrlToDatabase(String downloadUrl) {
        String mediaId = UUID.randomUUID().toString();

        // Get the name and keywords (from user input or default values)
        String name = "Sample Media Name"; // Replace with actual input from the user or other logic
        String keywords = "Sample Keywords"; // Replace with actual input from the user or other logic

        // Create a MediaItem with all three arguments
        MediaItem mediaItem = new MediaItem(name, keywords, downloadUrl);

        // Save MediaItem to Firebase
        databaseReference.child("media").child(mediaId).setValue(mediaItem)
                .addOnSuccessListener(aVoid -> Toast.makeText(getContext(), "Media URL saved successfully", Toast.LENGTH_SHORT).show())
                .addOnFailureListener(e -> Toast.makeText(getContext(), "Failed to save media URL: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }

    private void fetchMediaFromDatabase() {
        databaseReference.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                mediaList.clear();
                for (DataSnapshot mediaSnapshot : snapshot.getChildren()) {
                    MediaItem mediaItem = mediaSnapshot.getValue(MediaItem.class);
                    if (mediaItem != null) {
                        mediaList.add(mediaItem);
                    }
                }
                mediaAdapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(getContext(), "Failed to load media: " + error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}