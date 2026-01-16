package com.example.photoalbumapp;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Filters out photo entries from the API that the app cannot show. */
public final class PhotoValidator {

    private PhotoValidator() {
        // No instances.
    }

    /** True when the photo has an id and a web address the image can load from. */
    public static boolean isValid(Photo photo) {
        if (photo == null) {
            return false;
        }
        String id = photo.getApiId();
        String url = photo.getDownloadUrl();
        if (id == null || id.trim().isEmpty() || url == null) {
            return false;
        }
        String trimmedUrl = url.trim();
        return trimmedUrl.startsWith("https://") || trimmedUrl.startsWith("http://");
    }

    /**
     * Returns the valid photos from a page, in order, without repeating an id.
     * A null page is treated as empty.
     */
    public static List<Photo> keepValid(List<Photo> photos) {
        List<Photo> valid = new ArrayList<>();
        if (photos == null) {
            return valid;
        }
        Set<String> seenIds = new HashSet<>();
        for (Photo photo : photos) {
            if (isValid(photo) && seenIds.add(photo.getApiId())) {
                valid.add(photo);
            }
        }
        return valid;
    }
}
