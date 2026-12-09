/*
 * Copyright 2026 KazeXor Patches contributors (Threads X0R)
 * Licensed under GPL-3.0.
 */
package app.zaxor.patches.threads.media

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.string
import app.morphe.patcher.util.smali.ExternalLabel
import app.zaxor.patches.threads.compat.AppCompatibilities
import app.zaxor.patches.threads.misc.extension.EXTENSION_PACKAGE
import app.zaxor.patches.threads.misc.extension.enableStatus
import app.zaxor.patches.threads.misc.extension.requireLocals
import app.zaxor.patches.threads.misc.extension.requireStatusMethod
import app.zaxor.patches.threads.misc.extension.threadsExtensionPatch
import app.zaxor.patches.threads.misc.settings.settingsPatch
import app.zaxor.patches.threads.misc.system.rerouteVirtualCalls
import com.android.tools.smali.dexlib2.AccessFlags

private const val HQ_PATCH = "High-quality photo uploads"
private const val EXIF_PATCH = "Strip photo EXIF & GPS on upload"
private const val MEDIA_CREATION = "$EXTENSION_PACKAGE/media/ThreadsMediaCreation;"

internal object HighQualityMediaUploadFingerprint : Fingerprint(
    returnType = "Z",
    parameters = listOf("L"),
    filters = listOf(string("high_quality_media_upload")),
    custom = { method, _ -> AccessFlags.STATIC.isSet(method.accessFlags) },
)

/**
 * Shared internal dependency that reroutes `Bitmap.compress` once when either High-quality photo
 * uploads or Strip photo EXIF & GPS on upload is selected.
 */
internal val threadsBitmapCompressPatch = bytecodePatch {
    dependsOn(threadsExtensionPatch)

    execute {
        val rewritten = rerouteVirtualCalls(
            targetClass = "Landroid/graphics/Bitmap;",
            knownSubclasses = setOf("Landroid/graphics/Bitmap;"),
            replacements = mapOf(
                "compress(Landroid/graphics/Bitmap\$CompressFormat;ILjava/io/OutputStream;)Z" to
                    "$MEDIA_CREATION->compressBitmap(Landroid/graphics/Bitmap;Landroid/graphics/Bitmap\$CompressFormat;ILjava/io/OutputStream;)Z",
            ),
        )
        if (rewritten == 0) {
            throw PatchException("Threads Bitmap.compress reroute: no Bitmap.compress call sites found")
        }
    }
}

@Suppress("unused")
val highQualityUploadsPatch = bytecodePatch(
    name = HQ_PATCH,
    description = "Forces Threads' high_quality_media_upload preference and boosts JPEG Bitmap.compress quality " +
        "to 100% when posting photos. Starts off in Threads X0R settings > Posts.",
    default = true,
) {
    category("Posts")
    dependsOn(settingsPatch)
    dependsOn(threadsExtensionPatch)
    dependsOn(threadsBitmapCompressPatch)
    compatibleWith(*AppCompatibilities.threads())

    execute {
        requireStatusMethod("highQualityUploads")

        val method = HighQualityMediaUploadFingerprint.method
        method.requireLocals(HQ_PATCH, 1)
        method.addInstructionsWithLabels(
            0,
            """
                invoke-static {}, $MEDIA_CREATION->forceHighQualityUpload()Z
                move-result v0
                if-eqz v0, :normal
                const/4 v0, 0x1
                return v0
            """,
            ExternalLabel("normal", method.getInstruction(0)),
        )

        enableStatus("highQualityUploads")
    }
}

internal val threadsExifInterfacePatch = bytecodePatch {
    dependsOn(threadsExtensionPatch)

    execute {
        val rewrittenExif = rerouteVirtualCalls(
            targetClass = "Landroid/media/ExifInterface;",
            knownSubclasses = setOf("Landroid/media/ExifInterface;"),
            replacements = mapOf(
                "getAttribute(Ljava/lang/String;)Ljava/lang/String;" to
                    "$MEDIA_CREATION->getExifAttribute(Landroid/media/ExifInterface;Ljava/lang/String;)Ljava/lang/String;",
                "getAttributeInt(Ljava/lang/String;I)I" to
                    "$MEDIA_CREATION->getExifAttributeInt(Landroid/media/ExifInterface;Ljava/lang/String;I)I",
                "getAttributeDouble(Ljava/lang/String;D)D" to
                    "$MEDIA_CREATION->getExifAttributeDouble(Landroid/media/ExifInterface;Ljava/lang/String;D)D",
                "getLatLong([F)Z" to
                    "$MEDIA_CREATION->getExifLatLong(Landroid/media/ExifInterface;[F)Z",
                "hasThumbnail()Z" to
                    "$MEDIA_CREATION->hasExifThumbnail(Landroid/media/ExifInterface;)Z",
                "getThumbnail()[B" to
                    "$MEDIA_CREATION->getExifThumbnail(Landroid/media/ExifInterface;)[B",
            ),
        )
        if (rewrittenExif == 0) {
            throw PatchException("$EXIF_PATCH: no android.media.ExifInterface call sites found")
        }
    }
}

@Suppress("unused")
val stripUploadExifGpsPatch = bytecodePatch(
    name = EXIF_PATCH,
    description = "Losslessly strips GPS coordinates, camera make/model, timestamps, XMP/IPTC metadata, embedded " +
        "thumbnails, and Motion Photo tails from uploaded JPEGs (ITU-T T.81 allowlist preserving JFIF, ICC color " +
        "profiles, and orientation) and filters ExifInterface metadata reads. Starts off in Threads X0R settings > Privacy.",
    default = true,
) {
    category("Privacy")
    dependsOn(settingsPatch)
    dependsOn(threadsExtensionPatch)
    dependsOn(threadsBitmapCompressPatch)
    dependsOn(threadsExifInterfacePatch)
    compatibleWith(*AppCompatibilities.threads())

    execute {
        requireStatusMethod("stripUploadExifGps")
        enableStatus("stripUploadExifGps")
    }
}
