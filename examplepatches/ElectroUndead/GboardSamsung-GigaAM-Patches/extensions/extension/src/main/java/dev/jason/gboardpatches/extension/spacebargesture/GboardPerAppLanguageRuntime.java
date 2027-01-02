package dev.jason.gboardpatches.extension.spacebargesture;

import android.inputmethodservice.InputMethodService;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.text.InputType;
import android.view.inputmethod.EditorInfo;

import dev.jason.gboardpatches.extension.diagnostics.GboardLogManager;
import dev.jason.gboardpatches.extension.manualincognito.GboardManualIncognitoRuntime;

/**
 * Experimental per-app keyboard language memory runtime.
 * Passively remembers the last active Gboard language per host app package and restores it when
 * switching between apps, while strictly skipping special editors (passwords, PINs, numbers,
 * URLs, emails, ASCII-forced fields), Incognito sessions, and the IME's own package.
 */
public final class GboardPerAppLanguageRuntime {
    static final long PROGRAMMATIC_SWITCH_COOLDOWN_MS = 600L;
    private static final long MANUAL_SWIPE_SETTLE_DELAY_MS = 250L;

    private static final Handler MAIN_HANDLER = new Handler(Looper.getMainLooper());

    private static volatile String lastActivePackage;
    private static volatile boolean lastActiveEligible;
    private static volatile boolean lastActiveIncognito;
    private static volatile long lastProgrammaticSwitchAtMs;

    private GboardPerAppLanguageRuntime() {
    }

    public static void onInputViewStarting(Object inputMethodService, EditorInfo editorInfo) {
        if (!(inputMethodService instanceof InputMethodService service)) {
            return;
        }
        try {
            if (!GboardSpacebarGestureSettings.isPerAppLanguageMemoryEnabled(service)) {
                resetSessionState();
                return;
            }
            String pkg = editorInfo == null ? null : editorInfo.packageName;
            if (isIgnoredPackage(pkg, service.getPackageName())) {
                return;
            }

            boolean eligible = isEligibleEditor(editorInfo);
            boolean incognito = isIncognitoSession(editorInfo);
            String previousPkg = lastActivePackage;

            if (previousPkg != null && !previousPkg.equals(pkg)) {
                // Save the language the user finished with in the previous app before switching.
                if (lastActiveEligible && !lastActiveIncognito && !isInProgrammaticCooldown()) {
                    saveCurrentLanguageForPackage(service, previousPkg, "appSwitchOut");
                }
                lastActivePackage = pkg;
                lastActiveEligible = eligible;
                lastActiveIncognito = incognito;
                if (eligible) {
                    scheduleRestoreForPackage(service, pkg);
                }
                return;
            }

            if (previousPkg == null) {
                // First eligible session after process start: restore saved language for this app.
                lastActivePackage = pkg;
                lastActiveEligible = eligible;
                lastActiveIncognito = incognito;
                if (eligible) {
                    scheduleRestoreForPackage(service, pkg);
                }
                return;
            }

            // Same app, moving between fields: never snap back against user's manual switch,
            // and capture any manual Globe-key switch if eligible.
            lastActiveEligible = eligible;
            lastActiveIncognito = incognito;
            if (eligible && !incognito && !isInProgrammaticCooldown()) {
                saveCurrentLanguageForPackage(service, pkg, "sameAppRefresh");
            }
        } catch (Throwable ignored) {
            // Never interfere with IME startup.
        }
    }

    public static void onInputWindowHidden(Object inputMethodService) {
        if (!(inputMethodService instanceof InputMethodService service)) {
            return;
        }
        try {
            if (!GboardSpacebarGestureSettings.isPerAppLanguageMemoryEnabled(service)) {
                return;
            }
            String pkg = lastActivePackage;
            if (pkg != null && lastActiveEligible && !lastActiveIncognito && !isInProgrammaticCooldown()) {
                saveCurrentLanguageForPackage(service, pkg, "windowHidden");
            }
        } catch (Throwable ignored) {
            // Never interfere with IME teardown.
        }
    }

    public static void onManualSpacebarLanguageSwitched(InputMethodService service) {
        if (service == null) {
            return;
        }
        try {
            if (!GboardSpacebarGestureSettings.isPerAppLanguageMemoryEnabled(service)) {
                return;
            }
            String pkg = lastActivePackage;
            if (pkg == null || !lastActiveEligible || lastActiveIncognito) {
                return;
            }
            MAIN_HANDLER.postDelayed(() -> {
                try {
                    if (!GboardSpacebarGestureSettings.isPerAppLanguageMemoryEnabled(service)) {
                        return;
                    }
                    if (pkg.equals(lastActivePackage) && lastActiveEligible && !lastActiveIncognito) {
                        saveCurrentLanguageForPackage(service, pkg, "spacebarSwipe");
                    }
                } catch (Throwable ignored) {
                }
            }, MANUAL_SWIPE_SETTLE_DELAY_MS);
        } catch (Throwable ignored) {
        }
    }

    static void resetSessionState() {
        lastActivePackage = null;
        lastActiveEligible = false;
        lastActiveIncognito = false;
        lastProgrammaticSwitchAtMs = 0L;
    }

    /**
     * Dynamically ignores the IME's own package (regardless of custom package name) and core
     * Android system overlays so Settings / Clipboard Search / SystemUI never clobber app memory.
     */
    public static boolean isIgnoredPackage(String packageName, String ownImePackageName) {
        if (packageName == null) {
            return true;
        }
        String trimmed = packageName.trim();
        if (trimmed.isEmpty()) {
            return true;
        }
        if (ownImePackageName != null && ownImePackageName.equals(trimmed)) {
            return true;
        }
        return "android".equals(trimmed) || "com.android.systemui".equals(trimmed);
    }

    /**
     * Allows only standard prose/text editors. Strictly excludes passwords, PINs, numeric/phone/
     * date fields, URL/email fields, filter fields, and ASCII-forced inputs where Gboard forces
     * Latin or numeric layouts.
     */
    public static boolean isEligibleEditor(EditorInfo editorInfo) {
        if (editorInfo == null) {
            return false;
        }
        return isEligibleInputType(editorInfo.inputType, editorInfo.imeOptions);
    }

    public static boolean isEligibleInputType(int inputType, int imeOptions) {
        if (inputType == InputType.TYPE_NULL) {
            return false;
        }
        if ((imeOptions & EditorInfo.IME_FLAG_FORCE_ASCII) != 0) {
            return false;
        }
        int inputClass = inputType & InputType.TYPE_MASK_CLASS;
        if (inputClass != InputType.TYPE_CLASS_TEXT) {
            return false;
        }
        int variation = inputType & InputType.TYPE_MASK_VARIATION;
        switch (variation) {
            case InputType.TYPE_TEXT_VARIATION_PASSWORD:
            case InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD:
            case InputType.TYPE_TEXT_VARIATION_WEB_PASSWORD:
            case InputType.TYPE_TEXT_VARIATION_URI:
            case InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS:
            case InputType.TYPE_TEXT_VARIATION_WEB_EMAIL_ADDRESS:
            case InputType.TYPE_TEXT_VARIATION_FILTER:
                return false;
            default:
                return true;
        }
    }

    static boolean isIncognitoSession(EditorInfo editorInfo) {
        boolean stockIncognito = editorInfo != null
                && (editorInfo.imeOptions & EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING) != 0;
        return GboardManualIncognitoRuntime.applyIncognitoPredicate(stockIncognito);
    }

    private static boolean isInProgrammaticCooldown() {
        long last = lastProgrammaticSwitchAtMs;
        if (last <= 0L) {
            return false;
        }
        long elapsed = SystemClock.uptimeMillis() - last;
        return elapsed >= 0L && elapsed < PROGRAMMATIC_SWITCH_COOLDOWN_MS;
    }

    private static void saveCurrentLanguageForPackage(
            InputMethodService service, String pkg, String reason) {
        String currentTag = GboardSpacebarLanguageNavigator.resolveCurrentLanguageTag(service);
        String normalized = GboardSpacebarLanguageNavigator.normalizeLanguageTag(currentTag);
        if (normalized == null) {
            return;
        }
        GboardPerAppLanguageStore.put(service, pkg, normalized);
        if (GboardLogManager.isEnabled()) {
            GboardLogManager.log("PerAppLang",
                    "save[" + reason + "] pkg=" + pkg + " lang=" + normalized);
        }
    }

    private static void scheduleRestoreForPackage(InputMethodService service, String pkg) {
        String savedTag = GboardPerAppLanguageStore.get(service, pkg);
        if (savedTag == null) {
            return;
        }
        MAIN_HANDLER.post(() -> {
            try {
                if (!GboardSpacebarGestureSettings.isPerAppLanguageMemoryEnabled(service)) {
                    return;
                }
                if (!pkg.equals(lastActivePackage) || !lastActiveEligible) {
                    return;
                }
                GboardSpacebarLanguageNavigator.SwitchResult result =
                        GboardSpacebarLanguageNavigator.switchToLanguageTag(service, savedTag);
                if (result == GboardSpacebarLanguageNavigator.SwitchResult.SWITCHED) {
                    lastProgrammaticSwitchAtMs = SystemClock.uptimeMillis();
                } else if (result == GboardSpacebarLanguageNavigator.SwitchResult.NOT_FOUND) {
                    // User removed this language from Gboard; prune stale entry quietly.
                    GboardPerAppLanguageStore.remove(service, pkg);
                }
                if (GboardLogManager.isEnabled()) {
                    GboardLogManager.log("PerAppLang",
                            "restore pkg=" + pkg + " target=" + savedTag + " result=" + result);
                }
            } catch (Throwable ignored) {
            }
        });
    }
}
