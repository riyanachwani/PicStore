package com.example.photoalbumapp;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class PhotoDetailArgsTest {

    @Test
    public void rebuildsAValidPhoto() {
        Photo photo = PhotoDetailArgs.toPhoto(" 12 ", "Paul Jarvis",
                "https://picsum.photos/id/12/2500/1667", 2500, 1667, true);
        assertNotNull(photo);
        assertEquals("12", photo.getApiId());
        assertEquals("Paul Jarvis", photo.getAuthor());
        assertEquals(2500, photo.getWidth());
        assertEquals(1667, photo.getHeight());
        assertTrue(photo.isLiked());
    }

    @Test
    public void refusesMissingOrBlankId() {
        assertNull(PhotoDetailArgs.toPhoto(null, "A", "https://x/y.jpg", 0, 0, false));
        assertNull(PhotoDetailArgs.toPhoto("  ", "A", "https://x/y.jpg", 0, 0, false));
    }

    @Test
    public void refusesNonWebAddresses() {
        assertNull(PhotoDetailArgs.toPhoto("1", "A", null, 0, 0, false));
        assertNull(PhotoDetailArgs.toPhoto("1", "A", "file:///sdcard/a.jpg", 0, 0, false));
        assertNull(PhotoDetailArgs.toPhoto("1", "A", "javascript:alert(1)", 0, 0, false));
    }

    @Test
    public void keepsAMissingAuthorForTheScreenToReplace() {
        Photo photo = PhotoDetailArgs.toPhoto("1", null, "https://x/y.jpg", 0, 0, false);
        assertNotNull(photo);
        assertNull(photo.getAuthor());
    }
}
