package io.github.sabopura.violatv.chat;

import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.style.ImageSpan;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.TextView;

import java.lang.ref.WeakReference;
import java.util.Arrays;
import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.OnWindow;
import io.github.sabopura.violatv.core.Patched;
import io.github.sabopura.violatv.core.Settings;

/**
 * Feature E2. Twitch's chat has no size for its text and no spacing between lines, and gives its text
 * its look again each time it shows a message in a row. While the switch is on, just before the chat
 * list draws, each row's text that Twitch has given its own size again is sized and spaced as chosen,
 * each row gets the chosen room above and below it (most messages take one line, where a line spacing
 * alone would change nothing), and every other row is tinted over the background Twitch gives it (RowPaint).
 * Feature chat.image_size, a switch of its own so that either keeps working when Twitch changes the other's
 * place: Twitch loads each emote and badge at the size of its size class (an enum: Emote, Badge, ...), in chat
 * messages and elsewhere (channel points, the hype train) alike, so the images the chat line builder puts in a
 * message are noted and only theirs is scaled as chosen for their class, the room the line keeps for an image
 * and the picture drawn in it alike; third-party emotes (feature E1) follow the emote size. A GIF someone sends in
 * chat is such an image too (class Gif, or AnimatedGif while Twitch's own "Animated GIFs" setting is on), and can
 * only be made smaller: Twitch's chat settings already stop GIFs or hide them, apart from animated emotes.
 */
public final class ChatLook {
    private static final int FEATURE = Features.CHAT_LOOK;
    private static final int IMAGES = Features.CHAT_IMAGE_SIZE;
    /** A chat message's image that has not been sized here (or was left at Twitch's size). */
    private static final float[] UNSIZED = new float[0];
    /**
     * Twitch's images of chat messages, as the line builder made them, each with how it was last sized here: the
     * scale and the room in pixels, or UNSIZED. Lines are built off the main thread and loaded on it.
     */
    static final Map<Object, float[]> CHAT_IMAGES = Collections.synchronizedMap(new WeakHashMap<>());
    /** The picture Twitch just fitted, and its bounds, until it fits the image the picture is for (main thread). */
    private static WeakReference<Drawable> fitted = new WeakReference<>(null);
    private static int[] fittedSize = new int[0];
    /** What this app was patched with, read once. */
    static volatile Patched patched;

    private ChatLook() {
    }

    /**
     * Hook (ReplaceResult where the chat's list view takes its RecyclerView): follows the list while it is on screen
     * (a list closed with its stream is let go: QA 1.1.0, Q13b).
     */
    public static View list(View list) {
        try {
            if (list instanceof ViewGroup && on()) OnWindow.preDraw(list, new Look((ViewGroup) list), error -> Guard.failed(FEATURE, error));
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
        return list;
    }

    /**
     * Hook (ReplaceCalls of SpannableStringBuilder.append where the chat line builder puts a line's badges and a
     * message's parts together): notes the images in [part] as a chat message's, the only ones whose size changes.
     */
    public static SpannableStringBuilder append(SpannableStringBuilder line, CharSequence part) {
        try {
            if (part instanceof Spanned && !Guard.failed(IMAGES)) {
                Spanned spanned = (Spanned) part;
                for (ImageSpan span : spanned.getSpans(0, spanned.length(), ImageSpan.class)) {
                    Drawable image = span.getDrawable();
                    if (image != null && !CHAT_IMAGES.containsKey(image)) CHAT_IMAGES.put(image, UNSIZED);
                }
            }
        } catch (Throwable error) {
            Guard.failed(IMAGES, error);
        }
        return line.append(part);
    }

    /** Notes [image] as a chat message's so chat.image_size sizes it as chosen too. */
    static void noteImage(Object image) {
        if (image != null && !CHAT_IMAGES.containsKey(image)) CHAT_IMAGES.put(image, UNSIZED);
    }

    /**
     * Hook (ReplaceReturn of Twitch's size of a chat image, with the image): the [size] in pixels Twitch loads
     * an emote or a badge of a chat message at, scaled as chosen for its size class. Images elsewhere (channel
     * points, the hype train, ...) keep Twitch's size.
     */
    public static int imageSize(int size, Object image) {
        try {
            if (!CHAT_IMAGES.containsKey(image)) return size;
            float scale = imagesOn() ? imageScale(String.valueOf(kindOf(image))) : 1f;
            int sized = Math.round(size * scale);
            CHAT_IMAGES.put(image, scale == 1f ? UNSIZED : new float[] {scale, sized});
            return sized;
        } catch (Throwable error) {
            Guard.failed(IMAGES, error);
        }
        return size;
    }

    /**
     * Hook (ReplaceCalls of Drawable.setBounds where Twitch fits a loaded picture into a chat image's room: first
     * the picture, then the image). Twitch never draws a picture larger than its own size, while the line keeps the
     * room the image took; a picture smaller than a room sized here would leave the room's rest empty, so both are
     * drawn as large as the room, up to the chosen size times Twitch's.
     */
    public static void fit(Drawable drawable, int left, int top, int right, int bottom) {
        int width = right;
        int height = bottom;
        Drawable picture = null;
        try {
            float[] sized = CHAT_IMAGES.get(drawable);
            if (sized == null) {
                fitted = new WeakReference<>(drawable);
                fittedSize = new int[] {left, top, right, bottom};
            } else {
                Drawable last = fitted.get();
                if (last != null && Arrays.equals(fittedSize, new int[] {left, top, right, bottom})) picture = last;
                fitted = new WeakReference<>(null);
                float grow = sized == UNSIZED ? 1f : Math.min(sized[0], sized[1] / Math.max(1, Math.max(right - left, bottom - top)));
                if (grow > 1f) {
                    width = left + Math.round((right - left) * grow);
                    height = top + Math.round((bottom - top) * grow);
                }
            }
        } catch (Throwable error) {
            Guard.failed(IMAGES, error);
            width = right;
            height = bottom;
            picture = null;
        }
        if (width != right || height != bottom) {
            try {
                drawable.setBounds(left, top, width, height);
                if (picture != null) picture.setBounds(left, top, width, height);
                return;
            } catch (Throwable error) {
                // A drawable that refuses the larger bounds is drawn at Twitch's.
                Guard.failed(IMAGES, error);
            }
        }
        drawable.setBounds(left, top, right, bottom);
    }

    /** How much larger than Twitch's an image of size class [kind] is drawn: emotes, badges and GIFs as chosen, others as they are. */
    static float imageScale(String kind) {
        switch (kind) {
            case "Emote":
            case "GigantifiedEmote":
                return sizeScale(Settings.choice(Features.CHOICE_CHAT_IMAGE_SIZE_EMOTE));
            case "Badge":
                return sizeScale(Settings.choice(Features.CHOICE_CHAT_IMAGE_SIZE_BADGE));
            case "Gif":
            case "AnimatedGif":
                return gifScale(Settings.choice(Features.CHOICE_CHAT_IMAGE_SIZE_GIF));
            default:
                return 1f;
        }
    }

    /** How large a GIF of a chat message is drawn, against Twitch's (128 dp tall upright, 72 dp sideways), for the chosen size. */
    static float gifScale(String size) {
        switch (size) {
            case "small": return 0.6f;
            case "smaller": return 0.4f;
            default: return 1f;
        }
    }

    /** How much larger than Twitch's an emote is drawn now: as chosen while its switch is on, else as it is. */
    public static float emoteScale() {
        return imagesOn() ? sizeScale(Settings.choice(Features.CHOICE_CHAT_IMAGE_SIZE_EMOTE)) : 1f;
    }

    /** Whether the patch put feature chat.image_size in (read from the ledger once). */
    static boolean imagesApplied() {
        Patched known = patched;
        if (known == null) patched = known = Patched.read();
        return known.applied(IMAGES);
    }

    /** How much larger than Twitch's an emote or a badge is, for the chosen size. */
    static float sizeScale(String size) {
        switch (size) {
            case "small": return 0.8f;
            case "large": return 1.3f;
            case "larger": return 1.6f;
            default: return 1f;
        }
    }

    static boolean on() {
        return Settings.enabled(FEATURE) && !Guard.failed(FEATURE);
    }

    static boolean imagesOn() {
        return Settings.enabled(IMAGES) && !Guard.failed(IMAGES) && imagesApplied();
    }

    /** How much larger than Twitch's the text is, for the chosen size. */
    static float scale(String size) {
        switch (size) {
            case "small": return 0.85f;
            case "large": return 1.15f;
            case "larger": return 1.3f;
            default: return 1f;
        }
    }

    /** The line spacing, as a multiple of the text's height, for the chosen spacing. */
    static float spacing(String spacing) {
        switch (spacing) {
            case "roomy": return 1.2f;
            case "roomier": return 1.4f;
            default: return 1f;
        }
    }

    /** The room added above and below a row, in pixels, for a [spacing] and text [textSize] pixels high. */
    static int gap(float spacing, float textSize) {
        return Math.round((spacing - 1f) * textSize);
    }

    /** The tint for every other row: light on dark text's background, dark on light. */
    static int tint(int textColor) {
        return luminance(textColor) > 0.5 ? 0x14FFFFFF : 0x0E000000;
    }

    static double luminance(int color) {
        return (0.299 * ((color >> 16) & 0xFF) + 0.587 * ((color >> 8) & 0xFF) + 0.114 * (color & 0xFF)) / 255;
    }

    /** Keeps one chat list's visible rows as chosen, before each frame it draws, with zero steady-frame allocations. */
    static final class Look implements ViewTreeObserver.OnPreDrawListener {
        private static final WeakReference<TextView> NO_TEXT = new WeakReference<>(null);
        private final ViewGroup list;
        /** Cached primary TextView for each visible row ViewHolder root so steady frames avoid recursive tree walks. */
        private final Map<View, WeakReference<TextView>> texts = new WeakHashMap<>();
        /** For each text: the size Twitch gave it, and the size this gave it (updated in place). */
        private final Map<TextView, float[]> sized = new WeakHashMap<>();
        /** For each row: [twitchTop, twitchBottom, wantedTop, wantedBottom] (updated in place). */
        private final Map<View, int[]> padded = new WeakHashMap<>();
        /** For each row: [oddFlag, shade] so RowPaint is called only when stripe parity, shade, or background changes. */
        private final Map<View, int[]> painted = new WeakHashMap<>();
        /** Last observed background Drawable per row so RowPaint is called again when Twitch replaces the background. */
        private final Map<View, Drawable> backgrounds = new WeakHashMap<>();

        Look(ViewGroup list) {
            this.list = list;
        }

        @Override
        public boolean onPreDraw() {
            try {
                if (!on()) return true;
                float scale = scale(Settings.choice(Features.CHOICE_CHAT_LOOK_TEXT_SIZE));
                float spacing = spacing(Settings.choice(Features.CHOICE_CHAT_LOOK_SPACING));
                boolean rows = "tinted".equals(Settings.choice(Features.CHOICE_CHAT_LOOK_ROWS));
                for (int i = 0, count = list.getChildCount(); i < count; i++) {
                    View row = list.getChildAt(i);
                    TextView text = textOf(row);
                    if (text != null) size(text, scale, spacing);
                    space(row, text == null ? 0 : gap(spacing, text.getTextSize()));
                    paint(row, rows && positionOf(row) % 2 == 1, text);
                }
            } catch (Throwable error) {
                Guard.failed(FEATURE, error);
            }
            return true;
        }

        /** Returns the cached TextView of [row], walking [row]'s view subtree only once when first seen. */
        private TextView textOf(View row) {
            WeakReference<TextView> cached = texts.get(row);
            if (cached != null) return cached.get();
            TextView found = findText(row);
            texts.put(row, found == null ? NO_TEXT : new WeakReference<>(found));
            return found;
        }

        private static TextView findText(View view) {
            if (view instanceof TextView) return (TextView) view;
            TextView last = null;
            if (view instanceof ViewGroup) {
                ViewGroup group = (ViewGroup) view;
                for (int i = 0, count = group.getChildCount(); i < count; i++) {
                    TextView found = findText(group.getChildAt(i));
                    if (found != null) last = found;
                }
            }
            return last;
        }

        /** Sizes and spaces [text] as chosen, mutating only when Twitch reset or choices changed. */
        private void size(TextView text, float scale, float spacing) {
            float now = text.getTextSize();
            float[] was = sized.get(text);
            float twitch = was != null && was[1] == now ? was[0] : now;
            float wanted = twitch * scale;
            if (wanted != now) text.setTextSize(TypedValue.COMPLEX_UNIT_PX, wanted);
            if (was == null) {
                sized.put(text, new float[] {twitch, wanted});
            } else {
                was[0] = twitch;
                was[1] = wanted;
            }
            if (text.getLineSpacingMultiplier() != spacing) text.setLineSpacing(text.getLineSpacingExtra(), spacing);
        }

        /** Gives [row] [gap] more room above and below than Twitch gave it, again after Twitch pads it again. */
        private void space(View row, int gap) {
            int top = row.getPaddingTop();
            int bottom = row.getPaddingBottom();
            int[] was = padded.get(row);
            boolean ours = was != null && was[2] == top && was[3] == bottom;
            int twitchTop = ours ? was[0] : top;
            int twitchBottom = ours ? was[1] : bottom;
            int wantedTop = twitchTop + gap;
            int wantedBottom = twitchBottom + gap;
            if (wantedTop != top || wantedBottom != bottom) {
                row.setPadding(row.getPaddingLeft(), wantedTop, row.getPaddingRight(), wantedBottom);
            }
            if (was == null) {
                padded.put(row, new int[] {twitchTop, twitchBottom, wantedTop, wantedBottom});
            } else {
                was[0] = twitchTop;
                was[1] = twitchBottom;
                was[2] = wantedTop;
                was[3] = wantedBottom;
            }
        }

        /** Stripes [row] when [odd], in a shade that suits its text, skipping RowPaint when nothing changed. */
        private void paint(View row, boolean odd, TextView text) {
            int shade = tint(text == null ? Color.WHITE : text.getCurrentTextColor());
            int oddFlag = odd ? 1 : 0;
            Drawable bg = row.getBackground();
            int[] was = painted.get(row);
            if (was == null || was[0] != oddFlag || was[1] != shade || backgrounds.get(row) != bg) {
                RowPaint.stripe(row, odd, shade);
                if (was == null) {
                    painted.put(row, new int[] {oddFlag, shade});
                } else {
                    was[0] = oddFlag;
                    was[1] = shade;
                }
                backgrounds.put(row, row.getBackground());
            }
        }
    }

    /** A bridge: the patch fills this with RecyclerView's place of a row in its list (-1 when none). */
    static int positionOf(View row) {
        return -1;
    }

    /** A bridge: the patch fills this with a read of a chat image's size class (an enum: Emote, Badge, ...). */
    static Object kindOf(Object image) {
        return null;
    }
}
