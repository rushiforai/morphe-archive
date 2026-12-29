import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.text.TextUtils;
import android.util.SparseArray;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import app.vibegram.extension.settings.VibeGramLog;
import app.vibegram.extension.settings.VibeGramStrings;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Native Telegram-styled screen (extends UniversalFragment Ls4c -> org.telegram.ui.ActionBar.e)
 * rendering previous versions of a single edited message as chat-style message bubbles:
 * - Standard Telegram ActionBar, Back button, swipe-back gesture, and Light/Dark/AMOLED theme.
 * - Centered date pills + rounded message bubbles with version label and corner timestamp.
 * - Shows only previous versions (the current version stays visible in the chat).
 * - Tapping any bubble copies its text to the clipboard.
 */
public final class VibeGramEditHistoryScreen extends s4c {
    private static final int PURE_BLACK = 0xFF000000;
    private static final int AMOLED_BUBBLE = 0xFF141416;
    private static final int AMOLED_PILL = 0xB818181B;

    private final long channelId;
    private final int msgId;
    private Context screenContext;
    private LinearLayout bubbleContainer;
    private ScrollView scrollView;

    public VibeGramEditHistoryScreen(long channelId, int msgId) {
        super();
        this.channelId = channelId;
        this.msgId = msgId;
    }

    @Override
    public boolean useSimpleActionBar() {
        return true;
    }

    @Override
    public boolean isSupportEdgeToEdge() {
        return true;
    }

    @Override
    public z39 getListViewForSimpleGlass() {
        return this.a;
    }

    @Override
    public CharSequence a0() {
        VibeGramLocale.install();
        return VibeGramStrings.pick("История правок", "Edit history");
    }

    @Override
    public View createView(Context context) {
        this.screenContext = context != null ? context.getApplicationContext() : null;
        if (this.screenContext == null) {
            this.screenContext = context;
        }
        setHasOwnBackground(true);
        this.fragmentView = super.createView(context);

        if (this.fragmentView instanceof ViewGroup && context != null) {
            ViewGroup root = (ViewGroup) this.fragmentView;
            int topInset = resolveTopPadding(context);
            if (this.a != null) {
                ((View) (Object) this.a).setVisibility(View.GONE);
            }

            scrollView = new ScrollView(context);
            scrollView.setFillViewport(true);
            scrollView.setVerticalScrollBarEnabled(true);
            scrollView.setClipToPadding(false);

            bubbleContainer = new LinearLayout(context);
            bubbleContainer.setOrientation(LinearLayout.VERTICAL);
            int padH = dp(context, 12);
            int padBottom = dp(context, 28);
            bubbleContainer.setPadding(padH, topInset + dp(context, 10), padH, padBottom);

            scrollView.addView(
                    bubbleContainer,
                    new FrameLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.WRAP_CONTENT
                    )
            );
            root.addView(
                    scrollView,
                    new ViewGroup.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.MATCH_PARENT
                    )
            );
            populateBubbles(context);
        }
        return this.fragmentView;
    }

    @Override
    public void onResume() {
        super.onResume();
        Context ctx = getContext() != null ? getContext() : this.screenContext;
        if (ctx != null && bubbleContainer != null) {
            populateBubbles(ctx);
        }
    }

    @Override
    public void Z(ArrayList items, q4c adapter) {
        // Rendered via native chat-bubble layout inside createView/onResume.
    }

    @Override
    public void b0(h3c item, View view) {
        // Handled per-bubble.
    }

    @Override
    public boolean c0(h3c item, View view) {
        return false;
    }

    private void populateBubbles(final Context context) {
        if (bubbleContainer == null || scrollView == null) {
            return;
        }
        VibeGramLocale.install();
        bubbleContainer.removeAllViews();

        ThemeColors colors = resolveColors();
        scrollView.setBackgroundColor(colors.background);
        if (this.fragmentView != null) {
            this.fragmentView.setBackgroundColor(colors.background);
        }

        List<VibeGramEditHistoryStore.EditEntry> versions =
                VibeGramEditHistoryStore.getVersions(channelId, msgId);
        int previousCount = versions.size() > 1 ? versions.size() - 1 : 0;

        if (previousCount == 0) {
            TextView empty = new TextView(context);
            empty.setText(VibeGramStrings.pick(
                    "Предыдущие версии этого сообщения не найдены.",
                    "No previous versions saved for this message."
            ));
            empty.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
            empty.setTextColor(colors.secondaryText);
            empty.setGravity(Gravity.CENTER);
            empty.setPadding(dp(context, 16), dp(context, 48), dp(context, 16), dp(context, 16));
            bubbleContainer.addView(empty);
            return;
        }

        SimpleDateFormat dayFmt = new SimpleDateFormat("d MMMM", Locale.getDefault());
        SimpleDateFormat timeFmt = new SimpleDateFormat("HH:mm:ss", Locale.getDefault());
        String lastDay = null;

        for (int i = 0; i < previousCount; i++) {
            final VibeGramEditHistoryStore.EditEntry entry = versions.get(i);
            Date date = new Date(entry.editedAt);
            String day = dayFmt.format(date);
            if (!day.equals(lastDay)) {
                lastDay = day;
                bubbleContainer.addView(buildDatePill(context, day, colors));
            }

            String label = i == 0
                    ? VibeGramStrings.pick("Исходное", "Original")
                    : VibeGramStrings.pick("Правка #" + i, "Edit #" + i);
            String text = entry.text != null ? entry.text : "";
            String time = timeFmt.format(date);
            bubbleContainer.addView(buildBubble(context, label, text, time, colors));
        }

        TextView footer = new TextView(context);
        footer.setText(VibeGramStrings.pick(
                "Текущая версия отображается в чате.\nНажмите на сообщение, чтобы скопировать текст.",
                "The current version is shown in the chat.\nTap any message to copy its text."
        ));
        footer.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        footer.setTextColor(colors.secondaryText);
        footer.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams footerLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        footerLp.topMargin = dp(context, 14);
        bubbleContainer.addView(footer, footerLp);
    }

    private View buildDatePill(Context context, String dayText, ThemeColors colors) {
        LinearLayout wrap = new LinearLayout(context);
        wrap.setGravity(Gravity.CENTER_HORIZONTAL);
        LinearLayout.LayoutParams wrapLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        wrapLp.topMargin = dp(context, 8);
        wrapLp.bottomMargin = dp(context, 10);
        wrap.setLayoutParams(wrapLp);

        TextView pill = new TextView(context);
        pill.setText(dayText);
        pill.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        pill.setTypeface(Typeface.DEFAULT_BOLD);
        pill.setTextColor(colors.serviceText);
        pill.setPadding(dp(context, 12), dp(context, 4), dp(context, 12), dp(context, 4));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(colors.serviceBg);
        bg.setCornerRadius(dp(context, 14));
        pill.setBackground(bg);

        wrap.addView(pill);
        return wrap;
    }

    private View buildBubble(
            final Context context,
            String label,
            final String text,
            String time,
            ThemeColors colors
    ) {
        LinearLayout card = new LinearLayout(context);
        card.setOrientation(LinearLayout.VERTICAL);

        float r = dp(context, 16);
        float tail = dp(context, 4);
        GradientDrawable bubbleBg = new GradientDrawable();
        bubbleBg.setColor(colors.bubbleBg);
        bubbleBg.setCornerRadii(new float[] { r, r, r, r, r, r, tail, tail });
        if (colors.bubbleStroke != 0) {
            bubbleBg.setStroke(dp(context, 1), colors.bubbleStroke);
        }
        card.setBackground(bubbleBg);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            card.setElevation(colors.dark ? 0f : dp(context, 1));
        }
        card.setPadding(dp(context, 12), dp(context, 8), dp(context, 12), dp(context, 7));

        TextView labelView = new TextView(context);
        labelView.setText(label);
        labelView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        labelView.setTypeface(Typeface.DEFAULT_BOLD);
        labelView.setTextColor(colors.accentText);
        labelView.setSingleLine(true);
        labelView.setEllipsize(TextUtils.TruncateAt.END);
        card.addView(labelView);

        TextView bodyView = new TextView(context);
        bodyView.setText(text);
        bodyView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15.5f);
        bodyView.setTextColor(colors.primaryText);
        bodyView.setLineSpacing(dp(context, 2), 1.0f);
        LinearLayout.LayoutParams bodyLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        bodyLp.topMargin = dp(context, 2);
        card.addView(bodyView, bodyLp);

        TextView timeView = new TextView(context);
        timeView.setText(time);
        timeView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
        timeView.setTextColor(colors.timeText);
        timeView.setGravity(Gravity.END);
        LinearLayout.LayoutParams timeLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        timeLp.topMargin = dp(context, 3);
        card.addView(timeView, timeLp);

        card.setClickable(true);
        card.setFocusable(true);
        card.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                copyText(context, text);
            }
        });

        LinearLayout row = new LinearLayout(context);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.START);
        LinearLayout.LayoutParams rowLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        rowLp.bottomMargin = dp(context, 8);
        row.setLayoutParams(rowLp);

        LinearLayout.LayoutParams cardLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        cardLp.rightMargin = dp(context, 44);
        card.setMinimumWidth(dp(context, 128));
        row.addView(card, cardLp);
        return row;
    }

    private void copyText(Context ctx, String text) {
        if (ctx == null || text == null) {
            return;
        }
        try {
            ClipboardManager cm =
                    (ClipboardManager) ctx.getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm != null) {
                cm.setPrimaryClip(ClipData.newPlainText("VibeGram Edit History", text));
                Toast.makeText(
                        ctx,
                        VibeGramStrings.pick("Скопировано", "Copied"),
                        Toast.LENGTH_SHORT
                ).show();
            }
        } catch (Throwable t) {
            VibeGramLog.warn("edithistory.copyVersion", t);
        }
    }

    private int resolveTopPadding(Context context) {
        int barHeight = dp(context, 56);
        int statusBar = 0;
        try {
            int resId = context.getResources().getIdentifier("status_bar_height", "dimen", "android");
            if (resId > 0) {
                statusBar = context.getResources().getDimensionPixelSize(resId);
            }
        } catch (Throwable t) {
            VibeGramLog.warn("edithistory.statusBarHeight", t);
        }
        if (this.a != null) {
            int listTop = ((View) (Object) this.a).getPaddingTop();
            if (listTop > barHeight) {
                return listTop;
            }
        }
        return barHeight + statusBar;
    }

    private ThemeColors resolveColors() {
        boolean dark = false;
        try {
            gjb current = hjb.I;
            dark = current != null && current.o();
        } catch (Throwable t) {
            VibeGramLog.warn("edithistory.isDark", t);
        }

        boolean amoled = false;
        Context ctx = getContext() != null ? getContext() : this.screenContext;
        if (dark && ctx != null) {
            amoled = VibeGramSettingsStoreLookup.isAmoledEnabled(ctx);
        }

        Map<String, Integer> keys = loadColorKeys();
        int bg = amoled ? PURE_BLACK : colorOr(keys, "windowBackgroundGray", dark ? 0xFF0E1621 : 0xFFE5EAF0);
        int bubble = amoled ? AMOLED_BUBBLE : colorOr(keys, "chat_inBubble", dark ? 0xFF182533 : Color.WHITE);
        int primary = colorOr(keys, "windowBackgroundWhiteBlackText", dark ? Color.WHITE : 0xFF111111);
        int secondary = colorOr(keys, "windowBackgroundWhiteGrayText", dark ? 0xFF8E9AA7 : 0xFF6D7885);
        int time = colorOr(keys, "chat_inTimeText", secondary);
        int accent = colorOr(keys, "windowBackgroundWhiteBlueText", dark ? 0xFF64B5F6 : 0xFF1E88E5);
        int serviceBg = amoled ? AMOLED_PILL : colorOr(keys, "chat_serviceBackground", dark ? 0x99182533 : 0x80708499);
        int serviceText = colorOr(keys, "chat_serviceText", Color.WHITE);
        int stroke = amoled ? 0xFF26262A : (dark ? 0x18FFFFFF : 0x14000000);
        return new ThemeColors(dark, bg, bubble, primary, secondary, time, accent, serviceBg, serviceText, stroke);
    }

    private int colorOr(Map<String, Integer> keys, String name, int fallback) {
        try {
            Integer key = keys.get(name);
            if (key != null && key.intValue() >= 0) {
                int resolved = getThemedColor(key.intValue());
                if (resolved != 0) {
                    return resolved;
                }
            }
        } catch (Throwable t) {
            VibeGramLog.warn("edithistory.color", t);
        }
        return fallback;
    }

    private static Map<String, Integer> loadColorKeys() {
        Map<String, Integer> map = new HashMap<String, Integer>(16);
        try {
            SparseArray names = cve.a();
            if (names != null) {
                for (int i = 0; i < names.size(); i++) {
                    Object raw = names.valueAt(i);
                    if (raw instanceof String) {
                        map.put((String) raw, names.keyAt(i));
                    }
                }
            }
        } catch (Throwable t) {
            VibeGramLog.warn("edithistory.colorKeys", t);
        }
        return map;
    }

    private static int dp(Context context, float value) {
        return Math.round(TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP,
                value,
                context.getResources().getDisplayMetrics()
        ));
    }

    private static final class VibeGramSettingsStoreLookup {
        private static boolean isAmoledEnabled(Context ctx) {
            return app.vibegram.extension.settings.VibeGramSettingsStore.getBoolean(
                    ctx,
                    "amoled_theme",
                    true
            );
        }
    }

    private static final class ThemeColors {
        final boolean dark;
        final int background;
        final int bubbleBg;
        final int primaryText;
        final int secondaryText;
        final int timeText;
        final int accentText;
        final int serviceBg;
        final int serviceText;
        final int bubbleStroke;

        ThemeColors(
                boolean dark,
                int background,
                int bubbleBg,
                int primaryText,
                int secondaryText,
                int timeText,
                int accentText,
                int serviceBg,
                int serviceText,
                int bubbleStroke
        ) {
            this.dark = dark;
            this.background = background;
            this.bubbleBg = bubbleBg;
            this.primaryText = primaryText;
            this.secondaryText = secondaryText;
            this.timeText = timeText;
            this.accentText = accentText;
            this.serviceBg = serviceBg;
            this.serviceText = serviceText;
            this.bubbleStroke = bubbleStroke;
        }
    }
}
