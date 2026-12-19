package app.template.extension;

import android.app.Activity;
import android.content.Context;
import android.content.ContextWrapper;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.lang.ref.WeakReference;
import java.util.ArrayList;

/** Temporary on-screen log (top-left corner, tap to hide). Used while the details page work is tested. */
public final class DebugLog {

    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final ArrayList<String> LINES = new ArrayList<String>();
    private static WeakReference<TextView> panel;
    private static WeakReference<Activity> lastActivity;

    private DebugLog() {
    }

    public static void log(final Context ctx, final String msg) {
        if (ctx == null || msg == null) return;
        CrashLog.note(msg);
        final Activity found = activityOf(ctx);
        MAIN.post(new Runnable() {
            @Override
            public void run() {
                try {
                    show(ctx, found, msg);
                } catch (Throwable ignored) {
                }
            }
        });
    }

    private static void show(Context ctx, Activity found, String msg) {
        Activity act = found;
        if (act != null) {
            lastActivity = new WeakReference<Activity>(act);
        } else if (lastActivity != null) {
            act = lastActivity.get();
        }
        LINES.add(msg);
        while (LINES.size() > 80) LINES.remove(0);
        View content = act == null ? null : act.findViewById(android.R.id.content);
        if (!(content instanceof FrameLayout)) {
            Toast.makeText(ctx.getApplicationContext(), msg, Toast.LENGTH_SHORT).show();
            return;
        }
        TextView tv = panel == null ? null : panel.get();
        if (tv == null || tv.getParent() == null || tv.getContext() != act) {
            tv = new TextView(act);
            tv.setTextSize(11f);
            tv.setTextColor(0xFFFFFFFF);
            tv.setBackgroundColor(0xCC000000);
            int pad = (int) (6 * act.getResources().getDisplayMetrics().density + 0.5f);
            tv.setPadding(pad, pad, pad, pad);
            tv.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    ViewGroup p = (ViewGroup) v.getParent();
                    if (p != null) p.removeView(v);
                    LINES.clear();
                }
            });
            tv.setOnLongClickListener(new View.OnLongClickListener() {
                @Override
                public boolean onLongClick(View v) {
                    try {
                        StringBuilder all = new StringBuilder();
                        for (String s : LINES) all.append(s).append('\n');
                        android.content.ClipboardManager cm = (android.content.ClipboardManager)
                                v.getContext().getSystemService(Context.CLIPBOARD_SERVICE);
                        cm.setPrimaryClip(android.content.ClipData.newPlainText("debug log", all.toString()));
                        CrashLog.exportDebug(v.getContext());
                    } catch (Throwable ignored) {
                    }
                    return true;
                }
            });
            ((FrameLayout) content).addView(tv, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                    Gravity.TOP | Gravity.START));
            panel = new WeakReference<TextView>(tv);
        }
        StringBuilder sb = new StringBuilder("[debug v7 - tap: hide, hold: copy all " + LINES.size() + " lines]");
        for (int i = Math.max(0, LINES.size() - 14); i < LINES.size(); i++) sb.append('\n').append(LINES.get(i));
        tv.setText(sb.toString());
    }

    private static Activity activityOf(Context c) {
        for (int i = 0; i < 8 && c != null; i++) {
            if (c instanceof Activity) return (Activity) c;
            if (c instanceof ContextWrapper) {
                c = ((ContextWrapper) c).getBaseContext();
            } else {
                break;
            }
        }
        return null;
    }
}
