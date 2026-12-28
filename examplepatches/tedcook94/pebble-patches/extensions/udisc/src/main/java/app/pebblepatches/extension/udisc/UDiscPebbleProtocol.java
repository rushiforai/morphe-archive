package app.pebblepatches.extension.udisc;

import java.util.UUID;

/**
 * AppMessage keys and message types shared with the UDisc watchapp (watchapps/udisc).
 * Any change here must be mirrored in the watchapp's package.json messageKeys and C code.
 */
final class UDiscPebbleProtocol {
    static final UUID WATCHAPP_UUID = UUID.fromString("1ca3b862-5d92-43cb-85e2-f0b1b8c3ffc2");

    // Keys.
    static final int KEY_MSG_TYPE = 0;
    static final int KEY_HOLE_COUNT = 1;
    static final int KEY_CURRENT_HOLE = 2;
    static final int KEY_PARS = 3;
    static final int KEY_DISTANCES = 4;
    static final int KEY_HOLE_LABELS = 5;
    static final int KEY_FLAGS = 6;
    static final int KEY_PLAYER_NAMES = 7;
    static final int KEY_PLAYER_SCORES = 8;
    static final int KEY_PLAYER_START = 9;
    static final int KEY_COURSE_NAME = 10;
    static final int KEY_PLAYER_COUNT = 11;
    static final int KEY_STARTING_HOLE = 12;
    static final int KEY_ROUND_ID = 13;
    /** Position on the scorecard. Watchapps from 1.0.5 on also send KEY_PLAYER_ID, which wins. */
    static final int KEY_PLAYER = 20;
    static final int KEY_HOLE = 21;
    static final int KEY_SCORE = 22;
    static final int KEY_PLAYER_ID = 23;
    /** Little-endian int32 per player. */
    static final int KEY_PLAYER_IDS = 24;

    // Phone to watch. Every scorecard message is a full snapshot, including the current hole.
    static final int MSG_SCORECARD = 1;
    static final int MSG_NO_ROUND = 3;

    // Watch to phone.
    static final int MSG_SET_SCORE = 10;
    static final int MSG_CHANGE_HOLE = 11;
    static final int MSG_REQUEST_SCORECARD = 12;
    static final int MSG_FINISH_ON_PHONE = 13;

    // KEY_FLAGS bits.
    static final int FLAG_DISTANCES_IN_FEET = 1;
    static final int FLAG_HIDE_OVERALL_SCORE = 1 << 1;
    static final int FLAG_ORDER_BY_TEE_ORDER = 1 << 2;

    private UDiscPebbleProtocol() {
    }
}
