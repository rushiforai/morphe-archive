package app.template.extension.zalo.messages;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Rect;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.Animation;
import android.view.animation.LinearInterpolator;
import android.view.animation.Transformation;
import app.template.extension.zalo.settings.ZenPrefs;

public final class ThanosEffect {
    private static final int ROW_LANDING_MS = 260;
    private static final String TAG = "ZenThanos";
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

        public int get(android.content.SharedPreferences prefs) {
            return Math.max(min, Math.min(max, prefs.getInt("thanos_" + name().toLowerCase(java.util.Locale.ROOT), initial)));
        }

        public void set(android.content.SharedPreferences prefs, int value) {
            prefs.edit().putInt("thanos_" + name().toLowerCase(java.util.Locale.ROOT), value).apply();
        }
    }

    private ThanosEffect() {}

    public static boolean isEnabled(Context context) {
        return !ZenPrefs.stockAppearance(context)
            && ZenPrefs.of(context).getBoolean(ZenPrefs.THANOS_EFFECT, true);
    }

    public static void animateBackSurface(View page) {
        if (!isEnabled(page.getContext()) || !android.animation.ValueAnimator.areAnimatorsEnabled()
                || !(page.getRootView() instanceof ViewGroup)) return;
        ViewGroup overlayHost = (ViewGroup) page.getRootView();
        Rect visible = new Rect();
        if (!page.getLocalVisibleRect(visible) || visible.isEmpty()) return;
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
            return;
        }

        page.getLocationOnScreen(position);
        visible.offset(position[0], position[1]);
        overlayHost.getLocationOnScreen(position);
        visible.offset(-position[0], -position[1]);
        ChatDissolve particles = new ChatDissolve(bitmap, page.getContext());
        particles.setBounds(visible);
        overlayHost.getOverlay().add(particles);
        android.animation.ValueAnimator animation = android.animation.ValueAnimator.ofFloat(0f, 1f);
        animation.setDuration(particles.durationMs);
        animation.setInterpolator(new LinearInterpolator());
        animation.addUpdateListener(frame -> {
            particles.progress = (Float) frame.getAnimatedValue();
            particles.invalidateSelf();
        });
        animation.addListener(new android.animation.AnimatorListenerAdapter() {
            @Override public void onAnimationEnd(android.animation.Animator ended) {
                overlayHost.getOverlay().remove(particles);
            }
        });
        animation.start();
    }

    public static boolean deleteForMeImmediately(Object dialog, Object selected) {
        if (dialog == null || selected == null) return false;
        try {
            Object presenter = dialog.getClass().getField("A1").get(dialog);
            if (presenter == null) return false;
            Class<?> message = Class.forName("vv3", false, dialog.getClass().getClassLoader());
            boolean multiple = selected instanceof java.util.List;
            Object pendingSelection = selected;
            if (multiple) {
                java.util.List<?> messages = new java.util.ArrayList<>((java.util.List<?>) selected);
                if (messages.isEmpty() || !messages.stream().allMatch(message::isInstance)) return false;
                pendingSelection = messages;
            } else if (!message.isInstance(selected)) {
                return false;
            }
            java.lang.reflect.Method delete = presenter.getClass().getMethod("P4", Object.class,
                boolean.class, boolean.class);
            Object selection = pendingSelection;
            // Let Zalo finish the dialog navigation before deletion updates the chat.
            return new Handler(Looper.getMainLooper()).post(() -> {
                try {
                    delete.invoke(presenter, selection, false, multiple);
                } catch (ReflectiveOperationException | RuntimeException failure) {
                    Log.w(TAG, "Could not delete messages directly", failure);
                }
            });
        } catch (ReflectiveOperationException | RuntimeException failure) {
            Log.w(TAG, "Could not delete messages directly", failure);
            return false;
        }
    }

    public static void captureDeletedMessages(Object presenter, Object selected) {
        if (presenter == null || selected == null || !android.animation.ValueAnimator.areAnimatorsEnabled()) return;
        try {
            ClassLoader loader = presenter.getClass().getClassLoader();
            Class<?> messageType = Class.forName("vv3", false, loader);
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
            java.lang.reflect.Method getMessage = Class.forName("if4", false, loader).getMethod("getMessage");
            java.util.Map<View, ChatDissolve> effects = new java.util.LinkedHashMap<>();
            for (int i = 0; i < list.getChildCount(); i++) {
                View row = list.getChildAt(i);
                if (!getMessage.getDeclaringClass().isInstance(row)) continue;
                Object message = getMessage.invoke(row);
                if (message == null || !ids.contains(idField.get(message))) continue;
                ChatDissolve effect = captureDeletedRow(root, row);
                if (effect != null) effects.put(row, effect);
            }
            if (!effects.isEmpty()) playDeletion(root, list, suppressLayout, effects, getMessage, idField, ids);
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
            java.lang.reflect.Field idField, java.util.Set<Object> removedIds) throws ReflectiveOperationException {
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
            effects.values().forEach(root.getOverlay()::remove);
            if (!originalAlphas.isEmpty()) releaseLayout.run();
        };
        Runnable startLanding = () -> {
            try {
                animateRowsAfterDeletion(list, getMessage, idField, removedIds);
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
        motion.addListener(new android.animation.AnimatorListenerAdapter() {
            private boolean canceled;
            @Override public void onAnimationCancel(android.animation.Animator animation) { canceled = true; }
            @Override public void onAnimationEnd(android.animation.Animator animation) {
                try {
                    if (!canceled && !originalAlphas.isEmpty() && list.isAttachedToWindow()) startLanding.run();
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
        } catch (RuntimeException failure) {
            finish.run();
            throw failure;
        }
    }

    private static void animateRowsAfterDeletion(ViewGroup list, java.lang.reflect.Method getMessage,
            java.lang.reflect.Field idField, java.util.Set<Object> removedIds) {
        java.util.Map<Object, Integer> previousTops = new java.util.HashMap<>();
        for (int index = 0; index < list.getChildCount(); index++) {
            View row = list.getChildAt(index);
            Object id = rowMessageId(row, getMessage, idField);
            if (id != null && !removedIds.contains(id)) previousTops.put(id, row.getTop());
        }
        android.view.ViewTreeObserver observer = list.getViewTreeObserver();
        if (previousTops.isEmpty() || !observer.isAlive()) return;
        observer.addOnPreDrawListener(new android.view.ViewTreeObserver.OnPreDrawListener() {
            @Override public boolean onPreDraw() {
                if (observer.isAlive()) observer.removeOnPreDrawListener(this);
                else if (list.getViewTreeObserver().isAlive()) list.getViewTreeObserver().removeOnPreDrawListener(this);
                if (!list.isAttachedToWindow() || !list.isShown()) return true;
                for (int index = 0; index < list.getChildCount(); index++) {
                    View row = list.getChildAt(index);
                    Integer previousTop = previousTops.get(rowMessageId(row, getMessage, idField));
                    if (previousTop == null || row.getTop() <= previousTop) continue;
                    animateRowLanding(row, row.getTop() - previousTop);
                }
                return true;
            }
        });
    }

    private static void animateRowLanding(View row, int distance) {
        float impact = Math.min(1f, distance / (24f * row.getResources().getDisplayMetrics().density));
        float pivotX = row.getWidth() / 2f;
        float pivotY = row.getHeight();
        final float touchdown = .52f;
        final float compressionEnd = .72f;
        Animation landing = new Animation() {
            @Override protected void applyTransformation(float progress, Transformation transformation) {
                if (progress < touchdown) {
                    float fall = progress / touchdown;
                    transformation.getMatrix().setTranslate(0f, -distance * (1f - fall * fall));
                    return;
                }
                float compression;
                if (progress < compressionEnd) {
                    float contact = (progress - touchdown) / (compressionEnd - touchdown);
                    compression = 1f - (1f - contact) * (1f - contact);
                } else {
                    float remaining = (1f - progress) / (1f - compressionEnd);
                    compression = remaining * remaining;
                }
                transformation.getMatrix().setScale(1f + .025f * impact * compression,
                    1f - .08f * impact * compression, pivotX, pivotY);
            }
        };
        landing.setDuration(ROW_LANDING_MS);
        landing.setInterpolator(new LinearInterpolator());
        row.startAnimation(landing);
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
            int resolution = 80 * Control.DENSITY.get(prefs) / 100;
            tile = Math.max(3, (Math.max(width, height) + resolution - 1) / resolution);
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

        @Override public void draw(android.graphics.Canvas canvas) {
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
