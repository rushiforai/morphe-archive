/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import android.app.Dialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.graphics.drawable.StateListDrawable;
import android.net.Uri;
import android.text.format.Formatter;
import android.util.Pair;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.Toast;
import app.hushtelegram.extension.shared.L10n;
import app.hushtelegram.extension.shared.ToastText;
import app.hushtelegram.extension.shared.Utils;
import app.hushtelegram.extension.shared.diagnostics.HookStatus;
import app.hushtelegram.extension.shared.settings.BooleanSetting;
import app.hushtelegram.extension.shared.ui.CustomDialog;
import app.hushtelegram.extension.telegram.settings.FamilyNames;
import app.hushtelegram.extension.telegram.settings.Settings;
import android.webkit.MimeTypeMap;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.text.DateFormat;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;

/**
 * Extra items in a message's long-press menu, each behind its own switch. Telegram builds that
 * menu as three lists kept in step (icons, labels and option numbers) and hands the chosen number
 * back to the chat. The items go into those lists, and their numbers are answered before
 * Telegram's own switch, which passes a number it doesn't know straight on to closing the menu.
 *
 * <p>Repeat sends the message again to the same chat through Telegram's own forward with the
 * sender hidden, the path its forward panel takes. It only shows next to Telegram's own Forward,
 * so never in a protected or secret chat, and only where the chat takes new messages. Polls,
 * to-do lists, paid media and hidden sensitive media are left out, and an article keeps
 * Telegram's Premium rule for hiding its sender.
 *
 * <p>Copy photo puts a downloaded photo on the clipboard through Telegram's own file provider,
 * the one its Share option uses. Like Repeat it only shows next to Forward, so a protected chat,
 * where Telegram hides Forward and saving, never gets it.
 *
 * <p>Message details shows the message's IDs, its dates in local time, where it was forwarded
 * from and its file's data center and size, all read from the copy Telegram already holds.
 */
public final class MessageMenu {
    private MessageMenu() {}

    /** Option numbers far past Telegram's own, which stay under a few hundred. */
    static final int REPEAT = 0x48544d01;
    static final int DETAILS = 0x48544d02;
    static final int COPY_PHOTO = 0x48544d03;
    static final int QUICK_FORWARD = 0x48544d04;
    static final int COPY_TEXT = 0x48544d05;
    static final int SAVE_DOWNLOAD = 0x48544d06;
    static final int FORWARD_COPY = 0x48544d07;

    /** How many chats Quick forward lists, Saved Messages first. */
    static final int QUICK_CHATS = 5;
    /** How far down the chat list Quick forward looks for them. */
    private static final int QUICK_SCAN = 200;

    /**
     * Asked as Telegram finishes the menu's lists.
     *
     * @param chat the chat screen
     * @param primary the message the menu opened on, unused: the chat's selected message is what a choice acts on
     */
    public static void fill(Object chat, Object primary, ArrayList<Object> icons, ArrayList<Object> items, ArrayList<Object> options) {
        boolean repeat = on(Settings.MESSAGE_MENU_REPEAT);
        boolean copy = on(Settings.MESSAGE_MENU_COPY_PHOTO);
        boolean details = on(Settings.MESSAGE_MENU_DETAILS);
        boolean quick = on(Settings.MESSAGE_MENU_QUICK_FORWARD);
        boolean history = KeepEdits.on();
        boolean text = on(Settings.MESSAGE_MENU_COPY_PROTECTED);
        boolean save = on(Settings.MESSAGE_MENU_SAVE_PROTECTED);
        boolean again = on(Settings.MESSAGE_MENU_FORWARD_COPY) && sending();
        boolean tools = MessageMenuTools.any();
        boolean kept = KeepTimedMedia.on();
        if (!repeat && !copy && !details && !quick && !history && !text && !save && !again && !tools && !kept || icons == null || items == null || options == null) return;
        try {
            Object message = selected(chat);
            if (message == null) return;
            // Keep edit history shows a message's earlier text in Message details, with or without that switch.
            details = details || history && !earlier(message).isEmpty();
            boolean forwardable = options.contains(forwardOption());
            repeat = repeat && forwardable && repeatable(chat, message);
            copy = copy && forwardable && photo(message) && downloaded(message) != null;
            quick = quick && forwardable && quickable(chat, message);
            text = text && restricted(message) && !copyable(chat, message).isEmpty();
            save = keptSaving(message)
                    || save && (restricted(message) || secretSaving(message) || timedSaving(message))
                    && (downloaded(message) != null || sealedCopy(message) != null);
            again = again && restricted(message) && (!copyable(chat, message).isEmpty() || media(message));
            offer(icons, items, options, repeat, copy, details, quick, text, save, again, forwardOption());
            if (tools) MessageMenuTools.offer(chat, message, icons, items, options, forwardable);
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.MESSAGE_MENU_REPEAT, "message menu", failure);
        }
    }

    /** Asked first when an option is chosen. Telegram's own numbers pass by untouched. */
    public static void chosen(Object chat, int option) {
        if (option != REPEAT && option != DETAILS && option != COPY_PHOTO && option != QUICK_FORWARD && option != COPY_TEXT && option != SAVE_DOWNLOAD && option != FORWARD_COPY && !MessageMenuTools.owns(option)) return;
        Context context = null;
        try {
            if (!Utils.settingsReady()) return;
            BooleanSetting setting = option == REPEAT ? Settings.MESSAGE_MENU_REPEAT
                    : option == DETAILS ? Settings.MESSAGE_MENU_DETAILS
                    : option == COPY_PHOTO ? Settings.MESSAGE_MENU_COPY_PHOTO
                    : option == COPY_TEXT ? Settings.MESSAGE_MENU_COPY_PROTECTED
                    : option == SAVE_DOWNLOAD ? Settings.MESSAGE_MENU_SAVE_PROTECTED
                    : option == FORWARD_COPY ? Settings.MESSAGE_MENU_FORWARD_COPY
                    : MessageMenuTools.owns(option) ? MessageMenuTools.setting(option) : Settings.MESSAGE_MENU_QUICK_FORWARD;
            if (!on(setting) && !(option == DETAILS && KeepEdits.on()) && !(option == SAVE_DOWNLOAD && KeepTimedMedia.on())) return;
            context = Utils.getContext();
            Context host = activity(chat);
            if (host != null) context = host;
            Object message = selected(chat);
            if (message == null || option == SAVE_DOWNLOAD && !on(setting) && !keptSaving(message)) {
                feedback(context, failureMessage(context, option));
                return;
            }
            if (option == REPEAT) {
                ArrayList<Object> batch = batch(chat, message);
                // Sent once the menu has closed, the way Telegram's own forward panel sends.
                Context target = context;
                Utils.runOnMainThread(() -> repeat(target, chat, batch));
            } else if (option == QUICK_FORWARD) {
                ArrayList<Object> batch = batch(chat, message);
                int account = account(message);
                long from = dialog(message);
                boolean hide = hidesSender(message, batch);
                Context target = context;
                Utils.runOnMainThread(() -> chooseChat(target, account, from, L10n.t(target, "Forward to"), Settings.MESSAGE_MENU_QUICK_FORWARD,
                        destination -> forward(target, account, destination, batch, hide)));
                HookStatus.counted(FamilyNames.MESSAGE_MENU_REPEAT, "quick forward opened");
            } else if (option == COPY_TEXT) {
                copyText(context, copyable(chat, message));
            } else if (option == SAVE_DOWNLOAD) {
                saveToDownloads(context, chat, message);
            } else if (option == FORWARD_COPY) {
                forwardAsCopy(context, chat, message);
            } else if (MessageMenuTools.owns(option)) {
                MessageMenuTools.choose(context, chat, message, option);
            } else if (option == COPY_PHOTO) {
                File file = downloaded(message);
                if (file == null) {
                    feedback(context, L10n.t(context, "Couldn't copy that. Try again."));
                    return;
                }
                copyPhoto(context, file);
            } else {
                Facts facts = facts(message);
                String text = describe(context, facts);
                Context target = context;
                List<long[]> history = facts.earlier.isEmpty() ? null
                        : Collections.singletonList(new long[] {selfId(account(message)), dialog(message), id(message)});
                Utils.runOnMainThread(() -> show(target, text, history));
                HookStatus.counted(FamilyNames.MESSAGE_MENU_REPEAT, "message details shown");
            }
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.MESSAGE_MENU_REPEAT, "message menu choice", failure);
            feedback(context, failureMessage(context, option));
        }
    }

    private static String failureMessage(Context context, int option) {
        return option == COPY_PHOTO || option == COPY_TEXT ? L10n.t(context, "Couldn't copy that. Try again.")
                : option == SAVE_DOWNLOAD || option == MessageMenuTools.SAVE_COVER ? L10n.t(context, "Couldn't save that. Try again.")
                : option == QUICK_FORWARD || option == FORWARD_COPY || option == MessageMenuTools.FAST_FORWARD || option == MessageMenuTools.FORWARD_SAVED
                        || option == MessageMenuTools.PLAIN ? L10n.t(context, "Can't forward there")
                : L10n.t(context, "Couldn't complete that action. Try again.");
    }

    static void feedback(Context context, String message) {
        if (context == null) return;
        Utils.runOnMainThreadNowOrLater(() ->
                ToastText.show(context, message, Toast.LENGTH_SHORT));
    }

    private static void repeat(Context context, Object chat, ArrayList<Object> batch) {
        if (!on(Settings.MESSAGE_MENU_REPEAT)) return;
        try {
            send(chat, batch);
            HookStatus.counted(FamilyNames.MESSAGE_MENU_REPEAT, "message repeated");
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.MESSAGE_MENU_REPEAT, "repeat message", failure);
            feedback(context, L10n.t(context, "Couldn't complete that action. Try again."));
        }
    }

    /**
     * Puts the items whose switches let them in: Quick forward, Repeat and Copy photo right after
     * Forward in that order, Message details last. The three lists stay in step, so a menu whose lists already differ is left
     * alone, and so is an empty one, which Telegram doesn't open at all.
     */
    static void offer(List<Object> icons, List<Object> items, List<Object> options, boolean repeat, boolean copy, boolean details, boolean quick, int forward) {
        offer(icons, items, options, repeat, copy, details, quick, false, forward);
    }

    /** As above, with Copy text, which a chat that doesn't allow saving gets just before Message details. */
    static void offer(List<Object> icons, List<Object> items, List<Object> options, boolean repeat, boolean copy, boolean details, boolean quick, boolean text, int forward) {
        offer(icons, items, options, repeat, copy, details, quick, text, false, forward);
    }

    /** As above, with Save to Downloads, which a downloaded file in a chat that doesn't allow saving gets after Copy. */
    static void offer(List<Object> icons, List<Object> items, List<Object> options, boolean repeat, boolean copy, boolean details, boolean quick, boolean text, boolean save, int forward) {
        offer(icons, items, options, repeat, copy, details, quick, text, save, false, forward);
    }

    /** As above, with Forward as copy, which a message in a chat that doesn't allow forwarding gets after Save to Downloads. */
    static void offer(List<Object> icons, List<Object> items, List<Object> options, boolean repeat, boolean copy, boolean details, boolean quick, boolean text, boolean save, boolean again, int forward) {
        if (options.isEmpty() || icons.size() != items.size() || items.size() != options.size()) return;
        int at = options.indexOf(forward);
        if (at >= 0 && copy) {
            int icon = copyIcon();
            String label = L10n.t("Copy photo");
            icons.add(at + 1, icon);
            items.add(at + 1, label);
            options.add(at + 1, COPY_PHOTO);
        }
        if (at >= 0 && repeat) {
            int icon = repeatIcon();
            String label = L10n.t("Repeat");
            icons.add(at + 1, icon);
            items.add(at + 1, label);
            options.add(at + 1, REPEAT);
        }
        if (at >= 0 && quick) {
            int icon = quickIcon();
            String label = L10n.t("Quick forward");
            icons.add(at + 1, icon);
            items.add(at + 1, label);
            options.add(at + 1, QUICK_FORWARD);
        }
        if (text) {
            int icon = copyIcon();
            String label = L10n.t("Copy");
            icons.add(icon);
            items.add(label);
            options.add(COPY_TEXT);
        }
        if (save) {
            int icon = copyIcon();
            String label = L10n.t("Save to Downloads");
            icons.add(icon);
            items.add(label);
            options.add(SAVE_DOWNLOAD);
        }
        if (again) {
            int icon = quickIcon();
            String label = L10n.t("Forward as copy");
            icons.add(icon);
            items.add(label);
            options.add(FORWARD_COPY);
        }
        if (details) {
            int icon = detailsIcon();
            String label = L10n.t("Message details");
            icons.add(icon);
            items.add(label);
            options.add(DETAILS);
        }
    }

    /** The text of the message, or of its album's first caption, when the chat or the message doesn't allow saving; empty otherwise. */
    static String copyable(Object chat, Object message) {
        for (Object each : batch(chat, message)) {
            String text = text(each);
            if (text != null && !text.trim().isEmpty()) return text;
        }
        return "";
    }

    private static void copyText(Context context, String text) {
        try {
            if (text.isEmpty()) {
                feedback(context, L10n.t(context, "Couldn't copy that. Try again."));
                return;
            }
            Utils.setClipboard(context, L10n.t(context, "Copy"), text);
            ToastText.show(context, L10n.t(context, "Text copied"), Toast.LENGTH_SHORT);
            HookStatus.counted(FamilyNames.MESSAGE_MENU_REPEAT, "text copied");
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.MESSAGE_MENU_REPEAT, "text copy", failure);
            feedback(context, L10n.t(context, "Couldn't copy that. Try again."));
        }
    }

    /** How long a renamed copy that Forward as copy made stays in the cache. */
    private static final long COPY_KEEP_MS = 24L * 60 * 60 * 1000;

    /** Whether the message carries a photo or a document, which Forward as copy sends from the phone's own copy. */
    static boolean media(Object message) {
        return photo(message) || documentName(message) != null;
    }

    /**
     * Forward as copy: picks a chat, then sends the message's text, or its downloaded photo or file,
     * as a new message there. Media that isn't on the phone yet asks to be opened first.
     */
    private static void forwardAsCopy(Context context, Object chat, Object message) {
        String text = copyable(chat, message);
        boolean media = media(message);
        File file = media ? downloaded(message) : null;
        if (media && file == null) {
            feedback(context, L10n.t(context, "Open it first to download it"));
            return;
        }
        boolean photo = media && photo(message);
        String name = media ? SaveDownloads.displayName(documentName(message), file.getName()) : null;
        int account = account(message);
        long from = dialog(message);
        Utils.runOnMainThread(() -> chooseChat(context, account, from, L10n.t(context, "Forward as copy"),
                Settings.MESSAGE_MENU_FORWARD_COPY, destination -> sendCopy(context, account, destination, text, file, name, photo)));
        HookStatus.counted(FamilyNames.MESSAGE_MENU_REPEAT, "forward as copy opened");
    }

    static void sendCopy(Context context, int account, Destination destination, String text, File file, String name, boolean photo) {
        if (!on(Settings.MESSAGE_MENU_FORWARD_COPY)) return;
        try {
            if (file == null) {
                if (!sendText(account, destination.id, text)) throw new IllegalStateException("text send refused");
                sent(context, destination, "text sent as copy");
                return;
            }
            // Copied under the document's own name on the copy worker, then sent from there.
            SaveDownloads.work.execute(() -> {
                try {
                    File named = renamed(context, file, name);
                    boolean ok = photo ? sendPhoto(account, destination.id, named.getPath(), text)
                            : sendFile(account, destination.id, named.getPath(), mimeOf(name), text);
                    if (ok) sent(context, destination, "file sent as copy");
                    else feedback(context, L10n.t(context, "Can't forward there"));
                } catch (Throwable failure) {
                    HookStatus.threw(FamilyNames.MESSAGE_MENU_REPEAT, "forward as copy", failure);
                    feedback(context, L10n.t(context, "Can't forward there"));
                }
            });
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.MESSAGE_MENU_REPEAT, "forward as copy", failure);
            feedback(context, L10n.t(context, "Can't forward there"));
        }
    }

    private static void sent(Context context, Destination destination, String what) {
        feedback(context, L10n.f(context, "Forwarding to %1$s", L10n.isolate(destination.title)));
        HookStatus.counted(FamilyNames.MESSAGE_MENU_REPEAT, what);
    }

    /** A copy of the file under the document's own name in the app's shared cache, in a folder of its own, older ones cleared. */
    static File renamed(Context context, File file, String name) throws java.io.IOException {
        // In the cache on shared storage, where Telegram keeps its own downloads: its file send
        // refuses any path inside the app's private folder (#94), the cache there included.
        File inside = new File(context.getCacheDir(), COPY_FOLDER);
        File shared = context.getExternalCacheDir();
        File folder = shared != null ? new File(shared, COPY_FOLDER) : inside;
        if (!folder.mkdirs() && !folder.isDirectory()) throw new java.io.IOException("no cache folder");
        long cutoff = System.currentTimeMillis() - COPY_KEEP_MS;
        clearOlder(folder, cutoff);
        if (!inside.equals(folder)) clearOlder(inside, cutoff);
        File own = new File(folder, Long.toString(System.nanoTime()));
        if (!own.mkdirs() && !own.isDirectory()) throw new java.io.IOException("no cache folder");
        File target = new File(own, name.replace('/', '_'));
        try (InputStream in = new FileInputStream(file); OutputStream out = new FileOutputStream(target)) {
            byte[] buffer = new byte[64 * 1024];
            for (int read; (read = in.read(buffer)) != -1; ) out.write(buffer, 0, read);
        }
        return target;
    }

    private static final String COPY_FOLDER = "hushtelegram_forward_copy";

    /** Deletes the copies in [folder] made before [cutoff]. */
    private static void clearOlder(File folder, long cutoff) {
        File[] old = folder.listFiles();
        if (old != null) for (File each : old) if (each.lastModified() < cutoff) deleteTree(each);
    }

    private static void deleteTree(File file) {
        File[] children = file.listFiles();
        if (children != null) for (File child : children) deleteTree(child);
        file.delete();
    }

    static String mimeOf(String name) {
        int dot = name.lastIndexOf('.');
        String mime = dot < 0 ? null : MimeTypeMap.getSingleton().getMimeTypeFromExtension(name.substring(dot + 1).toLowerCase(Locale.ROOT));
        return mime == null ? "application/octet-stream" : mime;
    }

    /** Saves one kept view-once or timed message selected in the chat's selection bar (#120). */
    static void saveKeptFromSelection(Object chat, Object message) {
        Context context = Utils.getContext();
        try {
            Context host = activity(chat);
            if (host != null) context = host;
            if (message == null || !keptSaving(message)) {
                feedback(context, L10n.t(context, "Couldn't save that. Try again."));
                return;
            }
            saveToDownloads(context, chat, message);
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.MESSAGE_MENU_REPEAT, "selection timed save", failure);
            feedback(context, L10n.t(context, "Couldn't save that. Try again."));
        }
    }

    /**
     * Copies the downloaded files into Downloads/Telegram on the copy worker, then says so: the whole
     * album when the message is part of one (#46), since Telegram hands over only one of its messages.
     * Only this item's own switch decides, so the automatic Save downloads switches can stay off.
     */
    private static void saveToDownloads(Context context, Object chat, Object message) {
        List<File> files = new ArrayList<>();
        List<String> names = new ArrayList<>();
        List<String> documents = new ArrayList<>();
        for (Object each : batch(chat, message)) {
            File file = downloaded(each);
            String document = file == null ? null : file.getName();
            if (file == null) {
                file = sealedCopy(each);
                if (file == null) continue;
                // Only a sealed copy loses the ending: that's what tells the copy to decrypt it.
                document = SaveDownloads.plain(file.getName());
            }
            files.add(file);
            documents.add(document);
            names.add(SaveDownloads.displayName(documentName(each), document));
        }
        final boolean kept = keptSaving(message);
        if (files.isEmpty()) {
            feedback(context, kept
                    ? L10n.t(context, "Open it first to download it")
                    : L10n.t(context, "Couldn't save that. Try again."));
            return;
        }
        SaveDownloads.work.execute(() -> {
            int saved = 0;
            boolean failed = false;
            for (int i = 0; i < files.size(); i++) {
                String result = kept
                        ? SaveDownloads.saveKeptByHand(files.get(i), names.get(i), documents.get(i))
                        : SaveDownloads.saveByHand(files.get(i), names.get(i), documents.get(i));
                if (SaveDownloads.SAVED.equals(result)) saved++;
                else if (!SaveDownloads.ALREADY_SAVED.equals(result)) failed = true;
            }
            String said = failed ? L10n.t(context, "Couldn't save that. Try again.")
                    : saved > 0 ? L10n.t(context, "Saved to Downloads") : L10n.t(context, "Already in Downloads");
            feedback(context, said);
            for (int i = 0; i < saved; i++) HookStatus.counted(FamilyNames.MESSAGE_MENU_REPEAT, "file saved by hand");
        });
    }

    /**
     * Asked by the chat's text selection before it hides Copy. True lets the selection copy in a chat
     * or message that doesn't allow saving, with Copy text on.
     */
    public static boolean selectionCopy() {
        return on(Settings.MESSAGE_MENU_COPY_PROTECTED);
    }

    /** Whether Repeat fits this message, beyond Telegram offering Forward for it. */
    static boolean repeatable(Object chat, Object message) {
        if (!canSend(message)) return false;
        ArrayList<Object> batch = batch(chat, message);
        int[] types = new int[batch.size()];
        for (int i = 0; i < types.length; i++) {
            if (blocked(batch.get(i))) return false;
            types[i] = type(batch.get(i));
        }
        return ForwardSender.hides(premium(message), article(), types);
    }

    /** Whether Quick forward fits this message: nothing in its batch Telegram won't forward, and not a secret chat. */
    static boolean quickable(Object chat, Object message) {
        if (secret(dialog(message))) return false;
        for (Object each : batch(chat, message)) {
            if (blocked(each)) return false;
        }
        return true;
    }

    /** Sender names stay shown unless Hide sender names when forwarding is on, and Telegram's own rule for articles still holds. */
    static boolean hidesSender(Object message, ArrayList<Object> batch) {
        if (!ForwardSender.on()) return false;
        int[] types = new int[batch.size()];
        for (int i = 0; i < types.length; i++) types[i] = type(batch.get(i));
        return ForwardSender.hides(premium(message), article(), types);
    }

    /** A chat Quick forward can offer. */
    static final class Destination {
        final long id;
        final String title;

        Destination(long id, String title) {
            this.id = id;
            this.title = title;
        }
    }

    /**
     * Saved Messages, then the chats at the top of the list that take new messages, up to
     * {@link #QUICK_CHATS}. Secret chats, forums and anywhere Telegram wouldn't let you write are left
     * out, and so is the chat the message is already in.
     */
    static List<Destination> destinations(int account, long from) {
        List<Destination> found = new ArrayList<>();
        long self = selfId(account);
        if (self != 0 && self != from && reachable(account, self)) found.add(new Destination(self, title(account, self)));
        ArrayList<?> dialogs = dialogs(account);
        if (dialogs == null) return found;
        int scanned = 0;
        for (Object dialog : dialogs) {
            if (found.size() >= QUICK_CHATS || scanned++ >= QUICK_SCAN) break;
            if (dialog == null) continue;
            long id = dialogId(dialog);
            if (id == 0 || id == from || id == self || secret(id) || !reachable(account, id)) continue;
            String name = title(account, id);
            if (name != null && !name.isEmpty()) found.add(new Destination(id, name));
        }
        return found;
    }

    /** The list of chats to forward to, a row each. */
    static void chooseChat(Context context, int account, long from, String title, BooleanSetting guard, Consumer<Destination> pick) {
        if (!on(guard)) return;
        try {
            List<Destination> where = destinations(account, from);
            if (where.isEmpty()) {
                ToastText.show(context, L10n.t(context, "No chat to forward to"), Toast.LENGTH_SHORT);
                return;
            }
            List<String> names = new ArrayList<>();
            for (Destination destination : where) names.add(destination.title);
            chooseRow(context, title, names, guard, index -> pick.accept(where.get(index)));
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.MESSAGE_MENU_REPEAT, "chat list", failure);
            feedback(context, L10n.t(context, "Can't forward there"));
        }
    }

    /** A dialog with a button row for each label. The click closes it and hands over the row's position. */
    static void chooseRow(Context context, String title, List<String> labels, BooleanSetting guard, Consumer<Integer> pick) {
        if (!on(guard)) return;
        try {
            choices(context, title, labels, pick).show();
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.MESSAGE_MENU_REPEAT, "choice list", failure);
            feedback(context, L10n.t(context, "Couldn't open that. Try again."));
        }
    }

    /** The same dialog for anyone, not shown yet. */
    static Dialog choices(Context context, String title, List<String> labels, Consumer<Integer> pick) {
        LinearLayout rows = new LinearLayout(context);
        rows.setOrientation(LinearLayout.VERTICAL);
        Pair<Dialog, LinearLayout> dialog = CustomDialog.createWithContent(context,
                title, rows, () -> {});
        Context themed = dialog.second.getContext();
        int pad = Math.round(16 * themed.getResources().getDisplayMetrics().density);
        for (int index = 0; index < labels.size(); index++) {
            int position = index;
            Button row = new Button(themed, null, 0);
            row.setText(labels.get(index));
            row.setAllCaps(false);
            row.setTextSize(16f);
            row.setTextColor(Utils.getAppForegroundColor());
            // The language's direction, as the dialog around it; a chat name keeps its own words'
            // direction and still starts where the language starts.
            row.setTextDirection(View.TEXT_DIRECTION_FIRST_STRONG);
            row.setLayoutDirection(Utils.languageLayoutDirection());
            row.setGravity(Gravity.START | Gravity.CENTER_VERTICAL);
            row.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
            row.setSingleLine(false);
            row.setMaxLines(Integer.MAX_VALUE);
            row.setEllipsize(null);
            row.setPadding(pad, pad / 2, pad, pad / 2);
            int height = Math.round(48 * themed.getResources().getDisplayMetrics().density);
            row.setMinHeight(height);
            row.setMinimumHeight(height);
            row.setFocusable(true);
            row.setBackground(destinationBackground(themed));
            row.setOnClickListener((View view) -> {
                dialog.first.dismiss();
                pick.accept(position);
            });
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            params.topMargin = rows.getChildCount() == 0 ? 0 : pad / 2;
            rows.addView(row, params);
        }
        return dialog.first;
    }

    static RippleDrawable destinationBackground(Context context) {
        int foreground = Utils.getAppForegroundColor();
        float density = context.getResources().getDisplayMetrics().density;
        StateListDrawable states = new StateListDrawable();
        for (int state : new int[]{android.R.attr.state_focused, android.R.attr.state_hovered, 0}) {
            GradientDrawable fill = new GradientDrawable();
            fill.setColor(Utils.getCancelOrNeutralButtonBackgroundColor());
            fill.setCornerRadius(8 * density);
            if (state != 0) fill.setStroke(Math.round((state == android.R.attr.state_focused ? 2 : 1) * density), foreground);
            states.addState(state == 0 ? new int[0] : new int[]{state}, fill);
        }
        GradientDrawable mask = new GradientDrawable();
        mask.setColor(Color.WHITE);
        mask.setCornerRadius(8 * density);
        return new RippleDrawable(ColorStateList.valueOf((foreground & 0x00ffffff) | 0x33000000), states, mask);
    }

    private static void forward(Context context, int account, Destination destination, ArrayList<Object> batch, boolean hide) {
        if (!on(Settings.MESSAGE_MENU_QUICK_FORWARD)) return;
        try {
            int result = forwardTo(account, batch, destination.id, hide);
            String said = result == 0
                    ? L10n.f(context, "Forwarding to %1$s", L10n.isolate(destination.title))
                    : L10n.t(context, "Can't forward there");
            ToastText.show(context, said, Toast.LENGTH_SHORT);
            if (result == 0) HookStatus.counted(FamilyNames.MESSAGE_MENU_REPEAT, "quick forwarded");
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.MESSAGE_MENU_REPEAT, "quick forward", failure);
            feedback(context, L10n.t(context, "Can't forward there"));
        }
    }

    /**
     * Whether Save to Downloads fits a secret chat's message: Also save from secret chats is on (#82)
     * and it isn't view-once or timed media, which {@link #timedSaving} answers for.
     */
    private static boolean secretSaving(Object message) {
        return on(Settings.SAVE_SECRET_CHATS) && secret(dialog(message)) && !SaveDownloads.timedMedia(message);
    }

    /**
     * Whether Save to Downloads fits view-once or timed media: Also save view-once and timed media is
     * on, and in a secret chat Also save from secret chats as well (#82).
     */
    private static boolean timedSaving(Object message) {
        return on(Settings.SAVE_TIMED_MEDIA) && SaveDownloads.timedMedia(message)
                && (!secret(dialog(message)) || on(Settings.SAVE_SECRET_CHATS));
    }

    /**
     * Whether Save to Downloads fits view-once or timed media that Keep view-once and timed media
     * keeps on this phone (#120): outside secret chats, with no other switch needed, and working
     * whether or not the Save downloaded files patch is installed.
     */
    static boolean keptSaving(Object message) {
        return KeepTimedMedia.on()
                && (SaveDownloads.timedMedia(message) || KeepTimedMedia.telegram.receivedTimedMedia(message))
                && !secret(dialog(message));
    }

    /** The encrypted file Telegram keeps of view-once or timed media, when that can be saved and is there. */
    private static File sealedCopy(Object message) {
        if (!timedSaving(message) && !keptSaving(message)) return null;
        File plain = photoFile(message);
        if (plain == null) return null;
        File sealed = new File(plain.getPath() + SaveDownloads.ENCRYPTED);
        return sealed.isFile() ? sealed : null;
    }

    /** The photo's file once it's on the phone: the sent original first, then Telegram's own copy. */
    static File downloaded(Object message) {
        String sent = attachPath(message);
        if (sent != null && !sent.isEmpty()) {
            File original = new File(sent);
            if (original.isFile()) return original;
        }
        File cached = photoFile(message);
        return cached != null && cached.isFile() ? cached : null;
    }

    /** The picture itself on the clipboard, as a content link the app it's pasted into can read. */
    private static void copyPhoto(Context context, File file) {
        try {
            Uri uri = uri(context, file);
            ClipboardManager clipboard = (ClipboardManager) context.getSystemService(Context.CLIPBOARD_SERVICE);
            if (uri == null || clipboard == null) {
                feedback(context, L10n.t(context, "Couldn't copy that. Try again."));
                return;
            }
            clipboard.setPrimaryClip(ClipData.newUri(context.getContentResolver(), L10n.t(context, "Copy photo"), uri));
            ToastText.show(context, L10n.t(context, "Photo copied"), Toast.LENGTH_SHORT);
            HookStatus.counted(FamilyNames.MESSAGE_MENU_REPEAT, "photo copied");
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.MESSAGE_MENU_REPEAT, "photo copy", failure);
            feedback(context, L10n.t(context, "Couldn't copy that. Try again."));
        }
    }

    /** The whole album when the message is part of one, so the copy stays an album. */
    static ArrayList<Object> batch(Object chat, Object message) {
        ArrayList<Object> batch = new ArrayList<>();
        ArrayList<?> group = grouped(chat);
        if (group != null && group.contains(message)) batch.addAll(group);
        else batch.add(message);
        return batch;
    }

    /** What the details dialog shows, read from the message Telegram holds. */
    static final class Facts {
        int id;
        long chat;
        long sender;
        int date;
        int edited;
        boolean forwarded;
        String forwardName;
        long forwardFrom;
        int forwardDate;
        int dc;
        long size;
        /** The file's own name, as sent. */
        String fileName;
        String mime;
        /** A photo's or video's size in pixels, 0 when it has none. */
        int width;
        int height;
        /** A song's, voice message's or video's length in seconds, 0 when it has none. */
        double duration;
        List<KeepEdits.Version> earlier = new ArrayList<>();
    }

    /** What {@link #attributeKind} says a file attribute holds: a video's size and length, a song's or voice message's length, or the file's name. */
    static final int OTHER_ATTRIBUTE = 0, VIDEO_ATTRIBUTE = 1, AUDIO_ATTRIBUTE = 2, NAME_ATTRIBUTE = 3;

    /** What Keep edit history kept for the message, oldest first. */
    static List<KeepEdits.Version> earlier(Object message) {
        return KeepEdits.earlier(selfId(account(message)), dialog(message), id(message));
    }

    static Facts facts(Object message) {
        Facts facts = new Facts();
        facts.id = id(message);
        facts.chat = dialog(message);
        facts.sender = sender(message);
        facts.date = date(message);
        facts.edited = edited(message);
        facts.forwarded = forwarded(message);
        if (facts.forwarded) {
            facts.forwardName = forwardName(message);
            facts.forwardFrom = forwardFrom(message);
            facts.forwardDate = forwardDate(message);
        }
        facts.dc = fileDc(message);
        facts.size = documentSize(message);
        facts.mime = mime(message);
        ArrayList<?> attributes = attributes(message);
        if (attributes != null) {
            for (Object attribute : attributes) {
                if (attribute == null) continue;
                int kind = attributeKind(attribute);
                if (kind == VIDEO_ATTRIBUTE && facts.width <= 0) {
                    facts.width = attributeWidth(attribute);
                    facts.height = attributeHeight(attribute);
                }
                if ((kind == VIDEO_ATTRIBUTE || kind == AUDIO_ATTRIBUTE) && facts.duration <= 0) facts.duration = attributeDuration(attribute);
                if (kind == NAME_ATTRIBUTE && facts.fileName == null) facts.fileName = attributeName(attribute);
            }
        }
        if (facts.size <= 0) {
            ArrayList<?> sizes = photoSizes(message);
            if (sizes != null) {
                long area = 0;
                for (Object size : sizes) {
                    if (size == null) continue;
                    facts.size = Math.max(facts.size, photoSize(size));
                    int width = photoWidth(size), height = photoHeight(size);
                    if (width > 0 && height > 0 && (long) width * height > area) {
                        area = (long) width * height;
                        facts.width = width;
                        facts.height = height;
                    }
                }
            }
        }
        facts.earlier = earlier(message);
        return facts;
    }

    /** One fact a line. Dates are local time with seconds; a line with nothing to say is left out. */
    static String describe(Context context, Facts facts) {
        List<String> lines = new ArrayList<>();
        lines.add(L10n.f(context, "Message ID: %1$s", Integer.toString(facts.id)));
        lines.add(L10n.f(context, "Chat ID: %1$s", Long.toString(facts.chat)));
        if (facts.sender != 0) lines.add(L10n.f(context, "Sender ID: %1$s", Long.toString(facts.sender)));
        if (facts.date > 0) lines.add(L10n.f(context, "Sent: %1$s", time(context, facts.date)));
        if (facts.edited > 0) lines.add(L10n.f(context, "Edited: %1$s", time(context, facts.edited)));
        if (facts.forwarded) {
            String from = facts.forwardName != null && !facts.forwardName.isEmpty() ? facts.forwardName
                    : facts.forwardFrom != 0 ? Long.toString(facts.forwardFrom) : null;
            if (from != null) lines.add(L10n.f(context, "Forwarded from: %1$s", L10n.isolate(from)));
            if (facts.forwardFrom != 0) lines.add(L10n.f(context, "Original sender ID: %1$s", Long.toString(facts.forwardFrom)));
            if (facts.forwardDate > 0) lines.add(L10n.f(context, "Originally sent: %1$s", time(context, facts.forwardDate)));
        }
        if (facts.dc > 0) lines.add(L10n.f(context, "File data center: %1$s", Integer.toString(facts.dc)));
        if (facts.size > 0) lines.add(L10n.f(context, "File size: %1$s", Formatter.formatFileSize(context, facts.size)));
        if (facts.fileName != null && !facts.fileName.isEmpty()) lines.add(L10n.f(context, "File name: %1$s", L10n.isolate(facts.fileName)));
        if (facts.mime != null && !facts.mime.isEmpty()) lines.add(L10n.f(context, "MIME type: %1$s", facts.mime));
        if (facts.width > 0 && facts.height > 0) {
            String resolution = facts.width + "x" + facts.height;
            lines.add(L10n.f(context, "Resolution: %1$s", resolution));
        }
        if (facts.duration > 0) lines.add(L10n.f(context, "Duration: %1$s", duration(facts.duration)));
        long kilobits = kilobitsPerSecond(facts);
        if (kilobits > 0) {
            lines.add(L10n.f(context, "Bitrate: %1$s kbps", NumberFormat.getIntegerInstance(L10n.locale(context)).format(kilobits)));
        }
        for (KeepEdits.Version version : facts.earlier) {
            String when = time(context, version.replaced);
            if (!version.text.isEmpty()) lines.add(L10n.f(context, "Before the edit at %1$s: %2$s", when, L10n.isolate(version.text)));
            if (version.media != null) lines.add(L10n.f(context, "Replaced at %1$s: %2$s", when, EditHistory.label(context, version.media)));
        }
        return String.join("\n", lines);
    }

    /** A length the way Telegram's player shows it, whole seconds only: 0:12, or 1:02:09 past an hour. */
    static String duration(double seconds) {
        int whole = (int) seconds;
        int hours = whole / 3600;
        int minutes = whole / 60 % 60;
        int rest = whole % 60;
        return hours == 0 ? String.format(Locale.US, "%d:%02d", minutes, rest) : String.format(Locale.US, "%d:%02d:%02d", hours, minutes, rest);
    }

    /**
     * The file's average bitrate in kilobits a second, from its size and length, or 0 without both.
     * Telegram's file attributes carry no bitrate of their own, so there's none to prefer.
     */
    static long kilobitsPerSecond(Facts facts) {
        if (facts.size <= 0 || facts.duration <= 0) return 0;
        return Math.round(facts.size * 8 / facts.duration / 1000);
    }

    static String time(Context context, int seconds) {
        return DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.MEDIUM, L10n.locale(context))
                .format(new Date(seconds * 1000L));
    }

    /** The details to copy, with a button to the message's edit history when it has one. */
    private static void show(Context context, String text, List<long[]> history) {
        try {
            Pair<Dialog, LinearLayout> dialog = CustomDialog.create(context, L10n.t(context, "Message details"), text, null,
                    history == null ? null : L10n.t(context, "Edit history"),
                    history == null ? () -> {} : () -> EditHistory.open(context, history), history == null ? null : () -> {},
                    L10n.t(context, "Copy"), () -> copy(context, text), true);
            dialog.first.show();
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.MESSAGE_MENU_REPEAT, "message details dialog", failure);
            feedback(context, L10n.t(context, "Couldn't complete that action. Try again."));
        }
    }

    private static void copy(Context context, String text) {
        try {
            Utils.setClipboard(context, L10n.t(context, "Message details"), text);
            ToastText.show(context, L10n.t(context, "Message details copied"), Toast.LENGTH_SHORT);
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.MESSAGE_MENU_REPEAT, "message details copy", failure);
            feedback(context, L10n.t(context, "Couldn't copy that. Try again."));
        }
    }

    /**
     * Also delete for, checked by default (#83). Injected where Telegram's delete dialog fills in
     * the Also delete for box, in place of its unchecked start.
     *
     * <p>Telegram offers that box only in a chat with a person: not Saved Messages, a bot, a deleted
     * account, a group, a channel or a secret chat, and only while at least one of the messages can
     * still go for both sides. It starts the box unchecked and reads a one-slot flag when Delete is
     * tapped. This sets that flag and answers true for the box's start, so the box and the flag
     * agree, and the box's own tap flips both back. Nowhere else does the dialog change.
     *
     * @param choice the dialog's own flag that Delete reads, slot 0 meaning delete for both sides
     * @return whether the box starts checked
     */
    public static boolean alsoDeleteChecked(boolean[] choice) {
        if (choice == null || choice.length == 0 || !on(Settings.ALSO_DELETE_CHECKED)) return false;
        choice[0] = true;
        HookStatus.counted(FamilyNames.MESSAGE_MENU_REPEAT, "Also delete for checked");
        return true;
    }

    /** Whether the switch is on and HushTelegram isn't paused. */
    static boolean on(BooleanSetting setting) {
        HookStatus.invoked(FamilyNames.MESSAGE_MENU_REPEAT);
        try {
            return Utils.settingsReady() && setting.get();
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.MESSAGE_MENU_REPEAT, "switch", failure);
            return false;
        }
    }

    /** Whether the message's chat or the message itself doesn't allow saving, and it isn't a secret chat's. Replaced when patching. */
    public static boolean restricted(Object message) { return false; }

    /** Whether this build can start a new message, which Forward as copy needs. False leaves the item out. */
    public static boolean sending() { return false; }

    /** Sends the text to the chat as a new message. False when it wasn't handed to Telegram. */
    public static boolean sendText(int account, long dialog, String text) { return false; }

    /** Sends the photo at the path to the chat, with the caption (may be empty). */
    public static boolean sendPhoto(int account, long dialog, String path, String caption) { return false; }

    /** Sends the file at the path to the chat as a document, with the caption (may be empty). */
    public static boolean sendFile(int account, long dialog, String path, String mime, String caption) { return false; }

    /** The document's own name for the Downloads copy, null for a photo or video. */
    public static String documentName(Object message) { return null; }

    /** The message's text, or its caption. Replaced when patching. */
    public static String text(Object message) { return null; }

    /** The message the menu is open on. Replaced when patching. */
    public static Object selected(Object chat) { return null; }

    /** The selected message's album, or null. Replaced when patching. */
    public static ArrayList<?> grouped(Object chat) { return null; }

    /** Sends the messages to the chat as Telegram's forward panel does, sender hidden. Replaced when patching. */
    public static void send(Object chat, ArrayList<Object> messages) {}

    /** The activity the chat runs in. Replaced when patching. */
    public static android.app.Activity activity(Object chat) { return null; }

    /** Telegram's number for Forward in this menu. Replaced when patching. */
    public static int forwardOption() { return -1; }

    /** The type Telegram gives article messages. Replaced when patching. */
    public static int article() { return -1; }

    /** Telegram's icons for the items. Replaced when patching. */
    public static int quickIcon() { return 0; }
    public static int repeatIcon() { return 0; }
    public static int copyIcon() { return 0; }
    public static int detailsIcon() { return 0; }

    /** A photo you can see, not one the age filter keeps hidden. Replaced when patching. */
    public static boolean photo(Object message) { return false; }

    /** Where you sent the photo from, or null. Replaced when patching. */
    public static String attachPath(Object message) { return null; }

    /** Where Telegram keeps the photo once it's downloaded. Replaced when patching. */
    public static File photoFile(Object message) { return null; }

    /** A content link to the file from Telegram's own file provider. Replaced when patching. */
    public static Uri uri(Context context, File file) { return null; }

    /** Whether the message's chat takes new messages from you. Replaced when patching. */
    public static boolean canSend(Object message) { return false; }

    /** A poll, a to-do list, paid media, hidden sensitive media, a service message or an unsent one. Replaced when patching. */
    public static boolean blocked(Object message) { return true; }

    /** Whether the message's account has Premium. Replaced when patching. */
    public static boolean premium(Object message) { return false; }

    /** The message's Telegram type. Replaced when patching. */
    public static int type(Object message) { return 0; }

    /** The account the message belongs to. Replaced when patching. */
    public static int account(Object message) { return 0; }

    /** The signed-in account's own user ID, which is the chat Saved Messages lives in. Replaced when patching. */
    public static long selfId(int account) { return 0L; }

    /** The account's chat list, most recent first, or null. Replaced when patching. */
    public static ArrayList<?> dialogs(int account) { return null; }

    /** A chat list entry's ID. Replaced when patching. */
    public static long dialogId(Object dialog) { return 0L; }

    /** Whether the ID is a secret chat's. Replaced when patching. */
    public static boolean secret(long dialog) { return true; }

    /** Whether the account can write to the chat, and it isn't a forum. Replaced when patching. */
    public static boolean reachable(int account, long dialog) { return false; }

    /** The chat's name, Telegram's own Saved Messages label for your own. Replaced when patching. */
    public static String title(int account, long dialog) { return null; }

    /** Telegram's own forward of the messages into the chat, sound on, now. Returns its result, 0 for sent. Replaced when patching. */
    public static int forwardTo(int account, ArrayList<Object> messages, long dialog, boolean hideSender) { return 1; }

    /** The details, each replaced when patching. */
    public static int id(Object message) { return 0; }
    public static long dialog(Object message) { return 0L; }
    public static long sender(Object message) { return 0L; }
    public static int date(Object message) { return 0; }
    public static int edited(Object message) { return 0; }
    public static boolean forwarded(Object message) { return false; }
    public static String forwardName(Object message) { return null; }
    public static long forwardFrom(Object message) { return 0L; }
    public static int forwardDate(Object message) { return 0; }
    public static int fileDc(Object message) { return 0; }
    public static long documentSize(Object message) { return 0L; }
    public static ArrayList<?> photoSizes(Object message) { return null; }
    public static int photoSize(Object size) { return 0; }
    public static int photoWidth(Object size) { return 0; }
    public static int photoHeight(Object size) { return 0; }
    public static String mime(Object message) { return null; }
    /** The file's attributes, or null without a file. */
    public static ArrayList<?> attributes(Object message) { return null; }
    /** One of {@link #VIDEO_ATTRIBUTE}, {@link #AUDIO_ATTRIBUTE}, {@link #NAME_ATTRIBUTE} or {@link #OTHER_ATTRIBUTE}. */
    public static int attributeKind(Object attribute) { return OTHER_ATTRIBUTE; }
    public static int attributeWidth(Object attribute) { return 0; }
    public static int attributeHeight(Object attribute) { return 0; }
    public static double attributeDuration(Object attribute) { return 0; }
    public static String attributeName(Object attribute) { return null; }
}
