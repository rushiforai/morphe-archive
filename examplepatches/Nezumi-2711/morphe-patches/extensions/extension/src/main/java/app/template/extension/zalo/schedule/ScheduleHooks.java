package app.template.extension.zalo.schedule;

import android.app.Activity;
import android.content.Context;
import android.os.SystemClock;
import android.view.View;

import java.io.File;
import java.io.FileOutputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import app.template.extension.zalo.buglog.NezumiLog;
import app.template.extension.zalo.buglog.Patch;
import app.template.extension.zalo.shared.ZaloEnv;
import app.template.extension.zalo.update.UpdateChecker;

/** What the patch calls from Zalo's chat: the item of the more menu and the photo and video Send buttons. */
public final class ScheduleHooks {
    private ScheduleHooks() { }

    private static final String TAG = "ScheduleHooks";
    private static final int ITEM_ID = 0x4e90;
    private static final String SEND_BUTTON = "new_chat_input_btn_send_media";
    private static final String VIDEO_ITEM = "com.zing.zalo.data.mediapicker.model.VideoItem";
    /** Zalo hands over the chosen items a moment after its Send button was pressed. */
    private static final long CHOSEN_TTL_MS = 15_000;

    /** The time chosen for the send that follows, until {@link #chosenAt} is too old. Main thread and Zalo's sender. */
    private static long at;
    private static int days;
    private static long chosenAt;

    private static Context enabledContext() {
        Context context = ZaloEnv.appContext(Patch.SCHEDULE_MESSAGES);
        return context != null && ScheduleMessages.isEnabled(context) ? context : null;
    }

    // ---- more menu ----

    static String itemName(boolean vi) {
        return vi ? "Hẹn giờ gửi" : "Schedule message";
    }

    /** End of {@code m64.e(kind, ...)}, the items of the composer's more menu. Not for official accounts. */
    public static void addItem(ArrayList<Object> items, Object kind) {
        try {
            Context context = enabledContext();
            if (context == null || items == null || items.isEmpty() || "OA".equals(String.valueOf(kind))) return;
            int icon = context.getResources().getIdentifier("nezumi_ic_menu_schedule", "drawable", context.getPackageName());
            items.add(0, Class.forName("n34").getConstructor(int.class, int.class, String.class, String.class)
                .newInstance(ITEM_ID, icon, itemName(ScheduleMessages.vi(context)), ""));
        } catch (ReflectiveOperationException | RuntimeException | LinkageError failure) {
            NezumiLog.swallowedOnce(Patch.SCHEDULE_MESSAGES, TAG, "more menu item not added", failure);
        }
    }

    /** Start of {@code g82.k(id, item)}. True: it was our item. */
    public static boolean onItem(Object menu, int id) {
        if (id != ITEM_ID) return false;
        try {
            Object profile = ScheduleSender.get(ScheduleSender.get(ScheduleSender.get(menu, "b"), "f"), "M1");
            String uid = (String) ScheduleSender.get(profile, "b");
            Activity activity = UpdateChecker.resumedActivity();
            if (activity != null && uid != null) ScheduleEditor.create(activity, uid);
        } catch (ReflectiveOperationException | RuntimeException | LinkageError failure) {
            NezumiLog.e(Patch.SCHEDULE_MESSAGES, TAG, "editor not opened", failure);
        }
        return true;
    }

    // ---- Send buttons of photos and videos ----

    /** End of {@code ChatInputBar.e(int)}: the view of one of its buttons. */
    public static void onBarButton(View button) {
        try {
            if (button == null || button.getId() == View.NO_ID
                || !SEND_BUTTON.equals(button.getResources().getResourceEntryName(button.getId()))) return;
            onSendButton(null, button);
        } catch (RuntimeException failure) {
            NezumiLog.swallowedOnce(Patch.SCHEDULE_MESSAGES, TAG, "send button not found", failure);
        }
    }

    /** {@code screen}: the full-screen grid or preview the button belongs to, null for the chat's own bar. */
    public static void onSendButton(Object screen, View button) {
        button.setOnLongClickListener(view -> {
            try {
                Activity activity = UpdateChecker.resumedActivity();
                if (enabledContext() == null || activity == null || !isChat(screen)) return false;
                ScheduleTimeDialog.show(activity, 0, 0, (time, weekdays) -> {
                    synchronized (ScheduleHooks.class) {
                        at = time;
                        days = weekdays;
                        chosenAt = SystemClock.elapsedRealtime();
                    }
                    // Zalo collects the items, captions and quality as for a normal send; captureMedia takes them.
                    button.performClick();
                });
                return true;
            } catch (ReflectiveOperationException | RuntimeException | LinkageError failure) {
                NezumiLog.e(Patch.SCHEDULE_MESSAGES, TAG, "long press failed", failure);
                return false;
            }
        });
    }

    /** The same screens also serve posts and stories. */
    private static boolean isChat(Object screen) throws ReflectiveOperationException {
        if (screen == null) return true;
        Object source;
        if (screen.getClass().getName().endsWith(".MediaPickerView")) {
            Object model = screen.getClass().getMethod("i7").invoke(screen);
            source = model.getClass().getMethod("t").invoke(model);
        } else {
            source = ScheduleSender.get(screen, "z2");
        }
        return "CHAT".equals(String.valueOf(source));
    }

    /** Start of {@code nr4.u(items, ...)}, every photo and video send of a chat. True: scheduled, nothing to send now. */
    public static boolean captureMedia(Object presenter, List<?> items) {
        long time;
        int weekdays;
        synchronized (ScheduleHooks.class) {
            boolean chosen = chosenAt != 0 && SystemClock.elapsedRealtime() - chosenAt < CHOSEN_TTL_MS;
            chosenAt = 0;
            if (!chosen || items == null || items.isEmpty()) return false;
            time = at;
            weekdays = days;
        }
        Context context = ZaloEnv.appContext(Patch.SCHEDULE_MESSAGES);
        boolean vi = ScheduleMessages.vi(context);
        try {
            if ("SINGLE_PAGE".equals(String.valueOf(presenter.getClass().getMethod("h").invoke(presenter)))) {
                ScheduleMessages.toast(context, vi ? "Chưa gửi: không hẹn giờ được với tài khoản Official"
                    : "Not sent: messages to official accounts cannot be scheduled");
                return true;
            }
            String uid = (String) ScheduleSender.get(ScheduleSender.get(ScheduleSender.get(presenter, "i"), "i"), "b");
            ScheduledMessage message = new ScheduledMessage(UUID.randomUUID().toString(),
                ZaloEnv.currentAccount(Patch.SCHEDULE_MESSAGES), uid);
            message.setTime(time, weekdays);
            List<Source> sources = new ArrayList<>();
            // Read now: the picker clears its items when it closes.
            for (Object item : items) sources.add(new Source(item));
            Activity activity = UpdateChecker.resumedActivity();
            if (activity == null) throw new IllegalStateException("no activity");
            ScheduleEditor.finish(activity, message, () -> {
                for (Source source : sources) source.copy(context, message);
            });
        } catch (ReflectiveOperationException | RuntimeException | LinkageError failure) {
            // Not sent now either: the user asked for later.
            NezumiLog.e(Patch.SCHEDULE_MESSAGES, TAG, "items not scheduled", failure);
            ScheduleMessages.toast(context, vi ? "Không hẹn giờ được, ảnh và video chưa được gửi"
                : "Could not schedule; the photos and videos were not sent");
        }
        return true;
    }

    /** What is needed of one {@code MediaItem}. */
    private static final class Source {
        private final ScheduledMessage.Part part;
        private final String from;
        private final Object edit;

        Source(Object item) throws ReflectiveOperationException {
            boolean video = Class.forName(VIDEO_ITEM).isInstance(item);
            boolean gif = !video && (Boolean) item.getClass().getMethod("C1").invoke(item);
            part = new ScheduledMessage.Part(video ? ScheduledMessage.VIDEO : gif ? ScheduledMessage.GIF : ScheduledMessage.PHOTO);
            String caption = (String) ScheduleSender.get(item, "m");
            if (caption != null) part.text = caption;
            part.hd = (Boolean) ScheduleSender.get(item, "p");
            part.original = (Boolean) ScheduleSender.get(item, "q");
            part.extra = (String) ScheduleSender.get(item, "n");
            edit = video ? ScheduleSender.get(item, "q1") : null;
            String changed = video || gif ? null : (String) ScheduleSender.get(item, "l");
            String original = edit != null ? (String) ScheduleSender.get(edit, "a") : null;
            from = original != null && !original.isEmpty() ? original : changed != null && !changed.isEmpty() ? changed
                : (String) item.getClass().getMethod("e0").invoke(item);
        }

        void copy(Context context, ScheduledMessage message) throws java.io.IOException, ReflectiveOperationException {
            File dir = new File(ScheduleStore.dir(context, message.id), String.valueOf(message.parts.size()));
            String extension = ScheduledMessage.VIDEO.equals(part.type) ? "mp4" : ScheduledMessage.GIF.equals(part.type) ? "gif" : "jpg";
            part.path = ScheduleFiles.copy(context, from, dir, null, extension).getPath();
            if (edit != null) {
                File stored = new File(dir, "edit");
                try (FileOutputStream out = new FileOutputStream(stored)) {
                    ScheduleSender.storeEdit(edit, part.path, dir, out);
                }
                part.edit = stored.getPath();
            }
            message.parts.add(part);
        }
    }
}
