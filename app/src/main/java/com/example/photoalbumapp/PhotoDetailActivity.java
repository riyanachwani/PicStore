package com.example.photoalbumapp;

import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.DataSource;
import com.bumptech.glide.load.engine.GlideException;
import com.bumptech.glide.request.RequestListener;
import com.bumptech.glide.request.target.Target;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.snackbar.Snackbar;

/** Shows one photo full screen, with save and share actions. */
public class PhotoDetailActivity extends AppCompatActivity {

    private static final String EXTRA_ID = "com.example.photoalbumapp.extra.PHOTO_ID";
    private static final String EXTRA_AUTHOR = "com.example.photoalbumapp.extra.AUTHOR";
    private static final String EXTRA_URL = "com.example.photoalbumapp.extra.DOWNLOAD_URL";
    private static final String EXTRA_WIDTH = "com.example.photoalbumapp.extra.WIDTH";
    private static final String EXTRA_HEIGHT = "com.example.photoalbumapp.extra.HEIGHT";
    private static final String EXTRA_LIKED = "com.example.photoalbumapp.extra.LIKED";

    private Photo photo;
    private String shownAuthor;
    private FavoritesStore favoritesStore;
    private MaterialButton favoriteButton;
    private View photoView;

    /** Builds the intent that opens the photo view for a photo. */
    public static Intent intentFor(Context context, Photo photo) {
        return new Intent(context, PhotoDetailActivity.class)
                .putExtra(EXTRA_ID, photo.getApiId())
                .putExtra(EXTRA_AUTHOR, photo.getAuthor())
                .putExtra(EXTRA_URL, photo.getDownloadUrl())
                .putExtra(EXTRA_WIDTH, photo.getWidth())
                .putExtra(EXTRA_HEIGHT, photo.getHeight())
                .putExtra(EXTRA_LIKED, photo.isLiked());
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        Intent intent = getIntent();
        photo = PhotoDetailArgs.toPhoto(
                intent.getStringExtra(EXTRA_ID),
                intent.getStringExtra(EXTRA_AUTHOR),
                intent.getStringExtra(EXTRA_URL),
                intent.getIntExtra(EXTRA_WIDTH, 0),
                intent.getIntExtra(EXTRA_HEIGHT, 0),
                intent.getBooleanExtra(EXTRA_LIKED, false));
        if (photo == null) {
            Toast.makeText(this, R.string.detail_open_failed, Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        setContentView(R.layout.activity_photo_detail);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        ImageView imageView = findViewById(R.id.photoView);
        View progress = findViewById(R.id.photoProgress);
        TextView authorText = findViewById(R.id.detailAuthorText);
        TextView infoText = findViewById(R.id.detailInfoText);
        favoriteButton = findViewById(R.id.favoriteButton);
        MaterialButton shareButton = findViewById(R.id.shareButton);
        photoView = imageView;

        toolbar.setNavigationOnClickListener(v -> finish());

        String author = photo.getAuthor();
        shownAuthor = author == null || author.trim().isEmpty()
                ? getString(R.string.unknown_photographer)
                : author.trim();
        authorText.setText(shownAuthor);
        infoText.setText(photo.getWidth() > 0 && photo.getHeight() > 0
                ? getString(R.string.detail_number_and_size, photo.getApiId(), photo.getWidth(), photo.getHeight())
                : getString(R.string.photo_number, photo.getApiId()));
        imageView.setContentDescription(getString(R.string.photo_content_description, shownAuthor));

        progress.setVisibility(View.VISIBLE);
        Glide.with(this)
                .load(PicsumUrls.detailFor(photo, PicsumUrls.DETAIL_MAX_SIDE))
                .error(R.drawable.photo_error)
                .listener(new RequestListener<Drawable>() {
                    @Override
                    public boolean onLoadFailed(@Nullable GlideException e, Object model,
                                                @NonNull Target<Drawable> target, boolean isFirstResource) {
                        progress.setVisibility(View.GONE);
                        return false;
                    }

                    @Override
                    public boolean onResourceReady(@NonNull Drawable resource, @NonNull Object model,
                                                   Target<Drawable> target, @NonNull DataSource dataSource,
                                                   boolean isFirstResource) {
                        progress.setVisibility(View.GONE);
                        return false;
                    }
                })
                .into(imageView);

        favoritesStore = FavoritesStore.from(this);
        bindFavorite();
        // The saved state may have changed since the list was drawn.
        favoritesStore.loadFavoriteIds(ids -> {
            if (!isFinishing() && !isDestroyed()) {
                photo.setLiked(ids.contains(photo.getApiId()));
                bindFavorite();
            }
        });

        favoriteButton.setOnClickListener(v -> toggleFavorite());
        shareButton.setOnClickListener(v -> sharePhoto());
    }

    private void toggleFavorite() {
        boolean wanted = !photo.isLiked();
        photo.setLiked(wanted);
        bindFavorite();
        // One change at a time, so quick taps can't save and remove out of order.
        favoriteButton.setEnabled(false);
        favoritesStore.setFavorite(photo, wanted, stored -> {
            if (isFinishing() || isDestroyed()) {
                return;
            }
            favoriteButton.setEnabled(true);
            if (!stored) {
                photo.setLiked(!wanted);
                bindFavorite();
                Snackbar.make(photoView, R.string.favorite_save_failed, Snackbar.LENGTH_SHORT).show();
            }
        });
    }

    private void bindFavorite() {
        boolean liked = photo.isLiked();
        favoriteButton.setText(liked ? R.string.action_saved : R.string.action_save);
        favoriteButton.setIconResource(liked ? R.drawable.ic_favorite : R.drawable.ic_favorite_border);
        favoriteButton.setContentDescription(getString(
                liked ? R.string.action_remove_favorite : R.string.action_add_favorite));
    }

    private void sharePhoto() {
        Intent send = new Intent(Intent.ACTION_SEND)
                .setType("text/plain")
                .putExtra(Intent.EXTRA_TEXT, getString(R.string.share_text, shownAuthor, photo.getDownloadUrl()));
        try {
            startActivity(Intent.createChooser(send, getString(R.string.share_chooser_title)));
        } catch (ActivityNotFoundException e) {
            Snackbar.make(photoView, R.string.share_unavailable, Snackbar.LENGTH_SHORT).show();
        }
    }
}
