package com.sofascore.model.newNetwork;

import java.util.List;

/** Stand-in for Sofascore's answer of the Live tab in the filter tests: known by its name, its getter and its constructor. */
public final class EventListResponse {
    private final List<?> events;

    public EventListResponse(List<?> events) {
        this.events = events;
    }

    public List<?> getEvents() {
        return events;
    }
}
