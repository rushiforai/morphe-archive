package app.morphe.extension.chmate;

import android.content.Context;
import android.util.AtomicFile;
import io.realm.DynamicRealmObject;
import org.json.JSONArray;
import org.json.JSONObject;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import org.xmlpull.v1.XmlPullParser;
import java.nio.charset.StandardCharsets;
import java.util.*;

/** Storm records whose destination is separate from ChMate's thread database. */
final class StormSavedData {
    private static final int LIMIT = 10000;
    private final Map<UUID, Folder> folders = new LinkedHashMap<>();
    private final List<SavedResponse> responses = new ArrayList<>();
    private final List<KeywordGroup> keywordGroups = new ArrayList<>();
    private final List<JSONObject> threadGroups = new ArrayList<>();
    private final Map<String, String> searches = new LinkedHashMap<>();

    private static final class KeywordGroup {
        final UUID id;
        final String name, keyword;
        final int flags;
        KeywordGroup(UUID id,String name,String keyword,int flags){
            this.id=id;this.name=name;this.keyword=keyword;this.flags=flags;
        }
    }
    private long bodyCharacters;

    private static final class Folder {
        final UUID parent;
        final String name;
        final long created;
        final long order;
        final Integer color;
        final Long pinned;
        Folder(UUID parent, String name, long created, long order, Integer color, Long pinned) {
            this.parent = parent; this.name = name; this.created = created;
            this.order = order; this.color = color; this.pinned = pinned;
        }
    }

    private static final class SavedResponse {
        final UUID folder;
        final ResponseArchiveEntry entry;
        final long saved;
        final JSONObject details;
        SavedResponse(UUID folder, ResponseArchiveEntry entry, long saved, JSONObject details) {
            this.folder = folder; this.entry = entry; this.saved = saved; this.details = details;
        }
    }

    void addFolder(DynamicRealmObject row) throws IOException {
        if (folders.size() >= LIMIT) throw new IOException("保存レスのフォルダが多すぎます");
        UUID id = row.getUUID("id");
        String name = text(row, "name").trim();
        if (!name.isEmpty()) folders.put(id, new Folder(row.getUUID("parentId"), name,
                row.getLong("createdAt"), row.getLong("order"),
                row.isNull("color") ? null : row.getInt("color"),
                row.isNull("pinnedAt") ? null : row.getLong("pinnedAt")));
    }

    boolean addResponse(DynamicRealmObject row, String url) throws Exception {
        if (responses.size() >= LIMIT) throw new IOException("保存レスが多すぎます");
        long number = row.getLong("number");
        String body = text(row, "message");
        if (number < 1 || number > 1000000 || body.length() > 1000000) return false;
        bodyCharacters += body.length();
        if (bodyCharacters > 32L * 1024 * 1024) throw new IOException("保存レスの本文が大きすぎます");
        String name = text(row, "name");
        String trip = text(row, "trip"), slip = text(row, "slip"), id = text(row, "writerId");
        if (!trip.isEmpty() && !name.contains(trip)) name += " " + trip;
        if (!slip.isEmpty() && !name.contains(slip)) name += " " + slip;
        String date = text(row, "datetime");
        if (!id.isEmpty() && !date.contains(id)) date += " ID:" + id;
        String title = text(row, "threadTitle");
        ResponseArchiveEntry entry = new ResponseArchiveEntry(url + number, title.isEmpty() ? url : title,
                (int) number, name, date, body, text(row, "email"));
        JSONObject details = new JSONObject();
        for (String key : Arrays.asList("name", "trip", "level", "slip", "writerId", "host", "be"))
            details.put(key, text(row, key));
        responses.add(new SavedResponse(row.getUUID("folderId"), entry, row.getLong("createdAt"), details));
        return true;
    }

    void addMarkedResponse(ResponseArchiveEntry entry, JSONObject details) throws IOException {
        if (responses.size() >= LIMIT || (bodyCharacters += entry.body.length()) > 32L * 1024 * 1024)
            throw new IOException("保存レスが多すぎます");
        responses.add(new SavedResponse(null, entry, 0, details));
    }

    boolean addGroup(DynamicRealmObject row, String nativeBoard) throws Exception {
        if (threadGroups.size() >= LIMIT) throw new IOException("スレッドグループが多すぎます");
        String scope = text(row, "scope");
        String name = text(row, "name").trim();
        if (name.isEmpty() || (!scope.isEmpty() && nativeBoard == null)) return false;
        JSONArray conditions;
        try {
            conditions = new JSONArray(text(row, "conditions"));
            StormThreadGroups.validate(conditions);
        } catch (IllegalArgumentException | org.json.JSONException invalid) {
            return false;
        }
        threadGroups.add(new JSONObject().put("id", row.getUUID("id").toString()).put("name", name)
                .put("scope", scope).put("scopeLabel", text(row, "scopeLabel")).put("nativeBoard", nativeBoard)
                .put("conditions", conditions).put("enabled", row.getBoolean("enabled"))
                .put("order", row.getLong("order")).put("highlight", row.getBoolean("highlight"))
                .put("belowUngrouped", row.getBoolean("belowUngrouped"))
                .put("maxThreads", row.isNull("maxThreads") ? JSONObject.NULL : row.getLong("maxThreads")));
        // Keep directly equivalent global title rules available under ChMate's keyword order.
        if (!row.getBoolean("enabled") || !scope.isEmpty() || !row.isNull("maxThreads")
                || row.getBoolean("belowUngrouped") || row.getBoolean("highlight") || conditions.length() != 1) return true;
        JSONObject condition=conditions.getJSONObject(0);
        if(!"title".equals(condition.optString("type"))||"EXCLUDE".equals(condition.optString("role")))return true;
        String keyword=condition.optString("text");
        if(keyword.isEmpty()||keyword.length()>10000||name.isEmpty())return false;
        boolean regex=condition.optBoolean("regex");
        if(regex)try{java.util.regex.Pattern.compile(keyword);}catch(java.util.regex.PatternSyntaxException invalid){return false;}
        int flags=(regex?1:0)|(condition.optBoolean("ignoreCase")?2:0);
        keywordGroups.add(new KeywordGroup(row.getUUID("id"),name,keyword,flags));
        return true;
    }

    void readSearchHistory(InputStream input) throws Exception {
        XmlPullParser parser = android.util.Xml.newPullParser();
        parser.setInput(input, "UTF-8");
        for (int event = parser.next(); event != XmlPullParser.END_DOCUMENT; event = parser.next()) {
            if (event != XmlPullParser.START_TAG || parser.getDepth() != 2 || !"string".equals(parser.getName())) continue;
            String key = parser.getAttributeValue(null, "name");
            if (!"search_thread_history".equals(key) && !"search_res_history".equals(key)) continue;
            JSONArray values = new JSONArray(parser.nextText());
            for (int i = 0; i < values.length(); i++) {
                String query = values.getString(i).trim();
                if (searches.size() >= LIMIT) throw new IOException("検索履歴が多すぎます");
                if (query.isEmpty() || query.indexOf('\r') >= 0 || query.indexOf('\n') >= 0 || query.length() > 4096) continue;
                String identity = query.toLowerCase(Locale.ROOT);
                if (!searches.containsKey(identity)) searches.put(identity, query);
            }
        }
    }

    private void mergeSearches(Context context) throws IOException {
        if (searches.isEmpty()) return;
        android.content.SharedPreferences prefs = android.preference.PreferenceManager.getDefaultSharedPreferences(context);
        String existing = prefs.getString("searchRecent", "");
        Set<String> known = new HashSet<>();
        for (String query : existing.split("\n")) known.add(query.toLowerCase(Locale.ROOT));
        StringBuilder history = new StringBuilder(existing);
        for (Map.Entry<String, String> search : searches.entrySet()) if (known.add(search.getKey())) {
            if (history.length() != 0 && history.charAt(history.length() - 1) != '\n') history.append('\n');
            history.append(search.getValue()).append('\n');
        }
        if (history.length() != existing.length() && !prefs.edit().putString("searchRecent", history.toString()).commit())
            throw new IOException("検索履歴を保存できません");
    }

    boolean isEmpty() { return folders.isEmpty() && responses.isEmpty() && threadGroups.isEmpty() && searches.isEmpty(); }

    int backupFlags() {
        return (folders.isEmpty() && responses.isEmpty() ? 0 : HaiagaruSyncSnapshot.RESPONSES)
                | (threadGroups.isEmpty() && searches.isEmpty() ? 0 : HaiagaruSyncSnapshot.SETTINGS)
                | (keywordGroups.isEmpty() ? 0 : HaiagaruSyncSnapshot.RESOURCES);
    }

    String summary() {
        if (isEmpty()) return "";
        return "\n保存レス " + responses.size() + "件／フォルダ " + folders.size()
                + "件\nスレッドグループ " + threadGroups.size() + "件\n検索履歴 " + searches.size() + "件";
    }

    void apply(Context context) throws Exception {
        for (Map.Entry<UUID, Folder> folder : folders.entrySet()) {
            String name = folderName(folder.getKey());
            Folder source = folder.getValue();
            JSONObject details = new JSONObject().put("parentId", source.parent == null ? null : source.parent.toString())
                    .put("name", source.name).put("order", source.order).put("color", source.color).put("pinnedAt", source.pinned);
            ResponseArchive.importCollection(context, folder.getKey().toString(), name, source.created, details);
        }
        for (SavedResponse response : responses) {
            String collection = folders.containsKey(response.folder) ? response.folder.toString() : null;
            ResponseArchive.importResponse(context, collection, response.entry, response.saved, response.details);
        }
        if (!keywordGroups.isEmpty()) mergeKeywords(context);
        StormThreadGroups.merge(context, threadGroups);
        mergeSearches(context);
    }

    private String folderName(UUID id) {
        List<String> path = new ArrayList<>();
        Set<UUID> visited = new HashSet<>();
        while (id != null && visited.add(id) && path.size() < 32) {
            Folder folder = folders.get(id);
            if (folder == null) break;
            path.add(folder.name);
            id = folder.parent;
        }
        Collections.reverse(path);
        String name = String.join(" / ", path);
        return name.substring(0, Math.min(200, name.length()));
    }

    private void mergeKeywords(Context context)throws Exception{
        AtomicFile file=new AtomicFile(context.getFileStreamPath("keyword_group_list.json"));
        JSONObject root;
        try{root=new JSONObject(new String(file.readFully(),StandardCharsets.UTF_8));}
        catch(FileNotFoundException missing){root=new JSONObject().put("items",new JSONArray());}
        JSONArray items=root.getJSONArray("items");
        Set<Long> ids=new HashSet<>();
        Map<String,Long> existing=new HashMap<>();
        for(int i=0;i<items.length();i++){
            JSONObject item=items.getJSONObject(i);
            long id=item.getLong("id");ids.add(id);
            existing.put(item.getString("keyword")+"\n"+item.optInt("flags"),id);
        }
        android.content.SharedPreferences labels=DisplayNames.prefs(context);
        android.content.SharedPreferences.Editor edit=labels.edit();
        boolean changed=false;
        for(KeywordGroup group:keywordGroups){
            String key=group.keyword+"\n"+group.flags;
            Long id=existing.get(key);
            if(id==null){
                long candidate=group.id.getMostSignificantBits()&Long.MAX_VALUE;
                // ChMate expects a unique nonzero long ID.
                while(candidate==0||ids.contains(candidate))candidate=(candidate+1)&Long.MAX_VALUE;
                id=candidate;ids.add(id);existing.put(key,id);
                items.put(new JSONObject().put("id",id).put("flags",group.flags).put("keyword",group.keyword));
                changed=true;
            }
            if(!labels.contains("keyword:"+id))edit.putString("keyword:"+id,group.name);
        }
        if(changed){
            FileOutputStream out=file.startWrite();
            try{out.write(root.toString().getBytes(StandardCharsets.UTF_8));file.finishWrite(out);}
            catch(Exception error){file.failWrite(out);throw error;}
        }
        if(!edit.commit())throw new IOException("キーワードの表示名を保存できません");
    }

    private static String text(DynamicRealmObject row, String key) {
        String value = row.getString(key);
        return value == null ? "" : value;
    }
}
