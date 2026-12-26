package slick.android;

import android.app.Activity;
import android.app.Application;
import android.content.Intent;
import android.os.Bundle;
import java.text.DateFormat;
import java.util.*;
import java.util.function.Consumer;

// Supply Slack's PreferenceSettings presenter with data. Slack owns rendering and navigation.
final class HistoryPage {
  static final String PAGE = "slick_history_page";
  private static final String[] EVENTS = {"All events", "Edited", "Deleted", "Received"};
  private static final String[] DATES = {
    "All dates", "Last 24 hours", "Last 7 days", "Last 30 days"
  };
  private static final int[] AGES = {1, 7, 30, 90}, LIMITS = {100, 500, 1000, 2000};
  private final NativeSettings.Session session;
  private final Activity activity;
  private final String scope, page, channel, ts;
  private final DateFormat date =
      DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.MEDIUM);
  private List<Archive.Record> records = Collections.emptyList();
  private final Map<String, Runnable> actions = new HashMap<>();
  private String query = "", filterChannel = "", author = "", notice = "Loading…";
  private int event, period, offset, request;
  private String[] activityRows = {};
  boolean highlight = true;

  static String title(Intent intent) {
    return "slick_" + intent.getStringExtra(PAGE) + "_title";
  }

  static void open(Activity source, String scope, String page, Archive.Record message) {
    Intent intent =
        new Intent(source, source.getClass())
            .putExtra(NativeSettings.EXTRA, true)
            .putExtra("scope", scope)
            .putExtra(PAGE, page);
    if (message != null)
      intent.putExtra("slick_channel", message.channel).putExtra("slick_ts", message.ts);
    source.startActivity(intent);
  }

  HistoryPage(NativeSettings.Session session) {
    this.session = session;
    activity = session.activity;
    Intent intent = activity.getIntent();
    scope = intent.getStringExtra("scope");
    page = intent.getStringExtra(PAGE);
    channel = intent.getStringExtra("slick_channel");
    ts = intent.getStringExtra("slick_ts");
  }

  void start() {
    if (page.equals("log")) {
      activity.registerActivityLifecycleCallbacks(
          new Application.ActivityLifecycleCallbacks() {
            public void onActivityResumed(Activity a) {
              if (a == activity) load();
            }

            public void onActivityCreated(Activity a, Bundle b) {}

            public void onActivityStarted(Activity a) {}

            public void onActivityPaused(Activity a) {}

            public void onActivityStopped(Activity a) {}

            public void onActivitySaveInstanceState(Activity a, Bundle b) {}

            public void onActivityDestroyed(Activity a) {
              a.unregisterActivityLifecycleCallbacks(this);
            }
          });
    }
    load();
  }

  private void deliver(Runnable update) {
    activity.runOnUiThread(() -> {
      if (activity.isFinishing() || activity.isDestroyed()) return;
      update.run();
      session.refresh();
    });
  }

  private void load() {
    int version = ++request;
    Consumer<List<Archive.Record>> result =
        rows ->
            deliver(() -> {
              if (request != version) return;
              if (rows != null && rows.isEmpty() && offset > 0) {
                offset = 0;
                load();
                return;
              }
              records = rows == null ? Collections.emptyList() : rows;
              notice = rows == null ? "Could not read local history." : "No matching messages";
            });
    switch (page) {
      case "log":
        long since =
            period == 0
                ? 0
                : System.currentTimeMillis() - new long[] {0, 1, 7, 30}[period] * 86400000L;
        Archive.find(
            scope,
            query,
            filterChannel,
            author,
            since,
            event == 0 ? "" : EVENTS[event],
            offset,
            result);
        break;
      case "revisions":
        Archive.timeline(scope, channel, ts, result);
        break;
      case "activity":
        Archive.activity(scope, value -> deliver(() -> activityRows = value.split("\\n\\n")));
        break;
    }
  }

  void action(String id) {
    Runnable run = actions.get(id);
    if (run != null) run.run();
  }

  private void row(
      List<Object> items,
      String key,
      String icon,
      CharSequence name,
      CharSequence description,
      Runnable click)
      throws ReflectiveOperationException {
    session.row(items, key, icon, name, description, false, false, true);
    actions.put("slick_" + key, click);
  }

  List<Object> items() throws ReflectiveOperationException {
    actions.clear();
    List<Object> items = new ArrayList<>();
    switch (page) {
      case "log":
        log(items);
        break;
      case "revisions":
        timeline(items);
        break;
      case "storage":
        storage(items);
        break;
      case "activity":
        session.section(items, "Observed activity");
        for (int i = 0; i < activityRows.length; i++) {
          String value = activityRows[i];
          row(items, "seen_" + i, "clock", value, null, () -> info("Observed activity", value));
        }
        break;
    }
    return items;
  }

  private void log(List<Object> items) throws ReflectiveOperationException {
    row(
        items,
        "search",
        "search",
        "Search messages",
        query.isEmpty() ? "Search all saved versions" : query,
        () ->
            NativeDialogs.prompt(
                activity,
                "Search messages",
                "Searches the text of every saved version.",
                query,
                4000,
                "Search",
                query.isEmpty() ? null : "Clear",
                value -> {
                  query = value;
                  resetPage();
                  return null;
                }));
    row(items, "filters", "filters", "Filters", filterSummary(), this::filters);
    row(
        items,
        "storage",
        "database",
        "Local storage",
        Archive.days(scope) == 1 ? "Keep for 1 day" : "Keep for " + Archive.days(scope) + " days",
        () -> open(activity, scope, "storage", null));
    int count = Math.min(50, records.size());
    session.section(
        items,
        count == 0
            ? "Messages"
            : offset == 0 && records.size() <= 50
                ? (count == 1 ? "1 message" : count + " messages")
                : "Messages " + (offset + 1) + "–" + (offset + count));
    if (count == 0) row(items, "retry", "refresh", notice, "Refresh", this::load);
    if (offset > 0)
      row(
          items,
          "previous",
          "arrow_left",
          "Previous messages",
          null,
          () -> {
            offset -= 50;
            load();
          });
    for (int i = 0; i < count; i++) {
      Archive.Record message = records.get(i);
      row(
          items,
          "result_" + i,
          icon(message.status),
          body(message.text),
          message.status + " · " + date.format(new Date(message.recorded)),
          () -> open(activity, scope, "revisions", message));
    }
    if (records.size() > 50)
      row(
          items,
          "next",
          "arrow_right",
          "More messages",
          null,
          () -> {
            offset += 50;
            load();
          });
  }

  private static String icon(String status) {
    return status.equals("Deleted") ? "trash" : status.equals("Edited") ? "edit" : "message";
  }

  private static String body(String text) {
    return text.isEmpty() ? "(empty message)" : text;
  }

  private void timeline(List<Object> items) throws ReflectiveOperationException {
    if (records.isEmpty()) {
      row(items, "retry", "refresh", notice, "Refresh", this::load);
      return;
    }
    Archive.Record latest = records.get(records.size() - 1);
    session.row(items, "highlight", "edit", "Highlight changes", null, true, highlight, true);
    session.section(items, "Saved versions");
    String last = null;
    int index = 0;
    for (Archive.Record entry : records) {
      boolean deleted = entry.status.equals("Deleted");
      if (!deleted && entry.text.equals(last)) continue;
      String status = deleted ? "Deleted" : last == null ? "First saved" : "Edited";
      String heading = status + " · " + date.format(new Date(entry.recorded));
      CharSequence text =
          highlight && last != null && !entry.text.equals(last)
              ? HistoryDiff.between(last, entry.text, Appearance.night(activity))
              : body(entry.text);
      row(
          items,
          "version_" + (index++),
          icon(status),
          heading,
          deleted && entry.text.equals(last) ? null : text,
          () -> info(heading, text));
      last = entry.text;
    }
    session.section(items, "Manage history");
    row(items, "exclude", "eye_closed", "Exclude channel", channel, () -> exclude(channel));
    row(
        items,
        "forget",
        "trash",
        "Delete local history",
        "Remove all saved versions of this message",
        () ->
            confirm(
                "Delete local history?",
                "The original message on Slack stays unchanged.",
                "Delete",
                () -> Archive.forget(scope, channel, ts, this::finish)));
    row(
        items,
        "metadata",
        "info",
        "Message details",
        latest.user,
        () ->
            info(
                "Message details",
                "Channel ID\n"
                    + channel
                    + "\n\nAuthor ID\n"
                    + latest.user
                    + "\n\nMessage timestamp\n"
                    + ts));
  }

  private void info(String title, CharSequence text) {
    NativeDialogs.show(activity, title, text, null, null, "Close", null, null, null);
  }

  private void choose(String title, String[] options, Consumer<Integer> select) {
    NativeDialogs.show(
        activity, title, null, options, (d, i) -> select.accept(i), null, null, "Cancel", null);
  }

  private void confirm(String title, String message, String positive, Runnable accept) {
    NativeDialogs.show(
        activity, title, message, null, null, positive, (d, i) -> accept.run(), "Cancel", null);
  }

  private void resetPage() {
    offset = 0;
    load();
  }

  private String filterSummary() {
    List<String> options = new ArrayList<>();
    if (!filterChannel.isEmpty()) options.add(filterChannel);
    if (!author.isEmpty()) options.add(author);
    if (event != 0) options.add(EVENTS[event]);
    if (period != 0) options.add(DATES[period]);
    return options.isEmpty() ? "Channel, author, event and date" : String.join(" · ", options);
  }

  private void filters() {
    choose(
        "Filter messages",
        new String[] {
          filterChannel.isEmpty() ? "Channel ID" : filterChannel,
          author.isEmpty() ? "Author ID" : author,
          EVENTS[event],
          DATES[period],
          "Reset filters"
        },
        i -> {
          switch (i) {
            case 0:
            case 1:
              NativeDialogs.prompt(
                  activity,
                  i == 0 ? "Channel ID" : "Author ID",
                  "Leave blank to match all messages.",
                  i == 0 ? filterChannel : author,
                  64,
                  "Apply",
                  "Clear",
                  value -> {
                    if (i == 0) filterChannel = value.toUpperCase(Locale.ROOT);
                    else author = value.toUpperCase(Locale.ROOT);
                    resetPage();
                    return null;
                  });
              break;
            case 2:
              choose(
                  "Event",
                  EVENTS,
                  n -> {
                    event = n;
                    resetPage();
                  });
              break;
            case 3:
              choose(
                  "Capture date",
                  DATES,
                  n -> {
                    period = n;
                    resetPage();
                  });
              break;
            default:
              filterChannel = author = "";
              event = period = 0;
              resetPage();
          }
        });
  }

  private void storage(List<Object> items) throws ReflectiveOperationException {
    int days = Archive.days(scope), limit = Archive.limit(scope);
    Set<String> ids = Archive.exclusions(scope);
    session.section(items, "Retention");
    row(
        items,
        "age",
        "calendar",
        "Keep history for",
        days == 1 ? "1 day" : days + " days",
        () ->
            choose(
                "Keep history for",
                new String[] {"1 day", "7 days", "30 days", "90 days"},
                i -> configure(AGES[i], limit, ids)));
    row(
        items,
        "limit",
        "archive",
        "Edited or deleted messages",
        String.format(Locale.getDefault(), "%,d messages", limit),
        () ->
            choose(
                "Message limit",
                new String[] {"100 messages", "500 messages", "1,000 messages", "2,000 messages"},
                i -> configure(days, LIMITS[i], ids)));
    row(
        items,
        "about",
        "info",
        "How storage works",
        null,
        () ->
            info(
                "Local storage",
                "Slick keeps the first saved version and up to 19 recent records within the"
                    + " retention period. It also keeps up to 1,000 ordinary messages"
                    + " separately."));
    session.section(items, "Excluded channels");
    row(
        items,
        "add",
        "channel",
        "Exclude a channel",
        "Enter a channel ID",
        () ->
            NativeDialogs.prompt(
                activity,
                "Exclude a channel",
                "Messages from this channel will no longer be saved.",
                "",
                64,
                "Continue",
                null,
                value -> {
                  String id = value.toUpperCase(Locale.ROOT);
                  if (!id.matches("[CDG][A-Z0-9]+")) return "Enter an ID starting with C, D or G";
                  exclude(id);
                  return null;
                }));
    for (String id : new TreeSet<>(ids))
      row(
          items,
          "allow_" + id,
          "eye_closed",
          id,
          "Resume logging",
          () ->
              confirm(
                  "Resume logging in " + id + "?",
                  "New messages will be saved on this device.",
                  "Resume",
                  () -> {
                    Set<String> selected = new HashSet<>(ids);
                    selected.remove(id);
                    configure(days, limit, selected);
                  }));
  }

  private void configure(int days, int limit, Set<String> ids) {
    Runnable save =
        () ->
            Archive.configure(
                scope,
                days,
                limit,
                ids,
                ok ->
                    deliver(() -> {
                      if (!ok) info("Local storage", "Could not update local history.");
                    }));
    if (days < Archive.days(scope) || limit < Archive.limit(scope))
      confirm(
          "Reduce history limits?",
          "This permanently removes records outside the new limit.",
          "Apply",
          save);
    else save.run();
  }

  private void exclude(String id) {
    confirm(
        "Exclude " + id + "?",
        "Remove this channel’s saved history and stop logging it on this device.",
        "Exclude",
        () -> {
          Set<String> ids = new HashSet<>(Archive.exclusions(scope));
          ids.add(id);
          Archive.configure(scope, Archive.days(scope), Archive.limit(scope), ids, this::finish);
        });
  }

  private void finish(boolean ok) {
    deliver(() -> {
      if (!ok) info("Local history", "Could not update local history.");
      else if (page.equals("revisions")) activity.finish();
    });
  }
}
