/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import app.hushtelegram.extension.shared.Utils;
import app.hushtelegram.extension.shared.diagnostics.HookStatus;
import app.hushtelegram.extension.telegram.settings.FamilyNames;
import app.hushtelegram.extension.telegram.settings.Settings;

/**
 * Plays a video sent as a file in Telegram's own player, streaming it while it loads (#121).
 *
 * Telegram shows a document as a video, with a play button and streaming, only when it carries a
 * video attribute; a video someone sent as a file carries just its name, so it downloads first.
 * Telegram's own streamMkv debug switch already answers yes for one such type, mkv, in the two
 * questions this hooks: whether a document is a video, and whether a message's video can stream.
 * This answers yes for a file Telegram's player can play, from a cloud chat, and nothing else.
 *
 * FileLoader, ImageLoader and PhotoViewer ask the same question to pick the folder a file is saved in, and a
 * file saved before the switch went on lives in Documents. They get Telegram's own answer through
 * {@link #stored}, so nothing is downloaded twice or lost.
 *
 * Whenever this can't decide it answers 0, which is Telegram's own behavior.
 */
public final class VideoFiles {
    private VideoFiles() {}

    private static final String WHAT = "video files in Telegram's player";

    /** File name endings Telegram's player opens. Anything else stays a file. */
    static final Set<String> ENDINGS = Collections.unmodifiableSet(new HashSet<>(Arrays.asList("mp4", "m4v", "mov", "mkv", "webm")));

    /** The types those files are sent with. */
    static final Set<String> TYPES = Collections.unmodifiableSet(new HashSet<>(Arrays.asList(
            "video/mp4", "video/x-m4v", "video/quicktime", "video/x-matroska", "video/webm")));

    /** What a file with no known type is sent as. Its name then has to have one of {@link #ENDINGS}. */
    private static final String GENERIC = "application/octet-stream";

    /** Telegram's side, through the stubs below. A test answers it itself. */
    static Telegram telegram = new Stubs();

    /** How deep this thread is in {@link #stored}, where Telegram's own answer is wanted. */
    private static final ThreadLocal<int[]> STOCK = new ThreadLocal<int[]>() {
        @Override protected int[] initialValue() {
            return new int[1];
        }
    };

    /**
     * First thing in MessageObject.isVideoDocument(document). Non-zero makes the document a video:
     * its bubble, its tap and the media viewer treat it as one.
     */
    public static int plays(Object document) {
        try {
            if (STOCK.get()[0] > 0 || !available()) return 0;
            HookStatus.invoked(FamilyNames.KEEP_VIDEOS_MUTED);
            return playable(document) ? 1 : 0;
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.KEEP_VIDEOS_MUTED, WHAT, failure);
            return 0;
        }
    }

    /**
     * First thing in MessageObject.canStreamVideo(). Non-zero lets Telegram's player stream the
     * message's video before it's downloaded, when Telegram's Streaming setting is on.
     */
    public static int streams(Object message) {
        try {
            if (message == null || !available()) return 0;
            HookStatus.invoked(FamilyNames.KEEP_VIDEOS_MUTED);
            return playable(telegram.document(message)) ? 1 : 0;
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.KEEP_VIDEOS_MUTED, WHAT, failure);
            return 0;
        }
    }

    /**
     * In place of MessageObject.isVideoDocument(document) where FileLoader, ImageLoader and PhotoViewer pick a
     * file's folder: Telegram's own answer, so a file stays in the folder it was saved to.
     */
    public static boolean stored(Object document) {
        int[] depth = STOCK.get();
        depth[0]++;
        try {
            return telegram.stockIsVideo(document);
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.KEEP_VIDEOS_MUTED, WHAT, failure);
            return false;
        } finally {
            depth[0]--;
        }
    }

    /**
     * In place of MessageObject.isVideoMessage(message) where SendMessagesHelper picks a message's
     * kind or checks a chat's media rights: Telegram's own answer, so what's sent stays the same.
     */
    public static boolean storedMessage(Object message) {
        int[] depth = STOCK.get();
        depth[0]++;
        try {
            return telegram.stockIsVideoMessage(message);
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.KEEP_VIDEOS_MUTED, WHAT, failure);
            return false;
        } finally {
            depth[0]--;
        }
    }

    /**
     * Whether the switch is on. The hooks only exist in a build that has it, so that isn't asked
     * again here, on a path Telegram takes for every message it shows.
     */
    static boolean available() {
        return Utils.settingsReady() && Settings.VIDEO_FILES.get();
    }

    /**
     * A file Telegram's player can play, from a cloud chat: a downloadable document with nothing
     * but a file name, whose name and type both say it's one of the videos the player opens.
     */
    static boolean playable(Object document) {
        if (document == null || telegram.encrypted(document)) return false;
        if (telegram.id(document) == 0 || telegram.accessHash(document) == 0 || telegram.dc(document) <= 0
                || telegram.size(document) <= 0) return false;
        List<?> attributes = telegram.attributes(document);
        String name = null;
        if (attributes != null) {
            for (int i = 0; i < attributes.size(); i++) {
                Object attribute = attributes.get(i);
                // A video, GIF, sticker, audio or image attribute means Telegram already knows what it is.
                if (attribute == null || !telegram.isName(attribute)) return false;
                name = telegram.name(attribute);
            }
        }
        return known(ending(name), telegram.mime(document));
    }

    /** The lower case part of {@code name} after its last dot, "" for a name ending in one, null for none. */
    static String ending(String name) {
        if (name == null) return null;
        int dot = name.lastIndexOf('.');
        if (dot < 0) return null;
        return name.substring(dot + 1).trim().toLowerCase(Locale.ROOT);
    }

    /**
     * Whether a file with this name ending and type plays: an ending, when there is one, has to be
     * one of {@link #ENDINGS}, and the type has to be one of {@link #TYPES}, or unknown with such an
     * ending.
     */
    static boolean known(String ending, String mime) {
        if (ending != null && !ENDINGS.contains(ending)) return false;
        String type = mime == null ? "" : mime;
        int parameters = type.indexOf(';');
        if (parameters >= 0) type = type.substring(0, parameters);
        type = type.trim().toLowerCase(Locale.ROOT);
        if (TYPES.contains(type)) return true;
        return ending != null && (type.isEmpty() || GENERIC.equals(type));
    }

    /** What this reads from Telegram. */
    interface Telegram {
        Object document(Object message);
        boolean encrypted(Object document);
        long id(Object document);
        long accessHash(Object document);
        int dc(Object document);
        long size(Object document);
        String mime(Object document);
        List<?> attributes(Object document);
        boolean isName(Object attribute);
        String name(Object attribute);
        boolean stockIsVideo(Object document);
        boolean stockIsVideoMessage(Object message);
    }

    private static final class Stubs implements Telegram {
        @Override public Object document(Object message) { return messageDocument(message); }
        @Override public boolean encrypted(Object document) { return documentEncrypted(document); }
        @Override public long id(Object document) { return documentId(document); }
        @Override public long accessHash(Object document) { return documentHash(document); }
        @Override public int dc(Object document) { return documentDc(document); }
        @Override public long size(Object document) { return documentSize(document); }
        @Override public String mime(Object document) { return documentMime(document); }
        @Override public List<?> attributes(Object document) { return documentAttributes(document); }
        @Override public boolean isName(Object attribute) { return attributeIsName(attribute); }
        @Override public String name(Object attribute) { return attributeName(attribute); }
        @Override public boolean stockIsVideo(Object document) { return stockIsVideoDocument(document); }
        @Override public boolean stockIsVideoMessage(Object message) { return VideoFiles.stockIsVideoMessage(message); }
    }

    // Stubs. The patch gives each one Telegram's code; until then they do nothing.

    /** {@code message.getDocument()}. */
    public static Object messageDocument(Object message) { return null; }

    /** {@code document instanceof TLRPC.TL_documentEncrypted}, a secret chat's file. */
    public static boolean documentEncrypted(Object document) { return true; }

    /** {@code document.id}. */
    public static long documentId(Object document) { return 0; }

    /** {@code document.access_hash}. */
    public static long documentHash(Object document) { return 0; }

    /** {@code document.dc_id}. */
    public static int documentDc(Object document) { return 0; }

    /** {@code document.size}. */
    public static long documentSize(Object document) { return 0; }

    /** {@code document.mime_type}. */
    public static String documentMime(Object document) { return null; }

    /** {@code document.attributes}. */
    public static ArrayList<?> documentAttributes(Object document) { return null; }

    /** {@code attribute instanceof TLRPC.TL_documentAttributeFilename}. */
    public static boolean attributeIsName(Object attribute) { return false; }

    /** {@code attribute.file_name}. */
    public static String attributeName(Object attribute) { return null; }

    /** {@code MessageObject.isVideoDocument(document)}, which answers Telegram's own while {@link #stored} runs. */
    public static boolean stockIsVideoDocument(Object document) { return false; }

    /** {@code MessageObject.isVideoMessage(message)}, which answers Telegram's own while {@link #storedMessage} runs. */
    public static boolean stockIsVideoMessage(Object message) { return false; }
}
