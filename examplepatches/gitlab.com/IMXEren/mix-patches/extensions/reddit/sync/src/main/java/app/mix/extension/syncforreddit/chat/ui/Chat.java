/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */
package app.mix.extension.syncforreddit.chat.ui;

import android.content.Context;

import app.mix.extension.syncforreddit.SyncTheme;
import app.mix.extension.syncforreddit.SyncViews;
import android.content.res.ColorStateList;
import android.content.res.TypedArray;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.text.TextUtils;
import android.text.format.DateFormat;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

/**
 * Builds the chat screens out of Sync's own resources and colours. The extension compiles against no
 * UI libraries, so host classes are reached through resource lookups rather than types.
 */
final class Chat {
    static final String HOST = "com.laurencedawson.reddit_sync";
    static final int DANGER = 0xffdf675d;
    private static final float CHIP_RADIUS_DP = 8;
    private static final float CHIP_ICON_DP = 18;
    private static final float DIVIDER_AMOUNT = 0.18f;

    private Chat() {}

    static int resOrZero(Context context, String type, String name) {
        return context.getResources().getIdentifier(name, type, HOST);
    }

    static int dp(Context context, float value) {
        return Math.round(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, value,
                context.getResources().getDisplayMetrics()));
    }

    static int themeColor(Context context, int attribute) {
        TypedArray array = context.obtainStyledAttributes(new int[]{attribute});
        try {
            return array.getColor(0, 0);
        } finally {
            array.recycle();
        }
    }

    // Colours come from Sync's own theme code, so every palette, the black theme and day/night match
    // Sync's screens.

    static int accent(Context context) {
        return SyncTheme.accent();
    }

    static int background(Context context) {
        return SyncTheme.background();
    }

    /** Sheets sit on the window colour, as Sync's own do. */
    static int surface(Context context) {
        return background(context);
    }

    static int primaryText(Context context) {
        return SyncTheme.text(context, false);
    }

    static int secondaryText(Context context) {
        return SyncTheme.text(context, true);
    }

    /** A fill one step off the window colour, for pills, chips and the selected tab. */
    static int raised(Context context) {
        return blend(background(context), primaryText(context), 0.1f);
    }

    static TextView text(Context context, float sizeSp, int style) {
        TextView view = new TextView(context);
        view.setTextSize(TypedValue.COMPLEX_UNIT_SP, sizeSp);
        view.setTextColor(primaryText(context));
        style(view, style);
        return view;
    }

    /**
     * Sets [style] on [view]. Some system fonts have no bold face, and only this form of setTypeface
     * makes Android embolden them itself.
     */
    static void style(TextView view, int style) {
        view.setTypeface(Typeface.DEFAULT, style);
    }

    static TextView line(Context context, float sizeSp, int style) {
        TextView view = text(context, sizeSp, style);
        view.setSingleLine(true);
        view.setEllipsize(TextUtils.TruncateAt.END);
        return view;
    }

    static View divider(Context context) {
        View view = new View(context);
        view.setBackgroundColor(dividerColor(context));
        view.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                Math.max(1, dp(context, 1) / 2)));
        return view;
    }

    /** A borderless icon button drawn with one of Sync's vector icons, tinted to the text colour. */
    static ImageButton icon(Context context, String drawable, String description) {
        ImageButton button = new ImageButton(context, null, android.R.attr.borderlessButtonStyle);
        int id = resOrZero(context, "drawable", drawable);
        button.setImageResource(id != 0 ? id : android.R.drawable.ic_menu_more);
        button.setImageTintList(ColorStateList.valueOf(primaryText(context)));
        button.setContentDescription(description);
        int padding = dp(context, 12);
        button.setPadding(padding, padding, padding, padding);
        button.setLayoutParams(new LinearLayout.LayoutParams(dp(context, 48), dp(context, 48)));
        return button;
    }

    static Drawable themeDrawable(Context context, int attribute) {
        TypedArray array = context.obtainStyledAttributes(new int[]{attribute});
        try {
            return array.getDrawable(0);
        } finally {
            array.recycle();
        }
    }

    static Drawable drawable(Context context, String name, int tint) {
        int id = resOrZero(context, "drawable", name);
        if (id == 0) return null;
        Drawable drawable = context.getDrawable(id);
        if (drawable == null) return null;
        drawable = drawable.mutate();
        drawable.setTint(tint);
        return drawable;
    }

    /**
     * [toolbar] with Sync's loading line along its bottom edge, where Sync places it, shown while any
     * chat request is in flight.
     */
    static View withLoading(View toolbar) {
        Context context = toolbar.getContext();
        View line = SyncViews.progress(context);
        Runnable update = () -> line.setVisibility(
                app.mix.extension.syncforreddit.chat.data.ChatRepository.busy() ? View.VISIBLE : View.GONE);
        update.run();
        line.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
            @Override
            public void onViewAttachedToWindow(View view) {
                app.mix.extension.syncforreddit.chat.data.ChatRepository.onBusy(update, true);
                update.run();
            }

            @Override
            public void onViewDetachedFromWindow(View view) {
                app.mix.extension.syncforreddit.chat.data.ChatRepository.onBusy(update, false);
            }
        });
        android.widget.FrameLayout frame = new android.widget.FrameLayout(context);
        frame.addView(toolbar);
        frame.addView(line, new android.widget.FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM));
        return frame;
    }

    /** Toolbar in Sync's style: back icon, title, then trailing actions. */
    static LinearLayout toolbar(Context context, String title, View.OnClickListener navigate,
                                View... actions) {
        LinearLayout bar = new LinearLayout(context);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setBackgroundColor(background(context));
        bar.setPadding(dp(context, 4), 0, dp(context, 4), 0);
        bar.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                dp(context, 56)));
        ImageButton back = icon(context, "outline_arrow_back_24", "Back");
        back.setOnClickListener(navigate);
        bar.addView(back);
        TextView heading = line(context, 20, Typeface.BOLD);
        heading.setText(title == null ? "" : title);
        heading.setPadding(dp(context, 12), 0, dp(context, 8), 0);
        bar.addView(heading, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        for (View action : actions) if (action != null) bar.addView(action);
        return bar;
    }

    /**
     * Before [activity] closes: opened on its own, as from a notification, it goes back to Sync instead of
     * leaving the app.
     */
    static void backToSync(android.app.Activity activity) {
        if (!activity.isTaskRoot()) return;
        android.content.Intent main = activity.getPackageManager().getLaunchIntentForPackage(activity.getPackageName());
        if (main != null) activity.startActivity(main);
    }

    static EditText input(Context context, String hint) {
        EditText field = new EditText(context);
        field.setHint(hint);
        field.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        field.setTextColor(primaryText(context));
        field.setHintTextColor(secondaryText(context));
        field.setInputType(android.text.InputType.TYPE_CLASS_TEXT
                | android.text.InputType.TYPE_TEXT_FLAG_CAP_SENTENCES
                | android.text.InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        field.setMaxLines(4);
        field.setBackground(null);
        int padding = dp(context, 12);
        field.setPadding(padding, padding, padding, padding);
        // Nothing typed in chat is a login, so password managers stay out of the keyboard's suggestions.
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O)
            field.setImportantForAutofill(View.IMPORTANT_FOR_AUTOFILL_NO);
        return field;
    }

    /** A rounded-pill text button, filled when [filled] and outlined by a raised fill otherwise. */
    static TextView pill(Context context, String label, boolean filled) {
        TextView pill = line(context, 14, Typeface.BOLD);
        pill.setText(label);
        pill.setGravity(Gravity.CENTER);
        pill.setPadding(dp(context, 16), 0, dp(context, 16), 0);
        pill.setMinHeight(dp(context, 36));
        pill.setTextColor(filled ? background(context) : primaryText(context));
        pill.setBackground(rounded(context, filled ? accent(context) : raised(context), 18));
        return pill;
    }

    /**
     * Lays a chat screen out edge to edge, as Android's own apps do: the screen's colour runs behind
     * the navigation bar, which stays see-through so gesture navigation shows only its handle, and
     * [root] keeps clear of the system bars and the keyboard. Sync's theme otherwise stops the window
     * resizing for the keyboard, sliding the whole screen up. Android 10 and older keep the
     * manifest's resize mode.
     */
    // Deprecated from Android 15, which enforces edge to edge only for apps targeting it. Sync targets 13.
    @SuppressWarnings("deprecation")
    static void fitWindow(android.app.Activity activity, View root) {
        if (android.os.Build.VERSION.SDK_INT < android.os.Build.VERSION_CODES.R) return;
        android.view.Window window = activity.getWindow();
        window.setDecorFitsSystemWindows(false);
        window.setNavigationBarColor(Color.TRANSPARENT);
        window.setNavigationBarContrastEnforced(false);
        // Taken at the window's root: Sync's theme lays out a frame around the screen that would
        // otherwise use the insets up before they reach it.
        activity.getWindow().getDecorView().setOnApplyWindowInsetsListener((view, insets) -> {
            android.graphics.Insets bars = insets.getInsets(android.view.WindowInsets.Type.systemBars());
            android.graphics.Insets keyboard = insets.getInsets(android.view.WindowInsets.Type.ime());
            root.setPadding(bars.left, bars.top, bars.right, Math.max(bars.bottom, keyboard.bottom));

            // The window still draws its status and navigation bar backgrounds from the insets.
            return view.onApplyWindowInsets(insets);
        });
    }

    /** A short vibration, following the system's touch feedback setting. */
    static void haptic(View view, int feedback) {
        if (view != null) view.performHapticFeedback(feedback);
    }

    /** Opens u/[name]'s profile in Sync. Unresolved or deleted senders have no profile to open. */
    static void openProfile(Context context, String name) {
        String user = name == null ? "" : name.replaceFirst("(?i)^u/", "");
        if (!user.matches("[A-Za-z0-9_-]{3,20}") || user.matches("t2_[a-z0-9]+")) return;
        android.content.Intent intent = new android.content.Intent(android.content.Intent.ACTION_VIEW,
                android.net.Uri.parse("https://www.reddit.com/user/" + user)).setPackage(context.getPackageName());
        try {
            context.startActivity(intent);
        } catch (android.content.ActivityNotFoundException unhandled) {
            android.util.Log.w("MixChat", "profile link not handled");
        }
    }

    /** Reddit's rectangular chip: outlined, and filled once [selected]. */
    static TextView chip(Context context, String label, boolean selected) {
        TextView chip = line(context, 14, Typeface.BOLD);
        chip.setText(label);
        chip.setGravity(Gravity.CENTER);
        chip.setPadding(dp(context, 12), 0, dp(context, 12), 0);
        chip.setMinHeight(dp(context, 32));
        chip.setTextColor(primaryText(context));
        select(chip, selected);
        return chip;
    }

    static void select(TextView chip, boolean selected) {
        Context context = chip.getContext();
        GradientDrawable shape = rounded(context, selected ? raised(context) : Color.TRANSPARENT, CHIP_RADIUS_DP);
        shape.setStroke(Math.max(1, dp(context, 1)), selected ? raised(context) : dividerColor(context));
        chip.setBackground(shape);
    }

    /** One of Sync's icons ahead of a chip's label, sized to the text. */
    static void chipIcon(TextView chip, String icon) {
        Context context = chip.getContext();
        Drawable drawable = drawable(context, icon, primaryText(context));
        if (drawable == null) return;
        int size = dp(context, CHIP_ICON_DP);
        drawable.setBounds(0, 0, size, size);
        chip.setCompoundDrawablesRelative(drawable, null, null, null);
        chip.setCompoundDrawablePadding(dp(context, 6));
    }

    /** The faint line Sync draws between rows, also used for chip outlines. */
    static int dividerColor(Context context) {
        return blend(background(context), secondaryText(context), DIVIDER_AMOUNT);
    }

    static int blend(int base, int tint, float amount) {
        return Color.rgb(
                Math.round(Color.red(base) * (1 - amount) + Color.red(tint) * amount),
                Math.round(Color.green(base) * (1 - amount) + Color.green(tint) * amount),
                Math.round(Color.blue(base) * (1 - amount) + Color.blue(tint) * amount));
    }

    static GradientDrawable rounded(Context context, int color, float radiusDp) {
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(color);
        shape.setCornerRadius(dp(context, radiusDp));
        return shape;
    }

    static GradientDrawable oval(int color) {
        GradientDrawable shape = new GradientDrawable();
        shape.setShape(GradientDrawable.OVAL);
        shape.setColor(color);
        return shape;
    }

    static boolean sameDay(long a, long b) {
        return daysBetween(a, b) == 0;
    }

    private static long daysBetween(long earlier, long later) {
        Calendar first = Calendar.getInstance();
        first.setTimeInMillis(earlier);
        Calendar second = Calendar.getInstance();
        second.setTimeInMillis(later);
        if (first.get(Calendar.YEAR) == second.get(Calendar.YEAR))
            return second.get(Calendar.DAY_OF_YEAR) - first.get(Calendar.DAY_OF_YEAR);
        first.set(Calendar.HOUR_OF_DAY, 0);
        second.set(Calendar.HOUR_OF_DAY, 0);
        return Math.round((second.getTimeInMillis() - first.getTimeInMillis()) / 86_400_000d);
    }

    private static boolean sameYear(long timestamp) {
        Calendar then = Calendar.getInstance();
        then.setTimeInMillis(timestamp);
        return then.get(Calendar.YEAR) == Calendar.getInstance().get(Calendar.YEAR);
    }

    private static String date(long timestamp) {
        return new SimpleDateFormat(sameYear(timestamp) ? "MMM d" : "MMM d, yyyy", Locale.getDefault())
                .format(new Date(timestamp));
    }

    /** Clock time in the system's 12- or 24-hour format. */
    static String clock(Context context, long timestamp) {
        return timestamp <= 0 ? "" : DateFormat.getTimeFormat(context).format(new Date(timestamp));
    }

    /** Room-list time: clock today, "yesterday", then a short date. */
    static String when(Context context, long timestamp) {
        if (timestamp <= 0) return "";
        long days = daysBetween(timestamp, System.currentTimeMillis());
        return days == 0 ? clock(context, timestamp) : days == 1 ? "yesterday" : date(timestamp);
    }

    /** Same day divider in live chats and archived private messages. */
    static View dayDivider(Context context, String label) {
        TextView text = line(context, 12, Typeface.NORMAL);
        text.setTextColor(secondaryText(context));
        text.setText(label);
        text.setGravity(Gravity.CENTER);
        text.setPadding(0, dp(context, 16), 0, dp(context, 4));
        return text;
    }

    /** Conversation day divider. */
    static String day(long timestamp) {
        long days = daysBetween(timestamp, System.currentTimeMillis());
        return days == 0 ? "Today" : days == 1 ? "Yesterday" : date(timestamp);
    }
}
