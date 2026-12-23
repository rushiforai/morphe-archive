/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 *
 * The calls below follow the public interface files of Translator by David Ventura
 * (https://github.com/DavidVentura/offline-translator, v0.8.8), Copyright 2025 dic1911, used here
 * under the MIT License they offer. No code of the app itself is used.
 */
package app.hushtelegram.extension.telegram.misc;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.content.pm.PackageManager;
import android.os.Binder;
import android.os.DeadObjectException;
import android.os.IBinder;
import android.os.Parcel;
import android.os.RemoteException;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.io.IOException;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Semaphore;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.function.BooleanSupplier;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import app.hushtelegram.extension.shared.L10n;

/**
 * Translator, an app the person installed themselves, as the service outside translations go to.
 * The text is handed to that app over Android's own service connection and no request of ours goes
 * out. It's still somebody else's app: it gets the text readable, writes it to its own log and may
 * use the internet, which the editor says before it can be chosen.
 *
 * <p>Only the one component is ever connected to, and only while the installed app carries the
 * developer's signature, which is looked at before connecting and again right before the text goes.
 * The other end has to say it's the interface expected, and an answer counts only when it comes
 * from that app. One text at a time, each with its own connection and a limit on the wait. Text
 * that's already with the app can't be called back, so a late answer is thrown away.
 *
 * <p>The fetch blocks, so it runs on a worker thread only.
 */
public final class InstalledTranslator {
    private InstalledTranslator() {}

    static final String PACKAGE = "dev.davidv.translator";
    static final String SERVICE = PACKAGE + ".AidlTranslationService";
    static final String DESCRIPTOR = PACKAGE + ".ITranslationService";
    static final String CALLBACK = PACKAGE + ".ITranslationCallback";
    /** translateHtml(html, from, to, callback), which the app has since 0.8.8. */
    static final int TRANSLATE_HTML = IBinder.FIRST_CALL_TRANSACTION + 1;
    static final int RESULT = IBinder.FIRST_CALL_TRANSACTION;
    static final int ERROR = IBinder.FIRST_CALL_TRANSACTION + 1;
    /** What an error says happened, as the app numbers it. */
    static final int NOT_DETECTED = 0, NOT_DOWNLOADED = 1;

    /**
     * SHA-256 of the certificate the developer signs with: the one the app's own README gives and
     * the one F-Droid's build recipe allows, for the GitHub and F-Droid downloads alike.
     */
    static final String SIGNER = "2b3806e745d809018a51be58d0635ffc74cc9733439407ab1ed0424a4db3e1fb";
    /** A test signs its own. */
    static String signer = SIGNER;

    /** The most one text may take, connecting included. Tests shorten it. */
    static long limitMs = 45_000L;
    /** Well inside what one call between apps can carry. */
    static final int MAX_SENT = 100_000;
    private static final int MAX_ANSWER = 400_000;

    /** The languages the app has. It turns a code it doesn't know into its own default language, so none is ever sent. */
    private static final Set<String> LANGUAGES = new HashSet<>(Arrays.asList(
            ("af ar az be bg bn bs ca cs da de el en es et eu fa fi fr gl gu he hi hr hu id is it ja ka kn ko lt lv ml mr ms nb nl nn no"
                    + " pl pt ro ru sk sl sq sr sv sw ta te th tl tr ug uk ur vi zh zh_hant").split(" ")));

    /** Two texts at once would only wait on each other inside the app. */
    private static final Semaphore TURN = new Semaphore(1, true);
    /** The last text's own thread. One the app never let go of keeps the next from joining it. */
    @Nullable private static volatile Thread lastCall;

    /** Why there's no translation. Never the app's own words, which can repeat the text. */
    public enum Why {
        MISSING("translator app missing"), UNKNOWN("translator app has another signer"), OUTDATED("translator app too old"),
        LANGUAGE("translator app lacks the language"), NOT_DOWNLOADED("translator app has no model"), TOO_LONG("text too long for the translator app"),
        NO_ANSWER("translator app didn't answer");

        final String counted;

        Why(String counted) { this.counted = counted; }

        /** What the person is told. */
        public String said() {
            switch (this) {
                case MISSING: return L10n.t("The Translator app isn't installed");
                case UNKNOWN: return L10n.t("This isn't the Translator app HushTelegram expects");
                case OUTDATED: return L10n.t("Update the Translator app to 0.8.8 or newer");
                case LANGUAGE: return L10n.t("The Translator app doesn't have that language");
                case NOT_DOWNLOADED: return L10n.t("Get both languages in the Translator app first");
                case TOO_LONG: return L10n.t("That's too much text. Shorten it and try again.");
                default: return L10n.t("The Translator app didn't answer. Try again.");
            }
        }
    }

    static final class Failed extends IOException {
        final Why why;

        Failed(Why why) {
            super(why.counted);
            this.why = why;
        }
    }

    /** The text wasn't wanted any more when its turn came, so it never left. */
    static final class NotWanted extends Exception {
        NotWanted() { super("not wanted any more"); }
    }

    /** Whether the app can be used as it's installed now, or null when it can. Reads the package manager, so off the main thread. */
    @Nullable
    public static Why check(Context context) {
        try {
            return SignInHelp.signedBy(context, PACKAGE, signer) ? null : Why.UNKNOWN;
        } catch (PackageManager.NameNotFoundException missing) {
            return Why.MISSING;
        } catch (Exception unreadable) {
            return Why.UNKNOWN;
        }
    }

    /** The app's code for one of Google's, or null when it doesn't have the language. */
    @Nullable
    static String code(String target) {
        String tag = target.toLowerCase(Locale.ROOT).replace('_', '-');
        switch (tag) {
            case "iw": return "he";
            case "in": return "id";
            case "fil": return "tl";
            case "zh-tw": case "zh-hk": case "zh-mo": case "zh-hant": return "zh_hant";
            case "zh-cn": case "zh-sg": case "zh-hans": return "zh";
        }
        String[] parts = tag.split("-");
        // Another country's kind of a language is close enough. Another script isn't.
        if (parts.length > 2 || parts.length == 2 && parts[1].length() != 2) return null;
        return LANGUAGES.contains(parts[0]) ? parts[0] : null;
    }

    /**
     * Has the app translate [text], which may hold {@link TranslateMarkup}'s tags. [wanted] is asked
     * last of all, right before the text goes.
     */
    static GoogleTranslate.Result fetch(Context context, String target, String text, BooleanSupplier wanted) throws Exception {
        String language = code(target);
        if (language == null) throw new Failed(Why.LANGUAGE);
        String html = encode(text);
        // Nothing but blank lines.
        if (html.isEmpty()) return new GoogleTranslate.Result(text, target);
        if (html.length() > MAX_SENT) throw new Failed(Why.TOO_LONG);
        if (!TURN.tryAcquire(limitMs, TimeUnit.MILLISECONDS)) throw new Failed(Why.NO_ANSWER);
        try {
            Thread before = lastCall;
            if (before != null) {
                before.join(Math.min(1_000L, limitMs));
                if (before.isAlive()) throw new Failed(Why.NO_ANSWER);
                lastCall = null;
            }
            long until = System.nanoTime() + TimeUnit.MILLISECONDS.toNanos(limitMs);
            String answer = ask(context, language, html, wanted, until);
            // It couldn't tell what language it's in: emoji, a name, a number. It stays as it is.
            if (answer == null) return new GoogleTranslate.Result(text, target);
            String translated = decode(answer, text);
            if (translated == null) throw new Failed(Why.NO_ANSWER);
            return new GoogleTranslate.Result(translated, translated.equals(text) ? target : "");
        } finally {
            TURN.release();
        }
    }

    /** One connection for one text. Null when the app couldn't tell the text's language. */
    @Nullable
    private static String ask(Context context, String language, String html, BooleanSupplier wanted, long until) throws Exception {
        Why unusable = check(context);
        if (unusable != null) throw new Failed(unusable);
        int uid;
        try {
            uid = context.getPackageManager().getApplicationInfo(PACKAGE, 0).uid;
        } catch (PackageManager.NameNotFoundException gone) {
            throw new Failed(Why.MISSING);
        }
        CompletableFuture<IBinder> connected = new CompletableFuture<>();
        CompletableFuture<String> answered = new CompletableFuture<>();
        ServiceConnection connection = new ServiceConnection() {
            @Override public void onServiceConnected(ComponentName name, IBinder service) { connected.complete(service); }
            @Override public void onServiceDisconnected(ComponentName name) { lost(); }
            @Override public void onBindingDied(ComponentName name) { lost(); }
            @Override public void onNullBinding(ComponentName name) { lost(); }

            private void lost() {
                Failed gone = new Failed(Why.NO_ANSWER);
                connected.completeExceptionally(gone);
                answered.completeExceptionally(gone);
            }
        };
        try {
            Intent intent = new Intent().setComponent(new ComponentName(PACKAGE, SERVICE));
            if (!context.bindService(intent, connection, Context.BIND_AUTO_CREATE)) throw new Failed(Why.NO_ANSWER);
            IBinder service = await(connected, until);
            // A call to an app that hangs never returns, so it's made on a thread that can be left behind.
            Thread call = new Thread(() -> {
                try {
                    send(context, service, uid, language, html, wanted, answered);
                } catch (Throwable failure) {
                    answered.completeExceptionally(failure);
                }
            }, "hushtelegram-translator-app");
            call.setDaemon(true);
            lastCall = call;
            call.start();
            return await(answered, until);
        } catch (SecurityException refused) {
            throw new Failed(Why.NO_ANSWER);
        } finally {
            answered.cancel(false);
            try {
                context.unbindService(connection);
            } catch (IllegalArgumentException neverBound) {
                // Android refused the connection, so there's none to end.
            }
        }
    }

    private static <T> T await(CompletableFuture<T> future, long until) throws Exception {
        try {
            return future.get(Math.max(1L, until - System.nanoTime()), TimeUnit.NANOSECONDS);
        } catch (TimeoutException late) {
            throw new Failed(Why.NO_ANSWER);
        } catch (ExecutionException failed) {
            Throwable cause = failed.getCause();
            if (cause instanceof NotWanted) throw (NotWanted) cause;
            if (cause instanceof Failed) throw (Failed) cause;
            // The other end is gone or refused. Its message isn't kept, since it could repeat the text.
            if (cause instanceof RemoteException || cause instanceof RuntimeException) throw new Failed(Why.NO_ANSWER);
            throw failed;
        }
    }

    private static void send(Context context, IBinder service, int uid, String language, String html, BooleanSupplier wanted,
            CompletableFuture<String> answered) throws Exception {
        if (!DESCRIPTOR.equals(service.getInterfaceDescriptor())) throw new Failed(Why.UNKNOWN);
        service.linkToDeath(() -> answered.completeExceptionally(new DeadObjectException()), 0);
        Parcel data = Parcel.obtain(), reply = Parcel.obtain();
        try {
            data.writeInterfaceToken(DESCRIPTOR);
            data.writeString(html);
            // No language to translate from: the app works it out.
            data.writeString("");
            data.writeString(language);
            data.writeStrongBinder(new Answer(uid, answered));
            // The app could have been replaced since it was connected to.
            Why unusable = check(context);
            if (unusable != null) throw new Failed(unusable);
            // Given up on or gone while it was looked at.
            if (answered.isDone()) return;
            if (!wanted.getAsBoolean()) throw new NotWanted();
            if (!service.transact(TRANSLATE_HTML, data, reply, 0)) throw new Failed(Why.OUTDATED);
            reply.readException();
        } finally {
            data.recycle();
            reply.recycle();
        }
    }

    /** What the app calls with its answer. Anything from another app is ignored. */
    private static final class Answer extends Binder {
        private final int uid;
        private final CompletableFuture<String> answered;

        Answer(int uid, CompletableFuture<String> answered) {
            this.uid = uid;
            this.answered = answered;
            attachInterface(null, CALLBACK);
        }

        @Override
        protected boolean onTransact(int code, @NonNull Parcel data, @Nullable Parcel reply, int flags) throws RemoteException {
            if (code != RESULT && code != ERROR) return super.onTransact(code, data, reply, flags);
            data.enforceInterface(CALLBACK);
            if (Binder.getCallingUid() != uid) return true;
            if (code == RESULT) {
                String text = data.readString();
                if (text == null || text.length() > MAX_ANSWER) answered.completeExceptionally(new Failed(Why.NO_ANSWER));
                else answered.complete(text);
                return true;
            }
            int kind = -1;
            if (data.readInt() != 0) {
                data.readInt(); // Its size.
                kind = data.readByte();
            }
            if (kind == NOT_DETECTED) answered.complete(null);
            else answered.completeExceptionally(new Failed(kind == NOT_DOWNLOADED ? Why.NOT_DOWNLOADED : Why.NO_ANSWER));
            return true;
        }
    }

    // ---- The text as HTML ------------------------------------------------------------------------

    private static final Pattern ELEMENT = Pattern.compile("<(/?)([a-zA-Z][a-zA-Z0-9]*)((?:\\s[^<>]*)?)>");
    private static final Pattern ID = Pattern.compile("\\bid=[\"']?([a-z]\\d{1,4})\\b");
    private static final Pattern ENTITY = Pattern.compile("&(?:#(\\d{1,7})|#[xX]([0-9a-fA-F]{1,6})|(amp|lt|gt|quot|apos|nbsp));");

    /**
     * One paragraph for each line with letters in it, since the app reads a line break as a space.
     * A tag becomes a span with its ID, closed at the line's end and opened again on the next, and a
     * placeholder a span the app leaves alone. Empty when no line has letters.
     */
    static String encode(String text) {
        boolean tagged = tagged(text);
        StringBuilder out = new StringBuilder(text.length() + 64);
        // The tags open so far, the outermost first.
        List<String> open = new ArrayList<>();
        for (String line : text.split("\n", -1)) {
            StringBuilder inner = new StringBuilder("<p>");
            for (String id : open) inner.append("<span id=\"").append(id).append("\">");
            String words = line.trim();
            int at = 0;
            Matcher tag = TranslateMarkup.TAG.matcher(words);
            while (tagged && tag.find()) {
                escape(inner, words.substring(at, tag.start()));
                at = tag.end();
                String id = tag.group(2) + tag.group(3);
                if (!tag.group(4).isEmpty()) {
                    inner.append("<span translate=\"no\" id=\"").append(id).append("\">x</span>");
                } else if (tag.group(1).isEmpty()) {
                    open.add(id);
                    inner.append("<span id=\"").append(id).append("\">");
                } else {
                    open.remove(open.size() - 1);
                    inner.append("</span>");
                }
            }
            escape(inner, words.substring(at));
            for (int i = open.size(); i > 0; i--) inner.append("</span>");
            if (sent(line, tagged)) out.append(inner).append("</p>");
        }
        return out.toString();
    }

    /**
     * The app's answer to {@link #encode} with [text]'s own tags, line breaks and lines that were
     * never sent, or null when it isn't the same paragraphs with something readable in them.
     */
    @Nullable
    static String decode(String answer, String text) {
        List<String> paragraphs = paragraphs(answer);
        if (paragraphs == null) return null;
        boolean tagged = tagged(text);
        StringBuilder out = new StringBuilder(answer.length());
        int next = 0;
        boolean first = true;
        for (String line : text.split("\n", -1)) {
            if (!first) out.append('\n');
            first = false;
            if (!sent(line, tagged)) {
                out.append(line);
                continue;
            }
            if (next == paragraphs.size()) return null;
            String words = line.trim();
            int start = line.indexOf(words);
            out.append(line, 0, start).append(paragraphs.get(next++)).append(line, start + words.length(), line.length());
        }
        if (next != paragraphs.size()) return null;
        return tagged ? joined(out) : out.toString();
    }

    /** Whether [text] holds tags as {@link TranslateMarkup} writes them. Something shaped like one that a person typed goes as words. */
    private static boolean tagged(String text) {
        Matcher tag = TranslateMarkup.TAG.matcher(text);
        Deque<String> open = new ArrayDeque<>();
        Set<String> seen = new HashSet<>();
        while (tag.find()) {
            String id = tag.group(2) + tag.group(3);
            boolean closes = !tag.group(1).isEmpty(), alone = !tag.group(4).isEmpty();
            if (alone != (id.charAt(0) == TranslateMarkup.KEEP) || closes && alone) return false;
            if (closes ? !id.equals(open.peek()) : !seen.add(id)) return false;
            if (closes) open.pop();
            else if (!alone) open.push(id);
        }
        return open.isEmpty() && !seen.isEmpty();
    }

    /** A line of emoji, numbers or a link alone has nothing to translate and never leaves. */
    private static boolean sent(String line, boolean tagged) {
        String words = tagged ? TranslateMarkup.TAG.matcher(line).replaceAll("") : line;
        return words.codePoints().anyMatch(Character::isLetter);
    }

    private static void escape(StringBuilder out, String words) {
        out.append(words.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;"));
    }

    private static String unescape(String html) {
        Matcher entity = ENTITY.matcher(html);
        StringBuilder out = new StringBuilder(html.length());
        int at = 0;
        while (entity.find()) {
            out.append(html, at, entity.start());
            at = entity.end();
            String name = entity.group(3);
            if (name == null) {
                int point = entity.group(1) != null ? Integer.parseInt(entity.group(1)) : Integer.parseInt(entity.group(2), 16);
                if (Character.isValidCodePoint(point)) out.appendCodePoint(point);
                continue;
            }
            switch (name) {
                case "amp": out.append('&'); break;
                case "lt": out.append('<'); break;
                case "gt": out.append('>'); break;
                case "quot": out.append('"'); break;
                case "apos": out.append('\''); break;
                default: out.append('\u00a0');
            }
        }
        return out.append(html, at, html.length()).toString().replaceAll("\\s*[\r\n]\\s*", " ");
    }

    /** Each paragraph's words with its tags back, or null for anything {@link #encode} doesn't write. */
    @Nullable
    private static List<String> paragraphs(String html) {
        List<String> out = new ArrayList<>();
        StringBuilder paragraph = null;
        Deque<String> open = new ArrayDeque<>();
        Matcher element = ELEMENT.matcher(html);
        int at = 0;
        while (element.find()) {
            String between = html.substring(at, element.start());
            at = element.end();
            boolean kept = !open.isEmpty() && open.peek().charAt(0) == TranslateMarkup.KEEP;
            if (paragraph == null) {
                if (!between.trim().isEmpty()) return null;
            } else if (!kept) {
                paragraph.append(unescape(between));
            }
            boolean closes = !element.group(1).isEmpty();
            switch (element.group(2).toLowerCase(Locale.ROOT)) {
                case "p":
                    if (closes ? paragraph == null || !open.isEmpty() : paragraph != null) return null;
                    if (closes) out.add(paragraph.toString().trim());
                    paragraph = closes ? null : new StringBuilder();
                    break;
                case "span":
                    if (paragraph == null || kept && !closes) return null;
                    if (!closes) {
                        Matcher id = ID.matcher(element.group(3));
                        if (!id.find()) return null;
                        open.push(id.group(1));
                        paragraph.append('<').append(id.group(1)).append(id.group(1).charAt(0) == TranslateMarkup.KEEP ? "/>" : ">");
                    } else if (open.isEmpty()) {
                        return null;
                    } else {
                        String id = open.pop();
                        if (!kept) paragraph.append("</").append(id).append('>');
                    }
                    break;
                default:
                    return null;
            }
        }
        return paragraph == null && html.substring(at).trim().isEmpty() ? out : null;
    }

    /** A tag that ran over several lines was sent once for each. Only its first opening and last closing stay. */
    private static String joined(CharSequence text) {
        Map<String, Integer> last = new HashMap<>();
        Matcher tag = TranslateMarkup.TAG.matcher(text);
        while (tag.find()) if (!tag.group(1).isEmpty()) last.put(tag.group(), tag.start());
        StringBuilder out = new StringBuilder(text.length());
        Set<String> opened = new HashSet<>();
        int at = 0;
        tag.reset();
        while (tag.find()) {
            out.append(text, at, tag.start());
            at = tag.end();
            boolean stays = !tag.group(4).isEmpty() || (tag.group(1).isEmpty() ? opened.add(tag.group()) : last.get(tag.group()).intValue() == tag.start());
            if (stays) out.append(tag.group());
        }
        return out.append(text, at, text.length()).toString();
    }
}
