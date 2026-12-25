/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.settings;

import app.zaxor.extension.zalo.buglog.Patch;
import java.util.Locale;
import java.util.Map;

/** A catalog row, never a claim about which options the user selected in Morphe. */
final class SelectionReview {
    enum Origin { ORIGINAL, UPSTREAM_PERMITTED, UPSTREAM_SUBSTANTIALLY_MODIFIED }
    enum Result { UNTESTED, PASSED, FAILED }
    final String name, commits, permissions;
    final boolean recommended;
    final Origin origin;
    final Patch[] components;
    private Result manual = Result.UNTESTED;

    SelectionReview(String name, boolean recommended, String commits, String permissions,
            Origin origin, Patch... components) {
        this.name = name;
        this.recommended = recommended;
        this.commits = commits;
        this.permissions = permissions;
        this.origin = origin;
        this.components = components;
    }

    boolean matches(String query) {
        String key = query.trim().toLowerCase(Locale.ROOT);
        if (name.toLowerCase(Locale.ROOT).contains(key) || commits.contains(key)
                || permissions.toLowerCase(Locale.ROOT).contains(key)) return true;
        for (Patch patch : components) if (patch.id.contains(key)) return true;
        return false;
    }

    static final class Coverage {
        int registered, observed;
        boolean eligible;
    }

    Coverage coverage(Map<Patch, PatchDiagnostics.State> states, boolean paused) {
        Coverage out = new Coverage();
        out.eligible = !paused && components.length > 0;
        for (Patch patch : components) {
            PatchDiagnostics.State state = states.get(patch);
            if (state != null && state != PatchDiagnostics.State.ABSENT) out.registered++;
            if (state == PatchDiagnostics.State.OBSERVED) out.observed++;
            if (state != PatchDiagnostics.State.APPLIED && state != PatchDiagnostics.State.OBSERVED)
                out.eligible = false;
        }
        return out;
    }

    Result result() { return manual; }
    void record(Result result, Map<Patch, PatchDiagnostics.State> states, boolean paused) {
        if (result != null && coverage(states, paused).eligible) manual = result;
    }
}
