package app.mapsvoice.extension.maps.byd;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.SpannableString;
import android.text.Spanned;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.ImageView;
import android.widget.TextView;

import java.util.Iterator;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * The place card's rows "Arrive with 20% · 44%" and "Return with 20% · 43%" (owner, 2026-12-27: the battery icon stood before
 * the words). Maps writes their text as a plain String and shows its battery icon in a view of its own at the row's start.
 * {@link HybridBattery#arrivalSentence} puts a battery character beside the percentage; here, once Maps shows that text, the
 * characters become the drawn icons ({@link BatteryGlyph}, {@link FuelIcon}) and Maps' own icon in that row is hidden. A row that
 * gets another text has Maps' icon again. Nothing is looked for until Maps has written such a sentence.
 * <p>
 * With "Return with" turned off in BYD Settings (owner, 2026-12-27), its sentence comes with {@link #HIDDEN} before it: the whole row, text and
 * icon, is taken away. A row that is not found keeps Maps' own sentence (the mark can't be seen).
 */
final class ArrivalRows {
    private static final String TAG = "MapsHybridBattery";
    private static final Pattern LEVEL = Pattern.compile(Pattern.quote(BatteryGlyph.FALLBACK) + "\\s*(\\d+)");
    /** Before a sentence whose row is to be hidden: two word joiners, which show nothing. */
    static final String HIDDEN = "\u2060\u2060";
    private static final Pattern PLACE = Pattern.compile("%(\\d+\\$)?[sd]|%%|\\{[^}]*\\}|\\d+|%");
    /** How long after a sentence was written its row is looked for, how often at most, and for how long at every frame (so that it isn't seen first). */
    private static final long LOOK_MS = 4000, EVERY_MS = 100, AT_ONCE_MS = 500;
    private static final Handler main = new Handler(Looper.getMainLooper());
    /** The rows changed, and the icon hidden in each. */
    private static final Map<TextView, ImageView> rows = new WeakHashMap<>();
    /** The rows taken away, and the views hidden for each. */
    private static final Map<TextView, View[]> hidden = new WeakHashMap<>();
    private static volatile long writtenAt = Long.MIN_VALUE / 2;
    private static long lookedAt;
    private static boolean registered;
    private static volatile View root;
    /** A frame in which a row was just changed isn't drawn: the next one is, as it should be. */
    private static final ViewTreeObserver.OnPreDrawListener follow = () -> !check();

    private ArrivalRows() {
    }

    /** Maps writes one of the sentences now (any thread). */
    static void written() {
        writtenAt = android.os.SystemClock.uptimeMillis();
        main.post(ArrivalRows::check);
    }

    /** Rows can be changed: a screen of Maps is followed. Otherwise the sentence keeps Maps' icon and gets none of ours. */
    static boolean on() {
        return root != null;
    }

    /** Whether [text] is Maps' "Return with 9%", in Maps' language: by the words of its own text for it. */
    static boolean isReturn(String text) {
        View v = root;
        String words = v == null ? null : words(v.getContext(), "CAR_EV_RETURN_WITH_BATTERY_TEXT");
        if (words == null) return text.startsWith("Return with");
        String other = words(v.getContext(), "CAR_EV_ARRIVE_WITH_BATTERY_TEXT");
        return text.contains(words) && (other == null || !text.contains(other) || words.contains(other));
    }

    /** The longest part of Maps' text [name] that isn't the percentage; null without. */
    private static String words(Context context, String name) {
        int id = context.getResources().getIdentifier(name, "string", context.getPackageName());
        if (id == 0) return null;
        String longest = "";
        for (String part : PLACE.split(context.getResources().getText(id).toString())) {
            if (part.trim().length() > longest.length()) longest = part.trim();
        }
        return longest.length() < 2 ? null : longest;
    }

    /** As Maps starts, before its first screen: follows the screen Maps shows. */
    static void start(Context context) {
        Context c = context == null ? null : context.getApplicationContext();
        if (registered || !(c instanceof Application)) return;
        registered = true;
        ((Application) c).registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
            @Override
            public void onActivityResumed(Activity a) {
                watch(a.getWindow().getDecorView());
            }

            @Override
            public void onActivityDestroyed(Activity a) {
                if (root != null && root == a.getWindow().peekDecorView()) watch(null);
            }

            @Override
            public void onActivityCreated(Activity a, Bundle b) {
            }

            @Override
            public void onActivityStarted(Activity a) {
            }

            @Override
            public void onActivityPaused(Activity a) {
            }

            @Override
            public void onActivityStopped(Activity a) {
            }

            @Override
            public void onActivitySaveInstanceState(Activity a, Bundle b) {
            }
        });
    }

    private static void watch(View now) {
        if (root == now) return;
        if (root != null && root.getViewTreeObserver().isAlive()) root.getViewTreeObserver().removeOnPreDrawListener(follow);
        root = now;
        rows.clear();
        hidden.clear();
        if (root != null) root.getViewTreeObserver().addOnPreDrawListener(follow);
    }

    /** Whether a row was changed that hasn't been drawn yet. */
    private static boolean check() {
        try {
            if (root == null) return false;
            for (Iterator<Map.Entry<TextView, View[]>> i = hidden.entrySet().iterator(); i.hasNext(); ) {
                Map.Entry<TextView, View[]> row = i.next();
                boolean stays = away(row.getKey().getText());
                for (View v : row.getValue()) {
                    if (stays && v.getVisibility() == View.VISIBLE) v.setVisibility(View.GONE);      // Maps showed it again
                    else if (!stays) v.setVisibility(View.VISIBLE);
                }
                if (!stays) i.remove();
            }
            long time = android.os.SystemClock.uptimeMillis();
            for (Iterator<Map.Entry<TextView, ImageView>> i = rows.entrySet().iterator(); i.hasNext(); ) {
                Map.Entry<TextView, ImageView> row = i.next();
                CharSequence text = row.getKey().getText();
                ImageView icon = row.getValue();
                if (drawn(text)) {
                    if (icon != null && icon.getVisibility() != View.GONE) icon.setVisibility(View.GONE);   // Maps showed it again
                } else if (marked(text)) {
                    row.getKey().setText(draw(text));   // new numbers in the same row
                } else {
                    if (icon != null) icon.setVisibility(View.VISIBLE);
                    i.remove();
                }
            }
            long since = time - writtenAt;
            if (since > LOOK_MS || since > AT_ONCE_MS && time - lookedAt < EVERY_MS) return false;
            lookedAt = time;
            return look(root, 0);
        } catch (Throwable error) {
            Log.w(TAG, "arrival rows", error);
            return false;
        }
    }

    private static boolean away(CharSequence text) {
        return text != null && text.toString().startsWith(HIDDEN);
    }

    private static boolean marked(CharSequence text) {
        return text != null && text.length() > 0 && text.toString().contains(BatteryGlyph.FALLBACK);
    }

    private static boolean drawn(CharSequence text) {
        return text instanceof Spanned && ((Spanned) text).getSpans(0, text.length(), BatteryGlyph.class).length > 0;
    }

    private static boolean look(View v, int depth) {
        if (depth > 60 || v.getVisibility() != View.VISIBLE) return false;
        if (v instanceof TextView) {
            TextView t = (TextView) v;
            CharSequence text = t.getText();
            if (away(text)) {
                if (t.getWidth() == 0) return false;
                View[] row = row(t);
                hidden.put(t, row);
                for (View part : row) part.setVisibility(View.GONE);
                Log.i(TAG, "\"Return with\" hidden: " + row.length + " view(s), " + row[0].getClass().getSimpleName());
                return true;
            }
            if (rows.containsKey(t) || !marked(text) || drawn(text)) return false;
            if (t.getWidth() == 0) return false;   // not laid out yet: the next look
            ImageView icon = iconBefore(t);
            if (icon != null) {
                rows.put(t, icon);
                t.setText(draw(text));
                icon.setVisibility(View.GONE);
            } else t.setText(draw(text.toString().replace(BatteryGlyph.FALLBACK + " ", "")));   // Maps' icon stays: not two
            Log.i(TAG, "arrival row: \"" + text + "\", Maps' icon " + (icon == null ? "not found" : "hidden"));
            return true;
        }
        boolean changed = false;
        if (v instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) v;
            for (int i = 0; i < group.getChildCount(); i++) changed |= look(group.getChildAt(i), depth + 1);
        }
        return changed;
    }

    /** What to hide for [text]'s row: the largest part of the card that has no other text and is no taller than a row; its icon too when that lies outside. */
    private static View[] row(TextView text) {
        View icon = iconBefore(text), row = text;
        while (row.getParent() instanceof ViewGroup) {
            View up = (View) row.getParent();
            if (up == root || up.getHeight() > text.getHeight() * 3 || otherText(up, text, 0)) break;
            row = up;
        }
        for (View v = icon; v != null; v = v.getParent() instanceof View ? (View) v.getParent() : null) if (v == row) return new View[]{row};
        return icon == null ? new View[]{row} : new View[]{row, icon};
    }

    private static boolean otherText(View v, TextView text, int depth) {
        if (v == text || depth > 12 || v.getVisibility() != View.VISIBLE) return false;
        if (v instanceof TextView) return ((TextView) v).getText().length() > 0;
        if (v instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) v;
            for (int i = 0; i < group.getChildCount(); i++) if (otherText(group.getChildAt(i), text, depth + 1)) return true;
        }
        return false;
    }

    private static CharSequence draw(CharSequence text) {
        SpannableString s = new SpannableString(text);
        String plain = text.toString();
        Matcher m = LEVEL.matcher(plain);
        if (m.find()) {
            s.setSpan(new BatteryGlyph(Integer.parseInt(m.group(1))), m.start(), m.start() + BatteryGlyph.FALLBACK.length(),
                    Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        }
        int fuel = plain.indexOf(FuelIcon.FALLBACK);
        if (fuel >= 0) s.setSpan(new FuelIcon(), fuel, fuel + FuelIcon.FALLBACK.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        return s;
    }

    /** Maps' icon at the start of [text]'s row: the only picture before it in the small part of the card that holds the row. */
    private static ImageView iconBefore(TextView text) {
        int[] at = new int[2];
        text.getLocationInWindow(at);
        int left = at[0], top = at[1], bottom = top + text.getHeight();
        View holder = text;
        for (int up = 0; up < 4 && holder.getParent() instanceof ViewGroup; up++) {
            holder = (View) holder.getParent();
            ImageView[] found = new ImageView[2];
            before(holder, left + text.getPaddingLeft(), top, bottom, text.getHeight() * 2, found, 0);
            if (found[1] != null) return null;   // more than one: not sure which
            if (found[0] != null) return found[0];
        }
        return null;
    }

    private static void before(View v, int left, int top, int bottom, int largest, ImageView[] found, int depth) {
        if (depth > 12 || v.getVisibility() != View.VISIBLE || v.getWidth() == 0) return;
        if (v instanceof ImageView) {
            int[] at = new int[2];
            v.getLocationInWindow(at);
            int middle = at[1] + v.getHeight() / 2;
            if (at[0] + v.getWidth() <= left + 2 && middle > top && middle < bottom && v.getHeight() <= largest
                    && v.getWidth() <= largest && !v.isClickable()) {
                if (found[0] == null) found[0] = (ImageView) v; else found[1] = (ImageView) v;
            }
        } else if (v instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) v;
            for (int i = 0; i < group.getChildCount(); i++) before(group.getChildAt(i), left, top, bottom, largest, found, depth + 1);
        }
    }
}
