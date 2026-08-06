package com.example.photoalbumapp;

import androidx.annotation.NonNull;
import androidx.annotation.StringRes;

import com.google.gson.JsonParseException;
import com.google.gson.stream.MalformedJsonException;

import java.io.IOException;
import java.net.SocketTimeoutException;

/**
 * The reasons a photo page can fail to load, each with a message that makes
 * sense to the person using the app.
 */
public enum LoadError {
    NO_CONNECTION(R.string.error_no_connection),
    TIMEOUT(R.string.error_timeout),
    RATE_LIMITED(R.string.error_rate_limited),
    SERVER(R.string.error_server),
    BAD_RESPONSE(R.string.error_bad_response),
    UNKNOWN(R.string.error_unknown);

    private static final int HTTP_TOO_MANY_REQUESTS = 429;
    private static final int HTTP_SERVER_ERROR = 500;

    @StringRes
    private final int messageRes;

    LoadError(@StringRes int messageRes) {
        this.messageRes = messageRes;
    }

    @StringRes
    public int getMessageRes() {
        return messageRes;
    }

    /** True when the problem is the connection rather than the server or the data. */
    public boolean isConnectionProblem() {
        return this == NO_CONNECTION || this == TIMEOUT;
    }

    /** Maps a failed (non-2xx) HTTP status code to a load error. */
    @NonNull
    public static LoadError fromHttpCode(int code) {
        if (code == HTTP_TOO_MANY_REQUESTS) {
            return RATE_LIMITED;
        }
        if (code >= HTTP_SERVER_ERROR) {
            return SERVER;
        }
        return BAD_RESPONSE;
    }

    /** Maps an exception thrown while calling the API to a load error. */
    @NonNull
    public static LoadError fromThrowable(Throwable throwable) {
        if (throwable instanceof SocketTimeoutException) {
            return TIMEOUT;
        }
        // Gson reports broken JSON as an IOException subclass, so check it first.
        if (throwable instanceof MalformedJsonException || throwable instanceof JsonParseException) {
            return BAD_RESPONSE;
        }
        if (throwable instanceof IOException) {
            return NO_CONNECTION;
        }
        return UNKNOWN;
    }
}
