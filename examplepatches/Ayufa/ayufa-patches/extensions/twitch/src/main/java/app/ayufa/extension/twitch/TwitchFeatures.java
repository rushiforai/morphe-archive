package app.ayufa.extension.twitch;

import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.SpannedString;
import android.text.style.BackgroundColorSpan;
import android.text.style.ForegroundColorSpan;
import android.text.style.StrikethroughSpan;

import java.lang.reflect.Field;
import java.text.NumberFormat;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Runtime hook implementations for Twitch chat, rewards, playback, navigation, and UI patches.
 */
@SuppressWarnings("unused")
public final class TwitchFeatures {
    private static final int DELETED_TEXT_COLOR = 0x99A0A8C0;
    private static final int DELETED_HIGHLIGHT_COLOR = 0x33FF5252;

    private static final Map<String, Boolean> CLAIMED_IDS = Collections.synchronizedMap(
            new LinkedHashMap<String, Boolean>(32, 0.75f, true) {
                @Override
                protected boolean removeEldestEntry(Map.Entry<String, Boolean> eldest) {
                    return size() > 64;
                }
            }
    );

    private static volatile boolean launchFeedApplied = false;
    private static volatile boolean launchHomeApplied = false;

    private TwitchFeatures() {
    }

    // -------------------------------------------------------------------------
    // Auto-claim channel points
    // -------------------------------------------------------------------------

    public static boolean autoClaimPoints(String claimId) {
        if (claimId == null || claimId.isEmpty() || !TwitchSettings.isAutoClaimPointsEnabled()) {
            return false;
        }
        synchronized (CLAIMED_IDS) {
            if (CLAIMED_IDS.containsKey(claimId)) return false;
            CLAIMED_IDS.put(claimId, Boolean.TRUE);
            return true;
        }
    }

    // -------------------------------------------------------------------------
    // Show deleted messages & ignore chat clears
    // -------------------------------------------------------------------------

    public static SpannedString deletedBody(SpannedString body) {
        if (body == null || !TwitchSettings.isShowDeletedMessagesEnabled()) return null;
        SpannableStringBuilder sb = new SpannableStringBuilder(body);
        sb.setSpan(new StrikethroughSpan(), 0, sb.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        sb.setSpan(new ForegroundColorSpan(DELETED_TEXT_COLOR), 0, sb.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        if (TwitchSettings.isHighlightDeletedMessagesEnabled()) {
            sb.setSpan(new BackgroundColorSpan(DELETED_HIGHLIGHT_COLOR), 0, sb.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        }
        return new SpannedString(sb);
    }

    public static Spanned deletedLine(SpannedString line, int bodyStart) {
        if (line == null || !TwitchSettings.isShowDeletedMessagesEnabled()) return null;
        int start = Math.max(0, Math.min(bodyStart, line.length()));
        SpannableStringBuilder sb = new SpannableStringBuilder(line);
        if (start < sb.length()) {
            sb.setSpan(new StrikethroughSpan(), start, sb.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            sb.setSpan(new ForegroundColorSpan(DELETED_TEXT_COLOR), start, sb.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            if (TwitchSettings.isHighlightDeletedMessagesEnabled()) {
                sb.setSpan(new BackgroundColorSpan(DELETED_HIGHLIGHT_COLOR), start, sb.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            }
        }
        return sb;
    }

    public static boolean ignoreChatClears() {
        return TwitchSettings.isIgnoreChatClearsEnabled();
    }

    /** Bytecode hook: when enabled, keeps the real text of censored chat messages instead of stars. */
    public static boolean revealCensoredMessages() {
        return TwitchSettings.isRevealCensoredMessagesEnabled();
    }

    // -------------------------------------------------------------------------
    // Chat timestamps
    // -------------------------------------------------------------------------

    public static boolean showTimestamps(Object config, boolean original) {
        if (original) return true;
        if (!TwitchSettings.isChatTimestampsEnabled()) return false;
        if (config != null) {
            try {
                for (Field f : config.getClass().getDeclaredFields()) {
                    if (f.getType().isEnum()) {
                        f.setAccessible(true);
                        Object v = f.get(config);
                        if (v != null && "Whisper".equals(v.toString())) {
                            return false;
                        }
                    }
                }
            } catch (Throwable ignored) {
            }
        }
        return true;
    }

    public static Long sentTime(Long existing) {
        if (existing != null) return existing;
        return TwitchSettings.isChatTimestampsEnabled() ? System.currentTimeMillis() : null;
    }

    // -------------------------------------------------------------------------
    // Background audio
    // -------------------------------------------------------------------------

    public static String backgroundAudioDefault(String original) {
        String mode = TwitchSettings.getBackgroundAudioMode();
        if ("1".equals(mode)) return "always";
        if ("2".equals(mode)) return "headphones_speaker";
        return original;
    }

    // -------------------------------------------------------------------------
    // Default startup tab
    // -------------------------------------------------------------------------

    public static Enum<?> startDestination(Enum<?> destination) {
        if (destination == null || !"Default".equals(destination.name())) return destination;
        String mode = TwitchSettings.getStartupTabMode();
        String targetName;
        if ("1".equals(mode)) targetName = "Browse";
        else if ("2".equals(mode)) targetName = "Following";
        else if ("3".equals(mode)) targetName = "Activity";
        else return destination;

        try {
            Object[] constants = destination.getDeclaringClass().getEnumConstants();
            if (constants != null) {
                for (Object c : constants) {
                    if (c instanceof Enum<?> && targetName.equals(((Enum<?>) c).name())) {
                        return (Enum<?>) c;
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        return destination;
    }

    public static String feedTab(boolean isFromDeeplink, String runId, String trial, String subfeedTab) {
        if (isFromDeeplink || launchFeedApplied) return subfeedTab;
        if ("2".equals(TwitchSettings.getStartupTabMode())) {
            launchFeedApplied = true;
            return "following";
        }
        return subfeedTab;
    }

    public static Object homePage(Object page, boolean isFromDeeplink, boolean isFromPushNotif) {
        if (page == null || isFromDeeplink || isFromPushNotif || launchHomeApplied) return page;
        if (!"2".equals(TwitchSettings.getStartupTabMode())) return page;
        launchHomeApplied = true;
        try {
            if (page instanceof Enum<?>) {
                Object[] constants = ((Enum<?>) page).getDeclaringClass().getEnumConstants();
                if (constants != null) {
                    for (Object c : constants) {
                        if (c instanceof Enum<?> && "FOLLOWING".equalsIgnoreCase(((Enum<?>) c).name())) {
                            return c;
                        }
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        return page;
    }

    // -------------------------------------------------------------------------
    // Exact counts & updates
    // -------------------------------------------------------------------------

    public static boolean exactCountsEnabled() {
        return TwitchSettings.isExactCountsEnabled();
    }

    public static String exactCount(long count) {
        return NumberFormat.getIntegerInstance(Locale.getDefault()).format(count);
    }

    public static boolean blockUpdates() {
        return TwitchSettings.isBlockUpdatesEnabled();
    }

    /**
     * Injection point: RNTheatreRouteDecisionKt.rnTheatreRouteDecision(isLive, ...).
     * Returning false tells Twitch to open live channels in the native Android player
     * instead of the React Native Ultralight theatre.
     */
    public static boolean routeLiveToReactNative(boolean isLive) {
        return isLive && !TwitchSettings.isNativePlayerEnabled();
    }
}
