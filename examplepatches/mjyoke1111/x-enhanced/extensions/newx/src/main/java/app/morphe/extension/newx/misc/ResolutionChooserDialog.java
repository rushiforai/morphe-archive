package app.morphe.extension.newx.misc;

import android.app.Activity;
import android.content.Context;
import android.widget.LinearLayout;

import java.util.Collections;
import java.util.List;
import java.util.Locale;

import app.morphe.extension.crimera.sheet.BottomSheetView;
import app.morphe.extension.crimera.sheet.IconView;
import app.morphe.extension.crimera.sheet.ListItem;
import app.morphe.extension.newx.settings.NewXLogger;
import app.morphe.extension.newx.ui.Theme;
import app.morphe.extension.newx.utils.NewXUtils;

/**
 * Bottom sheet that lets the user pick one image size or video variant before saving.
 *
 * <p>Image options are the original resolution plus the twimg named sizes; video options are the
 * mp4 variants, labelled with the resolution encoded in each variant URL. Media with a single
 * option is passed straight back to the caller instead of showing a one-row sheet.
 */
public final class ResolutionChooserDialog {
    private static final String LOG_PREFIX = "[PikoNewX][ResolutionChooser] ";

    public interface OnResolutionSelectedListener {
        void onResolutionSelected(InlineDownloadButton.DownloadItem option);
    }

    private ResolutionChooserDialog() {
    }

    public static void show(
            Context context,
            InlineDownloadButton.DownloadItem item,
            String username,
            OnResolutionSelectedListener listener
    ) {
        if (context == null || item == null || listener == null) return;
        boolean offerAudioExtract = canExtractAudio(item);
        if (item.resolutionOptions.size() <= 1 && !offerAudioExtract) {
            listener.onResolutionSelected(item);
            return;
        }

        Activity activity = NewXUtils.findActivity(context);
        Activity current = activity != null ? activity : InlineDownloadButton.currentActivity();
        if (current == null || current.isFinishing() || current.isDestroyed()) {
            NewXLogger.printInfo(() -> LOG_PREFIX + "show skipped unavailable activity");
            listener.onResolutionSelected(item);
            return;
        }

        BottomSheetView dialog = new BottomSheetView(current);
        dialog.setTitle(isImage(item) ? "Choose resolution" : "Choose quality");
        dialog.setSubtitle(subtitleFor(item, username));

        Theme.SettingsSnapshot themeSettings = Theme.snapshot();
        LinearLayout listContainer = new LinearLayout(current);
        listContainer.setOrientation(LinearLayout.VERTICAL);

        List<InlineDownloadButton.DownloadItem> options = item.resolutionOptions.isEmpty()
                ? Collections.singletonList(item)
                : item.resolutionOptions;
        for (InlineDownloadButton.DownloadItem option : options) {
            ListItem row = new ListItem(current, themeSettings);
            row.setTitle(option.label);
            row.setSubtitle(option.detail != null ? option.detail : option.resolution);
            row.setLeadingIcon(
                    resolveIconType(item),
                    themeSettings.primaryAccent(current),
                    themeSettings.surfaceVariant(current)
            );
            row.setOnClickListener(ignored -> {
                NewXLogger.printInfo(() -> LOG_PREFIX + "selected " + option.label);
                dialog.dismiss();
                listener.onResolutionSelected(option);
            });
            listContainer.addView(row);
        }

        if (offerAudioExtract) {
            InlineDownloadButton.DownloadItem bestSource = options.get(0);
            InlineDownloadButton.DownloadItem audioOption = new InlineDownloadButton.DownloadItem(
                    bestSource.url,
                    "m4a",
                    "audio/mp4",
                    "Extract audio (.m4a)",
                    item.thumbnailUrl,
                    item.thumbnailCacheUrl,
                    null,
                    "Audio only \u00b7 M4A",
                    null,
                    Collections.emptyList()
            );
            ListItem audioRow = new ListItem(current, themeSettings);
            audioRow.setTitle(audioOption.label);
            audioRow.setSubtitle(audioOption.detail);
            audioRow.setLeadingIcon(
                    IconView.IconType.DOWNLOAD,
                    themeSettings.primaryAccent(current),
                    themeSettings.surfaceVariant(current)
            );
            audioRow.setOnClickListener(ignored -> {
                NewXLogger.printInfo(() -> LOG_PREFIX + "selected audio extraction (.m4a)");
                dialog.dismiss();
                listener.onResolutionSelected(audioOption);
            });
            listContainer.addView(audioRow);
        }

        dialog.setScrollableBodyView(listContainer);
        dialog.show();
        NewXLogger.printInfo(() -> LOG_PREFIX + "shown options=" + options.size()
                + " audioExtract=" + offerAudioExtract);
    }

    static boolean canExtractAudio(InlineDownloadButton.DownloadItem item) {
        if (item == null || item.mimeType == null) return false;
        if (!item.mimeType.startsWith("video/")) return false;
        if (item.label != null && item.label.toLowerCase(Locale.ROOT).contains("gif")) return false;
        return !DownloadRemuxer.isGifSourceUrl(item.url);
    }

    private static String subtitleFor(
            InlineDownloadButton.DownloadItem item,
            String username
    ) {
        StringBuilder builder = new StringBuilder();
        if (username != null && !username.trim().isEmpty()) {
            builder.append("From @").append(username.trim());
        }
        if (item.resolution != null) {
            if (builder.length() > 0) builder.append(" · ");
            builder.append(item.resolution);
        }
        return builder.length() == 0 ? null : builder.toString();
    }

    static boolean isImage(InlineDownloadButton.DownloadItem item) {
        return item != null
                && item.mimeType != null
                && item.mimeType.startsWith("image/")
                && !item.mimeType.equalsIgnoreCase("image/gif");
    }

    private static IconView.IconType resolveIconType(InlineDownloadButton.DownloadItem item) {
        if ((item.mimeType != null && item.mimeType.equalsIgnoreCase("image/gif"))
                || (item.label != null && item.label.toLowerCase(Locale.ROOT).contains("gif"))) {
            return IconView.IconType.GIF;
        }
        return isImage(item) ? IconView.IconType.IMAGE : IconView.IconType.VIDEO;
    }
}
