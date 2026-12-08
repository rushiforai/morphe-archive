package app.patchlab.music.aidj;

import android.app.Activity;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Handler;
import android.os.Looper;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.lang.ref.WeakReference;

/**
 * Compact, draggable studio DJ capsule attached to MusicActivity's root FrameLayout.
 * - Deep obsidian dark gradient with turquoise active accent (#1DE9B6), min 48 dp touch target.
 * - Signature DJ medallion logo (vinyl + headphones + 3-bar equalizer) that animates subtly
 *   ONLY during real voice intervention or real track transition.
 * - Labels: "DJ" (inactive), "DJ · En vivo" (active session), "DJ · Pausado" (paused session).
 * - Tap opens DjConsoleSheet ("Mezclador DJ"); Long-press opens DjSettingsDialog ("Ajustes").
 * - Full TalkBack accessibility labels.
 */
public final class DjUiController {

    private static final String PILL_TAG = "patchlab_ai_dj_floating_pill_v3";
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    private static final int BORDER_IDLE = 0xFF2D394A;
    private static final int ACCENT_TURQUOISE = DjBrandViews.TURQUOISE;
    private static final int ACCENT_PAUSED = DjBrandViews.AMBER_PAUSED;
    private static final int TEXT_LIGHT = DjBrandViews.TEXT_LIGHT;
    private static final int TEXT_MUTED = DjBrandViews.TEXT_SLATE;

    private static WeakReference<LinearLayout> pillRef = new WeakReference<>(null);
    private static WeakReference<TextView> labelRef = new WeakReference<>(null);
    private static WeakReference<DjBrandViews.DjSignatureLogoView> logoRef = new WeakReference<>(null);
    private static WeakReference<Activity> activityRef = new WeakReference<>(null);

    private DjUiController() {}

    public static void attachFloatingPill(final Activity activity) {
        if (activity == null || activity.isFinishing()) return;
        activityRef = new WeakReference<>(activity);
        MAIN.postDelayed(() -> installOnActivity(activity), 300L);
    }

    private static void installOnActivity(final Activity activity) {
        try {
            if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
            View contentView = activity.findViewById(android.R.id.content);
            if (!(contentView instanceof FrameLayout)) return;
            final FrameLayout root = (FrameLayout) contentView;

            View existing = root.findViewWithTag(PILL_TAG);
            if (existing instanceof LinearLayout) {
                pillRef = new WeakReference<>((LinearLayout) existing);
                stylePill((LinearLayout) existing);
                existing.bringToFront();
                return;
            }

            final float dp = activity.getResources().getDisplayMetrics().density;
            final int touchSlop = ViewConfiguration.get(activity).getScaledTouchSlop();
            final int minTouchPx = (int) Math.ceil(48f * dp);

            final LinearLayout pill = new LinearLayout(activity);
            pill.setTag(PILL_TAG);
            pill.setOrientation(LinearLayout.HORIZONTAL);
            pill.setGravity(Gravity.CENTER_VERTICAL);
            pill.setMinimumHeight(minTouchPx);
            pill.setMinimumWidth(minTouchPx);
            pill.setPadding((int) (10 * dp), (int) (8 * dp), (int) (14 * dp), (int) (8 * dp));
            pill.setElevation(20f * dp);
            pill.setClickable(true);
            pill.setFocusable(true);
            pill.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_YES);

            final DjBrandViews.DjSignatureLogoView logo = new DjBrandViews.DjSignatureLogoView(activity);
            int logoPx = (int) (26 * dp);
            LinearLayout.LayoutParams logoLp = new LinearLayout.LayoutParams(logoPx, logoPx);
            logoLp.rightMargin = (int) (7 * dp);
            logo.setLayoutParams(logoLp);
            logo.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            pill.addView(logo);

            final TextView label = new TextView(activity);
            label.setText("DJ");
            label.setTypeface(Typeface.DEFAULT_BOLD);
            label.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
            label.setTextColor(TEXT_LIGHT);
            label.setSingleLine(true);
            label.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            pill.addView(label);

            FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
            );
            int savedX = DjSettings.getPillPosX();
            int savedY = DjSettings.getPillPosY();
            if (savedX >= 0 && savedY >= 0) {
                lp.gravity = Gravity.TOP | Gravity.START;
                lp.leftMargin = savedX;
                lp.topMargin = savedY;
            } else {
                lp.gravity = Gravity.TOP | Gravity.END;
                lp.topMargin = (int) (104 * dp);
                lp.rightMargin = (int) (12 * dp);
            }
            pill.setLayoutParams(lp);

            pill.setOnClickListener(v -> DjConsoleSheet.show(activity));
            pill.setOnLongClickListener(v -> {
                DjSettingsDialog.show(activity);
                return true;
            });

            pill.setOnTouchListener(new View.OnTouchListener() {
                private float downRawX, downRawY;
                private int startLeft, startTop;
                private boolean dragging;
                private boolean longPressFired;
                private final Runnable longPressRunnable = () -> {
                    if (!dragging) {
                        longPressFired = true;
                        DjSettingsDialog.show(activity);
                    }
                };

                @Override
                public boolean onTouch(View v, MotionEvent ev) {
                    switch (ev.getActionMasked()) {
                        case MotionEvent.ACTION_DOWN:
                            downRawX = ev.getRawX();
                            downRawY = ev.getRawY();
                            startLeft = v.getLeft();
                            startTop = v.getTop();
                            dragging = false;
                            longPressFired = false;
                            MAIN.postDelayed(longPressRunnable, 550L);
                            return true;

                        case MotionEvent.ACTION_MOVE:
                            float dx = ev.getRawX() - downRawX;
                            float dy = ev.getRawY() - downRawY;
                            if (!dragging && (Math.abs(dx) > touchSlop || Math.abs(dy) > touchSlop)) {
                                dragging = true;
                                MAIN.removeCallbacks(longPressRunnable);
                            }
                            if (dragging) {
                                int maxX = Math.max(0, root.getWidth() - v.getWidth() - (int) (6 * dp));
                                int maxY = Math.max(0, root.getHeight() - v.getHeight() - (int) (24 * dp));
                                int newX = Math.max((int) (6 * dp), Math.min(maxX, (int) (startLeft + dx)));
                                int newY = Math.max((int) (36 * dp), Math.min(maxY, (int) (startTop + dy)));
                                FrameLayout.LayoutParams cur = (FrameLayout.LayoutParams) v.getLayoutParams();
                                cur.gravity = Gravity.TOP | Gravity.START;
                                cur.leftMargin = newX;
                                cur.topMargin = newY;
                                cur.rightMargin = 0;
                                cur.bottomMargin = 0;
                                v.setLayoutParams(cur);
                            }
                            return true;

                        case MotionEvent.ACTION_UP:
                            MAIN.removeCallbacks(longPressRunnable);
                            if (dragging) {
                                FrameLayout.LayoutParams cur = (FrameLayout.LayoutParams) v.getLayoutParams();
                                DjSettings.setPillPosX(cur.leftMargin);
                                DjSettings.setPillPosY(cur.topMargin);
                            } else if (!longPressFired) {
                                v.performClick();
                            }
                            return true;

                        case MotionEvent.ACTION_CANCEL:
                            MAIN.removeCallbacks(longPressRunnable);
                            return true;
                    }
                    return false;
                }
            });

            root.addView(pill);
            pill.bringToFront();
            pillRef = new WeakReference<>(pill);
            labelRef = new WeakReference<>(label);
            logoRef = new WeakReference<>(logo);
            stylePill(pill);
            DjDiagnostics.logEvent("Cápsula DJ visible sobre el reproductor");
        } catch (Throwable ignored) {}
    }

    /** Kept for backward bytecode compatibility. */
    public static void attachNearPlayerToggle(final View toggleView) {
        if (toggleView != null && toggleView.getContext() instanceof Activity) {
            attachFloatingPill((Activity) toggleView.getContext());
        } else {
            refreshIndicator();
        }
    }

    public static void refreshIndicator() {
        MAIN.post(() -> {
            LinearLayout pill = pillRef.get();
            if (pill != null) {
                stylePill(pill);
                pill.bringToFront();
            } else {
                Activity a = activityRef.get();
                if (a != null && !a.isFinishing()) {
                    installOnActivity(a);
                }
            }
        });
    }

    private static void stylePill(LinearLayout pill) {
        if (!DjSettings.isShowPlayerButton()) {
            pill.setVisibility(View.GONE);
            return;
        }
        pill.setVisibility(View.VISIBLE);

        DjCore core = DjCore.get();
        DjOrchestrator orch = core.getOrchestrator();
        DjOrchestrator.SessionStatus status = orch != null
                ? orch.getSessionStatus()
                : DjOrchestrator.SessionStatus.INACTIVE;
        boolean speakingOrDucking = core.getStateMachine().isSpeakingOrDucking()
                || core.getAudioMixer().isDucking();
        boolean transitioning = orch != null && orch.isTransitioningTrack();
        boolean animateLogo = speakingOrDucking || transitioning;

        float dp = pill.getResources().getDisplayMetrics().density;

        String pillText;
        int strokeColor;
        int logoAccent;
        String stateDesc;
        int[] gradColors;

        if (status == DjOrchestrator.SessionStatus.PAUSED) {
            gradColors = new int[] { 0xF2151820, 0xF50B0E14 };
            strokeColor = ACCENT_PAUSED;
            logoAccent = ACCENT_PAUSED;
            pillText = "DJ · Pausado";
            stateDesc = "En pausa";
        } else if (status == DjOrchestrator.SessionStatus.LIVE
                || status == DjOrchestrator.SessionStatus.SPEAKING
                || status == DjOrchestrator.SessionStatus.PREPARING) {
            gradColors = speakingOrDucking
                    ? new int[] { 0xF50F2B2A, 0xF50A1219 }
                    : new int[] { 0xF2111822, 0xF50A0E14 };
            strokeColor = ACCENT_TURQUOISE;
            logoAccent = ACCENT_TURQUOISE;
            pillText = "DJ · En vivo";
            stateDesc = status.labelEs;
        } else {
            gradColors = new int[] { 0xEB121720, 0xF00A0D12 };
            strokeColor = BORDER_IDLE;
            logoAccent = TEXT_MUTED;
            pillText = "DJ";
            stateDesc = status == DjOrchestrator.SessionStatus.ERROR ? "Error" : "Inactivo";
        }

        GradientDrawable bg = new GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT, gradColors);
        bg.setCornerRadius(25f * dp);
        bg.setStroke((int) Math.max(1.5f, 1.5f * dp), strokeColor);
        pill.setBackground(bg);

        TextView label = labelRef.get();
        if (label != null) {
            label.setText(pillText);
            label.setTextColor(TEXT_LIGHT);
        }
        DjBrandViews.DjSignatureLogoView logo = logoRef.get();
        if (logo != null) {
            logo.setAccentColor(logoAccent);
            logo.setLivePulse(animateLogo);
        }

        pill.setContentDescription(
                "Botón " + pillText + ", estado: " + stateDesc
                        + ". Toca para abrir el Mezclador DJ o mantén pulsado para abrir Ajustes."
        );
    }
}
