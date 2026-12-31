package app.morphe.extension.youtube.videoplayer;

import android.view.View;
import android.view.ViewTreeObserver;
import android.widget.ImageView;

import app.morphe.extension.shared.ui.WindowListeners;
import app.morphe.extension.shared.utils.Logger;
import app.morphe.extension.shared.utils.ResourceUtils;
import app.morphe.extension.shared.utils.Utils;
import app.morphe.extension.youtube.patches.ReloadVideoPatch;
import app.morphe.extension.youtube.settings.Settings;
import app.morphe.extension.youtube.shared.PlayerControlButton;
import app.morphe.extension.youtube.shared.RootView;

@SuppressWarnings("unused")
public final class ReloadVideoButton implements ViewTreeObserver.OnPreDrawListener {
    private final ImageView reload;
    private final View settings;
    private final View controls;
    private final int containerId;
    private View containerStub;
    private View container;
    private View newSettings;

    /** Injection point. */
    public static void initializeButton(View controlsView) {
        try {
            new ReloadVideoButton(controlsView);
        } catch (Exception ex) {
            Logger.printException(() -> "initialize failure", ex);
        }
    }

    private ReloadVideoButton(View controlsView) {
        controls = controlsView;
        settings = Utils.getChildViewByResourceName(controls, "player_overflow_button");
        containerId = ResourceUtils.getIdIdentifier("player_overflow_button_container");
        containerStub = Utils.getChildViewByResourceName(controls, "player_overflow_button_container_stub");
        reload = Utils.getChildViewByResourceName(controls, "morphe_reload_video_button");
        reload.setImageResource(PlayerIcons.topActionId("morphe_reload_video"));
        PlayerControlButton.prepareButton(reload, v -> ReloadVideoPatch.reloadVideo(), null);

        // Reserve the slot before layout so that the first visible frame needs no second layout pass.
        if (Settings.RELOAD_VIDEO.get()) reload.setVisibility(View.INVISIBLE);

        WindowListeners.addWhileAttached(reload,
                tree -> tree.addOnPreDrawListener(this),
                tree -> tree.removeOnPreDrawListener(this));
    }

    // The overflow action can be replaced by a lazily inflated container with its own icon.
    private float settingsAlpha() {
        if (settings != null && settings.isShown()) return settings.getAlpha();
        if (containerId == 0) return 0f;

        if (container == null) {
            // ViewStub stays attached until inflation. Don't search the layout on every hidden frame.
            if (containerStub != null && containerStub.getParent() != null) return 0f;
            containerStub = null;
            container = controls.findViewById(containerId);
            if (container == null) return 0f;
            newSettings = Utils.getChildViewByResourceName(container, "new_player_overflow_button");
        }

        if (!container.isShown()) return 0f;
        if (newSettings == null) return container.getAlpha();
        return newSettings.isShown() ? container.getAlpha() * newSettings.getAlpha() : 0f;
    }

    @Override
    public boolean onPreDraw() {
        // The visibility model and bottom fullscreen button can both change before Settings fades.
        // Sample the actual sibling instead; the shared top layout already applies its own alpha.
        int visibility = View.GONE;
        if (Settings.RELOAD_VIDEO.get() && !RootView.isAdProgressTextVisible()) {
            float alpha = settingsAlpha();
            visibility = alpha > 0f ? View.VISIBLE : View.INVISIBLE;
            if (reload.getAlpha() != alpha) reload.setAlpha(alpha);
        }

        if (reload.getVisibility() != visibility) reload.setVisibility(visibility);
        return true;
    }
}
