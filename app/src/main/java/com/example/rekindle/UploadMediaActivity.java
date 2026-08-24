package com.example.rekindle;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.VideoView;
import android.widget.Toast;
import android.view.View;

import androidx.annotation.Nullable;

import com.example.rekindle.databinding.ActivityUploadMediaBinding;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageMetadata;
import com.google.firebase.storage.StorageReference;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.ValueEventListener;
import java.util.UUID;
import com.example.rekindle.MediaItem;
public class UploadMediaActivity extends Activity {

    private static final int PICK_MEDIA_REQUEST = 1; // Code for media picker
    private Uri mediaUri;
    private ActivityUploadMediaBinding binding;
    private FirebaseStorage firebaseStorage;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityUploadMediaBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Initialize Firebase
        firebaseStorage = FirebaseStorage.getInstance();

        // Initialize UI elements

        // Open media picker when user presses button
        binding.uploadButton.setOnClickListener(v -> {
            // Only open media picker if mediaUri is not set
            if (mediaUri == null) {
                openMediaPicker();
            } else {
                // If media is already selected, upload it
                uploadMediaToFirebase();
            }
        });
    }

    private void openMediaPicker() {
        // Intent to pick images and videos from external storage
        Intent intent = new Intent(Intent.ACTION_PICK, android.provider.MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        intent.setType("image/* video/*"); // Allows both images and videos
        startActivityForResult(intent, PICK_MEDIA_REQUEST); // Start activity for result
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == PICK_MEDIA_REQUEST && resultCode == RESULT_OK && data != null) {
            mediaUri = data.getData();

            if (mediaUri != null) {
                if (isImageUri(mediaUri)) {
                    binding.imageView.setVisibility(View.VISIBLE);
                    binding.videoView.setVisibility(View.GONE);
                    binding.imageView.setImageURI(mediaUri); // Display image
                } else {
                    binding.videoView.setVisibility(View.VISIBLE);
                    binding.imageView.setVisibility(View.GONE);
                    binding.videoView.setVideoURI(mediaUri); // Display video
                    binding.videoView.start();
                }
            }
        }
    }

    private boolean isImageUri(Uri uri) {
        // Check if the URI is an image
        String type = getContentResolver().getType(uri);
        return type != null && type.startsWith("image");
    }

    private void uploadMediaToFirebase() {
        // Get name and keywords from EditTexts
        String name = binding.editTextName.getText().toString().trim();
        String keywords = binding.editTextKeywords.getText().toString().trim();

        // Check if all fields are filled
        if (name.isEmpty() || keywords.isEmpty() || mediaUri == null) {
            Toast.makeText(this, "Please provide all the details", Toast.LENGTH_SHORT).show();
            return;
        }

        // Generate a unique file name for the uploaded media
        String fileName = UUID.randomUUID().toString();
        StorageReference mediaRef = firebaseStorage.getReference().child(Info.getInstance().getCurrentPatient().getName())
                .child("media/" + fileName);

        // Upload the media file to Firebase Storage
        mediaRef.putFile(mediaUri)
                .addOnSuccessListener(taskSnapshot -> {
                    // Get the download URL after the upload completes successfully
                    mediaRef.getDownloadUrl().addOnSuccessListener(uri -> {
                            })
                            .addOnFailureListener(e -> {
                                Toast.makeText(this, "Failed to get download URL: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                            });
                    StorageMetadata metadata = new StorageMetadata.Builder()
                            .setCustomMetadata("tokens", keywords).build();
                    mediaRef.updateMetadata(metadata);
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Upload failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    private void saveMediaToDatabase(String name, String keywords, String downloadUrl, String type) {
        // Create a media item object with name, keywords, and URL
//        MediaItem mediaItem = new MediaItem(name, keywords, downloadUrl, type);
//
//        // Save media item to Firebase Realtime Database (add your implementation here)
//        DatabaseReference databaseReference = FirebaseDatabase.getInstance().getReference("media");
//        String mediaId = databaseReference.push().getKey();
//        if (mediaId != null) {
//            databaseReference.child(mediaId).setValue(mediaItem)
//                    .addOnSuccessListener(aVoid -> {
//                        Toast.makeText(this, "Media uploaded successfully!", Toast.LENGTH_SHORT).show();
//                        finish(); // Finish activity and go back to the previous screen
//                    })
//                    .addOnFailureListener(e -> {
//                        Toast.makeText(this, "Failed to save media: " + e.getMessage(), Toast.LENGTH_SHORT).show();
//                    });
//        }
    }
}
