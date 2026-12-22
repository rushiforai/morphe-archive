/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04.
 */
package app.morphe.extension.music.patches.downloads;

import static app.morphe.extension.shared.utils.StringRef.str;

import android.app.Dialog;
import android.content.Context;
import android.text.InputType;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ScrollView;

import java.util.function.Consumer;

import app.morphe.extension.music.settings.Settings;
import app.morphe.extension.shared.ui.CustomDialog;
import app.morphe.extension.shared.utils.Utils;

/** Reuses Music's existing Stream downloads settings row and the shared themed dialog. */
public final class StreamSheet {
    private final Context context;
    private final Dialog dialog;
    private final LinearLayout actions;

    private StreamSheet(Context context, String title, String message) {
        this.context = context;
        var sheet = CustomDialog.create(context, title, message, null, context.getString(android.R.string.ok),
                () -> {}, null, null, null, true);
        dialog = sheet.first;
        // Keep message and actions in one scroll container, including landscape and large font sizes.
        var layout = sheet.second;
        ScrollView scroll = (ScrollView) layout.getChildAt(layout.getChildCount() - 2);
        actions = (LinearLayout) scroll.getChildAt(0);
        if (message.isEmpty()) actions.removeAllViews();
        else actions.getChildAt(0).setPadding(0, 0, 0, DownloadedCheck.dp(14));
    }

    private void button(String text, Runnable action) {
        View button = CustomDialog.createButton(context, dialog, text, action, false, true);
        var params = new LinearLayout.LayoutParams(-1, DownloadedCheck.dp(44));
        params.bottomMargin = DownloadedCheck.dp(6);
        actions.addView(button, params);
    }

    static void network(Consumer<Boolean> start) {
        StreamTransfers.load();
        if (!StreamTransfers.wifi || DownloadNetwork.eligibleWifi() != null) {
            start.accept(StreamTransfers.wifi);
            return;
        }
        var activity = Utils.getActivity();
        if (activity == null) return;
        CustomDialog.create(activity, str("morphe_music_transfer_wifi"), str("morphe_music_transfer_mobile"),
                null, str("morphe_music_transfer_once"), () -> start.accept(false), null,
                str("morphe_music_transfer_wait"), () -> start.accept(true), true).first.show();
    }

    static void song(String id) {
        var activity = Utils.getActivity();
        if (activity == null || activity.isFinishing()) return;
        var sheet = new StreamSheet(activity, str("morphe_music_transfer_manage"), "");
        sheet.button(str("queue_play_next"), () -> OfflineReplay.dispatchCommand(OnlineQueueCommand.insert(id, true)));
        sheet.button(str("queue_add"), () -> OfflineReplay.dispatchCommand(OnlineQueueCommand.insert(id, false)));
        sheet.button(str("morphe_music_mixes_start_radio"), () -> MixLibrary.startRadio(id));
        sheet.button(str("morphe_music_transfer_manage"), () -> single(id));
        sheet.dialog.show();
    }

    static void single(String id) {
        var activity = Utils.getActivity();
        if (activity == null) return;
        var task = StreamTransfers.single(id);
        String record = StreamTransfers.singles().getString(id, null);
        var sheet = new StreamSheet(activity, str("morphe_music_transfer_manage"), task != null ? task.detail()
                : record == null ? "" : record.substring(1));
        if (task != null || record != null) {
            if (task != null) sheet.button(str("morphe_music_downloads_pause"),
                    () -> Utils.runOnBackgroundThread(() -> StreamTransfers.pause(id)));
            else sheet.button(str("morphe_music_downloads_resume"), () -> LocalDownloadManager.resumeSingle(id, false));
            sheet.button(str("morphe_music_transfer_cancel"),
                    () -> Utils.runOnBackgroundThread(() -> StreamTransfers.cancel(id)));
        } else {
            sheet.button(str("morphe_music_transfer_quality"), () -> quality(activity, id, true));
            sheet.button(str("morphe_music_remove_download"), () -> DownloadRemoval.confirmSong(id));
        }
        sheet.dialog.show();
    }

    static void source(String id) {
        Utils.runOnBackgroundThread(() -> {
            var source = OfflineCopyStore.source(id);
            String detail = source == null ? "" : new StreamLibrary().details(source);
            Utils.runOnMainThread(() -> {
                var activity = Utils.getActivity();
                if (activity == null || activity.isFinishing()) return;
                var task = StreamTransfers.list(id);
                if (source == null && task == null) return;
                var sheet = new StreamSheet(activity, source == null ? task.title() : source.title(),
                        task == null ? detail : task.detail() + "\n" + detail);
                if (source != null) sheet.button(str("morphe_music_transfer_play"), () -> {
                    if (!OfflineReplay.playSavedSource(id)) Utils.showToastShort(
                            str("morphe_music_offline_library_not_ready"));
                });
                if (task != null) {
                    sheet.button(str("morphe_music_downloads_pause"), () -> PlaylistPause.requestPause(id));
                } else {
                    if (DownloadedMarkers.canResumeStreamSource(id)) {
                        sheet.button(str("morphe_music_downloads_resume"), () -> PlaylistDownloads.resume(id));
                    }
                    sheet.button(str("morphe_music_transfer_update"), () -> PlaylistDownloads.start(id, false, false));
                    sheet.button(str("morphe_music_transfer_repair"), () -> PlaylistDownloads.repair(id));
                    sheet.button(str("morphe_music_transfer_quality"), () -> quality(activity, id, false));
                }
                sheet.button(str("morphe_music_remove_download"), () -> DownloadRemoval.confirmSource(id));
                sheet.dialog.show();
            });
        });
    }

    private static void quality(Context context, String id, boolean single) {
        String audio = str("morphe_music_download_quality_" + Settings.DOWNLOAD_QUALITY.get().name()
                .toLowerCase(java.util.Locale.ROOT));
        String video = single ? "" : " · " + Settings.VIDEO_DOWNLOAD_QUALITY.get().rung() + "p";
        CustomDialog.create(context, str("morphe_music_transfer_quality"),
                str("morphe_music_transfer_replace", audio + video), null, str("morphe_music_transfer_apply"), () -> {
                    if (single) LocalDownloadManager.replace(id);
                    else PlaylistDownloads.start(id, false, true);
                }, null, null, null, true).first.show();
    }

    public static void manage(Context context, StreamDownloads.Summary summary, Runnable delete) {
        StreamTransfers.load();
        var library = new StreamLibrary();
        var sources = new java.util.ArrayList<>(OfflineCopyStore.sources());
        sources.removeIf(source -> !OfflineCopyStore.ownsStreamSource(source));
        var singles = StreamTransfers.singles().getAll();
        Utils.runOnMainThread(() -> {
            if (context instanceof android.app.Activity activity && activity.isFinishing()) return;
            var sheet = new StreamSheet(context, str("morphe_music_stream_downloads_title"), library.summary(summary));
            sheet.button(str("morphe_music_transfer_speed", StreamTransfers.limit), () -> number(context, true));
            sheet.button(str("morphe_music_transfer_parallel", StreamTransfers.parallel), () -> number(context, false));
            sheet.button(str("morphe_music_transfer_wifi") + (StreamTransfers.wifi ? " ✓" : ""), () -> {
                StreamTransfers.wifi = !StreamTransfers.wifi;
                StreamTransfers.options().edit().putBoolean("wifi", StreamTransfers.wifi).apply();
                Utils.showToastShort(str(StreamTransfers.wifi ? "morphe_music_transfer_wifi"
                        : "morphe_music_transfer_any"));
            });
            sheet.button(str("morphe_music_transfer_sort"), () -> sort(context));
            for (var entry : singles.entrySet()) {
                String id = entry.getKey();
                String value = entry.getValue().toString();
                var task = StreamTransfers.single(id);
                String label = task != null ? task.detail() : str(Character.toUpperCase(value.charAt(0)) == 'F'
                        ? "morphe_music_transfer_retry" : "morphe_music_downloads_resume");
                sheet.button(value.substring(1) + " · " + label, () -> single(id));
            }
            for (var source : sources) {
                sheet.button(source.title(), () -> source(source.id()));
            }
            sheet.button(str("morphe_music_stream_downloads_delete_title"), delete);
            sheet.dialog.show();
        });
    }

    private static void sort(Context context) {
        var sheet = new StreamSheet(context, str("morphe_music_transfer_sort"), "");
        for (int index = 0; index < 4; index++) {
            int order = index;
            sheet.button(str("morphe_music_transfer_sort_" + index), () -> {
                StreamTransfers.options().edit().putInt("sort", order).apply();
                DownloadsPage.onCopiesChanged();
            });
        }
        sheet.dialog.show();
    }

    private static void number(Context context, boolean speed) {
        var field = CustomDialog.createEditText(context);
        field.setInputType(InputType.TYPE_CLASS_NUMBER);
        field.setText(Integer.toString(speed ? StreamTransfers.limit : StreamTransfers.parallel));
        field.selectAll();
        var sheet = CustomDialog.create(context, str(speed ? "morphe_music_transfer_speed_title"
                : "morphe_music_transfer_parallel_title"), "", field, context.getString(android.R.string.ok), () -> {
            try {
                int value = Integer.parseInt(field.getText().toString());
                if (value < 0 || !speed && (value < 1 || value > 6)) throw new NumberFormatException();
                if (speed) StreamTransfers.limit = value;
                else StreamTransfers.parallel = value;
                StreamTransfers.options().edit().putInt(speed ? "limit" : "parallel", value).apply();
            } catch (NumberFormatException ex) {
                Utils.showToastShort(str("morphe_music_transfer_invalid"));
            }
        }, null, null, null, true);
        sheet.first.show();
    }
}
