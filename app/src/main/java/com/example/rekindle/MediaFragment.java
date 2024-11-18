package com.example.rekindle;

import static android.app.Activity.RESULT_OK;

import android.content.Context;
import android.content.Intent;
import androidx.core.content.ContextCompat;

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

public class MediaFragment extends Fragment {

    private FragmentMediaBinding binding;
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
        binding = FragmentMediaBinding.inflate(inflater, container, false);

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
        if (requestCode == PICK_MEDIA_REQUEST && resultCode == RESULT_OK) {
            if (data != null) {
                Uri mediaUri = data.getData(); // Get URI of selected media
                if (mediaUri != null) {
                    // Add selected media to the list
                    mediaList.add(new MediaItem(mediaUri.toString()));
                    mediaAdapter.notifyDataSetChanged(); // Notify adapter to refresh the view
                    try {
                        addToCache(getRealPathFromURI(mediaUri, getContext()));
                    } catch (FileNotFoundException e) {
                        throw new RuntimeException(e);
                    }
                }
            }
        } else {
            Toast.makeText(getContext(), "Failed to pick media", Toast.LENGTH_SHORT).show();
        }
    }

    private void addToCache(String path) throws FileNotFoundException {
        File src = new File(path);
        String cachePath = Objects.requireNonNull(requireContext().getExternalCacheDir()).getAbsolutePath();
        int counter = 0;
        File des = new File(String.format("%s/media/media_%d", cachePath, counter));
        if(!des.exists()) {
            des.getParentFile().mkdir();
        }
        do {
            if(des.exists()) {
                counter++;
                des = new File(String.format("%s/media/media_%d", cachePath, counter));
            }
        } while (des.exists());

        InputStream in = new FileInputStream(src);
        try {
            OutputStream out = new FileOutputStream(des);
            try {
                // Transfer bytes from in to out
                byte[] buf = new byte[1024];
                int len;
                while ((len = in.read(buf)) > 0) {
                    out.write(buf, 0, len);
                }
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private String getRealPathFromURI(Uri uri, Context context) {
        Cursor returnCursor = context.getContentResolver().query(uri, null, null, null, null);
        int nameIndex =  Objects.requireNonNull(returnCursor).getColumnIndex(OpenableColumns.DISPLAY_NAME);
        int sizeIndex = returnCursor.getColumnIndex(OpenableColumns.SIZE);
        returnCursor.moveToFirst();
        String name = returnCursor.getString(nameIndex);
        String size = String.valueOf(returnCursor.getLong(sizeIndex));
        File file = new File(context.getFilesDir(), name);
        try {
            InputStream inputStream = context.getContentResolver().openInputStream(uri);
            OutputStream outputStream = new FileOutputStream(file);
            int read = 0;
            int maxBufferSize = 1 * 1024 * 1024;
            int bytesAvailable = inputStream.available();
            int bufferSize = Math.min(bytesAvailable, maxBufferSize);
            byte[] buffers = new byte[bufferSize];
            while ((read = inputStream.read(buffers)) != -1) {
                outputStream.write(buffers, 0, read);
            }
            inputStream.close();
            outputStream.close();

        } catch (FileNotFoundException e) {
            throw new RuntimeException(e);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        return file.getAbsolutePath();
    }
}
