/*
 * Copyright (C) 2027 Lokesh Sparrow
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.loki.extension;

/** Ask Photos setup: why Google's server refused something, and going on when it will not save "this is me". */
@SuppressWarnings("unused")
public final class PhotosAsk {
    private PhotosAsk() {}

    private static volatile String last = "none";

    /** Every refusal of Google's server, code and message only. */
    public static void refused(Object status) {
        try {
            String text = String.valueOf(status);
            int cause = text.indexOf(", cause=");
            last = cause > 0 ? text.substring(0, cause) : text;
            LokiLog.debug("photos server: " + last);
        } catch (Throwable ignored) {
            // Only a note for the report.
        }
    }

    private static volatile String known;

    /** The face group Photos already has saved as the user, read right before "Done" is sent. */
    public static void knownFace(String id) {
        known = id;
    }

    /**
     * Which request saves "this is me": by face group (true) or by a single face picture (false). Photos only works
     * that out on its "choose your face" page, and skips that page when it already knows the face. It then sends the
     * group's id as if it were a picture, which Google's server refuses every time, and the setup starts over.
     */
    public static boolean byGroup(boolean byGroup, String id) {
        boolean group = byGroup || (id != null && id.equals(known));
        direct = group && !byGroup;
        last = "none";
        LokiLog.debug("ask photos: saving the face by " + (group ? "face group" : "face picture")
                + (group != byGroup ? " (Photos chose picture)" : ""));
        return group;
    }

    private static volatile boolean direct;

    /** A known face goes straight to Google's server, so the answer is the server's and not a guess of the phone. */
    public static boolean askServer(boolean askServer) {
        return askServer || direct;
    }

    private static final java.util.Map<String, Object> PICTURES = new java.util.concurrent.ConcurrentHashMap<>();

    /** A "Which one is you?" choice that is a single face picture: Google has made no face groups yet. */
    public static void picture(String id, Object picture) {
        if (id != null && !id.isEmpty() && picture != null) PICTURES.put(id, picture);
    }

    /**
     * The picture behind an id that is about to be saved as a face group, or null when it really is a group. The
     * settings page saves every choice as a group. The phone does not know a group with a picture's id, so Photos
     * says "There was a problem" without asking Google. It happens to anyone who just turned face groups on.
     */
    public static Object pictureFor(String id) {
        Object picture = id == null ? null : PICTURES.get(id);
        LokiLog.debug("ask photos: a page saves the face by " + (picture == null ? "face group" : "face picture (Photos chose group)"));
        return picture;
    }

    private static volatile String state = "";

    /** Photos' own yes/no list for AI search (opted in, set up, ready), written when it changes. */
    public static void state(Object result) {
        try {
            String text = String.valueOf(result);
            if (text.equals(state)) return;
            state = text;
            LokiLog.debug("ask photos state: " + text);
        } catch (Throwable ignored) {
            // Only a note for the report.
        }
    }

    /** "Great to meet you": Photos stops the setup when the face is not saved. The rest of it does not need that. */
    public static boolean faceSaved(boolean saved) {
        // Photos reports a refused request as saved when it goes straight to the server: trust the server's answer.
        boolean accepted = saved && "none".equals(last);
        LokiLog.note(accepted ? "ask photos: face saved" : "ask photos: face not saved, going on without it. Last answer: " + last);
        return true;
    }
}
