package dev.jason.gboardpatches.extension.expressive;

import android.content.Context;
import android.content.SharedPreferences;
import android.net.Uri;
import android.text.TextUtils;

import java.io.File;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsContract;

/** All 7 Expressive Keyboard configuration sub-pages and dynamic plugin config sub-pages. */
public final class ExpressiveSettingsSubPages {
    private static final String BADGE = "EXPRESSIVE";
    private static final int MAX_FONT_BYTES = 16 * 1024 * 1024;
    private static final int MAX_MEDIA_BYTES = 32 * 1024 * 1024;
    private static final int MAX_PLUGIN_BYTES = 2 * 1024 * 1024;

    private ExpressiveSettingsSubPages() {
    }

    public static List<GboardPatchesSettingsContract.Feature> allSubPages(Context context) {
        return Arrays.asList(
                new StylesSubPage(),
                new ShapesSubPage(),
                new ColorsBackgroundSubPage(),
                new FontsSubPage(),
                new AudioHapticsSubPage(),
                new EffectsShadersSubPage(),
                new PluginsSubPage());
    }

    private static void showChoice(
            GboardPatchesSettingsContract.FeatureHost host,
            String title,
            String[] labels,
            String[] values,
            String current,
            GboardPatchesSettingsContract.StringValueConsumer consumer) {
        GboardPatchesSettingsContract.showChoiceDialog(
                host, title, labels, values, current, null, null, consumer);
    }

    private static void showIntInput(
            GboardPatchesSettingsContract.FeatureHost host,
            String title,
            String hint,
            int initial,
            int min,
            int max,
            GboardPatchesSettingsContract.PositiveIntegerConsumer consumer) {
        GboardPatchesSettingsContract.showPositiveIntegerDialog(host, title, hint, initial, val -> {
            int clamped = ExpressiveSettings.clampInt(val, min, max);
            consumer.accept(clamped);
            GboardPatchesSettingsContract.refresh(host);
        });
    }

    private static void showColorInput(
            GboardPatchesSettingsContract.FeatureHost host,
            String title,
            int currentColor,
            GboardPatchesSettingsContract.PositiveIntegerConsumer consumer) {
        GboardPatchesSettingsContract.showTextInputDialog(
                host,
                title,
                "#AARRGGBB or #RRGGBB",
                ExpressiveSettings.formatColorHex(currentColor),
                raw -> {
                    int parsed = ExpressiveSettings.parseColorHex(raw, currentColor);
                    consumer.accept(parsed);
                    GboardPatchesSettingsContract.refresh(host);
                });
    }

    // =========================================================================
    // 1. Design Styles & Skin Options
    // =========================================================================
    public static final class StylesSubPage implements GboardPatchesSettingsContract.Feature {
        @Override public String getEntryTitle() { return "Design Styles & Skin Options"; }
        @Override public String getEntrySummary() {
            return "9 one-tap styles (M3 Expressive, Liquid Glass, Neon, Nothing, Minecraft...) and per-skin options";
        }

        @Override
        public GboardPatchesSettingsContract.Screen buildScreen(
                GboardPatchesSettingsContract.FeatureHost host) {
            Context ctx = host.getContext();
            SharedPreferences prefs = ExpressiveSettings.preferences(ctx);
            ExpressiveConfig.Snapshot snap = ExpressiveSettings.readSnapshot(prefs);

            List<GboardPatchesSettingsContract.Row> styleRows = new ArrayList<>();
            styleRows.add(new GboardPatchesSettingsContract.CustomViewRow(
                    ExpressiveStyleCarouselView::create));
            for (ExpressiveConfig.DesignStyle style : ExpressiveConfig.DesignStyle.values()) {
                boolean active = snap.designStyle == style;
                styleRows.add(new GboardPatchesSettingsContract.CommandRow(
                        (active ? "● " : "") + style.title,
                        style.subtitle,
                        true,
                        () -> {
                            ExpressiveSettings.applyDesignStyle(prefs, style);
                            GboardPatchesSettingsContract.refresh(host);
                        }));
            }

            List<GboardPatchesSettingsContract.Section> sections = new ArrayList<>();
            sections.add(new GboardPatchesSettingsContract.Section("Built-in Design Styles", styleRows));

            List<ExpressiveSkinModel.DeclaredOption> opts =
                    ExpressiveSkinModel.declaredOptionsForSkin(snap.activeSkinId);
            if (!opts.isEmpty()) {
                List<GboardPatchesSettingsContract.Row> optRows = new ArrayList<>();
                for (ExpressiveSkinModel.DeclaredOption opt : opts) {
                    Object cur = snap.activeSkinOptions.containsKey(opt.id)
                            ? snap.activeSkinOptions.get(opt.id) : opt.defaultValue;
                    if (opt.type == ExpressiveSkinModel.DeclaredOption.Type.TOGGLE) {
                        boolean checked = cur instanceof Boolean
                                ? (Boolean) cur : Boolean.TRUE.equals(opt.defaultValue);
                        optRows.add(new GboardPatchesSettingsContract.ToggleRow(
                                opt.title,
                                "Skin option (" + snap.designStyle.title + ")",
                                true,
                                checked,
                                next -> {
                                    ExpressiveSettings.setSkinOption(prefs, snap.activeSkinId, opt.id, next);
                                    GboardPatchesSettingsContract.refresh(host);
                                }));
                    } else if (opt.type == ExpressiveSkinModel.DeclaredOption.Type.CHOICE) {
                        String[] labels = new String[opt.choices.size()];
                        String[] values = new String[opt.choices.size()];
                        for (int i = 0; i < opt.choices.size(); i++) {
                            labels[i] = opt.choices.get(i).title;
                            values[i] = opt.choices.get(i).id;
                        }
                        String curStr = String.valueOf(cur);
                        optRows.add(new GboardPatchesSettingsContract.SelectorRow(
                                opt.title,
                                "Choose variant for active skin",
                                curStr,
                                true,
                                () -> showChoice(host, opt.title, labels, values, curStr, val -> {
                                    ExpressiveSettings.setSkinOption(prefs, snap.activeSkinId, opt.id, val);
                                    GboardPatchesSettingsContract.refresh(host);
                                })));
                    } else {
                        float fVal = cur instanceof Number ? ((Number) cur).floatValue() : 1f;
                        int pct = Math.round(fVal * 100f);
                        optRows.add(new GboardPatchesSettingsContract.SelectorRow(
                                opt.title,
                                "Range " + Math.round(opt.min * 100) + "% – " + Math.round(opt.max * 100) + "%",
                                pct + "%",
                                true,
                                () -> showIntInput(host, opt.title,
                                        Math.round(opt.min * 100) + "–" + Math.round(opt.max * 100),
                                        pct, Math.round(opt.min * 100), Math.round(opt.max * 100),
                                        val -> ExpressiveSettings.setSkinOption(
                                                prefs, snap.activeSkinId, opt.id, val / 100.0))));
                    }
                }
                sections.add(new GboardPatchesSettingsContract.Section(
                        "Active Skin Options", optRows));
            }

            return new GboardPatchesSettingsContract.Screen(
                    getEntryTitle(), BADGE, getEntryTitle(),
                    "Choose a complete Expressive style or fine-tune its skin options.",
                    Collections.emptyList(), sections);
        }
    }

    // =========================================================================
    // 2. Key Shapes & Press Physics
    // =========================================================================
    public static final class ShapesSubPage implements GboardPatchesSettingsContract.Feature {
        @Override public String getEntryTitle() { return "Key Shapes & Press Physics"; }
        @Override public String getEntrySummary() {
            return "36 Material 3 Expressive shapes, corner radius, borders, opacity, and spring animations";
        }

        @Override
        public GboardPatchesSettingsContract.Screen buildScreen(
                GboardPatchesSettingsContract.FeatureHost host) {
            SharedPreferences prefs = ExpressiveSettings.preferences(host.getContext());
            ExpressiveConfig.Snapshot snap = ExpressiveSettings.readSnapshot(prefs);

            ExpressiveConfig.ShapePreset[] presets = ExpressiveConfig.ShapePreset.values();
            String[] shapeLabels = new String[presets.length];
            String[] shapeValues = new String[presets.length];
            for (int i = 0; i < presets.length; i++) {
                shapeLabels[i] = presets[i].title;
                shapeValues[i] = presets[i].id;
            }

            ExpressiveConfig.ShapeScope[] scopes = ExpressiveConfig.ShapeScope.values();
            String[] scopeLabels = new String[scopes.length];
            String[] scopeValues = new String[scopes.length];
            for (int i = 0; i < scopes.length; i++) {
                scopeLabels[i] = scopes[i].title;
                scopeValues[i] = scopes[i].id;
            }

            ExpressiveConfig.BorderStyleMode[] borders = ExpressiveConfig.BorderStyleMode.values();
            String[] borderLabels = new String[borders.length];
            String[] borderValues = new String[borders.length];
            for (int i = 0; i < borders.length; i++) {
                borderLabels[i] = borders[i].title;
                borderValues[i] = borders[i].id;
            }

            ExpressiveConfig.PressAnimPreset[] anims = ExpressiveConfig.PressAnimPreset.values();
            String[] animLabels = new String[anims.length];
            String[] animValues = new String[anims.length];
            for (int i = 0; i < anims.length; i++) {
                animLabels[i] = anims[i].title;
                animValues[i] = anims[i].id;
            }

            List<GboardPatchesSettingsContract.Row> shapeRows = Arrays.asList(
                    new GboardPatchesSettingsContract.SelectorRow(
                            "Expressive shape",
                            "Cookie, Sunny, Flower, Clover, Squircle, Pill, Diamond, Heart, Ghostish...",
                            snap.shapePreset.title,
                            true,
                            () -> showChoice(host, "Expressive shape", shapeLabels, shapeValues,
                                    snap.shapePreset.id, val -> {
                                        ExpressiveConfig.ShapePreset p = ExpressiveConfig.ShapePreset.fromId(val);
                                        prefs.edit()
                                                .putString(ExpressiveSettings.PREF_KEY_SHAPE_PRESET, p.id)
                                                .putInt(ExpressiveSettings.PREF_KEY_SHAPE_WAVES, p.defaultWaves)
                                                .putFloat(ExpressiveSettings.PREF_KEY_SHAPE_AMPLITUDE, p.defaultAmplitude)
                                                .commit();
                                        GboardPatchesSettingsContract.refresh(host);
                                    })),
                    new GboardPatchesSettingsContract.SelectorRow(
                            "Shape scope",
                            "Apply organic shapes to all keys, accents only, or none",
                            snap.shapeScope.title,
                            true,
                            () -> showChoice(host, "Shape scope", scopeLabels, scopeValues,
                                    snap.shapeScope.id, val -> {
                                        prefs.edit().putString(ExpressiveSettings.PREF_KEY_SHAPE_SCOPE, val).commit();
                                        GboardPatchesSettingsContract.refresh(host);
                                    })),
                    new GboardPatchesSettingsContract.SelectorRow(
                            "Wave count",
                            "Number of lobes/waves for tunable organic shapes (3–24)",
                            String.valueOf(snap.shapeWaves),
                            snap.shapePreset.isTunable(),
                            () -> showIntInput(host, "Wave count", "3–24", snap.shapeWaves, 3, 24,
                                    v -> prefs.edit().putInt(ExpressiveSettings.PREF_KEY_SHAPE_WAVES, v).commit())),
                    new GboardPatchesSettingsContract.SelectorRow(
                            "Wave depth",
                            "Wave indentation amplitude (0–25%)",
                            Math.round(snap.shapeAmplitude) + "%",
                            snap.shapePreset.isTunable(),
                            () -> showIntInput(host, "Wave depth", "0–25%",
                                    Math.round(snap.shapeAmplitude), 0, 25,
                                    v -> prefs.edit().putFloat(ExpressiveSettings.PREF_KEY_SHAPE_AMPLITUDE, v).commit())),
                    new GboardPatchesSettingsContract.SelectorRow(
                            "Key corner radius",
                            "Corner rounding for rectangular keys (0–32 dp)",
                            Math.round(snap.keyCornerDp) + " dp",
                            true,
                            () -> showIntInput(host, "Key corner radius", "0–32 dp",
                                    Math.round(snap.keyCornerDp), 0, 32,
                                    v -> prefs.edit().putFloat(ExpressiveSettings.PREF_KEY_KEY_CORNER_DP, v).commit())),
                    new GboardPatchesSettingsContract.SelectorRow(
                            "Key border style",
                            "Solid, Nothing dot-border, dashed, or none",
                            snap.borderStyleMode.title,
                            true,
                            () -> showChoice(host, "Key border style", borderLabels, borderValues,
                                    snap.borderStyleMode.id, val -> {
                                        prefs.edit().putString(ExpressiveSettings.PREF_KEY_BORDER_STYLE, val).commit();
                                        GboardPatchesSettingsContract.refresh(host);
                                    })),
                    new GboardPatchesSettingsContract.SelectorRow(
                            "Key opacity",
                            "Transparency of individual keys (10–100%)",
                            snap.keyOpacityPercent + "%",
                            true,
                            () -> showIntInput(host, "Key opacity", "10–100%", snap.keyOpacityPercent, 10, 100,
                                    v -> prefs.edit().putInt(ExpressiveSettings.PREF_KEY_KEY_OPACITY, v).commit())),
                    new GboardPatchesSettingsContract.SelectorRow(
                            "Keyboard backdrop opacity",
                            "Background fill opacity (0% reveals full window blur/photo)",
                            snap.keyboardOpacityPercent + "%",
                            true,
                            () -> showIntInput(host, "Keyboard backdrop opacity", "0–100%",
                                    snap.keyboardOpacityPercent, 0, 100,
                                    v -> prefs.edit().putInt(ExpressiveSettings.PREF_KEY_KEYBOARD_OPACITY, v).commit()))
            );

            List<GboardPatchesSettingsContract.Row> animRows = Arrays.asList(
                    new GboardPatchesSettingsContract.SelectorRow(
                            "Key press animation",
                            "Spring physics when pressing keys",
                            snap.pressAnimPreset.title,
                            true,
                            () -> showChoice(host, "Key press animation", animLabels, animValues,
                                    snap.pressAnimPreset.id, val -> {
                                        prefs.edit().putString(ExpressiveSettings.PREF_KEY_PRESS_ANIM, val).commit();
                                        GboardPatchesSettingsContract.refresh(host);
                                    })),
                    new GboardPatchesSettingsContract.SelectorRow(
                            "Animation speed",
                            "25% (slow) to 200% (snappy)",
                            snap.animSpeedPercent + "%",
                            true,
                            () -> showIntInput(host, "Animation speed", "25–200%",
                                    snap.animSpeedPercent, 25, 200,
                                    v -> prefs.edit().putInt(ExpressiveSettings.PREF_KEY_ANIM_SPEED, v).commit()))
            );

            return new GboardPatchesSettingsContract.Screen(
                    getEntryTitle(), BADGE, getEntryTitle(),
                    "Customize Material 3 Expressive key shapes, opacity, borders, and spring physics.",
                    Collections.emptyList(),
                    Arrays.asList(
                            new GboardPatchesSettingsContract.Section("Shapes & Surfaces", shapeRows),
                            new GboardPatchesSettingsContract.Section("Press Physics", animRows)));
        }
    }

    // =========================================================================
    // 3. Colors, Photo & Video Backgrounds
    // =========================================================================
    public static final class ColorsBackgroundSubPage implements GboardPatchesSettingsContract.Feature {
        @Override public String getEntryTitle() { return "Colors & Backgrounds"; }
        @Override public String getEntrySummary() {
            return "Theme mode, Material You, custom palette colors, gallery photo & looping video backdrops";
        }

        @Override
        public GboardPatchesSettingsContract.Screen buildScreen(
                GboardPatchesSettingsContract.FeatureHost host) {
            Context ctx = host.getContext();
            SharedPreferences prefs = ExpressiveSettings.preferences(ctx);
            ExpressiveConfig.Snapshot snap = ExpressiveSettings.readSnapshot(prefs);

            ExpressiveConfig.ColorThemeMode[] modes = ExpressiveConfig.ColorThemeMode.values();
            String[] modeLabels = new String[modes.length];
            String[] modeValues = new String[modes.length];
            for (int i = 0; i < modes.length; i++) {
                modeLabels[i] = modes[i].title;
                modeValues[i] = modes[i].id;
            }

            ExpressiveConfig.PhotoFit[] fits = ExpressiveConfig.PhotoFit.values();
            String[] fitLabels = new String[fits.length];
            String[] fitValues = new String[fits.length];
            for (int i = 0; i < fits.length; i++) {
                fitLabels[i] = fits[i].title;
                fitValues[i] = fits[i].id;
            }

            List<GboardPatchesSettingsContract.Row> colorRows = Arrays.asList(
                    new GboardPatchesSettingsContract.SelectorRow(
                            "Theme mode",
                            "Follow system, force Light, or force Dark",
                            snap.themeMode.title,
                            true,
                            () -> showChoice(host, "Theme mode", modeLabels, modeValues,
                                    snap.themeMode.id, val -> {
                                        prefs.edit().putString(ExpressiveSettings.PREF_KEY_THEME_MODE, val).commit();
                                        GboardPatchesSettingsContract.refresh(host);
                                    })),
                    new GboardPatchesSettingsContract.ToggleRow(
                            "Material You dynamic palette",
                            "Adapt accent and surface tones to system wallpaper palette",
                            true,
                            snap.materialYouEnabled,
                            next -> {
                                prefs.edit().putBoolean(ExpressiveSettings.PREF_KEY_MATERIAL_YOU, next).commit();
                                GboardPatchesSettingsContract.refresh(host);
                            }),
                    new GboardPatchesSettingsContract.ToggleRow(
                            "Override palette colors",
                            "Use custom hex colors below instead of style defaults",
                            true,
                            snap.useCustomColors,
                            next -> {
                                prefs.edit().putBoolean(ExpressiveSettings.PREF_KEY_USE_CUSTOM_COLORS, next).commit();
                                GboardPatchesSettingsContract.refresh(host);
                            }),
                    new GboardPatchesSettingsContract.SelectorRow(
                            "Accent color", "Enter key & active highlights",
                            ExpressiveSettings.formatColorHex(snap.customAccentColor),
                            snap.useCustomColors,
                            () -> showColorInput(host, "Accent color", snap.customAccentColor,
                                    c -> prefs.edit().putInt(ExpressiveSettings.PREF_KEY_COLOR_ACCENT, c).commit())),
                    new GboardPatchesSettingsContract.SelectorRow(
                            "Background color", "Keyboard panel background",
                            ExpressiveSettings.formatColorHex(snap.customBackgroundColor),
                            snap.useCustomColors,
                            () -> showColorInput(host, "Background color", snap.customBackgroundColor,
                                    c -> prefs.edit().putInt(ExpressiveSettings.PREF_KEY_COLOR_BG, c).commit())),
                    new GboardPatchesSettingsContract.SelectorRow(
                            "Key fill color", "Standard letter key background",
                            ExpressiveSettings.formatColorHex(snap.customKeyColor),
                            snap.useCustomColors,
                            () -> showColorInput(host, "Key fill color", snap.customKeyColor,
                                    c -> prefs.edit().putInt(ExpressiveSettings.PREF_KEY_COLOR_KEY, c).commit())),
                    new GboardPatchesSettingsContract.SelectorRow(
                            "Key text color", "Letter key label color",
                            ExpressiveSettings.formatColorHex(snap.customKeyTextColor),
                            snap.useCustomColors,
                            () -> showColorInput(host, "Key text color", snap.customKeyTextColor,
                                    c -> prefs.edit().putInt(ExpressiveSettings.PREF_KEY_COLOR_KEY_TEXT, c).commit())),
                    new GboardPatchesSettingsContract.SelectorRow(
                            "Function key color", "Shift, Backspace & symbol key fill",
                            ExpressiveSettings.formatColorHex(snap.customFuncColor),
                            snap.useCustomColors,
                            () -> showColorInput(host, "Function key color", snap.customFuncColor,
                                    c -> prefs.edit().putInt(ExpressiveSettings.PREF_KEY_COLOR_FUNC, c).commit()))
            );

            String photoName = snap.photoPath.isEmpty() ? "None" : new File(snap.photoPath).getName();
            String videoName = snap.videoPath.isEmpty() ? "None" : new File(snap.videoPath).getName();

            List<GboardPatchesSettingsContract.Row> mediaRows = Arrays.asList(
                    new GboardPatchesSettingsContract.CommandRow(
                            "Import gallery photo background",
                            "Current: " + photoName,
                            true,
                            () -> GboardPatchesSettingsContract.openBinaryDocument(
                                    host, new String[]{"image/*"}, MAX_MEDIA_BYTES,
                                    doc -> {
                                        try {
                                            String name = doc != null ? doc.getDisplayName() : null;
                                            byte[] bytes = doc != null ? doc.getData() : new byte[0];
                                            File f = ExpressiveSettings.importBinaryAsset(
                                                    ctx, "backgrounds",
                                                    name != null ? name : "bg.jpg", bytes);
                                            prefs.edit().putString(ExpressiveSettings.PREF_KEY_PHOTO_PATH,
                                                    f.getAbsolutePath()).commit();
                                            GboardPatchesSettingsContract.showMessage(host, "Photo background imported");
                                            GboardPatchesSettingsContract.refresh(host);
                                        } catch (Throwable t) {
                                            GboardPatchesSettingsContract.showMessage(host, "Import failed: " + t.getMessage());
                                        }
                                    })),
                    new GboardPatchesSettingsContract.SelectorRow(
                            "Photo fit mode", "How the photo scales inside the keyboard",
                            snap.photoFit.title, !snap.photoPath.isEmpty(),
                            () -> showChoice(host, "Photo fit mode", fitLabels, fitValues,
                                    snap.photoFit.id, val -> {
                                        prefs.edit().putString(ExpressiveSettings.PREF_KEY_PHOTO_FIT, val).commit();
                                        GboardPatchesSettingsContract.refresh(host);
                                    })),
                    new GboardPatchesSettingsContract.SelectorRow(
                            "Photo dim overlay", "Darken photo for key readability (0–90%)",
                            snap.photoDimPercent + "%", !snap.photoPath.isEmpty(),
                            () -> showIntInput(host, "Photo dim overlay", "0–90%", snap.photoDimPercent, 0, 90,
                                    v -> prefs.edit().putInt(ExpressiveSettings.PREF_KEY_PHOTO_DIM, v).commit())),
                    new GboardPatchesSettingsContract.CommandRow(
                            "Clear photo background", "Remove imported photo",
                            !snap.photoPath.isEmpty(),
                            () -> {
                                prefs.edit().remove(ExpressiveSettings.PREF_KEY_PHOTO_PATH).commit();
                                GboardPatchesSettingsContract.refresh(host);
                            }),
                    new GboardPatchesSettingsContract.CommandRow(
                            "Import looping video background",
                            "Current: " + videoName,
                            true,
                            () -> GboardPatchesSettingsContract.openBinaryDocument(
                                    host, new String[]{"video/*"}, MAX_MEDIA_BYTES,
                                    doc -> {
                                        try {
                                            String name = doc != null ? doc.getDisplayName() : null;
                                            byte[] bytes = doc != null ? doc.getData() : new byte[0];
                                            File f = ExpressiveSettings.importBinaryAsset(
                                                    ctx, "backgrounds",
                                                    name != null ? name : "bg.mp4", bytes);
                                            prefs.edit().putString(ExpressiveSettings.PREF_KEY_VIDEO_PATH,
                                                    f.getAbsolutePath()).commit();
                                            GboardPatchesSettingsContract.showMessage(host, "Video background imported");
                                            GboardPatchesSettingsContract.refresh(host);
                                        } catch (Throwable t) {
                                            GboardPatchesSettingsContract.showMessage(host, "Import failed: " + t.getMessage());
                                        }
                                    })),
                    new GboardPatchesSettingsContract.CommandRow(
                            "Clear video background", "Remove looping video backdrop",
                            !snap.videoPath.isEmpty(),
                            () -> {
                                prefs.edit().remove(ExpressiveSettings.PREF_KEY_VIDEO_PATH).commit();
                                GboardPatchesSettingsContract.refresh(host);
                            })
            );

            return new GboardPatchesSettingsContract.Screen(
                    getEntryTitle(), BADGE, getEntryTitle(),
                    "Customize palette colors, photo wallpapers, and looping video backgrounds.",
                    Collections.emptyList(),
                    Arrays.asList(
                            new GboardPatchesSettingsContract.Section("Palette & Mode", colorRows),
                            new GboardPatchesSettingsContract.Section("Photo & Video Backdrops", mediaRows)));
        }
    }

    // =========================================================================
    // 4. Fonts & Key Labels
    // =========================================================================
    public static final class FontsSubPage implements GboardPatchesSettingsContract.Feature {
        @Override public String getEntryTitle() { return "Fonts & Key Labels"; }
        @Override public String getEntrySummary() {
            return "System, Rounded, Serif, Mono, Nothing Dot-Matrix, or custom .ttf/.otf font import";
        }

        @Override
        public GboardPatchesSettingsContract.Screen buildScreen(
                GboardPatchesSettingsContract.FeatureHost host) {
            Context ctx = host.getContext();
            SharedPreferences prefs = ExpressiveSettings.preferences(ctx);
            ExpressiveConfig.Snapshot snap = ExpressiveSettings.readSnapshot(prefs);

            ExpressiveConfig.FontStyle[] styles = ExpressiveConfig.FontStyle.values();
            String[] labels = new String[styles.length];
            String[] values = new String[styles.length];
            for (int i = 0; i < styles.length; i++) {
                labels[i] = styles[i].title;
                values[i] = styles[i].id;
            }
            String customName = snap.customFontPath.isEmpty() ? "None" : new File(snap.customFontPath).getName();

            List<GboardPatchesSettingsContract.Row> rows = Arrays.asList(
                    new GboardPatchesSettingsContract.SelectorRow(
                            "Font style", "Select built-in typeface or Dot Matrix",
                            snap.fontStyle.title, true,
                            () -> showChoice(host, "Font style", labels, values, snap.fontStyle.id, val -> {
                                prefs.edit().putString(ExpressiveSettings.PREF_KEY_FONT_STYLE, val).commit();
                                GboardPatchesSettingsContract.refresh(host);
                            })),
                    new GboardPatchesSettingsContract.CommandRow(
                            "Import custom font (.ttf / .otf)",
                            "Current: " + customName,
                            true,
                            () -> GboardPatchesSettingsContract.openBinaryDocument(
                                    host, new String[]{"font/*", "application/x-font-ttf", "*/*"},
                                    MAX_FONT_BYTES,
                                    doc -> {
                                        try {
                                            String name = doc != null ? doc.getDisplayName() : null;
                                            byte[] bytes = doc != null ? doc.getData() : new byte[0];
                                            File f = ExpressiveSettings.importBinaryAsset(
                                                    ctx, "fonts",
                                                    name != null ? name : "custom_font.ttf", bytes);
                                            prefs.edit()
                                                    .putString(ExpressiveSettings.PREF_KEY_CUSTOM_FONT_PATH,
                                                            f.getAbsolutePath())
                                                    .putString(ExpressiveSettings.PREF_KEY_FONT_STYLE,
                                                            ExpressiveConfig.FontStyle.CUSTOM.id)
                                                    .commit();
                                            GboardPatchesSettingsContract.showMessage(host, "Font imported");
                                            GboardPatchesSettingsContract.refresh(host);
                                        } catch (Throwable t) {
                                            GboardPatchesSettingsContract.showMessage(host, "Font import failed: " + t.getMessage());
                                        }
                                    })),
                    new GboardPatchesSettingsContract.SelectorRow(
                            "Font weight", "300 (Light) to 900 (Black)",
                            String.valueOf(snap.fontWeight), true,
                            () -> showIntInput(host, "Font weight", "300–900", snap.fontWeight, 300, 900,
                                    v -> prefs.edit().putInt(ExpressiveSettings.PREF_KEY_FONT_WEIGHT, v).commit())),
                    new GboardPatchesSettingsContract.SelectorRow(
                            "Label scale", "Scale key characters (70–145%)",
                            snap.fontScalePercent + "%", true,
                            () -> showIntInput(host, "Label scale", "70–145%", snap.fontScalePercent, 70, 145,
                                    v -> prefs.edit().putInt(ExpressiveSettings.PREF_KEY_FONT_SCALE, v).commit())),
                    new GboardPatchesSettingsContract.ToggleRow(
                            "Hide secondary hint labels",
                            "Minimal key caps without top-corner symbol hints",
                            true, snap.hideKeyHints,
                            next -> {
                                prefs.edit().putBoolean(ExpressiveSettings.PREF_KEY_HIDE_KEY_HINTS, next).commit();
                                GboardPatchesSettingsContract.refresh(host);
                            })
            );

            return new GboardPatchesSettingsContract.Screen(
                    getEntryTitle(), BADGE, getEntryTitle(),
                    "Customize key typography, dot-matrix labels, weight, and custom fonts.",
                    Collections.emptyList(),
                    Collections.singletonList(new GboardPatchesSettingsContract.Section("Typography", rows)));
        }
    }

    // =========================================================================
    // 5. Key Sounds & Haptics
    // =========================================================================
    public static final class AudioHapticsSubPage implements GboardPatchesSettingsContract.Feature {
        @Override public String getEntryTitle() { return "Sounds & Haptics"; }
        @Override public String getEntrySummary() {
            return "Synthesized Soft, Bubble, Wood, Mechanical & Glass key audio + custom haptic profiles";
        }

        @Override
        public GboardPatchesSettingsContract.Screen buildScreen(
                GboardPatchesSettingsContract.FeatureHost host) {
            Context ctx = host.getContext();
            SharedPreferences prefs = ExpressiveSettings.preferences(ctx);
            ExpressiveConfig.Snapshot snap = ExpressiveSettings.readSnapshot(prefs);

            ExpressiveConfig.KeySoundStyle[] sounds = ExpressiveConfig.KeySoundStyle.values();
            String[] soundLabels = new String[sounds.length];
            String[] soundValues = new String[sounds.length];
            for (int i = 0; i < sounds.length; i++) {
                soundLabels[i] = sounds[i].title;
                soundValues[i] = sounds[i].id;
            }

            ExpressiveConfig.HapticProfile[] haptics = ExpressiveConfig.HapticProfile.values();
            String[] hapLabels = new String[haptics.length];
            String[] hapValues = new String[haptics.length];
            for (int i = 0; i < haptics.length; i++) {
                hapLabels[i] = haptics[i].title;
                hapValues[i] = haptics[i].id;
            }

            String customSound = snap.customSoundPath.isEmpty()
                    ? "None" : new File(snap.customSoundPath).getName();

            List<GboardPatchesSettingsContract.Row> rows = Arrays.asList(
                    new GboardPatchesSettingsContract.SelectorRow(
                            "Key sound style", "Built-in synthesized acoustic profiles or custom audio",
                            snap.soundStyle.title, true,
                            () -> showChoice(host, "Key sound style", soundLabels, soundValues,
                                    snap.soundStyle.id, val -> {
                                        prefs.edit().putString(ExpressiveSettings.PREF_KEY_SOUND_STYLE, val).commit();
                                        GboardPatchesSettingsContract.refresh(host);
                                    })),
                    new GboardPatchesSettingsContract.SelectorRow(
                            "Sound volume", "0–100%", snap.soundVolumePercent + "%", true,
                            () -> showIntInput(host, "Sound volume", "0–100%", snap.soundVolumePercent, 0, 100,
                                    v -> prefs.edit().putInt(ExpressiveSettings.PREF_KEY_SOUND_VOLUME, v).commit())),
                    new GboardPatchesSettingsContract.CommandRow(
                            "Import custom sound (.wav / .ogg / .mp3)",
                            "Current: " + customSound, true,
                            () -> GboardPatchesSettingsContract.openBinaryDocument(
                                    host, new String[]{"audio/*", "*/*"}, MAX_FONT_BYTES,
                                    doc -> {
                                        try {
                                            String name = doc != null ? doc.getDisplayName() : null;
                                            byte[] bytes = doc != null ? doc.getData() : new byte[0];
                                            File f = ExpressiveSettings.importBinaryAsset(
                                                    ctx, "sounds",
                                                    name != null ? name : "key_sound.wav", bytes);
                                            prefs.edit()
                                                    .putString(ExpressiveSettings.PREF_KEY_CUSTOM_SOUND_PATH,
                                                            f.getAbsolutePath())
                                                    .putString(ExpressiveSettings.PREF_KEY_SOUND_STYLE,
                                                            ExpressiveConfig.KeySoundStyle.CUSTOM.id)
                                                    .commit();
                                            GboardPatchesSettingsContract.showMessage(host, "Sound imported");
                                            GboardPatchesSettingsContract.refresh(host);
                                        } catch (Throwable t) {
                                            GboardPatchesSettingsContract.showMessage(host, "Import failed: " + t.getMessage());
                                        }
                                    })),
                    new GboardPatchesSettingsContract.SelectorRow(
                            "Haptic waveform profile", "Tactile feel on key down",
                            snap.hapticProfile.title, true,
                            () -> showChoice(host, "Haptic profile", hapLabels, hapValues,
                                    snap.hapticProfile.id, val -> {
                                        prefs.edit().putString(ExpressiveSettings.PREF_KEY_HAPTIC_PROFILE, val).commit();
                                        GboardPatchesSettingsContract.refresh(host);
                                    })),
                    new GboardPatchesSettingsContract.SelectorRow(
                            "Haptic strength", "0–100%", snap.hapticStrengthPercent + "%", true,
                            () -> showIntInput(host, "Haptic strength", "0–100%",
                                    snap.hapticStrengthPercent, 0, 100,
                                    v -> prefs.edit().putInt(ExpressiveSettings.PREF_KEY_HAPTIC_STRENGTH, v).commit())),
                    new GboardPatchesSettingsContract.CommandRow(
                            "Test sound & haptic", "Play a sample keystroke right now", true,
                            () -> ExpressiveAudioHapticsEngine.onKeyDown(ctx, snap, false))
            );

            return new GboardPatchesSettingsContract.Screen(
                    getEntryTitle(), BADGE, getEntryTitle(),
                    "Synthesized mechanical/glass/bubble audio and custom vibration waveforms.",
                    Collections.emptyList(),
                    Collections.singletonList(new GboardPatchesSettingsContract.Section("Audio & Tactile", rows)));
        }
    }

    // =========================================================================
    // 6. Shaders, Particles & GL Overlays
    // =========================================================================
    public static final class EffectsShadersSubPage implements GboardPatchesSettingsContract.Feature {
        @Override public String getEntryTitle() { return "Shaders, Particles & GL Overlays"; }
        @Override public String getEntrySummary() {
            return "AGSL Liquid Glass refraction, OpenGL ES shader layer, touch trails, particles & tilt parallax";
        }

        @Override
        public GboardPatchesSettingsContract.Screen buildScreen(
                GboardPatchesSettingsContract.FeatureHost host) {
            SharedPreferences prefs = ExpressiveSettings.preferences(host.getContext());
            ExpressiveConfig.Snapshot snap = ExpressiveSettings.readSnapshot(prefs);

            List<GboardPatchesSettingsContract.Row> glassRows = Arrays.asList(
                    new GboardPatchesSettingsContract.SelectorRow(
                            "Window blur radius", "Android 12+ live cross-window blur (0–120 px)",
                            snap.windowBlurRadiusPx + " px", true,
                            () -> showIntInput(host, "Window blur radius", "0–120 px",
                                    snap.windowBlurRadiusPx, 0, 120,
                                    v -> prefs.edit().putInt(ExpressiveSettings.PREF_KEY_WINDOW_BLUR_PX, v).commit())),
                    new GboardPatchesSettingsContract.SelectorRow(
                            "Liquid refraction", "AGSL edge lens distortion (0–100%)",
                            snap.glassRefractionPercent + "%", true,
                            () -> showIntInput(host, "Liquid refraction", "0–100%",
                                    snap.glassRefractionPercent, 0, 100,
                                    v -> prefs.edit().putInt(ExpressiveSettings.PREF_KEY_GLASS_REFRACTION, v).commit())),
                    new GboardPatchesSettingsContract.SelectorRow(
                            "Chromatic dispersion", "Rainbow prism edge shift (0–100%)",
                            snap.glassDispersionPercent + "%", true,
                            () -> showIntInput(host, "Chromatic dispersion", "0–100%",
                                    snap.glassDispersionPercent, 0, 100,
                                    v -> prefs.edit().putInt(ExpressiveSettings.PREF_KEY_GLASS_DISPERSION, v).commit())),
                    new GboardPatchesSettingsContract.SelectorRow(
                            "Frost & grain", "Frosted haze (" + snap.glassFrostPercent + "%) / noise (" + snap.glassGrainPercent + "%)",
                            snap.glassFrostPercent + "%", true,
                            () -> showIntInput(host, "Frost haze", "0–100%", snap.glassFrostPercent, 0, 100,
                                    v -> prefs.edit().putInt(ExpressiveSettings.PREF_KEY_GLASS_FROST, v).commit())),
                    new GboardPatchesSettingsContract.SelectorRow(
                            "Specular rim", "Edge reflection intensity (0–100%)",
                            snap.glassRimPercent + "%", true,
                            () -> showIntInput(host, "Specular rim", "0–100%", snap.glassRimPercent, 0, 100,
                                    v -> prefs.edit().putInt(ExpressiveSettings.PREF_KEY_GLASS_RIM, v).commit()))
            );

            List<GboardPatchesSettingsContract.Row> fxRows = Arrays.asList(
                    new GboardPatchesSettingsContract.ToggleRow(
                            "Touch glow trail", "Luminous finger trail across keys",
                            true, snap.touchTrailEnabled,
                            next -> {
                                prefs.edit().putBoolean(ExpressiveSettings.PREF_KEY_TOUCH_TRAIL, next).commit();
                                GboardPatchesSettingsContract.refresh(host);
                            }),
                    new GboardPatchesSettingsContract.ToggleRow(
                            "Touch spark particles", "Emit physics particles on every key tap",
                            true, snap.particlesEnabled,
                            next -> {
                                prefs.edit().putBoolean(ExpressiveSettings.PREF_KEY_PARTICLES, next).commit();
                                GboardPatchesSettingsContract.refresh(host);
                            }),
                    new GboardPatchesSettingsContract.SelectorRow(
                            "Particle color", "Spark & burst tint",
                            ExpressiveSettings.formatColorHex(snap.particleColor), snap.particlesEnabled,
                            () -> showColorInput(host, "Particle color", snap.particleColor,
                                    c -> prefs.edit().putInt(ExpressiveSettings.PREF_KEY_PARTICLE_COLOR, c).commit())),
                    new GboardPatchesSettingsContract.ToggleRow(
                            "OpenGL ES shader overlay", "Hardware EGL ripple & ambient glow layer",
                            true, snap.glOverlayEnabled,
                            next -> {
                                prefs.edit().putBoolean(ExpressiveSettings.PREF_KEY_GL_OVERLAY, next).commit();
                                GboardPatchesSettingsContract.refresh(host);
                            }),
                    new GboardPatchesSettingsContract.SelectorRow(
                            "OpenGL FPS cap", "24–120 FPS", snap.glQualityFps + " FPS", snap.glOverlayEnabled,
                            () -> showIntInput(host, "OpenGL FPS cap", "24–120", snap.glQualityFps, 24, 120,
                                    v -> prefs.edit().putInt(ExpressiveSettings.PREF_KEY_GL_FPS, v).commit())),
                    new GboardPatchesSettingsContract.ToggleRow(
                            "AGSL Wave post-shader (Android 13+)", "Live sine wave distortion across keyboard",
                            true, snap.shaderWaveEnabled,
                            next -> {
                                prefs.edit().putBoolean(ExpressiveSettings.PREF_KEY_SHADER_WAVE, next).commit();
                                GboardPatchesSettingsContract.refresh(host);
                            }),
                    new GboardPatchesSettingsContract.ToggleRow(
                            "Accelerometer tilt parallax", "Subtle 3D shift as you tilt your phone",
                            true, snap.tiltParallaxEnabled,
                            next -> {
                                prefs.edit().putBoolean(ExpressiveSettings.PREF_KEY_TILT_PARALLAX, next).commit();
                                GboardPatchesSettingsContract.refresh(host);
                            })
            );

            return new GboardPatchesSettingsContract.Screen(
                    getEntryTitle(), BADGE, getEntryTitle(),
                    "Configure AGSL Liquid Glass optics, OpenGL shaders, particles, and motion sensors.",
                    Collections.emptyList(),
                    Arrays.asList(
                            new GboardPatchesSettingsContract.Section("Liquid Glass & AGSL Optics", glassRows),
                            new GboardPatchesSettingsContract.Section("Particles, OpenGL & Sensors", fxRows)));
        }
    }

    // =========================================================================
    // 7. Plugins & JS Mods
    // =========================================================================
    public static final class PluginsSubPage implements GboardPatchesSettingsContract.Feature {
        @Override public String getEntryTitle() { return "Plugins & JS Mods"; }
        @Override public String getEntrySummary() {
            return "17 built-in skins & QuickJS mods plus import/export for .json, .js, and .zip plugins";
        }

        @Override
        public GboardPatchesSettingsContract.Screen buildScreen(
                GboardPatchesSettingsContract.FeatureHost host) {
            Context ctx = host.getContext();
            SharedPreferences prefs = ExpressiveSettings.preferences(ctx);
            List<ExpressivePluginManager.PluginInfo> plugins = ExpressivePluginManager.listAllPlugins(ctx);

            List<GboardPatchesSettingsContract.Row> manageRows = Arrays.asList(
                    new GboardPatchesSettingsContract.CommandRow(
                            "Import plugin or mod (.json / .js / .zip)",
                            "Add Expressive Keyboard skins or JavaScript mods",
                            true,
                            () -> GboardPatchesSettingsContract.openBinaryDocument(
                                    host,
                                    new String[]{"application/json", "application/zip",
                                            "text/javascript", "application/javascript", "*/*"},
                                    MAX_PLUGIN_BYTES,
                                    doc -> {
                                        try {
                                            String name = doc != null ? doc.getDisplayName() : null;
                                            byte[] bytes = doc != null ? doc.getData() : new byte[0];
                                            ExpressivePluginManager.PluginInfo info =
                                                    ExpressivePluginManager.importPluginBytes(ctx, name, bytes);
                                            ExpressiveSettings.setPluginEnabled(prefs, info.id, true);
                                            GboardPatchesSettingsContract.showMessage(host,
                                                    "Imported plugin: " + info.name);
                                            GboardPatchesSettingsContract.refresh(host);
                                        } catch (Throwable t) {
                                            GboardPatchesSettingsContract.showMessage(host,
                                                    "Plugin import failed: " + t.getMessage());
                                        }
                                    })),
                    new GboardPatchesSettingsContract.CommandRow(
                            "Export Expressive settings JSON",
                            "Save all Expressive styles, colors, and plugin states",
                            true,
                            () -> GboardPatchesSettingsContract.createTextDocument(
                                    host, "expressive-keyboard-config.json", "application/json",
                                    ExpressiveSettings.exportSettingsJson(prefs),
                                    () -> GboardPatchesSettingsContract.showMessage(host, "Exported config"))),
                    new GboardPatchesSettingsContract.CommandRow(
                            "Import Expressive settings JSON",
                            "Restore a previously exported Expressive configuration",
                            true,
                            () -> GboardPatchesSettingsContract.openTextDocument(
                                    host, new String[]{"application/json", "text/plain"},
                                    raw -> {
                                        boolean ok = ExpressiveSettings.importSettingsJson(prefs, raw);
                                        GboardPatchesSettingsContract.showMessage(host,
                                                ok ? "Config imported" : "Invalid config JSON");
                                        GboardPatchesSettingsContract.refresh(host);
                                    })),
                    new GboardPatchesSettingsContract.DangerRow(
                            "Reset imported media & assets",
                            "Clear imported photos, videos, custom fonts, and custom sounds",
                            true,
                            () -> {
                                ExpressiveSettings.resetAllAssets(ctx, prefs);
                                GboardPatchesSettingsContract.refresh(host);
                            },
                            "Reset Expressive assets?",
                            "This deletes imported photos, videos, fonts, and sounds.")
            );

            List<GboardPatchesSettingsContract.Row> pluginRows = new ArrayList<>();
            for (ExpressivePluginManager.PluginInfo info : plugins) {
                boolean enabled = ExpressivePluginManager.isPluginEnabled(prefs, info);
                String tag = info.kind == ExpressivePluginManager.Kind.SKIN ? "Skin" : "JS Mod";
                String summary = "[" + tag + (info.builtIn ? " · Built-in" : " · Imported") + "] "
                        + (info.description.isEmpty() ? info.id : info.description);
                if (info.kind == ExpressivePluginManager.Kind.SKIN) {
                    pluginRows.add(new GboardPatchesSettingsContract.CommandRow(
                            info.icon + " " + info.name,
                            summary,
                            true,
                            () -> {
                                prefs.edit().putString(ExpressiveSettings.PREF_KEY_ACTIVE_SKIN_ID, info.id).commit();
                                GboardPatchesSettingsContract.showMessage(host, "Applied skin: " + info.name);
                                GboardPatchesSettingsContract.refresh(host);
                            }));
                } else {
                    GboardPatchesSettingsContract.NavigationRow nav =
                            new GboardPatchesSettingsContract.NavigationRow(
                                    info.icon + " " + info.name,
                                    summary,
                                    true,
                                    () -> GboardPatchesSettingsContract.openFeature(
                                            host, new SinglePluginConfigFeature(info)));
                    nav.setDecoration(new GboardPatchesSettingsContract.RowDecoration().entryToggle(
                            new GboardPatchesSettingsContract.ToggleRow(
                                    info.name, "", true, enabled, next -> {
                                        ExpressiveSettings.setPluginEnabled(prefs, info.id, next);
                                        GboardPatchesSettingsContract.refresh(host);
                                    })));
                    pluginRows.add(nav);
                }
            }

            return new GboardPatchesSettingsContract.Screen(
                    getEntryTitle(), BADGE, getEntryTitle(),
                    "Manage built-in & imported Expressive Keyboard skins and QuickJS mods.",
                    Collections.emptyList(),
                    Arrays.asList(
                            new GboardPatchesSettingsContract.Section("Import & Backup", manageRows),
                            new GboardPatchesSettingsContract.Section("Installed Skins & Mods", pluginRows)));
        }
    }

    private static final class SinglePluginConfigFeature implements GboardPatchesSettingsContract.Feature {
        private final ExpressivePluginManager.PluginInfo info;

        SinglePluginConfigFeature(ExpressivePluginManager.PluginInfo info) {
            this.info = info;
        }

        @Override public String getEntryTitle() { return info.name; }
        @Override public String getEntrySummary() { return info.description; }

        @Override
        public GboardPatchesSettingsContract.Screen buildScreen(
                GboardPatchesSettingsContract.FeatureHost host) {
            Context ctx = host.getContext();
            SharedPreferences prefs = ExpressiveSettings.preferences(ctx);
            boolean enabled = ExpressivePluginManager.isPluginEnabled(prefs, info);
            Map<String, Object> cfg = ExpressiveSettings.readPluginConfig(prefs, info.id);

            List<GboardPatchesSettingsContract.Row> rows = new ArrayList<>();
            rows.add(new GboardPatchesSettingsContract.ToggleRow(
                    "Enable " + info.name,
                    info.description,
                    true,
                    enabled,
                    next -> {
                        ExpressiveSettings.setPluginEnabled(prefs, info.id, next);
                        GboardPatchesSettingsContract.refresh(host);
                    }));

            for (ExpressivePluginManager.ConfigField f : info.configFields) {
                Object cur = cfg.containsKey(f.id) ? cfg.get(f.id) : f.defaultValue;
                if ("toggle".equals(f.type)) {
                    boolean b = cur instanceof Boolean ? (Boolean) cur : Boolean.TRUE.equals(f.defaultValue);
                    rows.add(new GboardPatchesSettingsContract.ToggleRow(
                            f.title, f.description, true, b, next -> {
                                ExpressiveSettings.setPluginConfigValue(prefs, info.id, f.id, next);
                                GboardPatchesSettingsContract.refresh(host);
                            }));
                } else if ("slider".equals(f.type)) {
                    int val = cur instanceof Number ? Math.round(((Number) cur).floatValue()) : Math.round(f.min);
                    rows.add(new GboardPatchesSettingsContract.SelectorRow(
                            f.title, f.description, String.valueOf(val), true,
                            () -> showIntInput(host, f.title,
                                    Math.round(f.min) + "–" + Math.round(f.max),
                                    val, Math.round(f.min), Math.round(f.max),
                                    v -> ExpressiveSettings.setPluginConfigValue(prefs, info.id, f.id, v))));
                } else if ("choice".equals(f.type) && !f.choices.isEmpty()) {
                    String[] ls = new String[f.choices.size()];
                    String[] vs = new String[f.choices.size()];
                    for (int i = 0; i < f.choices.size(); i++) {
                        vs[i] = f.choices.get(i)[0];
                        ls[i] = f.choices.get(i)[1];
                    }
                    String curStr = String.valueOf(cur);
                    rows.add(new GboardPatchesSettingsContract.SelectorRow(
                            f.title, f.description, curStr, true,
                            () -> showChoice(host, f.title, ls, vs, curStr, v -> {
                                ExpressiveSettings.setPluginConfigValue(prefs, info.id, f.id, v);
                                GboardPatchesSettingsContract.refresh(host);
                            })));
                } else if ("color".equals(f.type)) {
                    int col = ExpressiveSettings.parseColorHex(String.valueOf(cur), 0xFFFFB74D);
                    rows.add(new GboardPatchesSettingsContract.SelectorRow(
                            f.title, f.description, ExpressiveSettings.formatColorHex(col), true,
                            () -> showColorInput(host, f.title, col,
                                    c -> ExpressiveSettings.setPluginConfigValue(
                                            prefs, info.id, f.id, ExpressiveSettings.formatColorHex(c)))));
                } else if ("preset".equals(f.type) && f.presetValues != null) {
                    rows.add(new GboardPatchesSettingsContract.CommandRow(
                            f.title, "Apply preset values", true, () -> {
                                java.util.Iterator<String> it = f.presetValues.keys();
                                while (it.hasNext()) {
                                    String k = it.next();
                                    ExpressiveSettings.setPluginConfigValue(
                                            prefs, info.id, k, f.presetValues.opt(k));
                                }
                                GboardPatchesSettingsContract.refresh(host);
                            }));
                }
            }

            if (!info.builtIn) {
                rows.add(new GboardPatchesSettingsContract.DangerRow(
                        "Delete imported plugin",
                        "Remove " + info.fileName,
                        true,
                        () -> {
                            ExpressivePluginManager.deleteExternalPlugin(ctx, info);
                            ExpressiveSettings.setPluginEnabled(prefs, info.id, false);
                            GboardPatchesSettingsContract.refresh(host);
                        },
                        "Delete plugin?",
                        "Remove " + info.name + " from Gboard Patches?"));
            }

            return new GboardPatchesSettingsContract.Screen(
                    info.name, BADGE, info.name,
                    "Author: " + info.author + " · v" + info.version,
                    Collections.emptyList(),
                    Collections.singletonList(new GboardPatchesSettingsContract.Section("Mod Configuration", rows)));
        }
    }
}
