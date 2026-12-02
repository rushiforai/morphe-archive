/*
 * Copyright 2026 Hushfeed contributors
 * https://github.com/SysAdminDoc/hushfeed
 *
 * Ported from Hushfeed (https://github.com/SysAdminDoc/hushfeed) at b05529fe9, the TikTok 48.0.2 build.
 */
package app.czyeru.extension.tiktok.misc;

import app.czyeru.extension.shared.Utils;
import app.czyeru.extension.shared.settings.EarlySwitch;
import app.czyeru.extension.tiktok.settings.Settings;

/**
 * The switches in front of the four Performance patches: Skip the splash ad, Skip update checks,
 * Limit background traffic and Drop the animated image cache.
 *
 * <p>Each hook asks here at TikTok's own call and runs TikTok's own code when the answer is no,
 * so the patches sit in the default selection without changing anything until a switch is turned
 * on. All four start off, and a paused build answers off, since a paused setting reads its
 * default. The splash, update and push hooks run among TikTok's startup tasks, so a call before
 * the settings context exists reads the switch from the saved file instead. The keys below are
 * compile-time constants for that read, which therefore loads no Settings class.
 */
@SuppressWarnings("unused")
public final class PerformanceSwitches {
    /** {@link Settings#SKIP_SPLASH_AD}'s key, for the read before the settings context. */
    static final String SPLASH_AD_KEY = "skip_splash_ad";

    private PerformanceSwitches() {
    }

    /** Asked by the splash ad preload tasks and the splash service's gates. */
    public static boolean skipSplashAd() {
        return Utils.getContext() != null ? Settings.SKIP_SPLASH_AD.get() : EarlySwitch.isOn(SPLASH_AD_KEY);
    }
}
