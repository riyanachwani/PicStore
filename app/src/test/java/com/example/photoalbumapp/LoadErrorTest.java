package com.example.photoalbumapp;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;

import com.google.gson.JsonSyntaxException;
import com.google.gson.stream.MalformedJsonException;

import org.junit.Test;

import java.io.IOException;
import java.net.ConnectException;
import java.net.SocketTimeoutException;
import java.net.UnknownHostException;

public class LoadErrorTest {

    @Test
    public void tooManyRequestsIsRateLimited() {
        assertEquals(LoadError.RATE_LIMITED, LoadError.fromHttpCode(429));
    }

    @Test
    public void serverErrorsAreServer() {
        assertEquals(LoadError.SERVER, LoadError.fromHttpCode(500));
        assertEquals(LoadError.SERVER, LoadError.fromHttpCode(503));
    }

    @Test
    public void otherClientErrorsAreBadResponse() {
        assertEquals(LoadError.BAD_RESPONSE, LoadError.fromHttpCode(404));
        assertEquals(LoadError.BAD_RESPONSE, LoadError.fromHttpCode(400));
    }

    @Test
    public void timeoutIsTimeout() {
        assertEquals(LoadError.TIMEOUT, LoadError.fromThrowable(new SocketTimeoutException("slow")));
    }

    @Test
    public void noNetworkIsNoConnection() {
        assertEquals(LoadError.NO_CONNECTION, LoadError.fromThrowable(new UnknownHostException("picsum.photos")));
        assertEquals(LoadError.NO_CONNECTION, LoadError.fromThrowable(new ConnectException("refused")));
        assertEquals(LoadError.NO_CONNECTION, LoadError.fromThrowable(new IOException("reset")));
    }

    @Test
    public void brokenJsonIsBadResponseEvenThoughItIsAnIOException() {
        assertEquals(LoadError.BAD_RESPONSE, LoadError.fromThrowable(new MalformedJsonException("bad")));
        assertEquals(LoadError.BAD_RESPONSE, LoadError.fromThrowable(new JsonSyntaxException("bad")));
    }

    @Test
    public void anythingElseIsUnknown() {
        assertEquals(LoadError.UNKNOWN, LoadError.fromThrowable(new IllegalStateException()));
        assertEquals(LoadError.UNKNOWN, LoadError.fromThrowable(null));
    }

    @Test
    public void onlyOfflineAndTimeoutAreConnectionProblems() {
        for (LoadError error : LoadError.values()) {
            boolean expected = error == LoadError.NO_CONNECTION || error == LoadError.TIMEOUT;
            assertEquals(error.name(), expected, error.isConnectionProblem());
        }
    }

    @Test
    public void everyErrorHasItsOwnMessage() {
        LoadError[] errors = LoadError.values();
        for (int i = 0; i < errors.length; i++) {
            for (int j = i + 1; j < errors.length; j++) {
                assertNotEquals(errors[i].getMessageRes(), errors[j].getMessageRes());
            }
        }
    }
}
