package app.ra1nify.f4t.extension.keyboard;

import android.graphics.RectF;
import android.util.Log;
import android.os.SystemClock;
import android.view.View;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

/** Per-key rect resolution via the patch-baked chain. */
public final class PerKeyBounds {

    private static final String TAG = "F4TPerKeyBounds";

    private static volatile String[] config;
    private static volatile Resolved resolved;
    private static volatile boolean resolveFailed;
    private static volatile boolean failureLogged;
    private static volatile long lastResolveFailMs;
    private static final long RESOLVE_RETRY_MS = 5000L;
    private static volatile int[] lockedOrder;
    private static volatile Class<?> cachedBodyClass;
    private static volatile Method cachedDrawRefreshSetter;
    private static volatile boolean drawRefreshSetterResolved;

    private PerKeyBounds() {
    }

    /** Called from the patched Application.onCreate with a '|'-joined descriptor payload. */
    public static void configure(String packed) {
        if (packed == null) return;
        String[] parts = packed.split("\\|", -1);
        if (parts.length != 12) {
            Log.w(TAG, "Invalid per-key configure payload (" + parts.length + " fields)");
            return;
        }
        config = parts;
        resolved = null;
        resolveFailed = false;
        lastResolveFailMs = 0L;
        lockedOrder = null;
        cachedBodyClass = null;
        cachedDrawRefreshSetter = null;
        drawRefreshSetterResolved = false;
    }

    /** Exact key rect in keyboardView-local coordinates, or null when unavailable. */
    public static RectF boundsFor(View view, float localX, float localY) {
        Target target = targetFor(view, localX, localY);
        return target != null ? target.bounds : null;
    }

    /** Exact key entity plus rect, or null when unavailable. */
    public static Target targetFor(View view, float localX, float localY) {
        try {
            Resolved resolvedTarget = resolve(view);
            if (resolvedTarget == null) return null;
            Object model = resolvedTarget.getter.invoke(view);
            if (model == null) return null;
            Object entity = resolvedTarget.hitTest.invoke(model, (int) localX, (int) localY);
            if (entity == null) return null;
            Resolved target = resolvedTarget;

            int[] raw = new int[4];
            for (int i = 0; i < 4; i++) raw[i] = target.fields[i].getInt(entity);

            int[] order = lockedOrder;
            if (order == null) {
                order = resolveOrder(view, localX, localY, raw);
                if (order == null) return null;
                lockedOrder = order;
            }
            float left = raw[order[0]];
            float right = raw[order[1]];
            float top = raw[order[2]];
            float bottom = raw[order[3]];
            if (right <= left || bottom <= top) return null;
            return new Target(entity, new RectF(left, top, right, bottom));
        } catch (Throwable t) {
            logOnce("Per-key bounds lookup failed; falling back to estimates", t);
            return null;
        }
    }

    private static Resolved resolve(View view) {
        Resolved current = resolved;
        if (current != null) return current;
        if (config == null) return null;
        if (resolveFailed && SystemClock.uptimeMillis() - lastResolveFailMs < RESOLVE_RETRY_MS) {
            return null;
        }
        synchronized (PerKeyBounds.class) {
            if (resolved != null) return resolved;
            if (config == null) return null;
            if (resolveFailed
                    && SystemClock.uptimeMillis() - lastResolveFailMs < RESOLVE_RETRY_MS) {
                return null;
            }
            try {
                String[] cfg = config;
                ClassLoader loader = view.getClass().getClassLoader();
                Class<?> viewClass = Class.forName(cfg[0], false, loader);
                Method getter = viewClass.getDeclaredMethod(cfg[1]);
                getter.setAccessible(true);
                Class<?> modelClass = Class.forName(cfg[2], false, loader);
                Method hitTest = modelClass.getDeclaredMethod(cfg[3], int.class, int.class);
                hitTest.setAccessible(true);
                Class<?> entityClass = Class.forName(cfg[4], false, loader);
                Field[] fields = new Field[4];
                for (int i = 0; i < 4; i++) {
                    fields[i] = entityClass.getDeclaredField(cfg[5 + i]);
                    fields[i].setAccessible(true);
                }
                Method redraw = null;
                String redrawKind = cfg.length > 10 ? cfg[10] : "";
                String redrawName = cfg.length > 9 ? cfg[9] : "";
                if (redrawName != null && !redrawName.isEmpty()) {
                    try {
                        redraw = "entity".equals(redrawKind)
                                ? viewClass.getDeclaredMethod(redrawName, entityClass)
                                : viewClass.getDeclaredMethod(redrawName);
                        redraw.setAccessible(true);
                    } catch (Throwable ignored) {
                        redraw = null;
                    }
                }
                Method drawMethod = null;
                String drawName = cfg.length > 11 ? cfg[11] : "";
                if (drawName != null && !drawName.isEmpty()) {
                    try {
                        drawMethod = viewClass.getDeclaredMethod(drawName,
                                android.graphics.Canvas.class, entityClass);
                        drawMethod.setAccessible(true);
                    } catch (Throwable ignored) {
                        drawMethod = null;
                    }
                }
                Resolved created = new Resolved(getter, hitTest, fields, redraw, drawMethod);
                if (KeyboardEntry.isDiagLogging()) {
                    Log.i(TAG, "resolved drawMethod=" + (drawMethod != null)
                            + " redraw=" + (redraw != null));
                }
                resolveFailed = false;
                resolved = created;
                return created;
            } catch (Throwable t) {
                resolveFailed = true;
                lastResolveFailMs = SystemClock.uptimeMillis();
                logOnce("Per-key chain restore failed; effects/sounds use estimates", t);
                return null;
            }
        }
    }

    private static int[] resolveOrder(View view, float x, float y, int[] raw) {
        int[] declared = {0, 1, 2, 3};
        if (validate(view, x, y, raw, declared)) return declared;
        List<int[]> permutations = new ArrayList<>();
        permute(new int[]{0, 1, 2, 3}, 0, permutations);
        int[] found = null;
        int count = 0;
        for (int[] order : permutations) {
            if (java.util.Arrays.equals(order, declared)) continue;
            if (!validate(view, x, y, raw, order)) continue;
            count++;
            if (found == null) found = order;
            if (count > 1) break;
        }
        return count == 1 ? found : null;
    }

    private static void permute(int[] idx, int start, List<int[]> out) {
        if (start == idx.length) {
            out.add(idx.clone());
            return;
        }
        for (int i = start; i < idx.length; i++) {
            int tmp = idx[start];
            idx[start] = idx[i];
            idx[i] = tmp;
            permute(idx, start + 1, out);
            tmp = idx[start];
            idx[start] = idx[i];
            idx[i] = tmp;
        }
    }

    private static boolean validate(View view, float x, float y, int[] raw, int[] order) {
        float vw = view.getWidth();
        float vh = view.getHeight();
        if (vw <= 0f || vh <= 0f) return false;
        float left = raw[order[0]];
        float right = raw[order[1]];
        float top = raw[order[2]];
        float bottom = raw[order[3]];
        if (right <= left || bottom <= top) return false;
        float w = right - left;
        float h = bottom - top;
        float tolX = w * 0.12f;
        float tolY = h * 0.12f;
        boolean contains = x >= left - tolX && x <= right + tolX
                && y >= top - tolY && y <= bottom + tolY;
        boolean smallEnough = w <= vw * 0.40f && h <= vh * 0.60f;
        boolean inRange = left >= -vw * 0.20f && right <= vw * 1.20f
                && top >= -vh * 0.20f && bottom <= vh * 1.20f;
        return contains && smallEnough && inRange;
    }

    /** Live key entity at a point, or null when unknown. */
    public static Object entityAt(View view, float localX, float localY) {
        try {
            Resolved current = resolved;
            if (current == null || view == null) return null;
            Object model = current.getter.invoke(view);
            if (model == null) return null;
            return current.hitTest.invoke(model, (int) localX, (int) localY);
        } catch (Throwable ignored) {
            return null;
        }
    }

    /** True when the view is the resolved keyboard body or a subclass of it. */
    public static boolean isKeyboardBody(View view) {
        try {
            String[] cfg = config;
            if (cfg == null || cfg.length == 0 || view == null) return false;
            Class<?> body = cachedBodyClass;
            if (body == null) {
                synchronized (PerKeyBounds.class) {
                    body = cachedBodyClass;
                    if (body == null) {
                        body = Class.forName(cfg[0], false, view.getClass().getClassLoader());
                        cachedBodyClass = body;
                    }
                }
            }
            return body.isAssignableFrom(view.getClass());
        } catch (Throwable ignored) {
            return false;
        }
    }

    /** Entity identity/geometry match used by motion tracking; false until the order locks. */
    public static boolean matchesBounds(Object entity, RectF bounds) {
        try {
            int[] order = lockedOrder;
            Resolved current = resolved;
            if (order == null || current == null || entity == null || bounds == null) return false;
            if (current.fields[order[0]].getInt(entity) != bounds.left) return false;
            if (current.fields[order[1]].getInt(entity) != bounds.right) return false;
            if (current.fields[order[2]].getInt(entity) != bounds.top) return false;
            return current.fields[order[3]].getInt(entity) == bounds.bottom;
        } catch (Throwable t) {
            return false;
        }
    }

    /** Redraws one key face on the given canvas via the baked per-key draw method. */
    public static void requestKeyDraw(View view, android.graphics.Canvas canvas, Object entity) {
        try {
            Resolved current = resolved;
            if (current == null || current.drawMethod == null || view == null
                    || canvas == null || entity == null) return;
            current.drawMethod.invoke(view, canvas, entity);
        } catch (Throwable ignored) {
        }
    }

    /**
     * Per-key redraw request via the baked redraw entry.
     *
     * Returns false without touching the view when no redraw entry exists, so callers can
     * count consecutive failures; a failed invoke falls back to invalidation.
     */
    public static boolean requestRedraw(View view, Object entity) {
        if (view == null) return false;
        try {
            Resolved current = resolved;
            if (current == null || current.redrawMethod == null) return false;
            int params = current.redrawMethod.getParameterTypes().length;
            if (params == 1 && entity != null) {
                current.redrawMethod.invoke(view, entity);
            } else if (params == 0) {
                current.redrawMethod.invoke(view);
            } else {
                view.invalidate();
            }
            invalidateParent(view);
            return true;
        } catch (Throwable t) {
            logOnce("Per-key redraw request failed; falling back to invalidate", t);
            try {
                view.invalidate();
                invalidateParent(view);
            } catch (Throwable ignored) {
            }
            return true;
        }
    }

    /** Forces a full buffer rebuild on the next draw via the host draw-refresh setter. */
    public static boolean requestFullRedraw(View view) {
        if (view == null) return false;
        try {
            Method setter = cachedDrawRefreshSetter;
            if (!drawRefreshSetterResolved) {
                synchronized (PerKeyBounds.class) {
                    if (!drawRefreshSetterResolved) {
                        Method found = null;
                        Class<?> type = view.getClass();
                        while (type != null && found == null) {
                            try {
                                found = type.getDeclaredMethod("setDrawRefresh", boolean.class);
                            } catch (Throwable ignored) {
                                type = type.getSuperclass();
                            }
                        }
                        if (found != null) found.setAccessible(true);
                        cachedDrawRefreshSetter = found;
                        drawRefreshSetterResolved = true;
                        setter = found;
                    }
                }
            }
            if (setter != null) {
                setter.invoke(view, true);
                invalidateParent(view);
                return true;
            }
        } catch (Throwable t) {
            logOnce("Full redraw request failed; falling back to invalidate", t);
        }
        try {
            view.invalidate();
            invalidateParent(view);
        } catch (Throwable ignored) {
        }
        return false;
    }

    private static void invalidateParent(View view) {
        try {
            if (view.getParent() instanceof View) {
                ((View) view.getParent()).invalidate();
            }
        } catch (Throwable ignored) {
        }
    }

    private static void logOnce(String message, Throwable t) {
        if (!failureLogged) {
            failureLogged = true;
            Log.w(TAG, message, t);
        }
    }

    /** A resolved key: host entity plus its local rect. */
    public static final class Target {
        public final Object entity;
        public final RectF bounds;

        Target(Object entity, RectF bounds) {
            this.entity = entity;
            this.bounds = bounds;
        }
    }

    private static final class Resolved {
        final Method getter;
        final Method hitTest;
        final Field[] fields;
        final Method redrawMethod;
        final Method drawMethod;

        Resolved(Method getter, Method hitTest, Field[] fields, Method redrawMethod, Method drawMethod) {
            this.getter = getter;
            this.hitTest = hitTest;
            this.fields = fields;
            this.redrawMethod = redrawMethod;
            this.drawMethod = drawMethod;
        }
    }
}
