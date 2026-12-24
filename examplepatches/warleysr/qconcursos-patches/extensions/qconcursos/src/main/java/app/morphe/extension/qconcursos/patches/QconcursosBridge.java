package app.morphe.extension.qconcursos.patches;

import android.app.Activity;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.accessibility.AccessibilityNodeProvider;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.lang.ref.WeakReference;
import java.util.Map;

/**
 * Central runtime bridge between QConcursos's Flutter MainActivity/AccessibilityBridge
 * and the native overlay buttons (Random Unresolved Question + Send to AnkiDroid).
 */
public final class QconcursosBridge {

    private static final int ORANGE_PRIMARY = 0xFFFF6B1A;
    private static final int SURFACE_WHITE = 0xF5FFFFFF;
    private static final int BORDER_SUBTLE = 0x26FF6B1A;
    private static final int TEXT_DARK = 0xFF2B2B2B;
    private static final long SNAPSHOT_THROTTLE_MS = 160L;

    private static final Handler MAIN_HANDLER = new Handler(Looper.getMainLooper());
    private static final RandomQuestionNavigator RANDOM_NAVIGATOR = new RandomQuestionNavigator();

    private static WeakReference<Activity> activityRef = new WeakReference<>(null);
    private static WeakReference<Object> flutterJniRef = new WeakReference<>(null);
    private static WeakReference<AccessibilityNodeProvider> pendingBridgeRef = new WeakReference<>(null);
    private static WeakReference<AccessibilityNodeProvider> bridgeRef = new WeakReference<>(null);
    private static WeakReference<Map<?, ?>> semanticsTreeRef = new WeakReference<>(null);

    private static LinearLayout overlayBar;
    private static SemanticsSnapshot lastSnapshot;
    private static SemanticsSnapshot.QuestionData lastQuestionData;
    private static boolean pendingRefresh = false;
    private static long lastRefreshAt = 0L;
    private static long lastVisualProbeQuestionId = -1L;
    private static long lastVisualProbeAt = 0L;
    private static volatile boolean visualProbeInFlight = false;
    private static int appliedOverlayBottomMargin = -1;

    private QconcursosBridge() {
    }

    /**
     * Patched to return true by RandomUnresolvedQuestionPatch.
     */
    public static boolean isRandomButtonEnabled() {
        return false;
    }

    /**
     * Patched to return true by AnkiDroidPatch.
     */
    public static boolean isAnkiButtonEnabled() {
        return false;
    }

    public static void onActivityCreate(Activity activity) {
        if (activity == null) {
            return;
        }
        Log.i("QconcursosBridge", "onActivityCreate random=" + isRandomButtonEnabled()
                + " anki=" + isAnkiButtonEnabled());
        activityRef = new WeakReference<>(activity);
        overlayBar = null;
        appliedOverlayBottomMargin = -1;
        MAIN_HANDLER.post(new Runnable() {
            @Override
            public void run() {
                ensureOverlayAttached(activity);
            }
        });
        // Re-assert semantics enabled after FlutterEngine & Dart isolate finish booting
        MAIN_HANDLER.postDelayed(new Runnable() {
            @Override
            public void run() {
                enableRegisteredSemantics();
            }
        }, 1500L);
        MAIN_HANDLER.postDelayed(new Runnable() {
            @Override
            public void run() {
                enableRegisteredSemantics();
            }
        }, 4000L);
    }

    public static void onActivityDestroy(Activity activity) {
        Activity current = activityRef.get();
        if (current == activity) {
            activityRef.clear();
            overlayBar = null;
            appliedOverlayBottomMargin = -1;
        }
    }

    /**
     * Called at index 0 of FlutterJNI.attachToNative() where p0 is guaranteed to be this.
     */
    public static void registerFlutterJni(Object flutterJni) {
        if (flutterJni != null) {
            flutterJniRef = new WeakReference<>(flutterJni);
        }
    }

    /**
     * Called before return-void of FlutterJNI.attachToNative() with 0 args (immune to R8 p0 reuse).
     */
    public static void enableRegisteredSemantics() {
        Object jni = flutterJniRef.get();
        Log.i("QconcursosBridge", "enableRegisteredSemantics jni=" + (jni != null));
        if (jni != null) {
            try {
                invokeSetSemanticsEnabled(jni, true);
            } catch (Throwable t) {
                Log.e("QconcursosBridge", "enableRegisteredSemantics error", t);
            }
        }
    }

    /**
     * Patched at build time to invoke FlutterJNI.setSemanticsEnabled(boolean)
     * using only parameter registers p0 and p1 (no local registers required).
     */
    private static void invokeSetSemanticsEnabled(Object flutterJni, boolean enabled) {
        // Replaced by FlutterSemanticsHookPatch.
    }

    /**
     * Patched at build time to read AccessibilityBridge's flutterSemanticsTree HashMap field.
     */
    private static Map<?, ?> extractSemanticsTree(AccessibilityNodeProvider bridge) {
        return null;
    }

    /**
     * Called at index 0 of AccessibilityBridge.updateSemantics(...) where p0 is guaranteed to be this.
     */
    private static boolean loggedFirstJniUpdate = false;

    public static void onJniUpdateSemanticsCalled() {
        if (!loggedFirstJniUpdate) {
            loggedFirstJniUpdate = true;
            Log.i("QconcursosBridge", "FlutterJNI.updateSemantics called from native!");
        }
    }

    private static boolean loggedFirstBridgeBegin = false;

    public static void onAccessibilityBridgeBegin(AccessibilityNodeProvider bridge) {
        if (!loggedFirstBridgeBegin) {
            loggedFirstBridgeBegin = true;
            Log.i("QconcursosBridge", "onAccessibilityBridgeBegin called! bridge=" + (bridge != null));
        }
        if (bridge != null) {
            pendingBridgeRef = new WeakReference<>(bridge);
        }
    }

    /**
     * Called before return-void of AccessibilityBridge.updateSemantics(...) with 0 args.
     */
    public static void onAccessibilityBridgeEnd() {
        AccessibilityNodeProvider bridge = pendingBridgeRef.get();
        if (bridge == null) {
            return;
        }
        try {
            Map<?, ?> tree = extractSemanticsTree(bridge);
            onSemanticsUpdated(bridge, tree);
        } catch (Throwable t) {
            Log.e("QconcursosBridge", "onAccessibilityBridgeEnd error", t);
        }
    }

    /**
     * Internal handler invoked after extracting the semantics tree map.
     */
    public static void onSemanticsUpdated(AccessibilityNodeProvider bridge, Map<?, ?> semanticsTree) {
        if (bridge == null || semanticsTree == null) {
            return;
        }
        bridgeRef = new WeakReference<>(bridge);
        semanticsTreeRef = new WeakReference<>(semanticsTree);

        long now = System.currentTimeMillis();
        long delay = RANDOM_NAVIGATOR.isNavigating()
                ? 0L
                : Math.max(0L, SNAPSHOT_THROTTLE_MS - (now - lastRefreshAt));

        if (!pendingRefresh) {
            pendingRefresh = true;
            MAIN_HANDLER.postDelayed(REFRESH_RUNNABLE, delay);
        }
    }

    private static final Runnable REFRESH_RUNNABLE = new Runnable() {
        @Override
        public void run() {
            pendingRefresh = false;
            lastRefreshAt = System.currentTimeMillis();
            refreshFromSemantics();
        }
    };

    static AccessibilityNodeProvider getLastBridge() {
        return bridgeRef.get();
    }

    static SemanticsSnapshot captureFreshSnapshot() {
        AccessibilityNodeProvider bridge = bridgeRef.get();
        Map<?, ?> tree = semanticsTreeRef.get();
        if (bridge == null || tree == null) {
            return null;
        }
        return SemanticsSnapshot.capture(bridge, tree);
    }

    static void triggerRandomRetry() {
        MAIN_HANDLER.postDelayed(new Runnable() {
            @Override
            public void run() {
                Activity activity = activityRef.get();
                AccessibilityNodeProvider bridge = bridgeRef.get();
                SemanticsSnapshot snap = captureFreshSnapshot();
                if (activity != null && bridge != null && snap != null && snap.isQuestionScreen()) {
                    SemanticsSnapshot.QuestionData data = snap.extractQuestionData();
                    RANDOM_NAVIGATOR.startRandomNavigation(activity, bridge, snap, data, true);
                }
            }
        }, 250L);
    }

    private static void refreshFromSemantics() {
        Activity activity = activityRef.get();
        if (activity == null || activity.isFinishing()) {
            return;
        }
        SemanticsSnapshot snapshot = captureFreshSnapshot();
        if (snapshot == null) {
            return;
        }
        lastSnapshot = snapshot;

        boolean onQuestionScreen = snapshot.isQuestionScreen();
        ensureOverlayAttached(activity);

        if (overlayBar != null) {
            boolean shouldShow = onQuestionScreen && (isRandomButtonEnabled() || isAnkiButtonEnabled());
            overlayBar.setVisibility(shouldShow ? View.VISIBLE : View.GONE);
        }

        if (onQuestionScreen) {
            SemanticsSnapshot.QuestionData data = snapshot.extractQuestionData();
            VisualGabaritoDetector.applyCached(data);
            lastQuestionData = data;
            updateOverlayPosition(activity, data);
            RANDOM_NAVIGATOR.onQuestionObserved(activity, data);
            maybeScheduleVisualProbe(activity, data);
        }
    }

    private static void updateOverlayPosition(Activity activity, SemanticsSnapshot.QuestionData data) {
        if (overlayBar == null || data == null || data.bottomNavTop <= 0) {
            return;
        }
        View decor = activity.getWindow() != null ? activity.getWindow().getDecorView() : null;
        if (decor == null || decor.getHeight() <= 0) {
            return;
        }
        int decorHeight = decor.getHeight();
        int desired = decorHeight - data.bottomNavTop + dp(activity, 20);
        int minMargin = dp(activity, 108);
        int maxMargin = Math.max(minMargin, decorHeight / 3);
        int clamped = Math.max(minMargin, Math.min(desired, maxMargin));
        if (Math.abs(clamped - appliedOverlayBottomMargin) >= dp(activity, 4)) {
            ViewGroup.LayoutParams lp = overlayBar.getLayoutParams();
            if (lp instanceof FrameLayout.LayoutParams) {
                FrameLayout.LayoutParams flp = (FrameLayout.LayoutParams) lp;
                flp.bottomMargin = clamped;
                overlayBar.setLayoutParams(flp);
                appliedOverlayBottomMargin = clamped;
            }
        }
    }

    private static void maybeScheduleVisualProbe(final Activity activity, final SemanticsSnapshot.QuestionData data) {
        if (activity == null || data == null || data.questionId <= 0) {
            return;
        }
        if (RANDOM_NAVIGATOR.isNavigating() || visualProbeInFlight) {
            return;
        }
        if (!VisualGabaritoDetector.isGabaritoPending(data.gabarito)
                || VisualGabaritoDetector.hasCachedGabarito(data.questionId)) {
            return;
        }
        if (data.alternatives.isEmpty() && data.bodyCandidates.isEmpty()) {
            return;
        }
        long now = System.currentTimeMillis();
        if (data.questionId == lastVisualProbeQuestionId && (now - lastVisualProbeAt) < 1200L) {
            return;
        }
        lastVisualProbeQuestionId = data.questionId;
        lastVisualProbeAt = now;
        visualProbeInFlight = true;

        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    boolean detected = VisualGabaritoDetector.detectFromScreenSync(activity, data);
                    if (detected || data.isResolved) {
                        MAIN_HANDLER.post(new Runnable() {
                            @Override
                            public void run() {
                                Activity cur = activityRef.get();
                                if (cur != null && !cur.isFinishing()) {
                                    RANDOM_NAVIGATOR.onQuestionObserved(cur, data);
                                }
                            }
                        });
                    }
                } catch (Throwable ignored) {
                } finally {
                    visualProbeInFlight = false;
                }
            }
        }, "QConcursosVisualProbe").start();
    }

    private static void ensureOverlayAttached(final Activity activity) {
        if (overlayBar != null && overlayBar.getParent() != null) {
            return;
        }
        if (!isRandomButtonEnabled() && !isAnkiButtonEnabled()) {
            return;
        }
        View decor = activity.getWindow() != null ? activity.getWindow().getDecorView() : null;
        if (!(decor instanceof ViewGroup)) {
            return;
        }
        ViewGroup root = (ViewGroup) decor;

        LinearLayout bar = new LinearLayout(activity);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setVisibility(View.GONE);
        bar.setElevation(dp(activity, 6));

        GradientDrawable bg = new GradientDrawable();
        bg.setColor(SURFACE_WHITE);
        bg.setCornerRadius(dp(activity, 24));
        bg.setStroke(dp(activity, 1), BORDER_SUBTLE);
        bar.setBackground(bg);

        int padH = dp(activity, 6);
        int padV = dp(activity, 4);
        bar.setPadding(padH, padV, padH, padV);

        if (isRandomButtonEnabled()) {
            TextView randomBtn = createPillButton(activity, "\uD83D\uDD00 Aleatória", ORANGE_PRIMARY, Color.WHITE);
            randomBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    onRandomClicked(activity);
                }
            });
            bar.addView(randomBtn);
        }

        if (isAnkiButtonEnabled()) {
            TextView ankiBtn = createPillButton(activity, "\u2605 Anki", 0xFFFFF3EC, ORANGE_PRIMARY);
            if (bar.getChildCount() > 0) {
                LinearLayout.LayoutParams lp = (LinearLayout.LayoutParams) ankiBtn.getLayoutParams();
                lp.leftMargin = dp(activity, 6);
                ankiBtn.setLayoutParams(lp);
            }
            ankiBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    onAnkiClicked(activity);
                }
            });
            bar.addView(ankiBtn);
        }

        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.BOTTOM | Gravity.END
        );
        // Sit neatly above the "< Anterior | Ir para questão | Próximo >" bottom bar
        params.bottomMargin = dp(activity, 108);
        params.rightMargin = dp(activity, 14);
        appliedOverlayBottomMargin = params.bottomMargin;

        root.addView(bar, params);
        overlayBar = bar;
    }

    private static TextView createPillButton(Context ctx, String label, int bgColor, int textColor) {
        TextView tv = new TextView(ctx);
        tv.setText(label);
        tv.setTextColor(textColor);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        tv.setAllCaps(false);
        tv.setGravity(Gravity.CENTER);
        tv.setPadding(dp(ctx, 12), dp(ctx, 7), dp(ctx, 12), dp(ctx, 7));

        GradientDrawable btnBg = new GradientDrawable();
        btnBg.setColor(bgColor);
        btnBg.setCornerRadius(dp(ctx, 18));
        tv.setBackground(btnBg);

        tv.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        ));
        return tv;
    }

    private static void onRandomClicked(Activity activity) {
        AccessibilityNodeProvider bridge = bridgeRef.get();
        SemanticsSnapshot snap = captureFreshSnapshot();
        if (snap == null) {
            snap = lastSnapshot;
        }
        if (bridge == null || snap == null || !snap.isQuestionScreen()) {
            Toast.makeText(activity, "Abra uma questão de caderno primeiro.", Toast.LENGTH_SHORT).show();
            return;
        }
        SemanticsSnapshot.QuestionData data = snap.extractQuestionData();
        RANDOM_NAVIGATOR.startRandomNavigation(activity, bridge, snap, data, false);
    }

    private static void onAnkiClicked(Activity activity) {
        SemanticsSnapshot snap = captureFreshSnapshot();
        SemanticsSnapshot.QuestionData data = (snap != null && snap.isQuestionScreen())
                ? snap.extractQuestionData()
                : lastQuestionData;
        if (data == null || (data.displayId.isEmpty() && data.enunciado.isEmpty())) {
            Toast.makeText(activity, "Não foi possível ler os dados da questão.", Toast.LENGTH_SHORT).show();
            return;
        }
        AnkiDroidExporter.exportQuestion(activity, data);
    }

    private static int dp(Context ctx, float value) {
        return Math.round(TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP,
                value,
                ctx.getResources().getDisplayMetrics()
        ));
    }
}
