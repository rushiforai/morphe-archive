package app.morphe.extension.syncforreddit.ui.glass;

import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.Nullable;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.syncforreddit.ui.navigation.Frost;

/**
 * Sync's sheets in glass: a pane floating a little in from the edges of the screen, rounded all
 * round, rather than a slab across the bottom.
 *
 * <p>Every sheet of Sync's is a {@code s9.f}, and its {@code o2} is handed the sheet's view as it
 * is built, which is where this is called from. The sheet is a window of its own, so it is
 * dressed a frame later, once its view is in that window.
 */
public final class GlassSheets {
    /** The ids Material gives the sheet, which is what is dressed. */
    private static final String SHEET = "design_bottom_sheet";

    /** Sync's callout at the top of some sheets, such as the tip on More actions. */
    private static final String TIP = "tooltip_card";

    /** What each row of a sheet's list was given, so it is given it once. */
    private static final java.util.Map<View, Integer> rows = new app.morphe.extension.syncforreddit.ui.ScreenMap<>();

    private GlassSheets() {}

    private static int accent() {
        try {
            return gb.i.q();
        } catch (Throwable ex) {
            return 0xFF6750A4;
        }
    }

    /**
     * Insets every row of the sheet's lists and rounds it, so a highlighted row is a rounded
     * pill inside the pane rather than a band across it, and makes each one sink when pressed.
     * Rows are bound as the list scrolls, so the sheet is watched while it is up.
     */
    private static void watchRows(View sheet, float density) {
        android.view.ViewTreeObserver observer = sheet.getViewTreeObserver();
        observer.addOnPreDrawListener(new android.view.ViewTreeObserver.OnPreDrawListener() {
            private final int[] where = new int[2];
            private final android.graphics.Rect seen = new android.graphics.Rect();
            /** Where the sheet was and how big when its outline was last worked out. */
            private int outlinedFor;

            @Override
            public boolean onPreDraw() {
                if (!sheet.isAttachedToWindow()) {
                    sheet.getViewTreeObserver().removeOnPreDrawListener(this);
                    return true;
                }
                try {
                    rowsOf(sheet, density, 6);
                    app.morphe.extension.syncforreddit.ui.sheet.ActionNames.oneLine(sheet);
                    fitWords(sheet, 8);
                    // The sheet slides as it is dragged or scrolled open, which moves where the
                    // screen cuts it off. Only then, though: asking for the outline again
                    // redraws the sheet, so asked every frame an open sheet never stopped drawing.
                    sheet.getLocationOnScreen(where);
                    sheet.getWindowVisibleDisplayFrame(seen);
                    int now = java.util.Arrays.hashCode(new int[] {where[0], where[1],
                            sheet.getWidth(), sheet.getHeight(), seen.bottom,
                            paddedFoot(sheet), paddedSide(sheet)});
                    if (now != outlinedFor) {
                        outlinedFor = now;
                        sheet.invalidateOutline();
                    }
                } catch (Throwable ex) {
                    sheet.getViewTreeObserver().removeOnPreDrawListener(this);
                }
                return true;
            }
        });
    }

    /** Each label shrunk to fit its longest word, with the size it had. */
    private static final java.util.Map<android.widget.TextView, Float> fitted =
            new java.util.WeakHashMap<>();
    /** What each label said and how wide it was when last measured. */
    private static final java.util.Map<android.widget.TextView, String> measured =
            new java.util.WeakHashMap<>();
    /** How much each label needs to shrink for its longest word to fit, 1 for not at all. */
    private static final java.util.Map<android.widget.TextView, Float> needs =
            new java.util.WeakHashMap<>();

    /**
     * Shrinks the labels in a sheet just enough that no word is broken across two lines, down to
     * three quarters of their size. Android breaks a word that is wider than the line, and with
     * a large font a short label such as Submit or Settings came out as "Submi" over "t". The
     * cells of a grid, such as More actions' buttons, all take the smallest size any of them
     * needs, so the grid reads as one size; a label across the sheet is fitted on its own.
     */
    private static void fitWords(View sheet, int depth) {
        java.util.List<android.widget.TextView> labels = new java.util.ArrayList<>();
        labelsOf(sheet, depth, labels);
        float cells = 1f;
        boolean changed = false;
        int across = sheet.getWidth();
        for (android.widget.TextView label : labels) {
            int room = label.getWidth() - label.getTotalPaddingLeft()
                    - label.getTotalPaddingRight();
            CharSequence text = label.getText();
            String key = text + "|" + room;
            if (!key.equals(measured.get(label))) {
                measured.put(label, key);
                Float own = fitted.get(label);
                float size = own != null ? own : label.getTextSize();
                android.text.TextPaint paint = new android.text.TextPaint(label.getPaint());
                paint.setTextSize(size);
                float widest = 0;
                for (String word : text.toString().split("\\s+")) {
                    widest = Math.max(widest, paint.measureText(word));
                }
                needs.put(label, widest > room ? Math.max(0.75f, room / widest) : 1f);
                changed = true;
            }
            if (label.getWidth() < across * 0.45f) {
                cells = Math.min(cells, needs.get(label));
            }
        }
        if (!changed) return;
        for (android.widget.TextView label : labels) {
            boolean cell = label.getWidth() < across * 0.45f;
            float scale = cell ? cells : needs.get(label);
            Float own = fitted.get(label);
            float size = own != null ? own : label.getTextSize();
            if (scale < 1f) {
                if (own == null) fitted.put(label, size);
                float wanted = size * scale;
                if (Math.abs(label.getTextSize() - wanted) > 0.5f) {
                    label.setTextSize(android.util.TypedValue.COMPLEX_UNIT_PX, wanted);
                }
            } else if (own != null) {
                fitted.remove(label);
                label.setTextSize(android.util.TypedValue.COMPLEX_UNIT_PX, own);
            }
        }
    }

    private static void labelsOf(View view, int depth,
                                 java.util.List<android.widget.TextView> into) {
        if (view instanceof android.widget.TextView) {
            android.widget.TextView label = (android.widget.TextView) view;
            if (!(label instanceof android.widget.EditText) && label.getWidth() > 0
                    && label.getText() != null && label.getText().length() > 0) {
                into.add(label);
            }
            return;
        }
        if (view instanceof ViewGroup && depth > 0) {
            ViewGroup group = (ViewGroup) view;
            for (int at = 0; at < group.getChildCount(); at++) {
                labelsOf(group.getChildAt(at), depth - 1, into);
            }
        }
    }

    private static void rowsOf(View view, float density, int depth) {
        if (!(view instanceof ViewGroup) || depth == 0) {
            return;
        }
        ViewGroup group = (ViewGroup) view;
        boolean list = group.getClass().getName().endsWith("RecyclerView");
        for (int at = 0; at < group.getChildCount(); at++) {
            View child = group.getChildAt(at);
            if (!list) {
                rowsOf(child, density, depth - 1);
                continue;
            }
            Integer done = rows.get(child);
            if (done != null && done == GlassConfig.generation) {
                continue;
            }
            // A cell of a grid, such as More actions' buttons, keeps its width: inset by as much
            // as a row across the whole sheet, a quarter of the screen lost enough that a label
            // broke in the middle of a word. A cell not laid out yet is asked again next frame.
            if (child.getWidth() == 0) {
                continue;
            }
            rows.put(child, GlassConfig.generation);
            boolean cell = child.getWidth() < group.getWidth() * 0.75f;
            ViewGroup.LayoutParams params = child.getLayoutParams();
            if (!cell && params instanceof ViewGroup.MarginLayoutParams) {
                ViewGroup.MarginLayoutParams around = (ViewGroup.MarginLayoutParams) params;
                int inset = Math.round(8 * density);
                around.leftMargin = inset;
                around.rightMargin = inset;
                child.setLayoutParams(around);
            }
            float radius = GlassConfig.innerDp() * density;
            child.setOutlineProvider(new android.view.ViewOutlineProvider() {
                @Override
                public void getOutline(View of, android.graphics.Outline outline) {
                    outline.setRoundRect(0, 0, of.getWidth(), of.getHeight(), radius);
                }
            });
            child.setClipToOutline(true);
            GlassMotion.pressable(child);
        }
    }

    /** Called as one of Sync's sheets is built, with the sheet and its view. */
    public static void sheet(Object fragment, View view) {
        try {
            if (view == null || !GlassConfig.on || !GlassConfig.sheets) {
                return;
            }
            // Asked about once per sheet: a sheet can reach here twice, and hiding it a second
            // time after its bubble has already begun would leave it invisible.
            float[] touched = GlassConfig.motion && !bubbled.containsKey(view)
                    ? GlassTouch.recent() : null;
            // A sheet opened from the foot of the screen, the bottom bar's buttons above all,
            // already rises from where it was tapped, so it keeps its own slide, unfaded.
            float[] from = touched != null && touched[1]
                    > view.getResources().getDisplayMetrics().heightPixels * FOOT
                    ? null : touched;
            if (from != null) {
                bubbled.put(view, Boolean.TRUE);
                // Whatever happens, the sheet is never left hidden.
                view.postDelayed(() -> view.setAlpha(1f), 1500);
                fadeTheWindow(fragment);
                // Nothing of the sheet is shown until the bubble begins, or the window's first
                // frames draw it whole before it is revealed.
                view.setAlpha(0f);
            }
            view.post(() -> {
                clearTheFoot(fragment);
                View sheet = dress(view.getRootView());
                if (sheet != null && from != null) {
                    openFrom(sheet, view, from);
                } else {
                    view.setAlpha(1f);
                }
            });
        } catch (Throwable ex) {
            Logger.printInfo(() -> "glass: could not dress a sheet: " + ex);
        }
    }

    private static boolean dark;

    /** How far down the screen a touch opens a sheet with its own slide rather than a bubble. */
    private static final float FOOT = 0.82f;

    /** How far each sheet's foot has been padded, so it is padded once. */
    private static final java.util.Map<View, int[]> paddedBy = new app.morphe.extension.syncforreddit.ui.ScreenMap<>();

    /** The sheets that have been bubbled out, so none is twice. */
    private static final java.util.Map<View, Boolean> bubbled = new app.morphe.extension.syncforreddit.ui.ScreenMap<>();

    /** The card the account switcher is drawn in. */
    private static final String ACCOUNTS = "fragment_account_picker_card";

    /**
     * Called as the account switcher, a dialog of its own rather than one of Sync's sheets,
     * builds its view. Its card is given the same glass as a sheet and bubbles out of the
     * avatar that was tapped.
     */
    public static void dialog(Object fragment, View view) {
        try {
            if (view == null || !GlassConfig.on || !GlassConfig.sheets) {
                return;
            }
            float[] from = GlassConfig.motion && !bubbled.containsKey(view)
                    ? GlassTouch.recent() : null;
            if (from != null) {
                bubbled.put(view, Boolean.TRUE);
                view.postDelayed(() -> view.setAlpha(1f), 1500);
                fadeTheWindow(fragment);
                view.setAlpha(0f);
            }
            view.post(() -> {
                View card = view.findViewById(GlassLook.id(ACCOUNTS));
                if (card == null) card = view;
                float density = card.getResources().getDisplayMetrics().density;
                dark = t7.s.e();
                card.setBackground(pane(density));
                card.setElevation(0);
                card.setClipToOutline(true);
                Frost.behind(card, true);
                watchRows(card, density);
                pressAll(card, 6);
                if (from != null) {
                    openFrom(card, view, from);
                } else {
                    view.setAlpha(1f);
                }
            });
        } catch (Throwable ex) {
            Logger.printInfo(() -> "glass: could not dress a dialog: " + ex);
        }
    }

    /**
     * Called as one of Sync's writing screens is built: a comment, a reply, an edit, or a
     * message. It is a window of its own. The wash goes behind it, the toolbar's buttons become
     * bubbles with sending in the accent, the text is written on a pane of glass, and the
     * formatting buttons float as a pill.
     */
    public static void composer(Object fragment, View view) {
        try {
            if (view == null || !GlassConfig.on || !GlassConfig.composers) {
                return;
            }
            view.post(() -> {
                try {
                    dressComposer(view);
                } catch (Throwable ex) {
                    Logger.printInfo(() -> "glass: could not dress a writing screen: " + ex);
                }
            });
        } catch (Throwable ex) {
            Logger.printInfo(() -> "glass: could not dress a writing screen: " + ex);
        }
    }

    private static void dressComposer(View root) {
        float density = root.getResources().getDisplayMetrics().density;
        dark = t7.s.e();
        int background;
        try {
            background = gb.i.Q(dark);
        } catch (Throwable ex) {
            background = dark ? 0xFF1C1C1E : 0xFFF5F5F7;
        }
        int accent = GlassConfig.hue != 0 ? GlassConfig.hue : accent();
        root.setBackground(new Aurora(background, accent, dark));
        int fill = GlassLook.fillColor(dark);
        int edge = GlassLook.edgeColor(dark);
        int side = Math.round(GlassConfig.sideDp * density);

        View toolbar = root.findViewById(GlassLook.id("toolbar"));
        if (toolbar != null) {
            toolbar.setBackground(null);
            toolbar.setElevation(0);
            bubbleButtons(toolbar, fill, edge, accent, density, 4);
        }
        View text = root.findViewById(GlassLook.id("editor_input"));
        if (text != null) {
            GradientDrawable pane = new GradientDrawable();
            pane.setCornerRadius(GlassConfig.cornerDp * density);
            pane.setColor(fill);
            if (edge != 0) pane.setStroke(Math.max(1, Math.round(density)), edge);
            text.setBackground(pane);
            int inner = Math.round(16 * density);
            text.setPadding(inner, inner, inner, inner);
            margins(text, side, Math.round(8 * density), side, Math.round(8 * density));
        }
        View tools = root.findViewById(GlassLook.id("formatting_wrapper"));
        if (tools != null) {
            GradientDrawable pill = new GradientDrawable();
            pill.setCornerRadius(999 * density);
            pill.setColor(fill);
            if (edge != 0) pill.setStroke(Math.max(1, Math.round(density)), edge);
            tools.setBackground(pill);
            tools.setElevation(0);
            tools.setClipToOutline(true);
            margins(tools, side, 0, side, Math.round(10 * density));
            clearInside(tools, 3);
            pressAll(tools, 5);
        }
    }

    private static void bubbleButtons(View view, int fill, int edge, int accent, float density,
            int depth) {
        if (!(view instanceof ViewGroup) || depth == 0) return;
        ViewGroup group = (ViewGroup) view;
        for (int at = 0; at < group.getChildCount(); at++) {
            View child = group.getChildAt(at);
            boolean send = child.getId() == GlassLook.id("menu_submit");
            if (child instanceof android.widget.ImageButton || send
                    || child.getClass().getName().contains("ActionMenuItemView")) {
                int color = send ? (accent & 0x00FFFFFF) | 0x59000000 : fill;
                child.setBackground(new android.graphics.drawable.RippleDrawable(
                        android.content.res.ColorStateList.valueOf(dark ? 0x33FFFFFF : 0x1F000000),
                        new Bubble(color, edge, Math.max(1f, density), 6 * density, 24 * density),
                        null));
                GlassMotion.pressable(child);
            } else {
                bubbleButtons(child, fill, edge, accent, density, depth - 1);
            }
        }
    }

    private static void clearInside(View view, int depth) {
        if (!(view instanceof ViewGroup) || depth == 0) return;
        ViewGroup group = (ViewGroup) view;
        for (int at = 0; at < group.getChildCount(); at++) {
            View child = group.getChildAt(at);
            if (!(child instanceof android.widget.ImageButton)) {
                child.setBackground(null);
            }
            clearInside(child, depth - 1);
        }
    }

    private static void margins(View view, int left, int top, int right, int bottom) {
        ViewGroup.LayoutParams params = view.getLayoutParams();
        if (!(params instanceof ViewGroup.MarginLayoutParams)) return;
        ((ViewGroup.MarginLayoutParams) params).setMargins(left, top, right, bottom);
        view.setLayoutParams(params);
    }

    /** Makes every row that can be tapped sink as it is pressed. */
    private static void pressAll(View view, int depth) {
        if (view.isClickable() && !(view instanceof ViewGroup && depth == 6)) {
            GlassMotion.pressable(view);
        }
        if (!(view instanceof ViewGroup) || depth == 0) return;
        ViewGroup group = (ViewGroup) view;
        for (int at = 0; at < group.getChildCount(); at++) {
            pressAll(group.getChildAt(at), depth - 1);
        }
    }

    /** Whether the glass look is drawing, for a menu of another style's deciding how to look. */
    public static boolean glassy() {
        return GlassConfig.styled();
    }

    /**
     * A dropdown menu's pane in glass: the sheets' own glass, rounded as a card, and frosted
     * where the phone can, so a menu dropped from a button reads as the sheet it stands in for.
     */
    public static void menuPane(View pane, boolean dark, float density) {
        boolean was = GlassSheets.dark;
        GlassSheets.dark = dark;
        GradientDrawable glass = pane(density);
        GlassSheets.dark = was;
        glass.setCornerRadius((GlassConfig.cornerDp + 4) * density);
        pane.setBackground(glass);
        pane.setElevation(0f);
        if (GlassConfig.frosted) app.morphe.extension.syncforreddit.ui.navigation.Frost.behind(pane, true);
    }

    /** The color a chosen row is filled with in glass: the accent, faint, as a tip is. */
    public static int menuChosen(boolean dark) {
        return (accent() & 0x00FFFFFF) | (dark ? 0x40000000 : 0x2E000000);
    }

    /** The glass a sheet or a dialog is drawn on. */
    private static GradientDrawable pane(float density) {
        int background;
        try {
            background = gb.i.Q(dark);
        } catch (Throwable ex) {
            background = dark ? 0xFF1C1C1E : 0xFFFFFFFF;
        }
        GradientDrawable pane = new GradientDrawable();
        pane.setCornerRadius((GlassConfig.cornerDp + 8) * density);
        pane.setColor(dark ? (background & 0x00FFFFFF) | 0xE6000000
                : (GlassLook.tintColor(false) & 0x00FFFFFF) | 0xEB000000);
        int edge = GlassLook.edgeColor(dark);
        if (edge != 0) {
            pane.setStroke(Math.max(1, Math.round(density)), edge);
        }
        return pane;
    }

    @Nullable
    private static View dress(View root) {
        View sheet = root.findViewById(GlassLook.id(SHEET));
        if (sheet == null) {
            return null;
        }
        float density = sheet.getResources().getDisplayMetrics().density;
        dark = t7.s.e();
        int background;
        try {
            background = gb.i.Q(dark);
        } catch (Throwable ex) {
            background = dark ? 0xFF1C1C1E : 0xFFFFFFFF;
        }
        GradientDrawable pane = new GradientDrawable();
        pane.setCornerRadius((GlassConfig.cornerDp + 8) * density);
        pane.setColor(dark ? (background & 0x00FFFFFF) | 0xE6000000
                : (GlassLook.tintColor(false) & 0x00FFFFFF) | 0xEB000000);
        int edge = GlassLook.edgeColor(dark);
        if (edge != 0) {
            pane.setStroke(Math.max(1, Math.round(density)), edge);
        }
        // Whatever Sync draws edge to edge inside the sheet is taken away, so the pane shows.
        clear(sheet, sheet.getWidth(), 4);
        View tip = sheet.findViewById(GlassLook.id(TIP));
        if (tip != null) {
            GradientDrawable tinted = new GradientDrawable();
            tinted.setCornerRadius(GlassConfig.innerDp() * density);
            tinted.setColor((accent() & 0x00FFFFFF) | (dark ? 0x40000000 : 0x2E000000));
            tip.setBackground(tinted);
            tip.setElevation(0);
        }
        watchRows(sheet, density);
        int side = Math.round(GlassConfig.sideDp * density);

        // A sheet is placed by Material, which takes no notice of a margin below it and none
        // to its left either: margins only made it narrower, and left it against the left edge.
        // So the sheet is left the width and the place Material gives it, its pane is drawn
        // inset from its sides and its foot, and it is padded by as much so its rows stay
        // inside the pane. A sheet narrower than the screen already floats, and is not inset
        // at the sides. Given once.
        boolean fullWidth = sheet.getWidth() == 0 || sheet.getWidth() >= root.getWidth() - 2 * side;
        boolean alongTheBottom = sheet.getTop() > root.getHeight() / 3;
        // Along the bottom where chosen (issue #84): edge to edge and down under the gesture
        // handle, as Material's own sheet and Expressive's run, rounded at the top alone. A
        // sheet that drops from the top, or one narrower than the screen, still floats.
        boolean docked = GlassConfig.sheetsAlongTheBottom && fullWidth && alongTheBottom;
        if (docked) {
            float top = (GlassConfig.cornerDp + 8) * density;
            pane.setCornerRadii(new float[] {top, top, top, top, 0, 0, 0, 0});
        }
        int across = fullWidth && !docked ? side : 0;
        int below = 0;
        // Along the bottom, the pane runs on under the gesture handle and the sheet's rows are
        // padded clear of it by the navigation bar's height.
        int handle = 0;
        if (docked && sheet.getRootWindowInsets() != null) {
            handle = sheet.getRootWindowInsets().getStableInsetBottom();
        }
        if (alongTheBottom && !docked) {
            int covered = 0;
            android.view.WindowInsets insets = sheet.getRootWindowInsets();
            if (insets != null) {
                int[] where = new int[2];
                sheet.getLocationOnScreen(where);
                int screen = sheet.getResources().getDisplayMetrics().heightPixels;
                int under = where[1] + sheet.getHeight() - (screen - insets.getStableInsetBottom());
                covered = Math.max(0, Math.min(insets.getStableInsetBottom(), under));
            }
            below = side + covered;
        }
        Drawable behind = new android.graphics.drawable.InsetDrawable(pane, across, 0, across, below);
        int[] padded = paddedBy.get(sheet);
        int foot = below + handle;
        int[] wanted = {across, foot};
        if (padded == null || padded[0] != across || padded[1] != foot) {
            int[] had = padded == null ? new int[] {0, 0} : padded;
            sheet.setPadding(sheet.getPaddingLeft() - had[0] + across, sheet.getPaddingTop(),
                    sheet.getPaddingRight() - had[0] + across,
                    sheet.getPaddingBottom() - had[1] + foot);
            paddedBy.put(sheet, wanted);
        }
        sheet.setBackground(behind);
        // Clipped to the pane, and to the part of it on the screen: a sheet taller than the
        // screen, the subreddit list among them, has its foot off the bottom edge, so its list
        // ran square into the bottom until it was scrolled to the end. The visible foot is
        // rounded and held clear of the bottom as the pane's own foot is.
        float radius = (GlassConfig.cornerDp + 8) * density;
        int gap = side;
        sheet.setOutlineProvider(new android.view.ViewOutlineProvider() {
            @Override
            public void getOutline(View view, android.graphics.Outline outline) {
                if (docked) {
                    // Rounded at the top alone: the rounding at the foot is drawn below it.
                    outline.setRoundRect(0, 0, view.getWidth(),
                            Math.round(view.getHeight() + radius), radius);
                    return;
                }
                int foot = view.getHeight() - paddedFoot(view);
                int[] where = new int[2];
                view.getLocationOnScreen(where);
                // What the window can see, which already leaves out the navigation bar and a
                // keyboard. Working it out from the display's height less the navigation bar took
                // the bar off twice on a phone whose display height already leaves it out, and
                // cut off every sheet's last row as it settled.
                android.graphics.Rect seen = new android.graphics.Rect();
                view.getWindowVisibleDisplayFrame(seen);
                int visible = seen.bottom - gap - where[1];
                int across = paddedSide(view);
                outline.setRoundRect(across, 0, view.getWidth() - across,
                        Math.max(0, Math.min(foot, visible)), radius);
            }
        });
        sheet.setClipToOutline(true);
        Frost.behind(sheet, true);
        return sheet;
    }

    private static int paddedSide(View sheet) {
        int[] padded = paddedBy.get(sheet);
        return padded == null ? 0 : padded[0];
    }

    private static int paddedFoot(View sheet) {
        int[] padded = paddedBy.get(sheet);
        return padded == null ? 0 : padded[1];
    }

    /** Material's emphasized deceleration. */
    private static final android.view.animation.PathInterpolator SETTLE =
            new android.view.animation.PathInterpolator(0.05f, 0.7f, 0.1f, 1f);

    /**
     * Grows the sheet out of the point that was touched to open it, rather than sliding it up
     * from the edge. It starts small and faded at that point and settles into its place.
     */
    private static void openFrom(View sheet, View content, float[] touch) {
        sheet.getViewTreeObserver().addOnPreDrawListener(
                new android.view.ViewTreeObserver.OnPreDrawListener() {
                    @Override
                    public boolean onPreDraw() {
                        // Not laid out yet: a bubble of no size reveals nothing.
                        if (sheet.getWidth() == 0 || sheet.getHeight() == 0) {
                            return true;
                        }
                        sheet.getViewTreeObserver().removeOnPreDrawListener(this);
                        content.setAlpha(1f);
                        int[] where = new int[2];
                        sheet.getLocationOnScreen(where);
                        float pivotX = Math.max(0, Math.min(sheet.getWidth(), touch[0] - where[0]));
                        float pivotY = Math.max(0, Math.min(sheet.getHeight(), touch[1] - where[1]));
                        sheet.setPivotX(pivotX);
                        sheet.setPivotY(pivotY);
                        // A bubble: the pane is revealed as a circle growing out of the touch,
                        // and springs from a little small to its size as it does.
                        float reach = (float) Math.hypot(
                                Math.max(pivotX, sheet.getWidth() - pivotX),
                                Math.max(pivotY, sheet.getHeight() - pivotY));
                        long ms = Math.round(420 * GlassConfig.speed);
                        try {
                            android.animation.Animator reveal =
                                    android.view.ViewAnimationUtils.createCircularReveal(
                                            sheet, Math.round(pivotX), Math.round(pivotY), 0f, reach);
                            reveal.setDuration(ms);
                            reveal.setInterpolator(SETTLE);
                            reveal.start();
                        } catch (Throwable ignored) {
                            // A view not yet attached cannot be revealed; the spring alone will do.
                        }
                        sheet.setScaleX(0.86f);
                        sheet.setScaleY(0.86f);
                        sheet.setAlpha(0.4f);
                        sheet.animate().scaleX(1f).scaleY(1f).alpha(1f)
                                .setDuration(ms)
                                .setInterpolator(new android.view.animation.OvershootInterpolator(1.3f))
                                .withEndAction(() -> {
                                    sheet.setScaleX(1f);
                                    sheet.setScaleY(1f);
                                    sheet.setAlpha(1f);
                                })
                                .start();
                        return true;
                    }
                });
    }

    /**
     * Swaps the sheet window's own slide for a fade, so the growing pane is what is seen. The
     * dialog is found by its type, since the fragment's accessor for it is renamed.
     */
    /**
     * Takes the color off the strip a sheet's window draws behind the navigation bar. Sync paints
     * it in the background color, which under a glass sheet floating clear of the bottom read as
     * a solid band beneath a gap; clear, the dimmed screen runs on to the bottom edge.
     */
    private static void clearTheFoot(Object fragment) {
        android.app.Dialog dialog = dialogOf(fragment);
        if (dialog == null || dialog.getWindow() == null) return;
        android.view.Window window = dialog.getWindow();
        window.setNavigationBarColor(android.graphics.Color.TRANSPARENT);
        if (android.os.Build.VERSION.SDK_INT >= 29) {
            window.setNavigationBarContrastEnforced(false);
        }
        if (GlassConfig.sheetsAlongTheBottom) underTheHandle(window);
    }

    /**
     * A sheet along the bottom runs on under the gesture handle. Clearing the strip's color was
     * not enough: the window still stopped above the navigation bar, so the dimmed screen showed
     * as a band beneath the sheet. The window is laid out over the whole screen instead, and its
     * container held below the status bar, as Expressive's sheets are.
     */
    private static void underTheHandle(android.view.Window window) {
        if (android.os.Build.VERSION.SDK_INT < 30) return;
        window.setDecorFitsSystemWindows(false);
        android.view.WindowManager.LayoutParams params = window.getAttributes();
        params.setFitInsetsTypes(0);
        window.setAttributes(params);
        View decor = window.getDecorView();
        decor.setOnApplyWindowInsetsListener((view, insets) -> {
            View container = view.findViewById(GlassLook.id("container"));
            // Material's container pads itself for the navigation bar, which held the sheet a
            // bar's height above the bottom edge: it stops fitting the bars, and the sheet pads
            // its own rows clear of the gesture handle instead (see dress).
            if (container != null && container.getFitsSystemWindows()) {
                container.setFitsSystemWindows(false);
                container.setPadding(container.getPaddingLeft(), container.getPaddingTop(),
                        container.getPaddingRight(), 0);
            }
            if (container != null
                    && container.getLayoutParams() instanceof ViewGroup.MarginLayoutParams) {
                int top = insets.getInsets(android.view.WindowInsets.Type.statusBars()).top;
                ViewGroup.MarginLayoutParams at =
                        (ViewGroup.MarginLayoutParams) container.getLayoutParams();
                if (at.topMargin != top) {
                    at.topMargin = top;
                    container.setLayoutParams(at);
                }
            }
            return view.onApplyWindowInsets(insets);
        });
        decor.requestApplyInsets();
    }

    @androidx.annotation.Nullable
    private static android.app.Dialog dialogOf(Object fragment) {
        if (fragment == null) return null;
        for (Class<?> type = fragment.getClass(); type != null; type = type.getSuperclass()) {
            for (java.lang.reflect.Method method : type.getDeclaredMethods()) {
                if (method.getParameterTypes().length != 0
                        || !android.app.Dialog.class.isAssignableFrom(method.getReturnType())) {
                    continue;
                }
                try {
                    method.setAccessible(true);
                    android.app.Dialog dialog = (android.app.Dialog) method.invoke(fragment);
                    if (dialog != null) return dialog;
                } catch (Throwable ignored) {
                    // One of the accessors throws where there is no dialog yet; try the next.
                }
            }
        }
        return null;
    }

    private static void fadeTheWindow(Object fragment) {
        if (fragment == null) {
            return;
        }
        for (Class<?> type = fragment.getClass(); type != null; type = type.getSuperclass()) {
            for (java.lang.reflect.Method method : type.getDeclaredMethods()) {
                if (method.getParameterTypes().length != 0
                        || !android.app.Dialog.class.isAssignableFrom(method.getReturnType())) {
                    continue;
                }
                try {
                    method.setAccessible(true);
                    android.app.Dialog dialog = (android.app.Dialog) method.invoke(fragment);
                    if (dialog != null && dialog.getWindow() != null) {
                        dialog.getWindow().setWindowAnimations(android.R.style.Animation_Toast);
                        return;
                    }
                } catch (Throwable ignored) {
                    // One of the accessors throws where there is no dialog yet; try the next.
                }
            }
        }
    }

    private static void clear(View view, int width, int depth) {
        if (!(view instanceof ViewGroup) || depth == 0) {
            return;
        }
        ViewGroup group = (ViewGroup) view;
        for (int at = 0; at < group.getChildCount(); at++) {
            View child = group.getChildAt(at);
            Drawable behind = child.getBackground();
            boolean across = width <= 0 || child.getWidth() >= width * 0.95f;
            if (across && (behind instanceof ColorDrawable || behind instanceof GradientDrawable
                    || (behind != null && behind.getClass().getName().contains("MaterialShape")))) {
                child.setBackground(null);
            }
            clear(child, width, depth - 1);
        }
    }
}
