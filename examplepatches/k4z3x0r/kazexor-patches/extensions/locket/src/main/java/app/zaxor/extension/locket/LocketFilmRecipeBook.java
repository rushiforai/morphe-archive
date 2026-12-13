/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.locket;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.text.InputType;
import android.widget.Toast;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.zip.CRC32;

import app.zaxor.aurora.AuroraComponents;
import app.zaxor.aurora.AuroraTokens;

/**
 * Exclusive KazeXor Fujifilm-Style Film Recipe Book &amp; Portable {@code KXFILM1:} Share Engine.
 *
 * <p>Eliminates manual re-tuning of Pro Color Tone sliders by bundling 8 curated signature film
 * looks and enabling 1-tap CRC-32 verified recipe code sharing between Locket X0R users.</p>
 */
public final class LocketFilmRecipeBook {
    private LocketFilmRecipeBook() { }

    public static final String MAGIC_PREFIX = "KXFILM1:";

    public static final class FilmRecipe {
        public final String id;
        public final String nameEn;
        public final String nameVi;
        public final String vibeEn;
        public final String vibeVi;
        public final int tempShift;     // -50..+50
        public final int contrastShift; // -50..+50
        public final int satShift;      // -100..+50
        public final int fadePct;       // 0..40

        public FilmRecipe(String id, String nameEn, String nameVi, String vibeEn, String vibeVi,
                int tempShift, int contrastShift, int satShift, int fadePct) {
            this.id = id;
            this.nameEn = nameEn;
            this.nameVi = nameVi;
            this.vibeEn = vibeEn;
            this.vibeVi = vibeVi;
            this.tempShift = clamp(tempShift, -50, 50);
            this.contrastShift = clamp(contrastShift, -50, 50);
            this.satShift = clamp(satShift, -100, 50);
            this.fadePct = clamp(fadePct, 0, 40);
        }
    }

    private static final List<FilmRecipe> CURATED_RECIPES;
    static {
        List<FilmRecipe> list = new ArrayList<>();
        list.add(new FilmRecipe("portra400", "Kodak Portra 400 Warm", "Kodak Portra 400 Ấm",
            "Warm golden skin tones • Soft matte film fade", "Tông da vàng ấm • Hơi mờ film dịu mắt",
            18, -6, 8, 12));
        list.add(new FilmRecipe("classic_chrome", "Fuji Classic Chrome", "Fuji Classic Chrome",
            "Muted documentary colors • Crisp shadow contrast", "Màu trầm phóng sự • Tương phản sâu sắc nét",
            -4, 18, -22, 8));
        list.add(new FilmRecipe("cinestill800t", "CineStill 800T Saigon Night", "CineStill 800T Đêm Sài Gòn",
            "Cool tungsten cinema night • Punchy neon saturation", "Tông lạnh điện ảnh đêm • Màu neon rực rỡ",
            -26, 22, 16, 6));
        list.add(new FilmRecipe("ricoh_gr", "Ricoh GR Positive Film", "Ricoh GR Phim Dương Bản",
            "Street photography punch • Deep rich blacks", "Chất ảnh đường phố • Khối đen sâu cực gắt",
            4, 28, 14, 2));
        list.add(new FilmRecipe("ilford_hp5", "Ilford HP5 Noir B&W", "Ilford HP5 Đen Trắng",
            "Classic high-contrast monochrome film aesthetic", "Đen trắng cổ điển giàu chiều sâu",
            0, 26, -100, 10));
        list.add(new FilmRecipe("disposable98", "Disposable Camera 1998", "Máy Chụp 1 Lần 1998",
            "Nostalgic warm vintage cast • Heavy matte lift", "Màu hoài niệm thập niên 90 • Bóng mờ cổ",
            22, -10, -8, 22));
        list.add(new FilmRecipe("pastel_y2k", "Soft Pastel Y2K", "Pastel Dịu Y2K",
            "Airy bright dreamlike tones • Gentle contrast", "Tông sáng trong trẻo • Tương phản mềm mịn",
            8, -14, -12, 18));
        list.add(new FilmRecipe("golden_hour", "Golden Hour Glow", "Hoàng Hôn Rực Nắng",
            "Sunset amber warmth • Lush vibrant saturation", "Ánh cam hoàng hôn ấm áp • Màu sắc căng tràn",
            32, 10, 20, 6));
        CURATED_RECIPES = Collections.unmodifiableList(list);
    }

    public static List<FilmRecipe> curatedRecipes() {
        return CURATED_RECIPES;
    }

    /** Applies a Film Recipe directly to Locket's live Pro Color Tone engine options. */
    public static void applyRecipe(Context ctx, FilmRecipe recipe) {
        if (recipe == null) return;
        LocketPatchesSettings.setOptionInt(ctx, LocketPatchOption.TONE_TEMP_SHIFT, recipe.tempShift);
        LocketPatchesSettings.setOptionInt(ctx, LocketPatchOption.TONE_CONTRAST_SHIFT, recipe.contrastShift);
        LocketPatchesSettings.setOptionInt(ctx, LocketPatchOption.TONE_SATURATION_SHIFT, recipe.satShift);
        LocketPatchesSettings.setOptionInt(ctx, LocketPatchOption.TONE_FADE_PCT, recipe.fadePct);
    }

    /** Encodes a Film Recipe into a compact CRC-32 verified {@code KXFILM1:...} share code. */
    public static String encodeShareCode(String name, int tempShift, int contrastShift,
            int satShift, int fadePct) {
        String safeName = sanitizeName(name);
        String body = safeName + "|" + clamp(tempShift, -50, 50)
            + "|" + clamp(contrastShift, -50, 50)
            + "|" + clamp(satShift, -100, 50)
            + "|" + clamp(fadePct, 0, 40);
        String crcHex = String.format(Locale.US, "%08X", crc32(body.getBytes(StandardCharsets.UTF_8)));
        return MAGIC_PREFIX + crcHex + ":" + body;
    }

    /** Decodes and verifies a {@code KXFILM1:} share code (returns null if tampered or malformed). */
    public static FilmRecipe decodeShareCode(String raw) {
        if (raw == null) return null;
        String trimmed = raw.trim();
        if (!trimmed.startsWith(MAGIC_PREFIX)) return null;
        String rest = trimmed.substring(MAGIC_PREFIX.length());
        int colon = rest.indexOf(':');
        if (colon != 8 || colon + 1 >= rest.length()) return null;
        String expectedCrc = rest.substring(0, 8).toUpperCase(Locale.US);
        String body = rest.substring(colon + 1);
        String actualCrc = String.format(Locale.US, "%08X", crc32(body.getBytes(StandardCharsets.UTF_8)));
        if (!expectedCrc.equals(actualCrc)) return null;

        String[] parts = body.split("\\|");
        if (parts.length != 5) return null;
        try {
            String name = sanitizeName(parts[0]);
            int t = Integer.parseInt(parts[1]);
            int c = Integer.parseInt(parts[2]);
            int s = Integer.parseInt(parts[3]);
            int f = Integer.parseInt(parts[4]);
            return new FilmRecipe("custom", name, name, "Imported .kxfilm recipe", "Công thức .kxfilm đã nhập",
                t, c, s, f);
        } catch (NumberFormatException ignored) {
            return null;
        }
    }

    /** Opens the Aurora Spatial Glass Film Recipe Book sheet inside Locket X0R Settings. */
    public static void openRecipeBook(Activity activity, Runnable onChanged) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        boolean vi = LocketI18n.isVietnamese();
        AuroraTokens.BrandSpec brand = LocketTheme.brandSpec(activity);

        List<AuroraComponents.SheetAction> actions = new ArrayList<>();
        for (final FilmRecipe r : CURATED_RECIPES) {
            String title = vi ? r.nameVi : r.nameEn;
            String sub = (vi ? r.vibeVi : r.vibeEn)
                + String.format(Locale.US, " (T:%+d C:%+d S:%+d F:%d%%)",
                    r.tempShift, r.contrastShift, r.satShift, r.fadePct);
            actions.add(AuroraComponents.SheetAction.of(title, sub, () -> {
                applyRecipe(activity, r);
                Toast.makeText(activity,
                    vi ? ("Đã áp dụng công thức màu: " + r.nameVi) : ("Applied film recipe: " + r.nameEn),
                    Toast.LENGTH_SHORT).show();
                if (onChanged != null) onChanged.run();
            }));
        }

        actions.add(AuroraComponents.SheetAction.of(
            vi ? "Chia Sẻ Công Thức Đang Dùng (.kxfilm)" : "Export Current Sliders (.kxfilm Code)",
            vi ? "Chép mã KXFILM1:... gửi bạn bè dùng Locket Aurora áp màu y hệt"
                : "Copy a CRC-verified KXFILM1:... code so friends can import your exact look",
            () -> {
                String code = encodeShareCode("MyLocketLook",
                    LocketPatchesSettings.getOptionInt(LocketPatchOption.TONE_TEMP_SHIFT),
                    LocketPatchesSettings.getOptionInt(LocketPatchOption.TONE_CONTRAST_SHIFT),
                    LocketPatchesSettings.getOptionInt(LocketPatchOption.TONE_SATURATION_SHIFT),
                    LocketPatchesSettings.getOptionInt(LocketPatchOption.TONE_FADE_PCT));
                try {
                    ClipboardManager cm = (ClipboardManager) activity.getSystemService(Context.CLIPBOARD_SERVICE);
                    if (cm != null) cm.setPrimaryClip(ClipData.newPlainText("Locket .kxfilm", code));
                } catch (Throwable ignored) { }
                Toast.makeText(activity,
                    vi ? ("Đã chép mã màu: " + code) : ("Copied recipe code: " + code),
                    Toast.LENGTH_LONG).show();
            }));

        actions.add(AuroraComponents.SheetAction.of(
            vi ? "Nhập Công Thức Từ Mã (.kxfilm)" : "Import .kxfilm Recipe Code",
            vi ? "Dán chuỗi KXFILM1:... của bạn bè để áp màu 1 chạm"
                : "Paste a friend's KXFILM1:... code to apply their look instantly",
            () -> AuroraComponents.showGlassInputModal(activity, brand,
                vi ? "Nhập mã công thức màu .kxfilm" : "Import .kxfilm Recipe Code",
                vi ? "Dán nguyên chuỗi bắt đầu bằng KXFILM1:" : "Paste the full KXFILM1:... code",
                "KXFILM1:...", "", InputType.TYPE_CLASS_TEXT, 256,
                vi ? "Áp Dụng Màu" : "Apply Recipe", raw -> {
                    FilmRecipe parsed = decodeShareCode(raw);
                    if (parsed == null) {
                        Toast.makeText(activity,
                            vi ? "Mã .kxfilm không hợp lệ hoặc bị sai CRC-32"
                                : "Invalid or corrupted .kxfilm code",
                            Toast.LENGTH_LONG).show();
                        return;
                    }
                    applyRecipe(activity, parsed);
                    Toast.makeText(activity,
                        vi ? ("Đã nhập công thức: " + parsed.nameVi) : ("Imported recipe: " + parsed.nameEn),
                        Toast.LENGTH_SHORT).show();
                    if (onChanged != null) onChanged.run();
                })));

        AuroraComponents.showGlassActionSheet(activity, brand,
            vi ? "Sổ Công Thức Màu Film (Fujifilm Style)" : "Film Recipe Book (.kxfilm)",
            vi ? "8 công thức film huyền thoại • Áp trực tiếp lên kính ngắm & ảnh chụp"
                : "8 signature analog recipes • Live viewfinder & photo color grading",
            actions, vi ? "Đóng" : "Close", null);
    }

    private static int clamp(int v, int min, int max) {
        return Math.max(min, Math.min(max, v));
    }

    private static String sanitizeName(String raw) {
        if (raw == null || raw.trim().isEmpty()) return "CustomFilm";
        StringBuilder sb = new StringBuilder();
        String t = raw.trim();
        for (int i = 0; i < t.length() && sb.length() < 32; i++) {
            char c = t.charAt(i);
            if (c != '|' && c != ':' && c != '\n' && c != '\r') sb.append(c);
        }
        return sb.length() > 0 ? sb.toString() : "CustomFilm";
    }

    private static long crc32(byte[] data) {
        CRC32 c = new CRC32();
        c.update(data);
        return c.getValue() & 0xFFFFFFFFL;
    }
}
