/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import android.content.Context;
import android.util.AtomicFile;

import androidx.annotation.Nullable;

import java.io.File;
import java.io.FileOutputStream;
import java.net.URI;
import java.net.URISyntaxException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import app.hushtelegram.extension.shared.L10n;
import app.hushtelegram.extension.shared.Utils;
import app.hushtelegram.extension.shared.diagnostics.HookStatus;
import app.hushtelegram.extension.telegram.settings.FamilyNames;

/**
 * What Ask assistant keeps (#133): up to five services with their addresses, models and keys, which
 * one is in use, the prompts, and which addresses the person has been told their messages go to.
 *
 * <p>It's a file of its own in the folder Android leaves out of its backups and phone-to-phone
 * transfers, not a setting and not a preferences file, so a key never reaches a settings file, a
 * backup, the diagnostic report or a log. In the file each key is sealed with a key in Android's
 * Keystore ({@link SecretPrefs}), so a copy of the file alone doesn't give it away. There's no
 * service until the person types one in.
 *
 * <p>Every change is written first and shown after, so what's on screen is what a restart finds.
 */
public final class AssistantStore {
    private AssistantStore() {}

    /** How many services can be saved. */
    public static final int MAX_SERVICES = 5;
    /** How many prompts can be saved. */
    public static final int MAX_PROMPTS = 20;
    /** The longest a service's or prompt's name may be. */
    public static final int MAX_NAME = 40;
    /** The longest a prompt may be. */
    public static final int MAX_PROMPT = 4000;

    static final String FILE = "hushtelegram_assistant.json";
    private static final String KEY = "api_key";
    private static final String VOICE_MODEL = "voice_model";

    /** One saved service. */
    public static final class Service {
        /** The person's own name for it, or empty. */
        public final String name;
        public final String address;
        public final String model;
        /** Shown only in the editor's masked field. Empty for a server that takes none. */
        public final String key;
        /** The model that writes voice messages out, or empty. Without one no sound ever goes there. */
        public final String voiceModel;
        /** The key as the file held it, sealed or from before sealing, or null for one typed in since. */
        @Nullable final String saved;

        public Service(String name, String address, String model, String key) {
            this(name, address, model, key, "");
        }

        public Service(String name, String address, String model, String key, String voiceModel) {
            this(name, address, model, key, voiceModel, null);
        }

        private Service(String name, String address, String model, String key, String voiceModel, @Nullable String saved) {
            this.name = name.trim();
            this.address = address.trim();
            this.model = model.trim();
            this.key = key.trim();
            this.voiceModel = voiceModel.trim();
            this.saved = saved;
        }

        /**
         * [edited], keeping what the file holds for this one's key when the key wasn't changed. A
         * sealed key that wouldn't open reads as empty, and saving the rest of the service mustn't
         * write that empty over it.
         */
        Service keepingKeyIn(Service edited) {
            if (saved == null || !key.equals(edited.key)) return edited;
            return new Service(edited.name, edited.address, edited.model, edited.key, edited.voiceModel, saved);
        }

        /** The host the messages go to. Never the key. */
        public String host() {
            try {
                String host = new URI(address).getHost();
                return host != null ? host : address;
            } catch (URISyntaxException unreadable) {
                return address;
            }
        }

        /** What the person calls it, or its host. */
        public String label() {
            return name.isEmpty() ? host() : name;
        }

        /** Never the key: anything printing a service by accident prints this. */
        @Override public String toString() {
            return "assistant service";
        }
    }

    /** One prompt: a name for the list and the words sent with the messages. */
    public static final class Prompt {
        public final String name;
        public final String text;

        public Prompt(String name, String text) {
            this.name = name.trim();
            this.text = text.trim();
        }
    }

    /** Everything kept, as one value that's replaced whole. */
    private static final class State {
        final List<Service> services = new ArrayList<>();
        int using;
        /** Null until the person changes a prompt, so the starters follow the app's language. */
        @Nullable List<Prompt> prompts;
        final Set<String> told = new LinkedHashSet<>();
        /** Whether the file held a key from before sealing, which is sealed as soon as it's read. */
        boolean unsealed;

        State copy() {
            State copy = new State();
            copy.services.addAll(services);
            copy.using = using;
            copy.prompts = prompts == null ? null : new ArrayList<>(prompts);
            copy.told.addAll(told);
            return copy;
        }
    }

    private static final Object LOCK = new Object();
    /** Held across a change and its write, so two saves never lose one another. Taken before LOCK. */
    private static final Object SAVE = new Object();
    @Nullable private static State state;

    /** The saved services, in the order they were added. */
    public static List<Service> services() {
        return Collections.unmodifiableList(new ArrayList<>(state().services));
    }

    /** The position of the service in use, or -1 with none saved. */
    public static int using() {
        State now = state();
        return now.services.isEmpty() ? -1 : Math.max(0, Math.min(now.using, now.services.size() - 1));
    }

    /** The service in use, or null with none saved. */
    @Nullable
    public static Service service() {
        int at = using();
        return at < 0 ? null : services().get(at);
    }

    /**
     * The service that writes voice messages out: the one in use when it has a model for them, else
     * the first that has, since many that chat can't hear. Null when none has.
     */
    @Nullable
    public static Service voiceService() {
        Service using = service();
        if (using != null && !using.voiceModel.isEmpty()) return using;
        for (Service each : services()) if (!each.voiceModel.isEmpty()) return each;
        return null;
    }

    /** Saves the service at [at], or adds it with -1. It's the one in use from then on. */
    public static boolean saveService(int at, Service service) {
        return change(next -> {
            if (at < 0) {
                if (next.services.size() >= MAX_SERVICES) return false;
                next.services.add(service);
                next.using = next.services.size() - 1;
            } else {
                if (at >= next.services.size()) return false;
                next.services.set(at, next.services.get(at).keepingKeyIn(service));
                next.using = at;
            }
            return true;
        });
    }

    /** Forgets the service at [at], key included. The first one left takes over when it was in use. */
    public static boolean removeService(int at) {
        return change(next -> {
            if (at < 0 || at >= next.services.size()) return false;
            next.services.remove(at);
            if (next.using == at) next.using = 0;
            else if (next.using > at) next.using--;
            return true;
        });
    }

    /** Sends what's asked from now on to the service at [at]. */
    public static boolean use(int at) {
        return change(next -> {
            if (at < 0 || at >= next.services.size()) return false;
            next.using = at;
            return true;
        });
    }

    /** The prompts, the three starters until the person changes one. */
    public static List<Prompt> prompts() {
        List<Prompt> own = state().prompts;
        return Collections.unmodifiableList(own == null ? starters() : new ArrayList<>(own));
    }

    /** Saves the prompt at [at], or adds it with -1. */
    public static boolean savePrompt(int at, Prompt prompt) {
        return change(next -> {
            List<Prompt> own = next.prompts == null ? starters() : next.prompts;
            if (at < 0) {
                if (own.size() >= MAX_PROMPTS) return false;
                own.add(prompt);
            } else {
                if (at >= own.size()) return false;
                own.set(at, prompt);
            }
            next.prompts = own;
            return true;
        });
    }

    /** Removes the prompt at [at]. With none left the starters come back. */
    public static boolean removePrompt(int at) {
        return change(next -> {
            List<Prompt> own = next.prompts == null ? starters() : next.prompts;
            if (at < 0 || at >= own.size()) return false;
            own.remove(at);
            next.prompts = own.isEmpty() ? null : own;
            return true;
        });
    }

    private static List<Prompt> starters() {
        List<Prompt> starters = new ArrayList<>();
        starters.add(new Prompt(L10n.t("Summarize"), L10n.t("Summarize these messages in a few short points. Keep names, dates and decisions.")));
        starters.add(new Prompt(L10n.t("Explain"), L10n.t("Explain what these messages mean in plain words, including any slang, jargon or references.")));
        starters.add(new Prompt(L10n.t("Fact-check"), L10n.t("List the factual claims in these messages. Say for each one if it looks true, false or unclear, and why.")));
        return starters;
    }

    /** Follow an address told about pictures and files, voice messages or unread parts. An address never holds a space. */
    private static final String FILES = " files", SOUND = " sound", UNREAD = " unread";

    /** Whether the person has been told that messages, and with [files] pictures and files, go to this address. */
    static boolean told(Service service, boolean files) {
        return state().told.contains(files ? service.address + FILES : service.address);
    }

    /** Whether they've been told that the sound of voice messages goes to this address. */
    static boolean toldOfSound(Service service) {
        return state().told.contains(service.address + SOUND);
    }

    /** Whether they've been told that everything unread in a chat goes to this address. */
    static boolean toldOfUnread(Service service) {
        return state().told.contains(service.address + UNREAD);
    }

    /** Remembers that they have. A service at another address says it again. */
    static boolean markTold(Service service, boolean files) {
        return markTold(service, files ? new String[]{"", FILES} : new String[]{""});
    }

    static boolean markToldOfSound(Service service) {
        return markTold(service, new String[]{SOUND});
    }

    static boolean markToldOfUnread(Service service) {
        return markTold(service, new String[]{UNREAD});
    }

    private static boolean markTold(Service service, String[] kinds) {
        return change(next -> {
            for (String kind : kinds) next.told.add(service.address + kind);
            // Only the addresses still saved matter, so the list can't grow without end.
            Set<String> saved = new LinkedHashSet<>();
            for (Service each : next.services) saved.add(each.address);
            saved.add(service.address);
            next.told.removeIf(each -> !saved.contains(each.indexOf(' ') < 0 ? each : each.substring(0, each.indexOf(' '))));
            return true;
        });
    }

    private interface Change {
        /** Makes the change, or says it can't be made. */
        boolean to(State next);
    }

    private static boolean change(Change change) {
        synchronized (SAVE) {
            State next = state().copy();
            if (!change.to(next)) return false;
            if (!write(next)) return false;
            synchronized (LOCK) {
                state = next;
            }
            return true;
        }
    }

    private static State state() {
        synchronized (LOCK) {
            if (state == null) {
                State read = read();
                // Without a context yet there's nothing to remember, so the next call reads again.
                if (read == null) return new State();
                state = read;
                // A key kept in the clear by an older build is sealed now, not at the next change.
                if (read.unsealed) write(read);
            }
            return state;
        }
    }

    @Nullable
    private static AtomicFile file() {
        Context context = Utils.getContext();
        return context == null ? null : new AtomicFile(new File(context.getNoBackupFilesDir(), FILE));
    }

    @Nullable
    private static State read() {
        AtomicFile file = file();
        if (file == null) return null;
        State read = new State();
        try {
            if (!file.getBaseFile().exists() && !new File(file.getBaseFile().getPath() + ".bak").exists()) return read;
            return parse(new String(file.readFully(), StandardCharsets.UTF_8));
        } catch (Throwable unreadable) {
            // Its message could quote the file, key included, so only its kind is noted.
            HookStatus.counted(FamilyNames.MESSAGE_MENU_REPEAT, "assistant settings unreadable");
            return read;
        }
    }

    private static boolean write(State next) {
        AtomicFile file = file();
        if (file == null) return false;
        FileOutputStream out = null;
        try {
            out = file.startWrite();
            out.write(json(next).getBytes(StandardCharsets.UTF_8));
            file.finishWrite(out);
            return true;
        } catch (Throwable unsaved) {
            if (out != null) file.failWrite(out);
            HookStatus.counted(FamilyNames.MESSAGE_MENU_REPEAT, "assistant settings not saved");
            return false;
        }
    }

    private static String json(State from) throws JSONException {
        JSONArray services = new JSONArray();
        for (Service each : from.services) {
            JSONObject service = new JSONObject().put("name", each.name).put("address", each.address)
                    .put("model", each.model).put(KEY, savedKey(each));
            if (!each.voiceModel.isEmpty()) service.put(VOICE_MODEL, each.voiceModel);
            services.put(service);
        }
        JSONObject json = new JSONObject().put("services", services).put("using", from.using)
                .put("told", new JSONArray(from.told));
        if (from.prompts != null) {
            JSONArray prompts = new JSONArray();
            for (Prompt each : from.prompts) prompts.put(new JSONObject().put("name", each.name).put("text", each.text));
            json.put("prompts", prompts);
        }
        return json.toString();
    }

    /**
     * The key as the file keeps it: sealed with the Keystore key {@link SecretPrefs} holds, or the
     * sealed text it was read as, which stays as it is even when it won't open.
     */
    private static String savedKey(Service each) {
        if (each.saved != null && each.saved.startsWith(SecretPrefs.PREFIX)) return each.saved;
        return SecretPrefs.seal(each.key);
    }

    private static State parse(String text) throws JSONException {
        JSONObject json = new JSONObject(text);
        State read = new State();
        JSONArray services = json.optJSONArray("services");
        for (int i = 0; services != null && i < services.length() && i < MAX_SERVICES; i++) {
            JSONObject each = services.getJSONObject(i);
            String saved = each.optString(KEY);
            read.services.add(new Service(each.optString("name"), each.optString("address"), each.optString("model"),
                    SecretPrefs.open(saved), each.optString(VOICE_MODEL), saved));
            read.unsealed |= !saved.isEmpty() && !saved.startsWith(SecretPrefs.PREFIX);
        }
        read.using = json.optInt("using");
        JSONArray told = json.optJSONArray("told");
        for (int i = 0; told != null && i < told.length(); i++) read.told.add(told.getString(i));
        JSONArray prompts = json.optJSONArray("prompts");
        if (prompts != null) {
            read.prompts = new ArrayList<>();
            for (int i = 0; i < prompts.length() && i < MAX_PROMPTS; i++) {
                JSONObject each = prompts.getJSONObject(i);
                read.prompts.add(new Prompt(each.optString("name"), each.optString("text")));
            }
            if (read.prompts.isEmpty()) read.prompts = null;
        }
        return read;
    }

    /** Reads the file again, as a restart would. */
    static void forgetForTests() {
        synchronized (LOCK) {
            state = null;
        }
    }
}
