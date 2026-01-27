package com.example.photoalbumapp;

import android.util.Log;

import androidx.annotation.NonNull;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Loads pages of photos from the Picsum API and reports either the photos or
 * a {@link LoadError} that the screen can show.
 */
public class PhotoRepository {

    private static final String TAG = "PhotoRepository";

    /** The Picsum list endpoint returns at most 100 photos per page. */
    public static final int MAX_PAGE_SIZE = 100;

    private final PhotoApiService apiService;

    public PhotoRepository() {
        this(ApiClient.getApiService());
    }

    PhotoRepository(PhotoApiService apiService) {
        this.apiService = apiService;
    }

    /**
     * Starts loading one page. The returned call can be cancelled; a cancelled
     * call reports nothing to the callback.
     *
     * @throws IllegalArgumentException if the page is below 1 or the limit is
     *                                  outside 1 to {@link #MAX_PAGE_SIZE}
     */
    public Call<List<Photo>> fetchPhotos(int page, int limit, PhotoFetchCallback callback) {
        if (page < 1) {
            throw new IllegalArgumentException("page must be 1 or more, was " + page);
        }
        if (limit < 1 || limit > MAX_PAGE_SIZE) {
            throw new IllegalArgumentException("limit must be between 1 and " + MAX_PAGE_SIZE + ", was " + limit);
        }
        if (callback == null) {
            throw new IllegalArgumentException("callback must not be null");
        }
        Call<List<Photo>> call = apiService.getPhotos(page, limit);
        call.enqueue(new Callback<List<Photo>>() {
            @Override
            public void onResponse(@NonNull Call<List<Photo>> call, @NonNull Response<List<Photo>> response) {
                if (call.isCanceled()) {
                    return;
                }
                if (!response.isSuccessful()) {
                    Log.w(TAG, "Photo page " + page + " failed with HTTP " + response.code());
                    callback.onFailure(LoadError.fromHttpCode(response.code()));
                } else if (response.body() == null) {
                    callback.onFailure(LoadError.BAD_RESPONSE);
                } else {
                    List<Photo> body = response.body();
                    callback.onSuccess(PhotoValidator.keepValid(body), body.size() < limit);
                }
            }

            @Override
            public void onFailure(@NonNull Call<List<Photo>> call, @NonNull Throwable t) {
                if (call.isCanceled()) {
                    return;
                }
                Log.w(TAG, "Photo page " + page + " failed", t);
                callback.onFailure(LoadError.fromThrowable(t));
            }
        });
        return call;
    }

    /** Receives the result of {@link #fetchPhotos}. Called on the main thread. */
    public interface PhotoFetchCallback {
        /**
         * @param photos     the valid photos on the page
         * @param isLastPage true when the API returned fewer photos than asked
         *                   for, meaning there are no more pages
         */
        void onSuccess(List<Photo> photos, boolean isLastPage);

        void onFailure(LoadError error);
    }
}
