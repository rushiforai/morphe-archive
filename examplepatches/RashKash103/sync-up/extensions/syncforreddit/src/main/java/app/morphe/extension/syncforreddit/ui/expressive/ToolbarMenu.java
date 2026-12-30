package app.morphe.extension.syncforreddit.ui.expressive;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.res.ColorStateList;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.InsetDrawable;
import android.graphics.drawable.RippleDrawable;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.view.animation.PathInterpolator;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.annotation.Nullable;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

import app.morphe.extension.shared.Logger;

/**
 * A menu opened from a button in the toolbar, as Material 3 Expressive's dropdown menu: a
 * rounded pane under that button, one row per choice, the chosen one a pill.
 *
 * <p>Sync opens such a menu as a sheet dropping from the top of the screen. The sheet is still
 * made and kept, drawn fully clear and without its shade, and the menu is drawn in its window
 * instead, so everything a choice does is still Sync's own: each row of the menu hands its tap to
 * the sheet's row, and a tap outside or the back button closes the sheet, and the menu with it.
 * Top's arrow closes the sheet and opens another with its spans, which is made a menu the same
 * way. The sheet is clear rather than hidden: Sync opens the next sheet only once this one has
 * finished closing, and a hidden sheet never finishes its animation.
 */
final class ToolbarMenu {
    private ToolbarMenu() {}

    private static final String SHEET = "design_bottom_sheet";
    private static final String ROW_TITLE = "view_material_row_title";
    private static final String ROW_ICON = "view_material_row_icon";
    private static final String INDICATOR = "abstract_alert_dialog_bottom_sheet_item_indicator";
    private static final String MORE = "section_header_view_more";
    private static final String TOOLBAR = "toolbar";
    private static final String TAG = "sync-up-toolbar-menu";

    private static final PathInterpolator ENTER = new PathInterpolator(0.05f, 0.7f, 0.1f, 1f);

    /** One choice of the sheet's: the view to hand the tap to, and what to draw for it. */
    private static final class Entry {
        View row;
        String name;
        @Nullable Drawable icon;
        @Nullable View more;
        boolean chosen;
        /** The section of the sheet the row is in, so the menu can mark where one ends. */
        @Nullable View group;
        @Nullable Object section;
    }

    /**
     * Stands a dropdown in for a sheet opened from the toolbar.
     *
     * @return Whether it did, so the sheet is not dressed as a sheet.
     */
    /** The sheets standing behind a dropdown. */
    private static final java.util.Map<Object, Boolean> taken = new java.util.WeakHashMap<>();

    static boolean took(Object fragment) {
        return taken.containsKey(fragment);
    }

    static boolean take(Object fragment, View view, @Nullable Rect from) {
        float[] touch = touchOf(fragment);
        if (touch == null && from == null) return false;
        Dialog dialog = dialogOf(fragment);
        if (dialog == null || dialog.getWindow() == null) return false;
        taken.put(fragment, Boolean.TRUE);
        // No shade, as a menu has none, and the status bar's icons for the page under it.
        dialog.getWindow().setDimAmount(0f);
        // The menu makes its own entrance and exit. The window's own, Sync's top sheet sliding
        // in from above, carried the menu over the toolbar as it opened and let the hidden sheet
        // show through as it left.
        dialog.getWindow().setWindowAnimations(0);
        lightBars(dialog.getWindow(), !ExpressiveLook.dark());
        // Nothing drawn behind the navigation bar either: the menu's window is clear, and an
        // opaque bar left a band across the foot of a page that runs under the gesture handle.
        dialog.getWindow().setNavigationBarColor(android.graphics.Color.TRANSPARENT);
        if (android.os.Build.VERSION.SDK_INT >= 29) {
            dialog.getWindow().setNavigationBarContrastEnforced(false);
        }
        hide(view.getRootView());
        later(view, dialog, touch, from, 0);
        return true;
    }

    private static void later(View view, Dialog dialog, @Nullable float[] touch,
            @Nullable Rect from, int tries) {
        view.post(() -> {
            try {
                if (!dialog.isShowing()) return;
                // Again once shown: the sheet gives its window its animation as it starts, and
                // colors its navigation bar then too, which left an opaque band across the foot
                // of the screen in dark mode, where the bar's color differs from the page.
                if (dialog.getWindow() != null) {
                    dialog.getWindow().setWindowAnimations(0);
                    dialog.getWindow().setNavigationBarColor(android.graphics.Color.TRANSPARENT);
                }
                View root = view.getRootView();
                if (build(root, dialog, touch, from)) return;
                if (tries < 10) {
                    later(view, dialog, touch, from, tries + 1);
                } else if (tries < 60) {
                    // A list that loads from Reddit, the flair list, a subreddit's mods, or
                    // trophies, has no rows for a moment: asked again for up to five seconds.
                    view.postDelayed(() -> later(view, dialog, touch, from, tries + 1), 80);
                } else {
                    // Nothing to make a menu of: the sheet is given back as it was.
                    show(root);
                }
            } catch (Throwable ex) {
                Logger.printInfo(() -> "expressive: could not open a toolbar menu: " + ex);
                show(view.getRootView());
            }
        });
    }

    /** Keeps the sheet itself unseen while it stands behind the menu. */
    private static void hide(View root) {
        View sheet = root.findViewById(ExpressiveLook.id(SHEET));
        if (sheet == null) return;
        if (sheet.getAlpha() != 0f) sheet.setAlpha(0f);
    }

    /** Dark icons in the status and navigation bars over a light page, and light over dark. */
    @SuppressWarnings("deprecation")
    private static void lightBars(android.view.Window window, boolean light) {
        View decor = window.getDecorView();
        int flags = decor.getSystemUiVisibility();
        int both = View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR
                | (android.os.Build.VERSION.SDK_INT >= 26
                        ? View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR : 0);
        decor.setSystemUiVisibility(light ? flags | both : flags & ~both);
        if (android.os.Build.VERSION.SDK_INT >= 30 && window.getInsetsController() != null) {
            int mask = android.view.WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS
                    | android.view.WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS;
            window.getInsetsController().setSystemBarsAppearance(light ? mask : 0, mask);
        }
    }

    /** Closes the sheet once the menu has left, as a tap outside a menu or Back does. */
    private static void close(View pane, Dialog dialog) {
        Runnable gone = () -> {
            try {
                // Gone for good, whatever Sync's own exit does to the sheet's opacity.
                View sheet = pane.getRootView().findViewById(ExpressiveLook.id(SHEET));
                if (sheet != null) sheet.setVisibility(View.INVISIBLE);
                if (dialog.isShowing()) gone(dialog);
            } catch (Throwable ex) {
                Logger.printInfo(() -> "expressive: could not close a toolbar menu: " + ex);
            }
        };
        // Already on its way out after a choice: close at once, since a choice that left the
        // sheet open would otherwise leave a window nothing could close.
        if (pane.getTag(LEAVING_KEY_ID()) != null) gone.run();
        else leave(pane, gone);
    }

    /**
     * Takes the sheet's window away at once. The menu has already played its exit, and the
     * sheet under it is invisible, but Sync's sheets ask Material to dismiss with an animation
     * ({@code BottomSheetDialog.u(true)} in {@code s9.f}), so a cancel slid the invisible sheet
     * the height of the screen and then played the window's own exit, and the window took every
     * touch until it was gone: about 600ms on the emulator and seconds on a phone, during which
     * the page would not scroll and the chevron stayed turned. Nothing of Sync's answers a
     * cancel as distinct from a dismiss, so the sheet is dismissed, with no window animation.
     */
    private static void gone(Dialog dialog) {
        try {
            if (dialog.getWindow() != null) dialog.getWindow().setWindowAnimations(0);
        } catch (Throwable ignored) {
            // The window's exit then plays; the sheet still goes.
        }
        dialog.dismiss();
    }

    /**
     * Hands a choice to the sheet once the menu has left, and settles it if the sheet is still
     * open a moment later: closed where another sheet has come up over it, and the menu brought
     * back otherwise. A choice nearly always closes the sheet, but the overflow menu's Sort once
     * opened the sort sheet over it and left it open, and the clear sheet's window then sat over
     * the page, taking every tap and answering none, until the app was closed.
     */
    /** The row last chosen in a menu, and when, for a menu it opens to drop from. */
    @Nullable private static Rect chosenAt;
    private static long chosenWhen;

    private static void choose(View view, View target, View sheet, Dialog dialog) {
        chosenAt = onScreen(view);
        chosenWhen = android.os.SystemClock.uptimeMillis();
        View pane = menuOf(view);
        leave(pane, () -> {
            tap(target, sheet);
            comeBack(pane, dialog, 0);
        });
    }

    private static void comeBack(View pane, Dialog dialog, int tries) {
        pane.postDelayed(() -> {
            try {
                if (!dialog.isShowing() || !pane.isAttachedToWindow()) return;
                if (tries < 15) {
                    comeBack(pane, dialog, tries + 1);
                    return;
                }
                if (!pane.hasWindowFocus() && ActionsEditor.syncsMenuSince(chosenWhen)) {
                    // Choose actions showed Sync's own pop-up menu, which takes focus as a sheet
                    // would. Taken for a sheet, the menu closed itself and the window the
                    // pop-up hangs from with it, so nothing appeared at all.
                    closeAfterSyncsMenu(pane, dialog, 0);
                    return;
                }
                if (!pane.hasWindowFocus()) {
                    // Another sheet came up over it, which Sync opens in place of this one: the
                    // menu's Sort opens the sort sheet. Closed, as Sync meant it to be.
                    View sheet = pane.getRootView().findViewById(ExpressiveLook.id(SHEET));
                    if (sheet != null) sheet.setVisibility(View.INVISIBLE);
                    gone(dialog);
                    Logger.printInfo(() -> "expressive: a toolbar menu's choice opened another"
                            + " sheet over its own, so its own is closed");
                    return;
                }
                pane.setTag(LEAVING_KEY_ID(), null);
                pane.animate().cancel();
                pane.animate().alpha(1f).scaleX(1f).scaleY(1f).setDuration(250)
                        .setInterpolator(ENTER).start();
                Logger.printInfo(() -> "expressive: a toolbar menu's choice left its sheet open,"
                        + " so the menu is back");
            } catch (Throwable ex) {
                Logger.printInfo(() -> "expressive: could not bring a toolbar menu back: " + ex);
            }
        }, 100);
    }

    /**
     * Waits for Sync's own pop-up menu to close, then closes the menu it was chosen from: what
     * that lists was read before any action was turned on or off.
     */
    private static void closeAfterSyncsMenu(View pane, Dialog dialog, int tries) {
        pane.postDelayed(() -> {
            try {
                if (!dialog.isShowing() || !pane.isAttachedToWindow()) return;
                if (pane.hasWindowFocus() || tries > 3000) {
                    gone(dialog);
                    return;
                }
                closeAfterSyncsMenu(pane, dialog, tries + 1);
            } catch (Throwable ex) {
                Logger.printInfo(() -> "expressive: could not close a menu after Sync's: " + ex);
            }
        }, 200);
    }

    /** Material's accelerating easing, for what leaves the screen. */
    private static final PathInterpolator LEAVE = new PathInterpolator(0.3f, 0f, 0.8f, 0.15f);

    /**
     * The menu leaving, as Material's does: a quick fade as it draws back toward where it came
     * from, and only then what was asked for. Sync closes its sheet, and the menu's window with
     * it, the moment a choice reaches it, so a choice handed on at once took the menu off the
     * screen with no exit at all.
     */
    private static void leave(View pane, Runnable then) {
        if (pane.getTag(LEAVING_KEY_ID()) != null) return;
        pane.setTag(LEAVING_KEY_ID(), Boolean.TRUE);
        pane.animate().cancel();
        pane.animate().alpha(0f).scaleY(0.85f).scaleX(0.95f).setDuration(150)
                .setInterpolator(LEAVE).withEndAction(then).start();
    }

    /** A view tag key: any id of the app's own will do, and the menu has none of its own. */
    private static int LEAVING_KEY_ID() {
        return ExpressiveLook.id(SHEET);
    }

    /** Back closes the menu with its exit, rather than taking the sheet away at once. */
    private static void backLeaves(View pane, Dialog dialog) {
        // From Android 14 the dialog's predictive back draws the menu shrinking toward its
        // button as the gesture moves, and closes it the same way; either of these would take
        // it over. The key listener too: the gesture hands the dialog a back key as it completes,
        // to ask whether the dialog answers back itself, and this would answer by closing.
        if (android.os.Build.VERSION.SDK_INT >= 34
                && app.morphe.extension.syncforreddit.ui.gestures.BackWindows.isPatchIncluded()) {
            return;
        }
        dialog.setOnKeyListener((shown, key, event) -> {
            if (key != android.view.KeyEvent.KEYCODE_BACK) return false;
            if (event.getAction() == android.view.KeyEvent.ACTION_UP) close(pane, dialog);
            return true;
        });
        if (android.os.Build.VERSION.SDK_INT >= 33) {
            try {
                dialog.getOnBackInvokedDispatcher().registerOnBackInvokedCallback(
                        android.window.OnBackInvokedDispatcher.PRIORITY_OVERLAY,
                        () -> close(pane, dialog));
            } catch (Throwable ex) {
                Logger.printInfo(() -> "expressive: back does not close the menu: " + ex);
            }
        }
    }

    /** Gives the sheet back, where the menu could not be drawn. */
    private static void show(View root) {
        View sheet = root.findViewById(ExpressiveLook.id(SHEET));
        if (sheet == null) return;
        sheet.setAlpha(1f);
        sheet.setVisibility(View.VISIBLE);
    }

    /** @return Whether the sheet had rows to make a menu of. */
    private static boolean build(View root, Dialog dialog, @Nullable float[] touch,
            @Nullable Rect from) {
        View sheet = root.findViewById(ExpressiveLook.id(SHEET));
        if (!(root instanceof FrameLayout) || sheet == null) return false;
        List<Entry> entries = entriesOf(sheet);
        if (entries.isEmpty()) return false;
        Context context = root.getContext();
        float density = context.getResources().getDisplayMetrics().density;
        boolean dark = ExpressiveLook.dark();
        palette = Ink.of(dark);

        LinearLayout column = new LinearLayout(context);
        column.setOrientation(LinearLayout.VERTICAL);
        int pad = Math.round(4 * density);
        column.setPadding(pad, pad, pad, pad);
        fill(column, entries, dialog, sheet, dark, density);

        ScrollView pane = new ScrollView(context);
        pane.setTag(TAG);
        pane.setVerticalScrollBarEnabled(false);
        pane.setOverScrollMode(View.OVER_SCROLL_NEVER);
        pane.addView(column);
        palette.pane(pane, density);
        pane.setClipToOutline(true);
        // Takes its own taps, so a tap on the pane between rows does not reach the sheet's
        // outside, which would close it.
        pane.setClickable(true);

        Rect anchor = from != null ? from : anchorFor(touch, context, density);
        int[] window = new int[2];
        root.getLocationOnScreen(window);
        int screenWide = root.getWidth();
        int screenTall = root.getHeight();
        int margin = Math.round(8 * density);
        int most = Math.round(280 * density);
        int least = Math.round(112 * density);
        column.measure(View.MeasureSpec.makeMeasureSpec(most, View.MeasureSpec.AT_MOST),
                View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
        int wide = Math.max(least, Math.min(most, column.getMeasuredWidth()));
        // Below the anchor, or above it where there is more room there, as Material's menus do.
        // Clear of the status bar and the navigation bar, which the window runs under.
        int topBar = 0;
        int footBar = 0;
        if (root.getRootWindowInsets() != null) {
            topBar = root.getRootWindowInsets().getStableInsetTop();
            footBar = root.getRootWindowInsets().getStableInsetBottom();
        }
        int below = screenTall - (anchor.bottom - window[1]) - margin - footBar;
        int above = anchor.top - window[1] - margin - topBar;
        boolean up = column.getMeasuredHeight() > below && above > below;
        int tall = Math.min(column.getMeasuredHeight(), up ? above : below);
        int top = up ? anchor.top - window[1] - tall : anchor.bottom - window[1];
        // Lined up with the button's end, as a menu from a button at the end of a bar is, and
        // kept on the screen.
        int left = anchor.right - window[0] - wide;
        left = Math.max(margin, Math.min(left, screenWide - wide - margin));
        FrameLayout.LayoutParams at = new FrameLayout.LayoutParams(wide, tall,
                Gravity.TOP | Gravity.START);
        at.leftMargin = left;
        at.topMargin = top;
        View old = root.findViewWithTag(TAG);
        if (old != null) ((ViewGroup) root).removeView(old);
        View oldBlock = root.findViewWithTag(TAG + "-outside");
        if (oldBlock != null) ((ViewGroup) root).removeView(oldBlock);
        // Over the clear sheet and under the menu: a tap anywhere but the menu closes it, and
        // never reaches a row of the sheet nobody can see.
        View outside = new View(context);
        outside.setTag(TAG + "-outside");
        outside.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        // Closed as the finger lifts, not as it lands: a back gesture from the screen's edge
        // reaches this as a touch before Android claims it, and is then cancelled.
        outside.setOnTouchListener((touched, event) -> {
            if (event.getActionMasked() == android.view.MotionEvent.ACTION_UP) {
                close(pane, dialog);
            }
            return true;
        });
        ((FrameLayout) root).addView(outside, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        ((FrameLayout) root).addView(pane, at);
        // Sync's own animations may give the sheet its opacity back.
        sheet.getViewTreeObserver().addOnPreDrawListener(new ViewTreeObserver.OnPreDrawListener() {
            @Override
            public boolean onPreDraw() {
                if (!pane.isAttachedToWindow()) {
                    sheet.getViewTreeObserver().removeOnPreDrawListener(this);
                    return true;
                }
                hide(root);
                return true;
            }
        });

        // Grows out of the button, down or up.
        pane.setPivotX(wide);
        pane.setPivotY(up ? tall : 0);
        backLeaves(pane, dialog);
        pane.setAlpha(0f);
        pane.setScaleY(0.6f);
        pane.setScaleX(0.9f);
        pane.animate().alpha(1f).scaleX(1f).scaleY(1f).setDuration(250).setInterpolator(ENTER)
                .start();

        follow(sheet, pane, column, entries, dialog, dark, density, root, touch);
        fitOnceDrawn(pane, column, root, density);
        return true;
    }

    /**
     * Sizes the menu again on its first frames: the app's font is given to its words as they
     * are attached, after the menu was first measured, and a wider font cut the longest choice
     * short. The menu keeps its end under the button and stays on the screen.
     */
    private static void fitOnceDrawn(ScrollView pane, LinearLayout column, View root,
            float density) {
        int[] frames = {0};
        pane.getViewTreeObserver().addOnPreDrawListener(new ViewTreeObserver.OnPreDrawListener() {
            @Override
            public boolean onPreDraw() {
                if (++frames[0] > 4 || !pane.isAttachedToWindow()) {
                    pane.getViewTreeObserver().removeOnPreDrawListener(this);
                    return true;
                }
                int most = Math.round(280 * density);
                int least = Math.round(112 * density);
                int margin = Math.round(8 * density);
                column.measure(View.MeasureSpec.makeMeasureSpec(most, View.MeasureSpec.AT_MOST),
                        View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
                int wide = Math.max(least, Math.min(most, column.getMeasuredWidth()));
                FrameLayout.LayoutParams at = (FrameLayout.LayoutParams) pane.getLayoutParams();
                if (wide <= at.width) return true;
                int end = at.leftMargin + at.width;
                at.width = wide;
                at.leftMargin = Math.max(margin, Math.min(end - wide,
                        root.getWidth() - wide - margin));
                pane.setLayoutParams(at);
                pane.setPivotX(wide);
                return false;
            }
        });
    }

    /**
     * Draws the menu again whenever the sheet's rows change, which is a row opening more of
     * them, such as Top's spans.
     */
    private static void follow(View sheet, ScrollView pane, LinearLayout column, List<Entry> first,
            Dialog dialog, boolean dark, float density, View root, float[] touch) {
        String[] was = {signature(first)};
        sheet.getViewTreeObserver().addOnGlobalLayoutListener(
                new ViewTreeObserver.OnGlobalLayoutListener() {
                    @Override
                    public void onGlobalLayout() {
                        if (!pane.isAttachedToWindow()) {
                            sheet.getViewTreeObserver().removeOnGlobalLayoutListener(this);
                            return;
                        }
                        List<Entry> now = entriesOf(sheet);
                        String is = signature(now);
                        if (now.isEmpty() || is.equals(was[0])) return;
                        was[0] = is;
                        column.removeAllViews();
                        fill(column, now, dialog, sheet, dark, density);
                        column.measure(View.MeasureSpec.makeMeasureSpec(pane.getWidth(),
                                View.MeasureSpec.EXACTLY),
                                View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
                        ViewGroup.LayoutParams params = pane.getLayoutParams();
                        int room = root.getHeight() - ((FrameLayout.LayoutParams) params).topMargin
                                - Math.round(16 * density);
                        params.height = Math.min(column.getMeasuredHeight(), room);
                        pane.setLayoutParams(params);
                    }
                });
    }

    private static String signature(List<Entry> entries) {
        StringBuilder words = new StringBuilder();
        for (Entry entry : entries) words.append(entry.name).append(entry.chosen ? '*' : '|');
        return words.toString();
    }

    /** The rows of the menu, each handing its tap to the sheet's. */
    private static void fill(LinearLayout column, List<Entry> entries, Dialog dialog, View sheet,
            boolean dark, float density) {
        Context context = column.getContext();
        int tall = Math.round(48 * density);
        Object lastGroup = null;
        // Where any row has an icon, every row keeps the icon's room, so the words start in one
        // column, as a menu's do.
        boolean anyIcon = false;
        for (Entry entry : entries) {
            if (entry.icon != null || entry.name.equals("...") || entry.name.equals("\u2026")) {
                anyIcon = true;
            }
        }
        for (Entry entry : entries) {
            if (lastGroup != null && entry.section != lastGroup) {
                // Where Sync starts a new section: Material's divider between a menu's groups.
                View line = new View(context);
                line.setBackgroundColor(palette.line);
                LinearLayout.LayoutParams between = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, Math.round(density)));
                between.topMargin = Math.round(4 * density);
                between.bottomMargin = Math.round(4 * density);
                between.leftMargin = Math.round(12 * density);
                between.rightMargin = Math.round(12 * density);
                column.addView(line, between);
            }
            lastGroup = entry.section;
            // Sync's way back from a sort's spans to the sorts is a row reading "...": drawn as
            // a cascading menu's way back, a turned chevron and the word, set off by a divider.
            boolean back = entry.name.equals("...") || entry.name.equals("\u2026");
            LinearLayout row = new LinearLayout(context);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setMinimumHeight(tall);
            int side = Math.round(12 * density);
            row.setPadding(side, 0, side, 0);
            int fill = entry.chosen ? palette.chosenFill : 0;
            int ink = entry.chosen ? palette.chosenText : palette.text;
            row.setBackground(item(fill, dark, density));
            Drawable shown = entry.icon;
            if (back && shown == null) shown = chevron(context);
            if (shown != null) {
                ImageView icon = new ImageView(context);
                int size = Math.round(24 * density);
                LinearLayout.LayoutParams at = new LinearLayout.LayoutParams(size, size);
                at.rightMargin = side;
                icon.setImageDrawable(shown);
                if (back) icon.setRotation(180f);
                icon.setImageTintList(ColorStateList.valueOf(
                        entry.chosen ? ink : palette.variant));
                row.addView(icon, at);
            } else if (anyIcon) {
                int size = Math.round(24 * density);
                LinearLayout.LayoutParams at = new LinearLayout.LayoutParams(size, size);
                at.rightMargin = side;
                row.addView(new View(context), at);
            }
            TextView name = new TextView(context);
            name.setText(back ? "Back" : entry.name);
            name.setTextColor(ink);
            name.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
            name.setSingleLine(true);
            name.setEllipsize(TextUtils.TruncateAt.END);
            if (entry.chosen) {
                name.setTypeface(android.graphics.Typeface.create(name.getTypeface(),
                        android.graphics.Typeface.BOLD));
            }
            // Measured at its own width, so the menu is as wide as its longest choice, and
            // given what room is left once it is.
            row.addView(name, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            row.setOnClickListener(view -> choose(view, entry.row, sheet, dialog));
            if (entry.more != null) {
                // Its own button, as in the sheet: the row chooses, the arrow opens more.
                ImageView arrow = new ImageView(context);
                int size = Math.round(40 * density);
                Drawable drawn = copy(entry.more instanceof ImageView
                        ? ((ImageView) entry.more).getDrawable() : null);
                if (drawn == null) drawn = chevron(context);
                arrow.setImageDrawable(drawn);
                arrow.setImageTintList(ColorStateList.valueOf(palette.variant));
                arrow.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
                int inset = Math.round(8 * density);
                arrow.setPadding(inset, inset, inset, inset);
                arrow.setBackground(round(dark));
                arrow.setContentDescription("More of " + entry.name);
                View more = entry.more;
                arrow.setOnClickListener(view -> choose(view, more, sheet, dialog));
                LinearLayout.LayoutParams at = new LinearLayout.LayoutParams(size, size);
                at.leftMargin = Math.round(4 * density);
                row.addView(arrow, at);
            }
            LinearLayout.LayoutParams around = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            column.addView(row, around);
            if (back) {
                View line = new View(context);
                line.setBackgroundColor(palette.line);
                LinearLayout.LayoutParams under = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, Math.round(density)));
                under.topMargin = Math.round(4 * density);
                under.bottomMargin = Math.round(4 * density);
                under.leftMargin = Math.round(12 * density);
                under.rightMargin = Math.round(12 * density);
                column.addView(line, under);
            }
        }
        // The sheet's own menu, which chooses which of its actions are shown.
        View more = sheet.findViewById(ExpressiveLook.id(MORE));
        if (more != null && more.isClickable() && more.getVisibility() == View.VISIBLE) {
            footRow(column, "Choose actions", more, sheet, dialog, anyIcon, tall, dark, density);
        }
        // The sheet's own button at its foot, such as Change view's Customize view: a button is
        // never read as a row, so without this it had no way in from the menu. Cancel is what
        // a tap outside the menu already does, and is left out.
        View positive = sheet.findViewById(ExpressiveLook.id(POSITIVE));
        if (positive instanceof TextView && positive.isShown() && positive.isClickable()) {
            CharSequence says = ((TextView) positive).getText();
            if (says != null && says.toString().trim().length() > 0) {
                footRow(column, says.toString(), positive, sheet, dialog, anyIcon, tall, dark,
                        density);
            }
        }
    }

    private static final String POSITIVE = "action_button_positive";

    /** A row at the foot of the menu, after a divider, standing for one of the sheet's own. */
    private static void footRow(LinearLayout column, String words, View target, View sheet,
            Dialog dialog, boolean anyIcon, int tall, boolean dark, float density) {
        Context context = column.getContext();
        View line = new View(context);
        line.setBackgroundColor(palette.line);
        LinearLayout.LayoutParams at = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, Math.round(density)));
        at.topMargin = Math.round(4 * density);
        at.bottomMargin = Math.round(4 * density);
        column.addView(line, at);
        TextView choose = new TextView(context);
        choose.setText(words);
        choose.setTextColor(palette.text);
        choose.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        choose.setGravity(Gravity.CENTER_VERTICAL);
        choose.setMinHeight(tall);
        int side = Math.round(12 * density);
        // Its words in the column the other rows' words start in.
        int start = anyIcon ? side + Math.round(24 * density) + side : side;
        choose.setPadding(start, 0, side, 0);
        choose.setBackground(item(0, dark, density));
        choose.setOnClickListener(view -> choose(view, target, sheet, dialog));
        column.addView(choose, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
    }

    /** The menu a row of it is in. */
    private static View menuOf(View row) {
        View at = row;
        while (at.getParent() instanceof View && !TAG.equals(at.getTag())) {
            at = (View) at.getParent();
        }
        return at;
    }

    /**
     * Taps a view of the clear sheet's as a finger would, by handing the sheet a touch at the
     * view's middle. Calling the view's click is not enough: Top's arrow is not clickable, and
     * the sheet's list answers a touch on it itself.
     */
    static void tap(View target, View sheet) {
        try {
            int[] at = new int[2];
            int[] base = new int[2];
            target.getLocationInWindow(at);
            sheet.getLocationInWindow(base);
            float x = at[0] - base[0] + target.getWidth() / 2f;
            float y = at[1] - base[1] + target.getHeight() / 2f;
            long now = android.os.SystemClock.uptimeMillis();
            android.view.MotionEvent down = android.view.MotionEvent.obtain(now, now,
                    android.view.MotionEvent.ACTION_DOWN, x, y, 0);
            down.setSource(android.view.InputDevice.SOURCE_TOUCHSCREEN);
            sheet.dispatchTouchEvent(down);
            down.recycle();
            android.view.MotionEvent up = android.view.MotionEvent.obtain(now, now + 50,
                    android.view.MotionEvent.ACTION_UP, x, y, 0);
            up.setSource(android.view.InputDevice.SOURCE_TOUCHSCREEN);
            sheet.dispatchTouchEvent(up);
            up.recycle();
        } catch (Throwable ex) {
            Logger.printInfo(() -> "expressive: could not hand a toolbar menu's tap on: " + ex);
            target.performClick();
        }
    }

    /** The colors of the menu being drawn, from the style it is drawn in. */
    private static Ink palette = Ink.of(false);

    /**
     * A menu's colors, by style: Expressive's own palette, the glass look's pane and accent, or
     * Sync's own colors in Stock, so a menu dropped from a button looks like the sheet it stands
     * in for whichever style is chosen.
     */
    private static final class Ink {
        int text, variant, line, chosenFill, chosenText, state;
        private int style;
        private boolean dark;

        private static final int EXPRESSIVE = 0, GLASS = 1, STOCK = 2;

        static Ink of(boolean dark) {
            Ink ink = new Ink();
            ink.dark = dark;
            if (ExpressiveConfig.styled()) {
                ink.style = EXPRESSIVE;
                ink.text = Colors.onSurface(dark);
                ink.variant = Colors.onSurfaceVariant(dark);
                ink.line = Colors.outlineVariant(dark);
                ink.chosenFill = Colors.secondaryContainer(dark);
                ink.chosenText = Colors.onSecondaryContainer(dark);
                ink.state = Colors.stateLayer(dark);
                return ink;
            }
            boolean glass = false;
            try {
                glass = app.morphe.extension.syncforreddit.ui.glass.GlassSheets.glassy();
            } catch (Throwable notInTheBuild) {
                // The glass look is another patch; without it, Stock.
            }
            ink.style = glass ? GLASS : STOCK;
            try {
                ink.text = gb.i.E(dark);
                ink.variant = gb.i.L(dark);
            } catch (Throwable ex) {
                ink.text = dark ? 0xFFE6E1E5 : 0xFF1C1B1F;
                ink.variant = dark ? 0xFFCAC4D0 : 0xFF49454F;
            }
            ink.line = (ink.text & 0x00FFFFFF) | 0x1F000000;
            ink.state = (ink.text & 0x00FFFFFF) | 0x1F000000;
            ink.chosenText = ink.text;
            int chosen;
            if (glass) {
                chosen = app.morphe.extension.syncforreddit.ui.glass.GlassSheets.menuChosen(dark);
            } else {
                int accent;
                try {
                    accent = gb.i.r(dark);
                } catch (Throwable ex) {
                    accent = 0xFF6750A4;
                }
                chosen = (accent & 0x00FFFFFF) | 0x33000000;
            }
            ink.chosenFill = chosen;
            return ink;
        }

        /** The pane the menu is drawn on. */
        void pane(View pane, float density) {
            if (style == GLASS) {
                try {
                    app.morphe.extension.syncforreddit.ui.glass.GlassSheets.menuPane(pane, dark,
                            density);
                    return;
                } catch (Throwable ex) {
                    // Drawn as Stock's.
                }
            }
            GradientDrawable shape = new GradientDrawable();
            int fill;
            if (style == EXPRESSIVE) {
                fill = Colors.container(dark);
            } else {
                try {
                    fill = gb.i.g(dark);
                } catch (Throwable ex) {
                    fill = dark ? 0xFF2B2930 : 0xFFF3EDF7;
                }
            }
            shape.setColor(fill);
            shape.setCornerRadius(16 * density);
            pane.setBackground(shape);
            pane.setElevation(3 * density);
        }
    }

    /** A row's ground: clear, or a pill where it is the chosen one, pressed with a ripple. */
    private static Drawable item(int fill, boolean dark, float density) {
        float corner = 12 * density;
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(fill);
        shape.setCornerRadius(corner);
        GradientDrawable mask = new GradientDrawable();
        mask.setColor(0xFFFFFFFF);
        mask.setCornerRadius(corner);
        return new RippleDrawable(ColorStateList.valueOf(palette.state),
                new InsetDrawable(shape, 0), mask);
    }

    private static Drawable round(boolean dark) {
        GradientDrawable mask = new GradientDrawable();
        mask.setShape(GradientDrawable.OVAL);
        mask.setColor(0xFFFFFFFF);
        return new RippleDrawable(ColorStateList.valueOf(palette.state), null, mask);
    }

    /** The choices in the sheet, in its order, with the one Sync marks as chosen. */
    private static List<Entry> entriesOf(View sheet) {
        List<View> rows = new ArrayList<>();
        collect(sheet, rows);
        List<Entry> entries = new ArrayList<>();
        View chosen = ExpressiveSheets.chosenAmong(rows);
        for (View row : rows) {
            TextView words = firstText(row);
            if (words == null) continue;
            Entry entry = new Entry();
            entry.row = row;
            entry.name = words.getText().toString().replace('\n', ' ').trim();
            entry.icon = copy(iconOf(row));
            entry.more = indicatorBeside(row);
            entry.chosen = row == chosen || checkedIn(row);
            entry.group = groupOf(row, rows);
            entries.add(entry);
        }
        // Within one container, a section ends where something shown that is not a row, such as
        // Sync's divider, stands between two rows.
        Object section = new Object();
        for (int at = 0; at < entries.size(); at++) {
            Entry entry = entries.get(at);
            if (at > 0 && entries.get(at - 1).group == entry.group
                    && somethingBetween(entries.get(at - 1).row, entry.row)) {
                section = new Object();
            } else if (at > 0 && entries.get(at - 1).group != entry.group) {
                section = new Object();
            }
            entry.section = section;
        }
        return entries;
    }

    /** Whether a row of a list to choose one thing from is the one chosen: its radio is on. */
    private static boolean checkedIn(View view) {
        if (view instanceof android.widget.CompoundButton) {
            return ((android.widget.CompoundButton) view).isChecked();
        }
        if (!(view instanceof ViewGroup)) return false;
        ViewGroup group = (ViewGroup) view;
        for (int at = 0; at < group.getChildCount(); at++) {
            if (checkedIn(group.getChildAt(at))) return true;
        }
        return false;
    }

    /**
     * The section a row is in: the nearest of its containers that holds another of the rows.
     * Sync lays a sheet's rows out in sections, which the menu keeps as Material's groups.
     */
    @Nullable
    private static View groupOf(View row, List<View> rows) {
        for (android.view.ViewParent up = row.getParent(); up instanceof ViewGroup;
                up = up.getParent()) {
            for (View other : rows) {
                if (other != row && isWithin(other, (View) up)) return (View) up;
            }
        }
        return null;
    }

    /** Whether a shown view that is not a row stands between two rows in their container. */
    private static boolean somethingBetween(View first, View second) {
        View a = first;
        View b = second;
        // Up to the children of the container the two share.
        while (a.getParent() instanceof ViewGroup && !isWithin(b, (View) a.getParent())) {
            a = (View) a.getParent();
        }
        if (!(a.getParent() instanceof ViewGroup)) return false;
        ViewGroup shared = (ViewGroup) a.getParent();
        while (b.getParent() != shared && b.getParent() instanceof View) b = (View) b.getParent();
        int from = shared.indexOfChild(a);
        int to = shared.indexOfChild(b);
        for (int at = from + 1; at < to; at++) {
            View between = shared.getChildAt(at);
            if (between.getVisibility() == View.VISIBLE && between.getHeight() > 0
                    && firstText(between) == null) {
                return true;
            }
        }
        return false;
    }

    private static boolean isWithin(View view, View container) {
        for (android.view.ViewParent up = view.getParent(); up != null; up = up.getParent()) {
            if (up == container) return true;
        }
        return false;
    }

    /**
     * Every row a choice could be made on: anything clickable holding words, that holds no such
     * row inside it. The sheet's own buttons, which hold no words, are left out.
     */
    private static void collect(View view, List<View> into) {
        if (view.getVisibility() != View.VISIBLE && view.getId() != ExpressiveLook.id(SHEET)) return;
        if (!(view instanceof ViewGroup)) return;
        ViewGroup group = (ViewGroup) view;
        int before = into.size();
        for (int at = 0; at < group.getChildCount(); at++) collect(group.getChildAt(at), into);
        if (into.size() == before && view.isClickable() && firstText(view) != null
                && view.getId() != ExpressiveLook.id(SHEET)) {
            into.add(view);
        }
    }

    @Nullable
    private static TextView firstText(View view) {
        if (view instanceof TextView && !(view instanceof android.widget.Button)) {
            CharSequence words = ((TextView) view).getText();
            return words != null && words.toString().trim().length() > 0 ? (TextView) view : null;
        }
        if (!(view instanceof ViewGroup)) return null;
        ViewGroup group = (ViewGroup) view;
        for (int at = 0; at < group.getChildCount(); at++) {
            TextView found = firstText(group.getChildAt(at));
            if (found != null) return found;
        }
        return null;
    }

    @Nullable
    private static Drawable iconOf(View row) {
        View named = row.findViewById(ExpressiveLook.id(ROW_ICON));
        if (named instanceof ImageView) return ((ImageView) named).getDrawable();
        return firstImage(row);
    }

    @Nullable
    private static Drawable firstImage(View view) {
        if (view instanceof ImageView) return ((ImageView) view).getDrawable();
        if (!(view instanceof ViewGroup)) return null;
        ViewGroup group = (ViewGroup) view;
        for (int at = 0; at < group.getChildCount(); at++) {
            Drawable found = firstImage(group.getChildAt(at));
            if (found != null) return found;
        }
        return null;
    }

    /** The button beside a row that opens more of it, as Top's spans, where it is shown. */
    @Nullable
    private static View indicatorBeside(View row) {
        if (!(row.getParent() instanceof ViewGroup)) return null;
        View found = ((ViewGroup) row.getParent()).findViewById(ExpressiveLook.id(INDICATOR));
        return found != null && found.getVisibility() == View.VISIBLE ? found : null;
    }

    @Nullable
    private static Drawable copy(@Nullable Drawable drawable) {
        if (drawable == null) return null;
        Drawable.ConstantState state = drawable.getConstantState();
        return state == null ? drawable : state.newDrawable().mutate();
    }

    @Nullable
    private static Drawable chevron(Context context) {
        try {
            int id = app.morphe.extension.shared.ResourceUtils.getIdentifier(
                    app.morphe.extension.shared.ResourceType.DRAWABLE,
                    "material_ic_keyboard_arrow_right_black_24dp");
            return id == 0 ? null : context.getDrawable(id).mutate();
        } catch (Throwable ex) {
            return null;
        }
    }

    /**
     * The point that was touched to open the sheet, which Sync's sheet base keeps from the
     * activity's last touch to decide it drops from the top.
     */
    @Nullable
    private static float[] touchOf(Object fragment) {
        Float x = floatField(fragment, "N0");
        Float y = floatField(fragment, "O0");
        if (x == null || y == null) return null;
        return new float[] {x, y};
    }

    @Nullable
    private static Float floatField(Object of, String name) {
        for (Class<?> type = of.getClass(); type != null; type = type.getSuperclass()) {
            try {
                Field field = type.getDeclaredField(name);
                if (field.getType() != float.class) continue;
                field.setAccessible(true);
                return field.getFloat(of);
            } catch (NoSuchFieldException ignored) {
                // Further up.
            } catch (Throwable ex) {
                return null;
            }
        }
        return null;
    }

    /** The sheet's own dialog, found by its type: the fragment's accessor is renamed. */
    @Nullable
    static Dialog dialogOf(Object fragment) {
        for (Class<?> type = fragment.getClass(); type != null; type = type.getSuperclass()) {
            for (Field field : type.getDeclaredFields()) {
                if (!Dialog.class.isAssignableFrom(field.getType())) continue;
                try {
                    field.setAccessible(true);
                    Object value = field.get(fragment);
                    if (value instanceof Dialog) return (Dialog) value;
                } catch (Throwable ignored) {
                    // Another.
                }
            }
        }
        return null;
    }

    /**
     * Where a sort menu opened from anywhere stands: the button under the touch that opened it,
     * on the screen, wherever in the window it is. Sync notes every touch in an activity and
     * hands the last one to each sheet as it is made, so this is the bar's button, the floating
     * button's action, the comment bar's button, or the feed's sort chip, whichever was pressed.
     *
     * @return Null where the sheet carries no touch or nothing clickable is under it.
     */
    @Nullable
    static Rect pressedAt(Object fragment, View view) {
        // Opened from a row of another menu, as Copy is from a comment's: the menu it came from
        // has gone, so what lies under the finger now is the page, and it dropped from an odd
        // place partway down a comment. It drops from the row chosen instead.
        Rect row = chosenAt;
        chosenAt = null;
        if (row != null && android.os.SystemClock.uptimeMillis() - chosenWhen < 1500) {
            return row;
        }
        float[] touch = touchOf(fragment);
        Activity activity = activityOf(view.getContext());
        if (touch == null || touch[0] < 0 || activity == null) return null;
        View button = deepestClickable(activity.getWindow().getDecorView(),
                (int) touch[0], (int) touch[1]);
        return button == null ? null : onScreen(button);
    }

    /**
     * The button in the toolbar under the touch, on the screen, or a place at the end of the
     * toolbar where none is found.
     */
    private static Rect anchorFor(float[] touch, Context context, float density) {
        Activity activity = activityOf(context);
        if (activity != null) {
            View decor = activity.getWindow().getDecorView();
            for (View toolbar : ExpressiveLook.all(decor, TOOLBAR)) {
                Rect bounds = onScreen(toolbar);
                if (!toolbar.isShown() || !bounds.contains((int) touch[0], (int) touch[1])) {
                    continue;
                }
                View button = deepestClickable(toolbar, (int) touch[0], (int) touch[1]);
                return onScreen(button != null ? button : toolbar);
            }
        }
        int size = Math.round(48 * density);
        return new Rect((int) touch[0] - size / 2, (int) touch[1] - size / 2,
                (int) touch[0] + size / 2, (int) touch[1] + size / 2);
    }

    @Nullable
    private static View deepestClickable(View view, int x, int y) {
        if (!view.isShown() || !onScreen(view).contains(x, y)) return null;
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int at = group.getChildCount() - 1; at >= 0; at--) {
                View found = deepestClickable(group.getChildAt(at), x, y);
                if (found != null) return found;
            }
        }
        return view.isClickable() ? view : null;
    }

    private static Rect onScreen(View view) {
        int[] at = new int[2];
        view.getLocationOnScreen(at);
        return new Rect(at[0], at[1], at[0] + view.getWidth(), at[1] + view.getHeight());
    }

    @Nullable
    private static Activity activityOf(Context context) {
        while (context instanceof ContextWrapper) {
            if (context instanceof Activity) return (Activity) context;
            context = ((ContextWrapper) context).getBaseContext();
        }
        return null;
    }
}
