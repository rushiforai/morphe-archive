/*
 * Copyright 2026 KazeXor Patches contributors (Threads X0R)
 * Licensed under GPL-3.0.
 */
package app.zaxor.extension.threads.system;

import android.view.SurfaceView;
import android.view.Window;
import android.view.WindowManager;

import app.zaxor.extension.threads.settings.FamilyNames;
import app.zaxor.extension.threads.settings.Settings;
import app.zaxor.extension.threads.settings.SettingsStatus;
import app.zaxor.extension.threads.shared.Utils;
import app.zaxor.extension.threads.shared.diagnostics.HookStatus;

/**
 * Intercepts Threads' Window.setFlags / Window.addFlags / SurfaceView.setSecure calls to allow
 * screenshots when "Allow screenshots everywhere" is enabled. Automatically yields whenever
 * App Lock or Recents &amp; screenshot privacy shield is active (reading savedValue() so pause
 * can never override security controls).
 */
public final class WindowSecurityHook {
    private WindowSecurityHook() {
    }

    public static void setFlags(Window window, int flags, int mask) {
        if (window == null) return;
        if ((flags & WindowManager.LayoutParams.FLAG_SECURE) != 0 && shouldStripSecureFlag()) {
            flags &= ~WindowManager.LayoutParams.FLAG_SECURE;
            HookStatus.counted(FamilyNames.ALLOW_SCREENSHOTS, "FLAG_SECURE stripped");
        }
        window.setFlags(flags, mask);
    }

    public static void addFlags(Window window, int flags) {
        if (window == null) return;
        if ((flags & WindowManager.LayoutParams.FLAG_SECURE) != 0 && shouldStripSecureFlag()) {
            flags &= ~WindowManager.LayoutParams.FLAG_SECURE;
            HookStatus.counted(FamilyNames.ALLOW_SCREENSHOTS, "FLAG_SECURE stripped");
            if (flags == 0) return;
        }
        window.addFlags(flags);
    }

    public static void setSurfaceSecure(SurfaceView surfaceView, boolean secure) {
        if (surfaceView == null) return;
        if (secure && shouldStripSecureFlag()) {
            HookStatus.counted(FamilyNames.ALLOW_SCREENSHOTS, "SurfaceView.setSecure stripped");
            surfaceView.setSecure(false);
            return;
        }
        surfaceView.setSecure(secure);
    }

    public static boolean shouldStripSecureFlag() {
        try {
            if (!SettingsStatus.allowScreenshots()) return false;
            HookStatus.invoked(FamilyNames.ALLOW_SCREENSHOTS);
            if (!Utils.settingsReady() || !Settings.ALLOW_SCREENSHOTS.get()) return false;
            // Privacy Shield and App Lock strictly take precedence over Allow Screenshots.
            if (isPrivacyShieldActive()) return false;
            return true;
        } catch (Throwable t) {
            HookStatus.threw(FamilyNames.ALLOW_SCREENSHOTS, "window flags", t);
            return false;
        }
    }

    /** True when either Recents Privacy Shield or App Lock is saved ON (immune to Master Pause). */
    public static boolean isPrivacyShieldActive() {
        if (!Utils.settingsReady()) return false;
        if (SettingsStatus.recentsPrivacyShield() && Settings.RECENTS_PRIVACY_SHIELD.savedValue()) return true;
        if (SettingsStatus.appLock() && Settings.APP_LOCK.savedValue()) return true;
        return false;
    }
}
