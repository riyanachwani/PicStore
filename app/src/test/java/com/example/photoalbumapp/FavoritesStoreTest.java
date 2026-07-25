package com.example.photoalbumapp;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.Executor;

public class FavoritesStoreTest {

    /** In-memory DAO keyed by Picsum id, like the unique index in the real table. */
    private static final class FakeDao implements PhotoDao {
        final Map<String, Photo> rows = new LinkedHashMap<>();
        boolean fail;

        private void check() {
            if (fail) {
                throw new IllegalStateException("disk full");
            }
        }

        @Override
        public void insert(Photo photo) {
            check();
            rows.put(photo.getApiId(), photo);
        }

        @Override
        public void update(Photo photo) {
            check();
            rows.put(photo.getApiId(), photo);
        }

        @Override
        public List<Photo> getFavoritePhotos() {
            check();
            List<Photo> result = new ArrayList<>();
            for (Photo photo : rows.values()) {
                if (photo.isLiked()) {
                    result.add(photo);
                }
            }
            return result;
        }

        @Override
        public List<String> getFavoriteIds() {
            check();
            return new ArrayList<>(rows.keySet());
        }

        @Override
        public List<Photo> getAllPhotos() {
            check();
            return new ArrayList<>(rows.values());
        }

        @Override
        public Photo getPhotoById(String photoId) {
            check();
            return rows.get(photoId);
        }

        @Override
        public void deletePhotoById(String photoId) {
            check();
            rows.remove(photoId);
        }

        @Override
        public void deleteAllPhotos() {
            check();
            rows.clear();
        }
    }

    private static final Executor DIRECT = Runnable::run;

    private final FakeDao dao = new FakeDao();
    private final FavoritesStore store = new FavoritesStore(dao, DIRECT, DIRECT);

    private static Photo photo(String id) {
        return new Photo(id, "Author " + id, "https://picsum.photos/id/" + id + "/10/10");
    }

    @Test
    public void savingStoresALikedCopy() {
        Photo photo = photo("7");
        Boolean[] stored = new Boolean[1];

        store.setFavorite(photo, true, result -> stored[0] = result);

        assertTrue(stored[0]);
        assertTrue(dao.rows.get("7").isLiked());
        assertEquals("Author 7", dao.rows.get("7").getAuthor());
    }

    @Test
    public void savingTwiceKeepsOneRow() {
        store.setFavorite(photo("7"), true, null);
        store.setFavorite(photo("7"), true, null);
        assertEquals(1, dao.rows.size());
    }

    @Test
    public void removingDeletesTheRow() {
        store.setFavorite(photo("7"), true, null);
        Boolean[] stored = new Boolean[1];

        store.setFavorite(photo("7"), false, result -> stored[0] = result);

        assertTrue(stored[0]);
        assertTrue(dao.rows.isEmpty());
    }

    @Test
    public void databaseFailureIsReportedNotThrown() {
        dao.fail = true;
        Boolean[] stored = new Boolean[1];

        store.setFavorite(photo("7"), true, result -> stored[0] = result);

        assertFalse(stored[0]);
    }

    @Test
    public void loadFavoritesMarksEveryPhotoLiked() {
        store.setFavorite(photo("1"), true, null);
        store.setFavorite(photo("2"), true, null);
        List<List<Photo>> loaded = new ArrayList<>();

        store.loadFavorites(loaded::add);

        assertEquals(2, loaded.get(0).size());
        for (Photo photo : loaded.get(0)) {
            assertTrue(photo.isLiked());
        }
    }

    @Test
    public void loadFavoritesReportsNullWhenTheDatabaseFails() {
        dao.fail = true;
        List<List<Photo>> loaded = new ArrayList<>();
        loaded.add(new ArrayList<>());

        store.loadFavorites(result -> loaded.set(0, result));

        assertNull(loaded.get(0));
    }

    @Test
    public void loadFavoriteIdsReturnsSavedIds() {
        store.setFavorite(photo("1"), true, null);
        store.setFavorite(photo("9"), true, null);
        List<Set<String>> loaded = new ArrayList<>();

        store.loadFavoriteIds(loaded::add);

        assertEquals(2, loaded.get(0).size());
        assertTrue(loaded.get(0).contains("9"));
    }

    @Test
    public void loadFavoriteIdsIsEmptyWhenTheDatabaseFails() {
        dao.fail = true;
        List<Set<String>> loaded = new ArrayList<>();

        store.loadFavoriteIds(loaded::add);

        assertTrue(loaded.get(0).isEmpty());
    }
}
