package app.ra1nify.f4t.extension.twitter;

import android.app.Activity;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.provider.MediaStore;
import android.text.Editable;
import android.text.InputType;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import app.ra1nify.f4t.extension.twitter.backend.BackendTypes;
import app.ra1nify.f4t.extension.twitter.backend.HarpyBackend;

import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.Locale;

/**
 * Bottom-sheet action menu opened by long-pressing a media tile.
 *
 * Mirrors {@link TweetActionsSheet}: a full-screen overlay attached to the activity
 * decor view with a dim scrim and a slide-up bottom panel. No header and no dividers.
 * Download honors the show-download-dialog preference and per-kind location prefs
 * (see {@link DownloadPathDialog}).
 */
final class MediaActionsSheet {

    private interface RowAction {
        void run();
    }

    private static final String OVERLAY_TAG = "f4t_media_actions_sheet";
    private static final String DOWNLOAD_TAG = "f4t_media_download_dialog";
    private static final int SCRIM_COLOR = 0x99000000;

    private final Activity activity;
    private final HarpyTheme theme;
    private final String url;
    private final FrameLayout overlay;
    private final View scrim;
    private final LinearLayout panel;
    private boolean dismissed;

    private MediaActionsSheet(Activity activity, HarpyTheme theme, String url) {
        this.activity = activity;
        this.theme = theme;
        this.url = url;

        overlay = new FrameLayout(activity);
        overlay.setTag(OVERLAY_TAG);
        overlay.setFocusable(true);
        overlay.setFocusableInTouchMode(true);
        overlay.setOnKeyListener(new View.OnKeyListener() {
            @Override
            public boolean onKey(View v, int keyCode, KeyEvent event) {
                if (keyCode == KeyEvent.KEYCODE_BACK
                        && event.getAction() == KeyEvent.ACTION_UP) {
                    dismiss();
                    return true;
                }
                return false;
            }
        });
        overlay.setLayoutParams(new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        scrim = new View(activity);
        scrim.setBackgroundColor(SCRIM_COLOR);
        scrim.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dismiss();
            }
        });
        overlay.addView(scrim, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        panel = new LinearLayout(activity);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setPadding(0, 0, 0, resourceDimen(activity, "navigation_bar_height") + dp(16));
        panel.setClickable(true);
        GradientDrawable panelBg = new GradientDrawable();
        panelBg.setColor(theme.solidCard1);
        float radius = dp(12);
        panelBg.setCornerRadii(new float[]{radius, radius, radius, radius, 0f, 0f, 0f, 0f});
        panel.setBackground(panelBg);

        panel.addView(buildHandle());

        panel.addView(buildRow(HarpyIcons.Icon.OPEN_EXTERNAL,
                HarpyI18n.t("media.open_externally", "open externally"),
                new RowAction() {
                    @Override
                    public void run() {
                        openExternally();
                    }
                }));
        panel.addView(buildRow(HarpyIcons.Icon.DOWNLOAD,
                HarpyI18n.t("media.download", "download"), new RowAction() {
            @Override
            public void run() {
                startDownloadFlow(activity, theme, url);
            }
        }));
        panel.addView(buildRow(HarpyIcons.Icon.SHARE,
                HarpyI18n.t("common.share", "share"), new RowAction() {
            @Override
            public void run() {
                share();
            }
        }));

        int panelWidth = HarpyLayout.sheetPanelMaxWidthPx(activity);
        overlay.addView(panel, new FrameLayout.LayoutParams(
                panelWidth > 0 ? panelWidth : ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL));
    }

    static void show(Activity activity, HarpyTheme theme, String url) {
        if (activity == null || theme == null || url == null || url.isEmpty()) return;
        if (activity.getWindow() == null) return;
        View decorView = activity.getWindow().getDecorView();
        if (!(decorView instanceof ViewGroup)) return;
        ViewGroup decor = (ViewGroup) decorView;
        if (decor.findViewWithTag(OVERLAY_TAG) != null) return;
        MediaActionsSheet sheet = new MediaActionsSheet(activity, theme, url);
        sheet.attach(decor);
    }

    /** Entry point for the viewer download button: dialog or direct download per pref. */
    static void startDownloadFlow(Activity activity, HarpyTheme theme, String url) {
        if (activity == null || theme == null || url == null || url.isEmpty()) return;
        SharedPreferences prefs =
                activity.getSharedPreferences("f4t_harpy", Context.MODE_PRIVATE);
        boolean showDialog = prefs.getBoolean(DownloadPathDialog.PREF_SHOW_DIALOG, true);
        if (!showDialog) {
            String[] loc = DownloadPathDialog.locationFor(activity, kindOf(url));
            downloadTo(activity, url, withExtension(filenameGuess(url), mimeGuess(url, url)),
                    loc[0], loc[1]);
            return;
        }
        showDownloadDialog(activity, theme, url);
    }

    private void attach(ViewGroup decor) {
        decor.addView(overlay);
        overlay.requestFocus();
        int fallbackHeight = activity.getResources().getDisplayMetrics().heightPixels;
        scrim.setAlpha(0f);
        panel.setTranslationY(fallbackHeight);
        panel.post(new Runnable() {
            @Override
            public void run() {
                if (dismissed) return;
                int height = panel.getHeight();
                float start = height > 0 ? height : panel.getTranslationY();
                panel.setTranslationY(start);
                panel.animate().translationY(0f).setDuration(250).start();
                scrim.animate().alpha(1f).setDuration(180).start();
            }
        });
        try {
            overlay.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
        } catch (Throwable ignored) {
        }
    }

    private View buildHandle() {
        View handle = new View(activity);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(HarpyTheme.withAlpha(theme.text, 0x33));
        bg.setCornerRadius(dp(2));
        handle.setBackground(bg);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(dp(50), dp(4));
        params.gravity = Gravity.CENTER_HORIZONTAL;
        params.topMargin = dp(8);
        params.bottomMargin = dp(8);
        handle.setLayoutParams(params);
        return handle;
    }

    private View buildRow(HarpyIcons.Icon icon, String label,
                          final RowAction action) {
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(16), 0, dp(16), 0);
        row.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(52)));

        FrameLayout slot = new FrameLayout(activity);
        int size = dp(20);
        ImageView iconView = HarpyIcons.create(activity, icon, size, theme.text);
        FrameLayout.LayoutParams iconParams = new FrameLayout.LayoutParams(size, size);
        iconParams.gravity = Gravity.CENTER;
        slot.addView(iconView, iconParams);
        LinearLayout.LayoutParams slotParams = new LinearLayout.LayoutParams(
                dp(40), LinearLayout.LayoutParams.MATCH_PARENT);
        row.addView(slot, slotParams);

        TextView text = new TextView(activity);
        text.setText(label);
        text.setTextSize(16);
        text.setTypeface(Fonts.comfortaaLight(activity));
        text.setTextColor(theme.text);
        text.setSingleLine(true);
        text.setEllipsize(TextUtils.TruncateAt.END);
        LinearLayout.LayoutParams textParams = new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        row.addView(text, textParams);

        HarpyA11y.decorative(iconView);
        HarpyA11y.button(row, label);
        row.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dismiss();
                action.run();
            }
        });
        return row;
    }

    private void openExternally() {
        try {
            // No setPackage: open media in the external browser, not the host app.
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            activity.startActivity(intent);
        } catch (Throwable t) {
            toast(HarpyI18n.t("url.cannot_open", "cannot open link"));
        }
    }

    private void share() {
        try {
            Intent send = new Intent(Intent.ACTION_SEND);
            send.setType("text/plain");
            send.putExtra(Intent.EXTRA_TEXT, url);
            Intent chooser = Intent.createChooser(send,
                    HarpyI18n.t("common.share", "share"));
            chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            activity.startActivity(chooser);
        } catch (Throwable ignored) {
        }
    }

    // ---- Download dialog (filename + location) ----

    private static void showDownloadDialog(final Activity activity, final HarpyTheme theme,
                                           final String url) {
        if (activity.getWindow() == null) return;
        View decorView = activity.getWindow().getDecorView();
        if (!(decorView instanceof ViewGroup)) return;
        final ViewGroup decor = (ViewGroup) decorView;
        if (decor.findViewWithTag(DOWNLOAD_TAG) != null) return;

        final String mime = mimeGuess(url, url);
        final String kind = kindOf(url);
        final String kindLabel = HarpyI18n.t("settings.kind_" + kind, kind);
        String[] loc = DownloadPathDialog.locationFor(activity, kind);
        final String[] chosenBase = new String[]{loc[0]};
        final String[] chosenSub = new String[]{loc[1]};

        final FrameLayout overlay = new FrameLayout(activity);
        overlay.setTag(DOWNLOAD_TAG);
        overlay.setFocusable(true);
        overlay.setFocusableInTouchMode(true);
        overlay.setOnKeyListener(new View.OnKeyListener() {
            @Override
            public boolean onKey(View v, int keyCode, KeyEvent event) {
                if (keyCode == KeyEvent.KEYCODE_BACK
                        && event.getAction() == KeyEvent.ACTION_UP) {
                    dismissOverlay(overlay);
                    return true;
                }
                return false;
            }
        });
        overlay.setLayoutParams(new FrameLayout.LayoutParams(-1, -1));

        View scrim = new View(activity);
        scrim.setBackgroundColor(SCRIM_COLOR);
        scrim.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dismissOverlay(overlay);
            }
        });
        overlay.addView(scrim, new FrameLayout.LayoutParams(-1, -1));

        LinearLayout panel = new LinearLayout(activity);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setPadding(dp(activity, 20), dp(activity, 20), dp(activity, 20), dp(activity, 16));
        panel.setClickable(true);
        GradientDrawable panelBg = new GradientDrawable();
        panelBg.setColor(theme.solidCard1);
        panelBg.setCornerRadius(dp(activity, 12));
        panel.setBackground(panelBg);

        TextView title = new TextView(activity);
        title.setText(HarpyI18n.tf("media.download_kind", "download %s", kindLabel));
        title.setTextSize(19);
        title.setTypeface(Fonts.comfortaaLight(activity));
        title.setTextColor(theme.text);
        title.setGravity(Gravity.CENTER);
        panel.addView(title);

        TextView filenameLabel = new TextView(activity);
        filenameLabel.setText(HarpyI18n.t("media.filename", "filename"));
        filenameLabel.setTextSize(13);
        filenameLabel.setTypeface(Fonts.comfortaaLight(activity));
        filenameLabel.setTextColor(theme.subtext);
        LinearLayout.LayoutParams fnLabelParams = new LinearLayout.LayoutParams(-1, -2);
        fnLabelParams.topMargin = dp(activity, 16);
        panel.addView(filenameLabel, fnLabelParams);

        String fullName = withExtension(filenameGuess(url), mime);
        String ext = "";
        String base = fullName;
        int dot = fullName.lastIndexOf('.');
        if (dot > 0) {
            base = fullName.substring(0, dot);
            ext = fullName.substring(dot + 1);
        }
        final LinearLayout nameRow = new LinearLayout(activity);
        nameRow.setOrientation(LinearLayout.HORIZONTAL);
        nameRow.setGravity(Gravity.CENTER_VERTICAL);
        nameRow.setPadding(dp(activity, 12), dp(activity, 10), dp(activity, 12), dp(activity, 10));
        nameRow.setBackground(outlinedBox(activity, theme, false));
        final EditText nameEdit = new EditText(activity);
        nameEdit.setText(base);
        nameEdit.setSelection(base.length());
        nameEdit.setSingleLine(true);
        nameEdit.setTextSize(15);
        nameEdit.setTypeface(Fonts.openSans(activity, false));
        nameEdit.setTextColor(theme.text);
        nameEdit.setInputType(InputType.TYPE_CLASS_TEXT
                | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        nameEdit.setBackground(null);
        nameEdit.setOnFocusChangeListener(new View.OnFocusChangeListener() {
            @Override
            public void onFocusChange(View v, boolean hasFocus) {
                nameRow.setBackground(outlinedBox(activity, theme, hasFocus));
            }
        });
        nameRow.addView(nameEdit, new LinearLayout.LayoutParams(0, -2, 1f));
        if (!ext.isEmpty()) {
            TextView suffix = new TextView(activity);
            suffix.setText("." + ext);
            suffix.setTextSize(15);
            suffix.setTypeface(Fonts.openSans(activity, false));
            suffix.setTextColor(theme.subtext);
            nameRow.addView(suffix);
        }
        LinearLayout.LayoutParams nameParams = new LinearLayout.LayoutParams(-1, -2);
        nameParams.topMargin = dp(activity, 6);
        panel.addView(nameRow, nameParams);
        final String extension = ext;

        LinearLayout locationTile = new LinearLayout(activity);
        locationTile.setOrientation(LinearLayout.HORIZONTAL);
        locationTile.setGravity(Gravity.CENTER_VERTICAL);
        locationTile.setPadding(dp(activity, 4), dp(activity, 8), dp(activity, 4), dp(activity, 8));

        ImageView folderIcon = HarpyIcons.create(
                activity, HarpyIcons.Icon.FOLDER, dp(activity, 20), theme.text);
        LinearLayout.LayoutParams folderParams = new LinearLayout.LayoutParams(
                dp(activity, 20), dp(activity, 20));
        folderParams.rightMargin = dp(activity, 12);
        locationTile.addView(folderIcon, folderParams);

        LinearLayout locTexts = new LinearLayout(activity);
        locTexts.setOrientation(LinearLayout.VERTICAL);

        TextView locTitle = new TextView(activity);
        locTitle.setText(HarpyI18n.t("media.download_location", "download location"));
        locTitle.setTextSize(15);
        locTitle.setTypeface(Fonts.comfortaaLight(activity));
        locTitle.setTextColor(theme.text);
        locTexts.addView(locTitle);

        final TextView locationView = new TextView(activity);
        locationView.setText("/storage/emulated/0/" +
                DownloadPathDialog.locationFor(activity, kind)[2]);
        locationView.setTextSize(13);
        locationView.setTypeface(Fonts.openSans(activity, false));
        locationView.setTextColor(theme.subtext);
        locationView.setSingleLine(false);
        LinearLayout.LayoutParams pathParams = new LinearLayout.LayoutParams(-1, -2);
        pathParams.topMargin = dp(activity, 2);
        locTexts.addView(locationView, pathParams);
        locationTile.addView(locTexts, new LinearLayout.LayoutParams(0, -2, 1f));

        locationTile.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                DownloadPathDialog.show(activity, theme,
                        HarpyI18n.tf("media.kind_download_location",
                                "%s download location", kindLabel),
                        chosenBase[0], chosenSub[0],
                        new DownloadPathDialog.Listener() {
                            @Override
                            public void onPathSelected(String baseDir, String subDir) {
                                chosenBase[0] = baseDir;
                                chosenSub[0] = subDir;
                                String rel = baseDir
                                        + (!subDir.isEmpty() ? "/" + subDir : "");
                                locationView.setText("/storage/emulated/0/" + rel);
                            }

                            @Override
                            public void onCanceled() {
                            }
                        });
            }
        });
        LinearLayout.LayoutParams locParams = new LinearLayout.LayoutParams(-1, -2);
        locParams.topMargin = dp(activity, 12);
        panel.addView(locationTile, locParams);

        LinearLayout buttons = new LinearLayout(activity);
        buttons.setOrientation(LinearLayout.HORIZONTAL);
        buttons.setGravity(Gravity.CENTER_VERTICAL);
        TextView cancel = dialogTextButton(activity, theme,
                HarpyI18n.t("common.cancel", "cancel"), false);
        cancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dismissOverlay(overlay);
            }
        });
        FrameLayout cancelWrap = new FrameLayout(activity);
        cancelWrap.addView(cancel, new FrameLayout.LayoutParams(-2, -2, Gravity.CENTER));
        buttons.addView(cancelWrap, new LinearLayout.LayoutParams(0, -2, 1f));

        final TextView confirm = dialogTextButton(activity, theme,
                HarpyI18n.t("media.download", "download"), true);
        boolean initialValid = base.trim().length() > 0;
        confirm.setEnabled(initialValid);
        confirm.setAlpha(initialValid ? 1f : 0.38f);
        nameEdit.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                boolean valid = s != null && s.toString().trim().length() > 0;
                confirm.setEnabled(valid);
                confirm.setAlpha(valid ? 1f : 0.38f);
            }
        });
        confirm.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String typed = nameEdit.getText() != null
                        ? nameEdit.getText().toString().trim() : "";
                typed = typed.replaceAll("[\\\\/:*?\"<>|]", "_").trim();
                if (typed.isEmpty() || typed.equals(".") || typed.equals("..")) {
                    return;
                }
                String filename = extension.isEmpty() ? typed : typed + "." + extension;
                dismissOverlay(overlay);
                downloadTo(activity, url, filename, chosenBase[0], chosenSub[0]);
            }
        });
        FrameLayout confirmWrap = new FrameLayout(activity);
        confirmWrap.addView(confirm, new FrameLayout.LayoutParams(-2, -2, Gravity.CENTER));
        buttons.addView(confirmWrap, new LinearLayout.LayoutParams(0, -2, 1f));
        LinearLayout.LayoutParams buttonsParams = new LinearLayout.LayoutParams(-1, -2);
        buttonsParams.topMargin = dp(activity, 16);
        panel.addView(buttons, buttonsParams);

        FrameLayout.LayoutParams panelParams = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.CENTER);
        int margin = dp(activity, 24);
        panelParams.setMargins(margin, margin, margin, margin);
        overlay.addView(panel, panelParams);
        decor.addView(overlay);
        overlay.requestFocus();
        panel.setAlpha(0f);
        panel.post(new Runnable() {
            @Override
            public void run() {
                panel.animate().alpha(1f).setDuration(180).start();
            }
        });
    }

    private static GradientDrawable outlinedBox(Activity activity, HarpyTheme theme,
                                                boolean focused) {
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(0x00000000);
        bg.setCornerRadius(dp(activity, 12));
        bg.setStroke(Math.max(1, dp(activity, focused ? 2 : 1)),
                focused ? theme.primary : theme.divider);
        return bg;
    }

    private static TextView dialogTextButton(Activity activity, HarpyTheme theme,
                                             String label, boolean elevated) {
        TextView button = new TextView(activity);
        button.setText(label);
        button.setTextSize(15);
        button.setTypeface(Fonts.comfortaa(activity, false));
        button.setGravity(Gravity.CENTER);
        if (elevated) {
            button.setTextColor(theme.onPrimary);
            button.setPadding(dp(activity, 24), dp(activity, 10),
                    dp(activity, 24), dp(activity, 10));
            GradientDrawable bg = new GradientDrawable();
            bg.setColor(theme.accent);
            bg.setCornerRadius(dp(activity, 24));
            button.setBackground(bg);
        } else {
            button.setTextColor(theme.accent);
            button.setPadding(dp(activity, 16), dp(activity, 12),
                    dp(activity, 16), dp(activity, 12));
        }
        return button;
    }

    private static void dismissOverlay(View overlay) {
        if (overlay != null && overlay.getParent() instanceof ViewGroup) {
            ((ViewGroup) overlay.getParent()).removeView(overlay);
        }
    }

    // ---- Download execution ----

    private static void downloadTo(final Activity activity, final String url,
                                   final String filename, final String baseDir,
                                   final String subDir) {
        final String mime = mimeGuess(url, filename);
        final boolean video = mime.startsWith("video");
        new Thread(new Runnable() {
            @Override
            public void run() {
                Uri itemUri = null;
                File tmpFile = null;
                try {
                    String relPath = baseDir;
                    if (subDir != null && !subDir.isEmpty()) {
                        relPath = baseDir + "/" + subDir;
                    }
                    ContentValues values = new ContentValues();
                    values.put(MediaStore.MediaColumns.DISPLAY_NAME, filename);
                    values.put(MediaStore.MediaColumns.MIME_TYPE, mime);
                    values.put(MediaStore.MediaColumns.RELATIVE_PATH, relPath);
                    values.put(MediaStore.MediaColumns.IS_PENDING, 1);
                    Uri collection = video
                            ? MediaStore.Video.Media.EXTERNAL_CONTENT_URI
                            : MediaStore.Images.Media.EXTERNAL_CONTENT_URI;
                    itemUri = activity.getContentResolver().insert(collection, values);
                    if (itemUri == null) throw new IllegalStateException("insert failed");
                    final Uri uriForDownload = itemUri;
                    activity.runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            toastOn(activity,
                                    HarpyI18n.t("media.download_started", "download started"));
                        }
                    });
                    tmpFile = File.createTempFile("harpy_dl_", ".bin", activity.getCacheDir());
                    final File tmpForDownload = tmpFile;
                    if (HarpyBackend.get() == null || HarpyBackend.get().media() == null) {
                        throw new IllegalStateException("backend unavailable");
                    }
                    HarpyBackend.get().media().downloadToFile(url, tmpForDownload,
                            new BackendTypes.Callback<BackendTypes.BinaryDownloadResult>() {
                                @Override
                                public void onSuccess(BackendTypes.BinaryDownloadResult result) {
                                    copyDownloadedTemp(activity, uriForDownload, tmpForDownload);
                                }

                                @Override
                                public void onError(BackendTypes.Error error) {
                                    failDownload(activity, uriForDownload, tmpForDownload);
                                }
                            });
                } catch (Throwable t) {
                    final Uri failedUri = itemUri;
                    final File failedTmp = tmpFile;
                    activity.runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            failDownload(activity, failedUri, failedTmp);
                        }
                    });
                }
            }
        }).start();
    }

    private static void copyDownloadedTemp(final Activity activity, final Uri itemUri,
                                           final File tmpFile) {
        new Thread(new Runnable() {
            @Override
            public void run() {
                InputStream in = null;
                OutputStream out = null;
                try {
                    in = new FileInputStream(tmpFile);
                    out = activity.getContentResolver().openOutputStream(itemUri);
                    if (out == null) throw new IllegalStateException("output unavailable");
                    byte[] buffer = new byte[8192];
                    int read;
                    while ((read = in.read(buffer)) != -1) {
                        out.write(buffer, 0, read);
                    }
                    out.flush();
                    ContentValues done = new ContentValues();
                    done.put(MediaStore.MediaColumns.IS_PENDING, 0);
                    activity.getContentResolver().update(itemUri, done, null, null);
                } catch (Throwable t) {
                    activity.runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            failDownload(activity, itemUri, tmpFile);
                        }
                    });
                    return;
                } finally {
                    try {
                        if (out != null) out.close();
                    } catch (Throwable ignored) {
                    }
                    try {
                        if (in != null) in.close();
                    } catch (Throwable ignored) {
                    }
                }
                if (tmpFile != null && tmpFile.exists()) {
                    try {
                        tmpFile.delete();
                    } catch (Throwable ignored) {
                    }
                }
            }
        }).start();
    }

    private static void failDownload(Activity activity, Uri itemUri, File tmpFile) {
        if (itemUri != null) {
            try {
                activity.getContentResolver().delete(itemUri, null, null);
            } catch (Throwable ignored) {
            }
        }
        if (tmpFile != null && tmpFile.exists()) {
            try {
                tmpFile.delete();
            } catch (Throwable ignored) {
            }
        }
        toastOn(activity, HarpyI18n.t("media.download_failed", "download failed"));
    }

    private static void toastOn(Activity activity, String message) {
        HarpyToast.show(activity, message);
    }

    private static String kindOf(String url) {
        MediaResolver.Kind kind = MediaResolver.classifyUrl(url);
        if (kind == MediaResolver.Kind.GIF) return DownloadPathDialog.KIND_GIF;
        if (kind == MediaResolver.Kind.VIDEO) return DownloadPathDialog.KIND_VIDEO;
        return DownloadPathDialog.kindForMime(mimeGuess(url, url));
    }

    private static String mimeGuess(String url, String filename) {
        String lowerUrl = url != null ? url.toLowerCase(Locale.ROOT) : "";
        String lowerName = filename != null ? filename.toLowerCase(Locale.ROOT) : "";
        if (lowerName.endsWith(".gif") || lowerUrl.contains("format=gif")) return "image/gif";
        if (TweetModel.isPlayableVideoUrl(lowerUrl) || lowerName.endsWith(".mp4")) {
            return "video/mp4";
        }
        if (MediaResolver.classifyUrl(url) == MediaResolver.Kind.GIF) return "image/gif";
        if (lowerName.endsWith(".png") || lowerUrl.contains("format=png")) return "image/png";
        if (lowerName.endsWith(".webp") || lowerUrl.contains("format=webp")) return "image/webp";
        return "image/jpeg";
    }

    static String withExtension(String filename, String mime) {
        String name = filename != null ? filename : "";
        if (name.contains(".")) return name;
        String ext = "jpg";
        if ("video/mp4".equals(mime)) ext = "mp4";
        else if ("image/gif".equals(mime)) ext = "gif";
        else if ("image/png".equals(mime)) ext = "png";
        else if ("image/webp".equals(mime)) ext = "webp";
        return name + "." + ext;
    }

    /** Derives a safe filename from the last URL path segment. */
    static String filenameGuess(String url) {
        String raw = url == null ? "" : url;
        int cut = raw.length();
        int query = raw.indexOf('?');
        if (query >= 0 && query < cut) cut = query;
        int fragment = raw.indexOf('#');
        if (fragment >= 0 && fragment < cut) cut = fragment;
        String path = raw.substring(0, cut);
        int slash = path.lastIndexOf('/');
        String name = slash >= 0 ? path.substring(slash + 1) : path;
        name = name.replaceAll("[\\\\/:*?\"<>|]", "_").trim();
        if (name.isEmpty() || name.equals(".") || name.equals("..")) {
            MediaResolver.Kind kind = MediaResolver.classifyUrl(path);
            name = "media-" + MediaResolver.toWireKind(kind);
        }
        return name;
    }

    private void toast(String message) {
        toastOn(activity, message);
    }

    private void dismiss() {
        if (dismissed) return;
        dismissed = true;
        scrim.animate().cancel();
        panel.animate().cancel();
        float target = panel.getHeight();
        if (target <= 0f) target = panel.getTranslationY();
        if (target <= 0f) {
            target = activity.getResources().getDisplayMetrics().heightPixels;
        }
        panel.animate().translationY(target).setDuration(150).start();
        scrim.animate().alpha(0f).setDuration(150).withEndAction(new Runnable() {
            @Override
            public void run() {
                if (overlay.getParent() instanceof ViewGroup) {
                    ((ViewGroup) overlay.getParent()).removeView(overlay);
                }
            }
        }).start();
        scrim.setClickable(false);
        panel.setClickable(false);
    }

    private int dp(float value) {
        return HarpySpacing.dp(activity, value);
    }

    private static int dp(Activity activity, float value) {
        return HarpySpacing.dp(activity, value);
    }

    private static int resourceDimen(Activity activity, String name) {
        int id = activity.getResources().getIdentifier(name, "dimen", "android");
        return id != 0 ? activity.getResources().getDimensionPixelSize(id) : 0;
    }
}
