package app.morphe.extension.syncforreddit.ui.expressive;

import android.app.Activity;
import android.content.Context;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.List;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.syncforreddit.settings.ButtonsEditor;

import static app.morphe.extension.syncforreddit.ui.expressive.ActionsEditor.dp;

/**
 * The sheet {@link ButtonsEditor} is drawn in: the same sheet as Customize actions on More
 * actions, with the buttons shown in their order and a handle to drag each by, every other
 * button beneath them, a switch on each, and Reset beside Done at the foot.
 *
 * <p>Nothing is written until Done. Reset and every switch change only what the sheet shows, so
 * closing it any other way keeps what was there.
 */
public final class ButtonsSheet {
    private ButtonsSheet() {}

    /** One sheet, and what it holds as it stands. */
    private static final class Sheet {
        Context context;
        boolean dark;
        float density;
        LinearLayout body;
        ButtonsEditor.Spec spec;
        List<ButtonsEditor.Choice> all;
        List<String> shown = new ArrayList<>();
        /**
         * Rows switched off since the sheet opened. They keep their place, dimmed, so a switch
         * turned off by mistake is turned back on where it was; they go to Not shown only once
         * the sheet is saved and opened again.
         */
        java.util.Set<String> off = new java.util.HashSet<>();
        @Nullable LinearLayout shownGroup;
    }

    public static void show(Activity activity, ButtonsEditor.Spec spec,
            List<ButtonsEditor.Choice> all, List<String> shown, List<String> defaults,
            ButtonsEditor.Saved saved) {
        Sheet sheet = new Sheet();
        sheet.context = activity;
        sheet.dark = ExpressiveLook.dark();
        sheet.density = activity.getResources().getDisplayMetrics().density;
        sheet.spec = spec;
        sheet.all = all;
        sheet.shown = known(sheet, shown);
        collapsed(sheet);

        ActionsEditor.Frame frame = ActionsEditor.frame(activity, sheet.dark, sheet.density,
                spec.title(), spec.note());
        sheet.body = frame.body;

        TextView reset = ActionsEditor.button(activity, "Reset", false, sheet.dark,
                sheet.density);
        reset.setOnClickListener(view -> ActionsEditor.confirmReset(activity,
                "Put the default buttons back? What is chosen here now is lost.", () -> {
                    view.performHapticFeedback(HapticFeedbackConstants.CONFIRM);
                    sheet.shown = known(sheet, defaults);
                    sheet.off.clear();
                    fill(sheet);
                }));
        frame.foot.addView(reset);
        TextView done = ActionsEditor.button(activity, "Done", true, sheet.dark, sheet.density);
        done.setOnClickListener(view -> {
            readOrder(sheet);
            try {
                saved.save(onNow(sheet));
            } catch (Throwable ex) {
                Logger.printInfo(() -> "buttons: could not save: " + ex);
            }
            frame.dialog.dismiss();
        });
        LinearLayout.LayoutParams doneAt = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        doneAt.leftMargin = dp(8, sheet.density);
        frame.foot.addView(done, doneAt);

        fill(sheet);
        ActionsEditor.show(frame);
    }

    /** Only keys that name a button on offer, each once but for the repeatable one. */
    private static List<String> known(Sheet sheet, List<String> keys) {
        List<String> found = new ArrayList<>();
        for (String key : keys) {
            if (choiceOf(sheet, key) == null) continue;
            if (repeats(sheet, key) || !found.contains(key)) found.add(key);
        }
        return found;
    }

    private static boolean repeats(Sheet sheet, String key) {
        return key.equals(sheet.spec.repeatable());
    }

    @Nullable
    private static ButtonsEditor.Choice choiceOf(Sheet sheet, String key) {
        for (ButtonsEditor.Choice choice : sheet.all) if (choice.key().equals(key)) return choice;
        return null;
    }

    /** What has been dragged since the rows were laid out, read off the rows themselves. */
    private static void readOrder(Sheet sheet) {
        LinearLayout group = sheet.shownGroup;
        if (group == null) return;
        List<String> order = new ArrayList<>();
        for (int at = 0; at < group.getChildCount(); at++) {
            Object key = group.getChildAt(at).getTag();
            if (key instanceof String) order.add((String) key);
        }
        if (order.size() == sheet.shown.size()) sheet.shown = order;
    }

    /** What is shown, in order, leaving out what has been switched off in place. */
    private static List<String> onNow(Sheet sheet) {
        List<String> on = new ArrayList<>();
        for (String key : sheet.shown) {
            if (repeats(sheet, key) || !sheet.off.contains(key)) on.add(key);
        }
        return on;
    }

    private static int counted(Sheet sheet) {
        int counted = 0;
        for (String key : onNow(sheet)) {
            ButtonsEditor.Choice choice = choiceOf(sheet, key);
            if (choice != null && choice.counts()) counted++;
        }
        return counted;
    }

    /** Lays the rows out afresh from what the sheet holds now. */
    private static void fill(Sheet sheet) {
        Context context = sheet.context;
        boolean dark = sheet.dark;
        float density = sheet.density;
        LinearLayout body = sheet.body;
        body.removeAllViews();
        ButtonsEditor.Spec spec = sheet.spec;

        int counted = counted(sheet);
        boolean full = counted >= spec.most();
        boolean bare = counted <= spec.least();
        String counting = spec.most() == Integer.MAX_VALUE ? ""
                : " · " + counted + " of " + spec.most();
        ActionsEditor.heading(body, "Shown" + counting, dark, density, false);
        ends(body, spec.first(), dark, density);
        LinearLayout shownGroup = new LinearLayout(context);
        shownGroup.setOrientation(LinearLayout.VERTICAL);
        shownGroup.setClipChildren(false);
        body.addView(shownGroup, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        sheet.shownGroup = shownGroup;
        for (String key : sheet.shown) {
            ButtonsEditor.Choice choice = choiceOf(sheet, key);
            if (choice == null) continue;
            if (repeats(sheet, key)) {
                shownGroup.addView(thinRow(sheet, choice));
                continue;
            }
            boolean on = !sheet.off.contains(key);
            shownGroup.addView(row(sheet, choice, true, on,
                    on ? !(bare && choice.counts()) : !(full && choice.counts())));
        }
        if (sheet.shown.isEmpty()) {
            TextView none = new TextView(context);
            none.setText("Nothing is shown");
            none.setTextColor(Colors.onSurfaceVariant(dark));
            none.setPadding(dp(16, density), dp(12, density), dp(16, density), dp(12, density));
            shownGroup.addView(none);
        }
        ActionsEditor.shape(shownGroup, dark, density);
        ends(body, spec.last(), dark, density);
        if (spec.repeatable() != null) {
            TextView add = ActionsEditor.button(context, "+  " + spec.adding(), false, dark,
                    density);
            add.setOnClickListener(view -> {
                view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
                readOrder(sheet);
                sheet.shown.add(spec.repeatable());
                collapsed(sheet);
                fill(sheet);
            });
            LinearLayout.LayoutParams addAt = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            addAt.gravity = Gravity.CENTER_HORIZONTAL;
            addAt.topMargin = dp(4, density);
            addAt.bottomMargin = dp(4, density);
            body.addView(add, addAt);
        }

        List<ButtonsEditor.Choice> rest = new ArrayList<>();
        for (ButtonsEditor.Choice choice : sheet.all) {
            if (!sheet.shown.contains(choice.key()) && !repeats(sheet, choice.key())) {
                rest.add(choice);
            }
        }
        if (!rest.isEmpty()) {
            ActionsEditor.heading(body, full && !spec.full().isEmpty()
                    ? "Not shown · " + spec.full() : "Not shown", dark, density, true);
            LinearLayout restGroup = new LinearLayout(context);
            restGroup.setOrientation(LinearLayout.VERTICAL);
            body.addView(restGroup, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            for (ButtonsEditor.Choice choice : rest) {
                restGroup.addView(row(sheet, choice, false, false,
                        !(full && choice.counts())));
            }
            ActionsEditor.shape(restGroup, dark, density);
        }
    }

    /** A small caption saying what an end of the list of buttons shown stands for. */
    private static void ends(LinearLayout body, String words, boolean dark, float density) {
        if (words.isEmpty()) return;
        TextView caption = new TextView(body.getContext());
        caption.setText(words);
        caption.setTextColor(Colors.onSurfaceVariant(dark));
        caption.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        caption.setPadding(dp(16, density), dp(2, density), dp(16, density), dp(6, density));
        body.addView(caption);
    }

    /**
     * A thin row for the repeatable entry: the handle, a line standing for what it is, and an
     * × that takes this one out. Kept low so a list holding several does not read as heavy.
     */
    private static View thinRow(Sheet sheet, ButtonsEditor.Choice choice) {
        Context context = sheet.context;
        boolean dark = sheet.dark;
        float density = sheet.density;
        LinearLayout row = new LinearLayout(context);
        row.setTag(choice.key());
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setMinimumHeight(dp(36, density));
        row.setPadding(dp(4, density), 0, dp(4, density), 0);

        ImageView grip = new ImageView(context);
        grip.setImageDrawable(new ActionsEditor.Grip(Colors.onSurfaceVariant(dark), density));
        grip.setScaleType(ImageView.ScaleType.CENTER);
        grip.setContentDescription("Move " + choice.name());
        row.addView(grip, new LinearLayout.LayoutParams(dp(40, density), dp(36, density)));
        grip.setOnTouchListener(new Drag(sheet, row));

        View line = new View(context);
        line.setBackgroundColor(Colors.outlineVariant(dark));
        LinearLayout.LayoutParams lineAt = new LinearLayout.LayoutParams(0,
                Math.max(1, Math.round(density)), 1f);
        lineAt.rightMargin = dp(8, density);
        row.addView(line, lineAt);

        TextView name = new TextView(context);
        name.setText(choice.name());
        name.setTextColor(Colors.onSurfaceVariant(dark));
        name.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        row.addView(name);

        TextView remove = new TextView(context);
        remove.setText("\u2715");
        remove.setGravity(Gravity.CENTER);
        remove.setTextColor(Colors.onSurfaceVariant(dark));
        remove.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        remove.setContentDescription("Remove this " + choice.name().toLowerCase());
        remove.setOnClickListener(view -> {
            view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
            ViewGroup group = (ViewGroup) row.getParent();
            if (group != null) group.removeView(row);
            readOrderAll(sheet);
            fill(sheet);
        });
        LinearLayout.LayoutParams removeAt = new LinearLayout.LayoutParams(dp(40, density),
                dp(36, density));
        removeAt.leftMargin = dp(4, density);
        row.addView(remove, removeAt);
        row.setContentDescription(choice.name());
        return row;
    }

    /**
     * Reads the order off the rows and makes any run of the repeatable entry one.
     *
     * @return Whether any were merged.
     */
    private static boolean merged(Sheet sheet) {
        if (sheet.spec.repeatable() == null) return false;
        readOrderAll(sheet);
        return collapsed(sheet);
    }

    /** Makes any run of the repeatable entry in what the sheet holds one. */
    private static boolean collapsed(Sheet sheet) {
        String repeated = sheet.spec.repeatable();
        if (repeated == null) return false;
        List<String> kept = new ArrayList<>();
        for (String key : sheet.shown) {
            if (key.equals(repeated) && !kept.isEmpty()
                    && kept.get(kept.size() - 1).equals(repeated)) {
                continue;
            }
            kept.add(key);
        }
        boolean changed = kept.size() != sheet.shown.size();
        sheet.shown = kept;
        return changed;
    }

    /** The order as the rows now stand, however many fewer there are than before. */
    private static void readOrderAll(Sheet sheet) {
        LinearLayout group = sheet.shownGroup;
        if (group == null) return;
        List<String> order = new ArrayList<>();
        for (int at = 0; at < group.getChildCount(); at++) {
            Object key = group.getChildAt(at).getTag();
            if (key instanceof String) order.add((String) key);
        }
        sheet.shown = order;
    }

    /** A row: the handle where it can be moved, the icon, the name and note, and the switch. */
    private static View row(Sheet sheet, ButtonsEditor.Choice choice, boolean placed,
            boolean on, boolean canTurn) {
        Context context = sheet.context;
        boolean dark = sheet.dark;
        float density = sheet.density;
        LinearLayout row = new LinearLayout(context);
        row.setTag(choice.key());
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setMinimumHeight(dp(64, density));
        row.setPadding(dp(placed ? 4 : 16, density), dp(8, density), dp(16, density),
                dp(8, density));

        if (placed) {
            ImageView grip = new ImageView(context);
            grip.setImageDrawable(new ActionsEditor.Grip(Colors.onSurfaceVariant(dark), density));
            grip.setScaleType(ImageView.ScaleType.CENTER);
            grip.setContentDescription("Move " + choice.name());
            row.addView(grip, new LinearLayout.LayoutParams(dp(40, density), dp(48, density)));
            grip.setOnTouchListener(new Drag(sheet, row));
        }

        FrameLayout disc = new FrameLayout(context);
        GradientDrawable circle = new GradientDrawable();
        circle.setShape(GradientDrawable.OVAL);
        circle.setColor(on ? Colors.secondaryContainer(dark) : Colors.containerHighest(dark));
        disc.setBackground(circle);
        ImageView icon = new ImageView(context);
        Drawable drawn = choice.icon();
        if (drawn != null) {
            Drawable.ConstantState state = drawn.getConstantState();
            icon.setImageDrawable(state != null ? state.newDrawable().mutate() : drawn);
        }
        // A filter rather than a tint: the pill's own icons are drawn by hand and take a filter
        // and not a tint, and every other icon takes either.
        icon.setColorFilter(new android.graphics.PorterDuffColorFilter(on
                ? Colors.onSecondaryContainer(dark) : Colors.onSurfaceVariant(dark),
                android.graphics.PorterDuff.Mode.SRC_IN));
        icon.setScaleType(ImageView.ScaleType.FIT_CENTER);
        int inset = dp(10, density);
        icon.setPadding(inset, inset, inset, inset);
        disc.addView(icon, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));
        LinearLayout.LayoutParams discAt = new LinearLayout.LayoutParams(dp(40, density),
                dp(40, density));
        discAt.rightMargin = dp(16, density);
        row.addView(disc, discAt);

        LinearLayout words = new LinearLayout(context);
        words.setOrientation(LinearLayout.VERTICAL);
        TextView name = new TextView(context);
        name.setText(choice.name());
        name.setTextColor(Colors.onSurface(dark));
        name.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        name.setSingleLine(true);
        name.setEllipsize(TextUtils.TruncateAt.END);
        words.addView(name);
        if (choice.note() != null) {
            TextView note = new TextView(context);
            note.setText(choice.note());
            note.setTextColor(Colors.onSurfaceVariant(dark));
            note.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
            note.setSingleLine(true);
            note.setEllipsize(TextUtils.TruncateAt.END);
            words.addView(note);
        }
        row.addView(words, new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        ActionsEditor.Toggle toggle = new ActionsEditor.Toggle(context, on, dark, density);
        LinearLayout.LayoutParams toggleAt = new LinearLayout.LayoutParams(dp(52, density),
                dp(32, density));
        toggleAt.leftMargin = dp(12, density);
        row.addView(toggle, toggleAt);
        toggle.setClickable(false);
        if (canTurn) {
            row.setOnClickListener(view -> {
                view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
                toggle.set(!on, true);
                readOrder(sheet);
                if (placed) {
                    // Switched where it stands: off stays in its place, dimmed, and on again
                    // is where it was.
                    if (on) sheet.off.add(choice.key());
                    else sheet.off.remove(choice.key());
                } else {
                    // Turned on from Not shown: it has no place yet, so it joins the end.
                    sheet.shown.add(choice.key());
                }
                // Let the switch finish moving before the rows are drawn again.
                view.postDelayed(() -> fill(sheet), 220);
            });
            if (placed && !on) {
                disc.setAlpha(0.6f);
                words.setAlpha(0.6f);
            }
        } else {
            toggle.setAlpha(0.38f);
            disc.setAlpha(0.38f);
            words.setAlpha(0.38f);
        }
        row.setContentDescription(choice.name() + (on ? ", shown" : ", not shown"));
        return row;
    }

    /**
     * Drags a row of the shown group by its handle. The row follows the finger, lifted, and
     * each neighbor it passes is moved to its other side, so the row being dragged stays
     * attached to the window for the whole gesture. The order is read off the rows when it is
     * next needed.
     */
    private static final class Drag implements View.OnTouchListener {
        private final Sheet sheet;
        private final View row;
        private float lastY;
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
                    lastY = event.getRawY();
                    for (android.view.ViewParent at = group.getParent(); at != null;
                            at = at.getParent()) {
                        at.requestDisallowInterceptTouchEvent(true);
                    }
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
                    row.animate().translationY(0).setDuration(200)
                            .setInterpolator(ActionsEditor.EASE)
                            .withEndAction(() -> lift(false)).start();
                    return true;
                default:
                    return false;
            }
        }

        private void lift(boolean up) {
            float density = sheet.density;
            row.setTranslationZ(up ? 6 * density : 0);
            row.animate().scaleX(up ? 1.02f : 1f).scaleY(up ? 1.02f : 1f).setDuration(150).start();
            if (up) {
                GradientDrawable raised = new GradientDrawable();
                raised.setColor(Colors.containerHighest(sheet.dark));
                raised.setCornerRadius(20 * density);
                lifted = raised;
                row.setBackground(raised);
            } else if (row.getParent() instanceof LinearLayout) {
                lifted = null;
                ActionsEditor.shape((LinearLayout) row.getParent(), sheet.dark, density);
                // Two of the repeatable entry let go side by side become one.
                if (merged(sheet)) {
                    row.performHapticFeedback(HapticFeedbackConstants.CONFIRM);
                    fill(sheet);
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
            int step = neighbor.getHeight();
            // The row's laid-out place moves by the neighbor's height; its drawn place must not.
            row.setTranslationY(row.getTranslationY() - direction * step);
            neighbor.setTranslationY(direction * row.getHeight());
            neighbor.animate().translationY(0).setDuration(180)
                    .setInterpolator(ActionsEditor.EASE).start();
            if (group instanceof LinearLayout) {
                ActionsEditor.shape((LinearLayout) group, sheet.dark, sheet.density);
            }
            if (lifted != null) row.setBackground(lifted);
            row.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
        }
    }
}
