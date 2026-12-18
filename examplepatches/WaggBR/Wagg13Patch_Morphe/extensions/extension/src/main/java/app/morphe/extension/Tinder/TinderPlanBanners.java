package app.morphe.extension.tinder.patches;

import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;

import java.lang.reflect.Method;

/**
 * Esconde banners promocionais Gold em telas de Settings.
 *
 * <p>O banner de "premium preferences" (TINDER GOLD / "Get better matches
 * with premium preferences") é um {@code ComposeView} com id
 * {@code compose_preferences_banner} dentro do layout de discovery
 * preferences embutido na tela de Settings. O binder da tela liga a
 * visibilidade dele de forma assíncrona (coleta de estado depois do
 * {@code onViewCreated} e a cada nova emissão), então esconder uma vez não
 * basta: a varredura se repete enquanto a view do fragmento estiver anexada
 * e recoloca o banner em GONE sempre que ele reaparece.
 */
public final class TinderPlanBanners {
    private static final String TAG = "TinderPlanBanners";
    private static final long RETRY_MS = 500;

    private TinderPlanBanners() {
    }

    public static void hideDiscoveryPrefsBanner(Object fragment) {
        if (fragment == null) return;
        try {
            View root = resolveFragmentView(fragment);
            if (root == null) return;
            new Handler(Looper.getMainLooper()).post(() -> hideWhileAttached(root));
        } catch (Throwable e) {
            Log.w(TAG, "hideDiscoveryPrefsBanner failed", e);
        }
    }

    private static void hideWhileAttached(View root) {
        try {
            if (root.getContext() != null) {
                int id = root.getContext().getResources().getIdentifier(
                        "compose_preferences_banner", "id", root.getContext().getPackageName());
                View banner = id != 0 ? root.findViewById(id) : null;
                if (banner != null && banner.getVisibility() != View.GONE) {
                    banner.setVisibility(View.GONE);
                    Log.i(TAG, "compose_preferences_banner hidden");
                }
            }
            if (root.isAttachedToWindow() || root.getParent() != null) {
                root.postDelayed(() -> hideWhileAttached(root), RETRY_MS);
            }
        } catch (Throwable e) {
            Log.w(TAG, "hideWhileAttached failed", e);
        }
    }

    private static View resolveFragmentView(Object fragment) {
        try {
            Method getView = fragment.getClass().getMethod("getView");
            Object view = getView.invoke(fragment);
            if (view instanceof View) {
                View v = (View) view;
                if (v instanceof ViewGroup || v.getParent() != null) return v;
                return v;
            }
        } catch (Throwable ignored) {
        }
        return null;
    }
}
