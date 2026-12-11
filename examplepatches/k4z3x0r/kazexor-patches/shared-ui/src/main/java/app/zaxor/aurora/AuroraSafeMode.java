/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.aurora;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.widget.Toast;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Universal 1-Tap X0R Safe Mode / Master Pause engine shared across all KazeXor patched apps.
 *
 * <p>Allows users to temporarily pause non-essential visual/runtime hooks with a single tap
 * (for urgent calls, troubleshooting stock vs. patched behavior, or thermal/battery relief)
 * while preserving every saved toggle and preference intact for instant 1-tap restoration.</p>
 */
public final class AuroraSafeMode {
    private AuroraSafeMode() { }

    public static final String KEY_SAFE_MODE = "aurora_x0r_safe_mode";

    public interface AppSafeModeHandler {
        void onSafeModeChanged(Context ctx, boolean safeModeEnabled);
    }

    private static volatile boolean hydrated;
    private static volatile boolean cachedEnabled;
    private static final Map<String, AppSafeModeHandler> HANDLERS = new ConcurrentHashMap<>();

    /** Registers an app-specific handler synced whenever Safe Mode is toggled. */
    public static void registerAppHandler(String appKey, AppSafeModeHandler handler) {
        if (appKey == null || appKey.trim().isEmpty()) return;
        if (handler == null) {
            HANDLERS.remove(appKey.trim());
        } else {
            HANDLERS.put(appKey.trim(), handler);
        }
    }

    /** Fast lock-free check for hot hook paths (reads cached flag after first hydration). */
    public static boolean isActive() {
        return cachedEnabled;
    }

    /** Hydrates from private Aurora SharedPreferences once and returns live Safe Mode state. */
    public static boolean isEnabled(Context ctx) {
        if (!hydrated && ctx != null) {
            try {
                SharedPreferences sp = ctx.getApplicationContext() != null
                    ? ctx.getApplicationContext().getSharedPreferences(AuroraConfig.PREFS_NAME, Context.MODE_PRIVATE)
                    : ctx.getSharedPreferences(AuroraConfig.PREFS_NAME, Context.MODE_PRIVATE);
                cachedEnabled = sp.getBoolean(KEY_SAFE_MODE, false);
                hydrated = true;
            } catch (Throwable ignored) {
                hydrated = true;
            }
        }
        return cachedEnabled;
    }

    /** Persists Safe Mode state and dispatches synchronously to all registered app handlers. */
    public static void setEnabled(Context ctx, boolean enabled) {
        cachedEnabled = enabled;
        hydrated = true;
        if (ctx != null) {
            try {
                Context appCtx = ctx.getApplicationContext() != null ? ctx.getApplicationContext() : ctx;
                appCtx.getSharedPreferences(AuroraConfig.PREFS_NAME, Context.MODE_PRIVATE)
                    .edit()
                    .putBoolean(KEY_SAFE_MODE, enabled)
                    .apply();
            } catch (Throwable ignored) { }
        }
        for (AppSafeModeHandler handler : HANDLERS.values()) {
            try {
                handler.onSafeModeChanged(ctx, enabled);
            } catch (Throwable ignored) { }
        }
    }

    /** Resets cached state for pure-JVM unit tests. */
    public static void resetForTests() {
        cachedEnabled = false;
        hydrated = false;
        HANDLERS.clear();
    }

    /** Opens the Aurora v5.0 Spatial Glass Safe Mode control modal with dual ON/OFF explanations. */
    public static Dialog showSafeModeSheet(Activity activity, AuroraTokens.BrandSpec brand,
            Runnable onStateChanged) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return null;
        String lang = AuroraI18n.resolveForAurora(activity, false);
        boolean vi = "vi".equals(lang);
        boolean active = isEnabled(activity);

        String title = vi ? "Chế Độ An Toàn 1 Chạm (Safe Mode)" : "1-Tap X0R Safe Mode";
        String whenOn = vi
            ? "Tạm nghỉ toàn bộ hook giao diện & mở rộng không thiết yếu để đưa ứng dụng về trạng thái nhẹ, ổn định tối đa (hữu ích khi gọi gấp hoặc kiểm tra lỗi gốc vs bản vá). Mọi cài đặt đã lưu vẫn được giữ nguyên 100%."
            : "Temporarily pauses non-essential runtime & visual hooks for maximum stability (ideal for urgent calls or isolating stock vs. patched behavior). All saved toggles and preferences stay 100% intact.";
        String whenOff = vi
            ? "Toàn bộ tính năng KazeXor X0R hoạt động đầy đủ theo đúng công tắc bạn đã bật trong bảng điều khiển."
            : "All enabled KazeXor X0R suites run normally with your configured settings and visual effects.";

        return AuroraComponents.showFeatureBehaviorModal(activity, brand, title, active, true,
            whenOn, whenOff, () -> {
                boolean next = !isEnabled(activity);
                setEnabled(activity, next);
                Toast.makeText(activity, next
                    ? (vi ? "Đã BẬT Chế Độ An Toàn — cấu hình gốc vẫn được bảo toàn"
                        : "X0R Safe Mode ENABLED — all settings preserved")
                    : (vi ? "Đã TẮT Chế Độ An Toàn — toàn bộ tính năng X0R hoạt động lại"
                        : "X0R Safe Mode DISABLED — full X0R features restored"),
                    Toast.LENGTH_SHORT).show();
                if (onStateChanged != null) onStateChanged.run();
            });
    }
}
