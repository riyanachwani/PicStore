package com.example.photoalbumapp;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class PicsumUrlsTest {

    @Test
    public void sized_buildsResizeAddress() {
        assertEquals("https://picsum.photos/id/237/600/400", PicsumUrls.sized("237", 600, 400));
    }

    @Test
    public void sized_trimsTheId() {
        assertEquals("https://picsum.photos/id/5/10/10", PicsumUrls.sized(" 5 ", 10, 10));
    }

    @Test
    public void sized_rejectsNonNumericIds() {
        assertNull(PicsumUrls.sized("abc", 100, 100));
        assertNull(PicsumUrls.sized("1/../2", 100, 100));
        assertNull(PicsumUrls.sized("", 100, 100));
        assertNull(PicsumUrls.sized(null, 100, 100));
    }

    @Test
    public void sized_rejectsOutOfRangeSizes() {
        assertNull(PicsumUrls.sized("1", 0, 100));
        assertNull(PicsumUrls.sized("1", 100, -5));
        assertNull(PicsumUrls.sized("1", 5001, 100));
    }

    @Test
    public void thumbnailFor_usesResizedImageForPicsumPhotos() {
        Photo photo = new Photo("42", "Someone", "https://picsum.photos/id/42/5000/3333");
        assertEquals("https://picsum.photos/id/42/" + PicsumUrls.THUMBNAIL_WIDTH + "/" + PicsumUrls.THUMBNAIL_HEIGHT,
                PicsumUrls.thumbnailFor(photo));
    }

    @Test
    public void thumbnailFor_fallsBackToOriginalAddress() {
        Photo photo = new Photo("not-a-number", "Someone", "https://example.com/a.jpg");
        assertEquals("https://example.com/a.jpg", PicsumUrls.thumbnailFor(photo));
    }

    @Test
    public void thumbnailFor_nullPhotoGivesNull() {
        assertNull(PicsumUrls.thumbnailFor(null));
    }

    @Test
    public void isPicsumId_acceptsDigitsOnly() {
        assertTrue(PicsumUrls.isPicsumId("0"));
        assertTrue(PicsumUrls.isPicsumId("1084"));
        assertFalse(PicsumUrls.isPicsumId("12a"));
        assertFalse(PicsumUrls.isPicsumId("-1"));
        assertFalse(PicsumUrls.isPicsumId("12345678901"));
    }
}
