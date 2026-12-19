package org.ungoogled.waze;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.graphics.Insets;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.view.WindowInsets;
import android.view.WindowManager;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;
import java.util.List;
import java.util.Locale;

/** A single non-floating window inside Waze, shared by both settings entry points. */
final class WazeAnnouncementScreen extends Dialog {
    final Activity activity;
    final SharedPreferences prefs;
    final Context context;
    final int ink, secondary, surface, background, accent, selection;
    private final List<WazePromptCatalog.Prompt> prompts;
    private final LinearLayout root, library, rows;
    private final EditText search;
    private WazePromptEditor editor;

    private static boolean dark(Context context) {
        return (context.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)
                == Configuration.UI_MODE_NIGHT_YES;
    }

    WazeAnnouncementScreen(Activity activity, SharedPreferences prefs, List<WazePromptCatalog.Prompt> prompts) {
        super(activity, dark(activity) ? android.R.style.Theme_Material_NoActionBar
                : android.R.style.Theme_Material_Light_NoActionBar);
        this.activity = activity;
        this.prefs = prefs;
        this.prompts = prompts;
        context = getContext();
        boolean night = dark(activity);
        ink = night ? 0xfff2f4f7 : 0xff20242b;
        secondary = night ? 0xffb6bfc9 : 0xff59616e;
        surface = night ? 0xff23272e : 0xffffffff;
        background = night ? 0xff13161b : 0xfff2f4f7;
        accent = night ? 0xff89dcff : 0xff00688b;
        selection = night ? 0xff153e51 : 0xffd8f3ff;

        setOwnerActivity(activity);
        getWindow().setDecorFitsSystemWindows(false);
        getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_HIDDEN
                | WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
        root = column();
        root.setBackgroundColor(background);
        root.setOnApplyWindowInsetsListener((view, insets) -> {
            Insets bars = insets.getInsets(WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout()
                    | WindowInsets.Type.ime());
            view.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return WindowInsets.CONSUMED;
        });
        setContentView(root);
        library = column();
        root.addView(library, -1, -1);
        library.addView(header("Voice & Announcements", this::dismiss));
        search = new EditText(context);
        search.setSingleLine(true);
        search.setHint("Search announcements and sounds");
        search.setTextSize(16);
        search.setTextColor(ink);
        search.setHintTextColor(secondary);
        search.setBackground(round(surface, 14));
        search.setPaddingRelative(dp(16), 0, dp(16), 0);
        LinearLayout.LayoutParams field = new LinearLayout.LayoutParams(-1, dp(50));
        field.setMargins(dp(16), dp(8), dp(16), dp(8));
        library.addView(search, field);
        ScrollView scroll = new ScrollView(context);
        rows = column();
        rows.setPadding(dp(16), 0, dp(16), dp(24));
        scroll.addView(rows);
        library.addView(scroll, weightedHeight());
        search.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override public void afterTextChanged(Editable s) {
                render();
                scroll.scrollTo(0, 0);
            }
        });
        render();
        setOnDismissListener(ignored -> {
            if (editor != null) editor.close();
            editor = null;
        });
    }

    private static String normalized(String text) {
        return text.trim().toLowerCase(Locale.ROOT).replace('\u2019', '\'');
    }

    private void render() {
        rows.removeAllViews();
        String query = normalized(search.getText().toString());
        if (!WazeVoicePrompts.isEnabled()) {
            rows.addView(note("System text-to-speech is off. Enable it in Waze settings to use your changes."));
        }
        boolean found = false;
        for (WazePromptCatalog.Group group : WazePromptCatalog.Group.values()) {
            LinearLayout card = null;
            for (WazePromptCatalog.Prompt prompt : prompts) {
                if (prompt.group() != group) continue;
                String summary = WazePromptEditor.summary(prefs, prompt);
                if (!query.isEmpty() && !normalized(prompt.label + " " + prompt.systemText + " " + prompt.id
                        + " " + group.title + " " + summary).contains(query)) continue;
                if (card == null) {
                    found = true;
                    rows.addView(section(group.title));
                    card = column();
                    card.setBackground(round(surface, 18));
                    rows.addView(card);
                } else {
                    View rule = new View(context);
                    rule.setBackgroundColor(background);
                    LinearLayout.LayoutParams line = new LinearLayout.LayoutParams(-1, dp(1));
                    line.setMarginStart(dp(16));
                    card.addView(rule, line);
                }
                LinearLayout row = row();
                row.setPaddingRelative(dp(16), dp(12), dp(16), dp(12));
                LinearLayout labels = column();
                labels.addView(text(prompt.label, 16, ink, true));
                TextView mode = text(summary, 14, secondary, false);
                mode.setMaxLines(2);
                mode.setEllipsize(android.text.TextUtils.TruncateAt.END);
                labels.addView(mode);
                row.addView(labels, weightedWidth());
                row.addView(text("  ›", 24, secondary, false));
                row.setOnClickListener(v -> open(prompt));
                card.addView(row);
            }
        }
        if (!found) rows.addView(note("No matching announcements. Try another search."));
        if (!query.isEmpty()) return;
        rows.addView(section("Playback diagnostics"));
        Switch diagnostic = new Switch(context);
        diagnostic.setText("Remember last Waze fallback");
        diagnostic.setTextColor(ink);
        diagnostic.setMinHeight(dp(48));
        diagnostic.setChecked(prefs.getBoolean("diagnostics", false));
        diagnostic.setOnCheckedChangeListener((v, checked) -> {
            SharedPreferences.Editor edit = prefs.edit().putBoolean("diagnostics", checked);
            if (!checked) edit.remove("last-fallback");
            edit.apply();
            render();
        });
        rows.addView(diagnostic);
        rows.addView(note(diagnostic.isChecked() ? prefs.getString("last-fallback", "No fallback recorded yet.")
                : "Stores only a prompt label on this phone. No street names or route details."));
    }

    private void open(WazePromptCatalog.Prompt prompt) {
        hideKeyboard();
        library.setVisibility(View.GONE);
        editor = new WazePromptEditor(this, prompt);
        root.addView(editor.content(), -1, -1);
    }

    boolean editing(WazePromptEditor item) { return isShowing() && editor == item; }

    void closeEditor(boolean saved) {
        hideKeyboard();
        editor.close();
        editor = null;
        root.removeViewAt(1);
        library.setVisibility(View.VISIBLE);
        if (saved) render();
    }

    private void hideKeyboard() {
        context.getSystemService(InputMethodManager.class).hideSoftInputFromWindow(root.getWindowToken(), 0);
        root.clearFocus();
    }

    @Override public void onBackPressed() {
        if (editor == null) dismiss();
        else closeEditor(false);
    }

    LinearLayout header(String title, Runnable back) {
        LinearLayout bar = row();
        TextView arrow = action("‹", back);
        arrow.setTextSize(32);
        arrow.setContentDescription("Back");
        bar.addView(arrow, dp(52), dp(56));
        bar.addView(text(title, 20, ink, true), weightedWidth());
        return bar;
    }

    int dp(int value) { return Math.round(value * context.getResources().getDisplayMetrics().density); }

    LinearLayout column() {
        LinearLayout layout = new LinearLayout(context);
        layout.setOrientation(LinearLayout.VERTICAL);
        return layout;
    }

    LinearLayout row() {
        LinearLayout layout = new LinearLayout(context);
        layout.setGravity(Gravity.CENTER_VERTICAL);
        return layout;
    }

    static LinearLayout.LayoutParams weightedHeight() { return new LinearLayout.LayoutParams(-1, 0, 1); }
    static LinearLayout.LayoutParams weightedWidth() { return new LinearLayout.LayoutParams(0, -2, 1); }

    GradientDrawable round(int color, int radius) {
        GradientDrawable shape = new GradientDrawable();
        shape.setCornerRadius(dp(radius));
        shape.setColor(color);
        return shape;
    }

    TextView text(String value, int size, int color, boolean bold) {
        TextView label = new TextView(context);
        label.setText(value);
        label.setTextSize(size);
        label.setTextColor(color);
        if (bold) label.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return label;
    }

    TextView section(String title) {
        TextView label = text(title, 16, ink, true);
        label.setPadding(0, dp(18), 0, dp(10));
        return label;
    }

    TextView note(String title) {
        TextView label = text(title, 14, secondary, false);
        label.setPadding(0, dp(8), 0, dp(8));
        return label;
    }

    TextView action(String title, Runnable click) {
        TextView button = text(title, 15, accent, true);
        button.setMinHeight(dp(48));
        button.setMinWidth(dp(48));
        button.setGravity(Gravity.CENTER);
        button.setFocusable(true);
        button.setOnClickListener(v -> click.run());
        return button;
    }
}
