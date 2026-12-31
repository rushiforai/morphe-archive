/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
// extensions/gmail/src/main/java/app/zaxor/extension/gmail/GmailSafe.java
// Portions derived from https://github.com/bearinmindcat/morphe-patches (GPL-3.0): org.ungoogled.gmail.Safe
// Modified by https://github.com/k4z3x0r/kazexor-patches

package app.zaxor.extension.gmail;

import android.content.pm.PackageInfo;

@SuppressWarnings("unused")
public final class GmailSafe {

    public static final String MICROG_GMS_PACKAGE = "app.revanced.android.gms";

    private GmailSafe() {
    }

    /**
     * Guards MenuInflater shortcut charAt(0) against empty string caused by XML round-tripping
     * of the Delete backspace shortcut character when strings.xml is decoded/rebuilt.
     */
    public static char charAt(String s, int index) {
        return s != null && index >= 0 && index < s.length() ? s.charAt(index) : (char) 0;
    }

    /**
     * Scopes GoogleSignatureVerifier's MicroG-RE exception strictly to {@code app.revanced.android.gms}
     * so all other packages continue through Gmail's stock signature verification intact.
     */
    public static boolean isMicrogPackage(PackageInfo info) {
        return info != null && MICROG_GMS_PACKAGE.equals(info.packageName);
    }
}
