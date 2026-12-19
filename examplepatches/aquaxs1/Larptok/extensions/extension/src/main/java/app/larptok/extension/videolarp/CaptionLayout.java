package app.larptok.extension.videolarp;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.text.Layout;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.StaticLayout;
import android.text.TextPaint;
import android.text.TextUtils;
import android.text.style.StyleSpan;
import android.util.TypedValue;
import android.view.View;

import java.lang.reflect.Method;
import java.util.Map;
import java.util.WeakHashMap;

import app.larptok.extension.LarptokLog;
import app.larptok.extension.Reflect;

/**
 * The feed draws a video's caption from a text Layout TikTok builds ahead of time and hands to
 * its caption view's setTextLayout(). That view is tied to its video when the feed binds it
 * ({@link #bind}); a layout given to a view whose video has a larped caption is swapped for one of
 * the larped caption, in the same paint and width. A video without a caption gets a layout built
 * here. The model keeps the real caption, so nothing TikTok logs or sends sees the larped text.
 */
@SuppressWarnings("unused")
public final class CaptionLayout {
    /** For views not seen being bound: how much of the real caption must start the drawn text. */
    private static final int MATCH_CHARS = 24;
    /** Lines a larped caption may take before it ends in "…", like TikTok's folded caption. */
    private static final int MAX_LINES = 2;
    /** How far above the caption view its slot's hidden containers sit (two levels on 47.4.3). */
    private static final int REVEAL_DEPTH = 5;

    /** Caption view -> the video it shows. */
    private static final Map<View, String> VIEWS = new WeakHashMap<View, String>();
    /** Caption views with a pre-draw check installed. */
    private static final Map<View, Boolean> WATCHED = new WeakHashMap<View, Boolean>();
    /** TikTok's layout -> ours, and ours -> TikTok's, so a redraw can start from TikTok's again. */
    private static final Map<Layout, Layout> BUILT = new WeakHashMap<Layout, Layout>();
    private static final Map<Layout, Layout> ORIGINAL = new WeakHashMap<Layout, Layout>();
    private static int builtFor = -1;
    private static int descId;
    private static Method contentView;
    private static final android.os.Handler MAIN = new android.os.Handler(android.os.Looper.getMainLooper());

    private CaptionLayout() {
    }

    /**
     * VideoDescAssem binds a video: remember which caption view shows it, and redraw that view
     * when the video's caption is larped (TikTok may have set its layout before this ran).
     */
    public static void bind(final Object assem, Object itemParams) {
        try {
            if (assem == null || itemParams == null) return;
            Object aweme = itemParams.getClass().getMethod("getAweme").invoke(itemParams);
            final String aid = Reflect.string(aweme, "aid");
            if (aid == null) return;
            // TikTok binds off the main thread, often before the slot's views exist.
            MAIN.post(new Runnable() {
                @Override
                public void run() {
                    tie(assem, aid, 0);
                }
            });
        } catch (Throwable t) {
            LarptokLog.e("Could not tie a caption view to its video", t);
        }
    }

    private static void tie(final Object assem, final String aid, final int attempt) {
        try {
            View desc = descView(assem);
            if (desc == null) {
                if (attempt < 10) {
                    MAIN.postDelayed(new Runnable() {
                        @Override
                        public void run() {
                            tie(assem, aid, attempt + 1);
                        }
                    }, 100);
                }
                return;
            }
            String previous;
            synchronized (VIEWS) {
                previous = VIEWS.put(desc, aid);
            }
            Larp larp = LarpStore.get(aid);
            boolean larped = larp != null && larp.caption != null;
            boolean switched = previous != null && !previous.equals(aid);
            if (larped || switched) redraw(desc);
        } catch (Throwable t) {
            LarptokLog.e("Could not tie a caption view to its video", t);
        }
    }

    private static View descView(Object assem) throws Exception {
        if (contentView == null) contentView = assem.getClass().getMethod("getContentView");
        Object content;
        try {
            content = contentView.invoke(assem);
        } catch (Throwable notYet) {
            return null; // The slot has no view yet.
        }
        if (!(content instanceof View)) return null;
        View root = (View) content;
        if (descId == 0) {
            Context context = root.getContext();
            descId = context.getResources().getIdentifier("desc", "id", context.getPackageName());
        }
        return descId != 0 ? root.findViewById(descId) : null;
    }

    /** Hands the caption view its layout again, so it passes {@link #replace} with what is larped now. */
    static void redraw(View view) {
        try {
            Method get = view.getClass().getMethod("getTextLayout");
            Method set = view.getClass().getMethod("setTextLayout", Layout.class);
            Object layout = get.invoke(view);
            set.invoke(view, (Object) null);
            set.invoke(view, layout);
            String aid;
            synchronized (VIEWS) {
                aid = VIEWS.get(view);
            }
            Larp larp = aid != null ? LarpStore.get(aid) : null;
            if (larp != null && larp.caption != null) {
                reveal(view);
                watch(view);
            }
        } catch (NoSuchMethodException ignored) {
        } catch (Throwable t) {
            LarptokLog.e("Could not redraw a caption", t);
        }
    }

    /**
     * TikTok hides an empty caption's slot again after it is bound, so a caption view showing a
     * larped caption is checked before each frame and its slot shown again when hidden.
     */
    private static void watch(final View view) {
        synchronized (WATCHED) {
            if (WATCHED.containsKey(view)) return;
            WATCHED.put(view, Boolean.TRUE);
        }
        view.getViewTreeObserver().addOnPreDrawListener(new android.view.ViewTreeObserver.OnPreDrawListener() {
            @Override
            public boolean onPreDraw() {
                try {
                    String aid;
                    synchronized (VIEWS) {
                        aid = VIEWS.get(view);
                    }
                    Larp larp = aid != null ? LarpStore.get(aid) : null;
                    if (larp != null && larp.caption != null && hiddenSlot(view)) {
                        reveal(view);
                        // Shown from the next frame on; never skip a frame, so TikTok can not loop us.
                    }
                } catch (Throwable ignored) {
                }
                return true;
            }
        });
    }

    private static boolean hiddenSlot(View view) {
        android.view.ViewParent parent = view.getParent();
        for (int depth = 0; depth < REVEAL_DEPTH && parent instanceof View; depth++) {
            if (((View) parent).getVisibility() == View.GONE) return true;
            parent = parent.getParent();
        }
        return false;
    }

    /**
     * A video without a caption has its caption slot hidden (two containers above the view are
     * GONE). With a larped caption, those containers are shown again; TikTok sets them anew when
     * the slot is bound to the next video.
     */
    private static void reveal(View view) {
        android.view.ViewParent parent = view.getParent();
        for (int depth = 0; depth < REVEAL_DEPTH && parent instanceof View; depth++) {
            View ancestor = (View) parent;
            if (ancestor.getVisibility() == View.GONE) ancestor.setVisibility(View.VISIBLE);
            parent = ancestor.getParent();
        }
        view.requestLayout();
    }

    /** setTextLayout()/setLayout() of the caption view: [layout] is what TikTok wants to draw. */
    public static Layout replace(View view, Layout layout) {
        try {
            Layout original = layout;
            synchronized (BUILT) {
                if (layout != null) {
                    Layout real = ORIGINAL.get(layout);
                    if (real != null) original = real;
                }
                if (builtFor != LarpStore.version()) {
                    BUILT.clear();
                    builtFor = LarpStore.version();
                }
            }
            if (!LarpStore.any()) return original;

            Larp larp = null;
            String aid;
            synchronized (VIEWS) {
                aid = view != null ? VIEWS.get(view) : null;
            }
            if (aid != null) {
                larp = LarpStore.get(aid);
            } else if (original != null && original.getText() != null) {
                larp = match(normalize(original.getText()));
            }
            if (larp == null || larp.caption == null) return original;

            if (original != null) {
                synchronized (BUILT) {
                    Layout cached = BUILT.get(original);
                    if (cached != null) return cached;
                }
            }
            Layout replacement = build(view, original, larp.caption);
            if (replacement == null) return original;
            synchronized (BUILT) {
                if (original != null) BUILT.put(original, replacement);
                ORIGINAL.put(replacement, original);
            }
            return replacement;
        } catch (Throwable t) {
            LarptokLog.e("Could not draw a larped caption", t);
            return layout;
        }
    }

    private static Larp match(String drawn) {
        if (drawn.isEmpty()) return null;
        for (Larp larp : LarpStore.all()) {
            if (larp.caption == null || larp.title == null) continue;
            String real = normalize(larp.title);
            if (real.isEmpty()) continue;
            String key = real.length() > MATCH_CHARS ? real.substring(0, MATCH_CHARS) : real;
            if (drawn.startsWith(key)) return larp;
        }
        return null;
    }

    private static String normalize(CharSequence text) {
        return text.toString().replaceAll("\\s+", " ").trim();
    }

    private static Layout build(View view, Layout original, String caption) {
        CharSequence text = styled(caption);
        TextPaint paint;
        int width;
        Layout.Alignment alignment = Layout.Alignment.ALIGN_NORMAL;
        float add = 0;
        float multiplier = 1;
        boolean usable = original != null && original.getWidth() > 0 && original.getText() != null
                && original.getText().length() > 0;
        if (usable) {
            paint = original.getPaint();
            width = original.getWidth();
            alignment = original.getAlignment();
            add = original.getSpacingAdd();
            multiplier = original.getSpacingMultiplier();
        } else {
            // No caption from TikTok to borrow from: its caption style, white 15sp with a soft shadow.
            if (view == null) return null;
            paint = new TextPaint(TextPaint.ANTI_ALIAS_FLAG);
            paint.setColor(Color.WHITE);
            paint.setTextSize(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, 15,
                    view.getResources().getDisplayMetrics()));
            paint.setShadowLayer(2f, 0f, 1f, 0x40000000);
            width = view.getWidth();
            if (width <= 0 && view.getParent() instanceof View) width = ((View) view.getParent()).getWidth();
            if (width <= 0) width = Math.round(view.getResources().getDisplayMetrics().widthPixels * 0.78f);
        }
        int lines = usable ? Math.max(MAX_LINES, original.getLineCount()) : MAX_LINES;
        return StaticLayout.Builder.obtain(text, 0, text.length(), paint, Math.max(1, width))
                .setAlignment(alignment)
                .setLineSpacing(add, multiplier)
                .setIncludePad(false)
                .setMaxLines(lines)
                .setEllipsize(TextUtils.TruncateAt.END)
                .build();
    }

    /** Hashtags and mentions in bold, the way TikTok shows them. */
    private static CharSequence styled(String caption) {
        SpannableStringBuilder text = new SpannableStringBuilder(caption);
        int i = 0;
        while (i < caption.length()) {
            char c = caption.charAt(i);
            if ((c == '#' || c == '@') && (i == 0 || Character.isWhitespace(caption.charAt(i - 1)))) {
                int end = i + 1;
                while (end < caption.length() && !Character.isWhitespace(caption.charAt(end))) end++;
                if (end > i + 1) {
                    text.setSpan(new StyleSpan(Typeface.BOLD), i, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                }
                i = end;
            } else {
                i++;
            }
        }
        return text;
    }
}
