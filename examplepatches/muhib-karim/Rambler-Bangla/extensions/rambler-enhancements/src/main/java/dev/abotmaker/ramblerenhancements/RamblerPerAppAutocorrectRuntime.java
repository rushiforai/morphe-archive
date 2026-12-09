/*
 * Per-app auto-correction override and opt-in automation intent controller for Rambler Bangla.
 *
 * Copyright (C) 2026 muhib-karim & Rambler Bangla contributors
 * Licensed under the GNU General Public License v3.0. See LICENSE and ATTRIBUTION.md.
 */
package dev.abotmaker.ramblerenhancements;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.inputmethod.EditorInfo;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.atomic.AtomicLong;
import java.util.regex.Pattern;

/**
 * Runtime controller invoked from {@code LatinIme}'s auto-correction decision method
 * ({@code LatinIme.y(EditorInfo, ypu)} in Gboard 18.5.4) to disable auto-correction in
 * user-selected apps (or globally via quick toggle / opt-in automation intent) while keeping
 * suggestion strip predictions, swipe typing, and Rambler Bangla dictation fully active.
 */
public final class RamblerPerAppAutocorrectRuntime {
    private static final String TAG = "RamblerAutocorrect";

    public static final String ACTION_SET_AUTOCORRECT =
            "dev.abotmaker.ramblerenhancements.SET_AUTOCORRECT";
    public static final String EXTRA_ENABLED = "enabled";
    public static final String EXTRA_MODE = "mode";
    public static final String EXTRA_DISABLE_PACKAGE = "disable_package";
    public static final String EXTRA_ENABLE_PACKAGE = "enable_package";

    public static final int MAX_PACKAGES = 200;

    private static final Pattern VALID_PACKAGE_NAME =
            Pattern.compile("^[a-zA-Z][a-zA-Z0-9_]*(\\.[a-zA-Z0-9_]+)+$");

    private static final class PolicySnapshot {
        final boolean enabled;
        final String mode;
        final Set<String> packages;
        final boolean intentsEnabled;

        PolicySnapshot(
                boolean enabled,
                String mode,
                Set<String> packages,
                boolean intentsEnabled) {
            this.enabled = enabled;
            this.mode = mode;
            this.packages = packages;
            this.intentsEnabled = intentsEnabled;
        }
    }

    private static final Object RECEIVER_LOCK = new Object();
    private static final AtomicLong CACHE_GENERATION = new AtomicLong(0L);
    private static volatile PolicySnapshot cachedPolicy;
    private static volatile BroadcastReceiver registeredReceiver;
    private static volatile Context registeredReceiverContext;

    private RamblerPerAppAutocorrectRuntime() {
    }

    /**
     * Entrypoint invoked directly from injected Smali at entry of {@code LatinIme}'s
     * auto-correction eligibility check.
     *
     * @return {@code true} to force auto-correction OFF for this input session; {@code false} to
     *         preserve stock Gboard behavior.
     */
    public static boolean shouldDisableAutocorrect(EditorInfo editorInfo) {
        try {
            if (!RamblerDynamicConfig.FEATURE_PER_APP_AUTOCORRECT) {
                return false;
            }
            return shouldDisableAutocorrect(RamblerFlagRuntime.resolveContext(), editorInfo);
        } catch (Throwable err) {
            logWarningSafely("shouldDisableAutocorrect failed; falling back to stock", err);
            return false;
        }
    }

    /** Testable overload with explicit {@link Context}. */
    public static boolean shouldDisableAutocorrect(Context context, EditorInfo editorInfo) {
        if (context == null) {
            return false;
        }
        PolicySnapshot policy = getOrLoadPolicy(context);
        syncAutomationReceiverIfNeeded(context, policy.intentsEnabled);
        if (!policy.enabled) {
            return false;
        }
        if (RamblerEnhancementsSettings.AUTOCORRECT_MODE_FORCE_OFF.equals(policy.mode)) {
            return true;
        }
        String pkg = extractPackageName(editorInfo);
        if (pkg.isEmpty()) {
            return false;
        }
        if (RamblerEnhancementsSettings.AUTOCORRECT_MODE_ALLOW_ONLY.equals(policy.mode)) {
            return !policy.packages.contains(pkg);
        }
        return policy.packages.contains(pkg);
    }

    public static void invalidateCache() {
        CACHE_GENERATION.incrementAndGet();
        cachedPolicy = null;
    }

    public static void syncAutomationReceiver(Context context) {
        if (context == null) {
            return;
        }
        PolicySnapshot policy = getOrLoadPolicy(context);
        syncAutomationReceiverIfNeeded(context, policy.intentsEnabled);
    }

    public static void resetForTesting() {
        CACHE_GENERATION.incrementAndGet();
        cachedPolicy = null;
        unregisterAutomationReceiverSafely();
    }

    public static String normalizePackageName(String raw) {
        if (raw == null) {
            return "";
        }
        String trimmed = raw.trim().toLowerCase(Locale.ROOT);
        if (trimmed.length() < 3 || trimmed.length() > 128) {
            return "";
        }
        return VALID_PACKAGE_NAME.matcher(trimmed).matches() ? trimmed : "";
    }

    public static Set<String> parsePackageSet(String csvOrNewlines) {
        if (csvOrNewlines == null || csvOrNewlines.trim().isEmpty()) {
            return Collections.emptySet();
        }
        LinkedHashSet<String> out = new LinkedHashSet<String>();
        String[] tokens = csvOrNewlines.split("[,;\\s]+");
        for (String token : tokens) {
            String normalized = normalizePackageName(token);
            if (!normalized.isEmpty()) {
                out.add(normalized);
                if (out.size() >= MAX_PACKAGES) {
                    break;
                }
            }
        }
        return Collections.unmodifiableSet(out);
    }

    public static String serializePackageSet(Set<String> packages) {
        if (packages == null || packages.isEmpty()) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        int count = 0;
        for (String raw : packages) {
            String normalized = normalizePackageName(raw);
            if (normalized.isEmpty()) {
                continue;
            }
            if (sb.length() > 0) {
                sb.append('\n');
            }
            sb.append(normalized);
            count++;
            if (count >= MAX_PACKAGES) {
                break;
            }
        }
        return sb.toString();
    }

    /**
     * Handles an opt-in Tasker / MacroDroid / Termux automation broadcast intent.
     *
     * <p>Strictly fail-closed: returns {@code false} without modifying state unless the user
     * explicitly enabled automation intent control in settings.</p>
     */
    public static boolean handleAutomationIntent(Context context, Intent intent) {
        if (context == null || intent == null) {
            return false;
        }
        if (!ACTION_SET_AUTOCORRECT.equals(intent.getAction())) {
            return false;
        }
        if (!RamblerEnhancementsSettings.readPerAppAutocorrectIntentsEnabled(context)) {
            return false;
        }
        try {
            boolean mutated = false;
            String rawMode = intent.getStringExtra(EXTRA_MODE);
            if (rawMode != null && !rawMode.trim().isEmpty()) {
                String m = rawMode.trim().toLowerCase(Locale.ROOT);
                if ("off".equals(m) || "force_off".equals(m) || "disable_all".equals(m)) {
                    RamblerEnhancementsSettings.writePerAppAutocorrectEnabled(context, true);
                    RamblerEnhancementsSettings.writePerAppAutocorrectMode(
                            context, RamblerEnhancementsSettings.AUTOCORRECT_MODE_FORCE_OFF);
                    mutated = true;
                } else if ("per_app".equals(m) || "blacklist".equals(m) || "disable_selected".equals(m)) {
                    RamblerEnhancementsSettings.writePerAppAutocorrectEnabled(context, true);
                    RamblerEnhancementsSettings.writePerAppAutocorrectMode(
                            context, RamblerEnhancementsSettings.AUTOCORRECT_MODE_DISABLE_SELECTED);
                    mutated = true;
                } else if ("allow_only".equals(m) || "whitelist".equals(m)) {
                    RamblerEnhancementsSettings.writePerAppAutocorrectEnabled(context, true);
                    RamblerEnhancementsSettings.writePerAppAutocorrectMode(
                            context, RamblerEnhancementsSettings.AUTOCORRECT_MODE_ALLOW_ONLY);
                    mutated = true;
                } else if ("stock".equals(m) || "normal".equals(m) || "on".equals(m)) {
                    RamblerEnhancementsSettings.writePerAppAutocorrectEnabled(context, false);
                    mutated = true;
                }
            } else if (intent.hasExtra(EXTRA_ENABLED)) {
                Boolean parsedEnabled = readStrictBooleanExtra(intent, EXTRA_ENABLED);
                if (parsedEnabled != null) {
                    if (!parsedEnabled.booleanValue()) {
                        RamblerEnhancementsSettings.writePerAppAutocorrectEnabled(context, true);
                        RamblerEnhancementsSettings.writePerAppAutocorrectMode(
                                context, RamblerEnhancementsSettings.AUTOCORRECT_MODE_FORCE_OFF);
                    } else {
                        RamblerEnhancementsSettings.writePerAppAutocorrectEnabled(context, false);
                    }
                    mutated = true;
                }
            }

            String addPkg = normalizePackageName(intent.getStringExtra(EXTRA_DISABLE_PACKAGE));
            if (!addPkg.isEmpty()) {
                LinkedHashSet<String> updated = new LinkedHashSet<String>(
                        parsePackageSet(RamblerEnhancementsSettings.readPerAppAutocorrectPackages(context)));
                if (updated.size() < MAX_PACKAGES && updated.add(addPkg)) {
                    RamblerEnhancementsSettings.writePerAppAutocorrectPackages(
                            context, serializePackageSet(updated));
                    mutated = true;
                }
            }

            String removePkg = normalizePackageName(intent.getStringExtra(EXTRA_ENABLE_PACKAGE));
            if (!removePkg.isEmpty()) {
                LinkedHashSet<String> updated = new LinkedHashSet<String>(
                        parsePackageSet(RamblerEnhancementsSettings.readPerAppAutocorrectPackages(context)));
                if (updated.remove(removePkg)) {
                    RamblerEnhancementsSettings.writePerAppAutocorrectPackages(
                            context, serializePackageSet(updated));
                    mutated = true;
                }
            }

            if (mutated) {
                invalidateCache();
            }
            return mutated;
        } catch (Throwable err) {
            logWarningSafely("Failed handling automation intent", err);
            return false;
        }
    }

    private static Boolean readStrictBooleanExtra(Intent intent, String key) {
        Bundle extras = intent.getExtras();
        if (extras == null || !extras.containsKey(key)) {
            return null;
        }
        @SuppressWarnings("deprecation")
        Object raw = extras.get(key);
        if (raw instanceof Boolean) {
            return (Boolean) raw;
        }
        if (raw instanceof String) {
            String s = ((String) raw).trim().toLowerCase(Locale.ROOT);
            if ("true".equals(s)) {
                return Boolean.TRUE;
            }
            if ("false".equals(s)) {
                return Boolean.FALSE;
            }
        }
        return null;
    }

    private static PolicySnapshot getOrLoadPolicy(Context context) {
        PolicySnapshot snap = cachedPolicy;
        if (snap != null) {
            return snap;
        }
        long gen = CACHE_GENERATION.get();
        boolean enabled = RamblerEnhancementsSettings.readPerAppAutocorrectEnabled(context);
        String mode = RamblerEnhancementsSettings.readPerAppAutocorrectMode(context);
        Set<String> pkgs = parsePackageSet(
                RamblerEnhancementsSettings.readPerAppAutocorrectPackages(context));
        boolean intentsEnabled =
                RamblerEnhancementsSettings.readPerAppAutocorrectIntentsEnabled(context);
        PolicySnapshot loaded = new PolicySnapshot(enabled, mode, pkgs, intentsEnabled);
        // Never cache Direct Boot (locked CE) reads or stale snapshots raced by invalidateCache().
        if (RamblerEnhancementsSettings.isCredentialStorageUnlocked(context)
                && CACHE_GENERATION.get() == gen) {
            cachedPolicy = loaded;
        }
        return loaded;
    }

    private static String extractPackageName(EditorInfo editorInfo) {
        if (editorInfo != null && editorInfo.packageName != null) {
            String normalized = normalizePackageName(editorInfo.packageName);
            if (!normalized.isEmpty()) {
                return normalized;
            }
        }
        return normalizePackageName(RamblerFlagRuntime.getActivePackageName());
    }

    private static void syncAutomationReceiverIfNeeded(Context context, boolean shouldRegister) {
        if (shouldRegister) {
            if (registeredReceiver != null) {
                return;
            }
            synchronized (RECEIVER_LOCK) {
                if (registeredReceiver != null) {
                    return;
                }
                Context appCtx = context.getApplicationContext();
                Context target = appCtx != null ? appCtx : context;
                BroadcastReceiver receiver = new BroadcastReceiver() {
                    @Override
                    public void onReceive(Context recvContext, Intent intent) {
                        handleAutomationIntent(recvContext != null ? recvContext : target, intent);
                    }
                };
                try {
                    IntentFilter filter = new IntentFilter(ACTION_SET_AUTOCORRECT);
                    if (Build.VERSION.SDK_INT >= 33) {
                        target.registerReceiver(receiver, filter, Context.RECEIVER_EXPORTED);
                    } else {
                        target.registerReceiver(receiver, filter);
                    }
                    registeredReceiver = receiver;
                    registeredReceiverContext = target;
                } catch (Throwable err) {
                    logWarningSafely("Could not register automation broadcast receiver", err);
                }
            }
        } else if (registeredReceiver != null) {
            unregisterAutomationReceiverSafely();
        }
    }

    private static void unregisterAutomationReceiverSafely() {
        synchronized (RECEIVER_LOCK) {
            BroadcastReceiver receiver = registeredReceiver;
            Context target = registeredReceiverContext;
            registeredReceiver = null;
            registeredReceiverContext = null;
            if (receiver != null && target != null) {
                try {
                    target.unregisterReceiver(receiver);
                } catch (Throwable ignored) {
                    // Receiver already unregistered or test context torn down.
                }
            }
        }
    }

    private static void logWarningSafely(String msg, Throwable err) {
        try {
            Log.w(TAG, msg, err);
        } catch (Throwable ignored) {
            // Never propagate logging issues into Gboard.
        }
    }
}
