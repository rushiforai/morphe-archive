// SPDX-FileCopyrightText: 2026 JoanComasFdz
// SPDX-License-Identifier: GPL-3.0-only

package com.onelouder.baconreader;

public class Preferences {
    public static boolean getNotifyOnMessage() {
        return false;
    }

    public static boolean getInternalBrowser() {
        return false;
    }

    /** "Hide Blocked User comments" (Settings → Detail View), on by default. */
    public static boolean getHideBlockedUserComments() {
        return true;
    }
}
