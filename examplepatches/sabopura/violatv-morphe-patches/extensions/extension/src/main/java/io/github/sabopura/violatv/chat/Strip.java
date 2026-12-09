package io.github.sabopura.violatv.chat;

import android.content.Context;
import android.content.res.Configuration;
import android.graphics.Bitmap;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.ViewTreeObserver;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Settings;
import io.github.sabopura.violatv.danmaku.Danmaku;
import io.github.sabopura.violatv.danmaku.Images;

/**
 * chat.layers' strip across the top of the live chat: the cheers counted in the last [Layers.WINDOW_MS], the [CHIPS]
 * most counted as "emote ×148" (the most counted with a lilac edge), and how many others "+9". The counts change each
 * second; the chips change places only every [REORDER_MS], so they don't flicker. Once nothing was counted for
 * [Layers.WINDOW_MS], the strip folds away.
 *
 * <p>It is added over the chat's list, in the list's FrameLayout (the list chat.streamer_notes' hook notes), the first
 * time there is something to count. While it shows, the list's top padding grows by its height, so the rows end
 * under it rather than behind it, and the streamer's bar (chat.streamer_notes) moves down under it; both are given
 * back as they were when it folds, or once the switch is off. A strip taken off the screen (the mini player, picture
 * in picture, another screen) and put back counts on again from where it is, or folds. Everything runs on the main
 * thread, where Twitch adds its rows.
 */
final class Strip {
    private static final int FEATURE = Features.CHAT_LAYERS;
    static final int CHIPS = 4;
    static final int HEIGHT_DP = 44;
    static final long TICK_MS = 1_000, REORDER_MS = 3_000;
    /** How many counted cheers are kept: a fast chat brings a few hundred in [Layers.WINDOW_MS]. */
    static final int KEPT = 2_000;
    static final int LIGHT_TEXT = 0xFFEFEFF1, DARK_TEXT = 0xFF0E0E10, LIGHT_BACKGROUND = 0xFFFFFFFF, DARK_BACKGROUND = 0xFF0E0E10;
    /** The edge of the most counted chip: Nocturne's lilac by night, a deeper one by day. */
    static final int NIGHT_EDGE = 0xFFB3A3F7, DAY_EDGE = 0xFF6E56CF;

    /** The counted cheers, oldest first: when, and which (by key). */
    static final ArrayDeque<Object[]> COUNTED = new ArrayDeque<>();
    /** How each key shows: the first cheer of it counted. */
    static final Map<String, LayerRule.Cheer> LOOKS = new HashMap<>();
    /** The chips' keys in their order, and when they were last put in order. */
    static List<String> order = new ArrayList<>();
    static long ordered;

    private Strip() {
    }

    /** What the strip shows: the cheers of its chips with their counts, and how many others. */
    static final class Tally {
        final List<LayerRule.Cheer> cheers = new ArrayList<>();
        final List<Integer> counts = new ArrayList<>();
        int rest;

        boolean empty() {
            return cheers.isEmpty() && rest == 0;
        }
    }

    /** chat.layers counted [cheer] at [now]: a folded strip shows at once; one showing takes it in at its next second. */
    static void count(LayerRule.Cheer cheer, long now) {
        COUNTED.addLast(new Object[] {now, cheer.key});
        if (!LOOKS.containsKey(cheer.key)) LOOKS.put(cheer.key, cheer);
        while (COUNTED.size() > KEPT) COUNTED.pollFirst();
        show(false);
    }

    /** Forgets what was counted (another channel, or off): the strips fold away. */
    static void forget() {
        COUNTED.clear();
        LOOKS.clear();
        order = new ArrayList<>();
        ordered = 0;
        show(true);
    }

    /** The strip's chips at [now]: the counts of the last [Layers.WINDOW_MS], in an order kept for [REORDER_MS]. */
    static Tally tally(long now) {
        while (!COUNTED.isEmpty() && now - (long) COUNTED.peekFirst()[0] > Layers.WINDOW_MS) COUNTED.pollFirst();
        Map<String, Integer> counts = new LinkedHashMap<>();
        for (Object[] counted : COUNTED) counts.merge((String) counted[1], 1, Integer::sum);
        LOOKS.keySet().retainAll(counts.keySet());
        List<String> next = new ArrayList<>();
        if (now - ordered >= REORDER_MS) {
            ordered = now;
        } else {
            for (String key : order) if (counts.containsKey(key)) next.add(key);
        }
        List<String> others = new ArrayList<>(counts.keySet());
        others.removeAll(next);
        // Most counted first; of a tie, the one counted first.
        others.sort((a, b) -> counts.get(b) - counts.get(a));
        for (String key : others) if (next.size() < CHIPS) next.add(key);
        order = next;
        Tally tally = new Tally();
        int shown = 0;
        for (String key : next) {
            tally.cheers.add(LOOKS.get(key));
            tally.counts.add(counts.get(key));
            shown += counts.get(key);
        }
        tally.rest = COUNTED.size() - shown;
        return tally;
    }

    /**
     * Shows the counts on each live chat list on screen, adding its strip the first time there is something to show: on
     * a strip already showing, only when [now] (it shows the counts each second by itself).
     */
    static void show(boolean now) {
        for (View list : new ArrayList<>(StreamerNotes.LISTS.keySet())) {
            if (!(list.getParent() instanceof FrameLayout)) continue;
            FrameLayout frame = (FrameLayout) list.getParent();
            Bar bar = null;
            for (int i = 0; i < frame.getChildCount(); i++) {
                if (frame.getChildAt(i) instanceof Bar) bar = (Bar) frame.getChildAt(i);
            }
            if (bar == null && !COUNTED.isEmpty() && list.isAttachedToWindow()) {
                bar = new Bar(list.getContext(), list);
                frame.addView(bar, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.TOP));
            }
            if (bar != null && (now || !bar.shown)) bar.render(System.currentTimeMillis());
        }
    }

    /** Whether a strip can show over a live chat list on screen now (or be added there), for a cheer to leave the rows. */
    static boolean canShow() {
        for (View list : new ArrayList<>(StreamerNotes.LISTS.keySet())) {
            if (list.getParent() instanceof FrameLayout && list.isAttachedToWindow()) return true;
        }
        return false;
    }

    /** Whether the strip shows now: on, and danmaku not taking the cheers. */
    static boolean showing() {
        return Layers.on() && !Danmaku.flying();
    }

    static void safely(Runnable action) {
        try {
            action.run();
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
    }

    static int dp(Context context, float dp) {
        return Math.round(dp * context.getResources().getDisplayMetrics().density);
    }

    /** The strip over one list: up to [CHIPS] chips and the others' count, in one line. */
    static final class Bar extends LinearLayout {
        final View list;
        final List<LinearLayout> chips = new ArrayList<>();
        final List<ImageView> images = new ArrayList<>();
        final List<TextView> counts = new ArrayList<>();
        final List<Integer> shownCounts = new ArrayList<>();
        final TextView rest;
        /** Whether the strip shows now. */
        boolean shown;
        private final int text, dim, edge, fill, height, corner, stroke;
        /** The list's top padding and clipToPadding Twitch gave it, while the strip overrides them; null while it doesn't. */
        Integer twitchTop;
        int added, placedClear;
        Boolean twitchClip;
        /** The others' count of the tally, and with the counts of the chips that don't fit added (shown). */
        int tallyRest, restCount;
        private String restShown = "";
        private final Runnable tick = () -> safely(() -> render(System.currentTimeMillis()));
        /** Before each frame: folds once off, and keeps the streamer's bar under the strip (it may come at any time). */
        private final ViewTreeObserver.OnPreDrawListener follow = () -> {
            safely(() -> {
                if (shown && !showing()) render(System.currentTimeMillis());
                else if (shown) cards(true);
            });
            return true;
        };

        Bar(Context context, View list) {
            super(context);
            this.list = list;
            boolean dark = (context.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
            text = dark ? LIGHT_TEXT : DARK_TEXT;
            dim = dark ? 0xFFADADB8 : 0xFF53535F;
            edge = dark ? NIGHT_EDGE : DAY_EDGE;
            fill = (text & 0x00FFFFFF) | 0x1A000000;
            height = dp(context, HEIGHT_DP);
            corner = dp(context, 16);
            stroke = dp(context, 1.5f);
            setOrientation(HORIZONTAL);
            setGravity(Gravity.CENTER_VERTICAL);
            setMinimumHeight(height);
            setPadding(dp(context, 8), dp(context, 6), dp(context, 8), dp(context, 6));
            setBackgroundColor(backgroundOf(list, dark ? DARK_BACKGROUND : LIGHT_BACKGROUND));
            setVisibility(GONE);
            for (int i = 0; i < CHIPS; i++) {
                LinearLayout chip = new LinearLayout(context);
                chip.setOrientation(HORIZONTAL);
                chip.setGravity(Gravity.CENTER_VERTICAL);
                chip.setMinimumHeight(dp(context, 32));
                chip.setPadding(dp(context, 10), dp(context, 4), dp(context, 10), dp(context, 4));
                ImageView image = new ImageView(context);
                image.setScaleType(ImageView.ScaleType.FIT_CENTER);
                LayoutParams imageSize = new LayoutParams(dp(context, 22), dp(context, 22));
                imageSize.setMarginEnd(dp(context, 5));
                chip.addView(image, imageSize);
                images.add(image);
                // The chip is read as one: its words and count, as its description says.
                image.setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
                TextView count = label(context, 14);
                count.setTypeface(Typeface.DEFAULT_BOLD);
                count.setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
                chip.addView(count, new LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
                counts.add(count);
                LayoutParams place = new LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                place.setMarginEnd(dp(context, 6));
                addView(chip, place);
                chips.add(chip);
            }
            rest = label(context, 13);
            rest.setTextColor(dim);
            rest.setPadding(dp(context, 2), 0, 0, 0);
            addView(rest, new LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        }

        /** Shows the tally at [now], or folds away when there is none (or the switch is off). */
        void render(long now) {
            removeCallbacks(tick);
            Tally tally = showing() ? tally(now) : new Tally();
            shown = !tally.empty();
            setVisibility(shown ? VISIBLE : GONE);
            place(shown);
            if (!shown) return;
            boolean pictures = !Settings.enabled(Features.CHAT_EMOTES_AS_TEXT);
            shownCounts.clear();
            for (int i = 0; i < CHIPS; i++) {
                LinearLayout chip = chips.get(i);
                if (i >= tally.cheers.size()) {
                    chip.setVisibility(GONE);
                    continue;
                }
                LayerRule.Cheer cheer = tally.cheers.get(i);
                int count = tally.counts.get(i);
                shownCounts.add(count);
                ImageView image = images.get(i);
                Bitmap picture = pictures && cheer.image != null ? Images.get(cheer.image, FEATURE) : null;
                image.setImageBitmap(picture);
                image.setVisibility(picture == null ? GONE : VISIBLE);
                counts.get(i).setText((picture == null ? cheer.label + " " : "") + "×" + count);
                chip.setContentDescription(cheer.label + " " + count);
                GradientDrawable shape = new GradientDrawable();
                shape.setColor(fill);
                shape.setCornerRadius(corner);
                if (i == 0) shape.setStroke(stroke, edge);
                chip.setBackground(shape);
                chip.setVisibility(VISIBLE);
            }
            tallyRest = restCount = tally.rest;
            showRest();
            postDelayed(tick, TICK_MS);
        }

        private void showRest() {
            String shown = restCount > 0 ? String.format(Locale.ROOT, "+%d", restCount) : "";
            if (shown.equals(restShown)) return;
            restShown = shown;
            rest.setText(shown);
            rest.setContentDescription(restCount <= 0 ? null : Translate.japanese() ? "ほかに " + restCount : restCount + " more");
        }

        /** Makes room for the strip at the top of the list and moves the streamer's bar under it ([shown]), or gives both back. */
        void place(boolean shown) {
            int clear = shown ? topClearance() : 0;
            int own = Math.max(height, getHeight());
            int cover = clear + own;
            if (placedClear != clear) {
                placedClear = clear;
                setTranslationY(clear);
            }
            if (shown && (twitchTop == null || list.getPaddingTop() != twitchTop + cover)) {
                // First, or Twitch set the padding again (or top clearance changed) meanwhile: the strip adds to Twitch's.
                int current = list.getPaddingTop();
                if (twitchTop == null || current != twitchTop + added) twitchTop = current;
                added = cover;
                list.setPadding(list.getPaddingLeft(), twitchTop + cover, list.getPaddingRight(), list.getPaddingBottom());
            } else if (!shown && twitchTop != null) {
                if (list.getPaddingTop() == twitchTop + added) {
                    list.setPadding(list.getPaddingLeft(), twitchTop, list.getPaddingRight(), list.getPaddingBottom());
                }
                twitchTop = null;
                added = 0;
            }
            clip(shown);
            cards(shown);
        }

        /** Clips the chat list to its top padding while the strip shows, so rows don't peek out from behind it. */
        void clip(boolean shown) {
            if (!(list instanceof ViewGroup)) return;
            ViewGroup group = (ViewGroup) list;
            if (shown && twitchClip == null) {
                twitchClip = group.getClipToPadding();
                if (!twitchClip) group.setClipToPadding(true);
            } else if (!shown && twitchClip != null) {
                if (!twitchClip) group.setClipToPadding(false);
                twitchClip = null;
            }
        }

        /** Height of any visible overlay sibling (pinned chat / highlights) covering the top of the chat container. */
        int topClearance() {
            ViewParent frame = getParent();
            ViewParent wrap = frame instanceof View ? frame.getParent() : null;
            ViewParent main = wrap instanceof View ? wrap.getParent() : null;
            if (!(main instanceof FrameLayout)) return 0;
            FrameLayout container = (FrameLayout) main;
            int clear = 0;
            for (int i = 0; i < container.getChildCount(); i++) {
                View child = container.getChildAt(i);
                if (child == wrap || child.getVisibility() != VISIBLE) continue;
                int bottom = child.getBottom();
                if (bottom > clear && child.getTop() < height) clear = bottom;
            }
            return clear;
        }

        /** Moves the streamer's bar (chat.streamer_notes) under the strip ([shown]), or gives its place back. */
        void cards(boolean shown) {
            if (!(getParent() instanceof ViewGroup)) return;
            int clear = shown ? topClearance() : 0;
            if (shown && clear != placedClear) place(true);
            ViewGroup frame = (ViewGroup) getParent();
            float under = shown ? clear + Math.max(height, getHeight()) : 0;
            for (int i = 0; i < frame.getChildCount(); i++) {
                View child = frame.getChildAt(i);
                if (child instanceof StreamerNotes.Bar.Card && child.getTranslationY() != under) child.setTranslationY(under);
            }
        }

        /** Chips that don't fit in the line leave it, and their counts go to the others'; with no width given, all stay. */
        @Override
        protected void onMeasure(int widthSpec, int heightSpec) {
            if (MeasureSpec.getMode(widthSpec) != MeasureSpec.UNSPECIFIED) fit(MeasureSpec.getSize(widthSpec) - getPaddingLeft() - getPaddingRight());
            super.onMeasure(widthSpec, heightSpec);
        }

        /**
         * Fits the chips of the tally in [room], from all of them each time: a strip grown wider (turned, a Fold
         * opened) takes back the ones a narrower one left out.
         */
        void fit(int room) {
            restCount = tallyRest;
            for (int i = 0; i < shownCounts.size(); i++) visible(chips.get(i), true);
            for (int last = shownCounts.size() - 1; last > 0 && wanted() > room; last--) {
                visible(chips.get(last), false);
                restCount += shownCounts.get(last);
            }
            showRest();
        }

        private static void visible(View view, boolean visible) {
            int wanted = visible ? VISIBLE : GONE;
            if (view.getVisibility() != wanted) view.setVisibility(wanted);
        }

        /** Takes the touches on it, so they don't reach the rows under it (as a plain view, not read as a button). */
        @Override
        public boolean onTouchEvent(MotionEvent event) {
            return true;
        }

        /**
         * The width the shown parts want in all: each measured as wide as it likes (the line would give the last ones
         * only what is left, so their own measures can't tell they don't fit).
         */
        private int wanted() {
            int free = MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED);
            int used = 0;
            for (int i = 0; i < getChildCount(); i++) {
                View child = getChildAt(i);
                if (child.getVisibility() == GONE) continue;
                child.measure(free, free);
                used += child.getMeasuredWidth();
                if (child.getLayoutParams() instanceof MarginLayoutParams) {
                    MarginLayoutParams margins = (MarginLayoutParams) child.getLayoutParams();
                    used += margins.leftMargin + margins.rightMargin;
                }
            }
            return used;
        }

        /** Put (back) on the screen: follows each frame, and counts on (or folds) at once. */
        @Override
        protected void onAttachedToWindow() {
            super.onAttachedToWindow();
            safely(() -> {
                getViewTreeObserver().addOnPreDrawListener(follow);
                if (shown) post(tick);
            });
        }

        @Override
        protected void onDetachedFromWindow() {
            safely(() -> {
                getViewTreeObserver().removeOnPreDrawListener(follow);
                removeCallbacks(tick);
            });
            super.onDetachedFromWindow();
        }

        private TextView label(Context context, int sp) {
            TextView label = new TextView(context);
            label.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
            label.setTextColor(text);
            label.setSingleLine(true);
            return label;
        }

        /** The colour behind [view]: the first plain colour of it or of the views it is in, or [otherwise]. */
        static int backgroundOf(View view, int otherwise) {
            Object at = view;
            for (int depth = 0; depth < 16 && at instanceof View; depth++) {
                Drawable background = ((View) at).getBackground();
                if (background instanceof ColorDrawable && (((ColorDrawable) background).getColor() >>> 24) == 0xFF) {
                    return ((ColorDrawable) background).getColor();
                }
                ViewParent parent = ((View) at).getParent();
                at = parent;
            }
            return otherwise;
        }
    }
}
