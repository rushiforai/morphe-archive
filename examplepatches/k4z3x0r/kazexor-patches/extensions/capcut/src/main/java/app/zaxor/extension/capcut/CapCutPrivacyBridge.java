// extensions/capcut/src/main/java/app/zaxor/extension/capcut/CapCutPrivacyBridge.java
// Java / Android API 26+ / Link tracking sanitizer, haptics guard, and real PackageInfo versionCode bridge

package app.zaxor.extension.capcut;

import android.content.ClipData;
import android.content.ClipDescription;
import android.content.ClipboardManager;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.media.AudioAttributes;
import android.net.Uri;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.os.PersistableBundle;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.view.View;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@SuppressWarnings("unused")
public final class CapCutPrivacyBridge {
    private static final Pattern URL_RE = Pattern.compile("https?://[^\\s<>\"'\\)\\]]+");
    private static final Set<String> TRACKING_PARAMS = new HashSet<>(Arrays.asList(
            "utm_source", "utm_medium", "utm_campaign", "utm_term", "utm_content", "utm_id",
            "fbclid", "gclid", "igshid", "si", "tt_from", "share_app_id", "share_item_id",
            "share_link_id", "u_code", "checksum", "sec_uid", "sec_user_id", "_r", "_d",
            "timestamp", "social_sharing", "sender_device", "sender_web_id"
    ));

    private CapCutPrivacyBridge() { }

    /** Pure-JVM link tracking sanitizer (zero regex backtracking, strips known tracking params). */
    public static String sanitizeUrlsInText(String input) {
        if (input == null || input.isEmpty() || !input.contains("http")) return input;
        Matcher m = URL_RE.matcher(input);
        StringBuffer sb = new StringBuffer(input.length());
        boolean changed = false;
        while (m.find()) {
            String orig = m.group();
            String cleaned = sanitizeSingleUrl(orig);
            if (!orig.equals(cleaned)) changed = true;
            m.appendReplacement(sb, Matcher.quoteReplacement(cleaned));
        }
        if (!changed) return input;
        m.appendTail(sb);
        return sb.toString();
    }

    public static String sanitizeSingleUrl(String url) {
        if (url == null) return null;
        int qIdx = url.indexOf('?');
        if (qIdx < 0) return url;
        int hashIdx = url.indexOf('#', qIdx);
        String base = url.substring(0, qIdx);
        String query = hashIdx >= 0 ? url.substring(qIdx + 1, hashIdx) : url.substring(qIdx + 1);
        String fragment = hashIdx >= 0 ? url.substring(hashIdx) : "";
        if (query.isEmpty()) return url;

        String[] parts = query.split("&");
        StringBuilder kept = new StringBuilder();
        boolean strippedAny = false;
        for (String part : parts) {
            if (part.isEmpty()) continue;
            int eq = part.indexOf('=');
            String key = (eq >= 0 ? part.substring(0, eq) : part).toLowerCase(Locale.ROOT);
            if (TRACKING_PARAMS.contains(key) || key.startsWith("utm_")) {
                strippedAny = true;
                continue;
            }
            if (kept.length() > 0) kept.append('&');
            kept.append(part);
        }
        if (!strippedAny) return url;
        if (kept.length() == 0) return base + fragment;
        return base + "?" + kept + fragment;
    }

    public static Intent putExtraString(Intent intent, String name, String value) {
        if (intent == null) return null;
        String out = value;
        if (Intent.EXTRA_TEXT.equals(name) && value != null && CapCutHooks.shouldSanitizeLinks()) {
            String cleaned = sanitizeUrlsInText(value);
            if (!cleaned.equals(value)) {
                CapCutLogger.recordHit("sanitize_shared_links");
                out = cleaned;
            }
        }
        return intent.putExtra(name, out);
    }

    public static Intent putExtraCharSequence(Intent intent, String name, CharSequence value) {
        if (intent == null) return null;
        CharSequence out = value;
        if (Intent.EXTRA_TEXT.equals(name) && value != null && CapCutHooks.shouldSanitizeLinks()) {
            String raw = value.toString();
            String cleaned = sanitizeUrlsInText(raw);
            if (!cleaned.equals(raw)) {
                CapCutLogger.recordHit("sanitize_shared_links");
                out = cleaned;
            }
        }
        return intent.putExtra(name, out);
    }

    private static final long SENSITIVE_CLIP_AUTO_CLEAR_MS = 60_000L;
    private static volatile Runnable pendingClearTask;
    private static volatile Handler mainHandler;

    private static Handler getMainHandler() {
        Handler h = mainHandler;
        if (h == null) {
            try {
                Looper l = Looper.getMainLooper();
                if (l != null) {
                    h = new Handler(l);
                    mainHandler = h;
                }
            } catch (Throwable ignored) { }
        }
        return h;
    }

    public static void setPrimaryClip(ClipboardManager cm, ClipData clip) {
        if (cm == null) return;
        ClipData toSet = clip;
        if (clip != null && clip.getItemCount() > 0 && CapCutHooks.shouldSanitizeLinks()) {
            try {
                CharSequence txt = clip.getItemAt(0).getText();
                if (txt != null) {
                    String raw = txt.toString();
                    String cleaned = sanitizeUrlsInText(raw);
                    if (!cleaned.equals(raw)) {
                        CapCutLogger.recordHit("sanitize_shared_links");
                        CharSequence lbl = clip.getDescription() != null ? clip.getDescription().getLabel() : "link";
                        toSet = ClipData.newPlainText(lbl, cleaned);
                    }
                }
            } catch (Throwable ignored) { }
        }
        boolean sensitive = toSet != null && CapCutHooks.shouldMarkSensitiveClipboard();
        if (sensitive) {
            markSensitiveClip(toSet);
        }
        cm.setPrimaryClip(toSet);
        if (sensitive) {
            scheduleIdentityCheckedAutoClear(cm, toSet);
        }
    }

    /** Writes sensitive clip (e.g. JSON backup) without altering payload, tagging EXTRA_IS_SENSITIVE + 60s identity-checked auto-clear. */
    public static void setSensitivePrimaryClip(ClipboardManager cm, ClipData clip) {
        if (cm == null || clip == null) return;
        boolean sensitive = CapCutHooks.shouldMarkSensitiveClipboard();
        if (sensitive) {
            markSensitiveClip(clip);
        }
        cm.setPrimaryClip(clip);
        if (sensitive) {
            scheduleIdentityCheckedAutoClear(cm, clip);
        }
    }

    private static void scheduleIdentityCheckedAutoClear(final ClipboardManager cm, ClipData written) {
        try {
            if (written == null || written.getItemCount() == 0) return;
            CharSequence txt = written.getItemAt(0).getText();
            if (txt == null || txt.length() == 0) return;
            final String expected = txt.toString();
            Handler h = getMainHandler();
            if (h == null) return;
            Runnable prev = pendingClearTask;
            if (prev != null) h.removeCallbacks(prev);
            Runnable task = () -> {
                try {
                    if (!CapCutHooks.shouldMarkSensitiveClipboard()) return;
                    ClipData cur = cm.getPrimaryClip();
                    if (cur != null && cur.getItemCount() > 0) {
                        CharSequence curTxt = cur.getItemAt(0).getText();
                        if (curTxt != null && expected.equals(curTxt.toString())) {
                            if (Build.VERSION.SDK_INT >= 28) {
                                Api28Clipboard.clearPrimaryClip(cm);
                            } else {
                                cm.setPrimaryClip(ClipData.newPlainText("", ""));
                            }
                            CapCutLogger.recordHit("strict_privacy_clipboard_autoclear");
                        }
                    }
                } catch (Throwable ignored) { }
            };
            pendingClearTask = task;
            h.postDelayed(task, SENSITIVE_CLIP_AUTO_CLEAR_MS);
        } catch (Throwable ignored) { }
    }

    /** Marks ClipData with Android 13+ EXTRA_IS_SENSITIVE so system clipboard previews do not expose sensitive data. */
    public static void markSensitiveClip(ClipData clip) {
        if (clip == null) return;
        try {
            ClipDescription desc = clip.getDescription();
            if (desc == null) return;
            PersistableBundle extras = desc.getExtras();
            if (extras == null) extras = new PersistableBundle();
            String key = Build.VERSION.SDK_INT >= 33 ? Api33Clip.extraIsSensitive() : "android.content.extra.IS_SENSITIVE";
            extras.putBoolean(key, true);
            desc.setExtras(extras);
        } catch (Throwable ignored) { }
    }

    private static final class Api33Clip {
        static String extraIsSensitive() {
            return ClipDescription.EXTRA_IS_SENSITIVE;
        }
    }

    private static final class Api28Clipboard {
        static void clearPrimaryClip(ClipboardManager cm) {
            cm.clearPrimaryClip();
        }
    }

    private static final class Api26Vibe {
        static void vibrate(Vibrator v, VibrationEffect effect) {
            v.vibrate(effect);
        }

        static void vibrate(Vibrator v, VibrationEffect effect, AudioAttributes attrs) {
            v.vibrate(effect, attrs);
        }
    }

    private static final class Api28PackageInfo {
        static long getLongVersionCode(PackageInfo pi) {
            return pi.getLongVersionCode();
        }
    }

    // --- Haptic feedback wrappers (zero virtual recursion) ---

    public static boolean performHapticFeedback(View view, int feedbackConstant) {
        if (view == null) return false;
        if (CapCutHooks.shouldDisableHaptics()) return false;
        return view.performHapticFeedback(feedbackConstant);
    }

    public static boolean performHapticFeedback(View view, int feedbackConstant, int flags) {
        if (view == null) return false;
        if (CapCutHooks.shouldDisableHaptics()) return false;
        return view.performHapticFeedback(feedbackConstant, flags);
    }

    @SuppressWarnings("deprecation")
    public static void vibrate(Vibrator v, long millis) {
        if (v == null || CapCutHooks.shouldDisableHaptics()) return;
        v.vibrate(millis);
    }

    @SuppressWarnings("deprecation")
    public static void vibrate(Vibrator v, long[] pattern, int repeat) {
        if (v == null || CapCutHooks.shouldDisableHaptics()) return;
        v.vibrate(pattern, repeat);
    }

    public static void vibrate(Vibrator v, VibrationEffect effect) {
        if (v == null || CapCutHooks.shouldDisableHaptics()) return;
        if (Build.VERSION.SDK_INT >= 26) Api26Vibe.vibrate(v, effect);
    }

    public static void vibrate(Vibrator v, VibrationEffect effect, AudioAttributes attrs) {
        if (v == null || CapCutHooks.shouldDisableHaptics()) return;
        if (Build.VERSION.SDK_INT >= 26) Api26Vibe.vibrate(v, effect, attrs);
    }

    // --- Real PackageInfo versionCode restoration for Disable Play Store auto-updates ---

    @SuppressWarnings("deprecation")
    public static int getSpoofedVersionCode(PackageInfo pi) {
        if (pi == null) return 0;
        int real = CapCutSettings.getRealVersionCode();
        if (real > 0 && pi.versionCode == Integer.MAX_VALUE) {
            return real;
        }
        return pi.versionCode;
    }

    @SuppressWarnings("deprecation")
    public static long getSpoofedLongVersionCode(PackageInfo pi) {
        if (pi == null) return 0L;
        long vc = Build.VERSION.SDK_INT >= 28 ? Api28PackageInfo.getLongVersionCode(pi) : pi.versionCode;
        int real = CapCutSettings.getRealVersionCode();
        if (real > 0 && vc == Integer.MAX_VALUE) {
            return real;
        }
        return vc;
    }
}
