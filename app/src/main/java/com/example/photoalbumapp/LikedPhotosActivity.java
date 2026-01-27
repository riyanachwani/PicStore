package com.example.photoalbumapp;

import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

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

        recyclerView.setLayoutManager(new LinearLayoutManager(this));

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
            photoAdapter.submitList(photos);
            updateEmptyState();
        });
    }

    private void onFavoriteClick(Photo photo, int position) {
        // Every photo on this screen is saved, so a tap removes it.
        int removedAt = photoAdapter.removePhoto(photo);
        updateEmptyState();
        favoritesStore.setFavorite(photo, false, stored -> {
            if (stored) {
                Toast.makeText(this, R.string.favorite_removed, Toast.LENGTH_SHORT).show();
            } else {
                photoAdapter.insertPhoto(removedAt, photo);
                updateEmptyState();
                Toast.makeText(this, R.string.favorite_save_failed, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void updateEmptyState() {
        boolean empty = photoAdapter.getItemCount() == 0;
        noLikedPhotosText.setVisibility(empty ? View.VISIBLE : View.GONE);
        recyclerView.setVisibility(empty ? View.GONE : View.VISIBLE);
    }
}
