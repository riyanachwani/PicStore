package com.example.photoalbumapp;

/**
 * Builds Picsum image addresses at a given size, so the list downloads small
 * thumbnails instead of the full-resolution originals (often 5000px wide).
 */
public final class PicsumUrls {

    static final String IMAGE_BASE_URL = "https://picsum.photos/id/";

    /** Size used for photo cards: the same 4:5 shape as the card frame. */
    public static final int THUMBNAIL_WIDTH = 480;
    public static final int THUMBNAIL_HEIGHT = 600;

    /** Longest side used for the full-screen view, enough for phone screens. */
    public static final int DETAIL_MAX_SIDE = 1600;

    private static final int MAX_DIMENSION = 5000;

    private PicsumUrls() {
        // No instances.
    }

    /**
     * Returns the address of the image resized to the given size, or null when
     * the id is not a Picsum id or the size is out of range.
     */
    public static String sized(String apiId, int width, int height) {
        if (!isPicsumId(apiId) || !isValidDimension(width) || !isValidDimension(height)) {
            return null;
        }
        return IMAGE_BASE_URL + apiId.trim() + "/" + width + "/" + height;
    }

    /**
     * The best address to show a photo card: the resized thumbnail when
     * possible, otherwise the original download address.
     */
    public static String thumbnailFor(Photo photo) {
        if (photo == null) {
            return null;
        }
        String thumbnail = sized(photo.getApiId(), THUMBNAIL_WIDTH, THUMBNAIL_HEIGHT);
        return thumbnail != null ? thumbnail : photo.getDownloadUrl();
    }

    /**
     * The address for the full-screen view: the photo scaled down so its
     * longest side is at most {@code maxSide}, keeping its shape. Falls back
     * to the original download address when the size is not known.
     */
    public static String detailFor(Photo photo, int maxSide) {
        if (photo == null) {
            return null;
        }
        int width = photo.getWidth();
        int height = photo.getHeight();
        if (width > 0 && height > 0 && maxSide > 0) {
            double scale = Math.min(1.0, (double) maxSide / Math.max(width, height));
            int scaledWidth = Math.max(1, (int) Math.round(width * scale));
            int scaledHeight = Math.max(1, (int) Math.round(height * scale));
            String sizedUrl = sized(photo.getApiId(), scaledWidth, scaledHeight);
            if (sizedUrl != null) {
                return sizedUrl;
            }
        }
        return photo.getDownloadUrl();
    }

    static boolean isPicsumId(String apiId) {
        if (apiId == null) {
            return false;
        }
        String id = apiId.trim();
        if (id.isEmpty() || id.length() > 10) {
            return false;
        }
        for (int i = 0; i < id.length(); i++) {
            if (!Character.isDigit(id.charAt(i))) {
                return false;
            }
        }
        return true;
    }

    private static boolean isValidDimension(int size) {
        return size > 0 && size <= MAX_DIMENSION;
    }
}
