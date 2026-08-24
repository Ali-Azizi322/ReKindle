package com.example.rekindle;

import static android.app.Activity.RESULT_OK;

import android.content.Context;
import android.content.Intent;

import androidx.annotation.RequiresApi;
import androidx.core.content.ContextCompat;
import java.util.UUID;

import android.database.Cursor;
import android.media.MediaRecorder;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.MediaStore;
import android.provider.OpenableColumns;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.MediaController;
import android.widget.Toast;
import android.widget.VideoView;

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

import com.bumptech.glide.Glide;
import com.bumptech.glide.Priority;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.bumptech.glide.request.RequestOptions;
import com.example.rekindle.MediaAdapter;
import com.example.rekindle.MediaItem;

import com.example.rekindle.databinding.FragmentMediaBinding;

import com.google.android.gms.tasks.Task;
import com.google.android.gms.tasks.Tasks;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageMetadata;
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
    private List<MediaItem> mediaList = new ArrayList<MediaItem>();
    private FirebaseStorage firebaseStorage;
    private StorageReference storageReference;
    private DatabaseReference databaseReference;

    public MediaFragment() {
        // Required empty public constructor
    }

    @RequiresApi(api = Build.VERSION_CODES.UPSIDE_DOWN_CAKE)
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentMediaBinding.inflate(inflater, container, false);

        // Initialize Firebase
        firebaseStorage = FirebaseStorage.getInstance();
        storageReference = firebaseStorage.getReference();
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


    @RequiresApi(api = Build.VERSION_CODES.UPSIDE_DOWN_CAKE)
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

    @RequiresApi(api = Build.VERSION_CODES.UPSIDE_DOWN_CAKE)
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

    @RequiresApi(api = Build.VERSION_CODES.UPSIDE_DOWN_CAKE)
    private void saveMediaUrlToDatabase(String downloadUrl) {
        String mediaId = UUID.randomUUID().toString();

        // Get the name and keywords (from user input or default values)
        String name = "Sample Media Name"; // Replace with actual input from the user or other logic
        String keywords = "Sample Keywords"; // Replace with actual input from the user or other logic

        // Create a MediaItem with all three arguments
        MediaItem mediaItem = new MediaItem(name, keywords, downloadUrl, "image");

        // Save MediaItem to Firebase
        databaseReference.child("media").child(mediaId).setValue(mediaItem)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(getContext(), "Media URL saved successfully", Toast.LENGTH_SHORT).show();
                    fetchMediaFromDatabase();
                })
                .addOnFailureListener(e -> Toast.makeText(getContext(), "Failed to save media URL: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }

    @RequiresApi(api = Build.VERSION_CODES.UPSIDE_DOWN_CAKE)
    private void fetchMediaFromDatabase() {
        StorageReference mediaRef = storageReference.child(Info.getInstance().getCurrentPatient().getName())
                .child("media");
        Task<Void> task = mediaRef.listAll().onSuccessTask(listResult -> {
            List<Task<MediaItem>> getTasks = listResult.getItems()
                    .stream()
                    .map(item -> {
                        mediaList.clear();
                        Task<Uri> downloadURLTask = item.getDownloadUrl();
                        Task<StorageMetadata> metadataTask = item.getMetadata();
                        return Tasks.whenAll(new Task[]{downloadURLTask, metadataTask})
                            .onSuccessTask((x) -> {
                                MediaItem mediaItem = new MediaItem();
                                mediaItem.setMediaUri(downloadURLTask.getResult().toString());
                                mediaItem.setName(item.getName());
                                mediaItem.setKeywords(metadataTask.getResult()
                                        .getCustomMetadata("keywords"));
                                mediaItem.setMediaType(metadataTask.getResult()
                                        .getContentType());
                                mediaList.add(mediaItem);
                                return Tasks.forResult(mediaItem);
                            });
                    }).toList();
            return Tasks.whenAll(getTasks);
        });
        task.onSuccessTask( (i) -> {
            mediaAdapter.notifyDataSetChanged();
            return Tasks.forResult(1);
        } );
        //binding.uploadButton.setText(String.valueOf(mediaList.size()));
//        databaseReference.addValueEventListener(new ValueEventListener() {
//            @Override
//            public void onDataChange(@NonNull DataSnapshot snapshot) {
//                mediaList.clear();
//                for (DataSnapshot mediaSnapshot : snapshot.getChildren()) {
//                    MediaItem mediaItem = mediaSnapshot.getValue(MediaItem.class);
//                    if (mediaItem != null) {
//                        mediaList.add(mediaItem);
//                        binding.uploadButton.setText(mediaItem.getMediaUri());
//                        binding.uploadButton.setTextSize(5);
//                    }
//                }
//                mediaAdapter.notifyDataSetChanged();
//            }
//
//            @Override
//            public void onCancelled(@NonNull DatabaseError error) {
//                Toast.makeText(getContext(), "Failed to load media: " + error.getMessage(), Toast.LENGTH_SHORT).show();
//            }
//        });
    }
}