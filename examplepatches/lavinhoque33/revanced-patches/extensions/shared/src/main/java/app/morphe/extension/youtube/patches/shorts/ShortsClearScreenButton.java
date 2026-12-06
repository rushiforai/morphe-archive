/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-12-05.
 */

package app.morphe.extension.youtube.patches.shorts;

import static app.morphe.extension.shared.utils.StringRef.str;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.HashMap;

import app.morphe.extension.shared.utils.Logger;
import app.morphe.extension.shared.utils.ResourceUtils;
import app.morphe.extension.shared.utils.Utils;
import app.morphe.extension.youtube.patches.CommandRouterPatch;
import app.morphe.extension.youtube.settings.Settings;

/**
 * A Clear screen button on the Shorts action buttons, above the Like button.
 * <p>
 * The button runs the command that the Clear screen row of the Shorts menu runs, with the command router
 * of the app. The app hides the controls, shows its own Restore screen button, and shows the controls again
 * itself, so the button hides only while the app is in the clear mode. It is a view of the overlay of the
 * page, so it slides with the page, and it follows the visibility and the alpha of the footer that holds
 * the action buttons, such as the fade while a Short is played at 2×.
 * <p>
 * Nothing is added while the setting is off. Main thread only.
 */
@SuppressWarnings("unused")
public final class ShortsClearScreenButton {
    /**
     * {@code Command} with the extension 2011, the {@code ReelContentClearModeCommand}, that holds
     * {@code state} (field 1) {@code ACTIVE} (2). The tag of the extension is the varint DA 7D, field 2011 with
     * the wire type 2 (length delimited).
     */
    static final byte[] CLEAR_MODE_COMMAND = {(byte) 0xDA, 0x7D, 0x02, 0x08, 0x02};

    /** The width of an action button of Shorts, and the height of the button. */
    private static final int BUTTON_WIDTH_DIP = 64;
    private static final int BUTTON_HEIGHT_DIP = 60;
    private static final int ICON_SIZE_DIP = 24;
    private static final int ICON_TOP_MARGIN_DIP = 8;
    private static final int LABEL_TOP_MARGIN_DIP = 4;
    private static final int LABEL_SIZE_SP = 12;
    private static final int LABEL_SHADOW_COLOR = 0x66000000;

    /** If the clear mode of the app is active. It also hides the action buttons, that are Litho components. */
    private static volatile boolean clearModeActive;

    private ShortsClearScreenButton() {
    }

    /**
     * Injection point: the page is built, with the footer that holds the action buttons in its overlay container.
     */
    public static void install(FrameLayout overlay) {
        try {
            if (!Settings.SHORTS_CLEAR_SCREEN_BUTTON.get()) return;

            View container = overlay.findViewById(Ids.OVERLAY_CONTAINER);
            View footer = container instanceof FrameLayout ? container.findViewById(Ids.FOOTER) : null;
            // The button follows the footer in the same coordinates, as a sibling.
            if (footer == null || footer.getParent() != container) {
                Logger.printDebug(() -> "Shorts overlay has no footer container, Clear screen button not added");
                return;
            }

            var layout = new FrameLayout.LayoutParams(
                    Utils.dipToPixels(BUTTON_WIDTH_DIP), Utils.dipToPixels(BUTTON_HEIGHT_DIP),
                    Gravity.TOP | Gravity.END);
            ((FrameLayout) container).addView(new ButtonView(overlay.getContext(), footer), layout);
        } catch (Exception ex) {
            Logger.printException(() -> "install failure", ex);
        }
    }

    /**
     * Injection point: the app writes the key that hides the action buttons in the clear mode.
     *
     * @param active If the clear mode is active.
     */
    public static void onClearModeChanged(boolean active) {
        clearModeActive = active;
    }

    /**
     * The button follows the footer that holds the action buttons.
     * It is hidden while the footer is not shown, as before the page has loaded and while the app hides it,
     * and while the app is in the clear mode, when the action buttons are hidden by the app as Litho components.
     */
    static boolean shouldShow(int footerVisibility, int footerHeight, float footerAlpha, boolean clearMode) {
        return footerVisibility == View.VISIBLE && footerHeight > 0 && footerAlpha > 0 && !clearMode;
    }

    private static void clearScreen(View sender) {
        try {
            if (!CommandRouterPatch.executeCommand(CLEAR_MODE_COMMAND, new HashMap<>(), sender)) {
                Logger.printDebug(() -> "No shown activity to run the clear mode command");
            }
        } catch (Exception ex) {
            Logger.printException(() -> "clearScreen failure", ex);
        }
    }

    private static final class Ids {
        static final int OVERLAY_CONTAINER = ResourceUtils.getIdIdentifier("reel_player_overlay_container");
        static final int FOOTER = ResourceUtils.getIdIdentifier("reel_player_footer_container");
    }

    /**
     * An icon and a label like the action buttons. It sits above the footer, so it needs no space in the footer.
     */
    @SuppressLint("ViewConstructor")
    private static final class ButtonView extends LinearLayout implements ViewTreeObserver.OnPreDrawListener {
        private final View footer;
        private final int height = Utils.dipToPixels(BUTTON_HEIGHT_DIP);

        ButtonView(Context context, View footer) {
            super(context);
            this.footer = footer;

            String label = str("revanced_shorts_clear_screen_button_label");
            setOrientation(VERTICAL);
            setGravity(Gravity.CENTER_HORIZONTAL);
            setClickable(true);
            setFocusable(true);
            setContentDescription(label);
            setVisibility(INVISIBLE);
            setOnClickListener(ShortsClearScreenButton::clearScreen);

            var icon = new ImageView(context);
            icon.setImageResource(ResourceUtils.getDrawableIdentifier("revanced_shorts_clear_screen_button_icon"));
            icon.setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
            var iconLayout = new LayoutParams(Utils.dipToPixels(ICON_SIZE_DIP), Utils.dipToPixels(ICON_SIZE_DIP));
            iconLayout.topMargin = Utils.dipToPixels(ICON_TOP_MARGIN_DIP);
            addView(icon, iconLayout);

            var text = new TextView(context);
            text.setText(label);
            text.setTextColor(Color.WHITE);
            text.setTextSize(TypedValue.COMPLEX_UNIT_SP, LABEL_SIZE_SP);
            text.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
            text.setShadowLayer(Utils.dipToPixels(2), 0, Utils.dipToPixels(1), LABEL_SHADOW_COLOR);
            text.setSingleLine(true);
            text.setEllipsize(TextUtils.TruncateAt.END);
            text.setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
            var textLayout = new LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            textLayout.topMargin = Utils.dipToPixels(LABEL_TOP_MARGIN_DIP);
            addView(text, textLayout);
        }

        @Override
        protected void onAttachedToWindow() {
            super.onAttachedToWindow();
            getViewTreeObserver().addOnPreDrawListener(this);
            sync();
        }

        @Override
        protected void onDetachedFromWindow() {
            ViewTreeObserver observer = getViewTreeObserver();
            if (observer.isAlive()) observer.removeOnPreDrawListener(this);
            super.onDetachedFromWindow();
        }

        /** Runs before each frame, as the footer is faded and moved without a layout of the page. */
        @Override
        public boolean onPreDraw() {
            sync();
            return true;
        }

        private void sync() {
            float alpha = footer.getAlpha();
            boolean show = shouldShow(footer.getVisibility(), footer.getHeight(), alpha, clearModeActive);

            int visibility = show ? VISIBLE : INVISIBLE;
            if (getVisibility() != visibility) setVisibility(visibility);
            if (!show) return;

            setAlpha(alpha);
            // The button is placed at the top of the container, then moved to end right above the footer.
            setTranslationY(Math.max(0f, footer.getTop() + footer.getTranslationY() - height));
        }
    }
}
