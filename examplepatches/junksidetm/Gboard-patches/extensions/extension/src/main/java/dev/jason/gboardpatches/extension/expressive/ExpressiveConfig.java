package dev.jason.gboardpatches.extension.expressive;

import android.graphics.Color;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/** Core domain types, presets, and immutable configuration snapshot for Expressive Keyboard. */
public final class ExpressiveConfig {
    private ExpressiveConfig() {
    }

    public enum DesignStyle {
        EXPRESSIVE(
                "EXPRESSIVE",
                "Material 3 Expressive",
                "Material 3 Expressive squircles, adaptive surfaces, and smooth spring motion",
                "",
                ShapePreset.SQUIRCLE,
                FontStyle.ROUNDED,
                12f,
                500,
                0xFF6750A4,
                0xFFEADDFF,
                0xFFF6F2FA,
                0xFFFFFFFF,
                0xFF1D1B20),
        MATERIAL(
                "MATERIAL",
                "Material 3 · Google",
                "Clean Material You surface hierarchy and crisp rounded keys",
                "builtin.material",
                ShapePreset.CIRCLE,
                FontStyle.SYSTEM,
                8f,
                500,
                0xFF0B57D0,
                0xFFD3E3FD,
                0xFFEEF1F6,
                0xFFFFFFFF,
                0xFF1F1F1F),
        GLASS(
                "GLASS",
                "Liquid Glass",
                "Refractive AGSL glass keys with specular rim and floating orbs",
                "builtin.liquid-glass",
                ShapePreset.CIRCLE,
                FontStyle.SYSTEM,
                14f,
                500,
                0xFF2F6BFF,
                0xFF2F6BFF,
                0xFFE6EAF2,
                0x8CFFFFFF,
                0xFF15171C),
        CLASSIC(
                "CLASSIC",
                "Classic",
                "Crisp white keys on neutral slate with a classic blue Enter key",
                "builtin.classic",
                ShapePreset.CIRCLE,
                FontStyle.SYSTEM,
                6f,
                400,
                0xFF1A73E8,
                0xFF1A73E8,
                0xFFDADCE0,
                0xFFFFFFFF,
                0xFF202124),
        NEON(
                "NEON",
                "Neon",
                "Deep obsidian backdrop with glowing cyan and magenta key outlines",
                "builtin.neon",
                ShapePreset.CIRCLE,
                FontStyle.SYSTEM,
                10f,
                500,
                0xFF00F0FF,
                0xFFFF2E93,
                0xFF090A10,
                0xFF121420,
                0xFFEAF6FF),
        NEUMORPH(
                "NEUMORPH",
                "Neumorphism",
                "Soft extruded keys with dual light and shadow elevation",
                "builtin.neumorph",
                ShapePreset.CIRCLE,
                FontStyle.ROUNDED,
                14f,
                600,
                0xFF5B6CFF,
                0xFF5B6CFF,
                0xFFE4E9F2,
                0xFFE4E9F2,
                0xFF2B3140),
        MINECRAFT(
                "MINECRAFT",
                "Minecraft",
                "Pixelated stone and grass bevels with chunky pixel-art keys",
                "builtin.minecraft",
                ShapePreset.SQUARE,
                FontStyle.MONO,
                0f,
                700,
                0xFF4CAF50,
                0xFF388E3C,
                0xFF3B2A1E,
                0xFF7D7D7D,
                0xFFFFFFFF),
        SAMSUNG(
                "SAMSUNG",
                "Samsung One UI",
                "Flat high-legibility keys with soft elevation and One UI blue accent",
                "builtin.samsung",
                ShapePreset.CIRCLE,
                FontStyle.SYSTEM,
                9f,
                400,
                0xFF1259E0,
                0xFF1259E0,
                0xFFE9ECF1,
                0xFFFFFFFF,
                0xFF1C1E21),
        NOTHING(
                "NOTHING",
                "Nothing",
                "Monochrome dot-matrix typography, subtle dot grid, and red Enter",
                "builtin.nothing",
                ShapePreset.CIRCLE,
                FontStyle.DOT_MATRIX,
                14f,
                700,
                0xFFD71921,
                0xFFD71921,
                0xFFF2F2F2,
                0xFFFFFFFF,
                0xFF000000);

        public final String id;
        public final String title;
        public final String subtitle;
        public final String skinId;
        public final ShapePreset defaultShape;
        public final FontStyle defaultFont;
        public final float defaultCornerDp;
        public final int defaultWeight;
        public final int previewAccentColor;
        public final int previewSecondaryColor;
        public final int previewBackgroundColor;
        public final int previewKeyColor;
        public final int previewTextColor;

        DesignStyle(
                String id,
                String title,
                String subtitle,
                String skinId,
                ShapePreset defaultShape,
                FontStyle defaultFont,
                float defaultCornerDp,
                int defaultWeight,
                int previewAccentColor,
                int previewSecondaryColor,
                int previewBackgroundColor,
                int previewKeyColor,
                int previewTextColor) {
            this.id = id;
            this.title = title;
            this.subtitle = subtitle;
            this.skinId = skinId;
            this.defaultShape = defaultShape;
            this.defaultFont = defaultFont;
            this.defaultCornerDp = defaultCornerDp;
            this.defaultWeight = defaultWeight;
            this.previewAccentColor = previewAccentColor;
            this.previewSecondaryColor = previewSecondaryColor;
            this.previewBackgroundColor = previewBackgroundColor;
            this.previewKeyColor = previewKeyColor;
            this.previewTextColor = previewTextColor;
        }

        public static DesignStyle fromId(String id) {
            if (id != null) {
                for (DesignStyle style : values()) {
                    if (style.id.equalsIgnoreCase(id)) {
                        return style;
                    }
                }
            }
            return EXPRESSIVE;
        }
    }

    public enum ShapeProfile {
        SINE,
        LOBES,
        CIRCLE,
        FIXED
    }

    public enum ShapePreset {
        COOKIE_12("COOKIE_12", "Cookie (12-sided)", ShapeProfile.SINE, 12, 6f),
        SUNNY_8("WAVY_8", "Sunny (8-sided)", ShapeProfile.SINE, 8, 8f),
        FLOWER_6("FLOWER_6", "Flower (6-petal)", ShapeProfile.LOBES, 6, 10f),
        CLOVER_4("CLOVER_4", "Clover (4-leaf)", ShapeProfile.LOBES, 4, 12f),
        CIRCLE("CIRCLE", "Circle", ShapeProfile.CIRCLE, 12, 0f),
        SQUARE("SQUARE", "Square", ShapeProfile.FIXED, 4, 0f),
        SQUIRCLE("SQUIRCLE", "Squircle", ShapeProfile.FIXED, 4, 0f),
        SLANTED("SLANTED", "Slanted", ShapeProfile.FIXED, 4, 0f),
        ARCH("ARCH", "Arch", ShapeProfile.FIXED, 4, 0f),
        SEMICIRCLE("SEMICIRCLE", "Semicircle", ShapeProfile.FIXED, 4, 0f),
        OVAL("OVAL", "Oval", ShapeProfile.FIXED, 4, 0f),
        PILL("PILL", "Pill", ShapeProfile.FIXED, 4, 0f),
        TRIANGLE("TRIANGLE", "Triangle", ShapeProfile.FIXED, 3, 0f),
        ARROW("ARROW", "Arrow", ShapeProfile.FIXED, 4, 0f),
        FAN("FAN", "Fan", ShapeProfile.FIXED, 4, 0f),
        DIAMOND("DIAMOND", "Diamond", ShapeProfile.FIXED, 4, 0f),
        CLAMSHELL("CLAMSHELL", "Clamshell", ShapeProfile.FIXED, 4, 0f),
        PENTAGON("PENTAGON", "Pentagon", ShapeProfile.FIXED, 5, 0f),
        GEM("GEM", "Gem", ShapeProfile.FIXED, 6, 0f),
        VERY_SUNNY("VERY_SUNNY", "Very Sunny", ShapeProfile.SINE, 10, 10f),
        COOKIE_4("COOKIE_4", "Cookie (4-sided)", ShapeProfile.SINE, 4, 7f),
        COOKIE_6("COOKIE_6", "Cookie (6-sided)", ShapeProfile.SINE, 6, 7f),
        COOKIE_7("COOKIE_7", "Cookie (7-sided)", ShapeProfile.SINE, 7, 7f),
        COOKIE_9("COOKIE_9", "Cookie (9-sided)", ShapeProfile.SINE, 9, 7f),
        CLOVER_8("CLOVER_8", "Clover (8-leaf)", ShapeProfile.LOBES, 8, 9f),
        BURST("BURST", "Burst", ShapeProfile.SINE, 14, 11f),
        SOFT_BURST("SOFT_BURST", "Soft Burst", ShapeProfile.SINE, 12, 8f),
        BOOM("BOOM", "Boom", ShapeProfile.SINE, 16, 13f),
        SOFT_BOOM("SOFT_BOOM", "Soft Boom", ShapeProfile.SINE, 10, 9f),
        PUFFY("PUFFY", "Puffy", ShapeProfile.LOBES, 8, 6f),
        PUFFY_DIAMOND("PUFFY_DIAMOND", "Puffy Diamond", ShapeProfile.LOBES, 4, 8f),
        GHOSTISH("GHOSTISH", "Ghostish", ShapeProfile.FIXED, 4, 0f),
        PIXEL_CIRCLE("PIXEL_CIRCLE", "Pixel Circle", ShapeProfile.FIXED, 8, 0f),
        PIXEL_TRIANGLE("PIXEL_TRIANGLE", "Pixel Triangle", ShapeProfile.FIXED, 3, 0f),
        BUN("BUN", "Bun", ShapeProfile.FIXED, 4, 0f),
        HEART("HEART", "Heart", ShapeProfile.FIXED, 4, 0f);

        public final String id;
        public final String title;
        public final ShapeProfile profile;
        public final int defaultWaves;
        public final float defaultAmplitude;

        ShapePreset(String id, String title, ShapeProfile profile, int defaultWaves,
                float defaultAmplitude) {
            this.id = id;
            this.title = title;
            this.profile = profile;
            this.defaultWaves = defaultWaves;
            this.defaultAmplitude = defaultAmplitude;
        }

        public boolean isTunable() {
            return profile == ShapeProfile.SINE || profile == ShapeProfile.LOBES;
        }

        public static ShapePreset fromId(String id) {
            if (id != null) {
                for (ShapePreset preset : values()) {
                    if (preset.id.equalsIgnoreCase(id)) {
                        return preset;
                    }
                }
            }
            return COOKIE_12;
        }
    }

    public enum ShapeScope {
        FULL("FULL", "All expressive keys & accents"),
        ACCENTS("ACCENTS", "Accents only (Enter, mic, toolbar)"),
        NONE("NONE", "Rounded rectangles only");

        public final String id;
        public final String title;

        ShapeScope(String id, String title) {
            this.id = id;
            this.title = title;
        }

        public static ShapeScope fromId(String id) {
            if (id != null) {
                for (ShapeScope scope : values()) {
                    if (scope.id.equalsIgnoreCase(id)) {
                        return scope;
                    }
                }
            }
            return FULL;
        }
    }

    public enum PressAnimPreset {
        SCALE("scale", "Scale", 0.94f, 0.94f, 0f, 0f, 1f, 0.8f, 1400f),
        JELLY("jelly", "Jelly", 1.07f, 0.93f, 0f, 0f, 1f, 0.45f, 1100f),
        BOUNCE("bounce", "Bounce", 1.07f, 1.07f, 0f, 0f, 1f, 0.55f, 1200f),
        SINK("sink", "Sink", 0.98f, 0.98f, 2.5f, 0f, 1f, 0.85f, 1400f),
        POP("pop", "Pop", 1.10f, 1.10f, -5f, 0f, 1f, 0.50f, 1000f),
        SQUISH("squish", "Squish", 1.12f, 0.82f, 2f, 0f, 1f, 0.50f, 1000f),
        NONE("none", "None", 1f, 1f, 0f, 0f, 1f, 1f, 1500f);

        public final String id;
        public final String title;
        public final float scaleX;
        public final float scaleY;
        public final float liftDp;
        public final float rotateDeg;
        public final float alpha;
        public final float damping;
        public final float stiffness;

        PressAnimPreset(String id, String title, float scaleX, float scaleY, float liftDp,
                float rotateDeg, float alpha, float damping, float stiffness) {
            this.id = id;
            this.title = title;
            this.scaleX = scaleX;
            this.scaleY = scaleY;
            this.liftDp = liftDp;
            this.rotateDeg = rotateDeg;
            this.alpha = alpha;
            this.damping = damping;
            this.stiffness = stiffness;
        }

        public static PressAnimPreset fromId(String id) {
            if (id != null) {
                for (PressAnimPreset preset : values()) {
                    if (preset.id.equalsIgnoreCase(id)) {
                        return preset;
                    }
                }
            }
            return JELLY;
        }
    }

    public enum KeySoundStyle {
        SYSTEM("SYSTEM", "System default"),
        SOFT("SOFT", "Soft thud"),
        BUBBLE("BUBBLE", "Bubble pop"),
        WOOD("WOOD", "Wood block"),
        MECHANICAL("MECHANICAL", "Mechanical switch"),
        GLASS("GLASS", "Crystal glass"),
        CUSTOM("CUSTOM", "Custom audio file");

        public final String id;
        public final String title;

        KeySoundStyle(String id, String title) {
            this.id = id;
            this.title = title;
        }

        public boolean isSynthesized() {
            return this == SOFT || this == BUBBLE || this == WOOD
                    || this == MECHANICAL || this == GLASS;
        }

        public static KeySoundStyle fromId(String id) {
            if (id != null) {
                for (KeySoundStyle style : values()) {
                    if (style.id.equalsIgnoreCase(id)) {
                        return style;
                    }
                }
            }
            return SYSTEM;
        }
    }

    public enum HapticProfile {
        SYSTEM("SYSTEM", "System / Gboard default"),
        SOFT("SOFT", "Soft pulse"),
        CRISP("CRISP", "Crisp mechanical tick"),
        THOCK("THOCK", "Heavy thock"),
        BOUNCE("BOUNCE", "Double bounce"),
        NONE("NONE", "Disabled");

        public final String id;
        public final String title;

        HapticProfile(String id, String title) {
            this.id = id;
            this.title = title;
        }

        public static HapticProfile fromId(String id) {
            if (id != null) {
                for (HapticProfile profile : values()) {
                    if (profile.id.equalsIgnoreCase(id)) {
                        return profile;
                    }
                }
            }
            return SYSTEM;
        }
    }

    public enum ColorThemeMode {
        SYSTEM("SYSTEM", "Follow system"),
        LIGHT("LIGHT", "Light"),
        DARK("DARK", "Dark");

        public final String id;
        public final String title;

        ColorThemeMode(String id, String title) {
            this.id = id;
            this.title = title;
        }

        public static ColorThemeMode fromId(String id) {
            if (id != null) {
                for (ColorThemeMode mode : values()) {
                    if (mode.id.equalsIgnoreCase(id)) {
                        return mode;
                    }
                }
            }
            return SYSTEM;
        }
    }

    public enum PhotoFit {
        COVER("COVER", "Cover (fill)"),
        FIT("FIT", "Fit (letterbox)"),
        STRETCH("STRETCH", "Stretch");

        public final String id;
        public final String title;

        PhotoFit(String id, String title) {
            this.id = id;
            this.title = title;
        }

        public static PhotoFit fromId(String id) {
            if (id != null) {
                for (PhotoFit fit : values()) {
                    if (fit.id.equalsIgnoreCase(id)) {
                        return fit;
                    }
                }
            }
            return COVER;
        }
    }

    public enum FontStyle {
        SYSTEM("SYSTEM", "System sans"),
        ROUNDED("ROUNDED", "Rounded"),
        SERIF("SERIF", "Serif"),
        MONO("MONO", "Monospace"),
        DOT_MATRIX("DOT_MATRIX", "Dot matrix (Nothing)"),
        CUSTOM("CUSTOM", "Custom font (.ttf/.otf)");

        public final String id;
        public final String title;

        FontStyle(String id, String title) {
            this.id = id;
            this.title = title;
        }

        public static FontStyle fromId(String id) {
            if (id != null) {
                for (FontStyle style : values()) {
                    if (style.id.equalsIgnoreCase(id)) {
                        return style;
                    }
                }
            }
            return SYSTEM;
        }
    }

    public enum BorderStyleMode {
        AUTO("AUTO", "From active style"),
        SOLID("SOLID", "Solid"),
        DOTS("DOTS", "Dots (Nothing)"),
        DASHED("DASHED", "Dashed"),
        NONE("NONE", "None");

        public final String id;
        public final String title;

        BorderStyleMode(String id, String title) {
            this.id = id;
            this.title = title;
        }

        public static BorderStyleMode fromId(String id) {
            if (id != null) {
                for (BorderStyleMode mode : values()) {
                    if (mode.id.equalsIgnoreCase(id)) {
                        return mode;
                    }
                }
            }
            return AUTO;
        }
    }

    public static final class Snapshot {
        public final boolean enabled;
        public final DesignStyle designStyle;
        public final String activeSkinId;
        public final ShapePreset shapePreset;
        public final ShapeScope shapeScope;
        public final int shapeWaves;
        public final float shapeAmplitude;
        public final float keyCornerDp;
        public final int keyOpacityPercent;
        public final int keyboardOpacityPercent;
        public final int windowBlurRadiusPx;
        public final BorderStyleMode borderStyleMode;
        public final PressAnimPreset pressAnimPreset;
        public final int animSpeedPercent;
        public final ColorThemeMode themeMode;
        public final boolean materialYouEnabled;
        public final int customAccentColor;
        public final int customBackgroundColor;
        public final int customKeyColor;
        public final int customKeyTextColor;
        public final int customFuncColor;
        public final int customFuncTextColor;
        public final boolean useCustomColors;
        public final String photoPath;
        public final PhotoFit photoFit;
        public final int photoBlurDp;
        public final int photoDimPercent;
        public final String videoPath;
        public final int videoDimPercent;
        public final FontStyle fontStyle;
        public final int fontWeight;
        public final int fontScalePercent;
        public final String customFontPath;
        public final boolean hideKeyHints;
        public final KeySoundStyle soundStyle;
        public final int soundVolumePercent;
        public final String customSoundPath;
        public final HapticProfile hapticProfile;
        public final int hapticStrengthPercent;
        public final int glassRefractionPercent;
        public final int glassDispersionPercent;
        public final int glassFrostPercent;
        public final int glassGrainPercent;
        public final int glassHighlightPercent;
        public final int glassRimPercent;
        public final boolean touchTrailEnabled;
        public final boolean particlesEnabled;
        public final int particleColor;
        public final boolean glOverlayEnabled;
        public final int glQualityFps;
        public final boolean shaderWaveEnabled;
        public final int shaderWavePower;
        public final boolean tiltParallaxEnabled;
        public final int tiltParallaxPower;
        public final Map<String, Object> activeSkinOptions;

        public Snapshot(
                boolean enabled,
                DesignStyle designStyle,
                String activeSkinId,
                ShapePreset shapePreset,
                ShapeScope shapeScope,
                int shapeWaves,
                float shapeAmplitude,
                float keyCornerDp,
                int keyOpacityPercent,
                int keyboardOpacityPercent,
                int windowBlurRadiusPx,
                BorderStyleMode borderStyleMode,
                PressAnimPreset pressAnimPreset,
                int animSpeedPercent,
                ColorThemeMode themeMode,
                boolean materialYouEnabled,
                int customAccentColor,
                int customBackgroundColor,
                int customKeyColor,
                int customKeyTextColor,
                int customFuncColor,
                int customFuncTextColor,
                boolean useCustomColors,
                String photoPath,
                PhotoFit photoFit,
                int photoBlurDp,
                int photoDimPercent,
                String videoPath,
                int videoDimPercent,
                FontStyle fontStyle,
                int fontWeight,
                int fontScalePercent,
                String customFontPath,
                boolean hideKeyHints,
                KeySoundStyle soundStyle,
                int soundVolumePercent,
                String customSoundPath,
                HapticProfile hapticProfile,
                int hapticStrengthPercent,
                int glassRefractionPercent,
                int glassDispersionPercent,
                int glassFrostPercent,
                int glassGrainPercent,
                int glassHighlightPercent,
                int glassRimPercent,
                boolean touchTrailEnabled,
                boolean particlesEnabled,
                int particleColor,
                boolean glOverlayEnabled,
                int glQualityFps,
                boolean shaderWaveEnabled,
                int shaderWavePower,
                boolean tiltParallaxEnabled,
                int tiltParallaxPower,
                Map<String, Object> activeSkinOptions) {
            this.enabled = enabled;
            this.designStyle = designStyle;
            this.activeSkinId = activeSkinId;
            this.shapePreset = shapePreset;
            this.shapeScope = shapeScope;
            this.shapeWaves = shapeWaves;
            this.shapeAmplitude = shapeAmplitude;
            this.keyCornerDp = keyCornerDp;
            this.keyOpacityPercent = keyOpacityPercent;
            this.keyboardOpacityPercent = keyboardOpacityPercent;
            this.windowBlurRadiusPx = windowBlurRadiusPx;
            this.borderStyleMode = borderStyleMode;
            this.pressAnimPreset = pressAnimPreset;
            this.animSpeedPercent = animSpeedPercent;
            this.themeMode = themeMode;
            this.materialYouEnabled = materialYouEnabled;
            this.customAccentColor = customAccentColor;
            this.customBackgroundColor = customBackgroundColor;
            this.customKeyColor = customKeyColor;
            this.customKeyTextColor = customKeyTextColor;
            this.customFuncColor = customFuncColor;
            this.customFuncTextColor = customFuncTextColor;
            this.useCustomColors = useCustomColors;
            this.photoPath = photoPath;
            this.photoFit = photoFit;
            this.photoBlurDp = photoBlurDp;
            this.photoDimPercent = photoDimPercent;
            this.videoPath = videoPath;
            this.videoDimPercent = videoDimPercent;
            this.fontStyle = fontStyle;
            this.fontWeight = fontWeight;
            this.fontScalePercent = fontScalePercent;
            this.customFontPath = customFontPath;
            this.hideKeyHints = hideKeyHints;
            this.soundStyle = soundStyle;
            this.soundVolumePercent = soundVolumePercent;
            this.customSoundPath = customSoundPath;
            this.hapticProfile = hapticProfile;
            this.hapticStrengthPercent = hapticStrengthPercent;
            this.glassRefractionPercent = glassRefractionPercent;
            this.glassDispersionPercent = glassDispersionPercent;
            this.glassFrostPercent = glassFrostPercent;
            this.glassGrainPercent = glassGrainPercent;
            this.glassHighlightPercent = glassHighlightPercent;
            this.glassRimPercent = glassRimPercent;
            this.touchTrailEnabled = touchTrailEnabled;
            this.particlesEnabled = particlesEnabled;
            this.particleColor = particleColor;
            this.glOverlayEnabled = glOverlayEnabled;
            this.glQualityFps = glQualityFps;
            this.shaderWaveEnabled = shaderWaveEnabled;
            this.shaderWavePower = shaderWavePower;
            this.tiltParallaxEnabled = tiltParallaxEnabled;
            this.tiltParallaxPower = tiltParallaxPower;
            this.activeSkinOptions = activeSkinOptions == null
                    ? Collections.emptyMap()
                    : Collections.unmodifiableMap(new LinkedHashMap<>(activeSkinOptions));
        }

        public static int withAlpha(int color, float alphaFraction) {
            int a = Math.max(0, Math.min(255, Math.round(Color.alpha(color) * alphaFraction)));
            return (color & 0x00FFFFFF) | (a << 24);
        }
    }
}
