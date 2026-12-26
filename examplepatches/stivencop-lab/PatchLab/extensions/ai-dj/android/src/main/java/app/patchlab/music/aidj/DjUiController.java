package app.patchlab.music.aidj;

import android.app.Activity;
import android.graphics.Color;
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
import android.widget.Toast;

import java.lang.ref.WeakReference;

/**
 * Refined floating DJ pill over YouTube Music matching the HTML redesign:
 * - Translucent #0B1116 glass pill with Mint border (#10D9A0) and animated 3-bar equalizer
 * - Labels: "DJ · En vivo", "DJ · Hablando...", "DJ · En pausa", or "DJ"
 * - Short tap opens the redesigned DJ Panel (DjConsoleSheet)
 * - Long press (~500ms) triggers "Hablar ahora" (or opens Settings if disabled in General)
 * - Draggable with persisted position & 48dp accessible touch target
 */
public final class DjUiController {

    private static final String PILL_TAG = "patchlab_ai_dj_floating_pill_v4";
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    private static WeakReference<LinearLayout> pillRef = new WeakReference<>(null);
    private static WeakReference<TextView> statusLabelRef = new WeakReference<>(null);
    private static WeakReference<View> dotSepRef = new WeakReference<>(null);
    private static WeakReference<DjBrandViews.DjEqualizerBarsView> eqRef = new WeakReference<>(null);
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
            final int minTouchPx = (int) Math.ceil(44f * dp);

            final LinearLayout pill = new LinearLayout(activity);
            pill.setTag(PILL_TAG);
            pill.setOrientation(LinearLayout.HORIZONTAL);
            pill.setGravity(Gravity.CENTER_VERTICAL);
            pill.setMinimumHeight(minTouchPx);
            pill.setMinimumWidth(minTouchPx);
            pill.setPadding((int) (12 * dp), (int) (7 * dp), (int) (13 * dp), (int) (7 * dp));
            pill.setElevation(18f * dp);
            pill.setClickable(true);
            pill.setFocusable(true);
            pill.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_YES);

            // Crisp 3-bar equalizer (14dp x 14dp)
            final DjBrandViews.DjEqualizerBarsView eq = new DjBrandViews.DjEqualizerBarsView(activity);
            int eqPx = (int) (14 * dp);
            LinearLayout.LayoutParams eqLp = new LinearLayout.LayoutParams(eqPx, eqPx);
            eqLp.rightMargin = (int) (8 * dp);
            eq.setLayoutParams(eqLp);
            eq.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            pill.addView(eq);

            final TextView djTv = new TextView(activity);
            djTv.setText("DJ");
            djTv.setTypeface(Typeface.DEFAULT_BOLD);
            djTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
            djTv.setTextColor(Color.WHITE);
            djTv.setSingleLine(true);
            djTv.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            pill.addView(djTv);

            // Subtle dot separator (4dp)
            final View dotSep = new View(activity);
            int dotPx = (int) (3.5f * dp);
            LinearLayout.LayoutParams dotLp = new LinearLayout.LayoutParams(dotPx, dotPx);
            dotLp.leftMargin = (int) (6 * dp);
            dotLp.rightMargin = (int) (6 * dp);
            dotSep.setLayoutParams(dotLp);
            GradientDrawable dotBg = new GradientDrawable();
            dotBg.setShape(GradientDrawable.OVAL);
            dotBg.setColor(DjBrandViews.TEXT_SLATE);
            dotSep.setBackground(dotBg);
            pill.addView(dotSep);

            final TextView statusTv = new TextView(activity);
            statusTv.setText(DjI18n.t("En vivo", "Live"));
            statusTv.setTypeface(Typeface.DEFAULT_BOLD);
            statusTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
            statusTv.setTextColor(DjBrandViews.MINT);
            statusTv.setSingleLine(true);
            statusTv.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            pill.addView(statusTv);

            FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
            );
            int savedX = DjSettings.getPillPosX();
            int savedY = DjSettings.getPillPosY();
            if (savedX >= 0 && savedY >= 0) {
                lp.gravity = Gravity.TOP | Gravity.START;
                int screenW = activity.getResources().getDisplayMetrics().widthPixels;
                int screenH = activity.getResources().getDisplayMetrics().heightPixels;
                int maxSavedX = Math.max((int) (6 * dp), screenW - (int) (110 * dp));
                int maxSavedY = Math.max((int) (36 * dp), screenH - (int) (80 * dp));
                lp.leftMargin = Math.max((int) (6 * dp), Math.min(maxSavedX, savedX));
                lp.topMargin = Math.max((int) (36 * dp), Math.min(maxSavedY, savedY));
            } else {
                lp.gravity = Gravity.TOP | Gravity.END;
                lp.topMargin = (int) (112 * dp);
                lp.rightMargin = (int) (16 * dp);
            }
            pill.setLayoutParams(lp);

            pill.setOnClickListener(v -> DjConsoleSheet.show(activity));
            pill.setOnLongClickListener(v -> {
                handleLongPress(activity);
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
                        handleLongPress(activity);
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
                            MAIN.postDelayed(longPressRunnable, 500L);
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
            statusLabelRef = new WeakReference<>(statusTv);
            dotSepRef = new WeakReference<>(dotSep);
            eqRef = new WeakReference<>(eq);
            stylePill(pill);
            DjDiagnostics.logEvent(DjI18n.t("Píldora DJ flotante lista sobre el reproductor", "Floating DJ pill ready over player"));
        } catch (Throwable ignored) {}
    }

    private static void handleLongPress(Activity activity) {
        DjCore core = DjCore.get();
        if (core.getStateMachine().isSpeakingOrDucking() || core.getAudioMixer().isDucking()) {
            DjOrchestrator orch = core.getOrchestrator();
            if (orch != null) orch.cancelSpeechNow();
            Toast.makeText(activity, DjI18n.t("Voz del DJ detenida · música al 100%", "DJ voice stopped · music at 100%"), Toast.LENGTH_SHORT).show();
            return;
        }
        if (DjSettings.isLongPressSpeakEnabled()) {
            Toast.makeText(activity, DjI18n.t("DJ hablando sobre la pista…", "DJ speaking over track…"), Toast.LENGTH_SHORT).show();
            core.triggerDjNowAsync((ok, msg) -> MAIN.post(() -> {
                if (!ok && msg != null && !msg.isEmpty()) {
                    Toast.makeText(activity, msg, Toast.LENGTH_SHORT).show();
                }
            }));
        } else {
            DjSettingsDialog.show(activity);
        }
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
        boolean speaking = core.getStateMachine().isSpeakingOrDucking()
                || core.getAudioMixer().isDucking()
                || status == DjOrchestrator.SessionStatus.SPEAKING;
        boolean live = status == DjOrchestrator.SessionStatus.LIVE
                || status == DjOrchestrator.SessionStatus.PREPARING
                || (DjSettings.isEnabled() && status != DjOrchestrator.SessionStatus.PAUSED);

        float dp = pill.getResources().getDisplayMetrics().density;

        int bgColor;
        int strokeColor;
        int statusColor;
        int eqMode;
        int eqColor;
        String statusStr;

        if (speaking) {
            bgColor = 0xE60B1116;
            strokeColor = DjBrandViews.MINT;
            statusColor = DjBrandViews.MINT;
            eqColor = DjBrandViews.MINT;
            eqMode = DjBrandViews.DjEqualizerBarsView.MODE_SPEAKING;
            statusStr = DjI18n.t("Hablando…", "Speaking…");
        } else if (status == DjOrchestrator.SessionStatus.PAUSED) {
            bgColor = 0xCC0B1116;
            strokeColor = 0x33CBD5E1;
            statusColor = 0xFFCBD5E1;
            eqColor = 0xFFCBD5E1;
            eqMode = DjBrandViews.DjEqualizerBarsView.MODE_PAUSED;
            statusStr = DjI18n.t("En pausa", "Paused");
        } else if (live) {
            bgColor = 0xCC0B1116;
            strokeColor = 0x7310D9A0;
            statusColor = DjBrandViews.MINT;
            eqColor = DjBrandViews.MINT;
            eqMode = DjBrandViews.DjEqualizerBarsView.MODE_LIVE;
            statusStr = DjI18n.t("En vivo", "Live");
        } else {
            bgColor = 0xC40B1116;
            strokeColor = 0x26FFFFFF;
            statusColor = DjBrandViews.TEXT_SLATE;
            eqColor = DjBrandViews.TEXT_SLATE;
            eqMode = DjBrandViews.DjEqualizerBarsView.MODE_PAUSED;
            statusStr = "";
        }

        GradientDrawable bg = new GradientDrawable();
        bg.setColor(bgColor);
        bg.setCornerRadius(999f * dp);
        bg.setStroke((int) Math.max(1.2f, 1.2f * dp), strokeColor);
        pill.setBackground(bg);

        TextView statusTv = statusLabelRef.get();
        View dotSep = dotSepRef.get();
        if (statusTv != null && dotSep != null) {
            if (statusStr.isEmpty()) {
                statusTv.setVisibility(View.GONE);
                dotSep.setVisibility(View.GONE);
            } else {
                statusTv.setVisibility(View.VISIBLE);
                dotSep.setVisibility(View.VISIBLE);
                statusTv.setText(statusStr);
                statusTv.setTextColor(statusColor);
            }
        }
        DjBrandViews.DjEqualizerBarsView eq = eqRef.get();
        if (eq != null) {
            eq.setBarColor(eqColor);
            eq.setMode(eqMode);
        }

        pill.setContentDescription(
                DjI18n.t("Abrir panel del DJ. Estado: ", "Open DJ panel. Status: ")
                        + (statusStr.isEmpty() ? DjI18n.t("Inactivo", "Inactive") : statusStr)
                        + DjI18n.t(". Mantén presionado para que el DJ hable ahora.", ". Long-press for the DJ to speak now.")
        );
    }
}
