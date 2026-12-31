package io.github.sabopura.violatv.ads;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Handler;
import android.os.Looper;
import android.util.DisplayMetrics;
import android.util.Log;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import org.json.JSONException;
import org.json.JSONObject;

import java.lang.ref.WeakReference;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import io.github.sabopura.violatv.core.ByIdentity;
import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.OnWindow;
import io.github.sabopura.violatv.core.Settings;
import io.github.sabopura.violatv.core.Totals;
import io.github.sabopura.violatv.core.Trace;
import io.github.sabopura.violatv.layout.NamedViews;
import io.github.sabopura.violatv.layout.ScreenWatch;
import io.github.sabopura.violatv.playback.PlayerEvents;
import io.github.sabopura.violatv.ui.SettingsActivity;

/**
 * Feature A2. Overlaid Multi-Ad Format cues (audio ads and squeezeback display ads over live video) are stopped
 * before the player starts them, while an ad stitched into the stream itself (one feature A1 could not avoid) is
 * announced by a cue in the playlist and Twitch shows its own ad bar (countdown, Learn more, progress bar, mute
 * icon) over the video while it plays. While the switch is on, the player's sound goes off from a stitched cue
 * until the stream is back (or the ads' own length has passed), and the ad bar's area and widgets are covered
 * with a quiet notice (offering a shortcut to ViolaTV's ad-free proxy setting while off) so neither the ad nor
 * Twitch's overlay is seen, heard or tapped by mistake. A stitched ad still plays for its length and counts as watched.
 */
public final class StreamAds {
    private static final int FEATURE = Features.ADS_COVER;
    static final String STITCHED = "twitch-stitched-ad";
    static final String SOURCE = "twitch-stream-source";
    static final String MAF = "twitch-maf-ad";
    static volatile String lastMafId;
    /** The React Native player's playback, whose cues come as text. */
    static final String RN_SLOT = "com.twitchrn.player.PlaybackSlot";
    /** The longest a break is taken to last, as Twitch's longest breaks; then the sound comes back anyway. */
    static final long LONGEST_MILLIS = 240_000;
    /** Added to a break's length, so the sound doesn't come back on the ad's last second. */
    static final long SLACK_MILLIS = 5_000;
    /** Minimum player height (dp) to show the proxy tip and shortcut button under the muted-ad countdown line. */
    static final int COMPACT_MIN_DP = 148;
    /** Twitch's video surface containers inside the player view delegate, below Mini-Player controls and ad overlays. */
    static final String[] VIDEO_HOSTS = {"playback_view_container", "player_pane"};
    private static int[] videoHostIds;
    private static int stopContainerId;
    /** Players whose sound ViolaTV turned off for a break. */
    private static final Map<Object, Break> BREAKS = Collections.synchronizedMap(new WeakHashMap<>());
    /** Ad bars ViolaTV covered, with the appearance, notice card and child visibilities each had. */
    private static final Map<View, Cover> COVERED = new WeakHashMap<>();
    /** Video containers ViolaTV shielded so ads stay hidden when Twitch sets the ad bar GONE in Mini-Player or PiP. */
    private static final Map<View, VideoCover> VIDEO_COVERED = new WeakHashMap<>();
    private static Handler main;
    /** Players whose break is on a channel the viewer supports (A8), until when at most; their ads and ad bar stay as Twitch's. */
    private static final Map<Object, Long> ASIDE = Collections.synchronizedMap(new WeakHashMap<>());
    /** The live channel each React Native PlaybackSlot last loaded, by slot identity. */
    static final ByIdentity<String> RN_CHANNELS = new ByIdentity<>();
    /** When covering is off there is no Break to transfer, but A1 still needs the original IVS cue. */
    private static final ByIdentity<WeakReference<Object>> RN_AD_SLOTS = new ByIdentity<>();
    /** Only the first media response for this exact startSource call can precede the initial IVS cue. */
    private static final Map<String, WeakReference<Object>> RN_OPENING = Collections.synchronizedMap(new WeakHashMap<>());
    private static final Pattern SESSION_ID = Pattern.compile("[?&]play_session_id=([A-Za-z0-9_-]{1,128})(?:&|$)");

    /** A break on one player: whether its sound was off before, and what turns it back on in time. */
    static final class Break implements Runnable {
        Object player;
        final WeakReference<Object> media;
        final boolean wasMuted;
        boolean awaitingCue;
        long firstAd;
        long programBeforeAd;
        WeakReference<View> video;
        Drawable foreground;
        VideoShield shield;
        NamedViews links;
        OnWindow mounting;
        long mountingUntil;
        long liveStart;
        long giveUpAt;
        long checkFramesAt;
        long frames;
        int updates;

        Break(Object player, Object media, boolean wasMuted) {
            this.player = player;
            this.media = new WeakReference<>(media);
            this.wasMuted = wasMuted;
        }

        @Override public void run() {
            try {
                if (BREAKS.get(player) != this) return;
                boolean scheduled = false;
                try {
                    if (liveStart > 0 && StitchedAds.now() < giveUpAt && on() && waitingForLive()) {
                        scheduled = main().postDelayed(this, 100);
                    }
                } finally {
                    if (!scheduled) end(player);
                }
            } catch (Throwable error) {
                Guard.failed(FEATURE, error);
            }
        }

        // A source marker can precede the last decoded ad frames. During a discontinuity IVS can already
        // report PLAYING with advancing position while its sync clock is still on the ad timeline.
        private boolean waitingForLive() {
            Object ivs = media.get();
            if (ivs == null) return false;
            try {
                long time = ((Number) read(ivs, "getSyncTime")).longValue();
                if (time > 0 && time < liveStart) {
                    if (checkFramesAt == 0) checkFramesAt = StitchedAds.now() + 2_000;
                    return true;
                }
                if (checkFramesAt == 0) return false;
                // On a rescue IVS can play its queued ad segment, then freeze its last frame. The clock
                // and PLAYING state keep advancing. Wait for two renderer updates past that segment.
                if (StitchedAds.now() < checkFramesAt) return true;
                Object stats = read(ivs, "getStatistics");
                long rendered = ((Number) read(stats, "getRenderedFrames")).longValue();
                if (rendered <= 0) return false; // Audio only.
                if (frames > 0 && rendered > frames) updates++;
                frames = rendered;
                return updates < 2;
            } catch (ReflectiveOperationException | RuntimeException unavailable) {
                return false;
            }
        }

        private static Object read(Object target, String name) throws ReflectiveOperationException {
            java.lang.reflect.Method method = target.getClass().getMethod(name);
            method.setAccessible(true);
            return method.invoke(target);
        }

        void live(String date) {
            if (liveStart > 0) return;
            long start = programTime(date);
            if (start <= 0) {
                end(player);
                return;
            }
            // IVS can replay the previous live marker just before the first timed ad cue.
            // Keep the short fallback timer intact until a marker from this break arrives.
            if (awaitingCue && start < firstAd) return;
            liveStart = start;
            long now = StitchedAds.now();
            giveUpAt = now + 8_000;
            checkFramesAt = StitchedAds.avoiding(channelOf(player)) ? now + 2_000 : 0;
            frames = 0;
            updates = 0;
            main().removeCallbacks(this);
            run();
        }

        // Only scan the window while React mounts the controls. Later countdown ticks can
        // make an existing label visible again without another global layout.
        private void watchMount(View view) {
            mountingUntil = StitchedAds.now() + 500;
            if (mounting == null) mounting = OnWindow.preDraw(view, this::onPreDraw, error -> Guard.failed(FEATURE, error));
        }

        private boolean onPreDraw() {
            try {
                if (StitchedAds.now() >= mountingUntil) links.rehideReactControls();
                else ScreenWatch.refresh(StreamAds::rnControls);
            } catch (Throwable error) {
                stopMount();
                Guard.failed(FEATURE, error);
            }
            return true;
        }

        private void stopMount() {
            if (mounting != null) mounting.stop();
            mounting = null;
        }

        void attach(View view) {
            View old = video == null ? null : video.get();
            if (old == view && (view == null ? video == null : view.getForeground() == shield)) {
                if (view != null) watchMount(view);
                return;
            }
            stopMount();
            if (links != null) {
                // RN unmounts the outgoing link after the live cue. Give it a frame to leave without
                // briefly showing a clickable ad on the first live picture. Sound and video return now.
                if (liveStart > 0 && view == null && old != null && old.isAttachedToWindow() && !BREAKS.containsKey(player)) {
                    old.postOnAnimationDelayed(links::putBack, 32);
                } else links.putBack();
            }
            if (old != null && old.getForeground() == shield) old.setForeground(foreground);
            video = null;
            foreground = null;
            shield = null;
            if (view != null) {
                video = new WeakReference<>(view);
                foreground = view.getForeground();
                shield = new VideoShield(view.getContext());
                shield.update("");
                view.setForeground(shield);
                if (links == null) links = new NamedViews().testIds("theatre-ad-learn-more", "theatre-ad-metadata-annotation",
                        "theatre-ad-app-install", "theatre-ad-countdown", "theatre-ad-progress", "theatre-ad-progress-track",
                        "welcome-banner-pushdown");
                watchMount(view);
            }
        }
    }

    /** What an ad bar had before ViolaTV covered it, ViolaTV's quiet notice inside it, and the child views ViolaTV hid. */
    static final class Cover {
        final Drawable background;
        final Drawable foreground;
        final boolean clickable;
        final Set<View> hidden = Collections.newSetFromMap(new WeakHashMap<>());
        final Map<View, Float> alphas = new WeakHashMap<>();
        FrameLayout notice;
        TextView status;
        TextView detail;
        TextView action;

        Cover(Drawable background, Drawable foreground, boolean clickable) {
            this.background = background;
            this.foreground = foreground;
            this.clickable = clickable;
        }
    }

    /** Saved foreground and active shield on a native player's video surface container. */
    static final class VideoCover {
        final Drawable foreground;
        final VideoShield shield;
        WeakReference<View> bar;
        Break owner;

        VideoCover(Drawable foreground, VideoShield shield, View bar) {
            this.foreground = foreground;
            this.shield = shield;
            this.bar = new WeakReference<>(bar);
        }

        void restore(View video) {
            if (video.getForeground() == shield) video.setForeground(foreground);
        }
    }

    /** Opaque Nocturne backdrop over the video container, with a compact bottom badge visible when minimized to Mini-Player. */
    static final class VideoShield extends Drawable {
        private final float density;
        private final float scaledDensity;
        private final Drawable bg = backdrop();
        private final Paint pillFill = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint pillStroke = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint labelPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private int width;
        private int height;
        String label = "";

        VideoShield(Context context) {
            DisplayMetrics dm = context.getResources().getDisplayMetrics();
            density = dm.density > 0 ? dm.density : 1f;
            scaledDensity = dm.scaledDensity > 0 ? dm.scaledDensity : density;
            pillFill.setStyle(Paint.Style.FILL);
            pillFill.setColor(0xE6221D30);
            pillStroke.setStyle(Paint.Style.STROKE);
            pillStroke.setStrokeWidth(Math.max(1f, density));
            pillStroke.setColor(0xFF3E3456);
            labelPaint.setColor(0xFFF2EEFA);
            labelPaint.setTypeface(Typeface.DEFAULT_BOLD);
            labelPaint.setTextAlign(Paint.Align.CENTER);
            labelPaint.setTextSize(11f * scaledDensity);
        }

        void update(String countdown) {
            boolean ja = "ja".equals(Locale.getDefault().getLanguage());
            String head = ja ? "広告を消音・非表示中" : "Ad muted";
            label = countdown.isEmpty() ? head : head + " • " + countdown;
            invalidateSelf();
        }

        @Override
        public void setBounds(int left, int top, int right, int bottom) {
            super.setBounds(left, top, right, bottom);
            width = right - left;
            height = bottom - top;
        }

        @Override
        public void draw(Canvas canvas) {
            int w = width > 0 ? width : canvas.getWidth();
            int h = height > 0 ? height : canvas.getHeight();
            bg.setBounds(0, 0, w, h);
            bg.draw(canvas);
            if (w < Math.round(120 * density) || h < Math.round(68 * density)) return;
            float padX = 10f * density;
            float pillH = 22f * density;
            float textW = Math.max(labelPaint.measureText(label), 48f * density);
            float pillW = Math.min(w - 12f * density, textW + padX * 2f);
            float left = (w - pillW) / 2f;
            float bottom = h - 8f * density;
            float top = bottom - pillH;
            float radius = pillH / 2f;
            canvas.drawRoundRect(left, top, left + pillW, bottom, radius, radius, pillFill);
            canvas.drawRoundRect(left, top, left + pillW, bottom, radius, radius, pillStroke);
            canvas.drawText(label, w / 2f, top + pillH / 2f + 3.8f * scaledDensity, labelPaint);
        }

        @Override
        public void setAlpha(int alpha) {
        }

        @Override
        public void setColorFilter(ColorFilter colorFilter) {
        }

        @Override
        public int getOpacity() {
            return PixelFormat.OPAQUE;
        }
    }

    private StreamAds() {
    }

    /** Hook (SkipIf at the entry of the player's cue handler, which skips multi-ad format cues and listens for ad breaks). */
    public static boolean cue(Object player, JSONObject cue) {
        try {
            return handleCue(player, cue, true);
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
            return false;
        }
    }

    private static boolean handleCue(Object player, JSONObject cue, boolean normalize) {
        if (on()) {
            if (skipMaf(player, cue)) return true;
            heard(player, cue);
        } else if (BREAKS.containsKey(player)) {
            onPlayerThread(() -> end(player));
        }
        if (StitchedAds.on()) syncAdCue(player, cue, normalize);
        return false;
    }

    /** Skips Multi-Ad Format cues (audio ads and squeezeback stream display ads) unless the viewer supports the channel. */
    static boolean skipMaf(Object player, JSONObject cue) {
        if (!MAF.equals(cue.optString("CLASS"))) return false;
        if (supportedLiveChannel(player)) return false;
        String id = cue.optString("ID");
        if (id.isEmpty() || !id.equals(lastMafId)) {
            lastMafId = id;
            Totals.add(Totals.ADS_SKIPPED);
            Trace.note(FEATURE, "a multi-ad format cue (audio or display ad over live video) was skipped");
        }
        return true;
    }

    /** The live channel [player] plays: IVS's path when it holds one, else the channel RN's setStreamUrl gave the slot. */
    static String channelOf(Object player) {
        String channel = Support.channelOfPlayer(media(player));
        return channel != null ? channel : RN_CHANNELS.get(player);
    }

    private static boolean supportedLiveChannel(Object player) {
        return Support.watchesPlayer(media(player)) || Support.watches(RN_CHANNELS.get(player));
    }

    private static void syncAdCue(Object player, JSONObject cue, boolean normalize) {
        try {
            String kind = cue.optString("CLASS");
            if (STITCHED.equals(kind)) {
                String channel = channelOf(player);
                if (!Support.watches(channel)) {
                    StitchedAds.notePlayerAdCue(channel);
                    if (!normalize && !on()) RN_AD_SLOTS.put(media(player), new WeakReference<>(player));
                    if (normalize) singleAdPod(cue);
                }
            } else if (SOURCE.equals(kind) && "live".equals(cue.optString("X-TV-TWITCH-STREAM-SOURCE"))) {
                String channel = channelOf(player);
                StitchedAds.notePlayerLiveCue(channel);
                // RN can adopt a preloaded player after its opening ticket has expired. Bind only
                // to the actual rendition IVS is playing, never just to a matching channel.
                if (!normalize && channel != null && on()) {
                    StitchedAds.Stream stream = StitchedAds.STREAMS.get(channel.toLowerCase(Locale.ROOT));
                    if (stream != null && ownsVariant(player, stream)) stream.opening = new WeakReference<>(player);
                }
            }
        } catch (Throwable error) {
            Guard.failed(Features.ADS_STITCHED, error);
        }
    }

    /**
     * Marks a multi-ad stitched cue as a single-ad pod (position 0, length 1) while stitched-ad avoidance is active.
     * Twitch's native player only leaves its interruptive-ad state (which disables player overlay taps and menus) on a
     * live-source cue when the active ad's position equals length minus one; when a backup rescues mid-pod before the
     * last ad arrives, keeping position 0 / length 1 lets the live-source cue unlock controls immediately while trimming
     * filled duration on later ads keeps an unrescued countdown accurate.
     */
    static void singleAdPod(JSONObject cue) throws JSONException {
        if (!STITCHED.equals(cue.optString("CLASS"))) return;
        int length = cue.optInt("X-TV-TWITCH-AD-POD-LENGTH", 1);
        int position = cue.optInt("X-TV-TWITCH-AD-POD-POSITION", 0);
        if (length <= 1 && position == 0) return;
        if (position > 0) {
            double each = cue.optDouble("DURATION", 0);
            double filled = cue.optDouble("X-TV-TWITCH-AD-POD-FILLED-DURATION", 0);
            if (each > 0 && filled > 0) {
                double remaining = Math.min(filled, Math.max(each, (length - position) * each));
                cue.put("X-TV-TWITCH-AD-POD-FILLED-DURATION", String.format(Locale.US, "%.3f", remaining));
            }
        }
        cue.put("X-TV-TWITCH-AD-POD-LENGTH", "1");
        cue.put("X-TV-TWITCH-AD-POD-POSITION", "0");
    }

    static void heard(Object player, JSONObject cue) {
        String kind = cue.optString("CLASS");
        if (STITCHED.equals(kind)) {
            long millis = breakMillis(cue);
            if (supportedLiveChannel(player)) {
                long now = StitchedAds.now();
                Long before = ASIDE.put(player, now + millis);
                if (before == null || before < now) {
                    Log.i(Guard.TAG, "an ad break on a channel you support: it plays as Twitch's");
                    Trace.note(FEATURE, "an ad break on a channel you support: it plays as Twitch's");
                }
                // The channel may have been added during the break: what was turned off comes back.
                onPlayerThread(() -> end(player));
                return;
            }
            ASIDE.remove(player);
            onPlayerThread(() -> begin(player, millis));
        } else if (SOURCE.equals(kind) && "live".equals(cue.optString("X-TV-TWITCH-STREAM-SOURCE"))) {
            ASIDE.remove(player);
            String date = cue.optString("START-DATE");
            onPlayerThread(() -> {
                Break held = BREAKS.get(player);
                if (held != null) held.live(date);
                else end(player);
            });
        }
    }

    /**
     * Hook (SkipIf at the entry of the React Native player's ad cue router, which skips multi-ad format cues): the same cues
     * as the native player's, as JSON text. That player (when the native player feature is off) has no ad bar
     * of Twitch's Android screens, so its video view is covered instead.
     */
    public static boolean rnCue(Object slot, String cue) {
        try {
            if (on() || StitchedAds.on() || BREAKS.containsKey(slot)) return rnText(slot, cue, false);
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
        return false;
    }

    /**
     * Hook (ReplaceCalls of HeldAdCueReplay.adopt inside PlaybackSlot.adoptWarmPlayer, withThis = true): mutes and covers
     * stitched ad cues buffered during warm preload immediately even before React Native mounts and sets ownsAdState.
     */
    public static boolean rnAdoptCues(Object slot, Object replay, List<?> cues, boolean ownsAdState) {
        boolean adopted = false;
        boolean called = false;
        try {
            adopted = adoptHeldCues(replay, cues, ownsAdState);
            called = true;
            if (!ownsAdState && slot != null && (on() || StitchedAds.on())) {
                noteRnSlotChannel(slot);
                if (cues != null) {
                    for (Object item : cues) {
                        if (item instanceof String) rnText(slot, (String) item, true);
                    }
                }
            }
        } catch (Throwable error) {
            if (!called) throw error;
            Guard.failed(FEATURE, error);
        }
        return adopted;
    }

    /**
     * Hook (SkipIf at the entry of PlaybackSlot.handleMetadata, which never skips): handles stitched ad cues arriving
     * while ownsAdState is still false (before React Native finishes mounting), when Twitch otherwise holds or drops them.
     */
    public static boolean rnMetadata(Object slot, String type, ByteBuffer data) {
        try {
            if ((on() || StitchedAds.on() || BREAKS.containsKey(slot)) && slot != null && data != null
                    && ("text/plain".equals(type) || "text/json".equals(type) || "application/json".equals(type))
                    && !Boolean.TRUE.equals(rnField(slot, "ownsAdState"))
                    && rnField(slot, "lastSourceFence") == null) {
                noteRnSlotChannel(slot);
                int remaining = data.remaining();
                if (remaining > 0 && remaining <= StitchedAds.MOST) {
                    ByteBuffer copy = data.duplicate();
                    byte[] bytes = new byte[remaining];
                    copy.get(bytes);
                    rnText(slot, new String(bytes, StandardCharsets.UTF_8), true);
                }
            }
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
        return false;
    }

    private static void noteRnSlotChannel(Object slot) {
        if (RN_CHANNELS.get(slot) != null) return;
        Object loaded = rnField(slot, "loadedUrl");
        if (loaded instanceof String) {
            String channel = StitchedAds.channelOf(PlaylistProxy.usherOf((String) loaded));
            if (channel != null) RN_CHANNELS.put(slot, channel);
        }
    }

    private static boolean rnText(Object slot, String cue, boolean early) {
        if (cue == null || cue.length() > StitchedAds.MOST || !cue.contains("\"CLASS\"")) return false;
        JSONObject parsed;
        try {
            parsed = new JSONObject(cue);
        } catch (JSONException notJson) {
            return false;
        }
        // Held metadata is replayed through the router later, where MAF is counted and skipped once.
        if (early && MAF.equals(parsed.optString("CLASS"))) return false;
        String kind = parsed.optString("CLASS");
        if (STITCHED.equals(kind) || (SOURCE.equals(kind) && "live".equals(parsed.optString("X-TV-TWITCH-STREAM-SOURCE")))) {
            forgetOpening(slot);
        }
        return handleCue(slot, parsed, false);
    }

    private static void forgetOpening(Object slot) {
        synchronized (RN_OPENING) {
            RN_OPENING.values().removeIf(ref -> ref.get() == slot);
        }
    }

    /** A real IVS reload starts a new source even after an error on the same URL. */
    public static boolean rnStarting(Object slot, String url) {
        try {
            if (url != null && url.equals(rnField(slot, "loadedUrl")) && BREAKS.containsKey(slot)) loading(slot);
            rnLoading(slot, url);
            String channel = RN_CHANNELS.get(slot);
            if (url != null && channel != null && on() && StitchedAds.on()) expectFirstMedia(slot, channel, url);
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
        return false;
    }

    // The feed can have already loaded the master or even the media. IVS adds its own query parameters.
    private static void expectFirstMedia(Object slot, String channel, String url) {
        forgetOpening(slot);
        WeakReference<Object> ticket = new WeakReference<>(slot);
        RN_OPENING.put(url, ticket);
        StitchedAds.Stream stream = StitchedAds.STREAMS.get(channel.toLowerCase(Locale.ROOT));
        if (stream == null || !sameSession(stream.master, url)) return;
        synchronized (stream) {
            if (stream.opening != null || stream.firstResponse < 0) return;
            if (stream.firstResponse > 0 && !ownsVariant(slot, stream)) return;
            stream.opening = ticket;
            if (stream.firstResponse == 0) return;
        }
        queueOpening(stream);
    }

    private static boolean sameSession(String master, String url) {
        if (master.equals(url)) return true;
        Matcher left = SESSION_ID.matcher(master);
        Matcher right = SESSION_ID.matcher(url);
        return left.find() && right.find() && left.group(1).equals(right.group(1));
    }

    /** The opposite order: RN started first, then IVS requested the master with extra arguments. */
    static WeakReference<Object> openingFor(String channel, String master) {
        synchronized (RN_OPENING) {
            WeakReference<Object> match = null;
            for (Map.Entry<String, WeakReference<Object>> start : RN_OPENING.entrySet()) {
                Object slot = start.getValue().get();
                if (slot == null || !channel.equalsIgnoreCase(RN_CHANNELS.get(slot)) || !sameSession(master, start.getKey())) continue;
                if (match != null) return null;
                match = start.getValue();
            }
            return match;
        }
    }

    private static boolean ownsVariant(Object slot, StitchedAds.Stream stream) {
        Object player = media(slot);
        String path = player == null ? null : Support.pathOf(player);
        if (path == null || !path.startsWith("#EXTM3U")) return false;
        for (Master.Variant variant : Master.read(path).variants) {
            StitchedAds.Rendition rendition = StitchedAds.RENDITIONS.get(variant.url);
            if (rendition != null && rendition.stream == stream) return true;
        }
        return false;
    }

    /** IVS may render its first ad frame before it posts the timed metadata, even on the main thread. */
    static void firstMedia(StitchedAds.Rendition rendition, Playlist original) {
        StitchedAds.Stream stream = rendition.stream;
        try {
            if (stream.firstResponse > 0) {
                synchronized (stream) {
                    if (StitchedAds.now() - stream.firstResponse > 3_000 ||
                            (stream.opening == null && stream.firstAdVariant == rendition.variant && original != null
                                    && !original.segments.isEmpty() && !original.hasAd())) stream.firstResponse = -1;
                }
                return;
            }
            boolean preroll = false;
            if (original != null && !original.segments.isEmpty()) {
                Playlist.Segment first = original.segments.get(0);
                // A live sequence after the preroll numbers earlier segments retroactively.
                preroll = first.ad() && (Playlist.hasStitchedAdCue(first)
                        || original.head.stream().anyMatch(Playlist::isStitchedAdCue))
                        && original.head.stream().noneMatch(line -> line.startsWith("#EXT-X-TWITCH-LIVE-SEQUENCE:"))
                        && original.segments.get(Math.max(0, original.segments.size() - 2)).ad();
            }
            synchronized (stream) {
                if (stream.firstResponse != 0) return;
                stream.firstAdVariant = preroll ? rendition.variant : null;
                stream.firstResponse = preroll ? StitchedAds.now() : -1;
                if (stream.opening == null || !preroll) return;
            }
            queueOpening(stream);
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
    }

    private static long programTime(String date) {
        if (date == null || date.length() > 64) return 0;
        try {
            return Instant.parse(date).toEpochMilli();
        } catch (RuntimeException invalid) {
            return 0;
        }
    }

    /** Bridge the gap until the next timed cue only for the player receiving the fallback.
     * A real cue takes over the timer. Without another ad playlist the short guard expires. */
    static void fallback(StitchedAds.Rendition rendition, Playlist original) {
        if (!on()) return;
        long programAtDelivery = rendition.stream.programThrough;
        long firstServed = rendition.first;
        boolean numbered = original.segments.get(0).numbered;
        int first = original.segments.size() - 1;
        // Exclude any discarded prefix, even if preroll starts at zero. Only numbered
        // segments can also overlap program already delivered on another quality.
        while (first > 0) {
            Playlist.Segment previous = original.segments.get(first - 1);
            if (!previous.ad() || previous.sequence < firstServed
                    || (previous.numbered && previous.sequence <= programAtDelivery)) break;
            first--;
        }
        long firstAd = programTime(Playlist.programDateTime(original.segments.get(first)));
        post(() -> {
            StitchedAds.Stream stream = rendition.stream;
            // Only Twitch's live sequence is shared by qualities. A preroll can start again at zero.
            if (!numbered && stream.programThrough > programAtDelivery) return;
            if ((numbered && rendition.served <= stream.programThrough) || rendition.served <= rendition.guardedThrough
                    || !rendition.adServed || !on() || !StitchedAds.on() || Support.watches(stream.channel)
                    || StitchedAds.RENDITIONS.get(rendition.variant.url) != rendition) return;
            Object player = stream.opening == null ? null : stream.opening.get();
            if (player != null) {
                Object loaded = rnField(player, "loadedUrl");
                if (!stream.channel.equalsIgnoreCase(RN_CHANNELS.get(player)) || !(loaded instanceof String)
                        || !sameSession(stream.master, (String) loaded)
                        || (!stream.master.equals(loaded) && !ownsVariant(player, stream))) return;
            } else {
                player = PlayerEvents.visiblePlayer();
                if (player == null || !ownsVariant(player, stream)) return;
            }
            Break held = BREAKS.get(player);
            if ((held == null || held.awaitingCue) && !supportedLiveChannel(player)) {
                rendition.guardedThrough = rendition.served;
                Break guard = begin(player, 6_000, true);
                // A sliding window can drop the first ad. Only new program starts a new gap.
                if (guard != null && (guard.firstAd == 0 || guard.programBeforeAd != programAtDelivery)) {
                    guard.firstAd = firstAd;
                    guard.programBeforeAd = programAtDelivery;
                }
            }
        });
    }

    private static void queueOpening(StitchedAds.Stream stream) {
        long received = stream.firstResponse;
        stream.firstResponse = -1;
        post(() -> {
            if (!RN_OPENING.values().remove(stream.opening) || StitchedAds.now() - received > 3_000) return;
            Object slot = stream.opening.get();
            if (slot == null || !stream.channel.equalsIgnoreCase(RN_CHANNELS.get(slot)) || BREAKS.containsKey(slot)) return;
            Object loaded = rnField(slot, "loadedUrl");
            if (loaded instanceof String && sameSession(stream.master, (String) loaded)
                    && (stream.master.equals(loaded) || ownsVariant(slot, stream))
                    && StitchedAds.on() && !supportedLiveChannel(slot)) {
                begin(slot, 3_000, true);
            }
        });
    }

    /** Older clients expose only setStreamUrl, which can retain an in-progress source. */
    public static boolean rnLoading(Object slot, String url) {
        try {
            if (url == null) return false;
            if (!url.equals(rnField(slot, "loadedUrl")) && (RN_CHANNELS.get(slot) != null || BREAKS.containsKey(slot))) loading(slot);
            if (on() || StitchedAds.on() || Support.on()) {
                String channel = StitchedAds.channelOf(PlaylistProxy.usherOf(url));
                if (channel != null) RN_CHANNELS.put(slot, channel);
                if (!on() && StitchedAds.playerAdEpoch(channel) > 0) {
                    Object ivs = media(slot);
                    WeakReference<Object> owner = RN_AD_SLOTS.get(ivs);
                    Object old = owner == null ? null : owner.get();
                    if (old != null && old != slot && channel.equalsIgnoreCase(RN_CHANNELS.get(old)) && media(old) == null) {
                        RN_CHANNELS.remove(old);
                        RN_AD_SLOTS.put(ivs, new WeakReference<>(slot));
                    }
                }
                if (on() && !BREAKS.isEmpty() && !Support.watches(channel)) adoptBreak(slot);
            }
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
        return false;
    }

    /** Twitch transfers the same IVS player from the feed without replaying its active ad cue. */
    private static void adoptBreak(Object slot) {
        Object ivs = media(slot);
        if (ivs == null) return;
        synchronized (BREAKS) {
            for (Break held : BREAKS.values()) {
                if (held.player == slot || held.media.get() != ivs || media(held.player) != null) continue;
                BREAKS.remove(held.player);
                RN_CHANNELS.remove(held.player);
                held.player = slot;
                BREAKS.put(slot, held);
                held.attach(rnVideo(slot));
                return;
            }
        }
    }

    public static void start(Application app) {
        ScreenWatch.add(app, StreamAds::rnControls);
    }

    /** Hide the ad links and timer above the video, leaving skip, exit and sound controls usable. */
    static void rnControls(Activity activity, View decor) {
        if (BREAKS.isEmpty()) return;
        synchronized (BREAKS) {
            if (!on()) {
                for (Object player : new ArrayList<>(BREAKS.keySet())) end(player);
                return;
            }
            for (Break held : BREAKS.values()) {
                View edge = held.video == null ? null : held.video.get();
                if (edge == null || held.links == null) continue;
                try {
                    if (edge.getRootView() == decor) held.links.look(activity, decor, edge.isShown());
                } catch (Throwable error) {
                    held.links.putBack();
                    Guard.failed(FEATURE, error);
                }
            }
        }
    }

    /** A detached surface may be reused by a different slot before this one reconnects. */
    public static boolean rnDetached(Object slot, Object edge) {
        try {
            Break held = BREAKS.get(slot);
            if (held != null && held.video != null && held.video.get() == edge) held.attach(null);
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
        return false;
    }

    /** A cached slot can move to a different surface without a load or any new metadata. */
    public static boolean rnAttached(Object slot, Object edge) {
        try {
            Break held = BREAKS.get(slot);
            if (held != null && edge instanceof View) {
                if (on() && !supportedLiveChannel(slot)) held.attach((View) edge);
                else end(slot);
            }
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
        return false;
    }

    /** Hook at a native load or RN release. A surrendered player may be claimed in this same main-loop turn. */
    public static boolean loading(Object player) {
        try {
            forgetOpening(player);
            ASIDE.remove(player);
            Break held = BREAKS.get(player);
            String channel = RN_CHANNELS.get(player);
            if ((held != null || StitchedAds.playerAdEpoch(channel) > 0)
                    && RN_SLOT.equals(player.getClass().getName()) && media(player) == null) {
                post(() -> {
                    if (BREAKS.get(player) == held && RN_CHANNELS.get(player) == channel) finishLoading(player);
                });
            } else {
                finishLoading(player);
            }
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
        return false;
    }

    private static void finishLoading(Object player) {
        onPlayerThread(() -> end(player));
        if (!StitchedAds.PLAYER_AD_EPOCH.isEmpty()) {
            try {
                StitchedAds.notePlayerLiveCue(channelOf(player));
            } catch (Throwable error) {
                Guard.failed(Features.ADS_STITCHED, error);
            }
        }
        RN_CHANNELS.remove(player);
    }

    /** How long the break the [cue] starts lasts at most: this ad and the ones after it in the break, plus slack. */
    static long breakMillis(JSONObject cue) {
        double each = cue.optDouble("DURATION", 30);
        int length = cue.optInt("X-TV-TWITCH-AD-POD-LENGTH", 1);
        int position = cue.optInt("X-TV-TWITCH-AD-POD-POSITION", 0);
        double seconds = Math.max(1, length - position) * each;
        return Math.min(Math.round(seconds * 1000), LONGEST_MILLIS) + SLACK_MILLIS;
    }

    /** On the main thread: [player]'s sound goes off until the break ends, or until [millis] have passed. */
    static void begin(Object player, long millis) {
        begin(player, millis, false);
    }

    private static Break begin(Object player, long millis, boolean awaitingCue) {
        if (!on()) return null;
        Break known = BREAKS.get(player);
        Object media = media(player);
        if (known != null && known.media.get() != media) {
            end(player);
            known = null;
        }
        boolean first = known == null;
        if (first) {
            if (media == null) {
                Trace.note(FEATURE, "an ad break, but no sound to turn off in " + player.getClass().getName());
                return null;
            }
            boolean wasMuted = isMuted(media);
            known = new Break(player, media, wasMuted);
            BREAKS.put(player, known);
        }
        boolean scheduled = false;
        try {
            if (!awaitingCue && (first || known.awaitingCue)) Totals.add(Totals.ADS_COVERED);
            known.awaitingCue = awaitingCue;
            if (first) {
                if (!known.wasMuted) setMuted(media, true);
                Trace.note(FEATURE, "an ad break of " + millis / 1000 + " s at most: sound off" + (known.wasMuted ? " (it was off)" : ""));
            } else {
                main().removeCallbacks(known);
                known.liveStart = 0;
            }
            if (RN_SLOT.equals(player.getClass().getName())) {
                known.attach(rnVideo(player));
            } else {
                // The bar renders after the IVS cue. Cover the owning surface in the same turn as mute.
                View video = PlayerEvents.videoFor(media);
                if (video != null) shieldVideo(video, video, "").owner = known;
            }
            scheduled = main().postDelayed(known, millis);
            return scheduled ? known : null;
        } finally {
            if (!scheduled) end(player);
        }
    }

    /** On the main thread: [player]'s break is over; its sound comes back as it was. */
    static void end(Object player) {
        Break over = BREAKS.remove(player);
        try {
            if (over == null) return;
            try {
                main().removeCallbacks(over);
                over.attach(null);
            } finally {
                Object media = over.media.get();
                if (!over.wasMuted && media != null) setMuted(media, false);
            }
        } finally {
            if (BREAKS.isEmpty()) clearVideoShields(null);
            else if (over != null) clearVideoShields(over);
        }
    }

    /** The IVS player of [player]: the native player's through its bridge, the React Native one's through its custody. */
    static Object media(Object player) {
        if (!RN_SLOT.equals(player.getClass().getName())) return mediaOf(player);
        Object custody = rnField(player, "playerCustody");
        return custody == null ? null : playerOf(custody);
    }

    /** The React Native player's video view (a FrameLayout of Twitch's), or null for the native player. */
    static View rnVideo(Object player) {
        if (!RN_SLOT.equals(player.getClass().getName())) return null;
        Object edge = rnField(player, "edge");
        return edge instanceof View ? (View) edge : null;
    }

    /** A private field of the React Native player (its names are kept, and the patch checks them), or null. */
    static Object rnField(Object owner, String name) {
        try {
            java.lang.reflect.Field field = owner.getClass().getDeclaredField(name);
            field.setAccessible(true);
            return field.get(owner);
        } catch (ReflectiveOperationException changed) {
            return null;
        }
    }

    /** Hook (SkipIf at the entry of the ad bar's render, which never skips): covered with a quiet notice while an ad plays. */
    public static boolean bar(Object bar, Object state) {
        try {
            View root = rootOf(bar);
            String countdown = null;
            if (on() && !aside()) {
                try {
                    Object raw = countdownOf(state);
                    if (raw != null) countdown = raw.toString().trim();
                } catch (ClassCastException notPlaying) {
                    // Another state of the ad bar (hidden, say).
                }
            }
            cover(root, countdown);
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
        return false;
    }

    /**
     * Whether the ad bar stays as Twitch's: a break on a channel the viewer supports is on, and no break is covered.
     * (The bar doesn't tell its player; the players that pass these hooks are the one on screen and few others.)
     */
    static boolean aside() {
        if (!Support.on() || !BREAKS.isEmpty()) return false;
        long now = StitchedAds.now();
        synchronized (ASIDE) {
            for (Long until : ASIDE.values()) {
                if (until != null && until >= now) return true;
            }
        }
        return false;
    }

    /** Whether some player's break is covered now (for A9). */
    public static boolean covering() {
        return !BREAKS.isEmpty();
    }

    /** Captions follow the visible IVS player. Until it is identified, keep covered audio out. */
    public static boolean covering(Object media) {
        if (media == null) return covering();
        synchronized (BREAKS) {
            for (Break held : BREAKS.values()) if (held.media.get() == media) return true;
        }
        return false;
    }

    /**
     * Covers [root] and its ad widgets while [countdown] is not null (background hides the video behind [root], child
     * views are turned INVISIBLE right after Twitch's render so Twitch's countdown, Learn more, yellow progress bar and
     * mute icon can't be seen or tapped, and a quiet notice offers ViolaTV's ad-free proxy setting while off), restoring
     * only what ViolaTV changed once [countdown] is null.
     */
    static void cover(View root, String countdown) {
        if (root == null) return;
        if (countdown != null) {
            Cover saved = COVERED.get(root);
            if (saved == null) {
                saved = new Cover(root.getBackground(), root.getForeground(), root.isClickable());
                COVERED.put(root, saved);
                root.setBackground(backdrop());
                root.setClickable(false);
                if (root instanceof ViewGroup && root.getContext() != null) {
                    root.setForeground(null);
                    buildNotice((ViewGroup) root, saved);
                } else {
                    root.setForeground(new ColorDrawable(Color.BLACK));
                }
            }
            if (saved.notice != null) updateNotice(root, saved, countdown);
            hideChildren(root, saved);
            coverVideo(root, countdown);
            if (root instanceof ViewGroup) post(() -> shieldAfterRender(root));
        } else {
            uncoverVideo(root);
            Cover saved = COVERED.remove(root);
            if (saved != null) {
                if (saved.notice != null) ((ViewGroup) root).removeView(saved.notice);
                root.setBackground(saved.background);
                root.setForeground(saved.foreground);
                root.setClickable(saved.clickable);
                for (Map.Entry<View, Float> entry : saved.alphas.entrySet()) {
                    entry.getKey().setAlpha(entry.getValue());
                }
                for (View child : saved.hidden) {
                    if (child.getVisibility() == View.INVISIBLE) child.setVisibility(View.VISIBLE);
                }
            }
        }
    }

    static void buildNotice(ViewGroup root, Cover saved) {
        Context context = root.getContext();
        FrameLayout frame = new FrameLayout(context);
        frame.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
        frame.setClickable(false);
        LinearLayout card = new LinearLayout(context);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setGravity(Gravity.CENTER_HORIZONTAL);
        GradientDrawable cardBg = new GradientDrawable();
        cardBg.setColor(0xF2221D30);
        cardBg.setCornerRadius(dp(context, 14));
        cardBg.setStroke(Math.max(1, dp(context, 1)), 0xFF3E3456);
        card.setBackground(cardBg);
        card.setPadding(dp(context, 18), dp(context, 12), dp(context, 18), dp(context, 12));

        int maxTextWidth = dp(context, 310);
        TextView status = new TextView(context);
        status.setTextDirection(View.TEXT_DIRECTION_LTR);
        status.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        status.setTextColor(0xFFF2EEFA);
        status.setTypeface(Typeface.DEFAULT_BOLD);
        status.setGravity(Gravity.CENTER);
        status.setMaxWidth(maxTextWidth);
        card.addView(status, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        TextView detail = new TextView(context);
        detail.setTextDirection(View.TEXT_DIRECTION_LTR);
        detail.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        detail.setTextColor(0xFFC5BDD6);
        detail.setGravity(Gravity.CENTER);
        detail.setLineSpacing(0, 1.15f);
        detail.setMaxWidth(maxTextWidth);
        detail.setPadding(0, dp(context, 6), 0, 0);
        card.addView(detail, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        TextView action = new TextView(context);
        action.setTextDirection(View.TEXT_DIRECTION_LTR);
        action.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        action.setTextColor(0xFFEDE5FF);
        action.setTypeface(Typeface.DEFAULT_BOLD);
        action.setGravity(Gravity.CENTER);
        action.setMinHeight(dp(context, 44));
        action.setMinWidth(dp(context, 164));
        action.setPadding(dp(context, 16), dp(context, 10), dp(context, 16), dp(context, 10));
        GradientDrawable btnBg = new GradientDrawable();
        btnBg.setColor(0xFF34294A);
        btnBg.setCornerRadius(dp(context, 22));
        btnBg.setStroke(Math.max(1, dp(context, 1)), 0xFF6B5399);
        action.setBackground(btnBg);
        action.setOnClickListener(v -> SettingsActivity.openFeature(context, Features.ADS_PLAYLIST_PROXY));
        LinearLayout.LayoutParams btnPlace = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        btnPlace.setMargins(0, dp(context, 10), 0, 0);
        card.addView(action, btnPlace);

        FrameLayout.LayoutParams cardPlace = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.CENTER);
        int margin = dp(context, 16);
        cardPlace.setMargins(margin, margin, margin, margin);
        frame.addView(card, cardPlace);
        root.addView(frame, new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        saved.notice = frame;
        saved.status = status;
        saved.detail = detail;
        saved.action = action;
    }

    static void updateNotice(View root, Cover saved, String countdown) {
        boolean ja = "ja".equals(Locale.getDefault().getLanguage());
        String head = ja ? "広告を消音・非表示中" : "Ad muted and hidden";
        saved.status.setText(countdown.isEmpty() ? head : head + " • " + countdown);
        boolean proxyOn = proxyActive();
        saved.detail.setText(proxyOn
                ? (ja ? "広告が終わると自動で配信に戻ります。" : "The stream returns automatically when the ad ends.")
                : (ja ? "「広告のないプロキシ」をオンにすると、この暗転も減らして配信のまま見続けられます。"
                        : "Turn on “Ad-free proxy” in ViolaTV settings to reduce blackouts and keep watching."));
        saved.action.setText(ja ? "プロキシ設定を開く" : "Open proxy settings");
        fitNotice(root, saved, proxyOn);
    }

    static void fitNotice(View root, Cover saved, boolean proxyOn) {
        int height = root.getHeight();
        boolean room = height <= 0 || height >= dp(root.getContext(), COMPACT_MIN_DP);
        saved.detail.setVisibility(room ? View.VISIBLE : View.GONE);
        saved.action.setVisibility(room && !proxyOn ? View.VISIBLE : View.GONE);
    }

    static boolean proxyActive() {
        return Settings.working(Features.ADS_PLAYLIST_PROXY) && !Guard.failed(Features.ADS_PLAYLIST_PROXY);
    }

    /** Runs right after Twitch's ad bar render finishes on the main thread, hiding any child views it just showed. */
    static void shieldAfterRender(View root) {
        Cover saved = COVERED.get(root);
        if (saved == null) return;
        hideChildren(root, saved);
        if (saved.notice != null) {
            saved.notice.bringToFront();
            fitNotice(root, saved, proxyActive());
        }
    }

    /** Silences direct children of [root] other than ViolaTV's notice (alpha 0 across ticks + INVISIBLE when shown). */
    static void hideChildren(View root, Cover saved) {
        if (!(root instanceof ViewGroup)) return;
        ViewGroup group = (ViewGroup) root;
        for (int i = 0, count = group.getChildCount(); i < count; i++) {
            View child = group.getChildAt(i);
            if (child == null || child == saved.notice) continue;
            if (!saved.alphas.containsKey(child)) saved.alphas.put(child, child.getAlpha());
            child.setAlpha(0f);
            if (child.getVisibility() == View.VISIBLE) {
                child.setVisibility(View.INVISIBLE);
                saved.hidden.add(child);
            }
        }
    }

    /** Shields the sibling video surface container of [root] so ads stay covered even when Twitch hides [root] in Mini-Player or PiP. */
    static void coverVideo(View root, String countdown) {
        View video = videoOf(root);
        if (video != null) shieldVideo(root, video, countdown);
    }

    private static VideoCover shieldVideo(View root, View video, String countdown) {
        VideoCover saved = VIDEO_COVERED.get(video);
        if (saved == null || video.getForeground() != saved.shield) {
            Break owner = saved == null ? null : saved.owner;
            VideoShield shield = new VideoShield(root.getContext());
            saved = new VideoCover(video.getForeground(), shield, root);
            saved.owner = owner;
            VIDEO_COVERED.put(video, saved);
            video.setForeground(shield);
        } else {
            saved.bar = new WeakReference<>(root);
        }
        saved.shield.update(countdown);
        video.invalidate();
        return saved;
    }

    private static Break waitingForNativeVideo() {
        synchronized (BREAKS) {
            for (Break held : BREAKS.values()) {
                if (held.liveStart > 0 && !RN_SLOT.equals(held.player.getClass().getName())) return held;
            }
        }
        return null;
    }

    static void uncoverVideo(View root) {
        View direct = videoOf(root);
        Break waiting = waitingForNativeVideo();
        java.util.Iterator<Map.Entry<View, VideoCover>> it = VIDEO_COVERED.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<View, VideoCover> entry = it.next();
            View held = entry.getValue().bar.get();
            // A bar can disappear between ads. Its player's end or bounded timeout releases the shield.
            if (entry.getValue().owner != null && on()) continue;
            if (held == null || held == root || entry.getKey() == direct) {
                if (waiting != null && on()) {
                    entry.getValue().owner = waiting;
                    continue;
                }
                entry.getValue().restore(entry.getKey());
                it.remove();
            }
        }
    }

    static void clearVideoShields(Break over) {
        java.util.Iterator<Map.Entry<View, VideoCover>> it = VIDEO_COVERED.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<View, VideoCover> entry = it.next();
            if (over != null && entry.getValue().owner != over) continue;
            entry.getValue().restore(entry.getKey());
            it.remove();
        }
    }

    /** Finds the player's sibling video container ([VIDEO_HOSTS]) inside the same player view delegate as [root], never an ancestor. */
    static View videoOf(View root) {
        Context context = root.getContext();
        if (context == null || context.getResources() == null) return null;
        int[] ids = videoHostIds;
        if (ids == null) {
            String pkg = context.getPackageName();
            int first = context.getResources().getIdentifier(VIDEO_HOSTS[0], "id", pkg);
            int second = context.getResources().getIdentifier(VIDEO_HOSTS[1], "id", pkg);
            ids = new int[] {first, second};
            if (first != 0 || second != 0) {
                videoHostIds = ids;
                stopContainerId = context.getResources().getIdentifier("video_presenter_container", "id", pkg);
            }
        }
        if (ids[0] == 0 && ids[1] == 0) return null;
        View cursor = root;
        for (int depth = 0; depth < 4; depth++) {
            ViewParent parent = cursor.getParent();
            if (!(parent instanceof ViewGroup)) break;
            ViewGroup group = (ViewGroup) parent;
            for (int id : ids) {
                if (id == 0) continue;
                View found = group.findViewById(id);
                if (found != null && !wraps(found, root)) return found;
            }
            if (stopContainerId != 0 && group.getId() == stopContainerId) break;
            cursor = group;
        }
        return null;
    }

    static boolean wraps(View candidate, View leaf) {
        if (candidate == leaf) return true;
        for (ViewParent parent = leaf.getParent(); parent != null; parent = parent.getParent()) {
            if (parent == candidate) return true;
        }
        return false;
    }

    static Drawable backdrop() {
        return new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, new int[] {0xFF191526, 0xFF0E0E10});
    }

    static int dp(Context context, float value) {
        return Math.round(value * context.getResources().getDisplayMetrics().density);
    }

    // PlaybackSlot can start playing or return IVS to the pool before the next main-loop turn.
    private static void onPlayerThread(Runnable work) {
        Looper current = Looper.myLooper();
        if (current != null && current == Looper.getMainLooper()) work.run();
        else post(work);
    }

    static void post(Runnable work) {
        main().post(() -> {
            try {
                work.run();
            } catch (Throwable error) {
                Guard.failed(FEATURE, error);
            }
        });
    }

    static synchronized Handler main() {
        if (main == null) main = new Handler(Looper.getMainLooper());
        return main;
    }

    static boolean on() {
        return Settings.enabled(FEATURE) && !Guard.failed(FEATURE);
    }

    /** A bridge: the patch fills this with a read of the player's IVS player. */
    static Object mediaOf(Object player) {
        return null;
    }

    /** A bridge: the patch fills this with the React Native player's custody's getPlayer(). */
    static Object playerOf(Object custody) {
        return null;
    }

    /** A bridge: the patch fills this with the IVS player's isMuted(). */
    static boolean isMuted(Object media) {
        return false;
    }

    /** A bridge: the patch fills this with the IVS player's setMuted(boolean). */
    static void setMuted(Object media, boolean muted) {
    }

    /** A bridge: the patch fills this with a read of a view's root (the ad bar's area). */
    static View rootOf(Object bar) {
        return null;
    }

    /** A bridge: the patch fills this with a read of the "an ad plays" state's countdown (a cast that fails for other states). */
    static Object countdownOf(Object state) {
        return null;
    }

    /** A bridge: the patch fills this with React Native HeldAdCueReplay.adopt(List, boolean). */
    static boolean adoptHeldCues(Object replay, List<?> cues, boolean ownsAdState) {
        return false;
    }
}
