package com.zax4r0.morphe.patches.music.misc.nowplaying

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags

/**
 * Matches `GoodIntentions.sanitizeIntent(Class, Intent, int)` in YouTube Music.
 *
 * When YouTube Music is installed under a different package name (such as `com.spotify.music`),
 * `GoodIntentions` rejects external `android.media.action.MEDIA_PLAY_FROM_SEARCH` intents from
 * Pixel Now Playing and strips `query`, `android.intent.extra.title`, `android.intent.extra.artist`,
 * and `android.intent.extra.focus` extras, causing MusicActivity to report "song not found".
 */
internal object GoodIntentionsSanitizeFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Landroid/content/Intent;",
    filters = listOf(
        string("GoodIntentions", StringComparisonType.CONTAINS),
        string("GI: dropped extra", StringComparisonType.STARTS_WITH),
    ),
)
