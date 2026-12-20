/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-12-05.
 * Modified by lavinhoque33, 2026-12-10.
 * Modified by lavin33, 2026-12-04.
 */

package app.morphe.extension.youtube.patches.shorts;

import static app.morphe.extension.shared.utils.StringRef.str;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Color;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.os.SystemClock;
import android.text.TextPaint;
import android.text.TextUtils;
import android.util.DisplayMetrics;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.Nullable;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Function;

import app.morphe.extension.shared.utils.Logger;
import app.morphe.extension.shared.utils.ResourceUtils;
import app.morphe.extension.shared.utils.Utils;
import app.morphe.extension.youtube.patches.CommandRouterPatch;
import app.morphe.extension.youtube.patches.shortsicons.ShortsIconDrawable;
import app.morphe.extension.youtube.patches.shortsicons.ShortsIconDrawable.RailIcon;
import app.morphe.extension.youtube.patches.video.AdvancedVideoQualityMenuPatch;
import app.morphe.extension.youtube.settings.Settings;

/**
 * Buttons that this fork adds to the Shorts action buttons, above the Like button: Quality, Description,
 * Download and Clear screen, from the top, and the view count of the Short with a play icon right above the
 * Like button. Each one has its own setting, and only the ones that are on are added.
 * <p>
 * Quality opens the quality menu, Description opens the description panel of the Short with the command router
 * of the app, Download starts the download of the Short with the downloader the user chose, and Clear screen
 * runs the command that the Clear screen row of the Shorts menu runs. Each one works on the Short that is open,
 * which is the one the app has selected in the pager of the Shorts, so a button of an earlier Short never acts on
 * the Short that is open now.
 * <p>
 * The view count is not a button. The Shorts player keeps the pages of the Shorts next to the one shown and
 * reuses them, so the count of a page is of the Short that the page showed when it was shown in full, see
 * {@link ShortsViewCountBinding}. The count keeps its place while it is fetched, so the buttons above it do not
 * move, and it is not shown at all for a Short that has no view count.
 * <p>
 * The app hides the controls, shows its own Restore screen button, and shows the controls again itself, so the
 * buttons hide while the app is in the clear mode. They are views of the overlay of the page, so they slide with
 * the page, and they follow the visibility and the alpha of the footer that holds the action buttons, such as
 * the fade while a Short is played at 2×. The buttons that do not fit above the footer, such as with the
 * comments open, are hidden, from the top.
 * <p>
 * Nothing is added while the settings are off. Main thread only.
 */
@SuppressWarnings("unused")
public final class ShortsRailButtons {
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
    /** Free space the label keeps on each side inside the button, and the smallest size it is shrunk to. */
    private static final int LABEL_INSET_DIP = 4;
    private static final int LABEL_MIN_SIZE_SP = 10;
    private static final int ICON_TOP_MARGIN_DIP = 8;
    private static final int LABEL_TOP_MARGIN_DIP = 4;
    private static final int LABEL_SIZE_SP = 12;
    private static final int LABEL_SHADOW_COLOR = 0x66000000;
    /** The progress bar and the icons above the Shorts player, which the buttons must not cover. */
    private static final int RESERVED_TOP_DIP = 112;
    /** The view count is checked this often, as it is read from the views of the page and the app. */
    private static final long VIEW_COUNT_CHECK_INTERVAL_MILLISECONDS = 50;

    /** If the clear mode of the app is active. It also hides the action buttons, that are Litho components. */
    private static volatile boolean clearModeActive;

    private ShortsRailButtons() {
    }

    /**
     * Injection point: the page is built, with the footer that holds the action buttons in its overlay container.
     */
    public static void install(FrameLayout overlay) {
        try {
            List<Action> actions = enabledActions();
            if (actions.isEmpty()) return;

            View container = overlay.findViewById(Ids.OVERLAY_CONTAINER);
            View footer = container instanceof FrameLayout ? container.findViewById(Ids.FOOTER) : null;
            // The buttons follow the footer in the same coordinates, as a sibling.
            if (footer == null || footer.getParent() != container) {
                Logger.printDebug(() -> "Shorts overlay has no footer container, buttons not added");
                return;
            }

            var layout = new FrameLayout.LayoutParams(
                    Utils.dipToPixels(BUTTON_WIDTH_DIP), Utils.dipToPixels(BUTTON_HEIGHT_DIP) * actions.size(),
                    Gravity.TOP | Gravity.END);
            ((FrameLayout) container).addView(
                    new ButtonColumn(overlay.getContext(), container, footer, actions), layout);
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

    private static List<Action> enabledActions() {
        List<Action> actions = new ArrayList<>(Action.values().length);
        for (Action action : Action.values()) {
            if (action.enabled.getAsBoolean()) actions.add(action);
        }
        return actions;
    }

    private static void runCommand(byte[] command, View sender, String name) {
        try {
            if (!CommandRouterPatch.executeCommand(command, new HashMap<>(), sender)) {
                Logger.printDebug(() -> "No shown activity to run the " + name + " command");
            }
        } catch (Exception ex) {
            Logger.printException(() -> name + " failure", ex);
        }
    }

    private static void clearScreen(View sender) {
        runCommand(CLEAR_MODE_COMMAND, sender, "clear mode");
    }

    private static void showDescription(View sender) {
        try {
            runCommand(ShortsDescriptionCommand.build(), sender, "description panel");
        } catch (IOException ex) {
            Logger.printException(() -> "Could not build the description panel command", ex);
        }
    }

    private static void openQualityMenu(View sender) {
        if (!AdvancedVideoQualityMenuPatch.openQualityMenuOfShort()) {
            Logger.printDebug(() -> "Quality menu was not opened");
        }
    }

    private static void downloadShort(View sender) {
        ShortsDownloadTarget.downloadActiveShort(null);
    }

    private static Drawable clearScreenIcon(Context context) {
        return context.getDrawable(ResourceUtils.getDrawableIdentifier("revanced_shorts_clear_screen_button_icon"));
    }

    /**
     * The view count needs the Short that is open, which only the native source of the app tells.
     */
    private static boolean isViewCountEnabled() {
        return Settings.SHORTS_VIEW_COUNT.get() && ShortsDownloadTarget.usesNativeSource();
    }

    /**
     * The buttons, from the top to the bottom, and the view count at the bottom.
     */
    private enum Action {
        QUALITY("revanced_shorts_quality_button_label", Settings.SHORTS_QUALITY_BUTTON::get,
                context -> ShortsIconDrawable.createRailIcon(context, RailIcon.QUALITY),
                ShortsRailButtons::openQualityMenu),
        DESCRIPTION("revanced_shorts_description_button_label", Settings.SHORTS_DESCRIPTION_BUTTON::get,
                context -> ShortsIconDrawable.createRailIcon(context, RailIcon.DESCRIPTION),
                ShortsRailButtons::showDescription),
        DOWNLOAD("revanced_shorts_download_button_label", Settings.SHORTS_DOWNLOAD_BUTTON::get,
                context -> ShortsIconDrawable.createRailIcon(context, RailIcon.DOWNLOAD),
                ShortsRailButtons::downloadShort),
        CLEAR_SCREEN("revanced_shorts_clear_screen_button_label", Settings.SHORTS_CLEAR_SCREEN_BUTTON::get,
                ShortsRailButtons::clearScreenIcon,
                ShortsRailButtons::clearScreen),
        /** Not a button: it has no label text of its own and does nothing when tapped. */
        VIEW_COUNT(null, ShortsRailButtons::isViewCountEnabled,
                context -> ShortsIconDrawable.createRailIcon(context, RailIcon.VIEW_COUNT),
                null);

        @Nullable
        final String labelKey;
        final BooleanSupplier enabled;
        final Function<Context, Drawable> icon;
        @Nullable
        final Consumer<View> onClick;

        Action(@Nullable String labelKey, BooleanSupplier enabled, Function<Context, Drawable> icon,
               @Nullable Consumer<View> onClick) {
            this.labelKey = labelKey;
            this.enabled = enabled;
            this.icon = icon;
            this.onClick = onClick;
        }
    }

    private static final class Ids {
        static final int OVERLAY_CONTAINER = ResourceUtils.getIdIdentifier("reel_player_overlay_container");
        static final int FOOTER = ResourceUtils.getIdIdentifier("reel_player_footer_container");
    }

    /**
     * The stack of the buttons. It sits above the footer, so it needs no space in the footer.
     */
    @SuppressLint("ViewConstructor")
    private static final class ButtonColumn extends LinearLayout implements ViewTreeObserver.OnPreDrawListener {
        private final View container;
        private final View footer;
        private final int buttonHeight = Utils.dipToPixels(BUTTON_HEIGHT_DIP);
        private final int reservedTop = Utils.dipToPixels(RESERVED_TOP_DIP);
        /** The number of buttons that are shown, from the bottom, or -1 before the first layout. */
        private int shownCount = -1;
        /** If the view count took no place when the buttons were shown. */
        private boolean shownWithoutViewCount;

        /** The view count at the bottom of the column, or null if it is not shown. */
        @Nullable
        private final ButtonView viewCountView;
        private final ShortsViewCountBinding viewCountBinding = new ShortsViewCountBinding();
        private final Rect visibleRect = new Rect();
        @Nullable
        private String viewCountVideoId;
        /** If the Short has no view count, so the view count takes no place in the column. */
        private boolean viewCountUnavailable;
        private long nextViewCountCheck;

        ButtonColumn(Context context, View container, View footer, List<Action> actions) {
            super(context);
            this.container = container;
            this.footer = footer;

            setOrientation(VERTICAL);
            setVisibility(INVISIBLE);

            ButtonView countView = null;
            for (Action action : actions) {
                ButtonView view = new ButtonView(context, action);
                if (action == Action.VIEW_COUNT) countView = view;

                addView(view, new LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, buttonHeight));
            }
            viewCountView = countView;
        }

        @Override
        protected void onAttachedToWindow() {
            super.onAttachedToWindow();
            getViewTreeObserver().addOnPreDrawListener(this);

            // The player attaches a page when it builds it for a Short, which may not be the Short it showed.
            viewCountBinding.reset();
            viewCountVideoId = null;
            nextViewCountCheck = 0;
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
            if (viewCountView != null) updateViewCount(viewCountView);

            float alpha = footer.getAlpha();
            boolean show = ShortsRailLayout.shouldShow(
                    footer.getVisibility(), footer.getHeight(), alpha, clearModeActive);
            int footerTop = Math.round(footer.getTop() + footer.getTranslationY());
            int places = viewCountUnavailable ? getChildCount() - 1 : getChildCount();
            int count = show
                    ? ShortsRailLayout.visibleCount(footerTop, buttonHeight, reservedTop, places)
                    : 0;

            int visibility = count > 0 ? VISIBLE : INVISIBLE;
            if (getVisibility() != visibility) setVisibility(visibility);
            if (count == 0) return;

            if (count != shownCount || viewCountUnavailable != shownWithoutViewCount) showLast(count);
            setAlpha(alpha);
            // The column is placed at the top of the container, then moved to end right above the footer.
            setTranslationY(ShortsRailLayout.stackTop(footerTop, count * buttonHeight));
        }

        /**
         * Shows the buttons from the bottom of the stack, and gives the column the height of the shown ones.
         * The view count takes no place while the Short has none.
         */
        private void showLast(int count) {
            int remaining = count;
            for (int index = getChildCount() - 1; index >= 0; index--) {
                View child = getChildAt(index);
                boolean takesPlace = !(viewCountUnavailable && child == viewCountView);
                boolean shown = takesPlace && remaining > 0;
                if (shown) remaining--;

                child.setVisibility(shown ? VISIBLE : GONE);
            }

            getLayoutParams().height = count * buttonHeight;
            shownCount = count;
            shownWithoutViewCount = viewCountUnavailable;
            requestLayout();
        }

        /**
         * Shows the view count of the Short that this page shows, which is blank while it is fetched or while
         * the Short of the page is not known, and keeps its place.
         */
        private void updateViewCount(ButtonView countView) {
            long now = SystemClock.uptimeMillis();
            if (now < nextViewCountCheck) return;

            nextViewCountCheck = now + VIEW_COUNT_CHECK_INTERVAL_MILLISECONDS;

            boolean shownInFull = container.getGlobalVisibleRect(visibleRect)
                    && ShortsViewCountBinding.isShownInFull(
                    visibleRect.width(), visibleRect.height(), container.getWidth(), container.getHeight());
            String openVideoId = shownInFull ? ShortsDownloadTarget.getActiveShortId() : null;
            String videoId = viewCountBinding.update(openVideoId, shownInFull, ShortsViewCount.getFooterKey(footer));

            if (videoId != null && !videoId.equals(viewCountVideoId)) {
                ShortsViewCount.retryIfUnavailable(videoId);
                Logger.printDebug(() -> "Shorts view count page shows: " + videoId);
            }
            viewCountVideoId = videoId;

            String count = videoId == null ? ShortsViewCount.LOADING : ShortsViewCount.get(videoId, () -> {
                nextViewCountCheck = 0;
                sync();
            });
            viewCountUnavailable = count.equals(ShortsViewCount.UNAVAILABLE);
            countView.setCount(viewCountUnavailable ? ShortsViewCount.LOADING : count);
        }
    }

    /**
     * An icon and a label like the action buttons.
     */
    @SuppressLint("ViewConstructor")
    private static final class ButtonView extends LinearLayout {
        private final TextView label;
        /** The width and the base size the label was fitted for, to fit it again only when one of them changes. */
        private int fittedWidth = -1;
        private float fittedBaseSize = -1;

        ButtonView(Context context, Action action) {
            super(context);

            String labelText = action.labelKey == null ? "" : str(action.labelKey);
            setOrientation(VERTICAL);
            setGravity(Gravity.CENTER_HORIZONTAL);
            if (action.onClick != null) {
                setClickable(true);
                setFocusable(true);
                setContentDescription(labelText);
                setOnClickListener(action.onClick::accept);
            } else {
                // The view count is blank until its Short is known, but it keeps its place.
                setAlpha(0);
            }

            var icon = new ImageView(context);
            icon.setImageDrawable(action.icon.apply(context));
            icon.setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
            var iconLayout = new LayoutParams(Utils.dipToPixels(ICON_SIZE_DIP), Utils.dipToPixels(ICON_SIZE_DIP));
            iconLayout.topMargin = Utils.dipToPixels(ICON_TOP_MARGIN_DIP);
            addView(icon, iconLayout);

            label = new TextView(context);
            label.setText(labelText);
            label.setTextColor(Color.WHITE);
            label.setTextSize(TypedValue.COMPLEX_UNIT_SP, LABEL_SIZE_SP);
            label.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
            label.setShadowLayer(Utils.dipToPixels(2), 0, Utils.dipToPixels(1), LABEL_SHADOW_COLOR);
            label.setSingleLine(true);
            label.setEllipsize(TextUtils.TruncateAt.END);
            label.setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
            var textLayout = new LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            textLayout.topMargin = Utils.dipToPixels(LABEL_TOP_MARGIN_DIP);
            addView(label, textLayout);
        }

        /**
         * Sets the text of the view count. It is not shown while it is empty.
         */
        void setCount(String count) {
            if (count.contentEquals(label.getText())) return;

            label.setText(count);
            setContentDescription(count);
            setAlpha(count.isEmpty() ? 0 : 1);
            // The new text can be longer than the one the label was fitted for.
            fittedWidth = -1;
        }

        @Override
        protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
            if (MeasureSpec.getMode(widthMeasureSpec) != MeasureSpec.UNSPECIFIED) {
                fitLabel(MeasureSpec.getSize(widthMeasureSpec));
            }

            super.onMeasure(widthMeasureSpec, heightMeasureSpec);
        }

        /**
         * The label keeps the size of the labels of the app and is shrunk only if it does not fit between the
         * insets, and it is never wider than the space between them, so it never touches the edge of the button.
         * It is not fitted again for the same width and font size, as the measure of the button is run often.
         */
        private void fitLabel(int buttonWidth) {
            DisplayMetrics metrics = getResources().getDisplayMetrics();
            float baseSize = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, LABEL_SIZE_SP, metrics);
            if (buttonWidth == fittedWidth && baseSize == fittedBaseSize) return;

            fittedWidth = buttonWidth;
            fittedBaseSize = baseSize;

            int availableWidth = buttonWidth - 2 * Utils.dipToPixels(LABEL_INSET_DIP);
            if (availableWidth <= 0) return;

            float minSize = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, LABEL_MIN_SIZE_SP, metrics);
            TextPaint paint = new TextPaint(label.getPaint());
            CharSequence text = label.getText();
            float size = ShortsRailLayout.fitTextSize(baseSize, minSize, availableWidth, textSize -> {
                paint.setTextSize(textSize);
                return paint.measureText(text, 0, text.length());
            });

            label.setTextSize(TypedValue.COMPLEX_UNIT_PX, size);
            label.setMaxWidth(availableWidth);
        }
    }
}
