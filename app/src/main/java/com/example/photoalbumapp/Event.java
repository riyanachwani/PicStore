package com.example.photoalbumapp;

/**
 * Wraps a one-time message from a ViewModel (such as a snackbar) so it is
 * shown once and not again after the screen rotates.
 */
public final class Event<T> {

    private final T content;
    private boolean handled;

    public Event(T content) {
        this.content = content;
    }

    /** Returns the content the first time and null after that. */
    public T getContentIfNotHandled() {
        if (handled) {
            return null;
        }
        handled = true;
        return content;
    }

    /** Returns the content whether or not it was handled. */
    public T peekContent() {
        return content;
    }

    public boolean hasBeenHandled() {
        return handled;
    }
}
