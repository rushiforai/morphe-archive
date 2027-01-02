package org.classicbudget.patch;

import android.app.Activity;
import android.content.Context;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

/**
 * Shared building blocks of the Plus screens, so they read as one app: the YNAB title bar, cards with rows
 * ("title, subtitle, ›") instead of stacks of grey buttons, small group labels, label … value lines and
 * one filled main button. Only layout: every screen keeps its texts and actions.
 */
final class PlusUi {
    /** The title bar colour of the original app's screens. */
    static final int BAR = 0xFF12414F;

    private PlusUi() { }

    /**
     * A stable name of a control for the UI tests, reported as the view id resource name ("plus:id/plus-fab").
     * Screen readers do not speak it, unlike a content description, which must be human text.
     */
    static void id(View view, String id) {
        labelled(view, id, null);
    }

    /** The same, with the label above a field: a screen reader says it together with the field. */
    static void labelled(View view, String id, final View label) {
        final String name = "plus:id/" + id;
        view.setAccessibilityDelegate(new View.AccessibilityDelegate() {
            @Override public void onInitializeAccessibilityNodeInfo(View host, android.view.accessibility.AccessibilityNodeInfo info) {
                super.onInitializeAccessibilityNodeInfo(host, info);
                info.setViewIdResourceName(name);
                if (label != null) info.setLabeledBy(label);
            }
        });
    }

    /** The original's one-colour picture for the status bar. The app icon is a filled square there, and Android 8.0 cannot draw an adaptive one. */
    static int statusIcon(Context context) {
        int icon = context.getResources().getIdentifier("logo_notification", "drawable", context.getPackageName());
        return icon == 0 ? context.getApplicationInfo().icon : icon;
    }

    /** Decoration such as "›" or "▾": a screen reader skips it. */
    static void silent(View view) {
        view.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
    }

    /** After opening the part under a heading: brings it into view, for near the bottom it would open below the edge. */
    static void reveal(View heading, View part) {
        heading.post(() -> {
            if (part.getVisibility() != View.VISIBLE || part.getParent() != heading.getParent()) return;
            android.graphics.Rect area = new android.graphics.Rect();
            if (!heading.getLocalVisibleRect(area)) return;
            // Left and right stay: a wide table must not move sideways.
            area.top = 0;
            area.bottom = part.getBottom() - heading.getTop();
            heading.requestRectangleOnScreen(area);
        });
    }

    /** Whether the part under a heading is open, for a screen reader (the arrow is only a picture). */
    static void opened(View heading, boolean open) {
        if (android.os.Build.VERSION.SDK_INT >= 30) heading.setStateDescription(open
            ? PlusLang.tr("expanded", "rozwinięte") : PlusLang.tr("collapsed", "zwinięte"));
    }

    /** Room above and below an option whose text takes several lines: without it neighbours read as one text. */
    static void airy(android.widget.CompoundButton option) {
        option.setPadding(option.getPaddingLeft(), dp(option.getContext(), 5), option.getPaddingRight(), dp(option.getContext(), 5));
    }

    /** The same for the options of a dialog. */
    static void airy(android.app.AlertDialog dialog) {
        android.widget.ListView list = dialog.getListView();
        if (list == null) return;
        list.setDivider(new ColorDrawable(android.graphics.Color.TRANSPARENT));
        list.setDividerHeight(dp(dialog.getContext(), 8));
    }

    /** The numeric keyboard, but a comma is accepted too: Android's own number field drops it. */
    static void amount(EditText input) {
        input.setKeyListener(android.text.method.DigitsKeyListener.getInstance("0123456789,.- \u00a0\u202f"));
        input.setRawInputType(android.text.InputType.TYPE_CLASS_NUMBER | android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL
            | android.text.InputType.TYPE_NUMBER_FLAG_SIGNED);
    }

    /**
     * A window made to type in: the keyboard comes with it, and its ✓ does what the main button does.
     * For a dialog that is created and not shown yet.
     */
    static android.app.AlertDialog typing(android.app.AlertDialog dialog, EditText input) {
        dialog.getWindow().setSoftInputMode(android.view.WindowManager.LayoutParams.SOFT_INPUT_STATE_VISIBLE
            | android.view.WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
        input.requestFocus();
        // The window's own request is not always kept (the amount window on Android 16): ask again once it has the focus.
        input.getViewTreeObserver().addOnWindowFocusChangeListener(new android.view.ViewTreeObserver.OnWindowFocusChangeListener() {
            private boolean asked;
            @Override public void onWindowFocusChanged(boolean focused) {
                if (!focused || asked) return;
                asked = true;
                input.post(() -> {
                    if (input.isFocused()) ((android.view.inputmethod.InputMethodManager) input.getContext()
                        .getSystemService(Context.INPUT_METHOD_SERVICE)).showSoftInput(input, 0);
                });
            }
        });
        input.setImeOptions(android.view.inputmethod.EditorInfo.IME_ACTION_DONE);
        input.setOnEditorActionListener((v, action, event) -> {
            boolean enter = event != null && event.getKeyCode() == android.view.KeyEvent.KEYCODE_ENTER
                && event.getAction() == android.view.KeyEvent.ACTION_DOWN;
            if (action != android.view.inputmethod.EditorInfo.IME_ACTION_DONE && !enter) return false;
            // A held key repeats, and a window that is closing still gets keys: one confirmation is one click.
            if (event != null && event.getRepeatCount() > 0 || !dialog.isShowing()) return true;
            Button main = dialog.getButton(android.app.AlertDialog.BUTTON_POSITIVE);
            if (main != null && main.isEnabled()) main.performClick();
            return true;
        });
        return dialog;
    }

    /** The same for a window with this one field, which gets the margins of a window. */
    static android.app.AlertDialog typing(android.app.AlertDialog.Builder window, EditText input) {
        input.setSingleLine(true);
        LinearLayout box = new LinearLayout(window.getContext());
        int side = dp(window.getContext(), 20);
        box.setPadding(side, dp(window.getContext(), 4), side, 0);
        box.addView(input, new LinearLayout.LayoutParams(-1, -2));
        android.app.AlertDialog dialog = typing(window.setView(box).create(), input);
        dialog.show();
        return dialog;
    }

    /** A list of this height that gives way when the keyboard leaves less room, so that its end can still be scrolled into view. */
    static LinearLayout.LayoutParams shrinking(int height) {
        return new LinearLayout.LayoutParams(-1, height, 1f);
    }

    static int dp(Context context, int value) {
        return Math.round(value * context.getResources().getDisplayMetrics().density);
    }

    /** Page colour of the gray dark style; cards sit one step lighter (AddonTheme.cardSurface). */
    static final int GRAY_PAGE = 0xFF1E1E1E;

    /**
     * Teal bar with the app icon like the original screens (orange stays on the TEST edition), and one page
     * colour for every Plus screen: some get it from the Material theme (#303030), others from Android's
     * force dark (black), so the gray style sets it here. Black (OLED) keeps the black window.
     */
    static void bar(Activity activity) {
        try {
            android.app.ActionBar bar = activity.getActionBar();
            if (bar != null) {
                bar.setBackgroundDrawable(new ColorDrawable(BAR));
                android.content.pm.ApplicationInfo app = activity.getApplicationInfo();
                android.graphics.drawable.Drawable logo = activity.getDrawable(app.logo != 0 ? app.logo : app.icon);
                // The Material bar puts the title right against the icon; keep the gap the original screens have.
                if (logo != null) bar.setIcon(new android.graphics.drawable.InsetDrawable(logo, 0, 0, dp(activity, 8), 0));
                bar.setDisplayShowHomeEnabled(true);
            }
            if (AddonTheme.dark(activity) && !AddonTheme.black(activity))
                activity.getWindow().setBackgroundDrawable(new ColorDrawable(GRAY_PAGE));
        } catch (RuntimeException unexpected) {
            // Never break a screen for a colour.
        }
        PlusEdition.mark(activity);
    }

    static int secondary(Context context) {
        return AddonTheme.dark(context) ? 0xFFA6AEB2 : 0xFF6E7579;
    }

    private static int divider(Context context) {
        return AddonTheme.dark(context) ? 0xFF2E3336 : 0xFFECEFF1;
    }

    /** A rounded card; rows added with {@link #row} get a thin line between them. */
    static LinearLayout card(Context context) {
        LinearLayout card = new LinearLayout(context);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(AddonTheme.cardSurface(context));
        return card;
    }

    static LinearLayout.LayoutParams cardParams(Context context) {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, -2);
        params.bottomMargin = dp(context, 10);
        return params;
    }

    /** Small grey label above a group of cards ("Your profiles"). */
    static TextView groupLabel(Context context, String text) {
        TextView label = new TextView(context);
        label.setText(text.toUpperCase(java.util.Locale.getDefault()));
        label.setTextSize(12);
        label.setLetterSpacing(0.06f);
        label.setTextColor(secondary(context));
        label.setPadding(dp(context, 4), dp(context, 14), dp(context, 4), dp(context, 6));
        return label;
    }

    static void line(LinearLayout card) {
        if (card.getChildCount() == 0) return;
        View line = new View(card.getContext());
        line.setBackgroundColor(divider(card.getContext()));
        card.addView(line, new LinearLayout.LayoutParams(-1, Math.max(1, dp(card.getContext(), 1) / 2 + 1)));
    }

    /** "Title / subtitle ›" row, optionally with a small status pill; the content description stays the screen's own. */
    static LinearLayout row(LinearLayout card, String title, String subtitle, String pill, int pillKind, String description, Runnable action) {
        Context context = card.getContext();
        line(card);
        LinearLayout row = new LinearLayout(context);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setMinimumHeight(dp(context, 52));
        row.setPadding(dp(context, 14), dp(context, 10), dp(context, 10), dp(context, 10));
        LinearLayout texts = new LinearLayout(context);
        texts.setOrientation(LinearLayout.VERTICAL);
        TextView t = new TextView(context);
        t.setText(title);
        t.setTextSize(15.5f);
        t.setTextColor(AddonTheme.titleColor(context));
        texts.addView(t);
        if (subtitle != null && !subtitle.trim().isEmpty()) {
            TextView s = new TextView(context);
            s.setText(subtitle.trim());
            s.setTextSize(12.5f);
            s.setTextColor(secondary(context));
            texts.addView(s);
        }
        row.addView(texts, new LinearLayout.LayoutParams(0, -2, 1));
        if (pill != null && !pill.isEmpty()) row.addView(pill(context, pill, pillKind));
        if (action != null) {
            TextView chevron = new TextView(context);
            chevron.setText("›");
            silent(chevron);
            chevron.setTextSize(20);
            chevron.setTextColor(secondary(context));
            chevron.setPadding(dp(context, 8), 0, dp(context, 2), 0);
            row.addView(chevron);
            row.setClickable(true);
            row.setFocusable(true);
            android.util.TypedValue selectable = new android.util.TypedValue();
            if (context.getTheme().resolveAttribute(android.R.attr.selectableItemBackground, selectable, true)) {
                // Ripple over the row; the card's own surface stays behind it (foreground needs Android 6).
                if (android.os.Build.VERSION.SDK_INT >= 23) row.setForeground(context.getDrawable(selectable.resourceId));
                else row.setBackgroundResource(selectable.resourceId);
            }
            row.setOnClickListener(v -> action.run());
        }
        if (description != null) id(row, description);
        card.addView(row, new LinearLayout.LayoutParams(-1, -2));
        return row;
    }

    /** Text of a warning and of "all is well", readable on the light background too (contrast of at least 4.5). */
    static int warning(Context context) { return AddonTheme.dark(context) ? 0xFFE08A00 : 0xFF8A5A00; }
    static int good(Context context) { return AddonTheme.dark(context) ? 0xFF2E9E5B : 0xFF1E7A43; }

    static final int PILL_OK = 0, PILL_OFF = 1, PILL_WARN = 2;

    static TextView pill(Context context, String text, int kind) {
        boolean dark = AddonTheme.dark(context);
        TextView p = new TextView(context);
        p.setText(text);
        p.setTextSize(11.5f);
        p.setSingleLine(true);
        p.setPadding(dp(context, 8), dp(context, 2), dp(context, 8), dp(context, 2));
        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(dp(context, 10));
        int fill, color;
        if (kind == PILL_OK) { fill = dark ? 0xFF16403C : 0xFFE3F1EF; color = AddonTheme.actionColor(context); }
        else if (kind == PILL_WARN) { fill = dark ? 0xFF4A3410 : 0xFFFFF1DC; color = dark ? 0xFFFFC266 : 0xFFA35B00; }
        else { fill = dark ? 0xFF2E3336 : 0xFFEEEEEE; color = secondary(context); }
        bg.setColor(fill);
        p.setBackground(bg);
        p.setTextColor(color);
        return p;
    }

    /** "Label ........ value" line inside a card. */
    static LinearLayout keyValue(Context context, String label, CharSequence value) {
        LinearLayout r = new LinearLayout(context);
        r.setPadding(dp(context, 14), dp(context, 4), dp(context, 14), dp(context, 4));
        TextView k = new TextView(context);
        k.setText(label);
        k.setTextSize(13.5f);
        k.setTextColor(secondary(context));
        r.addView(k, new LinearLayout.LayoutParams(0, -2, 1));
        TextView v = new TextView(context);
        v.setText(value);
        v.setTextSize(14);
        v.setTextColor(AddonTheme.titleColor(context));
        v.setGravity(Gravity.END);
        v.setTextIsSelectable(true);
        LinearLayout.LayoutParams apart = new LinearLayout.LayoutParams(-2, -2);
        apart.setMarginStart(dp(context, 10));
        r.addView(v, apart);
        return r;
    }

    /** The magnifier as a line drawing in the text colour (the emoji has its own colours); a dot says a search is on. */
    static android.graphics.drawable.Drawable searchIcon(Context context, int color, boolean on) {
        final int size = dp(context, 22);
        final android.graphics.Paint paint = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
        paint.setColor(color);
        return new android.graphics.drawable.Drawable() {
            public int getIntrinsicWidth() { return size; }
            public int getIntrinsicHeight() { return size; }
            public void draw(android.graphics.Canvas canvas) {
                canvas.save();
                canvas.translate(getBounds().left, getBounds().top);
                canvas.scale(getBounds().width() / 24f, getBounds().height() / 24f);
                paint.setStyle(android.graphics.Paint.Style.STROKE);
                paint.setStrokeWidth(2f);
                canvas.drawCircle(10, 10, 6, paint);
                canvas.drawLine(14.5f, 14.5f, 20, 20, paint);
                paint.setStyle(android.graphics.Paint.Style.FILL);
                if (on) canvas.drawCircle(20, 5, 3, paint);
                canvas.restore();
            }
            public void setAlpha(int alpha) { paint.setAlpha(alpha); }
            public void setColorFilter(android.graphics.ColorFilter filter) { paint.setColorFilter(filter); }
            public int getOpacity() { return android.graphics.PixelFormat.TRANSLUCENT; }
        };
    }

    /** Card heading: bold title and a grey line below (no action). */
    static LinearLayout heading(Context context, String title, String subtitle) {
        LinearLayout box = new LinearLayout(context);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(context, 14), dp(context, 12), dp(context, 14), dp(context, 6));
        TextView t = new TextView(context);
        t.setText(title);
        t.setTextSize(16);
        t.setTypeface(Typeface.DEFAULT_BOLD);
        t.setTextColor(AddonTheme.titleColor(context));
        box.addView(t);
        if (subtitle != null && !subtitle.isEmpty()) {
            TextView s = new TextView(context);
            s.setText(subtitle);
            s.setTextSize(12.5f);
            s.setTextColor(secondary(context));
            box.addView(s);
        }
        return box;
    }

    /** Small grey text, for explanations inside a card or a page. */
    static TextView small(Context context, String text) {
        TextView t = new TextView(context);
        t.setText(text);
        t.setTextSize(12.5f);
        t.setTextColor(secondary(context));
        t.setPadding(dp(context, 14), dp(context, 4), dp(context, 14), dp(context, 8));
        return t;
    }

    interface Pick { void at(int index); }
    interface Day { void chosen(String iso); }

    /** One of a few views of the same screen: equal parts in one frame, the chosen one tinted. The same switch on every Plus screen. */
    static LinearLayout segments(Context context, String[] labels, String[] ids, int chosen, Pick pick) {
        LinearLayout tabs = new LinearLayout(context);
        tabs.setBackground(AddonTheme.cardSurface(context));
        tabs.setPadding(dp(context, 3), dp(context, 3), dp(context, 3), dp(context, 3));
        for (int i = 0; i < labels.length; i++) {
            final int index = i;
            TextView tab = new TextView(context);
            tab.setText(labels[i]);
            tab.setTextSize(14);
            tab.setGravity(Gravity.CENTER);
            tab.setMinHeight(dp(context, 42));
            tab.setPadding(dp(context, 4), dp(context, 4), dp(context, 4), dp(context, 4));
            segment(tab, i == chosen);
            id(tab, ids[i]);
            tab.setOnClickListener(v -> pick.at(index));
            tabs.addView(tab, new LinearLayout.LayoutParams(-2, -1, 1f)); // The longest label gets the most room.
        }
        return tabs;
    }

    static void segment(TextView tab, boolean chosen) {
        Context context = tab.getContext();
        tab.setSelected(chosen);
        tab.setTypeface(null, chosen ? Typeface.BOLD : Typeface.NORMAL);
        tab.setTextColor(chosen ? AddonTheme.actionColor(context) : secondary(context));
        GradientDrawable fill = new GradientDrawable();
        fill.setCornerRadius(dp(context, 10));
        fill.setColor(chosen ? AddonTheme.actionColor(context) & 0x00FFFFFF | 0x24000000 : 0);
        tab.setBackground(fill);
    }

    /** A date window with the calendar in the colours of the other windows; [iso] or today when it is not a date. [none]: a button for "no date" ("" is chosen then). */
    static void pickDate(Context context, String iso, String none, Day chosen) {
        java.util.Calendar c;
        try { c = ReportData.day(iso); } catch (Exception today) { c = java.util.Calendar.getInstance(); }
        android.app.DatePickerDialog dialog = new android.app.DatePickerDialog(context, PlusTheme.alertTheme(context),
            (picker, year, month, day) -> chosen.chosen(String.format(java.util.Locale.ROOT, "%04d-%02d-%02d", year, month + 1, day)),
            c.get(java.util.Calendar.YEAR), c.get(java.util.Calendar.MONTH), c.get(java.util.Calendar.DAY_OF_MONTH));
        if (none != null) dialog.setButton(android.content.DialogInterface.BUTTON_NEUTRAL, none, (d, w) -> chosen.chosen(""));
        PlusTheme.prepareDate(dialog.getWindow(), context);
        dialog.show();
    }

    /** Full-width button: filled for the main action, outlined for the others. */
    static Button button(Context context, String label, boolean main, Runnable action) {
        Button b = new Button(context, null, android.R.attr.borderlessButtonStyle);
        b.setAllCaps(false);
        b.setText(label);
        b.setTextSize(15);
        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(dp(context, 10));
        if (main) {
            bg.setColor(AddonTheme.dark(context) ? 0xFF2D6E7E : BAR);
            b.setTextColor(0xFFFFFFFF);
        } else {
            bg.setColor(0x00000000);
            bg.setStroke(dp(context, 1), AddonTheme.dark(context) ? 0xFF4F6B68 : 0xFFC9D6D4);
            b.setTextColor(AddonTheme.actionColor(context));
        }
        b.setBackground(bg);
        b.setOnClickListener(v -> action.run());
        return b;
    }

    /**
     * The Plus look for a button made elsewhere (a plain Android button looked grey and boxy next to Plus cards):
     * filled for the main action, outlined for the others, dimmed when disabled. Sizes and layout stay the caller's.
     */
    static Button style(Button b, boolean main) {
        Context c = b.getContext();
        boolean dark = AddonTheme.dark(c);
        int inset = dp(c, 4);
        GradientDrawable on = new GradientDrawable(), off = new GradientDrawable();
        on.setCornerRadius(dp(c, 10));
        off.setCornerRadius(dp(c, 10));
        if (main) {
            on.setColor(dark ? 0xFF2D6E7E : BAR);
            off.setColor(dark ? 0xFF33413F : 0xFFDCE3E2);
        } else {
            on.setColor(0x00000000);
            on.setStroke(dp(c, 1), dark ? 0xFF4F6B68 : 0xFFC9D6D4);
            off.setColor(0x00000000);
            off.setStroke(dp(c, 1), dark ? 0xFF3A4745 : 0xFFE3E8E7);
        }
        android.graphics.drawable.StateListDrawable states = new android.graphics.drawable.StateListDrawable();
        states.addState(new int[]{-android.R.attr.state_enabled}, new android.graphics.drawable.InsetDrawable(off, 0, inset, 0, inset));
        states.addState(new int[]{}, new android.graphics.drawable.InsetDrawable(on, 0, inset, 0, inset));
        b.setBackground(new android.graphics.drawable.RippleDrawable(
            android.content.res.ColorStateList.valueOf(dark ? 0x33FFFFFF : 0x22000000), states, null));
        b.setTextColor(new android.content.res.ColorStateList(new int[][]{{-android.R.attr.state_enabled}, {}},
            new int[]{secondary(c), main ? 0xFFFFFFFF : AddonTheme.actionColor(c)}));
        b.setAllCaps(false);
        b.setStateListAnimator(null);
        b.setPadding(dp(c, 16), dp(c, 12), dp(c, 16), dp(c, 12));
        return b;
    }

    /** "21 gru 2026" / "21 Dec 2026" from "2026-12-21"; anything else stays as it is. */
    static String day(String iso) {
        try {
            java.text.SimpleDateFormat parse = new java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.ROOT);
            parse.setLenient(false);
            return new java.text.SimpleDateFormat("d MMM yyyy", PlusLang.textLocale()).format(parse.parse(iso.substring(0, 10)));
        } catch (java.text.ParseException | RuntimeException other) {
            return iso;
        }
    }

    /** "21 gru" / "21 Dec": the short form for lists, where the year is obvious. */
    static String shortDay(String iso) {
        try {
            java.text.SimpleDateFormat parse = new java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.ROOT);
            parse.setLenient(false);
            return new java.text.SimpleDateFormat("d MMM", PlusLang.textLocale()).format(parse.parse(iso.substring(0, 10)));
        } catch (java.text.ParseException | RuntimeException other) {
            return iso;
        }
    }

    /** "21 gru 2026, 22:34" in the language of the Plus texts, not of the phone. */
    static String time(long millis) {
        return new java.text.SimpleDateFormat("d MMM yyyy, HH:mm", PlusLang.textLocale()).format(new java.util.Date(millis));
    }

    static String day(long millis) {
        return new java.text.SimpleDateFormat("d MMM yyyy", PlusLang.textLocale()).format(new java.util.Date(millis));
    }

    /** "zł" on a Polish screen, otherwise the currency code. */
    static String unit(String currency) {
        return PlusLang.polish() && "PLN".equals(currency) ? "zł" : currency == null ? "" : currency;
    }

    /** Thousands apart like in the rest of the app: "6 934,74" in Polish texts, "6,934.74" in English ones. */
    static String grouped(String number) {
        int start = number.startsWith("-") || number.startsWith("+") || number.startsWith("\u2212") ? 1 : 0, end = start;
        while (end < number.length() && Character.isDigit(number.charAt(end))) end++;
        StringBuilder out = new StringBuilder(number);
        for (int at = end - 3; at > start; at -= 3) out.insert(at, PlusLang.polish() ? '\u00a0' : ',');
        return out.toString();
    }

    /** "−45,00 zł", "+$8.00", "−8.00 PLN": a plain decimal amount with its sign and currency. */
    static String money(String amount, boolean inflow, String currency) {
        String number = amount.startsWith("-") || amount.startsWith("+") ? amount.substring(1) : amount;
        String sign = inflow ? "+" : "\u2212";
        number = grouped(PlusLang.polish() ? number.replace('.', ',') : number);
        if (PlusLang.polish()) return sign + number + " " + ("PLN".equals(currency) ? "z\u0142" : currency);
        // Currencies without a one-character symbol keep the code ("63.25 PLN").
        String symbol = "";
        try {
            symbol = java.util.Currency.getInstance(currency).getSymbol(java.util.Locale.US);
        } catch (RuntimeException unknown) {
            // Not an ISO code: shown as it came.
        }
        return symbol.length() == 1 ? sign + symbol + number : sign + number + " " + currency;
    }

    /** A button label with a smaller second line; an empty second line leaves the label alone. */
    static CharSequence twoLines(String main, String sub) {
        if (sub == null || sub.isEmpty()) return main;
        android.text.SpannableStringBuilder out = new android.text.SpannableStringBuilder(main);
        int start = out.length();
        out.append("\n").append(sub);
        out.setSpan(new android.text.style.RelativeSizeSpan(0.8f), start, out.length(), 0);
        return out;
    }

    /** An outlined box with a small label on top; the caller adds the value below it. */
    static LinearLayout fieldBox(Context context, String label) {
        LinearLayout box = new LinearLayout(context);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(context, 12), dp(context, 8), dp(context, 12), dp(context, 8));
        GradientDrawable outline = new GradientDrawable();
        outline.setCornerRadius(dp(context, 10));
        outline.setStroke(dp(context, 1), AddonTheme.dark(context) ? 0xFF4F6B68 : 0xFFC9D6D4);
        box.setBackground(outline);
        TextView caption = new TextView(context);
        caption.setText(label);
        caption.setTextSize(12.5f);
        caption.setTextColor(secondary(context));
        box.addView(caption);
        return box;
    }

    static LinearLayout.LayoutParams fieldParams(Context context) {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, -2);
        params.topMargin = dp(context, 8);
        return params;
    }

    /** "Label / value ›": a choice made in a list; returns the value view so the caller can change it. */
    static TextView choiceField(LinearLayout parent, String label, CharSequence value, Runnable action) {
        Context context = parent.getContext();
        LinearLayout box = fieldBox(context, label);
        LinearLayout line = new LinearLayout(context);
        line.setGravity(Gravity.CENTER_VERTICAL);
        TextView shown = new TextView(context);
        shown.setText(value);
        shown.setTextSize(16);
        shown.setTextColor(AddonTheme.titleColor(context));
        line.addView(shown, new LinearLayout.LayoutParams(0, -2, 1));
        TextView chevron = new TextView(context);
        chevron.setText("\u203A");
        chevron.setTextSize(20);
        chevron.setTextColor(secondary(context));
        chevron.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        line.addView(chevron);
        box.addView(line);
        box.setMinimumHeight(dp(context, 56));
        box.setClickable(true);
        box.setFocusable(true);
        box.setOnClickListener(v -> action.run());
        parent.addView(box, fieldParams(context));
        return shown;
    }

    /** "Label / typed text" in the same outline as {@link #choiceField}. */
    static android.widget.EditText textField(LinearLayout parent, String label, String value) {
        Context context = parent.getContext();
        LinearLayout box = fieldBox(context, label);
        android.widget.EditText edit = new android.widget.EditText(context);
        edit.setText(value);
        edit.setSingleLine(true);
        edit.setTextSize(16);
        edit.setBackground(null);
        edit.setPadding(0, dp(context, 6), 0, dp(context, 6));
        edit.setId(View.generateViewId());
        box.getChildAt(0).setLabelFor(edit.getId());
        box.addView(edit, new LinearLayout.LayoutParams(-1, -2));
        parent.addView(box, fieldParams(context));
        return edit;
    }

    /** A text-only action, centred under the buttons ("Remember only", "Defer"). */
    static Button textAction(Context context, String label, Runnable action) {
        Button b = new Button(context, null, android.R.attr.borderlessButtonStyle);
        b.setAllCaps(false);
        b.setText(label);
        b.setTextSize(14.5f);
        b.setTypeface(Typeface.DEFAULT_BOLD);
        b.setTextColor(AddonTheme.actionColor(context));
        b.setOnClickListener(v -> action.run());
        return b;
    }

    /** The padded column every Plus window puts its content in. */
    static LinearLayout dialogBody(Context context) {
        LinearLayout body = new LinearLayout(context);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setPadding(dp(context, 20), 0, dp(context, 20), dp(context, 16));
        return body;
    }

    /**
     * A window with a title, an optional grey line and \u2715; its actions are buttons inside the content, so a refused
     * save can leave it open (the platform buttons always close it).
     */
    static android.app.AlertDialog dialog(Activity activity, String title, String subtitle, LinearLayout body) {
        LinearLayout header = new LinearLayout(activity);
        header.setGravity(Gravity.TOP);
        header.setPadding(dp(activity, 20), dp(activity, 12), dp(activity, 6), dp(activity, 6));
        LinearLayout texts = new LinearLayout(activity);
        texts.setOrientation(LinearLayout.VERTICAL);
        texts.setPadding(0, dp(activity, 8), 0, 0);
        TextView heading = new TextView(activity);
        heading.setText(title);
        heading.setTextSize(20);
        heading.setTypeface(android.graphics.Typeface.create("sans-serif-medium", Typeface.NORMAL));
        heading.setTextColor(AddonTheme.titleColor(activity));
        texts.addView(heading);
        if (subtitle != null && !subtitle.isEmpty()) {
            TextView line = new TextView(activity);
            line.setText(subtitle);
            line.setTextSize(13);
            line.setTextColor(secondary(activity));
            texts.addView(line);
        }
        header.addView(texts, new LinearLayout.LayoutParams(0, -2, 1));
        TextView close = new TextView(activity);
        close.setText("\u2715");
        close.setTextSize(18);
        close.setGravity(Gravity.CENTER);
        close.setTextColor(secondary(activity));
        close.setContentDescription(PlusLang.tr("Close", "Zamknij"));
        close.setClickable(true);
        close.setFocusable(true);
        header.addView(close, new LinearLayout.LayoutParams(dp(activity, 48), dp(activity, 48)));
        android.widget.ScrollView scroll = new android.widget.ScrollView(activity);
        scroll.addView(body);
        android.app.AlertDialog shown = new PlusTheme.Plain(activity).setCustomTitle(header).setView(scroll).create();
        close.setOnClickListener(v -> shown.cancel());
        shown.show();
        return shown;
    }

    /** Before a question without a text field: the keyboard of the form under it would only stand around it. */
    static void hideKeyboard(Activity activity) {
        View field = activity.getCurrentFocus();
        android.view.inputmethod.InputMethodManager keyboard = (android.view.inputmethod.InputMethodManager) activity.getSystemService(Context.INPUT_METHOD_SERVICE);
        if (field != null && keyboard != null) keyboard.hideSoftInputFromWindow(field.getWindowToken(), 0);
    }

    static LinearLayout.LayoutParams buttonParams(Context context) {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, dp(context, 48));
        params.topMargin = dp(context, 8);
        return params;
    }
}
