/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.spotify;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Notification;
import android.app.NotificationManager;
import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.media.MediaMetadata;
import android.media.session.MediaController;
import android.media.session.MediaSession;
import android.media.session.PlaybackState;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.service.notification.StatusBarNotification;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

final class PodcastSponsors {
    private static final String TAG_UNDO_PILL = "zaxor_sp_sponsor_undo_pill";
    private static final long UNDO_WINDOW_MS = 9_000L;
    private static final long TOAST_DEBOUNCE_MS = 8_000L;
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    private static volatile ScheduledExecutorService worker;
    private static volatile String lastCheckedEpisodeId;
    private static volatile int lastLoadedSegmentCount = -1;
    private static volatile String lastUndoEpisodeId;
    private static volatile long lastUndoFromMs = -1L;
    private static volatile long lastUndoSegmentEndMs = -1L;
    private static volatile long lastUndoExpiresElapsedMs = 0L;
    private static volatile long lastNotificationElapsedMs = 0L;
    private static final Set<Long> bypassedEndsForCurrentEpisode =
            Collections.synchronizedSet(new HashSet<Long>());

    private final ScheduledExecutorService queue;
    private String current;
    private String loadedCategoriesKey = "";
    private long duration, refreshAt, lastEnd;
    private List<PodcastSegments.Segment> segments = new ArrayList<>();

    private PodcastSponsors(ScheduledExecutorService queue) {
        this.queue = queue;
    }

    private static boolean enabled() {
        return SpotifySettings.isFeatureActive(SpotifyPatchFeature.PODCAST_SPONSORS);
    }

    static synchronized void sync() {
        if (!enabled() || SpotifySettings.getAppContext() == null) {
            if (worker != null) worker.shutdownNow();
            worker = null;
        } else if (worker == null) {
            worker = Executors.newSingleThreadScheduledExecutor();
            PodcastSponsors instance = new PodcastSponsors(worker);
            worker.execute(instance::tick);
        }
    }

    static boolean canUndoLastSkip() {
        return lastUndoEpisodeId != null
                && lastUndoFromMs >= 0L
                && SystemClock.elapsedRealtime() <= lastUndoExpiresElapsedMs;
    }

    static boolean undoLastSkip() {
        if (!canUndoLastSkip()) return false;
        Context app = SpotifySettings.getAppContext();
        if (app == null) return false;
        final String targetId = lastUndoEpisodeId;
        final long rewindTo = lastUndoFromMs;
        final long segEnd = lastUndoSegmentEndMs;
        try {
            MediaController controller = findActiveSpotifyMediaController(app);
            if (controller == null) return false;
            String activeId = identify(controller.getMetadata());
            if (activeId == null || !activeId.equals(targetId)) return false;
            if (segEnd > 0L) {
                bypassedEndsForCurrentEpisode.add(segEnd);
            }
            lastUndoExpiresElapsedMs = 0L;
            controller.getTransportControls().seekTo(Math.max(0L, rewindTo));
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static MediaController findActiveSpotifyMediaController(Context app) {
        if (app == null) return null;
        NotificationManager manager = app.getSystemService(NotificationManager.class);
        if (manager == null) return null;
        for (StatusBarNotification posted : manager.getActiveNotifications()) {
            if (!app.getPackageName().equals(posted.getPackageName())) continue;
            Object value = posted.getNotification().extras.get(Notification.EXTRA_MEDIA_SESSION);
            if (!(value instanceof MediaSession.Token)) continue;
            MediaController c = new MediaController(app, (MediaSession.Token) value);
            if (app.getPackageName().equals(c.getPackageName())) {
                return c;
            }
        }
        return null;
    }

    private static String identify(MediaMetadata meta) {
        if (meta == null) return null;
        String id = PodcastSegments.episode(meta.getString(MediaMetadata.METADATA_KEY_MEDIA_ID));
        return id != null ? id : PodcastSegments.episode(meta.getString(MediaMetadata.METADATA_KEY_MEDIA_URI));
    }

    private static long position(PlaybackState state, long now) {
        long start = state.getPosition();
        if (start < 0 || state.getPlaybackSpeed() <= 0) return -1;
        long updated = state.getLastPositionUpdateTime();
        return updated <= 0 ? start : start + (long) (Math.max(0L, now - updated) * state.getPlaybackSpeed());
    }

    private void tick() {
        if (worker != queue || !enabled()) return;
        long delay = 5000;
        try {
            Context app = SpotifySettings.getAppContext();
            MediaController c = findActiveSpotifyMediaController(app);
            if (c != null) {
                MediaMetadata meta = c.getMetadata();
                String id = identify(meta);
                PlaybackState state = c.getPlaybackState();
                if (id != null && state != null && state.getState() == PlaybackState.STATE_PLAYING
                        && (state.getActions() & PlaybackState.ACTION_SEEK_TO) != 0) {
                    long length = meta.getLong(MediaMetadata.METADATA_KEY_DURATION);
                    if (length > 0) {
                        Set<String> activeCats = SpotifySettings.getSponsorBlockCategories();
                        String catsKey = activeCats.toString();
                        long now = SystemClock.elapsedRealtime();
                        if (!id.equals(current) || length != duration) {
                            current = id;
                            duration = length;
                            lastEnd = -1;
                            refreshAt = 0;
                            segments.clear();
                            bypassedEndsForCurrentEpisode.clear();
                        } else if (!catsKey.equals(loadedCategoriesKey)) {
                            refreshAt = 0;
                            lastEnd = -1;
                            segments.clear();
                        }
                        if (now >= refreshAt) {
                            refreshAt = now + 120000;
                            if (worker != queue || !enabled()) return;
                            loadedCategoriesKey = catsKey;
                            segments = PodcastSegments.parseSegments(
                                    PodcastSegments.lookup(id, activeCats), id, length, activeCats);
                            lastCheckedEpisodeId = id;
                            lastLoadedSegmentCount = segments.size();
                            refreshAt = now + 1800000;
                            delay = 100;
                        } else if (!segments.isEmpty()) {
                            delay = 900;
                            long pos = position(state, now);
                            if (pos >= 0) {
                                PodcastSegments.Segment hit = PodcastSegments.targetSegment(
                                        segments, pos, lastEnd, bypassedEndsForCurrentEpisode);
                                if (hit != null && hit.endMs > pos && worker == queue && enabled()) {
                                    MediaMetadata latest = c.getMetadata();
                                    PlaybackState playing = c.getPlaybackState();
                                    PodcastSegments.Segment verify = playing == null ? null
                                            : PodcastSegments.targetSegment(
                                                    segments,
                                                    position(playing, SystemClock.elapsedRealtime()),
                                                    lastEnd,
                                                    bypassedEndsForCurrentEpisode);
                                    if (id.equals(identify(latest))
                                            && latest.getLong(MediaMetadata.METADATA_KEY_DURATION) == length
                                            && playing != null
                                            && playing.getState() == PlaybackState.STATE_PLAYING
                                            && (playing.getActions() & PlaybackState.ACTION_SEEK_TO) != 0
                                            && verify != null
                                            && verify.endMs == hit.endMs) {
                                        long skippedSec = Math.max(1L, (hit.endMs - pos) / 1000L);
                                        lastUndoEpisodeId = id;
                                        lastUndoFromMs = pos;
                                        lastUndoSegmentEndMs = hit.endMs;
                                        lastUndoExpiresElapsedMs = SystemClock.elapsedRealtime() + UNDO_WINDOW_MS;
                                        c.getTransportControls().seekTo(hit.endMs);
                                        lastEnd = hit.endMs;
                                        notifySegmentSkippedDebounced(app, hit.category, skippedSec);
                                    }
                                }
                            }
                        }
                    }
                }
            }
        } catch (Exception unavailable) {
            delay = 15000;
        }
        synchronized (PodcastSponsors.class) {
            if (worker == queue && enabled()) queue.schedule(this::tick, delay, TimeUnit.MILLISECONDS);
        }
    }

    private static void notifySegmentSkippedDebounced(final Context app, final String category, final long skippedSec) {
        if (app == null || !SpotifySettings.isSponsorBlockToastEnabled()) return;
        long now = SystemClock.elapsedRealtime();
        if (now - lastNotificationElapsedMs < TOAST_DEBOUNCE_MS) return;
        lastNotificationElapsedMs = now;
        MAIN.post(() -> {
            boolean vi = SpotifySettings.isVietnameseUi();
            String label = categoryDisplayLabel(category, vi);
            Activity fg = SpotifyRuntime.getTopActivity();
            if (fg != null && !fg.isFinishing() && !fg.isDestroyed() && fg.getWindow() != null) {
                showForegroundUndoPill(fg, label, skippedSec, vi);
            } else {
                String toastMsg = vi
                        ? ("⏭ Đã bỏ qua " + label + " (" + skippedSec + "s)")
                        : ("⏭ Skipped " + label + " (" + skippedSec + "s)");
                Toast.makeText(app, toastMsg, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private static void showForegroundUndoPill(final Activity activity, String label, long skippedSec, final boolean vi) {
        try {
            View decor = activity.getWindow().getDecorView();
            if (!(decor instanceof ViewGroup)) return;
            final ViewGroup root = (ViewGroup) decor;
            View prev = root.findViewWithTag(TAG_UNDO_PILL);
            if (prev != null) root.removeView(prev);

            float dp = activity.getResources().getDisplayMetrics().density;
            final LinearLayout pill = new LinearLayout(activity);
            pill.setTag(TAG_UNDO_PILL);
            pill.setOrientation(LinearLayout.HORIZONTAL);
            pill.setGravity(Gravity.CENTER_VERTICAL);
            int padH = Math.round(14f * dp);
            int padV = Math.round(9f * dp);
            pill.setPadding(padH, padV, padH, padV);

            GradientDrawable bg = new GradientDrawable();
            bg.setColor(0xEE181A20);
            bg.setCornerRadius(999f);
            bg.setStroke(Math.max(1, Math.round(dp)), 0x661DB954);
            pill.setBackground(bg);

            TextView msgTv = new TextView(activity);
            msgTv.setTextColor(Color.WHITE);
            msgTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
            msgTv.setText(vi
                    ? ("⏭ Đã bỏ qua " + label + " (" + skippedSec + "s)  ")
                    : ("⏭ Skipped " + label + " (" + skippedSec + "s)  "));
            pill.addView(msgTv);

            TextView undoBtn = new TextView(activity);
            undoBtn.setTextColor(0xFF1ED760);
            undoBtn.setTypeface(Typeface.DEFAULT_BOLD);
            undoBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
            undoBtn.setText(vi ? "HOÀN TÁC" : "UNDO");
            undoBtn.setOnClickListener(v -> {
                root.removeView(pill);
                if (undoLastSkip()) {
                    Toast.makeText(activity,
                            vi ? "↩ Đã quay lại đoạn vừa bỏ qua" : "↩ Rewound skipped podcast segment",
                            Toast.LENGTH_SHORT).show();
                }
            });
            pill.addView(undoBtn);

            FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);
            lp.bottomMargin = Math.round(124f * dp);
            root.addView(pill, lp);

            MAIN.postDelayed(() -> {
                if (pill.getParent() == root) {
                    root.removeView(pill);
                }
            }, 6000L);
        } catch (Throwable ignored) {}
    }

    static String categoryDisplayLabel(String cat, boolean vi) {
        if (PodcastSegments.CAT_SELFPROMO.equals(cat)) return vi ? "Tự quảng bá" : "Self-Promo";
        if (PodcastSegments.CAT_INTRO.equals(cat)) return vi ? "Nhạc mở đầu (Intro)" : "Intro";
        if (PodcastSegments.CAT_OUTRO.equals(cat)) return vi ? "Đoạn kết (Outro)" : "Outro";
        if (PodcastSegments.CAT_INTERACTION.equals(cat)) return vi ? "Nhắc đăng ký/Like" : "Interaction Reminder";
        return vi ? "Tài trợ (Sponsor)" : "Sponsor";
    }

    static void openCategoriesDialog(final Activity host, final boolean vi) {
        if (host == null || host.isFinishing() || host.isDestroyed()) return;
        final List<String> allCats = PodcastSegments.SUPPORTED_CATEGORIES;
        final Set<String> active = new LinkedHashSet<>(SpotifySettings.getSponsorBlockCategories());
        final String[] labels = new String[allCats.size() + 1];
        final boolean[] checked = new boolean[allCats.size() + 1];
        for (int i = 0; i < allCats.size(); i++) {
            String c = allCats.get(i);
            labels[i] = categoryDisplayLabel(c, vi) + " (" + c + ")";
            checked[i] = active.contains(c);
        }
        labels[allCats.size()] = vi
                ? "Hiện thông báo nhanh & nút Hoàn tác 1 chạm"
                : "Show debounced skip notice & 1-tap Undo pill";
        checked[allCats.size()] = SpotifySettings.isSponsorBlockToastEnabled();

        String statusSuffix = "";
        if (lastCheckedEpisodeId != null && lastLoadedSegmentCount >= 0) {
            statusSuffix = vi
                    ? ("\n(Tập gần nhất: " + lastLoadedSegmentCount + " đoạn từ SponsorBlock)")
                    : ("\n(Last episode: " + lastLoadedSegmentCount + " SponsorBlock segments)");
        }
        AlertDialog.Builder builder = new AlertDialog.Builder(host)
                .setTitle((vi ? "Danh mục bỏ qua Podcast SponsorBlock" : "Podcast SponsorBlock Categories") + statusSuffix)
                .setMultiChoiceItems(labels, checked, (d, which, isChecked) -> checked[which] = isChecked)
                .setPositiveButton(android.R.string.ok, (d, w) -> {
                    Set<String> next = new LinkedHashSet<>();
                    for (int i = 0; i < allCats.size(); i++) {
                        if (checked[i]) next.add(allCats.get(i));
                    }
                    if (next.isEmpty()) next.add(PodcastSegments.CAT_SPONSOR);
                    SpotifySettings.setSponsorBlockCategories(next);
                    SpotifySettings.setSponsorBlockToastEnabled(checked[allCats.size()]);
                    Toast.makeText(host,
                            vi ? "✅ Đã lưu danh mục SponsorBlock: " + next
                                    : "✅ Saved SponsorBlock categories: " + next,
                            Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton(android.R.string.cancel, null);
        if (canUndoLastSkip()) {
            builder.setNeutralButton(vi ? "↩ Hoàn tác Skip" : "↩ Undo Last Skip", (d, w) -> undoLastSkip());
        }
        builder.show();
    }
}
