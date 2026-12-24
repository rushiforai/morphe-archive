package fr.josselinonduty.snapchat.ui;

import fr.josselinonduty.snapchat.Loc;
import android.app.Activity;
import android.content.Context;
import android.graphics.drawable.Drawable;
import android.os.Handler;
import android.os.Looper;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

import fr.josselinonduty.snapchat.ModOverlay;

/**
 * Injects a "Patch menu" row at the top of Snapchat's Chat options sheet (the three-dot menu on
 * the Chat feed: New Chat / New Group / New voice note / New Group with My AI / New Shortcut /
 * Manage Chats / Manage Friendships / Customise Best Friend Emojis).
 *
 * 14.33.1.0 anchors (captured from the live view hierarchy on the test phone via uiautomator):
 *  - options list: LinearLayout with id 0x7f0b008c (R.id.id_0x7f0b008c) inside a ScrollView
 *  - each row: clickable android.view.View with id 0x7f0b0088 (R.id.id_0x7f0b0088), one TextView child
 * The injected row clones the first row's layout params, background/ripple and the label's
 * typeface/text size/colour/padding so it looks native. Tapping it opens the SnapTweaks panel.
 */
public final class ChatMenuInjector {
    private static final int MENU_LIST_ID = 0x7f0b008c;
    private static final int MENU_ROW_ID = 0x7f0b0088;
    private static final String TAG_ROW = "snaptweaks_patch_row";
    private static final Handler main = new Handler(Looper.getMainLooper());
    private static final Map<Activity, Runnable> tickers = new WeakHashMap<>();
    private static volatile int resolvedListId = MENU_LIST_ID;
    private static volatile int resolvedRowId = MENU_ROW_ID;
    private static volatile boolean idsResolved;

    /** The patched APK names the obfuscated ids id_0x7f0b0088 / id_0x7f0b008c; use those when present. */
    private static void resolveIds(Context ctx) {
        if (idsResolved || ctx == null) return;
        idsResolved = true;
        try {
            int list = ctx.getResources().getIdentifier("id_0x7f0b008c", "id", ctx.getPackageName());
            int row = ctx.getResources().getIdentifier("id_0x7f0b0088", "id", ctx.getPackageName());
            if (list != 0) resolvedListId = list;
            if (row != 0) resolvedRowId = row;
        } catch (Throwable ignored) {
        }
    }

    private ChatMenuInjector() {}

    public static void attach(final Activity activity) {
        if (activity == null)
            return;
        String name = activity.getClass().getName();
        if (name.startsWith("fr.josselinonduty.snapchat."))
            return;
        synchronized (tickers) {
            if (tickers.containsKey(activity))
                return;
            final Runnable tick = new Runnable() {
                @Override
                public void run() {
                    try {
                        if (activity.isFinishing() || activity.isDestroyed())
                            return;
                        inject(activity);
                    } catch (Throwable ignored) {
                    }
                    main.postDelayed(this, 350L);
                }
            };
            tickers.put(activity, tick);
            main.post(tick);
        }
    }

    public static void detach(Activity activity) {
        if (activity == null)
            return;
        Runnable r;
        synchronized (tickers) {
            r = tickers.remove(activity);
        }
        if (r != null)
            main.removeCallbacks(r);
    }

    private static void inject(Activity activity) {
        Window w = activity.getWindow();
        if (w == null)
            return;
        resolveIds(activity);
        View decor = w.getDecorView();
        if (!(decor instanceof ViewGroup))
            return;
        final int listId = resolvedListId;
        final int rowId = resolvedRowId;
        View found = decor.findViewById(listId);
        if (!(found instanceof ViewGroup))
            return;
        ViewGroup list = (ViewGroup) found;
        int n = list.getChildCount();
        if (n < 4)
            return;
        View refRow = null;
        TextView refLabel = null;
        int matches = 0;
        for (int i = 0; i < n; i++) {
            View c = list.getChildAt(i);
            if (c == null)
                continue;
            if (TAG_ROW.equals(c.getTag()))
                return; // already injected for this sheet
            if (c.getId() != rowId)
                continue;
            TextView tv = firstTextView(c);
            if (tv == null || tv.getText() == null)
                continue;
            String t = tv.getText().toString().trim();
            if ("Patch menu".equalsIgnoreCase(t) || Loc.t("Patch menu").equalsIgnoreCase(t))
                return; // model-level item already rendered by Hooks.onChatOptionsSheetBuilt
            boolean isOption = "New Chat".equalsIgnoreCase(t) || "New Group".equalsIgnoreCase(t)
                    || "New voice note".equalsIgnoreCase(t) || "New Voice Note".equalsIgnoreCase(t)
                    || "Manage Chats".equalsIgnoreCase(t)
                    || "Yeni Sohbet".equalsIgnoreCase(t) || "Yeni Grup".equalsIgnoreCase(t)
                    || "Yeni Sesli Not".equalsIgnoreCase(t) || "Sohbetleri Y\u00f6net".equalsIgnoreCase(t);
            if (isOption) {
                matches++;
                if (refRow == null) {
                    refRow = c;
                    refLabel = tv;
                }
            }
        }
        if (refRow == null || refLabel == null || matches < 2)
            return;

        Context ctx = activity;
        LinearLayout row = new LinearLayout(ctx);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setTag(TAG_ROW);
        row.setId(rowId);
        row.setClickable(true);
        row.setFocusable(true);
        try {
            row.setPadding(refRow.getPaddingLeft(), refRow.getPaddingTop(), refRow.getPaddingRight(), refRow.getPaddingBottom());
            if (refRow.getHeight() > 0)
                row.setMinimumHeight(refRow.getHeight());
        } catch (Throwable ignored) {
        }
        try {
            Drawable bg = refRow.getBackground();
            if (bg != null) {
                Drawable.ConstantState cs = bg.getConstantState();
                row.setBackground(cs != null ? cs.newDrawable() : bg);
            }
        } catch (Throwable ignored) {
        }

        TextView label = new TextView(ctx);
        label.setText(Loc.t("Patch menu"));
        try {
            label.setTextSize(TypedValue.COMPLEX_UNIT_PX, refLabel.getTextSize());
            label.setTypeface(refLabel.getTypeface());
            label.setTextColor(refLabel.getCurrentTextColor());
            label.setIncludeFontPadding(refLabel.getIncludeFontPadding());
            label.setPadding(refLabel.getPaddingLeft(), refLabel.getPaddingTop(), refLabel.getPaddingRight(), refLabel.getPaddingBottom());
        } catch (Throwable ignored) {
        }
        label.setSingleLine(true);

        ViewGroup.LayoutParams srcLp = refRow.getLayoutParams();
        LinearLayout.LayoutParams rowLp;
        if (srcLp instanceof ViewGroup.MarginLayoutParams) {
            ViewGroup.MarginLayoutParams m = (ViewGroup.MarginLayoutParams) srcLp;
            rowLp = new LinearLayout.LayoutParams(m.width, m.height);
            rowLp.setMargins(m.leftMargin, m.topMargin, m.rightMargin, m.bottomMargin);
            if (srcLp instanceof LinearLayout.LayoutParams) {
                LinearLayout.LayoutParams l = (LinearLayout.LayoutParams) srcLp;
                rowLp.weight = l.weight;
                rowLp.gravity = l.gravity;
            }
        } else if (srcLp != null) {
            rowLp = new LinearLayout.LayoutParams(srcLp.width, srcLp.height);
        } else {
            rowLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        }

        ViewGroup.LayoutParams srcLabelLp = refLabel.getLayoutParams();
        LinearLayout.LayoutParams labelLp;
        if (srcLabelLp instanceof ViewGroup.MarginLayoutParams) {
            ViewGroup.MarginLayoutParams m = (ViewGroup.MarginLayoutParams) srcLabelLp;
            labelLp = new LinearLayout.LayoutParams(m.width, m.height);
            labelLp.setMargins(m.leftMargin, m.topMargin, m.rightMargin, m.bottomMargin);
            if (srcLabelLp instanceof LinearLayout.LayoutParams) {
                LinearLayout.LayoutParams l = (LinearLayout.LayoutParams) srcLabelLp;
                labelLp.weight = l.weight;
                labelLp.gravity = l.gravity;
            }
        } else if (srcLabelLp != null) {
            labelLp = new LinearLayout.LayoutParams(srcLabelLp.width, srcLabelLp.height);
        } else {
            labelLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        }
        row.addView(label, labelLp);
        row.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                try {
                    ModOverlay.openPanel(activity, "home");
                } catch (Throwable ignored) {
                }
            }
        });
        list.addView(row, 0, rowLp);
    }

    private static TextView firstTextView(View v) {
        if (v instanceof TextView)
            return (TextView) v;
        if (v instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) v;
            int c = Math.min(g.getChildCount(), 12);
            for (int i = 0; i < c; i++) {
                TextView r = firstTextView(g.getChildAt(i));
                if (r != null)
                    return r;
            }
        }
        return null;
    }
}
