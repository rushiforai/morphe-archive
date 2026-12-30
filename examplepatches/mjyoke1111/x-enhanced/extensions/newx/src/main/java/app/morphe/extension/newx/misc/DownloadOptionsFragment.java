package app.morphe.extension.newx.misc;

import android.app.Activity;
import android.content.Context;
import android.os.Bundle;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.annotation.Nullable;

import app.morphe.extension.crimera.settings.CustomScreenFragment;
import app.morphe.extension.crimera.sheet.IconView;
import app.morphe.extension.crimera.sheet.ListItem;
import app.morphe.extension.newx.settings.NewXSettingsActivity;
import app.morphe.extension.crimera.settings.SettingsUi;
import app.morphe.extension.crimera.ui.ButtonView;
import app.morphe.extension.crimera.ui.ChoiceRow;
import app.morphe.extension.crimera.ui.DialogView;
import app.morphe.extension.newx.ui.Theme;
import app.morphe.extension.shared.StringRef;
import app.morphe.extension.shared.Utils;

/**
 * Download options screen: folder choice and filename template in one place.
 *
 * <p>Every value edited here is an ordinary NewX settings node, so the settings backup covers the
 * chosen folders and the template without a second persistence path.
 *
 * <p>Rows are full-bleed {@link ListItem}s so the pressed ripple covers the whole width,
 * matching the media picker and the other custom screens.
 */
@SuppressWarnings("deprecation")
public final class DownloadOptionsFragment extends CustomScreenFragment {
    private ListItem imagesRow;
    private ListItem videosRow;
    private ListItem filenameRow;
    private ListItem externalDownloaderRow;
    private ListItem gifFormatRow;
    private ListItem gifQualityRow;
    private Theme.SettingsSnapshot themeSettings;

    @Override
    public View onCreateView(
            LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState
    ) {
        Context context = requireContext();
        themeSettings = Theme.snapshot();

        ScrollView scroll = new ScrollView(context);
        scroll.setFillViewport(true);
        scroll.setBackgroundColor(SettingsUi.backgroundColor(context));

        LinearLayout content = new LinearLayout(context);
        content.setOrientation(LinearLayout.VERTICAL);
        // No horizontal padding: ListItem rows are full-bleed so the ripple reaches
        // edge to edge. Headers and hints carry their own 24dp side padding.
        content.setPadding(0, Theme.dpToPx(context, 8f), 0, Theme.dpToPx(context, 32f));
        scroll.addView(content, new ViewGroup.LayoutParams(-1, -2));

        content.addView(
                Theme.sectionHeader(context, StringRef.str("piko_newx_download_options_folders")),
                rowParams()
        );

        imagesRow = optionRow(
                context,
                StringRef.str("piko_newx_download_options_folder_images"),
                IconView.IconType.IMAGE,
                view -> openPicker(NewXDownloadFolders.MediaKind.IMAGES)
        );
        content.addView(imagesRow, rowParams());

        videosRow = optionRow(
                context,
                StringRef.str("piko_newx_download_options_folder_videos"),
                IconView.IconType.VIDEO,
                view -> openPicker(NewXDownloadFolders.MediaKind.VIDEOS)
        );
        content.addView(videosRow, rowParams());

        TextView folderHint = SettingsUi.summaryText(context);
        folderHint.setText(StringRef.str("piko_newx_download_options_folder_hint"));
        folderHint.setPadding(
                Theme.dpToPx(context, 24f),
                Theme.dpToPx(context, 8f),
                Theme.dpToPx(context, 24f),
                Theme.dpToPx(context, 16f)
        );
        content.addView(folderHint, rowParams());

        content.addView(SettingsUi.divider(context));

        filenameRow = optionRow(
                context,
                StringRef.str("piko_newx_download_filename_title"),
                IconView.IconType.DOWNLOAD,
                view -> showFilenameEditor()
        );
        content.addView(filenameRow, rowParams());

        content.addView(SettingsUi.divider(context));

        externalDownloaderRow = optionRow(
                context,
                StringRef.str("piko_newx_download_options_external_downloader"),
                IconView.IconType.EXTERNAL_LINK,
                view -> showExternalDownloaderEditor()
        );
        content.addView(externalDownloaderRow, rowParams());

        content.addView(SettingsUi.divider(context));

        gifFormatRow = optionRow(
                context,
                StringRef.str("piko_newx_inline_download_gif_format_title"),
                IconView.IconType.GIF,
                view -> showGifFormatEditor()
        );
        content.addView(gifFormatRow, rowParams());

        gifQualityRow = optionRow(
                context,
                StringRef.str("piko_newx_inline_download_gif_quality_title"),
                IconView.IconType.GIF,
                view -> showGifQualityEditor()
        );
        content.addView(gifQualityRow, rowParams());

        return scroll;
    }

    @Override
    public void onResume() {
        super.onResume();

        Activity activity = getActivity();
        if (activity instanceof NewXSettingsActivity settingsActivity) {
            settingsActivity.setPageTitle(StringRef.str("piko_newx_inline_download_options_title"));
        }
        refresh();
    }

    private Context requireContext() {
        Context context = getActivity();
        if (context == null) throw new IllegalStateException("Download options activity is missing");
        return context;
    }

    private void refresh() {
        if (imagesRow != null) {
            imagesRow.setSubtitle(folderSubtitle(imagesRow.getContext(),
                    NewXDownloadFolders.MediaKind.IMAGES));
        }
        if (videosRow != null) {
            videosRow.setSubtitle(folderSubtitle(videosRow.getContext(),
                    NewXDownloadFolders.MediaKind.VIDEOS));
        }
        if (filenameRow != null) {
            filenameRow.setSubtitle(DownloadFileName.preview(DownloadSettings.filenameTemplate()));
        }
        if (externalDownloaderRow != null) {
            String pkg = DownloadSettings.externalDownloaderPackage().trim();
            if (pkg.isEmpty()) {
                externalDownloaderRow.setSubtitle(
                        StringRef.str("piko_newx_download_options_external_downloader_chooser"));
            } else {
                String friendly = ExternalDownloaderRouter.displayNameForPackage(pkg);
                externalDownloaderRow.setSubtitle(friendly != null ? friendly + " (" + pkg + ")" : pkg);
            }
        }
        String gifFormat = DownloadSettings.gifFormat();
        if (gifFormatRow != null) {
            gifFormatRow.setSubtitle(StringRef.str(gifFormatLabelKey(gifFormat)));
        }
        if (gifQualityRow != null) {
            boolean showQuality = shouldShowGifQuality(gifFormat);
            gifQualityRow.setVisibility(showQuality ? View.VISIBLE : View.GONE);
            if (showQuality) {
                gifQualityRow.setSubtitle(StringRef.str(gifQualityLabelKey(DownloadSettings.gifQuality())));
            }
        }
    }

    static boolean shouldShowGifQuality(@Nullable String gifFormat) {
        return DownloadSettings.GIF_FORMAT_GIF.equals(gifFormat)
                || DownloadSettings.GIF_FORMAT_WEBP.equals(gifFormat);
    }

    static String gifFormatLabelKey(@Nullable String gifFormat) {
        if (DownloadSettings.GIF_FORMAT_GIF.equals(gifFormat)) {
            return "piko_newx_inline_download_gif_format_gif";
        }
        if (DownloadSettings.GIF_FORMAT_WEBP.equals(gifFormat)) {
            return "piko_newx_inline_download_gif_format_webp";
        }
        return "piko_newx_inline_download_gif_format_mp4";
    }

    static String gifQualityLabelKey(@Nullable String gifQuality) {
        if (DownloadSettings.GIF_QUALITY_COMPACT.equals(gifQuality)) {
            return "piko_newx_inline_download_gif_quality_compact";
        }
        if (DownloadSettings.GIF_QUALITY_HIGH.equals(gifQuality)) {
            return "piko_newx_inline_download_gif_quality_high";
        }
        return "piko_newx_inline_download_gif_quality_balanced";
    }

    private static CharSequence folderSubtitle(
            Context context,
            NewXDownloadFolders.MediaKind kind
    ) {
        String path = NewXDownloadFolders.displayPath(kind);
        if (path == null) {
            // Restore the display label from the saved URI when backups omit it.
            android.net.Uri tree = NewXDownloadFolders.treeUri(kind);
            path = tree == null ? null : NewXDownloadFolders.displayPathFor(tree);
        }
        if (path == null) {
            return StringRef.str("piko_newx_download_options_folder_not_set");
        }
        switch (NewXDownloadFolders.destinationState(context, kind)) {
            case LIVE:
                // The temporary grant may stop working after a restart.
                return path + " \u2014 " + StringRef.str("piko_newx_download_options_folder_session");
            case UNUSABLE:
                return path + " \u2014 " + StringRef.str("piko_newx_download_options_folder_denied");
            default:
                return path;
        }
    }

    private void openPicker(NewXDownloadFolders.MediaKind kind) {
        Activity activity = getActivity();
        if (activity == null) return;

        NewXDownloadFolders.choose(activity, kind);
    }

    private void showFilenameEditor() {
        Activity activity = getActivity();
        if (activity == null) return;

        LinearLayout form = new LinearLayout(activity);
        form.setOrientation(LinearLayout.VERTICAL);
        form.setPadding(Theme.dpToPx(activity, 24f), 0, Theme.dpToPx(activity, 24f), 0);

        EditText input = SettingsUi.textInput(activity, null, InputType.TYPE_CLASS_TEXT);
        input.setText(DownloadSettings.filenameTemplate());
        input.setSelection(input.length());
        form.addView(input, new LinearLayout.LayoutParams(-1, -2));

        TextView preview = SettingsUi.summaryText(activity);
        preview.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
        LinearLayout.LayoutParams previewParams = new LinearLayout.LayoutParams(-1, -2);
        previewParams.topMargin = Theme.dpToPx(activity, 12f);
        form.addView(preview, previewParams);

        TextView filenameHint = SettingsUi.summaryText(activity);
        filenameHint.setText(StringRef.str("piko_newx_download_options_filename_hint"));
        LinearLayout.LayoutParams hintParams = new LinearLayout.LayoutParams(-1, -2);
        hintParams.topMargin = Theme.dpToPx(activity, 6f);
        form.addView(filenameHint, hintParams);

        HorizontalScrollView chips = new HorizontalScrollView(activity);
        chips.setHorizontalScrollBarEnabled(false);
        chips.addView(tokenChips(activity, input), new ViewGroup.LayoutParams(-2, -2));
        form.addView(chips, tokenRowParams(activity));

        DialogView dialog = new DialogView(activity)
                .setTitle(StringRef.str("piko_newx_download_filename_title"))
                .setScrollableBodyView(form);
        dialog.getDialog().setCanceledOnTouchOutside(true);

        ButtonView reset = SettingsUi.dialogButton(
                activity,
                StringRef.str("piko_newx_download_options_filename_reset")
        );
        reset.setOnClickListener(ignored -> {
            input.setText(DownloadFileName.DEFAULT_TEMPLATE);
            input.setSelection(input.length());
        });

        ButtonView save = SettingsUi.dialogButton(
                activity,
                StringRef.str("piko_newx_settings_ok")
        );

        Runnable updatePreview = () -> {
            String value = input.getText() == null ? "" : input.getText().toString();
            String error = DownloadFileName.validationError(value);
            if (error != null) {
                preview.setText(error);
                preview.setTextColor(Theme.error(activity));
                save.setEnabled(false);
            } else {
                preview.setText(StringRef.str(
                        "piko_newx_download_options_filename_preview",
                        DownloadFileName.preview(value)
                ));
                preview.setTextColor(Theme.secondaryText(activity));
                save.setEnabled(true);
            }
        };

        input.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence text, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence text, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable editable) {
                updatePreview.run();
            }
        });
        updatePreview.run();

        save.setOnClickListener(ignored -> {
            String value = input.getText().toString();
            String error = DownloadFileName.validationError(value);
            if (error != null) {
                Utils.showToastShort(error);
                return;
            }
            if (!DownloadSettings.filenameTemplate().equals(value)) {
                DownloadSettings.setString(DownloadSettings.FILENAME_TEMPLATE, value);
            }
            dialog.dismiss();
            refresh();
        });

        ButtonView cancel = SettingsUi.dialogButton(
                activity,
                StringRef.str("piko_newx_settings_cancel")
        );
        cancel.setOnClickListener(ignored -> dialog.dismiss());

        dialog.addButton(reset).addButton(cancel).addButton(save).show();
    }

    private void showExternalDownloaderEditor() {
        Activity activity = getActivity();
        if (activity == null) return;

        LinearLayout form = new LinearLayout(activity);
        form.setOrientation(LinearLayout.VERTICAL);
        form.setPadding(Theme.dpToPx(activity, 24f), 0, Theme.dpToPx(activity, 24f), 0);

        EditText input = SettingsUi.textInput(activity, null, InputType.TYPE_CLASS_TEXT);
        input.setHint("com.junkfood.seal");
        input.setText(DownloadSettings.externalDownloaderPackage());
        input.setSelection(input.length());
        form.addView(input, new LinearLayout.LayoutParams(-1, -2));

        TextView hint = SettingsUi.summaryText(activity);
        hint.setText(StringRef.str("piko_newx_download_options_external_downloader_hint"));
        LinearLayout.LayoutParams hintParams = new LinearLayout.LayoutParams(-1, -2);
        hintParams.topMargin = Theme.dpToPx(activity, 8f);
        form.addView(hint, hintParams);

        HorizontalScrollView chips = new HorizontalScrollView(activity);
        chips.setHorizontalScrollBarEnabled(false);
        LinearLayout chipRow = new LinearLayout(activity);
        chipRow.setOrientation(LinearLayout.HORIZONTAL);
        for (String[] preset : ExternalDownloaderRouter.KNOWN_PRESETS) {
            ButtonView chip = new ButtonView(
                    activity,
                    ButtonView.ButtonStyle.TONAL,
                    preset[0]
            );
            chip.setMinimumHeight(Theme.dpToPx(activity, 48f));
            chip.setOnClickListener(ignored -> {
                input.setText(preset[1]);
                input.setSelection(input.length());
            });
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-2, -2);
            params.setMarginEnd(Theme.dpToPx(activity, 8f));
            chipRow.addView(chip, params);
        }
        chips.addView(chipRow, new ViewGroup.LayoutParams(-2, -2));
        form.addView(chips, tokenRowParams(activity));

        DialogView dialog = new DialogView(activity)
                .setTitle(StringRef.str("piko_newx_download_options_external_downloader"))
                .setScrollableBodyView(form);
        dialog.getDialog().setCanceledOnTouchOutside(true);

        ButtonView clear = SettingsUi.dialogButton(
                activity,
                StringRef.str("piko_newx_download_options_external_downloader_clear")
        );
        clear.setOnClickListener(ignored -> {
            input.setText("");
        });

        ButtonView cancel = SettingsUi.dialogButton(
                activity,
                StringRef.str("piko_newx_settings_cancel")
        );
        cancel.setOnClickListener(ignored -> dialog.dismiss());

        ButtonView save = SettingsUi.dialogButton(
                activity,
                StringRef.str("piko_newx_settings_ok")
        );
        save.setOnClickListener(ignored -> {
            String value = input.getText() == null ? "" : input.getText().toString().trim();
            if (!DownloadSettings.externalDownloaderPackage().equals(value)) {
                DownloadSettings.setString(DownloadSettings.EXTERNAL_DOWNLOADER_PACKAGE, value);
            }
            dialog.dismiss();
            refresh();
        });

        dialog.addButton(clear).addButton(cancel).addButton(save).show();
    }

    private void showGifFormatEditor() {
        String[] values = {
                DownloadSettings.GIF_FORMAT_MP4,
                DownloadSettings.GIF_FORMAT_GIF,
                DownloadSettings.GIF_FORMAT_WEBP,
        };
        String[] labels = {
                StringRef.str("piko_newx_inline_download_gif_format_mp4"),
                StringRef.str("piko_newx_inline_download_gif_format_gif"),
                StringRef.str("piko_newx_inline_download_gif_format_webp"),
        };
        showChoiceDialog(
                StringRef.str("piko_newx_inline_download_gif_format_title"),
                DownloadSettings.GIF_FORMAT,
                DownloadSettings.gifFormat(),
                values,
                labels
        );
    }

    private void showGifQualityEditor() {
        String[] values = {
                DownloadSettings.GIF_QUALITY_COMPACT,
                DownloadSettings.GIF_QUALITY_BALANCED,
                DownloadSettings.GIF_QUALITY_HIGH,
        };
        String[] labels = {
                StringRef.str("piko_newx_inline_download_gif_quality_compact"),
                StringRef.str("piko_newx_inline_download_gif_quality_balanced"),
                StringRef.str("piko_newx_inline_download_gif_quality_high"),
        };
        showChoiceDialog(
                StringRef.str("piko_newx_inline_download_gif_quality_title"),
                DownloadSettings.GIF_QUALITY,
                DownloadSettings.gifQuality(),
                values,
                labels
        );
    }

    private void showChoiceDialog(
            CharSequence title,
            String settingId,
            String currentValue,
            String[] values,
            String[] labels
    ) {
        Activity activity = getActivity();
        if (activity == null) return;

        LinearLayout list = new LinearLayout(activity);
        list.setOrientation(LinearLayout.VERTICAL);

        DialogView dialog = new DialogView(activity)
                .setTitle(title)
                .setScrollableBodyView(list);
        dialog.getDialog().setCanceledOnTouchOutside(true);

        ChoiceRow[] rows = new ChoiceRow[values.length];
        for (int i = 0; i < values.length; i++) {
            final int index = i;
            boolean selected = values[i].equals(currentValue);
            ChoiceRow row = SettingsUi.choiceRow(activity, labels[i], selected, false);
            row.setOnCheckedChangeListener(checked -> {
                if (!checked) return;
                for (int j = 0; j < rows.length; j++) {
                    if (j != index && rows[j] != null) {
                        rows[j].setChecked(false);
                    }
                }
                if (!values[index].equals(currentValue)) {
                    DownloadSettings.setString(settingId, values[index]);
                }
                dialog.dismiss();
                refresh();
            });
            rows[i] = row;
            list.addView(row);
        }

        ButtonView cancel = SettingsUi.dialogButton(
                activity,
                StringRef.str("piko_newx_settings_cancel")
        );
        cancel.setOnClickListener(ignored -> dialog.dismiss());
        dialog.addButton(cancel).show();
    }

    private static LinearLayout tokenChips(Activity activity, EditText input) {
        LinearLayout chips = new LinearLayout(activity);
        chips.setOrientation(LinearLayout.HORIZONTAL);
        for (String token : DownloadFileName.editorTokens()) {
            ButtonView chip = new ButtonView(
                    activity,
                    ButtonView.ButtonStyle.TONAL,
                    "{" + token + "}"
            );
            chip.setMinimumHeight(Theme.dpToPx(activity, 48f));
            chip.setOnClickListener(ignored -> insertToken(input, token));
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-2, -2);
            params.setMarginEnd(Theme.dpToPx(activity, 8f));
            chips.addView(chip, params);
        }
        return chips;
    }

    /** Inserts the token at the selection. */
    private static void insertToken(EditText input, String token) {
        String text = input.getText().toString();
        int start = Math.max(input.getSelectionStart(), 0);
        int end = Math.max(input.getSelectionEnd(), 0);
        if (start > end) {
            int swap = start;
            start = end;
            end = swap;
        }
        start = Math.min(start, text.length());
        end = Math.min(end, text.length());

        String insertion = "{" + token + "}";
        input.setText(text.substring(0, start) + insertion + text.substring(end));
        input.setSelection(start + insertion.length());
    }

    private static LinearLayout.LayoutParams tokenRowParams(Context context) {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, -2);
        params.topMargin = Theme.dpToPx(context, 8f);
        return params;
    }

    private ListItem optionRow(
            Context context,
            CharSequence title,
            IconView.IconType icon,
            View.OnClickListener listener
    ) {
        Theme.SettingsSnapshot snapshot =
                themeSettings != null ? themeSettings : Theme.snapshot();
        ListItem row = new ListItem(context, snapshot);
        row.setTitle(title);
        row.setNavigationIcon(icon);
        row.setOnClickListener(listener);
        return row;
    }

    private static LinearLayout.LayoutParams rowParams() {
        return new LinearLayout.LayoutParams(-1, -2);
    }

}
