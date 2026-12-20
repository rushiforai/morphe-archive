/*
 * Copyright © 2026 Arvind Ji (Jigar Morphe)
 * https://github.com/official-Arvind/Jigar-Morphe
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */

package app.jigar.patches.universal

import app.morphe.patcher.patch.ResourcePatchContext

/** Resource name of the Jigar Morphe mark written by [writeJigarLogo]: the L, the brand, in the app drawer too. */
internal const val JIGAR_ICON = "@drawable/jigar_logo"

/** Material's puzzle piece ("extension"), the Jigar Morphe mark, on a 24x24 grid. */
internal const val PUZZLE =
    "M20.5,11H19V7c0,-1.1 -0.9,-2 -2,-2h-4V3.5C13,2.12 11.88,1 10.5,1S8,2.12 8,3.5V5H4c-1.1,0 -1.99,0.9 " +
        "-1.99,2v3.8H3.5c1.49,0 2.7,1.21 2.7,2.7s-1.21,2.7 -2.7,2.7H2V20c0,1.1 0.9,2 2,2h3.8v-1.5c0,-1.49 1.21,-2.7 " +
        "2.7,-2.7 1.49,0 2.7,1.21 2.7,2.7V22H17c1.1,0 2,-0.9 2,-2v-4h1.5c1.38,0 2.5,-1.12 2.5,-2.5S21.88,11 20.5,11z"

/**
 * Writes the brand mark - the L - as a bitmap drawable. The same artwork is `patches-bundle.png` in the repo, so
 * the icon Morphe Manager shows for this source and the icon inside the app are one logo, not two.
 *
 * It ships inside the patch bundle as `jigar/jigar_logo.png`; nothing is fetched at patch time.
 */
internal fun ResourcePatchContext.writeJigarLogo() {
    val bytes = JigarIconSource::class.java.getResourceAsStream("/jigar/jigar_logo.png")?.use { it.readBytes() }
        ?: throw app.morphe.patcher.patch.PatchException("jigar/jigar_logo.png is missing from the bundle")
    val dir = get("res").resolve("drawable-nodpi")
    dir.mkdirs()
    dir.resolve("jigar_logo.png").writeBytes(bytes)
}

/** Anchor for the class loader that reads the bundled artwork. */
internal object JigarIconSource

/**
 * Writes the launcher icon of the optional "Jigar Morphe" app-drawer entry: the teal tile with the white puzzle
 * piece, the same mark as the long-press shortcut. A vector, so one file serves every screen density; it
 * replaces the framework info glyph the alias used to borrow.
 */
internal fun ResourcePatchContext.writeJigarIcon() {
    val drawable = get("res").resolve("drawable")
    drawable.mkdirs()
    drawable.resolve("jigar_patches_icon.xml").writeText(
        """
        <?xml version="1.0" encoding="utf-8"?>
        <vector xmlns:android="http://schemas.android.com/apk/res/android"
            android:width="108dp"
            android:height="108dp"
            android:viewportWidth="108"
            android:viewportHeight="108">
            <path android:fillColor="#FF2DBCB1" android:pathData="M0,0h108v108h-108z" />
            <group android:translateX="30" android:translateY="30" android:scaleX="2" android:scaleY="2">
                <path android:fillColor="#FFFFFFFF" android:pathData="$PUZZLE" />
            </group>
        </vector>
        """.trimIndent(),
    )
}
