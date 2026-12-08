package app.czyeru.extension.tiktok.settings.preference;

import static app.czyeru.extension.shared.Utils.isDarkModeEnabled;

import android.app.AlertDialog;
import android.app.Dialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.CheckedTextView;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;

import androidx.annotation.ColorInt;
import android.content.res.Configuration;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.RectF;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.LayerDrawable;
import android.graphics.drawable.RippleDrawable;
import android.graphics.drawable.StateListDrawable;
import android.text.TextUtils;
import android.view.inputmethod.EditorInfo;
import android.view.accessibility.AccessibilityNodeInfo;
import android.view.accessibility.AccessibilityManager;
import android.widget.AbsListView;
import android.widget.RelativeLayout;
import android.widget.Switch;
import app.czyeru.extension.shared.Utils;
import app.czyeru.extension.tiktok.settings.L10n;

public final class SettingsUi {
    // TikTok's own values, identical in 48.0.2 and 48.1.3. Page, row, title, secondary text,
    // disabled text and row separator are what its Settings and privacy cells (TuxTextCell)
    // resolve to through the app theme; lifted surface and border come from the TUX colour theme
    // (dark style uw/uz, light uy/v1). Light secondary text takes the TUX C0161823 rather than the
    // cell's 7A000000, which is only 3.7:1 on white.
    public static final @ColorInt int ACCENT = 0xFFFE2C55;
    public static final @ColorInt int DARK_BACKGROUND = 0xFF121212;
    public static final @ColorInt int DARK_SURFACE = 0xFF1E1E1E;
    public static final @ColorInt int DARK_SURFACE_LIFTED = 0xFF252525;
    public static final @ColorInt int DARK_BORDER = 0x33FFFFFF;
    public static final @ColorInt int DARK_DIVIDER = 0x30FFFFFF;
    public static final @ColorInt int DARK_TEXT_PRIMARY = 0xFFF6F6F6;
    public static final @ColorInt int DARK_TEXT_SECONDARY = 0x99FFFFFF;
    public static final @ColorInt int DARK_TEXT_DISABLED = 0x66FFFFFF;

    public static final @ColorInt int LIGHT_BACKGROUND = Color.WHITE;
    public static final @ColorInt int LIGHT_SURFACE = Color.WHITE;
    public static final @ColorInt int LIGHT_SURFACE_LIFTED = 0xFFF8F8F8;
    public static final @ColorInt int LIGHT_BORDER = 0x33161823;
    public static final @ColorInt int LIGHT_DIVIDER = 0x1F000000;
    public static final @ColorInt int LIGHT_TEXT_PRIMARY = Color.BLACK;
    public static final @ColorInt int LIGHT_TEXT_SECONDARY = 0xC0161823;
    public static final @ColorInt int LIGHT_TEXT_DISABLED = 0x57000000;

    private static final java.util.Map<String, Typeface> HOST_FONTS = new java.util.HashMap<>();

    private SettingsUi() {
    }

    public static boolean isDarkMode() {
        return isDarkModeEnabled();
    }

    public static int dp(Context context, int value) {
        return Math.round(value * context.getResources().getDisplayMetrics().density);
    }

    public static @ColorInt int background() {
        return isDarkMode() ? DARK_BACKGROUND : LIGHT_BACKGROUND;
    }

    public static @ColorInt int surface() {
        return isDarkMode() ? DARK_SURFACE : LIGHT_SURFACE;
    }

    public static @ColorInt int liftedSurface() {
        return isDarkMode() ? DARK_SURFACE_LIFTED : LIGHT_SURFACE_LIFTED;
    }

    public static @ColorInt int border() {
        return isDarkMode() ? DARK_BORDER : LIGHT_BORDER;
    }

    public static @ColorInt int divider() {
        return isDarkMode() ? DARK_DIVIDER : LIGHT_DIVIDER;
    }

    public static @ColorInt int textPrimary() {
        return isDarkMode() ? DARK_TEXT_PRIMARY : LIGHT_TEXT_PRIMARY;
    }

    public static @ColorInt int textSecondary() {
        return isDarkMode() ? DARK_TEXT_SECONDARY : LIGHT_TEXT_SECONDARY;
    }

    public static @ColorInt int textDisabled() {
        return isDarkMode() ? DARK_TEXT_DISABLED : LIGHT_TEXT_DISABLED;
    }

    /**
     * TikTok's own text face, read from its assets at {@code font/TikTok-Text-<weight>.otf}
     * (Regular, Medium or Bold; present in 48.0.2 and 48.1.3), or the platform face of that weight
     * when the asset can't be read. Nothing is bundled.
     */
    public static Typeface hostFont(Context context, String weight) {
        synchronized (HOST_FONTS) {
            Typeface face = HOST_FONTS.get(weight);
            if (face == null) {
                try {
                    face = Typeface.createFromAsset(context.getAssets(), "font/TikTok-Text-" + weight + ".otf");
                } catch (RuntimeException missing) {
                    face = "Bold".equals(weight) ? Typeface.DEFAULT_BOLD
                            : "Medium".equals(weight) ? Typeface.create("sans-serif-medium", Typeface.NORMAL)
                            : Typeface.DEFAULT;
                }
                HOST_FONTS.put(weight, face);
            }
            return face;
        }
    }

    public static void styleTitleAndSummary(View view) {
        TextView title = view.findViewById(android.R.id.title);
        if (title != null) {
            title.setTextColor(textPrimary());
            title.setTypeface(hostFont(view.getContext(), "Medium"));
        }

        TextView summary = view.findViewById(android.R.id.summary);
        if (summary != null) {
            summary.setTextColor(textSecondary());
            summary.setTypeface(hostFont(view.getContext(), "Regular"));
        }
    }

    public static void styleCategory(View view) {
        TextView title = view.findViewById(android.R.id.title);
        if (title != null) {
            title.setTextColor(textSecondary());
            title.setTextSize(13);
            title.setAllCaps(true);
            title.setTypeface(hostFont(view.getContext(), "Medium"));
        }
    }

    public static TextView text(Context context, String value, float sizeSp, int color, int style) {
        TextView textView = new TextView(context);
        textView.setText(value);
        textView.setTextColor(color);
        textView.setTextSize(sizeSp);
        textView.setTypeface(hostFont(context, (style & Typeface.BOLD) != 0 ? "Bold" : "Regular"));
        return textView;
    }

    public static GradientDrawable roundedSurface(Context context, int radiusDp, boolean lifted) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(lifted ? liftedSurface() : surface());
        drawable.setCornerRadius(dp(context, radiusDp));
        return drawable;
    }

    public static GradientDrawable borderedSurface(Context context, int radiusDp, boolean lifted) {
        GradientDrawable drawable = roundedSurface(context, radiusDp, lifted);
        drawable.setStroke(Math.max(1, dp(context, 1)), border());
        return drawable;
    }

    public static void styleDialog(Dialog dialog) {
        Window window = dialog.getWindow();
        if (window != null) {
            window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            View decorView = window.getDecorView();
            if (decorView != null) {
                decorView.setBackgroundColor(Color.TRANSPARENT);
            }
            constrainDialogWindow(dialog, window);
        }

        if (dialog instanceof AlertDialog) {
            AlertDialog alertDialog = (AlertDialog) dialog;
            View content = alertDialog.findViewById(android.R.id.content);
            if (content != null) {
                content.setBackgroundColor(Color.TRANSPARENT);
            }
            styleActionButton(alertDialog.getButton(DialogInterface.BUTTON_POSITIVE), true);
            styleActionButton(alertDialog.getButton(DialogInterface.BUTTON_NEGATIVE), false);
            styleActionButton(alertDialog.getButton(DialogInterface.BUTTON_NEUTRAL), false);
        }
    }

    public static void styleFramedDialog(Dialog dialog) {
        Window window = dialog.getWindow();
        if (window != null) {
            window.setBackgroundDrawable(borderedSurface(dialog.getContext(), 6, true));
            constrainDialogWindow(dialog, window);
        }

        if (dialog instanceof AlertDialog) {
            AlertDialog alertDialog = (AlertDialog) dialog;
            View content = alertDialog.findViewById(android.R.id.content);
            if (content != null) {
                content.setBackgroundColor(Color.TRANSPARENT);
            }
            styleActionButton(alertDialog.getButton(DialogInterface.BUTTON_POSITIVE), true);
            styleActionButton(alertDialog.getButton(DialogInterface.BUTTON_NEGATIVE), false);
            styleActionButton(alertDialog.getButton(DialogInterface.BUTTON_NEUTRAL), false);
        }
    }

    public static void styleStandardAlertDialog(AlertDialog dialog) {
        styleFramedDialog(dialog);

        Window window = dialog.getWindow();
        if (window == null) {
            return;
        }

        makeDialogPanelsTransparent(window.getDecorView(), dialog.getContext());
        styleDialogText(window.getDecorView());

        ListView list = dialog.getListView();
        if (list != null) {
            list.setBackgroundColor(Color.TRANSPARENT);
            list.setDivider(new ColorDrawable(divider()));
            list.setDividerHeight(Math.max(1, dp(dialog.getContext(), 1)));
            list.post(() -> {
                styleDialogText(list);
                list.postDelayed(() -> styleDialogText(list), 50);
            });
        }

        styleActionButton(dialog.getButton(DialogInterface.BUTTON_POSITIVE), true);
        styleActionButton(dialog.getButton(DialogInterface.BUTTON_NEGATIVE), false);
        styleActionButton(dialog.getButton(DialogInterface.BUTTON_NEUTRAL), false);
    }

    public static int dialogListHeight(Context context, int preferredDp) {
        int preferred = dp(context, preferredDp);
        int screenBased = Math.round(context.getResources().getDisplayMetrics().heightPixels * 0.38f);
        return Math.min(preferred, Math.max(dp(context, 220), screenBased));
    }

    private static void constrainDialogWindow(Dialog dialog, Window window) {
        int screenWidth = dialog.getContext().getResources().getDisplayMetrics().widthPixels;
        int horizontalMargins = dp(dialog.getContext(), 32);
        int maxWidth = dp(dialog.getContext(), 560);
        int width = Math.min(maxWidth, Math.max(dp(dialog.getContext(), 280), screenWidth - horizontalMargins));
        window.setLayout(width, WindowManager.LayoutParams.WRAP_CONTENT);
    }

    private static void makeDialogPanelsTransparent(View root, Context context) {
        String[] panelNames = {
                "parentPanel",
                "topPanel",
                "contentPanel",
                "buttonPanel",
                "customPanel"
        };
        for (String panelName : panelNames) {
            int id = context.getResources().getIdentifier(panelName, "id", "android");
            if (id == 0) {
                continue;
            }
            View panel = root.findViewById(id);
            if (panel != null) {
                panel.setBackgroundColor(Color.TRANSPARENT);
            }
        }
    }

    private static void styleDialogText(View view) {
        if (view instanceof CheckBox) {
            CheckBox checkBox = (CheckBox) view;
            checkBox.setTextColor(textPrimary());
            styleCheckBox(checkBox);
        } else if (view instanceof CheckedTextView) {
            CheckedTextView checkedTextView = (CheckedTextView) view;
            checkedTextView.setTextColor(textPrimary());
        } else if (view instanceof Button) {
            ((Button) view).setTextColor(ACCENT);
        } else if (view instanceof TextView) {
            ((TextView) view).setTextColor(textPrimary());
        }

        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                styleDialogText(group.getChildAt(i));
            }
        }
    }

    public static void styleActionButton(Button button, boolean primary) {
        if (button == null) {
            return;
        }
        button.setTextColor(primary ? ACCENT : textSecondary());
        button.setAllCaps(false);
        button.setTypeface(button.getTypeface(), primary ? Typeface.BOLD : Typeface.NORMAL);
    }

    public static void styleTextAction(TextView button, boolean primary) {
        button.setTextColor(primary ? ACCENT : textSecondary());
        button.setTypeface(button.getTypeface(), primary ? Typeface.BOLD : Typeface.NORMAL);
    }

    public static void styleEditText(EditText editText) {
        editText.setTextColor(textPrimary());
        editText.setHintTextColor(textSecondary());
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            editText.setBackgroundTintList(ColorStateList.valueOf(ACCENT));
        }
    }

    public static void styleCheckBox(CompoundButton button) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            int[][] states = new int[][]{
                    new int[]{android.R.attr.state_checked},
                    new int[]{-android.R.attr.state_enabled},
                    new int[]{}
            };
            int[] colors = new int[]{ACCENT, textDisabled(), textSecondary()};
            button.setButtonTintList(new ColorStateList(states, colors));
        }
    }

    // Merged from Hushfeed at b05529fe9.
    public static final float TEXT_BODY_SMALL = 14;

    public static final int RADIUS_OVERLAY = 12;

    /** Text and glyphs on {@link #OVERLAY_SCRIM}: white on it is 12.6:1. */
    public static final @ColorInt int OVERLAY_TEXT = Color.WHITE;

    /**
     * Sync before painting any surface, since TikTok's theme can differ from the system's. The
     * reader can hold Hushfeed's own screens dark or light whatever TikTok shows (#434).
     */
    public static void syncDarkMode(Context context) {
        int nightMode = context.getResources().getConfiguration().uiMode
                & Configuration.UI_MODE_NIGHT_MASK;
        // Hushfeed's settings theme picker (darkFor) isn't ported: follow TikTok's mode.
        Utils.setIsDarkModeEnabled(nightMode == Configuration.UI_MODE_NIGHT_YES);
    }

    /**
     * TikTok's own red, for the controls this patch draws over the app itself rather than in
     * the settings screen. Those sit on the app's surfaces, not on ours.
     */
    public static final @ColorInt int OVERLAY_ACCENT = Color.rgb(254, 44, 85);

    /**
     * The backdrop of a banner drawn over a video: the chip's radius and hairline on the
     * raised scrim, so the Undo banner reads as one family with the controls beside it.
     */
    public static GradientDrawable overlayBanner(Context context) {
        GradientDrawable banner = overlayChip(context, RADIUS_OVERLAY);
        banner.setColor(OVERLAY_BANNER_SCRIM);
        return banner;
    }

    /**
     * Whether the dialog this row opened on this screen is still showing. A second tap can land
     * on the row before the first tap's dialog takes input, and it opened another one on top.
     * Public, because ReleaseNotesTest loads ReleaseNotes in a class loader of its own, which
     * package access doesn't reach.
     */
    public static boolean dialogOpen(String key, Context context) {
        java.lang.ref.WeakReference<Dialog> open = OPEN_DIALOGS.get(key);
        java.lang.ref.WeakReference<Context> on = OPENED_ON.get(key);
        Dialog dialog = open == null ? null : open.get();
        return dialog != null && dialog.isShowing() && on != null && on.get() == context;
    }

    /** Remembers the dialog a row opened on this screen, for {@link #dialogOpen}. */
    public static void dialogOpened(String key, Context context, Dialog dialog) {
        OPEN_DIALOGS.put(key, new java.lang.ref.WeakReference<>(dialog));
        OPENED_ON.put(key, new java.lang.ref.WeakReference<>(context));
        android.app.Activity screen = activityOf(context);
        if (screen != null) SCREEN_DIALOGS.put(dialog, new java.lang.ref.WeakReference<>(screen));
        watchScreens(context);
    }

    /**
     * Gives a custom clickable view the platform button role, its action and its state.
     *
     * <p>The class name alone was not enough. A screen reader decides whether to offer "double
     * tap to activate" from the node's click action, and whether to say "dimmed" from its
     * enabled flag, and a hand built TextView hands over neither unless the view is actually
     * marked clickable. Every action built this way announced as a button that could not be
     * pressed, and a disabled one announced exactly like an enabled one.
     */
    public static void markAsButton(View button) {
        button.setAccessibilityDelegate(new View.AccessibilityDelegate() {
            @Override public void onInitializeAccessibilityNodeInfo(
                    View host, AccessibilityNodeInfo info) {
                super.onInitializeAccessibilityNodeInfo(host, info);
                info.setClassName(android.widget.Button.class.getName());
                info.setEnabled(host.isEnabled());
                if (host.isClickable()) {
                    info.setClickable(true);
                    if (host.isEnabled()) {
                        info.addAction(AccessibilityNodeInfo.AccessibilityAction.ACTION_CLICK);
                    }
                }
            }
        });
    }

    /**
     * Connects a visible field label to its editor and makes the editor the one spoken stop.
     *
     * <p>A content description on an EditText replaces or competes with what was typed. The
     * node hint carries the stable field name instead, while the platform text, input type and
     * enabled state remain separate node properties. The label stays on screen but is removed
     * from accessibility traversal because the editor now says it itself.
     */
    public static void labelEditor(TextView label, EditText editor) {
        labelEditor(label, editor, label.getText());
    }

    /** Hint-only field with no visible label: just the spoken name for screen readers. */
    public static void labelEditor(EditText editor, CharSequence spokenName) {
        labelEditor(null, editor, spokenName);
    }

    /** Same contract with a more precise spoken name for generated fields. */
    public static void labelEditor(TextView label, EditText editor, CharSequence spokenName) {
        if (editor.getId() == View.NO_ID) editor.setId(View.generateViewId());
        if (label != null) {
            label.setLabelFor(editor.getId());
            label.setFocusable(false);
            label.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        }
        final CharSequence fieldName = spokenName == null ? "" : spokenName.toString();
        editor.setAccessibilityDelegate(new View.AccessibilityDelegate() {
            @Override public void onInitializeAccessibilityNodeInfo(
                    View host, AccessibilityNodeInfo info) {
                super.onInitializeAccessibilityNodeInfo(host, info);
                EditText input = (EditText) host;
                // Keep these explicit. Dynamic fields can be disabled after construction, and
                // their current value and required keyboard must survive that state change.
                info.setText(input.getText());
                info.setEditable(true);
                info.setEnabled(input.isEnabled());
                info.setInputType(input.getInputType());
                if (Build.VERSION.SDK_INT >= 26) {
                    info.setHintText(fieldName);
                    info.setShowingHintText(input.length() == 0);
                }
            }
        });
    }

    // Merged from Hushfeed at b05529fe9.
    /** Settings geometry stays independent of the controls drawn over a playing video. */
    public static final int RADIUS_SETTINGS_CARD = 12;

    public static final int RADIUS_SETTINGS_FIELD = 12;

    /**
     * The scrim raised to carry a sentence. A chip holds one glyph and reads through the video
     * at 55 percent; a banner holds a line of 14sp text and an action, which need the video
     * mostly gone behind them. 232 rather than 220: over a white frame or TikTok's light comment
     * sheet, the red action text on 220 was 4.3:1, under the 4.5:1 that 14sp text needs. On 232
     * it is 4.9:1 there and 5.7:1 over black.
     */
    public static final @ColorInt int OVERLAY_BANNER_SCRIM = Color.argb(232, 0, 0, 0);

    /** The phone's reading/action timeout may lengthen feedback, but never shorten its default. */
    public static long feedbackTimeout(Context context, int defaultMillis, boolean hasAction) {
        if (Build.VERSION.SDK_INT < 29 || context == null) return defaultMillis;
        try {
            AccessibilityManager manager = (AccessibilityManager)
                    context.getSystemService(Context.ACCESSIBILITY_SERVICE);
            if (manager == null) return defaultMillis;
            int flags = AccessibilityManager.FLAG_CONTENT_TEXT;
            if (hasAction) flags |= AccessibilityManager.FLAG_CONTENT_CONTROLS;
            return Math.max(defaultMillis, manager.getRecommendedTimeoutMillis(defaultMillis, flags));
        } catch (RuntimeException failure) {
            app.czyeru.extension.shared.Logger.printException(
                    () -> "Could not read the accessibility feedback timeout", failure);
            return defaultMillis;
        }
    }

    public static boolean isDarkContext(android.content.Context context) {
        int night = context.getResources().getConfiguration().uiMode
                & android.content.res.Configuration.UI_MODE_NIGHT_MASK;
        return night == android.content.res.Configuration.UI_MODE_NIGHT_YES;
    }

    public static @ColorInt int accent() { return isDarkMode() ? ACCENT : LIGHT_ACCENT; }

    /**
     * The backdrop for a control this bundle draws over a video: the shared scrim, the shared
     * hairline, and one radius from the scale.
     *
     * <p>Every caller used to build this by hand, which is how four feed controls ended up as
     * circles, the budget cue as a 12dp rectangle and the hold's release as a 24dp pill, all on
     * the same screen and all meant to read as the same thing.
     */
    public static GradientDrawable overlayChip(Context context, int radiusDp) {
        GradientDrawable chip = new GradientDrawable();
        chip.setShape(GradientDrawable.RECTANGLE);
        chip.setCornerRadius(dp(context, radiusDp));
        chip.setColor(OVERLAY_SCRIM);
        chip.setStroke(Math.max(1, dp(context, 1)), OVERLAY_HAIRLINE);
        return chip;
    }

    /**
     * The same press and focus states for a control that sits on TikTok's own surface.
     *
     * <p>Undo, Inbox Clear all and Save media are drawn on a sheet the host painted, so they take
     * no scrim of their own: a backdrop would make them look like something dropped onto the
     * page rather than part of it.
     */
    public static Drawable overlayAction(Context context, int radiusDp) {
        return overlayControl(context, radiusDp, null, new ColorDrawable(Color.TRANSPARENT),
                OVERLAY_TEXT, OVERLAY_HAIRLINE);
    }

    public static Drawable deleteIcon(Context context, @ColorInt int color) {
        // Hushfeed draws its own icon set (SettingsIcons, not ported); the platform's delete icon here.
        Drawable icon = context.getDrawable(android.R.drawable.ic_menu_delete).mutate();
        icon.setTint(color);
        return icon;
    }

    public static Drawable overlayAction(Context context, int radiusDp, @ColorInt int tone) {
        return overlayControl(context, radiusDp, null, new ColorDrawable(Color.TRANSPARENT),
                tone, (tone & 0x00ffffff) | 0x40000000);
    }

    /** The dialog each settings row opened last, by the row's key, and the screen it opened on. */
    private static final java.util.Map<String, java.lang.ref.WeakReference<Dialog>> OPEN_DIALOGS =
            new java.util.HashMap<>();

    private static final java.util.Map<String, java.lang.ref.WeakReference<Context>> OPENED_ON =
            new java.util.HashMap<>();

    /**
     * Every dialog the rows opened, with the screen under it, for {@link #closeDialogsOn}. The
     * maps above keep one dialog a row, and a row opened again on another screen would push out
     * the first one's dialog, which then outlived its screen.
     */
    private static final java.util.Map<Dialog, java.lang.ref.WeakReference<android.app.Activity>> SCREEN_DIALOGS =
            new java.util.WeakHashMap<>();

    /**
     * A dialog still up when its screen is destroyed is a leaked window: Android logs it, and the
     * dialog's listeners keep the screen reachable until it's collected. A rotation TikTok doesn't
     * handle or TikTok finishing the screen did that. So a screen's end closes what opened on it.
     */
    private static void watchScreens(Context context) {
        android.app.Activity activity = activityOf(context);
        if (activity == null) return;
        android.app.Application app = activity.getApplication();
        if (app == null || watchedApp.get() == app) return;
        watchedApp = new java.lang.ref.WeakReference<>(app);
        app.registerActivityLifecycleCallbacks(new android.app.Application.ActivityLifecycleCallbacks() {
            @Override public void onActivityCreated(android.app.Activity screen, android.os.Bundle state) {}
            @Override public void onActivityStarted(android.app.Activity screen) {}
            @Override public void onActivityResumed(android.app.Activity screen) {}
            @Override public void onActivityPaused(android.app.Activity screen) {}
            @Override public void onActivityStopped(android.app.Activity screen) {}
            @Override public void onActivitySaveInstanceState(android.app.Activity screen, android.os.Bundle state) {}
            @Override public void onActivityDestroyed(android.app.Activity screen) {
                closeDialogsOn(screen);
            }
        });
    }

    @androidx.annotation.Nullable
    private static android.app.Activity activityOf(Context context) {
        for (int depth = 0; depth < 8 && context != null; depth++) {
            if (context instanceof android.app.Activity) return (android.app.Activity) context;
            if (!(context instanceof android.content.ContextWrapper)) return null;
            Context base = ((android.content.ContextWrapper) context).getBaseContext();
            if (base == context) return null;
            context = base;
        }
        return null;
    }

    // Merged from Hushfeed at b05529fe9.
    /**
     * TikTok's own text-safe red for light surfaces (the light TUX theme's E10543 item), since
     * its brand red is only 3.68:1 on white: 4.88:1 on white, and white on it is 4.88:1.
     */
    public static final @ColorInt int LIGHT_ACCENT = 0xFFE10543;

    /**
     * The scrim behind anything this bundle draws on top of a video, and the hairline around it.
     *
     * <p>Five places built this same pair by hand with the same two argb literals, and then
     * rounded it three different ways, so the four feed controls, the budget cue and the hold's
     * release control read as three separate add-ons rather than one set. Fixed rather than
     * themed on purpose: a video is dark whatever the phone's theme says, and away from the
     * settings screen the shared theme flag answers for the system rather than for the feed.
     */
    public static final @ColorInt int OVERLAY_SCRIM = Color.argb(140, 0, 0, 0);

    public static final @ColorInt int OVERLAY_HAIRLINE = Color.argb(90, 255, 255, 255);

    public static @ColorInt int textPrimaryOn(boolean dark) {
        return dark ? DARK_TEXT_PRIMARY : LIGHT_TEXT_PRIMARY;
    }

    /**
     * A control drawn over a video, with the press and focus states the settings rows have.
     *
     * <p>Every control this bundle draws inside TikTok looked identical before, during and after
     * a press, and showed nothing at all to a reader moving with a keyboard, a d-pad or switch
     * access. The block button was the only one that changed, and only by fading the whole chip
     * to 40 percent while a request was in flight.
     *
     * <p>The ring is a stroke that is only coloured while the control has focus, so one drawable
     * carries both states and there is no second copy of the chip to keep in step.
     *
     * @param glyph drawn over the backdrop, or null. The block button's ring is drawn rather than
     *              typed, because the font TikTok is using may not carry the character.
     */
    public static Drawable overlayControl(Context context, int radiusDp, Drawable glyph) {
        return overlayControl(context, radiusDp, glyph, overlayChip(context, radiusDp));
    }

    public static Drawable overlayControl(Context context, int radiusDp) {
        return overlayControl(context, radiusDp, null);
    }

    private static Drawable overlayControl(Context context, int radiusDp, Drawable glyph,
            Drawable backdrop) {
        return overlayControl(context, radiusDp, glyph, backdrop, OVERLAY_TEXT, OVERLAY_HAIRLINE);
    }

    private static Drawable overlayControl(Context context, int radiusDp, Drawable glyph,
            Drawable backdrop, @ColorInt int ringColor, @ColorInt int rippleColor) {
        GradientDrawable ring = new GradientDrawable();
        ring.setShape(GradientDrawable.RECTANGLE);
        ring.setCornerRadius(dp(context, radiusDp));
        ring.setStroke(Math.max(2, dp(context, 2)), new ColorStateList(
                new int[][]{new int[]{android.R.attr.state_focused}, new int[0]},
                new int[]{ringColor, Color.TRANSPARENT}));

        Drawable content = glyph == null
                ? new LayerDrawable(new Drawable[]{backdrop, ring})
                : new LayerDrawable(new Drawable[]{backdrop, glyph, ring});

        GradientDrawable mask = new GradientDrawable();
        mask.setShape(GradientDrawable.RECTANGLE);
        mask.setCornerRadius(dp(context, radiusDp));
        mask.setColor(Color.WHITE);
        return new RippleDrawable(ColorStateList.valueOf(rippleColor), content, mask);
    }

    /** The app whose screens {@link #watchScreens} already hears about. */
    private static java.lang.ref.WeakReference<android.app.Application> watchedApp =
            new java.lang.ref.WeakReference<>(null);

    /**
     * The shared press and focus pair: a ripple over the content, and an accent wash while the
     * control holds focus. One drawable, so the two states cannot be given to one control and
     * forgotten on the next.
     */
    /** The same pair over a fill the caller built, for a control that repaints itself. */
    public static Drawable pressAndFocusOver(Context context, int radiusDp, Drawable content) {
        return pressAndFocus(context, radiusDp, content);
    }

    // Merged from Hushfeed at b05529fe9.
    private static Drawable pressAndFocus(Context context, int radiusDp, Drawable content) {
        GradientDrawable focus = new GradientDrawable();
        focus.setShape(GradientDrawable.RECTANGLE);
        focus.setCornerRadius(dp(context, radiusDp));
        // Selected as well as focused: a ListView never focuses its rows, it marks the one the
        // d-pad is on as selected and draws its own selector underneath, where an opaque row
        // fill covers it. The wash is the row's own answer to that.
        focus.setColor(new ColorStateList(
                new int[][]{new int[]{android.R.attr.state_focused},
                        new int[]{android.R.attr.state_selected}, new int[0]},
                new int[]{activatedFill(), activatedFill(), Color.TRANSPARENT}));

        GradientDrawable mask = new GradientDrawable();
        mask.setShape(GradientDrawable.RECTANGLE);
        mask.setCornerRadius(dp(context, radiusDp));
        mask.setColor(Color.WHITE);
        return new RippleDrawable(ColorStateList.valueOf(activatedFill()),
                new LayerDrawable(new Drawable[]{content, focus}), mask);
    }

    // Merged from Hushfeed at b05529fe9.
    /**
     * The fill a row takes while it is one of the chosen ones, over {@link #surface}.
     *
     * <p>The same accent and the same alpha the ripple uses, so a held selection reads as the
     * press that made it rather than as a second idea.
     */
    public static int activatedFill() {
        return rippleTint();
    }

    // Merged from Hushfeed at b05529fe9.
    public static @ColorInt int rippleTint() {
        return (accent() & 0x00FFFFFF) | 0x26000000;
    }

    // Merged from Hushfeed at b05529fe9.
    /** Dismisses and forgets every dialog opened on this screen, and drops entries already collected. */
    private static void closeDialogsOn(android.app.Activity destroyed) {
        java.util.Iterator<java.util.Map.Entry<String, java.lang.ref.WeakReference<Context>>> entries =
                OPENED_ON.entrySet().iterator();
        while (entries.hasNext()) {
            java.util.Map.Entry<String, java.lang.ref.WeakReference<Context>> entry = entries.next();
            Context on = entry.getValue().get();
            if (on != null && activityOf(on) != destroyed) continue;
            entries.remove();
            OPEN_DIALOGS.remove(entry.getKey());
        }
        java.util.Iterator<java.util.Map.Entry<Dialog, java.lang.ref.WeakReference<android.app.Activity>>> opened =
                SCREEN_DIALOGS.entrySet().iterator();
        while (opened.hasNext()) {
            java.util.Map.Entry<Dialog, java.lang.ref.WeakReference<android.app.Activity>> entry = opened.next();
            android.app.Activity on = entry.getValue().get();
            if (on != null && on != destroyed) continue;
            opened.remove();
            Dialog dialog = entry.getKey();
            if (on == null || dialog == null || !dialog.isShowing()) continue;
            try {
                dialog.dismiss();
            } catch (IllegalArgumentException | IllegalStateException alreadyGone) {
                // Its window went with the screen first. Forgetting it is all that's left.
            }
        }
    }

    // Merged from Hushfeed at b05529fe9.
    public static final float TEXT_BODY = 15;

    public static final float TEXT_HEADLINE = 20;

    // Merged from Hushfeed at b05529fe9.
    /**
     * The corner radii this bundle draws with. Every rounded surface picks one of these rather
     * than a number of its own, so a card, a field and a chip on the same screen agree.
     *
     * <p>They were not agreeing. The Lab's view tabs were 5, which is not a step at all, and the
     * feed controls, the budget cue and the hold's release control were 24, a full circle and 12
     * while sitting on the same video.
     */
    /**
     * The type scale, in sp. Settings section labels use TEXT_CAPTION and row titles use
     * TEXT_TITLE, with compact descriptions at TEXT_LABEL.
     */
    public static final float TEXT_CAPTION = 12;

    /**
     * Marks a title in a hand-built dialog as a heading for accessibility services, and puts it
     * in the moving cyan and red every Hushfeed title wears.
     */
    public static void markDialogHeading(TextView title) {
        markHeading(title);
        ShimmerTitle.wear(title);
    }

    public static void styleCheckBoxRow(CompoundButton button) {
        styleCheckBox(button);
        button.setTextColor(enabledTextColors(textPrimary()));
        button.setTextSize(TEXT_TITLE);
    }

    // Merged from Hushfeed at b05529fe9.
    public static final float TEXT_TITLE = 16;

    /** Text that repaints itself when its control is enabled or disabled. */
    public static ColorStateList enabledTextColors(@ColorInt int enabledColor) {
        return new ColorStateList(
                new int[][]{
                        new int[]{-android.R.attr.state_enabled},
                        new int[]{}
                },
                new int[]{textDisabled(), enabledColor}
        );
    }

    /**
     * Marks an app-owned page, section, recovery or dialog title as a heading for accessibility
     * services on every supported API level. Body rows stay ordinary controls.
     */
    public static void markHeading(TextView title) {
        if (Build.VERSION.SDK_INT >= 28) {
            title.setAccessibilityHeading(true);
            return;
        }
        // Before API 28, accessibility services recognize the heading bit carried by a
        // CollectionItemInfo. These titles are views this app creates, or the host's plain preference
        // title, and none carries a delegate to preserve; the delegate only adds the heading bit.
        title.setAccessibilityDelegate(new View.AccessibilityDelegate() {
            @Override
            public void onInitializeAccessibilityNodeInfo(
                    View host,
                    AccessibilityNodeInfo info
            ) {
                super.onInitializeAccessibilityNodeInfo(host, info);
                info.setCollectionItemInfo(AccessibilityNodeInfo.CollectionItemInfo.obtain(
                        0, 1, 0, 1, true));
            }
        });
    }

    // Merged from Hushfeed at b05529fe9.
    /** Taller than any bar TikTok draws, so a pill's ends stay round at whatever height it's given. */
    public static final int RADIUS_ROUND_ENDS = 100;

    /**
     * Says a control is working, without fading it.
     *
     * <p>Alpha on the view multiplies its backdrop as well as its glyph, so a chip drawn over a
     * video went from a readable disabled control to a smudge over a bright frame. A caller that
     * wants a visible disabled state mutes its own glyph, which is the one thing on the control
     * that should lose contrast.
     */
    public static void setBusy(View control, boolean busy, String busyLabel) {
        control.setEnabled(!busy);
        if (android.os.Build.VERSION.SDK_INT >= 30) {
            control.setStateDescription(busy ? busyLabel : null);
        } else if (busy) {
            if (!DESCRIPTION_BEFORE_BUSY.containsKey(control)) {
                DESCRIPTION_BEFORE_BUSY.put(control, control.getContentDescription());
            }
            control.setContentDescription(busyLabel);
        } else if (DESCRIPTION_BEFORE_BUSY.containsKey(control)) {
            control.setContentDescription(DESCRIPTION_BEFORE_BUSY.remove(control));
        }
    }

    // Merged from Hushfeed at b05529fe9.
    /**
     * What each busy control said before it went busy, on Android 10 and older, where there's no
     * state description to carry the busy word. A view tag can't hold it: a view only takes tag
     * keys from the app's own resource ids, and the framework id this once used threw on every
     * busy press there. A control with no description of its own is put back to none. Weak, so
     * a control that goes away while busy takes its entry with it; main thread only.
     */
    private static final java.util.Map<View, CharSequence> DESCRIPTION_BEFORE_BUSY = new java.util.WeakHashMap<>();

    // Merged from Hushfeed at b05529fe9.
    public static final int RADIUS_CONTROL = 6;

    /** The same red, dark enough to read as text on a white surface (5.39:1 rather than 3.68:1). */
    public static @ColorInt int overlayAccentOn(boolean darkSurface) {
        return darkSurface ? OVERLAY_ACCENT : LIGHT_ACCENT;
    }

    // Merged from Hushfeed at b05529fe9.
    /**
     * Pressing the keyboard's Done key clicks the positive button so the dialog's own
     * validation runs, rather than just hiding the keyboard and waiting for a tap.
     */
    public static void submitOnDone(EditText field, Dialog dialog) {
        field.setImeOptions(EditorInfo.IME_ACTION_DONE);
        field.setOnEditorActionListener((view, actionId, event) -> {
            boolean done = actionId == EditorInfo.IME_ACTION_DONE
                    || (actionId == EditorInfo.IME_NULL && event != null
                        && event.getKeyCode() == android.view.KeyEvent.KEYCODE_ENTER
                        && event.getAction() == android.view.KeyEvent.ACTION_DOWN);
            if (!done) return false;
            if (!(dialog instanceof AlertDialog)) return false;
            Button save = ((AlertDialog) dialog).getButton(AlertDialog.BUTTON_POSITIVE);
            if (save != null) save.performClick();
            return true;
        });
    }

    /**
     * Puts a refused value's reason directly under its field and moves focus back to the field.
     *
     * <p>The platform error popup inherits TikTok's theme, can cover the value it is explaining,
     * and disappears on its own schedule. This message is part of the form instead. Its assertive
     * live region speaks the failure once, and the first edit clears stale text without waiting
     * for another Save press.
     */
    public static void reportFieldError(EditText field, String problem) {
        if (field == null) return;
        TextView error = ensureFieldError(field);
        field.setError(null);
        if (error == null) {
            // A field not attached to a form cannot carry an inline sibling. Keep the refusal
            // visible rather than losing it, while every shipped dialog takes the inline path.
            field.setError(problem);
            field.announceForAccessibility(problem);
        } else {
            // Suppress the live-region event while changing the node, then send one explicit
            // announcement. Otherwise some Android builds say the same error once for the text
            // change and once for announceForAccessibility, while others say neither because the
            // view was GONE when the text changed.
            error.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_NONE);
            error.setVisibility(View.VISIBLE);
            error.setText(problem == null ? "" : problem);
            error.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_ASSERTIVE);
            if (!TextUtils.isEmpty(problem)) error.announceForAccessibility(problem);
        }
        field.requestFocus();
    }

    /** Clears both the inline form message and the platform fallback, if either is present. */
    public static void clearFieldError(EditText field) {
        if (field == null) return;
        field.setError(null);
        Object tagged = field.getTag(FIELD_ERROR_TAG);
        if (!(tagged instanceof TextView)) return;
        TextView error = (TextView) tagged;
        error.setVisibility(View.GONE);
        error.setText("");
    }

    // Merged from Hushfeed at b05529fe9.
    private static final int FIELD_ERROR_TAG = 0x7f0f4846;

    private static TextView ensureFieldError(EditText field) {
        Object tagged = field.getTag(FIELD_ERROR_TAG);
        if (tagged instanceof TextView) return (TextView) tagged;
        if (!(field.getParent() instanceof ViewGroup)) return null;

        ViewGroup parent = (ViewGroup) field.getParent();
        int fieldIndex = parent.indexOfChild(field);
        if (fieldIndex < 0) return null;
        TextView error = text(field.getContext(), "", 13, error(), Typeface.NORMAL);
        error.setTag("hushfeed_field_error");
        error.setVisibility(View.GONE);
        error.setPaddingRelative(0, dp(field.getContext(), 4), 0, 0);
        error.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_ASSERTIVE);
        error.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_YES);
        ViewGroup.LayoutParams params;
        if (parent instanceof android.widget.LinearLayout) {
            params = new android.widget.LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        } else {
            params = new ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        }
        parent.addView(error, fieldIndex + 1, params);
        field.setTag(FIELD_ERROR_TAG, error);
        field.addTextChangedListener(new android.text.TextWatcher() {
            @Override public void beforeTextChanged(
                    CharSequence value, int start, int count, int after) {
            }

            @Override public void onTextChanged(
                    CharSequence value, int start, int before, int count) {
            }

            @Override public void afterTextChanged(android.text.Editable value) {
                clearFieldError(field);
            }
        });
        return error;
    }

    // Merged from Hushfeed at b05529fe9.
    /** Field and action failure text, measured to at least 4.5:1 on the current surface. */
    public static @ColorInt int error() {
        return isDarkMode() ? DARK_ERROR : LIGHT_ERROR;
    }

    // Merged from Hushfeed at b05529fe9.
    public static final @ColorInt int DARK_ERROR = Color.rgb(255, 138, 147);

    public static final @ColorInt int LIGHT_ERROR = Color.rgb(180, 35, 61);
}
