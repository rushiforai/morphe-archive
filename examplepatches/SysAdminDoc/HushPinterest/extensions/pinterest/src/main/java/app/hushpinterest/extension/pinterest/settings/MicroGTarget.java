/*
 * Original HushPinterest implementation, 2026.
 * Copyright 2026 HushPinterest contributors
 * https://github.com/SysAdminDoc/HushPinterest
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushpinterest.extension.pinterest.settings;

import android.content.Context;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;

import androidx.annotation.Nullable;

import app.hushpinterest.extension.shared.L10n;

/**
 * Which microG-RE this build sends Google sign-in and push notifications to, and what this phone
 * has of it. MicroG 8 goes by another package name than the versions before it, so the two install
 * side by side and a build reaches only the one GmsCore support was set to when patching. A phone
 * with just the other one looks set up and gets neither, which is what {@link #mismatch} says.
 */
final class MicroGTarget {
    private static final String SEVEN = "app.revanced";
    private static final String EIGHT = "app.morphe";

    /** microG-RE as Android sees it. */
    enum State { MISSING, DISABLED, ENABLED, UNKNOWN }

    /** Overrides the vendor written in when patching, for tests. */
    @Nullable
    static volatile String vendorForTests;

    private MicroGTarget() { }

    /** Rewritten when patching to answer the vendor picked in GmsCore support's options. */
    static String patchedVendor() { return SEVEN; }

    private static boolean eight() {
        String forced = vendorForTests;
        return EIGHT.equals(forced != null ? forced : patchedVendor());
    }

    /** The package this build talks to. */
    static String packageName() { return (eight() ? EIGHT : SEVEN) + ".android.gms"; }

    /** The receive action it delivers Firebase messages with. */
    static String receiveAction() { return (eight() ? EIGHT : SEVEN) + ".android.c2dm.intent.RECEIVE"; }

    /** What people call it, a product name that no language changes. */
    static String pickedName() { return eight() ? "MicroG 8" : "MicroG 7"; }

    private static String otherPackageName() { return (eight() ? SEVEN : EIGHT) + ".android.gms"; }

    static String otherName() { return eight() ? "MicroG 7" : "MicroG 8"; }

    static State state(Context context) { return state(context, packageName()); }

    /** Whether this phone has the other microG-RE and not the one this build talks to. */
    static boolean onlyOther(Context context) {
        if (state(context) != State.MISSING) return false;
        State other = state(context, otherPackageName());
        return other == State.ENABLED || other == State.DISABLED;
    }

    /** The mismatch in the phone's language for the settings, or null when there is none. */
    @Nullable
    static String mismatch(@Nullable Context context) {
        if (context == null || !PushReadiness.gmsCore() || !onlyOther(context)) return null;
        return L10n.f(context, "This build uses %1$s, but this phone only has %2$s, so Google sign-in and push "
                + "notifications don't work. Install %1$s, or patch again and pick %2$s in GmsCore support's options.",
                pickedName(), otherName());
    }

    /** The report's line for the microG-RE this build talks to. */
    static String targetLine() { return "microg_target: " + pickedName() + " (" + packageName() + ")"; }

    /** The report's lines for what this phone has: the one this build talks to, then the other one. */
    static String[] installedLines(Context context) {
        String other = installed(context, otherPackageName());
        return new String[] {
                "microg_re: " + installed(context, packageName()),
                "microg_other: " + otherName() + " " + other
                        + (onlyOther(context) ? ". This build can't use it, only " + pickedName() : "")};
    }

    private static State state(Context context, String packageName) {
        try {
            ApplicationInfo app = context.getPackageManager().getPackageInfo(packageName, 0).applicationInfo;
            return app == null ? State.UNKNOWN : app.enabled ? State.ENABLED : State.DISABLED;
        } catch (PackageManager.NameNotFoundException missing) {
            return State.MISSING;
        } catch (RuntimeException unavailable) {
            return State.UNKNOWN;
        }
    }

    private static String installed(Context context, String packageName) {
        State state = state(context, packageName);
        if (state == State.MISSING) return "missing";
        if (state == State.UNKNOWN) return "unknown";
        String version = "unknown";
        try {
            PackageInfo info = context.getPackageManager().getPackageInfo(packageName, 0);
            if (info.versionName != null) version = info.versionName;
        } catch (PackageManager.NameNotFoundException | RuntimeException unavailable) {
            // The state above still says what Android knows.
        }
        return "installed, version " + version + (state == State.ENABLED ? ", enabled" : ", disabled");
    }
}
