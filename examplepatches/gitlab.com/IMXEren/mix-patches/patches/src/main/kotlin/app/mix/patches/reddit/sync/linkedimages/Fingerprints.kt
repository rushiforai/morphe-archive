/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */
package app.mix.patches.reddit.sync.linkedimages

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.AccessFlags

// Sync's check whether a preload setting (images, previews, thumbnails, GIFs) allows the current connection.
internal object PreloadAllowedFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "Z",
    parameters = listOf("I"),
    strings = listOf("Invalid type"),
    custom = { _, classDef -> classDef.type.endsWith("/SettingsSingleton;") },
)

// Sync's check whether a link points straight at an image.
internal object ImageLinkFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "Z",
    parameters = listOf("Ljava/lang/String;"),
    strings = listOf(".gifv", "minus.com", "web.archive.org"),
)
