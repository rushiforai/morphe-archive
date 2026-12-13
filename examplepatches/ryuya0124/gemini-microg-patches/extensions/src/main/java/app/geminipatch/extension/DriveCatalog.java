package app.geminipatch.extension;

import android.content.Intent;
import android.net.Uri;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/** Drive v3 metadata only. Neither file bytes nor local file paths are used. */
final class DriveCatalog {
    private static final String PREFIX = "com.google.android.apps.docs.";
    static final String DIRECTORY = "application/vnd.google-apps.folder";
    static final String LINK = "application/vnd.google-apps.shortcut";
    private static final String FIELDS = "id,name,mimeType,resourceKey,webViewLink,ownedByMe,modifiedTime,size,shortcutDetails";
    private static final String ENDPOINT = "https://www.googleapis.com/drive/v3/files";
    final boolean multiple, mine, allowFolders, allowFiles;
    final String[] types;

    DriveCatalog(Intent input) {
        multiple = input.getBooleanExtra(PREFIX + "IsMultiselectEnabled", false);
        mine = input.getBooleanExtra(PREFIX + "SelectOwnedFilesOnly", false);
        String mode = input.getStringExtra(PREFIX + "SelectMode");
        allowFolders = "SELECT_FOLDERS".equals(mode) || "SELECT_FILES_AND_FOLDERS".equals(mode);
        allowFiles = !"SELECT_FOLDERS".equals(mode);
        types = input.getStringArrayExtra(PREFIX + "AllowedMimeTypes");
    }

    static class Item {
        final String id, title, type, key, url, modified;
        final boolean owned;
        final long size;
        final String target, targetKey;

        Item(JSONObject file) throws JSONException {
            id = file.getString("id");
            title = file.getString("name");
            type = file.getString("mimeType");
            key = file.optString("resourceKey");
            modified = file.optString("modifiedTime");
            size = file.optLong("size", -1);
            owned = file.optBoolean("ownedByMe", false);
            JSONObject link = file.optJSONObject("shortcutDetails");
            target = link == null ? "" : link.optString("targetId");
            targetKey = link == null ? "" : link.optString("targetResourceKey");
            String fallback = "https://drive.google.com/open?id=" + Uri.encode(id);
            url = file.optString("webViewLink", fallback);
        }

        boolean directory() { return DIRECTORY.equals(type); }
    }

    boolean accepts(Item file) {
        if ((mine && !file.owned) || LINK.equals(file.type)) return false;
        if (file.directory()) return allowFolders;
        if (!allowFiles) return false;
        if (types == null || types.length == 0) return true;
        for (String allowed : types) {
            if (allowed == null) continue;
            if ("*/*".equals(allowed) || allowed.equalsIgnoreCase(file.type)) return true;
            if (allowed.endsWith("/*") && file.type.regionMatches(true, 0, allowed, 0, allowed.length() - 1))
                return true;
        }
        return false;
    }

    static final class Page {
        final List<Item> items = new ArrayList<>();
        String more;
    }

    private static String literal(String value) {
        return "'" + value.replace("\\", "\\\\").replace("'", "\\'") + "'";
    }

    static String query(int section, String folder, String search) {
        String where = "trashed = false";
        if (!folder.isEmpty()) where += " and " + literal(folder) + " in parents";
        else if (section == 1) where += " and 'root' in parents";
        else if (section == 2) where += " and sharedWithMe = true";
        else if (section == 3) where += " and starred = true";
        if (!search.isEmpty()) where += " and name contains " + literal(search);
        return where;
    }

    static Page list(String token, int section, String folder, String search, String continuation)
            throws IOException, JSONException {
        Uri.Builder uri = Uri.parse(ENDPOINT).buildUpon()
                .appendQueryParameter("q", query(section, folder, search))
                .appendQueryParameter("spaces", "drive")
                .appendQueryParameter("orderBy", section == 0 && folder.isEmpty() ? "recency desc" : "name_natural")
                .appendQueryParameter("fields", "nextPageToken,files(" + FIELDS + ")")
                .appendQueryParameter("pageSize", "60")
                .appendQueryParameter("supportsAllDrives", "true")
                .appendQueryParameter("includeItemsFromAllDrives", "true");
        if (continuation != null) uri.appendQueryParameter("pageToken", continuation);
        JSONObject data = read(uri.build(), token, null);
        Page page = new Page();
        JSONArray rows = data.optJSONArray("files");
        if (rows != null) for (int i = 0; i < rows.length(); i++) page.items.add(new Item(rows.getJSONObject(i)));
        page.more = data.optString("nextPageToken", null);
        return page;
    }

    static Item follow(String token, Item shortcut) throws IOException, JSONException {
        if (!shortcut.target.matches("[A-Za-z0-9_-]+")) throw new IOException();
        Uri uri = Uri.parse(ENDPOINT).buildUpon().appendPath(shortcut.target)
                .appendQueryParameter("fields", FIELDS).appendQueryParameter("supportsAllDrives", "true").build();
        String header = shortcut.targetKey.matches("[A-Za-z0-9_-]+") ? shortcut.target + "/" + shortcut.targetKey : null;
        return new Item(read(uri, token, header));
    }

    private static JSONObject read(Uri uri, String token, String key) throws IOException, JSONException {
        HttpURLConnection http = (HttpURLConnection) new URL(uri.toString()).openConnection();
        try {
            http.setInstanceFollowRedirects(false);
            http.setUseCaches(false);
            http.setConnectTimeout(8000);
            http.setReadTimeout(15000);
            http.setRequestProperty("Authorization", "Bearer " + token);
            if (key != null) http.setRequestProperty("X-Goog-Drive-Resource-Keys", key);
            int status = http.getResponseCode();
            if (status != HttpURLConnection.HTTP_OK) throw new DriveAccess.HttpError(status);
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(http.getInputStream(), "UTF-8"))) {
                StringBuilder body = new StringBuilder();
                char[] chunk = new char[8192];
                int count;
                while ((count = reader.read(chunk)) != -1) {
                    if (body.length() + count > 2097152) throw new IOException();
                    body.append(chunk, 0, count);
                }
                return new JSONObject(body.toString());
            }
        } finally { http.disconnect(); }
    }

    Intent result(Collection<Item> input) {
        if (input.isEmpty() || (!multiple && input.size() != 1)) throw new IllegalArgumentException();
        Intent output = new Intent();
        String[] names = {"ResourceId", "Title", "MimeType", "Url", "ResourceKey"};
        ArrayList<ArrayList<String>> columns = new ArrayList<>();
        for (String name : names) columns.add(new ArrayList<String>());
        boolean[] owners = new boolean[input.size()];
        int index = 0;
        for (Item file : input) {
            if (!accepts(file)) throw new IllegalArgumentException();
            columns.get(0).add(file.id);
            columns.get(1).add(file.title);
            columns.get(2).add(file.type);
            columns.get(3).add(file.url);
            columns.get(4).add(file.key);
            owners[index++] = file.owned;
        }
        for (int i = 0; i < names.length; i++) {
            String first = columns.get(i).get(0);
            if (!first.isEmpty()) output.putExtra(PREFIX + names[i], first);
            if (multiple) output.putStringArrayListExtra(PREFIX + names[i] + "List", columns.get(i));
        }
        output.putExtra(PREFIX + "IsOwnedByMe", owners[0]);
        if (multiple) output.putExtra(PREFIX + "IsOwnedByMeList", owners);
        return output;
    }
}
