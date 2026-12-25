package app.hushmessenger.extension;

import android.content.Context;
import android.content.Intent;
import android.view.View;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

/**
 * The rows under Your own Chats background (#326): the picture with Choose and Remove, then how much the picture is
 * dimmed. The copy uses the header picture's checks and outlives the page that started it, so its state is
 * process-wide and it comes back to whichever page shows the rows then. One per settings page.
 */
final class ChatsBackgroundRow {
    /** A picker's provider can stall, so a copy that hasn't finished by then is given up and Choose works again. */
    static int copyTimeoutMillis = 60_000;
    /** The picture copy running now, if any. Main thread only. */
    private static Job job;
    private static java.lang.ref.WeakReference<ChatsBackgroundRow> shown = new java.lang.ref.WeakReference<>(null);
    private final SettingsActivity page;
    private final List<RadioButton> dims = new ArrayList<>();
    private LinearLayout picture;

    ChatsBackgroundRow(SettingsActivity page) {
        this.page = page;
    }

    void addTo(LinearLayout content) {
        shown = new java.lang.ref.WeakReference<>(this);
        picture = page.ui.column();
        picture.setTag("chats_background_picture");
        page.ui.add(content, picture, 0);
        page.ui.add(content, page.ui.text(page.text.get("chats_background_help", HomeHeaderPicture.MAX_MEGABYTES), 13, page.ui.muted, false), 8);
        page.ui.add(content, page.ui.text(page.text.get(ChatsBackground.DIM), 15, page.ui.text, true), 8);
        RadioGroup group = new RadioGroup(page);
        group.setTag("chats_background_dim_choices");
        group.setOrientation(LinearLayout.VERTICAL);
        for (String dim : ChatsBackground.DIMS) {
            RadioButton choice = page.radio(ChatsBackground.DIM + "_" + dim, page.text.percent(Integer.parseInt(dim)));
            choice.setOnClickListener(clicked -> pickDim(dim));
            group.addView(choice, new RadioGroup.LayoutParams(-1, -2));
            dims.add(choice);
        }
        page.ui.add(content, group, 4);
        page.ui.add(content, page.ui.text(page.text.get("chats_background_dim_help"), 13, page.ui.muted, false), 8);
        fillDims();
        fill(null);
    }

    private void fillDims() {
        String checked = ChatsBackground.DIM + "_" + ChatsBackground.picked();
        for (RadioButton choice : dims) choice.setChecked(choice.getTag().equals(checked));
    }

    /** The home screen reads the dim as Messenger opens, so the toast and the restart row say a restart shows it. */
    private void pickDim(String dim) {
        if (Settings.preferences != null) Settings.preferences.edit().putString(ChatsBackground.DIM, dim).apply();
        fillDims();
        page.updateRestartRow();
        page.feedback(page.text.get("chats_background_dim_picked", page.text.percent(Integer.parseInt(dim))), Toast.LENGTH_SHORT);
    }

    /** Filled again from the saved copy. Focus goes back to the button that was used, if any, for TalkBack. */
    void fill(String focusTag) {
        page.updateRestartRow();
        if (picture == null) return;
        picture.removeAllViews();
        SettingsUi ui = page.ui;
        SettingsText text = page.text;
        boolean saved = ChatsBackground.file(page).isFile();
        boolean busy = job != null;
        String state = busy ? text.get("home_header_copying") : text.get(saved ? "chats_background_using" : "chats_background_none");
        TextView line = ui.text(state, 15, ui.text, false);
        line.setTag("chats_background_state");
        ui.add(picture, line, 0);
        LinearLayout buttons = ui.row();
        Button choose = ui.button(text.get("home_header_choose"));
        choose.setTag("chats_background_choose");
        choose.setEnabled(!busy);
        choose.setOnClickListener(view -> pick());
        buttons.addView(choose, new LinearLayout.LayoutParams(-2, -2));
        if (saved) {
            Button remove = ui.destructiveButton(text.get("home_header_remove"));
            remove.setTag("chats_background_remove");
            remove.setEnabled(!busy);
            remove.setOnClickListener(view -> removePicture());
            buttons.addView(remove, new LinearLayout.LayoutParams(-2, -2));
        }
        ui.add(picture, buttons, 8);
        if (focusTag == null) return;
        View used = picture.findViewWithTag(focusTag);
        if (used != null && used.isEnabled() && used.getVisibility() == View.VISIBLE)
            used.post(() -> used.performAccessibilityAction(AccessibilityNodeInfo.ACTION_ACCESSIBILITY_FOCUS, null));
    }

    private void pick() {
        if (job != null) return;
        Intent picker = new Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("image/*");
        try { page.startActivityForResult(picker, SettingsActivity.PICK_CHATS_BACKGROUND); }
        catch (android.content.ActivityNotFoundException missing) { page.feedback(page.text.get("font_file_no_picker"), Toast.LENGTH_LONG); }
        catch (RuntimeException error) { page.feedback(page.text.get("font_file_picker_failed"), Toast.LENGTH_LONG); }
    }

    /** The picker's answer. Cancelled says nothing; only a provider's grant is read, never a path with Messenger's own access. */
    void pictureResult(int result, Intent data) {
        if (result != android.app.Activity.RESULT_OK || data == null || data.getData() == null) return;
        if (!"content".equals(data.getData().getScheme())) {
            page.feedback(page.text.get("home_header_unreadable"), Toast.LENGTH_LONG);
            return;
        }
        if (job != null) {
            page.feedback(page.text.get("home_header_busy"), Toast.LENGTH_LONG);
            return;
        }
        Job started = new Job(page.getApplicationContext(), data.getData(), page.text);
        job = started;
        fill(null);
        started.handler.postDelayed(started.deadline, Math.max(1, copyTimeoutMillis));
        try {
            started.worker.start();
        } catch (RuntimeException | OutOfMemoryError error) {
            android.util.Log.w("HushMessenger", "Can't start the Chats background copy: " + error.getClass().getSimpleName());
            started.handler.removeCallbacks(started.deadline);
            job = null;
            fill(null);
            page.feedback(page.text.get("home_header_not_saved"), Toast.LENGTH_LONG);
        }
    }

    private void removePicture() {
        if (job != null) return;
        File file = ChatsBackground.file(page);
        // Held only while Undo shows.
        byte[] kept = HomeHeaderPicture.keep(file);
        boolean gone = HomeHeaderPicture.remove(file, ChatsBackground::forget);
        fill("chats_background_choose");
        page.feedback(page.text.get(gone ? "home_header_removed" : "home_header_remove_failed"), Toast.LENGTH_SHORT);
        if (gone && kept != null) page.offerUndo(page.text.format("home_header_remove"), () -> putBack(kept));
    }

    /** Undo for Remove. A picture picked since then stays, since Undo shouldn't take that one away. */
    private void putBack(byte[] kept) {
        File file = ChatsBackground.file(page);
        if (job != null || file.isFile()) return;
        boolean back = HomeHeaderPicture.restore(kept, file, ChatsBackground::forget);
        fill(null);
        if (!back) page.feedback(page.text.get("home_header_not_saved"), Toast.LENGTH_LONG);
    }

    /** What a refused pick says. */
    static String refusal(SettingsText text, HomeHeaderPicture.Refusal reason) {
        switch (reason) {
            case NOT_A_PICTURE: return text.get("home_header_not_picture");
            case TOO_LARGE: return text.get("home_header_too_large", HomeHeaderPicture.MAX_MEGABYTES);
            case UNREADABLE: return text.get("home_header_unreadable");
            default: return text.get("home_header_not_saved");
        }
    }

    private static ChatsBackgroundRow shownRow() {
        ChatsBackgroundRow row = shown.get();
        return row != null && row.page.isDestroyed() ? null : row;
    }

    /** On the shown page when there is one, or a toast of its own once settings have closed. */
    private static void say(Context app, String message) {
        ChatsBackgroundRow row = shownRow();
        if (row != null) {
            row.fill(null);
            row.page.feedback(message, Toast.LENGTH_LONG);
            return;
        }
        if (SettingsActivity.toast != null) SettingsActivity.toast.cancel();
        SettingsActivity.toast = Toast.makeText(app, message, Toast.LENGTH_LONG);
        SettingsActivity.toast.show();
    }

    /**
     * A picked picture's copy on a thread of its own. The copy moves in only from RUNNING, and the deadline ends RUNNING,
     * so a copy that was given up on never replaces the background.
     */
    private static final class Job implements Runnable {
        static final int RUNNING = 0, SAVING = 1, GIVEN_UP = 2;
        final java.util.concurrent.atomic.AtomicInteger state = new java.util.concurrent.atomic.AtomicInteger(RUNNING);
        final android.os.Handler handler = new android.os.Handler(android.os.Looper.getMainLooper());
        final Runnable deadline = this::giveUp;
        final Context app;
        final android.net.Uri uri;
        final SettingsText words;
        final Thread worker;

        Job(Context app, android.net.Uri uri, SettingsText words) {
            this.app = app;
            this.uri = uri;
            this.words = words;
            worker = new Thread(this, "HushMessengerChatsBackgroundCopy");
            worker.setDaemon(true);
        }

        @Override public void run() {
            String message = words.get("home_header_not_saved");
            try {
                java.io.InputStream input;
                try {
                    input = app.getContentResolver().openInputStream(uri);
                } catch (java.io.IOException | RuntimeException error) {
                    // The class only: a provider's message can carry the document's name or address.
                    throw new HomeHeaderPicture.Refused(HomeHeaderPicture.Refusal.UNREADABLE, error.getClass().getSimpleName());
                }
                HomeHeaderPicture.copy(input, ChatsBackground.file(app), () -> state.compareAndSet(RUNNING, SAVING),
                    ChatsBackground.MAX_WIDTH, ChatsBackground.MAX_HEIGHT, ChatsBackground::forget);
                message = words.get("chats_background_saved");
            } catch (HomeHeaderPicture.Refused refused) {
                android.util.Log.w("HushMessenger", "Chats background not taken: " + refused.reason);
                message = refusal(words, refused.reason);
            } catch (RuntimeException | OutOfMemoryError | LinkageError error) {
                android.util.Log.e("HushMessenger", "Can't copy the Chats background: " + error.getClass().getSimpleName());
            } finally {
                boolean givenUp = state.get() == GIVEN_UP;
                String said = message;
                handler.post(() -> {
                    handler.removeCallbacks(deadline);
                    if (job == this) job = null;
                    // A copy given up on said so then, and changed nothing after.
                    if (givenUp) {
                        ChatsBackgroundRow row = shownRow();
                        if (row != null) row.fill(null);
                    } else say(app, said);
                });
            }
        }

        /** The deadline, on the main thread. A copy already moving in finishes and says how it went. */
        void giveUp() {
            if (!state.compareAndSet(RUNNING, GIVEN_UP)) return;
            if (job == this) job = null;
            worker.interrupt();
            say(app, words.get("home_header_timeout"));
        }
    }
}
