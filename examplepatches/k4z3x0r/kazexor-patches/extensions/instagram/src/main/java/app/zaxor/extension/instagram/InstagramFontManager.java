/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/instagram/src/main/java/app/zaxor/extension/instagram/InstagramFontManager.java

package app.zaxor.extension.instagram;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ContentResolver;
import android.content.Context;
import android.content.Intent;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Build;
import android.util.DisplayMetrics;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.util.Locale;

/**
 * Clean-room application-wide Custom Font & Typography Studio for Instagram.
 * Supports local .ttf / .otf files with SFNT magic-byte validation, Typeface caching,
 * configurable weight & scale (75%–140%), Vietnamese/Unicode/emoji system fallback,
 * live preview, and 1-tap reset to default.
 */
public final class InstagramFontManager {

    public static final int REQUEST_PICK_FONT = 0x5A19;
    public static final int MAX_FONT_BYTES = 24 * 1024 * 1024;
    public static final int WEIGHT_DEFAULT = 0;
    public static final int WEIGHT_REGULAR = 400;
    public static final int WEIGHT_MEDIUM = 500;
    public static final int WEIGHT_SEMIBOLD = 600;
    public static final int WEIGHT_BOLD = 700;

    private static final String FONT_FILE_NAME = "zaxor_ig_custom_font.ttf";
    private static final String PREF_FONT_NAME = "ig_custom_font_name";
    private static final String PREF_FONT_WEIGHT = "ig_custom_font_weight";
    private static final String PREF_BUILT_IN_PRESET = "ig_custom_font_preset";

    private static volatile Typeface cachedTypeface;
    private static volatile String cachedSignature;
    private static volatile float baselineFontScale = -1f;
    private static volatile Runnable pendingRefreshCallback;

    private InstagramFontManager() {}

    public static boolean isFontFeatureActive() {
        return InstagramSettings.isFeatureActive(InstagramPatchFeature.CUSTOM_FONT_APPLE_EMOJI)
                || InstagramSettings.isFeatureActive(InstagramPatchFeature.CUSTOM_FONT_SCALE);
    }

    public static boolean isValidFontHeader(byte[] data) {
        if (data == null || data.length < 12) return false;
        int b0 = data[0] & 0xFF;
        int b1 = data[1] & 0xFF;
        int b2 = data[2] & 0xFF;
        int b3 = data[3] & 0xFF;
        // TrueType SFNT: 0x00010000
        if (b0 == 0x00 && b1 == 0x01 && b2 == 0x00 && b3 == 0x00) return true;
        // OpenType CFF: "OTTO"
        if (b0 == 'O' && b1 == 'T' && b2 == 'T' && b3 == 'O') return true;
        // TrueType Collection: "ttcf"
        if (b0 == 't' && b1 == 't' && b2 == 'c' && b3 == 'f') return true;
        // Apple TrueType: "true" or "typ1"
        if (b0 == 't' && b1 == 'r' && b2 == 'u' && b3 == 'e') return true;
        return b0 == 't' && b1 == 'y' && b2 == 'p' && b3 == '1';
    }

    public static int clampWeight(int weight) {
        if (weight <= 0) return WEIGHT_DEFAULT;
        if (weight < 450) return WEIGHT_REGULAR;
        if (weight < 550) return WEIGHT_MEDIUM;
        if (weight < 650) return WEIGHT_SEMIBOLD;
        return WEIGHT_BOLD;
    }

    public static String getActiveFontLabel() {
        String name = InstagramSettings.getString(PREF_FONT_NAME, "");
        if (!name.isEmpty()) return name;
        String preset = InstagramSettings.getString(PREF_BUILT_IN_PRESET, "DEFAULT");
        if ("SERIF".equals(preset)) return "System Serif";
        if ("MONO".equals(preset)) return "System Monospace";
        if ("SANS_MEDIUM".equals(preset)) return "Sans Medium";
        return "Default";
    }

    public static int getFontWeight() {
        return clampWeight(InstagramSettings.getInt(PREF_FONT_WEIGHT, WEIGHT_DEFAULT));
    }

    public static void setFontWeight(int weight) {
        InstagramSettings.setInt(PREF_FONT_WEIGHT, clampWeight(weight));
        invalidateCache();
    }

    public static void setBuiltInPreset(String preset) {
        InstagramSettings.setString(PREF_BUILT_IN_PRESET, preset == null ? "DEFAULT" : preset);
        invalidateCache();
    }

    public static void resetToDefault(Context ctx) {
        if (ctx != null) {
            try {
                File f = new File(ctx.getFilesDir(), FONT_FILE_NAME);
                if (f.exists()) f.delete();
            } catch (Throwable ignored) {}
        }
        InstagramSettings.setString(PREF_FONT_NAME, "");
        InstagramSettings.setString(PREF_BUILT_IN_PRESET, "DEFAULT");
        InstagramSettings.setInt(PREF_FONT_WEIGHT, WEIGHT_DEFAULT);
        InstagramSettings.setFontScalePercent(100);
        invalidateCache();
    }

    public static void invalidateCache() {
        cachedTypeface = null;
        cachedSignature = null;
    }

    public static Typeface resolveTypeface(Context ctx) {
        if (!isFontFeatureActive()) return null;
        String customName = InstagramSettings.getString(PREF_FONT_NAME, "");
        String preset = InstagramSettings.getString(PREF_BUILT_IN_PRESET, "DEFAULT");
        int weight = getFontWeight();
        String sig = customName + "|" + preset + "|" + weight;
        if (sig.equals(cachedSignature) && cachedTypeface != null) {
            return cachedTypeface;
        }
        Typeface base = null;
        if (!customName.isEmpty() && ctx != null) {
            try {
                File f = new File(ctx.getFilesDir(), FONT_FILE_NAME);
                if (f.isFile() && f.length() > 12L) {
                    base = Typeface.createFromFile(f);
                }
            } catch (Throwable ignored) {
                base = null;
            }
        }
        if (base == null) {
            if ("SERIF".equals(preset)) base = Typeface.SERIF;
            else if ("MONO".equals(preset)) base = Typeface.MONOSPACE;
            else if ("SANS_MEDIUM".equals(preset)) base = Typeface.create("sans-serif-medium", Typeface.NORMAL);
            else if (weight > 0) base = Typeface.DEFAULT;
        }
        if (base == null) {
            cachedSignature = sig;
            cachedTypeface = null;
            return null;
        }
        Typeface resolved = base;
        if (weight > 0) {
            try {
                if (Build.VERSION.SDK_INT >= 28) {
                    resolved = Typeface.create(base, weight, false);
                } else if (weight >= WEIGHT_BOLD) {
                    resolved = Typeface.create(base, Typeface.BOLD);
                }
            } catch (Throwable ignored) {
                resolved = base;
            }
        }
        cachedSignature = sig;
        cachedTypeface = resolved;
        return resolved;
    }

    @SuppressWarnings("deprecation")
    public static void applyToActivity(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        if (activity instanceof InstagramSettingsActivity) return;

        // 1. Apply configured font scale safely
        try {
            Resources res = activity.getResources();
            if (res != null) {
                Configuration cfg = res.getConfiguration();
                DisplayMetrics dm = res.getDisplayMetrics();
                if (cfg != null && dm != null) {
                    if (baselineFontScale <= 0f) {
                        baselineFontScale = cfg.fontScale > 0f ? cfg.fontScale : 1.0f;
                    }
                    boolean scaleOn = InstagramSettings.isFeatureActive(InstagramPatchFeature.CUSTOM_FONT_SCALE);
                    float desired = scaleOn
                            ? (baselineFontScale * (InstagramSettings.getFontScalePercent() / 100.0f))
                            : baselineFontScale;
                    if (Math.abs(cfg.fontScale - desired) > 0.01f) {
                        Configuration updated = new Configuration(cfg);
                        updated.fontScale = desired;
                        dm.scaledDensity = updated.fontScale * dm.density;
                        res.updateConfiguration(updated, dm);
                    }
                }
            }
        } catch (Throwable ignored) {}

        // 2. Apply custom Typeface across TextView hierarchy (with View.getTag guard for zero overhead)
        Typeface tf = resolveTypeface(activity);
        if (tf == null || activity.getWindow() == null) return;
        View decor = activity.getWindow().getDecorView();
        if (decor != null) {
            applyTypefaceToTree(decor, tf, cachedSignature);
        }
    }

    private static void applyTypefaceToTree(View v, Typeface tf, String sig) {
        if (v == null) return;
        if (v instanceof TextView) {
            Object applied = v.getTag(0x5A190001);
            if (!sig.equals(applied)) {
                TextView tv = (TextView) v;
                int style = tv.getTypeface() != null ? tv.getTypeface().getStyle() : Typeface.NORMAL;
                try {
                    tv.setTypeface(tf, style);
                    v.setTag(0x5A190001, sig);
                } catch (Throwable ignored) {}
            }
        } else if (v instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) v;
            int count = vg.getChildCount();
            for (int i = 0; i < count; i++) {
                applyTypefaceToTree(vg.getChildAt(i), tf, sig);
            }
        }
    }

    public static void launchFontPicker(Activity host, Runnable onApplied) {
        if (host == null || host.isFinishing() || host.isDestroyed()) return;
        pendingRefreshCallback = onApplied;
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("*/*");
        intent.putExtra(Intent.EXTRA_MIME_TYPES, new String[]{
                "font/ttf", "font/otf", "application/x-font-ttf", "application/x-font-otf", "application/octet-stream"
        });
        try {
            host.startActivityForResult(intent, REQUEST_PICK_FONT);
        } catch (Throwable t) {
            Toast.makeText(host, "File picker unavailable", Toast.LENGTH_SHORT).show();
        }
    }

    public static boolean handleActivityResult(Activity host, int requestCode, int resultCode, Intent data) {
        if (requestCode != REQUEST_PICK_FONT) return false;
        if (resultCode != Activity.RESULT_OK || data == null || data.getData() == null || host == null) {
            return true;
        }
        Uri uri = data.getData();
        boolean ok = importFontFromUri(host, uri);
        boolean vi = "vi".equalsIgnoreCase(Locale.getDefault().getLanguage());
        if (ok) {
            InstagramSettings.setFeatureEnabled(InstagramPatchFeature.CUSTOM_FONT_SCALE, true);
            InstagramSettings.setFeatureEnabled(InstagramPatchFeature.CUSTOM_FONT_APPLE_EMOJI, true);
            Toast.makeText(host,
                    vi ? "Đã nạp font: " + getActiveFontLabel() : "Font loaded: " + getActiveFontLabel(),
                    Toast.LENGTH_SHORT).show();
            if (pendingRefreshCallback != null) {
                pendingRefreshCallback.run();
            }
        } else {
            Toast.makeText(host,
                    vi ? "Tệp font .ttf/.otf không hợp lệ hoặc bị hỏng." : "Invalid or corrupted .ttf/.otf font file.",
                    Toast.LENGTH_LONG).show();
        }
        return true;
    }

    public static boolean importFontFromUri(Context ctx, Uri uri) {
        if (ctx == null || uri == null) return false;
        ContentResolver cr = ctx.getContentResolver();
        if (cr == null) return false;
        try (InputStream in = cr.openInputStream(uri)) {
            if (in == null) return false;
            ByteArrayOutputStream baos = new ByteArrayOutputStream(64 * 1024);
            byte[] buf = new byte[8192];
            int total = 0;
            int n;
            while ((n = in.read(buf)) != -1) {
                total += n;
                if (total > MAX_FONT_BYTES) return false;
                baos.write(buf, 0, n);
            }
            byte[] bytes = baos.toByteArray();
            if (!isValidFontHeader(bytes)) {
                return false;
            }
            File out = new File(ctx.getFilesDir(), FONT_FILE_NAME);
            File tmp = new File(ctx.getFilesDir(), FONT_FILE_NAME + ".tmp");
            try (FileOutputStream fos = new FileOutputStream(tmp)) {
                fos.write(bytes);
                fos.flush();
            }
            if (!tmp.renameTo(out)) {
                try (FileOutputStream fos = new FileOutputStream(out)) {
                    fos.write(bytes);
                    fos.flush();
                }
                tmp.delete();
            }
            // Verify Android can actually instantiate Typeface without throwing
            Typeface test = Typeface.createFromFile(out);
            if (test == null) {
                out.delete();
                return false;
            }
            String label = uri.getLastPathSegment();
            if (label == null || label.isEmpty()) label = "Custom Font (.ttf/.otf)";
            int slash = label.lastIndexOf('/');
            if (slash >= 0 && slash + 1 < label.length()) label = label.substring(slash + 1);
            InstagramSettings.setString(PREF_FONT_NAME, label);
            invalidateCache();
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static void openFontStudioDialog(final Activity activity, final boolean vi) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        LinearLayout box = new LinearLayout(activity);
        box.setOrientation(LinearLayout.VERTICAL);
        int pad = Math.round(16 * activity.getResources().getDisplayMetrics().density);
        box.setPadding(pad, pad, pad, pad);

        TextView preview = new TextView(activity);
        preview.setText(vi
                ? "Xem trước: Tiếng Việt có dấu ă â đ ê ô ơ ư · Emoji 🦉🔥✨ · 0123456789"
                : "Preview: Quick brown fox · Tiếng Việt có dấu · Emoji 🦉🔥✨ · 0123456789");
        preview.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f * (InstagramSettings.getFontScalePercent() / 100.0f));
        Typeface curTf = resolveTypeface(activity);
        if (curTf != null) preview.setTypeface(curTf);
        preview.setPadding(0, 0, 0, pad);
        box.addView(preview);

        String[] items = vi
                ? new String[]{
                        "📁 Chọn file font (.ttf / .otf) từ máy — Hiện tại: " + getActiveFontLabel(),
                        "Aa Cỡ chữ: " + InstagramSettings.getFontScalePercent() + "% (85% / 100% / 115% / 130%)",
                        "𝐁 Độ đậm: " + getFontWeight() + " (Mặc định / Regular / Medium / Bold)",
                        "🎨 Dùng preset Serif / Monospace / Sans Medium",
                        "↺ Khôi phục font mặc định của Instagram"
                }
                : new String[]{
                        "📁 Pick local .ttf / .otf font file — Current: " + getActiveFontLabel(),
                        "Aa Font Scale: " + InstagramSettings.getFontScalePercent() + "% (85% / 100% / 115% / 130%)",
                        "𝐁 Font Weight: " + getFontWeight() + " (Default / Regular / Medium / Bold)",
                        "🎨 Use Built-in Preset (Serif / Monospace / Sans Medium)",
                        "↺ Reset to Default Font"
                };

        new AlertDialog.Builder(activity)
                .setTitle(vi ? "Font Chữ & Kiểu Chữ Tùy Chỉnh" : "Custom Font & Typography Studio")
                .setView(box)
                .setItems(items, (d, idx) -> {
                    if (idx == 0) {
                        if (activity instanceof InstagramSettingsActivity) {
                            launchFontPicker(activity, () -> openFontStudioDialog(activity, vi));
                        } else {
                            Toast.makeText(activity,
                                    vi ? "Mở từ Instagram Aurora Hub (Settings) để chọn tệp font." : "Open from Instagram Aurora Settings Hub to pick a font file.",
                                    Toast.LENGTH_SHORT).show();
                        }
                    } else if (idx == 1) {
                        final int[] scales = {85, 100, 115, 130};
                        new AlertDialog.Builder(activity)
                                .setTitle(vi ? "Chọn Cỡ Chữ" : "Select Font Scale")
                                .setItems(new String[]{"85%", "100% (Default)", "115%", "130%"}, (d2, i2) -> {
                                    InstagramSettings.setFontScalePercent(scales[i2]);
                                    InstagramSettings.setFeatureEnabled(InstagramPatchFeature.CUSTOM_FONT_SCALE, scales[i2] != 100);
                                    openFontStudioDialog(activity, vi);
                                }).show();
                    } else if (idx == 2) {
                        final int[] weights = {WEIGHT_DEFAULT, WEIGHT_REGULAR, WEIGHT_MEDIUM, WEIGHT_SEMIBOLD, WEIGHT_BOLD};
                        new AlertDialog.Builder(activity)
                                .setTitle(vi ? "Chọn Độ Đậm Chữ" : "Select Font Weight")
                                .setItems(new String[]{"Default", "400 Regular", "500 Medium", "600 SemiBold", "700 Bold"}, (d2, i2) -> {
                                    setFontWeight(weights[i2]);
                                    InstagramSettings.setFeatureEnabled(InstagramPatchFeature.CUSTOM_FONT_SCALE, true);
                                    openFontStudioDialog(activity, vi);
                                }).show();
                    } else if (idx == 3) {
                        final String[] presets = {"DEFAULT", "SERIF", "MONO", "SANS_MEDIUM"};
                        new AlertDialog.Builder(activity)
                                .setTitle(vi ? "Chọn Font Hệ Thống" : "Select Built-in Preset")
                                .setItems(new String[]{"Default", "System Serif", "System Monospace", "Sans Medium"}, (d2, i2) -> {
                                    InstagramSettings.setString(PREF_FONT_NAME, "");
                                    setBuiltInPreset(presets[i2]);
                                    InstagramSettings.setFeatureEnabled(InstagramPatchFeature.CUSTOM_FONT_SCALE, !"DEFAULT".equals(presets[i2]));
                                    openFontStudioDialog(activity, vi);
                                }).show();
                    } else if (idx == 4) {
                        resetToDefault(activity);
                        Toast.makeText(activity,
                                vi ? "Đã khôi phục font mặc định." : "Reset to default font.",
                                Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton(vi ? "Đóng" : "Close", null)
                .show();
    }
}
