package io.github.sabopura.violatv.playback;

import android.animation.ValueAnimator;
import android.app.Activity;
import android.app.Dialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Looper;
import android.util.DisplayMetrics;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.view.animation.PathInterpolator;
import android.widget.FrameLayout;
import android.widget.GridLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Switch;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.ScreenDialogs;

/**
 * Bottom sheet for Live Captions history and quick controls over the stream player.
 * Keeps a bounded in-memory ring buffer of up to [MAX_ENTRIES] finalized caption utterances for the
 * active stream (separated cleanly on channel/stream change or leave), styled in ViolaTV's dark
 * Nocturne palette and registered with [ScreenDialogs.keep] so configuration changes never leak windows.
 */
final class CaptionHistorySheet {
    private static final int FEATURE = Features.PLAYBACK_LIVE_CAPTIONS;
    static final int MAX_ENTRIES = 50;
    static final int MAX_TEXT_CHARS = 500;

    private static final int SHEET_BG = 0xFF0D0D12;
    private static final int CARD_BG = 0xFF19191F;
    private static final int CHIP_BG = 0xFF17171E;
    private static final int CHIP_BORDER = 0x26FFFFFF;
    private static final int ACCENT_BG = 0x33B3A3F7;
    private static final int ACCENT_BORDER = 0x80B3A3F7;
    private static final int ACCENT_TEXT = 0xFFE6DEFF;
    private static final int TEXT_PRIMARY = 0xFFF0EFF5;
    private static final int TEXT_SECONDARY = 0xFFD4CCEE;
    private static final int TEXT_MUTED = 0xFF9E9AA8;
    private static final PathInterpolator RISE = new PathInterpolator(0.2f, 0, 0, 1);

    static final class Entry {
        final long order;
        // Last consecutive utterance in this line. Only read or extended under the history lock.
        private long through;
        final long elapsedMs;
        final String primary;
        final String secondary;

        Entry(long order, long elapsedMs, String primary, String secondary) {
            this.order = order;
            this.through = order;
            this.elapsedMs = Math.max(0L, elapsedMs);
            this.primary = clipText(primary);
            this.secondary = clipText(secondary);
        }

        String timestamp() {
            return formatElapsed(elapsedMs);
        }

        String copyText() {
            return secondary.isEmpty() ? primary : primary + "\n" + secondary;
        }

        String exportLine() {
            String head = "[" + timestamp() + "] " + primary;
            return secondary.isEmpty() ? head : head + "\n    " + secondary;
        }
    }

    static final class BoundedScrollView extends ScrollView {
        private final int maxHeightPx;

        BoundedScrollView(Context context, int maxHeightPx) {
            super(context);
            this.maxHeightPx = maxHeightPx;
        }

        @Override
        protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
            super.onMeasure(widthMeasureSpec, MeasureSpec.makeMeasureSpec(maxHeightPx, MeasureSpec.AT_MOST));
        }
    }

    private static final List<Entry> HISTORY = new ArrayList<>(MAX_ENTRIES);
    private static long issued, expiredThrough;
    private static String activeStreamKey = "";
    private static long streamStartMs;
    /** Always read and written while holding [HISTORY]. */
    private static WeakReference<CaptionHistorySheet> openSheet = new WeakReference<>(null);

    private final Activity activity;
    private final float density;
    final Dialog dialog;
    private final LinearLayout sheet;
    private final TextView subtitleView;
    private final Switch captions;
    private final TextView translateChip;
    private final TextView recapChip;
    private final TextView copyAllChip;
    private final TextView clearChip;
    private final BoundedScrollView scrollView;
    private final LinearLayout listContainer;

    private CaptionHistorySheet(Activity activity) {
        this.activity = activity;
        DisplayMetrics metrics = activity.getResources().getDisplayMetrics();
        density = metrics != null && metrics.density > 0f ? metrics.density : 1f;
        int listMaxPx = metrics != null && metrics.heightPixels > 0
                ? Math.max(px(56), Math.min(Math.round(metrics.heightPixels * 0.48f), metrics.heightPixels - px(338)))
                : px(300);

        dialog = new Dialog(activity);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);

        sheet = new LinearLayout(activity);
        sheet.setOrientation(LinearLayout.VERTICAL);
        sheet.setPadding(px(16), px(10), px(16), px(18));
        GradientDrawable face = new GradientDrawable();
        face.setColor(SHEET_BG);
        float corner = px(24);
        face.setCornerRadii(new float[]{corner, corner, corner, corner, 0, 0, 0, 0});
        sheet.setBackground(face);
        sheet.setClickable(true);

        View grip = new View(activity);
        GradientDrawable handle = new GradientDrawable();
        handle.setColor(0x669E9AA8);
        handle.setCornerRadius(px(2));
        grip.setBackground(handle);
        LinearLayout.LayoutParams gripPlace = new LinearLayout.LayoutParams(px(36), px(4));
        gripPlace.gravity = Gravity.CENTER_HORIZONTAL;
        gripPlace.bottomMargin = px(12);
        sheet.addView(grip, gripPlace);

        sheet.addView(makeText(Notice.text("Live captions", "リアルタイム字幕"), 19, TEXT_PRIMARY, true, false));
        captions = new Switch(activity);
        captions.setMinHeight(px(58));
        captions.setPadding(px(16), px(8), px(16), px(8));
        captions.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        captions.setTypeface(Typeface.DEFAULT_BOLD);
        captions.setSwitchPadding(px(8));
        captions.setContentDescription(Notice.text("Show captions", "字幕を表示"));
        captions.setOnCheckedChangeListener((button, checked) -> {
            if (checked != LiveCaptions.captionsActive()) guarded(() -> onToggleTapped(button));
        });
        LinearLayout.LayoutParams place = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        place.topMargin = px(14);
        sheet.addView(captions, place);
        subtitleView = makeText("", 13, TEXT_MUTED, false, false);
        subtitleView.setPadding(px(6), px(8), px(6), px(10));
        sheet.addView(subtitleView);

        // A horizontal scroller left only a sliver of Clear history on a phone.
        GridLayout actions = new GridLayout(activity);
        actions.setColumnCount(metrics != null && metrics.widthPixels >= px(600) ? 4 : 2);

        translateChip = makeChip();
        translateChip.setOnClickListener(v -> guarded(() -> onTranslateTapped(v)));
        actions.addView(translateChip, chipParams());

        recapChip = makeChip();
        recapChip.setText(LiveCaptions.menuRecapLabel());
        styleChip(recapChip, false);
        recapChip.setOnClickListener(v -> guarded(() -> onRecapTapped(v)));
        actions.addView(recapChip, chipParams());

        copyAllChip = makeChip();
        copyAllChip.setText(Notice.text("Copy all", "すべてコピー"));
        styleChip(copyAllChip, false);
        copyAllChip.setOnClickListener(v -> guarded(() -> onCopyAllTapped(v)));
        actions.addView(copyAllChip, chipParams());

        clearChip = makeChip();
        clearChip.setText(Notice.text("Clear history", "履歴を消去"));
        styleChip(clearChip, false);
        clearChip.setOnClickListener(v -> guarded(() -> {
            v.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
            LiveCaptions.clearCaptionBuffers();
            synchronized (HISTORY) {
                HISTORY.clear();
            }
            refreshUi(false);
        }));
        actions.addView(clearChip, chipParams());

        LinearLayout.LayoutParams actionsPlace = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        actionsPlace.bottomMargin = px(9);
        sheet.addView(actions, actionsPlace);

        TextView history = makeText(Notice.text("Caption history", "字幕履歴"), 14, TEXT_SECONDARY, true, false);
        history.setPadding(px(4), px(6), 0, px(2));
        sheet.addView(history);

        // Cap scroll region at listMaxPx via AT_MOST so short lists wrap tightly without tall blank space.
        scrollView = new BoundedScrollView(activity, listMaxPx);
        listContainer = new LinearLayout(activity);
        listContainer.setOrientation(LinearLayout.VERTICAL);
        scrollView.addView(listContainer, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        sheet.addView(scrollView, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        FrameLayout root = new FrameLayout(activity);
        root.addView(sheet, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM));
        dialog.setContentView(root);
        dialog.setCanceledOnTouchOutside(true);
        dialog.setOnDismissListener(d -> {
            synchronized (HISTORY) {
                if (openSheet.get() == this) openSheet = new WeakReference<>(null);
            }
        });
        Window window = dialog.getWindow();
        if (window != null) {
            window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            window.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            window.setGravity(Gravity.BOTTOM);
            window.setWindowAnimations(0);
            window.addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
            window.setDimAmount(0.5f);
        }
    }

    /** Opens the Live Captions history & controls sheet over Twitch's active player screen. */
    static void show() {
        try {
            View shown = OnScreen.view();
            if (shown == null) return;
            Activity activity = Landscape.activityOf(shown.getContext());
            if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
            CaptionHistorySheet sheet = new CaptionHistorySheet(activity);
            sheet.open();
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
    }

    private void open() {
        CaptionHistorySheet previous;
        synchronized (HISTORY) {
            previous = openSheet.get();
            openSheet = new WeakReference<>(this);
        }
        if (previous != null) previous.dismissSafe();
        refreshUi(true);
        dialog.show();
        ScreenDialogs.keep(dialog, FEATURE);
        if (ValueAnimator.areAnimatorsEnabled()) {
            sheet.setTranslationY(px(480));
            sheet.post(() -> guarded(this::rising));
        }
    }

    void rising() {
        sheet.setTranslationY(sheet.getHeight());
        sheet.animate().translationY(0).setDuration(280).setInterpolator(RISE).start();
    }

    /** Records stream attachment; clears previous stream's history and returns true when switching streams. */
    static boolean onStreamAttached(String streamKey, long nowMs) {
        CaptionHistorySheet shown;
        synchronized (HISTORY) {
            if (streamKey.equals(activeStreamKey)) return false;
            HISTORY.clear();
            expiredThrough = issued;
            activeStreamKey = streamKey;
            streamStartMs = nowMs;
            shown = openSheet.get();
        }
        LiveCaptions.sessionTranslationOverride = ChannelMemory.UNSET;
        if (shown != null) shown.refreshIfShowing();
        return true;
    }

    /** Clears all buffered caption utterances and dismisses any open sheet (called on leave or shutdown). */
    static void clear() {
        CaptionHistorySheet shown;
        synchronized (HISTORY) {
            HISTORY.clear();
            expiredThrough = issued;
            activeStreamKey = "";
            streamStartMs = 0L;
            shown = openSheet.get();
            openSheet = new WeakReference<>(null);
        }
        if (shown != null) shown.dismissSafe();
    }

    /** Only the in-flight request holds its place. It must not evict a completed line. */
    static Entry reserve(long nowMs) {
        synchronized (HISTORY) {
            if (streamStartMs <= 0L) streamStartMs = nowMs;
            return new Entry(++issued, nowMs - streamStartMs, "", "");
        }
    }

    static void cancelPending() {
        synchronized (HISTORY) {
            expiredThrough = issued;
        }
    }

    /** An order gap can be a different utterance whose translation has not arrived yet. */
    private static boolean repeats(Entry earlier, Entry later) {
        return later.order == Math.max(earlier.through, expiredThrough) + 1
                && earlier.primary.equals(later.primary) && earlier.secondary.equals(later.secondary);
    }

    /** A current utterance still updates the screen when its text is already in history. */
    static boolean record(Entry slot, String primary, String secondary) {
        CaptionHistorySheet shown;
        synchronized (HISTORY) {
            if (slot.order <= expiredThrough) return false;
            int index = HISTORY.size();
            while (index > 0 && HISTORY.get(index - 1).order > slot.order) index--;
            Entry line = new Entry(slot.order, slot.elapsedMs, primary, secondary);
            Entry previous = index > 0 ? HISTORY.get(index - 1) : null;
            if (line.primary.isEmpty() || previous != null && previous.through >= slot.order) return false;
            // Reversed translation completion must keep the earlier timestamp for a repetition.
            Entry next = index < HISTORY.size() ? HISTORY.get(index) : null;
            boolean joinsNext = next != null && repeats(line, next);
            if (joinsNext) line.through = HISTORY.remove(index).through;
            if (previous != null && repeats(previous, line)) {
                previous.through = line.through;
                if (!joinsNext) return true;
            } else {
                if (index == 0 && HISTORY.size() >= MAX_ENTRIES) return false;
                HISTORY.add(index, line);
                if (HISTORY.size() > MAX_ENTRIES) HISTORY.remove(0);
            }
            shown = openSheet.get();
        }
        if (shown != null) shown.refreshIfShowing();
        return true;
    }

    static List<Entry> snapshot() {
        synchronized (HISTORY) {
            return new ArrayList<>(HISTORY);
        }
    }

    private static boolean onUiThread() {
        Looper main = Looper.getMainLooper();
        return main == null || main.getThread() == Thread.currentThread();
    }

    private static void runOnUi(Runnable action) {
        if (onUiThread()) {
            guarded(action);
        } else {
            OnScreen.main().post(() -> guarded(action));
        }
    }

    private static void guarded(Runnable action) {
        try {
            action.run();
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
    }

    private void refreshIfShowing() {
        runOnUi(() -> {
            if (dialog.isShowing()) refreshUi(false);
        });
    }

    private void dismissSafe() {
        runOnUi(() -> {
            if (dialog.isShowing()) dialog.dismiss();
        });
    }

    private boolean isNearBottom() {
        int contentHeight = listContainer.getHeight();
        int viewHeight = scrollView.getHeight();
        if (contentHeight <= viewHeight) return true;
        return (contentHeight - (scrollView.getScrollY() + viewHeight)) <= px(48);
    }

    void refreshUi(boolean forceBottom) {
        boolean stickToBottom = forceBottom || isNearBottom();
        boolean on = LiveCaptions.captionsActive();
        captions.setChecked(on);
        captions.setText(on ? Notice.text("Show captions · On", "字幕を表示　オン")
                : Notice.text("Show captions · Off", "字幕を表示　オフ"));
        styleChip(captions, on);

        boolean translating = LiveCaptions.isTranslating(activity);
        translateChip.setText(translating
                ? Notice.text("Translate: On", "翻訳：オン")
                : Notice.text("Translate: Off", "翻訳：オフ"));
        styleChip(translateChip, false);

        subtitleView.setText(LiveCaptions.modeSummary(activity));
        recapChip.setVisibility(on ? View.VISIBLE : View.GONE);

        List<Entry> entries = snapshot();
        copyAllChip.setVisibility(entries.isEmpty() ? View.GONE : View.VISIBLE);
        clearChip.setVisibility(entries.isEmpty() ? View.GONE : View.VISIBLE);

        listContainer.removeAllViews();
        if (entries.isEmpty()) {
            TextView empty = makeText(
                    Notice.text("Captions spoken during this stream will appear here.",
                            "この配信で認識された字幕がここに並びます。"),
                    14, TEXT_MUTED, false, false);
            empty.setPadding(px(4), px(8), px(4), px(14));
            listContainer.addView(empty, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            return;
        }
        for (Entry entry : entries) {
            listContainer.addView(buildEntryRow(entry), rowParams());
        }
        if (stickToBottom) {
            scrollView.post(() -> guarded(() -> scrollView.fullScroll(View.FOCUS_DOWN)));
        }
    }

    private View buildEntryRow(Entry entry) {
        LinearLayout card = new LinearLayout(activity);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(px(12), px(10), px(12), px(10));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(CARD_BG);
        bg.setCornerRadius(px(12));
        card.setBackground(bg);
        card.setClickable(true);
        card.setFocusable(true);

        TextView time = makeText(entry.timestamp(), 11.5f, TEXT_MUTED, false, true);
        card.addView(time);

        TextView main = makeText(entry.primary, 15, TEXT_PRIMARY, false, false);
        LinearLayout.LayoutParams mainPlace = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        mainPlace.topMargin = px(2);
        card.addView(main, mainPlace);

        if (!entry.secondary.isEmpty()) {
            TextView sub = makeText(entry.secondary, 13, TEXT_SECONDARY, false, false);
            LinearLayout.LayoutParams subPlace = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            subPlace.topMargin = px(2);
            card.addView(sub, subPlace);
        }

        card.setOnClickListener(v -> guarded(() -> {
            v.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
            copyToClipboard(entry.copyText(), "Copied caption", "字幕をコピーしました");
        }));
        return card;
    }

    private void onToggleTapped(View v) {
        v.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
        LiveCaptions.toggleFromMenu();
        refreshUi(false);
    }

    private void onTranslateTapped(View v) {
        v.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
        LiveCaptions.toggleTranslationFromMenu();
        refreshUi(false);
    }

    private void onRecapTapped(View v) {
        v.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
        dialog.dismiss();
        LiveCaptions.requestRecapFromMenu();
    }

    private void onCopyAllTapped(View v) {
        v.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
        List<Entry> entries = snapshot();
        if (entries.isEmpty()) return;
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < entries.size(); i++) {
            if (i > 0) sb.append('\n');
            sb.append(entries.get(i).exportLine());
        }
        copyToClipboard(sb.toString(), "Copied all captions", "すべての字幕をコピーしました");
    }

    private void copyToClipboard(String text, String enNotice, String jaNotice) {
        ClipboardManager cm = (ClipboardManager) activity.getSystemService(Context.CLIPBOARD_SERVICE);
        if (cm != null) cm.setPrimaryClip(ClipData.newPlainText("ViolaTV captions", text));
        Notice.show(activity, enNotice, jaNotice);
    }

    private TextView makeChip() {
        TextView chip = makeText("", 13f, TEXT_PRIMARY, true, false);
        chip.setGravity(Gravity.CENTER);
        chip.setMinHeight(px(48));
        chip.setPadding(px(11), px(7), px(11), px(7));
        chip.setClickable(true);
        chip.setFocusable(true);
        return chip;
    }

    void styleChip(TextView chip, boolean active) {
        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(px(17));
        bg.setColor(active ? ACCENT_BG : CHIP_BG);
        bg.setStroke(Math.max(1, px(1)), active ? ACCENT_BORDER : CHIP_BORDER);
        chip.setBackground(bg);
        chip.setTextColor(active ? ACCENT_TEXT : TEXT_PRIMARY);
    }

    private TextView makeText(String value, float sp, int color, boolean medium, boolean mono) {
        TextView tv = new TextView(activity);
        tv.setText(value);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
        tv.setTextColor(color);
        tv.setTypeface(mono ? Typeface.MONOSPACE
                : Typeface.create(medium ? "sans-serif-medium" : "sans-serif", Typeface.NORMAL));
        return tv;
    }

    private GridLayout.LayoutParams chipParams() {
        GridLayout.LayoutParams lp = new GridLayout.LayoutParams();
        lp.width = 0;
        lp.height = ViewGroup.LayoutParams.WRAP_CONTENT;
        lp.columnSpec = GridLayout.spec(GridLayout.UNDEFINED, GridLayout.FILL, 1f);
        lp.rowSpec = GridLayout.spec(GridLayout.UNDEFINED, GridLayout.FILL);
        int margin = px(3);
        lp.setMargins(margin, margin, margin, margin);
        return lp;
    }

    private LinearLayout.LayoutParams rowParams() {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = px(6);
        return lp;
    }

    private int px(float dp) {
        return Math.round(dp * density);
    }

    static String formatElapsed(long elapsedMs) {
        long totalSec = Math.max(0L, elapsedMs / 1000L);
        long hours = totalSec / 3600L;
        long minutes = (totalSec / 60L) % 60L;
        long seconds = totalSec % 60L;
        return String.format(Locale.ROOT, "%02d:%02d:%02d", hours, minutes, seconds);
    }

    static String clipText(String raw) {
        if (raw == null) return "";
        String trimmed = raw.trim();
        if (trimmed.length() <= MAX_TEXT_CHARS) return trimmed;
        int end = MAX_TEXT_CHARS;
        if (Character.isHighSurrogate(trimmed.charAt(end - 1))) end--;
        return trimmed.substring(0, end) + "…";
    }
}
