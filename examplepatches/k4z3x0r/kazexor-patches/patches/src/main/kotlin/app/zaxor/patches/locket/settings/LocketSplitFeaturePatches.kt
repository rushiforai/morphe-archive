/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.patches.locket.settings

import app.morphe.patcher.patch.bytecodePatch
import app.zaxor.patches.locket.shared.LocketConstants.CATEGORY_CORE_HUB
import app.zaxor.patches.locket.shared.LocketConstants.COMPATIBILITY_LOCKET
import app.zaxor.patches.locket.shared.LocketFeatureId
import app.zaxor.patches.locket.shared.markLocketFeatureApplied

@Suppress("unused")
val locketSplitFlagCamQualityPatch = bytecodePatch(
    name = "Locket Camera Quality Setting",
    description = "Expose the native camera quality setting in Locket.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CORE_HUB)
    dependsOn(locketAuroraHubPatch)
    execute {
        markLocketFeatureApplied(LocketFeatureId.FLAG_CAM_QUALITY)
    }
}

@Suppress("unused")
val locketSplitFlagSelfieSettingPatch = bytecodePatch(
    name = "Locket Selfie Camera Setting",
    description = "Expose the native selfie camera configuration toggle.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CORE_HUB)
    dependsOn(locketAuroraHubPatch)
    execute {
        markLocketFeatureApplied(LocketFeatureId.FLAG_SELFIE_SETTING)
    }
}

@Suppress("unused")
val locketSplitFlagHapticsPatch = bytecodePatch(
    name = "Locket Haptic Feedback Flag",
    description = "Control the RemoteConfig haptic feedback flag independently.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CORE_HUB)
    dependsOn(locketAuroraHubPatch)
    execute {
        markLocketFeatureApplied(LocketFeatureId.FLAG_HAPTICS)
    }
}

@Suppress("unused")
val locketSplitFlagFriendCardPatch = bytecodePatch(
    name = "Locket History Friend Cards",
    description = "Hide promotional friend suggestion cards inside History.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CORE_HUB)
    dependsOn(locketAuroraHubPatch)
    execute {
        markLocketFeatureApplied(LocketFeatureId.FLAG_FRIEND_CARD)
    }
}

@Suppress("unused")
val locketSplitFlagQrTipsPatch = bytecodePatch(
    name = "Locket QR Discovery Tooltips",
    description = "Control QR code discovery tooltips in the profile view.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CORE_HUB)
    dependsOn(locketAuroraHubPatch)
    execute {
        markLocketFeatureApplied(LocketFeatureId.FLAG_QR_TIPS)
    }
}

@Suppress("unused")
val locketSplitFlagWidgetFramePatch = bytecodePatch(
    name = "Locket Seasonal Widget Frame",
    description = "Unlock seasonal widget frame events.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CORE_HUB)
    dependsOn(locketAuroraHubPatch)
    execute {
        markLocketFeatureApplied(LocketFeatureId.FLAG_WIDGET_FRAME)
    }
}

@Suppress("unused")
val locketSplitFlagHorseIconPatch = bytecodePatch(
    name = "Locket Year of the Horse Icon",
    description = "Unlock the Year of the Horse app icon option.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CORE_HUB)
    dependsOn(locketAuroraHubPatch)
    execute {
        markLocketFeatureApplied(LocketFeatureId.FLAG_HORSE_ICON)
    }
}

@Suppress("unused")
val locketSplitFlagPrivacyChoicesPatch = bytecodePatch(
    name = "Locket Privacy Choices Setting",
    description = "Show the Privacy Choices menu inside native settings.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CORE_HUB)
    dependsOn(locketAuroraHubPatch)
    execute {
        markLocketFeatureApplied(LocketFeatureId.FLAG_PRIVACY_CHOICES)
    }
}

@Suppress("unused")
val locketSplitFlagUsernameSuggestionsPatch = bytecodePatch(
    name = "Locket Username Suggestions",
    description = "Enable username suggestions when claiming or searching handles.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CORE_HUB)
    dependsOn(locketAuroraHubPatch)
    execute {
        markLocketFeatureApplied(LocketFeatureId.FLAG_USERNAME_SUGGESTIONS)
    }
}

@Suppress("unused")
val locketSplitFlagUsernameTipPatch = bytecodePatch(
    name = "Locket Username Tip Banner",
    description = "Control the username tip banner in profile setup.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CORE_HUB)
    dependsOn(locketAuroraHubPatch)
    execute {
        markLocketFeatureApplied(LocketFeatureId.FLAG_USERNAME_TIP)
    }
}

@Suppress("unused")
val locketSplitFlagHistoryAdsPatch = bytecodePatch(
    name = "Locket History Ads Blocker",
    description = "Disable advertisement cards in the History feed.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CORE_HUB)
    dependsOn(locketAuroraHubPatch)
    execute {
        markLocketFeatureApplied(LocketFeatureId.FLAG_HISTORY_ADS)
    }
}

@Suppress("unused")
val locketSplitFlagHideGoldBtnPatch = bytecodePatch(
    name = "Locket Gold Subscribe Button Hider",
    description = "Hide the Gold subscription upsell button on the home screen.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CORE_HUB)
    dependsOn(locketAuroraHubPatch)
    execute {
        markLocketFeatureApplied(LocketFeatureId.FLAG_HIDE_GOLD_BTN)
    }
}

@Suppress("unused")
val locketSplitFlagPopupsOffPatch = bytecodePatch(
    name = "Locket Promotional Popups Blocker",
    description = "Suppress promotional and referral popups on startup.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CORE_HUB)
    dependsOn(locketAuroraHubPatch)
    execute {
        markLocketFeatureApplied(LocketFeatureId.FLAG_POPUPS_OFF)
    }
}

@Suppress("unused")
val locketSplitFlagReviewOffPatch = bytecodePatch(
    name = "Locket Store Review Prompts Blocker",
    description = "Disable Play Store rating prompts after sending moments.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CORE_HUB)
    dependsOn(locketAuroraHubPatch)
    execute {
        markLocketFeatureApplied(LocketFeatureId.FLAG_REVIEW_OFF)
    }
}

@Suppress("unused")
val locketSplitFlagFreshCachePatch = bytecodePatch(
    name = "Locket Fresher Friend Cache",
    description = "Keep friend list cache fresh with a 1-hour threshold.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CORE_HUB)
    dependsOn(locketAuroraHubPatch)
    execute {
        markLocketFeatureApplied(LocketFeatureId.FLAG_FRESH_CACHE)
    }
}

@Suppress("unused")
val locketSplitFlagHistorySizePatch = bytecodePatch(
    name = "Locket Larger History Pages",
    description = "Increase History v4 page fetch size to 36 items.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CORE_HUB)
    dependsOn(locketAuroraHubPatch)
    execute {
        markLocketFeatureApplied(LocketFeatureId.FLAG_HISTORY_SIZE)
    }
}

@Suppress("unused")
val locketSplitFlagThumbnailQualityPatch = bytecodePatch(
    name = "Locket High-Quality JPEG Thumbnails",
    description = "Force upload thumbnail quality to at least 95%.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CORE_HUB)
    dependsOn(locketAuroraHubPatch)
    execute {
        markLocketFeatureApplied(LocketFeatureId.FLAG_THUMBNAIL_QUALITY)
    }
}

@Suppress("unused")
val locketSplitFlagGroupsHeartbeatPatch = bytecodePatch(
    name = "Locket Groups Heartbeat Data Saver",
    description = "Slow group websocket heartbeat checks to 5 minutes to save data.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CORE_HUB)
    dependsOn(locketAuroraHubPatch)
    execute {
        markLocketFeatureApplied(LocketFeatureId.FLAG_GROUPS_HEARTBEAT)
    }
}

@Suppress("unused")
val locketSplitFlagQrScannerPatch = bytecodePatch(
    name = "Locket QR Code Scanner",
    description = "Enable profile QR code display and native QR scanning.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CORE_HUB)
    dependsOn(locketAuroraHubPatch)
    execute {
        markLocketFeatureApplied(LocketFeatureId.FLAG_QR_SCANNER)
    }
}

@Suppress("unused")
val locketSplitFlagAllSharePatch = bytecodePatch(
    name = "Locket All History Share Destinations",
    description = "Unlock every share sheet destination from History.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CORE_HUB)
    dependsOn(locketAuroraHubPatch)
    execute {
        markLocketFeatureApplied(LocketFeatureId.FLAG_ALL_SHARE)
    }
}

@Suppress("unused")
val locketSplitFlagScreenBrightPatch = bytecodePatch(
    name = "Locket Full Screen Brightness",
    description = "Boost display brightness while Locket is active.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CORE_HUB)
    dependsOn(locketAuroraHubPatch)
    execute {
        markLocketFeatureApplied(LocketFeatureId.FLAG_SCREEN_BRIGHT)
    }
}

@Suppress("unused")
val locketSplitFlagKeepSentPatch = bytecodePatch(
    name = "Locket Auto-Save Sent Photos",
    description = "Save outgoing photos to Pictures/Locket automatically.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CORE_HUB)
    dependsOn(locketAuroraHubPatch)
    execute {
        markLocketFeatureApplied(LocketFeatureId.FLAG_KEEP_SENT)
    }
}

@Suppress("unused")
val locketSplitFlagHideBirthdayPatch = bytecodePatch(
    name = "Locket Birthday Prompt Hider",
    description = "Suppress the birthday feature popup prompt.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CORE_HUB)
    dependsOn(locketAuroraHubPatch)
    execute {
        markLocketFeatureApplied(LocketFeatureId.FLAG_HIDE_BIRTHDAY)
    }
}

@Suppress("unused")
val locketSplitFlagHideCaptionTipsPatch = bytecodePatch(
    name = "Locket Caption Tips Hider",
    description = "Hide caption interaction tooltips in the editor.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CORE_HUB)
    dependsOn(locketAuroraHubPatch)
    execute {
        markLocketFeatureApplied(LocketFeatureId.FLAG_HIDE_CAPTION_TIPS)
    }
}

@Suppress("unused")
val locketSplitGoldBadgePatch = bytecodePatch(
    name = "Locket Gold Badge Display",
    description = "Force the local Locket Gold star badge state to active.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CORE_HUB)
    dependsOn(locketAuroraHubPatch)
    execute {
        markLocketFeatureApplied(LocketFeatureId.GOLD_BADGE)
    }
}

@Suppress("unused")
val locketSplitGoldEntitlementsPatch = bytecodePatch(
    name = "Locket Gold Entitlements Unlock",
    description = "Return true for local Gold entitlement checks.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CORE_HUB)
    dependsOn(locketAuroraHubPatch)
    execute {
        markLocketFeatureApplied(LocketFeatureId.GOLD_ENTITLEMENTS)
    }
}

@Suppress("unused")
val locketSplitGoldUpsellBlockPatch = bytecodePatch(
    name = "Locket Upsell Features Blocker",
    description = "Clear the remote upsell feature map.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CORE_HUB)
    dependsOn(locketAuroraHubPatch)
    execute {
        markLocketFeatureApplied(LocketFeatureId.GOLD_UPSELL_BLOCK)
    }
}

@Suppress("unused")
val locketSplitGoldPaywallBlockPatch = bytecodePatch(
    name = "Locket Paywall V2 Blocker",
    description = "Disable the subscription paywall v2 prompt.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CORE_HUB)
    dependsOn(locketAuroraHubPatch)
    execute {
        markLocketFeatureApplied(LocketFeatureId.GOLD_PAYWALL_BLOCK)
    }
}

@Suppress("unused")
val locketSplitGoldOverlayItemsPatch = bytecodePatch(
    name = "Locket Caption Overlays Unlock",
    description = "Unlock gated caption overlay items locally.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CORE_HUB)
    dependsOn(locketAuroraHubPatch)
    execute {
        markLocketFeatureApplied(LocketFeatureId.GOLD_OVERLAY_ITEMS)
    }
}

@Suppress("unused")
val locketSplitGoldRollcallPatch = bytecodePatch(
    name = "Locket Rollcall & Groups Unlock",
    description = "Enable Rollcall and Groups features via RemoteConfig.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CORE_HUB)
    dependsOn(locketAuroraHubPatch)
    execute {
        markLocketFeatureApplied(LocketFeatureId.GOLD_ROLLCALL)
    }
}

@Suppress("unused")
val locketSplitGoldLongerVideoPatch = bytecodePatch(
    name = "Locket Longer Video Recording",
    description = "Extend camera video recording duration limits.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CORE_HUB)
    dependsOn(locketAuroraHubPatch)
    execute {
        markLocketFeatureApplied(LocketFeatureId.GOLD_LONGER_VIDEO)
    }
}

@Suppress("unused")
val locketSplitGoldFriendLimitPatch = bytecodePatch(
    name = "Locket Raise Friend Limit",
    description = "Disable invite-link friend cap checks.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CORE_HUB)
    dependsOn(locketAuroraHubPatch)
    execute {
        markLocketFeatureApplied(LocketFeatureId.GOLD_FRIEND_LIMIT)
    }
}

@Suppress("unused")
val locketSplitGoldDailyRemindersPatch = bytecodePatch(
    name = "Locket Daily Reminders Blocker",
    description = "Skip daily reminder check-in prompts.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CORE_HUB)
    dependsOn(locketAuroraHubPatch)
    execute {
        markLocketFeatureApplied(LocketFeatureId.GOLD_DAILY_REMINDERS)
    }
}

@Suppress("unused")
val locketSplitAdEarlyHistoryPatch = bytecodePatch(
    name = "Locket Early History Ads Blocker",
    description = "Prevent early rendering of History feed ads.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CORE_HUB)
    dependsOn(locketAuroraHubPatch)
    execute {
        markLocketFeatureApplied(LocketFeatureId.AD_EARLY_HISTORY)
    }
}

@Suppress("unused")
val locketSplitAdReportingBlockPatch = bytecodePatch(
    name = "Locket Ad Reporting Blocker",
    description = "Disable ad impression reporting endpoints.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CORE_HUB)
    dependsOn(locketAuroraHubPatch)
    execute {
        markLocketFeatureApplied(LocketFeatureId.AD_REPORTING_BLOCK)
    }
}

@Suppress("unused")
val locketSplitAdReferralPopupPatch = bytecodePatch(
    name = "Locket Referral Popups Blocker",
    description = "Hide rewarded referral popup dialogs.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CORE_HUB)
    dependsOn(locketAuroraHubPatch)
    execute {
        markLocketFeatureApplied(LocketFeatureId.AD_REFERRAL_POPUP)
    }
}

@Suppress("unused")
val locketSplitDisplay120hzPatch = bytecodePatch(
    name = "Locket High Refresh Rate 120Hz",
    description = "Prefer the highest display refresh rate mode.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CORE_HUB)
    dependsOn(locketAuroraHubPatch)
    execute {
        markLocketFeatureApplied(LocketFeatureId.DISPLAY_120HZ)
    }
}

@Suppress("unused")
val locketSplitDisplayKeepAwakePatch = bytecodePatch(
    name = "Locket Keep Screen Awake",
    description = "Keep the screen awake while viewing Locket.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CORE_HUB)
    dependsOn(locketAuroraHubPatch)
    execute {
        markLocketFeatureApplied(LocketFeatureId.DISPLAY_KEEP_AWAKE)
    }
}

@Suppress("unused")
val locketSplitDisplayMuteHapticsPatch = bytecodePatch(
    name = "Locket Mute Touch Haptics",
    description = "Silence UI haptic feedback across Locket.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CORE_HUB)
    dependsOn(locketAuroraHubPatch)
    execute {
        markLocketFeatureApplied(LocketFeatureId.DISPLAY_MUTE_HAPTICS)
    }
}

@Suppress("unused")
val locketSplitPrivacyScreenshotPatch = bytecodePatch(
    name = "Locket Screenshot Privacy",
    description = "Apply FLAG_SECURE to hide previews and block screenshots.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CORE_HUB)
    dependsOn(locketAuroraHubPatch)
    execute {
        markLocketFeatureApplied(LocketFeatureId.PRIVACY_SCREENSHOT)
    }
}

@Suppress("unused")
val locketSplitPrivacyNotifShieldPatch = bytecodePatch(
    name = "Locket Notification Privacy Shield",
    description = "Redact lockscreen notification details to private visibility.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CORE_HUB)
    dependsOn(locketAuroraHubPatch)
    execute {
        markLocketFeatureApplied(LocketFeatureId.PRIVACY_NOTIF_SHIELD)
    }
}

@Suppress("unused")
val locketSplitGhostMomentViewsPatch = bytecodePatch(
    name = "Locket Ghost Mode Moment Views",
    description = "Prevent automatic moment view receipts from being sent.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CORE_HUB)
    dependsOn(locketAuroraHubPatch)
    execute {
        markLocketFeatureApplied(LocketFeatureId.GHOST_MOMENT_VIEWS)
    }
}

@Suppress("unused")
val locketSplitGhostChatReceiptsPatch = bytecodePatch(
    name = "Locket Ghost Mode Chat Receipts",
    description = "Strip read receipt flags from outgoing chat requests.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CORE_HUB)
    dependsOn(locketAuroraHubPatch)
    execute {
        markLocketFeatureApplied(LocketFeatureId.GHOST_CHAT_RECEIPTS)
    }
}

@Suppress("unused")
val locketSplitCamGridOverlayPatch = bytecodePatch(
    name = "Locket Camera Grid Overlay",
    description = "Display a rule-of-thirds grid on the viewfinder.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CORE_HUB)
    dependsOn(locketAuroraHubPatch)
    execute {
        markLocketFeatureApplied(LocketFeatureId.CAM_GRID_OVERLAY)
    }
}

@Suppress("unused")
val locketSplitCamLevelLinePatch = bytecodePatch(
    name = "Locket Camera Level Line",
    description = "Display a live horizon level indicator on the viewfinder.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CORE_HUB)
    dependsOn(locketAuroraHubPatch)
    execute {
        markLocketFeatureApplied(LocketFeatureId.CAM_LEVEL_LINE)
    }
}

@Suppress("unused")
val locketSplitTelemetryAppsflyerPatch = bytecodePatch(
    name = "Locket AppsFlyer Analytics Blocker",
    description = "Prevent AppsFlyer attribution SDK from starting.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CORE_HUB)
    dependsOn(locketAuroraHubPatch)
    execute {
        markLocketFeatureApplied(LocketFeatureId.TELEMETRY_APPSFLYER)
    }
}

@Suppress("unused")
val locketSplitTelemetrySentryPatch = bytecodePatch(
    name = "Locket Sentry Crash Telemetry Blocker",
    description = "Prevent Sentry crash telemetry initialization.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CORE_HUB)
    dependsOn(locketAuroraHubPatch)
    execute {
        markLocketFeatureApplied(LocketFeatureId.TELEMETRY_SENTRY)
    }
}

@Suppress("unused")
val locketSplitTlsSslPinningPatch = bytecodePatch(
    name = "Locket SSL Pinning Bypass",
    description = "Bypass OkHttp CertificatePinner verification checks.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CORE_HUB)
    dependsOn(locketAuroraHubPatch)
    execute {
        markLocketFeatureApplied(LocketFeatureId.TLS_SSL_PINNING)
    }
}

@Suppress("unused")
val locketSplitTlsRecaptchaBypassPatch = bytecodePatch(
    name = "Locket reCAPTCHA Gates Bypass",
    description = "Disable reCAPTCHA enforcement across auth and social actions.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CORE_HUB)
    dependsOn(locketAuroraHubPatch)
    execute {
        markLocketFeatureApplied(LocketFeatureId.TLS_RECAPTCHA_BYPASS)
    }
}

@Suppress("unused")
val locketSplitAmoledStatusBarPatch = bytecodePatch(
    name = "Locket Status Bar Pure Black",
    description = "Force pure black status bar on OLED screens.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CORE_HUB)
    dependsOn(locketAuroraHubPatch)
    execute {
        markLocketFeatureApplied(LocketFeatureId.AMOLED_STATUS_BAR)
    }
}

@Suppress("unused")
val locketSplitAmoledNavBarPatch = bytecodePatch(
    name = "Locket Navigation Bar Pure Black",
    description = "Force pure black navigation bar on OLED screens.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CORE_HUB)
    dependsOn(locketAuroraHubPatch)
    execute {
        markLocketFeatureApplied(LocketFeatureId.AMOLED_NAV_BAR)
    }
}

@Suppress("unused")
val locketSplitTimerVolumeUpPatch = bytecodePatch(
    name = "Locket Volume Up Self-Timer",
    description = "Trigger a 3-second shutter countdown with Volume Up.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CORE_HUB)
    dependsOn(locketAuroraHubPatch)
    execute {
        markLocketFeatureApplied(LocketFeatureId.TIMER_VOLUME_UP)
    }
}

@Suppress("unused")
val locketSplitTimerVolumeDownPatch = bytecodePatch(
    name = "Locket Volume Down Self-Timer",
    description = "Trigger a 3-second shutter countdown with Volume Down.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CORE_HUB)
    dependsOn(locketAuroraHubPatch)
    execute {
        markLocketFeatureApplied(LocketFeatureId.TIMER_VOLUME_DOWN)
    }
}

@Suppress("unused")
val locketSplitPocketTouchLockPatch = bytecodePatch(
    name = "Locket Pocket Touch Lock",
    description = "Block accidental viewfinder touches when pocket lock is active.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CORE_HUB)
    dependsOn(locketAuroraHubPatch)
    execute {
        markLocketFeatureApplied(LocketFeatureId.POCKET_TOUCH_LOCK)
    }
}

@Suppress("unused")
val locketSplitCamRotateLockPatch = bytecodePatch(
    name = "Locket Landscape Orientation Lock",
    description = "Allow camera orientation rotation for landscape capture.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CORE_HUB)
    dependsOn(locketAuroraHubPatch)
    execute {
        markLocketFeatureApplied(LocketFeatureId.CAM_ROTATE_LOCK)
    }
}

@Suppress("unused")
val locketSplitWidgetRefreshGuardPatch = bytecodePatch(
    name = "Locket Widget Refresh Guard",
    description = "Throttle frequent home-screen widget refresh calls.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CORE_HUB)
    dependsOn(locketAuroraHubPatch)
    execute {
        markLocketFeatureApplied(LocketFeatureId.WIDGET_REFRESH_GUARD)
    }
}

@Suppress("unused")
val locketSplitWidgetBatteryGuardPatch = bytecodePatch(
    name = "Locket Widget Battery Guard",
    description = "Pause widget updates automatically when battery saver is active.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CORE_HUB)
    dependsOn(locketAuroraHubPatch)
    execute {
        markLocketFeatureApplied(LocketFeatureId.WIDGET_BATTERY_GUARD)
    }
}

@Suppress("unused")
val locketSplitWidgetCornerStylePatch = bytecodePatch(
    name = "Locket Widget Rounded Corners",
    description = "Apply custom rounded corners to home-screen widget photos.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CORE_HUB)
    dependsOn(locketAuroraHubPatch)
    execute {
        markLocketFeatureApplied(LocketFeatureId.WIDGET_CORNER_STYLE)
    }
}

@Suppress("unused")
val locketSplitWidgetNightDimPatch = bytecodePatch(
    name = "Locket Widget Night Dimmer",
    description = "Dim widget photos automatically during night hours.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CORE_HUB)
    dependsOn(locketAuroraHubPatch)
    execute {
        markLocketFeatureApplied(LocketFeatureId.WIDGET_NIGHT_DIM)
    }
}

@Suppress("unused")
val locketSplitSysQuickTilePatch = bytecodePatch(
    name = "Locket Quick Settings Tile",
    description = "Provide a Quick Settings tile to jump straight to Locket X0R.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CORE_HUB)
    dependsOn(locketAuroraHubPatch)
    execute {
        markLocketFeatureApplied(LocketFeatureId.SYS_QUICK_TILE)
    }
}

@Suppress("unused")
val locketSplitSysLauncherShortcutPatch = bytecodePatch(
    name = "Locket Launcher Settings Shortcut",
    description = "Expose a launcher shortcut for opening Aurora Hub.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CORE_HUB)
    dependsOn(locketAuroraHubPatch)
    execute {
        markLocketFeatureApplied(LocketFeatureId.SYS_LAUNCHER_SHORTCUT)
    }
}

@Suppress("unused")
val locketSplitFlagDiscoveryPopupPatch = bytecodePatch(
    name = "Locket Profile Discovery Popups Blocker",
    description = "Suppress feature discovery popup prompts.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CORE_HUB)
    dependsOn(locketAuroraHubPatch)
    execute {
        markLocketFeatureApplied(LocketFeatureId.FLAG_DISCOVERY_POPUP)
    }
}

@Suppress("unused")
val locketSplitFlagHistoryWindowPatch = bytecodePatch(
    name = "Locket History Cache Window",
    description = "Raise the History manager maximum cache window to 750 items.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CORE_HUB)
    dependsOn(locketAuroraHubPatch)
    execute {
        markLocketFeatureApplied(LocketFeatureId.FLAG_HISTORY_WINDOW)
    }
}

@Suppress("unused")
val locketSplitFlagProfileCachePatch = bytecodePatch(
    name = "Locket Profile Cache Stale Limit",
    description = "Keep profile cache valid up to 6 hours before refetching.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CORE_HUB)
    dependsOn(locketAuroraHubPatch)
    execute {
        markLocketFeatureApplied(LocketFeatureId.FLAG_PROFILE_CACHE)
    }
}
