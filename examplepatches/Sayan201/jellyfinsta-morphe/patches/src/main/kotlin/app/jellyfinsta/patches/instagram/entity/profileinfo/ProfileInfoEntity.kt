/*
 * Copyright (C) 2026 Jellyfinsta / piko <https://github.com/Sayan201/jellyfinsta-morphe>
 *
 * See the included NOTICE file for GPLv3 §7(b) terms that apply to this code.
 */

package app.jellyfinsta.patches.instagram.entity.profileinfo

import app.jellyfinsta.patches.instagram.utils.changeFirstString
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.patch

val profileInfoEntity =
    patch(
        description = "Resolves obfuscated self-profile fields",
    ) {
        execute {
            ProfileUserInfoViewBinderFingerprint.originalMethod.apply {
                classDefBy(parameterTypes[1].toString()).apply {
                    val profileRelatedDetailsClass = ProfileRelatedDetailsFingerprint.originalClassDef

                    val profileRelatedDetailsFieldName = fields.last { it.type == profileRelatedDetailsClass.type }.name
                    GetProfileRelatedDetailsExtensionFingerprint.changeFirstString(profileRelatedDetailsFieldName)

                    val isSelfProfileFieldName =
                        profileRelatedDetailsClass.fields
                            .last { it.type == "Z" }
                            .name
                    IsSelfProfileExtensionFingerprint.changeFirstString(isSelfProfileFieldName)
                }
            }
        }
    }
