/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.settings;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import app.hushtelegram.extension.shared.L10n;
import app.hushtelegram.extension.telegram.misc.Assistant;

/**
 * Ask assistant's answer (#133): a sheet from the bottom of the chat with the prompt's name, whose
 * answer it is, the answer as it comes in, and Copy and Put in the message box once it's there.
 * The first time messages would go to an address it says so and waits for Send.
 *
 * <p>Closing it any way there is ends the request.
 */
public final class AssistantSheet {
    private AssistantSheet() {}

    /** Tags of its parts, for the tests. */
    static final String TITLE = "hushtelegram_assistant_title";
    static final String FROM = "hushtelegram_assistant_from";
    static final String TEXT = "hushtelegram_assistant_text";
    static final String STATUS = "hushtelegram_assistant_status";
    static final String SEND = "hushtelegram_assistant_send";
    static final String RETRY = "hushtelegram_assistant_retry";
    static final String COPY = "hushtelegram_assistant_copy";
    static final String DRAFT = "hushtelegram_assistant_draft";

    /** Opens the sheet over [activity] and asks, unless the person has to be told first. */
    public static AlertDialog show(Activity activity, Assistant.Question question) {
        Context themed = HushTelegramPreferenceFragment.themed(activity);
        ScreenColors colors = ScreenColors.DEFAULT;
        LinearLayout column = column(themed, question.title(), colors);

        TextView from = line(themed, FROM, 14, colors.summary);
        from.setText(L10n.f("From %1$s. Only you can see this.", L10n.isolate(question.serviceName())));
        column.addView(from, wide(themed, 4));

        TextView text = line(themed, TEXT, 16, colors.title);
        text.setLineSpacing(dp(themed, 3), 1);
        // The answer's own language decides which side it starts on.
        text.setTextDirection(View.TEXT_DIRECTION_FIRST_STRONG);
        // Only the text gives way when the answer is longer than the screen, never the buttons under it.
        ScrollView scroll = new ScrollView(themed);
        scroll.setScrollbarFadingEnabled(false);
        scroll.addView(text, new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        LinearLayout.LayoutParams scrollSize = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1);
        scrollSize.topMargin = dp(themed, 14);
        column.addView(scroll, scrollSize);

        TextView status = line(themed, STATUS, 14, colors.summary);
        status.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
        column.addView(status, wide(themed, 10));

        TextView send = pill(themed, SEND, L10n.t("Send"), colors);
        TextView retry = pill(themed, RETRY, L10n.t("Retry"), colors);
        TextView draft = pill(themed, DRAFT, L10n.t("Put in the message box"), colors);
        TextView copy = pill(themed, COPY, L10n.t("Copy"), colors);
        column.addView(send, wide(themed, 20));
        column.addView(retry, wide(themed, 20));
        column.addView(draft, wide(themed, 20));
        column.addView(copy, wide(themed, 10));

        AlertDialog dialog = new AlertDialog.Builder(themed).setView(column).create();
        String[] answer = {""};
        View[] actions = {send, retry, draft, copy};
        Assistant.Reader reader = new Assistant.Reader() {
            @Override public void grew(String soFar) {
                text.setText(soFar);
                scroll.setVisibility(View.VISIBLE);
            }

            @Override public void done(String whole, boolean cutShort) {
                answer[0] = whole;
                scroll.setVisibility(View.VISIBLE);
                // Read out once, when it's all there, not at every piece.
                text.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
                text.setText(whole);
                text.setTextIsSelectable(true);
                String note = question.note();
                say(status, !cutShort ? note : note.isEmpty() ? L10n.t("The answer stopped early.")
                        : L10n.t("The answer stopped early.") + " " + note, colors.summary);
                only(actions, question.sendable() ? new View[]{draft, copy} : new View[]{copy});
            }

            @Override public void failed(String why) {
                text.setText("");
                scroll.setVisibility(View.GONE);
                say(status, why, colors.error);
                only(actions, retry);
            }
        };
        Runnable ask = () -> {
            text.setText("");
            scroll.setVisibility(View.GONE);
            say(status, L10n.t("Loading..."), colors.summary);
            only(actions);
            question.start(reader);
        };
        send.setOnClickListener(tapped -> {
            question.agree();
            ask.run();
        });
        retry.setOnClickListener(tapped -> ask.run());
        copy.setOnClickListener(tapped -> question.copy(activity, answer[0]));
        draft.setOnClickListener(tapped -> {
            if (question.draft(activity, answer[0])) dialog.dismiss();
        });

        dock(activity, dialog, column, colors, question::cancel);
        from.setTextColor(colors.summary);

        if (question.needsNotice()) {
            String host = L10n.isolate(question.host());
            text.setText(question.unread()
                    ? L10n.f("This chat's unread messages leave this phone with their senders' names and go to %1$s, the service you "
                            + "set up. What the service does with them is up to whoever runs it.", host)
                    : question.files()
                    ? L10n.f("The pictures or files you picked leave this phone with their text and go to %1$s, the service you set up. With more "
                            + "than one message, the senders' names go too. What the service does with it is up to whoever runs it.", host)
                    : L10n.f("The text you picked leaves this phone and goes to %1$s, the service you set up. With more than one "
                            + "message, the senders' names go too. What the service does with it is up to whoever runs it.", host));
            say(status, "", colors.summary);
            only(actions, send);
        } else {
            ask.run();
        }
        return dialog;
    }

    /** A sheet's column, with the grip and [title] at its top. */
    static LinearLayout column(Context themed, String title, ScreenColors colors) {
        LinearLayout column = new LinearLayout(themed);
        column.setOrientation(LinearLayout.VERTICAL);
        column.setPaddingRelative(dp(themed, 24), dp(themed, 10), dp(themed, 24), dp(themed, 20));
        column.setAccessibilityPaneTitle(title);

        // The grip that says it's a sheet. Decoration only.
        View grip = new View(themed);
        GradientDrawable bar = new GradientDrawable();
        bar.setColor(colors.divider);
        bar.setCornerRadius(dp(themed, 2));
        grip.setBackground(bar);
        grip.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        LinearLayout.LayoutParams gripSize = new LinearLayout.LayoutParams(dp(themed, 36), dp(themed, 4));
        gripSize.gravity = Gravity.CENTER_HORIZONTAL;
        gripSize.bottomMargin = dp(themed, 18);
        column.addView(grip, gripSize);

        TextView heading = line(themed, TITLE, 20, colors.title);
        heading.setText(title);
        heading.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));
        heading.setAccessibilityHeading(true);
        column.addView(heading, wide(themed, 0));
        return column;
    }

    /** Shows [dialog], whose view is [column], along the bottom of [activity]. [gone] runs once it's gone, however it went. */
    static void dock(Activity activity, AlertDialog dialog, View column, ScreenColors colors, Runnable gone) {
        // A dialog that goes with its screen never says it was dismissed, so its view leaving counts too.
        dialog.setOnDismissListener(dismissed -> gone.run());
        column.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
            @Override public void onViewAttachedToWindow(View view) {}

            @Override public void onViewDetachedFromWindow(View view) {
                gone.run();
            }
        });
        dialog.setCanceledOnTouchOutside(true);
        dialog.show();
        ScreenColors.dialog(dialog);
        Window window = dialog.getWindow();
        if (window != null) {
            Context themed = column.getContext();
            GradientDrawable sheet = new GradientDrawable();
            sheet.setColor(colors.dialog);
            float round = dp(themed, 20);
            sheet.setCornerRadii(new float[]{round, round, round, round, 0, 0, 0, 0});
            window.setBackgroundDrawable(sheet);
            window.setGravity(Gravity.BOTTOM);
            window.setLayout(ScreenColors.sheetWidth(themed), ViewGroup.LayoutParams.WRAP_CONTENT);
            window.setWindowAnimations(android.R.style.Animation_InputMethod);
            // A chat that can't be screenshotted stays that way under its answer.
            if ((activity.getWindow().getAttributes().flags & WindowManager.LayoutParams.FLAG_SECURE) != 0) {
                window.addFlags(WindowManager.LayoutParams.FLAG_SECURE);
            }
        }
        // The dialog's own frame keeps a margin round a custom view; the sheet's text has its own.
        if (column.getParent() instanceof ViewGroup) ((ViewGroup) column.getParent()).setPadding(0, 0, 0, 0);
    }

    static void say(TextView status, String what, int color) {
        status.setTextColor(color);
        status.setText(what);
        status.setVisibility(what.isEmpty() ? View.GONE : View.VISIBLE);
    }

    /** Shows [shown] of [all] and nothing else. */
    static void only(View[] all, View... shown) {
        for (View each : all) {
            boolean show = false;
            for (View one : shown) show |= one == each;
            each.setVisibility(show ? View.VISIBLE : View.GONE);
        }
    }

    static TextView line(Context context, String tag, int size, int color) {
        TextView line = new TextView(context);
        line.setTag(tag);
        line.setTextColor(color);
        line.setTextSize(TypedValue.COMPLEX_UNIT_SP, size);
        return line;
    }

    static TextView pill(Context context, String tag, String label, ScreenColors colors) {
        TextView pill = line(context, tag, 16, colors.onAccent);
        pill.setText(label);
        pill.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        pill.setGravity(Gravity.CENTER);
        pill.setMinHeight(dp(context, 48));
        pill.setMinimumHeight(dp(context, 48));
        pill.setPaddingRelative(dp(context, 16), dp(context, 12), dp(context, 16), dp(context, 12));
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(colors.accent);
        shape.setCornerRadius(dp(context, 24));
        shape.setStroke(dp(context, 2), colors.interactionOutline(colors.accent));
        pill.setBackground(new RippleDrawable(ScreenColors.interactionRipple(colors.onAccent), shape, null).mutate());
        button(pill);
        return pill;
    }

    /** Text that's tapped, read out as the button it is. */
    static void button(TextView text) {
        text.setFocusable(true);
        text.setClickable(true);
        text.setAccessibilityDelegate(new View.AccessibilityDelegate() {
            @Override
            public void onInitializeAccessibilityNodeInfo(View host, AccessibilityNodeInfo info) {
                super.onInitializeAccessibilityNodeInfo(host, info);
                info.setClassName(Button.class.getName());
            }
        });
    }

    static LinearLayout.LayoutParams wide(Context context, int above) {
        LinearLayout.LayoutParams size = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        size.topMargin = dp(context, above);
        return size;
    }

    static int dp(Context context, int value) {
        return Math.round(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, value,
                context.getResources().getDisplayMetrics()));
    }
}
