package app.jumpjump.extension;

import android.app.Activity;
import android.app.Dialog;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.util.Log;
import android.view.ContextThemeWrapper;
import android.view.Gravity;
import android.graphics.drawable.RippleDrawable;
import android.view.View;
import android.view.Window;
import android.widget.*;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.IOException;
import java.util.function.Consumer;

import static android.view.ViewGroup.LayoutParams.*;
import static app.jumpjump.extension.ModChangelogSplash.dp;
import static app.jumpjump.extension.ModChangelogSplash.REPO_URL;

final class ModDialog {
    private static final int WHITE = 0xFFF4F7FF, MUTED = 0xFFB3BFD4, BLUE = 0xFF94C4FF;
    private final Activity a;
    private final ModCopy copy;
    private Button update;
    private LinearLayout telegramCard;
    private GradientDrawable telegramBg;

    ModDialog(Activity activity, ModCopy copy) {
        this.a = activity;
        this.copy = copy;
    }

    Dialog build(boolean auto, Consumer<Boolean> toggle, Runnable check) {
        Dialog dialog = new Dialog(a);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setCanceledOnTouchOutside(true);
        LinearLayout card = column();
        card.setLayoutDirection(copy.rtl ? View.LAYOUT_DIRECTION_RTL : View.LAYOUT_DIRECTION_LTR);
        card.setBackground(fill(0xFF111927, 24));
        card.setPadding(px(22), px(20), px(22), px(12));
        card.addView(text("JumpJump MOD", 22, WHITE, true));
        String hostVer = hostVersion();
        TextView meta = text((hostVer.isEmpty() ? "JumpJump" : "JumpJump " + hostVer)
                + "   /   MOD " + PatchUpdateChecker.PATCH_VERSION, 13, MUTED, false);
        meta.setTextDirection(View.TEXT_DIRECTION_LTR);
        meta.setPadding(0, px(3), 0, px(14));
        card.addView(meta);

        ScrollView scroll = new ScrollView(a);
        scroll.setVerticalScrollBarEnabled(false);
        LinearLayout body = column();
        scroll.addView(body);
        card.addView(scroll, new LinearLayout.LayoutParams(MATCH_PARENT, WRAP_CONTENT, 1f));
        update = button("", v -> check.run());
        update.setGravity(Gravity.CENTER);
        update.setBackground(ripple(0xFF20334F));
        body.addView(update);
        telegramCard = buildTelegramCard();
        LinearLayout.LayoutParams tgLp = new LinearLayout.LayoutParams(MATCH_PARENT, WRAP_CONTENT);
        tgLp.topMargin = px(10);
        body.addView(telegramCard, tgLp);
        addNotes(body);
        body.addView(link(copy.text("all"), REPO_URL + "/blob/main/CHANGELOG.md"));
        divider(body);

        LinearLayout features = column();
        try {
            String[] ids = a.getAssets().list("jj_features");
            if (ids != null) for (String id : ids) {
                TextView item = text(copy.text(id), 14, MUTED, false);
                item.setPadding(px(8), px(6), px(8), px(6));
                features.addView(item);
            }
        } catch (IOException e) {
            Log.w("JJ_SPLASH", "Cannot read installed patches", e);
        }
        if (features.getChildCount() > 0) {
            features.setVisibility(View.GONE);
            String title = copy.text("installed") + " (" + features.getChildCount() + ")";
            body.addView(button(title + "  ＋", v -> {
                boolean expand = features.getVisibility() == View.GONE;
                features.setVisibility(expand ? View.VISIBLE : View.GONE);
                ((Button) v).setText(title + (expand ? "  −" : "  ＋"));
            }));
            body.addView(features);
        }
        body.addView(link(copy.text("repo"), REPO_URL,
                BrandIcons.github(a, 20, WHITE)));
        divider(body);
        Switch pref = new Switch(new ContextThemeWrapper(a, android.R.style.Theme_Material_NoActionBar));
        pref.setText(copy.text("auto"));
        pref.setTextSize(14);
        pref.setTextColor(WHITE);
        pref.setSwitchPadding(px(10));
        pref.setMinHeight(px(56));
        pref.setChecked(auto);
        pref.setTrackTintList(new ColorStateList(new int[][]{{android.R.attr.state_checked}, {}},
                new int[]{0xFF345EE1, 0xFF55647D}));
        pref.setThumbTintList(new ColorStateList(new int[][]{{android.R.attr.state_checked}, {}},
                new int[]{BLUE, MUTED}));
        pref.setOnCheckedChangeListener((v, enabled) -> toggle.accept(enabled));
        body.addView(pref);
        Button done = button(copy.text("close"), v -> dialog.dismiss());
        done.setGravity(Gravity.CENTER);
        done.setBackground(ripple(0xFF345EE1));
        done.setTextColor(Color.WHITE);
        card.addView(done);
        Window window = dialog.getWindow();
        window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        window.setDimAmount(0.64f);
        dialog.setContentView(card);
        int width = a.getWindow().getDecorView().getWidth();
        if (width <= 0) width = a.getResources().getDisplayMetrics().widthPixels;
        window.setLayout(Math.min(px(400), width - px(32)), WRAP_CONTENT);
        return dialog;
    }

    private void addNotes(LinearLayout body) {
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(
                a.getAssets().open("jj_releases.json"), "UTF-8"))) {
            StringBuilder raw = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) raw.append(line);
            JSONObject notes = new JSONObject(raw.toString()).optJSONObject(PatchUpdateChecker.PATCH_VERSION);
            if (notes == null) return;
            JSONArray lines = notes.optJSONArray(copy.lang);
            if (lines == null) lines = notes.getJSONArray("en");
            TextView heading = text(copy.text("notes"), 18, WHITE, true);
            heading.setPadding(0, px(20), 0, px(4));
            body.addView(heading);
            for (int i = 0; i < lines.length(); i++) {
                TextView row = text(lines.getString(i), 15, MUTED, false);
                row.setPadding(0, px(6), 0, 0);
                body.addView(row);
            }
        } catch (Exception e) {
            Log.w("JJ_SPLASH", "Release notes unavailable", e);
        }
    }

    void status(boolean checking, boolean available, String version, boolean current, boolean failed) {
        update.setEnabled(!checking);
        update.setTextColor(available ? 0xFF94F5C5 : BLUE);
        update.setText(checking ? copy.text("checking") : available ? copy.text("update") + "  ↑ v" + version
                : current ? copy.text("latest") + "  ·  " + copy.text("check") : copy.text("retry"));
        if (telegramBg != null) {
            telegramBg.setStroke(px(1), failed ? 0xFF3A82F6 : 0xFF284B78);
        }
    }

    private LinearLayout buildTelegramCard() {
        LinearLayout row = new LinearLayout(a);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        telegramBg = fill(0xFF13263E, 14);
        telegramBg.setStroke(px(1), 0xFF284B78);
        row.setBackground(new RippleDrawable(ColorStateList.valueOf(0x334D9FFF), telegramBg, fill(Color.WHITE, 14)));
        row.setPadding(px(14), px(11), px(14), px(11));
        row.setClickable(true);
        row.setFocusable(true);
        row.setOnClickListener(v -> {
            String url = "https://t.me/naxworks";
            try {
                a.startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
            } catch (android.content.ActivityNotFoundException e) {
                Toast.makeText(a, url, Toast.LENGTH_LONG).show();
            }
        });

        ImageView icon = new ImageView(a);
        icon.setImageDrawable(BrandIcons.telegram(a, 24));
        LinearLayout.LayoutParams iconLp = new LinearLayout.LayoutParams(px(26), px(26));
        iconLp.setMarginEnd(px(12));
        row.addView(icon, iconLp);

        LinearLayout texts = column();
        TextView title = text(copy.text("telegram") + "  \u2066@naxworks\u2069", 14, WHITE, true);
        TextView sub = text(copy.text("telegram_cta_sub"), 12, MUTED, false);
        sub.setPadding(0, px(1), 0, 0);
        texts.addView(title);
        texts.addView(sub);
        row.addView(texts, new LinearLayout.LayoutParams(0, WRAP_CONTENT, 1f));

        TextView arrow = text(copy.rtl ? "↖" : "↗", 15, BLUE, true);
        arrow.setPaddingRelative(px(8), 0, 0, 0);
        row.addView(arrow);
        return row;
    }

    private String hostVersion() {
        try {
            String ver = a.getPackageManager().getPackageInfo(a.getPackageName(), 0).versionName;
            if (ver == null) return "";
            if (ver.endsWith(" MOD")) ver = ver.substring(0, ver.length() - 4);
            return ver.trim();
        } catch (Throwable ignored) {
            return "";
        }
    }

    private int px(int n) { return dp(a, n); }

    private LinearLayout column() {
        LinearLayout box = new LinearLayout(a);
        box.setOrientation(LinearLayout.VERTICAL);
        return box;
    }

    private GradientDrawable fill(int color, int radius) {
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(color);
        bg.setCornerRadius(px(radius));
        return bg;
    }

    private RippleDrawable ripple(int color) {
        return new RippleDrawable(ColorStateList.valueOf(0x334D9FFF), fill(color, 14), fill(Color.WHITE, 14));
    }

    private TextView text(String value, int size, int color, boolean bold) {
        TextView view = new TextView(a);
        view.setText(value);
        view.setTextSize(size);
        view.setTextColor(color);
        view.setGravity(Gravity.START);
        view.setLineSpacing(0, 1.1f);
        if (bold) view.setTypeface(Typeface.DEFAULT_BOLD);
        return view;
    }

    private Button button(String title, View.OnClickListener click) {
        Button button = new Button(new ContextThemeWrapper(a, android.R.style.Theme_Material_NoActionBar));
        button.setBackground(ripple(Color.TRANSPARENT));
        button.setStateListAnimator(null);
        button.setSingleLine(false);
        button.setAllCaps(false);
        button.setText(title);
        button.setTextSize(15);
        button.setTextColor(BLUE);
        button.setGravity(Gravity.START | Gravity.CENTER_VERTICAL);
        button.setMinHeight(px(48));
        button.setPadding(0, px(8), 0, px(8));
        button.setOnClickListener(click);
        return button;
    }

    private Button link(String label, String url) {
        return link(label, url, null);
    }

    private Button link(String label, String url, Drawable icon) {
        Button b = button(label + (copy.rtl ? "  ↖" : "  ↗"), v -> {
            try {
                a.startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
            } catch (android.content.ActivityNotFoundException e) {
                Toast.makeText(a, url, Toast.LENGTH_LONG).show();
            }
        });
        if (icon != null) {
            b.setCompoundDrawablesRelativeWithIntrinsicBounds(icon, null, null, null);
            b.setCompoundDrawablePadding(px(12));
        }
        return b;
    }

    private void divider(LinearLayout box) {
        View rule = new View(a);
        rule.setBackgroundColor(0xFF2B384D);
        box.addView(rule, MATCH_PARENT, px(1));
    }
}
