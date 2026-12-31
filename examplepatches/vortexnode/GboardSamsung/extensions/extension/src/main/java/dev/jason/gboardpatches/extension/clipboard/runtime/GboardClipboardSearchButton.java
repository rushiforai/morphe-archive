package dev.jason.gboardpatches.extension.clipboard;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.res.Configuration;
import android.database.Cursor;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.inputmethodservice.InputMethodService;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.text.Editable;
import android.text.InputType;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputConnection;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

import dev.jason.gboardpatches.extension.R;
import dev.jason.gboardpatches.extension.diagnostics.GboardLogManager;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsActivity;
import dev.jason.gboardpatches.extension.settings.GboardSettingsText;

/**
 * Injects a native-styled Search (magnifying glass) button into Gboard's Clipboard header
 * with identical chip styling, Liquid Glass pill support, and selection-mode auto-hiding
 * as {@link GboardClipboardClearAllButton}, and hosts the live clipboard search overlay.
 */
public final class GboardClipboardSearchButton {
    public static final String BUTTON_TAG = "gboard_patches_clipboard_search_btn";
    public static final String EXTRA_CLIPBOARD_SEARCH_MODE =
            "dev.jason.gboardpatches.extra.CLIPBOARD_SEARCH_MODE";

    private static final int ICON_PADDING_DP = 9;
    private static final long PENDING_PASTE_TTL_MS = 8_000L;
    private static final int MAX_RENDERED_RESULTS = 150;
    private static final Handler MAIN_HANDLER = new Handler(Looper.getMainLooper());

    private static volatile List<SearchItem> cachedItems = Collections.emptyList();
    private static volatile boolean searchActivityActive = false;
    private static volatile String pendingPasteText = null;
    private static volatile long pendingPasteAtMs = 0L;

    public static final class SearchItem {
        public final long id;
        public final String text;
        public final long timestamp;
        public final boolean pinned;

        public SearchItem(long id, String text, long timestamp, boolean pinned) {
            this.id = id;
            this.text = text;
            this.timestamp = timestamp;
            this.pinned = pinned;
        }
    }

    private GboardClipboardSearchButton() {
    }

    static void sync(
            View recycler,
            Context context,
            boolean enabled,
            GboardClipboardRuntimeSupport support) {
        if (recycler == null || context == null || support == null) {
            return;
        }
        try {
            ViewGroup root = GboardClipboardClearAllButton.findClipboardRoot(recycler);
            if (root == null) {
                return;
            }
            View existing = GboardClipboardClearAllButton.findTaggedView(root, BUTTON_TAG);
            if (!enabled) {
                if (existing != null && existing.getParent() instanceof ViewGroup parent) {
                    parent.removeView(existing);
                }
                return;
            }
            ViewGroup headerContainer =
                    GboardClipboardClearAllButton.findHeaderButtonContainer(root, recycler);
            if (headerContainer == null) {
                return;
            }
            int iconColor =
                    GboardClipboardClearAllButton.resolveHeaderIconColor(headerContainer, context);
            if (existing instanceof ImageButton button) {
                if (button.getDrawable() instanceof SearchIconDrawable icon) {
                    icon.setColor(iconColor);
                    button.invalidate();
                }
                GboardClipboardClearAllButton.applySiblingChipStyle(
                        headerContainer, button, iconColor);
                if (button.getParent() != headerContainer) {
                    if (button.getParent() instanceof ViewGroup oldParent) {
                        oldParent.removeView(button);
                    }
                    GboardClipboardClearAllButton.attachButton(headerContainer, button);
                }
                button.setOnClickListener(v -> openSearchOverlay(context, recycler, support));
                ViewGroup headerScope =
                        GboardClipboardClearAllButton.findHeaderScope(headerContainer, root, recycler);
                GboardClipboardClearAllButton.updateButtonVisibility(
                        button, headerContainer, headerScope, recycler);
                GboardClipboardClearAllButton.installSelectionWatcher(
                        button, headerContainer, headerScope, recycler);
                return;
            }
            ImageButton button = createButton(
                    context, iconColor, () -> openSearchOverlay(context, recycler, support));
            GboardClipboardClearAllButton.applySiblingChipStyle(
                    headerContainer, button, iconColor);
            GboardClipboardClearAllButton.attachButton(headerContainer, button);
            ViewGroup headerScope =
                    GboardClipboardClearAllButton.findHeaderScope(headerContainer, root, recycler);
            GboardClipboardClearAllButton.updateButtonVisibility(
                    button, headerContainer, headerScope, recycler);
            GboardClipboardClearAllButton.installSelectionWatcher(
                    button, headerContainer, headerScope, recycler);
        } catch (Throwable ignored) {
            // Never disrupt Gboard's stock clipboard layout.
        }
    }

    static void openSearchOverlay(
            Context context,
            View recycler,
            GboardClipboardRuntimeSupport support) {
        if (context == null || support == null) {
            return;
        }
        support.runSafely("open clipboard search overlay", () -> {
            ClassLoader classLoader = recycler != null
                    ? recycler.getClass().getClassLoader()
                    : context.getClassLoader();
            GboardClipboardRuntimeSupport.ReflectionHandles handles =
                    support.reflectionHandles(classLoader);
            Uri clipboardUri = support.createClipboardUri(handles, context);
            List<SearchItem> items = clipboardUri == null
                    ? Collections.emptyList()
                    : querySearchableItems(
                            context,
                            clipboardUri,
                            support,
                            support.configuredRetentionTtlMinutes(),
                            System.currentTimeMillis());
            cachedItems = items;
            pendingPasteText = null;
            pendingPasteAtMs = 0L;
            searchActivityActive = true;

            Intent intent = new Intent(context, GboardPatchesSettingsActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_NO_ANIMATION);
            intent.putExtra(EXTRA_CLIPBOARD_SEARCH_MODE, true);
            context.startActivity(intent);
        });
    }

    static List<SearchItem> querySearchableItems(
            Context context,
            Uri clipboardUri,
            GboardClipboardRuntimeSupport support,
            int ttlMinutes,
            long nowMs) {
        List<SearchItem> pinned = new ArrayList<>();
        List<SearchItem> recent = new ArrayList<>();
        long cutoffMs = ttlMinutes > 0
                ? nowMs - (ttlMinutes * GboardClipboardRuntimeSupport.MINUTE_MS)
                : Long.MIN_VALUE;
        Cursor cursor = null;
        try {
            cursor = support.queryCursor(
                    context,
                    clipboardUri,
                    new String[] { "_id", "text", "timestamp", "item_type" },
                    null,
                    null,
                    GboardClipboardRuntimeSupport.SORT_TIMESTAMP_DESC);
            if (cursor != null && !cursor.isClosed()) {
                int idCol = cursor.getColumnIndex("_id");
                int textCol = cursor.getColumnIndex("text");
                int tsCol = cursor.getColumnIndex("timestamp");
                int typeCol = cursor.getColumnIndex("item_type");
                if (textCol >= 0 && cursor.moveToFirst()) {
                    do {
                        String text = cursor.getString(textCol);
                        if (text == null || text.trim().isEmpty()) {
                            continue;
                        }
                        long id = idCol >= 0 ? cursor.getLong(idCol) : 0L;
                        long ts = tsCol >= 0 ? cursor.getLong(tsCol) : 0L;
                        int itemType = typeCol >= 0 ? cursor.getInt(typeCol) : 0;
                        boolean isPinned = (itemType & 1) != 0;
                        if (!isPinned && ttlMinutes > 0 && ts > 0L && ts < cutoffMs) {
                            continue;
                        }
                        SearchItem item = new SearchItem(id, text, ts, isPinned);
                        if (isPinned) {
                            pinned.add(item);
                        } else {
                            recent.add(item);
                        }
                    } while (cursor.moveToNext());
                }
            }
        } finally {
            support.closeQuietly(cursor);
        }
        List<SearchItem> combined = new ArrayList<>(pinned.size() + recent.size());
        combined.addAll(pinned);
        combined.addAll(recent);
        return combined;
    }

    /**
     * Filters clipboard items by case-insensitive whitespace-separated tokens (all tokens must
     * match). Preserves input ordering (pinned first, newest first).
     */
    public static List<SearchItem> filterItems(List<SearchItem> items, String rawQuery) {
        if (items == null || items.isEmpty()) {
            return Collections.emptyList();
        }
        if (rawQuery == null) {
            return new ArrayList<>(items);
        }
        String trimmed = rawQuery.trim();
        if (trimmed.isEmpty()) {
            return new ArrayList<>(items);
        }
        String[] tokens = trimmed.toLowerCase(Locale.ROOT).split("\\s+");
        List<SearchItem> matches = new ArrayList<>();
        for (SearchItem item : items) {
            if (item == null || item.text == null) {
                continue;
            }
            String lower = item.text.toLowerCase(Locale.ROOT);
            boolean allMatched = true;
            for (String token : tokens) {
                if (!token.isEmpty() && !lower.contains(token)) {
                    allMatched = false;
                    break;
                }
            }
            if (allMatched) {
                matches.add(item);
            }
        }
        return matches;
    }

    public static void queuePendingPaste(String text) {
        if (text == null || text.isEmpty()) {
            return;
        }
        pendingPasteText = text;
        pendingPasteAtMs = SystemClock.uptimeMillis();
        searchActivityActive = false;
    }

    public static void onSearchActivityClosed() {
        searchActivityActive = false;
    }

    /**
     * Called from IME session start to paste the item chosen in Clipboard Search directly into
     * the returning host editor without duplicating it in the clipboard.
     */
    public static void maybeConsumePendingPaste(InputMethodService service) {
        if (service == null || searchActivityActive) {
            return;
        }
        String text = pendingPasteText;
        long queuedAt = pendingPasteAtMs;
        if (text == null || text.isEmpty()) {
            return;
        }
        long ageMs = SystemClock.uptimeMillis() - queuedAt;
        if (ageMs < 0L || ageMs > PENDING_PASTE_TTL_MS) {
            pendingPasteText = null;
            pendingPasteAtMs = 0L;
            return;
        }
        InputConnection ic = service.getCurrentInputConnection();
        if (ic != null) {
            pendingPasteText = null;
            pendingPasteAtMs = 0L;
            try {
                ic.commitText(text, 1);
                if (GboardLogManager.isEnabled()) {
                    GboardLogManager.log("Clipboard", "searchPaste committed len=" + text.length());
                }
            } catch (Throwable ignored) {
            }
            return;
        }
        MAIN_HANDLER.postDelayed(() -> {
            if (searchActivityActive) {
                return;
            }
            String retryText = pendingPasteText;
            if (retryText == null || retryText.isEmpty()) {
                return;
            }
            InputConnection retryIc = service.getCurrentInputConnection();
            if (retryIc != null) {
                pendingPasteText = null;
                pendingPasteAtMs = 0L;
                try {
                    retryIc.commitText(retryText, 1);
                } catch (Throwable ignored) {
                }
            }
        }, 60L);
    }

    /**
     * Builds and binds the Clipboard Search UI inside {@link GboardPatchesSettingsActivity}.
     */
    public static View buildSearchActivityView(Activity activity) {
        searchActivityActive = true;
        boolean dark = (activity.getResources().getConfiguration().uiMode
                & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;

        int bgColor = dark ? 0xFF0E1014 : 0xFFF5F6FA;
        int surfaceColor = dark ? 0xFF1B1E26 : 0xFFFFFFFF;
        int searchBgColor = dark ? 0xFF242834 : 0xFFE9EDF5;
        int textColor = dark ? 0xFFF1F3F6 : 0xFF1A1C1E;
        int subTextColor = dark ? 0xFFA2A8B4 : 0xFF5F6368;
        int accentColor = dark ? 0xFF8AB4F8 : 0xFF1A73E8;
        int pinBgColor = dark ? 0x338AB4F8 : 0x1F1A73E8;
        int strokeColor = dark ? 0x1FFFFFFF : 0x14000000;

        Window window = activity.getWindow();
        if (window != null) {
            window.setSoftInputMode(
                    WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_VISIBLE
                            | WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
            window.setStatusBarColor(bgColor);
            window.setNavigationBarColor(bgColor);
        }

        LinearLayout root = new LinearLayout(activity);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(bgColor);
        root.setFitsSystemWindows(true);
        int outerPad = dpToPx(activity, 12);
        root.setPadding(outerPad, dpToPx(activity, 10), outerPad, dpToPx(activity, 8));

        // Top Search Bar
        LinearLayout searchBar = new LinearLayout(activity);
        searchBar.setOrientation(LinearLayout.HORIZONTAL);
        searchBar.setGravity(Gravity.CENTER_VERTICAL);
        GradientDrawable searchBg = new GradientDrawable();
        searchBg.setColor(searchBgColor);
        searchBg.setCornerRadius(dpToPx(activity, 24));
        searchBar.setBackground(searchBg);
        searchBar.setPadding(dpToPx(activity, 6), dpToPx(activity, 4), dpToPx(activity, 6), dpToPx(activity, 4));

        TextView backBtn = new TextView(activity);
        backBtn.setText("\u2190");
        backBtn.setTextColor(textColor);
        backBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20f);
        backBtn.setGravity(Gravity.CENTER);
        int btnSize = dpToPx(activity, 40);
        backBtn.setLayoutParams(new LinearLayout.LayoutParams(btnSize, btnSize));
        backBtn.setOnClickListener(v -> finishSearch(activity));
        searchBar.addView(backBtn);

        EditText searchInput = new EditText(activity);
        searchInput.setSingleLine(true);
        searchInput.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        searchInput.setImeOptions(EditorInfo.IME_ACTION_SEARCH | EditorInfo.IME_FLAG_NO_EXTRACT_UI);
        searchInput.setHint(GboardSettingsText.get(activity, R.string.gboard_patches_clipboard_search_hint));
        searchInput.setTextColor(textColor);
        searchInput.setHintTextColor(subTextColor);
        searchInput.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15.5f);
        searchInput.setBackground(null);
        searchInput.setPadding(dpToPx(activity, 6), dpToPx(activity, 8), dpToPx(activity, 6), dpToPx(activity, 8));
        LinearLayout.LayoutParams inputLp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        searchBar.addView(searchInput, inputLp);

        TextView clearBtn = new TextView(activity);
        clearBtn.setText("\u2715");
        clearBtn.setTextColor(subTextColor);
        clearBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16f);
        clearBtn.setGravity(Gravity.CENTER);
        clearBtn.setLayoutParams(new LinearLayout.LayoutParams(btnSize, btnSize));
        clearBtn.setVisibility(View.GONE);
        clearBtn.setOnClickListener(v -> searchInput.setText(""));
        searchBar.addView(clearBtn);

        LinearLayout.LayoutParams barLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        barLp.bottomMargin = dpToPx(activity, 10);
        root.addView(searchBar, barLp);

        // Results List
        ScrollView scroll = new ScrollView(activity);
        scroll.setFillViewport(true);
        LinearLayout listContainer = new LinearLayout(activity);
        listContainer.setOrientation(LinearLayout.VERTICAL);
        listContainer.setPadding(0, 0, 0, dpToPx(activity, 12));
        scroll.addView(listContainer, new ScrollView.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        root.addView(scroll, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        List<SearchItem> allItems = cachedItems;
        String pinnedLabel = GboardSettingsText.get(
                activity, R.string.gboard_patches_clipboard_search_pinned);
        String emptyMatchLabel = GboardSettingsText.get(
                activity, R.string.gboard_patches_clipboard_search_empty);
        String emptyClipboardLabel = GboardSettingsText.get(
                activity, R.string.gboard_patches_clipboard_search_no_items);

        Runnable[] render = new Runnable[1];
        render[0] = () -> {
            String query = searchInput.getText() == null ? "" : searchInput.getText().toString();
            clearBtn.setVisibility(query.isEmpty() ? View.GONE : View.VISIBLE);
            listContainer.removeAllViews();

            List<SearchItem> matches = filterItems(allItems, query);
            if (matches.isEmpty()) {
                TextView emptyView = new TextView(activity);
                emptyView.setText(allItems.isEmpty() ? emptyClipboardLabel : emptyMatchLabel);
                emptyView.setTextColor(subTextColor);
                emptyView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14.5f);
                emptyView.setGravity(Gravity.CENTER);
                emptyView.setPadding(dpToPx(activity, 16), dpToPx(activity, 36),
                        dpToPx(activity, 16), dpToPx(activity, 36));
                listContainer.addView(emptyView, new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
                return;
            }

            int limit = Math.min(matches.size(), MAX_RENDERED_RESULTS);
            for (int i = 0; i < limit; i++) {
                SearchItem item = matches.get(i);
                LinearLayout card = new LinearLayout(activity);
                card.setOrientation(LinearLayout.VERTICAL);
                GradientDrawable cardBg = new GradientDrawable();
                cardBg.setColor(surfaceColor);
                cardBg.setCornerRadius(dpToPx(activity, 14));
                cardBg.setStroke(dpToPx(activity, 1), strokeColor);
                card.setBackground(cardBg);
                int cpH = dpToPx(activity, 14);
                int cpV = dpToPx(activity, 11);
                card.setPadding(cpH, cpV, cpH, cpV);

                if (item.pinned) {
                    TextView pinBadge = new TextView(activity);
                    pinBadge.setText(pinnedLabel);
                    pinBadge.setTextColor(accentColor);
                    pinBadge.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f);
                    pinBadge.setTypeface(Typeface.DEFAULT_BOLD);
                    GradientDrawable badgeBg = new GradientDrawable();
                    badgeBg.setColor(pinBgColor);
                    badgeBg.setCornerRadius(dpToPx(activity, 8));
                    pinBadge.setBackground(badgeBg);
                    pinBadge.setPadding(dpToPx(activity, 8), dpToPx(activity, 2),
                            dpToPx(activity, 8), dpToPx(activity, 2));
                    LinearLayout.LayoutParams badgeLp = new LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                    badgeLp.bottomMargin = dpToPx(activity, 6);
                    card.addView(pinBadge, badgeLp);
                }

                TextView body = new TextView(activity);
                body.setText(item.text);
                body.setTextColor(textColor);
                body.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14.5f);
                body.setMaxLines(4);
                body.setEllipsize(TextUtils.TruncateAt.END);
                card.addView(body, new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

                card.setClickable(true);
                card.setFocusable(true);
                card.setOnClickListener(v -> {
                    queuePendingPaste(item.text);
                    finishSearch(activity);
                });

                LinearLayout.LayoutParams cardLp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                cardLp.bottomMargin = dpToPx(activity, 8);
                listContainer.addView(card, cardLp);
            }
        };

        searchInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                render[0].run();
            }
        });

        render[0].run();
        searchInput.post(() -> {
            searchInput.requestFocus();
            try {
                InputMethodManager imm =
                        (InputMethodManager) activity.getSystemService(Context.INPUT_METHOD_SERVICE);
                if (imm != null) {
                    imm.showSoftInput(searchInput, InputMethodManager.SHOW_IMPLICIT);
                }
            } catch (Throwable ignored) {
            }
        });

        return root;
    }

    private static void finishSearch(Activity activity) {
        onSearchActivityClosed();
        activity.finish();
        try {
            activity.overridePendingTransition(0, 0);
        } catch (Throwable ignored) {
        }
    }

    private static ImageButton createButton(Context context, int iconColor, Runnable onClick) {
        ImageButton button = new ImageButton(context);
        button.setTag(BUTTON_TAG);
        button.setScaleType(ImageView.ScaleType.FIT_CENTER);
        int pad = dpToPx(context, ICON_PADDING_DP);
        button.setPadding(pad, pad, pad, pad);
        button.setImageDrawable(new SearchIconDrawable(iconColor));
        button.setContentDescription(
                GboardSettingsText.get(context, R.string.gboard_patches_clipboard_search_button_title));
        button.setClickable(true);
        button.setFocusable(true);
        button.setOnClickListener(v -> onClick.run());
        return button;
    }

    private static int dpToPx(Context context, int dp) {
        float density = context.getResources().getDisplayMetrics().density;
        return Math.max(1, Math.round(dp * density));
    }

    static final class SearchIconDrawable extends Drawable {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

        SearchIconDrawable(int color) {
            paint.setColor(color);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeCap(Paint.Cap.ROUND);
            paint.setStrokeJoin(Paint.Join.ROUND);
        }

        void setColor(int color) {
            paint.setColor(color);
        }

        @Override
        public void draw(Canvas canvas) {
            Rect b = getBounds();
            if (b.isEmpty()) {
                return;
            }
            float w = b.width();
            float h = b.height();
            float s = Math.min(w, h);
            float ox = b.left + (w - s) * 0.5f;
            float oy = b.top + (h - s) * 0.5f;
            paint.setStrokeWidth(Math.max(1.5f, s * 0.085f));

            float cx = ox + s * 0.44f;
            float cy = oy + s * 0.44f;
            float r = s * 0.27f;
            canvas.drawCircle(cx, cy, r, paint);

            float diag = r * 0.7071f;
            canvas.drawLine(
                    cx + diag,
                    cy + diag,
                    ox + s * 0.84f,
                    oy + s * 0.84f,
                    paint);
        }

        @Override
        public void setAlpha(int alpha) {
            paint.setAlpha(alpha);
        }

        @Override
        public void setColorFilter(ColorFilter colorFilter) {
            paint.setColorFilter(colorFilter);
        }

        @Override
        @SuppressWarnings("deprecation")
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }
}
