package com.example.photoalbumapp;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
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
                filterPhotos(s.toString().trim());
            }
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
        if (!pagination.canLoadMore()) {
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

    private void showPhotos() {
        filterPhotos(searchEditText.getText().toString().trim());
    }

    private void filterPhotos(String query) {
        if (query.isEmpty()) {
            photoAdapter.submitList(loadedPhotos);
            return;
        }

        List<Photo> filteredList = new ArrayList<>();
        for (Photo photo : loadedPhotos) {
            if ((photo.getAuthor() != null && photo.getAuthor().toLowerCase().contains(query.toLowerCase())) ||
                    (photo.getApiId() != null && photo.getApiId().contains(query))) {
                filteredList.add(photo);
            }
        }

        photoAdapter.submitList(filteredList);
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

    private void updateFavoriteIds(Photo photo, boolean favorite) {
        if (favorite) {
            favoriteIds.add(photo.getApiId());
        } else {
            favoriteIds.remove(photo.getApiId());
        }
    }
}
