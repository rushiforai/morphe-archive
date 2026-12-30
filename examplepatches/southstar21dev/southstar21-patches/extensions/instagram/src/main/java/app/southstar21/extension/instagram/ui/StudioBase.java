package app.southstar21.extension.instagram.ui;

import android.app.Activity;
import android.app.Dialog;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Build;
import android.view.DisplayCutout;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewPropertyAnimator;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import app.southstar21.extension.shared.settings.BottomSheet;
import app.southstar21.extension.shared.settings.Dims;
import app.southstar21.extension.shared.settings.Fluid;
import app.southstar21.extension.shared.settings.Motion;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;
import app.southstar21.extension.instagram.ui.PatchIcons;
import app.southstar21.extension.instagram.ui.StudioBase;
import app.southstar21.extension.instagram.settings.Setting;
import app.southstar21.extension.shared.settings.Tr;

/**
 * What the full screen studios (Glass, Look, Mascot) share: their window, the page that scrolls
 * under a band of glass with the round buttons, the floating bar at the bottom, the insets, back,
 * and the sheet that asks about changes that aren't applied yet. Each studio lays out its own
 * page and keeps its own motion; this only builds the parts they have in common.
 */
public abstract class StudioBase {
    protected final Activity activity;
    protected final Fluid.Palette p;
    protected final float density;
    protected final Runnable onClose;

    protected Dialog dialog;
    /** The window's content: the page ({@link #root}), and over it whatever flies in or out. */
    protected FrameLayout host;
    protected FrameLayout root;
    protected ScrollView scroll;
    protected TextView apply;
    protected boolean closing;

    protected StudioBase(Activity activity, Runnable onClose) {
        this.activity = activity;
        this.p = Fluid.Palette.of(activity);
        this.density = activity.getResources().getDisplayMetrics().density;
        this.onClose = onClose;
    }

    protected int dp(float v) {
        return Dims.dp(density, v);
    }

    // region What each studio has

    /** The settings that differ from what's stored, as Apply would store them. */
    protected abstract List<Setting> changed();

    /** How many changes Apply would store. */
    protected int changes() {
        return changed().size();
    }

    /** Closes, first asking about changes that aren't applied yet. */
    protected abstract void requestClose();

    /** Closes right away, with the studio's own motion. */
    protected abstract void close();

    /** The sheet listing the changes, with Apply. */
    protected abstract void applySheet();

    /** Those of {@code settings} that {@code differs}, in order. */
    protected static List<Setting> changedOf(Iterable<Setting> settings, Predicate<Setting> differs) {
        List<Setting> list = new ArrayList<>();
        for (Setting s : settings) {
            if (differs.test(s)) list.add(s);
        }
        return list;
    }

    // endregion

    // region Window

    /** The studio's window, in the system's light or dark theme; back asks before closing. */
    protected Dialog newDialog() {
        return new Dialog(activity, p.dark ? android.R.style.Theme_DeviceDefault_NoActionBar
                : android.R.style.Theme_DeviceDefault_Light_NoActionBar) {
            @Override
            public void onBackPressed() {
                requestClose();
            }
        };
    }

    /** The page's root, in the page's color. */
    protected FrameLayout newRoot() {
        FrameLayout root = new FrameLayout(activity);
        root.setBackgroundColor(p.bg);
        return root;
    }

    /** The scrolling page with {@code list} in it, over the whole of {@link #root}. */
    protected ScrollView addScroll(LinearLayout list) {
        ScrollView scroll = newPageScroll(list);
        root.addView(scroll, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));
        homeScroll = scroll;
        return scroll;
    }

    private ScrollView newPageScroll(LinearLayout list) {
        ScrollView scroll = new ScrollView(activity);
        scroll.setVerticalScrollBarEnabled(false);
        scroll.setClipToPadding(false);
        scroll.setOverScrollMode(View.OVER_SCROLL_NEVER);
        list.setOrientation(LinearLayout.VERTICAL);
        if (list.getParent() instanceof ViewGroup) ((ViewGroup) list.getParent()).removeView(list);
        scroll.addView(list, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        return scroll;
    }

    // endregion

    // region Pages

    /** The studio's own page, from {@link #addScroll}; the small pages open over it. */
    protected ScrollView homeScroll;
    /** The glass band at the top and the floating bar, which blur whichever page is on top. */
    protected Fluid.Glass topBand, bottomBar;
    /** The small pages opened over the home page, the one on top last. */
    protected final List<ScrollView> pageStack = new ArrayList<>();
    /** True while a page slides in or out: taps on Back wait for it. */
    protected boolean pageMoving;
    private int padLeft, padTop, padRight, padBottom;
    private boolean padded;

    /** Pads every page, open now or later, for the bars and the buttons (the insets). */
    protected void padPages(int left, int top, int right, int bottom) {
        padLeft = left;
        padTop = top;
        padRight = right;
        padBottom = bottom;
        padded = true;
        if (homeScroll != null) homeScroll.setPadding(left, top, right, bottom);
        for (ScrollView page : pageStack) page.setPadding(left, top, right, bottom);
    }

    /** Whether a small page is open over the home page. */
    protected boolean onSmallPage() {
        return !pageStack.isEmpty();
    }

    private float pageWidth() {
        return root.getWidth() > 0 ? root.getWidth() : activity.getResources().getDisplayMetrics().widthPixels;
    }

    /**
     * Opens {@code list} as a page over the one on show: it slides in from the side and the page
     * under it eases back. {@link #scroll} is the new page from here on, and the glass at the top
     * and the bar at the bottom blur it. {@code list} may have been a page before.
     */
    protected ScrollView pushPage(LinearLayout list) {
        ScrollView under = scroll;
        ScrollView page = newPageScroll(list);
        page.setBackgroundColor(p.bg);
        if (padded) page.setPadding(padLeft, padTop, padRight, padBottom);
        // Right over the page under it, below the band, the buttons and the bar.
        root.addView(page, root.indexOfChild(under) + 1, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        pageStack.add(page);
        scroll = page;
        followPage(page);
        float w = pageWidth();
        pageMoving = true;
        page.setTranslationX(dir() * w);
        page.animate().translationX(0f).setDuration(Motion.SLOW).setInterpolator(Motion.EASE)
                .withEndAction(() -> {
                    pageMoving = false;
                    // Hidden under it: nothing on it draws until it is back.
                    if (scroll == page) under.setVisibility(View.INVISIBLE);
                }).start();
        under.animate().translationX(-dir() * w * 0.25f).alpha(0.5f).setDuration(Motion.SLOW)
                .setInterpolator(Motion.EASE).start();
        Motion.cascade(list, 60);
        return page;
    }

    /**
     * Closes the page on top: it slides away and the one under it comes back. {@code after} runs
     * once it has gone. False if there was no page to close.
     */
    protected boolean popPage(Runnable after) {
        if (pageStack.isEmpty()) return false;
        if (pageMoving) return true;
        ScrollView page = pageStack.remove(pageStack.size() - 1);
        ScrollView under = pageStack.isEmpty() ? homeScroll : pageStack.get(pageStack.size() - 1);
        under.setVisibility(View.VISIBLE);
        scroll = under;
        followPage(under);
        pageMoving = true;
        page.animate().cancel();
        page.animate().translationX(dir() * pageWidth()).setDuration(Motion.LONG).setInterpolator(Motion.CLOSE)
                .withEndAction(() -> {
                    pageMoving = false;
                    root.removeView(page);
                    // The list goes back to no page, so it can open again.
                    if (page.getChildCount() > 0) page.removeViewAt(0);
                    if (after != null) after.run();
                }).start();
        under.animate().cancel();
        under.animate().translationX(0f).alpha(1f).setDuration(Motion.LONG).setInterpolator(Motion.CLOSE).start();
        return true;
    }

    private void followPage(ScrollView page) {
        if (topBand != null) topBand.setSource(page);
        if (bottomBar != null) bottomBar.setSource(page);
    }

    /** A page's big title and the grey line under it, at the top of {@code list}; returns the line. */
    protected TextView addPageHead(LinearLayout list, String title, String line) {
        LinearLayout head = new LinearLayout(activity);
        head.setOrientation(LinearLayout.VERTICAL);
        head.setPadding(dp(24), dp(2), dp(24), 0);
        head.addView(Fluid.title(activity, title, p));
        TextView sub = Fluid.text(activity, line, 14, p.sub, android.graphics.Typeface.DEFAULT);
        sub.setLineSpacing(0, 1.15f);
        sub.setPadding(0, dp(6), 0, 0);
        head.addView(sub);
        list.addView(head);
        return sub;
    }

    /**
     * A row that opens a small page, as the menu's home rows look: a line icon on a soft disc, the
     * name, its value in the accent under it, and an arrow that says a tap opens more. {@code end}
     * (a switch, say) goes at the end, after a thin line, or nothing. The whole row is the button.
     * The value's TextView is the row's tag.
     */
    protected LinearLayout openRow(String icon, String name, View end, Runnable onTap) {
        return openRow(icon, name, end, onTap, true);
    }

    /** Like {@link #openRow(String, String, View, Runnable)}; without {@code opens}, no arrow (a tap only flips {@code end}). */
    protected LinearLayout openRow(String icon, String name, View end, Runnable onTap, boolean opens) {
        LinearLayout row = new LinearLayout(activity);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setMinimumHeight(dp(64));
        row.setPaddingRelative(dp(16), dp(10), dp(end != null ? 18 : 20), dp(10));
        row.addView(Fluid.iconWell(activity, p, PatchIcons.line(icon, p.icon, density, 20), 36, 20),
                new LinearLayout.LayoutParams(dp(36), dp(36)));
        LinearLayout words = new LinearLayout(activity);
        words.setOrientation(LinearLayout.VERTICAL);
        TextView n = Fluid.text(activity, name, 17, p.text, Fluid.REGULAR);
        n.setLineSpacing(0, 1.1f);
        words.addView(n);
        TextView value = Fluid.value(activity, "", p);
        words.addView(value);
        LinearLayout.LayoutParams wordsLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        wordsLp.setMarginStart(dp(14));
        row.addView(words, wordsLp);
        if (opens) {
            // The arrow: a tap opens this one's own page, with more to change.
            ImageView arrow = new ImageView(activity);
            arrow.setImageDrawable(PatchIcons.line("chev", p.sub, density, 18, 2f));
            arrow.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            LinearLayout.LayoutParams arrowLp = new LinearLayout.LayoutParams(dp(18), dp(18));
            arrowLp.setMarginStart(dp(10));
            row.addView(arrow, arrowLp);
        }
        if (end != null) {
            View line = new View(activity);
            line.setBackgroundColor(p.div);
            LinearLayout.LayoutParams lineLp = new LinearLayout.LayoutParams(Math.max(1, dp(1)), dp(30));
            lineLp.setMarginStart(dp(12));
            lineLp.setMarginEnd(dp(14));
            row.addView(line, lineLp);
            row.addView(end);
        }
        android.graphics.drawable.StateListDrawable wash = new android.graphics.drawable.StateListDrawable();
        wash.addState(new int[]{android.R.attr.state_pressed}, new ColorDrawable(p.dark ? 0x14FFFFFF : 0x1A78788C));
        wash.addState(new int[]{}, new ColorDrawable(Color.TRANSPARENT));
        wash.setExitFadeDuration(200);
        row.setBackground(wash);
        row.setClickable(true);
        row.setOnClickListener(v -> {
            if (!pageMoving && !closing) onTap.run();
        });
        row.setTag(value);
        return row;
    }

    /** Sets the value line of an {@link #openRow}. */
    protected static void setRowValue(LinearLayout row, String value) {
        if (row != null && row.getTag() instanceof TextView) ((TextView) row.getTag()).setText(Tr.t(value));
    }

    // endregion

    // region Window, the rest

    /** Puts {@link #host} in the window and makes the window full screen, see-through at the bars. */
    protected void fillWindow(boolean resizeForKeyboard) {
        Fluid.mirrorText(host);
        dialog.setContentView(app.southstar21.extension.shared.settings.Dims.inMenuDirection(host));
        Window window = dialog.getWindow();
        if (window == null) return;
        window.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
        window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        // Typing in a field, the page makes room for the keyboard.
        if (resizeForKeyboard) window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
        window.setStatusBarColor(Color.TRANSPARENT);
        window.setNavigationBarColor(Color.TRANSPARENT);
        window.clearFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
        window.setWindowAnimations(0);
        window.getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                | (p.dark ? 0 : View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR | View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR));
    }

    /** 1 when pages and carousels run from the left to the right, -1 mirrored. */
    protected float dir() {
        return Dims.menuRtl(activity) ? -1f : 1f;
    }

    /** The page coming in: from a little smaller and see-through, to full size. */
    protected ViewPropertyAnimator growIn() {
        return root.animate().alpha(1f).scaleX(1f).scaleY(1f).setDuration(420).setInterpolator(Motion.SPRING);
    }

    /** The page going: a little smaller as it fades. */
    protected ViewPropertyAnimator shrinkOut() {
        return root.animate().alpha(0f).scaleX(0.96f).scaleY(0.96f).setDuration(Motion.BASE)
                .setInterpolator(Motion.EASE);
    }

    // endregion

    // region Header and bar

    /** The top: one band of glass under the round buttons, which blurs for all of them. */
    protected Fluid.Glass addBand(FrameLayout.LayoutParams lp) {
        Fluid.Glass band = new Fluid.Glass(activity, p, Fluid.Glass.BAND);
        band.setSource(scroll);
        root.addView(band, lp);
        topBand = band;
        return band;
    }

    /**
     * The round buttons at the top: Back, and at the end "What each thing does" and Reset when
     * there's {@code help}, Reset alone without, or nothing more without either.
     */
    protected FrameLayout addTopRow(Runnable help, Runnable reset) {
        FrameLayout top = new FrameLayout(activity);
        top.addView(Fluid.roundButton(activity, p, Fluid.Icon.BACK, "Back", this::requestClose),
                new FrameLayout.LayoutParams(dp(44), dp(44), Gravity.START | Gravity.CENTER_VERTICAL));
        if (help != null) {
            // What each thing does, then Reset.
            LinearLayout tools = new LinearLayout(activity);
            View helpButton = Fluid.roundButton(activity, p, Fluid.Icon.RESET, "What each thing does", help);
            ((ImageView) ((FrameLayout) helpButton).getChildAt(0)).setImageDrawable(
                    PatchIcons.line("help", p.icon, density, 22, 1.9f));
            tools.addView(helpButton, new LinearLayout.LayoutParams(dp(44), dp(44)));
            LinearLayout.LayoutParams resetLp = new LinearLayout.LayoutParams(dp(44), dp(44));
            resetLp.setMarginStart(dp(8));
            tools.addView(Fluid.roundButton(activity, p, Fluid.Icon.RESET, "Reset to defaults", reset), resetLp);
            top.addView(tools, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(44),
                    Gravity.END | Gravity.CENTER_VERTICAL));
        } else if (reset != null) {
            top.addView(Fluid.roundButton(activity, p, Fluid.Icon.RESET, "Reset to defaults", reset),
                    new FrameLayout.LayoutParams(dp(44), dp(44), Gravity.END | Gravity.CENTER_VERTICAL));
        }
        top.setPadding(dp(14), 0, dp(14), 0);
        root.addView(top, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(56), Gravity.TOP));
        return top;
    }

    /** The bottom: {@code content} (Apply, and whatever goes with it) on a floating glass bar. */
    protected Fluid.Glass addBar(View content, FrameLayout.LayoutParams barLp) {
        Fluid.Glass bar = new Fluid.Glass(activity, p, Fluid.Glass.BAR);
        bar.setSource(scroll);
        bar.setPadding(dp(7), dp(7), dp(7), dp(7));
        bar.addView(content, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(52)));
        root.addView(bar, barLp);
        bottomBar = bar;
        return bar;
    }

    /** The bar's Apply as words, dim until there's something to apply (see the studio's updateStatus). */
    protected TextView applyText(Runnable onTap) {
        TextView t = Fluid.text(activity, "Apply", 17, p.sub, Fluid.BOLD);
        t.setGravity(Gravity.CENTER);
        t.setClickable(true);
        t.setFocusable(true);
        t.setOnClickListener(v -> onTap.run());
        Fluid.press(t);
        return t;
    }

    // endregion

    // region Insets

    /** The window's insets as the studios lay out around them. */
    protected static final class Bars {
        public final int top, bottom, left, right, keyboard;

        Bars(int top, int bottom, int left, int right, int keyboard) {
            this.top = top;
            this.bottom = bottom;
            this.left = left;
            this.right = right;
            this.keyboard = keyboard;
        }

        /** The bars and a cutout (the sides too, in landscape), and the keyboard on its own. */
        public static Bars of(WindowInsets insets) {
            if (Build.VERSION.SDK_INT >= 30) {
                android.graphics.Insets bars = insets.getInsets(WindowInsets.Type.systemBars());
                android.graphics.Insets cut = insets.getInsets(WindowInsets.Type.displayCutout());
                return new Bars(Math.max(bars.top, cut.top), Math.max(bars.bottom, cut.bottom),
                        Math.max(bars.left, cut.left), Math.max(bars.right, cut.right),
                        insets.getInsets(WindowInsets.Type.ime()).bottom);
            }
            int t = insets.getSystemWindowInsetTop();
            int b = insets.getSystemWindowInsetBottom();
            int l = insets.getSystemWindowInsetLeft();
            int r = insets.getSystemWindowInsetRight();
            DisplayCutout cut = insets.getDisplayCutout();
            if (cut != null) {
                t = Math.max(t, cut.getSafeInsetTop());
                l = Math.max(l, cut.getSafeInsetLeft());
                r = Math.max(r, cut.getSafeInsetRight());
            }
            return new Bars(t, b, l, r, 0);
        }

        /** The system window insets alone, without a cutout of their own. */
        public static Bars system(WindowInsets insets) {
            return new Bars(insets.getSystemWindowInsetTop(), insets.getSystemWindowInsetBottom(),
                    insets.getSystemWindowInsetLeft(), insets.getSystemWindowInsetRight(), 0);
        }
    }

    // endregion

    // region Sheets

    /** A sheet's card, with its grabber. */
    protected LinearLayout sheetCard() {
        return BottomSheet.card(activity, p);
    }

    protected TextView sheetTitle(String s) {
        return BottomSheet.title(activity, p, s);
    }

    protected TextView sheetText(String s) {
        return BottomSheet.note(activity, p, s);
    }

    /** A sheet's quieter button, such as Discard. */
    protected TextView sheetPlain(String label, Runnable action) {
        return BottomSheet.plain(activity, p, label, action);
    }

    /** Two buttons side by side at the bottom of a sheet. */
    protected View sheetButtons(View left, View right) {
        return BottomSheet.buttons(activity, left, right);
    }

    /** How much the sheets dim the studio under them. */
    protected float sheetDim() {
        return 0.3f;
    }

    /**
     * Asks about {@code count} changes that aren't applied yet: Discard closes, Apply opens the
     * apply sheet once this one is down. With {@code once}, only the first tap of either counts.
     * {@code hold} runs as the sheet comes up and as Apply is tapped, {@code release} as each of
     * those is over (the sheet gone, the apply sheet opening), or both are null.
     */
    protected void askApply(int count, boolean once, Runnable hold, Runnable release) {
        LinearLayout sheet = sheetCard();
        sheet.addView(sheetTitle("Apply your changes?"));
        sheet.addView(sheetText(Tr.n(count, "You changed 1 thing that isn't applied yet.",
                "You changed %s things that aren't applied yet.")));
        Runnable[] dismiss = new Runnable[1];
        boolean[] chosen = {false};
        TextView discard = sheetPlain("Discard", () -> {
            if (once) {
                if (chosen[0]) return;
                chosen[0] = true;
            }
            dismiss[0].run();
            close();
        });
        // Red: it throws the changes away.
        discard.setTextColor(p.danger);
        sheet.addView(sheetButtons(discard, Fluid.button(activity, p, "Apply", true, () -> {
            if (once) {
                if (chosen[0]) return;
                chosen[0] = true;
            }
            if (hold != null) hold.run();
            dismiss[0].run();
            root.postDelayed(() -> {
                if (release != null) release.run();
                applySheet();
            }, 320);
        })));
        if (hold != null) hold.run();
        dismiss[0] = BottomSheet.present(activity, sheet, sheetDim(), p.dark, false, release);
    }

    // endregion
}
