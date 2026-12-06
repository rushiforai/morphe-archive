/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */
package app.mix.extension.syncforreddit.settings;

import app.mix.extension.syncforreddit.oauth.OAuthClientSettings;

import android.content.Context;
import android.graphics.drawable.Drawable;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.LinearLayout;

import java.lang.ref.WeakReference;

@SuppressWarnings("unused")
public final class SpoofClientSettingsUi {
    private static WeakReference<Object> fragment = new WeakReference<>(null);

    private SpoofClientSettingsUi() {
    }

    public static void remember(Object value) {
        fragment = new WeakReference<>(value);
        refreshNative(value);
    }

    public static void refresh() {
        new Handler(Looper.getMainLooper()).post(() -> {
            Object current = fragment.get();
            if (current != null) refreshNative(current);
        });
    }

    public static void saveDraft(int field, String value) {
        OAuthClientSettings.saveDraft(field, value);
        refresh();
    }

    public static boolean clickKey(String key) {
        switch (key) {
            case "morphe_client_id" -> click(0);
            case "morphe_user_agent" -> click(1);
            case "morphe_redirect_uri" -> click(2);
            default -> {
                return false;
            }
        }
        return true;
    }

    private static void click(int field) {
        Object current = fragment.get();
        if (current == null) return;
        openNative(current, field);
    }

    public static void attachSaveButton(View root) {
        View top = root;
        while (top.getParent() instanceof View parent) top = parent;
        Context context = root.getContext();
        int resetId = context.getResources().getIdentifier("menu_reset", "id", context.getPackageName());
        int saveIcon = context.getResources().getIdentifier("outline_save_24", "drawable", context.getPackageName());
        if (resetId == 0 || saveIcon == 0) return;
        View reset = top.findViewById(resetId);
        if (reset == null || !(reset.getParent() instanceof ViewGroup container)) return;

        ImageButton button = new ImageButton(context);
        button.setImageResource(saveIcon);
        button.setContentDescription("Save OAuth client settings");
        Drawable background = reset.getBackground();
        if (background != null && background.getConstantState() != null) {
            button.setBackground(background.getConstantState().newDrawable().mutate());
        }
        int size = (int) (48 * root.getResources().getDisplayMetrics().density);
        button.setMinimumWidth(size);
        button.setMinimumHeight(size);
        button.setOnClickListener(view -> {
            OAuthClientSettings.apply();
            refresh();
        });

        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.MATCH_PARENT);
        params.gravity = Gravity.CENTER_VERTICAL;
        container.addView(button, container.indexOfChild(reset), params);
        container.requestLayout();
    }

    private static void openNative(Object owner, int field) {
        Object dialog;
        switch (field) {
            case 0 -> dialog = new ClientIdDialog();
            case 1 -> dialog = new UserAgentDialog();
            case 2 -> dialog = new RedirectUriDialog();
            default -> { return; }
        }
        SettingsUiBridge.showNative(owner, dialog);
    }

    // Replaced at patch time with Sync's preference APIs.
    public static void refreshNative(Object owner) {
        throw new UnsupportedOperationException();
    }

    public static class PreferenceClickListener {
    }

    public static class SpoofFragment {
    }

    public static class ClientIdDialog {
    }

    public static class UserAgentDialog {
    }

    public static class RedirectUriDialog {
    }
}
