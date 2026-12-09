/*
 * Copyright (C) 2026 Jellyfinsta / piko <https://github.com/Sayan201/jellyfinsta-morphe>
 *
 * See the included NOTICE file for GPLv3 §7(b) terms that apply to this code.
 */

package app.jellyfinsta.patches.instagram.entity.instagramButton

import app.jellyfinsta.patches.instagram.utils.Constants
import app.morphe.patcher.Fingerprint

internal const val EXTENSION_CLASS_DESCRIPTOR = "${Constants.ENTITY_CLASS}/InstagramButton;"
internal const val IGDS_BUTTON_CLASS_DESCRIPTOR = "Lcom/instagram/igds/components/button/IgdsButton;"

internal object SetStyleObjectExtensionFingerprint : Fingerprint(
    name = "setStyleObject",
    definingClass = EXTENSION_CLASS_DESCRIPTOR,
)

internal object SetStyleExtensionFingerprint : Fingerprint(
    name = "setStyle",
    definingClass = EXTENSION_CLASS_DESCRIPTOR,
)

internal object IgdsButtonSetStyleFingerprint : Fingerprint(
    definingClass = IGDS_BUTTON_CLASS_DESCRIPTOR,
    name = "setStyle",
)
