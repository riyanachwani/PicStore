package com.example.photoalbumapp;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.Arrays;
import java.util.List;

public class PhotoFilterTest {

    private static Photo photo(String id, String author) {
        return new Photo(id, author, "https://picsum.photos/id/" + id + "/100/100");
    }

    private final List<Photo> photos = Arrays.asList(
            photo("1", "Alejandro Escamilla"),
            photo("10", "Paul Jarvis"),
            photo("21", "Alejandro Escamilla"),
            photo("100", "Tina Rataj"),
            photo("7", null));

    @Test
    public void normalize_trimsCollapsesSpacesAndLowercases() {
        assertEquals("paul jarvis", PhotoFilter.normalize("  Paul    JARVIS "));
    }

    @Test
    public void normalize_nullBecomesEmpty() {
        assertEquals("", PhotoFilter.normalize(null));
    }

    @Test
    public void emptyQuery_returnsEveryPhotoInOrder() {
        assertEquals(photos, PhotoFilter.filter(photos, "   "));
    }

    @Test
    public void matchesAuthorIgnoringCase() {
        List<Photo> result = PhotoFilter.filter(photos, "alejandro");
        assertEquals(2, result.size());
        assertEquals("1", result.get(0).getApiId());
        assertEquals("21", result.get(1).getApiId());
    }

    @Test
    public void matchesPartOfAuthorName() {
        List<Photo> result = PhotoFilter.filter(photos, "jarv");
        assertEquals(1, result.size());
        assertEquals("10", result.get(0).getApiId());
    }

    @Test
    public void extraSpacesInQueryStillMatch() {
        assertEquals(1, PhotoFilter.filter(photos, "paul   jarvis").size());
    }

    @Test
    public void idMatchesFromTheStartOnly() {
        List<Photo> result = PhotoFilter.filter(photos, "10");
        assertEquals(2, result.size());
        assertEquals("10", result.get(0).getApiId());
        assertEquals("100", result.get(1).getApiId());
    }

    @Test
    public void idDoesNotMatchInTheMiddle() {
        // "1" must not match 21 just because 21 contains a 1.
        List<Photo> result = PhotoFilter.filter(photos, "1");
        for (Photo photo : result) {
            assertTrue(photo.getApiId().startsWith("1"));
        }
        assertEquals(3, result.size());
    }

    @Test
    public void photoWithoutAuthorCanStillMatchById() {
        assertTrue(PhotoFilter.matches(photos.get(4), "7"));
        assertFalse(PhotoFilter.matches(photos.get(4), "tina"));
    }

    @Test
    public void noMatchGivesEmptyList() {
        assertTrue(PhotoFilter.filter(photos, "nobody").isEmpty());
    }

    @Test
    public void nullListGivesEmptyList() {
        assertTrue(PhotoFilter.filter(null, "a").isEmpty());
    }
}
