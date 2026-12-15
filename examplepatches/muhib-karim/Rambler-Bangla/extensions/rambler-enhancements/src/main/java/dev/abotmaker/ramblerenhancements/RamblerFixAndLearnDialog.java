package dev.abotmaker.ramblerenhancements;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/**
 * 1-Tap "Fix &amp; Learn" dialog launched from any Dictation History card.
 *
 * <p>Breaks the dictation into tappable word chips (tap 1 word, or tap adjacent words to grab a
 * multi-word phrase) so users can add the corrected word to Gboard's MUSE_STATS Voice Dictionary
 * and/or save a deterministic Find &amp; Replace rule right on the spot.</p>
 */
final class RamblerFixAndLearnDialog {
    private static final String TRIM_PUNCT = ".,!?;:\"'`()[]{}<>«»“”‘’—–…•·\u0964\u0965";

    interface BoolCallback {
        void onDone(boolean ok);
    }

    private interface DictAddCallback {
        void onDone(boolean ok, boolean atCeiling);
    }

    private RamblerFixAndLearnDialog() {
    }

    static List<String> tokenizeForChips(String text) {
        List<String> tokens = new ArrayList<>();
        if (text == null || text.trim().isEmpty()) return tokens;
        for (String raw : text.trim().split("\\s+")) {
            String cleaned = trimOuterPunctuation(raw);
            if (!cleaned.isEmpty()) tokens.add(cleaned);
        }
        return tokens;
    }

    static String trimOuterPunctuation(String token) {
        if (token == null || token.isEmpty()) return "";
        int start = 0, end = token.length();
        while (start < end && TRIM_PUNCT.indexOf(token.charAt(start)) >= 0) start++;
        while (end > start && TRIM_PUNCT.indexOf(token.charAt(end - 1)) >= 0) end--;
        return token.substring(start, end);
    }

    static RamblerTextPipeline.ReplaceRule upsertLearnedReplaceRule(
            Context context, String find, String replace, String scopePackage) {
        return upsertLearnedReplaceRule(context, find, replace, scopePackage, true);
    }

    static RamblerTextPipeline.ReplaceRule upsertLearnedReplaceRule(
            Context context, String find, String replace, String scopePackage, boolean wholeWord) {
        String cleanFind = find == null ? "" : find.trim();
        String cleanReplace = replace == null ? "" : replace.trim();
        List<String> packages = (scopePackage == null || scopePackage.trim().isEmpty())
                ? Collections.emptyList()
                : Collections.singletonList(scopePackage.trim());

        String id = "rep_" + System.currentTimeMillis();
        for (RamblerTextPipeline.ReplaceRule existing : RamblerTextPipeline.readReplaceRules(context)) {
            if (!existing.regex && !existing.caseSensitive
                    && existing.find.equalsIgnoreCase(cleanFind)
                    && existing.packages.size() == packages.size()
                    && packages.containsAll(existing.packages)) {
                id = existing.id;
                break;
            }
        }
        RamblerTextPipeline.ReplaceRule rule = new RamblerTextPipeline.ReplaceRule(
                id, cleanFind, cleanReplace, false, false, wholeWord, packages, true);
        RamblerTextPipeline.upsertReplaceRule(context, rule);
        return rule;
    }

    static int[] findTokenSliceRange(List<String> tokens, String phrase) {
        if (tokens == null || tokens.isEmpty() || phrase == null || phrase.trim().isEmpty()) {
            return new int[]{-1, -1};
        }
        List<String> target = tokenizeForChips(phrase);
        if (target.isEmpty() || target.size() > tokens.size()) return new int[]{-1, -1};
        int limit = tokens.size() - target.size();
        for (int start = 0; start <= limit; start++) {
            boolean match = true;
            for (int k = 0; k < target.size(); k++) {
                if (!tokens.get(start + k).equalsIgnoreCase(target.get(k))) {
                    match = false;
                    break;
                }
            }
            if (match) return new int[]{start, start + target.size() - 1};
        }
        return new int[]{-1, -1};
    }

    static void show(
            Activity activity, RamblerTextPipeline.HistoryEntry entry,
            String appLabel, boolean dictionaryAvailable, Runnable onSaved) {
        if (activity == null || entry == null) return;
        showForText(activity, entry.text, entry.packageName, appLabel, null, dictionaryAvailable, onSaved);
    }

    static void showForText(
            Activity activity, String text, String pkg, String appLabel,
            String prefillFind, Runnable onSaved) {
        showForText(activity, text, pkg, appLabel, prefillFind,
                RamblerDynamicConfig.FEATURE_PERSONAL_DICTIONARY, onSaved);
    }

    static void showForText(
            Activity activity, String text, String pkg, String appLabel,
            String prefillFind, boolean dictionaryAvailable, Runnable onSaved) {
        if (!RamblerUiFactory.isUsable(activity)) return;
        String sourceText = text == null ? "" : text;
        String packageName = pkg == null ? "" : pkg.trim();
        RamblerWaveformDialogs.Palette pal = RamblerUiFactory.palette(activity);
        List<String> tokens = tokenizeForChips(sourceText);
        String displayApp = (appLabel == null || appLabel.trim().isEmpty()) ? packageName : appLabel.trim();

        LinearLayout root = RamblerUiFactory.col(activity, 20, 12, 20, 10);
        root.addView(RamblerUiFactory.text(activity,
                tokens.isEmpty()
                        ? "Enter the misheard text and its correction."
                        : "Tap a word to select; tap adjacent words to expand or an edge word to shrink:",
                12f, pal.secondary, false), RamblerUiFactory.matchWrap());

        int[] selRange = {-1, -1};
        List<TextView> chipViews = new ArrayList<>();
        boolean[] syncingFromChips = {false};

        int noSugg = InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS;
        EditText findInput = RamblerUiFactory.singleLineInput(
                activity, "Tap a word chip above or type here", null, noSugg, pal);
        EditText replaceInput = RamblerUiFactory.singleLineInput(
                activity, "e.g. Morphe, std_allocations", null, noSugg, pal);
        CheckBox wholeWordBox = RamblerUiFactory.checkBox(
                activity, "Whole word only (recommended)", 12f, pal.primary, true);

        Runnable styleChipsOnly = () -> {
            for (int i = 0; i < chipViews.size(); i++) {
                boolean selected = selRange[0] >= 0 && i >= selRange[0] && i <= selRange[1];
                RamblerUiFactory.styleSelectableChip(activity, chipViews.get(i), pal, selected, 999, pal.surfaceAlt);
            }
        };

        if (!tokens.isEmpty()) {
            addWordChips(activity, root, pal, tokens, selRange, chipViews, syncingFromChips, findInput, styleChipsOnly);
        }

        root.addView(RamblerUiFactory.fieldLabel(activity, "Misheard / Find", pal), RamblerUiFactory.matchWrap(activity, 6, 0));
        root.addView(findInput, RamblerUiFactory.matchWrap());
        root.addView(RamblerUiFactory.fieldLabel(activity, "Correct word / Replace with", pal), RamblerUiFactory.matchWrap(activity, 10, 0));
        root.addView(replaceInput, RamblerUiFactory.matchWrap());
        root.addView(wholeWordBox, RamblerUiFactory.matchWrap(activity, 6, 0));

        // Live before -> after preview box
        LinearLayout previewBox = RamblerUiFactory.col(activity, 12, 9, 12, 9);
        previewBox.setBackground(RamblerUiFactory.roundedBg(activity, pal.surfaceAlt, 12, 1, pal.stroke));
        previewBox.addView(RamblerUiFactory.text(activity, "Live before → after preview", 11f, pal.accent, true));
        TextView previewBefore = RamblerUiFactory.text(activity, "", 12f, pal.secondary, false);
        TextView previewAfter = RamblerUiFactory.text(activity, "", 13f, pal.primary, true);
        previewBox.addView(previewBefore, RamblerUiFactory.matchWrap(activity, 4, 0));
        previewBox.addView(previewAfter, RamblerUiFactory.matchWrap(activity, 3, 0));
        root.addView(previewBox, RamblerUiFactory.matchWrap(activity, 8, 0));

        Runnable updatePreview = () -> {
            String find = RamblerUiFactory.trimmedTextOf(findInput);
            String replace = RamblerUiFactory.trimmedTextOf(replaceInput);
            if (sourceText.isEmpty()) {
                previewBefore.setText(find.isEmpty()
                        ? "Enter a misheard word and its replacement."
                        : ("Rule: \"" + find + "\" → " + (replace.isEmpty() ? "(delete)" : ("\"" + replace + "\""))));
                previewAfter.setVisibility(View.GONE);
                return;
            }
            previewBefore.setText("Before: " + sourceText);
            previewAfter.setVisibility(View.VISIBLE);
            if (find.isEmpty()) {
                previewAfter.setTextColor(pal.secondary);
                previewAfter.setText("Tap a chip or type above to preview replacement.");
                return;
            }
            RamblerTextPipeline.ReplaceRule rule = new RamblerTextPipeline.ReplaceRule(
                    "preview", find, replace, false, false, wholeWordBox.isChecked(), Collections.emptyList(), true);
            String after = RamblerTextPipeline.applyReplaceRules(sourceText, "", Collections.singletonList(rule));
            boolean changed = !after.equals(sourceText);
            previewAfter.setTextColor(changed ? pal.accent : pal.secondary);
            previewAfter.setText(changed
                    ? ("After:  " + after)
                    : "No match in this sample (rule will still apply to future dictations).");
        };

        RamblerUiFactory.onTextChanged(findInput, s -> {
            if (!syncingFromChips[0] && !tokens.isEmpty()) {
                int[] matched = findTokenSliceRange(tokens, s.trim());
                selRange[0] = matched[0];
                selRange[1] = matched[1];
                styleChipsOnly.run();
            }
            updatePreview.run();
        });
        RamblerUiFactory.onTextChanged(replaceInput, s -> updatePreview.run());
        wholeWordBox.setOnCheckedChangeListener((ignored, checked) -> updatePreview.run());

        if (prefillFind != null && !prefillFind.trim().isEmpty()) {
            String trimmedPrefill = prefillFind.trim();
            findInput.setText(trimmedPrefill);
            findInput.setSelection(trimmedPrefill.length());
        } else {
            updatePreview.run();
        }

        boolean[] scopeToThisApp = {false};
        if (!packageName.isEmpty()) {
            root.addView(RamblerUiFactory.fieldLabel(activity, "Replace rule scope", pal), RamblerUiFactory.matchWrap(activity, 10, 0));
            LinearLayout scopeRow = RamblerUiFactory.row(activity);
            TextView allChip = RamblerUiFactory.chipButton(activity, "All apps", pal, true, 999, pal.surfaceAlt, 10, 7);
            TextView appChip = RamblerUiFactory.chipButton(activity, "Only in " + displayApp, pal, false, 999, pal.surfaceAlt, 10, 7);
            Runnable syncScope = () -> {
                RamblerUiFactory.styleSelectableChip(activity, allChip, pal, !scopeToThisApp[0], 999, pal.surfaceAlt);
                RamblerUiFactory.styleSelectableChip(activity, appChip, pal, scopeToThisApp[0], 999, pal.surfaceAlt);
            };
            allChip.setOnClickListener(v -> { scopeToThisApp[0] = false; syncScope.run(); });
            appChip.setOnClickListener(v -> { scopeToThisApp[0] = true; syncScope.run(); });
            scopeRow.addView(allChip, RamblerUiFactory.weight1(activity, 0, 6));
            scopeRow.addView(appChip, RamblerUiFactory.weight1(activity, 6, 0));
            root.addView(scopeRow, RamblerUiFactory.matchWrap(activity, 6, 0));
        }

        AlertDialog[] dialogRef = new AlertDialog[1];
        Handler mainHandler = new Handler(Looper.getMainLooper());

        Runnable runFixAndLearn = () -> {
            String find = RamblerUiFactory.trimmedTextOf(findInput);
            String replace = RamblerUiFactory.trimmedTextOf(replaceInput);
            if (replace.isEmpty()) {
                Toast.makeText(activity, "Enter the correct word first.", Toast.LENGTH_SHORT).show();
                return;
            }
            if (find.isEmpty()) {
                Toast.makeText(activity, "Tap or enter the misheard word to replace.", Toast.LENGTH_SHORT).show();
                return;
            }
            upsertLearnedReplaceRule(activity, find, replace, scopeToThisApp[0] ? packageName : "", wholeWordBox.isChecked());
            addWordAsync(activity, mainHandler, replace, true, (dictOk, atCeiling) -> {
                String msg = dictOk
                        ? String.format(Locale.US, "Added \"%s\" to dictionary & saved \"%s\" → \"%s\".", replace, find, replace)
                        : (atCeiling
                                ? String.format(Locale.US, "Saved rule \"%s\" → \"%s\" — Dictionary is full (500-word limit).", find, replace)
                                : String.format(Locale.US, "Saved rule \"%s\" → \"%s\" (dictate once to initialize dictionary).", find, replace));
                Toast.makeText(activity, msg, Toast.LENGTH_LONG).show();
                if (onSaved != null) onSaved.run();
            });
            if (dialogRef[0] != null) dialogRef[0].dismiss();
        };

        Runnable runDictionaryOnly = () -> {
            String word = RamblerUiFactory.trimmedTextOf(replaceInput);
            if (word.isEmpty()) word = RamblerUiFactory.trimmedTextOf(findInput);
            if (word.isEmpty()) {
                Toast.makeText(activity, "Tap a word chip or type a word to add.", Toast.LENGTH_SHORT).show();
                return;
            }
            String targetWord = word;
            addWordAsync(activity, mainHandler, targetWord, true, (dictOk, atCeiling) -> {
                String msg = dictOk ? ("Added \"" + targetWord + "\" to Rambler voice dictionary.")
                        : (atCeiling ? "Dictionary is full (500-word limit)."
                                : "Rambler dictionary isn't ready yet. Dictate once and try again.");
                Toast.makeText(activity, msg, Toast.LENGTH_SHORT).show();
                if (onSaved != null) onSaved.run();
            });
            if (dialogRef[0] != null) dialogRef[0].dismiss();
        };

        Runnable runReplaceOnly = () -> {
            String find = RamblerUiFactory.trimmedTextOf(findInput);
            String replace = RamblerUiFactory.trimmedTextOf(replaceInput);
            if (find.isEmpty()) {
                Toast.makeText(activity, "Tap or enter the misheard text to find.", Toast.LENGTH_SHORT).show();
                return;
            }
            upsertLearnedReplaceRule(activity, find, replace, scopeToThisApp[0] ? packageName : "", wholeWordBox.isChecked());
            String label = replace.isEmpty() ? "(delete)" : ("\"" + replace + "\"");
            Toast.makeText(activity, "Saved Find & Replace: \"" + find + "\" → " + label, Toast.LENGTH_SHORT).show();
            if (onSaved != null) onSaved.run();
            if (dialogRef[0] != null) dialogRef[0].dismiss();
        };

        LinearLayout actionsBox = RamblerUiFactory.col(activity);
        if (dictionaryAvailable) {
            actionsBox.addView(actionButton(activity, pal, "Fix & Learn (Dictionary + Replace)", true, runFixAndLearn),
                    RamblerUiFactory.matchWrap());
            LinearLayout secRow = RamblerUiFactory.row(activity);
            secRow.addView(actionButton(activity, pal, "Dictionary only", false, runDictionaryOnly),
                    RamblerUiFactory.weight1(activity, 0, 4));
            secRow.addView(actionButton(activity, pal, "Replace only", false, runReplaceOnly),
                    RamblerUiFactory.weight1(activity, 4, 0));
            actionsBox.addView(secRow, RamblerUiFactory.matchWrap(activity, 8, 0));
        } else {
            actionsBox.addView(actionButton(activity, pal, "Save Find & Replace rule", true, runReplaceOnly),
                    RamblerUiFactory.matchWrap());
        }
        root.addView(actionsBox, RamblerUiFactory.matchWrap(activity, 14, 0));

        AlertDialog dialog = new AlertDialog.Builder(activity)
                .setTitle("Fix & learn")
                .setView(RamblerUiFactory.wrapScroll(activity, root))
                .setNegativeButton("Cancel", null)
                .create();
        dialogRef[0] = dialog;
        RamblerEnhancementsActivity.showTrackedDialog(activity, dialog);
    }

    private static void addWordChips(
            Activity activity, LinearLayout root, RamblerWaveformDialogs.Palette pal,
            List<String> tokens, int[] selRange, List<TextView> chipViews,
            boolean[] syncingFromChips, EditText findInput, Runnable styleChipsOnly) {
        LinearLayout chipRows = RamblerUiFactory.col(activity);
        ScrollView chipScroll = RamblerUiFactory.wrapScroll(activity, chipRows);

        int approxAvailPx = Math.max(RamblerUiFactory.dp(activity, 240),
                activity.getResources().getDisplayMetrics().widthPixels - RamblerUiFactory.dp(activity, 96));
        int chipGap = RamblerUiFactory.dp(activity, 6);
        LinearLayout currentRow = RamblerUiFactory.rowCenter(activity, 0, 0, 0, 6);
        int currentRowWidth = 0;

        Runnable syncChipsToInput = () -> {
            styleChipsOnly.run();
            syncingFromChips[0] = true;
            try {
                if (selRange[0] >= 0 && selRange[1] >= selRange[0]) {
                    String phrase = String.join(" ", tokens.subList(selRange[0], selRange[1] + 1));
                    findInput.setText(phrase);
                    findInput.setSelection(phrase.length());
                } else {
                    findInput.setText("");
                }
            } finally {
                syncingFromChips[0] = false;
            }
        };

        for (int i = 0; i < tokens.size(); i++) {
            final int idx = i;
            String word = tokens.get(i);
            TextView chip = RamblerUiFactory.text(activity, word, 13f, pal.primary, false);
            chip.setPadding(RamblerUiFactory.dp(activity, 11), RamblerUiFactory.dp(activity, 6),
                    RamblerUiFactory.dp(activity, 11), RamblerUiFactory.dp(activity, 6));
            chip.setClickable(true);
            chip.setFocusable(true);
            RamblerUiFactory.styleSelectableChip(activity, chip, pal, false, 999, pal.surfaceAlt);
            chip.setOnClickListener(v -> {
                if (selRange[0] < 0) {
                    selRange[0] = idx; selRange[1] = idx;
                } else if (selRange[0] == idx && selRange[1] == idx) {
                    selRange[0] = -1; selRange[1] = -1;
                } else if (idx == selRange[1] + 1) {
                    selRange[1] = idx;
                } else if (idx == selRange[0] - 1) {
                    selRange[0] = idx;
                } else if (idx == selRange[1] && selRange[1] > selRange[0]) {
                    selRange[1] = idx - 1;
                } else if (idx == selRange[0] && selRange[1] > selRange[0]) {
                    selRange[0] = idx + 1;
                } else {
                    selRange[0] = idx; selRange[1] = idx;
                }
                syncChipsToInput.run();
            });
            chipViews.add(chip);

            int estWidth = Math.round(chip.getPaint().measureText(word)) + RamblerUiFactory.dp(activity, 24);
            if (currentRowWidth > 0 && currentRowWidth + estWidth > approxAvailPx) {
                chipRows.addView(currentRow, RamblerUiFactory.matchWrap());
                currentRow = RamblerUiFactory.rowCenter(activity, 0, 0, 0, 6);
                currentRowWidth = 0;
            }
            currentRow.addView(chip, RamblerUiFactory.wrap(activity, 0, 6));
            currentRowWidth += estWidth + chipGap;
        }
        if (currentRow.getChildCount() > 0) chipRows.addView(currentRow, RamblerUiFactory.matchWrap());

        LinearLayout.LayoutParams lp = RamblerUiFactory.matchWrap(activity, 8, 6);
        if (tokens.size() > 16) lp.height = RamblerUiFactory.dp(activity, 136);
        RamblerUiFactory.enableNestedVerticalScroll(chipScroll, false);
        root.addView(chipScroll, lp);
    }

    static void addWordToDictionaryAsync(
            Activity activity, Handler mainHandler, String word, BoolCallback cb) {
        addWordAsync(activity, mainHandler, word, false, (ok, ignored) -> {
            if (cb != null) cb.onDone(ok);
        });
    }

    private static void addWordAsync(
            Activity activity, Handler mainHandler, String word, boolean checkCeiling, DictAddCallback cb) {
        if (activity == null || mainHandler == null) return;
        Context appCtx = activity.getApplicationContext() != null ? activity.getApplicationContext() : activity;
        WeakReference<Activity> activityRef = new WeakReference<>(activity);
        Thread worker = new Thread(() -> {
            boolean ok = RamblerMuseStatsBridge.addWords(appCtx, Collections.singletonList(word));
            boolean atCeiling = checkCeiling && !ok && RamblerMuseStatsBridge.isAtCeiling(appCtx);
            mainHandler.post(() -> {
                if (RamblerUiFactory.isUsable(activityRef.get()) && cb != null) {
                    cb.onDone(ok, atCeiling);
                }
            });
        }, "rambler-fix-learn");
        worker.setDaemon(true);
        worker.start();
    }

    private static TextView actionButton(
            Context ctx, RamblerWaveformDialogs.Palette pal, String label, boolean primary, Runnable onClick) {
        TextView btn = RamblerUiFactory.text(ctx, label, primary ? 13f : 12f, primary ? pal.accent : pal.primary, true);
        btn.setGravity(Gravity.CENTER);
        btn.setPadding(RamblerUiFactory.dp(ctx, 12), RamblerUiFactory.dp(ctx, 11),
                RamblerUiFactory.dp(ctx, 12), RamblerUiFactory.dp(ctx, 11));
        btn.setBackground(RamblerUiFactory.rippleBg(
                ctx, primary ? pal.selected : pal.surfaceAlt, 12, 1,
                primary ? pal.accent : pal.stroke, pal.pressed));
        btn.setClickable(true);
        btn.setFocusable(true);
        btn.setOnClickListener(v -> onClick.run());
        return btn;
    }
}
