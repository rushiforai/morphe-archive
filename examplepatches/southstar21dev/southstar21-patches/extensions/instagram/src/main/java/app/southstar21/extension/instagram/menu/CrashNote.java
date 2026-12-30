package app.southstar21.extension.instagram.menu;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.graphics.Typeface;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.List;

import app.southstar21.extension.instagram.Crashes;
import app.southstar21.extension.instagram.Health;
import app.southstar21.extension.instagram.InstagramHooks;
import app.southstar21.extension.instagram.community.FailureText;
import app.southstar21.extension.instagram.ui.PatchIcons;
import app.southstar21.extension.instagram.ui.StoppedNote;
import app.southstar21.extension.shared.community.Community;
import app.southstar21.extension.shared.settings.Dims;
import app.southstar21.extension.shared.settings.Fluid;
import app.southstar21.extension.shared.settings.Motion;
import app.southstar21.extension.shared.settings.Tr;

/**
 * After Instagram crashed: a banner at the top the next time it opens, with Report and Copy
 * details, so a crash that takes the menu with it (a crash on the Profile tab, where the menu's
 * button is) can still be reported. And the sheet the Health page opens for a crash.
 */
public final class CrashNote {
    private static final String TAG = InstagramHooks.TAG;
    /** The banner closes by itself after this long, unless it's touched. */
    private static final long SHOWN_MS = 20_000;

    private CrashNote() {
    }

    /** From the main activity's first focus: looks for crashes, and offers a report for a recent one. */
    public static void onLaunch(Activity activity) {
        Crashes.onLaunch(activity, found -> {
            try {
                if (!Crashes.OFFER.get() || activity.isFinishing()) return;
                Health.Failure newest = found.get(0);
                if (System.currentTimeMillis() - newest.time > Crashes.RECENT_MS) return;
                activity.getWindow().getDecorView().postDelayed(() -> {
                    if (!activity.isFinishing()) showBanner(activity, newest, found.size());
                }, 1600);
            } catch (Throwable t) {
                Log.e(TAG, "Crash banner failed", t);
            }
        });
    }

    private static int dp(Context c, float v) {
        return Dims.dp(c.getResources().getDisplayMetrics().density, v);
    }

    /** "It may have been Look." or, with no frame of ours, that it may not be the patches. */
    private static String suspect(Health.Failure f) {
        return Crashes.UNKNOWN_PATCH_TITLE.equals(f.patch)
                ? "Nothing points at a patch, but a report still helps."
                : Tr.f("It looks like %s was involved.", Tr.t(f.patch));
    }

    static void showBanner(Activity activity, Health.Failure crash, int count) {
        app.southstar21.extension.instagram.settings.MenuLanguage.apply(activity);
        if (!(activity.getWindow().getDecorView() instanceof ViewGroup)) return;
        ViewGroup decor = (ViewGroup) activity.getWindow().getDecorView();
        Fluid.Palette p = Fluid.Palette.of(activity);

        LinearLayout card = new LinearLayout(activity);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setClickable(true);
        card.setBackground(Fluid.card(activity, p, 28));
        card.setElevation(dp(activity, 14));
        card.setPaddingRelative(dp(activity, 16), dp(activity, 14), dp(activity, 14), dp(activity, 14));

        LinearLayout head = new LinearLayout(activity);
        head.setGravity(Gravity.CENTER_VERTICAL);
        View dot = new View(activity);
        dot.setBackground(Fluid.pill(StoppedNote.color(p.dark)));
        head.addView(dot, new LinearLayout.LayoutParams(dp(activity, 10), dp(activity, 10)));
        LinearLayout names = new LinearLayout(activity);
        names.setOrientation(LinearLayout.VERTICAL);
        names.setPaddingRelative(dp(activity, 12), 0, dp(activity, 8), 0);
        TextView title = Fluid.text(activity, count > 1 ? Tr.f("Instagram closed %s times", count) : "Instagram closed unexpectedly",
                16, p.text, Fluid.BOLD);
        title.setSingleLine(true);
        title.setEllipsize(TextUtils.TruncateAt.END);
        names.addView(title);
        boolean clock24 = android.text.format.DateFormat.is24HourFormat(activity);
        // "Today, 10:53": the line starts with it.
        String when = StoppedNote.when(crash.time, System.currentTimeMillis(), clock24);
        when = when.isEmpty() ? when : Character.toUpperCase(when.charAt(0)) + when.substring(1);
        TextView sub = Fluid.text(activity, when + ". " + Tr.t(suspect(crash)), 13, p.sub, Typeface.DEFAULT);
        sub.setPadding(0, dp(activity, 3), 0, 0);
        names.addView(sub);
        head.addView(names, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        FrameLayout close = new FrameLayout(activity);
        ImageView closeX = new ImageView(activity);
        closeX.setImageDrawable(PatchIcons.line("close", p.sub, activity.getResources().getDisplayMetrics().density, 16));
        close.addView(closeX, new FrameLayout.LayoutParams(dp(activity, 16), dp(activity, 16), Gravity.CENTER));
        close.setBackground(Fluid.pill(p.idle));
        close.setContentDescription(Tr.t("Close"));
        close.setClickable(true);
        head.addView(close, new LinearLayout.LayoutParams(dp(activity, 32), dp(activity, 32)));
        Fluid.reach(close);
        card.addView(head);

        LinearLayout buttons = new LinearLayout(activity);
        buttons.setPaddingRelative(dp(activity, 22), dp(activity, 12), 0, 0);
        TextView copy = Fluid.button(activity, p, "Copy details", false, () -> {
        });
        TextView report = Fluid.button(activity, p, "Report", true, () -> {
        });
        LinearLayout.LayoutParams copyLp = new LinearLayout.LayoutParams(0, dp(activity, 40), 1f);
        LinearLayout.LayoutParams reportLp = new LinearLayout.LayoutParams(0, dp(activity, 40), 1f);
        reportLp.setMarginStart(dp(activity, 8));
        buttons.addView(copy, copyLp);
        buttons.addView(report, reportLp);
        card.addView(buttons);

        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.TOP);
        lp.leftMargin = lp.rightMargin = dp(activity, 8);
        int top = decor.getRootWindowInsets() != null ? decor.getRootWindowInsets().getSystemWindowInsetTop() : 0;
        lp.topMargin = top + dp(activity, 6);
        decor.addView(card, lp);
        card.setTranslationY(-dp(activity, 160));
        card.animate().translationY(0).setDuration(Motion.STANDARD).setInterpolator(Motion.SPRING).start();

        Handler handler = new Handler(Looper.getMainLooper());
        boolean[] gone = {false};
        Runnable dismiss = () -> {
            if (gone[0]) return;
            gone[0] = true;
            handler.removeCallbacksAndMessages(null);
            card.animate().translationY(-card.getHeight() - lp.topMargin - dp(activity, 24)).setDuration(280)
                    .setInterpolator(Motion.EASE).withEndAction(() -> decor.removeView(card)).start();
        };
        close.setOnClickListener(v -> dismiss.run());
        copy.setOnClickListener(v -> {
            handler.removeCallbacksAndMessages(null);
            copyDetails(activity, crash);
        });
        report.setOnClickListener(v -> {
            dismiss.run();
            report(activity, crash);
        });
        // A touch means it's being read: it stays until closed.
        card.setOnTouchListener((v, e) -> {
            handler.removeCallbacksAndMessages(null);
            return false;
        });
        handler.postDelayed(dismiss, SHOWN_MS);
    }

    /**
     * A new report about the patch the crash points at, with the crash in it. Without the
     * Community patch: GitHub's form, with the details copied first to paste under Logs.
     */
    static void report(Activity activity, Health.Failure crash) {
        try {
            String patch = Crashes.UNKNOWN_PATCH_TITLE.equals(crash.patch) ? null : crash.patch;
            if (!Community.canReport()) {
                copy(activity, details(crash));
                Toast.makeText(activity, Tr.t("Crash details copied. Paste them under Logs."), Toast.LENGTH_LONG).show();
                Community.openNewIssue(activity);
                return;
            }
            SettingsMenu.showBugReport(activity, patch);
        } catch (Throwable t) {
            Log.e(TAG, "Crash report didn't open", t);
        }
    }

    /** What Copy details copies: the report's own filtered text. */
    static String details(Health.Failure crash) {
        List<String> blocks = new ArrayList<>();
        blocks.add(FailureText.details(crash));
        return TextUtils.join("\n\n", blocks);
    }

    private static void copyDetails(Activity activity, Health.Failure crash) {
        copy(activity, details(crash));
        Toast.makeText(activity, Tr.t("Copied"), Toast.LENGTH_SHORT).show();
    }

    private static void copy(Activity activity, String text) {
        try {
            ClipboardManager cm = (ClipboardManager) activity.getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm != null) cm.setPrimaryClip(ClipData.newPlainText("Crash details", text));
        } catch (Throwable t) {
            Log.e(TAG, "Copy failed", t);
        }
    }
}
