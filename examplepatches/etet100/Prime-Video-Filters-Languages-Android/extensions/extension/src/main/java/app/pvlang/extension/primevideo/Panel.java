package app.pvlang.extension.primevideo;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Application;
import android.app.Dialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.util.Log;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.io.Serializable;
import java.lang.ref.WeakReference;
import java.util.List;
import java.util.Locale;

/**
 * UI of the mod inside Prime Video, built from plain Android views (the extension has no resources):
 * <ul>
 *   <li>a small draggable round button on the main screen (MainActivity) – opens the panel,</li>
 *   <li>the panel: language, filters, the "To watch" list, "Hidden by you" with "Manage", options, legend, backup,</li>
 *   <li>the "Hidden by you" dialog with search.</li>
 * </ul>
 * Installed from Application.onCreate via ActivityLifecycleCallbacks – no extra bytecode hooks.
 */
final class Panel {

    private static final String TAG = "PVLang";
    private static final String MAIN_ACTIVITY = "com.amazon.avod.app.MainActivity";
    private static final String FAB_TAG = "pvlang_fab";

    private static final int BG = 0xF21B2733;
    private static final int BORDER = 0xFF1A98FF;
    private static final int TEXT = 0xFFE6EDF3;
    private static final int TEXT_DIM = 0xFF8B98A5;
    private static final int DIVIDER = 0xFF2F3D4A;
    private static final int ROW_BG = 0xFF24313E;
    private static final int ACCENT = 0xFF1A98FF;

    /** Languages offered in the panel (ISO 639-1); names come from Locale, not from hard-coded strings. */
    private static final String[] LANGUAGES = {
            "pl", "en", "de", "fr", "es", "it", "pt", "nl", "sv", "da", "nb", "fi", "cs", "sk", "hu", "ro",
            "uk", "ru", "tr", "el", "ja", "ko", "zh", "hi", "ar",
    };

    private static volatile boolean installed;
    private static WeakReference<Runnable> panelRefresh = new WeakReference<>(null);
    private static WeakReference<Runnable> hiddenRefresh = new WeakReference<>(null);
    private static WeakReference<View> fab = new WeakReference<>(null);

    private Panel() {
    }

    // region Install / floating button

    static void install(Context context) {
        if (installed || !(context instanceof Application)) return;
        installed = true;
        ((Application) context).registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
            @Override
            public void onActivityResumed(Activity activity) {
                try {
                    if (MAIN_ACTIVITY.equals(activity.getClass().getName())) attachFab(activity);
                } catch (Throwable t) {
                    Log.e(TAG, "attachFab", t);
                }
            }

            @Override
            public void onActivityCreated(Activity activity, Bundle bundle) {
            }

            @Override
            public void onActivityStarted(Activity activity) {
            }

            @Override
            public void onActivityPaused(Activity activity) {
            }

            @Override
            public void onActivityStopped(Activity activity) {
            }

            @Override
            public void onActivitySaveInstanceState(Activity activity, Bundle bundle) {
            }

            @Override
            public void onActivityDestroyed(Activity activity) {
            }
        });
    }

    private static void attachFab(final Activity activity) {
        final ViewGroup content = activity.findViewById(android.R.id.content);
        if (content == null || content.findViewWithTag(FAB_TAG) != null) return;

        final FabView button = new FabView(activity);
        button.setTag(FAB_TAG);
        final int size = dp(activity, 44);
        final FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(size, size, Gravity.TOP | Gravity.END);
        params.rightMargin = dp(activity, 8);
        button.setLayoutParams(params);
        button.setElevation(dp(activity, 6));
        content.addView(button);
        fab = new WeakReference<>(button);

        // Position: fraction of the parent height, saved after dragging.
        content.post(() -> {
            int h = content.getHeight();
            if (h <= 0) return;
            params.topMargin = clamp((int) (Settings.fabY(0.72f) * h), dp(activity, 24), h - size - dp(activity, 8));
            button.setLayoutParams(params);
        });

        final int slop = ViewConfiguration.get(activity).getScaledTouchSlop();
        button.setOnTouchListener(new View.OnTouchListener() {
            float downRawY;
            int startTop;
            boolean dragging;

            @Override
            public boolean onTouch(View v, MotionEvent e) {
                switch (e.getActionMasked()) {
                    case MotionEvent.ACTION_DOWN:
                        downRawY = e.getRawY();
                        startTop = params.topMargin;
                        dragging = false;
                        return true;
                    case MotionEvent.ACTION_MOVE:
                        float dy = e.getRawY() - downRawY;
                        if (!dragging && Math.abs(dy) > slop) dragging = true;
                        if (dragging) {
                            int h = content.getHeight();
                            params.topMargin = clamp(startTop + (int) dy, dp(activity, 24), h - size - dp(activity, 8));
                            v.setLayoutParams(params);
                        }
                        return true;
                    case MotionEvent.ACTION_UP:
                        if (dragging) {
                            int h = content.getHeight();
                            if (h > 0) Settings.setFabY(params.topMargin / (float) h);
                        } else {
                            showPanel(activity);
                        }
                        return true;
                    default:
                        return true;
                }
            }
        });
    }

    /** Round button: bookmark icon and the number of titles on the "To watch" list. */
    private static final class FabView extends View {
        private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint text = new Paint(Paint.ANTI_ALIAS_FLAG);

        FabView(Context context) {
            super(context);
            text.setTypeface(Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD));
            text.setTextAlign(Paint.Align.CENTER);
            setContentDescription("Prime Video Filters & Languages");
        }

        @Override
        protected void onDraw(Canvas c) {
            float w = getWidth();
            float h = getHeight();
            float r = Math.min(w, h) / 2f;
            fill.setStyle(Paint.Style.FILL);
            fill.setColor(0xE61B2733);
            c.drawCircle(w / 2f, h / 2f, r - 1, fill);
            fill.setStyle(Paint.Style.STROKE);
            fill.setStrokeWidth(Math.max(2f, r * 0.08f));
            fill.setColor(BORDER);
            c.drawCircle(w / 2f, h / 2f, r - fill.getStrokeWidth(), fill);

            float s = r * 1.1f;
            TileIcons.Painter.bookmark(c, w / 2f - s / 2f, h / 2f - s / 2f, s, TEXT, UserLists.size(UserLists.WATCH) > 0);

            int count = UserLists.size(UserLists.WATCH);
            if (count > 0) {
                float br = r * 0.42f;
                float cx = w - br;
                float cy = br;
                fill.setStyle(Paint.Style.FILL);
                fill.setColor(ACCENT);
                c.drawCircle(cx, cy, br, fill);
                text.setColor(Color.WHITE);
                text.setTextSize(br * 1.2f);
                Paint.FontMetrics fm = text.getFontMetrics();
                c.drawText(count > 99 ? "99" : String.valueOf(count), cx, cy - (fm.ascent + fm.descent) / 2f, text);
            }
        }
    }

    // endregion

    /** Lists changed (tile button, menu, panel) – refresh open dialogs and the button badge. */
    static void onListsChanged() {
        new Handler(Looper.getMainLooper()).post(() -> {
            try {
                Runnable panel = panelRefresh.get();
                if (panel != null) panel.run();
                Runnable hidden = hiddenRefresh.get();
                if (hidden != null) hidden.run();
                View button = fab.get();
                if (button != null) button.invalidate();
            } catch (Throwable t) {
                Log.e(TAG, "onListsChanged", t);
            }
        });
    }

    // region Panel

    static void showPanel(final Activity activity) {
        try {
            final Dialog dialog = newDialog(activity);
            final Context ctx = dialog.getContext();

            LinearLayout root = column(ctx);
            int pad = dp(ctx, 16);
            root.setPadding(pad, dp(ctx, 12), pad, pad);

            // Header
            LinearLayout header = row(ctx);
            TextView title = text(ctx, "Prime Video Filters & Languages", 16, TEXT, true);
            header.addView(title, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
            header.addView(closeButton(ctx, dialog));
            root.addView(header);
            root.addView(text(ctx, LanguageBadges.MOD_NAME + " " + LanguageBadges.PATCH_VERSION, 11, TEXT_DIM, false));

            // Language
            final TextView language = text(ctx, "", 14, TEXT, false);
            language.setBackground(roundRect(ctx, ROW_BG, 0, 6));
            language.setPadding(dp(ctx, 12), dp(ctx, 10), dp(ctx, 12), dp(ctx, 10));
            LinearLayout.LayoutParams lp = matchWrap();
            lp.topMargin = dp(ctx, 10);
            root.addView(language, lp);

            // Filters
            final CheckBox onlyIncluded = checkBox(ctx, "Included in my plan only", Settings.ONLY_INCLUDED);
            final CheckBox onlyAudio = checkBox(ctx, "", Settings.ONLY_AUDIO);
            final CheckBox onlySubtitles = checkBox(ctx, "", Settings.ONLY_SUBTITLES);
            root.addView(onlyIncluded);
            root.addView(onlyAudio);
            root.addView(onlySubtitles);

            final Runnable updateLanguageLabels = () -> {
                String code = LanguageBadges.targetLanguage();
                String upper = code.toUpperCase(Locale.ROOT);
                boolean device = Settings.languageOverride().isEmpty();
                language.setText("Language: " + languageName(code) + (device ? " (device)" : "") + "  ▾");
                onlyAudio.setText("With " + upper + " audio only");
                onlySubtitles.setText("With " + upper + " subtitles only");
            };
            updateLanguageLabels.run();
            language.setOnClickListener(v -> chooseLanguage(activity, updateLanguageLabels));

            root.addView(divider(ctx));

            // To watch
            final TextView watchHeader = text(ctx, "", 14, TEXT, true);
            root.addView(watchHeader);
            final LinearLayout watchList = column(ctx);
            root.addView(watchList);

            root.addView(divider(ctx));

            // Hidden by you
            LinearLayout hiddenRow = row(ctx);
            final TextView hiddenCount = text(ctx, "", 14, TEXT, false);
            hiddenRow.addView(hiddenCount, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
            hiddenRow.addView(button(ctx, "Manage", v -> showHidden(activity)));
            root.addView(hiddenRow);

            root.addView(divider(ctx));

            // Options
            root.addView(checkBox(ctx, "Dim instead of hiding (filters)", Settings.DIM_INSTEAD_OF_HIDE));
            root.addView(checkBox(ctx, "Buttons on tiles (to watch / hide)", Settings.TILE_BUTTONS));
            root.addView(text(ctx, "Titles you hide are always removed from carousels and search results "
                    + "(after the list reloads). Filters dim tiles; with dimming off they also remove titles "
                    + "whose data is already known.", 11, TEXT_DIM, false));

            // Legend
            root.addView(divider(ctx));
            root.addView(new LegendView(ctx), new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, dp(ctx, 3 * 28)));

            // Backup
            root.addView(divider(ctx));
            LinearLayout backup = row(ctx);
            backup.addView(text(ctx, "Backup", 14, TEXT, false),
                    new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
            backup.addView(button(ctx, "Copy", v -> exportLists(activity)));
            View gap = new View(ctx);
            backup.addView(gap, new LinearLayout.LayoutParams(dp(ctx, 8), 1));
            backup.addView(button(ctx, "Paste", v -> importLists(activity)));
            root.addView(backup);

            final Runnable refresh = () -> {
                List<UserLists.Entry> watch = UserLists.entries(UserLists.WATCH);
                watchHeader.setText("To watch (" + watch.size() + ")");
                watchList.removeAllViews();
                if (watch.isEmpty()) {
                    watchList.addView(text(ctx, "Empty – use the bookmark on a tile or long-press a tile.",
                            12, TEXT_DIM, false));
                }
                for (UserLists.Entry entry : watch) {
                    watchList.addView(entryRow(ctx, entry, () -> {
                        dialog.dismiss();
                        openDetail(activity, entry.id);
                    }, () -> UserLists.remove(UserLists.WATCH, entry.id)));
                }
                hiddenCount.setText("Hidden by you: " + UserLists.size(UserLists.HIDDEN));
            };
            refresh.run();
            panelRefresh = new WeakReference<>(refresh);
            dialog.setOnDismissListener(d -> {
                if (panelRefresh.get() == refresh) panelRefresh = new WeakReference<>(null);
            });

            ScrollView scroll = new ScrollView(ctx);
            scroll.addView(root);
            showDialog(dialog, scroll, activity);
        } catch (Throwable t) {
            Log.e(TAG, "showPanel", t);
            UserLists.toast("PVLang: cannot open the panel (" + t + ")");
        }
    }

    private static void chooseLanguage(Activity activity, Runnable onChanged) {
        final String[] codes = new String[LANGUAGES.length + 1];
        final String[] names = new String[codes.length];
        String device = Locale.getDefault().getLanguage();
        codes[0] = "";
        names[0] = "Device language (" + languageName(device) + ")";
        for (int i = 0; i < LANGUAGES.length; i++) {
            codes[i + 1] = LANGUAGES[i];
            names[i + 1] = languageName(LANGUAGES[i]);
        }
        int checked = 0;
        String current = Settings.languageOverride();
        for (int i = 0; i < codes.length; i++) {
            if (codes[i].equals(current)) checked = i;
        }
        new AlertDialog.Builder(activity, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setTitle("Language")
                .setSingleChoiceItems(names, checked, (d, which) -> {
                    d.dismiss();
                    String previous = LanguageBadges.targetLanguage();
                    Settings.setLanguage(codes[which]);
                    if (!previous.equals(LanguageBadges.targetLanguage())) LanguageBadges.onLanguageChanged();
                    onChanged.run();
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    private static String languageName(String code) {
        Locale locale = new Locale(code);
        String name = locale.getDisplayLanguage(locale);
        if (name == null || name.isEmpty() || name.equalsIgnoreCase(code)) return code.toUpperCase(Locale.ROOT);
        return name.substring(0, 1).toUpperCase(locale) + name.substring(1);
    }

    // endregion

    // region Hidden by you

    static void showHidden(final Activity activity) {
        try {
            final Dialog dialog = newDialog(activity);
            final Context ctx = dialog.getContext();

            LinearLayout root = column(ctx);
            int pad = dp(ctx, 16);
            root.setPadding(pad, dp(ctx, 12), pad, pad);

            LinearLayout header = row(ctx);
            final TextView title = text(ctx, "", 16, TEXT, true);
            header.addView(title, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
            header.addView(closeButton(ctx, dialog));
            root.addView(header);

            final EditText search = new EditText(ctx);
            search.setHint("Search");
            search.setSingleLine(true);
            search.setTextColor(TEXT);
            search.setHintTextColor(TEXT_DIM);
            search.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
            search.setBackground(roundRect(ctx, ROW_BG, TEXT_DIM, 6));
            search.setPadding(dp(ctx, 10), dp(ctx, 8), dp(ctx, 10), dp(ctx, 8));
            LinearLayout.LayoutParams lp = matchWrap();
            lp.topMargin = dp(ctx, 8);
            lp.bottomMargin = dp(ctx, 8);
            root.addView(search, lp);

            final LinearLayout list = column(ctx);
            ScrollView scroll = new ScrollView(ctx);
            scroll.addView(list);
            root.addView(scroll, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1));

            final Runnable refresh = () -> {
                List<UserLists.Entry> hidden = UserLists.entries(UserLists.HIDDEN);
                title.setText("Hidden by you (" + hidden.size() + ")");
                String query = search.getText().toString().trim().toLowerCase(Locale.ROOT);
                list.removeAllViews();
                int shown = 0;
                for (UserLists.Entry entry : hidden) {
                    if (!query.isEmpty() && !entry.label().toLowerCase(Locale.ROOT).contains(query)) continue;
                    shown++;
                    list.addView(entryRow(ctx, entry, () -> {
                        dialog.dismiss();
                        openDetail(activity, entry.id);
                    }, () -> UserLists.remove(UserLists.HIDDEN, entry.id)));
                }
                if (shown == 0) {
                    list.addView(text(ctx, hidden.isEmpty() ? "Nothing hidden." : "No matches.", 12, TEXT_DIM, false));
                }
            };
            search.addTextChangedListener(new TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                }

                @Override
                public void onTextChanged(CharSequence s, int start, int before, int count) {
                }

                @Override
                public void afterTextChanged(Editable s) {
                    refresh.run();
                }
            });
            refresh.run();
            hiddenRefresh = new WeakReference<>(refresh);
            dialog.setOnDismissListener(d -> {
                if (hiddenRefresh.get() == refresh) hiddenRefresh = new WeakReference<>(null);
            });

            showDialog(dialog, root, activity);
            Window window = dialog.getWindow();
            if (window != null) {
                // fixed height so the list scrolls inside while the search field stays on top
                int height = (int) (activity.getResources().getDisplayMetrics().heightPixels * 0.75f);
                window.setLayout(window.getAttributes().width, height);
            }
        } catch (Throwable t) {
            Log.e(TAG, "showHidden", t);
            UserLists.toast("PVLang: cannot open the list (" + t + ")");
        }
    }

    // endregion

    // region Actions

    /**
     * Opens the detail page like the app does (PlayerActivity -> SingleActivityApplicationLauncher with
     * ComposableScreen.DETAIL and the "asin" extra); falls back to a plain intent with the same extras.
     */
    @SuppressWarnings({"unchecked", "rawtypes"})
    static void openDetail(Activity activity, String id) {
        try {
            Class screenClass = Class.forName("com.amazon.avod.client.activity.launcher.ComposableScreen");
            Object detail = Enum.valueOf(screenClass, "DETAIL");
            Object builder = Class.forName("com.amazon.avod.client.activity.launcher.SingleActivityApplicationLauncher$Builder")
                    .getConstructor(screenClass).newInstance(detail);
            Reflect.call(builder, "addIntentExtraIfValuePresent", "asin", (Serializable) id);
            Object launcher = Reflect.call(builder, "build");
            Reflect.call(launcher, "launch", activity);
            return;
        } catch (Throwable t) {
            Log.w(TAG, "openDetail via launcher failed: " + t);
        }
        try {
            Intent intent = new Intent();
            intent.setClassName(activity, MAIN_ACTIVITY);
            intent.putExtra("startScreen", "detail");
            intent.putExtra("asin", id);
            activity.startActivity(intent);
        } catch (Throwable t) {
            Log.e(TAG, "openDetail", t);
            UserLists.toast("PVLang: cannot open the title");
        }
    }

    private static void exportLists(Activity activity) {
        try {
            ClipboardManager clipboard = (ClipboardManager) activity.getSystemService(Context.CLIPBOARD_SERVICE);
            clipboard.setPrimaryClip(ClipData.newPlainText("PVLang lists", UserLists.exportJson()));
            UserLists.toast("Lists copied to the clipboard");
        } catch (Throwable t) {
            Log.e(TAG, "export", t);
            UserLists.toast("Export failed: " + t.getMessage());
        }
    }

    private static void importLists(Activity activity) {
        try {
            ClipboardManager clipboard = (ClipboardManager) activity.getSystemService(Context.CLIPBOARD_SERVICE);
            ClipData clip = clipboard.getPrimaryClip();
            CharSequence text = clip == null || clip.getItemCount() == 0 ? null : clip.getItemAt(0).coerceToText(activity);
            if (TextUtils.isEmpty(text)) {
                UserLists.toast("The clipboard is empty");
                return;
            }
            int added = UserLists.importJson(text.toString());
            UserLists.toast("Imported " + added + " titles");
        } catch (Throwable t) {
            Log.e(TAG, "import", t);
            UserLists.toast("Import failed: not a PVLang lists backup");
        }
    }

    // endregion

    // region Views

    private static Dialog newDialog(Activity activity) {
        Dialog dialog = new Dialog(activity, android.R.style.Theme_DeviceDefault_Dialog_NoActionBar);
        dialog.setCanceledOnTouchOutside(true);
        return dialog;
    }

    private static void showDialog(Dialog dialog, View content, Activity activity) {
        dialog.setContentView(content);
        Window window = dialog.getWindow();
        if (window != null) {
            window.setBackgroundDrawable(roundRect(activity, BG, BORDER, 12));
            int width = activity.getResources().getDisplayMetrics().widthPixels;
            window.setLayout(Math.min((int) (width * 0.92f), dp(activity, 480)), ViewGroup.LayoutParams.WRAP_CONTENT);
        }
        dialog.show();
    }

    private static View entryRow(Context ctx, UserLists.Entry entry, Runnable open, Runnable remove) {
        LinearLayout row = row(ctx);
        row.setPadding(0, dp(ctx, 4), 0, dp(ctx, 4));
        TextView label = text(ctx, entry.label(), 14, TEXT, false);
        label.setSingleLine(true);
        label.setEllipsize(TextUtils.TruncateAt.END);
        label.setPadding(0, dp(ctx, 6), dp(ctx, 8), dp(ctx, 6));
        label.setOnClickListener(v -> open.run());
        row.addView(label, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        TextView x = text(ctx, "✕", 14, TEXT, false);
        x.setGravity(Gravity.CENTER);
        x.setBackground(roundRect(ctx, ROW_BG, DIVIDER, 4));
        x.setOnClickListener(v -> remove.run());
        x.setContentDescription("Remove");
        row.addView(x, new LinearLayout.LayoutParams(dp(ctx, 32), dp(ctx, 32)));
        return row;
    }

    private static CheckBox checkBox(Context ctx, String label, final String key) {
        CheckBox box = new CheckBox(ctx);
        box.setText(label);
        box.setTextColor(TEXT);
        box.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        box.setButtonTintList(ColorStateList.valueOf(ACCENT));
        box.setChecked(Settings.get(key));
        box.setOnCheckedChangeListener((b, checked) -> Settings.set(key, checked));
        return box;
    }

    private static TextView button(Context ctx, String label, View.OnClickListener listener) {
        TextView button = text(ctx, label, 13, TEXT, false);
        button.setBackground(roundRect(ctx, ROW_BG, DIVIDER, 6));
        button.setPadding(dp(ctx, 12), dp(ctx, 6), dp(ctx, 12), dp(ctx, 6));
        button.setOnClickListener(listener);
        return button;
    }

    private static TextView closeButton(Context ctx, final Dialog dialog) {
        TextView close = text(ctx, "✕", 16, TEXT, false);
        close.setGravity(Gravity.CENTER);
        close.setBackground(roundRect(ctx, ROW_BG, DIVIDER, 6));
        close.setContentDescription("Close");
        close.setOnClickListener(v -> dialog.dismiss());
        close.setLayoutParams(new LinearLayout.LayoutParams(dp(ctx, 32), dp(ctx, 32)));
        return close;
    }

    private static TextView text(Context ctx, String value, int sp, int color, boolean bold) {
        TextView view = new TextView(ctx);
        view.setText(value);
        view.setTextColor(color);
        view.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
        if (bold) view.setTypeface(Typeface.DEFAULT_BOLD);
        return view;
    }

    private static View divider(Context ctx) {
        View line = new View(ctx);
        line.setBackground(new ColorDrawable(DIVIDER));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(ctx, 1));
        lp.topMargin = dp(ctx, 10);
        lp.bottomMargin = dp(ctx, 10);
        line.setLayoutParams(lp);
        return line;
    }

    private static LinearLayout column(Context ctx) {
        LinearLayout layout = new LinearLayout(ctx);
        layout.setOrientation(LinearLayout.VERTICAL);
        return layout;
    }

    private static LinearLayout row(Context ctx) {
        LinearLayout layout = new LinearLayout(ctx);
        layout.setOrientation(LinearLayout.HORIZONTAL);
        layout.setGravity(Gravity.CENTER_VERTICAL);
        return layout;
    }

    private static LinearLayout.LayoutParams matchWrap() {
        return new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
    }

    private static GradientDrawable roundRect(Context ctx, int fill, int stroke, int radiusDp) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(fill);
        drawable.setCornerRadius(dp(ctx, radiusDp));
        if (stroke != 0) drawable.setStroke(dp(ctx, 1), stroke);
        return drawable;
    }

    static int dp(Context ctx, float dp) {
        return Math.round(dp * ctx.getResources().getDisplayMetrics().density);
    }

    private static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(Math.max(min, max), value));
    }

    /** Legend: the tile icons with a short description, two columns. */
    private static final class LegendView extends View {
        private final Paint label = new Paint(Paint.ANTI_ALIAS_FLAG);

        LegendView(Context context) {
            super(context);
            label.setColor(TEXT_DIM);
        }

        @Override
        protected void onDraw(Canvas c) {
            float d = getResources().getDisplayMetrics().density;
            float chip = 20 * d;
            float rowH = 28 * d;
            float colW = getWidth() / 2f;
            label.setTextSize(12 * getResources().getDisplayMetrics().scaledDensity);
            String lang = LanguageBadges.targetLanguage().toUpperCase(Locale.ROOT);
            String[] texts = {"Included", "Paid extra", lang + " audio", lang + " subtitles", "To watch", "Hide"};
            for (int i = 0; i < texts.length; i++) {
                float x = (i % 2) * colW;
                float y = (i / 2) * rowH + (rowH - chip) / 2f;
                switch (i) {
                    case 0:
                        TileIcons.Painter.chip(c, x, y, chip, TileIcons.Painter.ON_COLOR);
                        TileIcons.Painter.lock(c, x, y, chip, TileIcons.Painter.ON_ICON, true);
                        break;
                    case 1:
                        TileIcons.Painter.chip(c, x, y, chip, TileIcons.Painter.PAID_COLOR);
                        TileIcons.Painter.lock(c, x, y, chip, TileIcons.Painter.ON_ICON, false);
                        break;
                    case 2:
                        TileIcons.Painter.chip(c, x, y, chip, TileIcons.Painter.ON_COLOR);
                        TileIcons.Painter.speaker(c, x, y, chip, TileIcons.Painter.ON_ICON);
                        break;
                    case 3:
                        TileIcons.Painter.chip(c, x, y, chip, TileIcons.Painter.ON_COLOR);
                        TileIcons.Painter.cc(c, x, y, chip, TileIcons.Painter.ON_ICON);
                        break;
                    case 4:
                        TileIcons.Painter.chip(c, x, y, chip, TileIcons.Painter.WATCH_COLOR);
                        TileIcons.Painter.bookmark(c, x, y, chip, TileIcons.Painter.ON_ICON, true);
                        break;
                    default:
                        TileIcons.Painter.chip(c, x, y, chip, TileIcons.Painter.HIDDEN_COLOR);
                        TileIcons.Painter.eyeSlash(c, x, y, chip, TileIcons.Painter.ON_ICON);
                        break;
                }
                Paint.FontMetrics fm = label.getFontMetrics();
                c.drawText(texts[i], x + chip + 8 * d, y + chip / 2f - (fm.ascent + fm.descent) / 2f, label);
            }
        }
    }

    // endregion
}
