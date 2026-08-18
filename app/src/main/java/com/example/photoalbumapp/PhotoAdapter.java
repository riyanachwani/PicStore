package com.example.photoalbumapp;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.resource.drawable.DrawableTransitionOptions;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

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
    /** The saved state each row was last drawn with, to redraw only changed hearts. */
    private final List<Boolean> boundLiked = new ArrayList<>();
    /** Called when a card itself is tapped, to open the photo. */
    public interface OnPhotoClickListener {
        void onPhotoClick(Photo photo);
    }

    private final OnFavoriteClickListener listener;
    private final OnPhotoClickListener photoClickListener;

    public PhotoAdapter(OnFavoriteClickListener listener) {
        this(listener, null);
    }

    public PhotoAdapter(OnFavoriteClickListener listener, OnPhotoClickListener photoClickListener) {
        this.listener = listener;
        this.photoClickListener = photoClickListener;
        setHasStableIds(true);
    }

    /**
     * Shows a copy of the given list. When the new list is the current one
     * with more photos added at the end (a new page), only the new rows are
     * inserted and only hearts that changed are redrawn, so images do not
     * flicker or reload.
     */
    public void submitList(List<Photo> newPhotos) {
        List<Photo> incoming = newPhotos == null ? new ArrayList<>() : newPhotos;
        if (continuesCurrentList(incoming)) {
            int oldSize = photos.size();
            for (int i = 0; i < oldSize; i++) {
                Photo photo = incoming.get(i);
                photos.set(i, photo);
                if (boundLiked.get(i) != photo.isLiked()) {
                    boundLiked.set(i, photo.isLiked());
                    notifyItemChanged(i, PAYLOAD_FAVORITE);
                }
            }
            if (incoming.size() > oldSize) {
                for (int i = oldSize; i < incoming.size(); i++) {
                    photos.add(incoming.get(i));
                    boundLiked.add(incoming.get(i).isLiked());
                }
                notifyItemRangeInserted(oldSize, incoming.size() - oldSize);
            }
            return;
        }
        photos.clear();
        boundLiked.clear();
        for (Photo photo : incoming) {
            photos.add(photo);
            boundLiked.add(photo.isLiked());
        }
        notifyDataSetChanged();
    }

    private boolean continuesCurrentList(List<Photo> incoming) {
        if (photos.isEmpty() || incoming.size() < photos.size()) {
            return false;
        }
        for (int i = 0; i < photos.size(); i++) {
            if (!Objects.equals(photos.get(i).getApiId(), incoming.get(i).getApiId())) {
                return false;
            }
        }
        return true;
    }

    /** Redraws the heart of one photo after its saved state changed. */
    public void notifyFavoriteChanged(Photo photo) {
        int index = photos.indexOf(photo);
        if (index != RecyclerView.NO_POSITION) {
            boundLiked.set(index, photos.get(index).isLiked());
            notifyItemChanged(index, PAYLOAD_FAVORITE);
        }
    }

    /** Removes a photo and returns where it was, or NO_POSITION if absent. */
    public int removePhoto(Photo photo) {
        int index = photos.indexOf(photo);
        if (index != RecyclerView.NO_POSITION) {
            photos.remove(index);
            boundLiked.remove(index);
            notifyItemRemoved(index);
        }
        return index;
    }

    /** Puts a photo back at a position, for example after undoing a removal. */
    public void insertPhoto(int position, Photo photo) {
        int safePosition = Math.max(0, Math.min(position, photos.size()));
        photos.add(safePosition, photo);
        boundLiked.add(safePosition, photo.isLiked());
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
                .placeholder(R.drawable.photo_placeholder)
                .error(R.drawable.photo_error)
                .transition(DrawableTransitionOptions.withCrossFade())
                .into(holder.imageView);

        Context context = holder.itemView.getContext();
        String author = photo.getAuthor();
        String shownAuthor = author == null || author.trim().isEmpty()
                ? context.getString(R.string.unknown_photographer)
                : author.trim();
        holder.authorTextView.setText(shownAuthor);
        holder.photoNumberText.setText(context.getString(R.string.photo_number, photo.getApiId()));
        holder.imageView.setContentDescription(context.getString(R.string.photo_content_description, shownAuthor));
        holder.bindFavorite(photo);

        holder.likeButton.setOnClickListener(v -> {
            int adapterPosition = holder.getBindingAdapterPosition();
            if (adapterPosition == RecyclerView.NO_POSITION || listener == null) {
                return;
            }
            listener.onFavoriteClick(photos.get(adapterPosition), adapterPosition);
        });

        holder.itemView.setOnClickListener(v -> {
            int adapterPosition = holder.getBindingAdapterPosition();
            if (adapterPosition == RecyclerView.NO_POSITION || photoClickListener == null) {
                return;
            }
            photoClickListener.onPhotoClick(photos.get(adapterPosition));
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
        final TextView photoNumberText;

        PhotoViewHolder(@NonNull View itemView) {
            super(itemView);
            imageView = itemView.findViewById(R.id.imageView);
            likeButton = itemView.findViewById(R.id.likeButton);
            authorTextView = itemView.findViewById(R.id.authorTextView);
            photoNumberText = itemView.findViewById(R.id.photoNumberText);
        }

        void bindFavorite(Photo photo) {
            boolean liked = photo.isLiked();
            likeButton.setImageResource(liked ? R.drawable.ic_favorite : R.drawable.ic_favorite_border);
            likeButton.setContentDescription(itemView.getContext().getString(
                    liked ? R.string.action_remove_favorite : R.string.action_add_favorite));
        }
    }
}
