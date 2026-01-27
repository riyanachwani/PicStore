package com.example.photoalbumapp;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class MainActivity extends AppCompatActivity {

    private static final int PAGE_SIZE = 30;

    private RecyclerView recyclerView;
    private PhotoAdapter photoAdapter;
    private final List<Photo> loadedPhotos = new ArrayList<>();
    private final Set<String> favoriteIds = new HashSet<>();
    private final PaginationState pagination = new PaginationState(PAGE_SIZE);
    private final PhotoRepository photoRepository = new PhotoRepository();
    private FavoritesStore favoritesStore;
    private EditText searchEditText;
    private ProgressBar progressBarMain, progressBarBottom;
    private LinearLayout errorLayout;
    private TextView errorText;
    private TextView emptySearchText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        recyclerView = findViewById(R.id.recyclerView);
        searchEditText = findViewById(R.id.searchEditText);
        FloatingActionButton fabLocalStorage = findViewById(R.id.fabLocalStorage);
        progressBarMain = findViewById(R.id.progressBarMain);
        progressBarBottom = findViewById(R.id.progressBarBottom);
        errorLayout = findViewById(R.id.errorLayout);
        errorText = findViewById(R.id.errorText);
        emptySearchText = findViewById(R.id.emptySearchText);
        Button retryButton = findViewById(R.id.retryButton);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        favoritesStore = FavoritesStore.from(this);
        photoAdapter = new PhotoAdapter(this::onFavoriteClick);
        recyclerView.setAdapter(photoAdapter);

        // The feed always comes from the API; the database only says which
        // photos are saved, so their hearts show filled.
        loadNextPage();

        retryButton.setOnClickListener(v -> loadNextPage());

        recyclerView.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrolled(@NonNull RecyclerView recyclerView, int dx, int dy) {
                super.onScrolled(recyclerView, dx, dy);
                if (dy > 0 && !recyclerView.canScrollVertically(1)) {
                    loadNextPage();
                }
            }
        });

        searchEditText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}

            @Override
            public void afterTextChanged(Editable s) {
                showPhotos();
            }
        });

        searchEditText.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                hideKeyboard();
                return true;
            }
            return false;
        });

        fabLocalStorage.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, LikedPhotosActivity.class)));
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Favorites may have changed on the saved photos screen.
        favoritesStore.loadFavoriteIds(ids -> {
            favoriteIds.clear();
            favoriteIds.addAll(ids);
            PhotoListUtils.applyFavorites(loadedPhotos, favoriteIds);
            showPhotos();
        });
    }

    private void loadNextPage() {
        // While searching, only the photos already loaded are filtered. Paging
        // here would keep fetching page after page whenever few photos match.
        if (!pagination.canLoadMore() || (isSearching() && !loadedPhotos.isEmpty())) {
            return;
        }
        int page = pagination.startLoading();
        errorLayout.setVisibility(View.GONE);
        if (loadedPhotos.isEmpty()) {
            progressBarMain.setVisibility(View.VISIBLE);
        } else {
            progressBarBottom.setVisibility(View.VISIBLE);
        }

        photoRepository.fetchPhotos(page, PAGE_SIZE, new PhotoRepository.PhotoFetchCallback() {
            @Override
            public void onSuccess(List<Photo> photos, boolean isLastPage) {
                progressBarMain.setVisibility(View.GONE);
                progressBarBottom.setVisibility(View.GONE);
                pagination.onPageLoaded(isLastPage);
                PhotoListUtils.applyFavorites(photos, favoriteIds);
                PhotoListUtils.appendUnique(loadedPhotos, photos);
                showPhotos();
            }

            @Override
            public void onFailure(LoadError error) {
                progressBarMain.setVisibility(View.GONE);
                progressBarBottom.setVisibility(View.GONE);
                pagination.onPageFailed();
                errorText.setText(error.getMessageRes());
                errorLayout.setVisibility(View.VISIBLE);
            }
        });
    }

    private String currentQuery() {
        return PhotoFilter.normalize(searchEditText.getText().toString());
    }

    private boolean isSearching() {
        return !currentQuery().isEmpty();
    }

    /** Shows the loaded photos that match the search box. */
    private void showPhotos() {
        String query = currentQuery();
        List<Photo> visible = PhotoFilter.filter(loadedPhotos, query);
        photoAdapter.submitList(visible);

        boolean noMatches = !query.isEmpty() && visible.isEmpty() && !loadedPhotos.isEmpty();
        if (noMatches) {
            emptySearchText.setText(getString(R.string.search_no_results, searchEditText.getText().toString().trim()));
        }
        emptySearchText.setVisibility(noMatches ? View.VISIBLE : View.GONE);
    }

    private void onFavoriteClick(Photo photo, int position) {
        boolean favorite = !photo.isLiked();
        photo.setLiked(favorite);
        updateFavoriteIds(photo, favorite);
        photoAdapter.notifyFavoriteChanged(photo);
        favoritesStore.setFavorite(photo, favorite, stored -> {
            if (stored) {
                Toast.makeText(this, favorite ? R.string.favorite_saved : R.string.favorite_removed,
                        Toast.LENGTH_SHORT).show();
            } else {
                // Put the heart back the way it was, since nothing was saved.
                photo.setLiked(!favorite);
                updateFavoriteIds(photo, !favorite);
                photoAdapter.notifyFavoriteChanged(photo);
                Toast.makeText(this, R.string.favorite_save_failed, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void hideKeyboard() {
        InputMethodManager imm = (InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
        if (imm != null) {
            imm.hideSoftInputFromWindow(searchEditText.getWindowToken(), 0);
        }
        searchEditText.clearFocus();
    }

    private void updateFavoriteIds(Photo photo, boolean favorite) {
        if (favorite) {
            favoriteIds.add(photo.getApiId());
        } else {
            favoriteIds.remove(photo.getApiId());
        }
    }
}
