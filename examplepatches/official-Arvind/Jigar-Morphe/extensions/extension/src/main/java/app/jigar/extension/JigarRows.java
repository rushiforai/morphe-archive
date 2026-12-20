/*
 * Copyright © 2026 Arvind Ji (Jigar Morphe)
 * https://github.com/official-Arvind/Jigar-Morphe
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, version 3.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program. If not, see <https://www.gnu.org/licenses/>.
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to
 * this code.
 */

package app.jigar.extension;

import android.app.Activity;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.Intent;
import android.view.View;

/**
 * The "Jigar Morphe" rows that patches add inside an app's own screens (the Google Photos
 * account menu). The row is built by the app's own code; this supplies its text, icon and what a tap does.
 */
public final class JigarRows {
    private JigarRows() {
    }

    public static String title() {
        return "Jigar Morphe";
    }

    /** Tasker's overflow menu entry; an id far outside the ones Tasker's own switch handles. */
    private static final int TASKER_ITEM_ID = 0x4C4F4B49;

    /** Tasker: adds the row to the end of the overflow menu Tasker has just built. Never throws into the host. */
    public static void taskerAdd(android.view.Menu menu) {
        try {
            if (menu != null) menu.add(0, TASKER_ITEM_ID, 0, title());
        } catch (Throwable error) {
            JigarLog.note("menu row: could not add to Tasker's menu: " + error);
        }
    }

    /** Tasker: true when the tap was ours (and the Jigar Morphe screen is opening), false to let Tasker handle it. */
    public static boolean taskerSelected(Context context, android.view.MenuItem item) {
        try {
            if (item == null || item.getItemId() != TASKER_ITEM_ID) return false;
            open(context);
            return true;
        } catch (Throwable error) {
            return false;
        }
    }



    /** Generic options-menu row (ADM, TrackChecker): same item as Tasker's, added after the host built its menu. */
    public static void optionsAdd(android.view.Menu menu) {
        taskerAdd(menu);
    }

    private static android.view.Menu rememberedMenu;

    /** Called when the host starts building its menu: the menu to add the row to once it has finished. */
    public static void optionsRemember(android.view.Menu menu) {
        rememberedMenu = menu;
    }

    /** Called at each return of the host's menu builder: adds the row to the remembered menu, once. */
    public static void optionsAddRemembered() {
        try {
            android.view.Menu menu = rememberedMenu;
            if (menu != null && menu.findItem(TASKER_ITEM_ID) == null) taskerAdd(menu);
        } catch (Throwable error) {
            JigarLog.note("menu row: could not add to the host menu: " + error);
        }
    }

    public static boolean optionsSelected(Context context, android.view.MenuItem item) {
        return taskerSelected(context, item);
    }

    /**
     * 1DM: takes over the drawer's old "Upgrade to 1DM+" row. The view is the app's own, so it keeps the drawer's
     * padding, colours and ripple; this gives it the Jigar Morphe text, the puzzle icon and the tap. Never throws.
     */
    public static void idmRow(View view) {
        try {
            if (!(view instanceof android.widget.TextView)) return;
            android.widget.TextView text = (android.widget.TextView) view;
            text.setVisibility(View.VISIBLE);
            text.setText(title());
            // The view was the 1DM+ sales row: a green fill and white text. Give it what the drawer's own rows have.
            android.content.res.TypedArray theme = text.getContext().obtainStyledAttributes(new int[] {
                android.R.attr.selectableItemBackground, android.R.attr.textColorSecondary});
            try {
                text.setBackground(theme.getDrawable(0));
                android.content.res.ColorStateList color = theme.getColorStateList(1);
                if (color != null) text.setTextColor(color);
            } finally {
                theme.recycle();
            }
            int size = Math.round(24 * text.getResources().getDisplayMetrics().density);
            android.graphics.drawable.Drawable puzzle =
                new app.linkedin.extension.IconDrawable(app.linkedin.extension.IconDrawable.EXTENSION, text.getCurrentTextColor());
            puzzle.setBounds(0, 0, size, size);
            text.setCompoundDrawablesRelative(puzzle, null, null, null);
            text.setOnClickListener(photosClick());
        } catch (Throwable error) {
            JigarLog.note("menu row: could not set up the 1DM drawer row: " + error);
        }
    }

    private static final java.util.WeakHashMap<Activity, Boolean> IMO_WATCHED = new java.util.WeakHashMap<>();

    /**
     * IMO: puts a "Jigar Morphe" row on the Me page, straight under Settings. Called from Home.onResume. The Me page is
     * inflated later and on demand, so a layout listener (at most every 400 ms) waits for IMO's own Settings row and
     * adds ours beside it. Never throws.
     */
    public static void imoAttachMe(final Activity activity) {
        try {
            if (activity == null || !activity.getClass().getName().endsWith(".home.Home")) return;
            synchronized (IMO_WATCHED) {
                if (IMO_WATCHED.containsKey(activity)) return;
                IMO_WATCHED.put(activity, Boolean.TRUE);
            }
            final View decor = activity.getWindow().getDecorView();
            final long[] last = {0};
            decor.getViewTreeObserver().addOnGlobalLayoutListener(new android.view.ViewTreeObserver.OnGlobalLayoutListener() {
                @Override
                public void onGlobalLayout() {
                    long now = android.os.SystemClock.uptimeMillis();
                    if (now - last[0] < 400) return;
                    last[0] = now;
                    try {
                        imoInsertMeRow(activity, decor);
                    } catch (Throwable error) {
                        JigarLog.note("menu row: could not add the row to IMO's Me page: " + error);
                    }
                }
            });
        } catch (Throwable error) {
            JigarLog.note("menu row: could not watch IMO's Home screen: " + error);
        }
    }

    private static void imoInsertMeRow(Activity activity, View decor) throws Exception {
        int settingsId = activity.getResources().getIdentifier("xiv_settings", "id", activity.getPackageName());
        if (settingsId == 0) return;
        View settings = decor.findViewById(settingsId);
        if (settings == null || !(settings.getParent() instanceof android.view.ViewGroup)) return;
        android.view.ViewGroup parent = (android.view.ViewGroup) settings.getParent();
        for (int i = 0; i < parent.getChildCount(); i++) {
            if ("jigar_me_row".equals(parent.getChildAt(i).getTag())) return;
        }

        View row = imoMeRow(activity, settings);
        row.setTag("jigar_me_row");
        row.setId(View.generateViewId());

        // The Me rows hang on a ConstraintLayout Flow, which only lays out the ids it is told about.
        View flow = null;
        for (int i = 0; i < parent.getChildCount(); i++) {
            if (parent.getChildAt(i).getClass().getName().endsWith(".Flow")) {
                flow = parent.getChildAt(i);
                break;
            }
        }
        android.view.ViewGroup.LayoutParams neighbour = settings.getLayoutParams();
        android.view.ViewGroup.LayoutParams params = copyParams(neighbour);
        if (flow == null) {
            parent.addView(row, parent.indexOfChild(settings) + 1, params);
            return;
        }
        parent.addView(row, params);
        int[] ids = (int[]) flow.getClass().getMethod("getReferencedIds").invoke(flow);
        int[] out = new int[ids.length + 1];
        int at = ids.length;
        for (int i = 0; i < ids.length; i++) if (ids[i] == settingsId) at = i + 1;
        System.arraycopy(ids, 0, out, 0, at);
        out[at] = row.getId();
        System.arraycopy(ids, at, out, at + 1, ids.length - at);
        flow.getClass().getMethod("setReferencedIds", int[].class).invoke(flow, out);
    }

    /** The neighbour's layout params, margins included, so the new row lines up with IMO's own rows. */
    private static android.view.ViewGroup.LayoutParams copyParams(android.view.ViewGroup.LayoutParams from) {
        if (from instanceof android.view.ViewGroup.MarginLayoutParams) {
            android.view.ViewGroup.MarginLayoutParams source = (android.view.ViewGroup.MarginLayoutParams) from;
            android.view.ViewGroup.MarginLayoutParams copy = new android.view.ViewGroup.MarginLayoutParams(source.width, source.height);
            copy.setMargins(source.leftMargin, source.topMargin, source.rightMargin, source.bottomMargin);
            return copy;
        }
        return new android.view.ViewGroup.LayoutParams(
            android.view.ViewGroup.LayoutParams.MATCH_PARENT, android.view.ViewGroup.LayoutParams.WRAP_CONTENT);
    }

    /** A copy of IMO's own Settings row (same view class and style), so it looks like every other Me row. */
    private static View imoMeRow(Activity activity, View settings) throws Exception {
        View row = (View) settings.getClass().getConstructor(android.content.Context.class).newInstance(activity);
        Class<?> type = settings.getClass();
        try {
            type.getMethod("setItemStyle", int.class).invoke(row, type.getMethod("getItemStyle").invoke(settings));
        } catch (Throwable ignored) {
            // The default style is close enough.
        }
        type.getMethod("setTitleText", CharSequence.class).invoke(row, title());
        int size = Math.round(24 * activity.getResources().getDisplayMetrics().density);
        android.graphics.drawable.Drawable puzzle = new app.linkedin.extension.IconDrawable(
            app.linkedin.extension.IconDrawable.EXTENSION, 0xFF2D8CFF).sized(size);
        try {
            type.getMethod("setEndViewStyle", int.class).invoke(row, type.getMethod("getEndViewStyle").invoke(settings));
        } catch (Throwable ignored) {
            // No arrow is better than a crash.
        }
        try {
            // A fresh row has no icon slot at all (start style 1); copy the Settings row's so the puzzle gets one.
            type.getMethod("setStartViewStyle", int.class).invoke(row, type.getMethod("getStartViewStyle").invoke(settings));
        } catch (Throwable ignored) {
            // Without the slot the row still works, just without its icon.
        }
        type.getMethod("setImageDrawable", android.graphics.drawable.Drawable.class).invoke(row, puzzle);
        row.setOnClickListener(photosClick());
        return row;
    }

    /** Teal glyph for the Photos account menu. */
    public static int photosIcon() {
        return drawable("jigar_glyph");
    }

    /** A fresh view id for the Photos row, so it never collides with the menu's own rows. */
    public static int viewId() {
        return View.generateViewId();
    }


    /** Photos: the account menu row's tap. */
    public static View.OnClickListener photosClick() {
        return new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                open(view == null ? null : view.getContext());
            }
        };
    }

    /** Opens the Jigar Morphe menu from any context; null falls back to the application context. */
    public static void openMenu(Context from) {
        open(from);
    }

    private static void open(Context from) {
        Activity activity = activityOf(from);
        try {
            Context context = activity != null ? activity : JigarLog.application();
            if (context == null) return;
            Intent intent = new Intent(context, MenuActivity.class);
            if (activity == null) intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(intent);
        } catch (android.content.ActivityNotFoundException notRegistered) {
            if (activity != null) {
                try {
                    app.linkedin.extension.SettingsActivity.showAsDialog(activity);
                    return;
                } catch (Throwable dialogError) {
                    JigarLog.note("menu row: dialog fallback failed: " + dialogError);
                }
            }
            JigarLog.note("menu row: could not open: " + notRegistered);
        } catch (Throwable error) {
            JigarLog.note("menu row: could not open: " + error);
        }
    }

    private static Activity activityOf(Context context) {
        while (context instanceof ContextWrapper) {
            if (context instanceof Activity) return (Activity) context;
            context = ((ContextWrapper) context).getBaseContext();
        }
        return null;
    }

    private static int drawable(String name) {
        try {
            Context context = JigarLog.application();
            if (context == null) return 0;
            return context.getResources().getIdentifier(name, "drawable", context.getPackageName());
        } catch (Throwable error) {
            return 0;
        }
    }
}
