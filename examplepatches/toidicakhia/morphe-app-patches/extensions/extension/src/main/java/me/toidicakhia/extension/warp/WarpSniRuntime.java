/*
 * Copyright (C) 2026 toidicakhia
 *
 * This file is part of morphe-app-patches.
 *
 * morphe-app-patches is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * morphe-app-patches is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with morphe-app-patches.  If not, see <https://www.gnu.org/licenses/>.
 */
package me.toidicakhia.extension.warp;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageInfo;
import android.util.Log;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.RandomAccessFile;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

/**
 * Applies the in-app custom MASQUE SNI setting by loading a patched copy of
 * libwarp_mobile.so from the app private files directory. The packaged library
 * is used unchanged whenever no custom hostname is configured.
 */
public final class WarpSniRuntime {
    private static final String TAG = "WarpSni";
    private static final String PREFS_NAME = "warp_patches";
    private static final String KEY_SNI = "custom_sni_hostname";
    private static final String FALLBACK_DEFAULT_SNI = "www.cloudflare.com";
    private static final int MAX_SNI_BYTES = 30;
    private static final int[] SLOT_LENGTHS = {36, 42, 30, 36, 36, 42, 30, 36, 36, 42, 30, 36};
    private static final String LIBRARY_NAME = "libwarp_mobile.so";
    private static final String LIBRARY_DIR = "warp_sni";

    private static final Object LOAD_LOCK = new Object();
    private static volatile String buildDefaultHostname;
    private static boolean libraryLoaded;

    private WarpSniRuntime() {
    }

    private static final class CodeSite {
        final long offset;
        final int kind;
        final int register;

        CodeSite(long offset, int kind, int register) {
            this.offset = offset;
            this.kind = kind;
            this.register = register;
        }
    }

    private static final class AbiSpec {
        final String abi;
        final long[] slotOffsets;
        final CodeSite[] codeSites;

        AbiSpec(String abi, long[] slotOffsets, CodeSite[] codeSites) {
            this.abi = abi;
            this.slotOffsets = slotOffsets;
            this.codeSites = codeSites;
        }
    }

    private static final int ARM64 = 1;
    private static final int THUMB_MOVS8 = 2;
    private static final int THUMB_MOVW = 3;
    private static final int X86 = 4;
    private static final int X8664 = 5;
    private static final int X8664_REX = 6;

    private static final AbiSpec ARM64_SPEC = new AbiSpec(
            "arm64-v8a",
            new long[] {
                    0x29e1cbL, 0x29e1efL, 0x29e219L, 0x29e237L,
                    0x2a3b30L, 0x2a3b54L, 0x2a3b7eL, 0x2a3b9cL,
                    0x2a5148L, 0x2a516cL, 0x2a5196L, 0x2a51b4L
            },
            new CodeSite[] {
                    new CodeSite(0xA79704L, ARM64, 13),
                    new CodeSite(0xA79770L, ARM64, 9),
                    new CodeSite(0xA79774L, ARM64, 10),
                    new CodeSite(0xB429E0L, ARM64, 11),
                    new CodeSite(0xB429ECL, ARM64, 12),
                    new CodeSite(0xB429FCL, ARM64, 9),
                    new CodeSite(0xB5AA00L, ARM64, 11),
                    new CodeSite(0xB5AA0CL, ARM64, 12),
                    new CodeSite(0xB5AA20L, ARM64, 9)
            });

    private static final AbiSpec ARMV7_SPEC = new AbiSpec(
            "armeabi-v7a",
            new long[] {
                    0x1c2b00L, 0x1c2b24L, 0x1c2b4eL, 0x1c2b6cL,
                    0x1c399eL, 0x1c39c2L, 0x1c39ecL, 0x1c3a0aL,
                    0x1c6f64L, 0x1c6f88L, 0x1c6fb2L, 0x1c6fd0L
            },
            new CodeSite[] {
                    new CodeSite(0x587C0EL, THUMB_MOVS8, 7),
                    new CodeSite(0x587C38L, THUMB_MOVW, 3),
                    new CodeSite(0x587C3EL, THUMB_MOVS8, 3),
                    new CodeSite(0x587C42L, THUMB_MOVS8, 7),
                    new CodeSite(0x5A1B2CL, THUMB_MOVS8, 6),
                    new CodeSite(0x5A1B56L, THUMB_MOVW, 3),
                    new CodeSite(0x5A1B5CL, THUMB_MOVS8, 3),
                    new CodeSite(0x5A1B60L, THUMB_MOVS8, 6),
                    new CodeSite(0x5E9CBCL, THUMB_MOVW, 3),
                    new CodeSite(0x5E9CD8L, THUMB_MOVW, 0),
                    new CodeSite(0x5E9CDEL, THUMB_MOVS8, 0),
                    new CodeSite(0x5E9CE2L, THUMB_MOVS8, 3)
            });

    private static final AbiSpec X86_SPEC = new AbiSpec(
            "x86",
            new long[] {
                    0x20cc24L, 0x20cc48L, 0x20cc72L, 0x20cc90L,
                    0x2128ceL, 0x2128f2L, 0x21291cL, 0x21293aL,
                    0x213567L, 0x21358bL, 0x2135b5L, 0x2135d3L
            },
            new CodeSite[] {
                    new CodeSite(0xBE52C5L, X86, 0xBA),
                    new CodeSite(0xBE52E4L, X86, 0xB8),
                    new CodeSite(0xBE52ECL, X86, 0xBF),
                    new CodeSite(0xC9E6E1L, X86, 0xBA),
                    new CodeSite(0xC9E71FL, X86, 0xB8),
                    new CodeSite(0xC9E727L, X86, 0xBB),
                    new CodeSite(0xCBBABEL, X86, 0xBA),
                    new CodeSite(0xCBBAF5L, X86, 0xB8),
                    new CodeSite(0xCBBAFDL, X86, 0xBF)
            });

    private static final AbiSpec X8664_SPEC = new AbiSpec(
            "x86_64",
            new long[] {
                    0x2bcb78L, 0x2bcb9cL, 0x2bcbc6L, 0x2bcbe4L,
                    0x2c0d7fL, 0x2c0da3L, 0x2c0dcdL, 0x2c0debL,
                    0x2c374cL, 0x2c3770L, 0x2c379aL, 0x2c37b8L
            },
            new CodeSite[] {
                    new CodeSite(0xADF27AL, X8664, 0xB8),
                    new CodeSite(0xADF27FL, X8664, 0xB9),
                    new CodeSite(0xADF2A1L, X8664, 0xBF),
                    new CodeSite(0xB2F975L, X8664, 0xB9),
                    new CodeSite(0xB2F97AL, X8664, 0xBA),
                    new CodeSite(0xB2F995L, X8664_REX, 0xBF),
                    new CodeSite(0xB877F3L, X8664, 0xB8),
                    new CodeSite(0xB877F8L, X8664, 0xB9),
                    new CodeSite(0xB87817L, X8664, 0xBF)
            });

    public static String normalizeHostname(String value) {
        if (value == null) {
            return null;
        }
        // Locale.ROOT: the default locale turns 'I' into a dotless 'i' in
        // Turkish, which would reject valid hostnames such as
        // IMAGEDELIVERY.NET and diverge from the patcher-side validation.
        String host = value.trim().toLowerCase(Locale.ROOT);
        if (host.isEmpty() || host.length() > MAX_SNI_BYTES) {
            return null;
        }
        String[] labels = host.split("\\.", -1);
        for (String label : labels) {
            if (label.isEmpty() || label.length() > 63) {
                return null;
            }
            char first = label.charAt(0);
            char last = label.charAt(label.length() - 1);
            if (first == '-' || last == '-') {
                return null;
            }
            for (int i = 0; i < label.length(); i++) {
                char ch = label.charAt(i);
                boolean ok = (ch >= 'a' && ch <= 'z') || (ch >= '0' && ch <= '9') || ch == '-';
                if (!ok) {
                    return null;
                }
            }
        }
        return host;
    }

    private static SharedPreferences prefs(Context context) {
        return context.getApplicationContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    public static String getCustomHostname(Context context) {
        return getCustomHostname(prefs(context));
    }

    static String getCustomHostname(SharedPreferences prefs) {
        if (prefs == null) {
            return null;
        }
        return normalizeHostname(prefs.getString(KEY_SNI, ""));
    }

    public static String getConfiguredHostname(Context context) {
        String custom = getCustomHostname(context);
        if (custom != null) {
            return custom;
        }
        return getBuildDefaultHostname(context);
    }

    static String getConfiguredHostname(SharedPreferences prefs, String buildDefaultHostname) {
        String custom = getCustomHostname(prefs);
        if (custom != null) {
            return custom;
        }
        String buildDefault = normalizeHostname(buildDefaultHostname);
        return buildDefault != null ? buildDefault : FALLBACK_DEFAULT_SNI;
    }

    public static String getBuildDefaultHostname(Context context) {
        String cached = buildDefaultHostname;
        if (cached != null) {
            return cached;
        }
        String detected = detectBuildDefaultFromApk(context);
        // Cache the fallback too: detection reads the APK and runs on the
        // settings UI thread, so a failure must not repeat it on every
        // row attach and dialog open.
        String resolved = detected != null ? detected : FALLBACK_DEFAULT_SNI;
        buildDefaultHostname = resolved;
        return resolved;
    }

    public static void saveCustomHostname(Context context, String hostname) {
        saveCustomHostname(prefs(context), hostname);
    }

    static void saveCustomHostname(SharedPreferences prefs, String hostname) {
        if (prefs == null) {
            return;
        }
        SharedPreferences.Editor editor = prefs.edit();
        String normalized = normalizeHostname(hostname);
        if (normalized == null) {
            editor.remove(KEY_SNI);
        } else {
            editor.putString(KEY_SNI, normalized);
        }
        // commit() rather than apply(): Save & restart kills the process
        // right away, and an async apply() write can be lost if the process
        // dies before the flush.
        editor.commit();
    }

    private static AbiSpec currentAbiSpec() {
        String[] abis = android.os.Build.SUPPORTED_ABIS;
        if (abis != null) {
            for (String abi : abis) {
                if ("arm64-v8a".equals(abi)) {
                    return ARM64_SPEC;
                }
                if ("armeabi-v7a".equals(abi) || "armeabi".equals(abi)) {
                    return ARMV7_SPEC;
                }
                if ("x86_64".equals(abi)) {
                    return X8664_SPEC;
                }
                if ("x86".equals(abi)) {
                    return X86_SPEC;
                }
            }
        }
        return null;
    }

    private static List<String> apkPaths(Context context) {
        List<String> paths = new ArrayList<>();
        ApplicationInfo info = context.getApplicationInfo();
        if (info.sourceDir != null) {
            paths.add(info.sourceDir);
        }
        if (info.splitSourceDirs != null) {
            for (String split : info.splitSourceDirs) {
                if (split != null && !paths.contains(split)) {
                    paths.add(split);
                }
            }
        }
        return paths;
    }

    private static String entryName(AbiSpec spec) {
        return "lib/" + spec.abi + "/" + LIBRARY_NAME;
    }

    private static String readHostnameBytes(byte[] buffer) {
        int length = 0;
        while (length < buffer.length && buffer[length] != 0) {
            length++;
        }
        return normalizeHostname(new String(buffer, 0, length, StandardCharsets.US_ASCII));
    }

    private static String detectBuildDefaultFromApk(Context context) {
        AbiSpec spec = currentAbiSpec();
        if (spec == null || context == null) {
            return null;
        }
        String entry = entryName(spec);
        int slotLength = SLOT_LENGTHS[0];
        long slotOffset = spec.slotOffsets[0];
        for (String apk : apkPaths(context)) {
            try (ZipFile zip = new ZipFile(apk)) {
                ZipEntry zipEntry = zip.getEntry(entry);
                if (zipEntry == null) {
                    continue;
                }
                try (InputStream input = zip.getInputStream(zipEntry)) {
                    skipFully(input, slotOffset);
                    byte[] slot = new byte[slotLength];
                    int read = 0;
                    while (read < slot.length) {
                        int count = input.read(slot, read, slot.length - read);
                        if (count < 0) {
                            break;
                        }
                        read += count;
                    }
                    if (read == slot.length) {
                        String host = readHostnameBytes(slot);
                        if (host != null) {
                            return host;
                        }
                    }
                }
            } catch (Throwable t) {
                Log.w(TAG, "Unable to inspect packaged libwarp_mobile.so", t);
            }
        }
        return null;
    }

    private static void skipFully(InputStream input, long count) throws IOException {
        long remaining = count;
        while (remaining > 0) {
            long skipped = input.skip(remaining);
            if (skipped > 0) {
                remaining -= skipped;
                continue;
            }
            if (input.read() < 0) {
                throw new IOException("Unexpected end of APK library entry");
            }
            remaining--;
        }
    }

    private static boolean extractLibrary(Context context, AbiSpec spec, File output) {
        String entry = entryName(spec);
        for (String apk : apkPaths(context)) {
            try (ZipFile zip = new ZipFile(apk)) {
                ZipEntry zipEntry = zip.getEntry(entry);
                if (zipEntry == null) {
                    continue;
                }
                try (InputStream input = zip.getInputStream(zipEntry);
                     FileOutputStream stream = new FileOutputStream(output)) {
                    byte[] buffer = new byte[65536];
                    int count;
                    while ((count = input.read(buffer)) > 0) {
                        stream.write(buffer, 0, count);
                    }
                    return true;
                }
            } catch (Throwable t) {
                Log.w(TAG, "Unable to extract libwarp_mobile.so from APK", t);
            }
        }
        return false;
    }

    private static String packageUpdateTag(Context context) {
        try {
            PackageInfo info = context.getPackageManager().getPackageInfo(context.getPackageName(), 0);
            return info.lastUpdateTime + ":" + (info.versionCode & 0xFFFFFFFFL);
        } catch (Throwable t) {
            return "0";
        }
    }

    private static String readTextFile(File file) {
        if (!file.isFile() || file.length() > 4096L) {
            return null;
        }
        try (FileInputStream input = new FileInputStream(file);
             ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            byte[] buffer = new byte[256];
            int count;
            while ((count = input.read(buffer)) > 0) {
                output.write(buffer, 0, count);
            }
            return new String(output.toByteArray(), StandardCharsets.UTF_8);
        } catch (Throwable t) {
            return null;
        }
    }

    private static void writeTextFile(File file, String value) throws IOException {
        try (FileOutputStream output = new FileOutputStream(file)) {
            output.write(value.getBytes(StandardCharsets.UTF_8));
        }
    }

    private static byte[] encodeCodeSite(CodeSite site, int length) {
        if (site.kind == ARM64) {
            int value = 0x52800000 | (length << 5) | (site.register & 0x1F);
            return new byte[] {
                    (byte) (value & 0xFF),
                    (byte) ((value >>> 8) & 0xFF),
                    (byte) ((value >>> 16) & 0xFF),
                    (byte) ((value >>> 24) & 0xFF)
            };
        }
        if (site.kind == THUMB_MOVS8) {
            return new byte[] {(byte) length, (byte) (0x20 | (site.register & 0x7))};
        }
        if (site.kind == THUMB_MOVW) {
            return new byte[] {(byte) 0x4F, (byte) 0xF0, (byte) length, (byte) (site.register & 0xF)};
        }
        int prefixCount = site.kind == X8664_REX ? 2 : 1;
        byte[] encoded = new byte[prefixCount + 4];
        if (site.kind == X8664_REX) {
            encoded[0] = 0x41;
            encoded[1] = (byte) 0xBF;
        } else {
            encoded[0] = (byte) (site.register & 0xFF);
        }
        int base = prefixCount;
        encoded[base] = (byte) (length & 0xFF);
        encoded[base + 1] = (byte) ((length >>> 8) & 0xFF);
        encoded[base + 2] = (byte) ((length >>> 16) & 0xFF);
        encoded[base + 3] = (byte) ((length >>> 24) & 0xFF);
        return encoded;
    }

    private static boolean patchLibraryFile(File file, AbiSpec spec, byte[] replacement) {
        try (RandomAccessFile library = new RandomAccessFile(file, "rw")) {
            long size = library.length();
            for (int i = 0; i < spec.slotOffsets.length; i++) {
                long offset = spec.slotOffsets[i];
                int slotLength = SLOT_LENGTHS[i];
                if (offset < 0 || offset + slotLength > size) {
                    return false;
                }
                byte[] slot = new byte[slotLength];
                System.arraycopy(replacement, 0, slot, 0, replacement.length);
                library.seek(offset);
                library.write(slot);
            }
            for (CodeSite site : spec.codeSites) {
                byte[] encoded = encodeCodeSite(site, replacement.length);
                if (site.offset < 0 || site.offset + encoded.length > size) {
                    return false;
                }
                library.seek(site.offset);
                library.write(encoded);
            }
            return true;
        } catch (Throwable t) {
            Log.w(TAG, "Unable to patch extracted libwarp_mobile.so", t);
            return false;
        }
    }

    public static void loadLibrary(Context context) {
        synchronized (LOAD_LOCK) {
            if (libraryLoaded) {
                return;
            }
            Context appContext = context;
            if (appContext == null) {
                System.loadLibrary("warp_mobile");
                libraryLoaded = true;
                return;
            }
            Context candidate = appContext.getApplicationContext();
            if (candidate != null) {
                appContext = candidate;
            }
            String stored = prefs(appContext).getString(KEY_SNI, "");
            String custom = normalizeHostname(stored);
            if (custom == null) {
                System.loadLibrary("warp_mobile");
                libraryLoaded = true;
                return;
            }
            try {
                AbiSpec spec = currentAbiSpec();
                if (spec == null) {
                    throw new IOException("Unsupported ABI");
                }
                File dir = new File(appContext.getFilesDir(), LIBRARY_DIR);
                if (!dir.isDirectory() && !dir.mkdirs()) {
                    throw new IOException("Unable to create library directory");
                }
                String cacheKey = custom + "|" + spec.abi + "|" + packageUpdateTag(appContext);
                File target = new File(dir, LIBRARY_NAME + "." + spec.abi + ".so");
                File stamp = new File(dir, "stamp." + spec.abi);
                if (!target.isFile() || target.length() == 0 || !cacheKey.equals(readTextFile(stamp))) {
                    File temp = new File(dir, LIBRARY_NAME + "." + spec.abi + ".tmp");
                    if (temp.exists()) {
                        temp.delete();
                    }
                    if (!extractLibrary(appContext, spec, temp)) {
                        throw new IOException("Unable to extract packaged native library");
                    }
                    byte[] replacement = custom.getBytes(StandardCharsets.US_ASCII);
                    if (replacement.length == 0 || replacement.length > MAX_SNI_BYTES
                            || !patchLibraryFile(temp, spec, replacement)) {
                        temp.delete();
                        throw new IOException("Unable to patch extracted native library");
                    }
                    if (target.exists() && !target.delete()) {
                        temp.delete();
                        throw new IOException("Unable to replace cached native library");
                    }
                    if (!temp.renameTo(target)) {
                        temp.delete();
                        throw new IOException("Unable to store cached native library");
                    }
                    // Read-only keeps the dynamic linker from rejecting the cache
                    // as a writable executable on newer Android releases.
                    if (!target.setReadOnly()) {
                        Log.w(TAG, "Unable to mark custom SNI library read-only");
                    }
                    writeTextFile(stamp, cacheKey);
                }
                System.load(target.getAbsolutePath());
                libraryLoaded = true;
                return;
            } catch (Throwable t) {
                Log.w(TAG, "Unable to load custom SNI library; using packaged library", t);
            }
            System.loadLibrary("warp_mobile");
            libraryLoaded = true;
        }
    }
}
