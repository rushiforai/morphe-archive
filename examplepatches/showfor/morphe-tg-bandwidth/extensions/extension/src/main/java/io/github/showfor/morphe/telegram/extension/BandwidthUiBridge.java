package io.github.showfor.morphe.telegram.extension;

import android.app.Dialog;
import android.content.Context;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.Log;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.Window;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import java.util.Locale;

/**
 * Minimalist Notion-inspired UI matching cf-langke-site:
 * - Zero emoji icons; uses 6.5dp semantic status dots + crisp 1px hairlines
 * - Exact light (#FFFFFF / #37352F) & dark (#191919 / 90% white) palette
 * - Tabular numerals ("tnum") to prevent jitter during 500ms live speed updates
 * - Segmented pill controls instead of legacy RadioButtons
 */
public final class BandwidthUiBridge {
    private static final String TAG_SETTINGS_FAB = "morphe_bw_settings_capsule";
    private static final String TAG_PLAYER_HUD = "morphe_bw_player_hud";
    private static final long HUD_AUTO_FADE_MS = 4000L;

    // Semantic dot colors from cf-langke-site
    private static final int DOT_OK_LIGHT = 0xFF10B981;
    private static final int DOT_OK_DARK = 0xFF34D399;
    private static final int DOT_BLUE = 0xFF2383E2;
    private static final int DOT_AMBER_LIGHT = 0xFFF59E0B;
    private static final int DOT_AMBER_DARK = 0xFFFBBF24;
    private static final int DOT_MUTED = 0xFF8E95A0;

    // 0 at right end = unlimited full-speed (1MB x 12) governed purely by precision buffer gate!
    private static final int[] SPEED_STEPS_KBPS = new int[] {
            512, 1024, 1536, 2048, 3072, 5120, 8192, 10240, 15360, 20480, 0
    };
    private static final int[] BUFFER_STEPS_SEC = new int[] {
            5, 8, 10, 15, 20, 30, 45, 60, 0 // 0 = unlimited
    };
    private static final int[] BURST_STEPS_SEC = new int[] {
            0, 3, 5, 8, 10, 15
    };

    private static final Handler mainHandler = new Handler(Looper.getMainLooper());
    private static volatile long lastHudRevealMs = 0L;

    private BandwidthUiBridge() {}

    private static final class Palette {
        final boolean dark;
        final int bg;
        final int surface;
        final int hover;
        final int text;
        final int textSecondary;
        final int textTertiary;
        final int divider;
        final int accent;
        final int dotOk;
        final int dotAmber;

        Palette(Context ctx) {
            this.dark = isDarkTheme(ctx);
            if (dark) {
                this.bg = 0xFF191919;
                this.surface = 0xFF222222;
                this.hover = 0x10FFFFFF;
                this.text = 0xE6FFFFFF;
                this.textSecondary = 0x8CFFFFFF;
                this.textTertiary = 0x63FFFFFF;
                this.divider = 0x24FFFFFF;
                this.accent = DOT_BLUE;
                this.dotOk = DOT_OK_DARK;
                this.dotAmber = DOT_AMBER_DARK;
            } else {
                this.bg = 0xFFFFFFFF;
                this.surface = 0xFFF7F7F5;
                this.hover = 0x1437352F;
                this.text = 0xFF37352F;
                this.textSecondary = 0xA637352F;
                this.textTertiary = 0x7337352F;
                this.divider = 0x2937352F;
                this.accent = DOT_BLUE;
                this.dotOk = DOT_OK_LIGHT;
                this.dotAmber = DOT_AMBER_LIGHT;
            }
        }
    }

    /**
     * Notion-style .status-capsule entry injected onto DataSettingsActivity's root FrameLayout.
     */
    public static void attachDataSettingsEntry(View fragmentView) {
        if (!(fragmentView instanceof FrameLayout)) return;
        final Context context = fragmentView.getContext();
        if (context == null) return;
        BandwidthController.init(context);
        FrameLayout root = (FrameLayout) fragmentView;
        if (root.findViewWithTag(TAG_SETTINGS_FAB) != null) return;

        final Palette pal = new Palette(context);

        final LinearLayout capsule = new LinearLayout(context);
        capsule.setTag(TAG_SETTINGS_FAB);
        capsule.setOrientation(LinearLayout.HORIZONTAL);
        capsule.setGravity(Gravity.CENTER_VERTICAL);
        capsule.setPadding(dp(context, 13), dp(context, 9), dp(context, 13), dp(context, 9));
        capsule.setElevation(dp(context, 4));

        GradientDrawable bg = new GradientDrawable();
        bg.setColor(pal.dark ? 0xF2202020 : 0xF7FFFFFF);
        bg.setCornerRadius(dp(context, 8));
        bg.setStroke(dp(context, 1), pal.divider);
        capsule.setBackground(bg);

        final View dot = createDotView(context, 7, pal.dotOk);
        capsule.addView(dot);

        final TextView titleTv = new TextView(context);
        titleTv.setTextColor(pal.text);
        titleTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
        titleTv.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        titleTv.setPadding(dp(context, 8), 0, 0, 0);
        titleTv.setFontFeatureSettings("tnum");
        capsule.addView(titleTv);

        final TextView sepTv = new TextView(context);
        sepTv.setText("  ·  ");
        sepTv.setTextColor(pal.textTertiary);
        sepTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        capsule.addView(sepTv);

        final TextView descTv = new TextView(context);
        descTv.setTextColor(pal.textSecondary);
        descTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        descTv.setFontFeatureSettings("tnum");
        capsule.addView(descTv);

        refreshCapsule(dot, titleTv, descTv, pal);

        capsule.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showSettingsDialog(context, new Runnable() {
                    @Override
                    public void run() {
                        refreshCapsule(dot, titleTv, descTv, pal);
                    }
                });
            }
        });

        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        lp.gravity = Gravity.BOTTOM | Gravity.END;
        lp.rightMargin = dp(context, 16);
        lp.bottomMargin = dp(context, 24);
        root.addView(capsule, lp);
    }

    private static void refreshCapsule(View dot, TextView titleTv, TextView descTv, Palette pal) {
        titleTv.setText("网速控制");
        if (!BandwidthPrefs.isMasterEnabled()) {
            setDotColor(dot, DOT_MUTED);
            descTv.setText("已停用");
            return;
        }
        setDotColor(dot, pal.dotOk);
        String cellStr = BandwidthPrefs.getCellMode() == BandwidthPrefs.MODE_SAVER
                ? (formatCompactKbps(BandwidthPrefs.getCellSpeedKbps()) + " / " + BandwidthPrefs.getCellBufferSec() + "s")
                : BandwidthPrefs.modeLabel(BandwidthPrefs.getCellMode());
        String wifiStr = BandwidthPrefs.getWifiMode() == BandwidthPrefs.MODE_SAVER
                ? (formatCompactKbps(BandwidthPrefs.getWifiSpeedKbps()) + " / " + BandwidthPrefs.getWifiBufferSec() + "s")
                : BandwidthPrefs.modeLabel(BandwidthPrefs.getWifiMode());
        descTv.setText("蜂窝 " + cellStr + "  |  Wi-Fi " + wifiStr);
    }

    /**
     * Hooked from PhotoViewer's player state update method.
     * Tracks playback play/pause state AND attaches a minimalist, draggable, auto-fade Notion HUD capsule.
     */
    public static void onVideoPlayerState(final View playerView, final boolean playWhenReady, final int playbackState) {
        boolean activePlaying = playWhenReady && playbackState != 1 && playbackState != 4;
        BandwidthController.setPlaybackPlaying(activePlaying);
        if (playbackState == 1 || playbackState == 4) {
            TrafficMeter.clearBufferOnly();
        }
        lastHudRevealMs = SystemClock.elapsedRealtime();

        if (playerView == null) return;
        final Context ctx = playerView.getContext();
        if (ctx != null) {
            BandwidthController.init(ctx);
        }

        mainHandler.post(new Runnable() {
            @Override
            public void run() {
                try {
                    updateOrAttachHud(playerView, playbackState);
                } catch (Throwable t) {
                    Log.w(BandwidthController.TAG, "HUD update failed: " + t.getMessage());
                }
            }
        });
    }

    private static void updateOrAttachHud(View playerView, int playbackState) {
        final FrameLayout container = findSuitableFrameLayout(playerView);
        if (container == null) return;

        View existingView = container.findViewWithTag(TAG_PLAYER_HUD);
        boolean shouldShow = BandwidthPrefs.isMasterEnabled()
                && BandwidthPrefs.isShowHud()
                && playbackState != 1;

        if (!shouldShow) {
            if (existingView != null) {
                existingView.setVisibility(View.GONE);
            }
            return;
        }

        final Context ctx = container.getContext();
        final LinearLayout hud;
        final View hudDot;
        final TextView hudText;

        if (!(existingView instanceof LinearLayout)) {
            hud = new LinearLayout(ctx);
            hud.setTag(TAG_PLAYER_HUD);
            hud.setOrientation(LinearLayout.HORIZONTAL);
            hud.setGravity(Gravity.CENTER_VERTICAL);
            hud.setPadding(dp(ctx, 10), dp(ctx, 5), dp(ctx, 11), dp(ctx, 5));
            hud.setElevation(dp(ctx, 8));

            GradientDrawable pill = new GradientDrawable();
            pill.setColor(0xCC191919); // Warm Notion dark charcoal
            pill.setCornerRadius(dp(ctx, 6));
            pill.setStroke(dp(ctx, 1), 0x29FFFFFF);
            hud.setBackground(pill);

            hudDot = createDotView(ctx, 6, DOT_OK_DARK);
            hud.addView(hudDot);

            hudText = new TextView(ctx);
            hudText.setTextColor(0xE6FFFFFF);
            hudText.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
            hudText.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
            hudText.setPadding(dp(ctx, 7), 0, 0, 0);
            hudText.setFontFeatureSettings("tnum");
            hud.addView(hudText);

            FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
            );
            lp.gravity = Gravity.TOP | Gravity.CENTER_HORIZONTAL;
            lp.topMargin = dp(ctx, 52);
            container.addView(hud, lp);

            hud.post(new Runnable() {
                @Override
                public void run() {
                    applySavedHudPosition(hud, container);
                }
            });

            // Draggable + tap-to-open-menu touch handler
            hud.setOnTouchListener(new View.OnTouchListener() {
                private float downRawX, downRawY, startX, startY;
                private boolean dragging = false;
                private final float dragSlop = dp(ctx, 8);

                @Override
                public boolean onTouch(View v, MotionEvent event) {
                    lastHudRevealMs = SystemClock.elapsedRealtime();
                    v.setAlpha(1f);
                    switch (event.getActionMasked()) {
                        case MotionEvent.ACTION_DOWN:
                            downRawX = event.getRawX();
                            downRawY = event.getRawY();
                            startX = v.getX();
                            startY = v.getY();
                            dragging = false;
                            return true;
                        case MotionEvent.ACTION_MOVE:
                            float dx = event.getRawX() - downRawX;
                            float dy = event.getRawY() - downRawY;
                            if (!dragging && (Math.abs(dx) > dragSlop || Math.abs(dy) > dragSlop)) {
                                dragging = true;
                            }
                            if (dragging) {
                                float maxX = Math.max(0f, container.getWidth() - v.getWidth());
                                float maxY = Math.max(0f, container.getHeight() - v.getHeight());
                                float nx = Math.max(0f, Math.min(maxX, startX + dx));
                                float ny = Math.max(dp(ctx, 28), Math.min(maxY, startY + dy));
                                v.setX(nx);
                                v.setY(ny);
                            }
                            return true;
                        case MotionEvent.ACTION_UP:
                            if (dragging) {
                                BandwidthPrefs.saveHudPosition(v.getX(), v.getY());
                            } else {
                                showQuickHudMenu(ctx, hud, hudDot, hudText);
                            }
                            return true;
                        default:
                            return false;
                    }
                }
            });

            // Passive touch peek so tapping video reveals auto-faded HUD without intercepting TG gestures
            playerView.setOnTouchListener(new View.OnTouchListener() {
                @Override
                public boolean onTouch(View v, MotionEvent event) {
                    if (event.getActionMasked() == MotionEvent.ACTION_UP) {
                        lastHudRevealMs = SystemClock.elapsedRealtime();
                        if (hud.isAttachedToWindow() && BandwidthPrefs.isShowHud()) {
                            hud.animate().cancel();
                            hud.setVisibility(View.VISIBLE);
                            hud.animate().alpha(1f).setDuration(150L).start();
                        }
                    }
                    return false;
                }
            });

            final Runnable ticker = new Runnable() {
                @Override
                public void run() {
                    if (!hud.isAttachedToWindow()) return;
                    TrafficMeter.sampleKernelStats();
                    refreshHudContent(hudDot, hudText);
                    applyAutoFadeVisibility(hud);
                    mainHandler.postDelayed(this, 500L);
                }
            };
            hud.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
                @Override
                public void onViewAttachedToWindow(View v) {
                    lastHudRevealMs = SystemClock.elapsedRealtime();
                    mainHandler.removeCallbacks(ticker);
                    mainHandler.post(ticker);
                }

                @Override
                public void onViewDetachedFromWindow(View v) {
                    mainHandler.removeCallbacks(ticker);
                    BandwidthController.setPlaybackPlaying(false);
                    TrafficMeter.clearBufferOnly();
                }
            });
            mainHandler.post(ticker);
        } else {
            hud = (LinearLayout) existingView;
            hudDot = hud.getChildAt(0);
            hudText = (TextView) hud.getChildAt(1);
            hud.animate().cancel();
            hud.setAlpha(1f);
            hud.setVisibility(View.VISIBLE);
        }

        refreshHudContent(hudDot, hudText);
    }

    private static void applySavedHudPosition(View hud, FrameLayout container) {
        float sx = BandwidthPrefs.getHudPosX();
        float sy = BandwidthPrefs.getHudPosY();
        if (sx >= 0f && sy >= 0f && container.getWidth() > 0 && container.getHeight() > 0) {
            float maxX = Math.max(0f, container.getWidth() - hud.getWidth());
            float maxY = Math.max(0f, container.getHeight() - hud.getHeight());
            hud.setX(Math.min(sx, maxX));
            hud.setY(Math.min(sy, maxY));
        }
    }

    private static void applyAutoFadeVisibility(final View hud) {
        if (!BandwidthPrefs.isShowHud()) {
            hud.setVisibility(View.GONE);
            return;
        }
        if (BandwidthPrefs.getHudMode() == BandwidthPrefs.HUD_ALWAYS_ON) {
            if (hud.getVisibility() != View.VISIBLE || hud.getAlpha() < 0.99f) {
                hud.setVisibility(View.VISIBLE);
                hud.setAlpha(1f);
            }
            return;
        }
        boolean keepVisible = !BandwidthController.isPlaybackPlaying()
                || BandwidthPrefs.isPreloadFrozen()
                || (SystemClock.elapsedRealtime() - lastHudRevealMs) < HUD_AUTO_FADE_MS;
        if (keepVisible) {
            if (hud.getVisibility() != View.VISIBLE || hud.getAlpha() < 0.99f) {
                hud.setVisibility(View.VISIBLE);
                hud.animate().alpha(1f).setDuration(140L).start();
            }
        } else if (hud.getVisibility() == View.VISIBLE && hud.getAlpha() > 0.05f) {
            hud.animate().alpha(0f).setDuration(280L).withEndAction(new Runnable() {
                @Override
                public void run() {
                    if ((SystemClock.elapsedRealtime() - lastHudRevealMs) >= HUD_AUTO_FADE_MS
                            && BandwidthController.isPlaybackPlaying()
                            && !BandwidthPrefs.isPreloadFrozen()) {
                        hud.setVisibility(View.INVISIBLE);
                    }
                }
            }).start();
        }
    }

    private static void refreshHudContent(View dot, TextView tv) {
        long speedBps = TrafficMeter.getCurrentSpeedBps();
        String speed = TrafficMeter.formatSpeed(speedBps);
        String bufStr = String.format(Locale.US, "%.1fs", TrafficMeter.getBufferedSeconds());
        String vol = TrafficMeter.formatBytes(TrafficMeter.getActiveVideoBytes());

        if (BandwidthPrefs.isPreloadFrozen()) {
            setDotColor(dot, DOT_MUTED);
            tv.setText("已冻结  ·  " + speed + "  ·  " + vol);
            return;
        }

        boolean playing = BandwidthController.isPlaybackPlaying();
        if (TrafficMeter.isLikelyCachedVideo(playing)) {
            setDotColor(dot, DOT_MUTED);
            tv.setText("本地缓存  ·  0 流量  ·  缓冲 " + bufStr);
            return;
        }

        if (!playing && BandwidthPrefs.isStopOnPause() && speedBps < 8192L) {
            setDotColor(dot, DOT_AMBER_DARK);
            tv.setText("已止流  ·  0 KB/s  ·  存量 " + bufStr);
            return;
        }

        int mode = BandwidthController.getEffectiveMode();
        if (mode == BandwidthPrefs.MODE_SAVER) {
            int maxSec = BandwidthController.getActiveMaxBufferSec();
            int capKbps = BandwidthController.getActiveSpeedLimitKbps();
            String bufCap = maxSec > 0 ? (bufStr + "/" + maxSec + "s") : bufStr;
            if (BandwidthController.isBufferGateClosed() && speedBps < 16384L) {
                setDotColor(dot, DOT_AMBER_DARK);
                tv.setText("缓满止流  ·  缓冲 " + bufCap + "  ·  " + vol);
            } else if (BandwidthController.isAnyVideoInStartupBurst() && capKbps > 0) {
                setDotColor(dot, DOT_AMBER_DARK);
                tv.setText("起播极速 " + speed + "  ·  缓冲 " + bufCap);
            } else if (capKbps <= 0) {
                setDotColor(dot, DOT_OK_DARK);
                tv.setText("极速 " + speed + "  ·  缓冲 " + bufCap + "  ·  " + vol);
            } else {
                setDotColor(dot, DOT_OK_DARK);
                tv.setText(speed + " / " + formatCompactKbps(capKbps) + "  ·  缓冲 " + bufCap + "  ·  " + vol);
            }
        } else if (mode == BandwidthPrefs.MODE_BOOST) {
            setDotColor(dot, DOT_BLUE);
            tv.setText("全速 " + speed + "  ·  缓冲 " + bufStr + "  ·  " + vol);
        } else {
            setDotColor(dot, 0xCCFFFFFF);
            tv.setText("原速 " + speed + "  ·  缓冲 " + bufStr + "  ·  " + vol);
        }
    }

    /**
     * Clean Notion-style quick action sheet (zero emojis, crisp 1px hairlines & status dots).
     */
    private static void showQuickHudMenu(final Context context, final View hud, final View hudDot, final TextView hudText) {
        final Palette pal = new Palette(context);
        final Dialog dialog = createNotionDialog(context, pal);

        LinearLayout root = new LinearLayout(context);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(context, 18), dp(context, 16), dp(context, 18), dp(context, 12));

        TextView title = new TextView(context);
        title.setText("实时网速与预加载");
        title.setTextColor(pal.text);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15.5f);
        title.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        root.addView(title);

        TextView sub = new TextView(context);
        sub.setText(NetworkWatcher.networkLabel() + "  ·  "
                + BandwidthPrefs.modeLabel(BandwidthController.getEffectiveMode())
                + "  ·  长按胶囊可拖动位置");
        sub.setTextColor(pal.textTertiary);
        sub.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        sub.setPadding(0, dp(context, 3), 0, dp(context, 10));
        root.addView(sub);

        root.addView(createHairline(context, pal));

        final boolean frozen = BandwidthPrefs.isPreloadFrozen();
        final boolean autoFade = BandwidthPrefs.getHudMode() == BandwidthPrefs.HUD_AUTO_FADE;
        int effMode = BandwidthController.getEffectiveMode();

        addMenuActionRow(context, root, pal,
                "本片精准控缓",
                formatCompactKbps(BandwidthController.getActiveSpeedLimitKbps()) + " · " + BandwidthController.getActiveMaxBufferSec() + "s",
                !frozen && effMode == BandwidthPrefs.MODE_SAVER ? pal.dotOk : 0,
                new View.OnClickListener() {
                    @Override public void onClick(View v) {
                        BandwidthPrefs.setPreloadFrozen(false);
                        BandwidthPrefs.setSessionOverrideMode(BandwidthPrefs.MODE_SAVER);
                        BandwidthController.wakeAllDeferredOperations();
                        dialog.dismiss();
                        lastHudRevealMs = SystemClock.elapsedRealtime();
                        refreshHudContent(hudDot, hudText);
                        applyAutoFadeVisibility(hud);
                    }
                });

        addMenuActionRow(context, root, pal,
                frozen ? "恢复视频预加载" : "冻结预加载",
                frozen ? "继续拉取分片" : "暂停下载新分片",
                frozen ? pal.dotAmber : 0,
                new View.OnClickListener() {
                    @Override public void onClick(View v) {
                        BandwidthPrefs.setPreloadFrozen(!frozen);
                        if (frozen) BandwidthController.wakeAllDeferredOperations();
                        dialog.dismiss();
                        lastHudRevealMs = SystemClock.elapsedRealtime();
                        refreshHudContent(hudDot, hudText);
                        applyAutoFadeVisibility(hud);
                    }
                });

        addMenuActionRow(context, root, pal,
                "本片官方原速",
                "直通原生逻辑",
                !frozen && effMode == BandwidthPrefs.MODE_DEFAULT ? pal.textSecondary : 0,
                new View.OnClickListener() {
                    @Override public void onClick(View v) {
                        BandwidthPrefs.setPreloadFrozen(false);
                        BandwidthPrefs.setSessionOverrideMode(BandwidthPrefs.MODE_DEFAULT);
                        BandwidthController.wakeAllDeferredOperations();
                        dialog.dismiss();
                        lastHudRevealMs = SystemClock.elapsedRealtime();
                        refreshHudContent(hudDot, hudText);
                        applyAutoFadeVisibility(hud);
                    }
                });

        addMenuActionRow(context, root, pal,
                "本片高速并发",
                "临时全速下载",
                !frozen && effMode == BandwidthPrefs.MODE_BOOST ? pal.accent : 0,
                new View.OnClickListener() {
                    @Override public void onClick(View v) {
                        BandwidthPrefs.setPreloadFrozen(false);
                        BandwidthPrefs.setSessionOverrideMode(BandwidthPrefs.MODE_BOOST);
                        BandwidthController.wakeAllDeferredOperations();
                        dialog.dismiss();
                        lastHudRevealMs = SystemClock.elapsedRealtime();
                        refreshHudContent(hudDot, hudText);
                        applyAutoFadeVisibility(hud);
                    }
                });

        root.addView(createHairline(context, pal));

        addMenuActionRow(context, root, pal,
                autoFade ? "切换胶囊为常驻显示" : "切换胶囊为自动淡出",
                autoFade ? "当前 4s 淡出" : "当前常驻",
                0,
                new View.OnClickListener() {
                    @Override public void onClick(View v) {
                        int nextMode = autoFade ? BandwidthPrefs.HUD_ALWAYS_ON : BandwidthPrefs.HUD_AUTO_FADE;
                        BandwidthPrefs.saveAll(
                                BandwidthPrefs.isMasterEnabled(),
                                BandwidthPrefs.isApplyToAllFiles(),
                                BandwidthPrefs.isStopOnPause(),
                                BandwidthPrefs.isStopOnExit(),
                                BandwidthPrefs.getStartupBurstSec(),
                                nextMode,
                                BandwidthPrefs.getMaxPreloadAheadMb(),
                                BandwidthPrefs.getCellMode(),
                                BandwidthPrefs.getCellSpeedKbps(),
                                BandwidthPrefs.getCellBufferSec(),
                                BandwidthPrefs.getWifiMode(),
                                BandwidthPrefs.getWifiSpeedKbps(),
                                BandwidthPrefs.getWifiBufferSec()
                        );
                        dialog.dismiss();
                        lastHudRevealMs = SystemClock.elapsedRealtime();
                        refreshHudContent(hudDot, hudText);
                        applyAutoFadeVisibility(hud);
                    }
                });

        addMenuActionRow(context, root, pal,
                "重置胶囊位置",
                "回到顶部居中",
                0,
                new View.OnClickListener() {
                    @Override public void onClick(View v) {
                        BandwidthPrefs.resetHudPosition();
                        hud.setTranslationX(0f);
                        hud.setTranslationY(0f);
                        hud.requestLayout();
                        dialog.dismiss();
                    }
                });

        addMenuActionRow(context, root, pal,
                "打开网速控制中心",
                "全部规则与滑块",
                0,
                new View.OnClickListener() {
                    @Override public void onClick(View v) {
                        dialog.dismiss();
                        showSettingsDialog(context, new Runnable() {
                            @Override public void run() {
                                refreshHudContent(hudDot, hudText);
                                applyAutoFadeVisibility(hud);
                            }
                        });
                    }
                });

        dialog.setContentView(root);
        showSizedDialog(dialog, context, 0.86f);
    }

    /**
     * Full Notion-styled Control Center dialog matching cf-langke-site aesthetic.
     */
    public static void showSettingsDialog(final Context context, final Runnable onSaved) {
        BandwidthController.init(context);
        final Palette pal = new Palette(context);
        final Dialog dialog = createNotionDialog(context, pal);

        LinearLayout shell = new LinearLayout(context);
        shell.setOrientation(LinearLayout.VERTICAL);

        // Header
        LinearLayout header = new LinearLayout(context);
        header.setOrientation(LinearLayout.VERTICAL);
        header.setPadding(dp(context, 20), dp(context, 18), dp(context, 20), dp(context, 12));

        TextView titleTv = new TextView(context);
        titleTv.setText("网速与预加载控制");
        titleTv.setTextColor(pal.text);
        titleTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 17.5f);
        titleTv.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        header.addView(titleTv);

        TextView subTv = new TextView(context);
        subTv.setText(NetworkWatcher.networkLabel() + "  ·  "
                + BandwidthPrefs.modeLabel(BandwidthController.getEffectiveMode())
                + "  ·  实时 " + TrafficMeter.formatSpeed(TrafficMeter.getCurrentSpeedBps())
                + "  ·  会话 " + TrafficMeter.formatBytes(TrafficMeter.getSessionTotalBytes()));
        subTv.setTextColor(pal.textSecondary);
        subTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        subTv.setFontFeatureSettings("tnum");
        subTv.setPadding(0, dp(context, 4), 0, 0);
        header.addView(subTv);

        shell.addView(header);
        shell.addView(createHairline(context, pal));

        // Scrollable body
        ScrollView scroll = new ScrollView(context);
        LinearLayout.LayoutParams scrollLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f);
        scroll.setLayoutParams(scrollLp);

        LinearLayout body = new LinearLayout(context);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setPadding(dp(context, 20), dp(context, 12), dp(context, 20), dp(context, 16));
        scroll.addView(body);

        // Subtle explanatory note (Notion callout style)
        TextView noteTv = new TextView(context);
        noteTv.setText("推荐「精准控缓 + 不限速」：起播与补缓时以 1 MB × 12 并发满血拉流（秒开不卡），达到设定缓冲秒数立刻刹停，退出视频自动彻底止流；照片与缩略图永不限速。");
        noteTv.setTextColor(pal.textSecondary);
        noteTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        noteTv.setLineSpacing(dp(context, 2), 1f);
        noteTv.setPadding(dp(context, 12), dp(context, 10), dp(context, 12), dp(context, 10));
        GradientDrawable noteBg = new GradientDrawable();
        noteBg.setColor(pal.surface);
        noteBg.setCornerRadius(dp(context, 6));
        noteBg.setStroke(dp(context, 1), pal.divider);
        noteTv.setBackground(noteBg);
        body.addView(noteTv);

        // Section: Core toggles
        addSectionTitle(context, body, "基础行为", pal);
        final Switch swMaster = addCleanSwitch(context, body, "启用网速与预加载引擎", BandwidthPrefs.isMasterEnabled(), pal);
        final Switch swExit = addCleanSwitch(context, body, "退出视频时自动彻底停止后台下载", BandwidthPrefs.isStopOnExit(), pal);
        final Switch swPause = addCleanSwitch(context, body, "暂停播放时停止预加载分片", BandwidthPrefs.isStopOnPause(), pal);
        final Switch swAllFiles = addCleanSwitch(context, body, "同时控制大文件下载（照片与缩略图永不限速）", BandwidthPrefs.isApplyToAllFiles(), pal);

        final int[] burstHolder = new int[] { BandwidthPrefs.getStartupBurstSec() };
        final TextView tvBurst = addSliderHeading(context, body, pal);
        addBurstSlider(context, body, burstHolder, tvBurst, pal);

        addSubCaption(context, body, "视频浮窗显示方式（长按浮窗可拖动位置）", pal);
        final int[] hudModeHolder = new int[] { BandwidthPrefs.getHudMode() };
        addSegmentedControl(context, body, new String[] {"关闭", "自动淡出", "常驻"}, hudModeHolder, pal);

        addSectionDivider(context, body, pal);

        // Section: Cellular
        addSectionTitle(context, body, "蜂窝网络（4G / 5G）", pal);
        final int[] cellModeHolder = new int[] { BandwidthPrefs.getCellMode() };
        final Runnable[] refreshCellSeg = new Runnable[1];
        refreshCellSeg[0] = addSegmentedControl(context, body, new String[] {"精准控缓", "官方默认", "全速不限"}, cellModeHolder, pal);

        final int[] cellSpeedHolder = new int[] { BandwidthPrefs.getCellSpeedKbps() };
        final int[] cellBufHolder = new int[] { BandwidthPrefs.getCellBufferSec() };
        final TextView tvCellBuf = addSliderHeading(context, body, pal);
        final SeekBar sbCellBuf = addBufferSlider(context, body, cellBufHolder, tvCellBuf, "精准缓冲闸门  ", pal);
        final TextView tvCellSpeed = addSliderHeading(context, body, pal);
        final SeekBar sbCellSpeed = addSpeedSlider(context, body, cellSpeedHolder, tvCellSpeed, "可选网速封顶  ", pal);

        // Minimalist preset pills
        LinearLayout presets = new LinearLayout(context);
        presets.setOrientation(LinearLayout.HORIZONTAL);
        presets.setPadding(0, dp(context, 10), 0, 0);
        addMinimalPillBtn(context, presets, "极速控缓 10s", pal, new View.OnClickListener() {
            @Override public void onClick(View v) {
                cellModeHolder[0] = BandwidthPrefs.MODE_SAVER;
                if (refreshCellSeg[0] != null) refreshCellSeg[0].run();
                setSpeedSliderValue(sbCellSpeed, cellSpeedHolder, tvCellSpeed, "可选网速封顶  ", 0);
                setBufferSliderValue(sbCellBuf, cellBufHolder, tvCellBuf, "精准缓冲闸门  ", 10);
            }
        });
        addMinimalPillBtn(context, presets, "推荐 极速/15s", pal, new View.OnClickListener() {
            @Override public void onClick(View v) {
                cellModeHolder[0] = BandwidthPrefs.MODE_SAVER;
                if (refreshCellSeg[0] != null) refreshCellSeg[0].run();
                setSpeedSliderValue(sbCellSpeed, cellSpeedHolder, tvCellSpeed, "可选网速封顶  ", 0);
                setBufferSliderValue(sbCellBuf, cellBufHolder, tvCellBuf, "精准缓冲闸门  ", 15);
            }
        });
        addMinimalPillBtn(context, presets, "宽裕 极速/20s", pal, new View.OnClickListener() {
            @Override public void onClick(View v) {
                cellModeHolder[0] = BandwidthPrefs.MODE_SAVER;
                if (refreshCellSeg[0] != null) refreshCellSeg[0].run();
                setSpeedSliderValue(sbCellSpeed, cellSpeedHolder, tvCellSpeed, "可选网速封顶  ", 0);
                setBufferSliderValue(sbCellBuf, cellBufHolder, tvCellBuf, "精准缓冲闸门  ", 20);
            }
        });
        body.addView(presets);

        addSectionDivider(context, body, pal);

        // Section: Wi-Fi
        addSectionTitle(context, body, "Wi-Fi 网络", pal);
        final int[] wifiModeHolder = new int[] { BandwidthPrefs.getWifiMode() };
        addSegmentedControl(context, body, new String[] {"精准控缓", "官方默认", "全速不限"}, wifiModeHolder, pal);

        final int[] wifiSpeedHolder = new int[] { BandwidthPrefs.getWifiSpeedKbps() };
        final int[] wifiBufHolder = new int[] { BandwidthPrefs.getWifiBufferSec() };
        final TextView tvWifiBuf = addSliderHeading(context, body, pal);
        addBufferSlider(context, body, wifiBufHolder, tvWifiBuf, "精准缓冲闸门  ", pal);
        final TextView tvWifiSpeed = addSliderHeading(context, body, pal);
        addSpeedSlider(context, body, wifiSpeedHolder, tvWifiSpeed, "可选网速封顶  ", pal);

        shell.addView(scroll);
        shell.addView(createHairline(context, pal));

        // Footer action bar (Notion flat text buttons)
        LinearLayout footer = new LinearLayout(context);
        footer.setOrientation(LinearLayout.HORIZONTAL);
        footer.setGravity(Gravity.CENTER_VERTICAL);
        footer.setPadding(dp(context, 14), dp(context, 10), dp(context, 14), dp(context, 12));

        TextView btnReset = createFlatButton(context, "清零统计", pal.textTertiary, 0, pal);
        btnReset.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                TrafficMeter.resetSessionStats();
                Toast.makeText(context, "已清零本次会话统计", Toast.LENGTH_SHORT).show();
                if (onSaved != null) onSaved.run();
                dialog.dismiss();
            }
        });
        footer.addView(btnReset);

        View spacer = new View(context);
        footer.addView(spacer, new LinearLayout.LayoutParams(0, 1, 1f));

        TextView btnCancel = createFlatButton(context, "取消", pal.textSecondary, 0, pal);
        btnCancel.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                dialog.dismiss();
            }
        });
        footer.addView(btnCancel);

        TextView btnSave = createFlatButton(context, "保存", Color.WHITE, pal.text, pal);
        if (pal.dark) {
            btnSave.setTextColor(0xFF191919);
            GradientDrawable primaryBg = new GradientDrawable();
            primaryBg.setColor(0xE6FFFFFF);
            primaryBg.setCornerRadius(dp(context, 6));
            btnSave.setBackground(primaryBg);
        }
        LinearLayout.LayoutParams saveLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        saveLp.leftMargin = dp(context, 8);
        btnSave.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                BandwidthPrefs.saveAll(
                        swMaster.isChecked(),
                        swAllFiles.isChecked(),
                        swPause.isChecked(),
                        swExit.isChecked(),
                        burstHolder[0],
                        hudModeHolder[0],
                        BandwidthPrefs.getMaxPreloadAheadMb(),
                        cellModeHolder[0],
                        cellSpeedHolder[0],
                        cellBufHolder[0],
                        wifiModeHolder[0],
                        wifiSpeedHolder[0],
                        wifiBufHolder[0]
                );
                BandwidthPrefs.clearSessionOverrides();
                BandwidthController.wakeAllDeferredOperations();
                Toast.makeText(context, "配置已生效", Toast.LENGTH_SHORT).show();
                if (onSaved != null) onSaved.run();
                dialog.dismiss();
            }
        });
        footer.addView(btnSave, saveLp);

        shell.addView(footer);

        dialog.setContentView(shell);
        showSizedDialog(dialog, context, 0.92f);
    }

    // ---- Notion UI Primitives ----

    private static Dialog createNotionDialog(Context ctx, Palette pal) {
        Dialog d = new Dialog(ctx);
        d.requestWindowFeature(Window.FEATURE_NO_TITLE);
        Window w = d.getWindow();
        if (w != null) {
            GradientDrawable frame = new GradientDrawable();
            frame.setColor(pal.bg);
            frame.setCornerRadius(dp(ctx, 10));
            frame.setStroke(dp(ctx, 1), pal.divider);
            w.setBackgroundDrawable(frame);
        }
        return d;
    }

    private static void showSizedDialog(Dialog d, Context ctx, float widthRatio) {
        d.show();
        Window w = d.getWindow();
        if (w != null) {
            int screenW = ctx.getResources().getDisplayMetrics().widthPixels;
            int screenH = ctx.getResources().getDisplayMetrics().heightPixels;
            int targetW = Math.min(Math.round(screenW * widthRatio), dp(ctx, 460));
            w.setLayout(targetW, ViewGroup.LayoutParams.WRAP_CONTENT);
            // Cap height so tall settings stay comfortably scrollable
            View decor = w.getDecorView();
            if (decor != null && decor.getMeasuredHeight() > Math.round(screenH * 0.82f)) {
                w.setLayout(targetW, Math.round(screenH * 0.82f));
            }
        }
    }

    private static View createDotView(Context ctx, int sizeDp, int color) {
        View dot = new View(ctx);
        int px = dp(ctx, sizeDp);
        dot.setLayoutParams(new LinearLayout.LayoutParams(px, px));
        GradientDrawable gd = new GradientDrawable();
        gd.setShape(GradientDrawable.OVAL);
        gd.setColor(color);
        dot.setBackground(gd);
        return dot;
    }

    private static void setDotColor(View dot, int color) {
        if (dot != null && dot.getBackground() instanceof GradientDrawable) {
            ((GradientDrawable) dot.getBackground()).setColor(color);
        }
    }

    private static View createHairline(Context ctx, Palette pal) {
        View line = new View(ctx);
        line.setBackgroundColor(pal.divider);
        line.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 1));
        return line;
    }

    private static void addSectionDivider(Context ctx, LinearLayout parent, Palette pal) {
        View line = new View(ctx);
        line.setBackgroundColor(pal.divider);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 1);
        lp.topMargin = dp(ctx, 16);
        lp.bottomMargin = dp(ctx, 14);
        parent.addView(line, lp);
    }

    private static void addSectionTitle(Context ctx, LinearLayout parent, String title, Palette pal) {
        TextView tv = new TextView(ctx);
        tv.setText(title);
        tv.setTextColor(pal.text);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14.5f);
        tv.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        tv.setPadding(0, dp(ctx, 12), 0, dp(ctx, 6));
        parent.addView(tv);
    }

    private static void addSubCaption(Context ctx, LinearLayout parent, String text, Palette pal) {
        TextView tv = new TextView(ctx);
        tv.setText(text);
        tv.setTextColor(pal.textTertiary);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        tv.setPadding(0, dp(ctx, 10), 0, dp(ctx, 4));
        parent.addView(tv);
    }

    private static TextView addSliderHeading(Context ctx, LinearLayout parent, Palette pal) {
        TextView tv = new TextView(ctx);
        tv.setTextColor(pal.text);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        tv.setFontFeatureSettings("tnum");
        tv.setPadding(0, dp(ctx, 10), 0, dp(ctx, 2));
        parent.addView(tv);
        return tv;
    }

    private static Switch addCleanSwitch(Context ctx, LinearLayout parent, String label, boolean checked, Palette pal) {
        Switch sw = new Switch(ctx);
        sw.setText(label);
        sw.setTextColor(pal.text);
        sw.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        sw.setChecked(checked);
        sw.setPadding(0, dp(ctx, 6), 0, dp(ctx, 6));
        parent.addView(sw);
        return sw;
    }

    /**
     * Notion-style segmented pill selector replacing legacy Android RadioButtons.
     */
    private static Runnable addSegmentedControl(
            final Context ctx, LinearLayout parent, final String[] labels, final int[] holder, final Palette pal) {
        LinearLayout row = new LinearLayout(ctx);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setPadding(dp(ctx, 3), dp(ctx, 3), dp(ctx, 3), dp(ctx, 3));
        GradientDrawable track = new GradientDrawable();
        track.setColor(pal.surface);
        track.setCornerRadius(dp(ctx, 7));
        track.setStroke(dp(ctx, 1), pal.divider);
        row.setBackground(track);

        final TextView[] items = new TextView[labels.length];
        final Runnable refresh = new Runnable() {
            @Override
            public void run() {
                for (int i = 0; i < items.length; i++) {
                    boolean active = (holder[0] == i);
                    items[i].setTextColor(active ? pal.text : pal.textSecondary);
                    items[i].setTypeface(active
                            ? Typeface.create("sans-serif-medium", Typeface.NORMAL)
                            : Typeface.DEFAULT);
                    GradientDrawable cellBg = new GradientDrawable();
                    cellBg.setCornerRadius(dp(ctx, 5));
                    if (active) {
                        cellBg.setColor(pal.bg);
                        cellBg.setStroke(dp(ctx, 1), pal.divider);
                    } else {
                        cellBg.setColor(Color.TRANSPARENT);
                    }
                    items[i].setBackground(cellBg);
                }
            }
        };

        for (int i = 0; i < labels.length; i++) {
            final int idx = i;
            TextView tv = new TextView(ctx);
            tv.setText(labels[i]);
            tv.setGravity(Gravity.CENTER);
            tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
            tv.setPadding(dp(ctx, 6), dp(ctx, 7), dp(ctx, 6), dp(ctx, 7));
            tv.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) {
                    holder[0] = idx;
                    refresh.run();
                }
            });
            items[i] = tv;
            row.addView(tv, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        }

        refresh.run();
        LinearLayout.LayoutParams rowLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        rowLp.topMargin = dp(ctx, 4);
        parent.addView(row, rowLp);
        return refresh;
    }

    private static void addMenuActionRow(
            Context ctx, LinearLayout parent, Palette pal,
            String title, String rightMeta, int activeDotColor, View.OnClickListener listener) {
        LinearLayout row = new LinearLayout(ctx);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(ctx, 4), dp(ctx, 11), dp(ctx, 4), dp(ctx, 11));
        row.setOnClickListener(listener);

        View dot = createDotView(ctx, 6, activeDotColor != 0 ? activeDotColor : Color.TRANSPARENT);
        row.addView(dot);

        TextView tvTitle = new TextView(ctx);
        tvTitle.setText(title);
        tvTitle.setTextColor(pal.text);
        tvTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
        tvTitle.setPadding(dp(ctx, 9), 0, dp(ctx, 8), 0);
        if (activeDotColor != 0) {
            tvTitle.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        }
        row.addView(tvTitle, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        if (rightMeta != null && !rightMeta.isEmpty()) {
            TextView tvMeta = new TextView(ctx);
            tvMeta.setText(rightMeta);
            tvMeta.setTextColor(pal.textTertiary);
            tvMeta.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
            tvMeta.setFontFeatureSettings("tnum");
            row.addView(tvMeta);
        }
        parent.addView(row);
    }

    private static void addMinimalPillBtn(
            Context ctx, LinearLayout parent, String label, Palette pal, View.OnClickListener l) {
        TextView btn = new TextView(ctx);
        btn.setText(label);
        btn.setTextColor(pal.textSecondary);
        btn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
        btn.setGravity(Gravity.CENTER);
        btn.setFontFeatureSettings("tnum");
        btn.setPadding(dp(ctx, 6), dp(ctx, 7), dp(ctx, 6), dp(ctx, 7));
        GradientDrawable gd = new GradientDrawable();
        gd.setColor(pal.surface);
        gd.setCornerRadius(dp(ctx, 6));
        gd.setStroke(dp(ctx, 1), pal.divider);
        btn.setBackground(gd);
        btn.setOnClickListener(l);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        lp.rightMargin = dp(ctx, 6);
        parent.addView(btn, lp);
    }

    private static TextView createFlatButton(Context ctx, String label, int textColor, int fillColor, Palette pal) {
        TextView tv = new TextView(ctx);
        tv.setText(label);
        tv.setTextColor(textColor);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        tv.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        tv.setPadding(dp(ctx, 14), dp(ctx, 8), dp(ctx, 14), dp(ctx, 8));
        if (fillColor != 0) {
            GradientDrawable gd = new GradientDrawable();
            gd.setColor(fillColor);
            gd.setCornerRadius(dp(ctx, 6));
            tv.setBackground(gd);
        }
        return tv;
    }

    private static void styleSeekBar(SeekBar sb, Palette pal) {
        sb.setProgressTintList(ColorStateList.valueOf(pal.text));
        sb.setThumbTintList(ColorStateList.valueOf(pal.text));
        sb.setProgressBackgroundTintList(ColorStateList.valueOf(pal.divider));
    }

    private static SeekBar addSpeedSlider(
            Context ctx, LinearLayout parent, final int[] holder, final TextView labelTv, final String prefix, Palette pal) {
        SeekBar sb = new SeekBar(ctx);
        styleSeekBar(sb, pal);
        sb.setMax(SPEED_STEPS_KBPS.length - 1);
        sb.setProgress(nearestSpeedIndex(holder[0]));
        labelTv.setText(prefix + BandwidthPrefs.speedHint(holder[0]));
        sb.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                holder[0] = SPEED_STEPS_KBPS[progress];
                labelTv.setText(prefix + BandwidthPrefs.speedHint(holder[0]));
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
        });
        parent.addView(sb);
        return sb;
    }

    private static void setSpeedSliderValue(
            SeekBar sb, int[] holder, TextView labelTv, String prefix, int kbps) {
        holder[0] = kbps;
        sb.setProgress(nearestSpeedIndex(kbps));
        labelTv.setText(prefix + BandwidthPrefs.speedHint(kbps));
    }

    private static SeekBar addBufferSlider(
            Context ctx, LinearLayout parent, final int[] holder, final TextView labelTv, final String prefix, Palette pal) {
        SeekBar sb = new SeekBar(ctx);
        styleSeekBar(sb, pal);
        sb.setMax(BUFFER_STEPS_SEC.length - 1);
        sb.setProgress(nearestBufferIndex(holder[0]));
        labelTv.setText(prefix + formatBufferHint(holder[0]));
        sb.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                holder[0] = BUFFER_STEPS_SEC[progress];
                labelTv.setText(prefix + formatBufferHint(holder[0]));
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
        });
        parent.addView(sb);
        return sb;
    }

    private static void setBufferSliderValue(
            SeekBar sb, int[] holder, TextView labelTv, String prefix, int sec) {
        holder[0] = sec;
        sb.setProgress(nearestBufferIndex(sec));
        labelTv.setText(prefix + formatBufferHint(sec));
    }

    private static void addBurstSlider(
            Context ctx, LinearLayout parent, final int[] holder, final TextView labelTv, Palette pal) {
        SeekBar sb = new SeekBar(ctx);
        styleSeekBar(sb, pal);
        sb.setMax(BURST_STEPS_SEC.length - 1);
        sb.setProgress(nearestIndex(BURST_STEPS_SEC, holder[0]));
        labelTv.setText(formatBurstHint(holder[0]));
        sb.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                holder[0] = BURST_STEPS_SEC[progress];
                labelTv.setText(formatBurstHint(holder[0]));
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
        });
        parent.addView(sb);
    }

    private static String formatBurstHint(int sec) {
        if (sec <= 0) {
            return "起播全速窗口  已关闭（从第 1 秒直接限速）";
        }
        return String.format(Locale.US, "起播免限速窗口  前 %d 秒无视手动封顶（不限 MB），缓冲闸门照常生效", sec);
    }

    private static String formatBufferHint(int sec) {
        return sec <= 0 ? "不限（跟随播放器默认）" : ("超前 " + sec + " 秒满即止流（回落 2.5s 续传）");
    }

    private static String formatCompactKbps(int kbps) {
        if (kbps <= 0) return "满血";
        if (kbps >= 1024) {
            return (kbps % 1024 == 0) ? ((kbps / 1024) + "M") : String.format(Locale.US, "%.1fM", kbps / 1024.0);
        }
        return kbps + "K";
    }

    private static int nearestSpeedIndex(int kbps) {
        if (kbps <= 0) return SPEED_STEPS_KBPS.length - 1;
        int best = 0;
        int bestDiff = Integer.MAX_VALUE;
        for (int i = 0; i < SPEED_STEPS_KBPS.length - 1; i++) {
            int d = Math.abs(SPEED_STEPS_KBPS[i] - kbps);
            if (d < bestDiff) {
                bestDiff = d;
                best = i;
            }
        }
        return best;
    }

    private static int nearestIndex(int[] arr, int val) {
        int best = 0;
        int bestDiff = Integer.MAX_VALUE;
        for (int i = 0; i < arr.length; i++) {
            int d = Math.abs(arr[i] - val);
            if (d < bestDiff) {
                bestDiff = d;
                best = i;
            }
        }
        return best;
    }

    private static int nearestBufferIndex(int sec) {
        if (sec <= 0) return BUFFER_STEPS_SEC.length - 1;
        int best = 0;
        int bestDiff = Integer.MAX_VALUE;
        for (int i = 0; i < BUFFER_STEPS_SEC.length - 1; i++) {
            int d = Math.abs(BUFFER_STEPS_SEC[i] - sec);
            if (d < bestDiff) {
                bestDiff = d;
                best = i;
            }
        }
        return best;
    }

    private static boolean isDarkTheme(Context ctx) {
        int uiMode = ctx.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
        return uiMode == Configuration.UI_MODE_NIGHT_YES;
    }

    private static FrameLayout findSuitableFrameLayout(View view) {
        if (view instanceof FrameLayout && view.getWidth() > 200 && view.getHeight() > 200) {
            ViewParent p = view.getParent();
            if (p instanceof FrameLayout) {
                return (FrameLayout) p;
            }
            return (FrameLayout) view;
        }
        ViewParent cur = view.getParent();
        FrameLayout best = null;
        int depth = 0;
        while (cur != null && depth < 6) {
            if (cur instanceof FrameLayout) {
                best = (FrameLayout) cur;
                break;
            }
            cur = cur.getParent();
            depth++;
        }
        return best;
    }

    private static int dp(Context ctx, int dp) {
        return Math.round(TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, dp, ctx.getResources().getDisplayMetrics()));
    }
}
