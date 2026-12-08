/*
 * Copyright 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 *
 * Ported from the 1Weather patches in hxreborn/morphe-patches (GPL-3.0-only),
 * re-resolved for 13.2.0.
 */

package dev.hyzor.patches.oneweather.shorts

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.AccessFlags
import dev.hyzor.patches.oneweather.shared.Constants.TODAY_CARDS_ORDER

/**
 * `TodayCardsOderMap.getTodayCards()Map`.
 *
 * The data class getter behind the Today screen's card order: the Compose screen sorts its
 * card sections by this map. The class ships unobfuscated in 13.2.0, so the method name is
 * pinned.
 */
internal object TodayCardsFingerprint : Fingerprint(
    definingClass = TODAY_CARDS_ORDER,
    name = "getTodayCards",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Ljava/util/Map;",
    parameters = emptyList(),
)
