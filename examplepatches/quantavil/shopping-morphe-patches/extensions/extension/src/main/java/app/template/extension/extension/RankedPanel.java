package app.template.extension.extension;

import android.app.Activity;
import android.app.Dialog;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Outline;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.view.Window;
import android.view.WindowManager;
import android.widget.BaseAdapter;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import static app.template.extension.extension.OverlayTheme.dp;
import static app.template.extension.extension.OverlayTheme.round;
import static app.template.extension.extension.OverlayTheme.toast;

/**
 * Every product the app has loaded so far, across all pages, ranked by number of
 * ratings or by average rating. This is what a per-page rewrite cannot give: a
 * well-rated product on page 3 sits above a poorly rated one on page 1.
 *
 * <p>A bottom sheet drawn with plain views (the extension carries no resources): thumbnail
 * cards, colour variants of one style merged into a single row. Tapping a row opens the
 * product in the app itself; dragging the handle down, tapping outside, or Back closes it.
 */
final class RankedPanel {

    private RankedPanel() {}

    /** The panel's own mode: it can't be "off" — a ranked list needs an order. */
    private static SortState.Mode sMode = SortState.Mode.COUNT;
    private static boolean sMinFour;
    /** Ranked and Saved show as a two-column grid instead of a list; kept while the app runs. */
    private static boolean sGrid;
    private static final int GRID_COLUMNS = 2;

    private static final int THUMB_W_DP = 64;
    private static final int THUMB_H_DP = 80;
    /** Grid photo: full cell width, this much taller than wide (portrait, like the shop's own tiles). */
    private static final float GRID_IMAGE_RATIO = 1.3f;
    private static final int GRID_IMAGE_W_DP = 190;

    static void show(final Activity activity) {
        show(activity, false, false);
    }

    static void showSaved(final Activity activity) {
        show(activity, true, false);
    }

    static void showAi(final Activity activity) {
        show(activity, false, true);
    }

    private static void show(final Activity activity, final boolean savedMode, final boolean startInChat) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        if (SortState.mode() != SortState.Mode.OFF) sMode = SortState.mode();
        sMinFour = SortState.minFour();
        final boolean[] inSaved = {savedMode};
        final boolean[] inChat = {startInChat};
        final OverlayTheme theme = OverlayTheme.of(activity);

        final LinearLayout sheet = new LinearLayout(activity);
        final Dialog dialog = OverlayTheme.newBottomSheetDialog(activity, theme, sheet);

        // Handle + header: dragging either down closes the sheet.
        LinearLayout top = new LinearLayout(activity);
        top.setOrientation(LinearLayout.VERTICAL);
        View handle = new View(activity);
        handle.setBackground(round(dp(activity, 2), theme.stroke));
        LinearLayout.LayoutParams hlp = new LinearLayout.LayoutParams(dp(activity, 36), dp(activity, 4));
        hlp.gravity = Gravity.CENTER_HORIZONTAL;
        hlp.topMargin = dp(activity, 10);
        top.addView(handle, hlp);

        LinearLayout header = new LinearLayout(activity);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(dp(activity, 12), dp(activity, 8), dp(activity, 8), dp(activity, 4));
        final TextView backBtn = text(activity, 20, true, theme.onSurface);
        backBtn.setText("←");
        backBtn.setGravity(Gravity.CENTER);
        backBtn.setContentDescription("Back to list");
        backBtn.setVisibility(View.GONE);
        header.addView(backBtn, new LinearLayout.LayoutParams(dp(activity, 40), dp(activity, 44)));
        LinearLayout titles = new LinearLayout(activity);
        titles.setOrientation(LinearLayout.VERTICAL);
        titles.setPadding(dp(activity, 8), 0, 0, 0);
        final TextView title = text(activity, 18, true, theme.onSurface);
        final TextView subtitle = text(activity, 12, false, theme.subtle);
        titles.addView(title);
        titles.addView(subtitle);
        header.addView(titles, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        final ImageView clear = new ImageView(activity);
        clear.setImageDrawable(new TrashIcon(theme.subtle));
        clear.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
        clear.setPadding(dp(activity, 12), dp(activity, 14), dp(activity, 12), dp(activity, 14));
        clear.setContentDescription(savedMode ? "Clear saved list" : "Clear ranked list");
        clear.setClickable(true);
        header.addView(clear, new LinearLayout.LayoutParams(dp(activity, 44), dp(activity, 48)));
        TextView close = text(activity, 20, false, theme.subtle);
        close.setText("✕");
        close.setGravity(Gravity.CENTER);
        close.setContentDescription("Close");
        close.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { dialog.dismiss(); }
        });
        header.addView(close, new LinearLayout.LayoutParams(dp(activity, 44), dp(activity, 48)));
        top.addView(header);
        sheet.addView(top);

        // Main section switcher: Ranked | Saved
        final LinearLayout segmented = new LinearLayout(activity);
        segmented.setBackground(round(dp(activity, 20), theme.chip));
        final TextView rankedTab = segment(activity, theme, "Ranked");
        final TextView savedTab = segment(activity, theme, "Saved");
        segmented.addView(rankedTab, new LinearLayout.LayoutParams(0, dp(activity, 36), 1f));
        segmented.addView(savedTab, new LinearLayout.LayoutParams(0, dp(activity, 36), 1f));
        LinearLayout.LayoutParams segLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        segLp.setMargins(dp(activity, 16), dp(activity, 4), dp(activity, 16), dp(activity, 8));
        sheet.addView(segmented, segLp);

        // Sort chips: Most rated / Top rated / Best rated + Copy JSON button
        final LinearLayout sortChips = new LinearLayout(activity);
        sortChips.setOrientation(LinearLayout.HORIZONTAL);
        sortChips.setGravity(Gravity.CENTER_VERTICAL);
        final TextView most = text(activity, 11, true, theme.onSurface);
        most.setText("Most rated");
        most.setGravity(Gravity.CENTER);
        most.setPadding(dp(activity, 10), dp(activity, 5), dp(activity, 10), dp(activity, 5));
        final TextView topRated = text(activity, 11, true, theme.onSurface);
        topRated.setText("Top rated");
        topRated.setGravity(Gravity.CENTER);
        topRated.setPadding(dp(activity, 10), dp(activity, 5), dp(activity, 10), dp(activity, 5));
        final TextView best = text(activity, 11, true, theme.onSurface);
        best.setText("Best rated");
        best.setGravity(Gravity.CENTER);
        best.setPadding(dp(activity, 10), dp(activity, 5), dp(activity, 10), dp(activity, 5));
        final ImageView copyJsonBtn = new ImageView(activity);
        copyJsonBtn.setImageDrawable(new CopyIcon(theme.subtle));
        copyJsonBtn.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
        copyJsonBtn.setPadding(dp(activity, 7), dp(activity, 7), dp(activity, 7), dp(activity, 7));
        copyJsonBtn.setContentDescription("Copy JSON");
        copyJsonBtn.setClickable(true);
        copyJsonBtn.setBackground(round(dp(activity, 14), theme.chip));
        final ImageView gridBtn = new ImageView(activity);
        gridBtn.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
        gridBtn.setPadding(dp(activity, 7), dp(activity, 7), dp(activity, 7), dp(activity, 7));
        gridBtn.setClickable(true);
        gridBtn.setBackground(round(dp(activity, 14), theme.chip));
        LinearLayout.LayoutParams scLp1 = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        LinearLayout.LayoutParams scLp2 = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        scLp2.leftMargin = dp(activity, 6);
        LinearLayout.LayoutParams scLp3 = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        scLp3.leftMargin = dp(activity, 6);
        View chipSpacer = new View(activity);
        LinearLayout.LayoutParams copyLp = new LinearLayout.LayoutParams(dp(activity, 30), dp(activity, 30));
        sortChips.addView(most, scLp1);
        sortChips.addView(topRated, scLp2);
        sortChips.addView(best, scLp3);
        sortChips.addView(chipSpacer, new LinearLayout.LayoutParams(0, 1, 1f));
        LinearLayout.LayoutParams gridLp = new LinearLayout.LayoutParams(dp(activity, 30), dp(activity, 30));
        gridLp.rightMargin = dp(activity, 6);
        sortChips.addView(gridBtn, gridLp);
        sortChips.addView(copyJsonBtn, copyLp);
        LinearLayout.LayoutParams scRowLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        scRowLp.setMargins(dp(activity, 16), 0, dp(activity, 16), dp(activity, 8));
        sheet.addView(sortChips, scRowLp);

        final ListView list = new ListView(activity);
        list.setDivider(new ColorDrawable(theme.stroke));
        list.setDividerHeight(1);
        list.setSelector(new ColorDrawable(Color.TRANSPARENT));
        list.setClipToPadding(false);
        LinearLayout footerWrap = new LinearLayout(activity);
        footerWrap.setOrientation(LinearLayout.VERTICAL);
        footerWrap.setGravity(Gravity.CENTER);
        footerWrap.setPadding(dp(activity, 16), dp(activity, 12), dp(activity, 16), dp(activity, 14));
        final TextView loadMoreBtn = text(activity, 12, true, theme.onSurface);
        loadMoreBtn.setText("Load more");
        loadMoreBtn.setGravity(Gravity.CENTER);
        loadMoreBtn.setBackground(round(dp(activity, 16), theme.chip));
        loadMoreBtn.setPadding(dp(activity, 18), dp(activity, 9), dp(activity, 18), dp(activity, 9));
        loadMoreBtn.setClickable(true);
        footerWrap.addView(loadMoreBtn, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        list.addFooterView(footerWrap, null, false);
        final Runnable[] refreshHolder = new Runnable[1];
        final Adapter adapter = new Adapter(activity, theme, new Runnable() {
            @Override public void run() {
                if (refreshHolder[0] != null) refreshHolder[0].run();
            }
        }, new Adapter.Opener() {
            @Override public void open(Product p) {
                if (RankedPanel.open(activity, p)) dialog.dismiss();
            }
        });
        list.setAdapter(adapter);
        final TextView empty = text(activity, 14, false, theme.subtle);
        empty.setGravity(Gravity.CENTER);
        empty.setPadding(dp(activity, 32), dp(activity, 48), dp(activity, 32), dp(activity, 48));
        empty.setText(savedMode
            ? "No saved items yet.\nTap the bookmark icon on any product or PDP card to save it here."
            : "Nothing collected yet.\nScroll the app's own list and products show up here.");

        final android.widget.ScrollView chatScroll = new android.widget.ScrollView(activity);
        chatScroll.setVisibility(View.GONE);
        final LinearLayout chatLog = new LinearLayout(activity);
        chatLog.setOrientation(LinearLayout.VERTICAL);
        chatLog.setPadding(dp(activity, 14), dp(activity, 10), dp(activity, 14), dp(activity, 14));
        chatScroll.addView(chatLog, new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        FrameLayout body = new FrameLayout(activity);
        body.addView(list, new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        body.addView(empty, new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.TOP));
        body.addView(chatScroll, new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        sheet.addView(body, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        // Thumb-Footer AI Dock (clean full-width input bar, no status/settings pill inside)
        LinearLayout dock = new LinearLayout(activity);
        dock.setOrientation(LinearLayout.VERTICAL);
        dock.setBackgroundColor(theme.surface);
        dock.setPadding(dp(activity, 14), dp(activity, 8), dp(activity, 14), dp(activity, 12));
        View dockDiv = OverlayTheme.divider(activity, theme);
        sheet.addView(dockDiv, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, dp(activity, 1))));

        android.widget.HorizontalScrollView chipScroll = new android.widget.HorizontalScrollView(activity);
        chipScroll.setHorizontalScrollBarEnabled(false);
        final LinearLayout chipRow = new LinearLayout(activity);
        chipRow.setOrientation(LinearLayout.HORIZONTAL);
        chipScroll.addView(chipRow);
        LinearLayout.LayoutParams csLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        csLp.bottomMargin = dp(activity, 8);
        dock.addView(chipScroll, csLp);

        LinearLayout inputRow = new LinearLayout(activity);
        inputRow.setOrientation(LinearLayout.HORIZONTAL);
        inputRow.setGravity(Gravity.CENTER_VERTICAL);
        inputRow.setBackground(round(dp(activity, 22), theme.chip));
        inputRow.setPadding(dp(activity, 14), dp(activity, 4), dp(activity, 4), dp(activity, 4));
        final android.widget.EditText aiInput = new android.widget.EditText(activity);
        aiInput.setBackground(null);
        aiInput.setTextColor(theme.onSurface);
        aiInput.setHintTextColor(theme.subtle);
        aiInput.setTextSize(13);
        aiInput.setSingleLine(true);
        aiInput.setImeOptions(android.view.inputmethod.EditorInfo.IME_ACTION_SEND);
        inputRow.addView(aiInput, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        final ImageView sendBtn = new ImageView(activity);
        sendBtn.setImageDrawable(new SendIcon(theme.onAccent));
        sendBtn.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
        sendBtn.setPadding(dp(activity, 8), dp(activity, 8), dp(activity, 8), dp(activity, 8));
        sendBtn.setContentDescription("Send");
        sendBtn.setClickable(true);
        sendBtn.setBackground(round(dp(activity, 18), theme.accent));
        inputRow.addView(sendBtn, new LinearLayout.LayoutParams(dp(activity, 34), dp(activity, 34)));
        dock.addView(inputRow);
        dock.setVisibility(AiSettings.isAiEnabled(activity) ? View.VISIBLE : View.GONE);
        sheet.addView(dock);

        final List<Product> currentItems = new ArrayList<>();
        final boolean[] loadingMore = {false};
        final int[] loadGen = {0};
        final Runnable refresh = new Runnable() {
            @Override public void run() {
                boolean isSaved = inSaved[0];
                List<Product> source = isSaved
                    ? Ranker.rank(SavedStore.list(activity), sMode, false)
                    : RankedStore.ranked(sMode, sMinFour);
                currentItems.clear();
                currentItems.addAll(source);
                List<Ranker.Row> rows = isSaved ? wrapSaved(source) : Ranker.collapse(source);
                adapter.setGrid(sGrid);
                list.setDividerHeight(sGrid ? 0 : 1);
                gridBtn.setImageDrawable(new ViewModeIcon(theme.subtle, !sGrid));
                gridBtn.setContentDescription(sGrid ? "Show as list" : "Show as grid");
                adapter.set(rows);
                boolean showFooter = !inChat[0] && !isSaved && !rows.isEmpty();
                loadMoreBtn.setVisibility(showFooter ? View.VISIBLE : View.GONE);
                loadMoreBtn.setText(loadingMore[0] ? "Loading…" : "Load more");
                loadMoreBtn.setEnabled(!loadingMore[0]);
                loadMoreBtn.setAlpha(loadingMore[0] ? 0.65f : 1f);
                int total = isSaved ? SavedStore.size(activity) : RankedStore.size();
                int rankedCount = RankedStore.size();
                int savedCount = SavedStore.size(activity);
                segmented.setVisibility(View.VISIBLE);
                select(rankedTab, theme, !isSaved);
                select(savedTab, theme, isSaved);
                if (inChat[0]) {
                    backBtn.setVisibility(View.VISIBLE);
                    rankedTab.setText("@ranked (" + rankedCount + ")");
                    savedTab.setText("@saved (" + savedCount + ")");
                    sortChips.setVisibility(View.GONE);
                    list.setVisibility(View.GONE);
                    empty.setVisibility(View.GONE);
                    chatScroll.setVisibility(View.VISIBLE);
                    title.setText("✦ AI Chat");
                    subtitle.setText((isSaved ? "@saved" : "@ranked") + " · " + source.size()
                        + (source.size() == 1 ? " item" : " items") + " in context");
                    boolean hasMsgs = chatLog.getChildCount() > 0;
                    clear.setAlpha(hasMsgs ? 1f : 0.35f);
                    clear.setEnabled(hasMsgs);
                    aiInput.setHint(AiSettings.hasKey(activity)
                        ? ("Ask " + (isSaved ? "@saved" : "@ranked") + "…")
                        : (AiSettings.hasApiKeyOnly(activity)
                            ? "Select AI model in Settings…"
                            : "Set API key in Settings to use AI…"));
                } else {
                    backBtn.setVisibility(View.GONE);
                    rankedTab.setText("Ranked");
                    savedTab.setText("Saved");
                    sortChips.setVisibility(View.VISIBLE);
                    list.setVisibility(View.VISIBLE);
                    empty.setText(isSaved
                        ? "No saved items yet.\nTap the bookmark icon on any product or PDP card to save it here."
                        : "Nothing collected yet.\nScroll the app's own list and products show up here.");
                    empty.setVisibility(rows.isEmpty() ? View.VISIBLE : View.GONE);
                    chatScroll.setVisibility(View.GONE);
                    title.setText(isSaved ? "Saved" : "Ranked");
                    subtitle.setText(isSaved
                        ? (total + (total == 1 ? " saved item" : " saved items") + " · kept across sessions")
                        : subtitle(total, source.size(), rows.size()));
                    select(most, theme, sMode == SortState.Mode.COUNT);
                    select(topRated, theme, sMode == SortState.Mode.RATING);
                    select(best, theme, sMode == SortState.Mode.BEST);
                    copyJsonBtn.setAlpha(source.isEmpty() ? 0.35f : 1f);
                    clear.setAlpha(total == 0 ? 0.35f : 1f);
                    clear.setEnabled(total > 0);
                    clear.setContentDescription(isSaved ? "Clear saved list" : "Clear ranked list");
                    aiInput.setHint(AiSettings.hasKey(activity)
                        ? ("Ask " + (isSaved ? "@saved" : "@ranked") + " (" + source.size() + " items)…")
                        : (AiSettings.hasApiKeyOnly(activity)
                            ? "Select AI model in Settings…"
                            : "Set API key in Settings to use AI…"));
                }
            }
        };
        refreshHolder[0] = refresh;
        backBtn.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                inChat[0] = false;
                refresh.run();
            }
        });

        final java.util.function.Consumer<String> askAi = new java.util.function.Consumer<String>() {
            @Override public void accept(final String query) {
                String missing = AiSettings.missingConfigMessage(activity);
                if (missing != null) {
                    toast(activity, missing);
                    SettingsSheet.show(activity, refresh);
                    return;
                }
                if (currentItems.isEmpty()) {
                    toast(activity, inSaved[0] ? "Save some items first" : "No products to analyze yet");
                    return;
                }
                final List<Product> contextItems = new ArrayList<>(currentItems);
                String q = query == null ? "" : query.trim();
                if (q.isEmpty()) return;
                inChat[0] = true;
                refresh.run();

                TextView userBubble = text(activity, 13, false, theme.onAccent);
                userBubble.setText((inSaved[0] ? "@saved · " : "@ranked · ") + q);
                userBubble.setBackground(round(dp(activity, 14), theme.accent));
                userBubble.setPadding(dp(activity, 12), dp(activity, 9), dp(activity, 12), dp(activity, 9));
                LinearLayout.LayoutParams ubLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                ubLp.gravity = Gravity.END;
                ubLp.bottomMargin = dp(activity, 8);
                chatLog.addView(userBubble, ubLp);

                AiSettings.Config cfg = AiSettings.load(activity);
                final LinearLayout aiWrap = new LinearLayout(activity);
                aiWrap.setOrientation(LinearLayout.VERTICAL);
                final TextView aiBubble = text(activity, 13, false, theme.onSurface);
                aiBubble.setText("Analyzing " + Math.min(contextItems.size(), 25) + " items (" + cfg.activeModel() + ")…");
                aiBubble.setBackground(round(dp(activity, 14), theme.chip));
                aiBubble.setPadding(dp(activity, 12), dp(activity, 9), dp(activity, 12), dp(activity, 9));
                aiWrap.addView(aiBubble, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
                LinearLayout.LayoutParams awLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                awLp.bottomMargin = dp(activity, 12);
                chatLog.addView(aiWrap, awLp);
                chatScroll.post(new Runnable() {
                    @Override public void run() { chatScroll.fullScroll(View.FOCUS_DOWN); }
                });

                int median = Ranker.medianCount(RankedStore.snapshot());
                if (median <= 0) median = Ranker.medianCount(contextItems);
                String prompt = AiClient.buildListPrompt(contextItems, q, inSaved[0], cfg.responseMode, median);
                sendBtn.setEnabled(false);
                AiClient.ask(cfg, AiClient.systemPrompt(cfg.responseMode), prompt, new AiClient.Callback() {
                    @Override public void onResult(String textReply, String error) {
                        sendBtn.setEnabled(true);
                        if (error != null) {
                            aiBubble.setText("Error: " + error);
                        } else {
                            aiBubble.setText(AiClient.stripPicksLine(textReply));
                            List<Integer> picks = AiClient.parsePickIndices(textReply, contextItems.size());
                            for (int idx : picks) {
                                final Product p = contextItems.get(idx);
                                aiWrap.addView(buildChatProductCard(activity, theme, p, idx + 1, new Runnable() {
                                    @Override public void run() {
                                        if (open(activity, p)) dialog.dismiss();
                                    }
                                }));
                            }
                        }
                        chatScroll.post(new Runnable() {
                            @Override public void run() { chatScroll.fullScroll(View.FOCUS_DOWN); }
                        });
                    }
                });
            }
        };

        final Runnable rebuildChips = new Runnable() {
            @Override public void run() {
                chipRow.removeAllViews();
                String[] presets = inSaved[0]
                    ? new String[]{"Best bang for buck", "Pick winner", "Compare saved"}
                    : new String[]{"Best bang for buck", "Most reliable", "Compare top 3"};
                for (final String preset : presets) {
                    TextView chip = text(activity, 11, true, theme.onSurface);
                    chip.setText(preset);
                    chip.setBackground(round(dp(activity, 14), theme.chip));
                    chip.setPadding(dp(activity, 10), dp(activity, 5), dp(activity, 10), dp(activity, 5));
                    LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                    clp.rightMargin = dp(activity, 6);
                    chip.setOnClickListener(new View.OnClickListener() {
                        @Override public void onClick(View v) { askAi.accept(preset); }
                    });
                    chipRow.addView(chip, clp);
                }
            }
        };
        rebuildChips.run();
        gridBtn.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                sGrid = !sGrid;
                refresh.run();
                list.setSelection(0);
            }
        });
        copyJsonBtn.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                if (currentItems.isEmpty()) {
                    toast(activity, "Nothing to copy yet");
                    return;
                }
                try {
                    org.json.JSONArray arr = new org.json.JSONArray();
                    for (Product p : currentItems) {
                        arr.put(SavedStore.productToJson(p));
                    }
                    android.content.ClipboardManager cb = (android.content.ClipboardManager)
                        activity.getSystemService(android.content.Context.CLIPBOARD_SERVICE);
                    if (cb != null) {
                        cb.setPrimaryClip(android.content.ClipData.newPlainText(
                            inSaved[0] ? "Morphe Saved JSON" : "Morphe Ranked JSON", arr.toString(2)));
                        toast(activity, "Copied " + currentItems.size() + " items as JSON");
                    } else {
                        toast(activity, "Clipboard unavailable");
                    }
                } catch (Throwable t) {
                    toast(activity, "Failed to copy JSON");
                }
            }
        });
        sendBtn.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                String q = aiInput.getText().toString().trim();
                if (q.isEmpty()) {
                    if (!AiSettings.hasKey(activity)) askAi.accept("");
                    return;
                }
                aiInput.setText("");
                askAi.accept(q);
            }
        });
        aiInput.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override public boolean onEditorAction(TextView v, int actionId, android.view.KeyEvent event) {
                if (actionId == android.view.inputmethod.EditorInfo.IME_ACTION_SEND
                        || (event != null && event.getKeyCode() == android.view.KeyEvent.KEYCODE_ENTER
                            && event.getAction() == android.view.KeyEvent.ACTION_DOWN)) {
                    sendBtn.performClick();
                    return true;
                }
                return false;
            }
        });

        rankedTab.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                if (!inSaved[0]) return;
                inSaved[0] = false;
                rebuildChips.run();
                refresh.run();
                if (!inChat[0]) list.setSelection(0);
            }
        });
        savedTab.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                if (inSaved[0]) return;
                inSaved[0] = true;
                rebuildChips.run();
                refresh.run();
                if (!inChat[0]) list.setSelection(0);
            }
        });
        most.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                sMode = SortState.Mode.COUNT;
                refresh.run();
                list.setSelection(0);
            }
        });
        topRated.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                sMode = SortState.Mode.RATING;
                refresh.run();
                list.setSelection(0);
            }
        });
        best.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                sMode = SortState.Mode.BEST;
                refresh.run();
                list.setSelection(0);
            }
        });
        clear.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                if (inChat[0]) {
                    chatLog.removeAllViews();
                    refresh.run();
                    return;
                }
                if (inSaved[0]) {
                    if (SavedStore.size(activity) == 0) return;
                    SavedStore.clear(activity);
                    chatLog.removeAllViews();
                    refresh.run();
                    toast(activity, "Saved list cleared.");
                } else {
                    if (RankedStore.size() == 0) return;
                    loadGen[0]++;
                    loadingMore[0] = false;
                    RankedStore.clear();
                    chatLog.removeAllViews();
                    refresh.run();
                    toast(activity, "Cleared. Products you scroll to from now on are collected again.");
                }
            }
        });
        loadMoreBtn.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                if (loadingMore[0] || inSaved[0] || inChat[0]) return;
                final View target = findScrollableTarget(activity);
                if (target == null) {
                    toast(activity, "No scrollable list found on this screen");
                    return;
                }
                loadingMore[0] = true;
                final int myGen = ++loadGen[0];
                final int startAdded = RankedStore.addedCount();
                loadMoreBtn.setText("Loading…");
                loadMoreBtn.setEnabled(false);
                loadMoreBtn.setAlpha(0.65f);
                final int maxSteps = 5;
                final int[] step = {0};
                final Runnable tick = new Runnable() {
                    @Override public void run() {
                        if (myGen != loadGen[0]) return;
                        if (!dialog.isShowing() || activity.isFinishing()
                                || activity.isDestroyed() || inSaved[0] || inChat[0]) {
                            loadingMore[0] = false;
                            return;
                        }
                        if (step[0] < maxSteps) {
                            View scroller = findScrollableTarget(activity);
                            if (scroller != null) {
                                int dy = Math.max(dp(activity, 320), (int) (scroller.getHeight() * 0.85f));
                                if (scroller instanceof android.widget.AbsListView) {
                                    ((android.widget.AbsListView) scroller).scrollListBy(dy);
                                } else {
                                    scroller.scrollBy(0, dy);
                                }
                            }
                            step[0]++;
                            sheet.postDelayed(this, 850L);
                        } else {
                            loadingMore[0] = false;
                            refresh.run();
                            int added = Math.max(0, RankedStore.addedCount() - startAdded);
                            toast(activity, added > 0 ? ("+" + added + " new products") : "No more products loaded");
                        }
                    }
                };
                sheet.post(tick);
            }
        });
        list.setOnItemClickListener(new android.widget.AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(android.widget.AdapterView<?> parent, View view, int position, long id) {
                Ranker.Row row = adapter.get(position);
                if (row == null) return;
                if (open(activity, row.product)) dialog.dismiss();
            }
        });

        OverlayTheme.attachSheetDragDismiss(activity, dialog, sheet, top);
        dialog.setContentView(sheet);
        refresh.run();
        OverlayTheme.showBottomSheetWindow(activity, dialog, 0.88f, true);
    }

    private static View buildChatProductCard(final Activity activity, final OverlayTheme theme,
                                             final Product p, int rankNum, final Runnable onOpen) {
        LinearLayout card = new LinearLayout(activity);
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setBackground(round(dp(activity, 12), theme.surface));
        card.setPadding(dp(activity, 10), dp(activity, 9), dp(activity, 10), dp(activity, 9));
        LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        clp.topMargin = dp(activity, 6);
        card.setLayoutParams(clp);

        ImageView thumb = new ImageView(activity);
        thumb.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
        thumb.setBackground(round(dp(activity, 6), Color.WHITE));
        LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(dp(activity, 48), dp(activity, 60));
        tlp.rightMargin = dp(activity, 10);
        card.addView(thumb, tlp);
        ImageLoader.load(thumb, p.imageUrl, dp(activity, 96), dp(activity, 120));

        LinearLayout info = new LinearLayout(activity);
        info.setOrientation(LinearLayout.VERTICAL);
        TextView t = text(activity, 13, true, theme.onSurface);
        t.setText("#" + rankNum + " " + p.title);
        t.setMaxLines(2);
        t.setEllipsize(android.text.TextUtils.TruncateAt.END);
        info.addView(t);

        LinearLayout meta = new LinearLayout(activity);
        meta.setOrientation(LinearLayout.HORIZONTAL);
        meta.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams mlp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        mlp.topMargin = dp(activity, 5);

        String pr = priceText(p);
        if (!pr.isEmpty()) {
            TextView pv = text(activity, 12, true, theme.onSurface);
            pv.setText(pr);
            pv.setSingleLine(true);
            LinearLayout.LayoutParams plp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            plp.rightMargin = dp(activity, 6);
            meta.addView(pv, plp);
        }
        if (p.hasRating()) {
            TextView rv = text(activity, 11, true, Color.WHITE);
            rv.setText(String.format(Locale.US, "★ %.1f", p.rating));
            rv.setBackground(round(dp(activity, 6), 0xFF2E8B57));
            rv.setPadding(dp(activity, 5), dp(activity, 1), dp(activity, 5), dp(activity, 1));
            rv.setSingleLine(true);
            LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            rlp.rightMargin = dp(activity, 6);
            meta.addView(rv, rlp);
        }
        String ct = countText(p);
        String shownCt = ct.isEmpty() && !p.hasRating() ? "no rating shown" : ct;
        if (!shownCt.isEmpty()) {
            TextView cv = text(activity, 11, false, theme.subtle);
            cv.setText(shownCt);
            cv.setSingleLine(true);
            cv.setEllipsize(android.text.TextUtils.TruncateAt.END);
            meta.addView(cv, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        }
        info.addView(meta, mlp);
        card.addView(info, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        final ImageView save = new ImageView(activity);
        save.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
        save.setPadding(dp(activity, 8), dp(activity, 8), dp(activity, 8), dp(activity, 8));
        save.setContentDescription("Save item");
        save.setClickable(true);
        save.setBackground(round(dp(activity, 16), theme.chip));
        boolean isSaved = SavedStore.contains(activity, p.id);
        save.setImageDrawable(new BookmarkIcon(isSaved ? theme.accent : theme.subtle, isSaved));
        save.setAlpha(isSaved ? 1f : 0.65f);
        save.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                boolean added = SavedStore.toggle(activity, p);
                save.setImageDrawable(new BookmarkIcon(added ? theme.accent : theme.subtle, added));
                save.setAlpha(added ? 1f : 0.65f);
                toast(activity, added ? "Saved to shortlist" : "Removed from Saved");
            }
        });
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(dp(activity, 34), dp(activity, 34));
        slp.leftMargin = dp(activity, 6);
        card.addView(save, slp);

        if (PriceHistory.supports(p.url)) {
            ImageView hist = new ImageView(activity);
            hist.setImageDrawable(new TrendIcon(theme.accent));
            hist.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
            hist.setPadding(dp(activity, 8), dp(activity, 8), dp(activity, 8), dp(activity, 8));
            hist.setContentDescription("Price history");
            hist.setClickable(true);
            hist.setBackground(round(dp(activity, 16), theme.chip));
            hist.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) { PriceHistory.open(activity, p.url); }
            });
            LinearLayout.LayoutParams hlp = new LinearLayout.LayoutParams(dp(activity, 34), dp(activity, 34));
            hlp.leftMargin = dp(activity, 5);
            card.addView(hist, hlp);
        }

        card.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { onOpen.run(); }
        });
        return card;
    }

    private static List<Ranker.Row> wrapSaved(List<Product> items) {
        List<Ranker.Row> rows = new ArrayList<>(items.size());
        for (Product p : items) rows.add(new Ranker.Row(p, 0));
        return rows;
    }

    /** "195 of 205 products · 12 colour variants merged"; the total when nothing is filtered. */
    static String subtitle(int total, int afterFilter, int rows) {
        StringBuilder sb = new StringBuilder();
        if (afterFilter == total) sb.append(total).append(total == 1 ? " product" : " products");
        else sb.append(afterFilter).append(" of ").append(total).append(" products");
        int merged = afterFilter - rows;
        if (merged > 0) sb.append(" · ").append(merged).append(merged == 1 ? " colour merged" : " colours merged");
        return sb.toString();
    }

    /** Opens the product in the patched app itself; copies link instead of launching the unpatched original. */
    private static boolean open(Activity activity, Product p) {
        if (p.url == null) return false;
        Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(p.url));
        try {
            intent.setPackage(activity.getPackageName());
            activity.startActivity(intent);
            ListingReturn.armFromRanked(activity);
            return true;
        } catch (Throwable inApp) {
            try {
                android.content.ClipboardManager cb =
                    (android.content.ClipboardManager) activity.getSystemService(android.content.Context.CLIPBOARD_SERVICE);
                if (cb != null) cb.setPrimaryClip(android.content.ClipData.newPlainText("Product link", p.url));
                toast(activity, "Link copied.");
            } catch (Throwable ignored) {
                toast(activity, "Couldn't open this product.");
            }
            return false;
        }
    }

    /** "₹1,234", or "" when the price is unknown. */
    static String priceText(Product p) {
        if (p.price <= 0) return "";
        NumberFormat inr = NumberFormat.getInstance(new Locale("en", "IN"));
        inr.setMaximumFractionDigits(0);
        return "₹" + inr.format(p.price);
    }

    /** "46.3k ratings", "812 ratings", "1 rating"; "" when unknown. */
    static String countText(Product p) {
        if (!p.hasCount()) return "";
        int n = p.count;
        String num;
        if (n >= 1_000_000) num = trim(n / 1_000_000.0) + "M";
        else if (n >= 1_000) num = trim(n / 1_000.0) + "k";
        else num = String.valueOf(n);
        return num + (n == 1 ? " rating" : " ratings");
    }

    private static String trim(double v) {
        String s = String.format(Locale.US, "%.1f", v);
        return s.endsWith(".0") ? s.substring(0, s.length() - 2) : s;
    }

    /** "+2", or "" when this row stands for a single product. */
    static String variantText(int variants) {
        if (variants <= 0) return "";
        return "+" + variants;
    }

    private static final class Adapter extends BaseAdapter {
        private final Activity activity;
        private final OverlayTheme theme;
        private final Runnable onSavedChanged;
        private final Opener opener;
        private List<Ranker.Row> items = new ArrayList<>();
        private boolean grid;

        /** Opens a product tapped in a grid cell (list rows are opened by the ListView). */
        interface Opener { void open(Product p); }

        Adapter(Activity activity, OverlayTheme theme, Runnable onSavedChanged, Opener opener) {
            this.activity = activity;
            this.theme = theme;
            this.onSavedChanged = onSavedChanged;
            this.opener = opener;
        }

        void setGrid(boolean on) {
            grid = on;
        }

        void set(List<Ranker.Row> next) {
            items = next;
            notifyDataSetChanged();
        }

        /** The row of a list position; null in the grid, where cells take their own taps. */
        Ranker.Row get(int position) {
            if (grid) return null;
            return position >= 0 && position < items.size() ? items.get(position) : null;
        }

        @Override public int getCount() {
            return grid ? (items.size() + GRID_COLUMNS - 1) / GRID_COLUMNS : items.size();
        }
        @Override public int getViewTypeCount() { return 2; }
        @Override public int getItemViewType(int position) { return grid ? 1 : 0; }
        @Override public Object getItem(int position) { return get(position); }
        @Override public long getItemId(int position) { return position; }

        private static final class Holder {
            TextView rank, title, price, rating, count, variants;
            ImageView save;
            ImageView history;
            ImageView thumb;
        }

        private static final class Cell {
            View root;
            TextView rank, title, price, rating, count, variants;
            ImageView save, history, thumb;
        }

        private static final class GridRow {
            final Cell[] cells = new Cell[GRID_COLUMNS];
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            if (grid) return gridRow(position, convertView);
            Holder h;
            View row = convertView;
            if (row == null || !(row.getTag() instanceof Holder)) {
                h = new Holder();
                row = build(h);
                row.setTag(h);
            } else {
                h = (Holder) row.getTag();
            }
            Ranker.Row item = items.get(position);
            Product p = item.product;
            h.rank.setText(String.valueOf(position + 1));
            h.title.setText(p.title);
            h.price.setText(priceText(p));
            h.price.setVisibility(p.price > 0 ? View.VISIBLE : View.GONE);
            h.rating.setText(p.hasRating() ? String.format(Locale.US, "★ %.1f", p.rating) : "");
            h.rating.setVisibility(p.hasRating() ? View.VISIBLE : View.GONE);
            LinearLayout.LayoutParams ratLp = (LinearLayout.LayoutParams) h.rating.getLayoutParams();
            ratLp.leftMargin = p.price > 0 ? dp(activity, 8) : 0;
            h.rating.setLayoutParams(ratLp);
            String count = countText(p);
            String shownCount = count.isEmpty() && !p.hasRating() ? "no rating shown" : count;
            h.count.setText(shownCount);
            h.count.setVisibility(shownCount.isEmpty() ? View.GONE : View.VISIBLE);
            LinearLayout.LayoutParams countLp = (LinearLayout.LayoutParams) h.count.getLayoutParams();
            countLp.leftMargin = (p.price > 0 || p.hasRating()) ? dp(activity, 8) : 0;
            h.count.setLayoutParams(countLp);
            h.variants.setText(variantText(item.variants));
            h.variants.setVisibility(item.variants > 0 ? View.VISIBLE : View.GONE);
            LinearLayout.LayoutParams varLp = (LinearLayout.LayoutParams) h.variants.getLayoutParams();
            varLp.leftMargin = (p.price > 0 || p.hasRating() || !shownCount.isEmpty()) ? dp(activity, 8) : 0;
            h.variants.setLayoutParams(varLp);
            h.save.setTag(p);
            boolean isSaved = SavedStore.contains(activity, p.id);
            h.save.setImageDrawable(new BookmarkIcon(isSaved ? theme.accent : theme.subtle, isSaved));
            h.save.setAlpha(isSaved ? 1f : 0.65f);
            h.history.setTag(p.url);
            h.history.setVisibility(PriceHistory.supports(p.url) ? View.VISIBLE : View.GONE);
            ImageLoader.load(h.thumb, p.imageUrl, dp(activity, THUMB_W_DP) * 2, dp(activity, THUMB_H_DP) * 2);
            return row;
        }

        private View gridRow(int position, View convertView) {
            GridRow g;
            View row = convertView;
            if (row == null || !(row.getTag() instanceof GridRow)) {
                g = new GridRow();
                LinearLayout line = new LinearLayout(activity);
                line.setOrientation(LinearLayout.HORIZONTAL);
                line.setPadding(dp(activity, 6), dp(activity, 3), dp(activity, 6), dp(activity, 3));
                for (int c = 0; c < GRID_COLUMNS; c++) {
                    g.cells[c] = buildCell();
                    LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0,
                        ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
                    lp.leftMargin = dp(activity, c == 0 ? 0 : 3);
                    lp.rightMargin = dp(activity, c == GRID_COLUMNS - 1 ? 0 : 3);
                    line.addView(g.cells[c].root, lp);
                }
                row = line;
                row.setTag(g);
            } else {
                g = (GridRow) row.getTag();
            }
            for (int c = 0; c < GRID_COLUMNS; c++) {
                int index = position * GRID_COLUMNS + c;
                Cell cell = g.cells[c];
                if (index >= items.size()) {
                    cell.root.setVisibility(View.INVISIBLE);
                    cell.root.setTag(null);
                    continue;
                }
                cell.root.setVisibility(View.VISIBLE);
                bindCell(cell, items.get(index), index);
            }
            return row;
        }

        private void bindCell(Cell h, Ranker.Row item, int index) {
            Product p = item.product;
            h.root.setTag(p);
            h.rank.setText(String.valueOf(index + 1));
            h.title.setText(p.title);
            h.price.setText(priceText(p));
            h.price.setVisibility(p.price > 0 ? View.VISIBLE : View.GONE);
            h.rating.setText(p.hasRating() ? String.format(Locale.US, "★ %.1f", p.rating) : "");
            h.rating.setVisibility(p.hasRating() ? View.VISIBLE : View.GONE);
            String count = countText(p);
            String shownCount = count.isEmpty() && !p.hasRating() ? "no rating shown" : count;
            if (item.variants > 0) shownCount = shownCount.isEmpty()
                ? variantText(item.variants) : shownCount + " · " + variantText(item.variants);
            h.count.setText(shownCount);
            h.count.setVisibility(shownCount.isEmpty() ? View.GONE : View.VISIBLE);
            h.save.setTag(p);
            boolean isSaved = SavedStore.contains(activity, p.id);
            h.save.setImageDrawable(new BookmarkIcon(isSaved ? theme.accent : theme.subtle, isSaved));
            h.save.setAlpha(isSaved ? 1f : 0.85f);
            h.history.setTag(p.url);
            h.history.setVisibility(PriceHistory.supports(p.url) ? View.VISIBLE : View.GONE);
            ImageLoader.load(h.thumb, p.imageUrl, dp(activity, GRID_IMAGE_W_DP),
                Math.round(dp(activity, GRID_IMAGE_W_DP) * GRID_IMAGE_RATIO));
        }

        private Cell buildCell() {
            final Cell h = new Cell();
            LinearLayout card = new LinearLayout(activity);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setBackground(round(dp(activity, 12), theme.surface));
            final float cardRadius = dp(activity, 12);
            card.setOutlineProvider(new ViewOutlineProvider() {
                @Override public void getOutline(View view, Outline outline) {
                    outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), cardRadius);
                }
            });
            card.setClipToOutline(true);
            card.setClickable(true);
            card.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) {
                    Object tag = v.getTag();
                    if (tag instanceof Product && opener != null) opener.open((Product) tag);
                }
            });
            h.root = card;

            // The photo takes the whole cell width and stays portrait; the buttons sit on it.
            FrameLayout photo = new FrameLayout(activity) {
                @Override protected void onMeasure(int widthSpec, int heightSpec) {
                    int w = MeasureSpec.getSize(widthSpec);
                    super.onMeasure(MeasureSpec.makeMeasureSpec(w, MeasureSpec.EXACTLY),
                        MeasureSpec.makeMeasureSpec(Math.round(w * GRID_IMAGE_RATIO), MeasureSpec.EXACTLY));
                }
            };
            h.thumb = new ImageView(activity);
            h.thumb.setScaleType(ImageView.ScaleType.CENTER_CROP);
            h.thumb.setBackgroundColor(Color.WHITE);
            photo.addView(h.thumb, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

            h.rank = text(activity, 11, true, theme.onAccent);
            h.rank.setGravity(Gravity.CENTER);
            h.rank.setBackground(round(dp(activity, 10), theme.accent));
            h.rank.setPadding(dp(activity, 7), dp(activity, 2), dp(activity, 7), dp(activity, 2));
            FrameLayout.LayoutParams rlp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.TOP | Gravity.START);
            rlp.setMargins(dp(activity, 8), dp(activity, 8), 0, 0);
            photo.addView(h.rank, rlp);

            h.rating = text(activity, 11, true, Color.WHITE);
            h.rating.setBackground(round(dp(activity, 6), 0xE62E8B57));
            h.rating.setPadding(dp(activity, 6), dp(activity, 2), dp(activity, 6), dp(activity, 2));
            h.rating.setSingleLine(true);
            FrameLayout.LayoutParams ratLp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM | Gravity.START);
            ratLp.setMargins(dp(activity, 8), 0, 0, dp(activity, 8));
            photo.addView(h.rating, ratLp);

            h.save = new ImageView(activity);
            h.save.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
            h.save.setPadding(dp(activity, 8), dp(activity, 8), dp(activity, 8), dp(activity, 8));
            h.save.setContentDescription("Save item");
            h.save.setClickable(true);
            h.save.setFocusable(false);
            h.save.setBackground(round(dp(activity, 18), theme.chip));
            h.save.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) {
                    Object tag = v.getTag();
                    if (tag instanceof Product) {
                        boolean added = SavedStore.toggle(activity, (Product) tag);
                        toast(activity, added ? "Saved to shortlist" : "Removed from Saved");
                        if (onSavedChanged != null) onSavedChanged.run();
                    }
                }
            });
            FrameLayout.LayoutParams slp = new FrameLayout.LayoutParams(dp(activity, 36), dp(activity, 36),
                Gravity.TOP | Gravity.END);
            slp.setMargins(0, dp(activity, 6), dp(activity, 6), 0);
            photo.addView(h.save, slp);

            h.history = new ImageView(activity);
            h.history.setImageDrawable(new TrendIcon(theme.accent));
            h.history.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
            h.history.setPadding(dp(activity, 8), dp(activity, 8), dp(activity, 8), dp(activity, 8));
            h.history.setContentDescription("Price history");
            h.history.setClickable(true);
            h.history.setFocusable(false);
            h.history.setBackground(round(dp(activity, 18), theme.chip));
            h.history.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) {
                    Object tag = v.getTag();
                    if (tag instanceof String) PriceHistory.open(activity, (String) tag);
                }
            });
            FrameLayout.LayoutParams hlp = new FrameLayout.LayoutParams(dp(activity, 36), dp(activity, 36),
                Gravity.BOTTOM | Gravity.END);
            hlp.setMargins(0, 0, dp(activity, 6), dp(activity, 6));
            photo.addView(h.history, hlp);
            card.addView(photo, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

            LinearLayout info = new LinearLayout(activity);
            info.setOrientation(LinearLayout.VERTICAL);
            info.setPadding(dp(activity, 8), dp(activity, 6), dp(activity, 8), dp(activity, 8));

            h.price = text(activity, 14, true, theme.onSurface);
            h.price.setSingleLine(true);
            info.addView(h.price);

            h.title = text(activity, 12, false, theme.onSurface);
            h.title.setMaxLines(2);
            h.title.setEllipsize(android.text.TextUtils.TruncateAt.END);
            LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            tlp.topMargin = dp(activity, 2);
            info.addView(h.title, tlp);

            h.count = text(activity, 11, false, theme.subtle);
            h.count.setSingleLine(true);
            h.count.setEllipsize(android.text.TextUtils.TruncateAt.END);
            LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            clp.topMargin = dp(activity, 2);
            info.addView(h.count, clp);
            card.addView(info);
            return h;
        }

        private View build(Holder h) {
            LinearLayout row = new LinearLayout(activity);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(dp(activity, 12), dp(activity, 10), dp(activity, 16), dp(activity, 10));

            h.rank = text(activity, 12, true, theme.subtle);
            h.rank.setGravity(Gravity.CENTER);
            row.addView(h.rank, new LinearLayout.LayoutParams(dp(activity, 28), ViewGroup.LayoutParams.WRAP_CONTENT));

            h.thumb = new ImageView(activity);
            h.thumb.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
            h.thumb.setBackground(round(dp(activity, 8), Color.WHITE));
            final float radius = dp(activity, 8);
            h.thumb.setOutlineProvider(new ViewOutlineProvider() {
                @Override public void getOutline(View view, Outline outline) {
                    outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), radius);
                }
            });
            h.thumb.setClipToOutline(true);
            LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(dp(activity, THUMB_W_DP), dp(activity, THUMB_H_DP));
            tlp.rightMargin = dp(activity, 12);
            row.addView(h.thumb, tlp);

            LinearLayout col = new LinearLayout(activity);
            col.setOrientation(LinearLayout.VERTICAL);
            h.title = text(activity, 14, true, theme.onSurface);
            h.title.setMaxLines(2);
            h.title.setEllipsize(android.text.TextUtils.TruncateAt.END);
            col.addView(h.title);
            LinearLayout meta = new LinearLayout(activity);
            meta.setOrientation(LinearLayout.HORIZONTAL);
            meta.setGravity(Gravity.CENTER_VERTICAL);
            h.price = text(activity, 13, true, theme.onSurface);
            h.price.setSingleLine(true);
            h.rating = text(activity, 12, true, Color.WHITE);
            h.rating.setBackground(round(dp(activity, 6), 0xFF2E8B57));
            h.rating.setPadding(dp(activity, 6), dp(activity, 2), dp(activity, 6), dp(activity, 2));
            h.rating.setSingleLine(true);
            h.count = text(activity, 12, false, theme.subtle);
            h.count.setSingleLine(true);
            h.count.setEllipsize(android.text.TextUtils.TruncateAt.END);
            h.variants = text(activity, 12, true, theme.accent);
            h.variants.setSingleLine(true);
            LinearLayout.LayoutParams ratLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            ratLp.leftMargin = dp(activity, 8);
            LinearLayout.LayoutParams countLp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            countLp.leftMargin = dp(activity, 8);
            LinearLayout.LayoutParams varLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            varLp.leftMargin = dp(activity, 8);
            meta.addView(h.price);
            meta.addView(h.rating, ratLp);
            meta.addView(h.count, countLp);
            meta.addView(h.variants, varLp);
            LinearLayout.LayoutParams mlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            mlp.topMargin = dp(activity, 6);
            col.addView(meta, mlp);
            row.addView(col, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

            h.save = new ImageView(activity);
            h.save.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
            h.save.setPadding(dp(activity, 9), dp(activity, 9), dp(activity, 9), dp(activity, 9));
            h.save.setContentDescription("Save item");
            h.save.setClickable(true);
            h.save.setFocusable(false);
            h.save.setBackground(round(dp(activity, 18), theme.chip));
            h.save.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) {
                    Object tag = v.getTag();
                    if (tag instanceof Product) {
                        boolean added = SavedStore.toggle(activity, (Product) tag);
                        toast(activity, added ? "Saved to shortlist" : "Removed from Saved");
                        if (onSavedChanged != null) onSavedChanged.run();
                    }
                }
            });
            LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(dp(activity, 38), dp(activity, 38));
            slp.leftMargin = dp(activity, 8);
            row.addView(h.save, slp);

            // Price history of this product, in the Price History app (or its site).
            h.history = new ImageView(activity);
            h.history.setImageDrawable(new TrendIcon(theme.accent));
            h.history.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
            h.history.setPadding(dp(activity, 9), dp(activity, 9), dp(activity, 9), dp(activity, 9));
            h.history.setContentDescription("Price history");
            h.history.setClickable(true);
            h.history.setFocusable(false);
            h.history.setBackground(round(dp(activity, 18), theme.chip));
            h.history.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) {
                    Object tag = v.getTag();
                    if (tag instanceof String) PriceHistory.open(activity, (String) tag);
                }
            });
            LinearLayout.LayoutParams hlp = new LinearLayout.LayoutParams(dp(activity, 38), dp(activity, 38));
            hlp.leftMargin = dp(activity, 6);
            row.addView(h.history, hlp);
            return row;
        }
    }

    private static TextView text(Activity a, int sp, boolean bold, int color) {
        TextView t = new TextView(a);
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
        t.setTextColor(color);
        if (bold) t.setTypeface(t.getTypeface(), android.graphics.Typeface.BOLD);
        return t;
    }

    private static TextView segment(Activity a, OverlayTheme theme, String label) {
        TextView t = text(a, 13, true, theme.onSurface);
        t.setText(label);
        t.setGravity(Gravity.CENTER);
        t.setSingleLine(true);
        t.setEllipsize(android.text.TextUtils.TruncateAt.END);
        t.setPadding(dp(a, 6), 0, dp(a, 6), 0);
        t.setClickable(true);
        return t;
    }

    /** A pill that is filled with the accent when {@code on}, else {@code offColor}. */
    private static void pill(TextView t, OverlayTheme theme, boolean on, int offColor) {
        t.setBackground(round(dp(t.getContext(), 20), on ? theme.accent : offColor));
        t.setTextColor(on ? theme.onAccent : theme.onSurface);
    }

    private static void select(TextView t, OverlayTheme theme, boolean on) {
        pill(t, theme, on, Color.TRANSPARENT);
    }

    private static View findScrollableTarget(Activity activity) {
        android.view.Window w = activity.getWindow();
        if (w == null) return null;
        return findBestScrollable(w.getDecorView(), null, new int[]{0});
    }

    private static View findBestScrollable(View v, View best, int[] bestArea) {
        if (v == null || v.getVisibility() != View.VISIBLE || !v.isShown()) return best;
        if (v.canScrollVertically(1)) {
            int area = v.getWidth() * v.getHeight();
            if (area > bestArea[0]) {
                bestArea[0] = area;
                best = v;
            }
        }
        if (v instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) v;
            for (int i = 0; i < vg.getChildCount(); i++) {
                best = findBestScrollable(vg.getChildAt(i), best, bestArea);
            }
        }
        return best;
    }
}
