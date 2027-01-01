/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */

package app.mix.patches.reddit.sync.sort

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.AccessFlags

internal object SubredditSortOptionsFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC),
    returnType = "V",
    parameters = emptyList(),
    strings = listOf("Hot", "New", "Top", "Comments"),
    custom = { _, classDef -> classDef.sourceFile == "SubredditSortAccessDialogBottomSheet.java" },
)

internal object PerFeedSortFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    parameters = listOf("Ljava/lang/String;"),
    returnType = "Landroid/util/Pair;",
    custom = { _, classDef -> classDef.sourceFile == "PerSubSortHelper.java" },
)
