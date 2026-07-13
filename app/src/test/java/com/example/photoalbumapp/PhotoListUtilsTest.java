package com.example.photoalbumapp;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;

public class PhotoListUtilsTest {

    private static Photo photo(String id) {
        return new Photo(id, "Author " + id, "https://picsum.photos/id/" + id + "/10/10");
    }

    @Test
    public void appendUnique_addsOnlyNewPhotosInOrder() {
        List<Photo> current = new ArrayList<>(Arrays.asList(photo("1"), photo("2")));
        int added = PhotoListUtils.appendUnique(current, Arrays.asList(photo("2"), photo("3"), photo("4"), photo("3")));

        assertEquals(2, added);
        assertEquals(4, current.size());
        assertEquals("3", current.get(2).getApiId());
        assertEquals("4", current.get(3).getApiId());
    }

    @Test
    public void appendUnique_nullOrEmptyAddsNothing() {
        List<Photo> current = new ArrayList<>(Collections.singletonList(photo("1")));
        assertEquals(0, PhotoListUtils.appendUnique(current, null));
        assertEquals(0, PhotoListUtils.appendUnique(current, new ArrayList<>()));
        assertEquals(1, current.size());
    }

    @Test
    public void applyFavorites_marksSavedAndClearsOthers() {
        Photo saved = photo("1");
        Photo notSaved = photo("2");
        notSaved.setLiked(true); // was saved before, now removed elsewhere

        PhotoListUtils.applyFavorites(Arrays.asList(saved, notSaved), new HashSet<>(Collections.singletonList("1")));

        assertTrue(saved.isLiked());
        assertFalse(notSaved.isLiked());
    }

    @Test
    public void applyFavorites_nullIdsClearsEverything() {
        Photo photo = photo("1");
        photo.setLiked(true);
        PhotoListUtils.applyFavorites(Collections.singletonList(photo), null);
        assertFalse(photo.isLiked());
    }

    @Test
    public void stableId_isThePicsumNumber() {
        assertEquals(237L, PhotoListUtils.stableIdFor(photo("237")));
    }

    @Test
    public void stableId_forOtherIdsIsConsistentAndDoesNotClashWithNumbers() {
        Photo a = new Photo("abc", "A", "https://x.com/a.jpg");
        Photo sameId = new Photo("abc", "B", "https://x.com/b.jpg");
        assertEquals(PhotoListUtils.stableIdFor(a), PhotoListUtils.stableIdFor(sameId));
        assertNotEquals(PhotoListUtils.stableIdFor(a), PhotoListUtils.stableIdFor(photo("1")));
        assertTrue(PhotoListUtils.stableIdFor(a) > 0xffffffffL);
    }
}
