package app.southstar21.extension.instagram.ui;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.graphics.Typeface;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import app.southstar21.extension.instagram.Health;
import app.southstar21.extension.instagram.InstagramHooks;
import app.southstar21.extension.shared.settings.BottomSheet;
import app.southstar21.extension.shared.settings.Dims;
import app.southstar21.extension.shared.settings.Fluid;
import app.southstar21.extension.shared.settings.SystemColors;
import app.southstar21.extension.instagram.community.FailureText;
import app.southstar21.extension.shared.settings.Tr;

/**
 * "Stopped working": the quiet line on a patch's page (and its studio) when one of its features
 * ran into an error in this session and turned itself off, the dot on its row on Home, and the
 * sheet that says what happened.
 */
public final class StoppedNote {
    private StoppedNote() {
    }

    /** The dot's color: the menu's orange, as iOS pairs it for light and dark. */
    public static int color(boolean dark) {
        return dark ? SystemColors.ORANGE : SystemColors.ORANGE_LIGHT;
    }

    /** Whether something of the patch titled {@code patch} stopped working in this session. */
    public static boolean any(String patch) {
        return !Health.now(patch).isEmpty();
    }

    /** A small orange dot, the size of the menu's "changed" dots. */
    public static View dot(Context context, boolean dark) {
        View dot = new View(context);
        dot.setBackground(Fluid.pill(color(dark)));
        dot.setContentDescription(Tr.t("Stopped working"));
        return dot;
    }

    /**
     * The quiet line under a patch's own switch: a dot, "Stopped working" and what. Tapping it
     * opens the sheet. Null when nothing of {@code patch} stopped working. Never throws.
     *
     * @param sideDp the line's inset on each side, to line up with the notes around it
     */
    public static View line(Activity activity, Fluid.Palette p, String patch, int sideDp) {
        return line(activity, p, patch, sideDp, null);
    }

    /** As above; the sheet has a Report a bug button when {@code report} is given. */
    public static View line(Activity activity, Fluid.Palette p, String patch, int sideDp, Runnable report) {
        try {
            List<Health.Failure> failures = Health.now(patch);
            if (failures.isEmpty()) return null;
            float density = activity.getResources().getDisplayMetrics().density;
            LinearLayout line = new LinearLayout(activity);
            line.setGravity(Gravity.CENTER_VERTICAL);
            line.setPadding(Dims.dp(density, sideDp), Dims.dp(density, 10), Dims.dp(density, sideDp), Dims.dp(density, 2));
            LinearLayout.LayoutParams dotLp = new LinearLayout.LayoutParams(Dims.dp(density, 7), Dims.dp(density, 7));
            dotLp.setMarginEnd(Dims.dp(density, 8));
            line.addView(dot(activity, p.dark), dotLp);
            TextView words = Fluid.text(activity, Tr.f("Stopped working: %s. Tap for what happened.", names(failures)),
                    13, p.sub, Typeface.DEFAULT);
            words.setLineSpacing(0, 1.2f);
            line.addView(words, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            line.setOnClickListener(v -> sheet(activity, p, patch, failures, report));
            return line;
        } catch (Throwable t) {
            android.util.Log.e(InstagramHooks.TAG, "Stopped working note failed", t);
            return null;
        }
    }

    /**
     * What stopped working in {@code failures} of the patch titled {@code patch}, in plain words,
     * with each error's class, when it happened and the Instagram build. Copy details puts the
     * report's own, filtered text on the clipboard; Report a bug shows when {@code report} is given.
     */
    public static void sheet(Activity activity, Fluid.Palette p, String patch, List<Health.Failure> failures,
                             Runnable report) {
        if (failures == null || failures.isEmpty()) return;
        boolean last = failures.get(0).lastSession;
        float density = activity.getResources().getDisplayMetrics().density;
        LinearLayout sheet = BottomSheet.card(activity, p);
        sheet.addView(BottomSheet.title(activity, p, failures.size() == 1
                ? Tr.f("%s stopped working", Tr.t(failures.get(0).feature)) : Tr.f("Parts of %s stopped working", Tr.t(patch))));
        boolean clock24 = android.text.format.DateFormat.is24HourFormat(activity);
        StringBuilder body = new StringBuilder();
        for (Health.Failure f : failures) {
            if (body.length() > 0) body.append("\n\n");
            String it = failures.size() == 1 ? Tr.t("It") : Tr.t(f.feature);
            body.append(Tr.f(f.lastSession
                    ? "%s ran into an error with this version of Instagram in the last session. It may work now."
                    : "%s ran into an error with this version of Instagram, so it's off or only partly working "
                    + "until Instagram restarts.", it))
                    .append('\n').append(Tr.f("Error: %s", f.typeLine()))
                    .append('\n').append(Tr.f("When: %s", when(f.time, System.currentTimeMillis(), clock24)));
            if (f.build > 0) body.append('\n').append(Tr.f("Instagram build: %s", f.build));
        }
        body.append("\n\n").append(Tr.f("The rest of %s keeps working.", Tr.t(patch)));
        body.append("\n\n").append(Tr.t("Copy details or Report a bug sends what went wrong with it, so it can be fixed. "
                + "Nothing personal is in it."));
        TextView text = Fluid.text(activity, body.toString(), 15, p.text, Typeface.DEFAULT);
        text.setLineSpacing(0, 1.3f);
        text.setGravity(Gravity.CENTER_HORIZONTAL);
        text.setPadding(Dims.dp(density, 28), Dims.dp(density, 10), Dims.dp(density, 28), 0);
        sheet.addView(text);
        Runnable[] close = new Runnable[1];
        sheet.addView(sheetButton(activity, p, "Copy details", false, density, 20, () -> {
            copy(activity, details(failures));
            Toast.makeText(activity, Tr.t("Copied"), Toast.LENGTH_SHORT).show();
        }));
        if (report != null) {
            sheet.addView(sheetButton(activity, p, "Report a bug", false, density, 10, () -> {
                close[0].run();
                report.run();
            }));
        }
        sheet.addView(sheetButton(activity, p, "Got it", true, density, 10, () -> close[0].run()));
        close[0] = BottomSheet.present(activity, sheet, p.dark ? 0.45f : 0.3f, p.dark, false, null);
    }

    /** What stopped working in the patch titled {@code patch}. */
    static void sheet(Activity activity, Fluid.Palette p, String patch) {
        sheet(activity, p, patch, Health.now(patch), null);
    }

    private static View sheetButton(Activity activity, Fluid.Palette p, String label, boolean primary, float density,
                                    int topDp, Runnable action) {
        TextView button = Fluid.button(activity, p, label, primary, action);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                Dims.dp(density, 52));
        lp.setMargins(Dims.dp(density, 16), Dims.dp(density, topDp), Dims.dp(density, 16), 0);
        button.setLayoutParams(lp);
        return button;
    }

    /** What Copy details copies: the report's own text for each failure, nothing personal in it. */
    static String details(List<Health.Failure> failures) {
        List<String> blocks = new ArrayList<>();
        for (Health.Failure f : failures) blocks.add(FailureText.details(f));
        return TextUtils.join("\n\n", blocks);
    }

    private static void copy(Activity activity, String text) {
        try {
            ClipboardManager cm = (ClipboardManager) activity.getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm != null) cm.setPrimaryClip(ClipData.newPlainText("Failure details", text));
        } catch (Throwable t) {
            android.util.Log.e(InstagramHooks.TAG, "Copy details failed", t);
        }
    }

    /** "today, 14:02", "yesterday, 9:30 am" or "6 Dec, 14:02": when it happened, in English like the rest. */
    public static String when(long at, long now, boolean clock24) {
        if (at <= 0) return Tr.t("unknown");
        Calendar then = Calendar.getInstance();
        then.setTimeInMillis(at);
        Calendar today = Calendar.getInstance();
        today.setTimeInMillis(now);
        Calendar yesterday = (Calendar) today.clone();
        yesterday.add(Calendar.DAY_OF_YEAR, -1);
        String clock = new SimpleDateFormat(clock24 ? "HH:mm" : "h:mm a", Tr.locale()).format(new Date(at));
        if (sameDay(then, today)) return Tr.f("today, %s", clock);
        if (sameDay(then, yesterday)) return Tr.f("yesterday, %s", clock);
        String day = new SimpleDateFormat(then.get(Calendar.YEAR) == today.get(Calendar.YEAR) ? "d MMM" : "d MMM yyyy",
                Tr.locale()).format(new Date(at));
        return Tr.f("%1$s, %2$s", day, clock);
    }

    private static boolean sameDay(Calendar a, Calendar b) {
        return a.get(Calendar.YEAR) == b.get(Calendar.YEAR) && a.get(Calendar.DAY_OF_YEAR) == b.get(Calendar.DAY_OF_YEAR);
    }

    /** "Glow on posts", "Glow on posts and Spacing", "Glow on posts, Spacing and Font". */
    static String names(List<Health.Failure> failures) {
        List<String> names = new ArrayList<>();
        for (Health.Failure f : failures) if (!names.contains(Tr.t(f.feature))) names.add(Tr.t(f.feature));
        return Tr.list(names);
    }
}
