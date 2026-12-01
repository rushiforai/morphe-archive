/*
 * Copyright (C) 2026 lavinhoque33
 *
 * This file is part of the revanced-patches project:
 * https://github.com/anddea/revanced-patches
 *
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-11-30.
 *
 * ------------------------------------------------------------------------
 * GPLv3 Section 7 – Additional Terms & Attribution Requirements
 * ------------------------------------------------------------------------
 *
 * This file contains substantial original work by the author(s) listed above.
 *
 * In accordance with Section 7 of the GNU General Public License v3.0,
 * the following additional terms apply to this file:
 *
 * 1. Source Credit Preservation (Section 7(b)): This specific copyright notice
 *    and the list of original authors above must be preserved in any copy
 *    or derivative work. You may add your own copyright notice below it,
 *    but you may not remove the original one.
 *
 * 2. Origin & Modification Marking (Section 7(c)): Modified versions must be
 *    clearly marked as such (e.g., by adding a "Modified by" line or a new
 *    copyright notice) and must not be misrepresented as the original work.
 *
 * 3. Version Control Attribution (Section 7(b)): Any ports or substantial
 *    modifications must retain historical authorship credit in version control
 *    systems (e.g., Git), listing original author(s) appropriately and
 *    modifiers as committers or co-authors.
 *
 * 4. User Interface Attribution (Section 7(b)): Any works containing or
 *    derived from this material must maintain a visible credit or
 *    acknowledgment to the original author(s) within the application's
 *    user interface (e.g., in an "About" or "Credits" section).
 */

package app.morphe.patches.youtube.utils.resource

import app.morphe.patcher.patch.ResourcePatchContext
import app.morphe.util.inputStreamFromBundledResource
import java.nio.file.Files
import java.nio.file.StandardCopyOption

/**
 * Prefix of the name an app icon is kept under once a wrapper drawable takes its place.
 */
internal const val ORIGINAL_ICON_PREFIX = "morphe_"

private val BITMAP_EXTENSIONS = setOf("png", "webp")

/**
 * Copies a bundled file to the given path of the decoded app, or does nothing if the bundle does not have it.
 *
 * @param sourceDirectory Directory of the bundle, such as `youtube/overlaybuttons/rounded`.
 * @param sourceFile File inside it, such as `drawable-xxhdpi/ic_vr.png`.
 * @param target Path inside the decoded app, such as `res/drawable-xxhdpi/ic_vr_rounded.png`.
 * @return Whether the file was copied.
 */
internal fun ResourcePatchContext.copyBundledFileAs(
    sourceDirectory: String,
    sourceFile: String,
    target: String,
): Boolean {
    val input = inputStreamFromBundledResource(sourceDirectory, sourceFile) ?: return false

    input.use {
        val targetFile = get(target)
        targetFile.parentFile.mkdirs()
        Files.copy(it, targetFile.toPath(), StandardCopyOption.REPLACE_EXISTING)
    }

    return true
}

/**
 * Whether the app has a drawable with the name, in any density or format.
 */
internal fun ResourcePatchContext.hasAppIcon(appName: String) =
    listDecodableFiles("res/drawable*/$appName.*").isNotEmpty()

/**
 * Replaces an app icon with a wrapper drawable and keeps the icon itself under [ORIGINAL_ICON_PREFIX] and its name.
 *
 * A density specific bitmap wins over a default drawable, so every bitmap is removed.
 * The app can still have bitmaps this patch cannot remove, like the density splits of an installed bundle,
 * so the wrapper is also put in drawable-anydpi, which wins over every density.
 * An icon that is a vector drawable is replaced where it is.
 *
 * @param wrapper The XML of the wrapper drawable.
 * @return Whether the app has the icon. An icon the app does not have is left out.
 */
internal fun ResourcePatchContext.replaceAppIcon(appName: String, wrapper: String): Boolean {
    // The stock resources are decoded on request, so they are listed through the patcher.
    val bitmaps = listDecodableFiles("res/drawable*/$appName.*")
        .filter { it.substringAfterLast('.') in BITMAP_EXTENSIONS }
    val vectors = listDecodableFiles("res/drawable*/$appName.xml")
    if (bitmaps.isEmpty() && vectors.isEmpty()) return false

    bitmaps.forEach { bitmap ->
        keepOriginalIcon(appName, bitmap)
        delete(bitmap)
    }

    if (bitmaps.isNotEmpty()) {
        get("res/drawable/$appName.xml").writeText(wrapper)
        get("res/drawable-anydpi/$appName.xml").apply { parentFile.mkdirs() }.writeText(wrapper)
    }

    vectors.forEach { vector ->
        keepOriginalIcon(appName, vector)
        get(vector).writeText(wrapper)
    }

    return true
}

private fun ResourcePatchContext.keepOriginalIcon(appName: String, icon: String) {
    val directory = icon.substringBeforeLast('/')
    val extension = icon.substringAfterLast('.')
    get("$directory/$ORIGINAL_ICON_PREFIX$appName.$extension").writeBytes(get(icon).readBytes())
}
