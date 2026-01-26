package com.example.photoalbumapp;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface PhotoDao {

    /** Saves a photo; saving one that is already stored replaces it. */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(Photo photo);

    @Update
    void update(Photo photo);

    /** Saved photos, newest first. */
    @Query("SELECT * FROM photos WHERE isLiked = 1 ORDER BY localId DESC")
    List<Photo> getFavoritePhotos();

    /** Ids of every saved photo, used to mark hearts in the main list. */
    @Query("SELECT apiId FROM photos WHERE isLiked = 1")
    List<String> getFavoriteIds();

    @Query("SELECT * FROM photos")
    List<Photo> getAllPhotos();

    @Query("SELECT * FROM photos WHERE apiId = :photoId LIMIT 1")
    Photo getPhotoById(String photoId);

    @Query("DELETE FROM photos WHERE apiId = :photoId")
    void deletePhotoById(String photoId);

    @Query("DELETE FROM photos")
    void deleteAllPhotos();
}
