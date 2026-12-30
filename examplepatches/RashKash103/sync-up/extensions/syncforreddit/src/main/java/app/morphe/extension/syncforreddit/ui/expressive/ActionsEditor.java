package app.morphe.extension.syncforreddit.ui.expressive;

import android.animation.ValueAnimator;
import android.app.Dialog;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.Menu;
import android.view.MenuItem;
import android.view.MotionEvent;
import android.view.SubMenu;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.view.animation.PathInterpolator;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.annotation.Nullable;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import app.morphe.extension.shared.Logger;

/**
 * The three-dot menu on More actions as a sheet of its own: every action with its icon and a
 * switch, the ones shown in their order with a handle to drag them by, and Reset order at the
 * foot. Sync's own menu is a pop-up of checkboxes under a submenu, and its order can only be
 * changed by holding an action on the sheet itself.
 *
 * <p>Everything a switch does is still Sync's: Sync's menu is built as before and each switch
 * hands its tap to Sync's own listener with Sync's own item, which writes the setting, adds the
 * action to the order or takes it out, and redraws the sheet. Only a new order is written here,
 * through the register's own list and its own save, the same two Sync's drag uses.
 */
public final class ActionsEditor {
    private ActionsEditor() {}

    static final PathInterpolator EASE = new PathInterpolator(0.2f, 0f, 0f, 1f);

    /** The two of Sync's sheets that carry the menu, each with its own register. */
    private interface Register {
        String name(int action);
        int icon(int action);
        List<Integer> order();
        void save();
    }

    private static final Register FEED = new Register() {
        public String name(int action) { return t7.b.h(action); }
        public int icon(int action) { return t7.b.d(action); }
        public List<Integer> order() { return t7.b.e().c(); }
        public void save() { t7.b.e().k(); }
    };

    private static final Register THREAD = new Register() {
        public String name(int action) { return t7.h.h(action); }
        public int icon(int action) { return t7.h.d(action); }
        public List<Integer> order() { return t7.h.e().c(); }
        public void save() { t7.h.e().k(); }
    };

    /** Where a menu's words and the register's differ for the same action. */
    private static final Map<String, String> SAME = new HashMap<>();

    static {
        SAME.put("view", "change view");
        SAME.put("recently viewed", "recents");
    }

    /** Stands in for the feed's More actions menu where the style asks, or shows Sync's. */
    public static void feed(m.e popup) {
        show(popup, FEED);
    }

    /** Stands in for a thread's More actions menu where the style asks, or shows Sync's. */
    public static void thread(m.e popup) {
        show(popup, THREAD);
    }

    private static void show(m.e popup, Register register) {
        boolean taken = false;
        try {
            if (ExpressiveConfig.styled() && ExpressiveConfig.actionsEditor) {
                taken = open(popup, register);
            }
        } catch (Throwable ex) {
            Logger.printInfo(() -> "expressive: could not open the actions editor: " + ex);
        }
        if (!taken) {
            syncsMenuAt = android.os.SystemClock.uptimeMillis();
            popup.e();
        }
    }

    /** When Sync's own pop-up menu was last shown in place of the editor. */
    private static long syncsMenuAt = -1;

    /**
     * @return Whether Sync's own pop-up menu was shown at or after a moment: a dropdown's
     * Choose actions hands the tap on, and the pop-up then takes focus from it.
     */
    static boolean syncsMenuSince(long since) {
        return syncsMenuAt >= since;
    }

    /** One of the menu's switches: the item Sync made for it, and the action it is about. */
    private static final class Entry {
        MenuItem item;
        String name;
        int action = -1;
        boolean on;
    }

    /** Everything the sheet needs while it is up. */
    private static final class Sheet {
        Context context;
        Register register;
        m.e.d listener;
        @Nullable Object fragment;
        boolean dark;
        float density;
        final List<Entry> entries = new ArrayList<>();
        final List<Entry> switches = new ArrayList<>();
        @Nullable MenuItem reset;
        LinearLayout body;
        Dialog dialog;
    }

    private static boolean open(m.e popup, Register register) throws Exception {
        View anchor = fieldOf(popup, View.class);
        m.e.d listener = fieldOf(popup, m.e.d.class);
        if (anchor == null || listener == null) return false;
        Sheet sheet = new Sheet();
        sheet.context = anchor.getContext();
        sheet.register = register;
        sheet.listener = listener;
        sheet.fragment = fragmentOf(listener);
        sheet.dark = ExpressiveLook.dark();
        sheet.density = sheet.context.getResources().getDisplayMetrics().density;

        Map<String, Integer> numbers = numbers(register);
        Menu menu = popup.a();
        for (int at = 0; at < menu.size(); at++) {
            MenuItem item = menu.getItem(at);
            if (!item.isVisible()) continue;
            if (item.hasSubMenu()) {
                SubMenu actions = item.getSubMenu();
                for (int inner = 0; inner < actions.size(); inner++) {
                    MenuItem action = actions.getItem(inner);
                    if (!action.isVisible() || !action.isCheckable()) continue;
                    Entry entry = new Entry();
                    entry.item = action;
                    entry.name = String.valueOf(action.getTitle());
                    entry.on = action.isChecked();
                    Integer number = numbers.get(plain(entry.name));
                    if (number == null) number = numbers.get(SAME.get(plain(entry.name)));
                    if (number != null) {
                        entry.action = number;
                        // The fuller of the two names: Sync's menu says View for the grid's
                        // Change View, and the grid says Recents for the menu's Recently viewed.
                        String named = register.name(number).replace('\n', ' ').trim();
                        if (named.length() > entry.name.length()) entry.name = named;
                    }
                    sheet.entries.add(entry);
                }
            } else if (item.isCheckable()) {
                Entry entry = new Entry();
                entry.item = item;
                entry.name = String.valueOf(item.getTitle());
                entry.on = item.isChecked();
                sheet.switches.add(entry);
            } else {
                sheet.reset = item;
            }
        }
        if (sheet.entries.isEmpty()) return false;
        build(sheet);
        return true;
    }

    /** Each number the register knows, by its name in lower case on one line. */
    private static Map<String, Integer> numbers(Register register) {
        Map<String, Integer> found = new HashMap<>();
        for (int action = 0; action < 64; action++) {
            try {
                String name = register.name(action);
                if (name != null) found.put(plain(name), action);
            } catch (Throwable unknown) {
                // Not an action.
            }
        }
        return found;
    }

    private static String plain(@Nullable String name) {
        if (name == null) return "";
        return name.replace('\n', ' ').replaceAll("\\s+", " ").trim().toLowerCase(Locale.ROOT);
    }

    // ----------------------------------------------------------------------------------------
    // The sheet.

    private static void build(Sheet sheet) {
        Context context = sheet.context;
        boolean dark = sheet.dark;
        float density = sheet.density;

        Frame frame = frame(context, dark, density, "Customize actions",
                "Drag an action by its handle to move it. Turn off what you don't use.");
        sheet.dialog = frame.dialog;
        sheet.body = frame.body;
        Dialog dialog = frame.dialog;

        // The foot: Reset order beside Done, as a dialog's buttons are.
        if (sheet.reset != null) {
            TextView reset = button(context, "Reset order", false, dark, density);
            MenuItem item = sheet.reset;
            reset.setOnClickListener(view -> confirmReset(context,
                    "Put the actions back in Sync's own order?", () -> {
                        view.performHapticFeedback(HapticFeedbackConstants.CONFIRM);
                        hand(sheet, item);
                        fill(sheet);
                    }));
            frame.foot.addView(reset);
        }
        TextView done = button(context, "Done", true, dark, density);
        done.setOnClickListener(view -> dialog.dismiss());
        LinearLayout.LayoutParams doneAt = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        doneAt.leftMargin = dp(8, density);
        frame.foot.addView(done, doneAt);

        fill(sheet);
        show(frame);
    }

    /** Asks before a reset is carried out, since it throws away what was chosen. */
    static void confirmReset(Context context, String question, Runnable reset) {
        app.morphe.extension.syncforreddit.ui.feedback.record.OnScreen.show(
                new android.app.AlertDialog.Builder(context)
                        .setTitle("Reset?")
                        .setMessage(question)
                        .setNegativeButton("Cancel", null)
                        .setPositiveButton("Reset", (dialog, which) -> reset.run()));
    }

    /** A sheet's frame: the dialog, the list its rows go in, and the foot its buttons go in. */
    static final class Frame {
        Dialog dialog;
        LinearLayout pane;
        LinearLayout body;
        LinearLayout foot;
        Context context;
        float density;
    }

    /**
     * Builds the sheet these editors are drawn in: rounded 28dp at the top on Material's low
     * container color, with its handle, a title, a line saying what to do, a list that scrolls,
     * and a foot for the buttons. Nothing is shown until {@link #show}.
     */
    static Frame frame(Context context, boolean dark, float density, String titleWords,
            String noteWords) {
        Frame frame = new Frame();
        frame.context = context;
        frame.density = density;
        Dialog dialog = new Dialog(context);
        frame.dialog = dialog;
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);

        LinearLayout pane = new LinearLayout(context);
        frame.pane = pane;
        pane.setOrientation(LinearLayout.VERTICAL);
        GradientDrawable ground = new GradientDrawable();
        ground.setColor(Colors.containerLow(dark));
        float corner = 28 * density;
        ground.setCornerRadii(new float[] {corner, corner, corner, corner, 0, 0, 0, 0});
        pane.setBackground(ground);
        pane.setClipToOutline(true);
        // Told apart from a dialog by this, so that the back gesture slides it down as it does
        // Sync's own sheets rather than shrinking it.
        pane.setTag(SHEET_TAG);

        // The handle, the title, and the line under it are what the sheet is pulled down by.
        LinearLayout header = new LinearLayout(context);
        header.setOrientation(LinearLayout.VERTICAL);
        pane.addView(header, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        header.setOnTouchListener(new PullDown(frame));

        View handle = new View(context);
        GradientDrawable bar = new GradientDrawable();
        bar.setColor(Colors.withAlpha(Colors.onSurfaceVariant(dark), 0x66));
        bar.setCornerRadius(2 * density);
        handle.setBackground(bar);
        LinearLayout.LayoutParams handleAt = new LinearLayout.LayoutParams(dp(32, density),
                dp(4, density));
        handleAt.gravity = Gravity.CENTER_HORIZONTAL;
        handleAt.topMargin = dp(16, density);
        header.addView(handle, handleAt);

        TextView title = new TextView(context);
        title.setText(titleWords);
        title.setTextColor(Colors.onSurface(dark));
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 22);
        title.setGravity(Gravity.CENTER_HORIZONTAL);
        LinearLayout.LayoutParams titleAt = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        titleAt.topMargin = dp(20, density);
        titleAt.leftMargin = dp(24, density);
        titleAt.rightMargin = dp(24, density);
        header.addView(title, titleAt);

        TextView note = new TextView(context);
        note.setText(noteWords);
        note.setTextColor(Colors.onSurfaceVariant(dark));
        note.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        note.setGravity(Gravity.CENTER_HORIZONTAL);
        LinearLayout.LayoutParams noteAt = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        noteAt.topMargin = dp(6, density);
        noteAt.leftMargin = dp(24, density);
        noteAt.rightMargin = dp(24, density);
        noteAt.bottomMargin = dp(8, density);
        header.addView(note, noteAt);

        ScrollView scroll = new ScrollView(context);
        scroll.setClipToPadding(false);
        scroll.setVerticalScrollBarEnabled(false);
        LinearLayout body = new LinearLayout(context);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setPadding(dp(16, density), 0, dp(16, density), dp(8, density));
        body.setClipChildren(false);
        scroll.addView(body, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        frame.body = body;
        pane.addView(scroll, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                0, 1f));

        LinearLayout foot = new LinearLayout(context);
        foot.setOrientation(LinearLayout.HORIZONTAL);
        foot.setGravity(Gravity.END | Gravity.CENTER_VERTICAL);
        foot.setPadding(dp(24, density), dp(12, density), dp(24, density), dp(16, density));
        frame.foot = foot;
        pane.addView(foot, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        return frame;
    }

    /** What a sheet of ours is marked with, for the back gesture to know it as a sheet. */
    public static final String SHEET_TAG = "sync-up-sheet";

    /**
     * Pulls the sheet down by its top, as Material's sheets are: it follows the finger down
     * and not up, closes when let go past a third of its height or flung down, and otherwise
     * settles back.
     */
    private static final class PullDown implements View.OnTouchListener {
        private final Frame frame;
        private float startY;
        private float lastY;
        private long lastAt;
        private float speed;

        PullDown(Frame frame) {
            this.frame = frame;
        }

        @Override
        public boolean onTouch(View header, MotionEvent event) {
            View pane = frame.pane;
            switch (event.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    pane.animate().cancel();
                    startY = event.getRawY() - pane.getTranslationY();
                    lastY = event.getRawY();
                    lastAt = event.getEventTime();
                    speed = 0;
                    return true;
                case MotionEvent.ACTION_MOVE: {
                    float y = event.getRawY();
                    long at = event.getEventTime();
                    if (at > lastAt) speed = (y - lastY) / (at - lastAt);
                    lastY = y;
                    lastAt = at;
                    pane.setTranslationY(Math.max(0, y - startY));
                    return true;
                }
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL: {
                    float moved = pane.getTranslationY();
                    boolean flung = speed > 1.2f * frame.density;
                    boolean far = moved > pane.getHeight() / 3f;
                    if (event.getActionMasked() == MotionEvent.ACTION_UP && (flung || far)) {
                        header.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
                        pane.animate().translationY(pane.getHeight()).setDuration(200)
                                .setInterpolator(EASE)
                                .withEndAction(() -> {
                                    try {
                                        frame.dialog.dismiss();
                                    } catch (Throwable ignored) {
                                        // Already gone.
                                    }
                                }).start();
                    } else {
                        pane.animate().translationY(0).setDuration(250).setInterpolator(EASE)
                                .start();
                    }
                    return true;
                }
                default:
                    return false;
            }
        }
    }

    /** Puts a frame up from the foot of the screen, as Material's sheets come in. */
    static void show(Frame frame) {
        Context context = frame.context;
        float density = frame.density;
        Dialog dialog = frame.dialog;
        LinearLayout pane = frame.pane;
        LinearLayout foot = frame.foot;
        dialog.setContentView(pane);
        Window window = dialog.getWindow();
        if (window != null) {
            window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            window.setGravity(Gravity.BOTTOM);
            window.setDimAmount(0.32f);
            window.addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
            int tall = context.getResources().getDisplayMetrics().heightPixels;
            int wide = context.getResources().getDisplayMetrics().widthPixels;
            // Material's sheet stops at 640dp wide and is centered on anything wider.
            int width = Math.min(wide, dp(640, density));
            window.setLayout(width, Math.round(tall * 0.85f));
            window.setWindowAnimations(android.R.style.Animation_InputMethod);
            // The sheet runs under the gesture handle, as Material's does, and pads its foot by
            // as much as the system takes there.
            window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
            window.setNavigationBarColor(Color.TRANSPARENT);
            if (android.os.Build.VERSION.SDK_INT >= 30) {
                window.setDecorFitsSystemWindows(false);
                // A dialog's window is laid out clear of the system's bars unless told not to.
                WindowManager.LayoutParams params = window.getAttributes();
                params.setFitInsetsTypes(0);
                window.setAttributes(params);
                int footPadding = foot.getPaddingBottom();
                pane.setOnApplyWindowInsetsListener((view, insets) -> {
                    int below = insets.getInsets(android.view.WindowInsets.Type.navigationBars()).bottom;
                    foot.setPadding(foot.getPaddingLeft(), foot.getPaddingTop(),
                            foot.getPaddingRight(), footPadding + below);
                    return insets;
                });
            }
        }
        dialog.show();
        // Watched while the screen is recorded, and given the app's font, as every dialog of
        // ours is. That also hands it to the style's dialogs, whose pane would sit behind the
        // sheet's own, so the window is made clear again afterwards.
        app.morphe.extension.syncforreddit.ui.feedback.record.OnScreen.shown(dialog);
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        }
    }

    /** Lays the rows out afresh from what Sync has now. */
    private static void fill(Sheet sheet) {
        Context context = sheet.context;
        boolean dark = sheet.dark;
        float density = sheet.density;
        LinearLayout body = sheet.body;
        body.removeAllViews();

        // Shown: the register's order, then anything the order does not hold that is on.
        List<Entry> shown = new ArrayList<>();
        List<Integer> order = new ArrayList<>(sheet.register.order());
        for (Integer action : order) {
            Entry entry = entryFor(sheet, action);
            if (entry == null) {
                // An action with no switch, such as one of this bundle's: it can still be moved.
                entry = new Entry();
                entry.action = action;
                try {
                    entry.name = sheet.register.name(action);
                } catch (Throwable unknown) {
                    continue;
                }
            }
            entry.on = true;
            shown.add(entry);
        }
        List<Entry> hidden = new ArrayList<>();
        for (Entry entry : sheet.entries) {
            if (shown.contains(entry)) continue;
            if (entry.action >= 0) entry.on = false;
            if (entry.on) shown.add(entry);
            else hidden.add(entry);
        }

        heading(body, "Shown", dark, density, false);
        LinearLayout shownGroup = new LinearLayout(context);
        shownGroup.setOrientation(LinearLayout.VERTICAL);
        shownGroup.setClipChildren(false);
        body.addView(shownGroup, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        for (Entry entry : shown) {
            shownGroup.addView(row(sheet, entry, true));
        }
        if (shown.isEmpty()) {
            TextView none = new TextView(context);
            none.setText("No actions are shown");
            none.setTextColor(Colors.onSurfaceVariant(dark));
            none.setPadding(dp(16, density), dp(12, density), dp(16, density), dp(12, density));
            shownGroup.addView(none);
        }
        shape(shownGroup, dark, density);

        if (!hidden.isEmpty()) {
            heading(body, "Hidden", dark, density, true);
            LinearLayout hiddenGroup = new LinearLayout(context);
            hiddenGroup.setOrientation(LinearLayout.VERTICAL);
            body.addView(hiddenGroup, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            for (Entry entry : hidden) hiddenGroup.addView(row(sheet, entry, false));
            shape(hiddenGroup, dark, density);
        }

        if (!sheet.switches.isEmpty()) {
            heading(body, "On the sheet", dark, density, true);
            LinearLayout moreGroup = new LinearLayout(context);
            moreGroup.setOrientation(LinearLayout.VERTICAL);
            body.addView(moreGroup, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            for (Entry entry : sheet.switches) moreGroup.addView(row(sheet, entry, false));
            shape(moreGroup, dark, density);
        }
    }

    @Nullable
    private static Entry entryFor(Sheet sheet, int action) {
        for (Entry entry : sheet.entries) {
            if (entry.action == action) return entry;
        }
        return null;
    }

    static void heading(LinearLayout body, String words, boolean dark, float density,
            boolean apart) {
        TextView heading = new TextView(body.getContext());
        heading.setText(words);
        heading.setTextColor(Colors.primary(dark));
        heading.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        heading.setTypeface(Typeface.create(heading.getTypeface(), Typeface.BOLD));
        heading.setPadding(dp(16, density), dp(apart ? 20 : 8, density), dp(16, density),
                dp(8, density));
        body.addView(heading);
    }

    /** A row: the handle where it can be moved, the icon, the name, and the switch. */
    private static View row(Sheet sheet, Entry entry, boolean movable) {
        Context context = sheet.context;
        boolean dark = sheet.dark;
        float density = sheet.density;
        LinearLayout row = new LinearLayout(context);
        row.setTag(entry);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setMinimumHeight(dp(64, density));
        row.setPadding(dp(movable ? 4 : 16, density), dp(8, density), dp(16, density),
                dp(8, density));

        if (movable) {
            ImageView grip = new ImageView(context);
            grip.setImageDrawable(new Grip(Colors.onSurfaceVariant(dark), density));
            grip.setScaleType(ImageView.ScaleType.CENTER);
            grip.setContentDescription("Move " + entry.name.replace('\n', ' '));
            row.addView(grip, new LinearLayout.LayoutParams(dp(40, density), dp(48, density)));
            grip.setOnTouchListener(new Drag(sheet, row));
        }

        if (entry.action >= 0) {
            FrameLayout disc = new FrameLayout(context);
            GradientDrawable circle = new GradientDrawable();
            circle.setShape(GradientDrawable.OVAL);
            circle.setColor(entry.on ? Colors.secondaryContainer(dark) : Colors.containerHighest(dark));
            disc.setBackground(circle);
            ImageView icon = new ImageView(context);
            try {
                Drawable drawn = context.getDrawable(sheet.register.icon(entry.action));
                if (drawn != null) {
                    drawn = drawn.mutate();
                    icon.setImageDrawable(drawn);
                }
            } catch (Throwable ignored) {
                // Drawn without one.
            }
            icon.setImageTintList(ColorStateList.valueOf(entry.on
                    ? Colors.onSecondaryContainer(dark) : Colors.onSurfaceVariant(dark)));
            icon.setScaleType(ImageView.ScaleType.FIT_CENTER);
            int inset = dp(10, density);
            icon.setPadding(inset, inset, inset, inset);
            disc.addView(icon, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT));
            LinearLayout.LayoutParams discAt = new LinearLayout.LayoutParams(dp(40, density),
                    dp(40, density));
            discAt.rightMargin = dp(16, density);
            row.addView(disc, discAt);
        }

        TextView name = new TextView(context);
        name.setText(entry.name.replace('\n', ' '));
        name.setTextColor(Colors.onSurface(dark));
        name.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        name.setSingleLine(true);
        name.setEllipsize(TextUtils.TruncateAt.END);
        row.addView(name, new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        if (entry.item != null) {
            Toggle toggle = new Toggle(context, entry.on, dark, density);
            LinearLayout.LayoutParams toggleAt = new LinearLayout.LayoutParams(dp(52, density),
                    dp(32, density));
            toggleAt.leftMargin = dp(12, density);
            row.addView(toggle, toggleAt);
            toggle.setClickable(false);
            row.setOnClickListener(view -> {
                view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
                entry.on = !entry.on;
                toggle.set(entry.on, true);
                hand(sheet, entry.item);
                // Let the switch finish moving before the row goes to the other group.
                if (entry.action >= 0) view.postDelayed(() -> fill(sheet), 220);
            });
            row.setContentDescription(entry.name.replace('\n', ' '));
        }
        return row;
    }

    /** Hands a tap on an item to Sync's own listener, exactly as its pop-up would. */
    private static void hand(Sheet sheet, MenuItem item) {
        try {
            if (item.isCheckable()) item.setChecked(!item.isChecked());
            sheet.listener.onMenuItemClick(item);
        } catch (Throwable ex) {
            Logger.printInfo(() -> "expressive: Sync's menu would not take a tap: " + ex);
        }
    }

    /** Rounds a group's rows as segments: the ends large, the corners between them small. */
    static void shape(LinearLayout group, boolean dark, float density) {
        int count = group.getChildCount();
        for (int at = 0; at < count; at++) {
            View child = group.getChildAt(at);
            float outer = 20 * density;
            float inner = 4 * density;
            child.setBackground(Parts.segment(Colors.surfaceBright(dark),
                    at == 0 ? outer : inner, at == count - 1 ? outer : inner,
                    Math.max(1, Math.round(density)), dark));
        }
    }

    static TextView button(Context context, String words, boolean filled, boolean dark,
            float density) {
        TextView button = new TextView(context);
        button.setText(words);
        button.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        button.setTypeface(Typeface.create(button.getTypeface(), Typeface.BOLD));
        button.setGravity(Gravity.CENTER);
        button.setMinHeight(dp(40, density));
        button.setPadding(dp(24, density), 0, dp(24, density), 0);
        button.setTextColor(filled ? Colors.onPrimary(dark) : Colors.primary(dark));
        GradientDrawable shape = new GradientDrawable();
        shape.setCornerRadius(20 * density);
        shape.setColor(filled ? Colors.primary(dark) : Color.TRANSPARENT);
        if (!filled) shape.setStroke(Math.max(1, Math.round(density)), Colors.outline(dark));
        GradientDrawable mask = new GradientDrawable();
        mask.setCornerRadius(20 * density);
        mask.setColor(Color.WHITE);
        button.setBackground(new RippleDrawable(ColorStateList.valueOf(
                filled ? Colors.withAlpha(Colors.onPrimary(dark), 0x1A) : Colors.stateLayer(dark)),
                shape, mask));
        button.setClickable(true);
        return button;
    }

    // ----------------------------------------------------------------------------------------
    // Moving a row.

    /**
     * Drags a row of the shown group by its handle. The row follows the finger, lifted, and
     * each neighbor it passes is moved to its other side, so the row being dragged stays attached
     * to the window for the whole gesture. Letting go writes the new order.
     */
    private static final class Drag implements View.OnTouchListener {
        private final Sheet sheet;
        private final View row;
        private float startY;
        private float lastY;
        private boolean moved;
        @Nullable private Drawable kept;
        @Nullable private Drawable lifted;

        Drag(Sheet sheet, View row) {
            this.sheet = sheet;
            this.row = row;
        }

        @Override
        public boolean onTouch(View handle, MotionEvent event) {
            ViewGroup group = (ViewGroup) row.getParent();
            if (group == null) return false;
            switch (event.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    startY = event.getRawY();
                    lastY = startY;
                    moved = false;
                    group.getParent().requestDisallowInterceptTouchEvent(true);
                    disallowAll(group);
                    lift(true);
                    handle.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);
                    return true;
                case MotionEvent.ACTION_MOVE:
                    float y = event.getRawY();
                    row.setTranslationY(row.getTranslationY() + (y - lastY));
                    lastY = y;
                    swapPast(group);
                    return true;
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    row.animate().translationY(0).setDuration(200).setInterpolator(EASE)
                            .withEndAction(() -> lift(false)).start();
                    if (moved) save(group);
                    return true;
                default:
                    return false;
            }
        }

        private void disallowAll(View from) {
            for (android.view.ViewParent at = from.getParent(); at != null; at = at.getParent()) {
                at.requestDisallowInterceptTouchEvent(true);
            }
        }

        private void lift(boolean up) {
            float density = sheet.density;
            row.setTranslationZ(up ? 6 * density : 0);
            row.animate().scaleX(up ? 1.02f : 1f).scaleY(up ? 1.02f : 1f).setDuration(150).start();
            Drawable ground = row.getBackground();
            if (ground != null) {
                float corner = 20 * density;
                if (up) {
                    GradientDrawable raised = new GradientDrawable();
                    raised.setColor(Colors.containerHighest(sheet.dark));
                    raised.setCornerRadius(corner);
                    kept = ground;
                    lifted = raised;
                    row.setBackground(raised);
                } else if (kept != null && row.getParent() instanceof LinearLayout) {
                    kept = null;
                    lifted = null;
                    shape((LinearLayout) row.getParent(), sheet.dark, density);
                }
            }
        }

        /** Moves a neighbor the row has passed the middle of to the row's other side. */
        private void swapPast(ViewGroup group) {
            int at = group.indexOfChild(row);
            float middle = row.getTop() + row.getTranslationY() + row.getHeight() / 2f;
            if (at > 0) {
                View above = group.getChildAt(at - 1);
                if (middle < above.getTop() + above.getHeight() / 2f) {
                    move(group, above, at - 1, at, -1);
                    return;
                }
            }
            if (at < group.getChildCount() - 1) {
                View below = group.getChildAt(at + 1);
                if (middle > below.getTop() + below.getHeight() / 2f) {
                    move(group, below, at + 1, at, 1);
                }
            }
        }

        /** Puts the neighbor on the row's other side, keeping both where they are drawn. */
        private void move(ViewGroup group, View neighbor, int from, int to, int direction) {
            group.removeViewAt(from);
            group.addView(neighbor, to);
            moved = true;
            int step = neighbor.getHeight();
            // The row's laid-out place moves by the neighbor's height; its drawn place must not.
            row.setTranslationY(row.getTranslationY() - direction * step);
            neighbor.setTranslationY(direction * row.getHeight());
            neighbor.animate().translationY(0).setDuration(180).setInterpolator(EASE).start();
            // The corners follow the new places, and the row keeps its lifted shape.
            if (group instanceof LinearLayout) shape((LinearLayout) group, sheet.dark, sheet.density);
            if (lifted != null) row.setBackground(lifted);
            row.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
        }

        private void save(ViewGroup group) {
            List<Integer> order = new ArrayList<>();
            for (int at = 0; at < group.getChildCount(); at++) {
                Entry entry = entryOf(group.getChildAt(at));
                if (entry != null && entry.action >= 0) order.add(entry.action);
            }
            try {
                List<Integer> held = sheet.register.order();
                if (order.size() != held.size()) return;
                held.clear();
                held.addAll(order);
                sheet.register.save();
                redraw(sheet);
            } catch (Throwable ex) {
                Logger.printInfo(() -> "expressive: could not write the actions' order: " + ex);
            }
        }

        @Nullable
        private Entry entryOf(View child) {
            Object entry = child.getTag();
            return entry instanceof Entry ? (Entry) entry : null;
        }
    }

    /** Has Sync's sheet draw its actions again in the order just written. */
    private static void redraw(Sheet sheet) {
        if (sheet.fragment == null) {
            Logger.printInfo(() -> "expressive: no sheet to redraw the actions on");
            return;
        }
        try {
            Object view = listOf(sheet.fragment);
            if (view instanceof androidx.recyclerview.widget.RecyclerView) {
                androidx.recyclerview.widget.RecyclerView.h adapter =
                        ((androidx.recyclerview.widget.RecyclerView) view).e0();
                if (adapter != null) adapter.t();
            }
        } catch (Throwable ex) {
            Logger.printInfo(() -> "expressive: could not redraw the actions: " + ex);
        }
    }

    // ----------------------------------------------------------------------------------------
    // Parts.

    /** Material's switch: a 52 by 32dp track, its thumb growing and carrying a tick when on. */
    static final class Toggle extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path tick = new Path();
        private final boolean dark;
        private final float density;
        private float share;

        Toggle(Context context, boolean on, boolean dark, float density) {
            super(context);
            this.dark = dark;
            this.density = density;
            share = on ? 1 : 0;
        }

        void set(boolean on, boolean animated) {
            float to = on ? 1 : 0;
            if (!animated) {
                share = to;
                invalidate();
                return;
            }
            ValueAnimator move = ValueAnimator.ofFloat(share, to);
            move.setDuration(200);
            move.setInterpolator(EASE);
            move.addUpdateListener(animator -> {
                share = (float) animator.getAnimatedValue();
                invalidate();
            });
            move.start();
        }

        @Override
        protected void onDraw(Canvas canvas) {
            float w = getWidth();
            float h = getHeight();
            float r = h / 2f;
            int offTrack = Colors.containerHighest(dark);
            int onTrack = Colors.primary(dark);
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(Colors.blend(offTrack, onTrack, share));
            canvas.drawRoundRect(new RectF(0, 0, w, h), r, r, paint);
            if (share < 1) {
                paint.setStyle(Paint.Style.STROKE);
                paint.setStrokeWidth(2 * density);
                paint.setColor(Colors.withAlpha(Colors.outline(dark), Math.round(255 * (1 - share))));
                float in = density;
                canvas.drawRoundRect(new RectF(in, in, w - in, h - in), r - in, r - in, paint);
            }
            float thumb = (8 + 4 * share) * density;
            float cx = r + (w - 2 * r) * share;
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(Colors.blend(Colors.outline(dark), Colors.onPrimary(dark), share));
            canvas.drawCircle(cx, r, thumb, paint);
            if (share > 0.5f) {
                paint.setStyle(Paint.Style.STROKE);
                paint.setStrokeWidth(2 * density);
                paint.setStrokeCap(Paint.Cap.ROUND);
                paint.setStrokeJoin(Paint.Join.ROUND);
                paint.setColor(Colors.withAlpha(Colors.primary(dark),
                        Math.round(255 * (share - 0.5f) * 2)));
                float s = 5 * density;
                tick.reset();
                tick.moveTo(cx - s, r);
                tick.lineTo(cx - s * 0.3f, r + s * 0.7f);
                tick.lineTo(cx + s, r - s * 0.7f);
                canvas.drawPath(tick, paint);
            }
        }
    }

    /** Material's drag handle: two short rows of three dots. */
    static final class Grip extends Drawable {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final float density;

        Grip(int color, float density) {
            this.density = density;
            paint.setColor(color);
        }

        @Override
        public void draw(Canvas canvas) {
            float cx = getBounds().exactCenterX();
            float cy = getBounds().exactCenterY();
            float step = 6 * density;
            float dot = 1.6f * density;
            for (int column = -1; column <= 1; column += 2) {
                for (int line = -1; line <= 1; line++) {
                    canvas.drawCircle(cx + column * step / 2f, cy + line * step, dot, paint);
                }
            }
        }

        @Override
        public int getIntrinsicWidth() {
            return Math.round(24 * density);
        }

        @Override
        public int getIntrinsicHeight() {
            return Math.round(24 * density);
        }

        @Override
        public void setAlpha(int alpha) {
            paint.setAlpha(alpha);
        }

        @Override
        public void setColorFilter(@Nullable android.graphics.ColorFilter filter) {
            paint.setColorFilter(filter);
        }

        @Override
        public int getOpacity() {
            return android.graphics.PixelFormat.TRANSLUCENT;
        }
    }

    // ----------------------------------------------------------------------------------------
    // Reflection, by type, since every name here is the minifier's.

    @Nullable
    @SuppressWarnings("unchecked")
    private static <T> T fieldOf(Object owner, Class<T> type) {
        for (Class<?> at = owner.getClass(); at != null && at != Object.class;
                at = at.getSuperclass()) {
            for (Field field : at.getDeclaredFields()) {
                if (!type.isAssignableFrom(field.getType())) continue;
                try {
                    field.setAccessible(true);
                    Object value = field.get(owner);
                    if (value != null) return (T) value;
                } catch (Throwable ignored) {
                    // The next.
                }
            }
        }
        return null;
    }

    /** The sheet the listener answers for: whichever of its fields holds the sheet's list. */
    @Nullable
    private static Object fragmentOf(Object listener) {
        for (Field field : listener.getClass().getDeclaredFields()) {
            try {
                field.setAccessible(true);
                Object value = field.get(listener);
                if (value == null) continue;
                if (listOf(value) != null) return value;
            } catch (Throwable ignored) {
                // Not the sheet.
            }
        }
        return null;
    }

    /** A sheet's list of actions, the field ButterKnife keeps named, whatever its access. */
    @Nullable
    private static Object listOf(Object owner) {
        for (Class<?> at = owner.getClass(); at != null && at != Object.class;
                at = at.getSuperclass()) {
            try {
                Field list = at.getDeclaredField("recyclerView");
                list.setAccessible(true);
                return list.get(owner);
            } catch (Throwable ignored) {
                // Further up.
            }
        }
        return null;
    }

    static int dp(float dp, float density) {
        return Math.round(dp * density);
    }
}
