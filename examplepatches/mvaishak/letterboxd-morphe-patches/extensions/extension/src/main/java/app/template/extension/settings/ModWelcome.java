package app.template.extension.settings;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.graphics.Typeface;
import android.net.Uri;
import android.text.Spannable;
import android.text.SpannableStringBuilder;
import android.text.style.ClickableSpan;
import android.text.style.ForegroundColorSpan;
import android.text.style.LeadingMarginSpan;
import android.text.style.StyleSpan;
import android.view.View;

/**
 * One-time "what's new" dialog, shown once after each patch. Injected into
 * {@code MainActivity.onResume} (not {@code onCreate}) so it fires after the splash / login flow,
 * and it is only marked seen once the user actually dismisses it.
 *
 * <p>Per release: rewrite {@link #BODY} to cover user-facing changes since the stable baseline, then
 * bump {@link #BUILD}. {@link #FOOTER} and its general releases link
 * are permanent — do not fold release notes into them.
 */
public final class ModWelcome {

    private ModWelcome() {}

    /** Bump every time {@link #BODY} changes so returning users see it once more. */
    private static final int BUILD = 24;
    private static final String KEY = "welcome_build";

    private static final String TITLE = "What's new";

    private static final String RELEASES_URL =
            "https://github.com/mvaishak/letterboxd-morphe-patches/releases";

    // Short bullets, section name on its own line, and a blank line between sections.
    private static final String BODY =
            "## Letterboxd Mods update\n"
            + "\n"
            + "Patches and compatibility\n"
            + "•  Letterboxd Mods now includes list copying, app icons, smoother credits, brighter stars, and optional rating slider haptics. Added support for Letterboxd 3.6.14 and 3.6.15. Fixed opening saved copies after cloning lists.\n"
            + "\n"
            + "Film page editor\n"
            + "•  Preview, show, hide, and reorder sections and detail tabs. Control Where to Watch and External ratings separately.\n"
            + "\n"
            + "IMDb film details\n"
            + "•  Renamed the IMDb patch to IMDb film details. Added Parents Guide with spoiler controls, Technical Specs, and Soundtrack. Search songs through YouTube, YouTube Music, Spotify, or Apple Music.\n"
            + "\n"
            + "Automatic translation\n"
            + "•  Translate supported review and comment lists together, or automatically as you scroll. Choose your language under Mods → Translation.\n"
            + "\n"
            + "Title logos\n"
            + "•  Choose a preferred language for TMDB logos. Filter, preview, save, or clear a custom logo for each film.\n"
            + "\n"
            + "Settings\n"
            + "•  Shortened Morphe patch descriptions. Added switches for brighter stars and rating slider haptics. Improved Back navigation and explanations for disabled settings. Reopen these notes from Help & About → What's new.\n"
            + "\n"
            + "To open Letterboxd Mods, open your Profile tab, then press and hold the settings gear at the top. You can also press and hold the app icon and select Letterboxd Mods.";

    /** Permanent closer — every release. New-to-this-version users still need this. */
    private static final String FOOTER =
            "View all releases (Stable & Dev):\n" + RELEASES_URL;

    private static volatile boolean shown = false;
    private static volatile boolean scheduled = false;

    static void open(Context context) {
        show(context, null);
    }

    private static void show(Context context, Runnable onDismiss) {
        ModDialog.show(context, TITLE, format(context), "Got it", null, null, null, onDismiss);
    }

    /** Injected at the top of {@code MainActivity.onResume} (fires repeatedly — guarded). */
    public static void maybeShow(final Activity activity) {
        try {
            if (shown || scheduled || activity == null) return;
            Prefs.load(activity);
            if (String.valueOf(BUILD).equals(Prefs.getString(KEY, ""))) {
                shown = true;
                return;
            }

            scheduled = true;
            activity.getWindow().getDecorView().postDelayed(new Runnable() {
                @Override
                public void run() {
                    try {
                        if (shown) return;
                        if (activity.isFinishing() || activity.isDestroyed()) {
                            scheduled = false; // a later onResume (real MainActivity) retries
                            return;
                        }
                        shown = true;
                        show(activity, () -> Prefs.putString(KEY, String.valueOf(BUILD)));
                    } catch (Throwable t) {
                        scheduled = false;
                    }
                }
            }, 2200L);
        } catch (Throwable ignored) {
        }
    }

    /**
     * Builds the styled dialog text: a line that has bullets under it becomes a bold white
     * heading; bullet lines get a hanging indent so wrapped text lines up under the first word.
     * Markdown headings are styled too. Ends with the releases footer and tappable URL.
     */
    private static CharSequence format(Context ctx) {
        try {
            float d = ctx.getResources().getDisplayMetrics().density;
            int hang = Math.round(16 * d);

            String[] lines = BODY.split("\n", -1);
            SpannableStringBuilder sb = new SpannableStringBuilder();
            for (int i = 0; i < lines.length; i++) {
                String line = lines[i];
                boolean heading = line.startsWith("## ");
                if (line.startsWith("### ")) {
                    heading = true;
                    line = line.substring(4);
                } else if (heading) {
                    line = line.substring(3);
                }
                if (line.startsWith("- ")) line = "•  " + line.substring(2);
                int start = sb.length();
                sb.append(line);
                if (i < lines.length - 1) sb.append('\n');
                int end = start + line.length();
                if (line.startsWith("•")) {
                    sb.setSpan(new LeadingMarginSpan.Standard(0, hang), start, end,
                            Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
                } else if (heading || (!line.isEmpty() && i + 1 < lines.length && lines[i + 1].startsWith("•"))) {
                    sb.setSpan(new StyleSpan(Typeface.BOLD), start, end, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
                    sb.setSpan(new ForegroundColorSpan(0xFFFFFFFF), start, end, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
                }
            }

            sb.append("\n\n");
            int footerStart = sb.length();
            sb.append("View all releases (Stable & Dev):");
            sb.setSpan(new StyleSpan(Typeface.BOLD), footerStart, sb.length(),
                    Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
            sb.append('\n');
            int linkStart = sb.length();
            sb.append(RELEASES_URL);
            sb.setSpan(new ClickableSpan() {
                @Override public void onClick(View widget) {
                    try {
                        widget.getContext().startActivity(
                                new Intent(Intent.ACTION_VIEW, Uri.parse(RELEASES_URL))
                                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
                    } catch (Throwable ignored) {
                    }
                }
            }, linkStart, sb.length(), Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
            return sb;
        } catch (Throwable t) {
            return BODY + "\n\n" + FOOTER;
        }
    }
}
