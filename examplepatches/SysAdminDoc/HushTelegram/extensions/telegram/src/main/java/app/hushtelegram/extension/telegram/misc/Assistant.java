/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import android.app.Activity;
import android.content.Context;
import android.text.SpannableStringBuilder;
import androidx.annotation.Nullable;
import app.hushtelegram.extension.shared.L10n;
import app.hushtelegram.extension.shared.Utils;
import app.hushtelegram.extension.shared.diagnostics.HookStatus;
import app.hushtelegram.extension.shared.settings.BooleanSetting;
import app.hushtelegram.extension.telegram.settings.AssistantSheet;
import app.hushtelegram.extension.telegram.settings.FamilyNames;
import app.hushtelegram.extension.telegram.settings.PatchFamily;
import app.hushtelegram.extension.telegram.settings.Settings;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.Executor;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Consumer;
import java.util.function.Supplier;

/**
 * Ask assistant (#133): a message's long-press menu and the selection bar offer the person's own
 * prompts, and the answer from the service they set up shows in a sheet only they see. From there
 * it can be copied or put in the message box, where it waits as a draft like anything typed.
 *
 * <p>Only the text of the messages picked goes out, and with more than one of them who wrote each.
 * Their pictures and text files go along only with a switch of their own on ({@link AssistantFiles}).
 * It goes once per tap, to the address in {@link AssistantStore}, and there's none until the person
 * types one. The first time for an address the sheet says so and waits. Secret chats never have
 * the item. {@link AssistantUnread} asks about a chat's unread part from the chat list.
 */
public final class Assistant {
    private Assistant() {}

    /** The selection bar's item, after the kept media ones. */
    static final int SELECTION_ITEM = 0x48544d26;
    /** The most text one question may hold. */
    static final int MAX_TEXT = 60_000;
    /** How often the sheet redraws while an answer comes in. */
    private static final long REDRAW_MS = 100;

    /** Runs a request. Each has a thread of its own, since a cancelled one can take a moment to let go. */
    static Executor work = task -> {
        Thread thread = new Thread(task, "HushTelegram Assistant");
        thread.setDaemon(true);
        thread.start();
    };

    /** Whether the switch is on, HushTelegram isn't paused and the patch wrote the stubs. */
    static boolean on() {
        return MessageMenu.on(Settings.MESSAGE_MENU_ASSISTANT) && PatchFamily.Capability.ASSISTANT.installed();
    }

    /** Whether the message menu offers it: a message with words or a file it may see in it, outside secret chats. */
    static boolean offered(Object chat, Object message) {
        try {
            return on() && !MessageMenu.secret(MessageMenu.dialog(message))
                    && (!MessageMenu.copyable(chat, message).trim().isEmpty() || AssistantFiles.offered(chat, message));
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.MESSAGE_MENU_REPEAT, "assistant item", failure);
            return false;
        }
    }

    /** The message menu's item. */
    static void choose(Context context, Object chat, Object message) {
        // An album's caption can sit on another of its messages than the one held down.
        if (AssistantFiles.on()) {
            List<Object> album = MessageMenu.batch(chat, message);
            ask(context, chat, album, gather(album, false));
        } else {
            ask(context, chat, Collections.singletonList(message), AssistantFiles.Material.of(MessageMenu.copyable(chat, message)));
        }
    }

    /** Asked by the selection bar's click hook. Returns what Telegram's own handler should see. */
    static int clicked(Object chat) {
        try {
            if (!on()) return SelectBetween.TAKEN;
            List<Object> messages = SelectBetween.selectedMessages(chat);
            if (messages.isEmpty()) return SelectBetween.TAKEN;
            Context host = MessageMenu.activity(chat);
            // Asked, the bar leaves selection the way its back arrow does.
            return ask(host != null ? host : Utils.getContext(), chat, messages, gather(messages, true)) ? SelectionScreenshot.BACK : SelectBetween.TAKEN;
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.MESSAGE_MENU_REPEAT, "assistant selection", failure);
            MessageMenu.feedback(Utils.getContext(), L10n.t("Couldn't complete that action. Try again."));
            return SelectBetween.TAKEN;
        }
    }

    /** Lists the prompts for [material], or says why it can't. */
    private static boolean ask(Context context, Object chat, List<Object> messages, AssistantFiles.Material material) {
        for (Object message : messages) {
            if (MessageMenu.secret(MessageMenu.dialog(message))) return refuse(context, L10n.t(context, "Not in secret chats"));
        }
        if (material.empty()) {
            return refuse(context, material.missing() ? L10n.t(context, "Open it first to download it") : L10n.t(context, "There's no text in that"));
        }
        if (material.tooLong()) return refuse(context, L10n.t(context, "That's too much text. Select fewer messages."));
        if (material.tooManyPictures()) return refuse(context, L10n.t(context, "Select 10 pictures or fewer."));
        WeakReference<Object> held = new WeakReference<>(chat);
        if (!offer(context, Settings.MESSAGE_MENU_ASSISTANT, material, held, MessageMenu.canSend(messages.get(0)), () -> {
            Object there = held.get();
            return there == null ? null : MessageMenu.activity(there);
        })) return false;
        if (material.missing()) MessageMenu.feedback(context, L10n.t(context, "Left out what isn't downloaded"));
        return true;
    }

    /**
     * Lists the prompts to run on [source] while [guard] is on, or says there's no service yet. The
     * answer shows over [screen], and can go in the message box of [chat] when it's [sendable].
     */
    static boolean offer(Context context, BooleanSetting guard, Source source, WeakReference<Object> chat, boolean sendable, Supplier<Activity> screen) {
        AssistantStore.Service service = AssistantStore.service();
        if (service == null) return refuse(context, L10n.t(context, "Add an assistant service in settings first"));
        List<AssistantStore.Prompt> prompts = AssistantStore.prompts();
        List<String> names = new ArrayList<>();
        for (AssistantStore.Prompt prompt : prompts) names.add(prompt.name);
        Utils.runOnMainThread(() -> MessageMenu.chooseRow(context, L10n.t(context, "Ask assistant"), names, guard,
                index -> open(screen, new Question(service, prompts.get(index), source, chat, sendable))));
        HookStatus.counted(FamilyNames.MESSAGE_MENU_REPEAT, "assistant opened");
        return true;
    }

    private static boolean refuse(Context context, String why) {
        MessageMenu.feedback(context, why);
        return false;
    }

    private static void open(Supplier<Activity> screen, Question question) {
        try {
            Activity activity = screen.get();
            if (activity == null || activity.isFinishing() || activity.isDestroyed()) throw new IllegalStateException("no screen to show it on");
            AssistantSheet.show(activity, question);
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.MESSAGE_MENU_REPEAT, "assistant sheet", failure);
            MessageMenu.feedback(Utils.getContext(), L10n.t("Couldn't complete that action. Try again."));
        }
    }

    /**
     * What the messages picked hold, oldest first. With [named] more than one of them carry who wrote
     * each, so a conversation reads as one. Messages with nothing to send are left out.
     */
    private static AssistantFiles.Material gather(List<Object> picked, boolean named) {
        List<Object> messages = new ArrayList<>(picked);
        Collections.sort(messages, Comparator.<Object>comparingInt(MessageMenu::date).thenComparingInt(MessageMenu::id));
        boolean files = AssistantFiles.on();
        List<AssistantFiles.Item> items = new ArrayList<>();
        int saying = 0;
        for (Object message : messages) {
            AssistantFiles.Item item = new AssistantFiles.Item(message, files);
            if (!item.empty()) saying++;
            items.add(item);
        }
        AssistantFiles.Material all = new AssistantFiles.Material();
        for (AssistantFiles.Item item : items) all.add(named && saying > 1 ? name(item.message) : "", item);
        return all;
    }

    private static String name(Object message) {
        int account = MessageMenu.account(message);
        long sender = MessageMenu.sender(message);
        if (sender != 0 && sender == MessageMenu.selfId(account)) return L10n.t("Me");
        String name = MessageMenu.title(account, sender);
        return name == null ? "" : name.trim();
    }

    /** What a question is about. */
    interface Source {
        /**
         * What the request holds as the person's message: words, or a list of parts. It may ask Telegram
         * for them, so it's only for the worker thread. {@link Told} says why there's nothing to send.
         */
        Object content(AssistantClient.Call call) throws Exception;

        /** Whether anything but words goes. */
        default boolean files() {
            return false;
        }

        default boolean pictures() {
            return false;
        }

        /** Whether it's a chat's unread part, with everyone's names. */
        default boolean unread() {
            return false;
        }

        /** Whether the person has been told that this kind goes to the service's address. */
        boolean told(AssistantStore.Service service);

        /** Remembers that they have. */
        void markTold(AssistantStore.Service service);

        /** What to say under the answer, or empty. */
        default String note() {
            return "";
        }
    }

    /** Why there's nothing to ask about, in words for the person. */
    static final class Told extends Exception {
        Told(String why) {
            super(why);
        }
    }

    /** Hears how a request goes, on the main thread, and nothing once it's cancelled. */
    public interface Reader {
        /** The answer so far. */
        void grew(String soFar);

        /** The whole answer, or what came of it before it stopped early. */
        void done(String answer, boolean cutShort);

        /** Why there's no answer, ready to show. */
        void failed(String why);
    }

    /** One prompt about some messages, and what the sheet can do with it. Used on the main thread. */
    public static final class Question {
        private final AssistantStore.Service service;
        private final AssistantStore.Prompt prompt;
        private final Source source;
        private final WeakReference<Object> chat;
        private final boolean sendable;
        @Nullable private AssistantClient.Call call;

        Question(AssistantStore.Service service, AssistantStore.Prompt prompt, Source source, WeakReference<Object> chat, boolean sendable) {
            this.service = service;
            this.prompt = prompt;
            this.source = source;
            this.chat = chat;
            this.sendable = sendable;
        }

        /** The prompt's name. */
        public String title() {
            return prompt.name;
        }

        /** What the person calls the service. */
        public String serviceName() {
            return service.label();
        }

        /** Where the messages go. */
        public String host() {
            return service.host();
        }

        /** Whether pictures or files go along with the text. */
        public boolean files() {
            return source.files();
        }

        /** Whether it's about everything unread in a chat. */
        public boolean unread() {
            return source.unread();
        }

        /** What to say under the answer, such as that not everything fit, or empty. */
        public String note() {
            return source.note();
        }

        /** Whether the person hasn't been told yet that what this one sends goes to this address. */
        public boolean needsNotice() {
            return !source.told(service);
        }

        /** They've read it and gone on. Should the write fail, the next question says it again. */
        public void agree() {
            Utils.runInOrderOnBackgroundThread(() -> source.markTold(service));
        }

        /** Asks, or asks again. */
        public void start(Reader reader) {
            cancel();
            AssistantClient.Call started = new AssistantClient.Call();
            call = started;
            HookStatus.counted(FamilyNames.MESSAGE_MENU_REPEAT, source.files() ? "assistant asked with files"
                    : source.unread() ? "assistant asked about unread" : "assistant asked");
            work.execute(() -> run(started, reader));
        }

        private void run(AssistantClient.Call started, Reader reader) {
            AtomicReference<String> waiting = new AtomicReference<>();
            Runnable tell;
            try {
                AssistantClient.Result result = AssistantClient.ask(service, prompt.text, source.content(started), started, soFar -> {
                    // One redraw at a time, always with the newest text.
                    if (soFar.isEmpty() || waiting.getAndSet(soFar) != null) return;
                    Utils.runOnMainThreadDelayed(() -> {
                        String newest = waiting.getAndSet(null);
                        if (newest != null && !started.cancelled()) reader.grew(newest);
                    }, REDRAW_MS);
                });
                HookStatus.counted(FamilyNames.MESSAGE_MENU_REPEAT, result.cutShort ? "assistant answer cut short" : "assistant answered");
                tell = () -> reader.done(result.answer, result.cutShort);
            } catch (AssistantClient.Failed failed) {
                if (failed.why == AssistantClient.Why.CANCELLED) return;
                HookStatus.counted(FamilyNames.MESSAGE_MENU_REPEAT, failed.getMessage());
                tell = () -> reader.failed(failed.said(source.pictures()));
            } catch (Told told) {
                HookStatus.counted(FamilyNames.MESSAGE_MENU_REPEAT, "assistant had nothing to ask about");
                tell = () -> reader.failed(told.getMessage());
            } catch (Throwable failure) {
                HookStatus.threw(FamilyNames.MESSAGE_MENU_REPEAT, "assistant request", failure);
                tell = () -> reader.failed(L10n.t("Couldn't complete that action. Try again."));
            }
            Runnable last = tell;
            Utils.runOnMainThread(() -> {
                waiting.set(null);
                if (!started.cancelled()) last.run();
            });
        }

        /** Ends the request under way, if any. Its connection is closed and its reader hears nothing more. */
        public void cancel() {
            if (call != null) call.cancel();
            call = null;
        }

        /** Whether the chat takes messages, so an answer can go in its box. */
        public boolean sendable() {
            return sendable && chat.get() != null;
        }

        public void copy(Context context, String answer) {
            try {
                Utils.setClipboard(context, L10n.t(context, "Ask assistant"), answer);
                MessageMenu.feedback(context, L10n.t(context, "Text copied"));
                HookStatus.counted(FamilyNames.MESSAGE_MENU_REPEAT, "assistant answer copied");
            } catch (Throwable failure) {
                HookStatus.threw(FamilyNames.MESSAGE_MENU_REPEAT, "assistant copy", failure);
                MessageMenu.feedback(context, L10n.t(context, "Couldn't copy that. Try again."));
            }
        }

        /** Puts the answer in the chat's message box, under anything typed there already. Nothing is sent. */
        public boolean draft(Context context, String answer) {
            try {
                Object to = chat.get();
                if (to == null) throw new IllegalStateException("the chat is gone");
                CharSequence typed = boxText(to);
                boolean empty = typed == null || typed.toString().trim().isEmpty();
                CharSequence both = empty ? answer : new SpannableStringBuilder(typed).append("\n\n").append(answer);
                if (!fillBox(to, both)) throw new IllegalStateException("no message box");
                HookStatus.counted(FamilyNames.MESSAGE_MENU_REPEAT, "assistant answer put in the box");
                return true;
            } catch (Throwable failure) {
                HookStatus.threw(FamilyNames.MESSAGE_MENU_REPEAT, "assistant draft", failure);
                MessageMenu.feedback(context, L10n.t(context, "Couldn't complete that action. Try again."));
                return false;
            }
        }
    }

    /**
     * Asks the service in the editor which models it offers. [got] gets their names and [failed] why
     * there are none, on the main thread, and neither once it's cancelled.
     */
    public static AssistantClient.Call fetchModels(AssistantStore.Service service, Consumer<List<String>> got, Consumer<String> failed) {
        AssistantClient.Call call = new AssistantClient.Call();
        work.execute(() -> {
            Runnable tell;
            try {
                List<String> names = AssistantClient.models(service, call);
                HookStatus.counted(FamilyNames.MESSAGE_MENU_REPEAT, "assistant models fetched");
                tell = names.isEmpty() ? () -> failed.accept(L10n.t("The service lists no models. Type the name yourself."))
                        : () -> got.accept(names);
            } catch (AssistantClient.Failed refused) {
                HookStatus.counted(FamilyNames.MESSAGE_MENU_REPEAT, refused.getMessage());
                tell = () -> failed.accept(refused.said(false));
            } catch (Throwable failure) {
                HookStatus.threw(FamilyNames.MESSAGE_MENU_REPEAT, "assistant models", failure);
                tell = () -> failed.accept(L10n.t("Couldn't complete that action. Try again."));
            }
            Runnable last = tell;
            Utils.runOnMainThread(() -> {
                if (!call.cancelled()) last.run();
            });
        });
        return call;
    }

    /** What's typed in the chat's message box, formatting included. Null when it's empty. Replaced when patching. */
    public static CharSequence boxText(Object chat) { return null; }

    /** Puts the text in the chat's message box. False when the chat has none. Replaced when patching. */
    public static boolean fillBox(Object chat, CharSequence text) { return false; }

    /** The icon beside Ask assistant. Replaced when patching. */
    public static int icon() { return 0; }
}
