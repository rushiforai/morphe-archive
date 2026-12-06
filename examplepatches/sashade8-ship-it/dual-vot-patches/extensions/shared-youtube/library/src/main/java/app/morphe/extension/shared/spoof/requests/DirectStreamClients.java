/*
 * Copyright 2026 Dual VoT Patches contributors.
 *
 * Licensed under the GNU General Public License v3.0.
 */

package app.morphe.extension.shared.spoof.requests;

import app.morphe.extension.shared.spoof.ClientType;

/** Client order for uncached, byte-addressable streams, independent of spoof playback. */
final class DirectStreamClients {
    static final ClientType[] ORDER = {
            ClientType.TV_SIMPLY,
            ClientType.TV_DASH,
            ClientType.VISIONOS_1_03
    };

    private DirectStreamClients() {}
}
