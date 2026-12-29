/*
 * Copyright (C) 2026 toidicakhia
 *
 * This file is part of morphe-app-patches.
 */
package me.toidicakhia.extension.locket.captions.social;

import java.util.regex.Pattern;

/** A locally formatted Instagram-branded caption, not a native Instagram object/card. */
public final class InstagramCaption {
    static final int MAX_USERNAME_LENGTH = 30;
    static final int MAX_ID_LENGTH = 128;
    private static final Pattern USERNAME = Pattern.compile(
            "(?i)[a-z0-9_](?:(?:[a-z0-9_]|\\.(?!\\.)){0,28}[a-z0-9_])?");
    private static final Pattern OPAQUE_ID = Pattern.compile("[A-Za-z0-9][A-Za-z0-9._:-]{0,127}");

    private InstagramCaption() {}

    public static final class Spec {
        public final String username;
        public final String id;

        public Spec(String username, String id) {
            this.username = username;
            this.id = id;
        }
    }

    public static final class Value {
        public final String username;
        public final String id;

        Value(String username, String id) {
            this.username = username;
            this.id = id;
        }

        public String id() {
            return LocketSocialCaptions.INSTAGRAM_ID;
        }

        public String text() {
            return "Instagram\n@" + username + (id == null ? "" : "\nID " + id);
        }

        public String profileUrl() {
            return "https://www.instagram.com/" + username + "/";
        }
    }

    public static Value create(Spec spec) {
        if (spec == null) {
            return null;
        }
        String username = spec.username == null ? "" : spec.username.trim();
        if (username.startsWith("@")) {
            username = username.substring(1);
        }
        String id = spec.id == null ? "" : spec.id.trim();
        if (!USERNAME.matcher(username).matches()
                || (!id.isEmpty() && !OPAQUE_ID.matcher(id).matches())) {
            return null;
        }
        return new Value(username, id.isEmpty() ? null : id);
    }
}
