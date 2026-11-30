package app.eviepatches.extension;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.content.res.ColorStateList;
import android.content.res.TypedArray;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import java.util.Arrays;
import java.util.WeakHashMap;

public final class EvieAppearance {
    private static final String THEME = EviePreferences.MENU_THEME;
    private static final String[] MODES = {"System", "Light", "Dark"};
    private static final WeakHashMap<Activity, int[]> APPLIED = new WeakHashMap<>();

    private EvieAppearance() {}

    static SharedPreferences preferences(Context context) {
        return context.getSharedPreferences("settings_storage", Context.MODE_PRIVATE);
    }

    static boolean save(Context context, SharedPreferences.Editor editor) {
        if (editor.commit()) return true;
        Log.e("EviePatches", "Could not save appearance settings.");
        Toast.makeText(context, "Could not save appearance settings.", Toast.LENGTH_LONG).show();
        return false;
    }

    static int id(Context context, String name) {
        int id = context.getResources().getIdentifier(name, "id", context.getPackageName());
        if (id == 0) throw new IllegalStateException("Missing Evie view ID: " + name);
        return id;
    }

    public static boolean available(Context context) {
        return context.getResources().getIdentifier("loadMenuSurface", "attr", context.getPackageName()) != 0;
    }

    private static int mode(Context context) {
        SharedPreferences settings = preferences(context);
        Object value = settings.getAll().get(THEME);
        if (value == null) return 0;
        if (EviePreferences.validMenuTheme(value)) return (Integer) value;
        Log.e("EviePatches", "Invalid persisted menu theme; resetting to System.");
        Toast.makeText(context, "Invalid menu theme reset to System.", Toast.LENGTH_LONG).show();
        save(context, settings.edit().remove(THEME));
        return 0;
    }

    private static boolean dark(Context context) {
        int mode = mode(context);
        return mode == 2 || (mode == 0 && systemDark(context));
    }

    private static boolean systemDark(Context context) {
        return (context.getApplicationContext().getResources().getConfiguration().uiMode
                & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
    }

    private static int[] appearance(Context context) {
        boolean dark = dark(context);
        if (Build.VERSION.SDK_INT < 31) return new int[] {dark ? 1 : 0};
        return new int[] {
            dark ? 1 : 0,
            context.getColor(dark ? android.R.color.system_accent1_200 : android.R.color.system_accent1_600),
            context.getColor(dark ? android.R.color.system_neutral1_900 : android.R.color.system_neutral1_10)
        };
    }

    public static void prepare(Activity activity) {
        prepare(activity, dark(activity));
        APPLIED.put(activity, appearance(activity));
    }

    public static void prepareRecovery(Activity activity) {
        prepare(activity, systemDark(activity));
    }

    private static void prepare(Activity activity, boolean dark) {
        String name = activity.getClass().getName();
        String role = name.endsWith("EvieBackupActivity") ? "Backup"
                : name.endsWith("TransparentSettingsActivity") ? "Wallpaper"
                : name.endsWith("SettingsActivity") ? "Settings" : "Launcher";
        int theme = activity.getResources().getIdentifier("Load" + role + (dark ? "Dark" : "Light"),
                "style", activity.getPackageName());
        if (theme == 0) throw new IllegalStateException("Missing Evie menu theme: " + role);
        activity.setTheme(theme);
        int palette = activity.getResources().getIdentifier("LoadPalette" + (dark ? "Dark" : "Light"),
                "style", activity.getPackageName());
        if (palette == 0) throw new IllegalStateException("Missing Evie menu palette.");
        activity.getTheme().applyStyle(palette, true);
    }

    public static void refresh(Activity activity) {
        int[] previous = APPLIED.get(activity);
        if (previous != null && !Arrays.equals(previous, appearance(activity))) activity.recreate();
    }

    public static void theme(View button) {
        Context context = button.getContext();
        TextView label = button.findViewById(id(context, "list_item_label"));
        label.setText("Menu theme");
        text(label, 16, false);
        ImageView icon = button.findViewById(id(context, "list_item_icon"));
        int symbol = context.getResources().getIdentifier("ic_app_settings_black_24px", "drawable", context.getPackageName());
        if (symbol == 0) throw new IllegalStateException("Missing Evie appearance icon.");
        icon.setImageResource(symbol);
        EvieSettings.value(button, MODES[mode(context)]);
        button.findViewById(id(context, "list_divider")).setVisibility(View.INVISIBLE);
        button.setOnClickListener(view -> new AlertDialog.Builder(context).setTitle("Menu theme")
                .setSingleChoiceItems(MODES, mode(context), (dialog, selected) -> {
                    if (save(context, preferences(context).edit().putInt(THEME, selected))) {
                        dialog.dismiss();
                        Activity activity = activity(context);
                        activity.recreate();
                    }
                }).setNegativeButton("Cancel", null).show());
    }

    public static void aboutItem(View row) {
        Context context = row.getContext();
        TextView title = row.findViewById(id(context, "list_item_label"));
        title.setText("About");
        int icon = context.getResources().getIdentifier("ic_info_white_24_px", "drawable", context.getPackageName());
        if (icon == 0) throw new IllegalStateException("Missing Evie About icon.");
        ((ImageView) row.findViewById(id(context, "list_item_icon"))).setImageResource(icon);
        row.findViewById(id(context, "list_divider")).setVisibility(View.INVISIBLE);
        row.setOnClickListener(view -> about(context));
    }

    private static void aboutText(android.widget.LinearLayout content, String text, int size,
            boolean secondary, int top) {
        TextView view = new TextView(content.getContext());
        view.setText(text);
        text(view, size, secondary);
        view.setLineSpacing(dp(content.getContext(), 3), 1);
        android.widget.LinearLayout.LayoutParams layout = new android.widget.LinearLayout.LayoutParams(-1, -2);
        layout.topMargin = dp(content.getContext(), top);
        content.addView(view, layout);
    }

    private static void about(Context context) {
        try {
            android.content.pm.PackageInfo app = context.getPackageManager().getPackageInfo(context.getPackageName(), 0);
            long code = Build.VERSION.SDK_INT >= 28 ? app.getLongVersionCode() : app.versionCode;
            int version = context.getResources().getIdentifier("load_patch_version", "string", context.getPackageName());
            if (version == 0) throw new IllegalStateException("Missing patch bundle version.");
            AlertDialog.Builder builder = new AlertDialog.Builder(context);
            Context themed = builder.getContext();
            android.widget.LinearLayout content = new android.widget.LinearLayout(themed);
            content.setOrientation(android.widget.LinearLayout.VERTICAL);
            content.setPadding(dp(context, 24), dp(context, 8), dp(context, 24), dp(context, 8));
            aboutText(content, "Evie Launcher", 20, false, 0);
            aboutText(content, "Version " + app.versionName + "  -  Build " + code, 14, true, 4);
            if (MinimalLauncher.enabled()) {
                aboutText(content, "Minimal launcher - optional permissions and their features removed.", 14, true, 16);
            }
            if (EviePermissions.offline(context)) {
                aboutText(content, "Offline build - network access, telemetry, ads and crash uploads disabled.", 14, true, 16);
            }
            View divider = new View(themed);
            divider.setBackgroundColor(attribute(themed, "loadMenuDivider"));
            divider.setAlpha(0.5f);
            android.widget.LinearLayout.LayoutParams separator = new android.widget.LinearLayout.LayoutParams(-1, dp(context, 1));
            separator.topMargin = dp(context, 24);
            separator.bottomMargin = dp(context, 24);
            content.addView(divider, separator);
            aboutText(content, "PATCH BUNDLE", 12, true, 0);
            aboutText(content, "Load Patches", 18, false, 8);
            aboutText(content, "Version " + context.getString(version), 14, true, 4);
            aboutText(content, "Independent Morphe patches for the original Evie app.", 14, true, 16);
            aboutText(content, "Available features", 16, false, 24);
            aboutText(content, "Menu themes and folder customisation\n"
                    + "Icon-pack search and per-app sizing\nLocal backup and restore\nOptional permissions", 14, true, 8);
            aboutText(content, "Features depend on the patches selected when building the app.", 12, true, 16);
            android.widget.ScrollView scroll = new android.widget.ScrollView(themed);
            scroll.addView(content);
            builder.setTitle("About Evie").setView(scroll)
                    .setPositiveButton("Close", null).show();
        } catch (android.content.pm.PackageManager.NameNotFoundException error) {
            throw new IllegalStateException("Could not read Evie's version.", error);
        }
    }

    static Activity activity(Context context) {
        while (context instanceof android.content.ContextWrapper) {
            if (context instanceof Activity) return (Activity) context;
            context = ((android.content.ContextWrapper) context).getBaseContext();
        }
        throw new IllegalStateException("Evie appearance requires an activity context.");
    }

    private static GradientDrawable rounded(Context context, String colour, int radius) {
        GradientDrawable background = new GradientDrawable();
        background.setColor(attribute(context, colour));
        background.setCornerRadius(radius * context.getResources().getDisplayMetrics().density);
        return background;
    }

    public static void searchText(View root) {
        root.post(() -> {
            TextView search = root.findViewById(id(root.getContext(), "search_src_text"));
            search.setTextColor(attribute(root.getContext(), "loadMenuText"));
            search.setHintTextColor(attribute(root.getContext(), "loadMenuSecondary"));
            search.setMinHeight(0);
            search.setPadding(0, 0, 0, 0);
            View bar = root.findViewById(id(root.getContext(), "search_bar"));
            bar.setBackground(rounded(root.getContext(), "loadMenuField", 28));
            ColorStateList tint = ColorStateList.valueOf(attribute(root.getContext(), "loadMenuSecondary"));
            ImageView open = root.findViewById(id(root.getContext(), "search_button"));
            open.setImageTintList(tint);
            ImageView icon = bar.findViewById(id(root.getContext(), "search_button"));
            icon.setImageTintList(tint);
            ImageView clear = bar.findViewById(id(root.getContext(), "search_close_btn"));
            clear.setImageResource(android.R.drawable.ic_menu_close_clear_cancel);
            clear.setImageTintList(tint);
            android.widget.LinearLayout.LayoutParams clearLayout =
                    new android.widget.LinearLayout.LayoutParams(dp(root.getContext(), 48), dp(root.getContext(), 48));
            clearLayout.gravity = android.view.Gravity.CENTER_VERTICAL;
            clearLayout.setMarginEnd(dp(root.getContext(), 4));
            clear.setLayoutParams(clearLayout);
            clear.setPadding(dp(root.getContext(), 12), dp(root.getContext(), 12),
                    dp(root.getContext(), 12), dp(root.getContext(), 12));
            clear.setScaleType(ImageView.ScaleType.FIT_CENTER);
            clear.setOnClickListener(view -> search.setText(""));
        });
    }

    private static int dp(Context context, int value) {
        return Math.round(value * context.getResources().getDisplayMetrics().density);
    }

    static int attribute(Context context, String name) {
        int id = context.getResources().getIdentifier(name, "attr", context.getPackageName());
        android.util.TypedValue value = new android.util.TypedValue();
        if (id == 0 || !context.getTheme().resolveAttribute(id, value, true)) {
            throw new IllegalStateException("Missing Evie menu colour: " + name);
        }

        return value.resourceId == 0 ? value.data : context.getColor(value.resourceId);
    }

    static void text(TextView view, int size, boolean secondary) {
        TypedArray colours = view.getContext().obtainStyledAttributes(new int[] {
                secondary ? android.R.attr.textColorSecondary : android.R.attr.textColorPrimary});
        try {
            ColorStateList colour = colours.getColorStateList(0);
            if (colour == null) throw new IllegalStateException("Missing themed text colour.");
            view.setTextColor(colour);
        } finally {
            colours.recycle();
        }
        view.setTextSize(size);
    }

    public static int popupColour(View view) {
        return attribute(view.getContext(), "loadMenuSurface");
    }

    public static void notificationHeader(View root) {
        root.post(() -> {
            TextView count = root.findViewById(id(root.getContext(), "notification_count"));
            count.setTextColor(attribute(root.getContext(), "loadMenuText"));
        });
    }

    static void reload(Context context) {
        try {
            Class<?> stateClass = Class.forName("com.voxel.launcher3.LauncherAppState");
            Object state = stateClass.getMethod("getInstance").invoke(null);
            Object model = stateClass.getMethod("getModel").invoke(state);
            Class.forName("com.voxel.launcher3.LauncherModel").getMethod("forceReload").invoke(model);
        } catch (ReflectiveOperationException error) {
            Log.e("EviePatches", "Appearance saved, but Evie could not reload.", error);
            Toast.makeText(context, "Appearance saved, but Evie could not refresh. Reopen the launcher.",
                    Toast.LENGTH_LONG).show();
        }
    }
}
