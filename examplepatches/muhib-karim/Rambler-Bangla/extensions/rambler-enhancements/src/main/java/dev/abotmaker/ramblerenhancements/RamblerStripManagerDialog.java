package dev.abotmaker.ramblerenhancements;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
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

    private static final String[] TAB_TITLES = {
            "All", "Pinned", "@", "#", "/", "Mail/Num"
    };

    private static final int ADD_MODE_NONE = 0;
    private static final int ADD_MODE_SNIPPET = 1;
    private static final int ADD_MODE_ENTRY = 2;

    private RamblerStripManagerDialog() {
    }

    static boolean matchesTab(RamblerAtMentionStore.Entry entry, int tab) {
        if (entry == null || entry.token == null || entry.token.isEmpty()) {
            return false;
        }
        switch (tab) {
            case TAB_PINNED:
                return entry.pinned;
            case TAB_AT:
                return entry.token.startsWith("@");
            case TAB_HASH:
                return entry.token.startsWith("#");
            case TAB_SLASH:
                return entry.token.startsWith("/");
            case TAB_MAIL_NUM:
                return !entry.token.startsWith("@")
                        && !entry.token.startsWith("#")
                        && !entry.token.startsWith("/");
            case TAB_ALL:
            default:
                return true;
        }
    }

    static AlertDialog show(Activity activity, Runnable onChanged) {
        return show(activity, onChanged, null);
    }

    static AlertDialog show(Activity activity, Runnable onChanged, Runnable onDismiss) {
        if (activity == null) {
            return null;
        }
        final RamblerWaveformDialogs.Palette pal = RamblerWaveformDialogs.palette(activity);
        final List<RamblerAtMentionStore.Entry> entries = new ArrayList<RamblerAtMentionStore.Entry>();
        final int[] activeTab = {TAB_ALL};
        final int[] addMode = {ADD_MODE_NONE};
        final boolean[] multiSelectMode = {false};
        final Set<String> selectedTokens = new LinkedHashSet<String>();
        final AlertDialog[] dialogRef = new AlertDialog[1];

        LinearLayout root = new LinearLayout(activity);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(activity, 16), dp(activity, 10), dp(activity, 16), dp(activity, 4));

        // Search bar
        EditText searchInput = new EditText(activity);
        searchInput.setHint("Search @handles, #tags, /snippets, emails…");
        searchInput.setSingleLine(true);
        searchInput.setTextColor(pal.primary);
        searchInput.setHintTextColor(pal.secondary);
        searchInput.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        root.addView(searchInput, matchWrap());

        // Tab strip
        HorizontalScrollView tabScroll = new HorizontalScrollView(activity);
        tabScroll.setHorizontalScrollBarEnabled(false);
        LinearLayout tabRow = new LinearLayout(activity);
        tabRow.setOrientation(LinearLayout.HORIZONTAL);
        tabScroll.addView(tabRow, new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        LinearLayout.LayoutParams tabScrollLp = matchWrap();
        tabScrollLp.topMargin = dp(activity, 6);
        tabScrollLp.bottomMargin = dp(activity, 8);
        root.addView(tabScroll, tabScrollLp);

        final TextView[] tabViews = new TextView[TAB_TITLES.length];
        for (int i = 0; i < TAB_TITLES.length; i++) {
            TextView tab = new TextView(activity);
            tab.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
            tab.setPadding(dp(activity, 11), dp(activity, 6), dp(activity, 11), dp(activity, 6));
            tab.setClickable(true);
            tab.setFocusable(true);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.rightMargin = dp(activity, 6);
            tabRow.addView(tab, lp);
            tabViews[i] = tab;
        }

        // Toolbar row: + /snippet | + Entry | Multi-select delete
        LinearLayout toolsRow = new LinearLayout(activity);
        toolsRow.setOrientation(LinearLayout.HORIZONTAL);
        TextView addSnippetBtn = actionChip(activity, "+ /snippet", pal, false);
        TextView addEntryBtn = actionChip(activity, "+ Entry", pal, false);
        TextView selectBtn = actionChip(activity, "Select", pal, false);
        toolsRow.addView(addSnippetBtn, weightedLp(activity, 0, 4));
        toolsRow.addView(addEntryBtn, weightedLp(activity, 2, 4));
        toolsRow.addView(selectBtn, weightedLp(activity, 2, 0));
        LinearLayout.LayoutParams toolsLp = matchWrap();
        toolsLp.bottomMargin = dp(activity, 8);
        root.addView(toolsRow, toolsLp);

        // Multi-delete action bar (visible only when multiSelectMode is active)
        LinearLayout multiDeleteBar = new LinearLayout(activity);
        multiDeleteBar.setOrientation(LinearLayout.HORIZONTAL);
        multiDeleteBar.setGravity(Gravity.CENTER_VERTICAL);
        multiDeleteBar.setPadding(dp(activity, 10), dp(activity, 7), dp(activity, 10), dp(activity, 7));
        GradientDrawable multiBg = new GradientDrawable();
        multiBg.setColor(pal.selected);
        multiBg.setCornerRadius(dp(activity, 10));
        multiDeleteBar.setBackground(multiBg);
        multiDeleteBar.setVisibility(View.GONE);

        TextView multiCountLabel = new TextView(activity);
        multiCountLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        multiCountLabel.setTypeface(Typeface.DEFAULT_BOLD);
        multiCountLabel.setTextColor(pal.primary);
        multiDeleteBar.addView(multiCountLabel, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f));

        TextView deleteSelectedBtn = new TextView(activity);
        deleteSelectedBtn.setText("Delete selected");
        deleteSelectedBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        deleteSelectedBtn.setTypeface(Typeface.DEFAULT_BOLD);
        deleteSelectedBtn.setTextColor(pal.accent);
        deleteSelectedBtn.setPadding(dp(activity, 10), dp(activity, 4), dp(activity, 4), dp(activity, 4));
        deleteSelectedBtn.setClickable(true);
        deleteSelectedBtn.setFocusable(true);
        multiDeleteBar.addView(deleteSelectedBtn);

        LinearLayout.LayoutParams multiBarLp = matchWrap();
        multiBarLp.bottomMargin = dp(activity, 8);
        root.addView(multiDeleteBar, multiBarLp);

        // Inline Add Panel (expandable for either /snippet or general entry)
        LinearLayout addPanel = new LinearLayout(activity);
        addPanel.setOrientation(LinearLayout.VERTICAL);
        addPanel.setPadding(dp(activity, 12), dp(activity, 10), dp(activity, 12), dp(activity, 10));
        GradientDrawable addBg = new GradientDrawable();
        addBg.setColor(pal.surfaceAlt);
        addBg.setCornerRadius(dp(activity, 12));
        addBg.setStroke(dp(activity, 1), pal.stroke);
        addPanel.setBackground(addBg);
        addPanel.setVisibility(View.GONE);

        TextView addPanelTitle = new TextView(activity);
        addPanelTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        addPanelTitle.setTypeface(Typeface.DEFAULT_BOLD);
        addPanelTitle.setTextColor(pal.accent);
        addPanel.addView(addPanelTitle);

        EditText primaryInput = new EditText(activity);
        primaryInput.setSingleLine(true);
        primaryInput.setTextColor(pal.primary);
        primaryInput.setHintTextColor(pal.secondary);
        primaryInput.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        addPanel.addView(primaryInput, matchWrap());

        EditText expansionInput = new EditText(activity);
        expansionInput.setHint("Expansion text (supports {{date}}, {{time}}, {{now}}, {{bdate}})");
        expansionInput.setTextColor(pal.primary);
        expansionInput.setHintTextColor(pal.secondary);
        expansionInput.setInputType(InputType.TYPE_CLASS_TEXT
                | InputType.TYPE_TEXT_FLAG_MULTI_LINE
                | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        expansionInput.setMinLines(2);
        expansionInput.setMaxLines(4);
        addPanel.addView(expansionInput, matchWrap());

        LinearLayout addBottomRow = new LinearLayout(activity);
        addBottomRow.setOrientation(LinearLayout.HORIZONTAL);
        addBottomRow.setGravity(Gravity.CENTER_VERTICAL);

        CheckBox pinNewBox = new CheckBox(activity);
        pinNewBox.setText("Pin to top");
        pinNewBox.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        pinNewBox.setTextColor(pal.primary);
        pinNewBox.setChecked(true);
        addBottomRow.addView(pinNewBox, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f));

        TextView saveAddBtn = actionChip(activity, "Save", pal, true);
        addBottomRow.addView(saveAddBtn, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        addPanel.addView(addBottomRow, matchWrap());

        LinearLayout.LayoutParams addPanelLp = matchWrap();
        addPanelLp.bottomMargin = dp(activity, 8);
        root.addView(addPanel, addPanelLp);

        // Scrollable list of entries
        ScrollView listScroll = new ScrollView(activity);
        LinearLayout listBox = new LinearLayout(activity);
        listBox.setOrientation(LinearLayout.VERTICAL);
        listScroll.addView(listBox, matchWrap());
        listScroll.setOnTouchListener((v, event) -> {
            ViewParent parent = v.getParent();
            if (parent != null && event != null) {
                int action = event.getActionMasked();
                if (action == MotionEvent.ACTION_DOWN || action == MotionEvent.ACTION_MOVE) {
                    if (listScroll.canScrollVertically(1) || listScroll.canScrollVertically(-1)) {
                        parent.requestDisallowInterceptTouchEvent(true);
                    }
                } else if (action == MotionEvent.ACTION_UP
                        || action == MotionEvent.ACTION_CANCEL) {
                    parent.requestDisallowInterceptTouchEvent(false);
                }
            }
            return false;
        });
        root.addView(listScroll, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(activity, 310)));

        final Runnable[] rebuildRef = new Runnable[1];

        Runnable reloadEntries = () -> {
            entries.clear();
            List<RamblerAtMentionStore.Entry> fresh = RamblerAtMentionStore.readEntries(activity);
            if (fresh != null) {
                entries.addAll(fresh);
            }
            Collections.sort(entries, new Comparator<RamblerAtMentionStore.Entry>() {
                @Override
                public int compare(RamblerAtMentionStore.Entry a, RamblerAtMentionStore.Entry b) {
                    if (a.pinned != b.pinned) {
                        return a.pinned ? -1 : 1;
                    }
                    int recency = Long.compare(b.lastUsedMs, a.lastUsedMs);
                    if (recency != 0) {
                        return recency;
                    }
                    int countCmp = Integer.compare(b.count, a.count);
                    if (countCmp != 0) {
                        return countCmp;
                    }
                    return a.token.compareToIgnoreCase(b.token);
                }
            });
            // Drop any selected token that no longer exists
            Set<String> valid = new LinkedHashSet<String>();
            for (RamblerAtMentionStore.Entry e : entries) {
                if (e != null && e.token != null && selectedTokens.contains(e.token)) {
                    valid.add(e.token);
                }
            }
            selectedTokens.clear();
            selectedTokens.addAll(valid);
        };

        Runnable syncAddPanel = () -> {
            styleChip(activity, addSnippetBtn, pal, addMode[0] == ADD_MODE_SNIPPET);
            styleChip(activity, addEntryBtn, pal, addMode[0] == ADD_MODE_ENTRY);
            styleChip(activity, selectBtn, pal, multiSelectMode[0]);
            if (addMode[0] == ADD_MODE_NONE) {
                addPanel.setVisibility(View.GONE);
                listScroll.setVisibility(View.VISIBLE);
            } else if (addMode[0] == ADD_MODE_SNIPPET) {
                addPanel.setVisibility(View.VISIBLE);
                listScroll.setVisibility(View.GONE);
                addPanelTitle.setText("Add /snippet (trigger → expansion)");
                primaryInput.setHint("Trigger (e.g. /sig or /addr)");
                expansionInput.setVisibility(View.VISIBLE);
                pinNewBox.setVisibility(View.VISIBLE);
            } else {
                addPanel.setVisibility(View.VISIBLE);
                listScroll.setVisibility(View.GONE);
                addPanelTitle.setText("Add @handle, #hashtag, /cmd, email, or phone");
                primaryInput.setHint("@user #project /plan name@mail.com +88017...");
                expansionInput.setVisibility(View.GONE);
                pinNewBox.setVisibility(View.GONE);
            }
        };

        Runnable syncMultiBar = () -> {
            if (!multiSelectMode[0]) {
                multiDeleteBar.setVisibility(View.GONE);
                return;
            }
            multiDeleteBar.setVisibility(View.VISIBLE);
            int sel = selectedTokens.size();
            multiCountLabel.setText(sel == 0
                    ? "Tap entries to select for deletion"
                    : (sel + " selected"));
            deleteSelectedBtn.setEnabled(sel > 0);
            deleteSelectedBtn.setAlpha(sel > 0 ? 1.0f : 0.45f);
        };

        rebuildRef[0] = () -> {
            if (dialogRef[0] != null) {
                dialogRef[0].setTitle("Personalized strip (" + entries.size() + ")");
            }
            // Update tab counts & selection styling
            for (int t = 0; t < TAB_TITLES.length; t++) {
                int count = 0;
                for (RamblerAtMentionStore.Entry e : entries) {
                    if (matchesTab(e, t)) {
                        count++;
                    }
                }
                tabViews[t].setText(TAB_TITLES[t] + " (" + count + ")");
                styleChip(activity, tabViews[t], pal, activeTab[0] == t);
            }
            syncMultiBar.run();

            String query = searchInput.getText() == null
                    ? ""
                    : searchInput.getText().toString().trim().toLowerCase(Locale.ROOT);
            listBox.removeAllViews();
            int shown = 0;
            for (RamblerAtMentionStore.Entry entry : entries) {
                if (!matchesTab(entry, activeTab[0])) {
                    continue;
                }
                if (!query.isEmpty()) {
                    boolean tokMatch = entry.token.toLowerCase(Locale.ROOT).contains(query);
                    boolean expMatch = entry.expansion != null
                            && entry.expansion.toLowerCase(Locale.ROOT).contains(query);
                    if (!tokMatch && !expMatch) {
                        continue;
                    }
                }
                shown++;
                LinearLayout row = new LinearLayout(activity);
                row.setOrientation(LinearLayout.HORIZONTAL);
                row.setGravity(Gravity.CENTER_VERTICAL);
                row.setPadding(dp(activity, 12), dp(activity, 9), dp(activity, 10), dp(activity, 9));
                boolean isSelected = multiSelectMode[0] && selectedTokens.contains(entry.token);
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
                        if (selectedTokens.contains(entry.token)) {
                            selectedTokens.remove(entry.token);
                        } else {
                            selectedTokens.add(entry.token);
                        }
                        rebuildRef[0].run();
                    });
                }

                LinearLayout textCol = new LinearLayout(activity);
                textCol.setOrientation(LinearLayout.VERTICAL);

                TextView tokenView = new TextView(activity);
                String prefix = entry.pinned ? "★ " : "";
                tokenView.setText(prefix + entry.token);
                tokenView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
                tokenView.setTypeface(entry.pinned ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT);
                tokenView.setTextColor(pal.primary);
                textCol.addView(tokenView);

                StringBuilder meta = new StringBuilder();
                if (entry.expansion != null && !entry.expansion.isEmpty()) {
                    String preview = entry.expansion.length() > 64
                            ? entry.expansion.substring(0, 64) + "…"
                            : entry.expansion;
                    meta.append("→ ").append(preview).append(" · ");
                }
                meta.append("×").append(entry.count);
                if (entry.pinned) {
                    meta.append(" · Pinned");
                }
                TextView metaView = new TextView(activity);
                metaView.setText(meta.toString());
                metaView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
                metaView.setTextColor(pal.secondary);
                textCol.addView(metaView);

                row.addView(textCol, new LinearLayout.LayoutParams(
                        0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f));

                if (!multiSelectMode[0]) {
                    TextView pinBtn = new TextView(activity);
                    pinBtn.setText(entry.pinned ? "Unpin" : "Pin");
                    pinBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
                    pinBtn.setTypeface(Typeface.DEFAULT_BOLD);
                    pinBtn.setTextColor(entry.pinned ? pal.secondary : pal.accent);
                    pinBtn.setPadding(dp(activity, 8), dp(activity, 5), dp(activity, 8), dp(activity, 5));
                    pinBtn.setClickable(true);
                    pinBtn.setFocusable(true);
                    pinBtn.setOnClickListener(v -> {
                        boolean nextPinned = !entry.pinned;
                        boolean ok = RamblerAtMentionStore.setPinned(activity, entry.token, nextPinned);
                        if (!ok) {
                            Toast.makeText(
                                            activity,
                                            nextPinned
                                                    ? "Could not pin entry (maximum pins reached or storage locked)."
                                                    : "Could not unpin entry.",
                                            Toast.LENGTH_SHORT)
                                    .show();
                            return;
                        }
                        reloadEntries.run();
                        rebuildRef[0].run();
                        if (onChanged != null) {
                            onChanged.run();
                        }
                    });
                    row.addView(pinBtn);

                    TextView delBtn = new TextView(activity);
                    delBtn.setText("Remove");
                    delBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
                    delBtn.setTypeface(Typeface.DEFAULT_BOLD);
                    delBtn.setTextColor(pal.secondary);
                    delBtn.setPadding(dp(activity, 8), dp(activity, 5), dp(activity, 4), dp(activity, 5));
                    delBtn.setClickable(true);
                    delBtn.setFocusable(true);
                    delBtn.setOnClickListener(v -> {
                        if (RamblerAtMentionStore.forgetToken(activity, entry.token)) {
                            reloadEntries.run();
                            rebuildRef[0].run();
                            if (onChanged != null) {
                                onChanged.run();
                            }
                        } else {
                            Toast.makeText(activity, "Could not remove entry.", Toast.LENGTH_SHORT)
                                    .show();
                        }
                    });
                    row.addView(delBtn);
                }

                LinearLayout.LayoutParams rowLp = matchWrap();
                rowLp.bottomMargin = dp(activity, 6);
                listBox.addView(row, rowLp);
            }

            if (shown == 0) {
                TextView empty = new TextView(activity);
                empty.setText(entries.isEmpty()
                        ? "No saved strip entries yet. Use + /snippet or + Entry above."
                        : "No matching entries in this tab.");
                empty.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
                empty.setTextColor(pal.secondary);
                empty.setPadding(dp(activity, 4), dp(activity, 14), dp(activity, 4), dp(activity, 14));
                listBox.addView(empty);
            }
        };

        for (int i = 0; i < tabViews.length; i++) {
            final int tabIdx = i;
            tabViews[i].setOnClickListener(v -> {
                activeTab[0] = tabIdx;
                rebuildRef[0].run();
            });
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
            if (selectedTokens.isEmpty()) {
                return;
            }
            int removed = 0;
            for (String tok : new ArrayList<String>(selectedTokens)) {
                if (RamblerAtMentionStore.forgetToken(activity, tok)) {
                    removed++;
                }
            }
            selectedTokens.clear();
            reloadEntries.run();
            rebuildRef[0].run();
            if (onChanged != null) {
                onChanged.run();
            }
            Toast.makeText(activity, "Removed " + removed + " entry(s).", Toast.LENGTH_SHORT).show();
        });

        saveAddBtn.setOnClickListener(v -> {
            String primary = primaryInput.getText() == null
                    ? ""
                    : primaryInput.getText().toString().trim();
            if (addMode[0] == ADD_MODE_SNIPPET) {
                String expansion = expansionInput.getText() == null
                        ? ""
                        : expansionInput.getText().toString().trim();
                if (primary.isEmpty()) {
                    Toast.makeText(activity, "Enter a /trigger (e.g. /sig).", Toast.LENGTH_SHORT)
                            .show();
                    return;
                }
                if (!primary.startsWith("/")) {
                    primary = "/" + primary;
                }
                if (expansion.isEmpty()) {
                    Toast.makeText(activity, "Enter the expansion text.", Toast.LENGTH_SHORT)
                            .show();
                    return;
                }
                boolean ok = RamblerAtMentionStore.putSlashSnippet(
                        activity, primary, expansion, pinNewBox.isChecked());
                if (!ok) {
                    Toast.makeText(
                                    activity,
                                    "Could not save snippet (check /trigger format without spaces, or pin limit).",
                                    Toast.LENGTH_LONG)
                            .show();
                    return;
                }
                primaryInput.setText("");
                expansionInput.setText("");
                addMode[0] = ADD_MODE_NONE;
                syncAddPanel.run();
                reloadEntries.run();
                activeTab[0] = TAB_SLASH;
                if (searchInput.getText() != null && searchInput.getText().length() > 0) {
                    searchInput.setText("");
                }
                rebuildRef[0].run();
                if (onChanged != null) {
                    onChanged.run();
                }
                Toast.makeText(activity, "Saved snippet " + primary + ".", Toast.LENGTH_SHORT)
                        .show();
            } else if (addMode[0] == ADD_MODE_ENTRY) {
                if (primary.isEmpty()) {
                    Toast.makeText(
                                    activity,
                                    "Enter @handles, #hashtags, /commands, emails, or numbers.",
                                    Toast.LENGTH_SHORT)
                            .show();
                    return;
                }
                int added = RamblerAtMentionStore.recordManualTokensFromText(activity, primary);
                if (added > 0) {
                    primaryInput.setText("");
                    addMode[0] = ADD_MODE_NONE;
                    syncAddPanel.run();
                    reloadEntries.run();
                    activeTab[0] = TAB_ALL;
                    if (searchInput.getText() != null && searchInput.getText().length() > 0) {
                        searchInput.setText("");
                    }
                    rebuildRef[0].run();
                    if (onChanged != null) {
                        onChanged.run();
                    }
                    Toast.makeText(activity, "Saved " + added + " entry(s).", Toast.LENGTH_SHORT)
                            .show();
                } else {
                    Toast.makeText(
                                    activity,
                                    "Enter valid @handles, #tags, /commands, emails, or numbers.",
                                    Toast.LENGTH_SHORT)
                            .show();
                }
            }
        });

        searchInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                rebuildRef[0].run();
            }
        });

        reloadEntries.run();
        syncAddPanel.run();

        ScrollView outerScroll = new ScrollView(activity);
        outerScroll.setFillViewport(true);
        outerScroll.addView(root, matchWrap());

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
                    if (entries.isEmpty()) {
                        return;
                    }
                    new AlertDialog.Builder(activity)
                            .setTitle("Clear all strip entries?")
                            .setMessage("Remove all " + entries.size()
                                    + " saved @mentions, #hashtags, /snippets, emails, and numbers?")
                            .setNegativeButton("Cancel", null)
                            .setPositiveButton("Clear", (d2, w2) -> {
                                RamblerAtMentionStore.clearAll(activity);
                                selectedTokens.clear();
                                multiSelectMode[0] = false;
                                reloadEntries.run();
                                syncAddPanel.run();
                                rebuildRef[0].run();
                                if (onChanged != null) {
                                    onChanged.run();
                                }
                                Toast.makeText(
                                                activity,
                                                "Cleared personalized strip entries.",
                                                Toast.LENGTH_SHORT)
                                        .show();
                            })
                            .show();
                });
            }
        });
        if (onDismiss != null) {
            dialog.setOnDismissListener(d -> onDismiss.run());
        }
        rebuildRef[0].run();
        dialog.show();
        return dialog;
    }

    private static TextView actionChip(
            Context context,
            String label,
            RamblerWaveformDialogs.Palette pal,
            boolean active) {
        TextView btn = new TextView(context);
        btn.setText(label);
        btn.setGravity(Gravity.CENTER);
        btn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        btn.setPadding(dp(context, 10), dp(context, 7), dp(context, 10), dp(context, 7));
        btn.setClickable(true);
        btn.setFocusable(true);
        styleChip(context, btn, pal, active);
        return btn;
    }

    private static void styleChip(
            Context context,
            TextView chip,
            RamblerWaveformDialogs.Palette pal,
            boolean selected) {
        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(dp(context, 999));
        bg.setColor(selected ? pal.selected : pal.surfaceAlt);
        bg.setStroke(dp(context, 1), selected ? pal.accent : pal.stroke);
        GradientDrawable mask = new GradientDrawable();
        mask.setCornerRadius(dp(context, 999));
        mask.setColor(Color.WHITE);
        chip.setBackground(new RippleDrawable(ColorStateList.valueOf(pal.pressed), bg, mask));
        chip.setTextColor(selected ? pal.accent : pal.primary);
        chip.setTypeface(selected ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT);
    }

    private static LinearLayout.LayoutParams weightedLp(
            Context context, int leftDp, int rightDp) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f);
        lp.leftMargin = dp(context, leftDp);
        lp.rightMargin = dp(context, rightDp);
        return lp;
    }

    private static LinearLayout.LayoutParams matchWrap() {
        return new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
    }

    private static int dp(Context context, int value) {
        return RamblerWaveformDialogs.dp(context, value);
    }
}
