/*
 * Copyright (C) 2026 lavinhoque33
 *
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-12-01
 */

package app.morphe.extension.shared.settings.preference;

import androidx.annotation.Nullable;

/**
 * A read-only preference row whose text the user can copy with a long press,
 * see {@link ReadOnlyPreferenceCopy}.
 */
public interface CopyablePreference {

    /**
     * @return The text a long press on this row copies, or null if the row has nothing to copy.
     */
    @Nullable
    String getCopyText();
}
