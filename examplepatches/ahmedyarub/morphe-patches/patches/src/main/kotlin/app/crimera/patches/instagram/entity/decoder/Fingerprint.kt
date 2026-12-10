/*
 * Copyright (C) 2026 piko <https://github.com/crimera/piko>
 *
 * See the included NOTICE file for GPLv3 §7(b) terms that apply to this code.
 */

package app.crimera.patches.instagram.entity.decoder

import app.crimera.patches.instagram.utils.Constants
import app.morphe.patcher.Fingerprint

/** The extension's by-key reader of a Pando model, which calls the accessor this patch names. */
internal object EntityByHashExtensionFingerprint : Fingerprint(
    definingClass = "${Constants.ENTITY_CLASS}/Entity;",
    name = "byHash",
)

/** Media's name up to 457. 458 renamed it, so it is found by its fields instead. */
internal const val MEDIA_CLASS = "Lcom/instagram/feed/media/Media;"
internal const val LIVE_TREE_CLASS = "Lcom/instagram/pando/livetree/LiveTreeJNI;"
internal const val EXTENDED_IMAGE_URL_CLASS = "Lcom/instagram/model/mediasize/ExtendedImageUrl;"
