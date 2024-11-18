package com.example.rekindle;

import androidx.lifecycle.ViewModel;
import java.util.ArrayList;
import java.util.List;
import com.example.rekindle.MediaItem;

public class MediaViewModel extends ViewModel {
    private List<MediaItem> mediaList = new ArrayList<>();

    public List<MediaItem> getMediaList() {
        return mediaList;
    }

    public void addMediaItem(MediaItem item) {
        mediaList.add(item);
    }
}
