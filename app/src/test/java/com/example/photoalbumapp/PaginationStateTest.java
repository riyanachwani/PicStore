package com.example.photoalbumapp;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class PaginationStateTest {

    @Test
    public void startsAtPageOne() {
        PaginationState state = new PaginationState(30);
        assertEquals(1, state.getNextPage());
        assertTrue(state.isFirstPage());
        assertTrue(state.canLoadMore());
        assertFalse(state.isLoading());
    }

    @Test
    public void cannotStartASecondLoadWhileOneIsRunning() {
        PaginationState state = new PaginationState(30);
        assertEquals(1, state.startLoading());
        assertTrue(state.isLoading());
        assertFalse(state.canLoadMore());
    }

    @Test(expected = IllegalStateException.class)
    public void startLoadingTwiceThrows() {
        PaginationState state = new PaginationState(30);
        state.startLoading();
        state.startLoading();
    }

    @Test
    public void fullPageMovesToNextPage() {
        PaginationState state = new PaginationState(30);
        state.startLoading();
        state.onPageLoaded(30);
        assertEquals(2, state.getNextPage());
        assertFalse(state.isEndReached());
        assertTrue(state.canLoadMore());
    }

    @Test
    public void shortPageEndsTheFeed() {
        PaginationState state = new PaginationState(30);
        state.startLoading();
        state.onPageLoaded(12);
        assertTrue(state.isEndReached());
        assertFalse(state.canLoadMore());
    }

    @Test
    public void lastPageFlagEndsTheFeed() {
        PaginationState state = new PaginationState(30);
        state.startLoading();
        state.onPageLoaded(true);
        assertTrue(state.isEndReached());
    }

    @Test
    public void failedPageIsRetriedNotSkipped() {
        PaginationState state = new PaginationState(30);
        state.startLoading();
        state.onPageLoaded(false);
        assertEquals(2, state.startLoading());
        state.onPageFailed();
        assertFalse(state.isLoading());
        assertEquals(2, state.startLoading());
    }

    @Test
    public void resetStartsOver() {
        PaginationState state = new PaginationState(30);
        state.startLoading();
        state.onPageLoaded(true);
        state.reset();
        assertEquals(1, state.getNextPage());
        assertFalse(state.isEndReached());
        assertTrue(state.canLoadMore());
    }

    @Test(expected = IllegalArgumentException.class)
    public void pageSizeMustBePositive() {
        new PaginationState(0);
    }
}
