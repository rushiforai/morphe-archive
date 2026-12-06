/*
 * Copyright 2026 wchill, IMXEren.
 * https://github.com/wchill/patcheddit
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */

package app.mix.extension.syncforreddit.links;

public enum ResolveResult {
    // Let app handle rest of stuff
    CONTINUE,
    // Start app, to make it cache its access_token
    ACCESS_TOKEN_START,
    // Don't do anything - we started resolving
    DO_NOTHING
}
