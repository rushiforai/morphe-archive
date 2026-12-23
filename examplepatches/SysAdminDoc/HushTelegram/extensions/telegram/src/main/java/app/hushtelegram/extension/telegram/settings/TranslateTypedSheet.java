/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.settings;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.os.Build;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.accessibility.AccessibilityManager;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.PopupWindow;
import android.widget.ScrollView;
import android.widget.TextView;

import app.hushtelegram.extension.shared.L10n;
import app.hushtelegram.extension.shared.Utils;
import app.hushtelegram.extension.telegram.misc.TranslateTyped;

/**
 * What's typed, translated: a sheet over the chat with whose translation it is, the language it's in
 * and the translation, which goes in the message box only from Use this. The language line opens the
 * language list. Closing the sheet leaves the box as it is.
 */
public final class TranslateTypedSheet {
    private TranslateTypedSheet() {}

    /** Tags of its parts, for the tests. */
    static final String LANGUAGE = "hushtelegram_typed_language";
    static final String TEXT = "hushtelegram_typed_text";
    static final String STATUS = "hushtelegram_typed_status";
    static final String USE = "hushtelegram_typed_use";
    static final String RETRY = "hushtelegram_typed_retry";
    static final String PUT_BACK = "hushtelegram_typed_put_back";

    /** How long the way back stays over the message box. The text menu has it for longer. */
    static final int PUT_BACK_MS = 10_000;

    /** Opens the sheet over [activity] and asks the service. */
    public static AlertDialog show(Activity activity, TranslateTyped.Draft draft) {
        Context themed = HushTelegramPreferenceFragment.themed(activity);
        ScreenColors colors = ScreenColors.DEFAULT;
        String title = L10n.t("Your text, translated");
        LinearLayout column = AssistantSheet.column(themed, title, colors);

        TextView from = AssistantSheet.line(themed, null, 14, colors.summary);
        from.setText(L10n.f("From %1$s. Your text changes only if you tap Use this.", L10n.isolate(draft.serviceName())));
        column.addView(from, AssistantSheet.wide(themed, 4));

        TextView language = AssistantSheet.line(themed, LANGUAGE, 14, colors.accent);
        language.setMinHeight(AssistantSheet.dp(themed, 48));
        language.setGravity(Gravity.CENTER_VERTICAL);
        AssistantSheet.button(language);
        column.addView(language, AssistantSheet.wide(themed, 4));

        TextView text = AssistantSheet.line(themed, TEXT, 16, colors.title);
        text.setLineSpacing(AssistantSheet.dp(themed, 3), 1);
        text.setTextDirection(View.TEXT_DIRECTION_FIRST_STRONG);
        text.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
        ScrollView scroll = new ScrollView(themed);
        scroll.setScrollbarFadingEnabled(false);
        scroll.addView(text, new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        LinearLayout.LayoutParams scrollSize = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1);
        scrollSize.topMargin = AssistantSheet.dp(themed, 6);
        column.addView(scroll, scrollSize);

        TextView status = AssistantSheet.line(themed, STATUS, 14, colors.summary);
        status.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
        column.addView(status, AssistantSheet.wide(themed, 10));

        TextView use = AssistantSheet.pill(themed, USE, L10n.t("Use this"), colors);
        TextView retry = AssistantSheet.pill(themed, RETRY, L10n.t("Retry"), colors);
        column.addView(use, AssistantSheet.wide(themed, 20));
        column.addView(retry, AssistantSheet.wide(themed, 20));
        View[] actions = {use, retry};

        AlertDialog dialog = new AlertDialog.Builder(themed).setView(column).create();
        TranslateTyped.Reader reader = new TranslateTyped.Reader() {
            @Override public void done(CharSequence translated, String note) {
                scroll.setVisibility(View.VISIBLE);
                text.setText(translated);
                AssistantSheet.say(status, note, colors.summary);
                AssistantSheet.only(actions, use);
            }

            @Override public void failed(String why) {
                AssistantSheet.say(status, why, colors.error);
                AssistantSheet.only(actions, retry);
            }

            @Override public void dropped() {
                Utils.showToastShort(L10n.t("Stopped. Your text is as you left it."));
                dialog.dismiss();
            }
        };
        Runnable ask = () -> {
            language.setText(L10n.f("Into %1$s. Tap to change.", TranslateTargetPicker.label(draft.language())));
            text.setText("");
            scroll.setVisibility(View.GONE);
            AssistantSheet.say(status, L10n.t("Loading..."), colors.summary);
            AssistantSheet.only(actions);
            draft.start(reader);
        };
        retry.setOnClickListener(tapped -> ask.run());
        use.setOnClickListener(tapped -> {
            draft.use();
            dialog.dismiss();
        });
        language.setOnClickListener(tapped -> {
            if (SettingsLock.refuses()) return;
            TranslateTargetPicker.openForTyped(activity, () -> {
                if (dialog.isShowing()) ask.run();
            });
        });
        AssistantSheet.dock(activity, dialog, column, colors, draft::cancel);
        from.setTextColor(colors.summary);
        language.setTextColor(colors.accent);
        ask.run();
        return dialog;
    }

    /**
     * One button over [box] that puts the first text back, there until it's tapped, the text changes
     * or a few seconds pass.
     */
    public static void offerPutBack(Activity activity, EditText box, Runnable putBack) {
        Context themed = HushTelegramPreferenceFragment.themed(activity);
        TextView pill = AssistantSheet.pill(themed, PUT_BACK, L10n.t("Put back my text"), ScreenColors.DEFAULT);
        pill.setTextSize(14);
        PopupWindow bar = new PopupWindow(pill, ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, false);
        Runnable close = bar::dismiss;
        TextWatcher changed = new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence text, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence text, int start, int before, int count) {}
            @Override public void afterTextChanged(Editable text) {
                bar.dismiss();
            }
        };
        View.OnAttachStateChangeListener gone = new View.OnAttachStateChangeListener() {
            @Override public void onViewAttachedToWindow(View view) {}
            @Override public void onViewDetachedFromWindow(View view) {
                bar.dismiss();
            }
        };
        bar.setOnDismissListener(() -> {
            box.removeCallbacks(close);
            box.removeOnAttachStateChangeListener(gone);
            // Not while the text's own listeners are being told of a change.
            box.post(() -> box.removeTextChangedListener(changed));
        });
        pill.setOnClickListener(tapped -> {
            bar.dismiss();
            putBack.run();
        });
        pill.measure(View.MeasureSpec.UNSPECIFIED, View.MeasureSpec.UNSPECIFIED);
        bar.showAsDropDown(box, 0, -box.getHeight() - pill.getMeasuredHeight() - AssistantSheet.dp(themed, 12), Gravity.START);
        box.addTextChangedListener(changed);
        box.addOnAttachStateChangeListener(gone);
        AccessibilityManager reading = activity.getSystemService(AccessibilityManager.class);
        boolean longer = Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q && reading != null;
        box.postDelayed(close, longer ? reading.getRecommendedTimeoutMillis(PUT_BACK_MS,
                AccessibilityManager.FLAG_CONTENT_TEXT | AccessibilityManager.FLAG_CONTENT_CONTROLS) : PUT_BACK_MS);
    }
}
