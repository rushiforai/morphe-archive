package app.larptok.extension.badge;

import android.content.Context;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import app.larptok.extension.LarptokApp;
import app.larptok.extension.LarptokLog;
import app.larptok.extension.OwnUser;

/**
 * Accounts shown as verified on this phone: your own (Hub switch "Verified-Haken") and every
 * account added from its profile's share sheet. Kept in files/larptok/verified.json.
 *
 * {@link #isLarpVerified} runs for every name TikTok draws, so it reads an immutable map and a
 * cached own uid; nothing is parsed or locked on that path.
 */
public final class VerifiedAccounts {
    private static final String FILE = "verified.json";
    /** How long the signed-in uid is reused before asking TikTok's account service again. */
    private static final long OWN_UID_TTL = 3000;

    /** One larp-verified account, with what the Hub list shows. */
    public static final class Account {
        public final String uid;
        public final String uniqueId;
        public final String nickname;
        public final long added;

        Account(String uid, String uniqueId, String nickname, long added) {
            this.uid = uid;
            this.uniqueId = uniqueId;
            this.nickname = nickname;
            this.added = added;
        }
    }

    private static volatile Map<String, Account> accounts;
    private static volatile String ownUid;
    private static volatile long ownUidAt;

    private VerifiedAccounts() {
    }

    /** Whether TikTok should draw [uid] as verified. */
    public static boolean isLarpVerified(String uid) {
        if (uid == null || uid.isEmpty()) return false;
        Map<String, Account> map = accounts;
        if (map == null) map = load();
        if (map.containsKey(uid)) return true;
        return uid.equals(ownUid()) && FakeVerifiedBadge.enabled();
    }

    public static boolean contains(String uid) {
        Map<String, Account> map = accounts;
        if (map == null) map = load();
        return uid != null && map.containsKey(uid);
    }

    /** Newest first. */
    public static List<Account> all() {
        Map<String, Account> map = accounts;
        if (map == null) map = load();
        List<Account> list = new ArrayList<Account>(map.values());
        Collections.sort(list, new Comparator<Account>() {
            @Override
            public int compare(Account a, Account b) {
                return Long.compare(b.added, a.added);
            }
        });
        return list;
    }

    public static synchronized void add(String uid, String uniqueId, String nickname) {
        if (uid == null || uid.isEmpty()) return;
        Map<String, Account> next = new HashMap<String, Account>(current());
        next.put(uid, new Account(uid, uniqueId, nickname, System.currentTimeMillis()));
        accounts = Collections.unmodifiableMap(next);
        write();
    }

    public static synchronized void remove(String uid) {
        Map<String, Account> next = new HashMap<String, Account>(current());
        if (next.remove(uid) == null) return;
        accounts = Collections.unmodifiableMap(next);
        write();
    }

    private static String ownUid() {
        long now = android.os.SystemClock.uptimeMillis();
        if (now - ownUidAt > OWN_UID_TTL) {
            ownUid = OwnUser.id();
            ownUidAt = now;
        }
        return ownUid;
    }

    private static Map<String, Account> current() {
        Map<String, Account> map = accounts;
        return map != null ? map : load();
    }

    private static synchronized Map<String, Account> load() {
        if (accounts != null) return accounts;
        File file = file();
        if (file == null) return Collections.emptyMap(); // No context yet; ask again later.
        Map<String, Account> map = new HashMap<String, Account>();
        if (file.exists()) {
            try {
                JSONArray list = new JSONObject(read(file)).optJSONArray("accounts");
                if (list != null) {
                    for (int i = 0; i < list.length(); i++) {
                        JSONObject item = list.getJSONObject(i);
                        String uid = item.optString("uid");
                        if (uid.isEmpty()) continue;
                        map.put(uid, new Account(uid, opt(item, "uniqueId"), opt(item, "nickname"), item.optLong("added")));
                    }
                }
            } catch (Throwable t) {
                LarptokLog.e("Could not read " + FILE, t);
            }
        }
        accounts = Collections.unmodifiableMap(map);
        return accounts;
    }

    private static String opt(JSONObject json, String key) {
        return json.has(key) ? json.optString(key) : null;
    }

    private static void write() {
        File file = file();
        if (file == null) return;
        try {
            JSONArray list = new JSONArray();
            for (Account account : current().values()) {
                JSONObject item = new JSONObject();
                item.put("uid", account.uid);
                if (account.uniqueId != null) item.put("uniqueId", account.uniqueId);
                if (account.nickname != null) item.put("nickname", account.nickname);
                item.put("added", account.added);
                list.put(item);
            }
            JSONObject json = new JSONObject();
            json.put("accounts", list);
            File temp = new File(file.getPath() + ".tmp");
            FileOutputStream out = new FileOutputStream(temp);
            try {
                out.write(json.toString().getBytes("UTF-8"));
                out.getFD().sync();
            } finally {
                out.close();
            }
            if (!temp.renameTo(file)) throw new IllegalStateException("rename failed");
        } catch (Throwable t) {
            LarptokLog.e("Could not write " + FILE, t);
        }
    }

    private static File file() {
        Context context = LarptokApp.context();
        if (context == null) return null;
        File dir = new File(context.getFilesDir(), "larptok");
        if (!dir.isDirectory() && !dir.mkdirs()) return null;
        return new File(dir, FILE);
    }

    private static String read(File file) throws Exception {
        InputStream in = new FileInputStream(file);
        try {
            ByteArrayOutputStream bytes = new ByteArrayOutputStream();
            byte[] buffer = new byte[4096];
            int n;
            while ((n = in.read(buffer)) > 0) bytes.write(buffer, 0, n);
            return bytes.toString("UTF-8");
        } finally {
            in.close();
        }
    }
}
