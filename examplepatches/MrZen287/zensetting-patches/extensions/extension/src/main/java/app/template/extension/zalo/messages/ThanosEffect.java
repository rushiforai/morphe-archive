package app.template.extension.zalo.messages;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Rect;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.os.VibratorManager;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.LinearInterpolator;
import app.template.extension.zalo.settings.ZenPrefs;

public final class ThanosEffect {
    private static final int ROW_LANDING_MS = 380;
    private static final float LANDING_TOUCHDOWN_PROGRESS = 0.56f;
    private static final String TAG = "ZenThanos";
    private static final java.util.Map<View, ValueAnimator> ACTIVE_LANDINGS = new java.util.WeakHashMap<>();
    private static volatile long activeHapticEndElapsedMs;
    private static volatile int activeDissolveCount;

    public static boolean isDissolving() {
        return activeDissolveCount > 0;
    }
    public enum Control {
        FADE("Thời gian mờ", "Fade time", "s", 300, 8000, 100, 1000, 1000),
        SIZE("Kích thước hạt", "Particle size", "dp", 50, 1600, 25, 125, 100),
        DENSITY("Mật độ hạt", "Particle density", "%", 50, 600, 10, 100, 1),
        SPEED("Tốc độ bung", "Burst speed", "%", 0, 800, 10, 100, 1),
        LIFT("Lực bay lên", "Upward force", "%", 0, 800, 10, 100, 1),
        SPREAD("Lực tản ngang", "Horizontal spread", "%", 0, 800, 10, 100, 1),
        SWEEP("Độ trễ từ trái sang phải", "Sweep delay", "s", 0, 4000, 50, 600, 1000),
        BREAKUP("Thời gian thu nhỏ hạt", "Particle breakup time", "s", 0, 1600, 25, 100, 1000),
        LIFETIME_VARIATION("Độ lệch tuổi thọ hạt", "Particle lifetime variation", "s", 0, 2400, 50, 350, 1000);

        public final String vietnamese, english, unit;
        public final int min, max, step, divisor;
        private final int initial;

        Control(String vietnamese, String english, String unit, int min, int max, int step, int initial, int divisor) {
            this.vietnamese = vietnamese;
            this.english = english;
            this.unit = unit;
            this.min = min;
            this.max = max;
            this.step = step;
            this.initial = initial;
            this.divisor = divisor;
        }

        // [Antigravity 2026-12-06] Enforce 60% cap directly in Control so stored values above cap never bypass UI limit
        public int effectiveMax() {
            int capped = Math.max(min, Math.round(max * .60f));
            return min + ((capped - min) / step) * step;
        }

        public int get(android.content.SharedPreferences prefs) {
            return Math.max(min, Math.min(effectiveMax(), prefs.getInt("thanos_" + name().toLowerCase(java.util.Locale.ROOT), initial)));
        }

        public void set(android.content.SharedPreferences prefs, int value) {
            prefs.edit().putInt("thanos_" + name().toLowerCase(java.util.Locale.ROOT), value).apply();
        }
    }

    private ThanosEffect() {}

    public static boolean isEnabled(Context context) {
        // v2.2.0.1 exposed the dissolve through the appearance switch only; read the option so it also works in
        // the stock look instead of silently disappearing there.
        return context != null && ZenPrefs.bool(context, ZenPrefs.THANOS_EFFECT, true);
    }

    public static boolean isHapticEnabled(Context context) {
        return isEnabled(context)
            && ZenPrefs.of(context).getBoolean(ZenPrefs.THANOS_HAPTIC, true);
    }

    public static final class WaveformSpec {
        public final long[] timings;
        public final int[] amplitudes;
        public final int totalDurationMs;

        WaveformSpec(long[] timings, int[] amplitudes, int totalDurationMs) {
            this.timings = timings;
            this.amplitudes = amplitudes;
            this.totalDurationMs = totalDurationMs;
        }
    }

    /** Builds Option 1 (snap + tapering particle crumble) waveform synchronized with dissolve duration. */
    public static WaveformSpec buildDissolveWaveform(int durationMs, float durationScale, boolean hasAmplitudeControl) {
        int clampedDuration = Math.max(220, Math.min(1800,
            Math.round(durationMs * Math.max(0.25f, Math.min(1.5f, durationScale)))));
        int snapMs = 28;
        int airGapMs = 34;
        int tailBudget = Math.max(120, Math.min(960, Math.round(clampedDuration * 0.62f)));
        int grains = Math.max(4, Math.min(8, tailBudget / 72));
        if (hasAmplitudeControl) {
            long[] timings = new long[2 + grains * 2 - 1];
            int[] amplitudes = new int[timings.length];
            timings[0] = snapMs;
            amplitudes[0] = 195;
            timings[1] = airGapMs;
            amplitudes[1] = 0;
            int total = snapMs + airGapMs;
            for (int i = 0; i < grains; i++) {
                float ratio = grains == 1 ? 0f : i / (float) (grains - 1);
                int onMs = Math.round(42f - 18f * ratio);
                int amp = Math.max(18, Math.round(140f * (float) Math.pow(1f - ratio * 0.85f, 1.35f)));
                int idx = 2 + i * 2;
                timings[idx] = onMs;
                amplitudes[idx] = amp;
                total += onMs;
                if (i + 1 < grains) {
                    int offMs = Math.round(18f + 12f * ratio);
                    timings[idx + 1] = offMs;
                    amplitudes[idx + 1] = 0;
                    total += offMs;
                }
            }
            return new WaveformSpec(timings, amplitudes, total);
        }
        int pulseCount = Math.max(3, Math.min(5, grains));
        long[] timings = new long[2 + pulseCount * 2];
        timings[0] = 0L;
        timings[1] = 26L;
        timings[2] = 44L;
        int total = 70;
        for (int i = 0; i < pulseCount; i++) {
            int onMs = Math.max(10, 20 - i * 2);
            int offMs = 42 + i * 12;
            timings[3 + i * 2] = onMs;
            total += onMs;
            if (i + 1 < pulseCount) {
                timings[4 + i * 2] = offMs;
                total += offMs;
            }
        }
        return new WaveformSpec(timings, null, total);
    }

    public static int computeLandingDurationMs(float impact) {
        float clamped = Math.max(0f, Math.min(1f, impact));
        return Math.round(16f + 10f * clamped);
    }

    public static int computeLandingAmplitude(float impact) {
        float clamped = Math.max(0f, Math.min(1f, impact));
        return Math.round(72f + 64f * clamped);
    }

    public static void playDissolveHaptic(Context context, int durationMs, float durationScale) {
        if (context == null || !isHapticEnabled(context)) return;
        try {
            Vibrator vibrator = resolveVibrator(context);
            if (vibrator == null) return;
            boolean hasAmp = Build.VERSION.SDK_INT >= 26 && vibrator.hasAmplitudeControl();
            WaveformSpec spec = buildDissolveWaveform(durationMs, durationScale, hasAmp);
            activeHapticEndElapsedMs = SystemClock.elapsedRealtime() + spec.totalDurationMs;
            vibrateWaveform(vibrator, spec);
        } catch (RuntimeException failure) {
            Log.w(TAG, "Dissolve haptic skipped", failure);
        }
    }

    /** Fires Option 3 soft impact pulse when surviving chat rows settle after deletion. */
    public static void playLandingHaptic(Context context, float impact) {
        if (context == null || !isHapticEnabled(context)) return;
        try {
            Vibrator vibrator = resolveVibrator(context);
            if (vibrator == null) return;
            int ms = computeLandingDurationMs(impact);
            int amp = computeLandingAmplitude(impact);
            activeHapticEndElapsedMs = SystemClock.elapsedRealtime() + ms;
            if (Build.VERSION.SDK_INT >= 26) {
                int effectAmp = vibrator.hasAmplitudeControl() ? amp : VibrationEffect.DEFAULT_AMPLITUDE;
                vibrator.vibrate(VibrationEffect.createOneShot(ms, effectAmp));
            } else {
                vibrator.vibrate(ms);
            }
        } catch (RuntimeException failure) {
            Log.w(TAG, "Landing haptic skipped", failure);
        }
    }

    public static void cancelActiveHaptic(Context context) {
        if (context == null || SystemClock.elapsedRealtime() >= activeHapticEndElapsedMs) return;
        try {
            Vibrator vibrator = resolveVibrator(context);
            if (vibrator != null) vibrator.cancel();
            activeHapticEndElapsedMs = 0L;
        } catch (RuntimeException ignored) { }
    }

    private static Vibrator resolveVibrator(Context context) {
        Vibrator vibrator = null;
        if (Build.VERSION.SDK_INT >= 31) {
            Object mgr = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE);
            if (mgr instanceof VibratorManager manager) vibrator = manager.getDefaultVibrator();
        } else {
            Object svc = context.getSystemService(Context.VIBRATOR_SERVICE);
            if (svc instanceof Vibrator v) vibrator = v;
        }
        return vibrator != null && vibrator.hasVibrator() ? vibrator : null;
    }

    @SuppressWarnings("deprecation")
    private static void vibrateWaveform(Vibrator vibrator, WaveformSpec spec) {
        if (Build.VERSION.SDK_INT >= 26) {
            VibrationEffect effect = spec.amplitudes != null
                ? VibrationEffect.createWaveform(spec.timings, spec.amplitudes, -1)
                : VibrationEffect.createWaveform(spec.timings, -1);
            vibrator.vibrate(effect);
        } else {
            vibrator.vibrate(spec.timings, -1);
        }
    }

    public static void animateBackSurface(View page) {
        animateSurface(page, () -> {});
    }

    /** Dissolves a pre-captured snapshot bitmap in host's overlay and recycles it on end/detach. */
    public static Runnable playSnapshotDissolve(View host, Bitmap snapshot) {
        if (host == null || snapshot == null || snapshot.isRecycled()) return () -> {};
        if (!isEnabled(host.getContext()) || !android.animation.ValueAnimator.areAnimatorsEnabled()
                || !host.isAttachedToWindow() || host.getWidth() <= 0 || host.getHeight() <= 0) {
            snapshot.recycle();
            return () -> {};
        }
        ChatDissolve dissolve = new ChatDissolve(snapshot, host.getContext());
        dissolve.setBounds(0, 0, host.getWidth(), host.getHeight());
        host.getOverlay().add(dissolve);
        ValueAnimator animator = ValueAnimator.ofFloat(0f, 1f);
        animator.setDuration(dissolve.durationMs);
        animator.setInterpolator(new LinearInterpolator());
        animator.addUpdateListener(a -> {
            dissolve.progress = (float) a.getAnimatedValue();
            dissolve.invalidateSelf();
        });
        activeDissolveCount++;
        boolean[] cleaned = { false };
        Runnable cleanup = () -> {
            if (cleaned[0]) return;
            cleaned[0] = true;
            activeDissolveCount = Math.max(0, activeDissolveCount - 1);
            animator.cancel();
            host.getOverlay().remove(dissolve);
            dissolve.recycle();
            cancelActiveHaptic(host.getContext());
        };
        animator.addListener(new android.animation.AnimatorListenerAdapter() {
            @Override public void onAnimationEnd(android.animation.Animator animation) {
                if (cleaned[0]) return;
                cleaned[0] = true;
                activeDissolveCount = Math.max(0, activeDissolveCount - 1);
                host.getOverlay().remove(dissolve);
                dissolve.recycle();
            }
        });
        host.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
            @Override public void onViewAttachedToWindow(View v) { }
            @Override public void onViewDetachedFromWindow(View v) {
                v.removeOnAttachStateChangeListener(this);
                cleanup.run();
            }
        });
        animator.start();
        playDissolveHaptic(host.getContext(), dissolve.durationMs, 1f);
        return cleanup;
    }

    public static boolean animateSurface(View page, Runnable completion) {
        return animateSurface(page, 1f, completion);
    }

    public static boolean animateSurface(View page, float durationScale, Runnable completion) {
        if (!(page.getRootView() instanceof ViewGroup host)) return false;
        return animateSurfaceOn(page, host, durationScale, completion);
    }

    public static boolean animateSurfaceOn(View page, ViewGroup overlayHost, float durationScale, Runnable completion) {
        if (!isEnabled(page.getContext()) || !android.animation.ValueAnimator.areAnimatorsEnabled()
                || !overlayHost.isAttachedToWindow()) return false;
        Rect visible = new Rect();
        if (!page.getLocalVisibleRect(visible) || visible.isEmpty()) return false;
        int[] position = new int[2];
        int offsetX = visible.left;
        int offsetY = visible.top;
        float scale = Math.min(1f, 720f / Math.max(visible.width(), visible.height()));
        Bitmap bitmap = Bitmap.createBitmap(Math.max(1, Math.round(visible.width() * scale)),
            Math.max(1, Math.round(visible.height() * scale)), Bitmap.Config.ARGB_8888);
        try {
            android.graphics.Canvas canvas = new android.graphics.Canvas(bitmap);
            canvas.scale(scale, scale);
            canvas.translate(-offsetX, -offsetY);
            page.draw(canvas);
        } catch (RuntimeException failure) {
            bitmap.recycle();
            Log.w(TAG, "Could not capture the Back transition", failure);
            return false;
        }

        page.getLocationOnScreen(position);
        visible.offset(position[0], position[1]);
        overlayHost.getLocationOnScreen(position);
        visible.offset(-position[0], -position[1]);
        ChatDissolve particles = new ChatDissolve(bitmap, page.getContext());
        particles.setBounds(visible);
        overlayHost.getOverlay().add(particles);
        activeDissolveCount++;
        final boolean[] endedFlag = { false };
        android.animation.ValueAnimator animation = android.animation.ValueAnimator.ofFloat(0f, 1f);
        animation.setDuration(Math.max(1, Math.round(particles.durationMs * durationScale)));
        animation.setInterpolator(new LinearInterpolator());
        animation.addUpdateListener(frame -> {
            particles.progress = (Float) frame.getAnimatedValue();
            particles.invalidateSelf();
        });
        // [Antigravity 2026-12-06] Cancel animator on detach and recycle particle snapshot bitmap on finish
        View.OnAttachStateChangeListener detach = new View.OnAttachStateChangeListener() {
            @Override public void onViewAttachedToWindow(View view) {}
            @Override public void onViewDetachedFromWindow(View view) { animation.cancel(); }
        };
        overlayHost.addOnAttachStateChangeListener(detach);
        animation.addListener(new android.animation.AnimatorListenerAdapter() {
            private boolean canceled;
            @Override public void onAnimationCancel(android.animation.Animator ended) { canceled = true; }
            @Override public void onAnimationEnd(android.animation.Animator ended) {
                if (!endedFlag[0]) {
                    endedFlag[0] = true;
                    activeDissolveCount = Math.max(0, activeDissolveCount - 1);
                }
                overlayHost.removeOnAttachStateChangeListener(detach);
                overlayHost.getOverlay().remove(particles);
                particles.recycle();
                if (canceled) cancelActiveHaptic(page.getContext());
                completion.run();
            }
        });
        animation.start();
        playDissolveHaptic(page.getContext(), particles.durationMs, durationScale);
        return true;
    }

    public static boolean deleteForMeImmediately(Object dialog, Object selected) {
        if (dialog == null || selected == null) return false;
        try {
            Object presenter = dialog.getClass().getField("A1").get(dialog);
            if (presenter == null) return false;
            ClassLoader loader = dialog.getClass().getClassLoader();
            Class<?> message = Class.forName("h04", false, loader);
            Class<?> kf7 = null;
            try {
                kf7 = Class.forName("kf7", false, loader);
            } catch (ClassNotFoundException ignored) { }
            if (kf7 != null && kf7.isInstance(selected)) {
                // Both `fvi` (v6: delete own recent message) and `up` (p6: admin delete) implement `kf7`.
                // Always run Zalo's delete-for-me path `rd4.S4(kf7)` instead of recalling or deleting for everyone.
                Object rawList = selected.getClass().getField("a").get(selected);
                if (!(rawList instanceof java.util.List<?> raw)) return false;
                java.util.List<?> messages = new java.util.ArrayList<>(raw);
                if (messages.isEmpty() || !messages.stream().allMatch(message::isInstance)) return false;
                final Class<?> kf7Type = kf7;
                return new Handler(Looper.getMainLooper()).post(() -> {
                    try {
                        presenter.getClass().getMethod("S4", kf7Type).invoke(presenter, selected);
                    } catch (NoSuchMethodException fallback) {
                        try {
                            Object source = selected.getClass().getField("b").get(selected);
                            String sourceName = source instanceof Enum<?> e ? e.name() : "";
                            if ("MULTI_SELECT".equals(sourceName)) {
                                presenter.getClass().getMethod("U4", java.util.List.class, boolean.class)
                                    .invoke(presenter, messages, false);
                            } else if ("MESSAGE_MORE".equals(sourceName) || messages.size() > 1) {
                                invokeDelete(presenter, messages, false, true);
                            } else {
                                invokeDelete(presenter, messages.get(0), false, false);
                            }
                        } catch (ReflectiveOperationException | RuntimeException failure) {
                            Log.w(TAG, "Could not delete messages directly", failure);
                        }
                    } catch (ReflectiveOperationException | RuntimeException failure) {
                        Log.w(TAG, "Could not delete messages directly", failure);
                    }
                });
            }
            boolean multiple = selected instanceof java.util.List;
            Object pendingSelection = selected;
            if (multiple) {
                java.util.List<?> messages = new java.util.ArrayList<>((java.util.List<?>) selected);
                if (messages.isEmpty() || !messages.stream().allMatch(message::isInstance)) return false;
                pendingSelection = messages;
            } else if (!message.isInstance(selected)) {
                return false;
            }
            // Pre-resolve delete method before returning true so missing methods never swallow clicks silently.
            resolveDeleteMethod(presenter);
            Object selection = pendingSelection;
            // Let Zalo finish the dialog navigation before deletion updates the chat.
            return new Handler(Looper.getMainLooper()).post(() -> {
                try {
                    invokeDelete(presenter, selection, false, multiple);
                } catch (ReflectiveOperationException | RuntimeException failure) {
                    Log.w(TAG, "Could not delete messages directly", failure);
                }
            });
        } catch (ReflectiveOperationException | RuntimeException failure) {
            Log.w(TAG, "Could not delete messages directly", failure);
            return false;
        }
    }

    public static boolean recallImmediately(Object dialog, Object selected) {
        if (dialog == null || selected == null) return false;
        try {
            Object presenter = dialog.getClass().getField("A1").get(dialog);
            if (presenter == null) return false;
            ClassLoader loader = dialog.getClass().getClassLoader();
            Class<?> message = Class.forName("h04", false, loader);
            if (selected instanceof java.util.List<?> raw) {
                java.util.List<?> messages = new java.util.ArrayList<>(raw);
                if (messages.isEmpty() || !messages.stream().allMatch(message::isInstance)) return false;
                return new Handler(Looper.getMainLooper()).post(() -> executeMultiRecall(presenter, messages));
            }
            if (selected.getClass().getName().equals("fvi")) {
                Object rawList = selected.getClass().getField("a").get(selected);
                if (!(rawList instanceof java.util.List<?> raw)) return false;
                java.util.List<?> messages = new java.util.ArrayList<>(raw);
                if (messages.isEmpty() || !messages.stream().allMatch(message::isInstance)) return false;
                Object source = selected.getClass().getField("b").get(selected);
                String sourceName = source instanceof Enum<?> e ? e.name() : "";
                return new Handler(Looper.getMainLooper()).post(() -> {
                    try {
                        try {
                            Object tracker = presenter.getClass().getMethod("k2").invoke(presenter);
                            if (tracker != null) tracker.getClass().getMethod("a", int.class).invoke(tracker, 2);
                        } catch (ReflectiveOperationException ignored) { }
                        if ("MULTI_SELECT".equals(sourceName)) {
                            executeMultiRecall(presenter, messages);
                        } else if ("MESSAGE_MORE".equals(sourceName) || messages.size() > 1) {
                            presenter.getClass().getMethod("Z7", java.util.List.class).invoke(presenter, messages);
                        } else {
                            presenter.getClass().getMethod("Y7", message).invoke(presenter, messages.get(0));
                        }
                    } catch (ReflectiveOperationException | RuntimeException failure) {
                        Log.w(TAG, "Could not recall messages directly", failure);
                    }
                });
            }
            if (message.isInstance(selected)) {
                return new Handler(Looper.getMainLooper()).post(() -> {
                    try {
                        presenter.getClass().getMethod("Y7", message).invoke(presenter, selected);
                    } catch (ReflectiveOperationException | RuntimeException failure) {
                        Log.w(TAG, "Could not recall message directly", failure);
                    }
                });
            }
            return false;
        } catch (ReflectiveOperationException | RuntimeException failure) {
            Log.w(TAG, "Could not recall messages directly", failure);
            return false;
        }
    }

    private static java.lang.reflect.Method resolveDeleteMethod(Object presenter) throws NoSuchMethodException {
        try {
            return presenter.getClass().getMethod("T4", Object.class, boolean.class, boolean.class);
        } catch (NoSuchMethodException fallback) {
            return presenter.getClass().getMethod("P4", Object.class, boolean.class, boolean.class);
        }
    }

    private static void invokeDelete(Object presenter, Object target, boolean forEveryone, boolean multiple)
            throws ReflectiveOperationException {
        resolveDeleteMethod(presenter).invoke(presenter, target, forEveryone, multiple);
    }

    private static void executeMultiRecall(Object presenter, java.util.List<?> messages) {
        try {
            boolean ok = Boolean.TRUE.equals(presenter.getClass()
                .getMethod("fa", java.util.List.class).invoke(presenter, messages));
            if (ok) {
                try {
                    presenter.getClass().getMethod("i5", String.class, java.util.List.class)
                        .invoke(presenter, "csc_multiselect_recall", messages);
                } catch (ReflectiveOperationException ignored) { }
                try {
                    presenter.getClass().getMethod("A0").invoke(presenter);
                } catch (ReflectiveOperationException ignored) { }
            }
        } catch (ReflectiveOperationException | RuntimeException failure) {
            Log.w(TAG, "Could not execute multi-select recall", failure);
        }
    }

    public static void captureDeletedMessages(Object presenter, Object selected) {
        captureMessages(presenter, selected, false);
    }

    public static void captureRecalledMessages(Object presenter, Object selected) {
        captureMessages(presenter, selected, true);
    }

    private static void captureMessages(Object presenter, Object selected, boolean recallMode) {
        if (presenter == null || selected == null || !android.animation.ValueAnimator.areAnimatorsEnabled()) return;
        try {
            ClassLoader loader = presenter.getClass().getClassLoader();
            Class<?> messageType = Class.forName("h04", false, loader);
            java.lang.reflect.Field idField = messageType.getField("b");
            java.util.Collection<?> messages = selected instanceof java.util.Collection
                ? (java.util.Collection<?>) selected : java.util.Collections.singleton(selected);
            java.util.Set<Object> ids = new java.util.HashSet<>();
            for (Object message : messages) {
                if (messageType.isInstance(message)) {
                    Object id = idField.get(message);
                    if (id != null) ids.add(id);
                }
            }
            if (ids.isEmpty()) return;
            Object owner = presenter.getClass().getField("a").get(presenter);
            if (owner == null || !(owner.getClass().getField("x").get(owner) instanceof ViewGroup)) return;
            ViewGroup root = (ViewGroup) owner.getClass().getField("x").get(owner);
            if (!isEnabled(root.getContext())) return;
            View listView = findNamedView(root, "chatlinelist");
            if (!(listView instanceof ViewGroup) || !listView.isShown()) return;
            ViewGroup list = (ViewGroup) listView;
            java.lang.reflect.Method suppressLayout = list.getClass().getMethod("suppressLayout", boolean.class);
            if (Boolean.TRUE.equals(list.getClass().getMethod("isLayoutSuppressed").invoke(list))) return;
            java.lang.reflect.Method getMessage = Class.forName("zj4", false, loader).getMethod("getMessage");
            java.util.Map<View, ChatDissolve> effects = new java.util.LinkedHashMap<>();
            for (int i = 0; i < list.getChildCount(); i++) {
                View row = list.getChildAt(i);
                if (!getMessage.getDeclaringClass().isInstance(row)) continue;
                Object message = getMessage.invoke(row);
                if (message == null || !ids.contains(idField.get(message))) continue;
                ChatDissolve effect = captureDeletedRow(root, row);
                if (effect != null) effects.put(row, effect);
            }
            if (!effects.isEmpty()) playDeletion(root, list, suppressLayout, effects, getMessage, idField, ids, recallMode);
        } catch (ReflectiveOperationException | RuntimeException failure) {
            Log.w(TAG, "Could not capture the selected messages", failure);
        }
    }

    private static View findNamedView(View root, String name) {
        int id = root.getResources().getIdentifier(name, "id", root.getContext().getPackageName());
        return id == 0 ? null : root.findViewById(id);
    }

    private static ChatDissolve captureDeletedRow(ViewGroup root, View row) {
        View content = row;
        for (String name : new String[] {"chatline_left_message", "chatline_right_message",
                "chatline_sharephoto_message_left_row", "chatline_sharephoto_message_right_row", "message_container"}) {
            View bubble = findNamedView(row, name);
            if (bubble != null && bubble.isShown()) {
                content = bubble;
                break;
            }
        }
        Rect bounds = new Rect();
        if (!content.getGlobalVisibleRect(bounds) || bounds.isEmpty()) return null;
        int[] position = new int[2];
        content.getRootView().getLocationOnScreen(position);
        bounds.offset(position[0], position[1]);
        content.getLocationOnScreen(position);
        float scale = Math.min(1f, 360f / Math.max(bounds.width(), bounds.height()));
        Bitmap bitmap = Bitmap.createBitmap(Math.max(1, Math.round(bounds.width() * scale)),
            Math.max(1, Math.round(bounds.height() * scale)), Bitmap.Config.ARGB_8888);
        android.graphics.Canvas canvas = new android.graphics.Canvas(bitmap);
        canvas.scale(scale, scale);
        canvas.translate(position[0] - bounds.left, position[1] - bounds.top);
        try {
            content.draw(canvas);
        } catch (RuntimeException failure) {
            // [Antigravity 2026-12-06] Recycle bitmap on capture failure
            bitmap.recycle();
            Log.w(TAG, "Could not draw a selected message for Thanos", failure);
            return null;
        }
        root.getLocationOnScreen(position);
        bounds.offset(-position[0], -position[1]);
        ChatDissolve effect = new ChatDissolve(bitmap, root.getContext());
        effect.setBounds(bounds);
        return effect;
    }

    private static void resumeLayout(ViewGroup list, java.lang.reflect.Method suppressLayout) {
        try {
            suppressLayout.invoke(list, false);
        } catch (ReflectiveOperationException | RuntimeException failure) {
            Log.w(TAG, "Could not resume the message list layout", failure);
        }
    }

    private static void playDeletion(ViewGroup root, ViewGroup list, java.lang.reflect.Method suppressLayout,
            java.util.Map<View, ChatDissolve> effects, java.lang.reflect.Method getMessage,
            java.lang.reflect.Field idField, java.util.Set<Object> removedIds, boolean recallMode) throws ReflectiveOperationException {
        android.animation.ValueAnimator motion = android.animation.ValueAnimator.ofFloat(0f, 1f);
        motion.setDuration(effects.values().iterator().next().durationMs);
        motion.setInterpolator(new LinearInterpolator());
        java.util.Map<View, Float> originalAlphas = new java.util.LinkedHashMap<>();
        View.OnAttachStateChangeListener detach = new View.OnAttachStateChangeListener() {
            @Override public void onViewAttachedToWindow(View view) { }
            @Override public void onViewDetachedFromWindow(View view) { motion.cancel(); }
        };
        Runnable releaseLayout = () -> {
            originalAlphas.forEach(View::setAlpha);
            originalAlphas.clear();
            resumeLayout(list, suppressLayout);
            if (list.isAttachedToWindow()) list.requestLayout();
        };
        Runnable finish = () -> {
            list.removeOnAttachStateChangeListener(detach);
            // [Antigravity 2026-12-06] Remove overlays and recycle captured row bitmaps
            effects.values().forEach(effect -> {
                root.getOverlay().remove(effect);
                effect.recycle();
            });
            if (!originalAlphas.isEmpty()) releaseLayout.run();
        };
        Runnable startLanding = () -> {
            try {
                animateRowsAfterDeletion(list, getMessage, idField, removedIds, recallMode);
            } catch (RuntimeException failure) {
                Log.w(TAG, "Could not animate remaining messages after deletion", failure);
            } finally {
                releaseLayout.run();
            }
        };
        motion.addUpdateListener(animation -> {
            float progress = (float) animation.getAnimatedValue();
            boolean particlesRemain = false;
            float remainingMs = 0f;
            for (ChatDissolve effect : effects.values()) {
                effect.progress = progress;
                effect.invalidateSelf();
                particlesRemain |= !effect.finished;
                remainingMs = Math.max(remainingMs, effect.remainingVisibleMs);
            }
            if (progress > 0f && !originalAlphas.isEmpty() && remainingMs <= ROW_LANDING_MS
                    && list.isAttachedToWindow()) startLanding.run();
            if (!particlesRemain && progress < 1f) motion.end();
        });
        activeDissolveCount++;
        motion.addListener(new android.animation.AnimatorListenerAdapter() {
            private boolean canceled;
            @Override public void onAnimationCancel(android.animation.Animator animation) { canceled = true; }
            @Override public void onAnimationEnd(android.animation.Animator animation) {
                activeDissolveCount = Math.max(0, activeDissolveCount - 1);
                try {
                    if (!canceled && !originalAlphas.isEmpty() && list.isAttachedToWindow()) startLanding.run();
                    if (canceled) cancelActiveHaptic(root.getContext());
                } finally {
                    finish.run();
                }
            }
        });
        suppressLayout.invoke(list, true);
        try {
            list.addOnAttachStateChangeListener(detach);
            effects.forEach((row, effect) -> {
                originalAlphas.put(row, row.getAlpha());
                row.setAlpha(0f);
                root.getOverlay().add(effect);
            });
            motion.start();
            playDissolveHaptic(root.getContext(), effects.values().iterator().next().durationMs, 1f);
        } catch (RuntimeException failure) {
            finish.run();
            throw failure;
        }
    }

    private static void animateRowsAfterDeletion(ViewGroup list, java.lang.reflect.Method getMessage,
            java.lang.reflect.Field idField, java.util.Set<Object> removedIds, boolean recallMode) {
        java.util.Map<Object, Integer> previousTops = new java.util.HashMap<>();
        for (int index = 0; index < list.getChildCount(); index++) {
            View row = list.getChildAt(index);
            Object id = rowMessageId(row, getMessage, idField);
            if (id != null && !removedIds.contains(id)) previousTops.put(id, row.getTop());
        }
        android.view.ViewTreeObserver observer = list.getViewTreeObserver();
        if ((!recallMode && previousTops.isEmpty()) || !observer.isAlive()) return;
        observer.addOnPreDrawListener(new android.view.ViewTreeObserver.OnPreDrawListener() {
            @Override public boolean onPreDraw() {
                if (observer.isAlive()) observer.removeOnPreDrawListener(this);
                else if (list.getViewTreeObserver().isAlive()) list.getViewTreeObserver().removeOnPreDrawListener(this);
                if (!list.isAttachedToWindow() || !list.isShown()) return true;
                java.util.List<RowDrop> drops = new java.util.ArrayList<>();
                float density = list.getResources().getDisplayMetrics().density;
                float maxImpact = 0f;
                for (int index = 0; index < list.getChildCount(); index++) {
                    View row = list.getChildAt(index);
                    Object id = rowMessageId(row, getMessage, idField);
                    if (recallMode && id != null && removedIds.contains(id)) {
                        row.animate().cancel();
                        row.setAlpha(0f);
                        row.animate().alpha(1f).setDuration(180L).start();
                        continue;
                    }
                    Integer previousTop = previousTops.get(id);
                    if (previousTop == null || row.getTop() <= previousTop) continue;
                    int distance = row.getTop() - previousTop;
                    drops.add(new RowDrop(row, distance));
                    maxImpact = Math.max(maxImpact, Math.min(1f, distance / (24f * density)));
                }
                if (drops.isEmpty()) return true;
                // Cascade bottom-up so lower messages settle first smoothly without landing bounce or vibration.
                drops.sort((a, b) -> Integer.compare(b.row.getTop(), a.row.getTop()));
                for (int rank = 0; rank < drops.size(); rank++) {
                    RowDrop drop = drops.get(rank);
                    long staggerMs = Math.min(48L, rank * 12L);
                    animateRowLanding(drop.row, drop.distance, staggerMs);
                }
                return true;
            }
        });
    }

    private static final class RowDrop {
        final View row;
        final int distance;
        RowDrop(View row, int distance) {
            this.row = row;
            this.distance = distance;
        }
    }

    /** Computes smooth monotonic vertical translation during row drop with zero overshoot/jiggle. */
    public static float computeLandingOffset(float progress, float distancePx, float density) {
        if (progress <= 0f) return -distancePx;
        if (progress >= 1f) return 0f;
        float inv = 1f - progress;
        return -distancePx * (inv * inv * inv);
    }

    private static void cancelRowLanding(View row) {
        ValueAnimator existing = ACTIVE_LANDINGS.remove(row);
        if (existing != null) existing.cancel();
    }

    private static void animateRowLanding(View row, int distance, long startDelayMs) {
        cancelRowLanding(row);
        row.clearAnimation();
        float density = row.getResources().getDisplayMetrics().density;
        row.setTranslationY(-distance);
        ValueAnimator landing = ValueAnimator.ofFloat(0f, 1f);
        landing.setDuration(ROW_LANDING_MS);
        landing.setStartDelay(startDelayMs);
        landing.setInterpolator(new LinearInterpolator());
        landing.addUpdateListener(animation -> {
            float progress = (Float) animation.getAnimatedValue();
            row.setTranslationY(computeLandingOffset(progress, distance, density));
        });
        View.OnAttachStateChangeListener detach = new View.OnAttachStateChangeListener() {
            @Override public void onViewAttachedToWindow(View v) { }
            @Override public void onViewDetachedFromWindow(View v) { landing.cancel(); }
        };
        row.addOnAttachStateChangeListener(detach);
        landing.addListener(new android.animation.AnimatorListenerAdapter() {
            @Override public void onAnimationEnd(android.animation.Animator animation) {
                row.removeOnAttachStateChangeListener(detach);
                if (ACTIVE_LANDINGS.get(row) == landing) ACTIVE_LANDINGS.remove(row);
                row.setTranslationY(0f);
            }
        });
        ACTIVE_LANDINGS.put(row, landing);
        landing.start();
    }

    private static Object rowMessageId(View row, java.lang.reflect.Method getMessage,
            java.lang.reflect.Field idField) {
        if (!getMessage.getDeclaringClass().isInstance(row)) return null;
        try {
            Object message = getMessage.invoke(row);
            return message == null ? null : idField.get(message);
        } catch (ReflectiveOperationException | RuntimeException failure) {
            return null;
        }
    }

    // Canvas port of the particle motion in Telegram Android's ThanosEffect
    // and thanos_vertex / thanos_fragment shaders (TelegramMessenger/Telegram-Android).
    static final class ChatDissolve extends android.graphics.drawable.Drawable {
        final int durationMs;
        private final float fadeLife, dotSize, lift, spread, breakupTime;
        private static final float TIME_SCALE = 1.15f;
        // [Antigravity 2026-12-06] Cap particle count to prevent UI-thread ANR at high density
        static final int MAX_PARTICLES = 4000;
        static final int MAX_PARTICLES_GLASS = 1800;
        private final Bitmap snapshot;
        private final float density;
        private final int tile;
        private final int columns;
        private final float[] vx, vy, dx, dy, life, launchDelay;
        private final android.graphics.Paint paint = new android.graphics.Paint(android.graphics.Paint.FILTER_BITMAP_FLAG);
        private final Rect source = new Rect();
        private final android.graphics.RectF target = new android.graphics.RectF();
        float progress;
        private boolean finished;
        private float simulatedTime;
        private float remainingVisibleMs = Float.POSITIVE_INFINITY;

        ChatDissolve(Bitmap snapshot, Context context) {
            this.snapshot = snapshot;
            density = context.getResources().getDisplayMetrics().density;
            android.content.SharedPreferences prefs = ZenPrefs.of(context);
            int fadeMs = Control.FADE.get(prefs);
            float sweep = Control.SWEEP.get(prefs) / 1000f;
            float variation = Control.LIFETIME_VARIATION.get(prefs) / 1000f;
            lift = 65f * Control.LIFT.get(prefs) / 100f;
            spread = 19f * Control.SPREAD.get(prefs) / 100f;
            dotSize = Control.SIZE.get(prefs) * density / 100f;
            breakupTime = Control.BREAKUP.get(prefs) / 1000f;
            durationMs = fadeMs + Math.round((sweep + variation / 1.2f) / TIME_SCALE * 1000f) + 250;
            fadeLife = 1.2f * TIME_SCALE * fadeMs / 1000f;
            int width = snapshot.getWidth(), height = snapshot.getHeight();
            int maxBudget = app.template.extension.zalo.navigation.ZenLiquidGlass.isActive(context)
                ? MAX_PARTICLES_GLASS : MAX_PARTICLES;
            tile = computeTileSize(width, height, Control.DENSITY.get(prefs), maxBudget);
            float burstSpeed = 26f * density * Control.SPEED.get(prefs) / 100f;
            columns = (width + tile - 1) / tile;
            int count = columns * ((height + tile - 1) / tile);
            vx = new float[count];
            vy = new float[count];
            dx = new float[count];
            dy = new float[count];
            life = new float[count];
            launchDelay = new float[count];
            java.util.Random random = new java.util.Random();
            for (int i = 0; i < count; i++) {
                double direction = random.nextDouble() * 2 * Math.PI;
                float speed = burstSpeed * (1f + random.nextFloat());
                vx[i] = (float) Math.cos(direction) * speed;
                vy[i] = (float) Math.sin(direction) * speed;
                life[i] = fadeLife + variation * random.nextFloat();
                launchDelay[i] = sweep * (i % columns) / columns;
            }
        }

        // [Antigravity 2026-12-06] Pure helper for tile sizing with hard particle budget
        static int computeTileSize(int width, int height, int densityPercent) {
            return computeTileSize(width, height, densityPercent, MAX_PARTICLES);
        }

        static int computeTileSize(int width, int height, int densityPercent, int maxBudget) {
            int resolution = Math.max(1, 80 * densityPercent / 100);
            int byAxis = Math.max(3, (Math.max(width, height) + resolution - 1) / resolution);
            int byBudget = (int) Math.ceil(Math.sqrt((double) Math.max(1, width) * Math.max(1, height) / Math.max(1, maxBudget)));
            return Math.max(byAxis, Math.max(3, byBudget));
        }

        void recycle() {
            if (!snapshot.isRecycled()) snapshot.recycle();
        }

        @Override public void draw(android.graphics.Canvas canvas) {
            if (snapshot.isRecycled()) return;
            Rect bounds = getBounds();
            int width = snapshot.getWidth(), height = snapshot.getHeight();
            float sx = bounds.width() / (float) width, sy = bounds.height() / (float) height;
            float time = progress * durationMs / 1000f * TIME_SCALE;
            float elapsed = time - simulatedTime;
            float stepTime = (time + simulatedTime) / 2;
            float horizontalForce = spread * Math.max(0f, 1f - stepTime / .35f);
            simulatedTime = time;
            finished = true;
            remainingVisibleMs = 0f;
            for (int y = 0; y < height; y += tile) {
                for (int x = 0; x < width; x += tile) {
                    int i = (y / tile) * columns + x / tile;
                    if (life[i] <= 0) continue;
                    float launch = Math.max(0, Math.min(1f, (.1f + stepTime - launchDelay[i]) / .2f));
                    float dt = elapsed * launch;
                    dx[i] += vx[i] * dt;
                    dy[i] += vy[i] * dt;
                    vx[i] += Math.copySign(horizontalForce, vx[i]) * density * dt;
                    vy[i] -= lift * density * dt;
                    life[i] -= 1.2f * dt;
                    if (life[i] <= 0) continue;
                    int alpha = Math.round(255f * Math.min(1f, life[i] / fadeLife));
                    if (alpha == 0) continue;
                    finished = false;
                    float untilFullSpeed = Math.max(0f, launchDelay[i] + .1f - time);
                    remainingVisibleMs = Math.max(remainingVisibleMs,
                        (untilFullSpeed + life[i] / 1.2f) * 1000f / TIME_SCALE);

                    source.set(x, y, Math.min(width, x + tile), Math.min(height, y + tile));
                    target.set(bounds.left + source.left * sx + dx[i], bounds.top + source.top * sy + dy[i],
                        bounds.left + source.right * sx + dx[i], bounds.top + source.bottom * sy + dy[i]);
                    float breakup = breakupTime == 0f ? (time >= launchDelay[i] ? 1f : 0f)
                        : Math.max(0f, Math.min(1f, (time - launchDelay[i]) / breakupTime));
                    target.inset(Math.max(0f, target.width() - dotSize) * breakup / 2f,
                        Math.max(0f, target.height() - dotSize) * breakup / 2f);
                    paint.setAlpha(alpha);
                    canvas.drawBitmap(snapshot, source, target, paint);
                }
            }
        }

        @Override public void setAlpha(int alpha) { }
        @Override public void setColorFilter(android.graphics.ColorFilter filter) { }
        @Override public int getOpacity() { return android.graphics.PixelFormat.TRANSLUCENT; }
    }

}
