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
import com.example.rekindle.databinding.FragmentMediaBinding;

import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;


public class MediaFragment extends Fragment {

    private FragmentMediaBinding binding;
    private static final int PICK_MEDIA_REQUEST = 1; // Code for media picker
    private RecyclerView recyclerView;
    private MediaAdapter mediaAdapter;
    private List<MediaItem> mediaList = new ArrayList<>(); // List to hold media URIs
    private FirebaseStorage firebaseStorage;
    private DatabaseReference databaseReference;
    public MediaFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        binding = FragmentMediaBinding.inflate(inflater, container, false);

        // Initialize Firebase
        firebaseStorage = FirebaseStorage.getInstance();
        databaseReference = FirebaseDatabase.getInstance().getReference("media");

        // Initialize RecyclerView and set LayoutManager
        binding.mediaRecyclerView.setLayoutManager(new GridLayoutManager(getContext(), 3)); // 3 columns for media items
        mediaAdapter = new MediaAdapter(mediaList);
        binding.mediaRecyclerView.setAdapter(mediaAdapter);

        // Set up upload button to open media picker
        binding.uploadButton.setOnClickListener(v -> openMediaPicker());

        return binding.getRoot();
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
        // Generate a unique file name for the uploaded media
        String fileName = UUID.randomUUID().toString();
        StorageReference mediaRef = FirebaseStorage.getInstance().getReference().child("media/" + fileName);

        // Upload the media file to Firebase Storage
        mediaRef.putFile(mediaUri)
                .addOnSuccessListener(taskSnapshot -> {
                    // Get the download URL after the upload completes successfully
                    mediaRef.getDownloadUrl().addOnSuccessListener(uri -> {
                                // Successfully retrieved the download URL
                                String downloadUrl = uri.toString();
                                saveMediaUrlToDatabase(downloadUrl);
                                // Optional: Show a success message
                                Toast.makeText(getContext(), "Upload successful!", Toast.LENGTH_SHORT).show();
                            })
                            .addOnFailureListener(e -> {
                                // Handle failure in getting the download URL
                                Toast.makeText(getContext(), "Failed to get download URL: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                            });
                })
                .addOnFailureListener(e -> {
                    // Handle failure in uploading the file
                    Toast.makeText(getContext(), "Upload failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }


    private void saveMediaToDatabase(String downloadUrl) {
        String mediaId = databaseReference.push().getKey();
        if (mediaId != null) {
            databaseReference.child(mediaId).setValue(downloadUrl)
                    .addOnSuccessListener(aVoid -> Toast.makeText(getContext(), "Media saved to database!", Toast.LENGTH_SHORT).show())
                    .addOnFailureListener(e -> Toast.makeText(getContext(), "Database error: " + e.getMessage(), Toast.LENGTH_SHORT).show());
        }
    }
    private void saveMediaUrlToDatabase(String downloadUrl) {
        // Get a reference to your Firebase Realtime Database
        DatabaseReference database = FirebaseDatabase.getInstance().getReference();

        // Generate a unique ID for each media item (this could be the same UUID or other identifier)
        String mediaId = UUID.randomUUID().toString();

        // Create a new media item object or a map (you can also use a model class)
        MediaItem mediaItem = new MediaItem(downloadUrl);  // Assuming MediaItem has a constructor for downloadUrl

        // Save the media item to the "media" node in Firebase Realtime Database
        database.child("media").child(mediaId).setValue(mediaItem)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(getContext(), "Media URL saved successfully", Toast.LENGTH_SHORT).show();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(getContext(), "Failed to save media URL: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }
    private String getFileName(Uri uri) {
        Cursor cursor = getContext().getContentResolver().query(uri, null, null, null, null);
        int nameIndex = Objects.requireNonNull(cursor).getColumnIndex(OpenableColumns.DISPLAY_NAME);
        cursor.moveToFirst();
        String fileName = cursor.getString(nameIndex);
        cursor.close();
        return fileName;
    }
}
