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
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private PhotoAdapter photoAdapter;
    private List<Photo> photoList = new ArrayList<>();
    private List<Photo> originalPhotoList = new ArrayList<>();
    private AppDatabase appDatabase;
    private FavoritesStore favoritesStore;
    private EditText searchEditText;
    private ProgressBar progressBarMain, progressBarBottom;
    private LinearLayout errorLayout;
    private TextView errorText;
    private Button retryButton;
    private int currentPage = 1;
    private boolean isLoading = false;
    private static final int PAGE_SIZE = 30;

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
        retryButton = findViewById(R.id.retryButton);

        LinearLayoutManager layoutManager = new LinearLayoutManager(this);
        recyclerView.setLayoutManager(layoutManager);

        appDatabase = AppDatabase.getInstance(this);
        favoritesStore = FavoritesStore.from(this);
        photoAdapter = new PhotoAdapter(this::onFavoriteClick);
        recyclerView.setAdapter(photoAdapter);

        // Load cached photos or fetch from API
        loadCachedPhotos();

        // Retry Button Click - Reloads data
        retryButton.setOnClickListener(v -> {
            errorLayout.setVisibility(View.GONE);
            progressBarMain.setVisibility(View.VISIBLE);
            loadPhotosFromAPI(currentPage);
        });

        // Enable pagination when scrolling
        recyclerView.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrolled(@NonNull RecyclerView recyclerView, int dx, int dy) {
                super.onScrolled(recyclerView, dx, dy);
                if (!recyclerView.canScrollVertically(1) && !isLoading) {
                    loadMorePhotos();
                }
            }
        });

        // Search functionality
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

        // Open Local Storage Activity
        fabLocalStorage.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, LikedPhotosActivity.class);
            startActivity(intent);
        });
    }

    private void loadCachedPhotos() {
        progressBarMain.setVisibility(View.VISIBLE);
        AppExecutors.diskIO().execute(() -> {
            List<Photo> cachedPhotos = appDatabase.photoDao().getAllPhotos();
            runOnUiThread(() -> {
                progressBarMain.setVisibility(View.GONE);
                if (cachedPhotos != null && !cachedPhotos.isEmpty()) {
                    photoList.clear();
                    photoList.addAll(cachedPhotos);
                    originalPhotoList.clear();
                    originalPhotoList.addAll(cachedPhotos);
                    photoAdapter.submitList(photoList);
                } else {
                    loadPhotosFromAPI(currentPage);
                }
            });
        });
    }

    private void loadMorePhotos() {
        if (isLoading) return;
        isLoading = true;
        progressBarBottom.setVisibility(View.VISIBLE);
        loadPhotosFromAPI(currentPage);
    }

    private void loadPhotosFromAPI(int page) {
        PhotoRepository photoRepository = new PhotoRepository();
        photoRepository.fetchPhotos(page, PAGE_SIZE, new PhotoRepository.PhotoFetchCallback() {
            @Override
            public void onSuccess(List<Photo> photos) {
                runOnUiThread(() -> {
                    progressBarMain.setVisibility(View.GONE);
                    progressBarBottom.setVisibility(View.GONE);
                    errorLayout.setVisibility(View.GONE);

                    if (!photos.isEmpty()) {
                        photoList.addAll(photos);
                        originalPhotoList.addAll(photos);
                        photoAdapter.submitList(photoList);
                        currentPage++;
                    }
                    isLoading = false;
                });
            }

            @Override
            public void onFailure(LoadError error) {
                runOnUiThread(() -> {
                    progressBarMain.setVisibility(View.GONE);
                    progressBarBottom.setVisibility(View.GONE);
                    errorLayout.setVisibility(View.VISIBLE);
                    errorText.setText(error.getMessageRes());
                });
                isLoading = false;
            }
        });
    }

    private void filterPhotos(String query) {
        if (query.isEmpty()) {
            photoAdapter.submitList(originalPhotoList);
            return;
        }

        List<Photo> filteredList = new ArrayList<>();
        for (Photo photo : originalPhotoList) {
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
        photoAdapter.notifyFavoriteChanged(photo);
        favoritesStore.setFavorite(photo, favorite, stored -> {
            if (stored) {
                Toast.makeText(this, favorite ? R.string.favorite_saved : R.string.favorite_removed,
                        Toast.LENGTH_SHORT).show();
            } else {
                // Put the heart back the way it was, since nothing was saved.
                photo.setLiked(!favorite);
                photoAdapter.notifyFavoriteChanged(photo);
                Toast.makeText(this, R.string.favorite_save_failed, Toast.LENGTH_SHORT).show();
            }
        });
    }
}
