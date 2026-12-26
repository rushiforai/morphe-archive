package dev.jason.gboardpatches.extension.clipboard;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.View;
import android.view.WindowInsets;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import dev.jason.gboardpatches.extension.R;
import dev.jason.gboardpatches.extension.settings.GboardSettingsText;

/** Settings-hosted clipboard history search; tapping an item copies it back to the clipboard. */
public final class GboardClipboardSearchView {
    private static final int MAX_ROWS = 60, MAX_LOADED = 300;
    private final Context context;
    private final List<String> all = new ArrayList<>();
    private EditText queryField;
    private LinearLayout resultsView;
    private TextView emptyView;
    private boolean loaded;

    public GboardClipboardSearchView(Context context) { this.context = context; }

    public View build() {
        float density = context.getResources().getDisplayMetrics().density;
        int pad = Math.round(16 * density), gap = Math.round(8 * density);
        LinearLayout root = new LinearLayout(context);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(pad, pad / 2, pad, pad);

        queryField = new EditText(context);
        queryField.setHint(GboardSettingsText.get(context, R.string.gboard_clipboard_search_hint));
        queryField.setSingleLine(true);
        queryField.setImeOptions(EditorInfo.IME_ACTION_SEARCH);
        queryField.setTextSize(16f);
        queryField.setPadding(gap, gap, gap, gap);
        queryField.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) { }
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) { }
            @Override public void afterTextChanged(Editable s) { render(s == null ? "" : s.toString()); }
        });
        root.addView(queryField);

        emptyView = new TextView(context);
        emptyView.setText(GboardSettingsText.get(context, R.string.gboard_clipboard_search_empty));
        emptyView.setTextSize(14f);
        emptyView.setPadding(gap, pad, gap, pad);
        emptyView.setVisibility(View.GONE);
        root.addView(emptyView);

        resultsView = new LinearLayout(context);
        resultsView.setOrientation(LinearLayout.VERTICAL);
        root.addView(resultsView);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            root.setOnApplyWindowInsetsListener((v, insets) -> {
                int ime = insets.getInsets(WindowInsets.Type.ime()).bottom;
                v.setPadding(pad, pad / 2, pad, pad + ime);
                return insets;
            });
        }

        loadEntries();
        queryField.postDelayed(() -> {
            if (queryField == null) return;
            queryField.requestFocus();
            InputMethodManager imm = (InputMethodManager) context.getSystemService(Context.INPUT_METHOD_SERVICE);
            if (imm != null) imm.showSoftInput(queryField, InputMethodManager.SHOW_IMPLICIT);
        }, 180L);
        return root;
    }

    private void loadEntries() {
        Context app = context.getApplicationContext();
        ExecutorService executor = Executors.newSingleThreadExecutor(r -> {
            Thread thread = new Thread(r, "GboardClipboardSearch");
            thread.setDaemon(true);
            return thread;
        });
        executor.execute(() -> {
            List<String> entries = GboardClipboardRuntime.searchClipboardEntries(app != null ? app : context, "", MAX_LOADED);
            new Handler(Looper.getMainLooper()).post(() -> {
                if (queryField == null) return;
                all.clear(); all.addAll(entries); loaded = true;
                render(queryField.getText() == null ? "" : queryField.getText().toString());
            });
        });
    }

    private void render(String query) {
        List<String> matches = filterEntries(all, query, MAX_ROWS);
        resultsView.removeAllViews();
        for (String entry : matches) resultsView.addView(buildRow(entry));
        emptyView.setVisibility(loaded && matches.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private View buildRow(String text) {
        float density = context.getResources().getDisplayMetrics().density;
        int pad = Math.round(10 * density);
        TextView row = new TextView(context);
        row.setText(preview(text));
        row.setTextSize(15f);
        row.setMaxLines(2);
        row.setEllipsize(TextUtils.TruncateAt.END);
        row.setPadding(pad, pad, pad, pad);
        row.setContentDescription(preview(text));
        TypedArray attrs = context.obtainStyledAttributes(new int[] { android.R.attr.selectableItemBackground });
        Drawable background = attrs.getDrawable(0);
        attrs.recycle();
        if (background != null) row.setBackground(background);
        row.setOnClickListener(v -> select(text));
        return row;
    }

    private void select(String text) {
        ClipboardManager manager = (ClipboardManager) context.getSystemService(Context.CLIPBOARD_SERVICE);
        String label = GboardSettingsText.get(context, R.string.gboard_clipboard_search_title);
        if (manager != null) manager.setPrimaryClip(ClipData.newPlainText(label, text));
        Toast.makeText(context, GboardSettingsText.get(context, R.string.gboard_clipboard_search_copied), Toast.LENGTH_SHORT).show();
        if (context instanceof Activity activity) activity.finish();
    }

    static List<String> filterEntries(List<String> entries, String query, int limit) {
        List<String> matches = new ArrayList<>();
        if (entries == null) return matches;
        String needle = query == null ? "" : query.trim().toLowerCase(Locale.ROOT);
        int max = limit <= 0 ? Integer.MAX_VALUE : limit;
        for (String entry : entries) {
            if (entry == null || entry.trim().isEmpty()) continue;
            if (!needle.isEmpty() && !entry.toLowerCase(Locale.ROOT).contains(needle)) continue;
            matches.add(entry);
            if (matches.size() >= max) break;
        }
        return matches;
    }

    private static String preview(String text) {
        String flat = text.replace('\n', ' ').replace('\r', ' ').trim();
        return flat.length() <= 180 ? flat : flat.substring(0, 180) + "…";
    }
}
