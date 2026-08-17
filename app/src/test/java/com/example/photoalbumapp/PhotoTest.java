package com.example.photoalbumapp;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class PhotoTest {

    @Test
    public void photosWithTheSameIdAreEqual() {
        Photo a = new Photo("5", "A", "https://x.com/a.jpg");
        Photo b = new Photo("5", "B", "https://x.com/b.jpg");
        b.setLiked(true);
        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    public void photosWithDifferentIdsAreNotEqual() {
        assertNotEquals(new Photo("5", "A", "u"), new Photo("6", "A", "u"));
    }

    @Test
    public void toggleLikeFlipsAndReturnsTheNewState() {
        Photo photo = new Photo("5", "A", "u");
        assertFalse(photo.isLiked());
        assertTrue(photo.toggleLike());
        assertFalse(photo.toggleLike());
    }

    @Test
    public void readsSizeFromApiJson() {
        Photo photo = new com.google.gson.Gson().fromJson(
                "{\"id\":\"0\",\"author\":\"Alejandro Escamilla\",\"width\":5000,\"height\":3333,"
                        + "\"download_url\":\"https://picsum.photos/id/0/5000/3333\"}", Photo.class);
        assertEquals(5000, photo.getWidth());
        assertEquals(3333, photo.getHeight());
        assertEquals("0", photo.getApiId());
    }

    @Test
    public void setSizeTreatsNegativeAsUnknown() {
        Photo photo = new Photo("1", "A", "https://x");
        photo.setSize(-5, 200);
        assertEquals(0, photo.getWidth());
        assertEquals(200, photo.getHeight());
    }
}
