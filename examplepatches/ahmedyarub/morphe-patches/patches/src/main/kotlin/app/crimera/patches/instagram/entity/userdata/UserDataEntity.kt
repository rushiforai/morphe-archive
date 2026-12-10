/*
 * Copyright (C) 2026 piko <https://github.com/crimera/piko>
 *
 * See the included NOTICE file for GPLv3 §7(b) terms that apply to this code.
 */

package app.crimera.patches.instagram.entity.userdata

import app.crimera.patches.instagram.entity.decoder.USER_MODEL_CLASS_NAME
import app.crimera.patches.instagram.entity.decoder.decoderEntity
import app.crimera.patches.instagram.entity.decoder.modelValueType
import app.morphe.library.instagram.patches.instagramExtensionPatch
import app.morphe.patcher.patch.bytecodePatch

/**
 * The extension reads the user's values by json key (Entity.byKey): 458 inlined the user getters
 * into their callers. This checks every key it reads is still a user field, so a renamed key
 * fails the patch rather than a download.
 */
val userDataEntity =
    bytecodePatch(
        description = "This patch is used for decoding obfuscated code of the user data",
    ) {
        dependsOn(instagramExtensionPatch)
        dependsOn(decoderEntity)
        execute {
            listOf("username", "full_name", "biography", "is_verified", "hd_profile_pic_url_info", "profile_pic_url", "strong_id__")
                .forEach { modelValueType(USER_MODEL_CLASS_NAME, it) }
        }
    }
