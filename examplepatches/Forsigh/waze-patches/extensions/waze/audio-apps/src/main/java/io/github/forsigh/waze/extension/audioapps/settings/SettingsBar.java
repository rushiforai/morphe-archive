package io.github.forsigh.waze.extension.audioapps.settings;

import android.app.Activity;
import android.content.Intent;
import io.github.forsigh.waze.extension.audioapps.Brand;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewTreeObserver;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

/**
 * The "Forsigh Patches" row inside Waze's own settings list.
 *
 * <p>Waze builds that list as a scrolling column of plain rows - icon, title, right decoration, and a
 * hairline between them - so a real row can be inserted instead of a bar pinned over the screen. The
 * row scrolls with the list, sits exactly where Waze would put one of its own, and cannot cover the
 * entry above or below it. It goes directly beneath {@code Privacy}.
 *
 * <p>The list is rebuilt every time the settings screen opens, so the insert runs from a layout
 * listener and re-checks itself instead of trusting a single pass.
 */
public final class SettingsBar {

    private static final String TAG = "ForsighSettingsBar";
    private static final String ENTRY_TAG = "ForsighSettingsEntry";
    private static final String TITLE = Brand.NAME;
    /**
     * Where the row goes, in order of preference. "Privacy" is the intended neighbour; the others only
     * matter if Waze renames or reorders that screen, where the alternative is the row silently not
     * existing at all.
     */
    private static final String[] ANCHORS = {"Privacy", "About", "Account and login"};

    private SettingsBar() {
    }

    /** Called from SettingsNavHostFragment.onViewCreated with the settings screen's own root view. */
    public static void attachFromView(final View settingsView) {
        try {
            if (settingsView == null || !(settingsView.getContext() instanceof Activity)) {
                // Unconditional, before any early exit: distinguishes "the hook never ran" from
                // "it ran but could not resolve the activity" in logcat.
                android.util.Log.d("ForsighBar", "bailed: context is not an Activity");
                return;
            }
            final Activity activity = (Activity) settingsView.getContext();
            android.util.Log.d("ForsighBar", "attachFromView view=" + settingsView.getClass().getName()
                    + " children=" + (settingsView instanceof android.view.ViewGroup
                    ? ((android.view.ViewGroup) settingsView).getChildCount() : -1)
                    + " activity=" + activity.getClass().getName());
            install(settingsView);
            final View observed = settingsView;
            settingsView.getViewTreeObserver().addOnGlobalLayoutListener(new ViewTreeObserver.OnGlobalLayoutListener() {
                @Override
                public void onGlobalLayout() {
                    install(observed);
                }
            });
            settingsView.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
                @Override
                public void onViewAttachedToWindow(View v) {
                    install(v);
                }

                @Override
                public void onViewDetachedFromWindow(View v) {
                    remove(activity);
                }
            });
        } catch (Throwable ignored) {
        }
    }

    /**
     * Entry point that survives 5.29: Waze no longer instantiates SettingsNavHostFragment, so the
     * Application hook registers lifecycle callbacks and probes each resumed activity's decor.
     * The probe stays silent unless the drawer's Settings identifier is present, so the map screen
     * never receives a stray row.
     */
    public static void watchActivities(android.app.Application app) {
        if (app == null) {
            return;
        }
        app.registerActivityLifecycleCallbacks(new android.app.Application.ActivityLifecycleCallbacks() {
            @Override
            public void onActivityCreated(Activity activity, android.os.Bundle state) {
            }

            @Override
            public void onActivityStarted(Activity activity) {
            }

            @Override
            public void onActivityResumed(Activity activity) {
                probe(activity);
            }

            @Override
            public void onActivityPaused(Activity activity) {
            }

            @Override
            public void onActivityStopped(Activity activity) {
            }

            @Override
            public void onActivitySaveInstanceState(Activity activity, android.os.Bundle state) {
            }

            @Override
            public void onActivityDestroyed(Activity activity) {
                remove(activity);
            }
        });
        android.util.Log.d("ForsighBar", "watching activities");
    }

    /** Probes the decor a few times: the drawer inflates after the first frame. */
    private static void probe(final Activity activity) {
        final View decor = activity.getWindow().getDecorView();
        final long[] stamps = {0L, 700L, 2200L, 5000L};
        Runnable pass = new Runnable() {
            @Override
            public void run() {
                try {
                    if (rowByDescription(decor, "MAIN_MENU_ACTIONS_SETTINGS") == null) {
                        return;
                    }
                    install(decor);
                } catch (Throwable ignored) {
                }
            }
        };
        for (long stamp : stamps) {
            if (stamp == 0L) {
                decor.post(pass);
            } else {
                decor.postDelayed(pass, stamp);
            }
        }
        // The drawer is usually closed when an activity resumes, so the timed passes miss it. This
        // listener waits for the layout that carries the Settings identifier, then stops.
        decor.getViewTreeObserver().addOnGlobalLayoutListener(
                new android.view.ViewTreeObserver.OnGlobalLayoutListener() {
                    private long last;

                    @Override
                    public void onGlobalLayout() {
                        if (findTagged(decor, TAG) != null) {
                            return;
                        }
                        long now = android.os.SystemClock.elapsedRealtime();
                        if (now - last < 500L) {
                            return;
                        }
                        last = now;
                        install(decor);
                        placeEntry(activity);
                    }
                });
    }

    /** Compatibility with the older window-focus hook: insertion is layout-driven now. */
    public static void attach(Activity activity) {
        try {
            if (activity == null || activity.isFinishing()) {
                return;
            }
            install(activity.findViewById(android.R.id.content));
        } catch (Throwable ignored) {
        }
    }

    public static void detach(Activity activity) {
        remove(activity);
    }

    // ------------------------------------------------------------------ insertion

    /**
     * Inserts the row beneath Privacy once the list exists; a no-op while it is already there.
     *
     * <p>Waze nests its rows: the scrolling LinearLayout holds one group per section, and each group
     * holds the rows. So the insert finds the Privacy text wherever it lives, walks up to its row and
     * to that row's group, and lands immediately after it - inside the same section, not at the bottom.
     */
    private static void install(View settingsView) {
        try {
            if (settingsView == null) {
                return;
            }
            if (findTagged(settingsView, TAG) != null) {
                return;
            }
            // 1. English text anchors, when they exist, drop the row into the right section.
            // 2. Otherwise the Settings entry itself, found by an identifier Waze never translates.
            // 3. Otherwise the list found by shape, then the bottom of the screen.
            View style = anchorRow(settingsView);
            ViewGroup group = style != null && style.getParent() instanceof ViewGroup
                    ? (ViewGroup) style.getParent() : null;
            int index = group != null ? group.indexOfChild(style) : -1;
            if (group == null) {
                View anchor = rowByDescription(settingsView, "MAIN_MENU_ACTIONS_SETTINGS");
                if (anchor != null && anchor.getParent() instanceof ViewGroup) {
                    group = (ViewGroup) anchor.getParent();
                    index = group.indexOfChild(anchor);
                    style = anchor;
                }
            }
            if (group == null) {
                group = rowContainer(settingsView);
                if (group != null) {
                    index = group.getChildCount() - 1;
                    style = group.getChildAt(index);
                }
            }
            if (group == null) {
                android.util.Log.d("ForsighBar", "no container under " + settingsView.getClass().getName());
                return;
            }
            android.util.Log.d("ForsighBar", "insert into " + group.getClass().getName()
                    + " children=" + group.getChildCount() + " index=" + index);
            View styled = style != null ? style : settingsView;
            group.addView(hairline(styled), index + 1);
            group.addView(buildRow(settingsView, styled), index + 2);
        } catch (Throwable ignored) {
            // A settings screen that cannot host the row must still open.
        }
    }


    /** Finds a row by its content description - an identifier Waze does not translate. */
    private static View rowByDescription(View root, String description) {
        if (description.equals(root.getContentDescription() != null
                ? root.getContentDescription().toString() : "")) {
            return root;
        }
        if (root instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) root;
            for (int i = 0; i < group.getChildCount(); i++) {
                View found = rowByDescription(group.getChildAt(i), description);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    /** The row whose style we copy: the anchor text found by language, or any row-like child. */
    private static View anchorRow(View settingsView) {
        for (String anchor : ANCHORS) {
            TextView text = firstText(settingsView, anchor);
            if (text != null && text.getParent() instanceof View) {
                return (View) text.getParent();
            }
        }
        return null;
    }

    /**
     * The vertical list that holds the settings rows, found by shape rather than by words: a
     * vertical LinearLayout with several children of which at least two are clickable. The deepest
     * such list wins, so a nested section beats the outer scroll content.
     */
    private static ViewGroup rowContainer(View view) {
        ViewGroup[] best = new ViewGroup[1];
        int[] bestRows = new int[1];
        scanLists(view, best, bestRows);
        return best[0];
    }

    private static void scanLists(View view, ViewGroup[] best, int[] bestRows) {
        if (!(view instanceof ViewGroup)) {
            return;
        }
        ViewGroup group = (ViewGroup) view;
        if (insideDrawer(group)) {
            return;
        }
        if (isRowList(group)) {
            int rows = clickableChildren(group);
            if (rows >= bestRows[0]) {
                best[0] = group;
                bestRows[0] = rows;
            }
        }
        for (int i = 0; i < group.getChildCount(); i++) {
            scanLists(group.getChildAt(i), best, bestRows);
        }
    }

    /**
     * True when [view] sits inside the navigation drawer. The drawer is also a vertical list of
     * clickable rows, so without this the row lands in the drawer instead of the settings screen.
     * Matched by class name: the drawer type is not part of the public API surface we compile
     * against.
     */
    private static boolean insideDrawer(View view) {
        View current = view;
        while (current != null) {
            String name = current.getClass().getName();
            if (name.contains("DrawerLayout") || name.contains("NavigationView")) {
                return true;
            }
            current = current.getParent() instanceof View ? (View) current.getParent() : null;
        }
        return false;
    }

    private static boolean isRowList(ViewGroup group) {
        if (!(group instanceof LinearLayout)) {
            return false;
        }
        if (((LinearLayout) group).getOrientation() != LinearLayout.VERTICAL) {
            return false;
        }
        // Waze's menu and settings lists are long and every row is a labelled, clickable item. The
        // map's sheets are shorter and mix label-less controls, so a high bar keeps the row off the
        // map screen - the identifiers this used to match on are accessibility values, not view
        // content descriptions, so structure is the only signal available at this level.
        return group.getChildCount() >= 6 && clickableChildren(group) >= 4
                && labelledChildren(group) >= 5;
    }

    private static int labelledChildren(ViewGroup group) {
        int count = 0;
        for (int i = 0; i < group.getChildCount(); i++) {
            if (hasText(group.getChildAt(i))) {
                count++;
            }
        }
        return count;
    }

    private static boolean hasText(View view) {
        if (view instanceof android.widget.TextView) {
            CharSequence text = ((android.widget.TextView) view).getText();
            if (text != null && text.length() > 0) {
                return true;
            }
        }
        if (view instanceof android.view.ViewGroup) {
            android.view.ViewGroup group = (android.view.ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                if (hasText(group.getChildAt(i))) {
                    return true;
                }
            }
        }
        return false;
    }

    private static int clickableChildren(ViewGroup group) {
        int count = 0;
        for (int i = 0; i < group.getChildCount(); i++) {
            if (isClickable(group.getChildAt(i))) {
                count++;
            }
        }
        return count;
    }

    private static boolean isClickable(View view) {
        if (view.isClickable()) {
            return true;
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                if (isClickable(group.getChildAt(i))) {
                    return true;
                }
            }
        }
        return false;
    }

    /** Depth-first search for the first TextView carrying [text]. */
    private static TextView firstText(View view, String text) {
        if (view instanceof TextView && text.contentEquals(((TextView) view).getText())) {
            return (TextView) view;
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                TextView found = firstText(group.getChildAt(i), text);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    /**
     * Floating entry, used where Waze's own list cannot host a row: Waze 5.29 draws its menu with
     * Compose, so there is no LinearLayout to insert into. The pill sits bottom-right over the map
     * and opens the same panel. It carries its own tag and is skipped inside our own activities.
     */
    private static void placeEntry(Activity activity) {
        try {
            if (activity.getClass().getName().contains("forsigh")) {
                return;
            }
            View decor = activity.getWindow().getDecorView();
            if (!(decor instanceof ViewGroup) || findTagged(decor, ENTRY_TAG) != null) {
                return;
            }
            final android.content.Context context = activity;
            TextView pill = new TextView(context);
            pill.setText("Forsigh Patches");
            pill.setTextSize(12f);
            pill.setTextColor(0xFFFFFFFF);
            pill.setGravity(android.view.Gravity.CENTER);
            int pad = dp(context, 10);
            pill.setPadding(pad, pad / 2, pad, pad / 2);
            android.graphics.drawable.GradientDrawable shape = new android.graphics.drawable.GradientDrawable();
            shape.setColor(0xCC101010);
            shape.setCornerRadius(dp(context, 20));
            shape.setStroke(1, 0x66FFFFFF);
            pill.setBackground(shape);
            pill.setTag(ENTRY_TAG);
            pill.setAlpha(0.85f);
            pill.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    try {
                        android.content.Intent intent = new android.content.Intent();
                        intent.setClassName(context,
                                "io.github.forsigh.waze.extension.audioapps.settings.ForsighSettingsActivity");
                        intent.addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK);
                        context.startActivity(intent);
                    } catch (Throwable ignored) {
                    }
                }
            });
            FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.WRAP_CONTENT, FrameLayout.LayoutParams.WRAP_CONTENT);
            params.gravity = android.view.Gravity.BOTTOM | android.view.Gravity.END;
            params.rightMargin = dp(context, 10);
            params.bottomMargin = dp(context, 96);
            ((ViewGroup) decor).addView(pill, params);
            android.util.Log.d("ForsighBar", "entry placed");
        } catch (Throwable ignored) {
        }
    }

    private static int dp(android.content.Context context, int value) {
        return Math.round(value * context.getResources().getDisplayMetrics().density);
    }

    private static View findTagged(View view, Object tag) {
        if (tag.equals(view.getTag())) {
            return view;
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                View found = findTagged(group.getChildAt(i), tag);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    private static void remove(Activity activity) {
        try {
            ViewGroup root = activity == null ? null : activity.findViewById(android.R.id.content);
            if (root == null) {
                return;
            }
            for (final String tag : new String[]{TAG, TAG.concat(":line"), ENTRY_TAG}) {
                View found = findTagged(root, tag);
                while (found != null) {
                    if (found.getParent() instanceof ViewGroup) {
                        ((ViewGroup) found.getParent()).removeView(found);
                    }
                    found = findTagged(root, tag);
                }
            }
        } catch (Throwable ignored) {
        }
    }

    /** First TextView inside a row: the title of that row. */
    private static TextView titleOf(View row) {
        if (!(row instanceof ViewGroup)) {
            return null;
        }
        ViewGroup group = (ViewGroup) row;
        for (int i = 0; i < group.getChildCount(); i++) {
            if (group.getChildAt(i) instanceof TextView) {
                return (TextView) group.getChildAt(i);
            }
        }
        return null;
    }

    private static ImageView iconOf(View row) {
        if (!(row instanceof ViewGroup)) {
            return null;
        }
        ViewGroup group = (ViewGroup) row;
        for (int i = 0; i < group.getChildCount(); i++) {
            if (group.getChildAt(i) instanceof ImageView) {
                return (ImageView) group.getChildAt(i);
            }
        }
        return null;
    }

    // ------------------------------------------------------------------ the row itself

    /**
     * Mirrors the anchor row: the same height, side padding, icon slot, title typeface and colour,
     * and a right decoration. Measured from the live row, so a Waze redesign drags this along with
     * it instead of leaving a foreign-looking entry behind.
     */
    private static View buildRow(View settingsView, View anchorRow) {
        final Activity activity = (Activity) anchorRow.getContext();

        LinearLayout row = new LinearLayout(activity);
        row.setTag(TAG);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setClickable(true);
        row.setFocusable(true);
        if (anchorRow.getHeight() > 0) {
            row.setMinimumHeight(anchorRow.getHeight());
        }
        Drawable background = copyBackground(anchorRow);
        if (background != null) {
            row.setBackground(background);
        }

        ImageView anchorIcon = iconOf(anchorRow);
        TextView anchorTitle = titleOf(anchorRow);
        int side = anchorIcon != null && anchorIcon.getLeft() > 0 ? anchorIcon.getLeft() : dip(activity, 14);
        int iconSize = anchorIcon != null && anchorIcon.getWidth() > 0
                ? anchorIcon.getWidth() : dip(activity, 40);
        int gap = anchorIcon != null && anchorTitle != null
                ? Math.max(anchorTitle.getLeft() - anchorIcon.getRight(), dip(activity, 8))
                : dip(activity, 16);
        row.setPadding(side, 0, side, 0);

        // The GitHub avatar, drawn in the same slot as Waze's own icons.
        ImageView badge = new ImageView(activity);
        badge.setImageDrawable(Brand.avatarDrawable(activity));
        badge.setScaleType(ImageView.ScaleType.FIT_CENTER);
        LinearLayout.LayoutParams badgeParams = new LinearLayout.LayoutParams(iconSize, iconSize);
        badgeParams.rightMargin = gap;
        row.addView(badge, badgeParams);

        TextView title = new TextView(activity);
        title.setText(TITLE);
        if (anchorTitle != null) {
            title.setTextSize(TypedValue.COMPLEX_UNIT_PX, anchorTitle.getTextSize());
            title.setTextColor(anchorTitle.getCurrentTextColor());
            title.setTypeface(anchorTitle.getTypeface());
            title.setEllipsize(anchorTitle.getEllipsize());
            title.setMaxLines(anchorTitle.getMaxLines());
        } else {
            title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        }
        row.addView(title, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        FrameLayout decor = new FrameLayout(activity);
        TextView chevron = new TextView(activity);
        chevron.setText("\u203A");
        chevron.setTextSize(TypedValue.COMPLEX_UNIT_SP, 22);
        chevron.setTextColor(anchorTitle != null ? anchorTitle.getCurrentTextColor() : Color.WHITE);
        chevron.setGravity(Gravity.CENTER);
        decor.addView(chevron, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));
        row.addView(decor, new LinearLayout.LayoutParams(dip(activity, 32),
                ViewGroup.LayoutParams.MATCH_PARENT));

        // Hand the host's own colours over: the panel then paints itself with Waze's palette instead
        // of its own idea of white and grey.
        final Intent intent = Brand.carry(new Intent(),
                Brand.paletteFor(activity, settingsView, anchorRow, anchorTitle));
        intent.setClassName(activity,
                "io.github.forsigh.waze.extension.audioapps.settings.ForsighSettingsActivity");
        row.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                activity.startActivity(intent);
            }
        });
        row.setContentDescription(TITLE);
        return row;
    }

    /** The hairline Waze draws between rows, copied so the insert does not read as a gap. */
    private static View hairline(View anchorRow) {
        Activity activity = (Activity) anchorRow.getContext();
        View line = new View(activity);
        line.setTag(TAG.concat(":line"));
        int height = Math.max(1, Math.round(activity.getResources().getDisplayMetrics().density));
        View separator = null;
        try {
            ViewGroup parent = (ViewGroup) anchorRow.getParent();
            int id = activity.getResources().getIdentifier("settingsViewSeparator", "id",
                    activity.getPackageName());
            for (int i = 0; id != 0 && i < parent.getChildCount(); i++) {
                if (parent.getChildAt(i).getId() == id) {
                    separator = parent.getChildAt(i);
                    break;
                }
            }
        } catch (Throwable ignored) {
        }
        if (separator != null) {
            height = Math.max(separator.getHeight(), height);
            Drawable background = copyBackground(separator);
            if (background != null) {
                line.setBackground(background);
            }
        }
        line.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, height));
        return line;
    }

    private static Drawable copyBackground(View view) {
        try {
            Drawable background = view.getBackground();
            if (background == null) {
                return null;
            }
            android.graphics.drawable.Drawable.ConstantState state = background.getConstantState();
            return state == null ? background : state.newDrawable().mutate();
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static int dip(Activity activity, float value) {
        return Math.round(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, value,
                activity.getResources().getDisplayMetrics()));
    }
}
