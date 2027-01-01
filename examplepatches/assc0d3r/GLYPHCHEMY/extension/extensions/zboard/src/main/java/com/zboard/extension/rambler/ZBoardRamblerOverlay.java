package com.zboard.extension.rambler;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Outline;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.Log;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.zboard.extension.runtime.ZBoardKeyboardRuntime;
import com.zboard.extension.theme.ZBoardPalette;
import com.zboard.extension.theme.ZBoardPrefs;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Arrays;

/**
 * Premium theme-matched, real-voice-synced Z Rambler waveform overlay placed over the keyboard's
 * suggestion/header bar.
 *
 * <p>Features a frosted-glass capsule matching {@link ZBoardPalette}, a live pulsing beacon ring,
 * a smooth dual-layer harmonic aurora ribbon wave with floating center micro-bars driven strictly
 * by Gboard's own {@code VoiceInputManager$RecognizerCallback.onSpeechLevelUpdate(int)} stream
 * (zero competing {@code AudioRecord}), and a glass {@code ✕} button wired straight to
 * {@code stopVoiceInput(USER_TERMINATED)}.
 */
public final class ZBoardRamblerOverlay {
    public static final String OVERLAY_TAG = "zboard_rambler_waveform_bar";
    private static final String TAG = "ZRambler";
    private static final int HIDE_MARKER_KEY = 0x7A627201;
    private static final long SPEECH_STALE_MS = 280L;
    private static final long WAVE_FRAME_INTERVAL_MS = 33L; // ~30fps cap for battery efficiency

    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static BroadcastReceiver sScreenOffReceiver;
    private static WeakReference<Context> sReceiverCtxRef;

    private static WeakReference<ViewGroup> sActiveStripRef;
    private static WeakReference<ViewGroup> sActiveHostRef;
    private static WeakReference<LinearLayout> sOverlayRef;
    private static WeakReference<FluidVoiceWaveView> sWaveRef;
    private static WeakReference<TextView> sStatusRef;
    private static WeakReference<BeaconDotView> sBeaconRef;
    private static WeakReference<TextView> sCloseRef;
    private static WeakReference<Object> sActiveVoiceMgrRef;
    private static WeakReference<Object> sActiveCallbackRef;
    private static Runnable sPendingRehideRunnable;

    private static GlassPillDrawable sOverlayBg;
    private static int sAccentColor = 0xFF3B82F6;
    private static int sPrimaryTextColor = 0xF2FFFFFF;
    private static int sSecondaryTextColor = 0x9EFFFFFF;
    private static boolean sDark = true;
    private static float sDensity = 2.75f;

    private static volatile boolean sShowing;
    private static volatile boolean sVoiceActive;
    private static volatile boolean sPaused;
    private static volatile boolean sPausedByUser;
    private static volatile boolean sRecognizing;
    private static boolean sLastSpeakingState;

    // Live speech level fed straight from Gboard's krw.e(int) (onSpeechLevelUpdate)
    private static volatile float sSpeechNorm;
    private static volatile long sSpeechLevelMs;
    private static volatile float sNoiseDb = -38f;
    private static volatile float sPeakDb = -12f;
    private static volatile int sLoggedSamples;

    private ZBoardRamblerOverlay() {
    }

    // -------------------------------------------------------------------------
    // Hooks called directly from Gboard's VoiceInputManager$RecognizerCallback
    // (patched cleanly into classes2.dex Lkrw; via dexlib2)
    // -------------------------------------------------------------------------

    /** Hooked from krw.a() (onListening) and krw.g() (onStartSuccess). */
    public static void onVoiceListening(Object callbackObj) {
        try {
            captureVoiceManager(callbackObj);
            if (callbackObj != null) {
                sActiveCallbackRef = new WeakReference<>(callbackObj);
            }
            sVoiceActive = true;
            sPausedByUser = false;
            sPaused = false;
            sRecognizing = false;
            sNoiseDb = -38f;
            sPeakDb = -12f;
            sLoggedSamples = 0;
            MAIN.post(() -> {
                try {
                    if (!sVoiceActive) return;
                    View inputView = ZBoardKeyboardRuntime.getActiveInputView();
                    View header = ZBoardKeyboardRuntime.getActiveHeaderArea();
                    Context ctx = header != null ? header.getContext()
                            : (inputView != null ? inputView.getContext() : extractContext(callbackObj));
                    if (ctx == null || !ZBoardPrefs.isUserUnlocked(ctx)) return;
                    ZBoardPrefs.Config cfg = ZBoardPrefs.snapshot(ctx);
                    if (!cfg.enabled || !cfg.zRamblerEnabled) return;
                    showInternal(ctx, inputView);
                } catch (Throwable ignored) {
                }
            });
        } catch (Throwable ignored) {
        }
    }

    /** Hooked from krw.d() (onRecognizing). */
    public static void onVoiceRecognizing() {
        sVoiceActive = true;
        sRecognizing = true;
    }

    /** Hooked from krw.e(int) (onSpeechLevelUpdate) — Gboard's own live mic level (0..100). */
    public static void onSpeechLevel(int rawLevel) {
        try {
            long now = SystemClock.uptimeMillis();
            if (rawLevel <= 0) {
                sSpeechNorm = 0f;
                sSpeechLevelMs = now;
                return;
            }
            // Exact perceptual dBFS curve (-64 dB .. -10 dB)
            float clamped = Math.max(0f, Math.min(1f, rawLevel / 100f));
            float db = clamped * 54f - 64f;

            // Adaptive noise floor (drops quickly in quiet, drifts slowly in steady ambient noise)
            float noise = sNoiseDb;
            if (db < noise) {
                noise = noise * 0.85f + db * 0.15f;
            } else if (db < noise + 4.5f) {
                noise = noise * 0.990f + db * 0.010f;
            }
            noise = Math.max(-52f, Math.min(-28f, noise));
            sNoiseDb = noise;

            float gateDb = Math.max(-34f, noise + 5.5f);
            float peak = sPeakDb;
            if (db > peak) {
                peak = peak * 0.65f + db * 0.35f;
            } else {
                peak = Math.max(gateDb + 16f, peak - 0.08f);
            }
            sPeakDb = peak;

            float norm;
            if (db <= gateDb) {
                norm = 0f;
            } else {
                float span = Math.max(14f, peak - gateDb);
                norm = Math.max(0f, Math.min(1f, (db - gateDb) / span));
                norm = (float) Math.pow(norm, 1.15);
            }
            sSpeechNorm = norm;
            sSpeechLevelMs = now;

            if (sLoggedSamples < 8) {
                sLoggedSamples++;
                Log.d(TAG, "onSpeechLevel raw=" + rawLevel + " db=" + Math.round(db)
                        + " gate=" + Math.round(gateDb) + " norm=" + norm);
            }
        } catch (Throwable ignored) {
        }
    }

    /** Hooked from krw.c() (onRecognitionPaused). */
    public static void onVoicePaused() {
        sSpeechNorm = 0f;
        sPaused = true;
        sRecognizing = false;
        MAIN.post(() -> {
            FluidVoiceWaveView w = sWaveRef != null ? sWaveRef.get() : null;
            if (w != null) w.setPaused(true);
            BeaconDotView b = sBeaconRef != null ? sBeaconRef.get() : null;
            if (b != null) b.update(0f, false, true);
            TextView st = sStatusRef != null ? sStatusRef.get() : null;
            if (st != null) {
                st.setText("Paused");
                st.setTextColor(sSecondaryTextColor);
            }
        });
    }

    /** Hooked from krw.h(), krw.i(Lsna;), krw.j(), krw.f(), krw.b(Lkte;). */
    public static void onVoiceStopped() {
        onVoiceStopped(null);
    }

    /** Callback-scoped stop handler so a stale stop from session #1 can never kill session #2. */
    public static void onVoiceStopped(Object callbackObj) {
        Object activeCb = sActiveCallbackRef != null ? sActiveCallbackRef.get() : null;
        if (callbackObj != null && activeCb != null && callbackObj != activeCb) {
            Log.d(TAG, "Ignoring stale onVoiceStopped from previous session");
            return;
        }
        sVoiceActive = false;
        sRecognizing = false;
        sSpeechNorm = 0f;
        sSpeechLevelMs = 0L;
        if (sPausedByUser) {
            MAIN.post(() -> {
                FluidVoiceWaveView w = sWaveRef != null ? sWaveRef.get() : null;
                if (w != null) w.setPaused(true);
                BeaconDotView b = sBeaconRef != null ? sBeaconRef.get() : null;
                if (b != null) b.update(0f, false, true);
                TextView st = sStatusRef != null ? sStatusRef.get() : null;
                if (st != null) {
                    st.setText("Paused");
                    st.setTextColor(sSecondaryTextColor);
                }
            });
            return;
        }
        MAIN.post(() -> {
            Object nowCb = sActiveCallbackRef != null ? sActiveCallbackRef.get() : null;
            if (sVoiceActive && nowCb != null && callbackObj != null && nowCb != callbackObj) {
                return;
            }
            hide();
        });
    }

    public static boolean isVoiceActive() {
        return sVoiceActive;
    }

    public static boolean isShowing() {
        View ov = sOverlayRef != null ? sOverlayRef.get() : null;
        return sShowing && ov != null && ov.isAttachedToWindow() && ov.getVisibility() == View.VISIBLE;
    }

    /** Stops Gboard's active VoiceInputManager directly via r(USER_TERMINATED) (never restarts mic!). */
    public static boolean stopActiveVoiceSession() {
        Object mgr = sActiveVoiceMgrRef != null ? sActiveVoiceMgrRef.get() : null;
        if (mgr == null) return false;
        try {
            Method stopMethod = null;
            for (Method m : mgr.getClass().getDeclaredMethods()) {
                Class<?>[] params = m.getParameterTypes();
                if (params.length == 1 && params[0].isEnum() && m.getReturnType() == void.class
                        && "r".equals(m.getName())) {
                    stopMethod = m;
                    break;
                }
            }
            if (stopMethod == null) return false;
            Class<?> enumCls = stopMethod.getParameterTypes()[0];
            Object[] constants = enumCls.getEnumConstants();
            if (constants == null || constants.length == 0) return false;
            Object chosen = null;
            for (Object c : constants) {
                if ("USER_TERMINATED".equals(((Enum<?>) c).name())) {
                    chosen = c;
                    break;
                }
            }
            if (chosen == null) return false;
            stopMethod.setAccessible(true);
            stopMethod.invoke(mgr, chosen);
            Log.d(TAG, "Stopped VoiceInputManager via " + stopMethod.getName() + "(USER_TERMINATED)");
            return true;
        } catch (Throwable t) {
            Log.w(TAG, "Direct stopVoiceInput failed: " + t.getClass().getSimpleName());
        }
        return false;
    }

    private static void captureVoiceManager(Object callbackObj) {
        if (callbackObj == null) return;
        try {
            Field f = callbackObj.getClass().getDeclaredField("a");
            f.setAccessible(true);
            Object mgr = f.get(callbackObj);
            if (mgr != null) {
                sActiveVoiceMgrRef = new WeakReference<>(mgr);
            }
        } catch (Throwable ignored) {
        }
    }

    private static Context extractContext(Object callbackObj) {
        try {
            Object mgr = sActiveVoiceMgrRef != null ? sActiveVoiceMgrRef.get() : null;
            if (mgr == null && callbackObj != null) {
                captureVoiceManager(callbackObj);
                mgr = sActiveVoiceMgrRef != null ? sActiveVoiceMgrRef.get() : null;
            }
            if (mgr == null) return null;
            for (Field f : mgr.getClass().getDeclaredFields()) {
                if (Context.class.isAssignableFrom(f.getType())) {
                    f.setAccessible(true);
                    Object v = f.get(mgr);
                    if (v instanceof Context c) return c;
                }
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    // -------------------------------------------------------------------------
    // Public UI controls
    // -------------------------------------------------------------------------

    public static void show(Context context, View fallbackRoot) {
        if (context == null) return;
        MAIN.post(() -> showInternal(context, fallbackRoot));
    }

    private static void showInternal(Context context, View fallbackRoot) {
        if (context == null) return;
        try {
            ViewGroup strip = findHeaderStrip(fallbackRoot);
            if (strip == null || strip.getWidth() <= 0 || strip.getHeight() <= 0) return;

            ViewGroup host = findSafeOverlayHost(strip);
            if (host == null) return;

            ZBoardPrefs.Config cfg = ZBoardPrefs.snapshot(context);
            ZBoardPalette palette = ZBoardPalette.resolve(context, cfg);
            float d = strip.getResources().getDisplayMetrics().density;
            sDensity = d;
            sAccentColor = palette.enterAccent;
            sPrimaryTextColor = palette.primaryText;
            sSecondaryTextColor = palette.secondaryText;
            sDark = palette.dark;

            // Remember mic coordinates BEFORE hiding strip contents
            View mic = ZBoardKeyboardRuntime.getActiveMicView();
            if (mic != null && mic.getVisibility() == View.VISIBLE) {
                ZBoardRamblerRuntime.rememberMicBounds(mic);
            }

            View existing = host.findViewWithTag(OVERLAY_TAG);
            LinearLayout overlay;
            FluidVoiceWaveView wave;
            TextView status;
            BeaconDotView beacon;
            TextView closeBtn;
            if (existing instanceof LinearLayout ll && sWaveRef != null && sWaveRef.get() != null) {
                overlay = ll;
                wave = sWaveRef.get();
                status = sStatusRef != null ? sStatusRef.get() : null;
                beacon = sBeaconRef != null ? sBeaconRef.get() : null;
                closeBtn = sCloseRef != null ? sCloseRef.get() : null;
            } else {
                if (existing != null) {
                    host.removeView(existing);
                }
                overlay = buildOverlay(host.getContext(), d);
                wave = sWaveRef != null ? sWaveRef.get() : null;
                status = sStatusRef != null ? sStatusRef.get() : null;
                beacon = sBeaconRef != null ? sBeaconRef.get() : null;
                closeBtn = sCloseRef != null ? sCloseRef.get() : null;
                host.addView(overlay);
            }

            // Horizontally centered floating pill: equal 16dp margins relative to host (actual screen/panel width)
            int marginH = Math.round(16f * d);
            int hostW = host.getWidth() > 0 ? host.getWidth() : strip.getWidth();
            int targetW = Math.max(1, hostW - marginH * 2);
            int minPillH = Math.round(36f * d);
            int maxPillH = Math.round(40f * d);
            int targetH = Math.max(minPillH, Math.min(maxPillH, strip.getHeight() - Math.round(4f * d)));
            // Keep clean visual gap above the keyboard number row (no overlap)
            int bottomGapPx = Math.round(4f * d);
            int insetTop = Math.max(0, Math.min(
                    strip.getHeight() - targetH,
                    (strip.getHeight() - targetH - bottomGapPx) / 2 + Math.round(1f * d)));
            applyTheme(overlay, beacon, status, closeBtn, wave, palette, targetH, d);

            // Clip the entire capsule cleanly to its rounded corners so glow never bleeds outside
            overlay.setOutlineProvider(new ViewOutlineProvider() {
                @Override
                public void getOutline(View view, Outline outline) {
                    int w = view.getWidth();
                    int h = view.getHeight();
                    if (w > 0 && h > 0) {
                        outline.setRoundRect(0, 0, w, h, h * 0.5f);
                    } else {
                        outline.setEmpty();
                    }
                }
            });
            overlay.setClipToOutline(true);
            overlay.setClipChildren(true);
            overlay.setClipToPadding(true);

            ViewGroup.LayoutParams lp = overlay.getLayoutParams();
            if (host instanceof FrameLayout) {
                FrameLayout.LayoutParams flp = (lp instanceof FrameLayout.LayoutParams existingFlp)
                        ? existingFlp
                        : new FrameLayout.LayoutParams(targetW, targetH, Gravity.TOP | Gravity.CENTER_HORIZONTAL);
                flp.width = targetW;
                flp.height = targetH;
                flp.gravity = Gravity.TOP | Gravity.CENTER_HORIZONTAL;
                flp.leftMargin = marginH;
                flp.rightMargin = marginH;
                overlay.setLayoutParams(flp);
            } else if (host instanceof android.widget.RelativeLayout) {
                android.widget.RelativeLayout.LayoutParams rlp = (lp instanceof android.widget.RelativeLayout.LayoutParams existingRlp)
                        ? existingRlp
                        : new android.widget.RelativeLayout.LayoutParams(targetW, targetH);
                rlp.width = targetW;
                rlp.height = targetH;
                rlp.addRule(android.widget.RelativeLayout.CENTER_HORIZONTAL);
                rlp.addRule(android.widget.RelativeLayout.ALIGN_PARENT_TOP);
                rlp.leftMargin = marginH;
                rlp.rightMargin = marginH;
                overlay.setLayoutParams(rlp);
            } else if (lp == null) {
                overlay.setLayoutParams(new ViewGroup.LayoutParams(targetW, targetH));
            } else {
                lp.width = targetW;
                lp.height = targetH;
                overlay.setLayoutParams(lp);
            }
            overlay.setElevation(28f * d);
            overlay.setTranslationZ(28f * d);

            ViewGroup prevStrip = sActiveStripRef != null ? sActiveStripRef.get() : null;
            if (prevStrip != null && prevStrip != strip) {
                restoreStripContents(prevStrip);
            }

            hideStripContents(strip, overlay);

            sActiveStripRef = new WeakReference<>(strip);
            sActiveHostRef = new WeakReference<>(host);
            sOverlayRef = new WeakReference<>(overlay);
            sShowing = true;
            sPaused = false;
            sLastSpeakingState = false;
            registerScreenOffReceiver(context);

            boolean alreadyVisible = overlay.getVisibility() == View.VISIBLE && overlay.getAlpha() > 0.85f;
            overlay.animate().cancel();
            overlay.setVisibility(View.VISIBLE);
            overlay.bringToFront();
            positionOverStrip(overlay, strip, host, marginH, insetTop);
            if (!alreadyVisible) {
                overlay.setAlpha(0f);
                overlay.setScaleX(0.96f);
                overlay.setScaleY(0.92f);
                overlay.animate()
                        .alpha(1f)
                        .scaleX(1f)
                        .scaleY(1f)
                        .setDuration(190L)
                        .start();
            }

            if (wave != null) {
                if (!alreadyVisible) {
                    wave.resetTrace();
                }
                wave.setPaused(false);
                wave.startLoop();
            }

            if (sPendingRehideRunnable != null) {
                MAIN.removeCallbacks(sPendingRehideRunnable);
            }
            sPendingRehideRunnable = () -> {
                sPendingRehideRunnable = null;
                if (isShowing()) {
                    hideStripContents(strip, overlay);
                    positionOverStrip(overlay, strip, host, marginH, insetTop);
                }
            };
            MAIN.postDelayed(sPendingRehideRunnable, 100L);
        } catch (Throwable ignored) {
        }
    }

    public static void hide() {
        sShowing = false;
        sVoiceActive = false;
        sPaused = false;
        sPausedByUser = false;
        sRecognizing = false;
        sLastSpeakingState = false;
        sSpeechNorm = 0f;
        sSpeechLevelMs = 0L;
        unregisterScreenOffReceiver();
        if (sPendingRehideRunnable != null) {
            MAIN.removeCallbacks(sPendingRehideRunnable);
            sPendingRehideRunnable = null;
        }
        try {
            FluidVoiceWaveView wave = sWaveRef != null ? sWaveRef.get() : null;
            if (wave != null) {
                wave.stopLoop();
            }
            LinearLayout overlay = sOverlayRef != null ? sOverlayRef.get() : null;
            if (overlay != null) {
                overlay.animate().cancel();
                overlay.setVisibility(View.GONE);
            }
            ViewGroup strip = sActiveStripRef != null ? sActiveStripRef.get() : null;
            if (strip != null) {
                restoreStripContents(strip);
            }
        } catch (Throwable ignored) {
        }
        sActiveStripRef = null;
        sActiveHostRef = null;
        sActiveCallbackRef = null;
    }

    private static void registerScreenOffReceiver(Context context) {
        if (sScreenOffReceiver != null || context == null) return;
        try {
            Context appCtx = context.getApplicationContext();
            if (appCtx == null) appCtx = context;
            BroadcastReceiver rx = new BroadcastReceiver() {
                @Override
                public void onReceive(Context c, Intent intent) {
                    if (Intent.ACTION_SCREEN_OFF.equals(intent != null ? intent.getAction() : null)) {
                        hide();
                    }
                }
            };
            appCtx.registerReceiver(rx, new IntentFilter(Intent.ACTION_SCREEN_OFF));
            sScreenOffReceiver = rx;
            sReceiverCtxRef = new WeakReference<>(appCtx);
        } catch (Throwable ignored) {
        }
    }

    private static void unregisterScreenOffReceiver() {
        BroadcastReceiver rx = sScreenOffReceiver;
        if (rx == null) return;
        sScreenOffReceiver = null;
        Context ctx = sReceiverCtxRef != null ? sReceiverCtxRef.get() : null;
        sReceiverCtxRef = null;
        if (ctx != null) {
            try {
                ctx.unregisterReceiver(rx);
            } catch (Throwable ignored) {
            }
        }
    }

    /** Re-hides suggestion bar items if Gboard pushes new chips while Z Rambler is still open. */
    public static void enforceIfActive() {
        if (!isShowing()) return;
        ViewGroup strip = sActiveStripRef != null ? sActiveStripRef.get() : null;
        LinearLayout overlay = sOverlayRef != null ? sOverlayRef.get() : null;
        if (strip == null || overlay == null) return;
        hideStripContents(strip, overlay);
    }

    private static void applyTheme(
            LinearLayout overlay,
            BeaconDotView beacon,
            TextView status,
            TextView closeBtn,
            FluidVoiceWaveView wave,
            ZBoardPalette palette,
            int barH,
            float d) {
        int baseColor = palette.dark
                ? blendColor(palette.panelFill, 0xFF14151B, 0.62f, Math.max(216, Math.min(246, Color.alpha(palette.panelFill) + 38)))
                : blendColor(palette.panelFill, 0xFFFFFFFF, 0.76f, Math.max(226, Math.min(250, Color.alpha(palette.panelFill) + 28)));

        sOverlayBg = new GlassPillDrawable(baseColor, palette.enterAccent, palette.dark, d);
        overlay.setBackground(sOverlayBg);

        if (beacon != null) {
            beacon.configure(palette.enterAccent, palette.dark);
            beacon.update(0f, false, false);
        }

        if (status != null) {
            status.setText("Listening");
            status.setTextColor(palette.secondaryText);
        }

        if (closeBtn != null) {
            closeBtn.setTextColor(palette.primaryText);
            GradientDrawable closeBg = new GradientDrawable();
            closeBg.setShape(GradientDrawable.OVAL);
            int cbFill = palette.dark
                    ? Color.argb(46, 255, 255, 255)
                    : Color.argb(24, 15, 20, 30);
            int cbStroke = palette.dark
                    ? Color.argb(48, 255, 255, 255)
                    : Color.argb(28, 15, 20, 30);
            closeBg.setColor(cbFill);
            closeBg.setStroke(Math.max(1, Math.round(0.8f * d)), cbStroke);
            closeBtn.setBackground(closeBg);
        }

        if (wave != null) {
            wave.configure(palette);
        }
    }

    private static void updateLiveReactiveChrome(float energy, boolean speaking) {
        try {
            if (!sShowing) return;
            BeaconDotView beacon = sBeaconRef != null ? sBeaconRef.get() : null;
            if (beacon != null) {
                beacon.update(energy, speaking, sPaused);
            }
            if (sOverlayBg != null) {
                sOverlayBg.setEnergy(sPaused ? 0f : energy, speaking && !sPaused);
            }
            if (speaking != sLastSpeakingState && !sPaused) {
                sLastSpeakingState = speaking;
                TextView status = sStatusRef != null ? sStatusRef.get() : null;
                if (status != null) {
                    status.setText(speaking ? "Speaking" : "Listening");
                    status.setTextColor(speaking ? sPrimaryTextColor : sSecondaryTextColor);
                }
            }
        } catch (Throwable ignored) {
        }
    }

    private static LinearLayout buildOverlay(Context ctx, float d) {
        LinearLayout bar = new LinearLayout(ctx);
        bar.setTag(OVERLAY_TAG);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setPadding(Math.round(10f * d), 0, Math.round(6f * d), 0);
        bar.setClickable(true);
        bar.setFocusable(false);

        // Live pulsing beacon dot with expanding voice-reactive ripple ring
        BeaconDotView beacon = new BeaconDotView(ctx, d);
        int bSize = Math.round(22f * d);
        LinearLayout.LayoutParams bLp = new LinearLayout.LayoutParams(bSize, bSize);
        bLp.setMarginEnd(Math.round(4f * d));
        bar.addView(beacon, bLp);
        sBeaconRef = new WeakReference<>(beacon);

        // Subtle status label (Listening / Speaking / Paused) — 12dp margin from waveform
        TextView label = new TextView(ctx);
        label.setText("Listening");
        label.setTextSize(11.8f);
        label.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        label.setSingleLine(true);
        label.setIncludeFontPadding(false);
        label.setLetterSpacing(0.01f);
        label.setMinWidth(Math.round(54f * d));
        LinearLayout.LayoutParams labelLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        labelLp.setMarginEnd(Math.round(12f * d));
        bar.addView(label, labelLp);
        sStatusRef = new WeakReference<>(label);

        // Fluid dual-layer aurora ribbon + centered symmetric bars (6dp top/bottom padding)
        FluidVoiceWaveView wave = new FluidVoiceWaveView(ctx, d);
        int wavePadV = Math.round(6f * d);
        wave.setPadding(0, wavePadV, 0, wavePadV);
        LinearLayout.LayoutParams waveLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f);
        bar.addView(wave, waveLp);
        sWaveRef = new WeakReference<>(wave);

        View.OnClickListener togglePause = v -> {
            v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
            if (!sPaused) {
                sPausedByUser = true;
                sPaused = true;
                FluidVoiceWaveView w = sWaveRef != null ? sWaveRef.get() : null;
                if (w != null) w.setPaused(true);
                BeaconDotView b = sBeaconRef != null ? sBeaconRef.get() : null;
                if (b != null) b.update(0f, false, true);
                TextView st = sStatusRef != null ? sStatusRef.get() : null;
                if (st != null) {
                    st.setText("Paused");
                    st.setTextColor(sSecondaryTextColor);
                }
                stopActiveVoiceSession();
            } else {
                sPausedByUser = false;
                sPaused = false;
                ViewGroup host = sActiveHostRef != null ? sActiveHostRef.get() : null;
                View root = ZBoardKeyboardRuntime.getActiveInputView();
                if (root == null) root = host != null ? host.getRootView() : v.getRootView();
                ViewGroup strip = sActiveStripRef != null ? sActiveStripRef.get() : null;
                if (strip != null) restoreStripContents(strip);
                LinearLayout ov = sOverlayRef != null ? sOverlayRef.get() : null;
                if (ov != null) ov.setVisibility(View.INVISIBLE);
                ZBoardRamblerRuntime.tapMicOnly(v.getContext(), root, true);
            }
        };
        wave.setOnClickListener(togglePause);
        label.setOnClickListener(togglePause);
        beacon.setOnClickListener(togglePause);

        // Signature frosted-glass circular close button — 12dp margin from waveform
        TextView closeBtn = new TextView(ctx);
        closeBtn.setText("\u2715");
        closeBtn.setGravity(Gravity.CENTER);
        closeBtn.setTextSize(12f);
        int cbSize = Math.round(26f * d);
        LinearLayout.LayoutParams closeLp = new LinearLayout.LayoutParams(cbSize, cbSize);
        closeLp.setMarginStart(Math.round(12f * d));
        closeBtn.setOnClickListener(v -> {
            v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
            boolean wasActive = sVoiceActive && !sPaused;
            sPausedByUser = false;
            hide();
            if (wasActive) {
                stopActiveVoiceSession();
            }
        });
        bar.addView(closeBtn, closeLp);
        sCloseRef = new WeakReference<>(closeBtn);

        return bar;
    }

    private static void positionOverStrip(View overlay, ViewGroup strip, ViewGroup host, int marginH, int insetTop) {
        if (host == strip) {
            overlay.setTranslationX(0f);
            overlay.setTranslationY(insetTop);
            return;
        }
        int[] stripLoc = new int[2];
        int[] hostLoc = new int[2];
        strip.getLocationInWindow(stripLoc);
        host.getLocationInWindow(hostLoc);
        // Always stay horizontally centered inside host (actual screen/panel width) with equal margins.
        overlay.setTranslationX(0f);
        int targetY = (stripLoc[1] - hostLoc[1]) + insetTop;
        overlay.setTranslationY(Math.max(0, targetY));
    }

    private static void hideStripContents(ViewGroup strip, View overlay) {
        for (int i = 0, n = strip.getChildCount(); i < n; i++) {
            View child = strip.getChildAt(i);
            if (child == overlay || OVERLAY_TAG.equals(child.getTag())) continue;
            if (child.getVisibility() == View.VISIBLE) {
                child.setTag(HIDE_MARKER_KEY, Boolean.TRUE);
                child.setVisibility(View.INVISIBLE);
            }
        }
    }

    private static void restoreStripContents(ViewGroup strip) {
        for (int i = 0, n = strip.getChildCount(); i < n; i++) {
            View child = strip.getChildAt(i);
            if (Boolean.TRUE.equals(child.getTag(HIDE_MARKER_KEY))) {
                child.setTag(HIDE_MARKER_KEY, null);
                child.setVisibility(View.VISIBLE);
            }
        }
    }

    private static ViewGroup findHeaderStrip(View fallbackRoot) {
        View hdr = ZBoardKeyboardRuntime.getActiveHeaderArea();
        if (hdr instanceof ViewGroup vg && vg.isAttachedToWindow()) {
            return vg;
        }
        if (fallbackRoot != null) {
            return findByHeaderTag(fallbackRoot);
        }
        return null;
    }

    private static ViewGroup findByHeaderTag(View v) {
        if (v == null || v.getVisibility() != View.VISIBLE) return null;
        Object rawTag = v.getTag();
        if (rawTag instanceof String tag && tag.contains(".keyboard-header-area")
                && v instanceof ViewGroup vg && v.getHeight() > 0 && v.getHeight() < 480) {
            return vg;
        }
        if (v instanceof ViewGroup vg) {
            for (int i = 0, c = vg.getChildCount(); i < c; i++) {
                ViewGroup found = findByHeaderTag(vg.getChildAt(i));
                if (found != null) return found;
            }
        }
        return null;
    }

    private static ViewGroup findSafeOverlayHost(ViewGroup strip) {
        View cur = strip;
        while (cur != null) {
            if (cur instanceof FrameLayout || cur instanceof android.widget.RelativeLayout) {
                String cls = cur.getClass().getName();
                if (!cls.contains("RecyclerView") && !(cur instanceof android.widget.AdapterView)) {
                    return (ViewGroup) cur;
                }
            }
            if (!(cur.getParent() instanceof View)) break;
            cur = (View) cur.getParent();
        }
        String stripCls = strip.getClass().getName();
        if (!stripCls.contains("RecyclerView") && !(strip instanceof android.widget.AdapterView)) {
            return strip;
        }
        return null;
    }

    private static int blendColor(int c1, int c2, float ratio, int alpha) {
        float inv = 1f - ratio;
        int r = Math.round(Color.red(c1) * inv + Color.red(c2) * ratio);
        int g = Math.round(Color.green(c1) * inv + Color.green(c2) * ratio);
        int b = Math.round(Color.blue(c1) * inv + Color.blue(c2) * ratio);
        return Color.argb(alpha, Math.max(0, Math.min(255, r)),
                Math.max(0, Math.min(255, g)), Math.max(0, Math.min(255, b)));
    }

    // -------------------------------------------------------------------------
    // Z-Board frosted capsule background with luminous top bevel & live rim glow
    // -------------------------------------------------------------------------
    private static final class GlassPillDrawable extends android.graphics.drawable.Drawable {
        private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint rimPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint specularPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF rect = new RectF();
        private final int baseFill;
        private final int accentColor;
        private final boolean dark;
        private final float density;
        private float energy;
        private boolean speaking;
        private int lastW = -1;

        GlassPillDrawable(int baseFill, int accentColor, boolean dark, float density) {
            this.baseFill = baseFill;
            this.accentColor = accentColor | 0xFF000000;
            this.dark = dark;
            this.density = density;
            fillPaint.setStyle(Paint.Style.FILL);
            fillPaint.setColor(baseFill);
            rimPaint.setStyle(Paint.Style.STROKE);
            specularPaint.setStyle(Paint.Style.STROKE);
            specularPaint.setStrokeWidth(Math.max(1f, 0.9f * density));
        }

        void setEnergy(float energy, boolean speaking) {
            if (Math.abs(this.energy - energy) > 0.015f || this.speaking != speaking) {
                this.energy = energy;
                this.speaking = speaking;
                invalidateSelf();
            }
        }

        @Override
        public void draw(Canvas canvas) {
            android.graphics.Rect b = getBounds();
            int w = b.width();
            int h = b.height();
            if (w <= 0 || h <= 0) return;

            float stroke = (speaking ? 1.2f : 0.9f) * density;
            float inset = stroke * 0.5f;
            rect.set(b.left + inset, b.top + inset, b.right - inset, b.bottom - inset);
            float radius = h * 0.5f;

            // Frosted capsule base
            fillPaint.setColor(baseFill);
            canvas.drawRoundRect(rect, radius, radius, fillPaint);

            // Top luminous specular bevel highlight (matching Z-Board keycap contour)
            if (lastW != w) {
                lastW = w;
                int edgeSpec = Color.argb(0, 255, 255, 255);
                int midSpec = dark ? Color.argb(72, 255, 255, 255) : Color.argb(190, 255, 255, 255);
                specularPaint.setShader(new LinearGradient(
                        rect.left, rect.top, rect.right, rect.top,
                        new int[]{edgeSpec, midSpec, edgeSpec},
                        new float[]{0.08f, 0.5f, 0.92f},
                        Shader.TileMode.CLAMP));
            }
            canvas.drawLine(rect.left + radius * 0.85f, rect.top + density * 0.6f,
                    rect.right - radius * 0.85f, rect.top + density * 0.6f, specularPaint);

            // Outer contour hairline (illuminates cleanly in Monet accent when speaking)
            rimPaint.setStrokeWidth(stroke);
            if (speaking && energy > 0.05f) {
                int rimA = Math.round(62 + energy * 125f);
                rimPaint.setColor(Color.argb(rimA,
                        Color.red(accentColor), Color.green(accentColor), Color.blue(accentColor)));
            } else {
                rimPaint.setColor(dark ? Color.argb(44, 255, 255, 255) : Color.argb(34, 20, 24, 34));
            }
            canvas.drawRoundRect(rect, radius, radius, rimPaint);
        }

        @Override
        public void setAlpha(int alpha) {
            fillPaint.setAlpha(alpha);
        }

        @Override
        public void setColorFilter(android.graphics.ColorFilter colorFilter) {
            fillPaint.setColorFilter(colorFilter);
        }

        @Override
        public int getOpacity() {
            return android.graphics.PixelFormat.TRANSLUCENT;
        }
    }

    // -------------------------------------------------------------------------
    // Live voice-reactive beacon dot with concentric breathing ripple halo
    // -------------------------------------------------------------------------
    private static final class BeaconDotView extends View {
        private final Paint dotPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint haloPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final float density;
        private int accentColor = 0xFF3B82F6;
        private boolean dark = true;
        private float energy;
        private boolean speaking;
        private boolean paused;

        BeaconDotView(Context ctx, float density) {
            super(ctx);
            this.density = density;
            haloPaint.setStyle(Paint.Style.FILL);
            dotPaint.setStyle(Paint.Style.FILL);
        }

        void configure(int accentColor, boolean dark) {
            this.accentColor = accentColor | 0xFF000000;
            this.dark = dark;
            invalidate();
        }

        void update(float energy, boolean speaking, boolean paused) {
            if (Math.abs(this.energy - energy) > 0.01f
                    || this.speaking != speaking || this.paused != paused) {
                this.energy = energy;
                this.speaking = speaking;
                this.paused = paused;
                invalidate();
            }
        }

        @Override
        protected void onDraw(Canvas canvas) {
            float cx = getWidth() * 0.5f;
            float cy = getHeight() * 0.5f;
            if (cx <= 0f || cy <= 0f) return;

            if (paused) {
                dotPaint.setColor(dark ? 0x66FFFFFF : 0x55000000);
                canvas.drawCircle(cx, cy, 3.2f * density, dotPaint);
                return;
            }

            // Concentric soft accent halo strictly scaled by real speech amplitude
            float haloR = (4.8f + energy * 5.2f) * density;
            int haloA = Math.round(32 + energy * 95f);
            haloPaint.setColor(Color.argb(haloA,
                    Color.red(accentColor), Color.green(accentColor), Color.blue(accentColor)));
            canvas.drawCircle(cx, cy, Math.min(cx - 0.5f, haloR), haloPaint);

            // Vivid glowing core dot
            float dotR = (3.4f + energy * 1.15f) * density;
            int coreColor = speaking
                    ? blendColor(accentColor, 0xFFFFFFFF, 0.25f + energy * 0.2f, 255)
                    : Color.argb(210, Color.red(accentColor), Color.green(accentColor), Color.blue(accentColor));
            dotPaint.setColor(coreColor);
            canvas.drawCircle(cx, cy, dotR, dotPaint);
        }
    }

    // -------------------------------------------------------------------------
    // Fluid dual-layer aurora ribbon wave + delicate precision center micro-bars
    // -------------------------------------------------------------------------
    private static final class FluidVoiceWaveView extends View {
        private static final int SAMPLES = 48;
        private static final int BAR_COUNT = 21;
        private static final int HALF_BARS = BAR_COUNT / 2;

        private final Path clipPath = new Path();
        private final Path rearPath = new Path();
        private final Path midPath = new Path();
        private final Path frontPath = new Path();
        private final RectF clipRect = new RectF();
        private int clipW = -1;
        private int clipH = -1;
        private final Paint auraPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint rearPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint midPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint frontPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint crestPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint barPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint idleBarPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF rect = new RectF();
        private final float[] barLevels = new float[HALF_BARS + 1];
        private final float[] waveHistory = new float[HALF_BARS + 1];
        private final float density;

        private int accentColor = 0xFF3B82F6;
        private int secondaryTextColor = 0x99FFFFFF;
        private boolean dark = true;
        private boolean paused;
        private boolean running;
        private float smoothedLevel;
        private float peakHold;
        private float phase;
        private long lastFrameNs;
        private int historyTick;
        private int shaderW = -1;

        private final Runnable frameRunnable = new Runnable() {
            @Override
            public void run() {
                if (!running || paused || !sShowing || !isAttachedToWindow()) {
                    running = false;
                    return;
                }
                long nowNs = System.nanoTime();
                float dt = lastFrameNs == 0L ? 0.033f
                        : Math.max(0.016f, Math.min(0.066f, (nowNs - lastFrameNs) / 1_000_000_000f));
                lastFrameNs = nowNs;
                step(dt);
                invalidate();
                // Throttle UI updates to ~30fps to cut battery drain dramatically vs 120fps vsync
                postDelayed(this, WAVE_FRAME_INTERVAL_MS);
            }
        };

        FluidVoiceWaveView(Context ctx, float density) {
            super(ctx);
            this.density = density;
            crestPaint.setStyle(Paint.Style.STROKE);
            crestPaint.setStrokeCap(Paint.Cap.ROUND);
            crestPaint.setStrokeWidth(Math.max(1.1f, 1.05f * density));
        }

        void configure(ZBoardPalette palette) {
            if (this.accentColor != palette.enterAccent
                    || this.secondaryTextColor != palette.secondaryText
                    || this.dark != palette.dark) {
                this.accentColor = palette.enterAccent | 0xFF000000;
                this.secondaryTextColor = palette.secondaryText;
                this.dark = palette.dark;
                this.shaderW = -1;
                invalidate();
            }
        }

        void setPaused(boolean paused) {
            this.paused = paused;
            if (paused) {
                peakHold = 0f;
                stopLoop();
            } else if (sShowing) {
                startLoop();
            }
            invalidate();
        }

        void resetTrace() {
            Arrays.fill(barLevels, 0f);
            Arrays.fill(waveHistory, 0f);
            smoothedLevel = 0f;
            peakHold = 0f;
            phase = 0f;
            historyTick = 0;
            lastFrameNs = 0L;
        }

        void startLoop() {
            if (running || paused) return;
            running = true;
            lastFrameNs = 0L;
            removeCallbacks(frameRunnable);
            post(frameRunnable);
        }

        void stopLoop() {
            running = false;
            removeCallbacks(frameRunnable);
        }

        @Override
        protected void onDetachedFromWindow() {
            stopLoop();
            super.onDetachedFromWindow();
        }

        private void step(float dt) {
            long now = SystemClock.uptimeMillis();
            float rawTarget = (!paused && sVoiceActive && (now - sSpeechLevelMs < SPEECH_STALE_MS))
                    ? sSpeechNorm : 0f;
            if (rawTarget < 0.03f) rawTarget = 0f;

            // Instant syllable attack, silky organic decay
            float k = rawTarget > smoothedLevel ? 1f - (float) Math.exp(-26f * dt)
                    : 1f - (float) Math.exp(-8.5f * dt);
            smoothedLevel += (rawTarget - smoothedLevel) * k;
            if (smoothedLevel < 0.005f) smoothedLevel = 0f;

            if (smoothedLevel > peakHold) {
                peakHold = smoothedLevel;
            } else {
                peakHold = Math.max(0f, peakHold - dt * 1.15f);
            }

            // Phase glides slowly when listening, accelerates fluidly while speaking
            if (!paused) {
                phase += dt * (2.6f + smoothedLevel * 6.8f);
            }

            // Propagate real speech envelope outward from center for organic trailing ripples
            historyTick++;
            if (historyTick >= 2) {
                historyTick = 0;
                for (int i = HALF_BARS; i >= 1; i--) {
                    waveHistory[i] = waveHistory[i - 1] * 0.90f;
                }
                waveHistory[0] = smoothedLevel;
            } else {
                waveHistory[0] = Math.max(waveHistory[0] * 0.88f, smoothedLevel);
            }

            for (int i = 0; i <= HALF_BARS; i++) {
                float goal = paused ? 0f : waveHistory[i];
                float bk = goal > barLevels[i] ? 0.56f : 0.22f;
                barLevels[i] += (goal - barLevels[i]) * bk;
                if (barLevels[i] < 0.004f) barLevels[i] = 0f;
            }

            boolean speaking = !paused && sVoiceActive
                    && (sRecognizing || smoothedLevel > 0.07f || peakHold > 0.14f);
            updateLiveReactiveChrome(smoothedLevel, speaking);
        }

        private void ensureShaders(int w) {
            if (shaderW == w) return;
            shaderW = w;
            int core = accentColor | 0xFF000000;
            int violet = blendColor(core, 0xFF8B5CF6, 0.58f, 255);
            int cyan = blendColor(core, 0xFF22D3EE, 0.55f, 255);
            int peak = dark ? 0xFFFFFFFF : blendColor(core, 0xFF111827, 0.15f, 255);

            // Rear wide ribbon (soft cyan -> violet fade)
            rearPaint.setShader(new LinearGradient(0f, 0f, w, 0f,
                    new int[]{withAlpha(cyan, 0), withAlpha(cyan, dark ? 64 : 46),
                            withAlpha(violet, dark ? 74 : 52), withAlpha(cyan, dark ? 64 : 46), withAlpha(cyan, 0)},
                    new float[]{0f, 0.22f, 0.5f, 0.78f, 1f}, Shader.TileMode.CLAMP));

            // Mid ribbon (violet -> Monet accent)
            midPaint.setShader(new LinearGradient(0f, 0f, w, 0f,
                    new int[]{withAlpha(violet, 0), withAlpha(violet, dark ? 86 : 62),
                            withAlpha(core, dark ? 110 : 80), withAlpha(violet, dark ? 86 : 62), withAlpha(violet, 0)},
                    new float[]{0f, 0.24f, 0.5f, 0.76f, 1f}, Shader.TileMode.CLAMP));

            // Front ribbon (crisp Monet accent -> luminous center white)
            frontPaint.setShader(new LinearGradient(0f, 0f, w, 0f,
                    new int[]{withAlpha(core, 0), withAlpha(core, dark ? 130 : 96),
                            withAlpha(peak, dark ? 155 : 108), withAlpha(core, dark ? 130 : 96), withAlpha(core, 0)},
                    new float[]{0f, 0.26f, 0.5f, 0.74f, 1f}, Shader.TileMode.CLAMP));

            // Hairline glowing center thread
            crestPaint.setShader(new LinearGradient(0f, 0f, w, 0f,
                    new int[]{withAlpha(core, 0), withAlpha(cyan, dark ? 155 : 110),
                            withAlpha(peak, dark ? 235 : 185), withAlpha(violet, dark ? 155 : 110), withAlpha(core, 0)},
                    new float[]{0.02f, 0.25f, 0.5f, 0.75f, 0.98f}, Shader.TileMode.CLAMP));

            // Crisp micro-bars nested in the ribbon core
            barPaint.setShader(new LinearGradient(0f, 0f, w, 0f,
                    new int[]{withAlpha(core, 120), withAlpha(core, 225),
                            withAlpha(peak, dark ? 245 : 225), withAlpha(violet, 225), withAlpha(violet, 120)},
                    new float[]{0f, 0.26f, 0.5f, 0.74f, 1f}, Shader.TileMode.CLAMP));

            idleBarPaint.setColor(withAlpha(secondaryTextColor, dark ? 76 : 64));
        }

        private void buildSymmetricWave(Path out, int w, float centerY, float maxAmp,
                                        float energy, float freq, float speedOffset,
                                        float envPow, float idleFloor) {
            out.reset();
            // Upper edge (left -> right)
            out.moveTo(0f, centerY);
            for (int i = 0; i <= SAMPLES; i++) {
                float u = (float) i / SAMPLES;
                float x = u * w;
                float env = (float) Math.pow(Math.sin(u * Math.PI), envPow);
                float h1 = (float) Math.sin(u * Math.PI * freq + phase + speedOffset);
                float h2 = (float) Math.cos(u * Math.PI * (freq * 1.65f) - phase * 0.78f + speedOffset);
                float organic = 0.56f + 0.44f * Math.abs(h1 * 0.68f + h2 * 0.32f);
                float amp = (idleFloor + energy * maxAmp * organic) * env;
                out.lineTo(x, centerY - amp);
            }
            // Lower mirror edge (right -> left)
            for (int i = SAMPLES; i >= 0; i--) {
                float u = (float) i / SAMPLES;
                float x = u * w;
                float env = (float) Math.pow(Math.sin(u * Math.PI), envPow);
                float h1 = (float) Math.sin(u * Math.PI * freq + phase + speedOffset);
                float h2 = (float) Math.cos(u * Math.PI * (freq * 1.65f) - phase * 0.78f + speedOffset);
                float organic = 0.56f + 0.44f * Math.abs(h1 * 0.68f + h2 * 0.32f);
                float amp = (idleFloor + energy * maxAmp * organic) * env;
                out.lineTo(x, centerY + amp);
            }
            out.close();
        }

        @Override
        protected void onDraw(Canvas canvas) {
            int w = getWidth();
            int h = getHeight();
            if (w <= 0 || h <= 0) return;
            ensureShaders(w);

            int padT = getPaddingTop();
            int padB = getPaddingBottom();
            int innerH = Math.max(Math.round(8f * density), h - padT - padB);
            float centerY = padT + innerH * 0.5f;
            // Strict vertical bounds: max bar height ~24dp–28dp inside 36dp–40dp pill with 6dp padding
            float maxFullBarH = Math.max(Math.round(24f * density), Math.min(Math.round(28f * density), innerH));
            float maxAmp = maxFullBarH * 0.5f;
            float e = paused ? 0f : smoothedLevel;

            // Clip glow & waves cleanly to rounded pill bounds so nothing bleeds outside
            if (clipW != w || clipH != h) {
                clipW = w;
                clipH = h;
                clipPath.reset();
                clipRect.set(0f, 0f, w, h);
                clipPath.addRoundRect(clipRect, h * 0.5f, h * 0.5f, Path.Direction.CW);
            }
            int saved = canvas.save();
            canvas.clipPath(clipPath);

            try {
                // 1. Ambient glow bed strictly proportional to real voice amplitude
                if (e > 0.03f) {
                    int a = Math.round(e * (dark ? 44f : 28f));
                    auraPaint.setColor(withAlpha(accentColor, a));
                    float hw = w * (0.20f + e * 0.26f);
                    float hh = Math.min(maxAmp, (4f + e * 10f) * density);
                    rect.set(w * 0.5f - hw, centerY - hh, w * 0.5f + hw, centerY + hh);
                    canvas.drawRoundRect(rect, hh, hh, auraPaint);
                }

                // 2. Three layered smooth harmonic aurora ribbons (flatten cleanly when silent!)
                float idle = paused ? 0.4f * density : (0.75f + 0.25f * (float) Math.sin(phase * 0.85f)) * density;
                buildSymmetricWave(rearPath, w, centerY, maxAmp * 0.92f, e, 3.2f, 0.0f, 1.45f, idle * 0.55f);
                canvas.drawPath(rearPath, rearPaint);

                buildSymmetricWave(midPath, w, centerY, maxAmp * 0.76f, e, 4.4f, 1.35f, 1.65f, idle * 0.75f);
                canvas.drawPath(midPath, midPaint);

                buildSymmetricWave(frontPath, w, centerY, maxAmp * 0.58f, e, 5.6f, 2.75f, 1.90f, idle * 0.40f);
                canvas.drawPath(frontPath, frontPaint);

                // 3. Serene center luminous thread
                float lineAlpha = paused ? 0.20f : (0.42f + e * 0.58f);
                crestPaint.setAlpha(Math.round(lineAlpha * 255));
                canvas.drawLine(w * 0.04f, centerY, w * 0.96f, centerY, crestPaint);

                // 4. Precision symmetric bars: 2.5dp width, 2.5dp gap, 4dp min idle, 24–28dp max, rounded caps
                float barW = 2.5f * density;
                float gap = 2.5f * density;
                float pitch = barW + gap;
                int maxBarsThatFit = Math.max(5, (int) Math.floor((w + gap) / pitch));
                if ((maxBarsThatFit & 1) == 0) maxBarsThatFit--; // odd count so peak centers symmetrically!
                int count = Math.min(BAR_COUNT, maxBarsThatFit);
                int half = count / 2;
                float totalBarsW = count * barW + (count - 1) * gap;
                float startX = (w - totalBarsW) * 0.5f;
                float corner = barW * 0.5f;
                float minAmp = 2.0f * density; // 4dp total idle bar height
                float barMaxAmp = maxAmp;

                for (int i = 0; i < count; i++) {
                    int dist = Math.abs(i - half);
                    float normDist = half > 0 ? (float) dist / half : 0f;
                    float env = 1f - normDist * normDist * 0.68f;
                    int histIdx = Math.min(HALF_BARS, dist);
                    float ampNorm = barLevels[histIdx] * env;
                    float amp = minAmp + (barMaxAmp - minAmp) * ampNorm;
                    float left = startX + i * pitch;
                    rect.set(left, centerY - amp, left + barW, centerY + amp);
                    canvas.drawRoundRect(rect, corner, corner,
                            (ampNorm > 0.03f && !paused) ? barPaint : idleBarPaint);
                }
            } finally {
                canvas.restoreToCount(saved);
            }
        }

        private static int withAlpha(int color, int alpha) {
            return Color.argb(Math.max(0, Math.min(255, alpha)),
                    Color.red(color), Color.green(color), Color.blue(color));
        }
    }
}
