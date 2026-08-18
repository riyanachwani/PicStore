package com.example.photoalbumapp;

/**
 * Rebuilds the photo passed to the photo view, refusing anything that is not
 * a usable photo (for example an empty id or a non-web address).
 */
final class PhotoDetailArgs {

    private PhotoDetailArgs() {
        // No instances.
    }

    /** Returns the photo, or null when the values don't describe a valid one. */
    static Photo toPhoto(String apiId, String author, String downloadUrl,
                         int width, int height, boolean liked) {
        Photo photo = new Photo(apiId == null ? null : apiId.trim(), author,
                downloadUrl == null ? null : downloadUrl.trim());
        if (!PhotoValidator.isValid(photo)) {
            return null;
        }
        photo.setSize(width, height);
        photo.setLiked(liked);
        return photo;
    }
}
