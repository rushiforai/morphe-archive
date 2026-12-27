package com.theshoqanebi.morphi.agent;

/** Lets the agent register once, for the app the user chose in Data Explorer. */
final class Ticket {
    final String id;
    final String secret;

    Ticket(String id, String secret) {
        this.id = id;
        this.secret = secret;
    }
}
