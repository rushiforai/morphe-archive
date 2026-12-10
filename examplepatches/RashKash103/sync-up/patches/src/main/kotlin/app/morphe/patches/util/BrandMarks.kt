package app.morphe.patches.util

import app.morphe.patcher.patch.ResourcePatchContext

/**
 * Writes a service's own mark into the app's drawables.
 *
 * <p>A mirrored thread's heading says a handle and nothing else, and a handle is a handle on
 * either service — so the bar carries the mark of wherever the post actually came from, and
 * tapping it opens the post there.
 *
 * <p><b>Added rather than borrowed.</b> Nothing in Sync draws either of these, and most of the
 * app's own drawables are not there any more in any case: R8's resource shrinker left every
 * unused one's name and id behind and replaced the drawing with a stub. So the mark is written
 * in as a real `<vector>`, under a name of ours that nothing else can collide with.
 *
 * <p>The extension looks it up by that name at runtime rather than by a number, because a
 * resource added at patch time has no id anything can be compiled against — and because a build
 * carrying one of the two mirror patches and not the other should find one mark and not the
 * other, and go without rather than fail.
 *
 * <p><b>Drawn as outlines, which is what the bar around them is.</b> Sync's own toolbar buttons
 * are stroked icons of a single weight, so a solid shape beside them reads as heavier than
 * everything else in the row. These are the stroked forms, at the two-unit width and round caps
 * the rest of that family is drawn with.
 *
 * <p>No colour is written into the drawing: a literal one would disappear in one of the two
 * themes, so it is tinted at runtime from the colour Sync has just given the words beside it.
 *
 * @param tint A theme attribute to tint the whole drawing with, for a copy that nothing tints
 *             at runtime. **A settings row is that case**: the toolbar's mark is given its
 *             colour by the code that draws it, and a row's icon is given none — so the same
 *             outlines written without a tint are a white stroke on a white screen. Sync's own
 *             row icons carry `android:tint="?attr/colorControlNormal"`, which is what this is
 *             for.
 */
internal fun ResourcePatchContext.writeBrandMark(
    named: String,
    outlines: List<String>,
    tint: String? = null,
) {
    // On the tag itself rather than as a line of its own, so that leaving it out cannot leave
    // a stray margin character behind in the written file.
    val tinted = if (tint == null) "" else "\n    android:tint=\"$tint\""

    val paths = outlines.joinToString("\n") { data ->
        """
        |    <path
        |        android:strokeColor="#FFFFFFFF"
        |        android:strokeWidth="2"
        |        android:strokeLineCap="round"
        |        android:strokeLineJoin="round"
        |        android:pathData="$data" />
        """.trimMargin()
    }

    get("res/drawable/$named.xml").writeText(
        """
        |<?xml version="1.0" encoding="utf-8"?>
        |<vector xmlns:android="http://schemas.android.com/apk/res/android"$tinted
        |    android:width="24dp"
        |    android:height="24dp"
        |    android:viewportWidth="24"
        |    android:viewportHeight="24">
        |$paths
        |</vector>
        """.trimMargin() + "\n",
    )
}

/**
 * Tabler's `brand-instagram`, outlined, which is MIT licensed — see NOTICE.
 *
 * <p>Taken verbatim rather than redrawn: a mark a reader recognises at a glance is the whole
 * point of it, and these are the shapes the services themselves are known by.
 */
internal val INSTAGRAM_MARK = listOf(
    "M3 7a4 4 0 0 1 4 -4h10a4 4 0 0 1 4 4v10a4 4 0 0 1 -4 4h-10a4 4 0 0 1 -4 -4l0 -10",
    "M8.5 12a3.5 3.5 0 1 0 7 0a3.5 3.5 0 0 0 -7 0",
    "M17 7v.01",
)

/**
 * Tabler's `heart`, outlined, likewise.
 *
 * <p>Both services this bundle mirrors count a heart, and neither has anything an arrow means.
 * Sync's own `outline_favorite_border_24` looked like the obvious one to borrow and is a stub:
 * the shrinker left its name and its id and took the drawing away, so asking for it answers
 * `Resources$NotFoundException` — measured on a device, where the chip simply kept its arrows.
 */
internal val HEART_MARK = listOf(
    "M19.5 12.572l-7.5 7.428l-7.5 -7.428a5 5 0 1 1 7.5 -6.566a5 5 0 1 1 7.5 6.572",
)

/** Tabler's `brand-x`, outlined, likewise. */
internal val X_MARK = listOf(
    "M4 4l11.733 16h4.267l-11.733 -16l-4.267 0",
    "M4 20l6.768 -6.768m2.46 -2.46l6.772 -6.772",
)
