package com.example.photoalbumapp;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import retrofit2.Call;

/**
 * Holds the home feed so it survives screen rotation: the loaded photos,
 * paging, the search and which photos are saved. Requests still running when
 * the screen closes for good are cancelled.
 */
public class PhotoListViewModel extends AndroidViewModel {

    public static final int PAGE_SIZE = 30;

    private final PhotoRepository repository;
    private final FavoritesStore favoritesStore;
    private final PaginationState pagination = new PaginationState(PAGE_SIZE);
    private final List<Photo> loadedPhotos = new ArrayList<>();
    private final Set<String> favoriteIds = new HashSet<>();

    private final MutableLiveData<FeedState> state = new MutableLiveData<>();
    private final MutableLiveData<Event<LoadError>> pageErrors = new MutableLiveData<>();
    private final MutableLiveData<Event<Integer>> messages = new MutableLiveData<>();

    private Call<List<Photo>> inFlight;
    private LoadError fullScreenError;
    private String rawQuery = "";

    public PhotoListViewModel(@NonNull Application application) {
        super(application);
        repository = new PhotoRepository();
        favoritesStore = FavoritesStore.from(application);
        publish();
    }

    public LiveData<FeedState> getState() {
        return state;
    }

    /** A later page failed while photos are already showing. */
    public LiveData<Event<LoadError>> getPageErrors() {
        return pageErrors;
    }

    /** Short confirmations and failures, as string resources. */
    public LiveData<Event<Integer>> getMessages() {
        return messages;
    }

    /** Loads the first page unless it is already loaded, loading or failed. */
    public void start() {
        if (loadedPhotos.isEmpty() && !pagination.isLoading() && fullScreenError == null) {
            loadNextPage();
        }
    }

    /** Loads the next page if one is due. Does nothing while searching. */
    public void loadNextPage() {
        // While searching, only the photos already loaded are filtered. Paging
        // here would keep fetching page after page whenever few photos match.
        if (!pagination.canLoadMore() || (isSearching() && !loadedPhotos.isEmpty())) {
            return;
        }
        int page = pagination.startLoading();
        fullScreenError = null;
        publish();

        inFlight = repository.fetchPhotos(page, PAGE_SIZE, new PhotoRepository.PhotoFetchCallback() {
            @Override
            public void onSuccess(List<Photo> photos, boolean isLastPage) {
                inFlight = null;
                pagination.onPageLoaded(isLastPage);
                PhotoListUtils.applyFavorites(photos, favoriteIds);
                PhotoListUtils.appendUnique(loadedPhotos, photos);
                publish();
            }

            @Override
            public void onFailure(LoadError error) {
                inFlight = null;
                pagination.onPageFailed();
                if (loadedPhotos.isEmpty()) {
                    fullScreenError = error;
                } else {
                    pageErrors.setValue(new Event<>(error));
                }
                publish();
            }
        });
    }

    /** Tries the failed page again. */
    public void retry() {
        fullScreenError = null;
        loadNextPage();
    }

    public void setQuery(String query) {
        String trimmed = query == null ? "" : query.trim();
        if (trimmed.equals(rawQuery)) {
            return;
        }
        rawQuery = trimmed;
        publish();
    }

    /** Re-reads which photos are saved, for example after visiting the saved screen. */
    public void refreshFavorites() {
        favoritesStore.loadFavoriteIds(ids -> {
            favoriteIds.clear();
            favoriteIds.addAll(ids);
            PhotoListUtils.applyFavorites(loadedPhotos, favoriteIds);
            publish();
        });
    }

    /** Saves or removes a photo. The heart changes at once and flips back if saving fails. */
    public void toggleFavorite(Photo photo) {
        boolean favorite = !photo.isLiked();
        setFavoriteLocally(photo, favorite);
        favoritesStore.setFavorite(photo, favorite, stored -> {
            if (stored) {
                messages.setValue(new Event<>(favorite ? R.string.favorite_saved : R.string.favorite_removed));
            } else {
                setFavoriteLocally(photo, !favorite);
                messages.setValue(new Event<>(R.string.favorite_save_failed));
            }
        });
    }

    private void setFavoriteLocally(Photo photo, boolean favorite) {
        photo.setLiked(favorite);
        if (favorite) {
            favoriteIds.add(photo.getApiId());
        } else {
            favoriteIds.remove(photo.getApiId());
        }
        publish();
    }

    private boolean isSearching() {
        return !PhotoFilter.normalize(rawQuery).isEmpty();
    }

    private void publish() {
        List<Photo> visible = PhotoFilter.filter(loadedPhotos, rawQuery);
        boolean noSearchResults = isSearching() && visible.isEmpty() && !loadedPhotos.isEmpty();
        boolean loading = pagination.isLoading();
        state.setValue(new FeedState(
                visible,
                loading && loadedPhotos.isEmpty(),
                loading && !loadedPhotos.isEmpty(),
                fullScreenError,
                rawQuery,
                noSearchResults,
                pagination.isEndReached()));
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        if (inFlight != null) {
            inFlight.cancel();
            inFlight = null;
        }
    }
}
