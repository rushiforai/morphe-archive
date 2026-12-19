package app.dabrogost.extension.twitch.chat;

import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.Spannable;
import android.text.SpannableString;
import android.text.TextWatcher;
import android.text.style.ForegroundColorSpan;
import android.text.style.StrikethroughSpan;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;
import java.util.WeakHashMap;

/**
 * Enhances Twitch's React Native Fabric chat rows ({@code chat-message-block} and
 * {@code chat-message-line}) with:
 * <ul>
 *   <li>Deleted-message styling ({@code Mod}, {@code Strikethrough}, or {@code Grey}) with zero
 *       Yoga layout shifts so badges and 7TV/BTTV/FFZ emotes remain pixel-aligned.</li>
 *   <li>Whole-row mention highlighting with a user-configurable highlight color.</li>
 * </ul>
 */
public final class ChatViewEnhancer {
    private static final int DELETED_MOD_TEXT_COLOR = 0xFF9E9EA8;
    private static final int DELETED_GREY_TEXT_COLOR = 0xFF7E7E8A;
    private static final int MOD_COLOR_DELETE = 0xFF9E9EA8;
    private static final int MOD_COLOR_TIMEOUT = 0xFFF59E0B;
    private static final int MOD_COLOR_BAN = 0xFFE91916;

    private static final Handler MAIN_HANDLER = new Handler(Looper.getMainLooper());
    private static final WeakHashMap<ViewGroup, BlockState> TRACKED_BLOCKS = new WeakHashMap<>();
    private static final WeakHashMap<TextView, LineState> TRACKED_LINES = new WeakHashMap<>();
    private static final WeakHashMap<View, Boolean> EMOTE_WRAPPERS = new WeakHashMap<>();

    private static volatile boolean listenerRegistered;
    private static volatile boolean refreshPending;

    private ChatViewEnhancer() {
    }

    /** Custom span markers so we only remove our own spans when views are recycled. */
    private static final class MorpheDeletedStrikeSpan extends StrikethroughSpan {
    }

    private static final class MorpheDeletedGreySpan extends ForegroundColorSpan {
        MorpheDeletedGreySpan(int color) {
            super(color);
        }
    }

    private static final class BlockState implements View.OnLayoutChangeListener {
        final ViewGroup block;
        Drawable originalBackground;
        boolean backgroundSaved;
        boolean mentionApplied;
        String appliedMentionColorHex;
        DeletedModOverlayDrawable modOverlay;
        String appliedModLabel;
        int appliedModAccentColor;
        boolean dimmedBlock;
        boolean applying;

        BlockState(ViewGroup block) {
            this.block = block;
        }

        @Override
        public void onLayoutChange(
                View v, int l, int t, int r, int b,
                int ol, int ot, int or_, int ob
        ) {
            if (modOverlay != null) {
                modOverlay.setBounds(0, 0, Math.max(0, r - l), Math.max(0, b - t));
            }
            if (!applying) {
                refreshBlock(block);
            }
        }
    }

    private static final class LineState implements TextWatcher, View.OnLayoutChangeListener {
        final TextView lineView;
        String lastRawText = "";
        long firstSeenMs = System.currentTimeMillis();
        boolean applying;

        LineState(TextView lineView) {
            this.lineView = lineView;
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
                refreshLine(lineView);
            }
        }

        @Override
        public void onLayoutChange(
                View v, int l, int t, int r, int b,
                int ol, int ot, int or_, int ob
        ) {
            if (!applying) {
                refreshLine(lineView);
            }
        }
    }

    /** Hooked from {@code UiFilterHelpers.onRnViewTestId(View, String)} on the main thread. */
    public static void onRnViewTestId(View view, String testId) {
        if (view == null || !ChatFeaturesConfig.isAnyChatFeaturePatchEnabled()) {
            return;
        }
        ensureListenerRegistered();

        if ("chat-message-block".equals(testId) && view instanceof ViewGroup) {
            trackBlock((ViewGroup) view);
            return;
        }
        if ("chat-message-line".equals(testId) && view instanceof TextView) {
            trackLine((TextView) view);
            return;
        }
        if (testId != null && testId.startsWith("chat-emote-wrapper-")) {
            synchronized (EMOTE_WRAPPERS) {
                EMOTE_WRAPPERS.put(view, Boolean.TRUE);
            }
            untrackBlock(view);
            untrackLine(view);
            return;
        }

        // View was recycled for a different React Native component; detach cleanly.
        synchronized (EMOTE_WRAPPERS) {
            EMOTE_WRAPPERS.remove(view);
        }
        untrackBlock(view);
        untrackLine(view);
    }

    private static void ensureListenerRegistered() {
        if (!listenerRegistered) {
            listenerRegistered = true;
            ChatFeaturesStore.setOnStateChangedListener(ChatViewEnhancer::scheduleRefreshAll);
        }
    }

    /** Posts a coalesced refresh of all currently mounted chat rows (safe from any thread). */
    public static void scheduleRefreshAll() {
        if (refreshPending) {
            return;
        }
        refreshPending = true;
        MAIN_HANDLER.post(() -> {
            refreshPending = false;
            refreshAllTrackedRows();
        });
    }

    public static void refreshAllTrackedRows() {
        List<ViewGroup> blocks;
        List<TextView> lines;
        synchronized (TRACKED_BLOCKS) {
            blocks = new ArrayList<>(TRACKED_BLOCKS.keySet());
        }
        synchronized (TRACKED_LINES) {
            lines = new ArrayList<>(TRACKED_LINES.keySet());
        }
        for (ViewGroup block : blocks) {
            if (block != null && block.isAttachedToWindow()) {
                refreshBlock(block);
            }
        }
        for (TextView line : lines) {
            if (line != null && line.isAttachedToWindow()) {
                refreshLine(line);
            }
        }
    }

    private static void trackBlock(ViewGroup block) {
        synchronized (TRACKED_BLOCKS) {
            if (!TRACKED_BLOCKS.containsKey(block)) {
                BlockState state = new BlockState(block);
                TRACKED_BLOCKS.put(block, state);
                block.addOnLayoutChangeListener(state);
            }
        }
        refreshBlock(block);
        block.post(() -> refreshBlock(block));
    }

    private static void untrackBlock(View view) {
        if (!(view instanceof ViewGroup)) {
            return;
        }
        BlockState existing;
        synchronized (TRACKED_BLOCKS) {
            existing = TRACKED_BLOCKS.remove(view);
        }
        if (existing != null) {
            view.removeOnLayoutChangeListener(existing);
            clearBlockVisuals(existing);
        }
    }

    private static void trackLine(TextView tv) {
        synchronized (TRACKED_LINES) {
            if (!TRACKED_LINES.containsKey(tv)) {
                LineState state = new LineState(tv);
                TRACKED_LINES.put(tv, state);
                tv.addTextChangedListener(state);
                tv.addOnLayoutChangeListener(state);
            }
        }
        refreshLine(tv);
        tv.post(() -> refreshLine(tv));
    }

    private static void untrackLine(View view) {
        if (!(view instanceof TextView)) {
            return;
        }
        LineState existing;
        synchronized (TRACKED_LINES) {
            existing = TRACKED_LINES.remove(view);
        }
        if (existing != null) {
            TextView tv = (TextView) view;
            tv.removeTextChangedListener(existing);
            tv.removeOnLayoutChangeListener(existing);
            clearDeletedSpans(tv, existing);
        }
    }

    private static void refreshBlock(ViewGroup block) {
        TextView lineView = findChildLineView(block);
        if (lineView != null) {
            refreshRow(block, lineView);
        }
    }

    private static void refreshLine(TextView lineView) {
        ViewGroup block = findParentBlock(lineView);
        refreshRow(block, lineView);
    }

    private static void refreshRow(ViewGroup block, TextView lineView) {
        if (lineView == null) {
            return;
        }
        LineState lineState;
        synchronized (TRACKED_LINES) {
            lineState = TRACKED_LINES.get(lineView);
        }
        if (lineState == null || lineState.applying) {
            return;
        }
        BlockState blockState = null;
        if (block != null) {
            synchronized (TRACKED_BLOCKS) {
                blockState = TRACKED_BLOCKS.get(block);
            }
            if (blockState != null && blockState.applying) {
                return;
            }
        }

        CharSequence rawText = lineView.getText();
        String rawStr = rawText != null ? rawText.toString() : "";
        if (!rawStr.equals(lineState.lastRawText)) {
            lineState.lastRawText = rawStr;
            lineState.firstSeenMs = System.currentTimeMillis();
        }

        ChatFeaturesStore.ParsedChatLine parsed = ChatFeaturesStore.parseRenderedChatLine(rawText);
        ChatFeaturesConfig.Snapshot cfg = ChatFeaturesConfig.Snapshot.live();

        // 1. Deleted message styling
        ChatFeaturesStore.DeletedRecord deleted = (cfg.showDeleted && parsed != null)
                ? ChatFeaturesStore.findDeletedMatch(parsed, lineState.firstSeenMs)
                : null;
        applyDeletedStyling(block, blockState, lineView, lineState, parsed, deleted, cfg.deletedStyle);

        // 2. Mention highlighting
        boolean mentioned = cfg.mentionHighlight && parsed != null
                && ChatFeaturesStore.isMentioningCurrentUser(parsed);
        if (blockState != null) {
            applyMentionHighlight(blockState, mentioned, cfg.mentionColorHex);
        }
    }

    private static void applyDeletedStyling(
            ViewGroup block,
            BlockState blockState,
            TextView lineView,
            LineState lineState,
            ChatFeaturesStore.ParsedChatLine parsed,
            ChatFeaturesStore.DeletedRecord deleted,
            ChatFeaturesConfig.DeletedMessageStyle style
    ) {
        if (deleted == null || parsed == null) {
            clearDeletedSpans(lineView, lineState);
            if (blockState != null) {
                clearDeletedBlockVisuals(blockState);
            }
            if (block != null) {
                styleInlineEmoteChildren(block, 1f, false);
            }
            return;
        }

        boolean wantStrike = style == ChatFeaturesConfig.DeletedMessageStyle.MOD
                || style == ChatFeaturesConfig.DeletedMessageStyle.STRIKETHROUGH;
        boolean wantGrey = style == ChatFeaturesConfig.DeletedMessageStyle.GREY
                || style == ChatFeaturesConfig.DeletedMessageStyle.MOD;
        int greyColor = style == ChatFeaturesConfig.DeletedMessageStyle.GREY
                ? DELETED_GREY_TEXT_COLOR : DELETED_MOD_TEXT_COLOR;

        applyDeletedSpans(lineView, lineState, parsed.bodyStart, parsed.bodyEnd, wantStrike, wantGrey, greyColor);

        float emoteAlpha;
        switch (style) {
            case GREY:
                emoteAlpha = 0.45f;
                break;
            case STRIKETHROUGH:
                emoteAlpha = 0.62f;
                break;
            case MOD:
            default:
                emoteAlpha = 0.55f;
                break;
        }
        if (block != null) {
            styleInlineEmoteChildren(block, emoteAlpha, wantStrike);
        }

        if (blockState != null) {
            blockState.applying = true;
            try {
                if (style == ChatFeaturesConfig.DeletedMessageStyle.GREY) {
                    if (blockState.block.getAlpha() != 0.55f) {
                        blockState.block.setAlpha(0.55f);
                    }
                    blockState.dimmedBlock = true;
                    removeModOverlay(blockState);
                } else if (style == ChatFeaturesConfig.DeletedMessageStyle.STRIKETHROUGH) {
                    if (blockState.block.getAlpha() != 0.72f) {
                        blockState.block.setAlpha(0.72f);
                    }
                    blockState.dimmedBlock = true;
                    removeModOverlay(blockState);
                } else {
                    // MOD style: keep row crisp and draw left status stripe + muted Mod tag pill
                    if (blockState.dimmedBlock) {
                        blockState.block.setAlpha(1f);
                        blockState.dimmedBlock = false;
                    }
                    String label = deleted.modBadgeLabel();
                    int accent = accentColorForModKind(deleted.kind);
                    attachOrUpdateModOverlay(blockState, label, accent);
                }
            } finally {
                blockState.applying = false;
            }
        }
    }

    private static int accentColorForModKind(ChatFeaturesStore.ModerationKind kind) {
        if (kind == ChatFeaturesStore.ModerationKind.BAN) {
            return MOD_COLOR_BAN;
        }
        if (kind == ChatFeaturesStore.ModerationKind.TIMEOUT) {
            return MOD_COLOR_TIMEOUT;
        }
        return MOD_COLOR_DELETE;
    }

    private static void applyDeletedSpans(
            TextView tv,
            LineState state,
            int start,
            int end,
            boolean wantStrike,
            boolean wantGrey,
            int greyColor
    ) {
        CharSequence current = tv.getText();
        if (current == null || current.length() == 0) {
            return;
        }
        int safeStart = Math.max(0, Math.min(start, current.length()));
        int safeEnd = Math.max(safeStart, Math.min(end, current.length()));
        if (safeEnd <= safeStart) {
            return;
        }

        if (current instanceof Spannable) {
            Spannable sp = (Spannable) current;
            if (spansAlreadyMatch(sp, safeStart, safeEnd, wantStrike, wantGrey, greyColor)) {
                return;
            }
        }

        SpannableString updated = new SpannableString(current);
        removeOurSpans(updated);
        if (wantStrike) {
            updated.setSpan(new MorpheDeletedStrikeSpan(), safeStart, safeEnd,
                    Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
        }
        if (wantGrey) {
            updated.setSpan(new MorpheDeletedGreySpan(greyColor), safeStart, safeEnd,
                    Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
        }

        state.applying = true;
        try {
            tv.setText(updated);
        } catch (Throwable ignored) {
        } finally {
            state.applying = false;
        }
    }

    private static void clearDeletedSpans(TextView tv, LineState state) {
        CharSequence current = tv.getText();
        if (!(current instanceof Spannable)) {
            return;
        }
        Spannable sp = (Spannable) current;
        MorpheDeletedStrikeSpan[] strikes = sp.getSpans(0, sp.length(), MorpheDeletedStrikeSpan.class);
        MorpheDeletedGreySpan[] greys = sp.getSpans(0, sp.length(), MorpheDeletedGreySpan.class);
        if ((strikes == null || strikes.length == 0) && (greys == null || greys.length == 0)) {
            return;
        }
        SpannableString cleaned = new SpannableString(current);
        removeOurSpans(cleaned);
        state.applying = true;
        try {
            tv.setText(cleaned);
        } catch (Throwable ignored) {
        } finally {
            state.applying = false;
        }
    }

    private static boolean spansAlreadyMatch(
            Spannable sp,
            int start,
            int end,
            boolean wantStrike,
            boolean wantGrey,
            int greyColor
    ) {
        MorpheDeletedStrikeSpan[] strikes = sp.getSpans(0, sp.length(), MorpheDeletedStrikeSpan.class);
        boolean hasExactStrike = strikes != null && strikes.length == 1
                && sp.getSpanStart(strikes[0]) == start && sp.getSpanEnd(strikes[0]) == end;
        if (wantStrike != hasExactStrike) {
            return false;
        }
        if (!wantStrike && strikes != null && strikes.length > 0) {
            return false;
        }
        MorpheDeletedGreySpan[] greys = sp.getSpans(0, sp.length(), MorpheDeletedGreySpan.class);
        boolean hasExactGrey = greys != null && greys.length == 1
                && sp.getSpanStart(greys[0]) == start && sp.getSpanEnd(greys[0]) == end
                && greys[0].getForegroundColor() == greyColor;
        if (wantGrey != hasExactGrey) {
            return false;
        }
        return wantGrey || greys == null || greys.length == 0;
    }

    private static void removeOurSpans(Spannable sp) {
        MorpheDeletedStrikeSpan[] strikes = sp.getSpans(0, sp.length(), MorpheDeletedStrikeSpan.class);
        if (strikes != null) {
            for (MorpheDeletedStrikeSpan s : strikes) {
                sp.removeSpan(s);
            }
        }
        MorpheDeletedGreySpan[] greys = sp.getSpans(0, sp.length(), MorpheDeletedGreySpan.class);
        if (greys != null) {
            for (MorpheDeletedGreySpan g : greys) {
                sp.removeSpan(g);
            }
        }
    }

    private static void styleInlineEmoteChildren(ViewGroup block, float alpha, boolean strikeThrough) {
        for (int i = 0; i < block.getChildCount(); i++) {
            View child = block.getChildAt(i);
            boolean isEmote;
            synchronized (EMOTE_WRAPPERS) {
                isEmote = Boolean.TRUE.equals(EMOTE_WRAPPERS.get(child));
            }
            if (!isEmote) {
                continue;
            }
            float targetAlpha = strikeThrough ? Math.min(alpha, 0.62f) : alpha;
            if (child.getAlpha() != targetAlpha) {
                child.setAlpha(targetAlpha);
            }
        }
    }

    private static void attachOrUpdateModOverlay(BlockState state, String label, int accentColor) {
        if (state.modOverlay != null
                && label.equals(state.appliedModLabel)
                && accentColor == state.appliedModAccentColor) {
            state.modOverlay.setBounds(0, 0, state.block.getWidth(), state.block.getHeight());
            return;
        }
        removeModOverlay(state);
        android.util.DisplayMetrics dm = state.block.getResources().getDisplayMetrics();
        DeletedModOverlayDrawable drawable = new DeletedModOverlayDrawable(
                label, accentColor, dm.density, dm.scaledDensity);
        drawable.setBounds(0, 0, state.block.getWidth(), state.block.getHeight());
        state.block.getOverlay().add(drawable);
        state.modOverlay = drawable;
        state.appliedModLabel = label;
        state.appliedModAccentColor = accentColor;
    }

    private static void removeModOverlay(BlockState state) {
        if (state.modOverlay != null) {
            try {
                state.block.getOverlay().remove(state.modOverlay);
            } catch (Throwable ignored) {
            }
            state.modOverlay = null;
            state.appliedModLabel = null;
            state.appliedModAccentColor = 0;
        }
    }

    private static void clearDeletedBlockVisuals(BlockState state) {
        state.applying = true;
        try {
            if (state.dimmedBlock) {
                state.block.setAlpha(1f);
                state.dimmedBlock = false;
            }
            removeModOverlay(state);
        } finally {
            state.applying = false;
        }
    }

    private static void applyMentionHighlight(BlockState state, boolean mentioned, String colorHex) {
        state.applying = true;
        try {
            if (!mentioned) {
                if (state.mentionApplied) {
                    state.block.setBackground(state.originalBackground);
                    state.mentionApplied = false;
                    state.appliedMentionColorHex = null;
                }
                return;
            }
            if (state.mentionApplied && colorHex.equals(state.appliedMentionColorHex)) {
                return;
            }
            if (!state.backgroundSaved) {
                state.originalBackground = state.block.getBackground();
                state.backgroundSaved = true;
            }
            float density = state.block.getResources().getDisplayMetrics().density;
            int fillColor = ChatFeaturesConfig.deriveRowFillColor(colorHex);
            int accentColor = ChatFeaturesConfig.deriveAccentBarColor(colorHex);
            state.block.setBackground(new MentionHighlightDrawable(fillColor, accentColor, density));
            state.mentionApplied = true;
            state.appliedMentionColorHex = colorHex;
        } finally {
            state.applying = false;
        }
    }

    private static void clearBlockVisuals(BlockState state) {
        clearDeletedBlockVisuals(state);
        if (state.mentionApplied) {
            state.block.setBackground(state.originalBackground);
            state.mentionApplied = false;
            state.appliedMentionColorHex = null;
        }
        state.backgroundSaved = false;
        state.originalBackground = null;
    }

    private static TextView findChildLineView(ViewGroup block) {
        for (int i = 0; i < block.getChildCount(); i++) {
            View child = block.getChildAt(i);
            if (child instanceof TextView) {
                boolean tracked;
                synchronized (TRACKED_LINES) {
                    tracked = TRACKED_LINES.containsKey(child);
                }
                if (tracked) {
                    return (TextView) child;
                }
            }
        }
        return null;
    }

    private static ViewGroup findParentBlock(TextView lineView) {
        ViewParent parent = lineView.getParent();
        int depth = 0;
        while (parent instanceof ViewGroup && depth < 4) {
            ViewGroup vg = (ViewGroup) parent;
            boolean tracked;
            synchronized (TRACKED_BLOCKS) {
                tracked = TRACKED_BLOCKS.containsKey(vg);
            }
            if (tracked) {
                return vg;
            }
            parent = vg.getParent();
            depth++;
        }
        return null;
    }

    // -------------------------------------------------------------------------
    // Custom lightweight Drawables (zero extra Views / zero Yoga interference)
    // -------------------------------------------------------------------------

    /** Rounded translucent mention-highlight background with a crisp 3dp left accent bar. */
    private static final class MentionHighlightDrawable extends Drawable {
        private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint barPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final float radiusPx;
        private final float barWidthPx;
        private final float insetHorizontalPx;
        private final float insetVerticalPx;
        private final RectF rect = new RectF();
        private final RectF barRect = new RectF();

        MentionHighlightDrawable(int fillColor, int accentColor, float density) {
            fillPaint.setColor(fillColor);
            barPaint.setColor(accentColor);
            this.radiusPx = 4f * density;
            this.barWidthPx = Math.max(2f, 3f * density);
            this.insetHorizontalPx = 2f * density;
            this.insetVerticalPx = 1f * density;
        }

        @Override
        public void draw(Canvas canvas) {
            Rect b = getBounds();
            if (b.isEmpty()) return;
            rect.set(b.left + insetHorizontalPx, b.top + insetVerticalPx,
                    b.right - insetHorizontalPx, b.bottom - insetVerticalPx);
            canvas.drawRoundRect(rect, radiusPx, radiusPx, fillPaint);

            barRect.set(rect.left, rect.top, rect.left + barWidthPx, rect.bottom);
            canvas.drawRoundRect(barRect, barWidthPx * 0.5f, barWidthPx * 0.5f, barPaint);
        }

        @Override
        public void setAlpha(int alpha) {
            fillPaint.setAlpha(alpha);
            barPaint.setAlpha(alpha);
        }

        @Override
        public void setColorFilter(ColorFilter colorFilter) {
            fillPaint.setColorFilter(colorFilter);
            barPaint.setColorFilter(colorFilter);
        }

        @Override
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }

    /**
     * Mod-style deleted message overlay drawn onto {@code chat-message-block.getOverlay()}:
     * subtle 3dp left status stripe + compact top-right {@code Deleted} / {@code Timed out} /
     * {@code Banned} pill badge.
     */
    private static final class DeletedModOverlayDrawable extends Drawable {
        private final String label;
        private final Paint barPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint pillBgPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint pillBorderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final float density;
        private final RectF rect = new RectF();

        DeletedModOverlayDrawable(String label, int accentColor, float density, float scaledDensity) {
            this.label = label;
            this.density = density;
            barPaint.setColor(accentColor);
            pillBgPaint.setColor(0xD81E1E24);
            pillBorderPaint.setStyle(Paint.Style.STROKE);
            pillBorderPaint.setStrokeWidth(Math.max(1f, 0.8f * density));
            pillBorderPaint.setColor((0x99 << 24) | (accentColor & 0x00FFFFFF));

            textPaint.setColor(0xFFD8D8E0);
            textPaint.setTextSize(10f * scaledDensity);
            textPaint.setTypeface(Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD));
        }

        @Override
        public void draw(Canvas canvas) {
            Rect b = getBounds();
            if (b.isEmpty()) return;

            // 1. Subtle 2.5dp left accent stripe
            float barW = Math.max(2f, 2.5f * density);
            float vInset = 3f * density;
            rect.set(b.left + 2f * density, b.top + vInset,
                    b.left + 2f * density + barW, Math.max(b.top + vInset + barW, b.bottom - vInset));
            canvas.drawRoundRect(rect, barW * 0.5f, barW * 0.5f, barPaint);

            // 2. Compact top-right Mod status pill
            float textW = textPaint.measureText(label);
            Paint.FontMetrics fm = textPaint.getFontMetrics();
            float textH = fm.descent - fm.ascent;
            float padH = 6f * density;
            float padV = 2f * density;
            float pillW = textW + padH * 2f;
            float pillH = textH + padV * 2f;
            float rightMargin = 8f * density;
            float topMargin = 4f * density;

            float pillRight = b.right - rightMargin;
            float pillLeft = pillRight - pillW;
            float pillTop = b.top + topMargin;
            float pillBottom = pillTop + pillH;
            if (pillLeft <= b.left + barW * 3f) {
                return;
            }
            float radius = pillH * 0.5f;
            rect.set(pillLeft, pillTop, pillRight, pillBottom);
            canvas.drawRoundRect(rect, radius, radius, pillBgPaint);
            canvas.drawRoundRect(rect, radius, radius, pillBorderPaint);

            float textY = pillTop + padV - fm.ascent;
            canvas.drawText(label, pillLeft + padH, textY, textPaint);
        }

        @Override
        public void setAlpha(int alpha) {
            barPaint.setAlpha(alpha);
            pillBgPaint.setAlpha(alpha);
            pillBorderPaint.setAlpha(alpha);
            textPaint.setAlpha(alpha);
        }

        @Override
        public void setColorFilter(ColorFilter colorFilter) {
            barPaint.setColorFilter(colorFilter);
            pillBgPaint.setColorFilter(colorFilter);
            pillBorderPaint.setColorFilter(colorFilter);
            textPaint.setColorFilter(colorFilter);
        }

        @Override
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }
}
