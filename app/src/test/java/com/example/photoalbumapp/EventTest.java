package com.example.photoalbumapp;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class EventTest {

    @Test
    public void contentIsHandedOutOnce() {
        Event<String> event = new Event<>("Saved");
        assertFalse(event.hasBeenHandled());
        assertEquals("Saved", event.getContentIfNotHandled());
        assertTrue(event.hasBeenHandled());
        assertNull(event.getContentIfNotHandled());
    }

    @Test
    public void peekAlwaysReturnsContent() {
        Event<Integer> event = new Event<>(3);
        event.getContentIfNotHandled();
        assertEquals(Integer.valueOf(3), event.peekContent());
    }
}
