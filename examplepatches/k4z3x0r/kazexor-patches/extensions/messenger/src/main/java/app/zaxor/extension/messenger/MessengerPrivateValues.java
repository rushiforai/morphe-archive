/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.messenger;

import app.zaxor.aurora.AuroraSealedValues;
import java.security.GeneralSecurityException;

final class MessengerPrivateValues {
    static final String PREFIX = AuroraSealedValues.PREFIX;
    private static final AuroraSealedValues VALUES = new AuroraSealedValues("app.zaxor.messenger.settings.v1");

    private MessengerPrivateValues() {}

    static boolean protects(String name) {
        return "msg_x0r_decoy_pin".equals(name) || "msg_x0r_contact_notes_json".equals(name)
                || "msg_x0r_call_ledger_log".equals(name) || "msg_x0r_macros_json".equals(name)
                || MessengerSettings.KEY_SCHEDULED_QUEUE_JSON.equals(name)
                || MessengerSettings.KEY_SCHEDULED_MSGS_JSON.equals(name)
                || MessengerSettings.KEY_E2EE_PINS_JSON.equals(name)
                || MessengerSettings.KEY_AUTO_REPLY_TEXT.equals(name)
                || MessengerSettings.KEY_AUTO_REPLY_KEYWORDS.equals(name)
                || "msg_profile_pre_snapshot".equals(name);
    }

    static String encode(String name, String value) throws GeneralSecurityException {
        return protects(name) ? VALUES.encode(name, value) : value;
    }

    static String decode(String name, String value) throws GeneralSecurityException {
        return protects(name) ? VALUES.decode(name, value) : value;
    }
}
