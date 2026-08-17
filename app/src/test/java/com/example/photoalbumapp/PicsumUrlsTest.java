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

    @Test
    public void detailFor_scalesLargePhotosDownKeepingShape() {
        Photo photo = new Photo("10", "Paul Jarvis", "https://picsum.photos/id/10/2500/1667");
        photo.setSize(2500, 1667);
        assertEquals("https://picsum.photos/id/10/1600/1067", PicsumUrls.detailFor(photo, 1600));
    }

    @Test
    public void detailFor_handlesPortraitPhotos() {
        Photo photo = new Photo("7", "A", "https://picsum.photos/id/7/3000/4000");
        photo.setSize(3000, 4000);
        assertEquals("https://picsum.photos/id/7/1200/1600", PicsumUrls.detailFor(photo, 1600));
    }

    @Test
    public void detailFor_neverScalesSmallPhotosUp() {
        Photo photo = new Photo("3", "A", "https://picsum.photos/id/3/800/600");
        photo.setSize(800, 600);
        assertEquals("https://picsum.photos/id/3/800/600", PicsumUrls.detailFor(photo, 1600));
    }

    @Test
    public void detailFor_fallsBackToDownloadWhenSizeUnknown() {
        Photo photo = new Photo("3", "A", "https://picsum.photos/id/3/800/600");
        assertEquals("https://picsum.photos/id/3/800/600", PicsumUrls.detailFor(photo, 1600));
        assertNull(PicsumUrls.detailFor(null, 1600));
    }

    @Test
    public void detailFor_fallsBackForNonPicsumIds() {
        Photo photo = new Photo("abc", "A", "https://example.com/a.jpg");
        photo.setSize(4000, 3000);
        assertEquals("https://example.com/a.jpg", PicsumUrls.detailFor(photo, 1600));
    }
}
