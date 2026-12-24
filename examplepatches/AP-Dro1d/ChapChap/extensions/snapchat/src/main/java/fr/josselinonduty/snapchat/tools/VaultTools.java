package fr.josselinonduty.snapchat.tools;

import android.content.Context;
import android.net.Uri;

import org.json.JSONArray;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import fr.josselinonduty.snapchat.Prefs;

/**
 * BC47 media favourites and CC06 SnapVault duplicate review helpers.
 * Favourite entries are separate local URI keys; removing one never touches the saved media,
 * and duplicate removal is only offered while at least one identical copy remains.
 */
public final class VaultTools {
    private VaultTools() {}

    public static final class HashItem {
        public String key = "";
        public String name = "";
        public String detail = "";
        public long size;
        public String hash = "";
    }

    public static synchronized Set<String> favourites() {
        Set<String> out = new LinkedHashSet<>();
        try {
            String raw = Prefs.getString(Prefs.BC_MEDIA_FAVOURITES, "[]");
            if (raw == null || raw.trim().isEmpty()) return out;
            JSONArray arr = new JSONArray(raw);
            for (int i = 0; i < arr.length(); i++) {
                String k = arr.optString(i, "");
                if (k != null && !k.isEmpty()) out.add(k);
            }
        } catch (Throwable ignored) {
        }
        return out;
    }

    public static synchronized void saveFavourites(Collection<String> keys) {
        try {
            JSONArray arr = new JSONArray();
            if (keys != null) {
                for (String k : keys) if (k != null && !k.isEmpty()) arr.put(k);
            }
            Prefs.setString(Prefs.BC_MEDIA_FAVOURITES, arr.toString());
        } catch (Throwable ignored) {
        }
    }

    public static synchronized boolean isFavourite(String key) {
        return key != null && !key.isEmpty() && favourites().contains(key);
    }

    public static synchronized boolean setFavourite(String key, boolean favourite) {
        if (key == null || key.isEmpty()) return false;
        Set<String> set = favourites();
        boolean changed = favourite ? set.add(key) : set.remove(key);
        if (changed) saveFavourites(set);
        return favourite == set.contains(key);
    }

    public static synchronized boolean toggleFavourite(String key) {
        if (key == null || key.isEmpty()) return false;
        boolean next = !favourites().contains(key);
        setFavourite(key, next);
        return next;
    }

    /** Drops favourite keys that no longer resolve to a saved item (unavailable content). */
    public static synchronized int pruneFavourites(Collection<String> availableKeys) {
        Set<String> avail = availableKeys == null ? Collections.<String>emptySet() : new LinkedHashSet<>(availableKeys);
        Set<String> set = favourites();
        int before = set.size();
        set.retainAll(avail);
        if (set.size() != before) saveFavourites(set);
        return before - set.size();
    }

    public static String sha256Hex(byte[] data) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] digest = md.digest(data == null ? new byte[0] : data);
            StringBuilder sb = new StringBuilder(digest.length * 2);
            for (byte b : digest) sb.append(String.format(Locale.US, "%02x", b & 0xff));
            return sb.toString();
        } catch (Throwable ignored) {
            return "";
        }
    }

    /** Reads the content URI once and returns its SHA-256 hex string, or empty string on failure. */
    public static String hashUri(Context c, Uri uri) {
        if (c == null || uri == null) return "";
        try (InputStream in = c.getContentResolver().openInputStream(uri)) {
            if (in == null) return "";
            ByteArrayOutputStream bos = new ByteArrayOutputStream();
            byte[] buf = new byte[16384];
            int n;
            while ((n = in.read(buf)) > 0) bos.write(buf, 0, n);
            return sha256Hex(bos.toByteArray());
        } catch (Throwable ignored) {
            return "";
        }
    }

    /** Groups exact duplicate hashes; entries with no hash or a single copy are omitted. */
    public static List<List<HashItem>> duplicateGroups(Collection<HashItem> items) {
        List<List<HashItem>> out = new ArrayList<>();
        if (items == null) return out;
        Map<String, List<HashItem>> byHash = new LinkedHashMap<>();
        for (HashItem item : items) {
            if (item == null || item.hash == null || item.hash.isEmpty()) continue;
            List<HashItem> bucket = byHash.get(item.hash);
            if (bucket == null) {
                bucket = new ArrayList<>();
                byHash.put(item.hash, bucket);
            }
            bucket.add(item);
        }
        for (List<HashItem> bucket : byHash.values()) {
            if (bucket.size() >= 2) out.add(bucket);
        }
        return out;
    }

    /** BC43: media viewer overflow actions follow the selected item type. */
    public static String[] viewerActions(boolean image) {
        return image ? new String[]{"Details", "Edit copy", "Share"} : new String[]{"Details", "Share"};
    }

    /** A copy can only be removed when at least one other identical copy remains in the group. */
    public static boolean canRemoveCopy(int groupSize) {
        return groupSize > 1;
    }

    private static boolean containsBytes(byte[] a, byte[] b) {
        if (a == null || b == null || a.length != b.length) return false;
        for (int i = 0; i < a.length; i++) if (a[i] != b[i]) return false;
        return true;
    }

    public static String runSelfTest(Context c) {
        int pass = 0, fail = 0;
        StringBuilder sb = new StringBuilder();
        String oldFavs = Prefs.getString(Prefs.BC_MEDIA_FAVOURITES, null);
        File tmp = null;
        String testKey = "selftest://vault/" + System.currentTimeMillis();
        try {
            // BC47: toggling a favourite persists and removing it leaves the source file untouched.
            tmp = new File(c.getCacheDir(), "bc47_selftest_" + System.currentTimeMillis() + ".bin");
            byte[] payload = "original-vault-bytes".getBytes(StandardCharsets.UTF_8);
            try (FileOutputStream fos = new FileOutputStream(tmp)) { fos.write(payload); }
            setFavourite(testKey, false);
            boolean on = setFavourite(testKey, true);
            boolean stored = isFavourite(testKey) && favourites().contains(testKey);
            boolean off = setFavourite(testKey, false) && !isFavourite(testKey);
            byte[] after;
            try (InputStream in = new java.io.FileInputStream(tmp)) {
                ByteArrayOutputStream bos = new ByteArrayOutputStream();
                byte[] buf = new byte[64]; int n;
                while ((n = in.read(buf)) > 0) bos.write(buf, 0, n);
                after = bos.toByteArray();
            }
            boolean untouched = tmp.exists() && containsBytes(payload, after);
            boolean favOk = on && stored && off && untouched;
            sb.append((favOk ? "PASS " : "FAIL ") + "media_favourite_store_keeps_original\n");
            if (favOk) pass++; else fail++;

            // SHA-256 known vector + duplicate grouping (exact hash only, uniques omitted).
            String abc = sha256Hex("abc".getBytes(StandardCharsets.UTF_8));
            boolean shaOk = "ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad".equals(abc);
            List<HashItem> sample = new ArrayList<>();
            sample.add(item("a1", "dup one", 100, "h1"));
            sample.add(item("a2", "dup two", 100, "h1"));
            sample.add(item("b1", "trio one", 200, "h2"));
            sample.add(item("b2", "trio two", 200, "h2"));
            sample.add(item("b3", "trio three", 200, "h2"));
            sample.add(item("c1", "unique", 100, "h3"));
            sample.add(item("bad", "unreadable", 100, ""));
            List<List<HashItem>> groups = duplicateGroups(sample);
            boolean groupOk = shaOk && groups.size() == 2
                    && groups.get(0).size() == 2 && groups.get(1).size() == 3;
            sb.append((groupOk ? "PASS " : "FAIL ") + "duplicate_exact_hash_grouping\n");
            if (groupOk) pass++; else fail++;

            // CC06 keep-one guard: remove allowed only while another copy remains.
            boolean guardOk = canRemoveCopy(2) && canRemoveCopy(3) && !canRemoveCopy(1) && !canRemoveCopy(0);
            sb.append((guardOk ? "PASS " : "FAIL ") + "duplicate_keep_one_copy_guard\n");
            if (guardOk) pass++; else fail++;

            // Unavailable favourites prune: missing keys are dropped, present ones stay.
            setFavourite("k:keep", true);
            setFavourite("k:gone", true);
            Set<String> avail = new LinkedHashSet<>();
            avail.add("k:keep");
            int pruned = pruneFavourites(avail);
            boolean pruneOk = pruned >= 1 && isFavourite("k:keep") && !isFavourite("k:gone");
            sb.append((pruneOk ? "PASS " : "FAIL ") + "unavailable_favourite_pruned\n");
            if (pruneOk) pass++; else fail++;
            String[] imgActions = viewerActions(true);
            String[] otherActions = viewerActions(false);
            boolean actionsOk = imgActions.length == 3 && "Details".equals(imgActions[0]) && "Edit copy".equals(imgActions[1])
                    && "Share".equals(imgActions[2]) && otherActions.length == 2 && "Details".equals(otherActions[0])
                    && "Share".equals(otherActions[1]);
            sb.append((actionsOk ? "PASS " : "FAIL ") + "viewer_overflow_actions_follow_type\n");
            if (actionsOk) pass++; else fail++;
        } catch (Throwable e) {
            sb.append("FAIL vault_selftest_exception_" + e.getClass().getSimpleName() + "\n");
            fail++;
        } finally {
            try { if (tmp != null) tmp.delete(); } catch (Throwable ignored) {}
            try {
                if (oldFavs == null) Prefs.remove(Prefs.BC_MEDIA_FAVOURITES);
                else Prefs.setString(Prefs.BC_MEDIA_FAVOURITES, oldFavs);
            } catch (Throwable ignored) {}
        }
        return "SUMMARY passed=" + pass + " failed=" + fail + " total=" + (pass + fail) + "\n" + sb;
    }

    private static HashItem item(String key, String name, long size, String hash) {
        HashItem h = new HashItem();
        h.key = key;
        h.name = name;
        h.size = size;
        h.hash = hash;
        return h;
    }
}
