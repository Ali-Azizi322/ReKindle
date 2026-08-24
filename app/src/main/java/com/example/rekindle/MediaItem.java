package com.example.rekindle;

public class MediaItem {

    private String name;
    private String keywords;
    private String mediaUri;
    private String mediaType;

    // No-argument constructor required by Firebase
    public MediaItem() {
        // Default constructor
    }

    // Constructor to initialize all three fields
    public MediaItem(String name, String keywords, String mediaUri, String mediaType) {
        this.name = name;
        this.keywords = keywords;
        this.mediaUri = mediaUri;
        this.mediaType = mediaType;
    }
    public String getFileName() {
        return name; // Assuming the file name is stored in the 'name' field
    }
    // Getter and Setter methods for name
    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    // Getter and Setter methods for keywords
    public String getKeywords() {
        return keywords;
    }

    public void setKeywords(String keywords) {
        this.keywords = keywords;
    }

    // Getter and Setter methods for mediaUri
    public String getMediaUri() {
        return mediaUri;
    }

    public void setMediaUri(String mediaUri) {
        this.mediaUri = mediaUri;
    }

    public String getMediaType() {
        return mediaType;
    }

    public void setMediaType(String mediaType) {
        this.mediaType = mediaType;
    }
}
