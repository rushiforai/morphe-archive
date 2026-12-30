package app.southstar21.extension.instagram.look;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.content.ContextWrapper;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.widget.TextView;
import android.widget.ViewAnimator;

import java.lang.ref.WeakReference;
import java.util.Calendar;
import java.util.WeakHashMap;
import app.southstar21.extension.instagram.Health;
import app.southstar21.extension.shared.settings.Tr;

/**
 * Look's Home header: a greeting or your own text in the place of the Instagram logo. It uses
 * the header's own title text view (the one "For you" is shown in), so it is styled like it and
 * Liquid Glass's white title treats it the same.
 *
 * Instagram's title switcher shows either the logo (A05) or a label with a chevron (A06), and its
 * scroll and feed code flips between the two. When Instagram asks for the logo on Home's main
 * bar, the switcher keeps (or gets) the greeting and the logo call returns right away, so nothing
 * flips back and forth. Some accounts start on a label instead of the logo ("For you", the
 * default feed's): the first label the bar shows is taken as that one, and it gets the greeting
 * too, keeping its chevron to switch feeds. Any other label ("Following", "Favorites") is left as
 * Instagram shows it. A label staged behind the greeting (A04, run after the logo's animation)
 * gets the greeting written back.
 */
public final class HomeHeader {
    /** Where it records that it stopped working. */
    private static final Health.Feature FEATURE = Health.feature("Look", "Home header");

    private HomeHeader() {
    }

    private static volatile boolean failed;
    private static boolean ready;
    private static boolean on;
    private static boolean registered;
    private static int idTitle;
    private static int idChevron;
    /** The main bar's switcher, and whether it shows the greeting in place of the logo. */
    private static WeakReference<ViewAnimator> header = new WeakReference<>(null);
    private static boolean greeting;
    /** The first label the main bar showed: the default feed's. */
    private static String defaultLabel;
    /** What the greeting was last shown with: the switcher's child and the chevron. */
    private static int shownChild = -1;
    private static boolean shownChevron;
    /** Which switchers sit in Home's main bar, so the parents are walked once per switcher. */
    private static final WeakHashMap<View, Boolean> MAIN = new WeakHashMap<>();

    private static boolean on() {
        if (!ready) {
            ready = true;
            try {
                on = LookEngine.supported() && LookPatch.SETTINGS.isActive()
                        && LookSettings.header() != LookSettings.HEADER_LOGO;
            } catch (Throwable t) {
                stop(t);
            }
        }
        return on && !failed;
    }

    private static void stop(Throwable t) {
        Health.report(FEATURE, t);
        failed = true;
    }

    /**
     * Hook: start of the switcher's logo call (A05). True when Home's main bar shows the greeting
     * instead, and the call is to return without doing anything.
     *
     * @param chevron whether Instagram would show its chevron next to the logo
     */
    public static boolean onLogo(View switcher, boolean chevron) {
        if (!on()) return false;
        try {
            // Instagram's scroll code asks for the logo on every scroll event near the top: nothing to do.
            if (greeting && switcher == header.get() && chevron == shownChevron
                    && ((ViewAnimator) switcher).getDisplayedChild() == shownChild) {
                return true;
            }
            if (!(switcher instanceof ViewAnimator) || !inMainFeedBar(switcher)) return false;
            ViewAnimator animator = (ViewAnimator) switcher;
            if (!show(animator, chevron)) return false;
            if (header.get() != animator) header = new WeakReference<>(animator);
            greeting = true;
            register(animator);
            return true;
        } catch (Throwable t) {
            stop(t);
            return false;
        }
    }

    /**
     * Hook: start of the switcher's label call (A06). The default feed's label gets the greeting
     * (at the end of the call, {@link #onLabelShown}); any other is Instagram's.
     */
    public static void onLabel(View switcher, String label) {
        if (!on()) return;
        try {
            if (!(switcher instanceof ViewAnimator) || !inMainFeedBar(switcher)) return;
            if (header.get() != switcher) header = new WeakReference<>((ViewAnimator) switcher);
            if (defaultLabel == null && label != null) defaultLabel = label;
            greeting = label != null && label.equals(defaultLabel);
        } catch (Throwable t) {
            stop(t);
        }
    }

    /** Hook: end of the switcher's label call (A06), [chevron] as Instagram shows it. */
    public static void onLabelShown(View switcher, boolean chevron) {
        if (!on() || !greeting) return;
        try {
            if (switcher != header.get()) return;
            ViewAnimator animator = (ViewAnimator) switcher;
            if (!show(animator, chevron)) {
                greeting = false;
                return;
            }
            register(animator);
        } catch (Throwable t) {
            stop(t);
        }
    }

    /**
     * Hook: end of the switcher's staged label (A04), which writes into the title text view. While
     * the greeting stands in for the logo, the greeting is put back.
     */
    public static void onStagedLabel(View switcher) {
        if (!on() || !greeting) return;
        try {
            ViewAnimator animator = header.get();
            if (animator == null || switcher != animator) return;
            View title = animator.findViewById(idTitle);
            if (title instanceof TextView) setText((TextView) title, text());
        } catch (Throwable t) {
            stop(t);
        }
    }

    private static boolean inMainFeedBar(View view) {
        Boolean known = MAIN.get(view);
        if (known != null) return known;
        ViewParent p = view.getParent();
        // Not in its bar yet: look again next time.
        if (p == null) return false;
        boolean main = false;
        for (int i = 0; i < 4 && p != null; i++, p = p.getParent()) {
            if (p.getClass().getSimpleName().equals("MainFeedActionBar")) {
                main = true;
                break;
            }
        }
        MAIN.put(view, main);
        return main;
    }

    /** Puts the greeting into the title text view and shows it. False if there is nothing to show. */
    private static boolean show(ViewAnimator animator, boolean chevron) {
        String text = text();
        // An empty text keeps Instagram's logo.
        if (text.isEmpty()) return false;
        if (idTitle == 0) {
            String pkg = animator.getContext().getPackageName();
            idTitle = animator.getResources().getIdentifier("title_text", "id", pkg);
            idChevron = animator.getResources().getIdentifier("title_chevron", "id", pkg);
            if (idTitle == 0) throw new IllegalStateException("no title_text id");
        }
        View title = animator.findViewById(idTitle);
        if (!(title instanceof TextView)) return false;
        int child = indexOfChild(animator, title);
        if (child < 0) return false;
        setText((TextView) title, text);
        View arrow = idChevron == 0 ? null : animator.findViewById(idChevron);
        int visibility = chevron ? View.VISIBLE : View.GONE;
        if (arrow != null && arrow.getVisibility() != visibility) arrow.setVisibility(visibility);
        if (animator.getDisplayedChild() != child) animator.setDisplayedChild(child);
        shownChild = child;
        shownChevron = chevron;
        return true;
    }

    private static void setText(TextView view, String text) {
        if (text.isEmpty() || text.contentEquals(view.getText())) return;
        view.setText(text);
        view.setSingleLine(true);
        view.setEllipsize(TextUtils.TruncateAt.END);
    }

    private static String text() {
        int mode = LookSettings.header();
        return mode == LookSettings.HEADER_GREETING ? Tr.t(greetingText())
                : mode == LookSettings.HEADER_TEXT ? LookSettings.HEADER_CUSTOM.get().trim() : "";
    }

    /** When an activity comes back to the front, the time of day may have changed. */
    private static void register(View view) {
        if (registered) return;
        registered = true;
        Application app = (Application) view.getContext().getApplicationContext();
        app.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
            @Override
            public void onActivityResumed(Activity activity) {
                if (failed || !greeting) return;
                try {
                    ViewAnimator h = header.get();
                    if (h == null || !h.isAttachedToWindow() || activityOf(h.getContext()) != activity) return;
                    View title = h.findViewById(idTitle);
                    if (title instanceof TextView) setText((TextView) title, text());
                } catch (Throwable t) {
                    stop(t);
                }
            }

            @Override
            public void onActivityCreated(Activity activity, Bundle savedInstanceState) {
            }

            @Override
            public void onActivityStarted(Activity activity) {
            }

            @Override
            public void onActivityPaused(Activity activity) {
            }

            @Override
            public void onActivityStopped(Activity activity) {
            }

            @Override
            public void onActivitySaveInstanceState(Activity activity, Bundle outState) {
            }

            @Override
            public void onActivityDestroyed(Activity activity) {
            }
        });
    }

    private static Activity activityOf(Context c) {
        while (c instanceof ContextWrapper) {
            if (c instanceof Activity) return (Activity) c;
            c = ((ContextWrapper) c).getBaseContext();
        }
        return null;
    }

    /** Which child of {@code parent} holds {@code view}, or -1. */
    private static int indexOfChild(ViewGroup parent, View view) {
        View v = view;
        while (v != null) {
            ViewParent p = v.getParent();
            if (p == parent) return parent.indexOfChild(v);
            v = p instanceof View ? (View) p : null;
        }
        return -1;
    }

    /** The greeting for the time of day; the studio's preview shows the same. */
    static String greetingText() {
        int hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
        return hour >= 5 && hour < 12 ? "Good morning" : hour >= 12 && hour < 18 ? "Good afternoon"
                : "Good evening";
    }
}
