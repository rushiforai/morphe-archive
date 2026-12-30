/*
 * Copyright (C) 2026 piko <https://github.com/crimera/piko>
 *
 * See the included NOTICE file for GPLv3 §7(b) terms that apply to this code.
 */

package app.morphe.extension.instagram.patches.devFlags;

public enum FlagState {
    DEFAULT,
    ENABLE,
    DISABLE;

    @Override
    public String toString() {
        // The saved value: in Turkish the default locale would turn DISABLE into "d\u0131sable".
        return name().toLowerCase(java.util.Locale.ROOT);
    }
}