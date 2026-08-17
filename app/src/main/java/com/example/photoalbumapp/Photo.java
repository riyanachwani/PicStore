package com.example.photoalbumapp;

import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.Index;
import androidx.room.PrimaryKey;
import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

@Entity(tableName = "photos", indices = {@Index(value = "apiId", unique = true)})
public class Photo {

    @PrimaryKey(autoGenerate = true)
    @Expose(serialize = false, deserialize = false)  // 🚀 Ensures Room's ID is ignored by Gson
    private int localId;  // Local database ID (does not conflict with API)

    @SerializedName("id")  // ✅ Correctly maps API JSON "id"
    private String apiId;

    @SerializedName("author")
    private String author;

    @SerializedName("download_url")
    private String downloadUrl;

    private boolean isLiked = false;

    // Original size from the API, used to load a right-sized full view.
    // Not stored: saved photos fall back to the download address.
    @Ignore
    @SerializedName("width")
    private int width;

    @Ignore
    @SerializedName("height")
    private int height;

    // Constructor
    public Photo(String apiId, String author, String downloadUrl) {
        this.apiId = apiId;
        this.author = author;
        this.downloadUrl = downloadUrl;
    }

    // Toggle like status
    public boolean toggleLike() {
        isLiked = !isLiked;
        return isLiked;
    }

    // Getters
    public int getLocalId() { return localId; }  // No longer mapped to JSON
    public String getApiId() { return apiId; }  // API ID correctly mapped
    public String getAuthor() { return author; }
    public String getDownloadUrl() { return downloadUrl; }
    public boolean isLiked() { return isLiked; }
    public int getWidth() { return width; }
    public int getHeight() { return height; }

    // Setters
    public void setLocalId(int localId) { this.localId = localId; }
    public void setLiked(boolean liked) { isLiked = liked; }

    /** Sets the original size; negative values are treated as unknown. */
    public void setSize(int width, int height) {
        this.width = Math.max(0, width);
        this.height = Math.max(0, height);
    }

    // Two photos are the same picture when they share the Picsum id.
    @Override
    public boolean equals(Object other) {
        if (this == other) return true;
        if (!(other instanceof Photo)) return false;
        Photo photo = (Photo) other;
        return apiId != null ? apiId.equals(photo.apiId) : photo.apiId == null && localId == photo.localId;
    }

    @Override
    public int hashCode() {
        return apiId != null ? apiId.hashCode() : localId;
    }
}
