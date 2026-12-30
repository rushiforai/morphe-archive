package app.template.extension.zalo.lock;

import java.lang.reflect.Method;

import app.template.extension.zalo.buglog.NezumiLog;
import app.template.extension.zalo.buglog.Patch;

/** Zalo's display name of a conversation, from its profile cache. */
public final class LockNames {
    private LockNames() { }

    private static final String TAG = "LockNames";
    private static volatile Method profileLookup;
    private static volatile Method profileName;

    /**
     * {@code aak.l(uid)} (profile cache, as OfficialAccounts and the Chat File Keeper use) then
     * {@code ContactProfile.C0(true)} (alias when set, else the display name). Null when unknown.
     */
    public static String lookup(String threadId) {
        if (threadId == null || threadId.isEmpty()) return null;
        try {
            Method lookup = profileLookup;
            if (lookup == null) {
                lookup = Class.forName("aak").getMethod("l", String.class);
                profileLookup = lookup;
            }
            Object profile = lookup.invoke(null, threadId);
            if (profile == null) return null;
            Method name = profileName;
            if (name == null || !name.getDeclaringClass().isInstance(profile)) {
                name = profile.getClass().getMethod("C0", boolean.class);
                profileName = name;
            }
            Object value = name.invoke(profile, true);
            if (!(value instanceof String)) return null;
            String text = ((String) value).trim();
            return text.isEmpty() || threadId.equals(text) ? null : text;
        } catch (ReflectiveOperationException | RuntimeException | LinkageError failure) {
            NezumiLog.swallowedOnce(Patch.LOCK_CHATS, TAG, "chat name unavailable (aak.l / C0)", failure);
            return null;
        }
    }
}
