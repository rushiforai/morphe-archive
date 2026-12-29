/*
 * Copyright © 2026 Arvind Ji (Jigar Morphe)
 * https://github.com/official-Arvind/Jigar-Morphe
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, version 3.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program. If not, see <https://www.gnu.org/licenses/>.
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to
 * this code.
 */

package app.jigar.extension;

import android.content.Context;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.os.Bundle;

import java.util.ArrayList;
import java.util.List;

/** What the menu screen is allowed to know: brand, and which patches wrote a flag into the manifest. */
public final class MenuInfo {
    public static final String BRAND = "Jigar Morphe";
    public static final String AUTHOR = "Arvind Ji";
    public static final String GITHUB = "https://github.com/official-Arvind/Jigar-Morphe";
    public static final String REPO = "official-Arvind/Jigar-Morphe";

    private MenuInfo() {
    }

    /** Replaced at patch time with the bundle version. Left as "dev" if that step did not run. */
    public static String patchesVersion() {
        return "dev";
    }

    private static volatile Bundle apkFlags;

    public static Bundle flags(Context context) {
        Bundle out = new Bundle();
        try {
            ApplicationInfo info = context.getPackageManager().getApplicationInfo(
                    context.getPackageName(), PackageManager.GET_META_DATA);
            if (info.metaData != null) out.putAll(info.metaData);
            if (!out.getBoolean("app.jigar.menu", false)) {
                Bundle fromApk = readApkManifestFlags(info.sourceDir);
                if (fromApk != null) out.putAll(fromApk);
            }
        } catch (Exception ignored) {
        }
        return out;
    }

    /**
     * Root-mount fallback: when Morphe mounts the patched APK over the stock app, PackageManager still
     * serves the stock AndroidManifest.xml. Inside the app's own process, sourceDir points to the mounted
     * patched APK, so reading its binary AndroidManifest.xml recovers every applied app.jigar.menu.* flag.
     */
    private static Bundle readApkManifestFlags(String sourceDir) {
        Bundle cached = apkFlags;
        if (cached != null) return cached;
        if (sourceDir == null || sourceDir.isEmpty()) return null;
        Bundle parsed = new Bundle();
        try (java.util.zip.ZipFile zip = new java.util.zip.ZipFile(sourceDir)) {
            java.util.zip.ZipEntry entry = zip.getEntry("AndroidManifest.xml");
            if (entry == null) return parsed;
            byte[] data;
            try (java.io.InputStream in = zip.getInputStream(entry);
                 java.io.ByteArrayOutputStream buf = new java.io.ByteArrayOutputStream()) {
                byte[] chunk = new byte[8192];
                int n;
                while ((n = in.read(chunk)) > 0) buf.write(chunk, 0, n);
                data = buf.toByteArray();
            }
            extractMenuFlags(data, false, parsed);
            extractMenuFlags(data, true, parsed);
        } catch (Throwable error) {
            JigarLog.note("menu flags: apk fallback failed: " + error);
        }
        apkFlags = parsed;
        return parsed;
    }

    private static void extractMenuFlags(byte[] data, boolean utf16, Bundle out) {
        final String prefix = "app.jigar.menu";
        final int step = utf16 ? 2 : 1;
        final int prefixBytes = prefix.length() * step;
        for (int i = 0; i <= data.length - prefixBytes; i++) {
            boolean match = true;
            for (int j = 0; j < prefix.length(); j++) {
                if (data[i + j * step] != (byte) prefix.charAt(j) || (utf16 && data[i + j * step + 1] != 0)) {
                    match = false;
                    break;
                }
            }
            if (!match) continue;
            StringBuilder sb = new StringBuilder(prefix);
            int pos = i + prefixBytes;
            while (pos + step <= data.length) {
                int ch = data[pos] & 0xFF;
                if (utf16 && data[pos + 1] != 0) break;
                if ((ch >= 'a' && ch <= 'z') || (ch >= 'A' && ch <= 'Z')
                        || (ch >= '0' && ch <= '9') || ch == '.' || ch == '_') {
                    sb.append((char) ch);
                    pos += step;
                } else {
                    break;
                }
            }
            out.putBoolean(sb.toString(), true);
        }
    }

    public static boolean on(Context context, String key) {
        return flags(context).getBoolean(key, false);
    }

    /**
     * The patches this bundle has for the app the screen is running in, with whether each was applied. The
     * flags are written into the manifest by the patches themselves, so this is what was really patched.
     * The package may carry the Change package name suffix, so it is matched by prefix.
     */
    public static String[][] patches(Context context) {
        Bundle flags = flags(context);
        String pkg = context.getPackageName();
        List<String[]> rows = new ArrayList<>();
        if (pkg.startsWith("com.Splitwise.SplitwiseMobile")) {
            rows.add(new String[]{"Enable premium features (Splitwise)", flag(flags, "app.jigar.menu.premium")});
            rows.add(new String[]{"Hide Pro ads and upsells", flag(flags, "app.jigar.menu.proads")});
            rows.add(new String[]{"AMOLED black (Splitwise)", flag(flags, "app.jigar.menu.amoled")});
            rows.add(new String[]{"Material You (Splitwise)", flag(flags, "app.jigar.menu.materialyou")});
            rows.add(new String[]{"GmsCore support (Splitwise)", flag(flags, "app.jigar.menu.gmscore")});
        } else if (pkg.startsWith("com.truecaller")) {
            rows.add(new String[]{"Enable premium features (Truecaller)", flag(flags, "app.jigar.menu.premium")});
            rows.add(new String[]{"Hide ads (Truecaller)", flag(flags, "app.jigar.menu.hideads")});
            rows.add(new String[]{"Hide after-call screen", flag(flags, "app.jigar.menu.aftercall")});
            rows.add(new String[]{"Anonymous profile viewing", flag(flags, "app.jigar.menu.anonview")});
            rows.add(new String[]{"Anonymous search", flag(flags, "app.jigar.menu.anonsearch")});
            rows.add(new String[]{"Hide bottom bar tabs (Truecaller)", flag(flags, "app.jigar.menu.tctabs")});
            rows.add(new String[]{"Plain caller announcement (Truecaller)", flag(flags, "app.jigar.menu.plainannounce")});
            rows.add(new String[]{"GmsCore support (Truecaller)", flag(flags, "app.jigar.menu.gmscore")});
        } else if (pkg.startsWith("com.chess")) {
            rows.add(new String[]{"Live Stockfish HUD (Chess)", flag(flags, "app.jigar.menu.chessstockfish")});
            rows.add(new String[]{"Bundle Stockfish 19 (Chess)", flag(flags, "app.jigar.menu.chessstockfish19")});
        } else if (pkg.startsWith("com.cricbuzz")) {
            rows.add(new String[]{"Hide ads (Cricbuzz)", flag(flags, "app.jigar.menu.hideads")});
        } else if (pkg.startsWith("com.google.android.googlequicksearchbox")) {
            rows.add(new String[]{"Unlock Gemini web features", flag(flags, "app.jigar.menu.geminiweb")});
            rows.add(new String[]{"Unlock all-region features (Gemini)", flag(flags, "app.jigar.menu.geminiregion")});
            rows.add(new String[]{"Unlock media generation tools (Gemini)", flag(flags, "app.jigar.menu.geminimedia")});
            rows.add(new String[]{"Unlock mode picker (Gemini)", flag(flags, "app.jigar.menu.geminimodepicker")});
            rows.add(new String[]{"Hide disclaimers and upsells (Gemini)", flag(flags, "app.jigar.menu.geminiclean")});
            rows.add(new String[]{"Native Jigar Morphe settings (Gemini)", flag(flags, "app.jigar.menu.geminisettings")});
            rows.add(new String[]{"Unlock Gemini thinking levels (Normal & Task)", flag(flags, "app.jigar.menu.geminithinking")});
        } else if (pkg.startsWith("com.google.android.apps.photos")) {
            rows.add(new String[]{"Unlimited backup (Pixel XL)", flag(flags, "app.jigar.menu.pixelspoof")});
            rows.add(new String[]{"Only real camera photos count as Camera", flag(flags, "app.jigar.menu.dcimcamera")});
            rows.add(new String[]{"Backup doctor (Google Photos)", flag(flags, "app.jigar.menu.backupdoctor")});
            rows.add(new String[]{"Storage audit (Google Photos)", flag(flags, "app.jigar.menu.storageaudit")});
            rows.add(new String[]{"Clean shares (Google Photos)", flag(flags, "app.jigar.menu.cleanshare")});
            rows.add(new String[]{"Removable storage (Google Photos)", flag(flags, "app.jigar.menu.removable")});
            rows.add(new String[]{"GmsCore support (Google Photos)", flag(flags, "app.jigar.menu.gmscore")});
        } else if (pkg.startsWith("com.mxtech.videoplayer")) {
            rows.add(new String[]{"All codecs", flag(flags, "app.jigar.menu.codec")});
            rows.add(new String[]{"Skip license check", flag(flags, "app.jigar.menu.license")});
            rows.add(new String[]{"GmsCore support (MX Player Pro)", flag(flags, "app.jigar.menu.gmscore")});
        } else if (pkg.startsWith("idm.internet.download.manager")) {
            rows.add(new String[]{"Remove ads (1DM)", flag(flags, "app.jigar.menu.hideads")});
            rows.add(new String[]{"Remove 1DM+ promotions", flag(flags, "app.jigar.menu.promos")});
            rows.add(new String[]{"Rename to IDM+", flag(flags, "app.jigar.menu.rename")});
        } else if (pkg.startsWith("com.openai.chatgpt")) {
            rows.add(new String[]{"Hide ads (ChatGPT)", flag(flags, "app.jigar.menu.hideads")});
            rows.add(new String[]{"Remove telemetry (ChatGPT)", flag(flags, "app.jigar.menu.telemetry")});
            rows.add(new String[]{"Hide upgrade prompts (ChatGPT)", flag(flags, "app.jigar.menu.promos")});
            rows.add(new String[]{"Hide follow-up suggestions (ChatGPT)", flag(flags, "app.jigar.menu.followups")});
            rows.add(new String[]{"Temporary chats by default (ChatGPT)", flag(flags, "app.jigar.menu.tempchat")});
            rows.add(new String[]{"Copy answers as plain text (ChatGPT)", flag(flags, "app.jigar.menu.plaincopy")});
            rows.add(new String[]{"Open links in your browser (ChatGPT)", flag(flags, "app.jigar.menu.extbrowser")});
            rows.add(new String[]{"Export chats as Markdown (ChatGPT)", flag(flags, "app.jigar.menu.mdexport")});
            rows.add(new String[]{"GmsCore support (ChatGPT)", flag(flags, "app.jigar.menu.gmscore")});
        } else if (pkg.startsWith("com.google.android.inputmethod.latin")) {
            rows.add(new String[]{"Pixel features (Gboard)", flag(flags, "app.jigar.menu.gboardfeatures")});
            rows.add(new String[]{"Pixel look (Gboard)", flag(flags, "app.jigar.menu.gboardlook")});
            rows.add(new String[]{"Clipboard history (Gboard)", flag(flags, "app.jigar.menu.gboardclipboard")});
            rows.add(new String[]{"Incognito (Gboard)", flag(flags, "app.jigar.menu.gboardincognito")});
            rows.add(new String[]{"Rambler auto-stop (Gboard)", flag(flags, "app.jigar.menu.gboardramblerstop")});
            rows.add(new String[]{"Silent voice typing (Gboard)", flag(flags, "app.jigar.menu.gboardsilent")});
            rows.add(new String[]{"Bluetooth microphone (Gboard)", flag(flags, "app.jigar.menu.gboardbtmic")});
            rows.add(new String[]{"Signature check (Gboard)", flag(flags, "app.jigar.menu.signature")});
            rows.add(new String[]{"Install next to the original (Gboard)", pkg.endsWith(".jigar") ? "true" : "false"});
        } else if (pkg.startsWith("com.metalsoft.trackchecker_mobile")) {
            rows.add(new String[]{"Remove ads (TrackChecker)", flag(flags, "app.jigar.menu.hideads")});
        } else if (pkg.startsWith("com.dv.adm")) {
            rows.add(new String[]{"Remove ads (ADM)", flag(flags, "app.jigar.menu.hideads")});
        } else if (pkg.startsWith("com.imo.android.imoimhd")) {
            rows.add(new String[]{"Remove ads (IMO)", flag(flags, "app.jigar.menu.hideads")});
            rows.add(new String[]{"Hide voice rooms tab (IMO)", flag(flags, "app.jigar.menu.hidevoice")});
            rows.add(new String[]{"Hide emoji suggestions (IMO)", flag(flags, "app.jigar.menu.hidesuggest")});
            rows.add(new String[]{"Spoof signature (IMO)", flag(flags, "app.jigar.menu.sigspoof")});
            rows.add(new String[]{"Allow screenshots (IMO)", flag(flags, "app.jigar.menu.screenshots")});
            rows.add(new String[]{"Allow story recording during calls (IMO)", flag(flags, "app.jigar.menu.storycall")});
            rows.add(new String[]{"Allow sending apps (IMO)", flag(flags, "app.jigar.menu.sendapk")});
            rows.add(new String[]{"Disappearing messages (IMO)", flag(flags, "app.jigar.menu.burn")});
            rows.add(new String[]{"Hide Premium on Me page (IMO)", flag(flags, "app.jigar.menu.hidepremium")});
                } else if (pkg.startsWith("net.dinglisch.android.taskerm")) {
            rows.add(new String[]{"Unlock Tasker", flag(flags, "app.jigar.menu.premium")});
        } else if (pkg.startsWith("com.voidware.voidcaller")) {
            rows.add(new String[]{"Unlock Voidcaller Premium", flag(flags, "app.jigar.menu.vcpremium")});
            rows.add(new String[]{"Bypass Voidcaller Play check", flag(flags, "app.jigar.menu.vcplaybypass")});
        } else if (pkg.startsWith("com.cv.docscanner")) {
            rows.add(new String[]{"Enable premium features (Doc Scanner)", flag(flags, "app.jigar.menu.premium")});
            rows.add(new String[]{"Hide ads (Doc Scanner)", flag(flags, "app.jigar.menu.hideads")});
            rows.add(new String[]{"Declutter", flag(flags, "app.jigar.menu.declutter")});
            rows.add(new String[]{"GmsCore support (Doc Scanner)", flag(flags, "app.jigar.menu.gmscore")});
            rows.add(new String[]{"Allow clone", flag(flags, "app.jigar.menu.allowclone")});
        }
        // The universal patches run on every app, so their rows are appended here instead of being retyped per
        // app - one copy means an app cannot quietly lose a row the others have.
        // "Remove ads and trackers" is one patch; advertising ID and analytics are its options, not patches of their own.
        boolean ads = "true".equals(flag(flags, "app.jigar.menu.ads")) || "true".equals(flag(flags, "app.jigar.menu.adid"))
                || "true".equals(flag(flags, "app.jigar.menu.analytics"));
        rows.add(new String[]{"Remove ads and trackers", ads ? "true" : "false"});
        rows.add(new String[]{"Change package name", flag(flags, "app.jigar.menu.clone")});
        return rows.toArray(new String[0][]);
    }

    private static String flag(Bundle flags, String key) {
        return flags.getBoolean(key, false) ? "true" : "false";
    }
}
