package io.github.sabopura.violatv.appearance;

import android.app.Activity;
import android.app.Application;
import android.content.res.Resources;
import android.graphics.Typeface;
import android.text.Editable;
import android.text.Layout;
import android.text.Spanned;
import android.text.TextPaint;
import android.text.TextWatcher;
import android.text.method.TransformationMethod;
import android.text.style.MetricAffectingSpan;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Chronometer;
import android.widget.TextView;

import java.lang.ref.WeakReference;
import java.util.Map;
import java.util.Objects;
import java.util.WeakHashMap;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.layout.ScreenWatch;

/**
 * Part of Nocturne: Twitch's texts that Twitch sized for Roobert keep their letters in Inter, which is a little wider
 * (a single-line text of a width fixed for Roobert ran into an ellipsis: "2:52:…", the player's time live, 2026-11-30).
 * gates/inter_fit.py reads the layouts of the Twitch versions ViolaTV supports and writes InterFitTable: the views (by
 * id) that cut one of Twitch's own texts in Inter, and what fixes each one's width. Profile links share their row's
 * width and are measured as a group. Both checks apply only while
 * their text is in one of Nocturne's Inters (Nocturne.FONTS), after each layout (ScreenWatch) and as their text changes
 * (a Chronometer's tick, else a text watcher: a fixed width lays nothing out again for a new text). The room is read
 * from what fixes the width, never from the width given, so a view as wide as its text doesn't feed its spacing back.
 *
 * The spacing is worked out from the text's form, each digit at its script's widest ("4:44:44" for any time from
 * 1:00:00 to 9:59:59), so it changes only when the form does: the least number of STEPs closer than Twitch's (at most
 * MOST_STEPS) that fits the form, as Android measures a line. A form that needs more keeps Twitch's spacing and is cut
 * as Twitch draws it (inter-fit-left-cut.txt lists them), as is right-to-left text and text Android won't space
 * (InterFitTable.UNSPACED). Twitch's spacing comes back when a view no longer qualifies and when Nocturne stops.
 */
public final class NocturneFit {
    private static final int FEATURE = Features.INTERFACE_NOCTURNE;
    /** The closeness goes in these steps (ems), at most MOST_STEPS closer than Twitch's spacing. */
    static final float STEP = 0.0025f;
    static final int MOST_STEPS = 26;
    /** What tells the fonts apart: its width at PROBE_SIZE differs between Inter, Roobert and Roboto. */
    static final String PROBE = "Hamburgefontsiv 0123456789";
    static final float PROBE_SIZE = 100f;
    /** Each table view met, with what its spacing was worked out from. */
    private static final Map<TextView, Fit> FITS = new WeakHashMap<>();
    /** Each view whose text is heard, with its listener. */
    private static final Map<TextView, Heard> HEARD = new WeakHashMap<>();
    /** Whether each typeface met is one of Nocturne's Inters. */
    private static final Map<Typeface, Boolean> INTER = new WeakHashMap<>();
    /** The Inters' widths of PROBE, once read. */
    private static float[] inters;
    /** The table's view ids in this app, in the table's order (0 for a name it lacks; null before the first look). */
    private static int[] ids;
    private static int socialLinks;
    private static int overlay, messageBar, navigation;

    private NocturneFit() {
    }

    /** From Nocturne's start, once its type is laid over the app: looks at each screen after its layouts. */
    static void start(Application app) {
        ScreenWatch.add(app, NocturneFit::look);
    }

    /** A screen was laid out: each table view on it gets the spacing that fits its text. */
    static void look(Activity activity, View decor) {
        try {
            if (!Nocturne.laid()) {
                giveBack();
                return;
            }
            if (ids == null) {
                Resources resources = decor.getResources();
                String owner = resources.getResourcePackageName(activity.getApplicationInfo().icon);
                int[] found = new int[InterFitTable.VIEWS.length / 2];
                for (int i = 0; i < found.length; i++) found[i] = resources.getIdentifier(InterFitTable.VIEWS[2 * i], "id", owner);
                socialLinks = resources.getIdentifier("social_media_link_container", "id", owner);
                overlay = resources.getIdentifier("player_overlay_container", "id", owner);
                messageBar = resources.getIdentifier("chat_message_input_view_container", "id", owner);
                navigation = resources.getIdentifier("viewer_landing_bottom_navigation", "id", owner);
                ids = found;
            }
            walk(decor);
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
            try {
                giveBack();
            } catch (Throwable alsoFailed) {
                // Nocturne is stopped already; Twitch's screen goes on.
            }
        }
    }

    /** Match the table's text views and the profile's link container by id before measuring. */
    static void walk(View view) {
        if (view.getVisibility() == View.GONE) return;
        if (view instanceof TextView) {
            int id = view.getId();
            for (int i = 0; i < ids.length; i++) {
                if (ids[i] != 0 && ids[i] == id) fit((TextView) view, InterFitTable.VIEWS[2 * i + 1]);
            }
        } else if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            if (overlay != 0 && group.getId() == overlay) PlayerStyle.finish(group, true);
            if (messageBar != 0 && group.getId() == messageBar) PlayerStyle.finish(group, false);
            if (navigation != 0 && group.getId() == navigation) TabIndicator.style(group);
            if (socialLinks != 0 && group.getId() == socialLinks) fitLinks(group);
            for (int i = 0; i < group.getChildCount(); i++) walk(group.getChildAt(i));
        }
    }

    // Twitch measures the profile's links in order. Earlier labels get their full width,
    // leaving only "r…" for the last one. Keep Twitch's icons, margins and click handlers.
    // Never use a label's assigned width to calculate its share.
    private static void fitLinks(ViewGroup row) {
        int count = row.getChildCount();
        if (count < 2 || row.getWidth() <= 0) return;
        int room = row.getWidth() - row.getPaddingLeft() - row.getPaddingRight();
        TextView[] labels = new TextView[count];
        for (int i = 0; i < count; i++) {
            View link = row.getChildAt(i);
            if (!(link instanceof ViewGroup) || !(link.getLayoutParams() instanceof ViewGroup.MarginLayoutParams)) return;
            ViewGroup item = (ViewGroup) link;
            if (item.getChildCount() != 2 || !(item.getChildAt(1) instanceof TextView)) return;
            TextView label = (TextView) item.getChildAt(1);
            ViewGroup.MarginLayoutParams margins = (ViewGroup.MarginLayoutParams) link.getLayoutParams();
            room -= margins.leftMargin + margins.rightMargin + label.getLeft() + item.getPaddingRight()
                    + label.getCompoundPaddingLeft() + label.getCompoundPaddingRight();
            labels[i] = label;
        }
        String[] forms = new String[count];
        float[] original = new float[count];
        boolean cached = true;
        for (int i = 0; i < count; i++) {
            TextView label = labels[i];
            if (!qualifies(label)) return;
            forms[i] = form(label);
            if (forms[i] == null) return;
            Fit prior = FITS.get(label);
            float now = label.getLetterSpacing();
            if (prior != null && prior.set != now) prior = null;
            original[i] = prior == null ? now : prior.twitch;
            if (prior == null || prior.room != room || prior.size != label.getTextSize()
                    || prior.type != label.getPaint().getTypeface() || !forms[i].equals(prior.form)) cached = false;
        }
        if (cached) return;
        // Find the least tightening that fits, rounding each view up to a whole pixel.
        int low = 0, high = MOST_STEPS + 1;
        while (low < high) {
            int steps = (low + high) / 2;
            int needed = 0;
            for (int i = 0; i < count; i++) {
                needed += (int) Math.ceil(width(labels[i].getPaint(), forms[i], original[i] - steps * STEP));
            }
            if (needed <= room) high = steps;
            else low = steps + 1;
        }
        float tighten = low <= MOST_STEPS ? low * STEP : 0f;
        for (int i = 0; i < count; i++) {
            TextView label = labels[i];
            float wanted = original[i] - tighten;
            FITS.put(label, new Fit(original[i], wanted, room, label.getTextSize(), label.getPaint().getTypeface(), forms[i]));
            if (label.getLetterSpacing() != wanted) label.setLetterSpacing(wanted);
        }
    }

    /** Sets [text]'s spacing to what fits its text's form in Inter in the room its [kind] of width gives. */
    static void fit(TextView text, String kind) {
        Fit fit = FITS.get(text);
        float now = text.getLetterSpacing();
        // Twitch set a spacing of its own since: that one is Twitch's now.
        if (fit != null && fit.set != now) fit = null;
        float twitch = fit == null ? now : fit.twitch;
        int room = qualifies(text) ? room(text, kind) : -1;
        String form = room > 0 ? form(text) : null;
        Typeface type = text.getPaint().getTypeface();
        float size = text.getTextSize();
        if (fit != null && fit.room == room && fit.size == size && fit.type == type && Objects.equals(fit.form, form)) return;
        float wanted = form == null ? twitch : spacing(text.getPaint(), form, room, twitch);
        FITS.put(text, new Fit(twitch, wanted, room, size, type, form));
        if (room > 0) hear(text, kind);
        if (wanted != now) text.setLetterSpacing(wanted);
    }

    /**
     * Whether [text] (one of Twitch's: ViolaTV's own views never take the ids of Twitch's layouts) is in Nocturne's
     * Inter and laid out left to right on one line: at most one line, or a height that holds no second.
     */
    static boolean qualifies(TextView text) {
        if (text.getLayoutDirection() == View.LAYOUT_DIRECTION_RTL) return false;
        ViewGroup.LayoutParams place = text.getLayoutParams();
        boolean one = text.getMaxLines() == 1 || (place != null && place.height > 0 && place.height < 2 * text.getLineHeight());
        return one && inter(text);
    }

    /**
     * The width for [text]'s letters as Twitch's layout fixed it, in pixels, by [kind] (InterFitTable): its ems times
     * its line height, its most, or its width; less its own padding and drawables. -1 when the view's width is no
     * longer fixed that way (Twitch or a feature changed it).
     */
    static int room(TextView text, String kind) {
        int whole = -1;
        switch (kind) {
            case "ems":
                if (text.getMaxEms() > 0) whole = text.getMaxEms() * text.getLineHeight();
                break;
            case "maxWidth":
                if (text.getMaxWidth() > 0 && text.getMaxWidth() < Integer.MAX_VALUE) whole = text.getMaxWidth();
                break;
            case "width":
                ViewGroup.LayoutParams place = text.getLayoutParams();
                if (place != null && place.width > 0) whole = place.width;
                break;
            default:
                break;
        }
        return whole < 0 ? -1 : whole - text.getCompoundPaddingLeft() - text.getCompoundPaddingRight();
    }

    /**
     * [text]'s text as its layout draws it with each digit at its script's widest (its form), or null where spacing
     * must not move its letters (InterFitTable.UNSPACED) or a span changes how it measures.
     */
    static String form(TextView text) {
        CharSequence shown = shown(text);
        if (shown instanceof Spanned && ((Spanned) shown).getSpans(0, shown.length(), MetricAffectingSpan.class).length > 0) return null;
        return spaceable(shown) ? widestDigits(shown.toString(), text.getPaint()) : null;
    }

    /**
     * The spacing that fits [form] in [room] with [paint], from Twitch's [twitch]: Twitch's where it fits as it is,
     * else the least number of STEPs closer that fits it, else (more than MOST_STEPS) Twitch's.
     */
    static float spacing(TextPaint paint, String form, int room, float twitch) {
        float at = width(paint, form, twitch);
        if (at <= room) return twitch;
        float most = width(paint, form, twitch - MOST_STEPS * STEP);
        if (most > room) return twitch;
        // Width falls in a straight line with the spacing: start where the line says, then step until it fits.
        int steps = Math.max(1, (int) Math.ceil((at - room) / (at - most) * MOST_STEPS) - 1);
        while (steps < MOST_STEPS && width(paint, form, twitch - steps * STEP) > room) steps++;
        return twitch - steps * STEP;
    }

    /** [text]'s width in [paint] at [spacing], as a layout measures one line. */
    static float width(TextPaint paint, String text, float spacing) {
        TextPaint spaced = new TextPaint(paint);
        spaced.setLetterSpacing(spacing);
        return Layout.getDesiredWidth(text, spaced);
    }

    /** [text]'s text as its layout draws it (in capitals where Twitch asked for them). */
    static CharSequence shown(TextView text) {
        CharSequence own = text.getText();
        if (own == null) return "";
        TransformationMethod method = text.getTransformationMethod();
        CharSequence shown = method == null ? own : method.getTransformation(own, text);
        return shown == null ? "" : shown;
    }

    /** Whether letter spacing may move [text]'s letters: no right-to-left letter, none in InterFitTable.UNSPACED. */
    static boolean spaceable(CharSequence text) {
        for (int i = 0; i < text.length(); ) {
            int point = Character.codePointAt(text, i);
            i += Character.charCount(point);
            byte direction = Character.getDirectionality(point);
            if (direction == Character.DIRECTIONALITY_RIGHT_TO_LEFT || direction == Character.DIRECTIONALITY_RIGHT_TO_LEFT_ARABIC) return false;
            for (int range = 0; range < InterFitTable.UNSPACED.length; range += 2) {
                if (point >= InterFitTable.UNSPACED[range] && point <= InterFitTable.UNSPACED[range + 1]) return false;
            }
        }
        return true;
    }

    /** Whether [text]'s type is one of the Inters Nocturne lays over Roobert, told by the width of PROBE. */
    static boolean inter(TextView text) {
        Typeface type = text.getPaint().getTypeface();
        if (type == null) return false;
        Boolean known = INTER.get(type);
        if (known != null) return known;
        if (inters == null) {
            Resources resources = text.getResources();
            String owner = resources.getResourcePackageName(text.getId());
            float[] widths = new float[Nocturne.FONTS.length];
            for (int i = 0; i < widths.length; i++) {
                int id = resources.getIdentifier(Nocturne.FONTS[i][1], "font", owner);
                widths[i] = id == 0 ? -1 : probe(resources.getFont(id));
            }
            inters = widths;
        }
        float width = probe(type);
        boolean inter = false;
        for (float each : inters) inter |= each > 0 && Math.abs(each - width) < 0.01f;
        INTER.put(type, inter);
        return inter;
    }

    static float probe(Typeface type) {
        TextPaint paint = new TextPaint();
        paint.setTypeface(type);
        paint.setTextSize(PROBE_SIZE);
        return paint.measureText(PROBE);
    }

    /** Hears [text]'s text change, unless Twitch hears its Chronometer's ticks itself (then it is fitted at layouts). */
    static void hear(TextView text, String kind) {
        if (HEARD.containsKey(text)) return;
        if (text instanceof Chronometer && ((Chronometer) text).getOnChronometerTickListener() != null) return;
        Heard heard = new Heard(text, kind);
        if (text instanceof Chronometer) ((Chronometer) text).setOnChronometerTickListener(heard);
        else text.addTextChangedListener(heard);
        HEARD.put(text, heard);
    }

    /** Gives each text fitted Twitch's spacing back, unless Twitch set another since, and hears none any more. */
    static void giveBack() {
        for (Map.Entry<TextView, Heard> each : HEARD.entrySet()) {
            TextView text = each.getKey();
            if (!(text instanceof Chronometer)) text.removeTextChangedListener(each.getValue());
            else if (((Chronometer) text).getOnChronometerTickListener() == each.getValue()) ((Chronometer) text).setOnChronometerTickListener(null);
        }
        HEARD.clear();
        for (Map.Entry<TextView, Fit> each : FITS.entrySet()) {
            Fit fit = each.getValue();
            if (fit.set != fit.twitch && each.getKey().getLetterSpacing() == fit.set) each.getKey().setLetterSpacing(fit.twitch);
        }
        FITS.clear();
    }

    /**
     * [text]'s paint as Twitch spaced it, where NocturneFit may have set its letters closer: what to measure a text
     * with that its room no longer holds (the time live with the stream's rhythm after it).
     */
    public static TextPaint twitchPaint(TextView text) {
        Fit fit = FITS.get(text);
        if (fit == null || fit.set == fit.twitch || fit.set != text.getLetterSpacing()) return text.getPaint();
        TextPaint paint = new TextPaint(text.getPaint());
        paint.setLetterSpacing(fit.twitch);
        return paint;
    }

    /** [text] with each digit as the widest digit of its script in [paint]: a number's width as it counts on. */
    public static String widestDigits(String text, TextPaint paint) {
        StringBuilder out = new StringBuilder(text.length());
        char zero = 0;
        char most = 0;
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            int value = Character.isDigit(c) ? Character.digit(c, 10) : -1;
            if (value < 0) {
                out.append(c);
                continue;
            }
            if (c - value != zero) {
                zero = (char) (c - value);
                most = widest(zero, paint);
            }
            out.append(most);
        }
        return out.toString();
    }

    /** The first of the widest of the ten digits from [zero] in [paint]. */
    static char widest(char zero, TextPaint paint) {
        char most = zero;
        float width = -1;
        for (char digit = zero; digit < zero + 10; digit++) {
            float each = paint.measureText(String.valueOf(digit));
            if (each > width) {
                width = each;
                most = digit;
            }
        }
        return most;
    }

    /**
     * Hears a table view's text change, and fits it again (it holds the view weakly: HEARD's value). A Chronometer's
     * tick comes before its new text where Twitch sets another stream's start (setBase): the fit is looked at again
     * once the tick is done.
     */
    static final class Heard implements TextWatcher, Chronometer.OnChronometerTickListener, Runnable {
        private final WeakReference<TextView> text;
        private final String kind;

        Heard(TextView text, String kind) {
            this.text = new WeakReference<>(text);
            this.kind = kind;
        }

        @Override
        public void beforeTextChanged(CharSequence was, int start, int count, int after) {
        }

        @Override
        public void onTextChanged(CharSequence now, int start, int before, int count) {
        }

        @Override
        public void afterTextChanged(Editable now) {
            run();
        }

        @Override
        public void onChronometerTick(Chronometer chronometer) {
            run();
            chronometer.post(this);
        }

        @Override
        public void run() {
            try {
                TextView view = text.get();
                if (view == null) return;
                if (!Nocturne.laid()) {
                    giveBack();
                    return;
                }
                fit(view, kind);
            } catch (Throwable error) {
                Guard.failed(FEATURE, error);
                try {
                    giveBack();
                } catch (Throwable alsoFailed) {
                    // Nocturne is stopped already; Twitch's text goes on.
                }
            }
        }
    }

    /** What one view's spacing was worked out from, and what it was set to. */
    static final class Fit {
        final float twitch;
        final float set;
        final int room;
        final float size;
        final Typeface type;
        /** The text's form it was worked out from (null: Twitch's spacing, its text left as it is). */
        final String form;

        Fit(float twitch, float set, int room, float size, Typeface type, String form) {
            this.twitch = twitch;
            this.set = set;
            this.room = room;
            this.size = size;
            this.type = type;
            this.form = form;
        }
    }
}
