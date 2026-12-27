package dev.electroundead.gboardvoice;

import android.app.Dialog;
import android.content.Context;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.inputmethodservice.InputMethodService;
import android.os.Handler;
import android.os.Looper;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

public final class VoiceDictationOverlay {
    private static final String TAG_MODAL = "gigaam_dictation_modal";
    private static final String TAG_TITLE = "gigaam_dictation_title";
    private static final String TAG_HINT = "gigaam_dictation_hint";
    private static final String TAG_STATUS = "gigaam_dictation_status";
    private static final String TAG_PREVIEW = "gigaam_dictation_preview";
    private static final String TAG_PREVIEW_SCROLL = "gigaam_dictation_preview_scroll";
    private static final String TAG_LEVEL = "gigaam_dictation_level";
    private static final String TAG_PAUSE = "gigaam_dictation_pause";
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    private VoiceDictationOverlay() {}

    public static void show(InputMethodService ims) {
        show(ims, false, true, false);
    }

    public static void show(InputMethodService ims, boolean streamMode, boolean localStreamSupported) {
        show(ims, streamMode, localStreamSupported, false);
    }

    public static void show(InputMethodService ims, boolean streamMode, boolean localStreamSupported, boolean pushToTalk) {
        if (ims == null) return;
        MAIN.post(() -> {
            try {
                Dialog window = ims.getWindow();
                if (window == null || window.getWindow() == null) return;
                View decorView = window.getWindow().getDecorView();
                if (!(decorView instanceof ViewGroup)) return;
                ViewGroup decor = (ViewGroup) decorView;
                View existing = decor.findViewWithTag(TAG_MODAL);
                if (existing != null && existing.getParent() instanceof ViewGroup) {
                    ((ViewGroup) existing.getParent()).removeView(existing);
                }
                FrameLayout host = findBestFrameHost(decor);
                if (host == null) return;

                if (pushToTalk) {
                    showCompactPushToTalk(ims, host, streamMode && localStreamSupported);
                    return;
                }

                String provider = VoiceSettings.getProvider(ims);
                String engineName;
                if (VoiceSettings.PROVIDER_ELEVENLABS.equals(provider)) {
                    engineName = "ElevenLabs";
                } else if (VoiceSettings.PROVIDER_DEEPGRAM.equals(provider)) {
                    engineName = "Deepgram";
                } else if (VoiceSettings.PROVIDER_GROQ.equals(provider)) {
                    engineName = "Groq Whisper";
                } else {
                    engineName = "GigaAM";
                }
                String titleText = streamMode
                        ? (engineName + " \u00b7 \u0441\u0442\u0440\u0438\u043c")
                        : ("\u0414\u0438\u043a\u0442\u043e\u0432\u043a\u0430 " + engineName);
                String hintText = streamMode
                        ? (localStreamSupported
                                ? "Текст обновляется во время речи, вставка по «Готово»."
                                : "Для облачного движка текст появится после «Готово».")
                        : "Говорите и нажмите «Готово» для вставки.";

                boolean dark = isDark(ims);
                int textPrimary = dark ? 0xFFF2F4F7 : 0xFF14161A;
                int textSecondary = dark ? 0xFF9EA4B0 : 0xFF667085;
                int cardColor = dark ? 0xFF1B1D21 : 0xFFFFFFFF;
                int strokeColor = dark ? 0x555A9BFF : 0x3D5A9BFF;
                int previewBgColor = dark ? 0xFF252830 : 0xFFF3F5F8;
                int accent = 0xFF5A9BFF;

                FrameLayout modal = new FrameLayout(ims);
                modal.setTag(TAG_MODAL);
                modal.setClickable(false);
                modal.setFocusable(false);
                modal.setElevation(dp(ims, 24));

                LinearLayout card = new LinearLayout(ims);
                card.setOrientation(LinearLayout.VERTICAL);
                card.setGravity(Gravity.CENTER_HORIZONTAL);
                card.setClickable(true);
                card.setElevation(dp(ims, 12));
                card.setPadding(dp(ims, 16), dp(ims, 12), dp(ims, 16), dp(ims, 10));
                GradientDrawable cardBg = new GradientDrawable();
                cardBg.setColor(cardColor);
                cardBg.setCornerRadius(dp(ims, 20));
                cardBg.setStroke(dp(ims, 1), strokeColor);
                card.setBackground(cardBg);

                LinearLayout headerRow = new LinearLayout(ims);
                headerRow.setOrientation(LinearLayout.HORIZONTAL);
                headerRow.setGravity(Gravity.CENTER_VERTICAL);

                TextView title = new TextView(ims);
                title.setTag(TAG_TITLE);
                title.setText(titleText);
                title.setTextColor(textPrimary);
                title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
                title.setTypeface(Typeface.DEFAULT_BOLD);
                title.setGravity(Gravity.START | Gravity.CENTER_VERTICAL);
                title.setSingleLine(true);
                title.setEllipsize(android.text.TextUtils.TruncateAt.END);
                headerRow.addView(title, new LinearLayout.LayoutParams(
                        0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

                TextView status = new TextView(ims);
                status.setTag(TAG_STATUS);
                status.setText("Слушаю… 0 с");
                status.setTextColor(accent);
                status.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
                status.setTypeface(Typeface.DEFAULT_BOLD);
                status.setSingleLine(true);
                LinearLayout.LayoutParams statusLp = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
                statusLp.leftMargin = dp(ims, 8);
                headerRow.addView(status, statusLp);

                card.addView(headerRow, new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));

                TextView hint = new TextView(ims);
                hint.setTag(TAG_HINT);
                hint.setText(hintText);
                hint.setTextColor(textSecondary);
                hint.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
                hint.setGravity(Gravity.START);
                LinearLayout.LayoutParams hintLp = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
                hintLp.topMargin = dp(ims, 4);
                card.addView(hint, hintLp);

                android.widget.ScrollView previewScroll = new android.widget.ScrollView(ims);
                previewScroll.setTag(TAG_PREVIEW_SCROLL);
                previewScroll.setFillViewport(false);
                previewScroll.setVerticalScrollBarEnabled(true);
                GradientDrawable previewBg = new GradientDrawable();
                previewBg.setColor(previewBgColor);
                previewBg.setCornerRadius(dp(ims, 12));
                previewScroll.setBackground(previewBg);
                previewScroll.setVisibility(streamMode ? View.VISIBLE : View.GONE);

                TextView preview = new TextView(ims);
                preview.setTag(TAG_PREVIEW);
                preview.setText("");
                preview.setHint(localStreamSupported ? "Предпросмотр появится здесь…" : "Ожидание завершения записи…");
                preview.setHintTextColor(textSecondary);
                preview.setTextColor(textPrimary);
                preview.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
                preview.setGravity(Gravity.START | Gravity.TOP);
                preview.setPadding(dp(ims, 10), dp(ims, 6), dp(ims, 10), dp(ims, 6));
                previewScroll.addView(preview, new FrameLayout.LayoutParams(
                        FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.WRAP_CONTENT));
                LinearLayout.LayoutParams previewLp = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT, dp(ims, 62));
                previewLp.topMargin = dp(ims, 6);
                card.addView(previewScroll, previewLp);

                ProgressBar level = new ProgressBar(
                        ims, null, android.R.attr.progressBarStyleHorizontal);
                level.setTag(TAG_LEVEL);
                level.setMax(100);
                level.setProgress(0);
                level.setProgressTintList(ColorStateList.valueOf(accent));
                level.setProgressBackgroundTintList(ColorStateList.valueOf(
                        dark ? 0xFF2A2D33 : 0xFFE3E6EC));
                LinearLayout.LayoutParams levelLp = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT, dp(ims, 6));
                levelLp.topMargin = dp(ims, 8);
                card.addView(level, levelLp);

                LinearLayout actions = new LinearLayout(ims);
                actions.setOrientation(LinearLayout.HORIZONTAL);
                actions.setGravity(Gravity.CENTER);

                TextView pause = new TextView(ims);
                pause.setTag(TAG_PAUSE);
                pause.setText("Пауза");
                pause.setTextColor(accent);
                pause.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
                pause.setTypeface(Typeface.DEFAULT_BOLD);
                pause.setGravity(Gravity.CENTER);
                pause.setClickable(true);
                pause.setFocusable(false);
                GradientDrawable pauseBg = new GradientDrawable();
                pauseBg.setColor(dark ? 0xFF2A3140 : 0xFFE7EEFF);
                pauseBg.setCornerRadius(dp(ims, 14));
                pause.setBackground(pauseBg);
                pause.setOnClickListener(v -> VoiceRuntime.togglePauseFromOverlay());
                LinearLayout.LayoutParams pauseLp = new LinearLayout.LayoutParams(
                        0, dp(ims, 40), 1f);
                pauseLp.rightMargin = dp(ims, 8);
                actions.addView(pause, pauseLp);

                TextView done = new TextView(ims);
                done.setText("Готово");
                done.setTextColor(0xFFFFFFFF);
                done.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
                done.setTypeface(Typeface.DEFAULT_BOLD);
                done.setGravity(Gravity.CENTER);
                done.setClickable(true);
                done.setFocusable(false);
                GradientDrawable doneBg = new GradientDrawable();
                doneBg.setColor(accent);
                doneBg.setCornerRadius(dp(ims, 14));
                done.setBackground(doneBg);
                done.setOnClickListener(v -> VoiceRuntime.stopDictationFromOverlay());
                LinearLayout.LayoutParams doneLp = new LinearLayout.LayoutParams(
                        0, dp(ims, 40), 1f);
                doneLp.leftMargin = dp(ims, 8);
                actions.addView(done, doneLp);

                LinearLayout.LayoutParams actionsLp = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
                actionsLp.topMargin = dp(ims, 10);
                card.addView(actions, actionsLp);

                TextView cancel = new TextView(ims);
                cancel.setText("Отмена");
                cancel.setTextColor(textSecondary);
                cancel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
                cancel.setGravity(Gravity.CENTER);
                cancel.setClickable(true);
                cancel.setFocusable(false);
                cancel.setPadding(dp(ims, 12), dp(ims, 6), dp(ims, 12), dp(ims, 2));
                cancel.setOnClickListener(v -> VoiceRuntime.cancelDictationFromOverlay());
                LinearLayout.LayoutParams cancelLp = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
                cancelLp.topMargin = dp(ims, 2);
                card.addView(cancel, cancelLp);

                FrameLayout.LayoutParams cardLp = new FrameLayout.LayoutParams(
                        FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.WRAP_CONTENT);
                cardLp.gravity = Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL;
                cardLp.leftMargin = dp(ims, 10);
                cardLp.rightMargin = dp(ims, 10);
                cardLp.bottomMargin = dp(ims, 8);
                modal.addView(card, cardLp);
                host.addView(modal, new FrameLayout.LayoutParams(
                        FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));
                modal.bringToFront();
            } catch (Throwable ignored) {}
        });
    }


    private static final String TAG_PTT_HINT = "gigaam_dictation_ptt_hint";

    private static void showCompactPushToTalk(InputMethodService ims, FrameLayout host, boolean showStreamPreview) {
        boolean dark = isDark(ims);
        int textPrimary = dark ? 0xFFF2F4F7 : 0xFF14161A;
        int textSecondary = dark ? 0xFF9EA4B0 : 0xFF667085;
        int cardColor = dark ? 0xFF1F2229 : 0xFFFFFFFF;
        int strokeColor = dark ? 0x665A9BFF : 0x4D5A9BFF;
        int previewBgColor = dark ? 0xFF282C35 : 0xFFF3F5F8;
        int accent = 0xFF5A9BFF;

        FrameLayout container = new FrameLayout(ims);
        container.setTag(TAG_MODAL);
        container.setClickable(false);
        container.setFocusable(false);

        LinearLayout card = new LinearLayout(ims);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(ims, 14), dp(ims, 11), dp(ims, 14), dp(ims, 11));
        GradientDrawable cardBg = new GradientDrawable();
        cardBg.setColor(cardColor);
        cardBg.setCornerRadius(dp(ims, 18));
        cardBg.setStroke(dp(ims, 1), strokeColor);
        card.setBackground(cardBg);
        card.setElevation(dp(ims, 6));

        LinearLayout row = new LinearLayout(ims);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);

        View dot = new View(ims);
        GradientDrawable dotBg = new GradientDrawable();
        dotBg.setShape(GradientDrawable.OVAL);
        dotBg.setColor(accent);
        dot.setBackground(dotBg);
        LinearLayout.LayoutParams dotLp = new LinearLayout.LayoutParams(dp(ims, 9), dp(ims, 9));
        dotLp.rightMargin = dp(ims, 8);
        row.addView(dot, dotLp);

        TextView status = new TextView(ims);
        status.setTag(TAG_STATUS);
        status.setText("Слушаю… 0 с");
        status.setTextColor(textPrimary);
        status.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        status.setTypeface(Typeface.DEFAULT_BOLD);
        status.setSingleLine(true);
        row.addView(status, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT));

        ProgressBar level = new ProgressBar(
                ims, null, android.R.attr.progressBarStyleHorizontal);
        level.setTag(TAG_LEVEL);
        level.setMax(100);
        level.setProgress(0);
        level.setProgressTintList(ColorStateList.valueOf(accent));
        level.setProgressBackgroundTintList(ColorStateList.valueOf(
                dark ? 0xFF2D313B : 0xFFE3E6EC));
        LinearLayout.LayoutParams levelLp = new LinearLayout.LayoutParams(0, dp(ims, 6), 1f);
        levelLp.leftMargin = dp(ims, 12);
        levelLp.rightMargin = dp(ims, 10);
        row.addView(level, levelLp);

        TextView hint = new TextView(ims);
        hint.setTag(TAG_PTT_HINT);
        hint.setText("Отпустите пробел");
        hint.setTextColor(textSecondary);
        hint.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
        hint.setSingleLine(true);
        row.addView(hint, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT));

        card.addView(row, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));

        if (showStreamPreview) {
            android.widget.ScrollView previewScroll = new android.widget.ScrollView(ims);
            previewScroll.setTag(TAG_PREVIEW_SCROLL);
            previewScroll.setFillViewport(false);
            previewScroll.setVerticalScrollBarEnabled(false);
            GradientDrawable previewBg = new GradientDrawable();
            previewBg.setColor(previewBgColor);
            previewBg.setCornerRadius(dp(ims, 10));
            previewScroll.setBackground(previewBg);
            previewScroll.setVisibility(View.GONE);

            TextView preview = new TextView(ims);
            preview.setTag(TAG_PREVIEW);
            preview.setText("");
            preview.setTextColor(textPrimary);
            preview.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
            preview.setGravity(Gravity.START | Gravity.TOP);
            preview.setPadding(dp(ims, 10), dp(ims, 5), dp(ims, 10), dp(ims, 5));
            previewScroll.addView(preview, new FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.WRAP_CONTENT));

            LinearLayout.LayoutParams previewLp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, dp(ims, 44));
            previewLp.topMargin = dp(ims, 6);
            card.addView(previewScroll, previewLp);
        }

        int keyboardTopInHost = findKeyboardTopInHost(ims, host);
        FrameLayout.LayoutParams cardLp = new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.WRAP_CONTENT);
        cardLp.gravity = Gravity.TOP | Gravity.CENTER_HORIZONTAL;
        cardLp.leftMargin = dp(ims, 10);
        cardLp.rightMargin = dp(ims, 10);
        cardLp.topMargin = keyboardTopInHost + dp(ims, 4);
        container.addView(card, cardLp);

        FrameLayout.LayoutParams containerLp = new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT);
        host.addView(container, containerLp);
    }

    private static int findKeyboardTopInHost(InputMethodService ims, FrameLayout host) {
        int[] hostLoc = new int[2];
        host.getLocationOnScreen(hostLoc);
        int hostHeight = host.getHeight();

        // Search for Gboard's keyboard header / area view to anchor right over its top strip.
        int best = findNamedViewTop(host, hostLoc[1], hostHeight, new String[]{
                "keyboard_header_view_holder",
                "keyboard_area",
                "keyboard_holder",
                "key_pos_header_voice",
                "key_pos_header_access_points_menu"
        });
        if (best >= 0) return best;

        // Fallback: smallest top of any shown SoftKeyView (id starting with key_pos_) minus header height.
        int minKeyTop = findMinPrefixViewTop(host, hostLoc[1], hostHeight, "key_pos_");
        if (minKeyTop >= 0) {
            return Math.max(0, minKeyTop - dp(ims, 48));
        }

        // Last-resort fallback: place near bottom above typical keyboard height.
        return Math.max(0, hostHeight - dp(ims, 290));
    }

    private static int findNamedViewTop(View root, int hostTopOnScreen, int hostHeight, String[] names) {
        if (root == null || !root.isShown() || root.getHeight() <= 0) return -1;
        int id = root.getId();
        if (id != View.NO_ID) {
            try {
                String entry = root.getResources().getResourceEntryName(id);
                for (String n : names) {
                    if (n.equals(entry)) {
                        int[] loc = new int[2];
                        root.getLocationOnScreen(loc);
                        int rel = loc[1] - hostTopOnScreen;
                        if (rel > dp(root.getContext(), 40) && rel < hostHeight - dp(root.getContext(), 40)) {
                            return rel;
                        }
                    }
                }
            } catch (Throwable ignored) {}
        }
        if (root instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) root;
            for (int i = 0; i < vg.getChildCount(); i++) {
                int found = findNamedViewTop(vg.getChildAt(i), hostTopOnScreen, hostHeight, names);
                if (found >= 0) return found;
            }
        }
        return -1;
    }

    private static int findMinPrefixViewTop(View root, int hostTopOnScreen, int hostHeight, String prefix) {
        if (root == null || !root.isShown() || root.getHeight() <= 0) return -1;
        int best = -1;
        int id = root.getId();
        if (id != View.NO_ID) {
            try {
                String entry = root.getResources().getResourceEntryName(id);
                if (entry != null && entry.startsWith(prefix)) {
                    int[] loc = new int[2];
                    root.getLocationOnScreen(loc);
                    int rel = loc[1] - hostTopOnScreen;
                    if (rel > dp(root.getContext(), 40) && rel < hostHeight - dp(root.getContext(), 20)) {
                        best = rel;
                    }
                }
            } catch (Throwable ignored) {}
        }
        if (root instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) root;
            for (int i = 0; i < vg.getChildCount(); i++) {
                int childTop = findMinPrefixViewTop(vg.getChildAt(i), hostTopOnScreen, hostHeight, prefix);
                if (childTop >= 0 && (best < 0 || childTop < best)) {
                    best = childTop;
                }
            }
        }
        return best;
    }

    public static void updateLevel(InputMethodService ims, int level, long elapsedMs) {
        if (ims == null) return;
        MAIN.post(() -> {
            try {
                if (!VoiceRuntime.isRecording() || VoiceRuntime.isPaused()) return;
                Dialog window = ims.getWindow();
                if (window == null || window.getWindow() == null) return;
                View decorView = window.getWindow().getDecorView();
                if (!(decorView instanceof ViewGroup)) return;
                View modal = ((ViewGroup) decorView).findViewWithTag(TAG_MODAL);
                if (modal == null) return;
                View bar = modal.findViewWithTag(TAG_LEVEL);
                if (bar instanceof ProgressBar) {
                    ((ProgressBar) bar).setProgress(Math.max(0, Math.min(100, level)));
                }
                View status = modal.findViewWithTag(TAG_STATUS);
                if (status instanceof TextView) {
                    ((TextView) status).setText("Слушаю… " + formatElapsed(elapsedMs));
                }
            } catch (Throwable ignored) {}
        });
    }

    public static void setPaused(InputMethodService ims, boolean paused, long elapsedMs) {
        if (ims == null) return;
        MAIN.post(() -> {
            try {
                Dialog window = ims.getWindow();
                if (window == null || window.getWindow() == null) return;
                View decorView = window.getWindow().getDecorView();
                if (!(decorView instanceof ViewGroup)) return;
                View modal = ((ViewGroup) decorView).findViewWithTag(TAG_MODAL);
                if (modal == null) return;
                View status = modal.findViewWithTag(TAG_STATUS);
                if (status instanceof TextView) {
                    ((TextView) status).setText(
                            (paused ? "Пауза · " : "Слушаю… ") + formatElapsed(elapsedMs));
                }
                View bar = modal.findViewWithTag(TAG_LEVEL);
                if (bar instanceof ProgressBar && paused) {
                    ((ProgressBar) bar).setProgress(0);
                }
                View pause = modal.findViewWithTag(TAG_PAUSE);
                if (pause instanceof TextView) {
                    ((TextView) pause).setText(paused ? "Продолжить" : "Пауза");
                }
            } catch (Throwable ignored) {}
        });
    }

    private static String formatElapsed(long elapsedMs) {
        long totalSec = Math.max(0L, elapsedMs / 1000L);
        if (totalSec < 60L) return totalSec + " с";
        long rem = totalSec % 60L;
        return (totalSec / 60L) + ":" + (rem < 10L ? "0" : "") + rem;
    }

    public static void updateTranscript(InputMethodService ims, String text) {
        if (ims == null) return;
        MAIN.post(() -> {
            try {
                Dialog window = ims.getWindow();
                if (window == null || window.getWindow() == null) return;
                View decorView = window.getWindow().getDecorView();
                if (!(decorView instanceof ViewGroup)) return;
                View modal = ((ViewGroup) decorView).findViewWithTag(TAG_MODAL);
                if (modal == null) return;
                View scrollView = modal.findViewWithTag(TAG_PREVIEW_SCROLL);
                if (scrollView != null) {
                    scrollView.setVisibility(View.VISIBLE);
                }
                View preview = modal.findViewWithTag(TAG_PREVIEW);
                if (preview instanceof TextView) {
                    TextView tv = (TextView) preview;
                    tv.setText(text == null ? "" : text);
                    tv.setVisibility(View.VISIBLE);
                }
                if (scrollView instanceof android.widget.ScrollView) {
                    final android.widget.ScrollView sv = (android.widget.ScrollView) scrollView;
                    sv.post(() -> sv.fullScroll(View.FOCUS_DOWN));
                }
            } catch (Throwable ignored) {}
        });
    }

    public static void setStatus(InputMethodService ims, String text) {
        if (ims == null) return;
        MAIN.post(() -> {
            try {
                Dialog window = ims.getWindow();
                if (window == null || window.getWindow() == null) return;
                View decorView = window.getWindow().getDecorView();
                if (!(decorView instanceof ViewGroup)) return;
                View modal = ((ViewGroup) decorView).findViewWithTag(TAG_MODAL);
                if (modal == null) return;
                View status = modal.findViewWithTag(TAG_STATUS);
                if (status instanceof TextView) ((TextView) status).setText(text);
                if (text != null && text.startsWith("Распознаю")) {
                    View pttHint = modal.findViewWithTag(TAG_PTT_HINT);
                    if (pttHint != null) {
                        pttHint.setVisibility(View.GONE);
                    }
                    View bar = modal.findViewWithTag(TAG_LEVEL);
                    if (bar instanceof ProgressBar) {
                        ProgressBar pb = (ProgressBar) bar;
                        pb.setIndeterminateTintList(ColorStateList.valueOf(0xFF5A9BFF));
                        pb.setIndeterminate(true);
                    }
                }
            } catch (Throwable ignored) {}
        });
    }

    public static void dismiss(InputMethodService ims) {
        if (ims == null) return;
        MAIN.post(() -> {
            try {
                Dialog window = ims.getWindow();
                if (window == null || window.getWindow() == null) return;
                View decorView = window.getWindow().getDecorView();
                if (!(decorView instanceof ViewGroup)) return;
                View modal = ((ViewGroup) decorView).findViewWithTag(TAG_MODAL);
                if (modal != null && modal.getParent() instanceof ViewGroup) {
                    ((ViewGroup) modal.getParent()).removeView(modal);
                }
            } catch (Throwable ignored) {}
        });
    }

    private static FrameLayout findBestFrameHost(ViewGroup root) {
        if (root == null) return null;
        View inputArea = root.findViewById(android.R.id.inputArea);
        if (inputArea instanceof FrameLayout) return (FrameLayout) inputArea;
        if (root instanceof FrameLayout) return (FrameLayout) root;
        for (int i = 0; i < root.getChildCount(); i++) {
            View child = root.getChildAt(i);
            if (child instanceof FrameLayout) return (FrameLayout) child;
        }
        return null;
    }

    private static boolean isDark(Context ctx) {
        int mode = ctx.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
        return mode == Configuration.UI_MODE_NIGHT_YES;
    }

    private static int dp(Context ctx, int value) {
        return Math.round(value * ctx.getResources().getDisplayMetrics().density);
    }
}
