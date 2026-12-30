package app.template.extension.zalo.call;

import android.app.Activity;
import android.app.Dialog;
import android.content.Intent;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.text.TextUtils;
import android.text.format.DateUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.List;

import app.template.extension.zalo.buglog.NezumiLog;
import app.template.extension.zalo.buglog.Patch;
import app.template.extension.zalo.chat.ChatInfoRows;
import app.template.extension.zalo.lock.LockNames;
import app.template.extension.zalo.schedule.ScheduleLabels;
import app.template.extension.zalo.shared.ZaloEnv;
import app.template.extension.zalo.ui.Avatars;
import app.template.extension.zalo.ui.ZaloForm;
import app.template.extension.zalo.ui.ZaloUi;
import app.template.extension.zalo.vault.VaultViews;

/** The call recordings of one conversation, or of one call in it: play, open with another app, share, delete. */
final class RecordingsPage {
    private static final String TAG = "RecordingsPage";

    private final Activity activity;
    private final String uid;
    /** The conversation's name, may be empty. */
    private final String name;
    private final boolean dark;
    private final boolean vi;
    /** Null while only the player is shown. */
    private Dialog page;
    private LinearLayout list;
    /** Uris of the recordings to list, null for all of the conversation. */
    private List<String> only;

    static void show(Activity activity, ChatInfoRows.Chat chat) {
        new RecordingsPage(activity, chat.uid, chat.name()).open(chat::refresh);
    }

    /** The recordings of one call: plays the only one, lists several. */
    static void show(Activity activity, String uid, List<CallRecording> call) {
        RecordingsPage shown = new RecordingsPage(activity, uid, LockNames.lookup(uid));
        if (call.size() == 1) {
            shown.play(call.get(0));
            return;
        }
        shown.only = new ArrayList<>();
        for (CallRecording recording : call) shown.only.add(recording.uri);
        shown.open(() -> { });
    }

    private RecordingsPage(Activity activity, String uid, String chatName) {
        this.activity = activity;
        this.uid = uid;
        dark = ZaloUi.isDarkMode(activity);
        vi = ZaloEnv.isVietnamese(Patch.CALL_RECORDING, activity);
        name = chatName == null ? "" : chatName.trim();
    }

    private void open(Runnable onClosed) {
        page = ZaloUi.page(activity, vi ? "Bản ghi cuộc gọi" : "Call recordings", dark);
        if (!name.isEmpty()) ZaloUi.setPageSubtitle(page, name);
        list = page.findViewById(android.R.id.content).findViewWithTag("nezumi-list");
        page.setOnDismissListener(dialog -> onClosed.run());
        VaultViews.showPage(page);
        load();
    }

    private void load() {
        if (page == null) return;
        new Thread(() -> {
            List<CallRecording> found = RecordingIndex.available(activity,
                ZaloEnv.currentAccount(Patch.CALL_RECORDING), uid);
            if (only != null) found.removeIf(recording -> !only.contains(recording.uri));
            activity.runOnUiThread(() -> render(found));
        }, "NezumiCallRecList").start();
    }

    private void render(List<CallRecording> recordings) {
        if (recordings.isEmpty()) {
            page.dismiss();
            return;
        }
        list.removeAllViews();
        String date = null;
        for (CallRecording recording : recordings) {
            String next = ScheduleLabels.date(recording.startedAt, vi);
            if (!next.equals(date)) ZaloUi.addGroup(list, activity, next, dark);
            date = next;
            list.addView(row(recording));
        }
        ZaloUi.trimGroupDividers(list);
    }

    private View row(CallRecording recording) {
        String title = title(recording);
        View row = ZaloUi.row(activity, title, ZaloUi.icon(activity, recording.video ? "video" : "call", dark),
            false, dark, null);
        String clock = ScheduleLabels.clock(activity, recording.startedAt);
        ZaloUi.setRowNote(ZaloUi.rowTitle(row), title, recording.durationMs < 0 ? clock
            : clock + " · " + DateUtils.formatElapsedTime(recording.durationMs / 1000), dark);
        TextView more = centered("\u22EE", 22, ZaloUi.secondaryText(dark));
        more.setContentDescription(vi ? "Thao tác khác" : "More actions");
        more.setOnClickListener(view -> actions(recording));
        ((LinearLayout) ZaloUi.rowTitle(row).getParent()).addView(more, new LinearLayout.LayoutParams(px(48), px(48)));
        row.setOnClickListener(view -> play(recording));
        return row;
    }

    private String title(CallRecording recording) {
        if (vi) return "Cuộc gọi " + (recording.video ? "video " : "thoại ") + (recording.outgoing ? "đi" : "đến");
        return (recording.outgoing ? "Outgoing " : "Incoming ") + (recording.video ? "video call" : "voice call");
    }

    private void play(CallRecording recording) {
        String time = ScheduleLabels.time(activity, recording.startedAt, vi);
        Dialog screen = ZaloUi.page(activity, recording.video ? title(recording) : vi ? "Bản ghi cuộc gọi" : "Call recording", dark);
        LinearLayout body = VaultViews.replaceBody(screen);
        FrameLayout stage = new FrameLayout(activity);
        body.addView(stage, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1));
        if (recording.video) {
            ZaloUi.setPageSubtitle(screen, name.isEmpty() ? time : name + " · " + time);
            stage.setBackgroundColor(0xFF000000);
        } else {
            stage.addView(about(recording, time), new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.CENTER));
        }

        LinearLayout panel = new LinearLayout(activity);
        panel.setOrientation(LinearLayout.VERTICAL);
        GradientDrawable background = new GradientDrawable();
        background.setColor(ZaloUi.surface(activity, dark));
        float radius = recording.video ? 0 : px(20);
        background.setCornerRadii(new float[] { radius, radius, radius, radius, 0, 0, 0, 0 });
        panel.setBackground(background);
        panel.setPadding(px(12), px(14), px(12), px(12));
        panel.setOnApplyWindowInsetsListener((view, insets) -> {
            view.setPadding(px(12), px(14), px(12), px(12) + insets.getSystemWindowInsetBottom());
            return insets;
        });
        RecordingPlayer player = new RecordingPlayer(activity, dark, vi, Uri.parse(recording.uri), recording.video ? stage : null,
            () -> toast(vi ? "Không phát được trong Zalo, hãy mở bằng ứng dụng khác" : "Zalo cannot play it, open it with another app"));
        player.addAction("share", vi ? "Chia sẻ" : "Share", false, () -> {
            player.pause();
            share(recording);
        });
        player.addAction("more_grid", vi ? "App khác" : "Other app", false, () -> {
            player.pause();
            openWith(recording);
        });
        player.addAction("delete", vi ? "Xóa" : "Delete", true, () -> {
            player.pause();
            confirmDelete(recording, screen::dismiss);
        });
        panel.addView(player);
        body.addView(panel);
        screen.setOnDismissListener(dialog -> player.release());
        VaultViews.showPage(screen);
    }

    /** Who a voice recording is with, which call it was and when. */
    private View about(CallRecording recording, String time) {
        LinearLayout about = new LinearLayout(activity);
        about.setOrientation(LinearLayout.VERTICAL);
        about.setGravity(Gravity.CENTER_HORIZONTAL);
        about.setPadding(px(24), px(16), px(24), px(16));
        int accent = ZaloUi.accentColor(dark);
        FrameLayout disc = new FrameLayout(activity);
        GradientDrawable circle = new GradientDrawable();
        circle.setShape(GradientDrawable.OVAL);
        circle.setColor(accent & 0x00FFFFFF | 0x26000000);
        disc.setBackground(circle);
        String initials = Avatars.initials(name);
        if (initials.isEmpty()) {
            ImageView icon = new ImageView(activity);
            icon.setImageDrawable(ZaloUi.icon(activity, "call", dark));
            disc.addView(icon, new FrameLayout.LayoutParams(px(44), px(44), Gravity.CENTER));
        } else {
            TextView letters = centered(initials, 38, accent);
            letters.setTypeface(Typeface.create(letters.getTypeface(), Typeface.BOLD));
            disc.addView(letters, VaultViews.fill());
        }
        about.addView(disc, new LinearLayout.LayoutParams(px(112), px(112)));
        if (!name.isEmpty()) {
            TextView who = centered(name, 22, ZaloUi.primaryText(activity, dark));
            who.setTypeface(Typeface.create(who.getTypeface(), Typeface.BOLD));
            who.setMaxLines(2);
            who.setEllipsize(TextUtils.TruncateAt.END);
            who.setPadding(0, px(20), 0, 0);
            about.addView(who);
        }
        TextView call = centered(title(recording), 15, ZaloUi.secondaryText(dark));
        call.setPadding(0, px(8), 0, 0);
        about.addView(call);
        TextView when = centered(time, 15, ZaloUi.secondaryText(dark));
        when.setPadding(0, px(4), 0, 0);
        about.addView(when);
        return about;
    }

    private TextView centered(String value, float sp, int color) {
        TextView text = ZaloUi.text(activity, value, dark);
        text.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
        text.setTextColor(color);
        text.setGravity(Gravity.CENTER);
        return text;
    }

    private void actions(CallRecording recording) {
        Dialog dialog = new Dialog(activity);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        LinearLayout box = ZaloForm.sheet(activity, dark);
        box.addView(ZaloForm.heading(activity, dark, title(recording)));
        action(dialog, box, "more_grid", vi ? "Mở bằng ứng dụng khác" : "Open with another app", () -> openWith(recording));
        action(dialog, box, "share", vi ? "Chia sẻ" : "Share", () -> share(recording));
        action(dialog, box, "delete", vi ? "Xóa" : "Delete", () -> confirmDelete(recording, () -> { }));
        ZaloForm.showSheet(dialog, box, activity);
    }

    private void action(Dialog dialog, LinearLayout box, String icon, String label, Runnable run) {
        View row = ZaloUi.row(activity, label, ZaloUi.icon(activity, icon, dark), false, dark, null);
        row.setBackgroundColor(ZaloForm.sheetColor(activity, dark));
        row.setOnClickListener(view -> {
            dialog.dismiss();
            run.run();
        });
        box.addView(row);
        ZaloUi.trimGroupDividers(box);
    }

    private void openWith(CallRecording recording) {
        CallRecorder.openFile(activity, Uri.parse(recording.uri), recording.name);
    }

    private void share(CallRecording recording) {
        try {
            Intent send = new Intent(Intent.ACTION_SEND).setType(RecordingSaver.mimeOfName(recording.name))
                .putExtra(Intent.EXTRA_STREAM, Uri.parse(recording.uri)).addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            activity.startActivity(Intent.createChooser(send, recording.name));
        } catch (RuntimeException failure) {
            NezumiLog.w(Patch.CALL_RECORDING, TAG, "sharing the recording failed", failure);
            toast(vi ? "Không chia sẻ được bản ghi" : "Could not share the recording");
        }
    }

    /** {@code onDeleted} runs on the main thread. */
    private void confirmDelete(CallRecording recording, Runnable onDeleted) {
        ZaloUi.confirm(activity, dark, vi ? "Xóa bản ghi này?" : "Delete this recording?",
            vi ? "Tệp trên máy sẽ bị xóa và không khôi phục được. Bản đã gửi trong cuộc trò chuyện vẫn còn."
                : "The file on this phone is deleted and cannot be restored. A copy sent to the chat stays there.",
            vi ? "Hủy" : "Cancel", vi ? "Xóa" : "Delete", null, () -> new Thread(() -> {
                boolean deleted = new RecordingSaver.Saved(Uri.parse(recording.uri), null, recording.name).delete(activity);
                activity.runOnUiThread(() -> {
                    if (deleted) onDeleted.run();
                    else toast(vi ? "Không xóa được bản ghi" : "Could not delete the recording");
                    load();
                });
            }, "NezumiCallRecDelete").start());
    }

    private void toast(String message) {
        Toast.makeText(activity, message, Toast.LENGTH_LONG).show();
    }

    private int px(float dp) {
        return ZaloUi.px(activity, dp);
    }
}
