package com.example.photoalbumapp;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.Arrays;
import java.util.List;

public class PhotoValidatorTest {

    @Test
    public void photoWithIdAndWebAddressIsValid() {
        assertTrue(PhotoValidator.isValid(new Photo("1", "A", "https://picsum.photos/id/1/10/10")));
        assertTrue(PhotoValidator.isValid(new Photo("1", null, "http://example.com/1.jpg")));
    }

    @Test
    public void missingOrBlankIdIsInvalid() {
        assertFalse(PhotoValidator.isValid(new Photo(null, "A", "https://x.com/a.jpg")));
        assertFalse(PhotoValidator.isValid(new Photo("  ", "A", "https://x.com/a.jpg")));
    }

    @Test
    public void missingOrNonWebAddressIsInvalid() {
        assertFalse(PhotoValidator.isValid(new Photo("1", "A", null)));
        assertFalse(PhotoValidator.isValid(new Photo("1", "A", "")));
        assertFalse(PhotoValidator.isValid(new Photo("1", "A", "file:///sdcard/a.jpg")));
        assertFalse(PhotoValidator.isValid(new Photo("1", "A", "javascript:alert(1)")));
    }

    @Test
    public void nullPhotoIsInvalid() {
        assertFalse(PhotoValidator.isValid(null));
    }

    @Test
    public void keepValid_dropsBadEntriesAndRepeatsInOrder() {
        Photo first = new Photo("1", "A", "https://x.com/1.jpg");
        Photo bad = new Photo(null, "B", "https://x.com/2.jpg");
        Photo second = new Photo("3", "C", "https://x.com/3.jpg");
        Photo repeat = new Photo("1", "A again", "https://x.com/1b.jpg");

        List<Photo> result = PhotoValidator.keepValid(Arrays.asList(first, bad, null, second, repeat));

        assertEquals(2, result.size());
        assertEquals("1", result.get(0).getApiId());
        assertEquals("A", result.get(0).getAuthor());
        assertEquals("3", result.get(1).getApiId());
    }

    @Test
    public void keepValid_nullPageIsEmpty() {
        assertTrue(PhotoValidator.keepValid(null).isEmpty());
    }
}
