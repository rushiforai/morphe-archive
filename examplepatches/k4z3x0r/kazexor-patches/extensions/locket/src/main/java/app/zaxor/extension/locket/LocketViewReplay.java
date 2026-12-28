/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.locket;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.TextView;
import android.widget.Toast;

import app.zaxor.aurora.AuroraI18n;

import java.lang.ref.WeakReference;
import java.lang.reflect.Method;

/** Sends, on request, the one view report Ghost Mode held back, by re-running the host's own call. */
final class LocketViewReplay {
    private static volatile Object allowed;
    private static WeakReference<View> chip = new WeakReference<>(null);

    private LocketViewReplay() {}

    static boolean isReplay(Object call) {
        return call != null && call == allowed;
    }

    static void offer(Object call) {
        new Handler(Looper.getMainLooper()).post(() -> show(call));
    }

    /**
     * Copies the suspended host lambda with our own continuation and starts it. The lambda's base class
     * and the continuation interface are renamed by R8, so both are found through {@code create}.
     */
    static void replay(Object call, java.util.function.Consumer<Object> done) throws ReflectiveOperationException {
        Method create = null;
        for (Method method : call.getClass().getMethods()) {
            Class<?>[] types = method.getParameterTypes();
            if (method.getName().equals("create") && types.length == 1 && types[0].isInterface()) create = method;
        }
        if (create == null) throw new NoSuchMethodException("create");
        Class<?> continuation = create.getParameterTypes()[0];
        Method resume = null;
        for (Method method : continuation.getMethods()) {
            if (method.getParameterCount() == 1) resume = method;
        }
        if (resume == null) throw new NoSuchMethodException("continuation");
        Object completion = LocketContinuations.of(continuation, value -> {
            allowed = null;
            done.accept(value);
        });
        create.setAccessible(true);
        Object copy = create.invoke(call, completion);
        allowed = copy;
        resume.setAccessible(true);
        resume.invoke(copy, new Object[] {null});
    }

    private static void show(Object call) {
        Activity activity = LocketRuntime.foregroundActivity();
        if (activity == null) return;
        View decor = activity.getWindow().getDecorView();
        if (!(decor instanceof ViewGroup)) return;
        dismiss();
        float density = activity.getResources().getDisplayMetrics().density;
        TextView view = new TextView(activity);
        view.setText(AuroraI18n.localize("Mark as viewed", "Đánh dấu đã xem"));
        view.setTextColor(Color.BLACK);
        view.setTextSize(14);
        int side = Math.round(18 * density);
        view.setPadding(side, side * 2 / 3, side, side * 2 / 3);
        GradientDrawable pill = new GradientDrawable();
        pill.setColor(0xFFFFB800);
        pill.setCornerRadius(100 * density);
        view.setBackground(pill);
        view.setOnClickListener(clicked -> {
            dismiss();
            send(activity, call);
        });
        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.TOP | Gravity.CENTER_HORIZONTAL);
        params.topMargin = Math.round(96 * density);
        ((ViewGroup) decor).addView(view, params);
        chip = new WeakReference<>(view);
        view.postDelayed(() -> remove(view), 6000);
    }

    private static void send(Activity activity, Object call) {
        Handler main = new Handler(Looper.getMainLooper());
        try {
            replay(call, result -> main.post(() -> toast(activity, Boolean.TRUE.equals(result))));
        } catch (ReflectiveOperationException | RuntimeException unavailable) {
            allowed = null;
            toast(activity, false);
        }
    }

    private static void toast(Activity activity, boolean sent) {
        Toast.makeText(activity, sent
                ? AuroraI18n.localize("Marked as viewed", "Đã đánh dấu đã xem")
                : AuroraI18n.localize("Could not mark as viewed", "Không đánh dấu được"), Toast.LENGTH_SHORT).show();
    }

    private static void dismiss() {
        remove(chip.get());
    }

    private static void remove(View view) {
        if (view != null && view.getParent() instanceof ViewGroup) ((ViewGroup) view.getParent()).removeView(view);
    }
}
