package com.example.photoalbumapp;

import android.content.Context;
import android.util.Log;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.Executor;

/**
 * Reads and writes saved photos off the main thread and reports results back
 * on the main thread. Database failures are caught and reported instead of
 * crashing the app.
 */
public class FavoritesStore {

    private static final String TAG = "FavoritesStore";

    /** Receives a result on the main thread. */
    public interface Callback<T> {
        void onResult(T result);
    }

    private final PhotoDao photoDao;
    private final Executor diskExecutor;
    private final Executor mainExecutor;

    public FavoritesStore(PhotoDao photoDao, Executor diskExecutor, Executor mainExecutor) {
        this.photoDao = photoDao;
        this.diskExecutor = diskExecutor;
        this.mainExecutor = mainExecutor;
    }

    public static FavoritesStore from(Context context) {
        return new FavoritesStore(AppDatabase.getInstance(context).photoDao(),
                AppExecutors.diskIO(), AppExecutors.mainThread());
    }

    /** Loads saved photos, newest first. Reports null if the database failed. */
    public void loadFavorites(Callback<List<Photo>> callback) {
        diskExecutor.execute(() -> {
            List<Photo> photos;
            try {
                photos = photoDao.getFavoritePhotos();
                for (Photo photo : photos) {
                    photo.setLiked(true);
                }
            } catch (RuntimeException e) {
                Log.e(TAG, "Could not read saved photos", e);
                photos = null;
            }
            List<Photo> result = photos;
            mainExecutor.execute(() -> callback.onResult(result));
        });
    }

    /** Loads the ids of saved photos. Reports an empty set if the database failed. */
    public void loadFavoriteIds(Callback<Set<String>> callback) {
        diskExecutor.execute(() -> {
            Set<String> ids = new HashSet<>();
            try {
                List<String> stored = photoDao.getFavoriteIds();
                if (stored != null) {
                    ids.addAll(stored);
                }
            } catch (RuntimeException e) {
                Log.e(TAG, "Could not read saved photo ids", e);
            }
            mainExecutor.execute(() -> callback.onResult(ids));
        });
    }

    /**
     * Saves or removes a photo. Reports true when the change was stored and
     * false when the database refused it.
     */
    public void setFavorite(Photo photo, boolean favorite, Callback<Boolean> callback) {
        String apiId = photo.getApiId();
        Photo toSave = new Photo(apiId, photo.getAuthor(), photo.getDownloadUrl());
        toSave.setLiked(true);
        diskExecutor.execute(() -> {
            boolean stored;
            try {
                if (favorite) {
                    photoDao.insert(toSave);
                } else {
                    photoDao.deletePhotoById(apiId);
                }
                stored = true;
            } catch (RuntimeException e) {
                Log.e(TAG, "Could not update saved photo " + apiId, e);
                stored = false;
            }
            boolean result = stored;
            if (callback != null) {
                mainExecutor.execute(() -> callback.onResult(result));
            }
        });
    }
}
