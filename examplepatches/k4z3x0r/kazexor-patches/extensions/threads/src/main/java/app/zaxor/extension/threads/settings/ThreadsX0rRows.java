/*
 * Copyright 2026 KazeXor Patches contributors (Threads X0R)
 * Licensed under GPL-3.0.
 */
package app.zaxor.extension.threads.settings;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.os.Bundle;
import android.preference.EditTextPreference;
import android.preference.ListPreference;
import android.preference.Preference;
import android.text.InputType;
import android.text.method.PasswordTransformationMethod;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import java.util.function.Predicate;

import app.zaxor.extension.threads.feed.DefaultFeedTab;
import app.zaxor.extension.threads.feed.FeedFilterSettings;
import app.zaxor.extension.threads.feed.VideoAudio;
import app.zaxor.extension.threads.feed.VideoPlayback;
import app.zaxor.extension.threads.misc.ShareDomainSettings;
import app.zaxor.extension.threads.shared.L10n;
import app.zaxor.extension.threads.shared.Utils;
import app.zaxor.extension.threads.shared.diagnostics.HookStatus;
import app.zaxor.extension.threads.shared.settings.StringSetting;
import app.zaxor.extension.threads.system.ConsciousUsageGate;
import app.zaxor.extension.threads.system.LocalNotesVault;
import app.zaxor.extension.threads.system.MediaCacheCleaner;
import app.zaxor.extension.threads.system.ThreadsAppLock;
import app.zaxor.extension.threads.system.ThreadsProxy;
import app.zaxor.extension.threads.system.ThreadsWaveVController;
import app.zaxor.extension.threads.system.ThreadsWindowController;
import app.zaxor.extension.threads.system.ThreadsX0rSettings;
import app.zaxor.extension.threads.theme.AccentColors;
import app.zaxor.extension.threads.theme.ThemePalettes;

/**
 * Themed Threads X0R settings rows (pickers, text dialogs, PIN setup, local stats, cache cleaner).
 *
 * <p>Delegates persistence to the framework {@link ListPreference} / {@link EditTextPreference}
 * so {@code AbstractPreferenceFragment.onPreferenceChanged} always observes the true prior
 * {@code Setting.savedValue()} and accurately tracks restart-pending state (e.g. Dark Palette,
 * UI Font Scale, Proxy host/port).
 */
@SuppressWarnings("deprecation")
final class ThreadsX0rRows {
    private ThreadsX0rRows() {
    }

    static EditTextPreference feedFilterPatternsRow(Context context) {
        return textRow(context, FeedFilterSettings.FEED_FILTER_PATTERNS, SettingsIcons.BLOCK,
                L10n.t("Feed post filter rules"),
                L10n.t("One rule per line or comma-separated: words, #hashtags, @username, or /regex/."),
                L10n.t("Words, #hashtags, @username, or /regex/ — matched case-insensitively."),
                false, false, false, null, null);
    }

    static ListPreference videoSpeedRow(Context context) {
        String[] values = {"0.5", "0.75", "1.0", "1.25", "1.5", "1.75", "2.0"};
        CharSequence[] entries = {
                L10n.isolate("0.5x"),
                L10n.isolate("0.75x"),
                L10n.isolate("1.0x"),
                L10n.isolate("1.25x"),
                L10n.isolate("1.5x"),
                L10n.isolate("1.75x"),
                L10n.isolate("2.0x")
        };
        return listRow(context, VideoPlayback.SPEED_PRESET, SettingsIcons.PLAY,
                L10n.t("Video speed preset"), entries, values, null);
    }

    static ListPreference videoAudioModeRow(Context context) {
        String[] values = {
                VideoAudio.MODE_DEFAULT,
                VideoAudio.MODE_START_UNMUTED,
                VideoAudio.MODE_ALWAYS_UNMUTED,
                VideoAudio.MODE_ALWAYS_MUTED
        };
        CharSequence[] entries = {
                L10n.t("Default (unchanged)"),
                L10n.t("Start unmuted (tap still mutes)"),
                L10n.t("Always unmuted"),
                L10n.t("Always muted")
        };
        return listRow(context, VideoAudio.AUDIO_MODE, SettingsIcons.PLAY,
                L10n.t("Video audio behavior"), entries, values, null);
    }

    static ListPreference defaultFeedTabRow(Context context) {
        String[] values = {
                DefaultFeedTab.TAB_FOLLOWING,
                DefaultFeedTab.TAB_FOR_YOU,
                DefaultFeedTab.TAB_GHOST_POSTS
        };
        CharSequence[] entries = {
                L10n.t("Following"),
                L10n.t("For you"),
                L10n.t("Ghost posts")
        };
        return listRow(context, DefaultFeedTab.DEFAULT_FEED_TAB, SettingsIcons.FEED,
                L10n.t("Default home feed tab"), entries, values, null);
    }

    static ListPreference dailyUsageLimitRow(Context context) {
        String[] values = {"15", "30", "45", "60", "90", "120"};
        CharSequence[] entries = {
                L10n.t("15 minutes"),
                L10n.t("30 minutes"),
                L10n.t("45 minutes"),
                L10n.t("60 minutes"),
                L10n.t("90 minutes"),
                L10n.t("120 minutes")
        };
        return listRow(context, ThreadsX0rSettings.USAGE_DAILY_LIMIT_MIN, SettingsIcons.CLOCK,
                L10n.t("Daily usage limit"), entries, values, null);
    }

    static Preference dailyUsageStatusRow(Context context) {
        ActionRow row = new ActionRow(context);
        row.setKey("zaxor_threads_action_usage_status");
        row.setIcon(SettingsIcons.icon(context, SettingsIcons.CLOCK, ScreenColors.DEFAULT.activeHeading()));
        row.setTitle(L10n.t("Today's Threads usage"));
        row.setSummary(formatUsageSummary());
        row.setOnPreferenceClickListener(p -> {
            ConsciousUsageGate.resetToday();
            row.setSummary(formatUsageSummary());
            Toast.makeText(context, L10n.t(context, "Today's usage timer was reset."), Toast.LENGTH_SHORT).show();
            return true;
        });
        return row;
    }

    private static String formatUsageSummary() {
        return L10n.f("Used %1$d min today (limit: %2$d min). Tap to reset today's timer.",
                ConsciousUsageGate.todayMinutes(), ConsciousUsageGate.limitMinutes());
    }

    static ListPreference grayscaleStrengthRow(Context context, Activity activity, Runnable onApplied) {
        String[] values = {"100", "70", "40"};
        CharSequence[] entries = {
                L10n.t("100% Full monochrome (E-ink)"),
                L10n.t("70% Soft muted"),
                L10n.t("40% Subtle desaturation")
        };
        return listRow(context, ThreadsX0rSettings.GRAYSCALE_STRENGTH, SettingsIcons.MOON,
                L10n.t("Grayscale intensity"), entries, values, () -> {
                    ThreadsWindowController.applyAll(activity);
                    if (onApplied != null) onApplied.run();
                });
    }

    static Preference localNotesVaultRow(Context context) {
        ActionRow row = new ActionRow(context);
        row.setKey("zaxor_threads_action_notes_vault");
        row.setIcon(SettingsIcons.icon(context, SettingsIcons.BOOKMARK, ScreenColors.DEFAULT.activeHeading()));
        row.setTitle(L10n.t("Open draft & notes vault"));
        row.setSummary(formatNotesSummary());
        row.setOnPreferenceClickListener(p -> {
            AlertDialog dlg = LocalNotesVault.showDialog(context, ScreenColors.THEME, () -> row.setSummary(formatNotesSummary()));
            if (dlg != null) ScreenColors.dialog(dlg);
            return true;
        });
        return row;
    }

    private static String formatNotesSummary() {
        int count = LocalNotesVault.list().size();
        return L10n.f("%1$d saved offline notes (max 64). Tap to view, compose, or export.", count);
    }

    static Preference offlineBookmarkVaultRow(Context context) {
        ActionRow row = new ActionRow(context);
        row.setKey("zaxor_threads_action_bookmark_vault");
        row.setIcon(SettingsIcons.icon(context, SettingsIcons.BOOKMARK, ScreenColors.DEFAULT.activeHeading()));
        row.setTitle(L10n.t("Open offline post bookmark vault"));
        row.setSummary(formatBookmarksSummary());
        row.setOnPreferenceClickListener(p -> {
            AlertDialog dlg = ThreadsWaveVController.openBookmarkVaultDialog(
                    context, ScreenColors.THEME, () -> row.setSummary(formatBookmarksSummary()));
            if (dlg != null) ScreenColors.dialog(dlg);
            return true;
        });
        return row;
    }

    private static String formatBookmarksSummary() {
        int count = ThreadsWaveVController.loadBookmarks().size();
        return L10n.f("%1$d saved offline bookmarks (max 150). Tap to view, search, or export JSON.", count);
    }

    static Preference quickProfilesRow(Context context, HushThreadsPreferenceFragment page) {
        ActionRow row = new ActionRow(context);
        row.setKey("zaxor_threads_action_quick_profiles");
        row.setIcon(SettingsIcons.icon(context, SettingsIcons.LAYOUT, ScreenColors.DEFAULT.activeHeading()));
        row.setTitle(L10n.t("Quick profiles"));
        row.setSummary(L10n.t("One-tap preset bundles (Night reading, Stealth privacy, Zen focus) with instant Undo."));
        row.setOnPreferenceClickListener(p -> {
            showQuickProfilesDialog(context, page);
            return true;
        });
        return row;
    }

    private static void showQuickProfilesDialog(Context context, HushThreadsPreferenceFragment page) {
        boolean canUndo = QuickProfiles.hasUndoSnapshot();
        CharSequence[] items = canUndo
                ? new CharSequence[]{
                        L10n.t("Night reading (OLED)"),
                        L10n.t("Stealth privacy"),
                        L10n.t("Zen focus"),
                        L10n.t("Undo last profile")
                }
                : new CharSequence[]{
                        L10n.t("Night reading (OLED)"),
                        L10n.t("Stealth privacy"),
                        L10n.t("Zen focus")
                };
        AlertDialog dialog = new AlertDialog.Builder(context, ScreenColors.THEME)
                .setTitle(L10n.t("Quick profiles"))
                .setItems(items, (d, which) -> {
                    int changed;
                    String msg;
                    if (which == 0) {
                        changed = QuickProfiles.apply(QuickProfiles.PROFILE_NIGHT);
                        msg = L10n.f("Applied Night reading (%1$d switches updated).", changed);
                    } else if (which == 1) {
                        changed = QuickProfiles.apply(QuickProfiles.PROFILE_STEALTH);
                        msg = L10n.f("Applied Stealth privacy (%1$d switches updated).", changed);
                    } else if (which == 2) {
                        changed = QuickProfiles.apply(QuickProfiles.PROFILE_ZEN);
                        msg = L10n.f("Applied Zen focus (%1$d switches updated).", changed);
                    } else {
                        changed = QuickProfiles.undo();
                        msg = L10n.f("Restored previous switches (%1$d reverted).", changed);
                    }
                    page.refreshSwitches();
                    Activity host = page.getActivity();
                    if (host != null) ThreadsWindowController.applyAll(host);
                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton(L10n.t("Cancel"), null)
                .create();
        dialog.show();
        ScreenColors.dialog(dialog);
    }

    static ListPreference shareDomainModeRow(Context context) {
        String[] values = {
                ShareDomainSettings.MODE_ORIGINAL,
                ShareDomainSettings.MODE_THREADS_NET,
                ShareDomainSettings.MODE_VXTHREADS,
                ShareDomainSettings.MODE_FIXTHREADS,
                ShareDomainSettings.MODE_CUSTOM
        };
        CharSequence[] entries = {
                L10n.t("Original (threads.com)"),
                L10n.isolate("threads.net"),
                L10n.isolate("vxthreads.net"),
                L10n.isolate("fixthreads.net"),
                L10n.t("Custom domain")
        };
        return listRow(context, ShareDomainSettings.SHARE_DOMAIN_MODE, SettingsIcons.LINKS,
                L10n.t("Share link domain"), entries, values, null);
    }

    static EditTextPreference customShareDomainRow(Context context) {
        return textRow(context, ShareDomainSettings.SHARE_DOMAIN_CUSTOM, SettingsIcons.LINKS,
                L10n.t("Custom share host"),
                L10n.t("Domain only, for example vxthreads.net (no https:// or path)."),
                L10n.t("Used when Share link domain is set to Custom domain."),
                false, false, false,
                raw -> {
                    if (raw == null || raw.trim().isEmpty()) return true;
                    if (ShareDomainSettings.sanitizeHost(raw) != null) return true;
                    Toast.makeText(context, L10n.t(context, "Enter a valid domain name (e.g. vxthreads.net)."),
                            Toast.LENGTH_SHORT).show();
                    return false;
                },
                null);
    }

    static ListPreference darkPaletteRow(Context context) {
        String[] keys = ThemePalettes.keys();
        CharSequence[] entries = new CharSequence[keys.length];
        for (int i = 0; i < keys.length; i++) entries[i] = L10n.isolate(ThemePalettes.labelFor(keys[i]));
        return listRow(context, ThemePalettes.DARK_PALETTE, SettingsIcons.APPEARANCE,
                L10n.t("Dark surface palette"), entries, keys, null);
    }

    static ListPreference accentColorRow(Context context, Runnable onApplied) {
        String[] keys = AccentColors.keys();
        CharSequence[] entries = new CharSequence[keys.length];
        for (int i = 0; i < keys.length; i++) entries[i] = L10n.t(AccentColors.labelFor(keys[i]));
        return listRow(context, AccentColors.ACCENT_PRESET, SettingsIcons.APPEARANCE,
                L10n.t("Accent color preset"), entries, keys, onApplied);
    }

    static ListPreference refreshRateRow(Context context, Activity activity, Runnable onApplied) {
        String[] values = {"max", "120", "90", "60"};
        CharSequence[] entries = {
                L10n.t("Maximum supported"),
                L10n.isolate("120 Hz"),
                L10n.isolate("90 Hz"),
                L10n.isolate("60 Hz")
        };
        return listRow(context, ThreadsX0rSettings.REFRESH_RATE_TARGET, SettingsIcons.PLAY,
                L10n.t("Target refresh rate"), entries, values, () -> {
                    ThreadsWindowController.applyAll(activity);
                    if (onApplied != null) onApplied.run();
                });
    }

    static ListPreference nightDimLevelRow(Context context, Activity activity, Runnable onApplied) {
        String[] values = {"0", "15", "30", "45", "60", "75"};
        CharSequence[] entries = {"0%", "15%", "30%", "45%", "60%", "75%"};
        return listRow(context, ThreadsX0rSettings.NIGHT_DIM_LEVEL, SettingsIcons.MOON,
                L10n.t("Night dimmer strength"), entries, values, () -> {
                    ThreadsWindowController.applyAll(activity);
                    if (onApplied != null) onApplied.run();
                });
    }

    static ListPreference nightWarmLevelRow(Context context, Activity activity, Runnable onApplied) {
        String[] values = {"0", "15", "25", "40", "55", "65"};
        CharSequence[] entries = {"0%", "15%", "25%", "40%", "55%", "65%"};
        return listRow(context, ThreadsX0rSettings.NIGHT_WARM_LEVEL, SettingsIcons.MOON,
                L10n.t("Warm amber tint"), entries, values, () -> {
                    ThreadsWindowController.applyAll(activity);
                    if (onApplied != null) onApplied.run();
                });
    }

    static ListPreference uiFontScaleRow(Context context) {
        String[] values = {"80", "85", "90", "95", "100", "110", "120", "135"};
        CharSequence[] entries = {"80%", "85%", "90%", "95%", "100%", "110%", "120%", "135%"};
        return listRow(context, ThreadsX0rSettings.UI_FONT_SCALE, SettingsIcons.APPEARANCE,
                L10n.t("UI font scale"), entries, values, null);
    }

    static ListPreference appLockGraceRow(Context context) {
        String[] values = {"0", "30", "60", "300"};
        CharSequence[] entries = {
                L10n.t("Immediately"),
                L10n.t("30 seconds"),
                L10n.t("1 minute"),
                L10n.t("5 minutes")
        };
        return listRow(context, ThreadsX0rSettings.APP_LOCK_GRACE_SECONDS, SettingsIcons.CLOCK,
                L10n.t("Lock timeout after leaving"), entries, values, null);
    }

    static Preference appLockPinRow(Context context) {
        ActionRow row = new ActionRow(context);
        row.setKey("zaxor_threads_action_set_pin");
        row.setIcon(SettingsIcons.icon(context, SettingsIcons.PATCHED, ScreenColors.DEFAULT.activeHeading()));
        row.setTitle(L10n.t(ThreadsAppLock.hasPinConfigured() ? "Change App Lock PIN" : "Set App Lock PIN"));
        row.setSummary(L10n.t(ThreadsAppLock.hasPinConfigured()
                ? "PIN is configured (PBKDF2-SHA256). Tap to change."
                : "Set a 4-8 digit PIN before turning App Lock on."));
        row.setOnPreferenceClickListener(p -> {
            ThreadsAppLock.showSetPinDialog(context, () -> {
                row.setTitle(L10n.t("Change App Lock PIN"));
                row.setSummary(L10n.t("PIN is configured (PBKDF2-SHA256). Tap to change."));
            });
            return true;
        });
        return row;
    }

    static ListPreference proxyTypeRow(Context context) {
        String[] values = {ThreadsProxy.TYPE_HTTP, ThreadsProxy.TYPE_SOCKS5};
        CharSequence[] entries = {
                L10n.t("HTTP / HTTPS (Tigon + JVM)"),
                L10n.t("SOCKS5 (JVM / Media)")
        };
        return listRow(context, ThreadsX0rSettings.PROXY_TYPE, SettingsIcons.LINKS,
                L10n.t("Proxy protocol"), entries, values, ThreadsProxy::applyFromSettings);
    }

    static Preference proxyTestRow(Context context) {
        ActionRow row = new ActionRow(context);
        row.setKey("zaxor_threads_action_proxy_test");
        row.setIcon(SettingsIcons.icon(context, SettingsIcons.LINKS, ScreenColors.DEFAULT.activeHeading()));
        row.setTitle(L10n.t("Test proxy connection"));
        String ep = ThreadsProxy.safeEndpointSummary();
        row.setSummary(ep.isEmpty()
                ? L10n.t("Checks TCP reachability of your configured proxy server.")
                : L10n.f("Tap to test %1$s.", L10n.isolate(ep)));
        row.setOnPreferenceClickListener(p -> {
            String currentEp = ThreadsProxy.safeEndpointSummary();
            row.setSummary(currentEp.isEmpty()
                    ? L10n.t("Checks TCP reachability of your configured proxy server.")
                    : L10n.f("Tap to test %1$s.", L10n.isolate(currentEp)));
            ThreadsProxy.testConnectionAsync(context);
            return true;
        });
        return row;
    }

    static EditTextPreference proxyHostRow(Context context) {
        return textRow(context, ThreadsX0rSettings.PROXY_HOST, SettingsIcons.LINKS,
                L10n.t("Proxy host"),
                L10n.t("Hostname or IP address, for example 127.0.0.1."),
                L10n.t("Leave empty to disable proxy routing."),
                false, false, true,
                raw -> {
                    if (raw == null || raw.trim().isEmpty()) return true;
                    if (ThreadsProxy.sanitizeHost(raw) != null) return true;
                    Toast.makeText(context, L10n.t(context, "Enter a valid hostname or IP address."),
                            Toast.LENGTH_SHORT).show();
                    return false;
                },
                ThreadsProxy::applyFromSettings);
    }

    static EditTextPreference proxyPortRow(Context context) {
        return textRow(context, ThreadsX0rSettings.PROXY_PORT, SettingsIcons.LINKS,
                L10n.t("Proxy port"),
                L10n.t("TCP port from 1 to 65535 (default 8080)."),
                L10n.t("Port number used with Proxy host."),
                true, false, true,
                raw -> {
                    if (ThreadsProxy.parsePort(raw) > 0) return true;
                    Toast.makeText(context, L10n.t(context, "Port must be a number from 1 to 65535."),
                            Toast.LENGTH_SHORT).show();
                    return false;
                },
                ThreadsProxy::applyFromSettings);
    }

    static EditTextPreference proxyUserRow(Context context) {
        return textRow(context, ThreadsX0rSettings.PROXY_USER, SettingsIcons.PERSON,
                L10n.t("Proxy username (optional)"),
                L10n.t("Stored locally only. Never exported in settings backups or logs."),
                L10n.t("Optional authentication username (redacted from exports)."),
                false, true, true,
                raw -> {
                    if (raw == null || raw.isEmpty() || ThreadsProxy.sanitizeUsername(raw) != null) return true;
                    Toast.makeText(context, L10n.t(context, "Username cannot contain ':' or line breaks."),
                            Toast.LENGTH_SHORT).show();
                    return false;
                },
                ThreadsProxy::applyFromSettings);
    }

    static EditTextPreference proxyPassRow(Context context) {
        return textRow(context, ThreadsX0rSettings.PROXY_PASS, SettingsIcons.PATCHED,
                L10n.t("Proxy password (optional)"),
                L10n.t("Stored locally only. Never exported in settings backups or logs."),
                L10n.t("Optional authentication password (never displayed or exported)."),
                false, true, true,
                raw -> {
                    if (raw == null || raw.isEmpty() || ThreadsProxy.sanitizePassword(raw) != null) return true;
                    Toast.makeText(context, L10n.t(context, "Password cannot contain line breaks."),
                            Toast.LENGTH_SHORT).show();
                    return false;
                },
                ThreadsProxy::applyFromSettings);
    }

    static ListPreference languageRow(Context context, Activity activity) {
        String[] values = {"auto", "vi", "en", "ar", "de", "es", "in", "it", "ko", "pt-rbr", "ru", "tr", "zh-rtw"};
        CharSequence[] entries = {
                L10n.t("Follow Threads / System"),
                L10n.isolate("Tiếng Việt"),
                L10n.isolate("English"),
                L10n.isolate("العربية"),
                L10n.isolate("Deutsch"),
                L10n.isolate("Español"),
                L10n.isolate("Bahasa Indonesia"),
                L10n.isolate("Italiano"),
                L10n.isolate("한국어"),
                L10n.isolate("Português (Brasil)"),
                L10n.isolate("Русский"),
                L10n.isolate("Türkçe"),
                L10n.isolate("繁體中文")
        };
        return listRow(context, ThreadsX0rSettings.LANGUAGE_OVERRIDE, SettingsIcons.SETTINGS,
                L10n.t("Settings language"), entries, values, () -> {
                    String saved = ThreadsX0rSettings.LANGUAGE_OVERRIDE.savedValue();
                    String normalized = (saved == null || saved.trim().isEmpty() || "auto".equalsIgnoreCase(saved.trim()))
                            ? app.zaxor.aurora.AuroraI18n.LANG_AUTO
                            : app.zaxor.aurora.AuroraI18n.normalizeMode(saved.trim().replace("-r", "-"));
                    app.zaxor.aurora.AuroraConfig.setLanguageMode(context, normalized);
                    L10n.clearCache();
                    Toast.makeText(context, L10n.t(context, "Language updated. Reopen settings to apply."), Toast.LENGTH_SHORT).show();
                });
    }

    static Preference localStatsRow(Context context) {
        ActionRow row = new ActionRow(context);
        row.setKey("zaxor_threads_action_local_stats");
        row.setIcon(SettingsIcons.icon(context, SettingsIcons.ANALYTICS, ScreenColors.DEFAULT.activeHeading()));
        row.setTitle(L10n.t("Session filter & privacy stats"));
        row.setSummary(L10n.t("View local counts of ads, suggestions, posts, replies, and trackers blocked this session."));
        row.setOnPreferenceClickListener(p -> {
            showStatsDialog(context);
            return true;
        });
        return row;
    }

    static Preference clearCacheRow(Context context) {
        ActionRow row = new ActionRow(context);
        row.setKey("zaxor_threads_action_clear_cache");
        row.setIcon(SettingsIcons.icon(context, SettingsIcons.DELETE, ScreenColors.DEFAULT.activeHeading()));
        row.setTitle(L10n.t("Clear Threads media cache"));
        row.setSummary(L10n.t("Safely clears temporary media caches without touching logins or settings."));
        Utils.runOnBackgroundThread(() -> {
            String size = MediaCacheCleaner.formatBytes(MediaCacheCleaner.measureCacheBytes(context));
            Utils.runOnMainThread(() -> row.setSummary(
                    L10n.f("Current cache: %1$s. Clears temporary media caches only (logins stay safe).", L10n.isolate(size))));
        });
        row.setOnPreferenceClickListener(p -> {
            row.setEnabled(false);
            Utils.runOnBackgroundThread(() -> {
                long freed = MediaCacheCleaner.clearCache(context);
                long remaining = MediaCacheCleaner.measureCacheBytes(context);
                Utils.runOnMainThread(() -> {
                    row.setEnabled(true);
                    String freedStr = MediaCacheCleaner.formatBytes(freed);
                    String remStr = MediaCacheCleaner.formatBytes(remaining);
                    row.setSummary(L10n.f("Freed %1$s. Remaining cache: %2$s.",
                            L10n.isolate(freedStr), L10n.isolate(remStr)));
                    Toast.makeText(context, L10n.f("Cleared %1$s of temporary cache.", L10n.isolate(freedStr)),
                            Toast.LENGTH_SHORT).show();
                });
            });
            return true;
        });
        return row;
    }

    private static void showStatsDialog(Context context) {
        StringBuilder sb = new StringBuilder();
        try {
            java.util.List<String> lines = HookStatus.report();
            if (lines == null || lines.isEmpty()) {
                sb.append(L10n.t("No hook activity recorded in this session yet."));
            } else {
                for (String line : lines) {
                    if (sb.length() > 0) sb.append('\n');
                    sb.append(line);
                }
            }
        } catch (Throwable ignored) {
            sb.append(L10n.t("No hook activity recorded in this session yet."));
        }
        AlertDialog dialog = new AlertDialog.Builder(context, ScreenColors.THEME)
                .setTitle(L10n.t("Session filter & privacy stats"))
                .setMessage(sb.toString())
                .setPositiveButton(L10n.t("Close"), null)
                .create();
        dialog.show();
        ScreenColors.dialog(dialog);
    }

    private static ListPreference listRow(Context context, StringSetting setting, String icon,
                                          String title, CharSequence[] entries, String[] values,
                                          Runnable onChanged) {
        ThemedListRow row = new ThemedListRow(context);
        row.setKey(setting.key);
        row.setIcon(SettingsIcons.icon(context, icon, ScreenColors.DEFAULT.activeHeading()));
        row.setTitle(title);
        row.setDialogTitle(title);
        row.setNegativeButtonText(L10n.t("Cancel"));
        row.setEntries(entries);
        row.setEntryValues(values);
        row.setValue(setting.savedValue());
        // Do NOT call setting.save() here — let framework persist into SharedPreferences so
        // AbstractPreferenceFragment.onPreferenceChanged sees the true prior savedValue() for restart tracking.
        row.setOnPreferenceChangeListener((pref, newVal) -> {
            if (newVal instanceof String) {
                if (onChanged != null) Utils.runOnMainThread(onChanged);
                return true;
            }
            return false;
        });
        return row;
    }

    private static EditTextPreference textRow(Context context, StringSetting setting, String icon,
                                              String title, String dialogMsg, String fallbackSummary,
                                              boolean numeric, boolean secret, boolean secureDialog,
                                              Predicate<String> validator, Runnable onChanged) {
        ThemedTextRow row = new ThemedTextRow(context, fallbackSummary, numeric, secret, secureDialog);
        row.setKey(setting.key);
        row.setIcon(SettingsIcons.icon(context, icon, ScreenColors.DEFAULT.activeHeading()));
        row.setTitle(title);
        row.setDialogTitle(title);
        row.setDialogMessage(dialogMsg);
        row.setPositiveButtonText(L10n.t("Save"));
        row.setNegativeButtonText(L10n.t("Cancel"));
        row.setText(setting.savedValue());
        row.setOnPreferenceChangeListener((pref, newVal) -> {
            if (!(newVal instanceof String)) return false;
            String candidate = (String) newVal;
            if (validator != null && !validator.test(candidate)) return false;
            if (onChanged != null) Utils.runOnMainThread(onChanged);
            return true;
        });
        return row;
    }

    static final class ThemedListRow extends ListPreference {
        private CharSequence literalSummary;

        ThemedListRow(Context context) {
            super(context);
        }

        @Override
        public void setSummary(CharSequence summary) {
            literalSummary = summary;
            super.setSummary(summary == null ? null : summary.toString().replace("%", "%%"));
        }

        @Override
        public CharSequence getSummary() {
            return literalSummary != null ? literalSummary : super.getSummary();
        }

        @Override
        public void setValue(String value) {
            super.setValue(value);
            CharSequence entry = getEntry();
            setSummary(entry != null ? entry : value);
        }

        @Override
        protected void onBindView(View view) {
            super.onBindView(view);
            HushThreadsPreferenceFragment.showAllText(view);
            ScreenColors.row(view, this);
            view.setAccessibilityDelegate(new HushThreadsPreferenceFragment.RowSemantics(this, Button.class));
        }

        @Override
        protected void showDialog(Bundle state) {
            super.showDialog(state);
            if (getDialog() instanceof AlertDialog) ScreenColors.dialog((AlertDialog) getDialog());
        }
    }

    static final class ThemedTextRow extends EditTextPreference {
        private final String fallbackSummary;
        private final boolean numeric;
        private final boolean secret;
        private final boolean secureDialog;

        ThemedTextRow(Context context, String fallbackSummary, boolean numeric, boolean secret, boolean secureDialog) {
            super(context);
            this.fallbackSummary = fallbackSummary;
            this.numeric = numeric;
            this.secret = secret;
            this.secureDialog = secureDialog;
        }

        @Override
        public void setText(String text) {
            super.setText(text);
            if (secret) {
                setSummary(text != null && !text.isEmpty() ? L10n.t("Configured (hidden)") : fallbackSummary);
            } else if (text != null && !text.trim().isEmpty()) {
                setSummary(text.length() > 72 ? text.substring(0, 72) + "..." : text);
            } else {
                setSummary(fallbackSummary);
            }
        }

        @Override
        protected void onBindView(View view) {
            super.onBindView(view);
            HushThreadsPreferenceFragment.showAllText(view);
            ScreenColors.row(view, this);
            view.setAccessibilityDelegate(new HushThreadsPreferenceFragment.RowSemantics(this, Button.class));
        }

        @Override
        protected void showDialog(Bundle state) {
            super.showDialog(state);
            if (getDialog() instanceof AlertDialog) {
                AlertDialog dlg = (AlertDialog) getDialog();
                ScreenColors.dialog(dlg);
                if (secret || secureDialog) {
                    Window w = dlg.getWindow();
                    if (w != null) w.addFlags(WindowManager.LayoutParams.FLAG_SECURE);
                }
                EditText edit = getEditText();
                if (edit != null) {
                    if (numeric) edit.setInputType(InputType.TYPE_CLASS_NUMBER);
                    if (secret) {
                        edit.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
                        edit.setTransformationMethod(PasswordTransformationMethod.getInstance());
                        edit.setImeOptions(edit.getImeOptions() | EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING);
                    }
                }
            }
            SaveSettingsRows.fitAboveKeyboard(getDialog());
        }
    }

    static final class ActionRow extends Preference {
        ActionRow(Context context) {
            super(context);
            setPersistent(false);
        }

        @Override
        protected void onBindView(View view) {
            super.onBindView(view);
            HushThreadsPreferenceFragment.showAllText(view);
            ScreenColors.row(view, this);
            view.setAccessibilityDelegate(new HushThreadsPreferenceFragment.RowSemantics(this, Button.class));
        }
    }
}
