/*
 * Copyright (C) 2026 lavin33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavin33, 2026-12-13
 * Modified by lavin33, 2026-12-04
 */

package com.lavin33.rvx.runtime;

import android.content.Context;
import android.content.SharedPreferences;

import java.security.SecureRandom;

/** A device-local credential. All reads and writes run on VideoDelayReceiver.STORAGE. */
final class AutomationCapability {
    private static final String PREFS_NAME = "runtime_video_delay_automation";
    private static final String KEY_TOKEN = "token";
    private static final int TOKEN_BYTES = 32;
    static final int TOKEN_LENGTH = 2 * TOKEN_BYTES;

    private static AutomationCapability instance;

    private final SharedPreferences prefs;
    private String token;

    private AutomationCapability(Context context) {
        prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        token = prefs.getString(KEY_TOKEN, null);
    }

    static AutomationCapability get(Context context) {
        if (instance == null) instance = new AutomationCapability(context);
        return instance;
    }

    boolean enabled() {
        return token != null;
    }

    boolean enable() {
        return enabled() || replace(newToken());
    }

    boolean revoke() {
        return !enabled() || replace(null);
    }

    boolean rotate() {
        return enabled() && replace(newToken());
    }

    String tokenForCopy() {
        return token;
    }

    boolean matches(String candidate) {
        if (!enabled() || candidate.length() != TOKEN_LENGTH) return false;

        int difference = 0;
        for (int index = 0; index < TOKEN_LENGTH; index++) {
            difference |= token.charAt(index) ^ candidate.charAt(index);
        }
        return difference == 0;
    }

    private boolean replace(String replacement) {
        SharedPreferences.Editor editor = prefs.edit();
        if (replacement == null) {
            editor.remove(KEY_TOKEN);
        } else {
            editor.putString(KEY_TOKEN, replacement);
        }
        if (!editor.commit()) return false;

        token = replacement;
        return true;
    }

    private static String newToken() {
        byte[] random = new byte[TOKEN_BYTES];
        new SecureRandom().nextBytes(random);

        char[] hex = new char[TOKEN_LENGTH];
        for (int index = 0; index < TOKEN_BYTES; index++) {
            hex[2 * index] = Character.forDigit((random[index] & 0xff) >>> 4, 16);
            hex[2 * index + 1] = Character.forDigit(random[index] & 0xf, 16);
        }
        return new String(hex);
    }
}
