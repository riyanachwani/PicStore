package com.example.photoalbumapp;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.io.IOException;
import java.net.UnknownHostException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import okhttp3.MediaType;
import okhttp3.Request;
import okhttp3.ResponseBody;
import okio.Timeout;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class PhotoRepositoryTest {

    /** A call that answers straight away with a fixed response or failure. */
    private static final class FakeCall implements Call<List<Photo>> {
        private final Response<List<Photo>> response;
        private final Throwable failure;
        private boolean canceled;

        FakeCall(Response<List<Photo>> response, Throwable failure) {
            this.response = response;
            this.failure = failure;
        }

        @Override
        public Response<List<Photo>> execute() throws IOException {
            return response;
        }

        @Override
        public void enqueue(Callback<List<Photo>> callback) {
            if (failure != null) {
                callback.onFailure(this, failure);
            } else {
                callback.onResponse(this, response);
            }
        }

        @Override
        public boolean isExecuted() {
            return true;
        }

        @Override
        public void cancel() {
            canceled = true;
        }

        @Override
        public boolean isCanceled() {
            return canceled;
        }

        @Override
        public Call<List<Photo>> clone() {
            return new FakeCall(response, failure);
        }

        @Override
        public Request request() {
            return new Request.Builder().url("https://picsum.photos/v2/list").build();
        }

        @Override
        public Timeout timeout() {
            return Timeout.NONE;
        }
    }

    /** Fake API that records the last request and returns a prepared call. */
    private static final class FakeApi implements PhotoApiService {
        FakeCall next;
        int lastPage;
        int lastLimit;

        @Override
        public Call<List<Photo>> getPhotos(int page, int limit) {
            lastPage = page;
            lastLimit = limit;
            return next;
        }
    }

    /** Records what the repository reported. */
    private static final class Recorder implements PhotoRepository.PhotoFetchCallback {
        List<Photo> photos;
        Boolean lastPage;
        LoadError error;
        int calls;

        @Override
        public void onSuccess(List<Photo> photos, boolean isLastPage) {
            this.photos = photos;
            this.lastPage = isLastPage;
            calls++;
        }

        @Override
        public void onFailure(LoadError error) {
            this.error = error;
            calls++;
        }
    }

    private static List<Photo> page(int count) {
        List<Photo> photos = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            photos.add(new Photo(String.valueOf(i), "Author " + i, "https://picsum.photos/id/" + i + "/10/10"));
        }
        return photos;
    }

    private final FakeApi api = new FakeApi();
    private final PhotoRepository repository = new PhotoRepository(api);

    @Test
    public void fullPageIsNotTheLastPage() {
        api.next = new FakeCall(Response.success(page(30)), null);
        Recorder recorder = new Recorder();

        repository.fetchPhotos(2, 30, recorder);

        assertEquals(2, api.lastPage);
        assertEquals(30, api.lastLimit);
        assertEquals(30, recorder.photos.size());
        assertFalse(recorder.lastPage);
        assertNull(recorder.error);
    }

    @Test
    public void shortPageIsTheLastPage() {
        api.next = new FakeCall(Response.success(page(5)), null);
        Recorder recorder = new Recorder();

        repository.fetchPhotos(34, 30, recorder);

        assertTrue(recorder.lastPage);
    }

    @Test
    public void invalidPhotosAreDroppedButStillCountTowardsTheFullPage() {
        List<Photo> photos = page(3);
        photos.add(new Photo(null, "No id", "https://x.com/a.jpg"));
        api.next = new FakeCall(Response.success(photos), null);
        Recorder recorder = new Recorder();

        repository.fetchPhotos(1, 4, recorder);

        assertEquals(3, recorder.photos.size());
        assertFalse(recorder.lastPage);
    }

    @Test
    public void serverErrorIsReported() {
        api.next = new FakeCall(Response.error(503,
                ResponseBody.create(MediaType.parse("text/plain"), "down")), null);
        Recorder recorder = new Recorder();

        repository.fetchPhotos(1, 30, recorder);

        assertEquals(LoadError.SERVER, recorder.error);
    }

    @Test
    public void emptyBodyIsABadResponse() {
        api.next = new FakeCall(Response.success((List<Photo>) null), null);
        Recorder recorder = new Recorder();

        repository.fetchPhotos(1, 30, recorder);

        assertEquals(LoadError.BAD_RESPONSE, recorder.error);
    }

    @Test
    public void offlineIsReported() {
        api.next = new FakeCall(null, new UnknownHostException("picsum.photos"));
        Recorder recorder = new Recorder();

        repository.fetchPhotos(1, 30, recorder);

        assertEquals(LoadError.NO_CONNECTION, recorder.error);
    }

    @Test
    public void cancelledCallReportsNothing() {
        FakeCall call = new FakeCall(Response.success(page(30)), null);
        call.cancel();
        api.next = call;
        Recorder recorder = new Recorder();

        repository.fetchPhotos(1, 30, recorder);

        assertEquals(0, recorder.calls);
    }

    @Test
    public void invalidArgumentsAreRejected() {
        api.next = new FakeCall(Response.success(page(1)), null);
        for (int[] args : Arrays.asList(new int[]{0, 30}, new int[]{1, 0}, new int[]{1, 101})) {
            try {
                repository.fetchPhotos(args[0], args[1], new Recorder());
                throw new AssertionError("Expected rejection for page " + args[0] + ", limit " + args[1]);
            } catch (IllegalArgumentException expected) {
                // ok
            }
        }
    }

    @Test(expected = IllegalArgumentException.class)
    public void missingCallbackIsRejected() {
        repository.fetchPhotos(1, 30, null);
    }
}
