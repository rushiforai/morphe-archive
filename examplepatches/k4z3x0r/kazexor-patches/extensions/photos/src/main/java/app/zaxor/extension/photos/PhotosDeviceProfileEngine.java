/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/photos/src/main/java/app/zaxor/extension/photos/PhotosDeviceProfileEngine.java
// Java / Android API 26+ / Clean-room generation-isolated Pixel device identity & PackageManager capability matrix

package app.zaxor.extension.photos;

import android.content.pm.FeatureInfo;
import android.content.pm.PackageManager;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Clean-room KazeXor device identity and Android system-feature capability matrix for Google Photos.
 *
 * <p>Key engineering guarantees over naive Build/feature spoofers:
 * <ul>
 *   <li>Strict Pixel generation-year isolation ({@code minPixelYear..maxPixelYear}) parsed in O(1)
 *       without regex allocations, explicitly suppressing newer Pixel experience flags (including
 *       future 2025..2099 flags) so real Pixel 6-10 / Pixel-Experience ROMs never downgrade Pixel XL
 *       original-quality or Pixel 5 storage-saver eligibility.</li>
 *   <li>Handles all three {@link PackageManager} capability paths: {@code hasSystemFeature(String)},
 *       {@code hasSystemFeature(String, int)}, and {@code getSystemAvailableFeatures()}.</li>
 *   <li>Accurate {@code Build.BRAND="google"} vs {@code Build.MANUFACTURER="Google"} plus matched
 *       {@code ID}/{@code TAGS}/{@code TYPE} while never mutating {@code SDK_INT}, {@code HARDWARE},
 *       {@code BOARD}, or native codec properties.</li>
 *   <li>Lazy cold-start metadata bootstrap so static {@code <clinit>} reads before
 *       {@code Application.onCreate()} immediately observe the configured profile.</li>
 * </ul>
 */
@SuppressWarnings("unused")
public final class PhotosDeviceProfileEngine {

    public static final String PROFILE_AUTO = "auto";
    public static final String PROFILE_HYBRID_4K_AI = "hybrid_4k_ai";
    public static final String PROFILE_PIXEL_XL = "pixel_xl";
    public static final String PROFILE_PIXEL_5 = "pixel_5";
    public static final String PROFILE_PIXEL_9_PRO_XL = "pixel_9_pro_xl";
    public static final String PROFILE_PIXEL_10_PRO_XL = "pixel_10_pro_xl";
    public static final String PROFILE_STOCK = "stock";

    public static final int SLOT_MANUFACTURER = 0;
    public static final int SLOT_BRAND = 1;
    public static final int SLOT_MODEL = 2;
    public static final int SLOT_DEVICE = 3;
    public static final int SLOT_PRODUCT = 4;
    public static final int SLOT_FINGERPRINT = 5;
    public static final int SLOT_ID = 6;
    public static final int SLOT_TAGS = 7;
    public static final int SLOT_TYPE = 8;

    private static final String PHOTOS_PIXEL_PREFIX = "com.google.android.apps.photos.PIXEL_";
    private static final String FEATURE_PIXEL_PREFIX = "com.google.android.feature.PIXEL_";
    private static final String FEATURE_PIXEL_TABLET_PREFIX = "com.google.android.feature.PIXEL_TABLET_";
    private static final String FEATURE_PIXEL_FOLD_PREFIX = "com.google.android.feature.PIXEL_FOLD_";
    private static final String FEATURE_NEXUS_PRELOAD_UPPER = "com.google.android.apps.photos.NEXUS_PRELOAD";
    private static final String FEATURE_NEXUS_PRELOAD_LOWER = "com.google.android.apps.photos.nexus_preload";
    private static final String FEATURE_PIXEL_EXPERIENCE = "com.google.android.feature.PIXEL_EXPERIENCE";
    private static final String FEATURE_GOOGLE_BUILD = "com.google.android.feature.GOOGLE_BUILD";
    private static final String FEATURE_GOOGLE_EXPERIENCE = "com.google.android.feature.GOOGLE_EXPERIENCE";

    public enum CapabilityDecision {
        GRANT,
        SUPPRESS,
        DELEGATE_STOCK
    }

    public static final class ProfileSpec {
        public final String id;
        public final String buildHitKey;
        public final String labelEn;
        public final String labelVi;
        public final boolean passthrough;
        public final String manufacturer;
        public final String brand;
        public final String model;
        public final String device;
        public final String product;
        public final String fingerprint;
        public final String buildId;
        public final String tags;
        public final String type;
        public final int minPixelYear;
        public final int maxPixelYear;
        public final boolean legacyNexusPreload;
        public final boolean aiHybrid;
        public final List<String> advertisedFeatures;

        ProfileSpec(
                String id,
                String labelEn,
                String labelVi,
                boolean passthrough,
                String manufacturer,
                String brand,
                String model,
                String device,
                String product,
                String fingerprint,
                String buildId,
                String tags,
                String type,
                int minPixelYear,
                int maxPixelYear,
                boolean legacyNexusPreload,
                List<String> advertisedFeatures
        ) {
            this(id, labelEn, labelVi, passthrough, manufacturer, brand, model, device, product,
                    fingerprint, buildId, tags, type, minPixelYear, maxPixelYear, legacyNexusPreload,
                    false, advertisedFeatures);
        }

        ProfileSpec(
                String id,
                String labelEn,
                String labelVi,
                boolean passthrough,
                String manufacturer,
                String brand,
                String model,
                String device,
                String product,
                String fingerprint,
                String buildId,
                String tags,
                String type,
                int minPixelYear,
                int maxPixelYear,
                boolean legacyNexusPreload,
                boolean aiHybrid,
                List<String> advertisedFeatures
        ) {
            this.id = id;
            this.buildHitKey = "device_profile_build_" + id;
            this.labelEn = labelEn;
            this.labelVi = labelVi;
            this.passthrough = passthrough;
            this.manufacturer = manufacturer;
            this.brand = brand;
            this.model = model;
            this.device = device;
            this.product = product;
            this.fingerprint = fingerprint;
            this.buildId = buildId;
            this.tags = tags;
            this.type = type;
            this.minPixelYear = minPixelYear;
            this.maxPixelYear = maxPixelYear;
            this.legacyNexusPreload = legacyNexusPreload;
            this.aiHybrid = aiHybrid;
            this.advertisedFeatures = Collections.unmodifiableList(advertisedFeatures);
        }

        public String resolveField(int slot, String original) {
            if (passthrough) return original;
            switch (slot) {
                case SLOT_MANUFACTURER:
                    return manufacturer;
                case SLOT_BRAND:
                    return brand;
                case SLOT_MODEL:
                    return model;
                case SLOT_DEVICE:
                    return device;
                case SLOT_PRODUCT:
                    return product;
                case SLOT_FINGERPRINT:
                    return fingerprint;
                case SLOT_ID:
                    return buildId;
                case SLOT_TAGS:
                    return tags;
                case SLOT_TYPE:
                    return type;
                default:
                    return original;
            }
        }
    }

    private static final List<String> PIXEL_XL_4K_ADVERTISED_FEATURES = Collections.unmodifiableList(Arrays.asList(
            FEATURE_GOOGLE_BUILD,
            FEATURE_GOOGLE_EXPERIENCE,
            FEATURE_PIXEL_EXPERIENCE,
            FEATURE_NEXUS_PRELOAD_UPPER,
            FEATURE_NEXUS_PRELOAD_LOWER,
            "com.google.android.apps.photos.PIXEL_2016_PRELOAD"
    ));

    public static final ProfileSpec SPEC_AUTO_PIXEL_XL_4K = new ProfileSpec(
            PROFILE_AUTO,
            "Auto \u2014 Pixel XL 4K\nOriginal 4K Unlimited \u2022 Recommended",
            "T\u1ef1 \u0111\u1ed9ng \u2014 Pixel XL 4K\nG\u1ed1c 4K kh\u00f4ng gi\u1edbi h\u1ea1n \u2022 Khuy\u00ean d\u00f9ng",
            false,
            "Google",
            "google",
            "Pixel XL",
            "marlin",
            "marlin",
            "google/marlin/marlin:10/QP1A.191005.007.A3/5972272:user/release-keys",
            "QP1A.191005.007.A3",
            "release-keys",
            "user",
            2016,
            2016,
            true,
            PIXEL_XL_4K_ADVERTISED_FEATURES
    );

    /**
     * Single-app split-identity Hybrid engine:
     * <ul>
     *   <li>Backup / Upload / Storage / Offer / GMS / PackageManager see pure 2016 Pixel XL
     *       ({@code marlin} + {@code NEXUS_PRELOAD}, suppressing 2017..2099) for Unlimited 4K Original backup.</li>
     *   <li>Allowlisted AI Editor &amp; on-device ML callers receive Pixel 10 Pro XL ({@code mustang} /
     *       {@code PIXEL_2025}) without ever touching backup or storage eligibility.</li>
     * </ul>
     */
    public static final ProfileSpec SPEC_HYBRID_4K_AI = new ProfileSpec(
            PROFILE_HYBRID_4K_AI,
            "Hybrid \u2014 Pixel XL 4K + Pixel 10 AI\n4K Original Unlimited + Pixel 10 Pro XL AI (1 App)",
            "Hybrid \u2014 Pixel XL 4K + Pixel 10 AI\nSao l\u01b0u 4K g\u1ed1c + Full AI Pixel 10 Pro XL (1 App)",
            false,
            "Google",
            "google",
            "Pixel XL",
            "marlin",
            "marlin",
            "google/marlin/marlin:10/QP1A.191005.007.A3/5972272:user/release-keys",
            "QP1A.191005.007.A3",
            "release-keys",
            "user",
            2016,
            2016,
            true,
            true,
            PIXEL_XL_4K_ADVERTISED_FEATURES
    );

    public static final ProfileSpec SPEC_PIXEL_XL = new ProfileSpec(
            PROFILE_PIXEL_XL,
            "Pixel XL\nUnlimited 4K Original Quality backup",
            "Pixel XL\nSao l\u01b0u ch\u1ea5t l\u01b0\u1ee3ng g\u1ed1c 4K kh\u00f4ng gi\u1edbi h\u1ea1n",
            false,
            "Google",
            "google",
            "Pixel XL",
            "marlin",
            "marlin",
            "google/marlin/marlin:10/QP1A.191005.007.A3/5972272:user/release-keys",
            "QP1A.191005.007.A3",
            "release-keys",
            "user",
            2016,
            2016,
            true,
            PIXEL_XL_4K_ADVERTISED_FEATURES
    );

    public static final ProfileSpec SPEC_PIXEL_5 = new ProfileSpec(
            PROFILE_PIXEL_5,
            "Pixel 5\nUnlimited Storage Saver backup",
            "Pixel 5\nTi\u1ebft ki\u1ec7m dung l\u01b0\u1ee3ng kh\u00f4ng gi\u1edbi h\u1ea1n",
            false,
            "Google",
            "google",
            "Pixel 5",
            "redfin",
            "redfin",
            "google/redfin/redfin:14/UP1A.231105.001/10817346:user/release-keys",
            "UP1A.231105.001",
            "release-keys",
            "user",
            2017,
            2020,
            false,
            Arrays.asList(
                    FEATURE_GOOGLE_BUILD,
                    FEATURE_GOOGLE_EXPERIENCE,
                    FEATURE_PIXEL_EXPERIENCE,
                    "com.google.android.apps.photos.PIXEL_2017_PRELOAD",
                    "com.google.android.apps.photos.PIXEL_2018_PRELOAD",
                    "com.google.android.apps.photos.PIXEL_2019_PRELOAD",
                    "com.google.android.apps.photos.PIXEL_2019_MIDYEAR_PRELOAD",
                    "com.google.android.apps.photos.PIXEL_2020_EXPERIENCE",
                    "com.google.android.apps.photos.PIXEL_2020_MIDYEAR_EXPERIENCE",
                    "com.google.android.feature.PIXEL_2017_EXPERIENCE",
                    "com.google.android.feature.PIXEL_2018_EXPERIENCE",
                    "com.google.android.feature.PIXEL_2019_EXPERIENCE",
                    "com.google.android.feature.PIXEL_2019_MIDYEAR_EXPERIENCE",
                    "com.google.android.feature.PIXEL_2020_EXPERIENCE",
                    "com.google.android.feature.PIXEL_2020_MIDYEAR_EXPERIENCE"
            )
    );

    public static final ProfileSpec SPEC_PIXEL_9_PRO_XL = new ProfileSpec(
            PROFILE_PIXEL_9_PRO_XL,
            "Pixel 9 Pro XL\nModern Pixel Editor & AI features",
            "Pixel 9 Pro XL\nM\u1edf t\u00ednh n\u0103ng ch\u1ec9nh s\u1eeda & AI m\u1edbi",
            false,
            "Google",
            "google",
            "Pixel 9 Pro XL",
            "komodo",
            "komodo",
            "google/komodo/komodo:15/AP3A.241005.015/12366759:user/release-keys",
            "AP3A.241005.015",
            "release-keys",
            "user",
            2017,
            2024,
            false,
            Arrays.asList(
                    FEATURE_GOOGLE_BUILD,
                    FEATURE_GOOGLE_EXPERIENCE,
                    FEATURE_PIXEL_EXPERIENCE,
                    "com.google.android.apps.photos.PIXEL_2017_PRELOAD",
                    "com.google.android.apps.photos.PIXEL_2018_PRELOAD",
                    "com.google.android.apps.photos.PIXEL_2019_PRELOAD",
                    "com.google.android.apps.photos.PIXEL_2019_MIDYEAR_PRELOAD",
                    "com.google.android.apps.photos.PIXEL_2020_EXPERIENCE",
                    "com.google.android.apps.photos.PIXEL_2020_MIDYEAR_EXPERIENCE",
                    "com.google.android.apps.photos.PIXEL_2021_EXPERIENCE",
                    "com.google.android.apps.photos.PIXEL_2021_MIDYEAR_EXPERIENCE",
                    "com.google.android.apps.photos.PIXEL_2022_EXPERIENCE",
                    "com.google.android.apps.photos.PIXEL_2022_MIDYEAR_EXPERIENCE",
                    "com.google.android.apps.photos.PIXEL_2023_EXPERIENCE",
                    "com.google.android.apps.photos.PIXEL_2023_MIDYEAR_EXPERIENCE",
                    "com.google.android.apps.photos.PIXEL_2024_EXPERIENCE",
                    "com.google.android.apps.photos.PIXEL_2024_MIDYEAR_EXPERIENCE",
                    "com.google.android.feature.PIXEL_2017_EXPERIENCE",
                    "com.google.android.feature.PIXEL_2018_EXPERIENCE",
                    "com.google.android.feature.PIXEL_2019_EXPERIENCE",
                    "com.google.android.feature.PIXEL_2019_MIDYEAR_EXPERIENCE",
                    "com.google.android.feature.PIXEL_2020_EXPERIENCE",
                    "com.google.android.feature.PIXEL_2020_MIDYEAR_EXPERIENCE",
                    "com.google.android.feature.PIXEL_2021_EXPERIENCE",
                    "com.google.android.feature.PIXEL_2021_MIDYEAR_EXPERIENCE",
                    "com.google.android.feature.PIXEL_2022_EXPERIENCE",
                    "com.google.android.feature.PIXEL_2022_MIDYEAR_EXPERIENCE",
                    "com.google.android.feature.PIXEL_2023_EXPERIENCE",
                    "com.google.android.feature.PIXEL_2023_MIDYEAR_EXPERIENCE",
                    "com.google.android.feature.PIXEL_2024_EXPERIENCE",
                    "com.google.android.feature.PIXEL_2024_MIDYEAR_EXPERIENCE"
            )
    );

    public static final ProfileSpec SPEC_PIXEL_10_PRO_XL = new ProfileSpec(
            PROFILE_PIXEL_10_PRO_XL,
            "Pixel 10 Pro XL (Max AI Studio)\nAll 2025\u20132027 Pixel AI flags \u2022 Keep Backup OFF",
            "Pixel 10 Pro XL (X\u01b0\u1edfng AI T\u1ed1i T\u00e2n)\nFull c\u1edd Pixel AI 2025\u20132027 \u2022 T\u1eaft Sao l\u01b0u",
            false,
            "Google",
            "google",
            "Pixel 10 Pro XL",
            "mustang",
            "mustang",
            "google/mustang/mustang:16/BD3A.250721.001/13712650:user/release-keys",
            "BD3A.250721.001",
            "release-keys",
            "user",
            2017,
            2027,
            false,
            Arrays.asList(
                    FEATURE_GOOGLE_BUILD,
                    FEATURE_GOOGLE_EXPERIENCE,
                    FEATURE_PIXEL_EXPERIENCE,
                    "com.google.android.apps.photos.PIXEL_2017_PRELOAD",
                    "com.google.android.apps.photos.PIXEL_2018_PRELOAD",
                    "com.google.android.apps.photos.PIXEL_2019_PRELOAD",
                    "com.google.android.apps.photos.PIXEL_2019_MIDYEAR_PRELOAD",
                    "com.google.android.apps.photos.PIXEL_2020_EXPERIENCE",
                    "com.google.android.apps.photos.PIXEL_2020_MIDYEAR_EXPERIENCE",
                    "com.google.android.apps.photos.PIXEL_2021_EXPERIENCE",
                    "com.google.android.apps.photos.PIXEL_2021_MIDYEAR_EXPERIENCE",
                    "com.google.android.apps.photos.PIXEL_2022_EXPERIENCE",
                    "com.google.android.apps.photos.PIXEL_2022_MIDYEAR_EXPERIENCE",
                    "com.google.android.apps.photos.PIXEL_2023_EXPERIENCE",
                    "com.google.android.apps.photos.PIXEL_2023_MIDYEAR_EXPERIENCE",
                    "com.google.android.apps.photos.PIXEL_2024_EXPERIENCE",
                    "com.google.android.apps.photos.PIXEL_2024_MIDYEAR_EXPERIENCE",
                    "com.google.android.apps.photos.PIXEL_2025_EXPERIENCE",
                    "com.google.android.apps.photos.PIXEL_2025_MIDYEAR_EXPERIENCE",
                    "com.google.android.apps.photos.PIXEL_2026_EXPERIENCE",
                    "com.google.android.apps.photos.PIXEL_2026_MIDYEAR_EXPERIENCE",
                    "com.google.android.apps.photos.PIXEL_2027_EXPERIENCE",
                    "com.google.android.apps.photos.PIXEL_2027_MIDYEAR_EXPERIENCE",
                    "com.google.android.feature.PIXEL_2017_EXPERIENCE",
                    "com.google.android.feature.PIXEL_2018_EXPERIENCE",
                    "com.google.android.feature.PIXEL_2019_EXPERIENCE",
                    "com.google.android.feature.PIXEL_2019_MIDYEAR_EXPERIENCE",
                    "com.google.android.feature.PIXEL_2020_EXPERIENCE",
                    "com.google.android.feature.PIXEL_2020_MIDYEAR_EXPERIENCE",
                    "com.google.android.feature.PIXEL_2021_EXPERIENCE",
                    "com.google.android.feature.PIXEL_2021_MIDYEAR_EXPERIENCE",
                    "com.google.android.feature.PIXEL_2022_EXPERIENCE",
                    "com.google.android.feature.PIXEL_2022_MIDYEAR_EXPERIENCE",
                    "com.google.android.feature.PIXEL_2023_EXPERIENCE",
                    "com.google.android.feature.PIXEL_2023_MIDYEAR_EXPERIENCE",
                    "com.google.android.feature.PIXEL_2024_EXPERIENCE",
                    "com.google.android.feature.PIXEL_2024_MIDYEAR_EXPERIENCE",
                    "com.google.android.feature.PIXEL_2025_EXPERIENCE",
                    "com.google.android.feature.PIXEL_2025_MIDYEAR_EXPERIENCE",
                    "com.google.android.feature.PIXEL_2026_EXPERIENCE",
                    "com.google.android.feature.PIXEL_2026_MIDYEAR_EXPERIENCE",
                    "com.google.android.feature.PIXEL_2027_EXPERIENCE",
                    "com.google.android.feature.PIXEL_2027_MIDYEAR_EXPERIENCE"
            )
    );

    public static final ProfileSpec SPEC_STOCK = new ProfileSpec(
            PROFILE_STOCK,
            "Stock Device\nReal hardware \u2022 No Pixel spoofing",
            "Thi\u1ebft b\u1ecb g\u1ed1c\nD\u00f9ng th\u00f4ng s\u1ed1 m\u00e1y th\u1eadt \u2022 Kh\u00f4ng gi\u1ea3 l\u1eadp",
            true,
            "",
            "",
            "",
            "",
            "",
            "",
            "",
            "",
            "",
            0,
            0,
            false,
            Collections.<String>emptyList()
    );

    private static final AtomicLong BUILD_REWRITE_COUNT = new AtomicLong(0L);
    private static final AtomicLong FEATURE_GRANT_COUNT = new AtomicLong(0L);
    private static final AtomicLong FEATURE_SUPPRESS_COUNT = new AtomicLong(0L);
    private static final AtomicLong FEATURE_ARRAY_FILTER_COUNT = new AtomicLong(0L);
    private static final AtomicLong AI_HYBRID_GEN_UPGRADE_COUNT = new AtomicLong(0L);
    private static final AtomicLong AI_HYBRID_BUILD_COUNT = new AtomicLong(0L);

    /**
     * Wait-free hot-path cache for the active profile so thousands of {@code Build.*} and
     * {@code PackageManager.hasSystemFeature} calls never contend on {@code SharedPreferencesImpl} locks
     * or allocate strings during 120Hz scrolling and 4K photo/video backup.
     */
    private static volatile ProfileSpec cachedActiveSpec;
    private static volatile boolean cacheValid;
    private static volatile Class<?> cachedHybridAiEnumClass;
    private static volatile Object cachedHybridAiEnumValue;

    private PhotosDeviceProfileEngine() {
    }

    public static void invalidateCache() {
        cacheValid = false;
        cachedActiveSpec = null;
    }

    public static String normalizeProfileId(String raw) {
        if (raw == null) return PROFILE_AUTO;
        String norm = raw.trim().toLowerCase(Locale.ROOT);
        if (PROFILE_AUTO.equals(norm) || "auto_4k".equals(norm) || "pixel_xl_4k".equals(norm)) {
            return PROFILE_AUTO;
        }
        if (PROFILE_HYBRID_4K_AI.equals(norm) || "hybrid".equals(norm) || "4k_ai".equals(norm) || "pixel_xl_ai".equals(norm)) {
            return PROFILE_HYBRID_4K_AI;
        }
        if (PROFILE_PIXEL_XL.equals(norm) || "marlin".equals(norm)) {
            return PROFILE_PIXEL_XL;
        }
        if (PROFILE_PIXEL_5.equals(norm) || "redfin".equals(norm)) {
            return PROFILE_PIXEL_5;
        }
        if (PROFILE_PIXEL_9_PRO_XL.equals(norm) || "komodo".equals(norm)) {
            return PROFILE_PIXEL_9_PRO_XL;
        }
        if (PROFILE_PIXEL_10_PRO_XL.equals(norm) || "mustang".equals(norm) || "pixel_10".equals(norm) || "max_ai".equals(norm)) {
            return PROFILE_PIXEL_10_PRO_XL;
        }
        if (PROFILE_STOCK.equals(norm) || "off".equals(norm) || "none".equals(norm) || "disabled".equals(norm)) {
            return PROFILE_STOCK;
        }
        return PROFILE_AUTO;
    }

    public static ProfileSpec specForId(String rawId) {
        String id = normalizeProfileId(rawId);
        if (PROFILE_HYBRID_4K_AI.equals(id)) return SPEC_HYBRID_4K_AI;
        if (PROFILE_PIXEL_XL.equals(id)) return SPEC_PIXEL_XL;
        if (PROFILE_PIXEL_5.equals(id)) return SPEC_PIXEL_5;
        if (PROFILE_PIXEL_9_PRO_XL.equals(id)) return SPEC_PIXEL_9_PRO_XL;
        if (PROFILE_PIXEL_10_PRO_XL.equals(id)) return SPEC_PIXEL_10_PRO_XL;
        if (PROFILE_STOCK.equals(id)) return SPEC_STOCK;
        return SPEC_AUTO_PIXEL_XL_4K;
    }

    public static boolean isHybridAiEnabled() {
        ProfileSpec spec = activeSpecOrNull();
        return spec != null && spec.aiHybrid;
    }

    /**
     * Returns {@code true} when the active Pixel device profile grants Unlimited Google Photos backup
     * (Auto Pixel XL 4K, Hybrid 4K+AI, Pixel XL, or Pixel 5 Storage Saver).
     */
    public static boolean isUnlimitedBackupProfileActive() {
        ProfileSpec spec = activeSpecOrNull();
        if (spec == null || spec.passthrough) {
            return false;
        }
        return spec.legacyNexusPreload || PROFILE_PIXEL_5.equals(spec.id);
    }

    /**
     * AI-editor-only {@code android.os.Build} identity bridge:
     * in {@link #PROFILE_HYBRID_4K_AI}, presents Pixel 10 Pro XL ({@code mustang}) to allowlisted
     * Pixel Pro AI capability checks while keeping all backup/upload/storage classes on Pixel XL ({@code marlin}).
     */
    public static String resolveAiBuildIdentity(int slot, String original) {
        try {
            ProfileSpec spec = activeSpecOrNull();
            if (spec == null) {
                return original;
            }
            if (spec.aiHybrid) {
                String resolved = SPEC_PIXEL_10_PRO_XL.resolveField(slot, original);
                AI_HYBRID_BUILD_COUNT.incrementAndGet();
                PhotosHooks.recordHit("device_profile_hybrid_ai_build");
                return resolved;
            }
            return resolveBuildIdentity(slot, original);
        } catch (Throwable ignored) {
            return original;
        }
    }

    /**
     * Wait-free AI-editor-only PixelGeneration enum upgrader for {@link #PROFILE_HYBRID_4K_AI}:
     * upgrades allowlisted AI/ML callers from {@code PIXEL_2016} (kept for 4K Unlimited backup) to
     * {@code PIXEL_2025} (Pixel 10 Pro XL — satisfies {@code [PIXEL_2023..PIXEL_2026_MIDYEAR]},
     * {@code [PIXEL_2025..PIXEL_2027_MIDYEAR]}, exact {@code PIXEL_2025} Best Take / Pixel Pro checks,
     * {@code hasTensorPixelAi=true}, and {@code ordinal() >= threshold} ML gates).
     */
    public static Object resolveAiPixelGeneration(Object currentGen) {
        if (currentGen == null) return null;
        try {
            if (!isHybridAiEnabled() || !(currentGen instanceof Enum)) {
                return currentGen;
            }
            Class<?> enumClass = ((Enum<?>) currentGen).getDeclaringClass();
            Object target = cachedHybridAiEnumValue;
            if (target == null || cachedHybridAiEnumClass != enumClass) {
                target = pickHybridAiEnumConstant(enumClass, currentGen);
                cachedHybridAiEnumClass = enumClass;
                cachedHybridAiEnumValue = target;
            }
            if (target != null && target != currentGen) {
                AI_HYBRID_GEN_UPGRADE_COUNT.incrementAndGet();
                PhotosHooks.recordHit("device_profile_hybrid_ai_gen");
                return target;
            }
            return currentGen;
        } catch (Throwable ignored) {
            return currentGen;
        }
    }

    private static Object pickHybridAiEnumConstant(Class<?> enumClass, Object fallback) {
        Object[] constants = enumClass.getEnumConstants();
        if (constants == null || constants.length == 0) return fallback;
        Object exact2025 = null;
        Object bestModern = null;
        for (Object c : constants) {
            if (!(c instanceof Enum)) continue;
            String name = ((Enum<?>) c).name();
            if ("PIXEL_2025".equals(name)) {
                exact2025 = c;
                break;
            }
            if (name.startsWith("PIXEL_202") && !name.contains("MIDYEAR")) {
                bestModern = c;
            }
        }
        if (exact2025 != null) return exact2025;
        if (bestModern != null) return bestModern;
        return constants[constants.length - 1];
    }

    public static ProfileSpec activeSpecOrNull() {
        if (cacheValid) {
            return cachedActiveSpec;
        }
        return refreshActiveSpecCache();
    }

    private static ProfileSpec refreshActiveSpecCache() {
        PhotosSettings.ensureBuildMetadataRegistered();
        ProfileSpec resolved = null;
        if (PhotosSettings.isFeatureActive(PhotosPatchFeature.DEVICE_PROFILE_SPOOF)) {
            ProfileSpec spec = specForId(PhotosSettings.getDeviceProfile());
            if (!spec.passthrough) {
                resolved = spec;
            }
        }
        cachedActiveSpec = resolved;
        cacheValid = true;
        return resolved;
    }

    public static String resolveBuildIdentity(int slot, String original) {
        try {
            ProfileSpec spec = activeSpecOrNull();
            if (spec == null) {
                return original;
            }
            String resolved = spec.resolveField(slot, original);
            BUILD_REWRITE_COUNT.incrementAndGet();
            PhotosHooks.recordHit(spec.buildHitKey);
            return resolved;
        } catch (Throwable ignored) {
            return original;
        }
    }

    /**
     * Parses a 4-digit Pixel generation year (2016..2099) directly following {@code PIXEL_} in
     * {@code com.google.android.apps.photos.PIXEL_*} or {@code com.google.android.feature.PIXEL_*},
     * using zero heap allocations. Returns {@code -1} when not a generation-scoped Pixel feature.
     */
    public static int parsePixelGenerationYear(String featureName) {
        if (featureName == null) return -1;
        int offset;
        if (featureName.startsWith(PHOTOS_PIXEL_PREFIX)) {
            offset = PHOTOS_PIXEL_PREFIX.length();
        } else if (featureName.startsWith(FEATURE_PIXEL_PREFIX)) {
            offset = FEATURE_PIXEL_PREFIX.length();
        } else {
            return -1;
        }
        if (featureName.length() < offset + 4) return -1;
        char c0 = featureName.charAt(offset);
        char c1 = featureName.charAt(offset + 1);
        char c2 = featureName.charAt(offset + 2);
        char c3 = featureName.charAt(offset + 3);
        if (c0 != '2' || c1 != '0' || c2 < '0' || c2 > '9' || c3 < '0' || c3 > '9') {
            return -1;
        }
        if (featureName.length() > offset + 4 && featureName.charAt(offset + 4) != '_') {
            return -1;
        }
        int year = 2000 + (c2 - '0') * 10 + (c3 - '0');
        return year >= 2016 ? year : -1;
    }

    public static CapabilityDecision evaluateCapability(ProfileSpec spec, String featureName) {
        if (spec == null || spec.passthrough || featureName == null || featureName.isEmpty()) {
            return CapabilityDecision.DELEGATE_STOCK;
        }
        if (FEATURE_NEXUS_PRELOAD_UPPER.equals(featureName) || FEATURE_NEXUS_PRELOAD_LOWER.equals(featureName)) {
            return spec.legacyNexusPreload ? CapabilityDecision.GRANT : CapabilityDecision.SUPPRESS;
        }
        if (FEATURE_PIXEL_EXPERIENCE.equals(featureName)
                || FEATURE_GOOGLE_BUILD.equals(featureName)
                || FEATURE_GOOGLE_EXPERIENCE.equals(featureName)) {
            return CapabilityDecision.GRANT;
        }
        if (featureName.startsWith(FEATURE_PIXEL_TABLET_PREFIX)
                || featureName.startsWith(FEATURE_PIXEL_FOLD_PREFIX)) {
            return CapabilityDecision.SUPPRESS;
        }
        int year = parsePixelGenerationYear(featureName);
        if (year >= 2016) {
            return (year >= spec.minPixelYear && year <= spec.maxPixelYear)
                    ? CapabilityDecision.GRANT
                    : CapabilityDecision.SUPPRESS;
        }
        return CapabilityDecision.DELEGATE_STOCK;
    }

    public static boolean evaluateSystemFeature(PackageManager pm, String featureName) {
        try {
            ProfileSpec spec = activeSpecOrNull();
            if (spec != null && featureName != null) {
                CapabilityDecision decision = evaluateCapability(spec, featureName);
                if (decision == CapabilityDecision.GRANT) {
                    FEATURE_GRANT_COUNT.incrementAndGet();
                    PhotosHooks.recordHit("device_profile_feat_grant");
                    return true;
                }
                if (decision == CapabilityDecision.SUPPRESS) {
                    FEATURE_SUPPRESS_COUNT.incrementAndGet();
                    PhotosHooks.recordHit("device_profile_feat_suppress");
                    return false;
                }
            }
        } catch (Throwable ignored) {
        }
        return pm != null && featureName != null && pm.hasSystemFeature(featureName);
    }

    public static boolean evaluateSystemFeature(PackageManager pm, String featureName, int version) {
        try {
            ProfileSpec spec = activeSpecOrNull();
            if (spec != null && featureName != null) {
                CapabilityDecision decision = evaluateCapability(spec, featureName);
                if (decision == CapabilityDecision.GRANT) {
                    FEATURE_GRANT_COUNT.incrementAndGet();
                    PhotosHooks.recordHit("device_profile_feat_grant");
                    return true;
                }
                if (decision == CapabilityDecision.SUPPRESS) {
                    FEATURE_SUPPRESS_COUNT.incrementAndGet();
                    PhotosHooks.recordHit("device_profile_feat_suppress");
                    return false;
                }
            }
        } catch (Throwable ignored) {
        }
        return pm != null && featureName != null && pm.hasSystemFeature(featureName, version);
    }

    public static FeatureInfo[] filterAvailableSystemFeatures(PackageManager pm) {
        if (pm == null) return new FeatureInfo[0];
        FeatureInfo[] stock = pm.getSystemAvailableFeatures();
        try {
            ProfileSpec spec = activeSpecOrNull();
            if (spec == null) {
                return stock != null ? stock : new FeatureInfo[0];
            }
            FEATURE_ARRAY_FILTER_COUNT.incrementAndGet();
            PhotosHooks.recordHit("device_profile_feat_list");
            return filterFeatureArray(stock, spec);
        } catch (Throwable ignored) {
            return stock != null ? stock : new FeatureInfo[0];
        }
    }

    /**
     * Pure deterministic array filter for {@link PackageManager#getSystemAvailableFeatures()}:
     * drops any feature suppressed by [spec] and appends missing advertised features without duplicates.
     */
    public static FeatureInfo[] filterFeatureArray(FeatureInfo[] stock, ProfileSpec spec) {
        if (spec == null || spec.passthrough) {
            return stock != null ? stock : new FeatureInfo[0];
        }
        int baseLen = stock != null ? stock.length : 0;
        List<FeatureInfo> out = new ArrayList<>(baseLen + spec.advertisedFeatures.size());
        Set<String> seen = new HashSet<>();
        if (stock != null) {
            for (FeatureInfo fi : stock) {
                if (fi == null) continue;
                String name = fi.name;
                if (name != null) {
                    if (evaluateCapability(spec, name) == CapabilityDecision.SUPPRESS) {
                        continue;
                    }
                    seen.add(name);
                }
                out.add(fi);
            }
        }
        for (String adv : spec.advertisedFeatures) {
            if (seen.add(adv)) {
                FeatureInfo synthetic = new FeatureInfo();
                synthetic.name = adv;
                out.add(synthetic);
            }
        }
        return out.toArray(new FeatureInfo[0]);
    }

    public static long getBuildRewriteCount() {
        return BUILD_REWRITE_COUNT.get();
    }

    public static long getFeatureGrantCount() {
        return FEATURE_GRANT_COUNT.get();
    }

    public static long getFeatureSuppressCount() {
        return FEATURE_SUPPRESS_COUNT.get();
    }

    public static long getFeatureArrayFilterCount() {
        return FEATURE_ARRAY_FILTER_COUNT.get();
    }

    public static long getAiHybridGenUpgradeCount() {
        return AI_HYBRID_GEN_UPGRADE_COUNT.get();
    }

    public static long getAiHybridBuildCount() {
        return AI_HYBRID_BUILD_COUNT.get();
    }

    public static String formatShortBadge(boolean vi) {
        ProfileSpec spec = activeSpecOrNull();
        if (spec == null) {
            return vi ? "G\u1ed1c (T\u1eaft)" : "Stock (Off)";
        }
        if (PROFILE_HYBRID_4K_AI.equals(spec.id)) {
            return vi ? "Hybrid \u2022 4K G\u1ed1c + Pixel 10 AI" : "Hybrid \u2022 4K + Pixel 10 AI";
        }
        if (PROFILE_AUTO.equals(spec.id)) {
            return vi ? "T\u1ef1 \u0111\u1ed9ng \u2022 Pixel XL 4K" : "Auto \u2022 Pixel XL 4K";
        }
        if (PROFILE_PIXEL_XL.equals(spec.id)) {
            return vi ? "Pixel XL \u2022 4K g\u1ed1c" : "Pixel XL \u2022 4K Original";
        }
        if (PROFILE_PIXEL_5.equals(spec.id)) {
            return vi ? "Pixel 5 \u2022 Ti\u1ebft ki\u1ec7m" : "Pixel 5 \u2022 Saver";
        }
        if (PROFILE_PIXEL_9_PRO_XL.equals(spec.id)) {
            return "Pixel 9 Pro XL \u2022 AI";
        }
        if (PROFILE_PIXEL_10_PRO_XL.equals(spec.id)) {
            return "Pixel 10 Pro XL \u2022 Max AI";
        }
        return spec.id;
    }

    public static String formatDiagnosticLine() {
        ProfileSpec active = activeSpecOrNull();
        String tierNote = "";
        if (active != null) {
            if (active.aiHybrid) {
                tierNote = " \u00b7 4K Original + Pixel 10 AI";
            } else if (active.legacyNexusPreload) {
                tierNote = " \u00b7 4K Original";
            } else if (active.maxPixelYear >= 2025) {
                tierNote = " \u00b7 Max AI 2025-2027";
            }
        }
        String activeId = active != null
                ? active.id + " (" + active.model + "/" + active.device + tierNote + ")"
                : "stock/off";
        return "DeviceProfile: " + activeId
                + " | build=" + BUILD_REWRITE_COUNT.get()
                + " | grant=" + FEATURE_GRANT_COUNT.get()
                + " | suppress=" + FEATURE_SUPPRESS_COUNT.get()
                + " | aiGen=" + AI_HYBRID_GEN_UPGRADE_COUNT.get()
                + " | aiBuild=" + AI_HYBRID_BUILD_COUNT.get()
                + " | listFilter=" + FEATURE_ARRAY_FILTER_COUNT.get();
    }

    /**
     * X0R Exynos MediaCodec Guard: detects Samsung Exynos SoCs so video encoder / muxer
     * code paths retain authentic hardware identity and never crash on Pixel spoof profiles.
     */
    public static boolean isExynosHardware(String hardware, String board) {
        String h = hardware == null ? "" : hardware.toLowerCase(Locale.US);
        String b = board == null ? "" : board.toLowerCase(Locale.US);
        return h.contains("exynos") || h.startsWith("s5e") || h.contains("samsungexynos")
                || b.contains("exynos") || b.startsWith("universal") || b.startsWith("s5e");
    }

    public static boolean shouldKeepRealCodecIdentity(String hardware, String board, String callerClass) {
        if (!isExynosHardware(hardware, board) || callerClass == null) return false;
        String c = callerClass.toLowerCase(Locale.US);
        return c.contains("mediacodec") || c.contains("mediamuxer") || c.contains("videoeditor")
                || c.contains("transformer") || c.contains("exoplayer") || c.contains("encoder");
    }

    public static void resetForTesting() {
        invalidateCache();
        cachedHybridAiEnumClass = null;
        cachedHybridAiEnumValue = null;
        BUILD_REWRITE_COUNT.set(0L);
        FEATURE_GRANT_COUNT.set(0L);
        FEATURE_SUPPRESS_COUNT.set(0L);
        FEATURE_ARRAY_FILTER_COUNT.set(0L);
        AI_HYBRID_GEN_UPGRADE_COUNT.set(0L);
        AI_HYBRID_BUILD_COUNT.set(0L);
    }
}
