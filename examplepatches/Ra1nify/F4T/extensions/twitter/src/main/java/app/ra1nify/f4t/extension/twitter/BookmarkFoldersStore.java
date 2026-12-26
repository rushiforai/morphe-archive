package app.ra1nify.f4t.extension.twitter;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * Local SharedPreferences-backed store for bookmark folders.
 *
 * Persists a JSON array of objects shaped as:
 * {@code {"id": "...", "name": "...", "tweetIds": [123, 456]}}
 */
final class BookmarkFoldersStore {

    private static final String PREFS_NAME = "f4t_harpy_bookmark_folders";
    private static final String KEY_FOLDERS = "folders_json";
    private static final String KEY_LEGACY_MIGRATED = "legacy_migrated_v1";
    private static final Object LOCK = new Object();

    static final class Folder {
        public final String id;
        public String name;
        public final Set<Long> tweetIds;

        Folder(String id, String name, Set<Long> tweetIds) {
            this.id = id != null ? id : "";
            this.name = name != null ? name : "";
            this.tweetIds = new LinkedHashSet<>();
            if (tweetIds != null) {
                this.tweetIds.addAll(tweetIds);
            }
        }
    }

    private BookmarkFoldersStore() {
    }

    static List<Folder> list(Context ctx) {
        synchronized (LOCK) {
            return readLocked(ctx);
        }
    }

    static Folder create(Context ctx, String name) {
        if (ctx == null || name == null) return null;
        String trimmed = name.trim();
        if (trimmed.isEmpty()) return null;
        synchronized (LOCK) {
            List<Folder> folders = readLocked(ctx);
            Folder created = new Folder(UUID.randomUUID().toString(), trimmed, null);
            folders.add(created);
            writeLocked(ctx, folders);
            return created;
        }
    }

    static boolean rename(Context ctx, String folderId, String newName) {
        if (ctx == null || folderId == null || folderId.isEmpty() || newName == null) {
            return false;
        }
        String trimmed = newName.trim();
        if (trimmed.isEmpty()) return false;
        synchronized (LOCK) {
            List<Folder> folders = readLocked(ctx);
            for (Folder folder : folders) {
                if (folderId.equals(folder.id)) {
                    folder.name = trimmed;
                    writeLocked(ctx, folders);
                    return true;
                }
            }
            return false;
        }
    }

    static boolean delete(Context ctx, String folderId) {
        if (ctx == null || folderId == null || folderId.isEmpty()) return false;
        synchronized (LOCK) {
            List<Folder> folders = readLocked(ctx);
            for (int i = 0; i < folders.size(); i++) {
                if (folderId.equals(folders.get(i).id)) {
                    folders.remove(i);
                    writeLocked(ctx, folders);
                    return true;
                }
            }
            return false;
        }
    }

    static boolean toggleTweet(Context ctx, String folderId, long tweetId) {
        if (ctx == null || folderId == null || folderId.isEmpty() || tweetId <= 0L) {
            return false;
        }
        synchronized (LOCK) {
            List<Folder> folders = readLocked(ctx);
            for (Folder folder : folders) {
                if (folderId.equals(folder.id)) {
                    boolean added;
                    if (folder.tweetIds.contains(tweetId)) {
                        folder.tweetIds.remove(tweetId);
                        added = false;
                    } else {
                        folder.tweetIds.add(tweetId);
                        added = true;
                    }
                    writeLocked(ctx, folders);
                    return added;
                }
            }
            return false;
        }
    }

    static void clearFolder(Context ctx, String folderId) {
        if (ctx == null || folderId == null || folderId.isEmpty()) return;
        synchronized (LOCK) {
            List<Folder> folders = readLocked(ctx);
            for (Folder folder : folders) {
                if (folderId.equals(folder.id)) {
                    folder.tweetIds.clear();
                    writeLocked(ctx, folders);
                    return;
                }
            }
        }
    }

    static void clearAll(Context ctx) {
        if (ctx == null) return;
        synchronized (LOCK) {
            prefs(ctx).edit().remove(scopedKey(ctx)).apply();
        }
    }

    static boolean contains(Context ctx, String folderId, long tweetId) {
        if (ctx == null || folderId == null || folderId.isEmpty() || tweetId <= 0L) {
            return false;
        }
        synchronized (LOCK) {
            List<Folder> folders = readLocked(ctx);
            for (Folder folder : folders) {
                if (folderId.equals(folder.id)) {
                    return folder.tweetIds.contains(tweetId);
                }
            }
            return false;
        }
    }

    static List<String> foldersForTweet(Context ctx, long tweetId) {
        List<String> names = new ArrayList<>();
        if (ctx == null || tweetId <= 0L) return names;
        synchronized (LOCK) {
            List<Folder> folders = readLocked(ctx);
            for (Folder folder : folders) {
                if (folder.tweetIds.contains(tweetId)) {
                    names.add(folder.name);
                }
            }
        }
        return names;
    }

    private static SharedPreferences prefs(Context ctx) {
        Context app = ctx.getApplicationContext();
        return (app != null ? app : ctx).getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    private static String scopedKey(Context ctx) {
        return KEY_FOLDERS + "_" + HarpyAccount.activeScopeKey(ctx);
    }

    private static String readRawJson(Context ctx) {
        SharedPreferences p = prefs(ctx);
        String scope = HarpyAccount.activeScopeKey(ctx);
        String key = KEY_FOLDERS + "_" + scope;
        if (p.contains(key)) {
            return p.getString(key, "[]");
        }
        if (!"u_0".equals(scope)
                && !p.getBoolean(KEY_LEGACY_MIGRATED, false)
                && p.contains(KEY_FOLDERS)) {
            String legacy = p.getString(KEY_FOLDERS, "[]");
            p.edit()
                    .putString(key, legacy != null ? legacy : "[]")
                    .putBoolean(KEY_LEGACY_MIGRATED, true)
                    .apply();
            return legacy != null ? legacy : "[]";
        }
        return "[]";
    }

    private static List<Folder> readLocked(Context ctx) {
        List<Folder> result = new ArrayList<>();
        if (ctx == null) return result;
        try {
            String raw = readRawJson(ctx);
            if (raw == null || raw.isEmpty()) return result;
            JSONArray array = new JSONArray(raw);
            for (int i = 0; i < array.length(); i++) {
                JSONObject obj = array.optJSONObject(i);
                if (obj == null) continue;
                String id = obj.optString("id", "").trim();
                String name = obj.optString("name", "").trim();
                if (id.isEmpty() || name.isEmpty()) continue;
                Set<Long> ids = new LinkedHashSet<>();
                JSONArray idArr = obj.optJSONArray("tweetIds");
                if (idArr != null) {
                    for (int j = 0; j < idArr.length(); j++) {
                        long tid = idArr.optLong(j, -1L);
                        if (tid > 0L) ids.add(tid);
                    }
                }
                result.add(new Folder(id, name, ids));
            }
        } catch (Throwable ignored) {
        }
        return result;
    }

    private static void writeLocked(Context ctx, List<Folder> folders) {
        if (ctx == null) return;
        try {
            JSONArray array = new JSONArray();
            if (folders != null) {
                for (Folder folder : folders) {
                    if (folder == null || folder.id.isEmpty() || folder.name.isEmpty()) continue;
                    JSONObject obj = new JSONObject();
                    obj.put("id", folder.id);
                    obj.put("name", folder.name);
                    JSONArray idArr = new JSONArray();
                    for (Long tid : folder.tweetIds) {
                        if (tid != null && tid.longValue() > 0L) {
                            idArr.put(tid.longValue());
                        }
                    }
                    obj.put("tweetIds", idArr);
                    array.put(obj);
                }
            }
            prefs(ctx).edit()
                    .putString(scopedKey(ctx), array.toString())
                    .putBoolean(KEY_LEGACY_MIGRATED, true)
                    .apply();
        } catch (Throwable ignored) {
        }
    }
}
