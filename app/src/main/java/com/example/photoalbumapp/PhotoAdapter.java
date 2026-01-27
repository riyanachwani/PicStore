package com.example.photoalbumapp;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import java.util.ArrayList;
import java.util.List;

/**
 * Shows photo cards. The adapter only displays photos; saving and removing
 * favorites is left to the screen through {@link OnFavoriteClickListener}.
 */
public class PhotoAdapter extends RecyclerView.Adapter<PhotoAdapter.PhotoViewHolder> {

    /** Payload used to refresh only the heart, without reloading the image. */
    private static final Object PAYLOAD_FAVORITE = new Object();

    /** Called when the heart on a card is tapped. */
    public interface OnFavoriteClickListener {
        void onFavoriteClick(Photo photo, int position);
    }

    private final List<Photo> photos = new ArrayList<>();
    private final OnFavoriteClickListener listener;

    public PhotoAdapter(OnFavoriteClickListener listener) {
        this.listener = listener;
        setHasStableIds(true);
    }

    /** Replaces the shown photos with a copy of the given list. */
    public void submitList(List<Photo> newPhotos) {
        photos.clear();
        if (newPhotos != null) {
            photos.addAll(newPhotos);
        }
        notifyDataSetChanged();
    }

    /** Redraws the heart of one photo after its saved state changed. */
    public void notifyFavoriteChanged(Photo photo) {
        int index = photos.indexOf(photo);
        if (index != RecyclerView.NO_POSITION) {
            notifyItemChanged(index, PAYLOAD_FAVORITE);
        }
    }

    /** Removes a photo and returns where it was, or NO_POSITION if absent. */
    public int removePhoto(Photo photo) {
        int index = photos.indexOf(photo);
        if (index != RecyclerView.NO_POSITION) {
            photos.remove(index);
            notifyItemRemoved(index);
        }
        return index;
    }

    /** Puts a photo back at a position, for example after undoing a removal. */
    public void insertPhoto(int position, Photo photo) {
        int safePosition = Math.max(0, Math.min(position, photos.size()));
        photos.add(safePosition, photo);
        notifyItemInserted(safePosition);
    }

    public List<Photo> getPhotos() {
        return new ArrayList<>(photos);
    }

    @Override
    public long getItemId(int position) {
        return PhotoListUtils.stableIdFor(photos.get(position));
    }

    @Override
    public int getItemCount() {
        return photos.size();
    }

    @NonNull
    @Override
    public PhotoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_photo, parent, false);
        return new PhotoViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull PhotoViewHolder holder, int position, @NonNull List<Object> payloads) {
        if (payloads.contains(PAYLOAD_FAVORITE)) {
            holder.bindFavorite(photos.get(position));
        } else {
            onBindViewHolder(holder, position);
        }
    }

    @Override
    public void onBindViewHolder(@NonNull PhotoViewHolder holder, int position) {
        Photo photo = photos.get(position);

        Glide.with(holder.imageView)
                .load(PicsumUrls.thumbnailFor(photo))
                .placeholder(R.drawable.placeholder)
                .error(R.drawable.error)
                .into(holder.imageView);

        String author = photo.getAuthor();
        holder.authorTextView.setText(author == null || author.trim().isEmpty()
                ? holder.itemView.getContext().getString(R.string.unknown_photographer)
                : author.trim());
        holder.bindFavorite(photo);

        holder.likeButton.setOnClickListener(v -> {
            int adapterPosition = holder.getBindingAdapterPosition();
            if (adapterPosition == RecyclerView.NO_POSITION || listener == null) {
                return;
            }
            listener.onFavoriteClick(photos.get(adapterPosition), adapterPosition);
        });
    }

    @Override
    public void onViewRecycled(@NonNull PhotoViewHolder holder) {
        super.onViewRecycled(holder);
        Glide.with(holder.imageView).clear(holder.imageView);
    }

    static class PhotoViewHolder extends RecyclerView.ViewHolder {
        final ImageView imageView;
        final ImageView likeButton;
        final TextView authorTextView;

        PhotoViewHolder(@NonNull View itemView) {
            super(itemView);
            imageView = itemView.findViewById(R.id.imageView);
            likeButton = itemView.findViewById(R.id.likeButton);
            authorTextView = itemView.findViewById(R.id.authorTextView);
        }

        void bindFavorite(Photo photo) {
            boolean liked = photo.isLiked();
            likeButton.setImageResource(liked ? R.drawable.liked : R.drawable.unliked);
            likeButton.setContentDescription(itemView.getContext().getString(
                    liked ? R.string.action_remove_favorite : R.string.action_add_favorite));
        }
    }
}
