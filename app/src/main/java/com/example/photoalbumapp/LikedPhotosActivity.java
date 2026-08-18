package com.example.photoalbumapp;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.snackbar.Snackbar;

/** Lists the photos saved on this phone. */
public class LikedPhotosActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private PhotoAdapter photoAdapter;
    private FavoritesStore favoritesStore;
    private MaterialToolbar toolbar;
    private ProgressBar progressBarMain;
    private LinearLayout emptyState;
    private TextView emptyTitle;
    private TextView noLikedPhotosText;
    private Button browseButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_liked_photos);

        toolbar = findViewById(R.id.toolbar);
        recyclerView = findViewById(R.id.recyclerView);
        progressBarMain = findViewById(R.id.progressBarMain);
        emptyState = findViewById(R.id.emptyState);
        emptyTitle = findViewById(R.id.emptyTitle);
        noLikedPhotosText = findViewById(R.id.noLikedPhotosText);
        browseButton = findViewById(R.id.browseButton);

        toolbar.setNavigationOnClickListener(v -> finish());
        // The home screen is underneath, so closing this screen returns to it.
        browseButton.setOnClickListener(v -> finish());

        recyclerView.setLayoutManager(new GridLayoutManager(this, getResources().getInteger(R.integer.photo_grid_columns)));

        favoritesStore = FavoritesStore.from(this);
        photoAdapter = new PhotoAdapter(this::onFavoriteClick,
                photo -> startActivity(PhotoDetailActivity.intentFor(this, photo)));
        recyclerView.setAdapter(photoAdapter);
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Reload every time the screen shows, so changes made elsewhere appear.
        loadLikedPhotos();
    }

    private void loadLikedPhotos() {
        if (photoAdapter.getItemCount() == 0) {
            progressBarMain.setVisibility(View.VISIBLE);
        }
        favoritesStore.loadFavorites(photos -> {
            if (isFinishing() || isDestroyed()) {
                return;
            }
            progressBarMain.setVisibility(View.GONE);
            if (photos == null) {
                // The database could not be read; say so instead of "no photos".
                photoAdapter.submitList(null);
                showMessage(R.string.favorites_error_title, R.string.favorites_load_failed);
                toolbar.setSubtitle(null);
                return;
            }
            photoAdapter.submitList(photos);
            updateEmptyState();
        });
    }

    private void onFavoriteClick(Photo photo, int position) {
        // Every photo on this screen is saved, so a tap removes it.
        int removedAt = photoAdapter.removePhoto(photo);
        updateEmptyState();
        favoritesStore.setFavorite(photo, false, stored -> {
            if (isFinishing() || isDestroyed()) {
                return;
            }
            if (stored) {
                Snackbar.make(recyclerView, R.string.favorite_removed, Snackbar.LENGTH_LONG)
                        .setAction(R.string.action_undo, v -> undoRemove(photo, removedAt))
                        .show();
            } else {
                photoAdapter.insertPhoto(removedAt, photo);
                updateEmptyState();
                Snackbar.make(recyclerView, R.string.favorite_save_failed, Snackbar.LENGTH_SHORT).show();
            }
        });
    }

    /** Saves a just-removed photo again and puts it back where it was. */
    private void undoRemove(Photo photo, int position) {
        photo.setLiked(true);
        photoAdapter.insertPhoto(position, photo);
        updateEmptyState();
        favoritesStore.setFavorite(photo, true, stored -> {
            if (!stored && !isFinishing() && !isDestroyed()) {
                photoAdapter.removePhoto(photo);
                updateEmptyState();
                Snackbar.make(recyclerView, R.string.favorite_save_failed, Snackbar.LENGTH_SHORT).show();
            }
        });
    }

    private void updateEmptyState() {
        int count = photoAdapter.getItemCount();
        toolbar.setSubtitle(count == 0 ? null : getResources().getQuantityString(R.plurals.saved_count, count, count));
        if (count == 0) {
            showMessage(R.string.favorites_empty_title, R.string.favorites_empty);
        } else {
            emptyState.setVisibility(View.GONE);
            recyclerView.setVisibility(View.VISIBLE);
        }
    }

    private void showMessage(int titleRes, int messageRes) {
        emptyTitle.setText(titleRes);
        noLikedPhotosText.setText(messageRes);
        emptyState.setVisibility(View.VISIBLE);
        recyclerView.setVisibility(View.GONE);
    }
}
