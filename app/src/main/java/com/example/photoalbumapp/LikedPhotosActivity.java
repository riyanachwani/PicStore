package com.example.photoalbumapp;

import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.snackbar.Snackbar;

import java.util.List;

/** Lists the photos saved on this device. */
public class LikedPhotosActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private PhotoAdapter photoAdapter;
    private FavoritesStore favoritesStore;
    private ProgressBar progressBarMain;
    private TextView noLikedPhotosText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_liked_photos);

        recyclerView = findViewById(R.id.recyclerView);
        progressBarMain = findViewById(R.id.progressBarMain);
        noLikedPhotosText = findViewById(R.id.noLikedPhotosText);

        recyclerView.setLayoutManager(new GridLayoutManager(this, getResources().getInteger(R.integer.photo_grid_columns)));

        favoritesStore = FavoritesStore.from(this);
        photoAdapter = new PhotoAdapter(this::onFavoriteClick);
        recyclerView.setAdapter(photoAdapter);
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Reload every time the screen shows, so changes made elsewhere appear.
        loadLikedPhotos();
    }

    private void loadLikedPhotos() {
        progressBarMain.setVisibility(View.VISIBLE);
        favoritesStore.loadFavorites(photos -> {
            if (isFinishing() || isDestroyed()) {
                return;
            }
            progressBarMain.setVisibility(View.GONE);
            if (photos == null) {
                // The database could not be read; say so instead of "no photos".
                photoAdapter.submitList(null);
                noLikedPhotosText.setText(R.string.favorites_load_failed);
                noLikedPhotosText.setVisibility(View.VISIBLE);
                recyclerView.setVisibility(View.GONE);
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
        boolean empty = photoAdapter.getItemCount() == 0;
        if (empty) {
            noLikedPhotosText.setText(R.string.favorites_empty);
        }
        noLikedPhotosText.setVisibility(empty ? View.VISIBLE : View.GONE);
        recyclerView.setVisibility(empty ? View.GONE : View.VISIBLE);
    }
}
