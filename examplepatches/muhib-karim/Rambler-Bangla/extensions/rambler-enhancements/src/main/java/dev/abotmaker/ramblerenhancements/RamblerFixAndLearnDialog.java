package dev.abotmaker.ramblerenhancements;

import android.app.*;
import android.content.Context;
import android.os.*;
import android.text.InputType;
import android.util.TypedValue;
import android.view.View;
import android.widget.*;
import java.lang.ref.WeakReference;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.function.*;

/** 1-Tap "Fix &amp; Learn" dialog, Learned Fixes inspector, and History List UI. */
final class RamblerFixAndLearnDialog {
    private static final String TRIM_PUNCT = ".,!?;:\"'`()[]{}<>«»“”‘’—–…•·\u0964\u0965";
    interface BoolCallback { void onDone(boolean ok); }
    private interface DictAddCallback { void onDone(boolean ok, boolean atCeiling); }
    private RamblerFixAndLearnDialog() {}

    static List<String> tokenizeForChips(String text) {
        List<String> tokens = new ArrayList<>();
        if (text == null || text.trim().isEmpty()) return tokens;
        for (String r : text.trim().split("\\s+")) { String c = trimOuterPunctuation(r); if (!c.isEmpty()) tokens.add(c); }
        return tokens;
    }

    static String trimOuterPunctuation(String token) {
        if (token == null || token.isEmpty()) return "";
        int s = 0, e = token.length();
        while (s < e && TRIM_PUNCT.indexOf(token.charAt(s)) >= 0) s++;
        while (e > s && TRIM_PUNCT.indexOf(token.charAt(e - 1)) >= 0) e--;
        return token.substring(s, e);
    }

    static RamblerTextPipeline.ReplaceRule upsertLearnedReplaceRule(Context ctx, String find, String replace, String scopePkg) {
        return upsertLearnedReplaceRule(ctx, find, replace, scopePkg, true);
    }

    static RamblerTextPipeline.ReplaceRule upsertLearnedReplaceRule(Context ctx, String find, String replace, String scopePkg, boolean wholeWord) {
        String cf = find == null ? "" : find.trim(), cr = replace == null ? "" : replace.trim();
        List<String> pkgs = (scopePkg == null || scopePkg.trim().isEmpty()) ? Collections.emptyList() : Collections.singletonList(scopePkg.trim());
        String id = "rep_" + System.currentTimeMillis();
        for (RamblerTextPipeline.ReplaceRule ex : RamblerTextPipeline.readReplaceRules(ctx)) {
            if (!ex.regex && !ex.caseSensitive && ex.find.equalsIgnoreCase(cf) && ex.packages.size() == pkgs.size() && pkgs.containsAll(ex.packages)) { id = ex.id; break; }
        }
        RamblerTextPipeline.ReplaceRule rule = new RamblerTextPipeline.ReplaceRule(id, cf, cr, false, false, wholeWord, pkgs, true);
        RamblerTextPipeline.upsertReplaceRule(ctx, rule); return rule;
    }

    static int[] findTokenSliceRange(List<String> tokens, String phrase) {
        if (tokens == null || tokens.isEmpty() || phrase == null || phrase.trim().isEmpty()) return new int[]{-1, -1};
        List<String> target = tokenizeForChips(phrase);
        if (target.isEmpty() || target.size() > tokens.size()) return new int[]{-1, -1};
        for (int s = 0, lim = tokens.size() - target.size(); s <= lim; s++) {
            boolean ok = true; for (int k = 0; k < target.size(); k++) if (!tokens.get(s + k).equalsIgnoreCase(target.get(k))) { ok = false; break; }
            if (ok) return new int[]{s, s + target.size() - 1};
        }
        return new int[]{-1, -1};
    }

    static void show(Activity activity, RamblerTextPipeline.HistoryEntry entry, String appLabel, boolean dictAvail, Runnable onSaved) {
        if (activity != null && entry != null) showForText(activity, entry.text, entry.packageName, appLabel, null, dictAvail, onSaved);
    }
    static void showForText(Activity activity, String text, String pkg, String appLabel, String preFind, Runnable onSaved) {
        showForText(activity, text, pkg, appLabel, preFind, RamblerDynamicConfig.FEATURE_PERSONAL_DICTIONARY, onSaved);
    }

    static void showForText(Activity activity, String text, String pkg, String appLabel, String preFind, boolean dictAvail, Runnable onSaved) {
        if (!RamblerUiFactory.isUsable(activity)) return;
        String src = text == null ? "" : text, pkgName = pkg == null ? "" : pkg.trim();
        RamblerWaveformDialogs.Palette pal = RamblerUiFactory.palette(activity);
        List<String> tokens = tokenizeForChips(src);
        String dispApp = (appLabel == null || appLabel.trim().isEmpty()) ? pkgName : appLabel.trim();

        LinearLayout root = RamblerUiFactory.col(activity, 20, 12, 20, 10);
        root.addView(RamblerUiFactory.text(activity, tokens.isEmpty() ? "Enter the misheard text and its correction."
                : "Tap a word to select; tap adjacent words to expand or an edge word to shrink:", 12f, pal.secondary, false), RamblerUiFactory.matchWrap());

        int[] selRange = {-1, -1}; List<TextView> chips = new ArrayList<>(); boolean[] syncing = {false};
        int noSugg = InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS;
        EditText findIn = RamblerUiFactory.singleLineInput(activity, "Tap a word chip above or type here", null, noSugg, pal),
                replIn = RamblerUiFactory.singleLineInput(activity, "e.g. Morphe, std_allocations", null, noSugg, pal);
        CheckBox wwBox = RamblerUiFactory.checkBox(activity, "Whole word only (recommended)", 12f, pal.primary, true);
        Runnable styleChips = () -> { for (int i = 0; i < chips.size(); i++) RamblerUiFactory.styleSelectableChip(activity, chips.get(i), pal, selRange[0] >= 0 && i >= selRange[0] && i <= selRange[1], 999, pal.surfaceAlt); };
        if (!tokens.isEmpty()) addWordChips(activity, root, pal, tokens, selRange, chips, syncing, findIn, styleChips);

        root.addView(RamblerUiFactory.fieldLabel(activity, "Misheard / Find", pal), RamblerUiFactory.matchWrap(activity, 6, 0)); root.addView(findIn, RamblerUiFactory.matchWrap());
        root.addView(RamblerUiFactory.fieldLabel(activity, "Correct word / Replace with", pal), RamblerUiFactory.matchWrap(activity, 10, 0)); root.addView(replIn, RamblerUiFactory.matchWrap());
        root.addView(wwBox, RamblerUiFactory.matchWrap(activity, 6, 0));

        LinearLayout previewBox = RamblerUiFactory.col(activity, 12, 9, 12, 9); previewBox.setBackground(RamblerUiFactory.roundedBg(activity, pal.surfaceAlt, 12, 1, pal.stroke));
        previewBox.addView(RamblerUiFactory.text(activity, "Live before → after preview", 11f, pal.accent, true));
        TextView pBefore = RamblerUiFactory.text(activity, "", 12f, pal.secondary, false), pAfter = RamblerUiFactory.text(activity, "", 13f, pal.primary, true);
        previewBox.addView(pBefore, RamblerUiFactory.matchWrap(activity, 4, 0)); previewBox.addView(pAfter, RamblerUiFactory.matchWrap(activity, 3, 0));
        root.addView(previewBox, RamblerUiFactory.matchWrap(activity, 8, 0));

        Runnable updatePrev = () -> {
            String f = RamblerUiFactory.trimmedTextOf(findIn), r = RamblerUiFactory.trimmedTextOf(replIn);
            if (src.isEmpty()) { pBefore.setText(f.isEmpty() ? "Enter a misheard word and its replacement." : ("Rule: \"" + f + "\" → " + (r.isEmpty() ? "(delete)" : ("\"" + r + "\"")))); pAfter.setVisibility(View.GONE); return; }
            pBefore.setText("Before: " + src); pAfter.setVisibility(View.VISIBLE);
            if (f.isEmpty()) { pAfter.setTextColor(pal.secondary); pAfter.setText("Tap a chip or type above to preview replacement."); return; }
            String after = RamblerTextPipeline.applyReplaceRules(src, "", Collections.singletonList(new RamblerTextPipeline.ReplaceRule("preview", f, r, false, false, wwBox.isChecked(), Collections.emptyList(), true)));
            boolean ch = !after.equals(src); pAfter.setTextColor(ch ? pal.accent : pal.secondary);
            pAfter.setText(ch ? ("After:  " + after) : "No match in this sample (rule will still apply to future dictations).");
        };
        RamblerUiFactory.onTextChanged(findIn, s -> { if (!syncing[0] && !tokens.isEmpty()) { int[] m = findTokenSliceRange(tokens, s.trim()); selRange[0] = m[0]; selRange[1] = m[1]; styleChips.run(); } updatePrev.run(); });
        RamblerUiFactory.onTextChanged(replIn, s -> updatePrev.run()); wwBox.setOnCheckedChangeListener((ig, ch) -> updatePrev.run());
        if (preFind != null && !preFind.trim().isEmpty()) { String p = preFind.trim(); findIn.setText(p); findIn.setSelection(p.length()); } else updatePrev.run();

        boolean[] scopeApp = {false};
        if (!pkgName.isEmpty()) {
            root.addView(RamblerUiFactory.fieldLabel(activity, "Replace rule scope", pal), RamblerUiFactory.matchWrap(activity, 10, 0));
            LinearLayout sr = RamblerUiFactory.row(activity);
            TextView allC = RamblerUiFactory.chipButton(activity, "All apps", pal, true, 999, pal.surfaceAlt, 10, 7), appC = RamblerUiFactory.chipButton(activity, "Only in " + dispApp, pal, false, 999, pal.surfaceAlt, 10, 7);
            allC.setOnClickListener(v -> { scopeApp[0] = false; RamblerUiFactory.styleSelectableChip(activity, allC, pal, true, 999, pal.surfaceAlt); RamblerUiFactory.styleSelectableChip(activity, appC, pal, false, 999, pal.surfaceAlt); });
            appC.setOnClickListener(v -> { scopeApp[0] = true; RamblerUiFactory.styleSelectableChip(activity, allC, pal, false, 999, pal.surfaceAlt); RamblerUiFactory.styleSelectableChip(activity, appC, pal, true, 999, pal.surfaceAlt); });
            sr.addView(allC, RamblerUiFactory.weight1(activity, 0, 6)); sr.addView(appC, RamblerUiFactory.weight1(activity, 6, 0)); root.addView(sr, RamblerUiFactory.matchWrap(activity, 6, 0));
        }

        AlertDialog[] dlgRef = new AlertDialog[1]; Handler h = new Handler(Looper.getMainLooper());
        Runnable runReplaceOnly = () -> {
            String f = RamblerUiFactory.trimmedTextOf(findIn), r = RamblerUiFactory.trimmedTextOf(replIn);
            if (f.isEmpty()) { Toast.makeText(activity, "Tap or enter the misheard text to find.", Toast.LENGTH_SHORT).show(); return; }
            upsertLearnedReplaceRule(activity, f, r, scopeApp[0] ? pkgName : "", wwBox.isChecked());
            Toast.makeText(activity, "Saved Find & Replace: \"" + f + "\" → " + (r.isEmpty() ? "(delete)" : ("\"" + r + "\"")), Toast.LENGTH_SHORT).show();
            if (onSaved != null) onSaved.run(); if (dlgRef[0] != null) dlgRef[0].dismiss();
        };
        LinearLayout actions = RamblerUiFactory.col(activity);
        if (dictAvail) {
            actions.addView(actionBtn(activity, pal, "Fix & Learn (Dictionary + Replace)", true, () -> {
                String f = RamblerUiFactory.trimmedTextOf(findIn), r = RamblerUiFactory.trimmedTextOf(replIn);
                if (r.isEmpty()) { Toast.makeText(activity, "Enter the correct word first.", Toast.LENGTH_SHORT).show(); return; }
                if (f.isEmpty()) { Toast.makeText(activity, "Tap or enter the misheard word to replace.", Toast.LENGTH_SHORT).show(); return; }
                upsertLearnedReplaceRule(activity, f, r, scopeApp[0] ? pkgName : "", wwBox.isChecked());
                addWordAsync(activity, h, r, true, (ok, full) -> {
                    Toast.makeText(activity, ok ? String.format(Locale.US, "Added \"%s\" to dictionary & saved \"%s\" → \"%s\".", r, f, r)
                            : (full ? String.format(Locale.US, "Saved rule \"%s\" → \"%s\" — Dictionary is full (500-word limit).", f, r)
                            : String.format(Locale.US, "Saved rule \"%s\" → \"%s\" (dictate once to initialize dictionary).", f, r)), Toast.LENGTH_LONG).show();
                    if (onSaved != null) onSaved.run();
                });
                if (dlgRef[0] != null) dlgRef[0].dismiss();
            }), RamblerUiFactory.matchWrap());
            LinearLayout sec = RamblerUiFactory.row(activity);
            sec.addView(actionBtn(activity, pal, "Dictionary only", false, () -> {
                String w = RamblerUiFactory.trimmedTextOf(replIn); if (w.isEmpty()) w = RamblerUiFactory.trimmedTextOf(findIn);
                if (w.isEmpty()) { Toast.makeText(activity, "Tap a word chip or type a word to add.", Toast.LENGTH_SHORT).show(); return; }
                final String tw = w;
                addWordAsync(activity, h, tw, true, (ok, full) -> {
                    Toast.makeText(activity, ok ? ("Added \"" + tw + "\" to Rambler voice dictionary.") : (full ? "Dictionary is full (500-word limit)." : "Rambler dictionary isn't ready yet. Dictate once and try again."), Toast.LENGTH_SHORT).show();
                    if (onSaved != null) onSaved.run();
                });
                if (dlgRef[0] != null) dlgRef[0].dismiss();
            }), RamblerUiFactory.weight1(activity, 0, 4));
            sec.addView(actionBtn(activity, pal, "Replace only", false, runReplaceOnly), RamblerUiFactory.weight1(activity, 4, 0));
            actions.addView(sec, RamblerUiFactory.matchWrap(activity, 8, 0));
        } else actions.addView(actionBtn(activity, pal, "Save Find & Replace rule", true, runReplaceOnly), RamblerUiFactory.matchWrap());
        root.addView(actions, RamblerUiFactory.matchWrap(activity, 14, 0));

        AlertDialog dlg = new AlertDialog.Builder(activity).setTitle("Fix & learn").setView(RamblerUiFactory.wrapScroll(activity, root)).setNegativeButton("Cancel", null).create();
        dlgRef[0] = dlg; RamblerEnhancementsActivity.showTrackedDialog(activity, dlg);
    }

    private static void addWordChips(Activity activity, LinearLayout root, RamblerWaveformDialogs.Palette pal, List<String> tokens,
            int[] selRange, List<TextView> chips, boolean[] syncing, EditText findIn, Runnable styleChips) {
        LinearLayout rows = RamblerUiFactory.col(activity), curRow = RamblerUiFactory.rowCenter(activity, 0, 0, 0, 6);
        ScrollView scroll = RamblerUiFactory.wrapScroll(activity, rows);
        int avail = Math.max(RamblerUiFactory.dp(activity, 240), activity.getResources().getDisplayMetrics().widthPixels - RamblerUiFactory.dp(activity, 96)),
                gap = RamblerUiFactory.dp(activity, 6), rowW = 0;
        for (int i = 0; i < tokens.size(); i++) {
            final int idx = i; String w = tokens.get(i);
            TextView chip = RamblerUiFactory.text(activity, w, 13f, pal.primary, false);
            chip.setPadding(RamblerUiFactory.dp(activity, 11), RamblerUiFactory.dp(activity, 6), RamblerUiFactory.dp(activity, 11), RamblerUiFactory.dp(activity, 6));
            chip.setClickable(true); chip.setFocusable(true); RamblerUiFactory.styleSelectableChip(activity, chip, pal, false, 999, pal.surfaceAlt);
            chip.setOnClickListener(v -> {
                if (selRange[0] < 0) { selRange[0] = idx; selRange[1] = idx; }
                else if (selRange[0] == idx && selRange[1] == idx) { selRange[0] = -1; selRange[1] = -1; }
                else if (idx == selRange[1] + 1) selRange[1] = idx; else if (idx == selRange[0] - 1) selRange[0] = idx;
                else if (idx == selRange[1] && selRange[1] > selRange[0]) selRange[1] = idx - 1;
                else if (idx == selRange[0] && selRange[1] > selRange[0]) selRange[0] = idx + 1;
                else { selRange[0] = idx; selRange[1] = idx; }
                styleChips.run(); syncing[0] = true;
                try { if (selRange[0] >= 0 && selRange[1] >= selRange[0]) { String ph = String.join(" ", tokens.subList(selRange[0], selRange[1] + 1)); findIn.setText(ph); findIn.setSelection(ph.length()); } else findIn.setText(""); }
                finally { syncing[0] = false; }
            });
            chips.add(chip);
            int est = Math.round(chip.getPaint().measureText(w)) + RamblerUiFactory.dp(activity, 24);
            if (rowW > 0 && rowW + est > avail) { rows.addView(curRow, RamblerUiFactory.matchWrap()); curRow = RamblerUiFactory.rowCenter(activity, 0, 0, 0, 6); rowW = 0; }
            curRow.addView(chip, RamblerUiFactory.wrap(activity, 0, 6)); rowW += est + gap;
        }
        if (curRow.getChildCount() > 0) rows.addView(curRow, RamblerUiFactory.matchWrap());
        LinearLayout.LayoutParams lp = RamblerUiFactory.matchWrap(activity, 8, 6);
        if (tokens.size() > 16) lp.height = RamblerUiFactory.dp(activity, 136);
        RamblerUiFactory.enableNestedVerticalScroll(scroll, false); root.addView(scroll, lp);
    }

    static void addWordToDictionaryAsync(Activity a, Handler h, String word, BoolCallback cb) {
        addWordAsync(a, h, word, false, (ok, ig) -> { if (cb != null) cb.onDone(ok); });
    }
    private static void addWordAsync(Activity act, Handler h, String word, boolean checkCeiling, DictAddCallback cb) {
        if (act == null || h == null) return;
        Context app = act.getApplicationContext() != null ? act.getApplicationContext() : act; WeakReference<Activity> ref = new WeakReference<>(act);
        Thread t = new Thread(() -> {
            boolean ok = RamblerMuseStatsBridge.addWords(app, Collections.singletonList(word)), full = checkCeiling && !ok && RamblerMuseStatsBridge.isAtCeiling(app);
            h.post(() -> { if (RamblerUiFactory.isUsable(ref.get()) && cb != null) cb.onDone(ok, full); });
        }, "rambler-fix-learn"); t.setDaemon(true); t.start();
    }
    private static TextView actionBtn(Context ctx, RamblerWaveformDialogs.Palette pal, String l, boolean pri, Runnable onClick) {
        TextView b = RamblerUiFactory.actionChip(ctx, pal, l, pri ? pal.selected : pal.surfaceAlt, pri ? pal.accent : pal.primary, pri ? pal.accent : pal.stroke, 12, 12, 11, true, onClick);
        b.setTextSize(TypedValue.COMPLEX_UNIT_SP, pri ? 13f : 12f); return b;
    }

    static void addLearnedFixesRow(Activity act, LinearLayout container, List<RamblerLearnedFixes.FixRecord> all, boolean autoLearnOn, Runnable invalidateDict, Runnable onRefresh) {
        List<RamblerLearnedFixes.FixRecord> active = RamblerLearnedFixes.readActiveFixes(act), pending = RamblerLearnedFixes.tracking(all);
        Set<String> nonBlk = new HashSet<>();
        for (RamblerLearnedFixes.FixRecord r : RamblerLearnedFixes.learned(all)) nonBlk.add(r.id());
        for (RamblerLearnedFixes.FixRecord r : pending) nonBlk.add(r.id());
        int blocked = 0; for (RamblerLearnedFixes.FixRecord r : all) if (!nonBlk.contains(r.id())) blocked++;
        boolean hasAny = !all.isEmpty();
        RamblerUiFactory.addSettingsRow(act, container, "Learned fixes",
                active.size() + " active, " + pending.size() + " pending" + (blocked > 0 ? (", " + blocked + " blocked") : "") + (!autoLearnOn ? " (Auto-learn paused)" : "")
                        + (hasAny ? ". Tap to inspect, promote, pause, or delete." : ". Clearing the voice dictionary below also clears these."),
                Integer.toString(all.size()), hasAny, hasAny ? () -> openLearnedFixesDialog(act, invalidateDict, onRefresh) : null);
    }

    private static void openLearnedFixesDialog(Activity act, Runnable invalidateDict, Runnable onRefresh) {
        List<RamblerLearnedFixes.FixRecord> all = RamblerLearnedFixes.readRecords(act);
        if (all.isEmpty()) { Toast.makeText(act, "No learned or pending fixes recorded yet.", Toast.LENGTH_SHORT).show(); return; }
        Set<String> disIds = RamblerLearnedFixes.readDisabledIds(act), lrnIds = new HashSet<>(), seen = new HashSet<>();
        List<RamblerLearnedFixes.FixRecord> lrn = RamblerLearnedFixes.learned(all), pnd = RamblerLearnedFixes.tracking(all), items = new ArrayList<>(all.size());
        for (RamblerLearnedFixes.FixRecord f : lrn) { lrnIds.add(f.id()); if (seen.add(f.id())) items.add(f); }
        for (RamblerLearnedFixes.FixRecord p : pnd) if (seen.add(p.id())) items.add(p);
        for (RamblerLearnedFixes.FixRecord r : all) if (seen.add(r.id())) items.add(r);
        String[] labels = new String[items.size()];
        for (int i = 0; i < items.size(); i++) {
            RamblerLearnedFixes.FixRecord r = items.get(i);
            String st = lrnIds.contains(r.id()) ? (disIds.contains(r.id()) ? "Paused" : "Learned") : ((r.contradictions > 0 || r.count >= RamblerLearnedFixes.MINIMUM_COUNT) ? "Blocked" : "Pending");
            labels[i] = r.heard + " \u2192 " + r.meant + "  [" + st + ", \u00d7" + r.count + "]";
        }
        RamblerEnhancementsActivity.showTrackedDialog(act, new AlertDialog.Builder(act).setTitle("Learned fixes (" + items.size() + ")")
                .setItems(labels, (d, w) -> showLearnedFixActionsDialog(act, items.get(w), lrnIds, disIds, invalidateDict, onRefresh)).setNegativeButton("Close", null));
    }

    private static void showLearnedFixActionsDialog(Activity act, RamblerLearnedFixes.FixRecord chosen, Set<String> lrnIds, Set<String> disIds, Runnable invalidateDict, Runnable onRefresh) {
        boolean isL = lrnIds.contains(chosen.id()), isD = disIds.contains(chosen.id());
        AlertDialog.Builder b = new AlertDialog.Builder(act).setTitle(chosen.heard + " \u2192 " + chosen.meant)
                .setMessage("Seen " + chosen.count + " time(s)" + (chosen.contradictions > 0 ? " (" + chosen.contradictions + " contradicting edit(s))" : ""))
                .setNegativeButton("Cancel", null).setNeutralButton("Delete", (d, w) -> { RamblerLearnedFixes.deleteRecord(act, chosen.id()); Toast.makeText(act, "Deleted fix.", Toast.LENGTH_SHORT).show(); onRefresh.run(); });
        if (isL) b.setPositiveButton(isD ? "Enable" : "Disable", (d, w) -> { RamblerLearnedFixes.setFixDisabled(act, chosen.id(), !isD); Toast.makeText(act, isD ? "Fix enabled." : "Fix paused.", Toast.LENGTH_SHORT).show(); onRefresh.run(); });
        else b.setPositiveButton("Promote now", (d, w) -> {
            RamblerLearnedFixes.promoteRecordNow(act, chosen.id(), System.currentTimeMillis());
            addWordAsync(act, new Handler(Looper.getMainLooper()), chosen.meant, true, (ok, full) -> {
                if (ok) invalidateDict.run();
                Toast.makeText(act, ok ? ("Promoted & added \"" + chosen.meant + "\" to voice dictionary.")
                        : (full ? "Dictionary is full (500-word limit)." : "Promoted fix (dictate once to seed into voice dictionary)."), Toast.LENGTH_SHORT).show();
                onRefresh.run();
            });
        });
        RamblerEnhancementsActivity.showTrackedDialog(act, b);
    }

    static Runnable buildHistoryListSection(Activity act, LinearLayout container, String query, Consumer<String> onQuery,
            Supplier<Map<String, String>> labelCache, Runnable ensureAppsLoaded, Runnable onRefresh) {
        ensureAppsLoaded.run(); RamblerWaveformDialogs.Palette pal = RamblerUiFactory.palette(act);
        List<RamblerTextPipeline.HistoryEntry> entries = new ArrayList<>(RamblerTextPipeline.readHistory(act));
        RamblerUiFactory.SearchBarViews search = RamblerUiFactory.searchBar(act, "Search " + entries.size() + " dictations or apps…", query, "Clear all", pal, null);
        String[] curQuery = {query == null ? "" : query};
        Runnable syncClear = () -> { boolean h = !entries.isEmpty(); search.actionBtn.setTextColor(h ? pal.accent : pal.secondary); search.actionBtn.setAlpha(h ? 1f : 0.5f); search.actionBtn.setClickable(h); search.actionBtn.setFocusable(h); };
        syncClear.run(); container.addView(search.container, RamblerUiFactory.matchWrap(act, 4, 10));
        LinearLayout listBox = RamblerUiFactory.col(act); container.addView(listBox, RamblerUiFactory.matchWrap());
        SimpleDateFormat fmt = new SimpleDateFormat("MMM d, HH:mm", Locale.getDefault());
        Runnable[] rebuild = new Runnable[1];
        rebuild[0] = () -> {
            Map<String, String> labels = labelCache.get(); String q = curQuery[0].trim().toLowerCase(Locale.ROOT);
            listBox.removeAllViews(); int shown = 0;
            for (RamblerTextPipeline.HistoryEntry e : entries) {
                String app = (labels != null && !e.packageName.isEmpty() && labels.containsKey(e.packageName)) ? labels.get(e.packageName) : (e.packageName.isEmpty() ? "Unknown app" : e.packageName);
                if (!q.isEmpty() && !e.text.toLowerCase(Locale.ROOT).contains(q) && !app.toLowerCase(Locale.ROOT).contains(q) && !e.packageName.toLowerCase(Locale.ROOT).contains(q)) continue;
                shown++;
                LinearLayout card = RamblerUiFactory.card(act, 14, 11, false), meta = RamblerUiFactory.rowCenter(act);
                card.setClickable(true); card.setFocusable(true);
                card.setOnClickListener(v -> { RamblerProductivityDialogs.copyToClipboard(act, e.text); Toast.makeText(act, "Copied to clipboard.", Toast.LENGTH_SHORT).show(); });
                card.setOnLongClickListener(v -> { show(act, e, app, RamblerDynamicConfig.FEATURE_PERSONAL_DICTIONARY, null); return true; });
                String ts = e.timestampMs > 0 ? fmt.format(new Date(e.timestampMs)) : "";
                meta.addView(RamblerUiFactory.text(act, ts.isEmpty() ? app : (app + " · " + ts), 11f, pal.accent, true), RamblerUiFactory.weight1());
                meta.addView(RamblerUiFactory.linkAction(act, "Fix & learn", 11f, pal.accent, 8, 2, 8, 2, () -> show(act, e, app, RamblerDynamicConfig.FEATURE_PERSONAL_DICTIONARY, null)));
                meta.addView(RamblerUiFactory.linkAction(act, "Delete", 11f, pal.secondary, 8, 2, 2, 2, () -> {
                    RamblerTextPipeline.deleteHistoryEntry(act, e.id); entries.remove(e);
                    search.input.setHint("Search " + entries.size() + " dictations or apps…"); syncClear.run(); rebuild[0].run();
                }));
                card.addView(meta); card.addView(RamblerUiFactory.text(act, e.text, 13f, pal.primary, false), RamblerUiFactory.matchWrap(act, 4, 0));
                listBox.addView(card, RamblerUiFactory.matchWrap(act, 0, 8));
            }
            if (shown == 0) listBox.addView(RamblerUiFactory.emptyMessage(act, entries.isEmpty() ? "No dictations saved yet. Tap any future dictation here to copy it." : "No matching dictations.", pal));
        };
        search.actionBtn.setOnClickListener(v -> {
            if (!entries.isEmpty()) RamblerUiFactory.showConfirm(act, "Clear dictation history?", "Delete all " + entries.size() + " saved local dictations?",
                    "Confirm", () -> { RamblerTextPipeline.clearHistory(act); entries.clear(); onRefresh.run(); });
        });
        RamblerUiFactory.onTextChanged(search.input, t -> { curQuery[0] = t == null ? "" : t; onQuery.accept(curQuery[0]); rebuild[0].run(); });
        rebuild[0].run(); return rebuild[0];
    }
}
