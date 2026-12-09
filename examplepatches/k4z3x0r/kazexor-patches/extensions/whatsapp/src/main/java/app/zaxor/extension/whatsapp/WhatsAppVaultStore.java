// extensions/whatsapp/src/main/java/app/zaxor/extension/whatsapp/WhatsAppVaultStore.java
// Java / Android API 26+ / Offline Private Contact Notes & Quick Reply Templates Vault (100% local)

package app.zaxor.extension.whatsapp;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@SuppressWarnings("unused")
public final class WhatsAppVaultStore {

    public static final int MAX_NOTES = 50;
    public static final int MAX_REPLIES = 30;
    private static final String PREFS_VAULT = "zaxor_whatsapp_vault";
    private static final String KEY_NOTES = "contact_notes_json";
    private static final String KEY_REPLIES = "quick_replies_json";

    private static volatile SharedPreferences prefs;

    public static final class ContactNote {
        public final String id;
        public final String contact;
        public final String body;

        public ContactNote(String id, String contact, String body) {
            this.id = id;
            this.contact = contact;
            this.body = body;
        }
    }

    private WhatsAppVaultStore() {
    }

    public static void init(Context context) {
        if (context == null) return;
        Context app = context.getApplicationContext();
        Context target = app != null ? app : context;
        if (prefs == null) {
            synchronized (WhatsAppVaultStore.class) {
                if (prefs == null) prefs = target.getSharedPreferences(PREFS_VAULT, Context.MODE_PRIVATE);
            }
        }
    }

    static void initForTests(SharedPreferences testPrefs) {
        prefs = testPrefs;
    }

    public static List<ContactNote> getNotes() {
        List<ContactNote> out = new ArrayList<>();
        SharedPreferences p = prefs;
        if (p == null) return out;
        try {
            JSONArray arr = new JSONArray(p.getString(KEY_NOTES, "[]"));
            for (int i = 0; i < arr.length() && out.size() < MAX_NOTES; i++) {
                JSONObject o = arr.optJSONObject(i);
                if (o == null) continue;
                String c = o.optString("contact", "");
                if (!c.isEmpty()) {
                    out.add(new ContactNote(o.optString("id", String.valueOf(i)), c, o.optString("body", "")));
                }
            }
        } catch (Throwable ignored) {
        }
        return out;
    }

    public static boolean addNote(String contact, String body) {
        SharedPreferences p = prefs;
        if (p == null || contact == null) return false;
        String c = contact.trim();
        if (c.isEmpty()) return false;
        String b = body != null ? body.trim() : "";
        List<ContactNote> cur = getNotes();
        if (cur.size() >= MAX_NOTES) return false;
        cur.add(0, new ContactNote(String.valueOf(System.currentTimeMillis()), c, b));
        return saveNotes(cur);
    }

    public static boolean deleteNote(String id) {
        if (id == null || prefs == null) return false;
        List<ContactNote> cur = getNotes();
        boolean changed = false;
        for (int i = cur.size() - 1; i >= 0; i--) {
            if (id.equals(cur.get(i).id)) {
                cur.remove(i);
                changed = true;
            }
        }
        return changed && saveNotes(cur);
    }

    private static boolean saveNotes(List<ContactNote> list) {
        SharedPreferences p = prefs;
        if (p == null) return false;
        try {
            JSONArray arr = new JSONArray();
            for (ContactNote n : list) {
                JSONObject o = new JSONObject();
                o.put("id", n.id);
                o.put("contact", n.contact);
                o.put("body", n.body);
                arr.put(o);
            }
            return p.edit().putString(KEY_NOTES, arr.toString()).commit();
        } catch (Throwable e) {
            return false;
        }
    }

    public static List<String> getBuiltInReplies(boolean vi) {
        return vi
                ? Arrays.asList("Đang bận chút, lát mình nhắn lại nhé!", "Ok đã nhận, cảm ơn bạn!", "Đang trên đường tới đây!")
                : Arrays.asList("Busy right now, I'll reply shortly!", "Got it, thank you!", "On my way!");
    }

    public static List<String> getCustomReplies() {
        List<String> out = new ArrayList<>();
        SharedPreferences p = prefs;
        if (p == null) return out;
        try {
            JSONArray arr = new JSONArray(p.getString(KEY_REPLIES, "[]"));
            for (int i = 0; i < arr.length() && out.size() < MAX_REPLIES; i++) {
                String s = arr.optString(i, "").trim();
                if (!s.isEmpty()) out.add(s);
            }
        } catch (Throwable ignored) {
        }
        return out;
    }

    public static boolean addCustomReply(String text) {
        SharedPreferences p = prefs;
        if (p == null || text == null) return false;
        String t = text.trim();
        if (t.isEmpty()) return false;
        List<String> cur = getCustomReplies();
        if (cur.size() >= MAX_REPLIES) return false;
        cur.add(0, t);
        JSONArray arr = new JSONArray();
        for (String s : cur) arr.put(s);
        return p.edit().putString(KEY_REPLIES, arr.toString()).commit();
    }

    public static boolean removeCustomReply(int idx) {
        SharedPreferences p = prefs;
        if (p == null) return false;
        List<String> cur = getCustomReplies();
        if (idx < 0 || idx >= cur.size()) return false;
        cur.remove(idx);
        JSONArray arr = new JSONArray();
        for (String s : cur) arr.put(s);
        return p.edit().putString(KEY_REPLIES, arr.toString()).commit();
    }
}
