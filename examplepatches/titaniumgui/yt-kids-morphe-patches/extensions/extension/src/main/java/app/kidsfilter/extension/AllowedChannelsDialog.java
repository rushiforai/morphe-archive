package app.kidsfilter.extension;

import android.app.Activity;
import android.app.AlertDialog;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Extension-built dialog listing the allowed channels (name + id) with remove,
 * plus an action to enter or end parent mode. Opened from the app's parent settings screen,
 * which is already behind the app's parental gate.
 */
final class AllowedChannelsDialog {

    private AllowedChannelsDialog() {
    }

    static void show(final Activity activity) {
        if (activity == null || activity.isFinishing()) return;

        LinkedHashMap<String, String> channels = KidsFilter.allowedChannelsCopy();
        final ArrayList<String> ids = new ArrayList<>(channels.size());
        final ArrayList<String> names = new ArrayList<>(channels.size());
        CharSequence[] labels = new CharSequence[channels.size()];
        int i = 0;
        for (Map.Entry<String, String> entry : channels.entrySet()) {
            ids.add(entry.getKey());
            names.add(entry.getValue());
            labels[i++] = entry.getValue() + "\n" + entry.getKey();
        }

        final boolean parentMode = KidsFilter.isParentModeActive();
        String title = "Allowed channels";
        if (parentMode) {
            long minutes = Math.max(1, (KidsFilter.parentModeRemainingMs() + 59_999) / 60_000);
            title += " (parent mode: " + minutes + " min left)";
        }

        AlertDialog.Builder builder = new AlertDialog.Builder(activity).setTitle(title);
        if (labels.length == 0) {
            builder.setMessage("No channels are allowed yet, so all videos are blocked.\n\n"
                    + "Enter parent mode, open a video or channel, and tap \"Allow this channel\".");
        } else {
            builder.setItems(labels, (dialog, which) ->
                    confirmRemove(activity, ids.get(which), names.get(which)));
        }
        builder.setPositiveButton(parentMode ? "End parent mode" : "Enter parent mode (15 min)",
                (dialog, which) -> {
                    if (parentMode) {
                        KidsFilter.endParentMode();
                    } else {
                        KidsFilter.enterParentMode();
                    }
                });
        builder.setNegativeButton("Close", null);
        builder.setNeutralButton("Backup", (dialog, which) -> showBackup(activity));
        builder.show();
    }

    private static void showBackup(final Activity activity) {
        if (activity.isFinishing()) return;
        new AlertDialog.Builder(activity)
                .setTitle("Back up allowed channels")
                .setItems(new CharSequence[]{"Export to a file", "Import from a file"},
                        (dialog, which) -> {
                            if (which == 0 && KidsFilter.allowedChannelsCopy().isEmpty()) {
                                KidsFilter.toast("There are no channels to export");
                                return;
                            }
                            BackupActivity.start(activity, which == 1);
                        })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private static void confirmRemove(final Activity activity, final String id, String name) {
        if (activity.isFinishing()) return;
        new AlertDialog.Builder(activity)
                .setTitle("Remove channel?")
                .setMessage(name + "\n" + id)
                .setPositiveButton("Remove", (dialog, which) -> {
                    KidsFilter.removeChannel(id);
                    KidsFilter.toast("Channel removed");
                    KidsFilter.refreshWatchButton();
                    show(activity);
                })
                .setNegativeButton("Cancel", (dialog, which) -> show(activity))
                .show();
    }
}
