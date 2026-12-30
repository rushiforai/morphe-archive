package com.ss.android.ugc.aweme.im.contacts.api.model;

/** Test-only contact with the exact class/getter contract used by ShareContacts. */
public final class IMUser {
    private final String id;

    public IMUser(String id) { this.id = id; }
    public String getItemId() { return id; }
}
