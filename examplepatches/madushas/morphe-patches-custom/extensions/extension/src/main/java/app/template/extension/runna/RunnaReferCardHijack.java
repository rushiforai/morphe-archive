package app.template.extension.runna;

import android.app.Activity;
import android.content.Intent;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.widget.TextView;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

/**
 * Low-level hijack of Runna's "Refer a friend" upsell card on the profile page.
 *
 * <p>The card is a real React Native view (a clickable view group holding a
 * title, a subtitle and an icon), so it can be re-labelled and re-targeted
 * natively — no overlay, no second widget:
 *
 * <ul>
 *   <li>the title and subtitle text views get the Morphe wording;</li>
 *   <li>the referral icon is hidden and the text block slides onto its edge;</li>
 *   <li>the accessibility label follows the new wording;</li>
 *   <li>React Native's pointer events are switched off for the card, so the JS
 *       press handler never runs and the referral route is never entered;</li>
 *   <li>a native touch listener turns a tap on the card into the Morphe
 *       settings screen, while scrolls that start on the card keep working;</li>
 *   <li>an OnClickListener keeps the card reachable for accessibility
 *       services, which activate a view through performClick().</li>
 * </ul>
 *
 * <p>Every step is idempotent and fails open: if the card's structure changes,
 * the card is left exactly as it was.
 */
final class RunnaReferCardHijack {

    private static final String TAG = "MorpheRunna";

    /** The card instance we are currently hijacking. */
    private static ViewGroup card;
    /** Whether the touch listener is already installed on the current card. */
    private static boolean touchInstalled;
    /** Whether React Native's pointer events could be switched off. */
    private static boolean pointerEventsBlocked;
    /** The card instance the diagnostic was last written for. */
    private static ViewGroup loggedCard;

    private static float downX;
    private static float downY;
    private static long downAt;

    private RunnaReferCardHijack() {
    }

    /**
     * Applies (or re-applies) the hijack to the given card.
     *
     * @return true when the card was hijacked; false leaves the card untouched.
     */
    static boolean apply(ViewGroup target, Activity activity) {
        if (target == null || activity == null) {
            return false;
        }
        try {
            if (target != card) {
                card = target;
                touchInstalled = false;
                pointerEventsBlocked = false;
                loggedCard = null;
            }

            TextView title = findTitle(target);
            TextView subtitle = findSubtitle(target);
            if (title == null || subtitle == null) {
                // The card's structure changed: leave it stock rather than
                // half-labelling it.
                return false;
            }

            if (!RunnaReferCardLogic.TITLE.contentEquals(title.getText())) {
                title.setText(RunnaReferCardLogic.TITLE);
            }
            if (!RunnaReferCardLogic.SUBTITLE.contentEquals(subtitle.getText())) {
                subtitle.setText(RunnaReferCardLogic.SUBTITLE);
            }

            // React Native leaves the card's own content description null (the
            // label accessibility services see is composed from the child
            // texts), so it has to be set explicitly — and read defensively.
            CharSequence description = target.getContentDescription();
            String label = RunnaReferCardLogic.TITLE + ", " + RunnaReferCardLogic.SUBTITLE;
            if (description == null || !label.contentEquals(description)) {
                target.setContentDescription(label);
            }

            pointerEventsBlocked = setPointerEventsNone(target);
            installTouch(target, activity);
            installClick(target, activity);
            boolean iconHidden = relayoutAroundIcon(target, title, subtitle);
            if (loggedCard != target) {
                loggedCard = target;
                android.util.Log.w(TAG, "refer card hijacked: card=" + target.getClass().getName()
                        + " pointerEvents=" + (pointerEventsBlocked ? "NONE" : "n/a")
                        + " icon=" + (iconHidden ? "hidden" : "not found")
                        + " title=" + title.getClass().getSimpleName()
                        + " subtitle=" + subtitle.getClass().getSimpleName());
            }
            return true;
        } catch (Throwable failure) {
            android.util.Log.w(TAG, "refer card hijack failed", failure);
            return false;
        }
    }

    /** The card's title text view, or null. */
    private static TextView findTitle(ViewGroup target) {
        return findText(target, true);
    }

    /** The card's subtitle text view, or null. */
    private static TextView findSubtitle(ViewGroup target) {
        return findText(target, false);
    }

    private static TextView findText(ViewGroup target, boolean title) {
        TextView found = null;
        for (int i = 0; i < target.getChildCount() && found == null; i++) {
            View child = target.getChildAt(i);
            if (child instanceof TextView) {
                CharSequence text = ((TextView) child).getText();
                if (title ? RunnaReferCardLogic.isTitle(text) : RunnaReferCardLogic.isSubtitle(text)) {
                    found = (TextView) child;
                }
            } else if (child instanceof ViewGroup) {
                found = findText((ViewGroup) child, title);
            }
        }
        return found;
    }

    /**
     * The nearest clickable ancestor of a text view — the RN pressable that
     * wraps the card content.
     */
    static ViewGroup clickableAncestor(View view) {
        View current = view;
        while (current != null) {
            View parent = current.getParent() instanceof View ? (View) current.getParent() : null;
            if (parent == null) {
                return null;
            }
            if (parent instanceof ViewGroup && parent.isClickable()) {
                return (ViewGroup) parent;
            }
            current = parent;
        }
        return null;
    }

    /**
     * Switches React Native's pointer events off for the card, so the JS press
     * handler never runs. The method name and the enum constant names survive
     * React Native's own obfuscation, so no build-time dependency is needed.
     */
    private static boolean setPointerEventsNone(View target) {
        try {
            for (Method method : target.getClass().getMethods()) {
                if (!"setPointerEvents".equals(method.getName())) {
                    continue;
                }
                Class<?>[] parameters = method.getParameterTypes();
                if (parameters.length != 1 || !parameters[0].isEnum()) {
                    continue;
                }
                for (Object constant : parameters[0].getEnumConstants()) {
                    if ("NONE".equals(((Enum<?>) constant).name())) {
                        method.invoke(target, constant);
                        return true;
                    }
                }
            }
        } catch (Throwable failure) {
            android.util.Log.w(TAG, "pointer events not blocked", failure);
        }
        return false;
    }

    /**
     * Installs the native tap handler.
     *
     * <p>The listener consumes the gesture from the DOWN event on, so React
     * Native's JavaScript press handler never sees it and the referral route
     * cannot open. Scrolling still works: the page's scroll view intercepts a
     * drag before the card sees it, and the card then receives a cancel.
     */
    private static void installTouch(final ViewGroup target, final Activity activity) {
        if (touchInstalled) {
            return;
        }
        touchInstalled = true;
        final int slop = ViewConfiguration.get(activity).getScaledTouchSlop();
        target.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View view, MotionEvent event) {
                switch (event.getActionMasked()) {
                    case MotionEvent.ACTION_DOWN:
                        downX = event.getRawX();
                        downY = event.getRawY();
                        downAt = event.getEventTime();
                        return true;
                    case MotionEvent.ACTION_UP: {
                        float dx = event.getRawX() - downX;
                        float dy = event.getRawY() - downY;
                        long duration = event.getEventTime() - downAt;
                        if (RunnaReferCardLogic.isTap(dx, dy, duration, slop)) {
                            open(activity);
                        }
                        return true;
                    }
                    case MotionEvent.ACTION_CANCEL:
                    case MotionEvent.ACTION_MOVE:
                    default:
                        return true;
                }
            }
        });
    }

    /** Keeps the card reachable for accessibility services. */
    private static void installClick(final ViewGroup target, final Activity activity) {
        target.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                open(activity);
            }
        });
    }

    private static void open(Activity activity) {
        try {
            activity.startActivity(new Intent(activity, RunnaSettingsActivity.class));
        } catch (Throwable ignored) {
        }
    }

    /**
     * Hides the referral icon and slides the text block onto its edge, so the
     * card reads as a single item instead of an indented gap.
     *
     * <p>The translations are absolute, so React Native re-renders that reset
     * them are corrected again on the next pass instead of drifting.
     *
     * @return true when the icon was found and hidden.
     */
    private static boolean relayoutAroundIcon(ViewGroup target, TextView title, TextView subtitle) {
        View icon = findLeadingIcon(target);
        if (icon == null) {
            return false;
        }
        if (icon.getVisibility() != View.GONE) {
            icon.setVisibility(View.GONE);
        }

        int[] iconLocation = new int[2];
        icon.getLocationOnScreen(iconLocation);
        int[] titleLocation = new int[2];
        title.getLocationOnScreen(titleLocation);
        int[] subtitleLocation = new int[2];
        subtitle.getLocationOnScreen(subtitleLocation);

        float titleLayout = titleLocation[0] - title.getTranslationX();
        float subtitleLayout = subtitleLocation[0] - subtitle.getTranslationX();
        float iconLeft = iconLocation[0];
        // The subtitle keeps its offset relative to the title.
        float subtitleTarget = iconLeft + (subtitleLayout - titleLayout);

        title.setTranslationX(RunnaReferCardLogic.translationFor(iconLeft, titleLayout));
        subtitle.setTranslationX(RunnaReferCardLogic.translationFor(subtitleTarget, subtitleLayout));
        return true;
    }

    /**
     * The icon at the left edge of the card — the referral gift. React Native
     * renders SVG artwork through a view whose class name still carries
     * "Svg"; image based artwork is accepted as a fallback.
     */
    private static View findLeadingIcon(ViewGroup card) {
        int[] cardLocation = new int[2];
        card.getLocationOnScreen(cardLocation);
        int cardWidth = card.getWidth();
        int cardHeight = card.getHeight();

        List<View> candidates = new ArrayList<>();
        collectIcons(card, candidates);

        View best = null;
        int bestLeft = Integer.MAX_VALUE;
        for (View candidate : candidates) {
            int[] location = new int[2];
            candidate.getLocationOnScreen(location);
            boolean inLeadingArea = cardWidth <= 0
                    || location[0] - cardLocation[0] <= cardWidth / 3;
            boolean smallEnough = cardHeight <= 0
                    || candidate.getHeight() <= cardHeight * 2 / 3;
            if (inLeadingArea && smallEnough && location[0] < bestLeft) {
                best = candidate;
                bestLeft = location[0];
            }
        }
        return best;
    }

    private static void collectIcons(ViewGroup group, List<View> out) {
        for (int i = 0; i < group.getChildCount(); i++) {
            View child = group.getChildAt(i);
            // React Native renders SVG artwork in a view group of its own, so
            // the icon has to be taken before recursing into it.
            if (isIcon(child)) {
                out.add(child);
            } else if (child instanceof ViewGroup) {
                collectIcons((ViewGroup) child, out);
            }
        }
    }

    private static boolean isIcon(View view) {
        String name = view.getClass().getName();
        return name.contains("Svg") || name.contains("Image");
    }
}
