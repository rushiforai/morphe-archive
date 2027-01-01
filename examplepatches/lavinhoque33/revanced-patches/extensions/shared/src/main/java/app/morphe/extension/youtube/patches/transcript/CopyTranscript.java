/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/5783
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 *
 * Modified by lavin33, 2026-12-04.
 */

package app.morphe.extension.youtube.patches.transcript;

import static app.morphe.extension.shared.utils.StringRef.str;

import android.content.Context;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.Switch;
import android.widget.TextView;

import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

import app.morphe.extension.shared.settings.preference.CustomDialogListPreference;
import app.morphe.extension.shared.settings.preference.CustomDialogListPreference.ListPreferenceArrayAdapter;
import app.morphe.extension.shared.ui.CustomDialog;
import app.morphe.extension.shared.ui.Dim;
import app.morphe.extension.shared.ui.SheetBottomDialog;
import app.morphe.extension.shared.utils.DownloadsFolder;
import app.morphe.extension.shared.utils.Logger;
import app.morphe.extension.shared.utils.Utils;
import app.morphe.extension.youtube.patches.ChaptersHookPatch;
import app.morphe.extension.youtube.patches.transcript.CaptionTrackRequest.Line;
import app.morphe.extension.youtube.patches.transcript.TranscriptFormat.Chapter;
import app.morphe.extension.youtube.settings.Settings;
import app.morphe.extension.youtube.shared.ForegroundPlaylist.Watch;
import app.morphe.extension.youtube.shared.PipDismissHelper;
import app.morphe.extension.youtube.shared.VideoInformation;
import app.morphe.extension.youtube.utils.ThemeUtils;

/**
 * Copies the transcript of a video, or saves it to a file.
 * <p>
 * The copy is in the language that the transcript panel opens with, which can differ from the
 * captions. The sheet of {@link #showOptions} changes the options and the language of one copy.
 */
final class CopyTranscript {

    private static final int ANIMATION_DURATION_MILLISECONDS = 300;

    /**
     * Share of the screen height the languages take up at most.
     */
    private static final int LANGUAGES_MAX_HEIGHT_PERCENT = 40;

    private static final int MAX_FILE_TITLE_LENGTH = 100;

    static final String SAVE_DIRECTORY = "RVX";

    /**
     * If the transcripts of the sheet are loading, so tapping again does not open a second sheet.
     * Only used on the main thread.
     */
    private static boolean loadingOptions;

    private interface TranscriptAction {
        /**
         * Called on a background thread.
         */
        void run(List<Line> lines) throws Exception;
    }

    private CopyTranscript() {
    }

    static void copyPlayingVideo() {
        copyDefault(VideoInformation.getVideoId(),
                Settings.COPY_TRANSCRIPT_CHAPTERS.get() ? getChapters() : List.of());
    }

    /**
     * Shorts have no chapters.
     */
    static void copyShort(String videoId) {
        copyDefault(videoId, List.of());
    }

    private static void copyDefault(String videoId, List<Chapter> chapters) {
        final boolean withTimestamps = Settings.COPY_TRANSCRIPT_TIMESTAMPS.get();
        Utils.runOnBackgroundThread(() -> {
            try {
                List<TranscriptSource> sources = TranscriptLoader.loadSources(videoId);
                if (sources.isEmpty()) {
                    Utils.showToastShort(str("morphe_transcript_empty"));
                } else {
                    copy(TranscriptLoader.loadLines(sources.get(0)), chapters, withTimestamps);
                }
            } catch (Exception ex) {
                onLoadFailure(ex);
            }
        });
    }

    private static void copy(List<Line> lines, List<Chapter> chapters, boolean withTimestamps) {
        String text = TranscriptFormat.TEXT.format(lines, chapters, withTimestamps);
        if (text.isEmpty()) {
            Utils.showToastShort(str("morphe_transcript_empty"));
            return;
        }

        Utils.runOnMainThread(() -> {
            try {
                Utils.setClipboard(text, str("morphe_transcript_copied"));
            } catch (RuntimeException ex) {
                Logger.printInfo(() -> "Transcript is over the size limit of the clipboard", ex);
                Utils.showToastLong(str("morphe_transcript_copy_too_large"));
            }
        });
    }

    private static void save(String title, TranscriptSource source, TranscriptFormat format,
                             List<Line> lines, List<Chapter> chapters, boolean withTimestamps) {
        if (lines.isEmpty()) {
            Utils.showToastShort(str("morphe_transcript_empty"));
            return;
        }

        String fileTitle = title.length() > MAX_FILE_TITLE_LENGTH
                ? title.substring(0, MAX_FILE_TITLE_LENGTH)
                : title;
        String fileName = DownloadsFolder.sanitizeFileName(fileTitle + " [" + source.label() + "]")
                + "." + format.extension;
        String path = DownloadsFolder.save(Utils.getContext(), SAVE_DIRECTORY, fileName,
                // Android renames a subtitle file with a type it does not know.
                format == TranscriptFormat.TEXT ? "text/plain" : "application/octet-stream",
                format.format(lines, chapters, withTimestamps));
        Utils.showToastLong(path == null
                ? str("morphe_transcript_save_error")
                : str("morphe_transcript_saved", path));
    }

    /**
     * Not printException, as this is usually a connection error.
     */
    private static void onLoadFailure(Exception ex) {
        Logger.printInfo(() -> "Could not load the transcript", ex);
        Utils.showToastShort(str("morphe_transcript_error"));
    }

    private static List<Chapter> getChapters() {
        ChaptersHookPatch.TimelineMarker[] markers = ChaptersHookPatch.getChapterMarkers();
        if (markers == null) {
            return List.of();
        }

        List<Chapter> chapters = new ArrayList<>(markers.length);
        for (ChaptersHookPatch.TimelineMarker marker : markers) {
            CharSequence title = marker.patch_getTitle();
            if (title != null && title.length() > 0) {
                chapters.add(new Chapter(marker.patch_getStartMillis(), title.toString()));
            }
        }
        return chapters;
    }

    /**
     * Opens a sheet with the options of one copy, which do not change the settings.
     *
     * @param button Button that was tapped. The sheet is not shown if its panel is closed meanwhile.
     */
    static void showOptions(View button) {
        if (loadingOptions) {
            return;
        }
        loadingOptions = true;

        String videoId = VideoInformation.getVideoId();
        String title = VideoInformation.getVideoTitle();
        Watch openedFrom = PlaylistTranscripts.current();
        List<Chapter> chapters = getChapters();
        Utils.runOnBackgroundThread(() -> {
            try {
                List<TranscriptSource> sources = TranscriptLoader.loadSources(videoId);
                Utils.runOnMainThread(() -> {
                    if (sources.isEmpty()) {
                        Utils.showToastShort(str("morphe_transcript_empty"));
                    } else if (button.isAttachedToWindow() && videoId.equals(VideoInformation.getVideoId())) {
                        Watch playlist = playlistForOptions(openedFrom, PlaylistTranscripts.current());
                        new OptionsSheet(button.getContext(), title, sources, chapters, playlist).show();
                    }
                });
            } catch (Exception ex) {
                onLoadFailure(ex);
            } finally {
                Utils.runOnMainThread(() -> loadingOptions = false);
            }
        });
    }

    /** A reused panel can show the same video under a different watch entry while sources load. */
    @Nullable
    static Watch playlistForOptions(@Nullable Watch openedFrom, @Nullable Watch current) {
        return openedFrom == current ? openedFrom : null;
    }

    static void choosePlaylistFormat(Context context, Watch playlist,
                                     boolean timestamps, @Nullable TranscriptSource source, @Nullable Runnable close) {
        String language;
        if (source == null) {
            language = str("morphe_transcript_playlist_default");
        } else if (source.translated()) {
            language = str("morphe_transcript_playlist_translate");
        } else {
            language = str("morphe_transcript_playlist_language", source.label());
        }
        chooseFormat(context, str(PlaylistTranscripts.TITLE) + "\n" + language, format -> {
            if (close != null) close.run();
            PlaylistTranscripts.start(context, playlist, format, timestamps, source);
        }, null);
    }

    private static void chooseFormat(Context context, String title, Consumer<TranscriptFormat> save,
                                     @Nullable Runnable playlist) {
        TranscriptFormat[] formats = TranscriptFormat.values();
        String[] names = new String[formats.length];
        for (int i = 0; i < names.length; i++) {
            names[i] = formats[i].displayName;
        }
        CustomDialogListPreference.createListDialog(context, title, names, names, null,
                index -> save.accept(formats[index]), playlist == null ? null : str(PlaylistTranscripts.TITLE),
                playlist).show();
    }

    private static final class OptionsSheet {
        private final Context context;
        private final String videoTitle;
        @Nullable private final Watch openedFrom;
        private final List<TranscriptSource> sources;
        private final List<Chapter> chapters;
        private final Switch timestampsSwitch;
        private final Switch chaptersSwitch;
        private final SheetBottomDialog.SlideDialog dialog;
        private int selectedSource;

        OptionsSheet(Context context, String videoTitle, List<TranscriptSource> sources, List<Chapter> chapters,
                     @Nullable Watch openedFrom) {
            this.context = context;
            this.videoTitle = videoTitle;
            this.openedFrom = openedFrom;
            this.sources = sources;
            this.chapters = chapters;

            LinearLayout mainLayout = SheetBottomDialog.createMainLayout(context, null);
            mainLayout.setPadding(Dim.dp16, 0, Dim.dp16, Dim.dp16);
            mainLayout.addView(SheetBottomDialog.createTitle(context, str("morphe_transcript_screen_title"),
                    ThemeUtils.getAppForegroundColor()));

            timestampsSwitch = createSwitch("morphe_transcript_copy_timestamps_title",
                    Settings.COPY_TRANSCRIPT_TIMESTAMPS.get());
            mainLayout.addView(timestampsSwitch);
            chaptersSwitch = createSwitch("morphe_transcript_copy_chapters_title",
                    Settings.COPY_TRANSCRIPT_CHAPTERS.get());
            if (!chapters.isEmpty()) {
                mainLayout.addView(chaptersSwitch);
            }

            TextView languageTitle = TranscriptViews.createSecondaryText(context, 14);
            languageTitle.setText(str("morphe_transcript_language_title"));
            languageTitle.setPadding(0, Dim.dp12, 0, Dim.dp4);
            mainLayout.addView(languageTitle);
            mainLayout.addView(createSourceList());
            mainLayout.addView(createButtons());

            dialog = SheetBottomDialog.createSlideDialog(context, mainLayout, ANIMATION_DURATION_MILLISECONDS);
            PipDismissHelper.dismissOnPip(dialog);
        }

        void show() {
            dialog.show();
        }

        private Switch createSwitch(String title, boolean checked) {
            Switch view = new Switch(context);
            view.setText(str(title));
            view.setTextSize(16);
            view.setTextColor(ThemeUtils.getAppForegroundColor());
            view.setMinHeight(Dim.dp48);
            view.setChecked(checked);
            return view;
        }

        private ListView createSourceList() {
            String[] labels = new String[sources.size()];
            // The position is the value, as two transcripts can have the same name.
            String[] values = new String[labels.length];
            for (int i = 0; i < labels.length; i++) {
                labels[i] = sources.get(i).label();
                values[i] = String.valueOf(i);
            }
            ListPreferenceArrayAdapter adapter = new ListPreferenceArrayAdapter(context,
                    CustomDialogListPreference.LAYOUT_REVANCED_CUSTOM_LIST_ITEM_CHECKED,
                    labels, values, values[selectedSource]);

            // The list can be long, such as for videos with many uploaded transcripts.
            ListView list = new ListView(context) {
                @Override
                protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
                    super.onMeasure(widthMeasureSpec, MeasureSpec.makeMeasureSpec(
                            Dim.getScreenHeight() * LANGUAGES_MAX_HEIGHT_PERCENT / 100, MeasureSpec.AT_MOST));
                }
            };
            list.setDivider(null);
            list.setAdapter(adapter);
            list.setOnItemClickListener((parent, view, position, id) -> {
                selectedSource = position;
                adapter.setSelectedValue(values[position]);
                adapter.notifyDataSetChanged();
            });
            return list;
        }

        private View createButtons() {
            Button copyButton = CustomDialog.createButton(context, null,
                    str("revanced_settings_import_copy"), this::copy, !DownloadsFolder.isSupported(), false);
            if (!DownloadsFolder.isSupported()) {
                LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT, Dim.dp36);
                params.setMargins(0, Dim.dp16, 0, 0);
                copyButton.setLayoutParams(params);
                return copyButton;
            }

            return CustomDialog.createButtonRow(context, copyButton,
                    CustomDialog.createButton(context, null,
                            str("morphe_settings_save"), this::chooseSaveFormat, true, false));
        }

        private void copy() {
            final boolean withTimestamps = timestampsSwitch.isChecked();
            List<Chapter> checkedChapters = getCheckedChapters();
            loadLines(lines -> CopyTranscript.copy(lines, checkedChapters, withTimestamps));
        }

        private void chooseSaveFormat() {
            Watch playlist = playlistForOptions(openedFrom, PlaylistTranscripts.current());
            chooseFormat(context, str("morphe_transcript_save_title"), this::save, playlist == null ? null
                    : () -> choosePlaylistFormat(context, playlist, timestampsSwitch.isChecked(),
                            sources.get(selectedSource), dialog::dismiss));
        }

        private void save(TranscriptFormat format) {
            final boolean withTimestamps = timestampsSwitch.isChecked();
            List<Chapter> checkedChapters = getCheckedChapters();
            TranscriptSource source = sources.get(selectedSource);
            loadLines(lines -> CopyTranscript.save(
                    videoTitle, source, format, lines, checkedChapters, withTimestamps));
        }

        private List<Chapter> getCheckedChapters() {
            return chaptersSwitch.isChecked() ? chapters : List.of();
        }

        private void loadLines(TranscriptAction action) {
            TranscriptSource source = sources.get(selectedSource);
            dialog.dismiss();
            Utils.runOnBackgroundThread(() -> {
                try {
                    action.run(TranscriptLoader.loadLines(source));
                } catch (Exception ex) {
                    onLoadFailure(ex);
                }
            });
        }
    }
}
