package app.pebblepatches.extension.pdgalive;

import java.util.UUID;

/**
 * AppMessage keys and message types shared with the PDGA Live watchapp (watchapps/pdga-live).
 * Any change here must be mirrored in the watchapp's package.json messageKeys and round.h.
 */
final class PdgaPebbleProtocol {
    static final UUID WATCHAPP_UUID = UUID.fromString("6f0b6c1e-3a52-4f0e-9d57-8f2f4b1c7a90");

    // Keys.
    static final int KEY_MSG_TYPE = 0;
    static final int KEY_HOLE_COUNT = 1;
    static final int KEY_CURRENT_HOLE = 2;
    /** One byte per hole, for each layout. */
    static final int KEY_PARS = 3;
    /** Little-endian uint16 per hole, for each layout. */
    static final int KEY_DISTANCES = 4;
    static final int KEY_HOLE_LABELS = 5;
    static final int KEY_FLAGS = 6;
    static final int KEY_PLAYER_NAMES = 7;
    static final int KEY_PLAYER_SCORES = 8;
    static final int KEY_PLAYER_COUNT = 11;
    static final int KEY_STARTING_HOLE = 12;
    /** Identifies the scorecard, so that scores never end up on a different one. */
    static final int KEY_ROUND_ID = 13;
    static final int KEY_LAYOUT_COUNT = 14;
    static final int KEY_PLAYER_LAYOUTS = 15;
    static final int KEY_PLAYER_FLAGS = 16;
    /** One byte per hole, 1 if the hole has notes. */
    static final int KEY_HOLE_NOTES = 17;
    /** PDGA Live's ID, because positions change when a player leaves the card. See KEY_PLAYER_IDS. */
    static final int KEY_PLAYER_ID = 20;
    static final int KEY_HOLE = 21;
    static final int KEY_SCORE = 22;
    static final int KEY_TEXT = 23;
    static final int KEY_MESSAGE_IDS = 24;
    static final int KEY_MESSAGE_FLAGS = 25;
    /** Longest text in bytes that the watch has memory for. Sent with each scorecard request. */
    static final int KEY_TEXT_LIMIT = 26;
    /** Little-endian int32 per player or team. */
    static final int KEY_PLAYER_IDS = 27;
    /** Hole index of each score conflict. */
    static final int KEY_CONFLICT_HOLES = 28;

    // Phone to watch.
    static final int MSG_SCORECARD = 1;
    static final int MSG_NO_ROUND = 3;
    /** The phone can't take scores because PDGA Live isn't running. */
    static final int MSG_APP_CLOSED = 4;
    static final int MSG_HOLE_NOTES = 5;
    static final int MSG_MESSAGES = 6;
    static final int MSG_CONFLICTS = 7;

    // Watch to phone.
    static final int MSG_SET_SCORE = 10;
    static final int MSG_CHANGE_HOLE = 11;
    static final int MSG_REQUEST_SCORECARD = 12;
    static final int MSG_FINISH_ON_PHONE = 13;

    private PdgaPebbleProtocol() {
    }
}
