package app.ra1nify.f4t.extension.twitter;

import android.app.Activity;
import android.graphics.drawable.GradientDrawable;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.Locale;

/**
 * Download location picker (vol 21 DownloadPathSelectionDialog): sub-directory
 * field plus Pictures / Download / DCIM / Movies radio list, cancel / confirm.
 * Also owns the download-location preference keys shared with SettingsPage.
 */
final class DownloadPathDialog {

    interface Listener {
        void onPathSelected(String baseDir, String subDir);

        void onCanceled();
    }

    static final String PREF_SHOW_DIALOG = "showDownloadDialog";
    static final String PREF_IMAGE_BASE = "dlLocImageBase";
    static final String PREF_IMAGE_SUB = "dlLocImageSub";
    static final String PREF_GIF_BASE = "dlLocGifBase";
    static final String PREF_GIF_SUB = "dlLocGifSub";
    static final String PREF_VIDEO_BASE = "dlLocVideoBase";
    static final String PREF_VIDEO_SUB = "dlLocVideoSub";

    static final String KIND_IMAGE = "image";
    static final String KIND_GIF = "gif";
    static final String KIND_VIDEO = "video";

    private static final String OVERLAY_TAG = "f4t_download_path_dialog";
    private static final String[] BASES = {"Pictures", "Download", "DCIM", "Movies"};

    private final Activity activity;
    private final HarpyTheme theme;
    private final Listener listener;
    private final FrameLayout overlay;
    private final LinearLayout panel;
    private final LinearLayout rowsContainer;
    private String selectedBase;
    private EditText subEdit;
    private boolean dismissed;

    private DownloadPathDialog(Activity activity, HarpyTheme theme, String title,
                               String currentBase, String currentSub, Listener listener) {
        this.activity = activity;
        this.theme = theme;
        this.listener = listener;
        this.selectedBase = normalizeBase(currentBase);

        overlay = new FrameLayout(activity);
        overlay.setTag(OVERLAY_TAG);
        overlay.setFocusable(true);
        overlay.setFocusableInTouchMode(true);
        overlay.setOnKeyListener(new View.OnKeyListener() {
            @Override
            public boolean onKey(View v, int keyCode, KeyEvent event) {
                if (keyCode == KeyEvent.KEYCODE_BACK
                        && event.getAction() == KeyEvent.ACTION_UP) {
                    finish(false);
                    return true;
                }
                return false;
            }
        });
        overlay.setLayoutParams(new FrameLayout.LayoutParams(-1, -1));

        View scrim = new View(activity);
        scrim.setBackgroundColor(0x99000000);
        scrim.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish(false);
            }
        });
        overlay.addView(scrim, new FrameLayout.LayoutParams(-1, -1));

        panel = new LinearLayout(activity);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setPadding(dp(20), dp(20), dp(20), dp(16));
        panel.setClickable(true);
        GradientDrawable panelBg = new GradientDrawable();
        panelBg.setColor(theme.solidCard1);
        panelBg.setCornerRadius(dp(12));
        panel.setBackground(panelBg);

        TextView titleView = new TextView(activity);
        titleView.setText(title != null && !title.isEmpty()
                ? title : HarpyI18n.t("media.download_location", "download location"));
        titleView.setTextSize(19);
        titleView.setTypeface(Fonts.comfortaaLight(activity));
        titleView.setTextColor(theme.text);
        titleView.setGravity(Gravity.CENTER);
        panel.addView(titleView);

        TextView subLabel = new TextView(activity);
        subLabel.setText(HarpyI18n.t("media.sub_directory", "sub directory"));
        subLabel.setTextSize(13);
        subLabel.setTypeface(Fonts.comfortaaLight(activity));
        subLabel.setTextColor(theme.subtext);
        panel.addView(subLabel, topMarginParams(16));

        final LinearLayout subRow = new LinearLayout(activity);
        subRow.setOrientation(LinearLayout.HORIZONTAL);
        subRow.setGravity(Gravity.CENTER_VERTICAL);
        subRow.setPadding(dp(12), dp(6), dp(6), dp(6));
        subRow.setBackground(outlinedBox(false));

        subEdit = new EditText(activity);
        subEdit.setHint(HarpyI18n.t("media.sub_directory", "sub directory"));
        subEdit.setHintTextColor(theme.subtext);
        subEdit.setTextColor(theme.text);
        subEdit.setTextSize(15);
        subEdit.setTypeface(Fonts.openSans(activity, false));
        subEdit.setSingleLine(true);
        subEdit.setInputType(InputType.TYPE_CLASS_TEXT
                | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        subEdit.setBackground(null);
        subEdit.setPadding(0, dp(4), dp(4), dp(4));
        if (currentSub != null && !currentSub.isEmpty()) {
            subEdit.setText(currentSub);
            subEdit.setSelection(currentSub.length());
        }
        subEdit.setOnFocusChangeListener(new View.OnFocusChangeListener() {
            @Override
            public void onFocusChange(View v, boolean hasFocus) {
                subRow.setBackground(outlinedBox(hasFocus));
            }
        });
        subRow.addView(subEdit, new LinearLayout.LayoutParams(0, -2, 1f));

        final ImageView clearBtn = HarpyIcons.create(
                activity, HarpyIcons.Icon.CLOSE, dp(18), theme.subtext);
        clearBtn.setScaleType(ImageView.ScaleType.CENTER);
        clearBtn.setVisibility(currentSub != null && !currentSub.isEmpty()
                ? View.VISIBLE : View.GONE);
        clearBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                subEdit.setText("");
            }
        });
        subRow.addView(clearBtn, new LinearLayout.LayoutParams(dp(36), dp(36)));

        subEdit.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                clearBtn.setVisibility(s != null && s.length() > 0
                        ? View.VISIBLE : View.GONE);
            }
        });

        panel.addView(subRow, topMarginParams(6));

        rowsContainer = new LinearLayout(activity);
        rowsContainer.setOrientation(LinearLayout.VERTICAL);
        for (String base : BASES) {
            rowsContainer.addView(buildBaseRow(base), topMarginParams(4));
        }
        panel.addView(rowsContainer, topMarginParams(4));

        panel.addView(buildButtonsRow(), topMarginParams(16));

        FrameLayout.LayoutParams panelParams = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.CENTER);
        int margin = dp(24);
        panelParams.setMargins(margin, margin, margin, margin);
        overlay.addView(panel, panelParams);
    }

    static void show(Activity activity, HarpyTheme theme, String title,
                     String currentBase, String currentSub, Listener listener) {
        if (activity == null || theme == null) return;
        if (activity.getWindow() == null) return;
        View decorView = activity.getWindow().getDecorView();
        if (!(decorView instanceof ViewGroup)) return;
        ViewGroup decor = (ViewGroup) decorView;
        if (decor.findViewWithTag(OVERLAY_TAG) != null) return;
        final DownloadPathDialog dialog = new DownloadPathDialog(
                activity, theme, title, currentBase, currentSub, listener);
        decor.addView(dialog.overlay);
        dialog.overlay.requestFocus();
        dialog.panel.setAlpha(0f);
        dialog.panel.post(new Runnable() {
            @Override
            public void run() {
                if (!dialog.dismissed) {
                    dialog.panel.animate().alpha(1f).setDuration(180).start();
                }
            }
        });
    }

    private View buildBaseRow(final String base) {
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(8), dp(10), dp(8), dp(10));
        row.setMinimumHeight(dp(52));

        View radio = buildRadio(base.equals(selectedBase));
        row.addView(radio);

        LinearLayout texts = new LinearLayout(activity);
        texts.setOrientation(LinearLayout.VERTICAL);
        TextView label = new TextView(activity);
        label.setText(base);
        label.setTextSize(16);
        label.setTypeface(Fonts.comfortaaLight(activity));
        label.setTextColor(theme.text);
        texts.addView(label);
        TextView path = new TextView(activity);
        path.setText("/storage/emulated/0/" + base);
        path.setTextSize(13);
        path.setTypeface(Fonts.openSans(activity, false));
        path.setTextColor(theme.subtext);
        texts.addView(path, topMarginParams(2));
        LinearLayout.LayoutParams tp =
                new LinearLayout.LayoutParams(0, -2, 1f);
        tp.leftMargin = dp(12);
        row.addView(texts, tp);

        row.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                selectedBase = base;
                rebuildRows();
            }
        });
        row.setTag("base_row_" + base);
        return row;
    }

    private View buildRadio(boolean selected) {
        FrameLayout radio = new FrameLayout(activity);
        GradientDrawable outer = new GradientDrawable();
        outer.setShape(GradientDrawable.OVAL);
        outer.setColor(android.graphics.Color.TRANSPARENT);
        outer.setStroke(Math.max(1, dp(2)), selected ? theme.accent : theme.subtext);
        radio.setBackground(outer);
        radio.setLayoutParams(new LinearLayout.LayoutParams(dp(20), dp(20)));
        if (selected) {
            View dot = new View(activity);
            GradientDrawable dotBg = new GradientDrawable();
            dotBg.setShape(GradientDrawable.OVAL);
            dotBg.setColor(theme.accent);
            dot.setBackground(dotBg);
            FrameLayout.LayoutParams dotParams =
                    new FrameLayout.LayoutParams(dp(10), dp(10), Gravity.CENTER);
            radio.addView(dot, dotParams);
        }
        return radio;
    }

    private GradientDrawable outlinedBox(boolean focused) {
        GradientDrawable subBg = new GradientDrawable();
        subBg.setColor(0x00000000);
        subBg.setCornerRadius(dp(12));
        subBg.setStroke(Math.max(1, dp(focused ? 2 : 1)),
                focused ? theme.primary : theme.divider);
        return subBg;
    }

    private void rebuildRows() {
        rowsContainer.removeAllViews();
        for (String base : BASES) {
            rowsContainer.addView(buildBaseRow(base), topMarginParams(4));
        }
    }

    private View buildButtonsRow() {
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);

        TextView cancel = new TextView(activity);
        cancel.setText(HarpyI18n.t("common.cancel", "cancel"));
        cancel.setTextSize(15);
        cancel.setTypeface(Fonts.comfortaa(activity, false));
        cancel.setTextColor(theme.accent);
        cancel.setGravity(Gravity.CENTER);
        cancel.setPadding(dp(16), dp(12), dp(16), dp(12));
        cancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish(false);
            }
        });
        FrameLayout cancelWrap = new FrameLayout(activity);
        cancelWrap.addView(cancel, new FrameLayout.LayoutParams(-2, -2, Gravity.CENTER));
        row.addView(cancelWrap, new LinearLayout.LayoutParams(0, -2, 1f));

        TextView confirm = new TextView(activity);
        confirm.setText(HarpyI18n.t("media.confirm", "confirm"));
        confirm.setTextSize(15);
        confirm.setTypeface(Fonts.comfortaa(activity, false));
        confirm.setTextColor(theme.onPrimary);
        confirm.setGravity(Gravity.CENTER);
        confirm.setPadding(dp(24), dp(10), dp(24), dp(10));
        GradientDrawable confirmBg = new GradientDrawable();
        confirmBg.setColor(theme.accent);
        confirmBg.setCornerRadius(dp(24));
        confirm.setBackground(confirmBg);
        confirm.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish(true);
            }
        });
        FrameLayout confirmWrap = new FrameLayout(activity);
        confirmWrap.addView(confirm, new FrameLayout.LayoutParams(-2, -2, Gravity.CENTER));
        row.addView(confirmWrap, new LinearLayout.LayoutParams(0, -2, 1f));
        return row;
    }

    static String sanitizeSubDir(String raw) {
        if (raw == null) return "";
        String s = raw.trim().replace('\\', '/');
        while (s.startsWith("/")) s = s.substring(1);
        while (s.endsWith("/")) s = s.substring(0, s.length() - 1);
        StringBuilder out = new StringBuilder();
        for (String part : s.split("/")) {
            if (part.isEmpty() || ".".equals(part) || "..".equals(part)) continue;
            if (out.length() > 0) out.append('/');
            out.append(part);
        }
        return out.toString();
    }

    static String normalizeBase(String base) {
        if (base != null) {
            for (String b : BASES) {
                if (b.equalsIgnoreCase(base.trim())) return b;
            }
        }
        return "Pictures";
    }

    static String kindForMime(String mime) {
        if (mime != null && mime.startsWith("video")) return KIND_VIDEO;
        if ("image/gif".equals(mime)) return KIND_GIF;
        return KIND_IMAGE;
    }

    static String[] locationFor(android.content.Context context, String kind) {
        android.content.SharedPreferences prefs =
                context.getSharedPreferences("f4t_harpy", android.content.Context.MODE_PRIVATE);
        String baseKey;
        String subKey;
        if (KIND_VIDEO.equals(kind)) {
            baseKey = PREF_VIDEO_BASE;
            subKey = PREF_VIDEO_SUB;
        } else if (KIND_GIF.equals(kind)) {
            baseKey = PREF_GIF_BASE;
            subKey = PREF_GIF_SUB;
        } else {
            baseKey = PREF_IMAGE_BASE;
            subKey = PREF_IMAGE_SUB;
        }
        String base = normalizeBase(prefs.getString(baseKey, "Pictures"));
        String sub = prefs.getString(subKey, "harpy");
        String display = base + (!sub.isEmpty() ? "/" + sub : "");
        return new String[]{base, sub == null ? "" : sub, display};
    }

    private void finish(boolean confirmed) {
        if (dismissed) return;
        dismissed = true;
        if (overlay.getParent() instanceof ViewGroup) {
            ((ViewGroup) overlay.getParent()).removeView(overlay);
        }
        if (listener == null) return;
        if (confirmed) {
            String sub = sanitizeSubDir(
                    subEdit != null && subEdit.getText() != null
                            ? subEdit.getText().toString() : "");
            listener.onPathSelected(selectedBase, sub);
        } else {
            listener.onCanceled();
        }
    }

    private LinearLayout.LayoutParams topMarginParams(int dpValue) {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, -2);
        params.topMargin = dp(dpValue);
        return params;
    }

    private int dp(float value) {
        return HarpySpacing.dp(activity, value);
    }
}
