/*
 * Copyright 2026 HushGram contributors
 * https://github.com/SysAdminDoc/HushGram
 */
package app.hushgram.extension.instagram.misc;

import android.graphics.Bitmap;
import android.graphics.BlendMode;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.RenderEffect;
import android.graphics.Shader;
import android.os.Build;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;

import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;

import app.hushgram.extension.instagram.settings.FamilyNames;
import app.hushgram.extension.shared.diagnostics.HookStatus;

/**
 * The blur right behind a clear sheet's glass panel, and nowhere else (Muthu build). The reel's seek bar and the tab
 * bar showed sharp through the share sheet's row of apps, mixed up with its buttons.
 *
 * <p>Each view drawn before the sheet that reaches under the panel gets a render effect of its own: itself, with
 * itself blurred and cut to the panel's shape over it. Nothing is drawn twice, so a playing reel blurs as it plays.
 * It needs Android 12 and the GPU. A screen holding a SurfaceView is left alone, as under a glass sheet, and the
 * panel is then tinted firmer instead ({@link #blurs}).
 */
final class ClearBackdrop {
    static final String COUNT_BLURS = "screens blurred behind a clear sheet's buttons";
    static final int BLUR_DP = 28;
    /** How far up from the sheet's holder the screens under it are looked for. */
    private static final int DEPTH = GlassScreens.BEHIND_DEPTH;

    private static final class Behind {
        final WeakReference<View> view;
        final Rect at = new Rect();

        Behind(View view) {
            this.view = new WeakReference<>(view);
        }
    }

    private static final List<Behind> BEHIND = new ArrayList<>();
    private static boolean looked;
    @Nullable private static Bitmap shape;

    private ClearBackdrop() {
    }

    static boolean on() {
        return looked;
    }

    /** Whether something under the panel is blurred now. */
    static boolean blurs() {
        return !BEHIND.isEmpty();
    }

    /** Blurs what's under [panel], rounded [radius] pixels at its top, of the screens drawn before [holder]. */
    static void follow(View holder, View panel, float radius) {
        if (!looked) {
            looked = true;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && GlassScreens.canBlur(holder)) look(holder);
            if (!BEHIND.isEmpty()) HookStatus.counted(FamilyNames.GLASS_TAB_BAR, COUNT_BLURS);
        }
        if (BEHIND.isEmpty() || Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return;
        int[] place = new int[2];
        panel.getLocationInWindow(place);
        int left = place[0];
        int top = place[1];
        for (Behind behind : BEHIND) {
            View view = behind.view.get();
            if (view == null) continue;
            view.getLocationInWindow(place);
            Rect at = new Rect(0, 0, panel.getWidth(), panel.getHeight());
            at.offset(left - place[0], top - place[1]);
            if (at.equals(behind.at)) continue;
            behind.at.set(at);
            Effect.put(view, shape(panel.getWidth(), panel.getHeight(), radius), at, BLUR_DP * density(view));
        }
    }

    /** The views drawn before the way up from [holder] that hold views of their own: the screen, its tab bar. */
    private static void look(View holder) {
        View at = holder;
        for (int depth = 0; depth < DEPTH; depth++) {
            ViewParent up = at.getParent();
            if (!(up instanceof ViewGroup)) return;
            ViewGroup parent = (ViewGroup) up;
            for (int i = 0, index = parent.indexOfChild(at); i < index; i++) {
                View child = parent.getChildAt(i);
                if (!(child instanceof ViewGroup) || child.getVisibility() != View.VISIBLE || child.getWidth() <= 0
                        || child.getHeight() <= 0 || GlassScreens.holdsSurface(child)) continue;
                BEHIND.add(new Behind(child));
            }
            at = parent;
        }
    }

    static void takeOff() {
        if (!looked) return;
        looked = false;
        for (Behind behind : BEHIND) {
            View view = behind.view.get();
            // One it never came under keeps whatever effect it has.
            if (view != null && !behind.at.isEmpty() && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) Effect.clear(view);
        }
        BEHIND.clear();
        shape = null;
    }

    static int countForTests() {
        return BEHIND.size();
    }

    @Nullable
    static Rect placeForTests(View view) {
        for (Behind behind : BEHIND) if (behind.view.get() == view) return behind.at;
        return null;
    }

    private static float density(View view) {
        return view.getResources().getDisplayMetrics().density;
    }

    /** The panel's shape, solid: rounded at its top, kept while its size stays. */
    private static Bitmap shape(int width, int height, float radius) {
        Bitmap had = shape;
        if (had != null && had.getWidth() == width && had.getHeight() == height) return had;
        Bitmap made = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
        new Canvas(made).drawRoundRect(0f, 0f, width, height + radius * 2f, radius, radius, new Paint(Paint.ANTI_ALIAS_FLAG));
        shape = made;
        return made;
    }

    /** Kept apart so nothing older than Android 12 loads the effects. */
    @RequiresApi(Build.VERSION_CODES.S)
    private static final class Effect {
        private Effect() {
        }

        static void put(View view, Bitmap shape, Rect at, float radius) {
            RenderEffect blurred = RenderEffect.createBlurEffect(radius, radius, Shader.TileMode.CLAMP);
            RenderEffect mask = RenderEffect.createBitmapEffect(shape, null, at);
            RenderEffect cut = RenderEffect.createBlendModeEffect(mask, blurred, BlendMode.SRC_IN);
            RenderEffect whole = RenderEffect.createOffsetEffect(0f, 0f);
            view.setRenderEffect(RenderEffect.createBlendModeEffect(whole, cut, BlendMode.SRC_OVER));
        }

        static void clear(View view) {
            view.setRenderEffect(null);
        }
    }
}
