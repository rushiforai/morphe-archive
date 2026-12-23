/*
 * Copyright 2026 HushTumblr contributors
 * https://github.com/SysAdminDoc/HushTumblr
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushtumblr.extension.tumblr.ui;

import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.text.Layout;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.Nullable;

import app.hushtumblr.extension.shared.Utils;
import app.hushtumblr.extension.shared.diagnostics.HookStatus;
import app.hushtumblr.extension.tumblr.settings.FamilyNames;
import app.hushtumblr.extension.tumblr.settings.PatchFamily;
import app.hushtumblr.extension.tumblr.settings.Settings;

/**
 * Fix hard-to-read text. Four places where Tumblr's own layout leaves text you can't read.
 *
 * <p><b>Related tags under a trending topic.</b> Explore lists each trending topic with a row of
 * related tags. Tumblr gives every tag in that row a fixed height (23.5 dp) while the tag's text
 * grows with the font size, so at a bigger text size the bottom of the row is cut off.
 * {@link #relatedTagHeight} keeps Tumblr's height as the least a tag gets and lets it grow to fit.
 *
 * <p><b>The search box inside a blog.</b> A blog with a header image gets that image, blurred,
 * behind the search screen's top bar, and the text typed there is always white on a box that's
 * nearly clear. Over a bright header the words disappear. {@link #blogSearchBox} makes the box a
 * shade that stands against the text: dark behind light text, light behind dark.
 *
 * <p><b>The counts under a post.</b> The like, reblog and comment buttons under a post each get a
 * third of the row, and the count beside each icon wraps when it doesn't fit, so at a bigger text
 * size "12,345" or "123.5K" shows its last digits on a second line under the rest. Tumblr draws
 * each count with Compose's {@code Text}, which hands it to {@code BasicText}. The count's own
 * function hands the count to {@link #engagementCount} first, and {@code BasicText} asks
 * {@link #countAutoSize} for that same string: the answer is a Compose auto size, so the count
 * stays on one line and steps down from its own size, no further than a third of it, until it fits.
 * Its digits are never cut off unless even a third of its size can't fit.
 *
 * <p><b>The tabs across the top.</b> The dashboard, Explore and a community each have a row of tabs
 * as tall as an action bar, padding included, while the names in it grow with the font size, so at
 * the biggest sizes they're cut off top and bottom. {@link #tabRow} watches the row as it's laid
 * out and makes it as much taller as its tallest name needs. All three sit in a header that wraps
 * what's in it, so the header grows along.
 *
 * <p>Tumblr's own values stand while the switch is off, HushTumblr is paused, the settings aren't
 * ready or anything throws.
 */
public final class ReadableText {
    /** The steps a failure is reported under. */
    static final String TAG_STEP = "related tag height";
    static final String BOX_STEP = "blog search box";
    static final String COUNT_STEP = "footer count";
    static final String TABS_STEP = "tab row height";

    /** What the diagnostic report counts. Fixed text only. */
    static final String TAG_FITTED = "related tag fitted";
    static final String BOX_SHADED = "blog search box shaded";
    static final String COUNT_FITTED = "footer count kept on one line";
    static final String TABS_FITTED = "tab row made taller";

    /** The most times its own height a row of tabs grows to. Android's biggest text needs less than twice. */
    static final int TALLEST_ROW = 3;

    /** Black and white at 60%, enough behind text of the other shade over any photo. */
    static final int DARK_BOX = 0x99000000;
    static final int LIGHT_BOX = 0x99FFFFFF;

    /**
     * How a Compose TextUnit packs its unit: the type sits above the float's 32 bits, 1 for sp
     * and 2 for em. Only an sp size is a size on its own.
     */
    static final long UNIT_TYPE = 0xFFL << 32;
    static final long SP = 1L << 32;

    /**
     * The least a count shrinks to is its own size divided by this. Divided, not multiplied by a
     * third: 1f / 3f is already rounded, so the product can land a float step above size / 3.
     */
    static final float SMALLEST_DIVISOR = 3f;

    /** How finely the size steps down, in sp: Compose's own default. */
    static final float STEP = 0.25f;

    /**
     * The counts handed to {@link #engagementCount} lately, by identity. A screen shows a few
     * dozen at most, so the oldest go first once there are more. The same string, not an equal
     * one, marks a count: any other text that reads "12" keeps Tumblr's wrapping.
     */
    private static final String[] counts = new String[64];
    private static int nextCount;

    /**
     * How many counts {@link #counts} holds. Every piece of text Compose draws asks, so while none
     * are held (the switch off, or no count drawn yet) the answer comes without taking the lock.
     */
    private static volatile int held;

    /** The method that makes Compose's step-based auto size, found once on the object handed in. */
    @Nullable
    private static volatile java.lang.reflect.Method stepBased;

    private ReadableText() {
    }

    /**
     * Injected where the related tags row gives a tag its height, with the tag and Tumblr's fixed
     * height in pixels. Answers the height to use: Tumblr's, or wrap content with Tumblr's as the
     * least while the switch is on. Never throws.
     */
    public static int relatedTagHeight(@Nullable View tag, int fixed) {
        try {
            if (!(tag instanceof TextView) || fixed <= 0 || !on(PatchFamily.Capability.READABLE_TEXT)) return fixed;
            ((TextView) tag).setMinHeight(fixed);
            HookStatus.counted(FamilyNames.FIX_HARD_TO_READ_TEXT, TAG_FITTED);
            return ViewGroup.LayoutParams.WRAP_CONTENT;
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.FIX_HARD_TO_READ_TEXT, TAG_STEP, failure);
            return fixed;
        }
    }

    /**
     * Injected where a blog's search screen tints the box you type in, with the box's own
     * background, the text color and Tumblr's tint. Answers the tint to use. Tumblr's shape is
     * 20% white under a 20% tint, which nearly vanishes, so while the switch is on the shape is
     * made solid and the tint is a shade that stands against the text. Never throws.
     */
    public static int blogSearchBox(@Nullable Drawable box, int text, int tint) {
        try {
            if (!(box instanceof GradientDrawable) || !on(PatchFamily.Capability.READABLE_TEXT)) return tint;
            ((GradientDrawable) box).setColor(0xFFFFFFFF);
            HookStatus.counted(FamilyNames.FIX_HARD_TO_READ_TEXT, BOX_SHADED);
            return light(text) ? DARK_BOX : LIGHT_BOX;
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.FIX_HARD_TO_READ_TEXT, BOX_STEP, failure);
            return tint;
        }
    }

    /**
     * Injected in the function that draws a count under a post, right before it hands the count to
     * Compose's {@code Text}, with the count as it will be drawn. Remembers that string, so
     * {@link #countAutoSize} knows it when {@code BasicText} asks. Never throws.
     */
    public static void engagementCount(@Nullable String count) {
        try {
            if (count == null || count.isEmpty()) return;
            if (!on(PatchFamily.Capability.READABLE_COUNTS)) {
                // Off now: the counts from before are no use, and holding none lets every text skip the look.
                if (held != 0) forgetCounts();
                return;
            }
            synchronized (counts) {
                counts[nextCount] = count;
                nextCount = (nextCount + 1) % counts.length;
                if (held < counts.length) held++;
            }
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.FIX_HARD_TO_READ_TEXT, COUNT_STEP, failure);
        }
    }

    /**
     * Injected where Compose's {@code BasicText} passes its text on to the version that takes an
     * auto size, with the text, the auto size's companion (which makes the step-based kind) and the
     * size the text's style asks for. Every piece of text drawn with {@code Text} comes through
     * here, so anything that isn't a count {@link #engagementCount} was handed answers null at
     * once, and so does a size that isn't in sp. A count gets an auto size from a third of its size
     * up to its own size, which the caller draws on one line. Null keeps Tumblr's own text. Never
     * throws.
     */
    @Nullable
    public static Object countAutoSize(@Nullable String text, @Nullable Object sizes, long fontSize) {
        if (text == null || held == 0 || !isCount(text)) return null;
        try {
            if (sizes == null || (fontSize & UNIT_TYPE) != SP || !on(PatchFamily.Capability.READABLE_COUNTS)) return null;
            float size = Float.intBitsToFloat((int) fontSize);
            if (!(size > 0f) || Float.isInfinite(size)) return null;
            Object fit = stepBased(sizes).invoke(sizes, sp(size / SMALLEST_DIVISOR), sp(size), sp(STEP));
            if (fit == null) return null;
            HookStatus.counted(FamilyNames.FIX_HARD_TO_READ_TEXT, COUNT_FITTED);
            return fit;
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.FIX_HARD_TO_READ_TEXT, COUNT_STEP, failure);
            return null;
        }
    }

    /** Whether {@code text} is one of the counts handed in lately, the same string and not an equal one. */
    static boolean isCount(String text) {
        synchronized (counts) {
            for (String count : counts) {
                if (count == text) return true;
            }
        }
        return false;
    }

    /** Forgets every count handed in: when the switch reads off, and for tests. */
    static void forgetCounts() {
        synchronized (counts) {
            java.util.Arrays.fill(counts, null);
            nextCount = 0;
            held = 0;
        }
    }

    /** {@code value} in sp, packed the way Compose packs a TextUnit. */
    static long sp(float value) {
        return SP | (Float.floatToRawIntBits(value) & 0xFFFFFFFFL);
    }

    /**
     * The one instance method of {@code sizes}'s class that takes three TextUnits, a min, a max and a
     * step, and answers an auto size: Compose's {@code TextAutoSize.StepBased}. R8 renames it, so
     * it's found by its shape.
     */
    private static java.lang.reflect.Method stepBased(Object sizes) throws NoSuchMethodException {
        java.lang.reflect.Method known = stepBased;
        if (known != null && known.getDeclaringClass() == sizes.getClass()) return known;
        java.lang.reflect.Method found = null;
        for (java.lang.reflect.Method method : sizes.getClass().getDeclaredMethods()) {
            Class<?>[] takes = method.getParameterTypes();
            if (java.lang.reflect.Modifier.isStatic(method.getModifiers()) || takes.length != 3
                    || takes[0] != long.class || takes[1] != long.class || takes[2] != long.class
                    || method.getReturnType().isPrimitive()) continue;
            if (found != null) throw new NoSuchMethodException("two step-based auto size makers in " + sizes.getClass());
            found = method;
        }
        if (found == null) throw new NoSuchMethodException("no step-based auto size maker in " + sizes.getClass());
        found.setAccessible(true);
        stepBased = found;
        return found;
    }

    /** Whether a color reads as light, by the usual weighted sum of its red, green and blue. */
    static boolean light(int color) {
        int red = (color >> 16) & 0xFF;
        int green = (color >> 8) & 0xFF;
        int blue = color & 0xFF;
        return red * 299 + green * 587 + blue * 114 >= 128 * 1000;
    }

    /**
     * Injected where a screen with tabs across the top gets its row of tabs, before it's laid out.
     * With the switch on, every layout of the row checks its names. Never throws.
     */
    public static void tabRow(@Nullable View tabs) {
        try {
            if (!(tabs instanceof ViewGroup) || !on(PatchFamily.Capability.READABLE_TABS)) return;
            ViewGroup.LayoutParams params = tabs.getLayoutParams();
            if (params == null || params.height <= 0) return;
            int most = params.height * TALLEST_ROW;
            tabs.addOnLayoutChangeListener((row, left, top, right, bottom, wasLeft, wasTop, wasRight, wasBottom) ->
                    growRow(row, most));
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.FIX_HARD_TO_READ_TEXT, TABS_STEP, failure);
        }
    }

    /**
     * Makes {@code row} taller by what its tallest name lacks, up to {@code most}. Only while it's as
     * tall as it asked to be, so a row that isn't given the room doesn't ask for more each time, and
     * only inside a parent that wraps it, so nothing under it is covered.
     */
    private static void growRow(View row, int most) {
        try {
            ViewGroup.LayoutParams params = row.getLayoutParams();
            if (params == null || params.height != row.getHeight() || params.height >= most
                    || !(row.getParent() instanceof View)) return;
            ViewGroup.LayoutParams around = ((View) row.getParent()).getLayoutParams();
            if (around == null || around.height != ViewGroup.LayoutParams.WRAP_CONTENT) return;
            int lacking = lacking(row);
            if (lacking <= 0) return;
            params.height = Math.min(params.height + lacking, most);
            // A request made during a layout is dropped, so it waits for this one to end.
            row.post(row::requestLayout);
            HookStatus.counted(FamilyNames.FIX_HARD_TO_READ_TEXT, TABS_FITTED);
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.FIX_HARD_TO_READ_TEXT, TABS_STEP, failure);
        }
    }

    /** How many pixels taller the most cut off text in {@code view} would have to be, 0 or less when none is. */
    private static int lacking(View view) {
        if (view.getVisibility() != View.VISIBLE) return 0;
        if (view instanceof TextView) {
            TextView label = (TextView) view;
            Layout text = label.getLayout();
            if (text == null || label.length() == 0) return 0;
            int lines = Math.min(text.getLineCount(), Math.max(1, label.getMaxLines()));
            return text.getLineTop(lines) + label.getCompoundPaddingTop() + label.getCompoundPaddingBottom() - label.getHeight();
        }
        int most = 0;
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int child = 0; child < group.getChildCount(); child++) most = Math.max(most, lacking(group.getChildAt(child)));
        }
        return most;
    }

    private static boolean on(PatchFamily.Capability capability) {
        if (!Utils.settingsReady() || !capability.installed()) return false;
        HookStatus.invoked(FamilyNames.FIX_HARD_TO_READ_TEXT);
        return Settings.FIX_HARD_TO_READ_TEXT.get();
    }
}
