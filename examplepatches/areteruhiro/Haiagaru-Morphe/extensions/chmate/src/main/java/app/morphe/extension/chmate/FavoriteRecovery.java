package app.morphe.extension.chmate;

import android.app.Activity;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.util.AtomicFile;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.Toast;
import java.io.File;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;
import java.text.DateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import org.json.JSONArray;
import org.json.JSONObject;

/** Local, additive recovery of native starred boards and threads after an app update. */
public final class FavoriteRecovery {
    private static final String[] SLOTS = {"latest", "previous", "before-update"};
    private static final int MAX_ROWS = 20000, MAX_BYTES = 8 * 1024 * 1024;
    private static final long PERIOD = 60 * 60 * 1000L;
    private static final ScheduledExecutorService IO = Executors.newSingleThreadScheduledExecutor(r -> {
        Thread worker = new Thread(r, "Haiagaru-favorite-recovery"); worker.setPriority(Thread.MIN_PRIORITY); return worker;
    });
    private static long lastScheduled = -PERIOD;
    private FavoriteRecovery() {}

    static synchronized void schedule(Context context) {
        if (!VideoPlaybackDestination.supported(context)) return;
        long now = android.os.SystemClock.elapsedRealtime();
        if (now - lastScheduled < PERIOD) return;
        lastScheduled = now;
        Context app = context.getApplicationContext();
        IO.schedule(() -> {
            try { capture(app); }
            catch (Exception unavailable) { android.util.Log.w("Haiagaru", "Favorites snapshot unavailable", unavailable); }
        }, 10, TimeUnit.SECONDS);
    }

    private static AtomicFile slot(Context context, String name) {
        return new AtomicFile(new File(context.getFilesDir(), "haiagaru-favorites-" + name + ".json"));
    }

    private static JSONObject read(Context context, String name) throws Exception {
        AtomicFile file = slot(context, name);
        if (!file.getBaseFile().isFile() || file.getBaseFile().length() > MAX_BYTES) return null;
        JSONObject data = new JSONObject(new String(file.readFully(), StandardCharsets.UTF_8));
        if (data.getInt("format") != 1 || data.getJSONArray("boards").length() > MAX_ROWS
                || data.getJSONArray("threads").length() > MAX_ROWS) throw new IllegalArgumentException("Invalid snapshot");
        return data;
    }

    private static void write(Context context, String name, JSONObject data) throws Exception {
        byte[] bytes = data.toString().getBytes(StandardCharsets.UTF_8);
        if (bytes.length > MAX_BYTES) throw new IllegalArgumentException("Favorites snapshot too large");
        AtomicFile file = slot(context, name);
        FileOutputStream out = file.startWrite();
        try { out.write(bytes); file.finishWrite(out); }
        catch (Exception failure) { file.failWrite(out); throw failure; }
    }

    private static JSONArray query(SQLiteDatabase db, String sql) throws Exception {
        JSONArray rows = new JSONArray();
        try (Cursor cursor = db.rawQuery(sql, null)) {
            while (cursor.moveToNext()) {
                if (rows.length() >= MAX_ROWS) throw new IllegalArgumentException("Favorites snapshot too large");
                JSONObject row = new JSONObject();
                for (int i = 0; i < cursor.getColumnCount(); i++) {
                    if (cursor.isNull(i)) row.put(cursor.getColumnName(i), JSONObject.NULL);
                    else if (cursor.getType(i) == Cursor.FIELD_TYPE_INTEGER) row.put(cursor.getColumnName(i), cursor.getLong(i));
                    else row.put(cursor.getColumnName(i), cursor.getString(i));
                }
                rows.put(row);
            }
        }
        return rows;
    }

    static JSONObject snapshot(Context context) throws Exception {
        File database = context.getDatabasePath("roidon.sqlite");
        if (!database.isFile()) return null;
        try (SQLiteDatabase db = SQLiteDatabase.openDatabase(database.getPath(), null, SQLiteDatabase.OPEN_READONLY)) {
            JSONArray boards = query(db, "SELECT name,server,title,category,is_external,flag,board_order FROM boards WHERE flag>0 OR name IN (SELECT name FROM bookmarks WHERE flag>0) ORDER BY name LIMIT " + (MAX_ROWS+1));
            JSONArray threads = query(db, "SELECT name,created,title,flag,bookmark_order,res_count,server_res_count,read_count,access,updated,posted,state FROM bookmarks WHERE flag>0 ORDER BY name,created LIMIT " + (MAX_ROWS+1));
            return new JSONObject().put("format", 1).put("time", System.currentTimeMillis())
                    .put("updated", context.getPackageManager().getPackageInfo(context.getPackageName(), 0).lastUpdateTime)
                    .put("boards", boards).put("threads", threads);
        }
    }

    private static int boardCount(JSONObject data) throws Exception {
        int count = 0; JSONArray boards = data.getJSONArray("boards");
        for (int i = 0; i < boards.length(); i++) if (boards.getJSONObject(i).getInt("flag") > 0) count++;
        return count;
    }

    private static String signature(JSONObject data) throws Exception {
        JSONArray stars = new JSONArray();
        for (String type : new String[]{"boards", "threads"}) {
            JSONArray rows = data.getJSONArray(type);
            for (int i = 0; i < rows.length(); i++) {
                JSONObject row = rows.getJSONObject(i);
                if (row.getInt("flag") > 0) stars.put(new JSONArray().put(type).put(row.getString("name"))
                        .put(row.optLong("created", 0)).put(row.getInt("flag")));
            }
        }
        return stars.toString();
    }

    static boolean capture(Context context) throws Exception {
        JSONObject data = snapshot(context);
        if (data == null) return false;
        JSONObject last = read(context, "latest");
        if (last != null && last.getLong("updated") != data.getLong("updated")) write(context, "before-update", last);
        if (boardCount(data) == 0 && data.getJSONArray("threads").length() == 0) return false;
        if (last != null) {
            if (last.getLong("updated") == data.getLong("updated") && signature(last).equals(signature(data))) return true;
            write(context, "previous", last);
        }
        write(context, "latest", data);
        return true;
    }

    private static ContentValues values(JSONObject row, String... columns) throws Exception {
        ContentValues result = new ContentValues();
        for (String column : columns) {
            Object value = row.get(column);
            if (value == JSONObject.NULL) result.putNull(column);
            else if (value instanceof Number) result.put(column, ((Number) value).longValue());
            else result.put(column, value.toString());
        }
        return result;
    }

    /** Merge only stars and missing rows. Existing titles, read positions and board servers stay intact. */
    static int restore(Context context, JSONObject snapshot) throws Exception {
        JSONArray boards = snapshot.getJSONArray("boards"), threads = snapshot.getJSONArray("threads");
        if (boards.length() > MAX_ROWS || threads.length() > MAX_ROWS) throw new IllegalArgumentException("Invalid snapshot");
        int changed = 0;
        try (SQLiteDatabase db = SQLiteDatabase.openDatabase(context.getDatabasePath("roidon.sqlite").getPath(), null, SQLiteDatabase.OPEN_READWRITE)) {
            db.beginTransaction();
            try {
                for (int i = 0; i < boards.length(); i++) {
                    JSONObject row = boards.getJSONObject(i); String name = row.getString("name"); int star = row.getInt("flag");
                    if (db.insertWithOnConflict("boards", null, values(row, "name","server","title","category","is_external","flag","board_order"), SQLiteDatabase.CONFLICT_IGNORE) != -1) { if (star > 0) changed++; continue; }
                    if (star > 0) changed += db.update("boards", values(row,"flag"), "name=? AND flag<?", new String[]{name,Integer.toString(star)});
                }
                for (int i = 0; i < threads.length(); i++) {
                    JSONObject row = threads.getJSONObject(i); int star = row.getInt("flag");
                    if (star <= 0) continue;
                    try (Cursor board=db.rawQuery("SELECT 1 FROM boards WHERE name=?",new String[]{row.getString("name")})) { if(!board.moveToFirst())continue; }
                    if (db.insertWithOnConflict("bookmarks", null, values(row,"name","created","title","flag","bookmark_order","res_count","server_res_count","read_count","access","updated","posted","state"), SQLiteDatabase.CONFLICT_IGNORE) != -1) { changed++; continue; }
                    changed += db.update("bookmarks", values(row,"flag"), "name=? AND created=? AND flag<?", new String[]{row.getString("name"),row.getString("created"),Integer.toString(star)});
                }
                db.setTransactionSuccessful();
            } finally { db.endTransaction(); }
        }
        return changed;
    }

    static void addSettings(LinearLayout root, Activity activity) {
        if (!VideoPlaybackDestination.supported(activity)) return;
        Button button = new Button(activity); button.setText("お気に入りの自動保護・復元");
        button.setOnClickListener(v -> show(activity)); root.addView(button);
    }

    private static void show(Activity activity) {
        IO.execute(() -> {
            ArrayList<JSONObject> snapshots = new ArrayList<>(); ArrayList<String> labels = new ArrayList<>();
            for (int i=0;i<SLOTS.length;i++) try {
                JSONObject data = read(activity, SLOTS[i]); if (data == null) continue;
                snapshots.add(data); labels.add(new String[]{"最新","前回","更新前"}[i]+"："+DateFormat.getDateTimeInstance().format(new Date(data.getLong("time")))+"\n板 "+boardCount(data)+"件・スレ "+data.getJSONArray("threads").length()+"件");
            } catch (Exception ignored) { }
            labels.add("今のお気に入りを保存する");
            activity.runOnUiThread(() -> {
                if (activity.isFinishing() || activity.isDestroyed()) return;
                new HaiagaruDialog.Builder(activity).setTitle("お気に入りの自動保護・復元")
                    .setItems(labels.toArray(new String[0]), (d, index) -> {
                        if (index == snapshots.size()) { IO.execute(() -> { try { boolean saved=capture(activity); result(activity,saved?"保存しました":"保存できるお気に入りがありません",false); } catch(Exception e){result(activity,"保存に失敗しました",false);} }); return; }
                        new HaiagaruDialog.Builder(activity).setTitle("お気に入りを追加復元しますか？").setMessage(labels.get(index)+"\n今あるお気に入りや閲覧履歴を残したまま、保存時の★を追加します。")
                            .setNegativeButton("キャンセル",null).setPositiveButton("復元",(dialog,which)->IO.execute(()->{try{int count=restore(activity,snapshots.get(index));result(activity,count+"件の★を追加しました",count>0);}catch(Exception e){result(activity,"復元できませんでした",false);}})).show();
                    }).setNegativeButton("閉じる",null).show();
            });
        });
    }

    private static void result(Activity activity,String message,boolean restart) {
        activity.runOnUiThread(() -> { if(activity.isFinishing()||activity.isDestroyed())return;Toast.makeText(activity,message,Toast.LENGTH_LONG).show();if(restart)SettingsRestart.confirm(activity); });
    }
}
