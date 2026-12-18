package app.morphe.extension.tinder.patches;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageInfo;
import android.content.res.Configuration;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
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
import android.widget.TextView;
import android.widget.Toast;

import java.lang.ref.WeakReference;
import java.text.DateFormat;
import java.util.Date;
import java.util.Enumeration;
import java.util.Locale;
import java.util.Set;
import java.util.TreeSet;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

/**
 * "MOD Config": botão pílula azul no topo de My Preferences (antes das linhas de
 * descoberta) que abre o menu do mod, no mesmo estilo do Mod Settings do Instants.
 * Instalado pelo hook em SettingsActivity.onCreate; a inserção é adiada por post
 * porque, nesse ponto, o layout ainda não foi inflado.
 */
public final class TinderModConfig {
    private static final String TAG = "TinderModConfig";
    private static final String PILL_TAG = "wagg13_mod_config_pill";
    private static final int MAX_TRIES = 40;

    private static volatile WeakReference<Activity> activityRef = new WeakReference<>(null);

    private TinderModConfig() {
    }

    /** Chamado pelo hook no início de SettingsActivity.onCreate. */
    public static void install(Object activityObj) {
        if (!(activityObj instanceof Activity)) return;
        Activity activity = (Activity) activityObj;
        activityRef = new WeakReference<>(activity);
        try {
            View decor = activity.getWindow().getDecorView();
            if (decor == null) return;
            decor.post(() -> tryInsert(activity, decor, 0));
        } catch (Throwable t) {
            Log.e(TAG, "install", t);
        }
    }

    private static void tryInsert(Activity activity, View decor, int attempt) {
        try {
            if (activity.isFinishing() || activity.isDestroyed()) return;
            Context context = activity;
            int linearId = context.getResources().getIdentifier(
                    "linearContainer", "id", context.getPackageName());
            int discoveryId = context.getResources().getIdentifier(
                    "discoverySettingsContainer", "id", context.getPackageName());
            if (linearId == 0 || discoveryId == 0) return;
            View linear = decor.findViewById(linearId);
            View discovery = decor.findViewById(discoveryId);
            if (linear == null || discovery == null || !(linear instanceof ViewGroup)) {
                if (attempt < MAX_TRIES) {
                    decor.postDelayed(() -> tryInsert(activity, decor, attempt + 1), 120);
                }
                return;
            }
            ViewGroup parent = (ViewGroup) linear;
            for (int i = 0; i < parent.getChildCount(); i++) {
                if (PILL_TAG.equals(parent.getChildAt(i).getTag())) return;
            }
            int index = parent.indexOfChild(discovery);
            if (index < 0) index = parent.getChildCount();
            parent.addView(pill(activity), index, pillLp(activity));
        } catch (Throwable t) {
            Log.e(TAG, "tryInsert", t);
        }
    }

    // ---- Botão (referência: pílula azul, alinhada à esquerda com o conteúdo) ---------------

    private static LinearLayout.LayoutParams pillLp(Context c) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.gravity = Gravity.START;
        // O linearContainer já dá o recuo lateral do conteúdo (48px medidos no aparelho);
        // margem esquerda aqui duplicaria o recuo e desalinharia o botão das linhas abaixo.
        lp.leftMargin = 0;
        lp.rightMargin = dp(c, 16);
        lp.topMargin = dp(c, 12);
        lp.bottomMargin = dp(c, 10);
        return lp;
    }

    private static View pill(Activity activity) {
        LinearLayout pill = new LinearLayout(activity);
        pill.setOrientation(LinearLayout.HORIZONTAL);
        pill.setGravity(Gravity.CENTER_VERTICAL);
        pill.setTag(PILL_TAG);
        pill.setPadding(dp(activity, 16), dp(activity, 8), dp(activity, 14), dp(activity, 8));
        GradientDrawable bg = new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                new int[]{0xFF1A8CFF, 0xFF0A66E8});
        bg.setCornerRadius(dp(activity, 24));
        pill.setBackground(bg);
        pill.setClickable(true);
        pill.setFocusable(true);
        pill.setContentDescription("MOD Config");

        pill.addView(new SlidersIcon(activity),
                new LinearLayout.LayoutParams(dp(activity, 18), dp(activity, 18)));

        TextView label = new TextView(activity);
        label.setText("MOD Config");
        label.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        label.setTypeface(Typeface.DEFAULT_BOLD);
        label.setTextColor(Color.WHITE);
        LinearLayout.LayoutParams labelLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        labelLp.leftMargin = dp(activity, 8);
        labelLp.rightMargin = dp(activity, 6);
        pill.addView(label, labelLp);

        TextView chevron = new TextView(activity);
        chevron.setText("\u203A");
        chevron.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18);
        chevron.setTypeface(Typeface.DEFAULT_BOLD);
        chevron.setTextColor(Color.WHITE);
        pill.addView(chevron);

        pill.setOnClickListener(v -> open());
        return pill;
    }

    /** Ícone de sliders (três trilhas com botões), desenhado em branco sobre o azul. */
    private static final class SlidersIcon extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

        SlidersIcon(Context context) {
            super(context);
            paint.setColor(Color.WHITE);
            paint.setStrokeCap(Paint.Cap.ROUND);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            float w = getWidth(), h = getHeight();
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(0.09f * w);
            float[] ys = {0.25f * h, 0.5f * h, 0.75f * h};
            float[] knobs = {0.65f * w, 0.35f * w, 0.55f * w};
            for (int i = 0; i < ys.length; i++) {
                canvas.drawLine(0.08f * w, ys[i], 0.92f * w, ys[i], paint);
            }
            paint.setStyle(Paint.Style.FILL);
            for (int i = 0; i < ys.length; i++) {
                canvas.drawCircle(knobs[i], ys[i], 0.11f * w, paint);
            }
        }
    }

    // ---- Menu (mesmo esqueleto do Mod Settings do Instants) -------------------------------

    private static final int BRAND_GREEN = 0xFF5CF04A;
    private static final int BRAND_STROKE = 0xFF2F7A26;
    private static final String MOD_VERSION = "1.8.0";
    private static final String TELEGRAM = "https://t.me/wagg13mods";
    private static final String GITHUB = "https://github.com/WaggBR?tab=repositories";
    private static final String REDDIT = "https://www.reddit.com/user/Wagg13/";
    private static final String DONATE = "https://buymeacoffee.com/wagg13";

    private static final class Palette {
        final int bg, card, text, sub, divider, accent;

        Palette(boolean dark) {
            bg = dark ? 0xFF000000 : 0xFFFFFFFF;
            card = dark ? 0xFF1C1C1E : 0xFFF2F2F5;
            text = dark ? 0xFFF5F5F5 : 0xFF000000;
            sub = dark ? 0xFFA8A8A8 : 0xFF737373;
            divider = dark ? 0xFF2C2C2E : 0xFFDBDBDB;
            accent = 0xFF0095F6;
        }
    }

    /** Abre o menu do mod (também usado pelo clique do botão). */
    public static void open() {
        Activity activity = activityRef.get();
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            return;
        }
        boolean dark = (activity.getResources().getConfiguration().uiMode
                & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
        Palette p = new Palette(dark);

        LinearLayout content = new LinearLayout(activity);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(activity, 16), dp(activity, 8), dp(activity, 16), dp(activity, 32));

        content.addView(channelCard(activity));

        content.addView(section(activity, p, "About"));
        LinearLayout about = card(activity, p);
        about.addView(infoRow(activity, p, "Mod version", MOD_VERSION, null));
        about.addView(divider0(activity, p));
        Info info = Info.read(activity);
        about.addView(infoRow(activity, p, "Tinder version",
                "Tinder " + info.versionName, null));
        about.addView(divider0(activity, p));
        about.addView(infoRow(activity, p, "Package", info.packageName, null));
        content.addView(about);

        content.addView(section(activity, p, "Compatibility"));
        LinearLayout compat = card(activity, p);
        compat.addView(infoRow(activity, p, "ABIs", info.abis, null));
        compat.addView(divider0(activity, p));
        compat.addView(infoRow(activity, p, "Min SDK", info.minSdk, null));
        compat.addView(divider0(activity, p));
        compat.addView(infoRow(activity, p, "Target SDK", info.targetSdk, null));
        compat.addView(divider0(activity, p));
        compat.addView(infoRow(activity, p, "Device", info.device + " \u00B7 " + info.density, null));
        content.addView(compat);

        content.addView(section(activity, p, "Links"));
        LinearLayout links = card(activity, p);
        links.addView(infoRow(activity, p, "Telegram", TELEGRAM, TELEGRAM));
        links.addView(divider0(activity, p));
        links.addView(infoRow(activity, p, "GitHub", GITHUB, GITHUB));
        links.addView(divider0(activity, p));
        links.addView(infoRow(activity, p, "Reddit", REDDIT, REDDIT));
        content.addView(links);

        TextView footer = new TextView(activity);
        footer.setText("Made by Wagg13");
        footer.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        footer.setTextColor(p.sub);
        footer.setGravity(Gravity.CENTER);
        footer.setPadding(dp(activity, 16), dp(activity, 20), dp(activity, 16), 0);
        content.addView(footer);

        content.addView(donateButton(activity));
        showScreen(activity, p, dark, "MOD Config", content);
    }

    private static void openLink(Context context, String url) {
        try {
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(intent);
        } catch (Throwable t) {
            Toast.makeText(context, "Could not open link", Toast.LENGTH_SHORT).show();
        }
    }

    private static View channelCard(Activity activity) {
        Info info = Info.read(activity);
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
        logo.setImageBitmap(TinderModLogo.bitmap());
        logo.setScaleType(android.widget.ImageView.ScaleType.CENTER_CROP);
        logo.setClipToOutline(true);
        logo.setOutlineProvider(new android.view.ViewOutlineProvider() {
            @Override
            public void getOutline(View view, android.graphics.Outline outline) {
                outline.setOval(0, 0, view.getWidth(), view.getHeight());
            }
        });
        LinearLayout.LayoutParams logoLp = new LinearLayout.LayoutParams(
                dp(activity, 72), dp(activity, 72));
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
        verified.setText("\u2713");
        verified.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
        verified.setTypeface(Typeface.DEFAULT_BOLD);
        verified.setTextColor(0xFF06130A);
        verified.setGravity(Gravity.CENTER);
        GradientDrawable badge = new GradientDrawable();
        badge.setShape(GradientDrawable.OVAL);
        badge.setColor(0xFF22D3A0);
        verified.setBackground(badge);
        LinearLayout.LayoutParams vlp = new LinearLayout.LayoutParams(
                dp(activity, 18), dp(activity, 18));
        vlp.leftMargin = dp(activity, 6);
        nameRow.addView(verified, vlp);
        column.addView(nameRow);

        TextView version = new TextView(activity);
        version.setText("Tinder \u2022 v" + info.versionName);
        version.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        version.setTextColor(0xFFA8B0A8);
        version.setPadding(0, dp(activity, 2), 0, dp(activity, 8));
        column.addView(version);

        LinearLayout socials = new LinearLayout(activity);
        socials.setOrientation(LinearLayout.HORIZONTAL);
        socials.addView(socialChip(activity, "Telegram", TELEGRAM), chipLp(activity, true));
        socials.addView(socialChip(activity, "GitHub", GITHUB), chipLp(activity, true));
        socials.addView(socialChip(activity, "Reddit", REDDIT), chipLp(activity, false));
        column.addView(socials, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        card.addView(column, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        return card;
    }

    private static LinearLayout.LayoutParams chipLp(Context c, boolean gap) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        if (gap) lp.rightMargin = dp(c, 6);
        return lp;
    }

    private static View socialChip(Activity activity, String label, String url) {
        TextView chip = new TextView(activity);
        chip.setText(label);
        chip.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        chip.setTypeface(Typeface.DEFAULT_BOLD);
        chip.setTextColor(BRAND_GREEN);
        chip.setGravity(Gravity.CENTER);
        chip.setSingleLine(true);
        chip.setPadding(dp(activity, 6), dp(activity, 7), dp(activity, 6), dp(activity, 7));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(0xFF132A12);
        bg.setCornerRadius(dp(activity, 18));
        bg.setStroke(Math.max(1, dp(activity, 1)), BRAND_STROKE);
        chip.setBackground(bg);
        chip.setClickable(true);
        chip.setOnClickListener(v -> openLink(activity, url));
        return chip;
    }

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
        title.setText("Buy me a coffee");
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setTextColor(0xFF1A1A1A);
        texts.addView(title);
        TextView sub = new TextView(activity);
        sub.setText("Support the development of this mod");
        sub.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        sub.setTextColor(0xFF4A4300);
        sub.setPadding(0, dp(activity, 2), 0, 0);
        texts.addView(sub);
        button.addView(texts, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView chevron = new TextView(activity);
        chevron.setText("\u203A");
        chevron.setTextSize(TypedValue.COMPLEX_UNIT_SP, 26);
        chevron.setTextColor(0xFF1A1A1A);
        button.addView(chevron);

        button.setOnClickListener(v -> openLink(activity, DONATE));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = dp(activity, 20);
        button.setLayoutParams(lp);
        return button;
    }

    private static View infoRow(Activity activity, Palette p, String label,
                                String value, String url) {
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.VERTICAL);
        row.setPadding(dp(activity, 16), dp(activity, 12), dp(activity, 16), dp(activity, 12));
        TextView l = new TextView(activity);
        l.setText(label);
        l.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        l.setTextColor(p.sub);
        row.addView(l);
        TextView v = new TextView(activity);
        v.setText(value == null || value.isEmpty() ? "Unknown" : value);
        v.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        v.setTextColor(url != null ? p.accent : p.text);
        v.setPadding(0, dp(activity, 2), 0, 0);
        if (url == null) v.setTextIsSelectable(true);
        row.addView(v);
        if (url != null) row.setOnClickListener(x -> openLink(activity, url));
        return row;
    }

    /** Full-screen page with an app bar (back arrow + title) around a scrolling column. */
    private static Dialog showScreen(Activity activity, Palette p, boolean dark,
                                     String titleText, LinearLayout content) {
        Dialog dialog = new Dialog(activity, android.R.style.Theme_Material_NoActionBar);
        Window window = dialog.getWindow();

        LinearLayout root = new LinearLayout(activity);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(p.bg);
        root.setFitsSystemWindows(true);

        LinearLayout bar = new LinearLayout(activity);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setPadding(dp(activity, 4), dp(activity, 4), dp(activity, 16), dp(activity, 4));
        TextView back = new TextView(activity);
        back.setText("\u2190");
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
        bar.addView(title, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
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
            window.setLayout(ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT);
            window.setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(p.bg));
            window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
            window.setStatusBarColor(p.bg);
            window.setNavigationBarColor(p.bg);
            View decor = window.getDecorView();
            int flags = decor.getSystemUiVisibility();
            if (!dark) {
                flags |= View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
                if (Build.VERSION.SDK_INT >= 26) {
                    flags |= View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
                }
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

    private static View divider0(Context c, Palette p) {
        View v = new View(c);
        v.setBackgroundColor(p.divider);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, dp(c, 1) / 2));
        lp.leftMargin = dp(c, 16);
        v.setLayoutParams(lp);
        return v;
    }

    private static int dp(Context context, int value) {
        return Math.round(value * context.getResources().getDisplayMetrics().density);
    }

    /** Facts about the installed Tinder build, read at runtime. */
    private static final class Info {
        String packageName = "";
        String versionName = "";
        String minSdk = "";
        String targetSdk = "";
        String abis = "";
        String device = "";
        String density = "";

        static Info read(Context context) {
            Info info = new Info();
            info.packageName = context.getPackageName();
            info.device = "Android " + Build.VERSION.RELEASE + " (API " + Build.VERSION.SDK_INT
                    + ") \u00B7 " + (Build.SUPPORTED_ABIS.length > 0
                    ? Build.SUPPORTED_ABIS[0] : "?");
            info.density = context.getResources().getDisplayMetrics().densityDpi + " dpi";
            try {
                PackageInfo pkg = context.getPackageManager()
                        .getPackageInfo(info.packageName, 0);
                info.versionName = pkg.versionName != null ? pkg.versionName : "";
                ApplicationInfo app = context.getApplicationInfo();
                info.targetSdk = androidName(app.targetSdkVersion);
                if (Build.VERSION.SDK_INT >= 24) info.minSdk = androidName(app.minSdkVersion);
                info.abis = readAbis(app);
            } catch (Throwable ignored) {
            }
            return info;
        }

        private static String readAbis(ApplicationInfo app) {
            Set<String> abis = new TreeSet<>();
            scanAbis(app.sourceDir, abis);
            if (app.splitSourceDirs != null) {
                for (String split : app.splitSourceDirs) scanAbis(split, abis);
            }
            StringBuilder out = new StringBuilder();
            for (String abi : abis) {
                if (out.length() > 0) out.append(", ");
                out.append(abi);
            }
            return out.toString();
        }

        private static void scanAbis(String path, Set<String> abis) {
            if (path == null) return;
            try (ZipFile zip = new ZipFile(path)) {
                Enumeration<? extends ZipEntry> entries = zip.entries();
                while (entries.hasMoreElements()) {
                    String name = entries.nextElement().getName();
                    if (!name.startsWith("lib/")) continue;
                    int end = name.indexOf('/', 4);
                    if (end > 4) abis.add(name.substring(4, end));
                }
            } catch (Throwable ignored) {
            }
        }

        static String androidName(int api) {
            String name;
            switch (api) {
                case 21: name = "5.0"; break;
                case 22: name = "5.1"; break;
                case 23: name = "6.0"; break;
                case 24: name = "7.0"; break;
                case 25: name = "7.1"; break;
                case 26: name = "8.0"; break;
                case 27: name = "8.1"; break;
                case 28: name = "9"; break;
                case 29: name = "10"; break;
                case 30: name = "11"; break;
                case 31: name = "12"; break;
                case 32: name = "12L"; break;
                case 33: name = "13"; break;
                case 34: name = "14"; break;
                case 35: name = "15"; break;
                case 36: name = "16"; break;
                default: name = null;
            }
            return name != null ? "Android " + name + " (API " + api + ")" : "API " + api;
        }
    }
}
