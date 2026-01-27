package com.example.photoalbumapp;

import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Small helpers for keeping the photo list consistent. */
public final class PhotoListUtils {

    private PhotoListUtils() {
        // No instances.
    }

    /**
     * A RecyclerView id that stays the same for a photo across reloads. Picsum
     * ids are numbers, so they are used directly; anything else is hashed.
     */
    public static long stableIdFor(Photo photo) {
        String apiId = photo.getApiId();
        if (apiId != null && PicsumUrls.isPicsumId(apiId)) {
            return Long.parseLong(apiId.trim());
        }
        return apiId != null ? (apiId.hashCode() & 0xffffffffL) | (1L << 40) : photo.getLocalId() | (1L << 41);
    }

    /**
     * Adds the incoming photos that are not already in the list, keeping their
     * order. Returns how many were added.
     */
    public static int appendUnique(List<Photo> current, List<Photo> incoming) {
        if (incoming == null || incoming.isEmpty()) {
            return 0;
        }
        Set<String> knownIds = new HashSet<>();
        for (Photo photo : current) {
            knownIds.add(photo.getApiId());
        }
        int added = 0;
        for (Photo photo : incoming) {
            if (photo != null && knownIds.add(photo.getApiId())) {
                current.add(photo);
                added++;
            }
        }
        return added;
    }

    /** Marks each photo as saved or not, based on the saved ids. */
    public static void applyFavorites(List<Photo> photos, Collection<String> favoriteIds) {
        for (Photo photo : photos) {
            photo.setLiked(favoriteIds != null && favoriteIds.contains(photo.getApiId()));
        }
    }
}
