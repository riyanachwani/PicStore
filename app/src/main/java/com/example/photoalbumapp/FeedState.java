package com.example.photoalbumapp;

import java.util.Collections;
import java.util.List;

/** Everything the home screen needs to draw itself at one moment. */
public final class FeedState {

    /** Photos to show, already filtered by the search. */
    public final List<Photo> photos;
    /** True while the first page loads and nothing is on screen yet. */
    public final boolean loadingFirstPage;
    /** True while a later page loads at the bottom of the list. */
    public final boolean loadingMore;
    /** Set when the first page failed, so the whole screen shows the error. */
    public final LoadError fullScreenError;
    /** The search as typed, trimmed; empty when not searching. */
    public final String query;
    /** True when a search matches none of the loaded photos. */
    public final boolean noSearchResults;
    /** True once the feed has no more pages. */
    public final boolean endReached;

    public FeedState(List<Photo> photos, boolean loadingFirstPage, boolean loadingMore,
                     LoadError fullScreenError, String query, boolean noSearchResults, boolean endReached) {
        this.photos = Collections.unmodifiableList(photos);
        this.loadingFirstPage = loadingFirstPage;
        this.loadingMore = loadingMore;
        this.fullScreenError = fullScreenError;
        this.query = query;
        this.noSearchResults = noSearchResults;
        this.endReached = endReached;
    }
}
