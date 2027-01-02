/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
// extensions/photos/src/main/java/app/zaxor/extension/photos/PhotosHooks.java
// Java / Android API 26+ / Runtime-toggleable bytecode hook entrypoints & live telemetry counters for Photos X0R

package app.zaxor.extension.photos;

import android.app.Activity;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.FeatureInfo;
import android.content.pm.PackageManager;
import android.content.res.AssetFileDescriptor;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.media.MediaPlayer;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.net.Uri;
import android.os.BatteryManager;
import android.os.Build;
import android.os.Bundle;
import android.os.SystemClock;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import app.zaxor.aurora.AuroraReflectCache;

import java.io.File;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.BooleanSupplier;

@SuppressWarnings("unused")
public final class PhotosHooks {

    private static final ConcurrentHashMap<String, AtomicInteger> HIT_COUNTS = new ConcurrentHashMap<>();

    /** Dynamic BooleanSupplier for Google Photos' debug.photos.disable_udon switch. */
    public static final BooleanSupplier MAGIC_EDITOR_OFF_SUPPLIER = new BooleanSupplier() {
        @Override
        public boolean getAsBoolean() {
            boolean hide = PhotosSettings.isFeatureActive(PhotosPatchFeature.HIDE_AI_TOOLS);
            if (hide) recordHit("hide_ai_magic_editor");
            return hide;
        }
    };

    /**
     * Android's share sheet can load more photos by itself after the sheet is open. Those come straight from
     * Photos with their location, so the row is switched off while shares are being cleaned.
     */
    public static final BooleanSupplier SHARE_CAROUSEL_OFF_SUPPLIER = () -> !cleansSharedPhotos();

    static boolean cleansSharedPhotos() {
        return PhotosSettings.isFeatureActive(PhotosPatchFeature.AUTO_SCRUB_EXIF_ON_SHARE)
                || (PhotosSettings.isFeatureActive(PhotosPatchFeature.QUICK_SHARE_PROFILES)
                && PhotosWave26SignatureEngine.requiresCleanCopy(PhotosSettings.getQuickShareProfile()));
    }

    /** Dynamic BooleanSupplier restoring classic Made-for-You Creations cards & raw downloads. */
    public static final BooleanSupplier RESTORE_MFY_CREATIONS_SUPPLIER = new BooleanSupplier() {
        @Override
        public boolean getAsBoolean() {
            boolean active = PhotosSettings.isFeatureActive(PhotosPatchFeature.RESTORE_MADE_FOR_YOU_CREATIONS);
            if (active) recordHit("restore_mfy_creations");
            return active;
        }
    };

    /** Dynamic BooleanSupplier enabling eager on-device AI & MDD model pre-fetching. */
    public static final BooleanSupplier PROACTIVE_AI_PREFETCH_ON_SUPPLIER = new BooleanSupplier() {
        @Override
        public boolean getAsBoolean() {
            boolean active = PhotosSettings.isFeatureActive(PhotosPatchFeature.PROACTIVE_AI_MODEL_PREFETCH);
            if (active) recordHit("proactive_ai_prefetch");
            return active;
        }
    };

    /** Dynamic BooleanSupplier suppressing MDD schedule delays & low-tier AI model deletion. */
    public static final BooleanSupplier PROACTIVE_AI_PREFETCH_OFF_SUPPLIER = new BooleanSupplier() {
        @Override
        public boolean getAsBoolean() {
            boolean active = PhotosSettings.isFeatureActive(PhotosPatchFeature.PROACTIVE_AI_MODEL_PREFETCH);
            if (active) {
                recordHit("proactive_ai_prefetch");
                return false;
            }
            return true;
        }
    };

    /** Dynamic BooleanSupplier enabling native Story typography & Memories carousel font flags. */
    public static final BooleanSupplier STORY_TYPOGRAPHY_ON_SUPPLIER = new BooleanSupplier() {
        @Override
        public boolean getAsBoolean() {
            boolean active = PhotosSettings.isFeatureActive(PhotosPatchFeature.FLOATING_DOCK_STORY_TYPOGRAPHY);
            if (active) recordHit("story_typography");
            return active;
        }
    };

    /** Dynamic BooleanSupplier unlocking Pro Video Boost, Spotlight HDRNet & Portrait Relighting flags. */
    public static final BooleanSupplier PRO_VIDEO_BOOST_SUPPLIER = new BooleanSupplier() {
        @Override
        public boolean getAsBoolean() {
            boolean active = PhotosSettings.isFeatureActive(PhotosPatchFeature.PRO_VIDEO_BOOST_RELIGHTING);
            if (active) recordHit("pro_video_boost");
            return active;
        }
    };

    /** Dynamic BooleanSupplier enabling on-device local face clustering & private/shared album face filters. */
    public static final BooleanSupplier LOCAL_FACE_CLUSTERING_SUPPLIER = new BooleanSupplier() {
        @Override
        public boolean getAsBoolean() {
            boolean active = PhotosSettings.isFeatureActive(PhotosPatchFeature.LOCAL_FACE_CLUSTERING_FILTERS);
            if (active) recordHit("local_face_clustering");
            return active;
        }
    };

    /** Dynamic BooleanSupplier enabling RAW retention, Locked Folder readiness & Memory slideshow settings. */
    public static final BooleanSupplier RAW_LOCKED_FOLDER_ON_SUPPLIER = new BooleanSupplier() {
        @Override
        public boolean getAsBoolean() {
            boolean active = PhotosSettings.isFeatureActive(PhotosPatchFeature.RAW_RETENTION_LOCKED_FOLDER_GUARD);
            if (active) recordHit("raw_locked_folder_guard");
            return active;
        }
    };

    /** Dynamic BooleanSupplier suppressing post-upload RAW deletion, skip-RAW & shortened Trash retention. */
    public static final BooleanSupplier RAW_LOCKED_FOLDER_OFF_SUPPLIER = new BooleanSupplier() {
        @Override
        public boolean getAsBoolean() {
            boolean active = PhotosSettings.isFeatureActive(PhotosPatchFeature.RAW_RETENTION_LOCKED_FOLDER_GUARD);
            if (active) {
                recordHit("raw_locked_folder_guard");
                return false;
            }
            return true;
        }
    };

    /** Dynamic BooleanSupplier enabling hidden Magic Editor (Udon) creative features when AI tools are visible. */
    public static final BooleanSupplier MAGIC_EDITOR_ON_SUPPLIER = new BooleanSupplier() {
        @Override
        public boolean getAsBoolean() {
            boolean allow = !PhotosSettings.isFeatureActive(PhotosPatchFeature.HIDE_AI_TOOLS)
                    && PhotosSettings.isLabEnabled(PhotosSettings.KEY_LAB_UDON_MAGIC);
            if (allow) recordHit("lab_udon");
            return allow;
        }
    };

    /** Dynamic BooleanSupplier enabling extended Ask Photos 1-Up/Stories/Agentic flows when AI tools are visible. */
    public static final BooleanSupplier LAB_ASK_EXT_SUPPLIER = new BooleanSupplier() {
        @Override
        public boolean getAsBoolean() {
            boolean allow = !PhotosSettings.isFeatureActive(PhotosPatchFeature.HIDE_AI_TOOLS)
                    && PhotosSettings.isLabEnabled(PhotosSettings.KEY_LAB_ASK_PHOTOS_EXT);
            if (allow) recordHit("lab_ask_ext");
            return allow;
        }
    };

    /** Dynamic BooleanSupplier for Best Take (fondue) flags when Pixel profile is active. */
    public static final BooleanSupplier LAB_FONDUE_KEPLER_SUPPLIER = new BooleanSupplier() {
        @Override
        public boolean getAsBoolean() {
            boolean active = PhotosSettings.isFeatureActive(PhotosPatchFeature.DEVICE_PROFILE_SPOOF)
                    && PhotosSettings.isLabEnabled(PhotosSettings.KEY_LAB_FONDUE_KEPLER);
            if (active) recordHit("lab_fondue_kepler");
            return active;
        }
    };

    /** Dynamic BooleanSupplier for Video Unblur, Audio Magic Eraser & Spotlight flags when Pixel profile is active. */
    public static final BooleanSupplier LAB_VIDEO_AUDIO_SUPPLIER = new BooleanSupplier() {
        @Override
        public boolean getAsBoolean() {
            boolean active = PhotosSettings.isFeatureActive(PhotosPatchFeature.DEVICE_PROFILE_SPOOF)
                    && PhotosSettings.isLabEnabled(PhotosSettings.KEY_LAB_VIDEO_AUDIO_AI);
            if (active) recordHit("lab_video_audio");
            return active;
        }
    };

    /** Dynamic BooleanSupplier for HDRify, Pro Tone, Blur & Bitmap quality flags when Pixel/Original profile is active. */
    public static final BooleanSupplier AVOID_RECOMPRESS_SUPPLIER = new BooleanSupplier() {
        @Override
        public boolean getAsBoolean() {
            boolean active = PhotosSettings.isFeatureActive(PhotosPatchFeature.DEVICE_PROFILE_SPOOF)
                    && PhotosSettings.isLabEnabled(PhotosSettings.KEY_LAB_HDR_PRO_TONE);
            if (active) recordHit("lab_hdr_pro");
            return active;
        }
    };

    /** Dynamic BooleanSupplier for Face Retouch & Smart Auto/Multi-Asset/Saliency Crop flags. */
    public static final BooleanSupplier LAB_FACE_RETOUCH_CROP_SUPPLIER = new BooleanSupplier() {
        @Override
        public boolean getAsBoolean() {
            boolean active = PhotosSettings.isFeatureActive(PhotosPatchFeature.DEVICE_PROFILE_SPOOF)
                    && PhotosSettings.isLabEnabled(PhotosSettings.KEY_LAB_FACE_RETOUCH_CROP);
            if (active) recordHit("lab_face_crop");
            return active;
        }
    };

    /** Dynamic BooleanSupplier for Pro Zoom, Video Boost, Skip 1080p Transcode & Audio Waveforms. */
    public static final BooleanSupplier LAB_VIDEO_PRO_BOOST_SUPPLIER = new BooleanSupplier() {
        @Override
        public boolean getAsBoolean() {
            boolean active = PhotosSettings.isFeatureActive(PhotosPatchFeature.DEVICE_PROFILE_SPOOF)
                    && PhotosSettings.isLabEnabled(PhotosSettings.KEY_LAB_VIDEO_PRO_BOOST);
            if (active) recordHit("lab_video_pro");
            return active;
        }
    };

    /** Dynamic BooleanSupplier for Adaptive Timeline Zoom, Double-Tap Zoom & Face Grouping UI. */
    public static final BooleanSupplier LAB_TIMELINE_FACE_UI_SUPPLIER = new BooleanSupplier() {
        @Override
        public boolean getAsBoolean() {
            boolean active = PhotosSettings.isFeatureActive(PhotosPatchFeature.DEVICE_PROFILE_SPOOF)
                    && PhotosSettings.isLabEnabled(PhotosSettings.KEY_LAB_TIMELINE_FACE_UI);
            if (active) recordHit("lab_timeline_face");
            return active;
        }
    };

    /** Dynamic BooleanSupplier suppressing server-side storage/G1 promo fetches when HIDE_STORAGE_PROMOS is active. */
    public static final BooleanSupplier HIDE_PROMOS_SUPPLIER = new BooleanSupplier() {
        @Override
        public boolean getAsBoolean() {
            boolean hide = PhotosSettings.isFeatureActive(PhotosPatchFeature.HIDE_STORAGE_PROMOS);
            if (hide) recordHit("hide_storage_promos_flag");
            return hide;
        }
    };

    /** Dynamic BooleanSupplier suppressing memory promo banners when HIDE_MEMORIES_NAGS is active. */
    public static final BooleanSupplier HIDE_MEMORIES_NAGS_SUPPLIER = new BooleanSupplier() {
        @Override
        public boolean getAsBoolean() {
            boolean hide = PhotosSettings.isFeatureActive(PhotosPatchFeature.HIDE_MEMORIES_NAGS);
            if (hide) recordHit("hide_memories_nags_flag");
            return hide;
        }
    };

    private static final String[] AI_PROMO_WORDS = {
            "ask_photos", "ellmann", "agent_chat", "gemini", "remix", "bluejay",
            "kefir", "soba", "looks", "mft", "my_fits", "outfit", "magic", "udon",
            "genai", "gen_ai", "help_me_edit", "aura_tab", "auratab", "veo",
            "nano_banana", "me_meme", "poptart"
    };

    private static final String[] PRINT_SHOP_WORDS = {
            "print", "photobook", "photo_book", "canvas", "wall_art", "retail_print", "mug", "store_promo"
    };

    private static final String[] MEMORY_NAG_WORDS = {
            "memory", "memories", "creation", "try_this", "cinematic", "collage_promo", "highlight_video"
    };

    private static final Set<String> TRACKING_PARAMS = Collections.unmodifiableSet(new HashSet<>(Arrays.asList(
            "utm_source", "utm_medium", "utm_campaign", "utm_term", "utm_content", "utm_id",
            "fbclid", "gclid", "dclid", "msclkid", "igsh", "igshid", "si", "ref_src",
            "_ga", "_gl", "mc_cid", "mc_eid", "hl_ref", "ved", "ei"
    )));

    private PhotosHooks() {
    }

    public static void recordHit(String key) {
        if (key == null) return;
        AtomicInteger c = HIT_COUNTS.get(key);
        if (c == null) {
            AtomicInteger created = new AtomicInteger(0);
            AtomicInteger prev = HIT_COUNTS.putIfAbsent(key, created);
            c = prev != null ? prev : created;
        }
        c.incrementAndGet();
    }

    public static int getHitCount(String key) {
        AtomicInteger c = HIT_COUNTS.get(key);
        return c != null ? c.get() : 0;
    }

    public static String formatHitSummary() {
        if (HIT_COUNTS.isEmpty()) return "none yet";
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<String, AtomicInteger> e : HIT_COUNTS.entrySet()) {
            if (sb.length() > 0) sb.append(", ");
            sb.append(e.getKey()).append('=').append(e.getValue().get());
        }
        return sb.toString();
    }

    // ---- Clean Feed, AI & Promos ----

    public static boolean shouldHideAiTools() {
        boolean active = PhotosSettings.isFeatureActive(PhotosPatchFeature.HIDE_AI_TOOLS);
        if (active) recordHit("hide_ai_tools");
        return active;
    }

    public static boolean shouldBlockCreateAiAction(Object action) {
        if (!PhotosSettings.isFeatureActive(PhotosPatchFeature.HIDE_AI_TOOLS)) return false;
        if (!(action instanceof Enum<?>)) return false;
        String name = ((Enum<?>) action).name();
        switch (name) {
            case "LAUNCH_PHOTO_REMIX":
            case "LAUNCH_VIDEO_REMIX":
            case "LAUNCH_PHOTO_TO_VIDEO":
            case "LAUNCH_MY_FITS":
            case "LAUNCH_OUTFIT_CREATION":
            case "LAUNCH_MOODS":
            case "LAUNCH_OSWALD":
                recordHit("hide_ai_create_action");
                return true;
            default:
                return false;
        }
    }

    public static List<Object> filterCreateTools(List<?> tools, String titleIdsCsv) {
        if (tools == null) return Collections.emptyList();
        if (!PhotosSettings.isFeatureActive(PhotosPatchFeature.HIDE_AI_TOOLS)
                || titleIdsCsv == null || titleIdsCsv.isEmpty()) {
            return new ArrayList<>(tools);
        }
        String[] parts = titleIdsCsv.split(",");
        int[] ids = new int[parts.length];
        int validCount = 0;
        for (String part : parts) {
            try {
                ids[validCount++] = Integer.parseInt(part.trim());
            } catch (NumberFormatException ignored) {
            }
        }
        List<Object> kept = new ArrayList<>(tools.size());
        for (Object tool : tools) {
            if (!hasAnyIntField(tool, ids, validCount)) {
                kept.add(tool);
            } else {
                recordHit("hide_ai_create_tool");
            }
        }
        return kept;
    }

    private static boolean hasAnyIntField(Object obj, int[] ids, int count) {
        return hasAnyIntFieldDepth(obj, ids, count, 0);
    }

    private static boolean hasAnyIntFieldDepth(Object obj, int[] ids, int count, int depth) {
        if (obj == null || count == 0 || depth > 1) return false;
        Class<?> cls = obj.getClass();
        String clsName = cls.getName();
        if (cls.isPrimitive() || cls.isArray() || cls.isEnum()
                || clsName.startsWith("java.")
                || clsName.startsWith("android.")) {
            return false;
        }
        for (Field f : cls.getDeclaredFields()) {
            if (Modifier.isStatic(f.getModifiers())) continue;
            try {
                Class<?> fType = f.getType();
                if (fType == int.class) {
                    f.setAccessible(true);
                    int val = f.getInt(obj);
                    for (int i = 0; i < count; i++) {
                        if (val == ids[i]) return true;
                    }
                } else if (depth == 0 && !fType.isPrimitive() && !fType.isArray() && !fType.isEnum()) {
                    String ftName = fType.getName();
                    if (!ftName.startsWith("java.") && !ftName.startsWith("android.")) {
                        f.setAccessible(true);
                        Object nested = f.get(obj);
                        if (nested != null && nested != obj && hasAnyIntFieldDepth(nested, ids, count, 1)) {
                            return true;
                        }
                    }
                }
            } catch (Throwable ignored) {
            }
        }
        return false;
    }

    /**
     * Unified runtime-toggleable promo filter for FeaturePromoManagerMixin.
     * Preserves privacy/legal notices and broken-state warnings (storage full / payment failed).
     */
    public static boolean shouldSuppressPromo(Object category, String id, Object surface) {
        String catName = category instanceof Enum<?> ? ((Enum<?>) category).name() : "";
        if ("URGENT_PRIVACY_LEGAL".equals(catName) || "BROKEN_STATE".equals(catName)) {
            return false;
        }
        String surfName = surface instanceof Enum<?> ? ((Enum<?>) surface).name() : "";
        String lowerId = id != null ? id.toLowerCase(Locale.ROOT) : "";

        // 1. AI & Gemini promos
        if (PhotosSettings.isFeatureActive(PhotosPatchFeature.HIDE_AI_TOOLS)) {
            if ("ASK_PHOTOS".equals(surfName) || "MY_FITS".equals(surfName)) {
                recordHit("hide_ai_promo");
                return true;
            }
            for (String w : AI_PROMO_WORDS) {
                if (lowerId.contains(w)) {
                    recordHit("hide_ai_promo");
                    return true;
                }
            }
        }

        // 2. Print & shop offers
        if (PhotosSettings.isFeatureActive(PhotosPatchFeature.HIDE_PRINT_SHOP_OFFERS)) {
            for (String w : PRINT_SHOP_WORDS) {
                if (lowerId.contains(w)) {
                    recordHit("hide_print_promo");
                    return true;
                }
            }
        }

        // 3. Google One & storage upsells
        if (PhotosSettings.isFeatureActive(PhotosPatchFeature.HIDE_STORAGE_PROMOS)) {
            if ("MONETIZATION".equals(catName)
                    || "BACKUP".equals(catName)
                    || "GNP_IN_APP".equals(catName)
                    || lowerId.contains("google_one")
                    || lowerId.contains("storage")
                    || lowerId.contains("winback")) {
                recordHit("hide_storage_promo");
                return true;
            }
        }

        // 4. Memories & Creations launch nags
        if (PhotosSettings.isFeatureActive(PhotosPatchFeature.HIDE_MEMORIES_NAGS)) {
            if ("GTM".equals(catName) || "FREE_FEATURES".equals(catName)) {
                recordHit("hide_memories_nag");
                return true;
            }
            for (String w : MEMORY_NAG_WORDS) {
                if (lowerId.contains(w)) {
                    recordHit("hide_memories_nag");
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * Returns {@code true} when the OneGoogle Bento account menu should display the native
     * "Unlimited storage" pill (colorful Google Cloud icon + {@code R.string.og_unlimited_storage_title},
     * zero progress bar and zero Google One upsell buttons) because an Unlimited Pixel backup profile is active.
     */
    public static boolean shouldShowUnlimitedStorageCard() {
        boolean show = PhotosDeviceProfileEngine.isUnlimitedBackupProfileActive();
        if (show) recordHit("show_unlimited_storage_card");
        return show;
    }

    public static boolean shouldHideStorageCard() {
        if (shouldShowUnlimitedStorageCard()) {
            return false;
        }
        boolean hide = PhotosSettings.isFeatureActive(PhotosPatchFeature.HIDE_STORAGE_PROMOS);
        if (hide) recordHit("hide_storage_card");
        return hide;
    }

    public static boolean shouldBlockTelemetry() {
        boolean active = PhotosSettings.isFeatureActive(PhotosPatchFeature.REMOVE_TELEMETRY);
        if (active) recordHit("block_telemetry");
        return active;
    }

    // ---- Camera, DCIM & Local Media ----

    public static boolean filterAskPhotosReady(boolean originalReady) {
        if (!originalReady) return false;
        return !shouldHideAiTools();
    }

    public static int filterAskPhotosState(int originalState) {
        return shouldHideAiTools() ? 1 : originalState;
    }

    public static List<?> filterCreateToolsDefault(List<?> items) {
        String csv = PhotosSettings.getBuildDefault("photos_create_ai_title_ids");
        return filterCreateTools(items, csv);
    }

    /**
     * Unified deterministic DCIM camera folder decision (eliminates collision between
     * ONLY_REAL_CAMERA_DCIM and ENABLE_DCIM_BACKUP_CONTROL):
     * Returns 1 for the real camera folder and 0 for every other folder (individual toggle) when any of the
     * DCIM features is active, else -1 (delegate to stock logic). Photos 8.4 uses this one answer both for the
     * backup switch and for the Camera row, so the real camera folder must never be answered with 0.
     */
    public static int cameraFolderDecision(String rawPath) {
        if (!shouldEnableDcimBackupControl()
                && !PhotosSettings.isFeatureActive(PhotosPatchFeature.FIX_DCIM_CLASSIFICATION)
                && !PhotosSettings.isFeatureActive(PhotosPatchFeature.ONLY_REAL_CAMERA_DCIM)) {
            return -1;
        }
        if (rawPath == null || rawPath.isEmpty()) return 0;
        String lower = rawPath.replace('\\', '/').toLowerCase(Locale.ROOT);
        if (lower.contains("/mars_files/")) {
            return 0;
        }
        boolean isRealCamera = lower.contains("/dcim/camera/")
                || lower.endsWith("/dcim/camera")
                || lower.equals("dcim/camera")
                || isChromeOsCameraVolume(lower);
        recordHit(isRealCamera ? "dcim_camera_match" : "dcim_non_camera_separated");
        return isRealCamera ? 1 : 0;
    }

    /** ChromeOS exposes the camera on its own volume, outside DCIM; stock counts it as Camera too. */
    private static boolean isChromeOsCameraVolume(String lowerPath) {
        String root = "/storage/0000000000000000000000000000cafef00d2019/camera";
        return lowerPath.equals(root) || lowerPath.startsWith(root + "/");
    }

    public static boolean shouldEnableDcimBackupControl() {
        boolean active = PhotosSettings.isFeatureActive(PhotosPatchFeature.ENABLE_DCIM_BACKUP_CONTROL);
        if (active) recordHit("dcim_backup_control");
        return active;
    }

    public static boolean shouldRelaxLocalMediaReadGuard() {
        boolean active = PhotosSettings.isFeatureActive(PhotosPatchFeature.INDEPENDENT_MEDIA_SCANNER);
        if (active) recordHit("independent_media_scanner");
        return active;
    }

    // ---- Smart Video Backup Cap & Timeline Folder Filter ----

    public static boolean shouldUploadPhotosOnly() {
        boolean active = PhotosSettings.isFeatureActive(PhotosPatchFeature.SMART_VIDEO_BACKUP_CAP)
                && PhotosSettings.getVideoBackupCapMb() == 0;
        if (active) recordHit("smart_video_backup_photos_only");
        return active;
    }

    private static volatile Class<?> cachedQueueItemClass;
    private static volatile String cachedQueueFieldSpec = "";
    private static volatile Field cachedQueueIsImageField;
    private static volatile Field cachedQueueSizeBytesField;
    private static volatile Field cachedQueueContentUriField;

    /**
     * Filters Google Photos' real BackupQueue {@code List<QueueItem>} batch before cloud upload:
     * enforces Power/Network defer (Charging-only, Battery floor, Anti-Roaming/Metered) and
     * Smart Video Backup Cap (Photos-Only or max video MB) while keeping all eligible photos intact.
     */
    public static List<?> filterBackupQueueList(List<?> items) {
        String spec = PhotosSettings.getBuildDefault("photos_backup_queue_item_fields");
        return filterBackupQueueListWithSpec(items, spec);
    }

    public static List<?> filterBackupQueueListWithSpec(List<?> items, String fieldSpec) {
        if (items == null || items.isEmpty()) return items;
        if (shouldDeferBackupByPowerOrNetwork()) {
            return Collections.emptyList();
        }
        boolean videoCapOn = PhotosSettings.isFeatureActive(PhotosPatchFeature.SMART_VIDEO_BACKUP_CAP);
        boolean graceWindowOn = PhotosSettings.isFeatureActive(PhotosPatchFeature.SMART_BACKUP_GRACE_WINDOW);
        if (!videoCapOn && !graceWindowOn) {
            return items;
        }
        int capMb = videoCapOn ? PhotosSettings.getVideoBackupCapMb() : -1;
        int graceMins = graceWindowOn ? PhotosSettings.getBackupGraceMinutes() : 0;
        if (capMb < 0 && graceMins <= 0) return items;
        if (fieldSpec == null || fieldSpec.isEmpty()) return items;

        String[] parts = fieldSpec.split("\\|", -1);
        if (parts.length < 3 || parts[0].isEmpty() || parts[1].isEmpty() || parts[2].isEmpty()) {
            return items;
        }

        long limitBytes = capMb >= 0 ? capMb * 1024L * 1024L : Long.MAX_VALUE;
        long nowMs = System.currentTimeMillis();
        Context appCtx = PhotosSettings.getAppContext();
        ArrayList<Object> kept = null;

        for (int i = 0; i < items.size(); i++) {
            Object item = items.get(i);
            boolean skip = false;
            if (item != null) {
                try {
                    Class<?> cls = item.getClass();
                    if (cachedQueueItemClass != cls || !fieldSpec.equals(cachedQueueFieldSpec)) {
                        cachedQueueIsImageField = AuroraReflectCache.findField(cls, parts[0]);
                        cachedQueueSizeBytesField = AuroraReflectCache.findField(cls, parts[1]);
                        cachedQueueContentUriField = AuroraReflectCache.findField(cls, parts[2]);
                        cachedQueueFieldSpec = fieldSpec;
                        cachedQueueItemClass = cls;
                    }
                    if (graceMins > 0 && appCtx != null && cachedQueueContentUriField != null) {
                        Object rawUri = cachedQueueContentUriField.get(item);
                        if (rawUri instanceof Uri) {
                            long modMs = queryContentUriModifiedMillis(appCtx, (Uri) rawUri);
                            if (PhotosWave26SignatureEngine.shouldDeferByGraceWindow(modMs, nowMs, graceMins)) {
                                recordHit("smart_backup_grace_defer");
                                skip = true;
                            }
                        }
                    }
                    Field fImg = cachedQueueIsImageField;
                    if (!skip && capMb >= 0 && fImg != null) {
                        boolean isImage = fImg.getBoolean(item);
                        if (!isImage) {
                            if (capMb == 0) {
                                recordHit("smart_video_backup_skip_all");
                                skip = true;
                            } else {
                                long sizeBytes = -1L;
                                Field fSize = cachedQueueSizeBytesField;
                                if (fSize != null) {
                                    sizeBytes = fSize.getLong(item);
                                }
                                if (sizeBytes <= 0L && appCtx != null && cachedQueueContentUriField != null) {
                                    Object rawUri = cachedQueueContentUriField.get(item);
                                    if (rawUri instanceof Uri) {
                                        sizeBytes = queryContentUriLength(appCtx, (Uri) rawUri);
                                    }
                                }
                                if (sizeBytes > limitBytes) {
                                    recordHit("smart_video_backup_skip_oversize");
                                    skip = true;
                                }
                            }
                        }
                    }
                } catch (Throwable ignored) {
                }
            }
            if (skip) {
                if (kept == null) {
                    kept = new ArrayList<>(items.size());
                    for (int k = 0; k < i; k++) {
                        kept.add(items.get(k));
                    }
                }
            } else if (kept != null) {
                kept.add(item);
            }
        }
        return kept != null ? kept : items;
    }

    private static long queryContentUriLength(Context ctx, Uri uri) {
        if (ctx == null || uri == null) return -1L;
        AssetFileDescriptor afd = null;
        try {
            afd = ctx.getContentResolver().openAssetFileDescriptor(uri, "r");
            if (afd != null) {
                long len = afd.getLength();
                if (len > 0L) return len;
            }
        } catch (Throwable ignored) {
        } finally {
            if (afd != null) {
                try {
                    afd.close();
                } catch (Throwable ignored) {
                }
            }
        }
        return -1L;
    }

    public static boolean shouldSkipVideoBackup(String mimeOrPath) {
        return shouldSkipVideoBackupWithSize(mimeOrPath, -1L);
    }

    public static boolean shouldSkipVideoBackupWithSize(String mimeOrPath, long knownSizeBytes) {
        if (shouldDeferBackupByPowerOrNetwork()) {
            return true;
        }
        if (!PhotosSettings.isFeatureActive(PhotosPatchFeature.SMART_VIDEO_BACKUP_CAP)) {
            return false;
        }
        int capMb = PhotosSettings.getVideoBackupCapMb();
        if (capMb < 0) return false; // unlimited (up to 10 GiB)
        if (!isVideoMimeOrPath(mimeOrPath)) {
            return false;
        }
        if (capMb == 0) {
            recordHit("smart_video_backup_skip_all");
            return true;
        }
        long size = knownSizeBytes;
        if (size < 0L && mimeOrPath != null && mimeOrPath.startsWith("/")) {
            try {
                File f = new File(mimeOrPath);
                if (f.isFile()) size = f.length();
            } catch (Throwable ignored) {
            }
        }
        long limitBytes = capMb * 1024L * 1024L;
        if (size > limitBytes) {
            recordHit("smart_video_backup_skip_oversize");
            return true;
        }
        return false;
    }

    public static boolean isVideoMimeOrPath(String mimeOrPath) {
        if (mimeOrPath == null || mimeOrPath.isEmpty()) return false;
        String lower = mimeOrPath.toLowerCase(Locale.ROOT);
        return lower.startsWith("video/")
                || lower.endsWith(".mp4")
                || lower.endsWith(".mkv")
                || lower.endsWith(".mov")
                || lower.endsWith(".webm")
                || lower.endsWith(".3gp")
                || lower.endsWith(".avi");
    }

    // ---- Smart Charging-Only, Battery Floor & Anti-Roaming Backup Guard (#11) ----

    /**
     * Pure deterministic evaluator for the Power &amp; Network Backup Gate.
     *
     * @return {@code null} when upload is permitted, or a machine-readable defer reason
     * ({@code "not_charging"}, {@code "low_battery"}, {@code "roaming"}, {@code "metered"}).
     */
    public static String evaluateBackupPowerNetworkGate(
            boolean featureActive,
            boolean chargingOnly,
            int minBatteryPct,
            boolean blockMeteredOrRoaming,
            boolean isCharging,
            int batteryPct,
            boolean isMetered,
            boolean isRoaming
    ) {
        if (!featureActive) return null;
        if (chargingOnly && !isCharging) {
            return "not_charging";
        }
        if (!isCharging && minBatteryPct > 0 && batteryPct >= 0 && batteryPct < minBatteryPct) {
            return "low_battery";
        }
        if (blockMeteredOrRoaming) {
            if (isRoaming) return "roaming";
            if (isMetered) return "metered";
        }
        return null;
    }

    public static String probeCurrentPowerNetworkDeferReason(Context ctx) {
        if (!PhotosSettings.isFeatureActive(PhotosPatchFeature.SMART_POWER_NETWORK_BACKUP)) {
            return null;
        }
        boolean isCharging = false;
        int batteryPct = -1;
        boolean isMetered = false;
        boolean isRoaming = false;
        if (ctx != null) {
            try {
                Intent bat = ctx.registerReceiver(null, new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
                if (bat != null) {
                    int plugged = bat.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0);
                    int status = bat.getIntExtra(BatteryManager.EXTRA_STATUS, -1);
                    isCharging = plugged != 0
                            || status == BatteryManager.BATTERY_STATUS_CHARGING
                            || status == BatteryManager.BATTERY_STATUS_FULL;
                    int lvl = bat.getIntExtra(BatteryManager.EXTRA_LEVEL, -1);
                    int scale = bat.getIntExtra(BatteryManager.EXTRA_SCALE, 100);
                    if (lvl >= 0 && scale > 0) {
                        batteryPct = Math.round((lvl * 100f) / scale);
                    }
                }
            } catch (Throwable ignored) {
            }
            try {
                ConnectivityManager cm = (ConnectivityManager) ctx.getSystemService(Context.CONNECTIVITY_SERVICE);
                if (cm != null) {
                    Network activeNet = cm.getActiveNetwork();
                    NetworkCapabilities caps = activeNet != null ? cm.getNetworkCapabilities(activeNet) : null;
                    if (caps != null) {
                        isMetered = !caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_NOT_METERED);
                        if (Build.VERSION.SDK_INT >= 28) {
                            isRoaming = Api28NetworkRoaming.isRoaming(caps);
                        }
                    } else {
                        isMetered = cm.isActiveNetworkMetered();
                    }
                }
            } catch (Throwable ignored) {
            }
        }
        return evaluateBackupPowerNetworkGate(
                true,
                PhotosSettings.isBackupChargingOnly(),
                PhotosSettings.getBackupMinBatteryPct(),
                PhotosSettings.isBackupBlockMeteredOrRoaming(),
                isCharging,
                batteryPct,
                isMetered,
                isRoaming
        );
    }

    public static boolean shouldDeferBackupByPowerOrNetwork() {
        String reason = probeCurrentPowerNetworkDeferReason(PhotosSettings.getAppContext());
        if (reason != null) {
            recordHit("backup_defer_" + reason);
            return true;
        }
        return false;
    }

    private static final class Api28NetworkRoaming {
        static boolean isRoaming(NetworkCapabilities caps) {
            return caps != null && !caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_NOT_ROAMING);
        }
    }

    // ---- Clone / MicroG Safe Typeface Fallback Guard (#4) ----

    public static Typeface safeFallbackTypeface(Typeface candidate) {
        if (candidate != null) return candidate;
        recordHit("clone_font_fallback");
        return Typeface.DEFAULT;
    }

    // ---- Media3 / ExoPlayer & MediaPlayer Video Speed, Loop & Grid Autoplay Hooks ----

    public static boolean onExoSetPlayWhenReady(Object player, boolean playWhenReady) {
        return PhotosVideoPlaybackController.onExoSetPlayWhenReady(player, playWhenReady);
    }

    public static void onMediaPlayerStart(MediaPlayer mp) {
        PhotosVideoPlaybackController.onMediaPlayerStart(mp);
    }

    public static boolean shouldShowFolderInTimeline(String folderPathOrBucket) {
        return PhotosTimelineFilter.shouldShowFolder(folderPathOrBucket);
    }

    public static String rewriteTimelineSql(String sql) {
        return PhotosTimelineFilter.rewriteTimelineSql(sql);
    }

    // ---- Pixel Device Profile & Capability Matrix ----

    public static String resolveDeviceManufacturer(String original) {
        return PhotosDeviceProfileEngine.resolveBuildIdentity(PhotosDeviceProfileEngine.SLOT_MANUFACTURER, original);
    }

    public static String resolveDeviceBrand(String original) {
        return PhotosDeviceProfileEngine.resolveBuildIdentity(PhotosDeviceProfileEngine.SLOT_BRAND, original);
    }

    public static String resolveDeviceModel(String original) {
        return PhotosDeviceProfileEngine.resolveBuildIdentity(PhotosDeviceProfileEngine.SLOT_MODEL, original);
    }

    public static String resolveDeviceCodename(String original) {
        return PhotosDeviceProfileEngine.resolveBuildIdentity(PhotosDeviceProfileEngine.SLOT_DEVICE, original);
    }

    public static String resolveDeviceProduct(String original) {
        return PhotosDeviceProfileEngine.resolveBuildIdentity(PhotosDeviceProfileEngine.SLOT_PRODUCT, original);
    }

    public static String resolveDeviceFingerprint(String original) {
        return PhotosDeviceProfileEngine.resolveBuildIdentity(PhotosDeviceProfileEngine.SLOT_FINGERPRINT, original);
    }

    public static String resolveDeviceBuildId(String original) {
        return PhotosDeviceProfileEngine.resolveBuildIdentity(PhotosDeviceProfileEngine.SLOT_ID, original);
    }

    public static String resolveDeviceBuildTags(String original) {
        return PhotosDeviceProfileEngine.resolveBuildIdentity(PhotosDeviceProfileEngine.SLOT_TAGS, original);
    }

    public static String resolveDeviceBuildType(String original) {
        return PhotosDeviceProfileEngine.resolveBuildIdentity(PhotosDeviceProfileEngine.SLOT_TYPE, original);
    }

    public static String resolveAiDeviceModel(String original) {
        return PhotosDeviceProfileEngine.resolveAiBuildIdentity(PhotosDeviceProfileEngine.SLOT_MODEL, original);
    }

    public static String resolveAiDeviceCodename(String original) {
        return PhotosDeviceProfileEngine.resolveAiBuildIdentity(PhotosDeviceProfileEngine.SLOT_DEVICE, original);
    }

    public static Object resolveAiPixelGeneration(Object currentGen) {
        return PhotosDeviceProfileEngine.resolveAiPixelGeneration(currentGen);
    }

    public static boolean evaluateSystemFeature(PackageManager pm, String featureName) {
        return PhotosDeviceProfileEngine.evaluateSystemFeature(pm, featureName);
    }

    public static boolean evaluateSystemFeature(PackageManager pm, String featureName, int version) {
        return PhotosDeviceProfileEngine.evaluateSystemFeature(pm, featureName, version);
    }

    public static FeatureInfo[] filterAvailableSystemFeatures(PackageManager pm) {
        return PhotosDeviceProfileEngine.filterAvailableSystemFeatures(pm);
    }

    public static boolean shouldFixSelectedAccount() {
        boolean active = PhotosSettings.isFeatureActive(PhotosPatchFeature.FIX_SELECTED_ACCOUNT);
        if (active) recordHit("fix_selected_account");
        return active;
    }

    /** Null sends Photos to its own cropper, the fallback it already has for a missing system cropper. */
    public static Intent cropAndSetWallpaperIntent(android.app.WallpaperManager manager, Uri uri) {
        try {
            return manager.getCropAndSetWallpaperIntent(uri);
        } catch (RuntimeException rejected) {
            if (!PhotosSettings.isFeatureActive(PhotosPatchFeature.FIX_SET_WALLPAPER_CRASH)) throw rejected;
            recordHit("fix_set_wallpaper_crash");
            PhotosLogger.warn("System wallpaper cropper rejected the picture", rejected);
            return null;
        }
    }

    /**
     * Photos starts its wallpaper screen by a fixed class name. Clones and trimmed installs may not have it, and
     * the start then closes the app. The picture is offered to any other wallpaper app instead.
     */
    public static void startSetWallpaper(Context context, Intent intent) {
        try {
            context.startActivity(intent);
        } catch (android.content.ActivityNotFoundException | SecurityException missing) {
            if (!PhotosSettings.isFeatureActive(PhotosPatchFeature.FIX_SET_WALLPAPER_CRASH)) throw missing;
            recordHit("fix_set_wallpaper_crash");
            PhotosLogger.warn("Wallpaper screen could not be started", missing);
            Intent open = new Intent(intent).setComponent(null);
            // This token proves the caller is Photos itself, so it must not reach another app.
            open.removeExtra("com.google.android.apps.photos.uri.callerpermission.EXTRA_SELF_CALLER_TOKEN");
            try {
                context.startActivity(open);
            } catch (android.content.ActivityNotFoundException | SecurityException none) {
                android.widget.Toast.makeText(context, PhotosI18n.t("No app can set this wallpaper",
                        "Không có ứng dụng nào đặt được hình nền này"), android.widget.Toast.LENGTH_LONG).show();
            }
        }
    }

    /**
     * Asks Android to run the backup job ahead of ordinary background jobs. Photos only does this when a server
     * switch allows it. The network and charging rules already set on the job stay as they are.
     */
    public static void raiseBackupJobPriority(android.app.job.JobInfo.Builder job) {
        if (android.os.Build.VERSION.SDK_INT < 33 || !PhotosSettings.isFeatureActive(PhotosPatchFeature.PRIORITY_BACKUP_JOB)) return;
        job.setPriority(android.app.job.JobInfo.PRIORITY_HIGH);
        recordHit("priority_backup_job");
    }

    /** Android rejects a job notification whose channel does not exist, and that closes the app. */
    public static void setBackupJobNotification(android.app.job.JobService service, android.app.job.JobParameters job,
            int id, android.app.Notification notification, int endPolicy) {
        if (PhotosSettings.isFeatureActive(PhotosPatchFeature.FIX_BACKUP_NOTIFICATION_CRASH)) {
            try {
                ensureNotificationChannel(service, notification.getChannelId());
            } catch (RuntimeException failed) {
                PhotosLogger.warn("Backup notification channel could not be created", failed);
            }
        }
        service.setNotification(job, id, notification, endPolicy);
    }

    /** Low importance matches the channel Photos makes; Photos replaces the name and group on its own start-up pass. */
    static void ensureNotificationChannel(Context context, String channelId) {
        android.app.NotificationManager manager = context.getSystemService(android.app.NotificationManager.class);
        if (channelId == null || manager == null || manager.getNotificationChannel(channelId) != null) return;
        android.app.NotificationChannel channel = new android.app.NotificationChannel(channelId,
                context.getApplicationInfo().loadLabel(context.getPackageManager()),
                android.app.NotificationManager.IMPORTANCE_LOW);
        channel.setShowBadge(false);
        manager.createNotificationChannel(channel);
        recordHit("fix_backup_notification_crash");
    }

    /** -1 tells the dispatcher to drop this request because another prompt is still open. */
    public static int pendingPermissionCount(int pending) {
        if (pending <= 0 || !PhotosSettings.isFeatureActive(PhotosPatchFeature.FIX_PERMISSION_OVERLAP_CRASH)) {
            return pending;
        }
        // shortcut: the second request is dropped, queue it if a screen turns out to depend on its result.
        recordHit("fix_permission_overlap_crash");
        return -1;
    }

    public static boolean shouldDisablePlayAutoUpdates() {
        boolean active = PhotosSettings.isFeatureActive(PhotosPatchFeature.DISABLE_PLAY_AUTO_UPDATES);
        if (active) recordHit("disable_play_updates");
        return active;
    }

    public static void registerCompiledModelFlag(String flagId, String base64Payload) {
        PhotosMicroGMddBridge.registerCompiledFlagDefault(flagId, base64Payload);
    }

    public static Map<String, String> augmentMicrogPhenotypeMap(Uri uri, Map<String, String> flags) {
        return PhotosMicroGMddBridge.augmentPhenotypeFlagMap(uri, flags);
    }

    // ---- Clean Share Pipeline (Auto-Scrub EXIF/GPS + Share Link Sanitizer) ----

    public static void sanitizeOutgoingIntent(Intent intent) {
        if (intent == null) {
            return;
        }
        Context ctx = PhotosSettings.getAppContext();
        boolean profileScrub = PhotosSettings.isFeatureActive(PhotosPatchFeature.QUICK_SHARE_PROFILES)
                && PhotosWave26SignatureEngine.requiresCleanCopy(PhotosSettings.getQuickShareProfile());
        if (PhotosSettings.isFeatureActive(PhotosPatchFeature.AUTO_SCRUB_EXIF_ON_SHARE) || profileScrub) {
            if (PhotosCleanShareProvider.scrubShareIntentStreams(ctx, intent) && profileScrub) {
                recordHit("quick_share_profile_applied");
            }
        }
        if (!profileScrub && !PhotosSettings.isFeatureActive(PhotosPatchFeature.SANITIZE_SHARED_LINKS)) {
            return;
        }
        try {
            String action = intent.getAction();
            if (!Intent.ACTION_SEND.equals(action)
                    && !Intent.ACTION_SEND_MULTIPLE.equals(action)
                    && !Intent.ACTION_VIEW.equals(action)) {
                return;
            }
            CharSequence extraText = intent.getCharSequenceExtra(Intent.EXTRA_TEXT);
            if (extraText != null) {
                String orig = extraText.toString();
                String cleaned = sanitizeTextUrls(orig);
                if (!cleaned.equals(orig)) {
                    intent.putExtra(Intent.EXTRA_TEXT, cleaned);
                    recordHit("sanitize_shared_link");
                }
            }
            Uri data = intent.getData();
            if (data != null && ("http".equalsIgnoreCase(data.getScheme()) || "https".equalsIgnoreCase(data.getScheme()))) {
                String origUrl = data.toString();
                String cleanedUrl = sanitizeSingleUrl(origUrl);
                if (!cleanedUrl.equals(origUrl)) {
                    String mimeType = intent.getType();
                    if (mimeType != null) {
                        intent.setDataAndType(Uri.parse(cleanedUrl), mimeType);
                    } else {
                        intent.setData(Uri.parse(cleanedUrl));
                    }
                    recordHit("sanitize_shared_link");
                }
            }
        } catch (Throwable e) {
            PhotosLogger.warn("Share intent sanitize skipped", e);
        }
    }

    public static String sanitizeTextUrls(String text) {
        if (text == null || text.isEmpty()) return "";
        String lower = text.toLowerCase(Locale.ROOT);
        if (!lower.contains("http://") && !lower.contains("https://")) {
            return text;
        }
        StringBuilder out = new StringBuilder(text.length());
        int i = 0;
        int n = text.length();
        while (i < n) {
            int httpIdx = lower.indexOf("http://", i);
            int httpsIdx = lower.indexOf("https://", i);
            int start;
            if (httpIdx < 0) start = httpsIdx;
            else if (httpsIdx < 0) start = httpIdx;
            else start = Math.min(httpIdx, httpsIdx);
            if (start < 0) {
                out.append(text, i, n);
                break;
            }
            out.append(text, i, start);
            int end = start;
            while (end < n && !Character.isWhitespace(text.charAt(end))) {
                end++;
            }
            int urlEnd = end;
            while (urlEnd > start && isTrailingUrlPunctuation(text.charAt(urlEnd - 1))) {
                urlEnd--;
            }
            String token = text.substring(start, urlEnd);
            out.append(sanitizeSingleUrl(token));
            if (urlEnd < end) {
                out.append(text, urlEnd, end);
            }
            i = end;
        }
        return out.toString();
    }

    private static boolean isTrailingUrlPunctuation(char c) {
        return c == '.' || c == ',' || c == ';' || c == '!' || c == '?'
                || c == ')' || c == ']' || c == '}' || c == '>' || c == '"' || c == '\'';
    }

    public static void onFloatingTabBarLaidOut(ViewGroup tabBar) {
        if (tabBar == null || !PhotosSettings.isFeatureActive(PhotosPatchFeature.FLOATING_DOCK_STORY_TYPOGRAPHY)) {
            return;
        }
        try {
            String style = PhotosSettings.getDockStyle();
            if ("stock".equals(style)) return;
            float density = tabBar.getResources().getDisplayMetrics().density;
            if ("pill".equals(style)) {
                GradientDrawable pill = new GradientDrawable();
                pill.setCornerRadius(28f * density);
                pill.setColor(Color.argb(232, 20, 22, 28));
                pill.setStroke(Math.max(1, (int) density), Color.argb(46, 255, 255, 255));
                tabBar.setBackground(pill);
                tabBar.setElevation(10f * density);
                int padH = (int) (10f * density);
                int padV = (int) (4f * density);
                tabBar.setPadding(padH, padV, padH, padV);
            } else if ("compact".equals(style)) {
                int padV = (int) (2f * density);
                tabBar.setPadding(tabBar.getPaddingLeft(), padV, tabBar.getPaddingRight(), padV);
            } else if ("icon_only".equals(style)) {
                hideDockTextLabels(tabBar, 0);
            }
            recordHit("floating_dock_styled");
        } catch (Throwable t) {
            PhotosLogger.warn("FloatingTabBar styling skipped", t);
        }
    }

    private static void hideDockTextLabels(View view, int depth) {
        if (view == null || depth > 5) return;
        String resName = "";
        int id = view.getId();
        if (id != View.NO_ID && id != 0) {
            try {
                resName = view.getResources().getResourceEntryName(id);
            } catch (Throwable ignored) {}
        }
        CharSequence cd = view.getContentDescription();
        if (PhotosWindowController.isProtectedGridZoomPillCandidate(
                resName, cd != null ? cd.toString() : null, view.getClass().getName())) {
            return;
        }
        if (view instanceof TextView) {
            CharSequence txt = ((TextView) view).getText();
            if (PhotosWindowController.isProtectedGridZoomPillCandidate(
                    resName, txt != null ? txt.toString() : null, view.getClass().getName())) {
                return;
            }
            view.setVisibility(View.GONE);
            return;
        }
        if (view instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) view;
            for (int i = 0; i < vg.getChildCount(); i++) {
                hideDockTextLabels(vg.getChildAt(i), depth + 1);
            }
        }
    }

    public static void onStoryActivityStarted(Activity storyActivity) {
        if (storyActivity == null || !PhotosSettings.isFeatureActive(PhotosPatchFeature.FLOATING_DOCK_STORY_TYPOGRAPHY)) {
            return;
        }
        try {
            final Typeface tf = resolveStoryTypeface(PhotosSettings.getStoryTypography());
            if (tf == null) return;
            View decor = storyActivity.getWindow() != null ? storyActivity.getWindow().getDecorView() : null;
            if (decor == null) return;
            decor.post(() -> {
                try {
                    int applied = applyTypefaceRecursively(decor, tf, 0);
                    if (applied > 0) recordHit("story_typography");
                } catch (Throwable ignored) {
                }
            });
        } catch (Throwable t) {
            PhotosLogger.warn("Story typography hook skipped", t);
        }
    }

    public static Typeface resolveStoryTypeface(String mode) {
        if ("editorial_serif".equals(mode)) return Typeface.SERIF;
        if ("mono_tech".equals(mode)) return Typeface.MONOSPACE;
        if ("clean_sans".equals(mode)) return Typeface.SANS_SERIF;
        return Typeface.SANS_SERIF;
    }

    private static int applyTypefaceRecursively(View view, Typeface tf, int depth) {
        if (view == null || depth > 12) return 0;
        int count = 0;
        if (view instanceof TextView) {
            TextView tv = (TextView) view;
            Typeface cur = tv.getTypeface();
            int style = cur != null ? cur.getStyle() : Typeface.NORMAL;
            tv.setTypeface(tf, style);
            return 1;
        }
        if (view instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) view;
            for (int i = 0; i < vg.getChildCount(); i++) {
                count += applyTypefaceRecursively(vg.getChildAt(i), tf, depth + 1);
            }
        }
        return count;
    }

    public static boolean onStorageVolumeRemovableCheck(boolean originalRemovable) {
        if (!originalRemovable) return false;
        if (!PhotosSettings.isFeatureActive(PhotosPatchFeature.EXTERNAL_USB_OTG_BRIDGE)) {
            return originalRemovable;
        }
        recordHit("external_usb_otg_bridge");
        return false;
    }

    private static long queryContentUriModifiedMillis(Context ctx, Uri uri) {
        if (ctx == null || uri == null) return -1L;
        try (android.database.Cursor c = ctx.getContentResolver().query(
                uri, new String[]{android.provider.MediaStore.MediaColumns.DATE_MODIFIED}, null, null, null)) {
            if (c != null && c.moveToFirst()) {
                long sec = c.getLong(0);
                return sec > 0L ? (sec * 1000L) : -1L;
            }
        } catch (Throwable ignored) {
        }
        return -1L;
    }

    private static final ThreadLocal<Activity> SUPPRESSED_FINISH_ACTIVITY = new ThreadLocal<>();
    private static final ThreadLocal<Long> SUPPRESSED_FINISH_DEADLINE_MS = new ThreadLocal<>();
    private static final long FINISH_SUPPRESS_WINDOW_MS = 1500L;

    public static boolean isUncertifiedDeviceIntent(Intent intent) {
        if (intent == null) return false;
        try {
            ComponentName cn = intent.getComponent();
            if (cn != null && cn.getClassName().endsWith(".UncertifiedDeviceActivity")) {
                return true;
            }
            String act = intent.getAction();
            if (act != null && act.contains("UncertifiedDevice")) {
                return true;
            }
        } catch (Throwable ignored) {
        }
        return false;
    }

    public static void guardedStartActivity(Context ctx, Intent intent) {
        if (ctx == null) return;
        if (isUncertifiedDeviceIntent(intent)) {
            recordHit("play_protect_uncertified_blocked");
            if (ctx instanceof Activity) {
                SUPPRESSED_FINISH_ACTIVITY.set((Activity) ctx);
                SUPPRESSED_FINISH_DEADLINE_MS.set(SystemClock.uptimeMillis() + FINISH_SUPPRESS_WINDOW_MS);
            }
            return;
        }
        ctx.startActivity(intent);
    }

    public static void guardedStartActivityWithOptions(Context ctx, Intent intent, Bundle options) {
        if (ctx == null) return;
        if (isUncertifiedDeviceIntent(intent)) {
            recordHit("play_protect_uncertified_blocked");
            if (ctx instanceof Activity) {
                SUPPRESSED_FINISH_ACTIVITY.set((Activity) ctx);
                SUPPRESSED_FINISH_DEADLINE_MS.set(SystemClock.uptimeMillis() + FINISH_SUPPRESS_WINDOW_MS);
            }
            return;
        }
        ctx.startActivity(intent, options);
    }

    private static boolean shouldSuppressFollowUpFinish(Activity activity) {
        if (activity == null) return false;
        Activity target = SUPPRESSED_FINISH_ACTIVITY.get();
        Long deadline = SUPPRESSED_FINISH_DEADLINE_MS.get();
        if (target == activity && deadline != null && SystemClock.uptimeMillis() <= deadline) {
            SUPPRESSED_FINISH_ACTIVITY.remove();
            SUPPRESSED_FINISH_DEADLINE_MS.remove();
            recordHit("play_protect_finish_suppressed");
            return true;
        }
        return false;
    }

    public static void guardedFinish(Activity activity) {
        if (activity == null || shouldSuppressFollowUpFinish(activity)) return;
        activity.finish();
    }

    public static void guardedFinishAffinity(Activity activity) {
        if (activity == null || shouldSuppressFollowUpFinish(activity)) return;
        activity.finishAffinity();
    }

    public static void guardedFinishAndRemoveTask(Activity activity) {
        if (activity == null || shouldSuppressFollowUpFinish(activity)) return;
        activity.finishAndRemoveTask();
    }

    public static Uri prepareGeoStampedUploadUri(Context ctx, Uri uploadUri) {
        try {
            return PhotosGeoCaptureGuardian.prepareGeoStampedUploadUri(ctx, uploadUri);
        } catch (Throwable ignored) {
            return uploadUri;
        }
    }

    public static String sanitizeSingleUrl(String url) {
        if (url == null || url.isEmpty()) return "";
        int qIdx = url.indexOf('?');
        if (qIdx < 0) return url;
        int firstHash = url.indexOf('#');
        if (firstHash >= 0 && firstHash < qIdx) return url;
        int hashIdx = url.indexOf('#', qIdx);
        String base = url.substring(0, qIdx);
        String query = hashIdx >= 0 ? url.substring(qIdx + 1, hashIdx) : url.substring(qIdx + 1);
        String frag = hashIdx >= 0 ? url.substring(hashIdx) : "";
        if (query.isEmpty()) return base + frag;

        String[] pairs = query.split("&");
        StringBuilder kept = new StringBuilder();
        for (String pair : pairs) {
            if (pair.isEmpty()) continue;
            int eq = pair.indexOf('=');
            String key = (eq >= 0 ? pair.substring(0, eq) : pair).toLowerCase(Locale.ROOT);
            if (TRACKING_PARAMS.contains(key) || key.startsWith("utm_")) {
                continue;
            }
            if (kept.length() > 0) kept.append('&');
            kept.append(pair);
        }
        if (kept.length() == 0) {
            return base + frag;
        }
        return base + "?" + kept + frag;
    }

    public static boolean shouldSkipTrashConfirmation(boolean originalSkip) {
        if (PhotosSettings.isFeatureActive(PhotosPatchFeature.SKIP_TRASH_CONFIRMATION)) {
            recordHit("skip_trash_confirmation");
            return true;
        }
        return originalSkip;
    }
}
