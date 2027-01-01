package app.voidhack.extension.applemusic.quality;

import android.app.Activity;
import android.content.Context;
import android.content.ContextWrapper;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.StateListDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.HapticFeedbackConstants;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.widget.TextView;

import java.util.Map;
import java.util.WeakHashMap;
import app.voidhack.extension.applemusic.diagnostics.PatchLog;

/**
 * Entry points wired by AudioQualitySheetPatch into Apple Music's Now Playing
 * audio quality badge views and native settings navigation.
 */
public final class AudioQualityController {
    private static final String TAG = "VoidhackAudioQuality";
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final String METADATA = "com.apple.android.music.playback.metadata.";
    private static final String STATE = "com.apple.android.music.playback.playbackstate.";
    private static final String VARIANT = STATE + "PLAYBACK_STATE_EXTRA_AUDIO_VARIANT";
    private static final String FORMAT = STATE + "PLAYBACK_STATE_EXTRA_PLAYBACK_FORMAT_";
    private static final String CODEC = FORMAT + "CODEC_MIME_TYPE";
    private static final Map<BadgeBinding, BadgeState> BADGES = new WeakHashMap<>();
    private static volatile PlaybackBadge live;
    private static volatile PlaybackBadge sessionBadge;
    private static volatile long restoredBinauralQueueId = -1;
    // Native bindings and refreshes use the main thread. The map follows the views' lifetime.
    private static final Map<TextView, EntryState> BOUND_ENTRIES = new WeakHashMap<>();
    private static final Runnable REFRESH_ENTRIES =
            () -> BOUND_ENTRIES.forEach(AudioQualityController::renderQualityEntry);

    public interface BadgeBinding {
        void voidhackRefreshQuality();
    }

    public static final class BadgeState {
        private PlaybackBadge shown;
        private boolean verified;
        private boolean waiting;
    }

    private static final class EntryState {
        BadgeState badge;
        boolean aac;
    }

    private AudioQualityController() {}

    /**
     * Makes Apple Music's secondary audio badge (Dolby Atmos icon, audio_badge_no_text)
     * clickable with the same tap handler and comfortable hit padding as the Lossless badge.
     */
    public static void bindSecondaryBadge(View badgeView, View.OnClickListener listener) {
        if (badgeView == null || listener == null) return;
        try {
            badgeView.setClickable(true);
            badgeView.setFocusable(true);
            badgeView.setOnClickListener(listener);
            float d = badgeView.getResources().getDisplayMetrics().density;
            int padH = Math.round(10 * d);
            int padV = Math.round(5 * d);
            badgeView.setPadding(padH, padV, padH, padV);

            StateListDrawable bg = new StateListDrawable();
            GradientDrawable pressed = new GradientDrawable();
            pressed.setCornerRadius(8 * d);
            pressed.setColor(0x1EFFFFFF);
            bg.addState(new int[]{android.R.attr.state_pressed}, pressed);
            bg.addState(new int[]{}, new GradientDrawable());
            badgeView.setBackground(bg);
        } catch (Throwable t) {
            PatchLog.w(TAG, "Failed to bind secondary audio badge", t);
        }
    }

    public static long eventQueue(Object period) {
        return PlaybackBadge.eventQueue(period);
    }

    public static boolean isAacCodec(String codec) {
        return "AAC".equals(AudioQualityModels.normalizeCodecLabel(codec));
    }

    public static void onRenderer(long queue, String media, long eventQueue, int downloadVariant,
            int depth, int rate, String codec, String group) {
        PlaybackBadge badge = PlaybackBadge.decoded(queue, media, eventQueue, downloadVariant, depth, rate, codec, group);
        if (badge == null) return;
        MAIN.post(() -> {
            if (!SpatialRenditions.matchesBadgeQueue(queue)) return;
            live = badge;
            LastPlaybackQuality.remember(badge);
            restoredBinauralQueueId = -1;
            if (AudioQualityFeatures.playbackQualitySwitch()) SpatialRenditions.onPlayingGroup(queue, group);
            BADGES.forEach((binding, state) -> {
                if (!state.waiting || !badge.matches(state.shown)) return;
                if (state.shown.isAac() && badge.isAac()) state.verified = true;
                else binding.voidhackRefreshQuality();
            });
            REFRESH_ENTRIES.run();
            AudioQualityMonitor.onLiveBadgeUpdated();
        });
    }

    static void onQueueChanged(long queue) {
        MAIN.post(() -> {
            if (live != null && live.queueId != queue) live = null;
            if (sessionBadge != null && sessionBadge.queueId != queue) sessionBadge = null;
            for (BadgeState state : BADGES.values()) {
                if (state.shown != null && state.shown.queueId != queue) state.verified = false;
            }
            REFRESH_ENTRIES.run();
            AudioQualityMonitor.onLiveBadgeUpdated();
        });
    }

    static PlaybackBadge liveBadgeForCurrentQueue() {
        PlaybackBadge active = live;
        if (active != null && !SpatialRenditions.matchesBadgeQueue(active.queueId)) {
            active = null;
        }
        PlaybackBadge session = sessionBadge;
        if (session != null && !SpatialRenditions.matchesBadgeQueue(session.queueId)) {
            session = null;
        }
        if (active != null && session != null && active.matches(session)
                && active.compatibleWith(session.variant, session.codec)) {
            int variant = active.variant >= 0 ? active.variant : session.variant;
            int depth = active.depth > 0 ? active.depth : session.depth;
            int rate = active.rate > 0 ? active.rate : session.rate;
            String codec = (active.codec != null && !active.codec.isEmpty()) ? active.codec : session.codec;
            return new PlaybackBadge(
                    active.queueId,
                    active.mediaId,
                    variant,
                    depth,
                    rate,
                    codec,
                    active.binaural || session.binaural);
        }
        return active != null ? active : session;
    }

    static boolean restoredBinaural(long queueId) {
        return queueId != -1 && restoredBinauralQueueId == queueId;
    }

    public static BadgeState badgeState(BadgeBinding binding) {
        return BADGES.computeIfAbsent(binding, unused -> new BadgeState());
    }

    public static Bundle forBadge(Bundle session, Bundle metadata, BadgeState state, boolean playing) {
        PlaybackBadge previous = state.shown;
        state.shown = null;
        state.verified = false;
        state.waiting = false;
        restoredBinauralQueueId = -1;
        if (session == null || metadata == null || session.getBoolean("com.apple.android.music.IS_REMOTE_PLAYBACK")
                || session.getBoolean(STATE + "EXTRA_LIVE_STREAM")) return session;
        long queue = metadata.getLong(METADATA + "ITEM_QUEUE_ID", -1);
        String media = metadata.getString(METADATA + "METADATA_KEY_MEDIA_ID");
        if (!PlaybackBadge.validItem(queue, media)) return session;
        PlaybackBadge stock = new PlaybackBadge(queue, media, session.getInt(VARIANT, -1),
                session.getInt(FORMAT + "BIT_DEPTH", -1), session.getInt(FORMAT + "SAMPLE_RATE", -1),
                session.containsKey(CODEC) ? session.getString(CODEC, "") : null, false);
        if (stock.variant >= AudioQualityModels.VARIANT_LOSSLESS && stock.matches(live) && live.isAac()) live = null;
        PlaybackBadge active = SpatialRenditions.matchesBadgeQueue(queue) ? live : null;
        PlaybackBadge saved = LastPlaybackQuality.saved();
        PlaybackBadge shown = stock.resolve(previous, active, saved, playing);
        state.shown = shown;
        state.verified = shown == active || shown == saved;
        state.waiting = stock.needsRenderer();
        if (SpatialRenditions.matchesBadgeQueue(queue) && shown.hasFormat()) {
            sessionBadge = shown;
        }
        if (shown == saved && shown != active && shown.binaural) restoredBinauralQueueId = queue;
        AudioQualityMonitor.onLiveBadgeUpdated();
        if (shown == stock || (stock.isAac() && shown.isAac())) return session;
        Bundle ui = new Bundle(session);
        ui.putInt(VARIANT, shown.variant);
        ui.putInt(FORMAT + "BIT_DEPTH", shown.depth);
        ui.putInt(FORMAT + "SAMPLE_RATE", shown.rate);
        ui.putString(CODEC, shown.codec);
        return ui;
    }

    public static void updateQualityEntry(View badge, String codec, int variant, BadgeState binding) {
        if (badge == null || !(badge.getParent() instanceof View parent)) return;
        if (!(parent.findViewWithTag("voidhack_quality_action") instanceof TextView entry)) return;
        EntryState state = BOUND_ENTRIES.computeIfAbsent(entry, unused -> new EntryState());
        state.badge = binding;
        state.aac = variant >= 0 && variant < AudioQualityModels.VARIANT_LOSSLESS
                && isAacCodec(codec);
        renderQualityEntry(entry, state);
    }

    static synchronized void requestQualityEntryRefresh() {
        if (AudioQualityFeatures.playbackQualitySwitch() && !MAIN.hasCallbacks(REFRESH_ENTRIES)) {
            MAIN.post(REFRESH_ENTRIES);
        }
    }

    private static void renderQualityEntry(TextView entry, EntryState state) {
        if (!(entry.getParent() instanceof View parent)) return;
        Context context = parent.getContext();
        View nativeLabel = parent.findViewById(AudioQualityStrings.id(context, "id", "audio_badge_with_text"));
        View nativeIcon = parent.findViewById(AudioQualityStrings.id(context, "id", "audio_badge_no_text"));
        PlaybackBadge badge = state.badge == null ? null : state.badge.shown;
        boolean current = badge != null && SpatialRenditions.matchesBadgeQueue(badge.queueId)
                && (!badge.matches(live) || live.isAac());
        boolean nativeVisible = nativeIcon == null || nativeIcon.getVisibility() == View.VISIBLE
                || nativeLabel == null || nativeLabel.getVisibility() == View.VISIBLE;
        boolean binaural = !nativeVisible && current && state.aac && AudioQualityFeatures.playbackQualitySwitch()
                && SpatialRenditions.playingBinauralForBadge(badge.queueId);
        boolean show = binaural || (state.aac && badge != null
                && badge.showAac(nativeVisible, current, state.badge.verified));
        if (show) {
            String label = binaural ? AudioQualityStrings.text(context, "playback_mode_binaural") : "AAC";
            if (!label.contentEquals(entry.getText())) entry.setText(label);
            if (!entry.hasOnClickListeners()) entry.setOnClickListener(v -> nativeIcon.performClick());
        }
        entry.setVisibility(show ? View.VISIBLE : View.GONE);
    }

    /**
     * Intercepts clicks on Now Playing audio badges (Lossless, Hi-Res Lossless, Dolby Atmos).
     * Returns true if handled (suppressing Apple Music's default plain AlertDialog).
     */
    public static boolean onBadgeClicked(
            View badgeView,
            Context context,
            int audioVariant,
            int bitDepth,
            int sampleRate,
            String codec,
            int audioCapabilities) {
        try {
            Activity activity = resolveActivity(context != null ? context
                    : (badgeView != null ? badgeView.getContext() : null));
            if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
                return false;
            }
            if (badgeView != null) {
                int withTextId = AudioQualityStrings.id(activity, "id", "audio_badge_with_text");
                int noTextId = AudioQualityStrings.id(activity, "id", "audio_badge_no_text");
                int viewId = badgeView.getId();
                if (viewId != withTextId && viewId != noTextId) {
                    return false;
                }
                badgeView.performHapticFeedback(HapticFeedbackConstants.CONTEXT_CLICK);
            }

            AudioQualitySheet.show(
                    activity,
                    badgeView,
                    audioVariant,
                    bitDepth,
                    sampleRate,
                    codec,
                    audioCapabilities
            );
            return true;
        } catch (Throwable t) {
            PatchLog.e(TAG, "Failed to present Audio Quality Signal Path sheet", t);
            return false;
        }
    }

    public static void openAudioQualitySettings(Context context) {
        if (context == null) return;
        try {
            int destId = AudioQualityStrings.id(context, "id", "settings_audio_quality");
            if (destId != 0) {
                nativeOpenSettings(context, destId);
            }
        } catch (Throwable t) {
            PatchLog.w(TAG, "Failed to navigate to Audio Quality Settings", t);
        }
    }

    /**
     * Patched at build time by AudioQualitySheetPatch to invoke Apple Music's resolved
     * navigation helper (M9.p.a(Context, int)) with R.id.settings_audio_quality.
     */
    public static void nativeOpenSettings(Context context, int destinationId) {
        // Replaced by bytecode patch.
    }

    /**
     * Resolves the currently playing track's [title, subtitle] strictly from the player container
     * owning the tapped badge view, never searching DecorView or background list fragments.
     */
    static String[] resolveTrackMetadata(View badgeView, Context context) {
        if (badgeView == null || context == null) return new String[]{"", ""};
        int currentItemId = AudioQualityStrings.id(context, "id", "current_player_item");
        int miniTitleId = AudioQualityStrings.id(context, "id", "mini_player_title");
        int miniSubtitleId = AudioQualityStrings.id(context, "id", "mini_player_subtitle");
        int titleId = AudioQualityStrings.id(context, "id", "title");
        int subtitleId = AudioQualityStrings.id(context, "id", "subtitle");

        ViewParent parent = badgeView.getParent();
        int depth = 0;
        while (parent instanceof ViewGroup && depth < 10) {
            ViewGroup group = (ViewGroup) parent;
            if (group.getId() == android.R.id.content) {
                break;
            }

            // 1. Lyrics / Queue sheets host track metadata inside direct child `current_player_item`.
            if (currentItemId != 0) {
                View currentItem = findDirectChildById(group, currentItemId);
                if (currentItem != null) {
                    String title = readTextById(currentItem, miniTitleId);
                    String subtitle = readTextById(currentItem, miniSubtitleId);
                    if (!title.isEmpty() || !subtitle.isEmpty()) {
                        return new String[]{title, subtitle};
                    }
                }
            }

            // 2. Full Now Playing screen (`music_player.xml`) hosts `title` and `subtitle` as direct children.
            if (titleId != 0) {
                View directTitle = findDirectChildById(group, titleId);
                if (directTitle instanceof TextView) {
                    String title = extractText((TextView) directTitle);
                    String subtitle = "";
                    if (subtitleId != 0) {
                        View directSub = findDirectChildById(group, subtitleId);
                        if (directSub instanceof TextView) {
                            subtitle = extractText((TextView) directSub);
                        }
                    }
                    if (!title.isEmpty() || !subtitle.isEmpty()) {
                        return new String[]{title, subtitle};
                    }
                }
            }

            parent = group.getParent();
            depth++;
        }
        return new String[]{"", ""};
    }

    private static View findDirectChildById(ViewGroup group, int targetId) {
        if (targetId == 0) return null;
        int count = group.getChildCount();
        for (int i = 0; i < count; i++) {
            View child = group.getChildAt(i);
            if (child != null && child.getId() == targetId) {
                return child;
            }
        }
        return null;
    }

    private static String readTextById(View container, int id) {
        if (container == null || id == 0) return "";
        View v = container.findViewById(id);
        return v instanceof TextView ? extractText((TextView) v) : "";
    }

    private static String extractText(TextView tv) {
        CharSequence text = tv.getText();
        return text != null ? text.toString().trim() : "";
    }

    private static Activity resolveActivity(Context context) {
        Context c = context;
        int depth = 0;
        while (c instanceof ContextWrapper && depth < 10) {
            if (c instanceof Activity) return (Activity) c;
            c = ((ContextWrapper) c).getBaseContext();
            depth++;
        }
        return c instanceof Activity ? (Activity) c : null;
    }
}
