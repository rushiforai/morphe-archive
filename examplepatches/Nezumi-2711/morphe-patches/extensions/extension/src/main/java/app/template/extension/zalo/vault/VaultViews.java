package app.template.extension.zalo.vault;

import android.app.Dialog;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.io.File;
import java.io.IOException;

import app.template.extension.zalo.buglog.NezumiLog;
import app.template.extension.zalo.buglog.Patch;
import app.template.extension.zalo.photo.JxlImage;
import app.template.extension.zalo.ui.ZaloUi;

/** Pieces shared by the pages of the backup vault. */
public final class VaultViews {
    private VaultViews() { }

    /** All is well: the state, a usable network. */
    static int good(boolean dark) {
        return dark ? 0xFF4CC38A : 0xFF1B8A4B;
    }

    /** Shows a {@link ZaloUi#page} over the whole screen. */
    public static void showPage(Dialog page) {
        page.show();
        page.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
    }

    /** Swaps the scrolling list of a {@link ZaloUi#page} for a plain column. */
    public static LinearLayout replaceBody(Dialog page) {
        View scroll = (View) page.findViewById(android.R.id.content).findViewWithTag("nezumi-list").getParent();
        ViewGroup screen = (ViewGroup) scroll.getParent();
        screen.removeView(scroll);
        LinearLayout body = new LinearLayout(page.getContext());
        body.setOrientation(LinearLayout.VERTICAL);
        body.setBackground(scroll.getBackground());
        screen.addView(body, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1));
        return body;
    }

    static LinearLayout card(Context context, boolean dark) {
        LinearLayout card = new LinearLayout(context);
        int padding = ZaloUi.px(context, 16);
        card.setPadding(padding, padding, padding, padding);
        card.setBackground(ZVaultSettings.rounded(ZaloUi.surface(context, dark), 14, context));
        return card;
    }

    /** Full width, {@code topDp} under the view above. */
    static LinearLayout.LayoutParams below(Context context, int topDp) {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT);
        params.topMargin = ZaloUi.px(context, topDp);
        return params;
    }

    public static FrameLayout.LayoutParams fill() {
        return new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
    }

    /** The square that stands for a colour in legends and filters. */
    static void addDot(LinearLayout row, int color) {
        Context context = row.getContext();
        View dot = new View(context);
        dot.setBackground(ZVaultSettings.rounded(color, 3, context));
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(ZaloUi.px(context, 10), ZaloUi.px(context, 10));
        params.rightMargin = ZaloUi.px(context, 7);
        row.addView(dot, params);
    }

    /** {@code bar} over the first {@code share} of a line, at least 1%. */
    static LinearLayout share(View bar, float share, int heightDp) {
        Context context = bar.getContext();
        share = Math.max(0.01f, Math.min(1, share));
        ZaloUi.clipRounded(bar, ZaloUi.px(context, 3));
        LinearLayout track = new LinearLayout(context);
        track.addView(bar, new LinearLayout.LayoutParams(0, ZaloUi.px(context, heightDp), share));
        track.addView(new View(context), new LinearLayout.LayoutParams(0, 1, 1 - share));
        return track;
    }

    static TextView text(Context context, boolean dark, String value, float sp) {
        TextView text = ZaloUi.text(context, value, dark);
        text.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
        return text;
    }

    static TextView bold(TextView text) {
        text.setTypeface(Typeface.create(text.getTypeface(), Typeface.BOLD));
        return text;
    }

    /** One line of secondary text behind a small icon that stands for its label. */
    static TextView iconText(Context context, boolean dark, String icon, String value, float sp) {
        return iconText(context, dark, icon, ZaloUi.secondaryText(dark), value, sp);
    }

    static TextView iconText(Context context, boolean dark, String icon, int iconColor, String value, float sp) {
        TextView text = ZVaultSettings.small(context, dark, value, sp);
        text.setSingleLine(true);
        text.setEllipsize(TextUtils.TruncateAt.END);
        text.setGravity(Gravity.CENTER_VERTICAL);
        Drawable drawable = ZaloUi.icon(context, icon, dark);
        if (drawable != null) {
            int size = ZaloUi.px(context, sp + 3);
            drawable.setBounds(0, 0, size, size);
            drawable.setTint(iconColor);
            text.setCompoundDrawablesRelative(drawable, null, null, null);
            text.setCompoundDrawablePadding(ZaloUi.px(context, 4));
        }
        return text;
    }

    /** The picture, shrunk while it stays at least {@code size} pixels on its shorter side; null when it is not one. */
    static Bitmap decode(String path, int size) {
        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inJustDecodeBounds = true;
        BitmapFactory.decodeFile(path, options);
        if (options.outWidth <= 0) return decodeJxl(new File(path), size);
        options.inSampleSize = 1;
        while (Math.min(options.outWidth, options.outHeight) / (options.inSampleSize * 2) >= size) options.inSampleSize *= 2;
        options.inJustDecodeBounds = false;
        return BitmapFactory.decodeFile(path, options);
    }

    private static Bitmap decodeJxl(File file, int size) {
        try {
            return JxlImage.matches(file) ? JxlImage.decode(file, size) : null;
        } catch (IOException failure) {
            NezumiLog.w(Patch.CHAT_FILE_KEEPER, "VaultViews", "JXL not decoded: " + failure.getMessage(), failure);
            return null;
        }
    }
}
