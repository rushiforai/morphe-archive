/*
 * Per-app auto-correction override and opt-in automation intent controller for Rambler Bangla.
 * Copyright (C) 2026 muhib-karim & Rambler Bangla contributors (GPL-3.0).
 */
package dev.abotmaker.ramblerenhancements;

import static dev.abotmaker.ramblerenhancements.RamblerEnhancementsSettings.*;

import android.content.*;
import android.os.*;
import android.view.inputmethod.EditorInfo;

import java.util.*;
import java.util.concurrent.atomic.AtomicLong;
import java.util.regex.Pattern;

/** Runtime controller disabling auto-correction in user-selected apps or via broadcast intent. */
public final class RamblerPerAppAutocorrectRuntime {
    public static final String ACTION_SET_AUTOCORRECT = "dev.abotmaker.ramblerenhancements.SET_AUTOCORRECT";
    public static final String EXTRA_ENABLED = "enabled", EXTRA_MODE = "mode",
            EXTRA_DISABLE_PACKAGE = "disable_package", EXTRA_ENABLE_PACKAGE = "enable_package";
    public static final int MAX_PACKAGES = 200;

    private static final Pattern VALID_PACKAGE_NAME = Pattern.compile("^[a-zA-Z][a-zA-Z0-9_]*(\\.[a-zA-Z0-9_]+)+$");

    private static final class PolicySnapshot {
        final boolean enabled, intentsEnabled;
        final String mode;
        final Set<String> packages;

        PolicySnapshot(boolean en, String m, Set<String> pkgs, boolean intents) {
            enabled = en;
            mode = m;
            packages = pkgs;
            intentsEnabled = intents;
        }
    }

    private static final Object RECEIVER_LOCK = new Object();
    private static final AtomicLong CACHE_GENERATION = new AtomicLong(0L);
    private static volatile PolicySnapshot cachedPolicy;
    private static volatile BroadcastReceiver registeredReceiver;
    private static volatile Context registeredReceiverContext;

    private RamblerPerAppAutocorrectRuntime() {}

    public static boolean shouldDisableAutocorrect(EditorInfo editorInfo) {
        try {
            return RamblerDynamicConfig.FEATURE_PER_APP_AUTOCORRECT
                    && shouldDisableAutocorrect(RamblerFlagRuntime.resolveContext(), editorInfo);
        } catch (Throwable err) {
            warn("shouldDisableAutocorrect failed; falling back to stock", err);
            return false;
        }
    }

    public static boolean shouldDisableAutocorrect(Context context, EditorInfo editorInfo) {
        if (context == null) return false;
        PolicySnapshot policy = getOrLoadPolicy(context);
        syncAutomationReceiverIfNeeded(context, policy.intentsEnabled);
        if (!policy.enabled) return false;
        if (AUTOCORRECT_MODE_FORCE_OFF.equals(policy.mode)) return true;
        String pkg = extractPackageName(editorInfo);
        if (pkg.isEmpty()) return false;
        return AUTOCORRECT_MODE_ALLOW_ONLY.equals(policy.mode)
                ? !policy.packages.contains(pkg) : policy.packages.contains(pkg);
    }

    public static void invalidateCache() { CACHE_GENERATION.incrementAndGet(); cachedPolicy = null; }

    public static void syncAutomationReceiver(Context context) {
        if (context != null) syncAutomationReceiverIfNeeded(context, getOrLoadPolicy(context).intentsEnabled);
    }

    public static void resetForTesting() { invalidateCache(); unregisterAutomationReceiverSafely(); }

    public static String normalizePackageName(String raw) {
        if (raw == null) return "";
        String trimmed = raw.trim().toLowerCase(Locale.ROOT);
        return (trimmed.length() >= 3 && trimmed.length() <= 128 && VALID_PACKAGE_NAME.matcher(trimmed).matches()) ? trimmed : "";
    }

    public static Set<String> parsePackageSet(String csvOrNewlines) {
        if (isBlank(csvOrNewlines)) return Collections.emptySet();
        LinkedHashSet<String> out = new LinkedHashSet<>();
        for (String token : csvOrNewlines.split("[,;\\s]+")) {
            String normalized = normalizePackageName(token);
            if (!normalized.isEmpty()) {
                out.add(normalized);
                if (out.size() >= MAX_PACKAGES) break;
            }
        }
        return Collections.unmodifiableSet(out);
    }

    public static String serializePackageSet(Set<String> packages) {
        if (packages == null || packages.isEmpty()) return "";
        StringBuilder sb = new StringBuilder();
        int count = 0;
        for (String raw : packages) {
            String normalized = normalizePackageName(raw);
            if (normalized.isEmpty()) continue;
            if (sb.length() > 0) sb.append('\n');
            sb.append(normalized);
            if (++count >= MAX_PACKAGES) break;
        }
        return sb.toString();
    }

    public static boolean handleAutomationIntent(Context context, Intent intent) {
        if (context == null || intent == null || !ACTION_SET_AUTOCORRECT.equals(intent.getAction())
                || !readPerAppAutocorrectIntentsEnabled(context)) return false;
        try {
            boolean mutated = applyModeOrEnabledExtra(context, intent);
            mutated |= mutatePackageExtra(context, intent.getStringExtra(EXTRA_DISABLE_PACKAGE), true);
            mutated |= mutatePackageExtra(context, intent.getStringExtra(EXTRA_ENABLE_PACKAGE), false);
            if (mutated) invalidateCache();
            return mutated;
        } catch (Throwable err) {
            warn("Failed handling automation intent", err);
            return false;
        }
    }

    private static boolean applyModeOrEnabledExtra(Context context, Intent intent) {
        String rawMode = intent.getStringExtra(EXTRA_MODE);
        if (!isBlank(rawMode)) {
            return switch (rawMode.trim().toLowerCase(Locale.ROOT)) {
                case "off", "force_off", "disable_all" -> setMode(context, AUTOCORRECT_MODE_FORCE_OFF);
                case "per_app", "blacklist", "disable_selected" -> setMode(context, AUTOCORRECT_MODE_DISABLE_SELECTED);
                case "allow_only", "whitelist" -> setMode(context, AUTOCORRECT_MODE_ALLOW_ONLY);
                case "stock", "normal", "on" -> { writePerAppAutocorrectEnabled(context, false); yield true; }
                default -> false;
            };
        }
        Boolean enabled = intent.hasExtra(EXTRA_ENABLED) ? readStrictBooleanExtra(intent, EXTRA_ENABLED) : null;
        if (enabled == null) return false;
        if (!enabled) return setMode(context, AUTOCORRECT_MODE_FORCE_OFF);
        writePerAppAutocorrectEnabled(context, false);
        return true;
    }

    private static boolean setMode(Context context, String mode) {
        writePerAppAutocorrectEnabled(context, true);
        writePerAppAutocorrectMode(context, mode);
        return true;
    }

    private static boolean mutatePackageExtra(Context context, String rawPkg, boolean add) {
        String pkg = normalizePackageName(rawPkg);
        if (pkg.isEmpty()) return false;
        LinkedHashSet<String> updated = new LinkedHashSet<>(parsePackageSet(readPerAppAutocorrectPackages(context)));
        boolean changed = add ? (updated.size() < MAX_PACKAGES && updated.add(pkg)) : updated.remove(pkg);
        if (changed) writePerAppAutocorrectPackages(context, serializePackageSet(updated));
        return changed;
    }

    private static Boolean readStrictBooleanExtra(Intent intent, String key) {
        Bundle extras = intent.getExtras();
        if (extras == null || !extras.containsKey(key)) return null;
        @SuppressWarnings("deprecation") Object raw = extras.get(key);
        if (raw instanceof Boolean b) return b;
        if (raw instanceof String s) {
            String lower = s.trim().toLowerCase(Locale.ROOT);
            return "true".equals(lower) ? Boolean.TRUE : "false".equals(lower) ? Boolean.FALSE : null;
        }
        return null;
    }

    private static PolicySnapshot getOrLoadPolicy(Context context) {
        PolicySnapshot snap = cachedPolicy;
        if (snap != null) return snap;
        long gen = CACHE_GENERATION.get();
        PolicySnapshot loaded = new PolicySnapshot(
                readPerAppAutocorrectEnabled(context),
                readPerAppAutocorrectMode(context),
                parsePackageSet(readPerAppAutocorrectPackages(context)),
                readPerAppAutocorrectIntentsEnabled(context));
        if (isCredentialStorageUnlocked(context) && CACHE_GENERATION.get() == gen) cachedPolicy = loaded;
        return loaded;
    }

    private static String extractPackageName(EditorInfo editorInfo) {
        String fromEditor = editorInfo != null ? normalizePackageName(editorInfo.packageName) : "";
        return !fromEditor.isEmpty() ? fromEditor : normalizePackageName(RamblerFlagRuntime.getActivePackageName());
    }

    private static void syncAutomationReceiverIfNeeded(Context context, boolean shouldRegister) {
        if (!shouldRegister) {
            if (registeredReceiver != null) unregisterAutomationReceiverSafely();
            return;
        }
        if (registeredReceiver != null) return;
        synchronized (RECEIVER_LOCK) {
            if (registeredReceiver != null) return;
            Context target = context.getApplicationContext() != null ? context.getApplicationContext() : context;
            BroadcastReceiver receiver = new BroadcastReceiver() {
                @Override public void onReceive(Context recvContext, Intent intent) {
                    handleAutomationIntent(recvContext != null ? recvContext : target, intent);
                }
            };
            try {
                IntentFilter filter = new IntentFilter(ACTION_SET_AUTOCORRECT);
                if (Build.VERSION.SDK_INT >= 33) target.registerReceiver(receiver, filter, Context.RECEIVER_EXPORTED);
                else target.registerReceiver(receiver, filter);
                registeredReceiver = receiver;
                registeredReceiverContext = target;
            } catch (Throwable err) { warn("Could not register automation broadcast receiver", err); }
        }
    }

    private static void unregisterAutomationReceiverSafely() {
        synchronized (RECEIVER_LOCK) {
            BroadcastReceiver receiver = registeredReceiver;
            Context target = registeredReceiverContext;
            registeredReceiver = null;
            registeredReceiverContext = null;
            if (receiver != null && target != null) try { target.unregisterReceiver(receiver); } catch (Throwable ignored) {}
        }
    }
}
