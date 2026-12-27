/*
 * Copyright (C) 2026 Lokesh Sparrow
 * SPDX-License-Identifier: GPL-3.0-or-later
 */

package app.loki.extension;

import android.app.Activity;
import android.app.KeyguardManager;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.res.TypedArray;
import android.database.Cursor;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.text.Editable;
import android.text.InputType;
import android.text.Spannable;
import android.text.SpannableString;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.text.format.DateUtils;
import android.text.style.ForegroundColorSpan;
import android.text.style.StyleSpan;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowManager;
import android.view.inputmethod.EditorInfo;
import android.widget.BaseAdapter;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import app.linkedin.extension.IconDrawable;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Gboard: search in the clipboard history. A magnifier in the clipboard's top bar opens this screen; it reads the clips
 * from Gboard's own store, filters them while typing, and a tap copies the clip. It never pastes: the user chooses where.
 * A window of its own, because the clipboard takes the place of the keys, so there would be nothing to type the search
 * with. It is a panel above the keyboard; the app being typed in stays visible behind it.
 */
public final class ClipSearchActivity extends Activity {
    /** Switch: the search button in the clipboard's top bar. */
    public static final String SWITCH = "gboard_clip_search";
    private static final String TAG = "loki-clip-search";
    /** Gboard's name for the row of buttons (delete, pin, edit) in the clipboard's top bar. */
    private static final String ICONS = "key_pos_clipboard_icons";
    /** Longer clips are searched up to here; a tap still copies all of it. */
    private static final int SEARCHED = 20_000;

    // region the button

    /** Called with the clipboard's top bar each time Gboard opens the clipboard. */
    public static void attach(View header) {
        try {
            if (header == null || header.getId() == View.NO_ID) return;
            // The resources keep Gboard's own package name when the app is installed next to the original.
            String owner = header.getResources().getResourcePackageName(header.getId());
            int id = header.getResources().getIdentifier(ICONS, "id", owner);
            View found = id == 0 ? null : header.findViewById(id);
            if (!(found instanceof LinearLayout)) {
                LokiLog.debug("gboard clipboard search: no button row in the top bar");
                return;
            }
            LinearLayout icons = (LinearLayout) found;
            ImageView button = icons.findViewWithTag(TAG);
            Context context = header.getContext();
            if (!LokiSwitches.imo(SWITCH, true) || locked(context)) {
                if (button != null) button.setVisibility(View.GONE);
                return;
            }
            if (button == null) {
                button = new ImageView(context);
                button.setTag(TAG);
                button.setContentDescription("Search clipboard");
                button.setScaleType(ImageView.ScaleType.CENTER);
                button.setClickable(true);
                TypedValue ripple = new TypedValue();
                if (context.getTheme().resolveAttribute(android.R.attr.selectableItemBackgroundBorderless, ripple, true)
                        && ripple.resourceId != 0) {
                    button.setBackgroundResource(ripple.resourceId);
                }
                button.setOnClickListener(ClipSearchActivity::open);
                icons.addView(button, 0, new LinearLayout.LayoutParams(dp(context, 44), ViewGroup.LayoutParams.MATCH_PARENT));
            }
            button.setVisibility(View.VISIBLE);
            final ImageView shown = button;
            // Gboard colours the bar for the keyboard theme after this call; take the title's colour once it has.
            tint(shown, header);
            shown.post(() -> tint(shown, header));
        } catch (Throwable error) {
            LokiLog.error(null, "Gboard clipboard search button failed", error);
        }
    }

    private static void tint(ImageView button, View header) {
        TextView title = title(header);
        int color = title == null ? 0xFF808080 : title.getCurrentTextColor() | 0xFF000000;
        Icon icon = new Icon(color, dp(button.getContext(), 22));
        button.setImageDrawable(icon);
    }

    private static TextView title(View view) {
        if (view instanceof TextView) return (TextView) view;
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                TextView found = title(group.getChildAt(i));
                if (found != null) return found;
            }
        }
        return null;
    }

    private static boolean locked(Context context) {
        KeyguardManager guard = (KeyguardManager) context.getSystemService(Context.KEYGUARD_SERVICE);
        return guard != null && guard.isKeyguardLocked();
    }

    private static void open(View button) {
        try {
            Context context = button.getContext().getApplicationContext();
            context.startActivity(new Intent().setClassName(context, ClipSearchActivity.class.getName())
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP));
        } catch (Throwable error) {
            LokiLog.error(null, "Gboard clipboard search did not open", error);
        }
    }

    /** The magnifier at a fixed size. */
    private static final class Icon extends android.graphics.drawable.InsetDrawable {
        private final int size;

        Icon(int color, int size) {
            super(new IconDrawable(IconDrawable.SEARCH, color), 0);
            this.size = size;
        }

        @Override
        public int getIntrinsicWidth() {
            return size;
        }

        @Override
        public int getIntrinsicHeight() {
            return size;
        }
    }

    // endregion

    // region the screen

    private static final class Clip {
        long id;
        String text;
        String lower;
        long time;
        boolean pinned;
        boolean piece;
    }

    private final List<Clip> all = new ArrayList<>();
    private final List<Clip> shown = new ArrayList<>();
    private String[] words = new String[0];
    private boolean loaded;
    private int ink;
    private int muted;
    private int accent;
    private TextView empty;
    private EditText box;
    private Rows rows;
    /** The window is see-through; the panel's views take the phone's light or dark theme from here. */
    private Context look;

    @Override
    protected void onCreate(Bundle state) {
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        super.onCreate(state);
        // The clips can be private: keep them out of screenshots of the recent apps list.
        if (Build.VERSION.SDK_INT >= 33) setRecentsScreenshotEnabled(false);
        look = new android.view.ContextThemeWrapper(this, Build.VERSION.SDK_INT >= 29
                ? android.R.style.Theme_DeviceDefault_DayNight : android.R.style.Theme_DeviceDefault_Light);
        ink = themed(android.R.attr.textColorPrimary, 0xFF808080);
        muted = themed(android.R.attr.textColorSecondary, 0xFF808080);
        accent = themed(android.R.attr.colorAccent, 0xFF2DBCB1);

        FrameLayout root = new FrameLayout(this);
        root.setBackgroundColor(0x66000000);
        root.setContentDescription("Close search");
        root.setOnClickListener(view -> finish());

        LinearLayout panel = new LinearLayout(look) {
            /** About half of what the keyboard leaves free, so the text being written can still be read. */
            @Override
            protected void onMeasure(int width, int height) {
                int free = MeasureSpec.getSize(height);
                super.onMeasure(width, MeasureSpec.makeMeasureSpec(
                        Math.min(dp(getContext(), 320), Math.max(free * 6 / 10, Math.min(free, dp(getContext(), 180)))),
                        MeasureSpec.EXACTLY));
            }
        };
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setClickable(true); // a tap between the rows must not reach the closing area behind
        GradientDrawable sheet = new GradientDrawable();
        sheet.setColor(themed(android.R.attr.colorBackground, 0xFFFFFFFF));
        float round = dp(this, 20);
        sheet.setCornerRadii(new float[] {round, round, round, round, 0, 0, 0, 0});
        panel.setBackground(sheet);
        root.addView(panel, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM));

        box = new EditText(look);
        GradientDrawable pill = new GradientDrawable();
        pill.setColor((ink & 0x00FFFFFF) | 0x14000000);
        pill.setCornerRadius(dp(this, 22));
        box.setBackground(pill);
        box.setPadding(dp(this, 18), dp(this, 10), dp(this, 18), dp(this, 10));
        box.setHint("Search clipboard");
        box.setSingleLine(true);
        box.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        // Gboard should not learn what is searched for here.
        box.setImeOptions(EditorInfo.IME_ACTION_SEARCH | EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING
                | EditorInfo.IME_FLAG_NO_EXTRACT_UI);
        box.setTextSize(16);
        box.setTextColor(ink);
        box.setHintTextColor(muted);
        LinearLayout.LayoutParams boxParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        boxParams.setMargins(dp(this, 14), dp(this, 14), dp(this, 14), dp(this, 6));
        panel.addView(box, boxParams);

        empty = new TextView(look);
        empty.setTextSize(15);
        empty.setTextColor(muted);
        empty.setGravity(Gravity.CENTER_HORIZONTAL);
        empty.setPadding(dp(this, 24), dp(this, 32), dp(this, 24), 0);
        panel.addView(empty);

        ListView list = new ListView(look);
        rows = new Rows();
        list.setAdapter(rows);
        list.setClipToPadding(false);
        list.setOnItemClickListener((parent, view, position, id) -> copy(shown.get(position)));
        panel.addView(list, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        if (Build.VERSION.SDK_INT >= 30) {
            getWindow().setDecorFitsSystemWindows(false);
            getWindow().addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
            getWindow().setStatusBarColor(0);
            getWindow().setNavigationBarColor(0);
            root.setOnApplyWindowInsetsListener((view, insets) -> {
                android.graphics.Insets bars = insets.getInsets(WindowInsets.Type.systemBars()
                        | WindowInsets.Type.displayCutout());
                int keys = insets.getInsets(WindowInsets.Type.ime()).bottom;
                view.setPadding(bars.left, bars.top, bars.right, keys);
                panel.setPadding(0, 0, 0, keys > 0 ? 0 : bars.bottom);
                return WindowInsets.CONSUMED;
            });
        } else {
            root.setFitsSystemWindows(true);
        }
        setContentView(root);
        getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_VISIBLE
                | WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);

        box.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence text, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence text, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable text) {
                filter();
            }
        });
        box.requestFocus();
        load();
    }

    /** Leaving the screen ends it: it never waits in the background with clips on it. */
    @Override
    protected void onStop() {
        super.onStop();
        if (!isChangingConfigurations()) finish();
    }

    private Uri clips() {
        return new Uri.Builder().scheme("content").authority(getPackageName() + ".clipboard_content")
                .appendPath("clips").build();
    }

    private void load() {
        new Thread(() -> {
            List<Clip> read = new ArrayList<>();
            boolean failed = false;
            // Copied passwords (sensitive) and Gboard's own tips (item_type 2) stay out of the search.
            try (Cursor cursor = getContentResolver().query(clips(),
                    new String[] {"_id", "substr(text, 1, " + SEARCHED + ")", "timestamp", "item_type", "entity_type"},
                    "text IS NOT NULL AND text != '' AND (sensitive IS NULL OR sensitive = 0) AND (item_type & 2) = 0", null, "timestamp DESC")) {
                while (cursor != null && cursor.moveToNext()) {
                    Clip clip = new Clip();
                    clip.id = cursor.getLong(0);
                    clip.text = cursor.getString(1);
                    clip.lower = clip.text.toLowerCase(Locale.ROOT);
                    clip.time = cursor.getLong(2);
                    clip.pinned = (cursor.getInt(3) & 1) != 0;
                    clip.piece = cursor.getInt(4) != 0;
                    read.add(clip);
                }
            } catch (Throwable error) {
                failed = true;
                LokiLog.error(null, "Gboard clipboard search could not read the clips", error);
            }
            List<Clip> kept = withoutPieces(read);
            boolean broken = failed;
            runOnUiThread(() -> {
                all.clear();
                all.addAll(kept);
                loaded = !broken;
                filter();
                if (broken) empty.setText("The clipboard could not be read.");
            });
        }, "loki-clip-search").start();
    }

    /** Numbers and links Gboard once split off are left out while the full text they came from is there too. */
    private static List<Clip> withoutPieces(List<Clip> read) {
        List<Clip> kept = new ArrayList<>();
        for (Clip clip : read) {
            boolean covered = false;
            if (clip.piece && !clip.pinned) {
                for (Clip other : read) {
                    if (other != clip && !other.piece && other.lower.contains(clip.lower)) {
                        covered = true;
                        break;
                    }
                }
            }
            if (!covered) kept.add(clip);
        }
        return kept;
    }

    /** Every word typed has to be in the clip, in any order; capitals make no difference. */
    private void filter() {
        String typed = box.getText().toString().trim().toLowerCase(Locale.ROOT);
        words = typed.isEmpty() ? new String[0] : typed.split("\\s+");
        shown.clear();
        for (Clip clip : all) {
            boolean match = true;
            for (String word : words) {
                if (!clip.lower.contains(word)) {
                    match = false;
                    break;
                }
            }
            if (match) shown.add(clip);
        }
        rows.notifyDataSetChanged();
        empty.setVisibility(shown.isEmpty() ? View.VISIBLE : View.GONE);
        empty.setText(!loaded ? "" : all.isEmpty() ? "The clipboard is empty." : "No clip has that text.");
    }

    private void copy(Clip clip) {
        try {
            String text = clip.text;
            String html = null;
            try (Cursor cursor = getContentResolver().query(clips(), new String[] {"text", "html_text"},
                    "_id = ?", new String[] {Long.toString(clip.id)}, null)) {
                if (cursor != null && cursor.moveToFirst()) {
                    text = cursor.getString(0);
                    html = cursor.getString(1);
                }
            }
            ClipboardManager clipboard = (ClipboardManager) getSystemService(CLIPBOARD_SERVICE);
            clipboard.setPrimaryClip(TextUtils.isEmpty(html) ? ClipData.newPlainText("", text)
                    : ClipData.newHtmlText("", text, html));
            // Android 13 and newer shows its own "copied" note.
            if (Build.VERSION.SDK_INT < 33) Toast.makeText(this, "Copied", Toast.LENGTH_SHORT).show();
            finish();
        } catch (Throwable error) {
            LokiLog.error(null, "Gboard clipboard search could not copy", error);
            Toast.makeText(this, "Could not copy this clip", Toast.LENGTH_SHORT).show();
        }
    }

    private final class Rows extends BaseAdapter {
        @Override
        public int getCount() {
            return shown.size();
        }

        @Override
        public Object getItem(int position) {
            return shown.get(position);
        }

        @Override
        public long getItemId(int position) {
            return shown.get(position).id;
        }

        @Override
        public View getView(int position, View old, ViewGroup parent) {
            LinearLayout row = (LinearLayout) old;
            if (row == null) {
                row = new LinearLayout(look);
                row.setOrientation(LinearLayout.VERTICAL);
                row.setPadding(dp(row.getContext(), 20), dp(row.getContext(), 12), dp(row.getContext(), 20), dp(row.getContext(), 12));
                TextView text = new TextView(row.getContext());
                text.setTextSize(16);
                text.setTextColor(ink);
                text.setMaxLines(3);
                text.setEllipsize(TextUtils.TruncateAt.END);
                row.addView(text);
                TextView when = new TextView(row.getContext());
                when.setTextSize(12);
                when.setTextColor(muted);
                when.setPadding(0, dp(row.getContext(), 3), 0, 0);
                row.addView(when);
            }
            Clip clip = shown.get(position);
            ((TextView) row.getChildAt(0)).setText(preview(clip));
            long now = System.currentTimeMillis();
            CharSequence time = now - clip.time < DateUtils.MINUTE_IN_MILLIS ? "Just now"
                    : DateUtils.getRelativeTimeSpanString(clip.time, now, DateUtils.MINUTE_IN_MILLIS);
            ((TextView) row.getChildAt(1)).setText(clip.pinned ? "Pinned \u00b7 " + time : time);
            return row;
        }
    }

    /** The clip around the first word found, with every word found marked. */
    private CharSequence preview(Clip clip) {
        int first = -1;
        for (String word : words) {
            int at = clip.lower.indexOf(word);
            if (at >= 0 && (first < 0 || at < first)) first = at;
        }
        int start = first > 80 ? first - 30 : 0;
        // Upper and lower case can differ in length in a few languages.
        if (start > clip.text.length()) start = 0;
        String part = clip.text.substring(start, Math.min(clip.text.length(), start + 400)).trim();
        if (start > 0) part = "\u2026" + part;
        SpannableString marked = new SpannableString(part);
        String lower = part.toLowerCase(Locale.ROOT);
        if (lower.length() != part.length()) return marked;
        for (String word : words) {
            for (int at = lower.indexOf(word); at >= 0; at = lower.indexOf(word, at + word.length())) {
                marked.setSpan(new StyleSpan(Typeface.BOLD), at, at + word.length(), Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
                marked.setSpan(new ForegroundColorSpan(accent), at, at + word.length(), Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
            }
        }
        return marked;
    }

    private int themed(int attribute, int fallback) {
        TypedArray values = look.obtainStyledAttributes(new int[] {attribute});
        try {
            return values.getColor(0, fallback);
        } catch (RuntimeException notAColor) {
            return fallback;
        } finally {
            values.recycle();
        }
    }

    private static int dp(Context context, int value) {
        return Math.round(value * context.getResources().getDisplayMetrics().density);
    }

    // endregion
}
