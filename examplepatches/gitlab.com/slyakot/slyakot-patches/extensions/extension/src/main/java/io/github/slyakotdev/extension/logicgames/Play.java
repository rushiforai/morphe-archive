package io.github.slyakotdev.extension.logicgames;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Application;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.LinearLayout;
import android.widget.ListAdapter;
import android.widget.ListView;
import android.widget.RelativeLayout;
import android.widget.TextView;

/** Installed only by the selected patches, on any app of the LogicGames family. */
public final class Play implements Application.ActivityLifecycleCallbacks {
    private static boolean registered, hints, search, resume, compact, hideCounters, next, backup, pages;

    public static void hints(Application app) { hints = true; install(app); }
    public static void search(Application app) { search = true; install(app); }
    public static void resume(Application app) { resume = true; install(app); }
    public static void compact(Application app) { compact = true; install(app); }
    public static void hideCounters(Application app) { hideCounters = true; install(app); }
    public static void next(Application app) { next = true; install(app); }
    public static void pages(Application app) { pages = true; install(app); }
    public static void backup(Application app) {
        Progress.applyPending(app);
        backup = true;
        install(app);
    }

    private static void install(Application app) {
        if (!registered) {
            registered = true;
            app.registerActivityLifecycleCallbacks(new Play());
        }
    }

    static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences(Game.of(context).preferences(), Context.MODE_PRIVATE);
    }

    static int dp(Context context, int value) {
        return Math.round(context.getResources().getDisplayMetrics().density * value);
    }

    static AlertDialog.Builder dialog(Activity a) {
        return new AlertDialog.Builder(a, prefs(a).getBoolean("LightTheme", false)
                ? android.R.style.Theme_Material_Light_Dialog_Alert : android.R.style.Theme_Material_Dialog_Alert);
    }

    static TextView action(Activity a, String title) {
        TextView label = new TextView(a);
        int ink = prefs(a).getBoolean("LightTheme", false) ? Color.BLACK : Color.WHITE;
        label.setTextColor(ink);
        label.setText(title);
        label.setTextSize(16);
        label.setGravity(Gravity.CENTER);
        label.setFocusable(true);
        label.setMinHeight(dp(a, 44));
        GradientDrawable outline = new GradientDrawable();
        outline.setCornerRadius(dp(a, 22));
        outline.setStroke(dp(a, 1), ink);
        label.setBackground(new android.graphics.drawable.RippleDrawable(
                android.content.res.ColorStateList.valueOf(0x55888888), outline, null));
        return label;
    }

    static View find(View v, String type) {
        if (v.getClass().getSimpleName().equals(type)) return v;
        if (v instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) v;
            for (int i = 0; i < group.getChildCount(); i++) {
                View found = find(group.getChildAt(i), type);
                if (found != null) return found;
            }
        }
        return null;
    }

    static String text(View v) {
        if (v instanceof TextView) return ((TextView) v).getText().toString();
        StringBuilder text = new StringBuilder();
        if (v instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) v;
            for (int i = 0; i < group.getChildCount(); i++) text.append(text(group.getChildAt(i)));
        }
        return text.toString();
    }

    @Override public void onActivityCreated(Activity a, Bundle state) {
        // Xamarin builds the page after base.OnCreate. Wait for its first layout.
        View root = a.findViewById(android.R.id.content);
        String page = a.getClass().getSimpleName();
        if (page.equals("SettingsPage") && (hints || hideCounters || backup)) {
            if (backup) Progress.install(a);
            root.post(() -> settings(a, root));
        } else if (page.equals("PuzzleListPage") && search) {
            root.post(() -> Library.install(a, root));
        } else if (page.equals("GameBoardListPage") && pages) {
            root.post(() -> Pages.install(a, root));
        } else if ((page.equals("Main") || page.equals("MainActivity")) && resume) { // the latter in Town and Country
            // Only once per process. Returning from the resumed board must remain possible.
            resume = false;
            if (state == null) root.post(() -> {
                View link = find(root, "SimpleButton");
                if (link instanceof TextView && link.isShown() && !a.isFinishing()
                        && ((TextView) link).getText().toString().startsWith("Resume ")) link.performClick();
            });
        } else if (page.endsWith("BoardPage") && (next || compact || hints || hideCounters)) {
            root.getViewTreeObserver().addOnGlobalLayoutListener(new ViewTreeObserver.OnGlobalLayoutListener() {
                @Override public void onGlobalLayout() {
                    root.getViewTreeObserver().removeOnGlobalLayoutListener(this);
                    board(a, root);
                }
            });
        }
    }

    static LinearLayout toolbar(Activity a, ListView list) {
        LinearLayout parent = (LinearLayout) list.getParent();
        LinearLayout row = new LinearLayout(a);
        int pad = dp(a, 8);
        row.setPadding(pad, pad, pad, pad);
        parent.addView(row, parent.indexOfChild(list), new LinearLayout.LayoutParams(-1, -2));
        // Let the list use the remaining height instead of extending below the window.
        list.setLayoutParams(new LinearLayout.LayoutParams(-1, 0, 1f));
        return row;
    }

    static void add(LinearLayout row, View button) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, -2, 1f);
        if (row.getChildCount() > 0) lp.leftMargin = dp(row.getContext(), 8);
        row.addView(button, lp);
    }

    private static void settings(Activity a, View root) {
        View found = find(root, "SettingsPage_SettingsListView");
        if (!(found instanceof ListView) || !(found.getParent() instanceof LinearLayout)) return;
        ListView list = (ListView) found;
        LinearLayout row = toolbar(a, list);
        row.setBaselineAligned(false);
        row.setGravity(Gravity.CENTER_VERTICAL);
        if (hints) {
            SharedPreferences p = prefs(a);
            String[] labels = {"Instant", "1 min", "2 min", "3 min", "4 min", "5 min", "6 min", "7 min", "8 min"};
            TextView interval = action(a, "Hint wait\n" + labels[interval(p)]);
            interval.setOnClickListener(v -> dialog(a)
                    .setTitle("Time between hints")
                    .setSingleChoiceItems(labels, interval(p), (dialog, index) -> {
                        p.edit().putInt("HintWait", index).apply();
                        interval.setText("Hint wait\n" + labels[index]);
                        dialog.dismiss();
                    }).setNegativeButton("Cancel", null).show());
            add(row, interval);
            // Skip the rows that QoL tweaks left blank at the top.
            if (list.getFirstVisiblePosition() == 0) list.post(() -> {
                ListAdapter rows = list.getAdapter();
                int first = 0;
                while (first < rows.getCount() && text(rows.getView(first, null, list)).trim().isEmpty()) first++;
                list.setSelection(first);
            });
        }
        if (hints || hideCounters) {
            TextView counters = action(a, "Counters");
            counters.setOnClickListener(v -> {
                SharedPreferences prefs = prefs(a);
                boolean[] shown = {prefs.getBoolean("ShowMoves", !hideCounters),
                        prefs.getBoolean("ShowTimer", !hideCounters)};
                dialog(a).setTitle("Show on puzzle boards")
                        .setMultiChoiceItems(new String[]{"Move counter", "Timer"}, shown,
                                (dialog, index, checked) -> shown[index] = checked)
                        .setPositiveButton("Save", (dialog, which) -> prefs.edit()
                                .putBoolean("ShowMoves", shown[0]).putBoolean("ShowTimer", shown[1]).apply())
                        .setNegativeButton("Cancel", null).show();
            });
            add(row, counters);
        }
        if (backup) {
            TextView save = action(a, "Progress");
            save.setOnClickListener(v -> Progress.show(a));
            add(row, save);
        }
    }

    private static int interval(SharedPreferences p) {
        return Math.max(0, Math.min(8, p.getInt("HintWait", 0)));
    }

    private static void board(Activity a, View root) {
        View status = find(root, "PuzzleStatusBar");
        if (!(status instanceof ViewGroup)) return;
        ViewGroup counters = (ViewGroup) status;
        if ((hints || hideCounters) && counters.getChildCount() == 3) {
            // PuzzleStatusBar.InitializeControls adds moves, hints, then time.
            // Keep the native timer's tap-to-reveal behavior when it is shown.
            SharedPreferences prefs = prefs(a);
            if (!prefs.getBoolean("ShowMoves", !hideCounters)) counters.getChildAt(0).setVisibility(View.INVISIBLE);
            if (!prefs.getBoolean("ShowTimer", !hideCounters)) counters.getChildAt(2).setVisibility(View.INVISIBLE);
        }
        View strip = (View) status.getParent();
        if (!(strip.getParent() instanceof RelativeLayout)) return;
        RelativeLayout layout = (RelativeLayout) strip.getParent();
        int index = layout.indexOfChild(strip);
        if (index < 1 || index + 2 >= layout.getChildCount()) return;
        View puzzle = layout.getChildAt(index - 1);
        View slot = layout.getChildAt(index + 1);
        View buttons = layout.getChildAt(index + 2);
        if (!(slot instanceof ViewGroup) || !(buttons instanceof ViewGroup)
                || ((ViewGroup) buttons).getChildCount() != 5) return;
        if (compact) {
            // Do not resize the slot. The quick-input panel uses its original bounds.
            layout.getViewTreeObserver().addOnGlobalLayoutListener(() -> {
                int space = slot.getHeight();
                ViewGroup panel = (ViewGroup) slot;
                for (int i = 0; i < panel.getChildCount(); i++) {
                    if (panel.getChildAt(i).getVisibility() == View.VISIBLE) space = 0;
                }
                slot.setAlpha(space == 0 ? 1 : 0);
                buttons.setTranslationY(-space / 2f);
                strip.setTranslationY(space / 2f);
                puzzle.setTranslationY(space / 2f);
            });
            layout.requestLayout();
        }
        if (next) {
            // The game inserts a full-screen, clickable WinningPopup above the board.
            // Wait for that specific view, then place the choices above its tap target.
            layout.getViewTreeObserver().addOnGlobalLayoutListener(new ViewTreeObserver.OnGlobalLayoutListener() {
                @Override public void onGlobalLayout() {
                    for (int i = layout.getChildCount() - 1; i >= 0; i--) {
                        if (!layout.getChildAt(i).getClass().getSimpleName().equals("WinningPopup")) continue;
                        layout.getViewTreeObserver().removeOnGlobalLayoutListener(this);
                        completion(a, layout, buttons);
                        return;
                    }
                }
            });
        }
    }

    private static void completion(Activity a, RelativeLayout layout, View buttons) {
        int target = a.getIntent().getIntExtra("NextUnsolved", -1);
        if (target < 0 || target == a.getIntent().getIntExtra("SelectedLevel", -1)) return;
        LinearLayout actions = new LinearLayout(a);
        int pad = dp(a, 12);
        actions.setPadding(pad, 0, pad, 0);
        actions.setGravity(Gravity.CENTER_VERTICAL);
        TextView back = action(a, "Back");
        back.setOnClickListener(v -> a.finish());
        TextView jump = action(a, "Next unsolved  ›  " + (target + 1));
        jump.setOnClickListener(v -> {
            if (a.isFinishing()) return;
            // LogicGames 5 also passes the game type, so keep the other extras.
            Intent intent = new Intent(a, a.getClass()).putExtras(a.getIntent()).putExtra("SelectedLevel", target);
            intent.removeExtra("NextUnsolved");
            a.startActivity(intent);
            a.finish();
        });
        actions.addView(back, new LinearLayout.LayoutParams(0, -2, 1f));
        LinearLayout.LayoutParams forward = new LinearLayout.LayoutParams(0, -2, 2f);
        forward.leftMargin = pad;
        actions.addView(jump, forward);
        RelativeLayout.LayoutParams pos = new RelativeLayout.LayoutParams(-1, buttons.getHeight());
        pos.topMargin = Math.round(buttons.getY());
        buttons.setVisibility(View.INVISIBLE);
        layout.addView(actions, pos);
    }

    @Override public void onActivityStopped(Activity a) {}
    @Override public void onActivityStarted(Activity a) {}
    @Override public void onActivityResumed(Activity a) {}
    @Override public void onActivityPaused(Activity a) {}
    @Override public void onActivitySaveInstanceState(Activity a, Bundle state) {}
    @Override public void onActivityDestroyed(Activity a) {}
}
