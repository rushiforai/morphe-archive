package app.mapsvoice.extension.settings;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.InsetDrawable;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.style.ForegroundColorSpan;
import android.text.style.RelativeSizeSpan;
import android.util.Log;
import android.util.TypedValue;
import android.view.ContextThemeWrapper;
import android.view.View;
import android.view.Window;
import android.widget.Button;
import android.widget.CheckedTextView;
import android.widget.ListView;
import android.widget.TextView;

import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;

import app.mapsvoice.extension.display.DisplaySize;
import app.mapsvoice.extension.twopane.TwoPane;

/**
 * "BYD Settings": the one row this bundle adds to Files' Settings (Other, above About), named as in the Maps
 * bundle. It opens a list of this bundle's patches in this Files that have settings; each opens its own choice.
 * <p>
 * Files builds its Settings rows with AndroidX Preference, minified, so the patch builds the row with Files' own calls
 * and asks this class for its title, summary and click listener. Each patch with settings turns its
 * {@code patched()} on, so the list holds only the patches in this Files.
 * <p>
 * The dialogs are framework dialogs in Files' Material 3 Expressive look (see {@link #show}).
 */
@SuppressWarnings("unused")
public final class BydSettings {
    public static final String TITLE = "BYD Settings";
    private static final String TAG = "BydSettings";
    private static final String EXPRESSIVE_LIGHT = "ThemeOverlay.GoogleMaterial3Expressive.Light.Dialog.Alert.Framework";
    private static final String EXPRESSIVE_DARK = "ThemeOverlay.GoogleMaterial3Expressive.Dark.Dialog.Alert.Framework";
    private static final String PLATFORM_CONTROLS = "Platform.ThemeOverlay.AppCompat";

    private BydSettings() {
    }

    /** Turned on by the patches when they add the row (so it is added once). */
    public static boolean patched() {
        return false;
    }

    // The Settings row (the patch builds it and calls these).

    public static CharSequence title(Context context) {
        return TITLE;
    }

    public static CharSequence summary(Context context) {
        StringBuilder text = new StringBuilder();
        for (Entry entry : entries()) {
            if (text.length() > 0) text.append(", ");
            text.append(entry.title);
        }
        return text.toString();
    }

    /** The row's click listener: Files' Preference click interface (minified, so the patch passes its class). */
    public static Object clickListener(Context context, Class<?> listenerType) {
        return Proxy.newProxyInstance(listenerType.getClassLoader(), new Class<?>[]{listenerType},
                (proxy, method, args) -> {
                    switch (method.getName()) {
                        case "equals":
                            if (args != null && args.length == 1 && method.getReturnType() == boolean.class) {
                                return proxy == args[0];
                            }
                            break;
                        case "hashCode":
                            if (args == null) return System.identityHashCode(proxy);
                            break;
                        case "toString":
                            if (args == null) return TITLE;
                            break;
                    }
                    open(context);
                    return method.getReturnType() == boolean.class ? Boolean.TRUE : null;
                });
    }

    private static void open(Context context) {
        Activity host = activity(context);
        if (host == null || host.isFinishing()) {
            Log.w(TAG, "no activity for the settings");
            return;
        }
        List<Entry> entries = entries();
        CharSequence[] items = new CharSequence[entries.size()];
        for (int i = 0; i < items.length; i++) {
            items[i] = twoLines(host, entries.get(i).title, entries.get(i).summary(host));
        }
        show(host, builder(host)
                .setTitle(TITLE)
                .setItems(items, (dialog, which) -> entries.get(which).open(host))
                .setNegativeButton(android.R.string.cancel, null));
    }

    /**
     * A framework dialog with Files' Material 3 Expressive dialog theme (light or dark as Files is now). That theme
     * styles only the buttons (it is built on Android's own dialog theme), so {@link #show} paints the rest.
     */
    public static AlertDialog.Builder builder(Activity host) {
        boolean dark = (host.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)
                == Configuration.UI_MODE_NIGHT_YES;
        int theme = host.getResources().getIdentifier(dark ? EXPRESSIVE_DARK : EXPRESSIVE_LIGHT, "style",
                host.getPackageName());
        if (theme == 0) {
            Log.w(TAG, "no Material 3 Expressive dialog theme");
            return new AlertDialog.Builder(host);
        }
        // That theme is built on Android's own dialog theme, which brings back Android's teal accent: AppCompat's
        // platform overlay on top gives the radio buttons and other controls Files' own colors again.
        int controls = host.getResources().getIdentifier(PLATFORM_CONTROLS, "style", host.getPackageName());
        if (controls == 0) return new AlertDialog.Builder(host, theme);
        return new AlertDialog.Builder(new ContextThemeWrapper(host, theme), controls);
    }

    /**
     * Shows the dialog in Files' Material 3 Expressive look: the rounded (28dp) surface container, the headline title,
     * on-surface text and primary radio buttons and buttons, in the colors of Files' theme now.
     */
    public static AlertDialog show(Activity host, AlertDialog.Builder builder) {
        AlertDialog dialog = builder.create();
        // Its views are built first and styled before it shows: styled once shown, its first frame is Android's
        // own square dialog.
        try {
            dialog.create();
            express(host, dialog);
        } catch (Throwable t) {
            Log.w(TAG, "could not style the dialog", t);
        }
        dialog.show();
        return dialog;
    }

    private static void express(Activity host, AlertDialog dialog) {
        int surface = color(host, "colorSurfaceContainerHigh", android.R.attr.colorBackground);
        int onSurface = color(host, "colorOnSurface", android.R.attr.textColorPrimary);
        int onSurfaceVariant = color(host, "colorOnSurfaceVariant", android.R.attr.textColorSecondary);
        int primary = color(host, "colorPrimary", android.R.attr.colorPrimary);

        Window window = dialog.getWindow();
        if (window != null) {
            GradientDrawable shape = new GradientDrawable();
            shape.setColor(surface);
            shape.setCornerRadius(dp(host, 28));
            int inset = Math.round(dp(host, 16));
            window.setBackgroundDrawable(new InsetDrawable(shape, inset));
        }

        int titleId = host.getResources().getIdentifier("alertTitle", "id", "android");
        TextView title = titleId != 0 ? dialog.findViewById(titleId) : null;
        if (title != null) {
            title.setTextColor(onSurface);
            title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 24);
            title.setTypeface(Typeface.create("sans-serif", Typeface.NORMAL));
        }
        TextView message = dialog.findViewById(android.R.id.message);
        if (message != null) {
            message.setTextColor(onSurfaceVariant);
            message.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        }

        ListView list = dialog.getListView();
        if (list != null) {
            list.setDivider(null);
            ColorStateList marks = new ColorStateList(
                    new int[][]{{android.R.attr.state_checked}, {}}, new int[]{primary, onSurfaceVariant});
            // The list adds its rows in layout (no hierarchy callbacks), so its rows are styled after each layout.
            list.getViewTreeObserver().addOnGlobalLayoutListener(() -> {
                for (int i = 0; i < list.getChildCount(); i++) expressItem(list.getChildAt(i), onSurface, marks);
            });
            list.requestLayout();
        }

        for (int which : new int[]{AlertDialog.BUTTON_POSITIVE, AlertDialog.BUTTON_NEGATIVE,
                AlertDialog.BUTTON_NEUTRAL}) {
            Button button = dialog.getButton(which);
            if (button != null) button.setTextColor(primary);
        }
    }

    private static void expressItem(View item, int onSurface, ColorStateList marks) {
        if (item instanceof TextView) ((TextView) item).setTextColor(onSurface);
        if (item instanceof CheckedTextView && ((CheckedTextView) item).getCheckMarkTintList() != marks) {
            ((CheckedTextView) item).setCheckMarkTintList(marks);
        }
    }

    /** A color of Files' theme (its Material attribute by name, else the Android one). */
    public static int color(Context context, String name, int fallback) {
        TypedValue value = new TypedValue();
        int attr = context.getResources().getIdentifier(name, "attr", context.getPackageName());
        if (attr == 0 || !context.getTheme().resolveAttribute(attr, value, true)) {
            context.getTheme().resolveAttribute(fallback, value, true);
        }
        if (value.resourceId != 0 && value.type < TypedValue.TYPE_FIRST_COLOR_INT) {
            return context.getColor(value.resourceId);
        }
        return value.data;
    }

    public static float dp(Context context, int dp) {
        return TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, dp, context.getResources().getDisplayMetrics());
    }

    /** Asks to restart Files for a new choice: on Restart, [save] stores it and Files starts again. */
    public static void confirmRestart(Activity host, String title, String message, Runnable save) {
        show(host, builder(host)
                .setTitle(title)
                .setMessage(message)
                .setPositiveButton("Restart", (dialog, which) -> {
                    save.run();
                    restart(host);
                })
                .setNegativeButton(android.R.string.cancel, null));
    }

    /**
     * Starts Files again from its own activity, while Files is still in front (Android 14 and later block a relaunch
     * scheduled from the background), then ends this process so the new one reads the new choice.
     */
    private static void restart(Activity host) {
        try {
            Intent launch = host.getPackageManager().getLaunchIntentForPackage(host.getPackageName());
            if (launch != null && launch.getComponent() != null) {
                host.startActivity(Intent.makeRestartActivityTask(launch.getComponent()));
            }
        } catch (Throwable t) {
            Log.w(TAG, "could not start Files again", t);
        }
        Runtime.getRuntime().exit(0);
    }

    /** A title with a smaller, dimmer summary line under it. */
    public static CharSequence twoLines(Context context, String title, String summary) {
        SpannableStringBuilder text = new SpannableStringBuilder(title);
        if (summary == null || summary.isEmpty()) return text;
        int start = text.length();
        text.append('\n').append(summary);
        text.setSpan(new RelativeSizeSpan(0.85f), start, text.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        int color = color(context, "colorOnSurfaceVariant", android.R.attr.textColorSecondary);
        text.setSpan(new ForegroundColorSpan(color), start, text.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        return text;
    }

    /** A patch's settings. */
    private abstract static class Entry {
        final String title;

        Entry(String title) {
            this.title = title;
        }

        abstract String summary(Context context);

        abstract void open(Activity host);
    }

    /** The patches in this Files with settings, in the order shown. */
    private static List<Entry> entries() {
        List<Entry> list = new ArrayList<>();
        if (DisplaySize.patched()) list.add(new Entry(DisplaySize.TITLE) {
            String summary(Context c) {
                return DisplaySize.summary(c);
            }

            void open(Activity host) {
                DisplaySize.choose(host);
            }
        });
        if (TwoPane.patched() && TwoPane.supported()) list.add(new Entry(TwoPane.TITLE) {
            String summary(Context c) {
                return TwoPane.summary(c);
            }

            void open(Activity host) {
                TwoPane.choose(host);
            }
        });
        return list;
    }

    static Activity activity(Context context) {
        while (context instanceof ContextWrapper) {
            if (context instanceof Activity) return (Activity) context;
            context = ((ContextWrapper) context).getBaseContext();
        }
        return null;
    }
}
