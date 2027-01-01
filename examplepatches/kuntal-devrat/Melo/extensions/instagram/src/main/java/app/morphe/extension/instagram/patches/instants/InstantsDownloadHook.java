/*
 * Copyright (C) 2026 piko <https://github.com/crimera/piko>
 *
 * See the included NOTICE file for GPLv3 §7(b) terms that apply to this code.
 */

package app.morphe.extension.instagram.patches.instants;

import android.content.Context;

import app.morphe.extension.crimera.sharedPreference.SharedPref;
import app.morphe.extension.instagram.db.PikoInstantsDb;
import app.morphe.extension.instagram.entity.MediaData;
import app.morphe.extension.instagram.entity.UserData;
import app.morphe.extension.instagram.settings.Settings;
import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.Utils;

/**
 * Records each view-once Instant as the app builds it, so it can be re-viewed and downloaded later
 * from {@link InstantsVaultActivity}.
 */
@SuppressWarnings("unused")
public class InstantsDownloadHook {

    /** Called from the per-instant item's constructor with that instant's Media. */
    public static void noteInstantMedia(Object media) {
        noteInstantMedia(media, null);
    }

    /** Called from the per-instant item's constructor with that instant's Media and sender User. */
    public static void noteInstantMedia(Object media, Object sender) {
        try {
            if (media == null) return;
            if (!SharedPref.getBooleanPref(Settings.INSTANTS_DOWNLOAD)) return;

            captureMedia(media, sender);
        } catch (Throwable t) {
            Logger.printException(() -> "instants capture: noteInstantMedia failed", t);
        }
    }

    private static void captureMedia(Object media, Object sender) {
        try {
            MediaData md = new MediaData(media);

            boolean isVideo = safeBool(() -> md.isVideo());
            String imageUrl = safeStr(() -> md.getImageLink());
            String videoUrl = isVideo ? safeStr(() -> md.getVideoLink()) : null;
            String dedupKey = PikoInstantsDb.dedupKey(imageUrl, videoUrl, isVideo);

            String id = safeStr(() -> md.getMediaPkId());
            if (id == null || id.isEmpty()) {
                id = dedupKey;
            }
            if (id == null || id.isEmpty()) return;

            // Instagram gives each tutorial sample a fresh UUID on every load, so ID deduplication misses it.
            if (id.startsWith("instantssample-")) return;

            String username = safeStr(() -> md.getUserData().getUsername());
            String userId = safeStr(() -> md.getUserData().getUserId());
            if (sender != null && (isEmpty(username) || isEmpty(userId))) {
                UserData senderData = new UserData(sender);
                if (isEmpty(username)) username = safeStr(senderData::getUsername);
                if (isEmpty(userId)) userId = safeStr(senderData::getUserId);
            }

            Context ctx = Utils.getContext();
            if (ctx == null) return;
            PikoInstantsDb db = PikoInstantsDb.getInstance(ctx);

            Long takenAtMillis = safeTakenAtMillis(md);
            String shortcode = safeStr(md::getShortcode);

            // Always delegate dedup, refresh, and sender backfill to the DB so renewed URLs,
            // post-purge recaptures, and partial sender updates are never suppressed by a cache.
            db.insertOrIgnore(id, username, userId, imageUrl, videoUrl, isVideo, takenAtMillis, shortcode);
        } catch (Throwable t) {
            Logger.printException(() -> "instants capture: captureMedia failed", t);
        }
    }

    private static boolean isEmpty(String value) {
        return value == null || value.isEmpty();
    }

    // ---- best-effort helpers ----

    private static Long safeTakenAtMillis(MediaData media) {
        try {
            Long seconds = media.getTakenAtSeconds();
            return seconds == null || seconds <= 0 ? null : Math.multiplyExact(seconds, 1000L);
        } catch (Exception | LinkageError e) {
            return null;
        }
    }

    private interface StrCall { String get() throws Exception; }
    private interface BoolCall { boolean get() throws Exception; }

    private static String safeStr(StrCall c) {
        try { return c.get(); } catch (Throwable t) { return null; }
    }

    private static boolean safeBool(BoolCall c) {
        try { return c.get(); } catch (Throwable t) { return false; }
    }
}
