package slick.android;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;
import java.lang.ref.WeakReference;
import java.lang.reflect.Method;
import java.text.DateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;

public final class Archive {
  private static final ThreadLocal<WeakReference<Object>> handler = new ThreadLocal<>();
  private static final ThreadPoolExecutor io =
      new ThreadPoolExecutor(
          1,
          1,
          0,
          TimeUnit.SECONDS,
          new ArrayBlockingQueue<>(256),
          r -> new Thread(r, "Slick-history"),
          (r, executor) -> Log.w("Slick", "History queue full; event not archived"));
  private static SQLiteOpenHelper helper;

  // Leave room for user actions even when a large history sync fills the capture queue.
  private static void capture(Runnable task) {
    if (io.getQueue().remainingCapacity() > 16) io.execute(task);
    else Log.w("Slick", "History queue busy; event not archived");
  }

  public static void begin(Object source) {
    handler.remove();
    if (Settings.enabled("message_logger") || Settings.enabled("last_seen"))
      handler.set(new WeakReference<>(source));
  }

  private static Object take() {
    WeakReference<Object> r = handler.get();
    handler.remove();
    return r == null ? null : r.get();
  }

  private static String scope(Object owner) throws ReflectiveOperationException {
    return Accounts.scope(Host.get(owner, "loggedInUser"));
  }

  private static Object call(Object target, String method) throws ReflectiveOperationException {
    return target.getClass().getMethod(method).invoke(target);
  }

  public static void newMessage(Object message) {
    Object source = take();
    if (source == null) return;
    try {
      String scope = scope(source);
      snapshot(scope, Host.string(message, "channel"), message, "Received");
      if (Settings.enabled("last_seen")) {
        String user = Host.string(message, "user");
        long time = timestamp(Host.string(message, "ts"));
        if (user.matches("[UW][A-Z0-9]+") && time > 0)
          capture(() -> saveActivity(scope, user, time));
      }
    } catch (ReflectiveOperationException | RuntimeException e) {
      failed(e);
    }
  }

  public static void changed(Object event) {
    Object source = take();
    if (source == null || !Settings.enabled("message_logger")) return;
    try {
      String scope = scope(source), channel = (String) call(event, "getChannel");
      Object message = call(event, "getMessage"), previous = call(event, "getPreviousMessage");
      if (previous == null) previous = cached(source, channel, Host.string(message, "ts"));
      if (previous == null || Host.string(previous, "text").equals(Host.string(message, "text"))) {
        snapshot(scope, channel, message, "Observed");
        return;
      }
      snapshot(scope, channel, previous, "Before edit");
      snapshot(scope, channel, message, "Edited");
    } catch (ReflectiveOperationException | RuntimeException e) {
      failed(e);
    }
  }

  public static void deleted(Object event) {
    Object source = take();
    if (source == null || !Settings.enabled("message_logger")) return;
    try {
      String scope = scope(source),
          channel = (String) call(event, "getChannel"),
          ts = (String) call(event, "getDeletedTs");
      Object previous = cached(source, channel, ts);
      if (previous != null) snapshot(scope, channel, previous, "Deleted");
      else capture(() -> save(scope, channel, ts, "", null, "Deleted", null));
    } catch (ReflectiveOperationException | RuntimeException e) {
      failed(e);
    }
  }

  private static Object cached(Object source, String channel, String ts)
      throws ReflectiveOperationException {
    Object p = Host.get(source, "messagePersistenceHelper");
    Optional<?> r =
        (Optional<?>)
            p.getClass().getMethod("getMessage", String.class, String.class).invoke(p, channel, ts);
    return r.isPresent() ? Host.persisted(r.get()) : null;
  }

  public static void history(Object owner, Object chunk, String thread, Object trace) {
    if (!Settings.enabled("message_logger")) return;
    try {
      String scope = Accounts.scope(Host.get(owner, "requestJobs")),
          channel = Host.string(chunk, "conversationId");
      if (excluded(scope, channel)) return;
      Object dao = Host.get(owner, "fetchResult");
      Method get =
          Class.forName("slack.persistence.messages.MessageDao")
              .getMethod(
                  "getMessage",
                  String.class,
                  String.class,
                  Class.forName("slack.telemetry.tracing.TraceContext"));
      for (Object message : (List<?>) Host.get(chunk, "messages")) {
        Object old =
            thread == null
                ? Host.persisted(get.invoke(dao, channel, Host.string(message, "ts"), trace))
                : null;
        boolean edited =
            old != null && !Host.string(old, "text").equals(Host.string(message, "text"));
        if (edited) snapshot(scope, channel, old, "Before edit");
        snapshot(scope, channel, message, edited ? "Edited" : "Observed", thread);
      }
      for (Object d : (List<?>) Host.get(chunk, "deletedMessages")) {
        String ts = (String) d;
        Object old = thread == null ? Host.persisted(get.invoke(dao, channel, ts, trace)) : null;
        if (old != null) snapshot(scope, channel, old, "Deleted");
        else
          capture(
              () -> save(scope, channel, ts, "", null, "Deleted", thread == null ? "" : thread));
      }
    } catch (ReflectiveOperationException | RuntimeException e) {
      failed(e);
    }
  }

  private static void snapshot(String scope, String channel, Object message, String status)
      throws ReflectiveOperationException {
    snapshot(scope, channel, message, status, null);
  }

  private static void snapshot(
      String scope, String channel, Object message, String status, String requestThread)
      throws ReflectiveOperationException {
    if (!Settings.enabled("message_logger") || message == null || excluded(scope, channel)) return;
    String ts = Host.string(message, "ts"),
        user = Host.string(message, "user"),
        text = Host.string(message, "text"),
        bounded = text.substring(0, Math.min(4000, text.length())),
        thread = requestThread == null ? Host.string(message, "threadTs") : requestThread;
    capture(() -> save(scope, channel, ts, user, bounded, status, thread));
  }

  // Locally edited messages may go straight from persistence to the row binder without RTM.
  static void displayed(String scope, String channel, Object message, boolean edited)
      throws ReflectiveOperationException {
    snapshot(scope, channel, message, edited ? "Displayed edit" : "Displayed");
  }

  static long timestamp(String value) {
    try {
      double seconds = Double.parseDouble(value);
      long ms = (long) (seconds * 1000);
      return Double.isFinite(seconds) && ms > 0 && ms <= System.currentTimeMillis() + 60000
          ? ms
          : 0;
    } catch (NumberFormatException e) {
      return 0;
    }
  }

  private static SQLiteDatabase database() {
    if (helper == null)
      helper =
          new SQLiteOpenHelper(Settings.context, "slick-history.db", null, 2) {
            @Override
            public void onCreate(SQLiteDatabase db) {
              db.execSQL(
                  "CREATE TABLE log (id INTEGER PRIMARY KEY, scope TEXT NOT NULL, channel TEXT NOT"
                      + " NULL, ts TEXT NOT NULL, user TEXT, text TEXT, status TEXT, recorded"
                      + " INTEGER, thread TEXT)");
              db.execSQL("CREATE INDEX log_message ON log(scope,channel,ts,id)");
              db.execSQL(
                  "CREATE TABLE activity (scope TEXT NOT NULL, user TEXT NOT NULL, seen INTEGER,"
                      + " PRIMARY KEY(scope,user))");
            }

            @Override
            public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
              if (oldVersion == 1 && newVersion == 2)
                db.execSQL("ALTER TABLE log ADD COLUMN thread TEXT");
              else throw new IllegalStateException("Unsupported history schema");
            }
          };
    return helper.getWritableDatabase();
  }

  static int days(String scope) {
    return Settings.preferences.getInt("history.days." + scope, 30);
  }

  static int limit(String scope) {
    return Settings.preferences.getInt("history.limit." + scope, 1000);
  }

  static Set<String> exclusions(String scope) {
    return Settings.preferences.getStringSet("history.exclude." + scope, Collections.emptySet());
  }

  private static boolean excluded(String scope, String channel) {
    return exclusions(scope).contains(channel);
  }

  private static void prune(SQLiteDatabase db, String scope) {
    db.delete(
        "log",
        "scope=? AND recorded < ?",
        new String[] {
          scope, Long.toString(System.currentTimeMillis() - TimeUnit.DAYS.toMillis(days(scope)))
        });
    // Keep a separate rolling buffer for ordinary messages. Evict changed messages as a unit.
    db.execSQL(
        "DELETE FROM log WHERE id IN (SELECT id FROM log WHERE scope=? AND status='Received' ORDER"
            + " BY id DESC LIMIT -1 OFFSET 1000)",
        new Object[] {scope});
    db.execSQL(
        "DELETE FROM log WHERE scope=? AND (channel,ts) IN (SELECT channel,ts FROM log WHERE"
            + " scope=? AND status!='Received' GROUP BY channel,ts ORDER BY MAX(id) DESC LIMIT -1"
            + " OFFSET ?)",
        new Object[] {scope, scope, limit(scope)});
  }

  private static void pruneActivity(SQLiteDatabase db, String scope) {
    db.delete(
        "activity",
        "seen < ?",
        new String[] {Long.toString(System.currentTimeMillis() - TimeUnit.DAYS.toMillis(30))});
    db.execSQL(
        "DELETE FROM activity WHERE scope=? AND user NOT IN (SELECT user FROM activity WHERE"
            + " scope=? ORDER BY seen DESC LIMIT 2000)",
        new Object[] {scope, scope});
  }

  private static void save(
      String scope,
      String channel,
      String ts,
      String user,
      String text,
      String status,
      String thread) {
    if (scope == null || channel.isEmpty() || ts.isEmpty() || excluded(scope, channel)) return;
    try {
      SQLiteDatabase db = database();
      db.beginTransaction();
      try {
        try (Cursor last =
            db.rawQuery(
                "SELECT text,user,status,thread,id FROM log WHERE scope=? AND channel=? AND ts=?"
                    + " AND recorded>=? ORDER BY id DESC LIMIT 1",
                new String[] {
                  scope,
                  channel,
                  ts,
                  Long.toString(System.currentTimeMillis() - TimeUnit.DAYS.toMillis(days(scope)))
                })) {
          if (last.moveToFirst()) {
            if (status.equals("Displayed")) return;
            String previous = last.getString(0), state = last.getString(2);
            if (text == null) text = previous;
            if (user == null || user.isEmpty()) user = last.getString(1);
            if (thread == null) thread = last.getString(3);
            if (state.equals("Deleted")) return;
            if (status.equals("Deleted")) {
              if (state.equals("Received"))
                db.execSQL(
                    "UPDATE log SET status='Before deletion' WHERE id=?",
                    new Object[] {last.getLong(4)});
            } else {
              if (text.equals(previous)) return;
              // Reuse the captured row and its timestamp instead of duplicating every revision.
              if (!state.equals("Before edit"))
                db.execSQL(
                    "UPDATE log SET status='Before edit' WHERE id=?",
                    new Object[] {last.getLong(4)});
              if (!status.equals("Before edit")) status = "Edited";
            }
          }
        }
        if (status.equals("Observed")
            || status.equals("Displayed")
            || status.equals("Displayed edit")) status = "Received";
        ContentValues row = new ContentValues();
        row.put("scope", scope);
        row.put("channel", channel);
        row.put("ts", ts);
        row.put("user", user);
        row.put("text", text == null ? "[Content not observed]" : text);
        row.put("status", status);
        row.put("recorded", System.currentTimeMillis());
        row.put("thread", thread);
        db.insertOrThrow("log", null, row);
        db.execSQL(
            "DELETE FROM log WHERE scope=? AND channel=? AND ts=? AND id NOT IN (SELECT id FROM log"
                + " WHERE scope=? AND channel=? AND ts=? ORDER BY id DESC LIMIT 19) AND id !="
                + " (SELECT MIN(id) FROM log WHERE scope=? AND channel=? AND ts=?)",
            new Object[] {scope, channel, ts, scope, channel, ts, scope, channel, ts});
        prune(db, scope);
        db.setTransactionSuccessful();
      } finally {
        db.endTransaction();
      }
      InlineHistory.invalidate(scope, channel);
    } catch (RuntimeException e) {
      failed(e);
    }
  }

  private static void saveActivity(String scope, String user, long time) {
    try {
      SQLiteDatabase db = database();
      db.execSQL(
          "INSERT INTO activity(scope,user,seen) VALUES(?,?,?) ON CONFLICT(scope,user) DO UPDATE"
              + " SET seen=MAX(seen,excluded.seen)",
          new Object[] {scope, user, time});
      pruneActivity(db, scope);
    } catch (RuntimeException e) {
      failed(e);
    }
  }

  static void clear(String scope) {
    if (scope == null) return;
    io.execute(() -> {
      try {
        SQLiteDatabase db = database();
        db.delete("log", "scope=?", new String[] {scope});
        db.delete("activity", "scope=?", new String[] {scope});
        InlineHistory.invalidate(scope, null);
      } catch (RuntimeException e) {
        failed(e);
      }
    });
  }

  static void activity(String scope, Consumer<String> callback) {
    if (scope == null) {
      callback.accept("No workspace identity available.");
      return;
    }
    io.execute(() -> {
      try {
        SQLiteDatabase db = database();
        pruneActivity(db, scope);
        StringBuilder text =
            new StringBuilder("Latest observed message activity (not last online).\n\n");
        try (Cursor rows =
            db.rawQuery(
                "SELECT user,seen FROM activity WHERE scope=? ORDER BY seen DESC LIMIT 100",
                new String[] {scope})) {
          if (rows.getCount() == 0) text.append("No records yet.");
          while (rows.moveToNext())
            text.append(rows.getString(0))
                .append(" — ")
                .append(DateFormat.getDateTimeInstance().format(new Date(rows.getLong(1))))
                .append("\n\n");
        }
        callback.accept(text.toString());
      } catch (RuntimeException e) {
        failed(e);
        callback.accept("Could not read local history.");
      }
    });
  }

  static void configure(
      String scope, int days, int limit, Set<String> excluded, Consumer<Boolean> callback) {
    change(
        scope,
        db -> {
          Settings.preferences
              .edit()
              .putInt("history.days." + scope, days)
              .putInt("history.limit." + scope, limit)
              .putStringSet("history.exclude." + scope, excluded)
              .apply();
          for (String channel : excluded)
            db.delete("log", "scope=? AND channel=?", new String[] {scope, channel});
          prune(db, scope);
        },
        callback);
  }

  static void forget(String scope, String channel, String ts, Consumer<Boolean> callback) {
    change(
        scope,
        db -> db.delete("log", "scope=? AND channel=? AND ts=?", new String[] {scope, channel, ts}),
        callback);
  }

  private static void change(
      String scope, Consumer<SQLiteDatabase> action, Consumer<Boolean> callback) {
    io.execute(() -> {
      try {
        SQLiteDatabase db = database();
        db.beginTransaction();
        try {
          action.accept(db);
          db.setTransactionSuccessful();
        } finally {
          db.endTransaction();
        }
        InlineHistory.invalidate(scope, null);
        callback.accept(true);
      } catch (RuntimeException e) {
        failed(e);
        callback.accept(false);
      }
    });
  }

  static final class Record {
    final String channel, ts, user, text, status;
    final long recorded;

    Record(Cursor c) {
      channel = c.getString(0);
      ts = c.getString(1);
      user = c.getString(2);
      text = c.getString(3);
      status = c.getString(4);
      recorded = c.getLong(5);
    }
  }

  static void find(
      String scope,
      String query,
      String channel,
      String author,
      long since,
      String event,
      int offset,
      Consumer<List<Record>> callback) {
    // Match any retained version, but display the latest state of each matching message.
    String sql =
        "SELECT channel,ts,user,text,status,recorded FROM log WHERE id IN (SELECT MAX(id) FROM log"
            + " WHERE scope=? AND (?='' OR channel=?) GROUP BY channel,ts HAVING"
            + " MAX(instr(lower(text),lower(?))>0 AND (?='' OR user=?) AND recorded>=CAST(? AS"
            + " INTEGER))=1 AND (?='' OR MAX(status=?)=1) ORDER BY MAX(id) DESC LIMIT 51 OFFSET ? )"
            + " ORDER BY id DESC";
    readLog(
        scope,
        sql,
        new String[] {
          scope,
          channel,
          channel,
          query,
          author,
          author,
          Long.toString(since),
          event,
          event,
          Integer.toString(offset)
        },
        callback);
  }

  static void timeline(String scope, String channel, String ts, Consumer<List<Record>> callback) {
    readLog(
        scope,
        "SELECT channel,ts,user,text,status,recorded FROM log WHERE scope=? AND channel=? AND ts=?"
            + " ORDER BY id",
        new String[] {scope, channel, ts},
        callback);
  }

  private static void readLog(
      String scope, String sql, String[] args, Consumer<List<Record>> callback) {
    io.execute(() -> {
      List<Record> result = new ArrayList<>();
      try {
        SQLiteDatabase db = database();
        prune(db, scope);
        try (Cursor rows = db.rawQuery(sql, args)) {
          while (rows.moveToNext()) result.add(new Record(rows));
        }
      } catch (RuntimeException e) {
        failed(e);
        callback.accept(null);
        return;
      }
      callback.accept(result);
    });
  }

  static final class Entry {
    final String ts, user, text, status, thread;

    Entry(String ts, String user, String text, String status, String thread) {
      this.ts = ts;
      this.user = user;
      this.text = text;
      this.status = status;
      this.thread = thread;
    }
  }

  // Row models are recreated on edits. Resolve history by Slack message identity instead.
  static void revisions(
      String scope, String channel, String ts, String current, Consumer<List<String>> callback) {
    io.execute(() -> {
      Set<String> versions = new java.util.LinkedHashSet<>();
      try {
        if (!excluded(scope, channel)) {
          try (Cursor rows =
              database()
                  .rawQuery(
                      "SELECT text FROM log WHERE scope=? AND channel=? AND ts=? AND status='Before"
                          + " edit' AND recorded>=? ORDER BY id",
                      new String[] {
                        scope,
                        channel,
                        ts,
                        Long.toString(
                            System.currentTimeMillis() - TimeUnit.DAYS.toMillis(days(scope)))
                      })) {
            while (rows.moveToNext()) versions.add(rows.getString(0));
          }
        }
      } catch (RuntimeException e) {
        failed(e);
      }
      versions.remove(current);
      callback.accept(new ArrayList<>(versions));
    });
  }

  static void inline(String scope, String channel, Consumer<List<Entry>> callback) {
    io.execute(() -> {
      List<Entry> result = new ArrayList<>();
      try {
        SQLiteDatabase db = database();
        prune(db, scope);
        try (Cursor rows =
            db.rawQuery(
                "SELECT ts,user,text,status,thread FROM log WHERE scope=? AND channel=? AND status"
                    + " = 'Deleted' ORDER BY id ASC",
                new String[] {scope, channel})) {
          while (rows.moveToNext())
            result.add(
                new Entry(
                    rows.getString(0),
                    rows.getString(1),
                    rows.getString(2),
                    rows.getString(3),
                    rows.getString(4)));
        }
      } catch (RuntimeException e) {
        failed(e);
      }
      callback.accept(result);
    });
  }

  static void failed(Exception e) {
    Log.e("Slick", "Local history operation failed (" + e.getClass().getSimpleName() + ")");
  }
}
