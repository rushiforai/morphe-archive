package com.waze.gw;

/** The same back stack is used by compact and expanded windows. */
final class SettingsNavigator {
    enum Destination { ALERTS, RESULTS, MENU, EXIT }
    private boolean search, fromResults;

    void startSearch() {
        search = true;
        fromResults = false;
    }

    boolean searching() { return search; }
    boolean returningToResults() { return fromResults; }

    void selectResult() {
        search = false;
        fromResults = true;
    }

    void home() {
        search = false;
        fromResults = false;
    }

    Destination back(String category, String subpage) {
        if (search) return Destination.MENU;
        if (subpage != null) return Destination.ALERTS;
        if (fromResults) return Destination.RESULTS;
        return category == null ? Destination.EXIT : Destination.MENU;
    }
}
