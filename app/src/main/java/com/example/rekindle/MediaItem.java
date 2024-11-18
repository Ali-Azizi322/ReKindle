package com.example.rekindle;

public class MediaItem {
    private String mediaUri;

    public MediaItem(String mediaUri) {
        this.mediaUri = mediaUri;
    }

    public String getMediaUri() {
        return mediaUri;
    }

    public void setMediaUri(String mediaUri) {
        this.mediaUri = mediaUri;
    }
}
