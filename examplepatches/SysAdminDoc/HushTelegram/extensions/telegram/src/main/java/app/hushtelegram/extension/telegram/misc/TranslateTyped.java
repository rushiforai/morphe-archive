/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import android.app.Activity;
import android.text.Editable;
import android.text.TextUtils;
import android.view.Menu;
import android.view.inputmethod.BaseInputConnection;
import android.widget.EditText;

import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.concurrent.Executor;
import java.util.concurrent.atomic.AtomicInteger;

import app.hushtelegram.extension.shared.L10n;
import app.hushtelegram.extension.shared.Utils;
import app.hushtelegram.extension.shared.diagnostics.HookStatus;
import app.hushtelegram.extension.telegram.settings.FamilyNames;
import app.hushtelegram.extension.telegram.settings.PatchFamily;
import app.hushtelegram.extension.telegram.settings.Settings;
import app.hushtelegram.extension.telegram.settings.SettingsEntry;
import app.hushtelegram.extension.telegram.settings.SettingsLock;
import app.hushtelegram.extension.telegram.settings.TranslateTargetPicker;
import app.hushtelegram.extension.telegram.settings.TranslateTypedSheet;

/**
 * Translates what's typed in the message box. Its text menu gets an item that names the outside
 * translation service the person set up, and a tap sends it the whole text, once. The answer comes up
 * in a sheet, and only Use this puts it in the box. The first text stays one tap away after that.
 *
 * <p>The text is read when the item is tapped. If the box holds anything else by the time Use this is
 * tapped, or is in another chat, it's left as it is. Pausing, switching off, another service or
 * another account drops the answer, and stops the request when it isn't out yet. A secret chat never
 * has the item. Nothing here is ever sent as a message, saved or logged.
 */
public final class TranslateTyped {
    private TranslateTyped() {}

    static final int ITEM = 0x48544d72;
    static final int PUT_BACK = 0x48544d73;

    /** Two of Telegram's longest messages. */
    static final int MAX_TEXT = 8_192;

    /** What only Telegram can answer. A test swaps it. */
    interface Host {
        /** The user ID signed in to [account] while it's the account in front, else 0. */
        long user(int account);

        /** The formatting of {@code text[0]}, which this leaves holding the text the way it would be sent. */
        ArrayList<?> entities(int account, CharSequence[] text);

        /** [text] with [entities] the way [box] shows them. */
        CharSequence styled(EditText box, CharSequence text, ArrayList<Object> entities);
    }

    static Host host = new Host() {
        @Override public long user(int account) { return TranslateTyped.user(account); }
        @Override public ArrayList<?> entities(int account, CharSequence[] text) { return TranslateTyped.entities(account, text); }
        @Override public CharSequence styled(EditText box, CharSequence text, ArrayList<Object> entities) {
            return TranslateTyped.styled(box, text, entities);
        }
    };
    static TranslateMarkup.Entities formatting = OutsideTranslate.ENTITIES;
    /** Its own thread, so the messages waiting to be translated don't hold it up. */
    static Executor worker = task -> {
        Thread thread = new Thread(task, "hushtelegram-translate-typed");
        thread.setDaemon(true);
        thread.start();
    };

    /** Whether the switch and the outside translation it belongs to are on, and the patch wrote the stubs. */
    static boolean on() {
        return OutsideTranslate.active() && Settings.TRANSLATE_TYPED.get() && PatchFamily.Capability.TRANSLATE_TYPED.installed();
    }

    /** The language to write in, or null until the person picks one. */
    @Nullable
    static String target() {
        String saved = Settings.TRANSLATE_TYPED_TARGET.get();
        return TranslateTarget.LANGUAGES.containsKey(saved) ? saved : null;
    }

    // ---- The text menu ---------------------------------------------------------------------------

    /** Adds what fits [box] to its text menu, from [order] on. */
    static void addItems(EditText box, Menu menu, int order) {
        try {
            if (!offered(box)) return;
            if (kept(box) != null && menu.findItem(PUT_BACK) == null) menu.add(Menu.NONE, PUT_BACK, order, L10n.t("Put back my text"));
            if (menu.findItem(ITEM) == null) {
                menu.add(Menu.NONE, ITEM, order + 1, L10n.f("Translate with %1$s", OutsideTranslate.service().name()));
            }
        } catch (Throwable failure) {
            threw("typed text menu", failure);
        }
    }

    /** Whether [id] is one of ours. An item left in an open menu after the switch went off does nothing. */
    static boolean clicked(EditText box, int id) {
        if (id != ITEM && id != PUT_BACK) return false;
        try {
            if (!offered(box)) return true;
            if (id == PUT_BACK) putBack(box);
            else open(box);
        } catch (Throwable failure) {
            threw("typed text", failure);
            Utils.showToastShort(L10n.t("Couldn't start that. Try again in a moment."));
        }
        return true;
    }

    /** A chat's message box with words in it. A caption's box doesn't say which chat it's for, so it has no item. */
    private static boolean offered(EditText box) {
        if (!on() || MessageBox.kind(box) != MessageBox.MESSAGE) return false;
        long dialog = MessageBox.dialog(box);
        boolean secret = (dialog & 0x4000000000000000L) != 0 && dialog > 0;
        return dialog != 0 && !secret && box.getText().toString().trim().length() > 0;
    }

    private static void open(EditText box) {
        if (box.getText().length() > MAX_TEXT) {
            Utils.showToastShort(L10n.t("That's too much text. Shorten it and try again."));
            return;
        }
        Activity window = SettingsEntry.inFront();
        if (window == null) throw new IllegalStateException("no window");
        if (target() != null) {
            show(window, box);
            return;
        }
        // The other person's language isn't one HushTelegram knows, so the first time asks for it.
        if (SettingsLock.refuses()) return;
        TranslateTargetPicker.openForTyped(window, () -> show(window, box));
    }

    private static void show(Activity window, EditText box) {
        if (!offered(box)) return;
        TranslateTypedSheet.show(window, new Draft(window, box));
    }

    // ---- One text --------------------------------------------------------------------------------

    /** What the sheet hears. Always on the main thread. */
    public interface Reader {
        /** The translation, with [note] under it, or an empty one. */
        void done(CharSequence translated, String note);

        void failed(String why);

        /** This can't go on: the switch is off, or the chat, account or service is another one. */
        void dropped();
    }

    /** The box's text as it was when the item was tapped, where it was, and which service it's for. */
    public static final class Draft {
        private final Activity window;
        private final EditText box;
        private final Object place;
        private final int account;
        private final long user;
        private final AiTranslate.Service service;
        private final int generation;
        /** As it looked, to put back. */
        private final CharSequence before;
        /** As it would be sent, which is what's translated. */
        private final String text;
        private final ArrayList<?> entities;
        /** Goes up with each request and with the sheet's end, so an answer knows it's too late. */
        private final AtomicInteger runs = new AtomicInteger();
        private CharSequence translated;

        private Draft(Activity window, EditText box) {
            this.window = window;
            this.box = box;
            place = MessageBox.place(box, MessageBox.MESSAGE);
            account = MessageBox.account(box);
            user = host.user(account);
            if (user == 0) throw new IllegalStateException("no account");
            generation = OutsideTranslate.generation();
            service = OutsideTranslate.service();
            Editable typed = box.getText();
            before = MessageUndo.copy(typed, 0, typed.length());
            CharSequence[] sent = {MessageUndo.copy(typed, 0, typed.length())};
            entities = host.entities(account, sent);
            text = sent[0].toString();
        }

        public String serviceName() {
            return service.name();
        }

        /** The code of the language it's written in. */
        public String language() {
            return String.valueOf(target());
        }

        /** Whether the text may still go to the service it was meant for. Asked on the worker too. */
        private boolean wanted(int run) {
            return run == runs.get() && on() && OutsideTranslate.generation() == generation && host.user(account) == user;
        }

        /** Whether the box is still on screen, in the same chat. */
        private boolean here() {
            return box.isAttachedToWindow() && MessageBox.kind(box) == MessageBox.MESSAGE
                    && MessageBox.place(box, MessageBox.MESSAGE).equals(place);
        }

        /** Asks the service, in the language picked by now. An earlier request's answer isn't used. */
        public void start(Reader reader) {
            int run = runs.incrementAndGet();
            translated = null;
            try {
                String target = target();
                if (target == null || !wanted(run) || !here()) {
                    reader.dropped();
                    return;
                }
                TranslateMarkup.Marked marked = TranslateMarkup.mark(text, entities, formatting);
                if (marked == null) {
                    reader.failed(L10n.t("The spoiler in your text can't be kept private, so nothing was sent."));
                    return;
                }
                worker.execute(() -> ask(run, target, marked, reader));
            } catch (Throwable failure) {
                threw("typed text request", failure);
                reader.failed(L10n.t("Translation isn't available right now"));
            }
        }

        private void ask(int run, String target, TranslateMarkup.Marked marked, Reader reader) {
            GoogleTranslate.Result answer = null;
            Throwable failure = null;
            try {
                // Asked once more here, right before the text leaves.
                if (wanted(run)) answer = OutsideTranslate.fetcher.fetch(service, target, marked.text, () -> wanted(run));
            } catch (InstalledTranslator.NotWanted dropped) {
                // Its turn came after the sheet was gone, or another chat or account was up.
            } catch (Throwable failed) {
                failure = failed;
            }
            GoogleTranslate.Result result = answer;
            Throwable why = failure;
            Utils.runOnMainThread(() -> {
                if (run == runs.get()) landed(run, marked, result, why, reader);
            });
        }

        private void landed(int run, TranslateMarkup.Marked marked, @Nullable GoogleTranslate.Result result, @Nullable Throwable failure, Reader reader) {
            try {
                if (!wanted(run) || !here() || result == null && failure == null) {
                    reader.dropped();
                    return;
                }
                if (failure != null) {
                    OutsideTranslate.note(failure, "typed text request");
                    reader.failed(OutsideTranslate.said(failure));
                    return;
                }
                if (result.text.trim().equals(marked.text.trim())) {
                    // Text already in that language comes back as it was, and so do names, emoji or a language the service can't tell.
                    reader.failed(L10n.t("The translation is the same as your text."));
                    return;
                }
                TranslateMarkup.Restored restored = TranslateMarkup.restore(marked, result.text, formatting);
                if (restored == null) {
                    reader.failed(L10n.t("The service changed words that have to stay as they are. Try again."));
                    return;
                }
                translated = restored.entities.isEmpty() ? restored.text : host.styled(box, restored.text, restored.entities);
                if (translated == null) throw new IllegalStateException("no message box");
                int had = entities == null ? 0 : entities.size();
                reader.done(translated, restored.entities.size() < had ? L10n.t("Some of your formatting didn't come through.") : "");
            } catch (Throwable broken) {
                translated = null;
                threw("typed text answer", broken);
                reader.failed(L10n.t("Translation isn't available right now"));
            }
        }

        /** Use this: the translation takes the text's place, unless there's another text or another chat by now. */
        public void use() {
            CharSequence with = translated;
            try {
                if (with == null || !wanted(runs.get()) || !here() || !TextUtils.equals(box.getText(), before)) {
                    Utils.showToastShort(L10n.t("Your text changed, so it stays as it is."));
                    return;
                }
                fill(box, with);
                Kept kept = new Kept(before, box.getText().toString(), place);
                box.setTag(PUT_BACK, kept);
                HookStatus.counted(FamilyNames.OUTSIDE_TRANSLATE, "typed text translated");
                TranslateTypedSheet.offerPutBack(window, box, () -> clicked(box, PUT_BACK));
            } catch (Throwable failure) {
                threw("typed text replaced", failure);
                Utils.showToastShort(L10n.t("Couldn't change the text."));
            }
        }

        /** The sheet is gone. A request not out yet stops, and one that is has its answer thrown away. */
        public void cancel() {
            runs.incrementAndGet();
        }
    }

    // ---- The text as it was ----------------------------------------------------------------------

    /** The text a translation took the place of, for as long as the box holds that translation unchanged. */
    private static final class Kept {
        final CharSequence before;
        final String after;
        final Object place;

        Kept(CharSequence before, String after, Object place) {
            this.before = before;
            this.after = after;
            this.place = place;
        }
    }

    @Nullable
    private static Kept kept(EditText box) {
        Object tag = box.getTag(PUT_BACK);
        if (!(tag instanceof Kept)) return null;
        Kept kept = (Kept) tag;
        if (TextUtils.equals(box.getText(), kept.after) && kept.place.equals(MessageBox.place(box, MessageBox.MESSAGE))) return kept;
        // Sent, changed or in another chat: there's nothing left to go back to.
        box.setTag(PUT_BACK, null);
        return null;
    }

    private static void putBack(EditText box) {
        Kept kept = kept(box);
        if (kept == null) return;
        box.setTag(PUT_BACK, null);
        fill(box, kept.before);
        HookStatus.counted(FamilyNames.OUTSIDE_TRANSLATE, "typed text put back");
    }

    private static void fill(EditText box, CharSequence with) {
        Editable text = box.getText();
        box.beginBatchEdit();
        try {
            BaseInputConnection.removeComposingSpans(text);
            text.replace(0, text.length(), with);
        } finally {
            box.endBatchEdit();
        }
        box.setSelection(box.getText().length());
    }

    /** Only the failure's kind is noted. Its message could hold what was typed. */
    private static void threw(String what, Throwable failure) {
        HookStatus.threw(FamilyNames.OUTSIDE_TRANSLATE, what, failure);
    }

    // Filled in by the patch with this build's own.

    public static long user(int account) { return 0L; }

    public static ArrayList<?> entities(int account, CharSequence[] text) { return null; }

    public static CharSequence styled(EditText box, CharSequence text, ArrayList<Object> entities) { return null; }
}
