package app.morphe.extension.instants;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.util.Log;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import java.util.Locale;

import java.lang.ref.WeakReference;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;

/**
 * "Mod Settings": preferences and screen of the Instants 457 mod.
 *
 * The seen-state switch is opt-in and defaults to false. It suppresses only the
 * IGQuickSnapUpdateSeenStateMutation executor call identified in APK 457.0.0.56.73.
 */
public final class Wagg13Settings {
    private static final String TAG = "Wagg13Settings";
    private static final String PREFS = "wagg13_instants_settings";
    private static final String KEY_BLOCK_SEEN = "block_quicksnap_seen_update";
    private static final String KEY_GALLERY = "gallery_button";
    private static final String KEY_GO_BACK = "go_back_button";
    private static final String KEY_GALLERY_FILTERS = "gallery_filters";
    private static final String KEY_SKIP_SAVE = "skip_gallery_save";
    private static final String KEY_SAFETY_LOCK = "safety_lock";

    private static volatile WeakReference<Activity> activityRef = new WeakReference<>(null);
    private static Object clickAction;

    private Wagg13Settings() {}

    public static void setActivity(Activity activity) {
        activityRef = new WeakReference<>(activity);
    }

    /** Read by the bytecode hook immediately before the QuickSnap GraphQL executor. */
    public static boolean shouldBlockSeenUpdate() {
        boolean enabled = isBlockSeenEnabled();
        if (enabled) {
            Log.i(TAG, "Suppressed QuickSnap seen-state mutation xdt_mark_quick_snap_seen");
        }
        return enabled;
    }

    /** Gallery button on the camera (default on). */
    public static boolean isGalleryEnabled() { return flag(KEY_GALLERY, true); }

    /** "Go back" pill of the friends' viewer (default on). */
    public static boolean isGoBackEnabled() { return flag(KEY_GO_BACK, true); }

    /** Render the camera filter onto gallery photos through the HQ pipeline (default on). */
    public static boolean isGalleryFiltersEnabled() { return flag(KEY_GALLERY_FILTERS, true); }

    /** Do not save photos posted from the gallery to Photos again (default on). */
    public static boolean isSkipGallerySaveEnabled() { return flag(KEY_SKIP_SAVE, true); }

    /** If a gallery photo cannot be uploaded, post a black picture instead of the camera's (default on). */
    public static boolean isSafetyLockEnabled() { return flag(KEY_SAFETY_LOCK, true); }

    private static boolean flag(String key, boolean def) {
        try {
            Context context = appContext();
            return context == null || context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                    .getBoolean(key, def);
        } catch (Throwable t) {
            return def;
        }
    }

    private static boolean isBlockSeenEnabled() {
        try {
            Context context = appContext();
            return context != null && context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                    .getBoolean(KEY_BLOCK_SEEN, false);
        } catch (Throwable t) {
            Log.e(TAG, "Unable to read QuickSnap privacy preference; keeping network behavior", t);
            return false;
        }
    }

    /** Returns a Kotlin Function0-compatible action for the Compose About Settings row. */
    public static synchronized Object onClick() {
        if (clickAction == null) {
            try {
                Class<?> function0 = Class.forName("kotlin.jvm.functions.Function0");
                clickAction = Proxy.newProxyInstance(
                        Wagg13Settings.class.getClassLoader(),
                        new Class<?>[]{function0},
                        new SettingsClickHandler());
            } catch (Throwable t) {
                Log.e(TAG, "Unable to create settings click action", t);
            }
        }
        return clickAction;
    }

    private static final class SettingsClickHandler implements InvocationHandler {
        @Override
        public Object invoke(Object proxy, Method method, Object[] args) {
            switch (method.getName()) {
                case "invoke":
                    showSettings();
                    return unit();
                case "hashCode":
                    return System.identityHashCode(proxy);
                case "equals":
                    return args != null && args.length > 0 && proxy == args[0];
                default:
                    return "Wagg13Settings.onClick";
            }
        }
    }

    /** kotlin.Unit.INSTANCE: Function0<Unit> callers must not receive null. */
    private static Object unit() {
        try {
            return Class.forName("kotlin.Unit").getField("INSTANCE").get(null);
        } catch (Throwable t) {
            return null;
        }
    }

    // ---- UI --------------------------------------------------------------------------------

    private static final class Palette {
        final int bg, card, text, sub, divider, accent, trackOff;

        Palette(boolean dark) {
            bg = dark ? 0xFF000000 : 0xFFFFFFFF;
            card = dark ? 0xFF1C1C1E : 0xFFF2F2F5;
            text = dark ? 0xFFF5F5F5 : 0xFF000000;
            sub = dark ? 0xFFA8A8A8 : 0xFF737373;
            divider = dark ? 0xFF2C2C2E : 0xFFDBDBDB;
            accent = 0xFF0095F6;
            trackOff = dark ? 0xFF3A3A3C : 0xFFC7C7CC;
        }
    }

    /** Opens the Mod Settings screen (also used by the camera header gear). */
    public static void open() {
        showSettings();
    }

    private static void showSettings() {
        Activity stored = activityRef.get();
        final Activity activity = stored != null ? stored : InstantsGalleryHelper.getActivity();
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            Context context = appContext();
            if (context != null) {
                Toast.makeText(context, ModStrings.get(ModStrings.REOPEN),
                        Toast.LENGTH_LONG).show();
            }
            return;
        }

        boolean dark = (activity.getResources().getConfiguration().uiMode
                & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
        Palette p = new Palette(dark);

        LinearLayout content = new LinearLayout(activity);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(activity, 16), dp(activity, 8), dp(activity, 16), dp(activity, 32));

        content.addView(channelCard(activity));

        // --- Camera
        content.addView(section(activity, p, ModStrings.get(ModStrings.CAMERA)));
        LinearLayout camera = card(activity, p);
        camera.addView(row(activity, p, "🖼️",
                ModStrings.get(ModStrings.GALLERY_T),
                ModStrings.get(ModStrings.GALLERY_D),
                KEY_GALLERY, true));
        camera.addView(divider(activity, p));
        camera.addView(row(activity, p, "✨",
                ModStrings.get(ModStrings.FILTERS_T),
                ModStrings.get(ModStrings.FILTERS_D),
                KEY_GALLERY_FILTERS, true));
        camera.addView(divider(activity, p));
        camera.addView(row(activity, p, "💾",
                ModStrings.get(ModStrings.SAVE_T),
                ModStrings.get(ModStrings.SAVE_D),
                KEY_SKIP_SAVE, true));
        camera.addView(divider(activity, p));
        camera.addView(row(activity, p, "🔒",
                ModStrings.get(ModStrings.LOCK_T),
                ModStrings.get(ModStrings.LOCK_D),
                KEY_SAFETY_LOCK, true));
        content.addView(camera);

        // --- Viewer
        content.addView(section(activity, p, ModStrings.get(ModStrings.VIEWER)));
        LinearLayout viewer = card(activity, p);
        viewer.addView(row(activity, p, "↩️",
                ModStrings.get(ModStrings.GOBACK_T),
                ModStrings.get(ModStrings.GOBACK_D),
                KEY_GO_BACK, true));
        content.addView(viewer);

        // --- Privacy
        content.addView(section(activity, p, ModStrings.get(ModStrings.PRIVACY)));
        LinearLayout privacy = card(activity, p);
        privacy.addView(row(activity, p, "👁️",
                ModStrings.get(ModStrings.SEEN_T),
                ModStrings.get(ModStrings.SEEN_D),
                KEY_BLOCK_SEEN, false));
        content.addView(privacy);

        TextView footer = new TextView(activity);
        footer.setText(ModStrings.get(ModStrings.FOOTER));
        footer.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        footer.setTextColor(p.sub);
        footer.setGravity(Gravity.CENTER);
        footer.setPadding(dp(activity, 16), dp(activity, 20), dp(activity, 16), 0);
        content.addView(footer);

        content.addView(donateButton(activity));

        showScreen(activity, p, dark, "Mod Settings", content);
    }

    // ---- Channel card and "About this Mod" ------------------------------------------------------

    private static final int BRAND_GREEN = 0xFF5CF04A;
    private static final int BRAND_STROKE = 0xFF2F7A26;

    private static void openLink(Context context, String url) {
        try {
            android.content.Intent intent = new android.content.Intent(
                    android.content.Intent.ACTION_VIEW, android.net.Uri.parse(url));
            intent.addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(intent);
        } catch (Throwable t) {
            Toast.makeText(context, ModStrings.get(ModStrings.OPEN_FAIL), Toast.LENGTH_SHORT).show();
        }
    }

    /** The channel card: logo, name, app + version, social buttons and the "About this Mod" button. */
    private static View channelCard(Activity activity) {
        ModInfo.Info info = ModInfo.read(activity);
        LinearLayout card = new LinearLayout(activity);
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setGravity(Gravity.CENTER_VERTICAL);
        int pad = dp(activity, 14);
        card.setPadding(pad, pad, pad, pad);
        GradientDrawable bg = new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                new int[]{0xFF10200F, 0xFF080C08});
        bg.setCornerRadius(dp(activity, 22));
        bg.setStroke(Math.max(1, dp(activity, 1)), BRAND_STROKE);
        card.setBackground(bg);
        LinearLayout.LayoutParams cardLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        cardLp.topMargin = dp(activity, 4);
        card.setLayoutParams(cardLp);

        android.widget.ImageView logo = new android.widget.ImageView(activity);
        logo.setImageBitmap(ModLogo.bitmap());
        logo.setScaleType(android.widget.ImageView.ScaleType.FIT_CENTER);
        LinearLayout.LayoutParams logoLp = new LinearLayout.LayoutParams(dp(activity, 76), dp(activity, 76));
        logoLp.rightMargin = dp(activity, 12);
        logoLp.gravity = Gravity.TOP;
        card.addView(logo, logoLp);

        LinearLayout column = new LinearLayout(activity);
        column.setOrientation(LinearLayout.VERTICAL);

        LinearLayout nameRow = new LinearLayout(activity);
        nameRow.setGravity(Gravity.CENTER_VERTICAL);
        TextView name = new TextView(activity);
        name.setText("Wagg13 Mods");
        name.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20);
        name.setTypeface(Typeface.DEFAULT_BOLD);
        name.setTextColor(0xFFF5F5F5);
        nameRow.addView(name);
        TextView verified = new TextView(activity);
        verified.setText("✓");
        verified.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
        verified.setTypeface(Typeface.DEFAULT_BOLD);
        verified.setTextColor(0xFF06130A);
        verified.setGravity(Gravity.CENTER);
        GradientDrawable badge = new GradientDrawable();
        badge.setShape(GradientDrawable.OVAL);
        badge.setColor(0xFF22D3A0);
        verified.setBackground(badge);
        LinearLayout.LayoutParams vlp = new LinearLayout.LayoutParams(dp(activity, 18), dp(activity, 18));
        vlp.leftMargin = dp(activity, 6);
        nameRow.addView(verified, vlp);
        column.addView(nameRow);

        TextView version = new TextView(activity);
        version.setText(ModInfo.APP_NAME + " • v" + info.versionName);
        version.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        version.setTextColor(0xFFA8B0A8);
        version.setPadding(0, dp(activity, 2), 0, dp(activity, 8));
        column.addView(version);

        LinearLayout socials = new LinearLayout(activity);
        socials.setOrientation(LinearLayout.HORIZONTAL);
        socials.addView(chip(activity, IconView.TELEGRAM, "Telegram", ModInfo.TELEGRAM), chipLp(activity, true));
        socials.addView(chip(activity, IconView.GITHUB, "GitHub", ModInfo.GITHUB), chipLp(activity, true));
        socials.addView(chip(activity, IconView.REDDIT, "Reddit", ModInfo.REDDIT), chipLp(activity, false));
        column.addView(socials, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        View about = chip(activity, IconView.INFO, ModStrings.get(ModStrings.ABOUT_BTN), null);
        about.setOnClickListener(v -> showAbout(activity));
        LinearLayout.LayoutParams alp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        alp.topMargin = dp(activity, 6);
        column.addView(about, alp);

        card.addView(column, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        return card;
    }

    /** "Donate" button (Buy Me a Coffee) shown at the end of Mod Settings. */
    private static View donateButton(Activity activity) {
        LinearLayout button = new LinearLayout(activity);
        button.setOrientation(LinearLayout.HORIZONTAL);
        button.setGravity(Gravity.CENTER_VERTICAL);
        button.setPadding(dp(activity, 16), dp(activity, 14), dp(activity, 16), dp(activity, 14));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(0xFFFFDD00);
        bg.setCornerRadius(dp(activity, 16));
        button.setBackground(bg);

        TextView cup = new TextView(activity);
        cup.setText("\u2615");
        cup.setTextSize(TypedValue.COMPLEX_UNIT_SP, 26);
        cup.setPadding(0, 0, dp(activity, 12), 0);
        button.addView(cup);

        LinearLayout texts = new LinearLayout(activity);
        texts.setOrientation(LinearLayout.VERTICAL);
        TextView title = new TextView(activity);
        title.setText(ModStrings.get(ModStrings.DONATE_T));
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setTextColor(0xFF1A1A1A);
        texts.addView(title);
        TextView sub = new TextView(activity);
        sub.setText(ModStrings.get(ModStrings.DONATE_D));
        sub.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        sub.setTextColor(0xFF4A4300);
        sub.setPadding(0, dp(activity, 2), 0, 0);
        texts.addView(sub);
        button.addView(texts, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView chevron = new TextView(activity);
        chevron.setText("\u203A");
        chevron.setTextSize(TypedValue.COMPLEX_UNIT_SP, 26);
        chevron.setTextColor(0xFF1A1A1A);
        button.addView(chevron);

        button.setOnClickListener(v -> openLink(activity, ModInfo.DONATE));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = dp(activity, 20);
        button.setLayoutParams(lp);
        return button;
    }

    private static LinearLayout.LayoutParams chipLp(Context c, boolean gap) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        if (gap) lp.rightMargin = dp(c, 6);
        return lp;
    }

    private static View chip(Activity activity, int icon, String label, String url) {
        LinearLayout chip = new LinearLayout(activity);
        chip.setOrientation(LinearLayout.HORIZONTAL);
        chip.setGravity(Gravity.CENTER);
        chip.setPadding(dp(activity, 6), dp(activity, 7), dp(activity, 6), dp(activity, 7));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(0xFF132A12);
        bg.setCornerRadius(dp(activity, 18));
        bg.setStroke(Math.max(1, dp(activity, 1)), BRAND_STROKE);
        chip.setBackground(bg);
        IconView iv = new IconView(activity, icon, BRAND_GREEN);
        chip.addView(iv, new LinearLayout.LayoutParams(dp(activity, 15), dp(activity, 15)));
        TextView text = new TextView(activity);
        text.setText(label);
        text.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        text.setTypeface(Typeface.DEFAULT_BOLD);
        text.setTextColor(BRAND_GREEN);
        text.setSingleLine(true);
        text.setPadding(dp(activity, 5), 0, 0, 0);
        chip.addView(text);
        if (url != null) chip.setOnClickListener(v -> openLink(activity, url));
        return chip;
    }

    /** Small vector-like icons drawn with Path, so no image resources are needed. */
    private static final class IconView extends View {
        static final int TELEGRAM = 0, GITHUB = 1, REDDIT = 2, INFO = 3;
        private final int type;
        private final android.graphics.Paint paint = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
        private final android.graphics.Path path = new android.graphics.Path();

        IconView(Context context, int type, int color) {
            super(context);
            this.type = type;
            paint.setColor(color);
        }

        @Override
        protected void onDraw(android.graphics.Canvas canvas) {
            float w = getWidth(), h = getHeight();
            path.reset();
            path.setFillType(android.graphics.Path.FillType.EVEN_ODD);
            paint.setStyle(android.graphics.Paint.Style.FILL);
            switch (type) {
                case TELEGRAM:
                    path.moveTo(.04f * w, .50f * h);
                    path.lineTo(.96f * w, .10f * h);
                    path.lineTo(.78f * w, .90f * h);
                    path.lineTo(.50f * w, .68f * h);
                    path.lineTo(.38f * w, .84f * h);
                    path.lineTo(.36f * w, .62f * h);
                    path.lineTo(.84f * w, .26f * h);
                    path.lineTo(.30f * w, .56f * h);
                    path.close();
                    canvas.drawPath(path, paint);
                    break;
                case GITHUB:
                    path.addCircle(.5f * w, .58f * h, .38f * w, android.graphics.Path.Direction.CW);
                    path.moveTo(.12f * w, .12f * h); path.lineTo(.40f * w, .24f * h); path.lineTo(.14f * w, .44f * h); path.close();
                    path.moveTo(.88f * w, .12f * h); path.lineTo(.60f * w, .24f * h); path.lineTo(.86f * w, .44f * h); path.close();
                    path.addCircle(.37f * w, .56f * h, .07f * w, android.graphics.Path.Direction.CW);
                    path.addCircle(.63f * w, .56f * h, .07f * w, android.graphics.Path.Direction.CW);
                    canvas.drawPath(path, paint);
                    break;
                case REDDIT:
                    path.addOval(new android.graphics.RectF(.08f * w, .34f * h, .92f * w, .92f * h),
                            android.graphics.Path.Direction.CW);
                    path.addCircle(.08f * w, .52f * h, .09f * w, android.graphics.Path.Direction.CW);
                    path.addCircle(.92f * w, .52f * h, .09f * w, android.graphics.Path.Direction.CW);
                    path.addCircle(.78f * w, .14f * h, .09f * w, android.graphics.Path.Direction.CW);
                    path.addCircle(.34f * w, .62f * h, .07f * w, android.graphics.Path.Direction.CW);
                    path.addCircle(.66f * w, .62f * h, .07f * w, android.graphics.Path.Direction.CW);
                    canvas.drawPath(path, paint);
                    paint.setStyle(android.graphics.Paint.Style.STROKE);
                    paint.setStrokeWidth(.07f * w);
                    canvas.drawLine(.52f * w, .34f * h, .60f * w, .14f * h, paint);
                    canvas.drawLine(.60f * w, .14f * h, .78f * w, .14f * h, paint);
                    break;
                default:
                    paint.setStyle(android.graphics.Paint.Style.STROKE);
                    paint.setStrokeWidth(.09f * w);
                    paint.setStrokeCap(android.graphics.Paint.Cap.ROUND);
                    canvas.drawCircle(.5f * w, .5f * h, .43f * w, paint);
                    canvas.drawLine(.5f * w, .46f * h, .5f * w, .72f * h, paint);
                    paint.setStyle(android.graphics.Paint.Style.FILL);
                    canvas.drawCircle(.5f * w, .29f * h, .06f * w, paint);
            }
        }
    }

    private static View infoRow(Activity activity, Palette p, String label, String value, String url) {
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.VERTICAL);
        row.setPadding(dp(activity, 16), dp(activity, 12), dp(activity, 16), dp(activity, 12));
        TextView l = new TextView(activity);
        l.setText(label);
        l.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        l.setTextColor(p.sub);
        row.addView(l);
        TextView v = new TextView(activity);
        v.setText(value == null || value.isEmpty() ? ModStrings.get(ModStrings.UNKNOWN) : value);
        v.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        v.setTextColor(url != null ? p.accent : p.text);
        v.setPadding(0, dp(activity, 2), 0, 0);
        if (url == null) v.setTextIsSelectable(true);
        row.addView(v);
        if (url != null) row.setOnClickListener(x -> openLink(activity, url));
        return row;
    }

    private static void showAbout(Activity activity) {
        boolean dark = (activity.getResources().getConfiguration().uiMode
                & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
        Palette p = new Palette(dark);
        ModInfo.Info info = ModInfo.read(activity);
        String apkUrl = ModInfo.baseApkUrl(info.versionName);

        LinearLayout content = new LinearLayout(activity);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(activity, 16), dp(activity, 8), dp(activity, 16), dp(activity, 32));

        content.addView(section(activity, p, ModStrings.get(ModStrings.SEC_MOD)));
        LinearLayout mod = card(activity, p);
        mod.addView(infoRow(activity, p, ModStrings.get(ModStrings.MOD_VERSION), ModInfo.MOD_VERSION, null));
        mod.addView(divider0(activity, p));
        mod.addView(infoRow(activity, p, ModStrings.get(ModStrings.CHANNEL), ModInfo.channelName(), null));
        mod.addView(divider0(activity, p));
        mod.addView(infoRow(activity, p, ModStrings.get(ModStrings.BUILT), info.builtOn, null));
        content.addView(mod);

        content.addView(section(activity, p, ModStrings.get(ModStrings.SEC_APK)));
        LinearLayout apk = card(activity, p);
        apk.addView(infoRow(activity, p, ModStrings.get(ModStrings.BASE_VERSION),
                ModInfo.APP_NAME + " " + info.versionName, null));
        apk.addView(divider0(activity, p));
        apk.addView(infoRow(activity, p, ModStrings.get(ModStrings.BASE_CODE), info.versionCode, null));
        apk.addView(divider0(activity, p));
        apk.addView(infoRow(activity, p, ModStrings.get(ModStrings.PKG), info.packageName, null));
        apk.addView(divider0(activity, p));
        apk.addView(infoRow(activity, p, ModStrings.get(ModStrings.GET_APK), "APKMirror ›", apkUrl));
        content.addView(apk);

        content.addView(section(activity, p, ModStrings.get(ModStrings.SEC_COMPAT)));
        LinearLayout compat = card(activity, p);
        compat.addView(infoRow(activity, p, ModStrings.get(ModStrings.ABI), info.abis, null));
        compat.addView(divider0(activity, p));
        compat.addView(infoRow(activity, p, ModStrings.get(ModStrings.MIN_SDK), info.minSdk, null));
        compat.addView(divider0(activity, p));
        compat.addView(infoRow(activity, p, ModStrings.get(ModStrings.TARGET_SDK), info.targetSdk, null));
        compat.addView(divider0(activity, p));
        compat.addView(infoRow(activity, p, ModStrings.get(ModStrings.DPI), ModInfo.BASE_DPI, null));
        compat.addView(divider0(activity, p));
        compat.addView(infoRow(activity, p, ModStrings.get(ModStrings.DEVICE),
                info.device + " · " + info.density, null));
        content.addView(compat);

        content.addView(section(activity, p, ModStrings.get(ModStrings.SEC_LINKS)));
        LinearLayout links = card(activity, p);
        links.addView(infoRow(activity, p, "Telegram", ModInfo.TELEGRAM, ModInfo.TELEGRAM));
        links.addView(divider0(activity, p));
        links.addView(infoRow(activity, p, "GitHub", ModInfo.GITHUB, ModInfo.GITHUB));
        links.addView(divider0(activity, p));
        links.addView(infoRow(activity, p, "Reddit", ModInfo.REDDIT, ModInfo.REDDIT));
        content.addView(links);

        TextView copy = new TextView(activity);
        copy.setText(ModStrings.get(ModStrings.COPY));
        copy.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        copy.setTypeface(Typeface.DEFAULT_BOLD);
        copy.setTextColor(Color.WHITE);
        copy.setGravity(Gravity.CENTER);
        GradientDrawable copyBg = new GradientDrawable();
        copyBg.setColor(p.accent);
        copyBg.setCornerRadius(dp(activity, 14));
        copy.setBackground(copyBg);
        copy.setPadding(0, dp(activity, 14), 0, dp(activity, 14));
        copy.setOnClickListener(v -> {
            try {
                String text = ModInfo.APP_NAME + " " + info.versionName + " (" + info.versionCode + ")\n"
                        + "Mod " + ModInfo.MOD_VERSION + " [" + ModInfo.CHANNEL + "] " + info.builtOn + "\n"
                        + info.packageName + "\nABI: " + info.abis + "\nmin " + info.minSdk
                        + " / target " + info.targetSdk + " / " + ModInfo.BASE_DPI + "\n"
                        + info.device + " · " + info.density + "\n" + apkUrl;
                android.content.ClipboardManager cm = (android.content.ClipboardManager)
                        activity.getSystemService(Context.CLIPBOARD_SERVICE);
                cm.setPrimaryClip(android.content.ClipData.newPlainText("Mod Settings", text));
                Toast.makeText(activity, ModStrings.get(ModStrings.COPIED), Toast.LENGTH_SHORT).show();
            } catch (Throwable t) {
                Log.e(TAG, "copy info", t);
            }
        });
        LinearLayout.LayoutParams copyLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        copyLp.topMargin = dp(activity, 24);
        content.addView(copy, copyLp);

        TextView footer = new TextView(activity);
        footer.setText(ModStrings.get(ModStrings.MADE_BY));
        footer.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        footer.setTextColor(p.sub);
        footer.setGravity(Gravity.CENTER);
        footer.setPadding(0, dp(activity, 16), 0, 0);
        content.addView(footer);

        showScreen(activity, p, dark, ModStrings.get(ModStrings.ABOUT_TITLE), content);
    }

    /** Divider of the info lists: full width, no icon column to skip. */
    private static View divider0(Context c, Palette p) {
        View v = new View(c);
        v.setBackgroundColor(p.divider);
        v.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, dp(c, 1) / 2)));
        return v;
    }

    /** Full-screen page with an app bar (back arrow + title) around a scrolling content column. */
    private static Dialog showScreen(Activity activity, Palette p, boolean dark, String titleText,
                                     LinearLayout content) {
        Dialog dialog = new Dialog(activity, android.R.style.Theme_Material_NoActionBar);
        Window window = dialog.getWindow();

        LinearLayout root = new LinearLayout(activity);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(p.bg);
        root.setFitsSystemWindows(true);

        // App bar: back arrow + title.
        LinearLayout bar = new LinearLayout(activity);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setPadding(dp(activity, 4), dp(activity, 4), dp(activity, 16), dp(activity, 4));
        TextView back = new TextView(activity);
        back.setText("←");
        back.setTextSize(TypedValue.COMPLEX_UNIT_SP, 24);
        back.setTextColor(p.text);
        back.setGravity(Gravity.CENTER);
        back.setContentDescription("Back");
        back.setOnClickListener(v -> dialog.dismiss());
        bar.addView(back, new LinearLayout.LayoutParams(dp(activity, 48), dp(activity, 48)));
        TextView title = new TextView(activity);
        title.setText(titleText);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setTextColor(p.text);
        bar.addView(title, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        root.addView(bar, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        ScrollView scroll = new ScrollView(activity);
        scroll.setFillViewport(false);
        scroll.addView(content);
        root.addView(scroll, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        dialog.setContentView(root, new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        if (window != null) {
            window.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
            window.setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(p.bg));
            window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
            window.setStatusBarColor(p.bg);
            window.setNavigationBarColor(p.bg);
            View decor = window.getDecorView();
            int flags = decor.getSystemUiVisibility();
            if (!dark) {
                flags |= View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
                if (android.os.Build.VERSION.SDK_INT >= 26) flags |= View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
            }
            decor.setSystemUiVisibility(flags);
        }
        dialog.show();
        return dialog;
    }

    private static TextView section(Context c, Palette p, String label) {
        TextView v = new TextView(c);
        v.setText(label.toUpperCase(Locale.getDefault()));
        v.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        v.setTypeface(Typeface.DEFAULT_BOLD);
        v.setLetterSpacing(0.08f);
        v.setTextColor(p.sub);
        v.setPadding(dp(c, 8), dp(c, 20), 0, dp(c, 8));
        return v;
    }

    private static LinearLayout card(Context c, Palette p) {
        LinearLayout card = new LinearLayout(c);
        card.setOrientation(LinearLayout.VERTICAL);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(p.card);
        bg.setCornerRadius(dp(c, 16));
        card.setBackground(bg);
        return card;
    }

    private static View divider(Context c, Palette p) {
        View v = new View(c);
        v.setBackgroundColor(p.divider);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, dp(c, 1) / 2));
        lp.leftMargin = dp(c, 68);
        v.setLayoutParams(lp);
        return v;
    }

    private static View row(Context c, Palette p, String icon, String title, String subtitle,
                            String key, boolean def) {
        LinearLayout row = new LinearLayout(c);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(c, 16), dp(c, 14), dp(c, 16), dp(c, 14));

        TextView badge = new TextView(c);
        badge.setText(icon);
        badge.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18);
        badge.setGravity(Gravity.CENTER);
        GradientDrawable circle = new GradientDrawable();
        circle.setShape(GradientDrawable.OVAL);
        circle.setColor(p.bg);
        badge.setBackground(circle);
        LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(dp(c, 40), dp(c, 40));
        blp.rightMargin = dp(c, 12);
        row.addView(badge, blp);

        LinearLayout texts = new LinearLayout(c);
        texts.setOrientation(LinearLayout.VERTICAL);
        TextView tv = new TextView(c);
        tv.setText(title);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        tv.setTypeface(Typeface.DEFAULT_BOLD);
        tv.setTextColor(p.text);
        texts.addView(tv);
        TextView sv = new TextView(c);
        sv.setText(subtitle);
        sv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        sv.setTextColor(p.sub);
        sv.setPadding(0, dp(c, 2), 0, 0);
        texts.addView(sv);
        LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        tlp.rightMargin = dp(c, 12);
        row.addView(texts, tlp);

        Switch sw = new Switch(c);
        sw.setShowText(false);
        int[][] states = {{android.R.attr.state_checked}, {}};
        sw.setThumbTintList(new ColorStateList(states, new int[]{Color.WHITE, Color.WHITE}));
        sw.setTrackTintList(new ColorStateList(states, new int[]{p.accent, p.trackOff}));
        sw.setChecked(flag(key, def));
        sw.setOnCheckedChangeListener((button, checked) -> {
            try {
                c.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putBoolean(key, checked).apply();
                InstantsGalleryHelper.refreshVisibility();
            } catch (Throwable e) {
                Log.e(TAG, "Unable to save setting " + key, e);
                Toast.makeText(c, ModStrings.get(ModStrings.SAVE_FAIL),
                        Toast.LENGTH_SHORT).show();
            }
        });
        row.addView(sw);
        row.setOnClickListener(v -> sw.toggle());
        return row;
    }

    private static int dp(Context context, int value) {
        return Math.round(value * context.getResources().getDisplayMetrics().density);
    }

    private static Context appContext() {
        try {
            Class<?> thread = Class.forName("android.app.ActivityThread");
            Method method = thread.getDeclaredMethod("currentApplication");
            method.setAccessible(true);
            Object app = method.invoke(null);
            return app instanceof Context ? (Context) app : null;
        } catch (Throwable ignored) {
            Activity activity = activityRef.get();
            return activity != null ? activity.getApplicationContext() : null;
        }
    }
}
