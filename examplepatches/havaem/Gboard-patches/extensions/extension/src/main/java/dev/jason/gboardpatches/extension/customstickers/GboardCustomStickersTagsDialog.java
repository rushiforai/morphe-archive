package dev.jason.gboardpatches.extension.customstickers;

import android.app.AlertDialog;
import android.content.Context;
import android.graphics.drawable.GradientDrawable;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import dev.jason.gboardpatches.extension.R;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsContract;

/** Edits a sticker's tags as chips, with tags used before one tap away. */
final class GboardCustomStickersTagsDialog {
    private static final int MAX_HISTORY = 24;

    private GboardCustomStickersTagsDialog() { }

    interface Save {
        void save(String tags);
    }

    /** Every tag used in any pack, most used first; spelling of its first use. */
    static List<String> history(List<GboardCustomStickersStore.Pack> packs) {
        Map<String, String> spelling = new LinkedHashMap<>();
        Map<String, Integer> counts = new LinkedHashMap<>();
        for (GboardCustomStickersStore.Pack pack : packs) {
            for (String tags : pack.tags.values()) {
                for (String tag : split(tags)) {
                    String key = tag.toLowerCase(Locale.ROOT);
                    spelling.putIfAbsent(key, tag);
                    counts.merge(key, 1, Integer::sum);
                }
            }
        }
        List<String> keys = new ArrayList<>(counts.keySet());
        keys.sort((a, b) -> counts.get(b) - counts.get(a));
        List<String> result = new ArrayList<>();
        for (String key : keys) {
            if (result.size() == MAX_HISTORY) break;
            result.add(spelling.get(key));
        }
        return result;
    }

    static List<String> split(String tags) {
        List<String> result = new ArrayList<>();
        for (String tag : GboardCustomStickersStore.cleanTags(tags).split(",")) {
            String trimmed = tag.trim();
            if (!trimmed.isEmpty() && !containsIgnoreCase(result, trimmed)) result.add(trimmed);
        }
        return result;
    }

    static void show(GboardPatchesSettingsContract.FeatureHost host, GboardCustomStickersUi ui,
            String current, List<String> history, Save save) {
        GboardPatchesSettingsContract.showManagedDialog(host, onDismiss -> {
            Context context = host.getContext();
            List<String> chosen = split(current);
            LinearLayout content = new LinearLayout(context);
            content.setOrientation(LinearLayout.VERTICAL);
            int pad = dp(context, 20);
            content.setPadding(pad, dp(context, 8), pad, 0);

            FlowLayout chosenRow = new FlowLayout(context);
            FlowLayout historyRow = new FlowLayout(context);
            TextView historyTitle = label(context, ui.text(
                    R.string.gboard_patches_custom_stickers_tags_history, "Used before"));
            EditText input = new EditText(context);
            input.setSingleLine(true);
            input.setHint(ui.text(R.string.gboard_patches_custom_stickers_tags_hint,
                    "Type a tag, then Enter"));
            input.setImeOptions(EditorInfo.IME_ACTION_DONE);

            Runnable[] render = new Runnable[1];
            render[0] = () -> {
                chosenRow.removeAllViews();
                if (chosen.isEmpty()) {
                    chosenRow.addView(label(context, ui.text(
                            R.string.gboard_patches_custom_stickers_tags_none, "No tags yet")));
                }
                for (String tag : chosen) {
                    chosenRow.addView(chip(context, tag + "  ×", true, () -> {
                        chosen.remove(tag);
                        render[0].run();
                    }));
                }
                historyRow.removeAllViews();
                for (String tag : history) {
                    if (containsIgnoreCase(chosen, tag)) continue;
                    historyRow.addView(chip(context, "+ " + tag, false, () -> {
                        chosen.add(tag);
                        render[0].run();
                    }));
                }
                int shown = historyRow.getChildCount() > 0 ? View.VISIBLE : View.GONE;
                historyTitle.setVisibility(shown);
                historyRow.setVisibility(shown);
            };
            Runnable addTyped = () -> {
                for (String tag : split(input.getText().toString())) {
                    if (!containsIgnoreCase(chosen, tag)) chosen.add(tag);
                }
                input.setText("");
                render[0].run();
            };
            input.setOnEditorActionListener((view, action, event) -> {
                addTyped.run();
                return true;
            });
            input.addTextChangedListener(new TextWatcher() {
                @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) { }

                @Override public void onTextChanged(CharSequence s, int a, int b, int c) { }

                @Override public void afterTextChanged(Editable text) {
                    // A comma finishes a tag, like Enter.
                    if (text.toString().contains(",")) input.post(addTyped);
                }
            });

            content.addView(chosenRow);
            content.addView(input);
            content.addView(historyTitle);
            content.addView(historyRow);
            ScrollView scroll = new ScrollView(context);
            scroll.addView(content);
            render[0].run();

            AlertDialog dialog = new AlertDialog.Builder(context)
                    .setTitle(ui.text(R.string.gboard_patches_custom_stickers_tags, "Tags"))
                    .setView(scroll)
                    .setPositiveButton(ui.text(R.string.gboard_patches_custom_stickers_save,
                            "Save"), (button, which) -> {
                                addTyped.run();
                                save.save(String.join(", ", chosen));
                            })
                    .setNegativeButton(android.R.string.cancel, null)
                    .create();
            dialog.setOnDismissListener(ignored -> onDismiss.run());
            dialog.setCanceledOnTouchOutside(false);
            dialog.show();
            return true;
        });
    }

    private static boolean containsIgnoreCase(List<String> tags, String tag) {
        for (String existing : tags) {
            if (existing.equalsIgnoreCase(tag)) return true;
        }
        return false;
    }

    private static TextView label(Context context, String text) {
        TextView view = new TextView(context);
        view.setText(text);
        view.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
        view.setAlpha(0.7f);
        view.setPadding(0, dp(context, 12), 0, dp(context, 6));
        return view;
    }

    private static TextView chip(Context context, String text, boolean filled, Runnable tap) {
        TextView chip = new TextView(context);
        chip.setText(text);
        chip.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
        chip.setGravity(Gravity.CENTER);
        chip.setPadding(dp(context, 12), dp(context, 6), dp(context, 12), dp(context, 6));
        GradientDrawable background = new GradientDrawable();
        background.setCornerRadius(dp(context, 16));
        int accent = chip.getCurrentTextColor();
        if (filled) {
            background.setColor((accent & 0x00FFFFFF) | 0x22000000);
        } else {
            background.setStroke(dp(context, 1), (accent & 0x00FFFFFF) | 0x55000000);
        }
        chip.setBackground(background);
        chip.setOnClickListener(clicked -> tap.run());
        return chip;
    }

    private static int dp(Context context, int value) {
        return Math.round(value * context.getResources().getDisplayMetrics().density);
    }

    /** Lays chips out left to right, wrapping to a new line when one does not fit. */
    private static final class FlowLayout extends ViewGroup {
        private final int gap;

        FlowLayout(Context context) {
            super(context);
            gap = dp(context, 8);
        }

        @Override protected void onMeasure(int widthSpec, int heightSpec) {
            int width = MeasureSpec.getSize(widthSpec);
            int x = 0;
            int y = 0;
            int lineHeight = 0;
            for (int i = 0; i < getChildCount(); i++) {
                View child = getChildAt(i);
                child.measure(MeasureSpec.makeMeasureSpec(width, MeasureSpec.AT_MOST),
                        MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED));
                if (x > 0 && x + child.getMeasuredWidth() > width) {
                    x = 0;
                    y += lineHeight + gap;
                    lineHeight = 0;
                }
                x += child.getMeasuredWidth() + gap;
                lineHeight = Math.max(lineHeight, child.getMeasuredHeight());
            }
            setMeasuredDimension(width, y + lineHeight);
        }

        @Override protected void onLayout(boolean changed, int l, int t, int r, int b) {
            int width = r - l;
            int x = 0;
            int y = 0;
            int lineHeight = 0;
            for (int i = 0; i < getChildCount(); i++) {
                View child = getChildAt(i);
                if (x > 0 && x + child.getMeasuredWidth() > width) {
                    x = 0;
                    y += lineHeight + gap;
                    lineHeight = 0;
                }
                child.layout(x, y, x + child.getMeasuredWidth(), y + child.getMeasuredHeight());
                x += child.getMeasuredWidth() + gap;
                lineHeight = Math.max(lineHeight, child.getMeasuredHeight());
            }
        }
    }
}
