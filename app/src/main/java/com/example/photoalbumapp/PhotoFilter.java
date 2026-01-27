package com.example.photoalbumapp;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Matches photos against a search query. A photo matches when its
 * photographer's name contains the query (ignoring case and extra spaces) or
 * its Picsum id starts with the query.
 */
public final class PhotoFilter {

    private PhotoFilter() {
        // No instances.
    }

    /** Trims the query, collapses repeated spaces and lowercases it. */
    public static String normalize(String query) {
        if (query == null) {
            return "";
        }
        return query.trim().replaceAll("\\s+", " ").toLowerCase(Locale.ROOT);
    }

    public static boolean matches(Photo photo, String query) {
        String normalized = normalize(query);
        if (normalized.isEmpty()) {
            return true;
        }
        if (photo == null) {
            return false;
        }
        String author = normalize(photo.getAuthor());
        String id = photo.getApiId() == null ? "" : photo.getApiId().trim();
        return author.contains(normalized) || id.startsWith(normalized);
    }

    /** Returns the photos that match, in their original order. */
    public static List<Photo> filter(List<Photo> photos, String query) {
        List<Photo> result = new ArrayList<>();
        if (photos == null) {
            return result;
        }
        String normalized = normalize(query);
        for (Photo photo : photos) {
            if (photo != null && (normalized.isEmpty() || matches(photo, normalized))) {
                result.add(photo);
            }
        }
        return result;
    }
}
