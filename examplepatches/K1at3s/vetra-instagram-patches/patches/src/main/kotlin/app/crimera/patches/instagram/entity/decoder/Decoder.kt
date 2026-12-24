/*
 * Copyright (C) 2026 piko <https://github.com/crimera/piko>
 *
 * See the included NOTICE file for GPLv3 §7(b) terms that apply to this code.
 */

package app.crimera.patches.instagram.entity.decoder

import app.crimera.patches.instagram.entity.originalSoundDataIntf.OriginalSoundMapperFingerprint
import app.crimera.patches.instagram.misc.extension.sharedExtensionPatch
import app.crimera.patches.instagram.utils.Constants
import app.crimera.patches.instagram.utils.Constants.ENTITY_CLASS
import app.crimera.patches.instagram.utils.typeReference
import app.crimera.utils.changeFirstString
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.SupportedAbi.ARM64_V8A
import app.morphe.patcher.patch.resourceXml
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import kotlin.properties.Delegates

internal val MEDIA_CLASS_NAME: String
    get() = EditMediaInfoGetCurrentMediaIdFingerprint.instructionMatches.last().typeReference

internal val USER_MODEL_CLASS_NAME: String
    get() = OriginalSoundMapperFingerprint.userGetter.returnType

var MEDIA_ADD_INFO_CLASS_NAME: String by Delegates.notNull()
    private set

var CURRENT_MEDIA_FIELD: FieldReference by Delegates.notNull()
    private set

var COMMENT_BUTTON_CLASS: String by Delegates.notNull()

val decoderEntity =
    patch(
        description = "This patch is used hold class and field names that are commonly used",
    ) {
        dependsOn(sharedExtensionPatch)

        execute {
            // Guard: reject patching if the target APK versionCode does not match the
            // one declared in COMPATIBILITY_INSTAGRAM. Prevents applying patches to an
            // incompatible Instagram APK version.
            val expectedVersionCode = Constants.COMPATIBILITY_INSTAGRAM.targets.first().versionCodes?.get(ARM64_V8A)
                ?: throw PatchException("No expected versionCode configured for $ARM64_V8A.")
            resourceXml("AndroidManifest.xml").use { manifest ->
                val targetVersionCode = manifest.root.attribute("android:versionCode")?.toInt()
                    ?: throw PatchException(
                        "Cannot determine target APK versionCode; AndroidManifest.xml not found or malformed."
                    )
                if (targetVersionCode != expectedVersionCode) {
                    throw PatchException(
                        "This patch bundle is designed for Instagram ${Constants.COMPATIBILITY_INSTAGRAM.targets.first().version} " +
                            "(versionCode $expectedVersionCode). Detected versionCode: $targetVersionCode. " +
                            "Aborting to prevent data loss or unexpected behavior."
                    )
                }
            }

            CURRENT_MEDIA_FIELD = EditMediaInfoGetCurrentMediaIdFingerprint.instructionMatches[2].fieldReference
            MEDIA_ADD_INFO_CLASS_NAME = CURRENT_MEDIA_FIELD.definingClass

            COMMENT_BUTTON_CLASS = CommentButtonOnClickFingerprint.originalMethod.parameterTypes[0].toString()

            // Both generated models expose the same accessor for a field's name hash.
            val mediaReader = modelValueFingerprint(MEDIA_CLASS_NAME).originalMethod
            val userReader = modelValueFingerprint(USER_MODEL_CLASS_NAME).originalMethod
            if (mediaReader.name != userReader.name) {
                throw PatchException("Expected Media and User to share the model value accessor")
            }
            Fingerprint(definingClass = "$ENTITY_CLASS/Entity;", name = "modelValue").changeFirstString(mediaReader.name)
        }
    }
