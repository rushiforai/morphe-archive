package app.morphe.extension.syncforreddit.ui.expressive;

import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;

import java.util.Map;
import java.util.WeakHashMap;

/**
 * Sync's composer, where a post is written, as Material's grouped form: the title and the text
 * one group, the subreddit another, and the switches a third, each a group of segments as the
 * settings are, with a gap where Sync drew a line between them. The title and the text lose their
 * underlines, and the formatting buttons are a floating toolbar, a pill inside the group.
 *
 * <p>Found by its formatting buttons, whose id is the composer's own; {@code wrapper} is what the
 * groups are made of, and is a name used elsewhere too, so it is only ever reached from them.
 */
public final class Composer {
    private Composer() {}

    private static final String FORMATTING = "formatting_wrapper";
    private static final String FORM = "wrapper";
    private static final String[] FIELDS = {"title", "editor_input"};
    private static final String SUBREDDIT = "subreddit";
    private static final String MESSAGE = "fragment_edit_messaging_wrapper";

    /** What each view changed here had: a background, or a divider's height and visibility. */
    private static final Map<View, Object[]> kept = new app.morphe.extension.syncforreddit.ui.ScreenMap<>();

    /** Sync's lines between the parts, and their height and visibility, kept apart from the rest. */
    private static final Map<View, Object[]> dividers = new app.morphe.extension.syncforreddit.ui.ScreenMap<>();

    /**
     * A writing screen in a window of its own, as a reply's is: dressed on its own pre-draw for
     * as long as it is open, as the screen's own window is by the style.
     */
    public static void window(View view) {
        if (view == null) return;
        float density = view.getResources().getDisplayMetrics().density;
        view.getViewTreeObserver().addOnPreDrawListener(() -> {
            try {
                dress(view, ExpressiveConfig.styled() && ExpressiveConfig.writing,
                        ExpressiveLook.dark(), density);
            } catch (Throwable ex) {
                app.morphe.extension.shared.Logger.printInfo(
                        () -> "expressive: could not dress a writing screen: " + ex);
            }
            return true;
        });
    }

    static boolean nothingWorn() {
        return kept.isEmpty() && dividers.isEmpty();
    }

    static void dress(View root, boolean on, boolean dark, float density) {
        // A new message: who it goes to and its subject as a group of two, as a post's title
        // and subreddit are, in place of Sync's two bare underlined fields.
        for (View fields : ExpressiveLook.all(root, MESSAGE)) {
            if (!(fields instanceof ViewGroup)) continue;
            Parts.group((ViewGroup) fields, child -> on && child.getVisibility() == View.VISIBLE,
                    on, dark, density);
            int top = on ? Math.round(8 * density) : 0;
            Object[] had = kept.get(fields);
            if (on && had == null) {
                kept.put(fields, new Object[] {null, fields.getPaddingLeft(), fields.getPaddingTop(),
                        fields.getPaddingRight(), fields.getPaddingBottom()});
            }
            if (on && fields.getPaddingTop() != top) {
                fields.setPadding(fields.getPaddingLeft(), top, fields.getPaddingRight(),
                        fields.getPaddingBottom());
            } else if (!on && had != null) {
                kept.remove(fields);
                fields.setPadding((Integer) had[1], (Integer) had[2], (Integer) had[3],
                        (Integer) had[4]);
            }
            // The message's own words start where the fields' words do.
            View body = root.findViewById(ExpressiveLook.id(FIELDS[1]));
            View first = ((ViewGroup) fields).getChildCount() > 0 ? ((ViewGroup) fields).getChildAt(0) : null;
            if (body == null || first == null) continue;
            Object[] was = kept.get(body);
            if (on) {
                if (was == null) {
                    was = new Object[] {body.getBackground(), body.getPaddingLeft(),
                            body.getPaddingTop(), body.getPaddingRight(), body.getPaddingBottom()};
                    kept.put(body, was);
                }
                int[] at = new int[2];
                first.getLocationInWindow(at);
                int start = at[0] + first.getPaddingLeft();
                body.getLocationInWindow(at);
                int pad = start - at[0];
                if (pad > 0 && body.getPaddingLeft() != pad) {
                    body.setPadding(pad, body.getPaddingTop(), pad, body.getPaddingBottom());
                }
            } else if (was != null) {
                kept.remove(body);
                body.setPadding((Integer) was[1], (Integer) was[2], (Integer) was[3],
                        (Integer) was[4]);
            }
        }
        for (View formatting : ExpressiveLook.all(root, FORMATTING)) {
            // A reply's composer has the formatting buttons and none of the form around them.
            toolbar(formatting, on, dark, density);
            ViewGroup form = formOf(formatting);
            if (form == null) continue;
            Parts.group(form, child -> on && child.getHeight() > 32 * density
                    && child.getVisibility() == View.VISIBLE, on, dark, density);
            for (int at = 0; at < form.getChildCount(); at++) {
                View child = form.getChildAt(at);
                if (child instanceof ViewGroup) continue;
                if (child.getHeight() > 2 * density && !dividers.containsKey(child)) continue;
                divider(child, on, density);
            }
            for (String name : FIELDS) {
                View field = form.findViewById(ExpressiveLook.id(name));
                if (field != null) clear(field, on);
            }
            // The line Sync draws between the title and the text, inside the first group.
            View title = form.findViewById(ExpressiveLook.id(FIELDS[0]));
            if (title != null && title.getParent() instanceof ViewGroup) {
                ViewGroup fields = (ViewGroup) title.getParent();
                for (int at = 0; at < fields.getChildCount(); at++) {
                    View child = fields.getChildAt(at);
                    if (child instanceof ViewGroup || child.getHeight() > 2 * density
                            || child.getWidth() < fields.getWidth() / 2) {
                        continue;
                    }
                    line(child, on);
                }
            }
            for (int at = 0; at < form.getChildCount(); at++) {
                View child = form.getChildAt(at);
                if (child instanceof android.widget.CompoundButton) {
                    switchRow(child, on, density);
                }
            }
            // The subreddit's row starts its words at its edge as the switches do.
            View subreddit = form.findViewById(ExpressiveLook.id(SUBREDDIT));
            if (subreddit != null && subreddit.getParent() instanceof View
                    && subreddit.getParent() != form) {
                inset((View) subreddit.getParent(), on, density);
            }
        }
    }

    private static ViewGroup formOf(View formatting) {
        for (ViewParent up = formatting.getParent(); up instanceof View; up = up.getParent()) {
            if (((View) up).getId() == ExpressiveLook.id(FORM) && up instanceof ViewGroup) {
                return (ViewGroup) up;
            }
        }
        return null;
    }

    /** One of Sync's lines between the parts, as a gap between groups instead. */
    private static void divider(View line, boolean on, float density) {
        ViewGroup.LayoutParams size = line.getLayoutParams();
        Object[] had = dividers.get(line);
        if (on) {
            int gap = Math.round(16 * density);
            if (had == null) {
                dividers.put(line, new Object[] {size.height, line.getVisibility()});
            }
            if (line.getVisibility() != View.INVISIBLE) line.setVisibility(View.INVISIBLE);
            if (size.height != gap) {
                size.height = gap;
                line.setLayoutParams(size);
            }
        } else if (had != null) {
            dividers.remove(line);
            size.height = (Integer) had[0];
            line.setLayoutParams(size);
            line.setVisibility((Integer) had[1]);
        }
    }

    /** A line hidden while the style is on, and shown again after. */
    private static void line(View view, boolean on) {
        Object[] had = kept.get(view);
        if (on) {
            if (had == null) kept.put(view, new Object[] {view.getVisibility()});
            if (view.getVisibility() != View.INVISIBLE) view.setVisibility(View.INVISIBLE);
        } else if (had != null) {
            kept.remove(view);
            view.setVisibility((Integer) had[0]);
        }
    }

    /**
     * A switch as a segment: Sync sets each one apart with margins above and below, which would
     * stand the segments further apart than a group's 2dp, and its words start at its edge.
     */
    private static void switchRow(View row, boolean on, float density) {
        Object[] had = kept.get(row);
        ViewGroup.LayoutParams size = row.getLayoutParams();
        if (!(size instanceof ViewGroup.MarginLayoutParams)) return;
        ViewGroup.MarginLayoutParams around = (ViewGroup.MarginLayoutParams) size;
        if (on) {
            if (had == null) {
                kept.put(row, new Object[] {around.topMargin, around.bottomMargin,
                        row.getPaddingLeft(), row.getPaddingRight()});
                around.topMargin = 0;
                around.bottomMargin = 0;
                row.setLayoutParams(around);
                int in = Math.round(16 * density);
                row.setPadding(in, row.getPaddingTop(), in, row.getPaddingBottom());
            }
        } else if (had != null) {
            kept.remove(row);
            around.topMargin = (Integer) had[0];
            around.bottomMargin = (Integer) had[1];
            row.setLayoutParams(around);
            row.setPadding((Integer) had[2], row.getPaddingTop(), (Integer) had[3],
                    row.getPaddingBottom());
        }
    }

    /** A row's words 16dp in from its segment's edges, as a settings row's are. */
    private static void inset(View row, boolean on, float density) {
        Object[] had = kept.get(row);
        if (on) {
            if (had == null) {
                kept.put(row, new Object[] {row.getPaddingLeft(), row.getPaddingRight()});
                int in = Math.round(16 * density);
                row.setPadding(Math.max(in, row.getPaddingLeft()), row.getPaddingTop(),
                        Math.max(in, row.getPaddingRight()), row.getPaddingBottom());
            }
        } else if (had != null) {
            kept.remove(row);
            row.setPadding((Integer) had[0], row.getPaddingTop(), (Integer) had[1],
                    row.getPaddingBottom());
        }
    }

    /** A field without Sync's underline, which the group's fill stands in for. */
    private static void clear(View field, boolean on) {
        Object[] had = kept.get(field);
        if (on) {
            if (had == null) {
                kept.put(field, new Object[] {field.getBackground(), field.getPaddingLeft(),
                        field.getPaddingTop(), field.getPaddingRight(),
                        field.getPaddingBottom()});
            }
            if (field.getBackground() != null) {
                // Taking the background away takes its padding with it, so it is kept.
                int left = field.getPaddingLeft();
                int top = field.getPaddingTop();
                int right = field.getPaddingRight();
                int bottom = field.getPaddingBottom();
                field.setBackground(null);
                field.setPadding(left, top, right, bottom);
            }
        } else if (had != null) {
            kept.remove(field);
            field.setBackground((Drawable) had[0]);
            field.setPadding((Integer) had[1], (Integer) had[2], (Integer) had[3],
                    (Integer) had[4]);
        }
    }

    /** The formatting buttons as a floating toolbar: a pill in from the group's edges. */
    private static void toolbar(View formatting, boolean on, boolean dark, float density) {
        Object[] had = kept.get(formatting);
        ViewGroup.LayoutParams size = formatting.getLayoutParams();
        if (on) {
            if (had == null) {
                int[] margins = new int[4];
                if (size instanceof ViewGroup.MarginLayoutParams) {
                    ViewGroup.MarginLayoutParams around = (ViewGroup.MarginLayoutParams) size;
                    margins = new int[] {around.leftMargin, around.topMargin,
                            around.rightMargin, around.bottomMargin};
                }
                had = new Object[] {formatting.getBackground(), margins, 0,
                        formatting.getClipToOutline()};
                kept.put(formatting, had);
                if (size instanceof ViewGroup.MarginLayoutParams) {
                    int in = Math.round(8 * density);
                    ((ViewGroup.MarginLayoutParams) size).setMargins(in, in, in, in);
                    formatting.setLayoutParams(size);
                }
                formatting.setClipToOutline(true);
            }
            int fill = Colors.containerHigh(dark);
            if (!(formatting.getBackground() instanceof GradientDrawable)
                    || (int) had[2] != fill) {
                GradientDrawable pill = new GradientDrawable();
                pill.setColor(fill);
                pill.setCornerRadius(100 * density);
                formatting.setBackground(pill);
                had[2] = fill;
            }
        } else if (had != null) {
            kept.remove(formatting);
            formatting.setBackground((Drawable) had[0]);
            formatting.setClipToOutline((Boolean) had[3]);
            if (size instanceof ViewGroup.MarginLayoutParams) {
                int[] margins = (int[]) had[1];
                ((ViewGroup.MarginLayoutParams) size).setMargins(margins[0], margins[1],
                        margins[2], margins[3]);
                formatting.setLayoutParams(size);
            }
        }
    }
}
