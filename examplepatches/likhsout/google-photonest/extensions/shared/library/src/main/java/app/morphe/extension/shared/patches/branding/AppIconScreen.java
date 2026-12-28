package app.morphe.extension.shared.patches.branding;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.graphics.Outline;
import android.graphics.drawable.Drawable;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Toast;

import app.morphe.extension.shared.Utils;
import app.morphe.extension.shared.settings.MorpheUiPrimitives;
import app.morphe.extension.shared.settings.MorpheUiPrimitives.Theme;

/** Picker for the launcher icon. Nothing changes until the user presses Apply. */
public final class AppIconScreen {

    static final String NOTE = "Your launcher may take a few seconds to show the new icon. A shortcut already on your home screen "
            + "may disappear and need to be added again. Google Photos restarts once so the new icon is picked up everywhere. "
            + "Only the launcher icon changes; the logo inside the app stays as patched.";

    /** Long enough for the toast to show and the package manager to settle. */
    static final long RESTART_DELAY_MS = 900L;

    private AppIconScreen() {}

    public static void show(Activity activity, Theme theme, Runnable onChanged) {
        if (!AppIconSwitcher.isAvailable(activity)) {
            Toast.makeText(activity, "The icon switcher is not part of this build", Toast.LENGTH_SHORT).show();
            return;
        }
        final float d = activity.getResources().getDisplayMetrics().density;
        final Context app = activity.getApplicationContext();
        final String[] styles = AppIconPlanner.styles();
        final String[] keys = new String[styles.length + 1];
        keys[0] = AppIconPlanner.STYLE_DEFAULT;
        System.arraycopy(styles, 0, keys, 1, styles.length);
        final String[] selected = {AppIconSwitcher.current(activity)};
        final String applied = selected[0];

        android.util.DisplayMetrics dm = activity.getResources().getDisplayMetrics();
        ScrollView scroll = MorpheUiPrimitives.fadedScroll(activity, d, Math.max(240, (int) (dm.heightPixels / d * 0.6f)));
        LinearLayout layout = MorpheUiPrimitives.pad(MorpheUiPrimitives.col(activity),
                MorpheUiPrimitives.dp(d, 20), MorpheUiPrimitives.dp(d, 4), MorpheUiPrimitives.dp(d, 20), MorpheUiPrimitives.dp(d, 12));
        scroll.addView(layout);

        final LinearLayout[] cards = new LinearLayout[keys.length];
        final Runnable refresh = () -> {
            for (int i = 0; i < keys.length; i++) {
                boolean isSel = keys[i].equals(selected[0]);
                cards[i].setBackground(MorpheUiPrimitives.outlinedDrawable(
                        isSel ? (theme.isDark ? 0x284CDAC6 : 0x1A006A60) : theme.surfaceContainer,
                        isSel ? theme.primary : (theme.isDark ? 0x22FFFFFF : 0x14000000),
                        MorpheUiPrimitives.dp(d, isSel ? 2 : 1), 14 * d));
            }
        };
        for (int i = 0; i < keys.length; i++) {
            final String key = keys[i];
            LinearLayout card = MorpheUiPrimitives.pad(MorpheUiPrimitives.row(activity), MorpheUiPrimitives.dp(d, 12), MorpheUiPrimitives.dp(d, 10));
            card.setGravity(Gravity.CENTER_VERTICAL);
            card.setClickable(true);
            card.setFocusable(true);
            ImageView icon = new ImageView(activity);
            Drawable preview = AppIconSwitcher.preview(activity, key);
            if (preview != null) icon.setImageDrawable(preview);
            // The system hands back the default icon and the style icons in different shapes, so every
            // preview is clipped to the same circle.
            icon.setScaleType(ImageView.ScaleType.CENTER_CROP);
            icon.setOutlineProvider(new ViewOutlineProvider() {
                @Override public void getOutline(View view, Outline outline) { outline.setOval(0, 0, view.getWidth(), view.getHeight()); }
            });
            icon.setClipToOutline(true);
            int size = MorpheUiPrimitives.dp(d, 48);
            card.addView(icon, MorpheUiPrimitives.margins(MorpheUiPrimitives.lp(size, size), 0, 0, MorpheUiPrimitives.dp(d, 14), 0));
            LinearLayout text = MorpheUiPrimitives.col(activity);
            text.addView(MorpheUiPrimitives.mediumTv(activity, AppIconPlanner.label(key), 15f, theme.textPrimary));
            text.addView(MorpheUiPrimitives.tv(activity, AppIconPlanner.description(key), 12f, theme.textSecondary, false));
            card.addView(text, MorpheUiPrimitives.lp(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            card.setOnClickListener(v -> { selected[0] = key; refresh.run(); });
            card.setContentDescription(AppIconPlanner.label(key) + " icon. " + AppIconPlanner.description(key));
            cards[i] = card;
            layout.addView(card, MorpheUiPrimitives.margins(
                    MorpheUiPrimitives.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT),
                    0, 0, 0, MorpheUiPrimitives.dp(d, 8)));
        }
        refresh.run();
        layout.addView(MorpheUiPrimitives.tv(activity, NOTE, 11.5f, theme.textSecondary, false), MorpheUiPrimitives.margins(
                MorpheUiPrimitives.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT),
                0, MorpheUiPrimitives.dp(d, 6), 0, 0));

        Dialog dialog = MorpheUiPrimitives.createM3ActionDialog(activity, "App icon", scroll, "Apply & Restart", () -> {
            if (selected[0].equals(applied)) return;
            if (!AppIconSwitcher.apply(app, selected[0])) {
                Toast.makeText(app, "Could not change the app icon", Toast.LENGTH_SHORT).show();
                return;
            }
            if (onChanged != null) { try { onChanged.run(); } catch (Throwable ignored) {} }
            Toast.makeText(app, "App icon: " + AppIconPlanner.label(selected[0]) + ". Restarting Google Photos…", Toast.LENGTH_SHORT).show();
            // Restart through the new launcher entry, so Recents and the running app drop the old one.
            Utils.runOnMainThreadDelayed(() -> {
                AppIconSwitcher.restartThroughCurrentEntry(app);
            }, RESTART_DELAY_MS);
        }, false);
        dialog.show();
    }
}
