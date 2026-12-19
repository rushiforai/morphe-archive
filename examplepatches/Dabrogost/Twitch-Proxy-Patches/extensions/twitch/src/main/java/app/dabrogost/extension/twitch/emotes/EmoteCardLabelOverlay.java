package app.dabrogost.extension.twitch.emotes;

import android.text.Editable;
import android.text.NoCopySpan;
import android.text.Spannable;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.TextWatcher;
import android.text.style.CharacterStyle;
import android.text.style.ParagraphStyle;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.widget.TextView;

import java.util.Map;
import java.util.WeakHashMap;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Replaces the hardcoded {@code "Twitch Global Emote"} subtitle inside Twitch's native React Native
 * {@code EmoteCard} sheet with the real third-party provider label (e.g. {@code "7TV Channel Emote"},
 * {@code "BTTV Global Emote"}, {@code "FFZ Channel · Author"}) when viewing a synthesized third-party
 * emote card, while leaving genuine Twitch global emotes untouched.
 */
public final class EmoteCardLabelOverlay {
    /**
     * Invisible zero-width space appended to {@code emote.token} only inside synthetic
     * {@code EmoteCard} responses so the view hook can unambiguously distinguish third-party emote
     * cards from real Twitch global emotes (including Apollo cache hits).
     */
    public static final char SYNTHETIC_TOKEN_MARKER = '\u200B';

    private static final int MAX_CACHED_LABELS = 256;
    private static final ConcurrentHashMap<String, String> TOKEN_TO_SUBTITLE =
            new ConcurrentHashMap<>();
    private static volatile String lastSubtitle;

    private static final WeakHashMap<TextView, TypeLabelGuard> TRACKED_TYPE_VIEWS =
            new WeakHashMap<>();
    private static final WeakHashMap<View, Boolean> CODE_VIEWS =
            new WeakHashMap<>();

    private EmoteCardLabelOverlay() {
    }

    /** Records the subtitle to display for a synthesized third-party {@code EmoteCard}. */
    public static void registerSyntheticCard(String cleanToken, String subtitle) {
        if (cleanToken == null || cleanToken.isEmpty() || subtitle == null || subtitle.isEmpty()) {
            return;
        }
        if (TOKEN_TO_SUBTITLE.size() >= MAX_CACHED_LABELS) {
            TOKEN_TO_SUBTITLE.clear();
        }
        TOKEN_TO_SUBTITLE.put(cleanToken, subtitle);
        lastSubtitle = subtitle;
    }

    /**
     * Pure helper (unit-testable without Android views): returns the third-party subtitle if and
     * only if {@code rawCodeText} carries {@link #SYNTHETIC_TOKEN_MARKER}; returns {@code null}
     * for genuine Twitch emotes.
     */
    public static String lookupSubtitleForMarkedToken(CharSequence rawCodeText) {
        if (rawCodeText == null || rawCodeText.length() == 0) {
            return null;
        }
        int len = rawCodeText.length();
        if (rawCodeText.charAt(len - 1) != SYNTHETIC_TOKEN_MARKER) {
            return null;
        }
        String cleanToken = rawCodeText.subSequence(0, len - 1).toString();
        String mapped = TOKEN_TO_SUBTITLE.get(cleanToken);
        if (mapped != null && !mapped.isEmpty()) {
            return mapped;
        }
        String fallback = lastSubtitle;
        return (fallback != null && !fallback.isEmpty()) ? fallback : "Third-Party Emote";
    }

    /**
     * Builds a concise, single-line subtitle for a single third-party emote (e.g.
     * {@code "7TV Channel · Crash_0715"} or {@code "BTTV Global Emote"}).
     */
    public static String formatSingleEmoteSubtitle(ThirdPartyEmote emote) {
        if (emote == null) {
            return "Third-Party Emote";
        }
        String providerScope = emote.provider.displayName + " " + emote.scope.label;
        if (emote.author != null && !emote.author.trim().isEmpty()) {
            String full = providerScope + " \u00B7 " + emote.author.trim();
            return truncateSubtitle(full, 36);
        }
        return providerScope + " Emote";
    }

    /**
     * Builds a concise, single-line subtitle for a zero-width composite emote (e.g.
     * {@code "7TV Zero-Width Emote"} or {@code "Twitch + 7TV Zero-Width"}).
     */
    public static String formatCompositeEmoteSubtitle(String providersSummary) {
        if (providersSummary == null || providersSummary.isEmpty()) {
            return "Zero-Width Emote";
        }
        String full = providersSummary + " Zero-Width Emote";
        if (full.length() <= 30) {
            return full;
        }
        return truncateSubtitle(providersSummary + " Zero-Width", 36);
    }

    private static String truncateSubtitle(String text, int maxLen) {
        if (text.length() <= maxLen) {
            return text;
        }
        return text.substring(0, maxLen - 1) + "\u2026";
    }

    /** Invoked from {@code UiFilterHelpers.onRnViewTestId(View, String)} on the main thread. */
    public static void onRnViewTestId(View view, String testId) {
        if (!(view instanceof TextView)) {
            return;
        }
        TextView tv = (TextView) view;
        boolean isTypeView = testId != null && testId.endsWith("-emote-card-type");
        boolean isCodeView = testId != null && testId.endsWith("-emote-card-code");

        if (isCodeView) {
            synchronized (CODE_VIEWS) {
                CODE_VIEWS.put(tv, Boolean.TRUE);
            }
            tv.post(() -> refreshSiblingTypeView(tv));
            untrackTypeView(tv);
            return;
        }

        synchronized (CODE_VIEWS) {
            CODE_VIEWS.remove(tv);
        }

        if (isTypeView) {
            trackTypeView(tv);
            return;
        }

        untrackTypeView(tv);
    }

    private static void trackTypeView(TextView tv) {
        synchronized (TRACKED_TYPE_VIEWS) {
            TypeLabelGuard existing = TRACKED_TYPE_VIEWS.get(tv);
            if (existing == null) {
                TypeLabelGuard guard = new TypeLabelGuard(tv);
                TRACKED_TYPE_VIEWS.put(tv, guard);
                tv.addTextChangedListener(guard);
                tv.addOnLayoutChangeListener(guard);
            }
        }
        applySubtitleIfSynthetic(tv);
        tv.post(() -> applySubtitleIfSynthetic(tv));
    }

    private static void untrackTypeView(TextView tv) {
        TypeLabelGuard existing;
        synchronized (TRACKED_TYPE_VIEWS) {
            existing = TRACKED_TYPE_VIEWS.remove(tv);
        }
        if (existing != null) {
            tv.removeTextChangedListener(existing);
            tv.removeOnLayoutChangeListener(existing);
        }
    }

    private static void refreshSiblingTypeView(TextView codeView) {
        ViewParent parent = codeView.getParent();
        if (!(parent instanceof ViewGroup)) {
            return;
        }
        ViewGroup vg = (ViewGroup) parent;
        for (int i = 0; i < vg.getChildCount(); i++) {
            View child = vg.getChildAt(i);
            if (child instanceof TextView && child != codeView) {
                boolean tracked;
                synchronized (TRACKED_TYPE_VIEWS) {
                    tracked = TRACKED_TYPE_VIEWS.containsKey(child);
                }
                if (tracked) {
                    applySubtitleIfSynthetic((TextView) child);
                }
            }
        }
    }

    private static void applySubtitleIfSynthetic(TextView typeView) {
        TypeLabelGuard guard;
        synchronized (TRACKED_TYPE_VIEWS) {
            guard = TRACKED_TYPE_VIEWS.get(typeView);
        }
        if (guard == null || guard.applying) {
            return;
        }
        TextView codeView = findSiblingCodeView(typeView);
        if (codeView == null) {
            return;
        }
        String subtitle = lookupSubtitleForMarkedToken(codeView.getText());
        if (subtitle == null) {
            return;
        }
        CharSequence current = typeView.getText();
        if (current != null && subtitle.contentEquals(current)) {
            return;
        }

        CharSequence replacement = copySpans(current, subtitle);
        guard.applying = true;
        try {
            typeView.setText(replacement);
        } catch (Throwable ignored) {
        } finally {
            guard.applying = false;
        }
    }

    private static TextView findSiblingCodeView(TextView typeView) {
        ViewParent parent = typeView.getParent();
        if (!(parent instanceof ViewGroup)) {
            return null;
        }
        ViewGroup vg = (ViewGroup) parent;
        TextView fallback = null;
        for (int i = 0; i < vg.getChildCount(); i++) {
            View child = vg.getChildAt(i);
            if (child instanceof TextView && child != typeView) {
                boolean markedCode;
                synchronized (CODE_VIEWS) {
                    markedCode = Boolean.TRUE.equals(CODE_VIEWS.get(child));
                }
                if (markedCode) {
                    return (TextView) child;
                }
                if (fallback == null) {
                    fallback = (TextView) child;
                }
            }
        }
        return fallback;
    }

    private static CharSequence copySpans(CharSequence original, String replacementText) {
        if (!(original instanceof Spanned) || original.length() == 0) {
            return replacementText;
        }
        Spanned spanned = (Spanned) original;
        Object[] spans = spanned.getSpans(0, spanned.length(), Object.class);
        if (spans == null || spans.length == 0) {
            return replacementText;
        }
        SpannableString out = new SpannableString(replacementText);
        int outLen = replacementText.length();
        for (Object span : spans) {
            if (span == null || span instanceof NoCopySpan) {
                continue;
            }
            if (span instanceof CharacterStyle || span instanceof ParagraphStyle) {
                try {
                    out.setSpan(span, 0, outLen, Spannable.SPAN_INCLUSIVE_EXCLUSIVE);
                } catch (Throwable ignored) {
                }
            }
        }
        return out;
    }

    private static final class TypeLabelGuard implements TextWatcher, View.OnLayoutChangeListener {
        private final TextView target;
        boolean applying;

        TypeLabelGuard(TextView target) {
            this.target = target;
        }

        @Override
        public void beforeTextChanged(CharSequence s, int start, int count, int after) {
        }

        @Override
        public void onTextChanged(CharSequence s, int start, int before, int count) {
        }

        @Override
        public void afterTextChanged(Editable s) {
            if (!applying) {
                applySubtitleIfSynthetic(target);
            }
        }

        @Override
        public void onLayoutChange(
                View v, int left, int top, int right, int bottom,
                int oldLeft, int oldTop, int oldRight, int oldBottom
        ) {
            if (!applying) {
                applySubtitleIfSynthetic(target);
            }
        }
    }
}
