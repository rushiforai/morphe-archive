/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/locket/LocketWave14ApexPatches.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Locket Wave 14 Apex Expansion (35 original patches -> 100 total)

package app.zaxor.patches.locket

import app.morphe.patcher.patch.patch
import app.zaxor.patches.locket.settings.locketSettingsMenuPatch
import app.zaxor.patches.locket.shared.Constants.CATEGORY_CAMERA_MEDIA
import app.zaxor.patches.locket.shared.Constants.CATEGORY_FEED_PRIVACY
import app.zaxor.patches.locket.shared.Constants.CATEGORY_GOLD_APPEARANCE
import app.zaxor.patches.locket.shared.Constants.CATEGORY_SYSTEM_TOOLS
import app.zaxor.patches.locket.shared.Constants.COMPATIBILITY_LOCKET
import app.zaxor.patches.locket.shared.PatchFeatureId
import app.zaxor.patches.locket.shared.markFeatureAppliedInMainApplication

@Suppress("unused")
val locketSyncedLyricsPhotoCardPatch = patch(
    name = "Synced Music Lyrics Photo Card",
    description = "Overlays live synced song lyrics onto captured Locket moments when Apple Music, Spotify, or YouTube Music is playing.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAMERA_MEDIA)
    dependsOn(locketSettingsMenuPatch)
    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.SYNCED_LYRICS_PHOTO_CARD)
    }
}

@Suppress("unused")
val locketGalleryVideoCompressorPatch = patch(
    name = "Smart Gallery Video Trimmer & Compressor",
    description = "Trims long gallery videos up to 60 seconds and compresses them under Locket's 6 MiB upload budget automatically.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAMERA_MEDIA)
    dependsOn(locketSettingsMenuPatch)
    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.GALLERY_VIDEO_COMPRESSOR)
    }
}

@Suppress("unused")
val locketAutoApplyApexFxPatch = patch(
    name = "Auto-Apply Apex Studio FX on Capture",
    description = "Automatically applies your active Apex Studio skin tone, Black Mist glow, and Polaroid frame right after capture.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAMERA_MEDIA)
    dependsOn(locketSettingsMenuPatch)
    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.AUTO_APPLY_APEX_FX)
    }
}

@Suppress("unused")
val locketLiveFocusPeakingPatch = patch(
    name = "Live Focus Peaking & Sharpness Assist",
    description = "Highlights crisp in-focus edges in the camera viewfinder so close-up and night shots stay razor sharp.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAMERA_MEDIA)
    dependsOn(locketSettingsMenuPatch)
    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.LIVE_FOCUS_PEAKING)
    }
}

@Suppress("unused")
val locketCinemaAspectMasksPatch = patch(
    name = "Cinema Aspect-Ratio Viewfinder Masks",
    description = "Adds toggleable 2.39:1 Anamorphic, 16:9 Cinema, and 4:5 Portrait framing guides over the square camera preview.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAMERA_MEDIA)
    dependsOn(locketSettingsMenuPatch)
    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.CINEMA_ASPECT_MASKS)
    }
}

@Suppress("unused")
val locketKelvinWhiteBalancePatch = patch(
    name = "Manual Kelvin White-Balance Tuner",
    description = "Fine-tunes camera warmth and coolness continuously from 2500K tungsten to 8500K crisp daylight.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAMERA_MEDIA)
    dependsOn(locketSettingsMenuPatch)
    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.KELVIN_WHITE_BALANCE)
    }
}

@Suppress("unused")
val locketOrganicFilmGrainPatch = patch(
    name = "Analog 35mm Organic Film Grain Engine",
    description = "Synthesizes natural fine 35mm luminance grain onto captured moments for authentic analog film texture.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAMERA_MEDIA)
    dependsOn(locketSettingsMenuPatch)
    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.ORGANIC_FILM_GRAIN)
    }
}

@Suppress("unused")
val locketOpticalVignetteGlowPatch = patch(
    name = "Optical Lens Vignette & Soft Edge Glow",
    description = "Applies subtle radial optical lens falloff and soft peripheral glow to draw focus toward the subject.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAMERA_MEDIA)
    dependsOn(locketSettingsMenuPatch)
    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.OPTICAL_VIGNETTE_GLOW)
    }
}

@Suppress("unused")
val locketWarmRingLightFillPatch = patch(
    name = "Front-Camera Warm Ring-Light Fill",
    description = "Projects a soft peach-warm perimeter ring light around the front viewfinder for flattering low-light selfies.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAMERA_MEDIA)
    dependsOn(locketSettingsMenuPatch)
    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.WARM_RING_LIGHT_FILL)
    }
}

@Suppress("unused")
val locketOneHandedShutterShiftPatch = patch(
    name = "One-Handed Reachability Shutter Shift",
    description = "Shifts the shutter and zoom bar comfortably toward the left or right thumb for effortless one-handed capture.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAMERA_MEDIA)
    dependsOn(locketSettingsMenuPatch)
    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.ONE_HANDED_SHUTTER_SHIFT)
    }
}

@Suppress("unused")
val locketVipQuickReactMacrosPatch = patch(
    name = "VIP Close-Friends Quick-React Macros",
    description = "Assigns custom favorite emoji reaction combos per VIP friend for instant one-tap responses in History.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_FEED_PRIVACY)
    dependsOn(locketSettingsMenuPatch)
    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.VIP_QUICK_REACT_MACROS)
    }
}

@Suppress("unused")
val locketCloseFriendsFeedFilterPatch = patch(
    name = "Close-Friends Inner Circle Feed Filter",
    description = "Adds a one-tap Inner Circle filter chip to browse moments exclusively from your starred VIP friends.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_FEED_PRIVACY)
    dependsOn(locketSettingsMenuPatch)
    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.CLOSE_FRIENDS_FEED_FILTER)
    }
}

@Suppress("unused")
val locketBirthdayCountdownRibbonPatch = patch(
    name = "Friend Birthday Countdown Ribbon",
    description = "Displays a subtle countdown ribbon ahead of close friends' birthdays so you never miss sending a birthday Locket.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_FEED_PRIVACY)
    dependsOn(locketSettingsMenuPatch)
    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.BIRTHDAY_COUNTDOWN_RIBBON)
    }
}

@Suppress("unused")
val locketFriendNicknameAliasesPatch = patch(
    name = "Custom Friend Nickname Alias Display",
    description = "Lets you assign private local nicknames to friends across History, chat headers, and Home Widgets.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_FEED_PRIVACY)
    dependsOn(locketSettingsMenuPatch)
    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.FRIEND_NICKNAME_ALIASES)
    }
}

@Suppress("unused")
val locketCaptionBilingualTranslatorPatch = patch(
    name = "Bilingual Caption Instant Translator",
    description = "Adds a quick translate action on foreign-language moment captions right from the History detail bar.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_FEED_PRIVACY)
    dependsOn(locketSettingsMenuPatch)
    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.CAPTION_BILINGUAL_TRANSLATOR)
    }
}

@Suppress("unused")
val locketMoodAuraRingOverlaysPatch = patch(
    name = "Ambient Mood Aura Ring Overlays",
    description = "Frames your captured moment with a customizable pastel or neon mood aura ring before sending.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_GOLD_APPEARANCE)
    dependsOn(locketSettingsMenuPatch)
    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.MOOD_AURA_RING_OVERLAYS)
    }
}

@Suppress("unused")
val locketDailyPhotoPromptSparkPatch = patch(
    name = "Daily Creative Photo Prompt Spark",
    description = "Shows an optional daily bilingual creative photography prompt inside the Hub to inspire fresh moments.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_GOLD_APPEARANCE)
    dependsOn(locketSettingsMenuPatch)
    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.DAILY_PHOTO_PROMPT_SPARK)
    }
}

@Suppress("unused")
val locketSocialStoryCrossSharePatch = patch(
    name = "One-Tap Social Story Cross-Share",
    description = "Exports clean border-matched 9:16 cards directly to Instagram Stories, TikTok, or Messenger without watermarks.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAMERA_MEDIA)
    dependsOn(locketSettingsMenuPatch)
    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.SOCIAL_STORY_CROSS_SHARE)
    }
}

@Suppress("unused")
val locketWidgetClockWeatherHudPatch = patch(
    name = "Home Widget Clock & Weather Mini-HUD",
    description = "Renders a compact time and temperature pill in the corner of your Home Screen Locket widget.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_SYSTEM_TOOLS)
    dependsOn(locketSettingsMenuPatch)
    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.WIDGET_CLOCK_WEATHER_HUD)
    }
}

@Suppress("unused")
val locketWidgetCustomCornerRadiusPatch = patch(
    name = "Custom Home Widget Corner Radius",
    description = "Adjusts the Home Screen Locket widget rounding cleanly between sharp 8dp cards and pill-soft 40dp frames.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_SYSTEM_TOOLS)
    dependsOn(locketSettingsMenuPatch)
    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.WIDGET_CUSTOM_CORNER_RADIUS)
    }
}

@Suppress("unused")
val locketWidgetAmoledNightDimmerPatch = patch(
    name = "AMOLED Night Dimmer for Home Widgets",
    description = "Gently dims bright white Home Screen Locket photos at night to prevent eye strain on OLED displays.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_SYSTEM_TOOLS)
    dependsOn(locketSettingsMenuPatch)
    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.WIDGET_AMOLED_NIGHT_DIMMER)
    }
}

@Suppress("unused")
val locketWidgetCustomFrameUploaderPatch = patch(
    name = "Custom Image Widget Frame Uploader",
    description = "Lets you pick any custom PNG or JPG image from your gallery to wrap Locket moments and widget frames.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_SYSTEM_TOOLS)
    dependsOn(locketSettingsMenuPatch)
    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.WIDGET_CUSTOM_FRAME_UPLOADER)
    }
}

@Suppress("unused")
val locketWidgetNightBatteryGuardPatch = patch(
    name = "Smart Widget Night & Low-Battery Guard",
    description = "Pauses background widget refreshes during sleeping hours (00:00–06:00) or when battery drops below 15%.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_SYSTEM_TOOLS)
    dependsOn(locketSettingsMenuPatch)
    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.WIDGET_NIGHT_BATTERY_GUARD)
    }
}

@Suppress("unused")
val locketWidgetFriendBorderPalettePatch = patch(
    name = "Per-Friend Custom Widget Border Palette",
    description = "Color-codes your Home Screen Locket widget border automatically based on which friend sent the latest moment.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_SYSTEM_TOOLS)
    dependsOn(locketSettingsMenuPatch)
    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.WIDGET_FRIEND_BORDER_PALETTE)
    }
}

@Suppress("unused")
val locketPrivateOnlyMePostingPatch = patch(
    name = "Private Only-Me Journal Posting Mode",
    description = "Adds a one-tap Only-Me privacy mode in Apex Studio to keep personal daily photo logs strictly private.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_FEED_PRIVACY)
    dependsOn(locketSettingsMenuPatch)
    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.PRIVATE_ONLY_ME_POSTING)
    }
}

@Suppress("unused")
val locketQuietHoursDndSchedulerPatch = patch(
    name = "Quiet-Hours Notification DND Scheduler",
    description = "Silences non-VIP Locket push chimes automatically during your configured night or study quiet hours.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_FEED_PRIVACY)
    dependsOn(locketSettingsMenuPatch)
    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.QUIET_HOURS_DND_SCHEDULER)
    }
}

@Suppress("unused")
val locketCustomExifModelSignaturePatch = patch(
    name = "Custom EXIF Camera Model Signature",
    description = "Writes a custom camera model tag (e.g. Leica M11, Fujifilm X100VI) into locally exported Locket photos.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_FEED_PRIVACY)
    dependsOn(locketSettingsMenuPatch)
    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.CUSTOM_EXIF_MODEL_SIGNATURE)
    }
}

@Suppress("unused")
val locketWifiOnlyHdUploadGuardPatch = patch(
    name = "Wi-Fi-Only Deferred HD Upload Guard",
    description = "Automatically steps down cellular upload bitrate on 4G/5G while preserving full HD quality over Wi-Fi.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_SYSTEM_TOOLS)
    dependsOn(locketSettingsMenuPatch)
    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.WIFI_ONLY_HD_UPLOAD_GUARD)
    }
}

@Suppress("unused")
val locketThermalVideoBitrateShieldPatch = patch(
    name = "Thermal-Aware Long-Video Bitrate Shield",
    description = "Adapts 30s–60s video encoder bitrate automatically when device temperature rises to prevent frame drops.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAMERA_MEDIA)
    dependsOn(locketSettingsMenuPatch)
    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.THERMAL_VIDEO_BITRATE_SHIELD)
    }
}

@Suppress("unused")
val locketPocketShutterTouchLockPatch = patch(
    name = "Accidental Pocket-Shutter Touch Lock",
    description = "Requires a deliberate touch confirmation when proximity or orientation indicates the phone is in a pocket.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAMERA_MEDIA)
    dependsOn(locketSettingsMenuPatch)
    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.POCKET_SHUTTER_TOUCH_LOCK)
    }
}

@Suppress("unused")
val locketPinFavoriteMomentsTopPatch = patch(
    name = "Pin Favorite Moments to Top of History",
    description = "Keeps up to 12 starred favorite moments pinned at the top of your Aurora Memories Vault for instant access.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_SYSTEM_TOOLS)
    dependsOn(locketSettingsMenuPatch)
    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.PIN_FAVORITE_MOMENTS_TOP)
    }
}

@Suppress("unused")
val locketHistoryInstantDateJumperPatch = patch(
    name = "History Calendar Instant Date Jumper",
    description = "Jumps straight to any month or year in your Memories Calendar without endlessly scrolling backwards.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_SYSTEM_TOOLS)
    dependsOn(locketSettingsMenuPatch)
    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.HISTORY_INSTANT_DATE_JUMPER)
    }
}

@Suppress("unused")
val locketPerFriendFolderOrganizerPatch = patch(
    name = "Per-Friend Gallery Folder & EXIF Organizer",
    description = "Saves downloaded Locket photos into clean Pictures/Locket/<FriendName> subfolders with caption EXIF notes.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_SYSTEM_TOOLS)
    dependsOn(locketSettingsMenuPatch)
    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.PER_FRIEND_FOLDER_ORGANIZER)
    }
}

@Suppress("unused")
val locketMonthlyArchiveExporterPatch = patch(
    name = "Monthly Moment Archive Bundle Exporter",
    description = "Packages an entire month of Locket memories into a single neatly named offline archive bundle.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_SYSTEM_TOOLS)
    dependsOn(locketSettingsMenuPatch)
    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.MONTHLY_ARCHIVE_EXPORTER)
    }
}

@Suppress("unused")
val locketSmartStorageAutoCleanerPatch = patch(
    name = "Smart Locket Storage Quota & Auto-Cleaner",
    description = "Prunes stale temporary thumbnails older than 7 days automatically while strictly preserving login and Vaults.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_SYSTEM_TOOLS)
    dependsOn(locketSettingsMenuPatch)
    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.SMART_STORAGE_AUTO_CLEANER)
    }
}
