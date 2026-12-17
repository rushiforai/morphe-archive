/*
 * Copyright (C) 2026 Proteus Patches
 *
 * GPL-3.0-only. See LICENSE for details.
 */

package app.template.extension.extension;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.ContextWrapper;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.text.Editable;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.PopupWindow;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.WeakHashMap;

/**
 * Attaches a "Flirt" quick-picker to Instagram's comment composer so users can
 * select from multiple reel-relevant flirty comment lines from a girl's POV.
 */
@SuppressWarnings("unused")
public final class InstagramReelsFlirtyComments {
    private static final String TAG_TRIGGER = "proteus_reels_flirty_trigger";
    private static final Set<EditText> ATTACHED_COMPOSERS =
            Collections.newSetFromMap(new WeakHashMap<EditText, Boolean>());
    private static final WeakHashMap<EditText, PopupWindow> ACTIVE_POPUPS =
            new WeakHashMap<>();

    private InstagramReelsFlirtyComments() {
    }

    /**
     * Injection point called from {@code ComposerAutoCompleteTextView.<init>}.
     */
    public static void attachToComposer(final EditText composer) {
        if (composer == null) {
            return;
        }
        try {
            synchronized (ATTACHED_COMPOSERS) {
                if (ATTACHED_COMPOSERS.contains(composer)) {
                    return;
                }
                ATTACHED_COMPOSERS.add(composer);
            }

            InstagramSettings.initialize(composer.getContext());

            composer.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
                @Override
                public void onViewAttachedToWindow(View v) {
                    scheduleSetup(composer);
                }

                @Override
                public void onViewDetachedFromWindow(View v) {
                    dismissPopup(composer);
                }
            });

            composer.setOnFocusChangeListener(new View.OnFocusChangeListener() {
                @Override
                public void onFocusChange(View v, boolean hasFocus) {
                    if (hasFocus) {
                        scheduleSetup(composer);
                    } else {
                        dismissPopup(composer);
                    }
                }
            });

            if (composer.isAttachedToWindow()) {
                scheduleSetup(composer);
            }
        } catch (Throwable ignored) {
            // Never let an optional comment helper crash the composer.
        }
    }

    private static void scheduleSetup(final EditText composer) {
        composer.post(new Runnable() {
            @Override
            public void run() {
                try {
                    if (!composer.isAttachedToWindow()) {
                        return;
                    }
                    InstagramSettings.initialize(composer.getContext());
                    if (!InstagramRuntimeFlags.isReelsFlirtyCommentsEnabled()) {
                        dismissPopup(composer);
                        return;
                    }
                    if (!looksLikeCommentComposer(composer)) {
                        return;
                    }
                    if (!tryAttachInlineButton(composer) && composer.hasFocus()) {
                        showFloatingTrigger(composer);
                    }
                } catch (Throwable ignored) {
                    // Keep UI setup strictly best-effort.
                }
            }
        });
    }

    private static boolean looksLikeCommentComposer(EditText composer) {
        CharSequence hint = composer.getHint();
        if (hint != null) {
            String lower = hint.toString().toLowerCase(Locale.US);
            if (lower.contains("comment") || lower.contains("reply")) {
                return true;
            }
        }
        CharSequence desc = composer.getContentDescription();
        if (desc != null) {
            String lower = desc.toString().toLowerCase(Locale.US);
            if (lower.contains("comment") || lower.contains("reply")) {
                return true;
            }
        }
        View current = composer;
        for (int depth = 0; depth < 6 && current.getParent() instanceof View; depth++) {
            current = (View) current.getParent();
            String className = current.getClass().getName().toLowerCase(Locale.US);
            if (className.contains("comment") || className.contains("clips")) {
                return true;
            }
        }
        return false;
    }

    private static boolean tryAttachInlineButton(final EditText composer) {
        ViewGroup parent = composer.getParent() instanceof ViewGroup
                ? (ViewGroup) composer.getParent()
                : null;
        if (!(parent instanceof LinearLayout)) {
            return false;
        }
        LinearLayout linear = (LinearLayout) parent;
        if (linear.getOrientation() != LinearLayout.HORIZONTAL) {
            return false;
        }
        if (linear.findViewWithTag(TAG_TRIGGER) != null) {
            return true;
        }

        TextView trigger = createTriggerPill(composer.getContext(), "\u2728 Flirt");
        trigger.setTag(TAG_TRIGGER);
        trigger.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openPicker(composer);
            }
        });

        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        params.gravity = Gravity.CENTER_VERTICAL;
        int margin = dp(composer.getContext(), 6);
        params.setMargins(margin, 0, margin, 0);

        int composerIndex = linear.indexOfChild(composer);
        int insertIndex = composerIndex >= 0 ? composerIndex + 1 : linear.getChildCount();
        linear.addView(trigger, insertIndex, params);
        return true;
    }

    private static void showFloatingTrigger(final EditText composer) {
        PopupWindow existing = ACTIVE_POPUPS.get(composer);
        if (existing != null && existing.isShowing()) {
            return;
        }

        Context context = composer.getContext();
        TextView trigger = createTriggerPill(context, "\u2728 Flirty lines");
        trigger.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dismissPopup(composer);
                openPicker(composer);
            }
        });

        PopupWindow popup = new PopupWindow(
                trigger,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                false);
        popup.setOutsideTouchable(false);
        popup.setTouchable(true);

        trigger.measure(
                View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED),
                View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
        int offsetY = -(composer.getHeight() + trigger.getMeasuredHeight() + dp(context, 8));
        popup.showAsDropDown(composer, 0, offsetY);
        ACTIVE_POPUPS.put(composer, popup);
    }

    private static void dismissPopup(EditText composer) {
        PopupWindow popup = ACTIVE_POPUPS.remove(composer);
        if (popup != null && popup.isShowing()) {
            try {
                popup.dismiss();
            } catch (Throwable ignored) {
            }
        }
    }

    private static TextView createTriggerPill(Context context, String label) {
        TextView pill = new TextView(context);
        pill.setText(label);
        pill.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        pill.setTypeface(Typeface.DEFAULT_BOLD);
        pill.setTextColor(Color.WHITE);
        pill.setGravity(Gravity.CENTER);
        pill.setClickable(true);
        pill.setFocusable(false);

        int hPad = dp(context, 10);
        int vPad = dp(context, 6);
        pill.setPadding(hPad, vPad, hPad, vPad);

        GradientDrawable bg = new GradientDrawable();
        bg.setColor(0xE61F1420);
        bg.setCornerRadius(dp(context, 16));
        bg.setStroke(dp(context, 1), 0xFFFF5C8A);
        pill.setBackground(bg);
        return pill;
    }

    private static void openPicker(final EditText composer) {
        final Activity activity = findActivity(composer.getContext());
        if (activity == null || activity.isFinishing()) {
            return;
        }

        final String reelContext = extractReelContext(activity, composer);
        final InstagramReelsFlirtyLines.Category detected =
                InstagramReelsFlirtyLines.detectCategory(reelContext);
        final String tone = InstagramSettings.getFlirtyTone();

        LinearLayout container = new LinearLayout(activity);
        container.setOrientation(LinearLayout.VERTICAL);
        int pad = dp(activity, 16);
        container.setPadding(pad, dp(activity, 8), pad, pad);

        TextView subtitle = new TextView(activity);
        subtitle.setText("Matched to reel: " + detected.getLabel());
        subtitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        subtitle.setTextColor(0xFFFF5C8A);
        subtitle.setTypeface(Typeface.DEFAULT_BOLD);
        subtitle.setPadding(0, 0, 0, dp(activity, 8));
        container.addView(subtitle);

        final HorizontalScrollView tabsScroll = new HorizontalScrollView(activity);
        tabsScroll.setHorizontalScrollBarEnabled(false);
        final LinearLayout tabsRow = new LinearLayout(activity);
        tabsRow.setOrientation(LinearLayout.HORIZONTAL);
        tabsScroll.addView(tabsRow);
        container.addView(tabsScroll);

        final ScrollView listScroll = new ScrollView(activity);
        final LinearLayout listLayout = new LinearLayout(activity);
        listLayout.setOrientation(LinearLayout.VERTICAL);
        listLayout.setPadding(0, dp(activity, 10), 0, 0);
        listScroll.addView(listLayout);

        LinearLayout.LayoutParams scrollParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(activity, 320));
        container.addView(listScroll, scrollParams);

        final AlertDialog dialog = new AlertDialog.Builder(activity)
                .setTitle("Pick a flirty comment")
                .setView(container)
                .setNegativeButton("Close", null)
                .create();

        final Runnable[] renderForReel = new Runnable[1];
        renderForReel[0] = new Runnable() {
            @Override
            public void run() {
                List<InstagramReelsFlirtyLines.LineOption> options =
                        InstagramReelsFlirtyLines.suggestForReel(reelContext, tone);
                populateOptions(activity, listLayout, options, composer, dialog);
            }
        };

        addTabChip(activity, tabsRow, "For this Reel", new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                renderForReel[0].run();
            }
        });

        for (final InstagramReelsFlirtyLines.Category category : InstagramReelsFlirtyLines.Category.values()) {
            addTabChip(activity, tabsRow, category.getLabel(), new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    List<InstagramReelsFlirtyLines.LineOption> options =
                            InstagramReelsFlirtyLines.linesForCategory(category);
                    populateOptions(activity, listLayout, options, composer, dialog);
                }
            });
        }

        renderForReel[0].run();
        dialog.show();
    }

    private static void addTabChip(
            Activity activity,
            LinearLayout row,
            String label,
            View.OnClickListener listener
    ) {
        TextView chip = new TextView(activity);
        chip.setText(label);
        chip.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        chip.setTextColor(0xFFEDEDED);
        chip.setPadding(dp(activity, 10), dp(activity, 6), dp(activity, 10), dp(activity, 6));

        GradientDrawable bg = new GradientDrawable();
        bg.setColor(0xFF262626);
        bg.setCornerRadius(dp(activity, 14));
        bg.setStroke(1, 0x44FFFFFF);
        chip.setBackground(bg);

        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.setMargins(0, 0, dp(activity, 6), 0);
        chip.setOnClickListener(listener);
        row.addView(chip, params);
    }

    private static void populateOptions(
            Activity activity,
            LinearLayout listLayout,
            List<InstagramReelsFlirtyLines.LineOption> options,
            final EditText composer,
            final AlertDialog dialog
    ) {
        listLayout.removeAllViews();
        for (final InstagramReelsFlirtyLines.LineOption option : options) {
            LinearLayout card = new LinearLayout(activity);
            card.setOrientation(LinearLayout.VERTICAL);
            int p = dp(activity, 12);
            card.setPadding(p, dp(activity, 10), p, dp(activity, 10));

            GradientDrawable cardBg = new GradientDrawable();
            cardBg.setColor(0x18FFFFFF);
            cardBg.setCornerRadius(dp(activity, 10));
            cardBg.setStroke(1, 0x33FF5C8A);
            card.setBackground(cardBg);

            TextView lineView = new TextView(activity);
            lineView.setText(option.getText());
            lineView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
            lineView.setTextColor(0xFFFFFFFF);
            card.addView(lineView);

            TextView metaView = new TextView(activity);
            metaView.setText(option.getCategory().getLabel() + " \u2022 " + option.getTone());
            metaView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
            metaView.setTextColor(0xFFAAAAAA);
            metaView.setPadding(0, dp(activity, 4), 0, 0);
            card.addView(metaView);

            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            params.setMargins(0, 0, 0, dp(activity, 8));

            card.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    applyCommentLine(composer, option.getText());
                    dialog.dismiss();
                }
            });
            listLayout.addView(card, params);
        }
    }

    private static void applyCommentLine(EditText composer, String line) {
        Editable current = composer.getText();
        if (current == null || current.length() == 0) {
            composer.setText(line);
        } else {
            int start = Math.max(composer.getSelectionStart(), 0);
            int end = Math.max(composer.getSelectionEnd(), 0);
            int min = Math.min(start, end);
            int max = Math.max(start, end);
            String prefix = min > 0 && !Character.isWhitespace(current.charAt(min - 1)) ? " " : "";
            current.replace(min, max, prefix + line);
        }
        Editable updated = composer.getText();
        if (updated != null) {
            composer.setSelection(updated.length());
        }
        composer.requestFocus();
    }

    private static String extractReelContext(Activity activity, EditText composer) {
        List<String> collected = new ArrayList<>();
        View root = composer.getRootView();
        collectTextSnippets(root, composer, collected, 0);

        View decor = activity.getWindow() != null ? activity.getWindow().getDecorView() : null;
        if (decor != null && decor != root) {
            collectTextSnippets(decor, composer, collected, 0);
        }

        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < collected.size() && i < 20; i++) {
            if (sb.length() > 0) {
                sb.append(' ');
            }
            sb.append(collected.get(i));
        }
        return sb.toString();
    }

    private static void collectTextSnippets(
            View view,
            EditText composer,
            List<String> out,
            int depth
    ) {
        if (view == null || view == composer || depth > 18 || out.size() >= 20) {
            return;
        }
        if (TAG_TRIGGER.equals(view.getTag()) || view.getVisibility() != View.VISIBLE) {
            return;
        }
        if (view instanceof TextView && !(view instanceof EditText)) {
            CharSequence text = ((TextView) view).getText();
            if (text != null) {
                String value = text.toString().trim();
                if (isUsefulContextSnippet(value) && !out.contains(value)) {
                    out.add(value);
                }
            }
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                collectTextSnippets(group.getChildAt(i), composer, out, depth + 1);
            }
        }
    }

    private static boolean isUsefulContextSnippet(String value) {
        if (value.length() < 3 || value.length() > 280) {
            return false;
        }
        String lower = value.toLowerCase(Locale.US);
        return !lower.equals("comments")
                && !lower.equals("reply")
                && !lower.equals("like")
                && !lower.equals("post")
                && !lower.equals("follow")
                && !lower.startsWith("add a comment")
                && !lower.matches("\\d+[smhdw]");
    }

    private static Activity findActivity(Context context) {
        Context current = context;
        for (int i = 0; i < 8 && current instanceof ContextWrapper; i++) {
            if (current instanceof Activity) {
                return (Activity) current;
            }
            current = ((ContextWrapper) current).getBaseContext();
        }
        return null;
    }

    private static int dp(Context context, int value) {
        return (int) TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, value, context.getResources().getDisplayMetrics());
    }
}
