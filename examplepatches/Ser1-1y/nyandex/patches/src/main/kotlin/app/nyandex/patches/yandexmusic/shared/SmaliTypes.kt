/*
 * Copyright 2026 Nyandex contributors.
 *
 * Nyandex: Yandex Music patches for Morphe Patcher.
 * Licensed under the GNU General Public License v3.0; see LICENSE and NOTICE.
 */

package app.nyandex.patches.yandexmusic.shared

// Type descriptors and markers that several patches use in their smali snippets.

internal const val STRING = "Ljava/lang/String;"
internal const val OBJECT = "Ljava/lang/Object;"
internal const val PARCELABLE = "Landroid/os/Parcelable;"
internal const val FUNCTION0 = "Lkotlin/jvm/functions/Function0;"

/** The start of the track model's `toString()`: the model is renamed between builds. */
internal const val TRACK_TO_STRING = "Track{id='"
