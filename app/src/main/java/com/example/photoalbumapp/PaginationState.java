package com.example.photoalbumapp;

/**
 * Tracks which page of the photo feed comes next, whether a page is loading
 * and whether the feed has run out, so the same page is never requested
 * twice at once and loading stops at the end.
 */
public final class PaginationState {

    private final int pageSize;
    private int nextPage = 1;
    private boolean loading;
    private boolean endReached;

    public PaginationState(int pageSize) {
        if (pageSize < 1) {
            throw new IllegalArgumentException("pageSize must be 1 or more, was " + pageSize);
        }
        this.pageSize = pageSize;
    }

    public int getPageSize() {
        return pageSize;
    }

    public int getNextPage() {
        return nextPage;
    }

    public boolean isLoading() {
        return loading;
    }

    public boolean isEndReached() {
        return endReached;
    }

    /** True before the first page has loaded. */
    public boolean isFirstPage() {
        return nextPage == 1;
    }

    public boolean canLoadMore() {
        return !loading && !endReached;
    }

    /**
     * Marks the next page as loading and returns its number.
     *
     * @throws IllegalStateException if a page is already loading or the feed has ended
     */
    public int startLoading() {
        if (!canLoadMore()) {
            throw new IllegalStateException("Cannot load: loading=" + loading + ", endReached=" + endReached);
        }
        loading = true;
        return nextPage;
    }

    /**
     * Records a loaded page. A page shorter than the page size means the feed
     * has no more photos.
     */
    public void onPageLoaded(int receivedCount) {
        onPageLoaded(receivedCount < pageSize);
    }

    /** Records a loaded page, noting whether it was the last one. */
    public void onPageLoaded(boolean isLastPage) {
        loading = false;
        nextPage++;
        if (isLastPage) {
            endReached = true;
        }
    }

    /** Records a failed page; the same page is tried again next time. */
    public void onPageFailed() {
        loading = false;
    }

    /** Starts again from the first page. */
    public void reset() {
        nextPage = 1;
        loading = false;
        endReached = false;
    }
}
