// extensions/soundcloud/src/main/java/app/zaxor/extension/soundcloud/ui/SoundCloudPlayerExtras.java
// Java / Android API 26+ / Unified TrackPagePresenter bridge: Synced Lyrics, In-Player X0R Quick Studio Dock & Artwork Double-Tap Seek

package app.zaxor.extension.soundcloud.ui;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.util.TypedValue;
import android.view.GestureDetector;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import app.zaxor.extension.soundcloud.SoundCloudAppLock;
import app.zaxor.extension.soundcloud.SoundCloudI18n;
import app.zaxor.extension.soundcloud.SoundCloudRuntime;
import app.zaxor.extension.soundcloud.SoundCloudSettings;
import app.zaxor.extension.soundcloud.audio.SoundCloudAbLoop;
import app.zaxor.extension.soundcloud.audio.SoundCloudAudioStudio;
import app.zaxor.extension.soundcloud.audio.SoundCloudBookmarks;
import app.zaxor.extension.soundcloud.audio.SoundCloudEarHealthGuard;
import app.zaxor.extension.soundcloud.audio.SoundCloudLyrics;
import app.zaxor.extension.soundcloud.audio.SoundCloudPlayMode;
import app.zaxor.extension.soundcloud.audio.SoundCloudPlaybackSpeed;
import app.zaxor.extension.soundcloud.audio.SoundCloudTrackBlocklist;
import app.zaxor.extension.soundcloud.audio.SoundCloudTrashBin;
import app.zaxor.extension.soundcloud.sleeptimer.SleepTimerDialog;
import app.zaxor.extension.soundcloud.sleeptimer.SleepTimerEngine;

@SuppressWarnings("unused")
public final class SoundCloudPlayerExtras {

    private static final String DOCK_TAG = "zaxor_sc_player_quick_dock";
    private static final String HUD_TAG = "zaxor_sc_seek_hud";
    private static final int GESTURE_TAG_KEY = 0x5A580101;
    private static final int ACCENT = 0xFFFF5500;

    private SoundCloudPlayerExtras() {
    }

    /** Unified TrackPagePresenter.i(View, PlayerItem) entry point. */
    public static void onBindPlayerPage(Object rootObj, Object playerItem) {
        try {
            SoundCloudLyrics.onBindPlayerPage(rootObj, playerItem);
        } catch (Throwable ignored) {
        }
        if (!(rootObj instanceof ViewGroup)) return;
        ViewGroup root = (ViewGroup) rootObj;
        try {
            attachQuickDockIfEnabled(root);
        } catch (Throwable ignored) {
        }
        try {
            attachDoubleTapSeekIfEnabled(root);
        } catch (Throwable ignored) {
        }
    }

    /** Pure-JVM dock pill label summarizing active A-B Loop or Sleep Timer status. */
    public static String buildDockBadgeText() {
        if (SoundCloudAbLoop.isActive()) {
            return "A-B";
        }
        if (SleepTimerEngine.isEndOfTrackArmed()) {
            return "X0R · End";
        }
        if (SleepTimerEngine.isRunning()) {
            long remMin = Math.max(1L, (SleepTimerEngine.remainingMillis() + 59_999L) / 60_000L);
            return "X0R · " + remMin + "m";
        }
        return "X0R";
    }

    private static void attachQuickDockIfEnabled(ViewGroup root) {
        View existing = root.findViewWithTag(DOCK_TAG);
        boolean active = SoundCloudSettings.isActive("player_quick_dock");
        if (!active) {
            if (existing != null) existing.setVisibility(View.GONE);
            return;
        }
        if (existing instanceof TextView) {
            existing.setVisibility(View.VISIBLE);
            ((TextView) existing).setText(buildDockBadgeText());
            return;
        }
        Context ctx = root.getContext();
        if (ctx == null) return;
        float d = ctx.getResources().getDisplayMetrics().density;

        TextView pill = new TextView(ctx);
        pill.setTag(DOCK_TAG);
        pill.setText(buildDockBadgeText());
        pill.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
        pill.setTextColor(Color.WHITE);
        pill.setTypeface(Typeface.DEFAULT_BOLD);
        pill.setGravity(Gravity.CENTER);
        pill.setPadding(Math.round(11 * d), Math.round(5 * d), Math.round(11 * d), Math.round(5 * d));

        GradientDrawable bg = new GradientDrawable();
        bg.setColor(0xCC16161B);
        bg.setCornerRadius(16 * d);
        bg.setStroke(Math.max(1, Math.round(d)), 0xCCFF5500);
        pill.setBackground(bg);
        pill.setElevation(8 * d);
        pill.setClickable(true);
        pill.post(() -> clampPillOffsets(root, pill, SoundCloudSettings.getDockOffsetX(), SoundCloudSettings.getDockOffsetY()));

        final int touchSlop = ViewConfiguration.get(ctx).getScaledTouchSlop();
        pill.setOnTouchListener(new View.OnTouchListener() {
            float downRawX, downRawY, startTx, startTy;
            boolean dragging;

            @Override
            public boolean onTouch(View v, MotionEvent ev) {
                switch (ev.getActionMasked()) {
                    case MotionEvent.ACTION_DOWN:
                        downRawX = ev.getRawX();
                        downRawY = ev.getRawY();
                        startTx = v.getTranslationX();
                        startTy = v.getTranslationY();
                        dragging = false;
                        v.setAlpha(0.95f);
                        return true;
                    case MotionEvent.ACTION_MOVE:
                        float dx = ev.getRawX() - downRawX;
                        float dy = ev.getRawY() - downRawY;
                        if (!dragging && (Math.abs(dx) > touchSlop || Math.abs(dy) > touchSlop)) {
                            dragging = true;
                        }
                        if (dragging) {
                            clampPillOffsets(root, v, startTx + dx, startTy + dy);
                        }
                        return true;
                    case MotionEvent.ACTION_UP:
                        v.setAlpha(1f);
                        if (dragging) {
                            SoundCloudSettings.setDockOffset(
                                    Math.round(v.getTranslationX()), Math.round(v.getTranslationY()));
                        } else {
                            ((TextView) v).setText(buildDockBadgeText());
                            showQuickStudioSheet();
                        }
                        return true;
                    case MotionEvent.ACTION_CANCEL:
                        v.setAlpha(1f);
                        return true;
                    default:
                        return false;
                }
            }
        });

        ViewGroup.LayoutParams lp;
        if (root instanceof FrameLayout) {
            FrameLayout.LayoutParams flp = new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                    Gravity.TOP | Gravity.END);
            flp.topMargin = Math.round(92 * d);
            flp.rightMargin = Math.round(14 * d);
            lp = flp;
        } else {
            ViewGroup.MarginLayoutParams mlp = new ViewGroup.MarginLayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            mlp.topMargin = Math.round(92 * d);
            mlp.rightMargin = Math.round(14 * d);
            lp = mlp;
        }
        root.addView(pill, lp);
    }

    private static void attachDoubleTapSeekIfEnabled(ViewGroup root) {
        if (!SoundCloudSettings.isActive("artwork_double_tap_seek")) return;
        if (Boolean.TRUE.equals(root.getTag(GESTURE_TAG_KEY))) return;
        Context ctx = root.getContext();
        if (ctx == null) return;

        GestureDetector detector = new GestureDetector(ctx, new GestureDetector.SimpleOnGestureListener() {
            @Override
            public boolean onDoubleTap(MotionEvent e) {
                if (!SoundCloudSettings.isActive("artwork_double_tap_seek")) return false;
                int w = root.getWidth();
                if (w <= 0) return false;
                float x = e.getX();
                if (x < w * 0.36f) {
                    int step = SoundCloudSettings.getDoubleTapSeekSeconds();
                    SoundCloudPlaybackSpeed.seekRelative(-step * 1000L);
                    showSeekHud(root, "« -" + step + "s", false);
                    return true;
                } else if (x > w * 0.64f) {
                    int step = SoundCloudSettings.getDoubleTapSeekSeconds();
                    SoundCloudPlaybackSpeed.seekRelative(step * 1000L);
                    showSeekHud(root, "+" + step + "s »", true);
                    return true;
                }
                return false;
            }
        });

        root.setTag(GESTURE_TAG_KEY, Boolean.TRUE);
        View artworkTarget = findArtworkChild(root);
        View target = artworkTarget != null ? artworkTarget : root;
        target.setOnTouchListener((v, event) -> {
            if (SoundCloudSettings.isActive("artwork_double_tap_seek")) {
                detector.onTouchEvent(event);
            }
            return false; // Never swallow SoundCloud's stock tap/swipe gestures
        });
    }

    private static View findArtworkChild(ViewGroup root) {
        for (int i = 0; i < root.getChildCount(); i++) {
            View child = root.getChildAt(i);
            if (child == null) continue;
            if (child.getClass().getSimpleName().contains("Artwork")) {
                return child;
            }
            if (child instanceof ViewGroup) {
                View nested = findArtworkChild((ViewGroup) child);
                if (nested != null) return nested;
            }
        }
        return null;
    }

    private static void showSeekHud(ViewGroup root, String text, boolean rightSide) {
        Context ctx = root.getContext();
        if (ctx == null) return;
        float d = ctx.getResources().getDisplayMetrics().density;
        View existing = root.findViewWithTag(HUD_TAG);
        TextView hud;
        if (existing instanceof TextView) {
            hud = (TextView) existing;
        } else {
            hud = new TextView(ctx);
            hud.setTag(HUD_TAG);
            hud.setTextColor(Color.WHITE);
            hud.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f);
            hud.setTypeface(Typeface.DEFAULT_BOLD);
            hud.setPadding(Math.round(16 * d), Math.round(9 * d), Math.round(16 * d), Math.round(9 * d));
            GradientDrawable bg = new GradientDrawable();
            bg.setColor(0xCC121216);
            bg.setCornerRadius(20 * d);
            bg.setStroke(Math.max(1, Math.round(d)), ACCENT);
            hud.setBackground(bg);
            hud.setElevation(12 * d);
            ViewGroup.LayoutParams lp = (root instanceof FrameLayout)
                    ? new FrameLayout.LayoutParams(
                            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                            Gravity.CENTER)
                    : new ViewGroup.LayoutParams(
                            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            root.addView(hud, lp);
        }
        hud.setText(text);
        hud.animate().cancel();
        hud.setAlpha(1f);
        hud.setVisibility(View.VISIBLE);
        hud.setTranslationX(rightSide ? 48 * d : -48 * d);
        hud.animate().alpha(0f).setStartDelay(520L).setDuration(280L)
                .withEndAction(() -> hud.setVisibility(View.GONE))
                .start();
    }

    public static void showQuickStudioSheet() {
        if (SoundCloudAppLock.isLocked()) return;
        Activity act = SoundCloudRuntime.getCurrentActivity();
        if (act == null || act.isFinishing() || act.isDestroyed()) return;
        act.runOnUiThread(() -> {
            if (SoundCloudAppLock.isLocked() || act.isFinishing() || act.isDestroyed()) return;
            try {
                boolean dark = (act.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)
                        == Configuration.UI_MODE_NIGHT_YES;
                float d = act.getResources().getDisplayMetrics().density;
                int fg = dark ? 0xFFF4F4F6 : 0xFF141416;
                int chipBg = dark ? 0xFF28282E : 0xFFE6E6EA;

                LinearLayout box = new LinearLayout(act);
                box.setOrientation(LinearLayout.VERTICAL);
                box.setPadding(Math.round(16 * d), Math.round(12 * d), Math.round(16 * d), Math.round(8 * d));

                boolean allUnregistered = SoundCloudSettings.getAppliedFeatureCount() == 0;

                // 1-tap Speed pills (gated to applied playback_speed_pitch patch)
                if (allUnregistered || SoundCloudSettings.isApplied(
                        app.zaxor.extension.soundcloud.SoundCloudPatchFeature.PLAYBACK_SPEED_PITCH.id)) {
                    TextView spdTitle = new TextView(act);
                    spdTitle.setText(SoundCloudI18n.t("Playback Speed: ", "Tốc độ phát: ") + SoundCloudSettings.getSpeedPercent() + "%");
                    spdTitle.setTextColor(fg);
                    spdTitle.setTypeface(Typeface.DEFAULT_BOLD);
                    box.addView(spdTitle);

                    LinearLayout spdRow = new LinearLayout(act);
                    spdRow.setOrientation(LinearLayout.HORIZONTAL);
                    spdRow.setPadding(0, Math.round(6 * d), 0, Math.round(10 * d));
                    int[] speeds = {75, 100, 115, 125, 150};
                    TextView[] speedViews = new TextView[speeds.length];
                    for (int i = 0; i < speeds.length; i++) {
                        final int s = speeds[i];
                        TextView b = quickPill(act, String.format(Locale.ROOT, "%.2fx", s / 100f),
                                SoundCloudSettings.getSpeedPercent() == s ? ACCENT : chipBg,
                                SoundCloudSettings.getSpeedPercent() == s ? Color.WHITE : fg, d);
                        speedViews[i] = b;
                        b.setOnClickListener(v -> {
                            SoundCloudSettings.setSpeedPercent(s);
                            SoundCloudPlaybackSpeed.onSettingChanged();
                            spdTitle.setText(SoundCloudI18n.t("Playback Speed: ", "Tốc độ phát: ") + s + "%");
                            for (int j = 0; j < speeds.length; j++) {
                                boolean sel = speeds[j] == s;
                                GradientDrawable g = new GradientDrawable();
                                g.setColor(sel ? ACCENT : chipBg);
                                g.setCornerRadius(10 * d);
                                speedViews[j].setBackground(g);
                                speedViews[j].setTextColor(sel ? Color.WHITE : fg);
                            }
                        });
                        LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
                        blp.rightMargin = Math.round(4 * d);
                        spdRow.addView(b, blp);
                    }
                    box.addView(spdRow);
                }

                // Action list filtered to applied patches
                java.util.List<String> labels = new java.util.ArrayList<>();
                java.util.List<Runnable> runners = new java.util.ArrayList<>();
                if (allUnregistered || SoundCloudSettings.isApplied(
                        app.zaxor.extension.soundcloud.SoundCloudPatchFeature.SOFTWARE_EQUALIZER.id)) {
                    labels.add(SoundCloudI18n.t("EQ Preset: ", "Preset EQ: ") + (SoundCloudSettings.isEqEnabled() ? SoundCloudSettings.getEqPreset() : SoundCloudI18n.t("Off", "Tắt")));
                    runners.add(() -> pickEqPreset(act));
                }
                if (allUnregistered || SoundCloudSettings.isApplied("ab_loop")) {
                    labels.add(SoundCloudI18n.t("A-B Loop: ", "Lặp A-B: ") + SoundCloudAbLoop.getStatusSummary());
                    runners.add(() -> {
                        if (SoundCloudAbLoop.isActive()) SoundCloudAbLoop.clear();
                        else if (!SoundCloudAbLoop.hasPointA()) SoundCloudAbLoop.setPointA();
                        else SoundCloudAbLoop.setPointB();
                        Toast.makeText(act, "A-B: " + SoundCloudAbLoop.getStatusSummary(), Toast.LENGTH_SHORT).show();
                    });
                }
                if (allUnregistered || SoundCloudSettings.isActive("track_bookmarks")) {
                    String curUrn = SoundCloudPlaybackSpeed.getCurrentUrn();
                    long curPos = SoundCloudPlaybackSpeed.getCurrentPositionMs();
                    labels.add(SoundCloudI18n.t("+ Bookmark @ ", "+ Đánh dấu @ ") + SoundCloudBookmarks.formatMs(curPos));
                    runners.add(() -> {
                        if (curUrn == null || curUrn.isEmpty()) {
                            Toast.makeText(act, SoundCloudI18n.t("Start playing a track first", "Hãy phát 1 bài trước"), Toast.LENGTH_SHORT).show();
                            return;
                        }
                        SoundCloudBookmarks.Bookmark bm = SoundCloudBookmarks.add(
                                curUrn, SoundCloudPlaybackSpeed.getCurrentTitle(), curPos, null);
                        if (bm != null) {
                            Toast.makeText(act, SoundCloudI18n.t("Saved: ", "Đã lưu: ") + bm.label, Toast.LENGTH_SHORT).show();
                        }
                    });
                    List<SoundCloudBookmarks.Bookmark> trackBms = SoundCloudBookmarks.listForTrack(curUrn);
                    if (!trackBms.isEmpty()) {
                        labels.add(SoundCloudI18n.t("Jump to Bookmark (", "Nhảy tới mốc (") + trackBms.size() + ")");
                        runners.add(() -> showTrackBookmarksPicker(act, trackBms, dark));
                    }
                }
                if (allUnregistered || SoundCloudSettings.isActive("trash_bin")) {
                    labels.add(SoundCloudI18n.t("Skip & Trash Current Track", "Bỏ qua & Chặn bài hiện tại"));
                    runners.add(() -> {
                        String curUrn = SoundCloudPlaybackSpeed.getCurrentUrn();
                        if (curUrn != null && !curUrn.isEmpty()) {
                            SoundCloudTrashBin.blockTrack(curUrn, SoundCloudPlaybackSpeed.getCurrentTitle());
                            SoundCloudPlaybackSpeed.skipToNext();
                            Toast.makeText(act, SoundCloudI18n.t("Added to Trash Bin & skipped", "Đã thêm vào Thùng rác & bỏ qua"), Toast.LENGTH_SHORT).show();
                        }
                    });
                }
                if (allUnregistered || SoundCloudSettings.isApplied("synced_lyrics")) {
                    labels.add(SoundCloudI18n.t("Synced Lyrics (LRCLIB)", "Lời bài hát đồng bộ (LRCLIB)"));
                    runners.add(() -> SoundCloudLyrics.showLyricsDialog(act));
                }
                if (allUnregistered || SoundCloudSettings.isApplied("sleep_timer")) {
                    labels.add(SoundCloudI18n.t("Sleep Timer", "Hẹn giờ tắt nhạc"));
                    runners.add(() -> SleepTimerDialog.show(act));
                }
                if (allUnregistered || SoundCloudSettings.isApplied("play_mode_notification")) {
                    labels.add(SoundCloudI18n.t("Play Mode: ", "Chế độ phát: ") + SoundCloudPlayMode.getCurrentModeSummary());
                    runners.add(() -> {
                        String mode = SoundCloudPlayMode.cyclePlayMode();
                        if (mode != null) Toast.makeText(act, mode, Toast.LENGTH_SHORT).show();
                    });
                }
                if (allUnregistered || SoundCloudSettings.isApplied("hd_cover_art_saver")) {
                    labels.add(SoundCloudI18n.t("HD Cover Art Studio", "Xem & Lưu ảnh bìa HD"));
                    runners.add(() -> SoundCloudCoverArtStudio.showDialog(act));
                }
                if (allUnregistered || SoundCloudSettings.isApplied("artist_track_blocklist")) {
                    labels.add(SoundCloudI18n.t("Block Track / Artist: ", "Chặn bài / Nghệ sĩ: ") + SoundCloudTrackBlocklist.getSummary());
                    runners.add(() -> SoundCloudTrackBlocklist.showDialog(act, null));
                }
                if (allUnregistered || SoundCloudSettings.isApplied("ear_health_guard")) {
                    labels.add(SoundCloudI18n.t("Ear Health Guard: ", "Bảo vệ thính giác: ") + SoundCloudEarHealthGuard.getSummary());
                    runners.add(() -> SoundCloudEarHealthGuard.showDialog(act, null));
                }
                labels.add(SoundCloudI18n.t("Open SoundCloud X0R Hub", "Mở trung tâm SoundCloud X0R"));
                runners.add(SoundCloudRuntime::openSettings);
                String[] actions = labels.toArray(new String[0]);
                AlertDialog.Builder bld = dark
                        ? new AlertDialog.Builder(act, android.R.style.Theme_Material_Dialog_Alert)
                        : new AlertDialog.Builder(act);
                AlertDialog[] holder = new AlertDialog[1];
                holder[0] = bld
                        .setTitle("SoundCloud X0R Quick Studio")
                        .setView(box)
                        .setItems(actions, (dialog, which) -> {
                            if (SoundCloudAppLock.isLocked()) return;
                            if (which >= 0 && which < runners.size()) {
                                runners.get(which).run();
                            }
                        })
                        .setNegativeButton(SoundCloudI18n.t("Close", "Đóng"), null)
                        .create();
                SoundCloudAppLock.secureAndTrackDialog(holder[0]);
                holder[0].show();
            } catch (Throwable ignored) {
            }
        });
    }

    private static void clampPillOffsets(ViewGroup root, View pill, float targetX, float targetY) {
        int rw = root.getWidth();
        int rh = root.getHeight();
        int pw = pill.getWidth();
        int ph = pill.getHeight();
        if (rw > 0 && pw > 0) {
            float minTx = -pill.getLeft() + 8f;
            float maxTx = (rw - pill.getRight()) - 8f;
            if (minTx <= maxTx) targetX = Math.max(minTx, Math.min(maxTx, targetX));
        }
        if (rh > 0 && ph > 0) {
            float minTy = -pill.getTop() + 8f;
            float maxTy = (rh - pill.getBottom()) - 8f;
            if (minTy <= maxTy) targetY = Math.max(minTy, Math.min(maxTy, targetY));
        }
        pill.setTranslationX(targetX);
        pill.setTranslationY(targetY);
    }

    private static void showTrackBookmarksPicker(Activity act, List<SoundCloudBookmarks.Bookmark> bms, boolean dark) {
        String[] labels = new String[bms.size()];
        for (int i = 0; i < bms.size(); i++) {
            SoundCloudBookmarks.Bookmark bm = bms.get(i);
            labels[i] = "▶ " + SoundCloudBookmarks.formatMs(bm.positionMs) + "  ·  " + bm.label;
        }
        AlertDialog.Builder bld = dark
                ? new AlertDialog.Builder(act, android.R.style.Theme_Material_Dialog_Alert)
                : new AlertDialog.Builder(act);
        AlertDialog dlg = bld
                .setTitle(SoundCloudI18n.t("Track Bookmarks", "Mốc đánh dấu bài này"))
                .setItems(labels, (d, which) -> SoundCloudPlaybackSpeed.seekTo(bms.get(which).positionMs))
                .setNegativeButton(SoundCloudI18n.t("Close", "Đóng"), null)
                .create();
        SoundCloudAppLock.secureAndTrackDialog(dlg);
        dlg.show();
    }

    private static void pickEqPreset(Activity act) {
        if (SoundCloudAppLock.isLocked()) return;
        List<SoundCloudAudioStudio.EqPreset> all = new ArrayList<>(SoundCloudAudioStudio.PRESETS.values());
        String[] labels = new String[all.size()];
        for (int i = 0; i < all.size(); i++) {
            labels[i] = SoundCloudI18n.t(all.get(i).nameEn, all.get(i).nameVi);
        }
        AlertDialog dlg = new AlertDialog.Builder(act)
                .setTitle(SoundCloudI18n.t("EQ Presets (14)", "Chọn Preset EQ (14)"))
                .setItems(labels, (d, which) -> {
                    SoundCloudAudioStudio.applyPreset(all.get(which).id);
                    Toast.makeText(act, labels[which], Toast.LENGTH_SHORT).show();
                })
                .create();
        SoundCloudAppLock.secureAndTrackDialog(dlg);
        dlg.show();
    }

    private static TextView quickPill(Context ctx, String text, int bgColor, int fgColor, float d) {
        TextView tv = new TextView(ctx);
        tv.setText(text);
        tv.setTextColor(fgColor);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
        tv.setTypeface(Typeface.DEFAULT_BOLD);
        tv.setGravity(Gravity.CENTER);
        tv.setPadding(Math.round(6 * d), Math.round(7 * d), Math.round(6 * d), Math.round(7 * d));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(bgColor);
        bg.setCornerRadius(10 * d);
        tv.setBackground(bg);
        tv.setClickable(true);
        return tv;
    }
}
