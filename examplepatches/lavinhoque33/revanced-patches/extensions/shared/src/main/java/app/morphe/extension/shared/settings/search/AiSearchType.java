/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/5927
 *
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */

package app.morphe.extension.shared.settings.search;

/** The explicitly selected on-device backend, or ordinary settings search. */
public enum AiSearchType {
    NONE,
    GEMINI_NANO,
    GEMMA_EMBEDDINGS
}
