package com.example.photoalbumapp;

import android.os.Handler;
import android.os.Looper;

import java.util.concurrent.Executor;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * One shared background thread for database work and a main-thread executor
 * for posting results back to the UI.
 *
 * <p>Previously every database call created a new thread pool that was never
 * shut down, which leaked a thread each time a screen loaded.
 */
public final class AppExecutors {

    private static final ExecutorService DISK_IO = Executors.newSingleThreadExecutor();
    private static final Executor MAIN_THREAD = new MainThreadExecutor();

    private AppExecutors() {
        // No instances.
    }

    /** Runs database reads and writes one at a time, off the main thread. */
    public static Executor diskIO() {
        return DISK_IO;
    }

    /** Runs work on the main (UI) thread. */
    public static Executor mainThread() {
        return MAIN_THREAD;
    }

    private static final class MainThreadExecutor implements Executor {
        private final Handler handler = new Handler(Looper.getMainLooper());

        @Override
        public void execute(Runnable command) {
            handler.post(command);
        }
    }
}
