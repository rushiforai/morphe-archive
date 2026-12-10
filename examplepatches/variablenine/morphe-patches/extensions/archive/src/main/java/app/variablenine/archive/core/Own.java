package app.variablenine.archive.core;

import android.accounts.Account;
import android.accounts.AccountManager;
import android.accounts.AuthenticatorDescription;
import android.content.Context;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Knows which profiles are the person's own: those of the accounts that are signed in
 * to the app on this phone.
 *
 * <p>The archive is never asked about one of those. Whoever runs the archive sees the
 * name that is asked about and the network address the question comes from. For any
 * other profile that says little. For a person's own profile, the one they look at
 * more than anybody else does, it says whose address that is.</p>
 *
 * <p>There are two ways to know. The app keeps its accounts with Android, under their
 * user names, and they can be read from there the way the app reads them itself. And
 * the app's request for the posts of a profile says whether the profile is the
 * signed-in person's own. Where neither tells, a profile counts as the person's own.</p>
 */
public final class Own {

    /** Where the names of the signed-in accounts come from. */
    public interface Accounts {
        /** @throws Exception if they cannot be read */
        List<String> names() throws Exception;
    }

    private static final int MOST = 200;

    private static final Accounts ANDROIDS = new Accounts() {
        @Override
        public List<String> names() {
            return signedIn();
        }
    };

    private static volatile Context context;
    /** Tests put their own in. */
    static volatile Accounts accounts = ANDROIDS;
    /** The kinds of account that the app keeps with Android, once they were found. */
    private static volatile List<String> kinds;

    /** What the app's own requests said, by name in lower case: whether the profile is the person's own. */
    private static final Map<String, Boolean> SAID = Collections.synchronizedMap(
            new LinkedHashMap<String, Boolean>(16, 0.75f, false) {
                @Override
                protected boolean removeEldestEntry(Map.Entry<String, Boolean> eldest) {
                    return size() > MOST;
                }
            });

    private Own() {
    }

    public static void attach(Context app) {
        if (app == null) return;
        Context application = app.getApplicationContext();
        context = application != null ? application : app;
    }

    /** A request of the app said whose profile it asks about. */
    public static void said(String name, boolean own) {
        if (name == null) return;
        String key = name.toLowerCase(Locale.ROOT);
        // That a profile is the person's own is not forgotten for one request that says otherwise.
        if (!own && Boolean.TRUE.equals(SAID.get(key))) return;
        SAID.put(key, own);
    }

    /**
     * @return true if the profile is the person's own, or if that cannot be told
     */
    public static boolean is(String name) {
        if (name == null) return true;
        Boolean said = SAID.get(name.toLowerCase(Locale.ROOT));
        if (Boolean.TRUE.equals(said)) return true;
        try {
            for (String account : accounts.names()) {
                if (name.equalsIgnoreCase(account)) return true;
            }
            return false;
        } catch (Throwable t) {
            Log.w("accounts not read", t);
            // Only the app's own word is left. Without it, better not to ask the archive.
            return said == null;
        }
    }

    /** The accounts of the app that Android knows, read the way the app reads them. */
    private static List<String> signedIn() {
        Context app = context;
        if (app == null) throw new IllegalStateException("no context");
        AccountManager manager = AccountManager.get(app);
        List<String> types = kinds;
        if (types == null) {
            // Found by whose they are, not by a name written down here: the name is the
            // app's to choose, and a rebuilt app may come under another package name.
            String ours = app.getPackageName();
            types = new ArrayList<>();
            for (AuthenticatorDescription description : manager.getAuthenticatorTypes()) {
                if (description != null && description.type != null && ours.equals(description.packageName)) {
                    types.add(description.type);
                }
            }
            if (types.isEmpty()) throw new IllegalStateException("no kind of account");
            kinds = types;
        }
        List<String> names = new ArrayList<>();
        for (String type : types) {
            for (Account account : manager.getAccountsByType(type)) {
                if (account != null && account.name != null) names.add(account.name);
            }
        }
        return names;
    }

    /** For tests: forgets what was said, and reads the accounts from Android again. */
    static void reset() {
        SAID.clear();
        kinds = null;
        accounts = ANDROIDS;
    }
}
