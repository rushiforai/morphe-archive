package dev.abotmaker.ramblerenhancements;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.text.InputType;
import android.view.View;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Searchable, tabbed Personalized Strip 2.0 Manager dialog ({@code All | Pinned | @ | # | / | Mail/Num}).
 *
 * <p>Supports pinning/unpinning entries, inline creation of {@code /snippet} trigger→expansion
 * rules or {@code @}/{@code #}/{@code /}/email/phone entries, and rapid single-tap or multi-select
 * deletion without dismissing the dialog.</p>
 */
final class RamblerStripManagerDialog {
    static final int TAB_ALL = 0;
    static final int TAB_PINNED = 1;
    static final int TAB_AT = 2;
    static final int TAB_HASH = 3;
    static final int TAB_SLASH = 4;
    static final int TAB_MAIL_NUM = 5;

    private static final String[] TAB_TITLES = {"All", "Pinned", "@", "#", "/", "Mail/Num"};
    private static final int ADD_MODE_NONE = 0;
    private static final int ADD_MODE_SNIPPET = 1;
    private static final int ADD_MODE_ENTRY = 2;

    private RamblerStripManagerDialog() {
    }

    static boolean matchesTab(RamblerAtMentionStore.Entry entry, int tab) {
        if (entry == null || entry.token == null || entry.token.isEmpty()) return false;
        return switch (tab) {
            case TAB_PINNED -> entry.pinned;
            case TAB_AT -> entry.token.startsWith("@");
            case TAB_HASH -> entry.token.startsWith("#");
            case TAB_SLASH -> entry.token.startsWith("/");
            case TAB_MAIL_NUM -> !entry.token.startsWith("@")
                    && !entry.token.startsWith("#")
                    && !entry.token.startsWith("/");
            default -> true;
        };
    }

    static AlertDialog show(Activity activity, Runnable onChanged) {
        return show(activity, onChanged, null);
    }

    static AlertDialog show(Activity activity, Runnable onChanged, Runnable onDismiss) {
        if (activity == null) return null;
        RamblerWaveformDialogs.Palette pal = RamblerUiFactory.palette(activity);
        List<RamblerAtMentionStore.Entry> entries = new ArrayList<>();
        int[] activeTab = {TAB_ALL};
        int[] addMode = {ADD_MODE_NONE};
        boolean[] multiSelectMode = {false};
        Set<String> selectedTokens = new LinkedHashSet<>();
        AlertDialog[] dialogRef = new AlertDialog[1];

        LinearLayout root = RamblerUiFactory.col(activity, 16, 10, 16, 4);
        int noSugg = InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS;

        EditText searchInput = RamblerUiFactory.singleLineInput(
                activity, "Search @handles, #tags, /snippets, emails…", null, noSugg, pal);
        root.addView(searchInput, RamblerUiFactory.matchWrap());

        // Tab strip
        HorizontalScrollView tabScroll = new HorizontalScrollView(activity);
        tabScroll.setHorizontalScrollBarEnabled(false);
        LinearLayout tabRow = RamblerUiFactory.row(activity);
        tabScroll.addView(tabRow, RamblerUiFactory.wrap());
        root.addView(tabScroll, RamblerUiFactory.matchWrap(activity, 6, 8));

        TextView[] tabViews = new TextView[TAB_TITLES.length];
        for (int i = 0; i < TAB_TITLES.length; i++) {
            TextView tab = RamblerUiFactory.chipButton(activity, "", pal, false, 999, pal.surfaceAlt, 11, 6);
            tabRow.addView(tab, RamblerUiFactory.wrap(activity, 0, 6));
            tabViews[i] = tab;
        }

        // Toolbar row: + /snippet | + Entry | Select
        LinearLayout toolsRow = RamblerUiFactory.row(activity);
        TextView addSnippetBtn = actionChip(activity, "+ /snippet", pal, false);
        TextView addEntryBtn = actionChip(activity, "+ Entry", pal, false);
        TextView selectBtn = actionChip(activity, "Select", pal, false);
        toolsRow.addView(addSnippetBtn, RamblerUiFactory.weight1(activity, 0, 4));
        toolsRow.addView(addEntryBtn, RamblerUiFactory.weight1(activity, 2, 4));
        toolsRow.addView(selectBtn, RamblerUiFactory.weight1(activity, 2, 0));
        root.addView(toolsRow, RamblerUiFactory.matchWrap(activity, 0, 8));

        // Multi-delete action bar
        LinearLayout multiDeleteBar = RamblerUiFactory.rowCenter(activity, 10, 7, 10, 7);
        multiDeleteBar.setBackground(RamblerUiFactory.roundedBg(activity, pal.selected, 10));
        multiDeleteBar.setVisibility(View.GONE);
        TextView multiCountLabel = RamblerUiFactory.text(activity, "", 12f, pal.primary, true);
        multiDeleteBar.addView(multiCountLabel, RamblerUiFactory.weight1());
        TextView deleteSelectedBtn = RamblerUiFactory.linkAction(activity, "Delete selected", 12f, pal.accent, 10, 4, 4, 4, null);
        multiDeleteBar.addView(deleteSelectedBtn);
        root.addView(multiDeleteBar, RamblerUiFactory.matchWrap(activity, 0, 8));

        // Inline Add Panel
        LinearLayout addPanel = RamblerUiFactory.col(activity, 12, 10, 12, 10);
        addPanel.setBackground(RamblerUiFactory.roundedBg(activity, pal.surfaceAlt, 12, 1, pal.stroke));
        addPanel.setVisibility(View.GONE);
        TextView addPanelTitle = RamblerUiFactory.fieldLabel(activity, "", pal);
        addPanel.addView(addPanelTitle);
        EditText primaryInput = RamblerUiFactory.singleLineInput(activity, "", null, noSugg, pal);
        addPanel.addView(primaryInput, RamblerUiFactory.matchWrap());
        EditText expansionInput = RamblerUiFactory.multiLineInput(
                activity, "Expansion text (supports {{date}}, {{time}}, {{now}}, {{bdate}})", null,
                noSugg | InputType.TYPE_TEXT_FLAG_MULTI_LINE, 2, 4);
        expansionInput.setTextColor(pal.primary);
        expansionInput.setHintTextColor(pal.secondary);
        addPanel.addView(expansionInput, RamblerUiFactory.matchWrap());

        LinearLayout addBottomRow = RamblerUiFactory.rowCenter(activity);
        CheckBox pinNewBox = RamblerUiFactory.checkBox(activity, "Pin to top", 12f, pal.primary, true);
        addBottomRow.addView(pinNewBox, RamblerUiFactory.weight1());
        TextView saveAddBtn = actionChip(activity, "Save", pal, true);
        addBottomRow.addView(saveAddBtn, RamblerUiFactory.wrap());
        addPanel.addView(addBottomRow, RamblerUiFactory.matchWrap());
        root.addView(addPanel, RamblerUiFactory.matchWrap(activity, 0, 8));

        // Scrollable list
        LinearLayout listBox = RamblerUiFactory.col(activity);
        ScrollView listScroll = RamblerUiFactory.wrapScroll(activity, listBox);
        RamblerUiFactory.enableNestedVerticalScroll(listScroll, true);
        root.addView(listScroll, RamblerUiFactory.matchHeight(activity, 310));

        Runnable[] rebuildRef = new Runnable[1];

        Runnable reloadEntries = () -> {
            entries.clear();
            List<RamblerAtMentionStore.Entry> fresh = RamblerAtMentionStore.readEntries(activity);
            if (fresh != null) entries.addAll(fresh);
            Collections.sort(entries, (a, b) -> {
                if (a.pinned != b.pinned) return a.pinned ? -1 : 1;
                int rec = Long.compare(b.lastUsedMs, a.lastUsedMs);
                if (rec != 0) return rec;
                int cnt = Integer.compare(b.count, a.count);
                return cnt != 0 ? cnt : a.token.compareToIgnoreCase(b.token);
            });
            Set<String> valid = new LinkedHashSet<>();
            for (RamblerAtMentionStore.Entry e : entries) {
                if (e != null && e.token != null && selectedTokens.contains(e.token)) valid.add(e.token);
            }
            selectedTokens.clear();
            selectedTokens.addAll(valid);
        };

        Runnable syncAddPanel = () -> {
            styleChip(activity, addSnippetBtn, pal, addMode[0] == ADD_MODE_SNIPPET);
            styleChip(activity, addEntryBtn, pal, addMode[0] == ADD_MODE_ENTRY);
            styleChip(activity, selectBtn, pal, multiSelectMode[0]);
            boolean adding = addMode[0] != ADD_MODE_NONE;
            addPanel.setVisibility(adding ? View.VISIBLE : View.GONE);
            listScroll.setVisibility(adding ? View.GONE : View.VISIBLE);
            if (addMode[0] == ADD_MODE_SNIPPET) {
                addPanelTitle.setText("Add /snippet (trigger → expansion)");
                primaryInput.setHint("Trigger (e.g. /sig or /addr)");
                expansionInput.setVisibility(View.VISIBLE);
                pinNewBox.setVisibility(View.VISIBLE);
            } else if (addMode[0] == ADD_MODE_ENTRY) {
                addPanelTitle.setText("Add @handle, #hashtag, /cmd, email, or phone");
                primaryInput.setHint("@user #project /plan name@mail.com +88017...");
                expansionInput.setVisibility(View.GONE);
                pinNewBox.setVisibility(View.GONE);
            }
        };

        Runnable syncMultiBar = () -> {
            multiDeleteBar.setVisibility(multiSelectMode[0] ? View.VISIBLE : View.GONE);
            if (!multiSelectMode[0]) return;
            int sel = selectedTokens.size();
            multiCountLabel.setText(sel == 0 ? "Tap entries to select for deletion" : (sel + " selected"));
            deleteSelectedBtn.setEnabled(sel > 0);
            deleteSelectedBtn.setAlpha(sel > 0 ? 1.0f : 0.45f);
        };

        Runnable notifyChanged = () -> {
            reloadEntries.run();
            rebuildRef[0].run();
            if (onChanged != null) onChanged.run();
        };

        rebuildRef[0] = () -> {
            if (dialogRef[0] != null) dialogRef[0].setTitle("Personalized strip (" + entries.size() + ")");
            for (int t = 0; t < TAB_TITLES.length; t++) {
                int count = 0;
                for (RamblerAtMentionStore.Entry e : entries) {
                    if (matchesTab(e, t)) count++;
                }
                tabViews[t].setText(TAB_TITLES[t] + " (" + count + ")");
                styleChip(activity, tabViews[t], pal, activeTab[0] == t);
            }
            syncMultiBar.run();

            String query = RamblerUiFactory.trimmedTextOf(searchInput).toLowerCase(Locale.ROOT);
            listBox.removeAllViews();
            int shown = 0;
            for (RamblerAtMentionStore.Entry entry : entries) {
                if (!matchesTab(entry, activeTab[0])) continue;
                if (!query.isEmpty()
                        && !entry.token.toLowerCase(Locale.ROOT).contains(query)
                        && (entry.expansion == null || !entry.expansion.toLowerCase(Locale.ROOT).contains(query))) {
                    continue;
                }
                shown++;
                boolean isSelected = multiSelectMode[0] && selectedTokens.contains(entry.token);
                LinearLayout row = RamblerUiFactory.rowCenter(activity, 12, 9, 10, 9);
                row.setBackground(RamblerWaveformDialogs.tileBackground(activity, isSelected));

                if (multiSelectMode[0]) {
                    CheckBox cb = new CheckBox(activity);
                    cb.setChecked(isSelected);
                    cb.setClickable(false);
                    cb.setFocusable(false);
                    row.addView(cb);
                    row.setClickable(true);
                    row.setFocusable(true);
                    row.setOnClickListener(v -> {
                        if (!selectedTokens.remove(entry.token)) selectedTokens.add(entry.token);
                        rebuildRef[0].run();
                    });
                }

                LinearLayout textCol = RamblerUiFactory.col(activity);
                textCol.addView(RamblerUiFactory.text(activity,
                        (entry.pinned ? "★ " : "") + entry.token, 14f, pal.primary, entry.pinned));
                StringBuilder meta = new StringBuilder();
                if (entry.expansion != null && !entry.expansion.isEmpty()) {
                    String preview = entry.expansion.length() > 64 ? entry.expansion.substring(0, 64) + "…" : entry.expansion;
                    meta.append("→ ").append(preview).append(" · ");
                }
                meta.append("×").append(entry.count);
                if (entry.pinned) meta.append(" · Pinned");
                textCol.addView(RamblerUiFactory.text(activity, meta.toString(), 11f, pal.secondary, false));
                row.addView(textCol, RamblerUiFactory.weight1());

                if (!multiSelectMode[0]) {
                    row.addView(RamblerUiFactory.linkAction(activity,
                            entry.pinned ? "Unpin" : "Pin", 12f, entry.pinned ? pal.secondary : pal.accent,
                            8, 5, 8, 5, () -> {
                                boolean nextPinned = !entry.pinned;
                                if (!RamblerAtMentionStore.setPinned(activity, entry.token, nextPinned)) {
                                    Toast.makeText(activity, nextPinned
                                            ? "Could not pin entry (maximum pins reached or storage locked)."
                                            : "Could not unpin entry.", Toast.LENGTH_SHORT).show();
                                    return;
                                }
                                notifyChanged.run();
                            }));
                    row.addView(RamblerUiFactory.linkAction(activity, "Remove", 12f, pal.secondary,
                            8, 5, 4, 5, () -> {
                                if (RamblerAtMentionStore.forgetToken(activity, entry.token)) {
                                    notifyChanged.run();
                                } else {
                                    Toast.makeText(activity, "Could not remove entry.", Toast.LENGTH_SHORT).show();
                                }
                            }));
                }
                listBox.addView(row, RamblerUiFactory.matchWrap(activity, 0, 6));
            }
            if (shown == 0) {
                listBox.addView(RamblerUiFactory.emptyMessage(activity,
                        entries.isEmpty()
                                ? "No saved strip entries yet. Use + /snippet or + Entry above."
                                : "No matching entries in this tab.", pal));
            }
        };

        for (int i = 0; i < tabViews.length; i++) {
            final int tabIdx = i;
            tabViews[i].setOnClickListener(v -> { activeTab[0] = tabIdx; rebuildRef[0].run(); });
        }

        addSnippetBtn.setOnClickListener(v -> {
            addMode[0] = (addMode[0] == ADD_MODE_SNIPPET) ? ADD_MODE_NONE : ADD_MODE_SNIPPET;
            primaryInput.setText("");
            expansionInput.setText("");
            syncAddPanel.run();
        });
        addEntryBtn.setOnClickListener(v -> {
            addMode[0] = (addMode[0] == ADD_MODE_ENTRY) ? ADD_MODE_NONE : ADD_MODE_ENTRY;
            primaryInput.setText("");
            syncAddPanel.run();
        });
        selectBtn.setOnClickListener(v -> {
            multiSelectMode[0] = !multiSelectMode[0];
            selectedTokens.clear();
            syncAddPanel.run();
            rebuildRef[0].run();
        });

        deleteSelectedBtn.setOnClickListener(v -> {
            if (selectedTokens.isEmpty()) return;
            int removed = 0;
            for (String tok : new ArrayList<>(selectedTokens)) {
                if (RamblerAtMentionStore.forgetToken(activity, tok)) removed++;
            }
            selectedTokens.clear();
            notifyChanged.run();
            Toast.makeText(activity, "Removed " + removed + " entry(s).", Toast.LENGTH_SHORT).show();
        });

        saveAddBtn.setOnClickListener(v -> {
            String primary = RamblerUiFactory.trimmedTextOf(primaryInput);
            if (addMode[0] == ADD_MODE_SNIPPET) {
                String expansion = RamblerUiFactory.trimmedTextOf(expansionInput);
                if (primary.isEmpty()) {
                    Toast.makeText(activity, "Enter a /trigger (e.g. /sig).", Toast.LENGTH_SHORT).show();
                    return;
                }
                if (!primary.startsWith("/")) primary = "/" + primary;
                if (expansion.isEmpty()) {
                    Toast.makeText(activity, "Enter the expansion text.", Toast.LENGTH_SHORT).show();
                    return;
                }
                if (!RamblerAtMentionStore.putSlashSnippet(activity, primary, expansion, pinNewBox.isChecked())) {
                    Toast.makeText(activity, "Could not save snippet (check /trigger format without spaces, or pin limit).", Toast.LENGTH_LONG).show();
                    return;
                }
                primaryInput.setText("");
                expansionInput.setText("");
                addMode[0] = ADD_MODE_NONE;
                syncAddPanel.run();
                activeTab[0] = TAB_SLASH;
                if (searchInput.getText() != null && searchInput.getText().length() > 0) searchInput.setText("");
                notifyChanged.run();
                Toast.makeText(activity, "Saved snippet " + primary + ".", Toast.LENGTH_SHORT).show();
            } else if (addMode[0] == ADD_MODE_ENTRY) {
                if (primary.isEmpty()) {
                    Toast.makeText(activity, "Enter @handles, #hashtags, /commands, emails, or numbers.", Toast.LENGTH_SHORT).show();
                    return;
                }
                int added = RamblerAtMentionStore.recordManualTokensFromText(activity, primary);
                if (added > 0) {
                    primaryInput.setText("");
                    addMode[0] = ADD_MODE_NONE;
                    syncAddPanel.run();
                    activeTab[0] = TAB_ALL;
                    if (searchInput.getText() != null && searchInput.getText().length() > 0) searchInput.setText("");
                    notifyChanged.run();
                    Toast.makeText(activity, "Saved " + added + " entry(s).", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(activity, "Enter valid @handles, #tags, /commands, emails, or numbers.", Toast.LENGTH_SHORT).show();
                }
            }
        });

        RamblerUiFactory.onTextChanged(searchInput, s -> rebuildRef[0].run());
        reloadEntries.run();
        syncAddPanel.run();

        ScrollView outerScroll = RamblerUiFactory.wrapScroll(activity, root);
        outerScroll.setFillViewport(true);

        AlertDialog dialog = new AlertDialog.Builder(activity)
                .setTitle("Personalized strip (" + entries.size() + ")")
                .setView(outerScroll)
                .setPositiveButton("Done", null)
                .setNeutralButton("Clear all", null)
                .create();
        dialogRef[0] = dialog;
        dialog.setOnShowListener(d -> {
            View clearBtn = dialog.getButton(AlertDialog.BUTTON_NEUTRAL);
            if (clearBtn != null) {
                clearBtn.setOnClickListener(v -> {
                    if (entries.isEmpty()) return;
                    new AlertDialog.Builder(activity)
                            .setTitle("Clear all strip entries?")
                            .setMessage("Remove all " + entries.size()
                                    + " saved @mentions, #hashtags, /snippets, emails, and numbers?")
                            .setNegativeButton("Cancel", null)
                            .setPositiveButton("Clear", (d2, w2) -> {
                                RamblerAtMentionStore.clearAll(activity);
                                selectedTokens.clear();
                                multiSelectMode[0] = false;
                                syncAddPanel.run();
                                notifyChanged.run();
                                Toast.makeText(activity, "Cleared personalized strip entries.", Toast.LENGTH_SHORT).show();
                            })
                            .show();
                });
            }
        });
        if (onDismiss != null) dialog.setOnDismissListener(d -> onDismiss.run());
        rebuildRef[0].run();
        dialog.show();
        return dialog;
    }

    private static TextView actionChip(
            Context ctx, String label, RamblerWaveformDialogs.Palette pal, boolean active) {
        return RamblerUiFactory.chipButton(ctx, label, pal, active, 999, pal.surfaceAlt, 10, 7);
    }

    private static void styleChip(
            Context ctx, TextView chip, RamblerWaveformDialogs.Palette pal, boolean selected) {
        RamblerUiFactory.styleSelectableChip(ctx, chip, pal, selected, 999, pal.surfaceAlt);
    }
}
