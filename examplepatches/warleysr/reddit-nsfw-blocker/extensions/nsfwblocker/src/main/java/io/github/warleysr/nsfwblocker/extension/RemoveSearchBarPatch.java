/*
 * Copyright 2026 warleysr.
 * https://github.com/warleysr/reddit-nsfw-blocker
 *
 * Based on Morphe Patches, Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */

package io.github.warleysr.nsfwblocker.extension;

/**
 * Always-on patch. There is intentionally no setting to turn this off.
 */
@SuppressWarnings("unused")
public final class RemoveSearchBarPatch {

    /**
     * Injection point.
     *
     * @return Always {@code true} so the home and main feed search bar is hidden.
     */
    public static boolean shouldHideSearchBar() {
        return true;
    }
}
