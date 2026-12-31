package io.github.sabopura.violatv.appearance;

import android.app.Application;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.graphics.text.LineBreakConfig;
import android.graphics.text.LineBreaker;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.InputType;
import android.text.Layout;
import android.text.NoCopySpan;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.StaticLayout;
import android.text.TextPaint;
import android.text.method.PasswordTransformationMethod;
import android.text.method.TransformationMethod;
import android.text.style.MetricAffectingSpan;
import android.text.style.RelativeSizeSpan;
import android.text.style.ReplacementSpan;
import android.text.style.ScaleXSpan;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.widget.EditText;
import android.widget.TextView;

import java.text.BreakIterator;
import java.util.Locale;
import java.util.Map;
import java.util.WeakHashMap;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.OnWindow;
import io.github.sabopura.violatv.core.Settings;
import io.github.sabopura.violatv.layout.ScreenWatch;

/** Applies a user's fonts to display text. Inputs, links and embedded artwork remain Twitch's. */
public final class CustomFonts {
    private static final int FEATURE = Features.INTERFACE_CUSTOM_FONTS;
    private static final ScreenWatch.Look LOOK = (activity, decor) -> look(activity, decor);
    private static final Map<TextView, Original> CHANGED = new WeakHashMap<>();
    private static final int FLEXIBLE = -1;
    private static final int MEASURED = 0;
    private static boolean requested;

    private CustomFonts() {
    }

    public static void start(Application app) {
        ScreenWatch.add(app, LOOK);
        if (on()) load(app);
    }

    private static boolean on() {
        return Settings.enabled(FEATURE) && !Guard.failed(FEATURE);
    }

    private static void load(Context context) {
        if (requested) return;
        requested = true;
        Context app = context.getApplicationContext();
        new Thread(() -> {
            try {
                FontFiles.load(app);
                new Handler(Looper.getMainLooper()).post(CustomFonts::refresh);
            } catch (Throwable error) {
                Guard.failed(FEATURE, error);
            }
        }, "ViolaTV fonts").start();
    }

    /** Called on the main thread after a switch or either file changes. */
    public static void refresh() {
        ScreenWatch.refresh(LOOK);
    }

    /** Settings and ViolaTV dialogs have separate view trees outside ScreenWatch. */
    public static void watch(View root) {
        if (root == null) return;
        try {
            OnWindow.layout(root, v -> look(v.getContext(), v), error -> Guard.failed(FEATURE, error));
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
    }

    static void look(Context context, View decor) {
        try {
            if (on()) {
                load(context);
                Typeface text = FontFiles.get(false);
                Typeface emoji = FontFiles.get(true);
                if (text != null || emoji != null) {
                    walk(decor, text, emoji);
                    return;
                }
            }
            restore();
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
            restore();
        }
    }

    static boolean feed(View pager) {
        try {
            if (!on()) return false;
            Typeface text = FontFiles.get(false), emoji = FontFiles.get(true);
            if (text == null && emoji == null) return false;
            walk(pager, text, emoji, true);
            return true;
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
            return false;
        }
    }

    static void walk(View view, Typeface text, Typeface emoji) {
        walk(view, text, emoji, false);
    }

    private static void walk(View view, Typeface text, Typeface emoji, boolean fixed) {
        if (view.getVisibility() == View.GONE) return;
        if (view instanceof TextView) {
            TextView label = (TextView) view;
            if (label instanceof EditText || label.getKeyListener() != null
                    || label.getTransformationMethod() instanceof PasswordTransformationMethod || password(label.getInputType())) {
                Original was = CHANGED.remove(label);
                if (was != null) was.restore(label);
                return;
            }
            Original was = CHANGED.get(label);
            if (was == null) {
                was = new Original();
                CHANGED.put(label, was);
            }
            was.apply(label, text, emoji, fixed ? MEASURED : widthLimit(label));
        } else if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            boolean measured = fixed || group.getClass().getName().equals("com.facebook.react.runtime.ReactSurfaceView");
            if (measured && "home-tabs-pager".equals(group.getTag())) FeedFonts.watch(group);
            for (int i = 0; i < group.getChildCount(); i++) walk(group.getChildAt(i), text, emoji, measured);
        }
    }

    /** Positive widths are stable cells. In particular, a navigation label wraps its text
     * but its enclosing menu item has the available width even before the text is replaced. */
    private static int widthLimit(TextView label) {
        int id = label.getId();
        if (id <= 0) return FLEXIBLE;
        Context context = label.getContext();
        if (id == StageColors.id(context, "id", "viewers")) {
            return Math.max(0, label.getWidth() - label.getCompoundPaddingLeft() - label.getCompoundPaddingRight());
        }
        if (id == StageColors.id(context, "id", "navigation_bar_item_small_label_view")
                || id == StageColors.id(context, "id", "navigation_bar_item_large_label_view")) {
            int group = StageColors.id(context, "id", "navigation_bar_item_content_container");
            ViewParent parent = label.getParent();
            for (int i = 0; i < 3 && parent instanceof View; i++) {
                View container = (View) parent;
                parent = container.getParent();
                if (group != 0 && container.getId() == group && parent instanceof View) {
                    int space = Math.round(12 * label.getResources().getDisplayMetrics().density);
                    return Math.max(0, ((View) parent).getWidth() - space);
                }
            }
            return MEASURED;
        }
        return id == StageColors.id(context, "id", "stream_stats_text")
                || id == StageColors.id(context, "id", "current_position_text")
                || id == StageColors.id(context, "id", "duration_text") ? MEASURED : FLEXIBLE;
    }

    private static boolean password(int input) {
        int type = input & (InputType.TYPE_MASK_CLASS | InputType.TYPE_MASK_VARIATION);
        return type == (InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD)
                || type == (InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD)
                || type == (InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_WEB_PASSWORD)
                || type == (InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_VARIATION_PASSWORD);
    }

    static void restore() {
        if (CHANGED.isEmpty()) return;
        for (Map.Entry<TextView, Original> entry : CHANGED.entrySet()) entry.getValue().restore(entry.getKey());
        CHANGED.clear();
    }

    /** Only typefaces are kept here. A view's old transformation may refer to the view, so stays with it. */
    static final class Original {
        private Typeface original, installed, chosen;

        void apply(TextView label, Typeface face, Typeface emoji, int limit) {
            // React measures its labels outside TextView. Keep the original base paint for the
            // comparison below. Regular Android labels lay themselves out with the chosen typeface.
            Typeface text = limit == FLEXIBLE ? face : null;
            Typeface now = label.getTypeface();
            if (chosen != text || now != installed) {
                if (chosen == null || now != installed) original = now;
                chosen = text;
                int style = original == null ? Typeface.NORMAL : original.getStyle();
                installed = text == null ? original : style == Typeface.NORMAL ? text : Typeface.create(text, style);
                if (now != installed) label.setTypeface(installed);
            }
            TransformationMethod current = label.getTransformationMethod();
            Display old = current instanceof Display ? (Display) current : null;
            if (text != null) face = installed;
            if (old == null ? face != null || emoji != null : old.text != face || old.emoji != emoji || old.limit != limit) {
                TransformationMethod base = old == null ? current : old.previous;
                label.setTransformationMethod(face == null && emoji == null ? base
                        : new Display(base, face, emoji, limit));
            }
        }

        void restore(TextView label) {
            if (chosen != null && label.getTypeface() == installed) label.setTypeface(original);
            TransformationMethod method = label.getTransformationMethod();
            if (method instanceof Display) label.setTransformationMethod(((Display) method).previous);
        }
    }

    /** Transform on setText, including recycled chat rows with no fresh layout. Never rewrite the message. */
    static final class Display implements TransformationMethod, NoCopySpan {
        final TransformationMethod previous;
        final Typeface text, emoji;
        final int limit;

        Display(TransformationMethod previous, Typeface text, Typeface emoji, int limit) {
            this.limit = limit;
            this.previous = previous;
            this.text = text;
            this.emoji = emoji;
        }

        @Override
        public CharSequence getTransformation(CharSequence source, View view) {
            CharSequence shown = previous == null ? source : previous.getTransformation(source, view);
            if (source instanceof Editable || !on()) return shown;
            try {
                // React Native sets its own font in a MetricAffectingSpan after TextView.setTypeface.
                // A final span on the display copy must win both during measurement and drawing.
                // Plain strings already use the typeface installed directly on the label.
                boolean fixed = limit != FLEXIBLE;
                CharSequence result = styled(shown, fixed || shown instanceof Spanned ? text : null, emoji);
                if (fixed && result != shown && view instanceof TextView) {
                    fit((TextView) view, shown, (SpannableStringBuilder) result, limit);
                }
                return result;
            } catch (Throwable error) {
                Guard.failed(FEATURE, error);
                return shown;
            }
        }

        @Override
        public void onFocusChanged(View view, CharSequence source, boolean focused, int direction, Rect rect) {
            if (previous != null) previous.onFocusChanged(view, source, focused, direction, rect);
        }
    }

    /** Fit the measured string, not the translated label or its bounding box. A recycled
     * label can still have the preceding item's width at setText time. */
    static void fit(TextView label, CharSequence source, SpannableStringBuilder out, int limit) {
        if (source.length() > 4096) return;
        TextPaint paint = label.getPaint();
        float before = Layout.getDesiredWidth(source, paint);
        if (limit > 0) before = Math.min(limit, before);
        float after = Layout.getDesiredWidth(out, paint);
        if (!(before > 0 && after > before)) return;
        float ratio = Math.max(.55f, (before - 1f) / after);
        // Keep the cap height close to the surrounding type. Never stretch a narrow font.
        float size = Math.max(.86f, (float) Math.sqrt(ratio));
        out.setSpan(new RelativeSizeSpan(size), 0, source.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        float x = ratio / size;
        ScaleXSpan scale = new ScaleXSpan(x);
        out.setSpan(scale, 0, source.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        if (limit > 0) {
            // At the new size Android rounds individual glyph advances. A few pixels are
            // enough to ellipsize a localized viewer count even when the first estimate fit.
            float drawn = Layout.getDesiredWidth(out, paint);
            if (drawn > before - 1 && ratio > .55f) {
                out.removeSpan(scale);
                float corrected = Math.max(.55f / size, x * (before - 3) / drawn);
                out.setSpan(new ScaleXSpan(corrected), 0, source.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            }
        }
    }

    /** Keep short headings and help phrases together in our views at large font sizes. */
    public static void wrap(TextView label) {
        if (!on()) return;
        label.setBreakStrategy(LineBreaker.BREAK_STRATEGY_BALANCED);
        if (Build.VERSION.SDK_INT >= 33) label.setLineBreakWordStyle(LineBreakConfig.LINE_BREAK_WORD_STYLE_PHRASE);
    }

    /** For labels drawn directly on a canvas, select the face before measuring. */
    public static Typeface displayFace(Typeface fallback) {
        Typeface face = on() ? FontFiles.get(false) : null;
        return face == null ? fallback : face;
    }

    /** Canvas.drawText ignores spans. Shape a flying comment once, before assigning its
     * lane, and only when it actually contains a glyph from the selected emoji file. */
    public static EmojiLine emojiLine(String text, Paint paint) {
        try {
            Typeface emoji = on() ? FontFiles.get(true) : null;
            if (emoji == null || text == null) return null;
            String line = text.replace('\n', ' ');
            CharSequence styled = styled(line, null, emoji);
            return styled == line ? null : new EmojiLine(styled, paint);
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
            return null;
        }
    }

    public static final class EmojiLine {
        private final StaticLayout layout;
        public final float width;

        private EmojiLine(CharSequence text, Paint paint) {
            TextPaint ink = new TextPaint(paint);
            width = Layout.getDesiredWidth(text, ink);
            layout = StaticLayout.Builder.obtain(text, 0, text.length(), ink, (int) Math.ceil(width) + 1)
                    .setIncludePad(false).setMaxLines(1).build();
        }

        public void draw(Canvas canvas, float left, float baseline, Paint outline, Paint fill) {
            int saved = canvas.save();
            try {
                canvas.translate(left - layout.getLineLeft(0), baseline - layout.getLineBaseline(0));
                layout.getPaint().set(outline);
                layout.draw(canvas);
                layout.getPaint().set(fill);
                layout.draw(canvas);
            } finally {
                canvas.restoreToCount(saved);
            }
        }
    }

    public static CharSequence preview(CharSequence sample) {
        return styled(sample, FontFiles.get(false), FontFiles.get(true));
    }

    static CharSequence styled(CharSequence source, Typeface text, Typeface emoji) {
        if (source == null || source.length() == 0) return source;
        if (source instanceof Spanned && ((Spanned) source).getSpans(0, source.length(), Face.class).length != 0) {
            return source; // the font selector's own sample
        }
        SpannableStringBuilder out = null;
        if (text != null) {
            out = new SpannableStringBuilder(source);
            // Keep image spans out of the text run. Some emotes measure themselves with the
            // surrounding paint, so leaving only their drawable intact is not enough.
            Spanned rich = source instanceof Spanned ? (Spanned) source : null;
            for (int start = 0; start < source.length();) {
                int end = rich == null ? source.length() : rich.nextSpanTransition(start, source.length(), ReplacementSpan.class);
                if (end <= start) break;
                if (rich == null || rich.getSpans(start, end, ReplacementSpan.class).length == 0) {
                    out.setSpan(new Face(text), start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                }
                start = end;
            }
        }
        if (emoji != null) {
            BreakIterator clusters = null;
            for (int i = 0; i < source.length(); ) {
                int point = Character.codePointAt(source, i);
                int next = i + Character.charCount(point);
                if (emojiAt(source, point, next)) {
                    // One span per grapheme so a flag, skin tone, keycap or ZWJ family shapes as one glyph.
                    if (clusters == null) {
                        clusters = BreakIterator.getCharacterInstance(Locale.ROOT);
                        clusters.setText(source.toString());
                    }
                    next = clusters.following(i);
                    if (!(source instanceof Spanned) || ((Spanned) source).getSpans(i, next, ReplacementSpan.class).length == 0) {
                        if (out == null) out = new SpannableStringBuilder(source);
                        out.setSpan(new Face(emoji), i, next, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                    }
                }
                i = next;
            }
        }
        return out == null ? source : out;
    }

    private static boolean emojiAt(CharSequence source, int point, int next) {
        char modifier = next < source.length() ? source.charAt(next) : 0;
        if (point == '#' || point == '*' || (point >= '0' && point <= '9')) {
            return modifier == 0x20e3 || (modifier == 0xfe0f && next + 1 < source.length() && source.charAt(next + 1) == 0x20e3);
        }
        if (modifier == 0xfe0e) return false;
        if (point != 0xa9 && point != 0xae && (point < 0x203c || (point > 0x3299 && point < 0x1f000))) return false;
        if (modifier == 0xfe0f || modifier == 0x200d) return true;
        if (modifier == 0xd83c && next + 1 < source.length()) {
            int skin = Character.codePointAt(source, next);
            if (skin >= 0x1f3fb && skin <= 0x1f3ff) return true;
        }
        return FontFiles.presentation(point);
    }

    static final class Face extends MetricAffectingSpan {
        private final Typeface font;

        Face(Typeface font) {
            this.font = font;
        }

        @Override
        public void updateDrawState(TextPaint paint) {
            paint.setTypeface(font);
        }

        @Override
        public void updateMeasureState(TextPaint paint) {
            paint.setTypeface(font);
        }
    }
}
