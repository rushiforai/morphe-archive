package slick.tests;

import android.app.*;
import android.content.*;
import android.os.Bundle;
import android.view.View;
import android.widget.*;
import java.util.*;

public final class Plugins extends Instrumentation {
  public static class Row {
    public TextView messageTime, count;
    public boolean isPendingEdit, isHidden, isBotOrSlackBot;
    public String id = "U123",
        userId = id,
        ts = "123.44",
        channelId = "C123",
        threadTs = "",
        messageText = "raw *text*",
        tz = "Pacific/Kiritimati";
    public Object user = this, loggedInTeam = this, viewModel = this;
    public List<Row> reactions = Collections.singletonList(this);
    public List<String> users = Arrays.asList("U1", "U2", "U1");
  }

  @Override
  public void onCreate(Bundle args) {
    start();
  }

  private static void check(boolean b, String what) {
    if (!b) throw new AssertionError(what);
  }

  @Override
  public void onStart() {
    Bundle result = new Bundle();
    try {
      Activity activity =
          startActivitySync(
              new Intent()
                  .setClassName("com.Slack", "slack.features.applanding.AppLandingActivity")
                  .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
      waitForIdleSync();
      logger(activity);
      profile(activity);

      runOnMainSync(() -> {
        try {
          test(activity);
        } catch (Throwable t) {
          result.putString("failure", android.util.Log.getStackTraceString(t));
        }
      });
    } catch (Throwable t) {
      result.putString("failure", android.util.Log.getStackTraceString(t));
    }
    finish(result.containsKey("failure") ? 0 : Activity.RESULT_OK, result);
  }

  private static Object archive(String name, Object... args) throws Exception {
    for (var method : Class.forName("slick.android.Archive").getDeclaredMethods()) {
      if (!method.getName().equals(name)) continue;
      method.setAccessible(true);
      return method.invoke(null, args);
    }
    throw new AssertionError(name);
  }

  private static Object await(String name, Object... args) throws Exception {
    var future = new java.util.concurrent.CompletableFuture<Object>();
    Object[] parameters = Arrays.copyOf(args, args.length + 1);
    parameters[args.length] = (java.util.function.Consumer<Object>) future::complete;
    archive(name, parameters);
    return future.get(10, java.util.concurrent.TimeUnit.SECONDS);
  }

  private static Object fieldValue(Object object, String name) throws Exception {
    var field = object.getClass().getDeclaredField(name);
    field.setAccessible(true);
    return field.get(object);
  }

  private void logger(Activity activity) throws Exception {
    String scope = "T1:U1", other = "T2:U1";
    archive("save", scope, "C1", "1", "U2", "First 100%", "Received", "");
    for (int i = 1; i <= 25; i++)
      archive("save", scope, "C1", "1", "U2", "Draft " + i, "Observed", "");
    archive("save", scope, "C1", "1", "U2", "Draft 25", "Observed", "");
    archive("save", other, "C1", "1", "U2", "Private", "Received", "");
    archive("save", scope, "D2", "1", "U3", "Gone", "Received", "");
    archive("save", scope, "D2", "1", "", null, "Deleted", null);
    List<?> matches = (List<?>) await("find", scope, "first 100%", "C1", "U2", 0L, "Edited", 0);
    check(
        matches.size() == 1 && "Draft 25".equals(fieldValue(matches.get(0), "text")),
        "search previous revisions");
    List<?> timeline = (List<?>) await("timeline", scope, "C1", "1");
    check(
        timeline.size() == 20 && "First 100%".equals(fieldValue(timeline.get(0), "text")),
        "retain first capture");
    check(
        ((List<?>) await("find", scope, "", "D2", "U3", 0L, "Deleted", 0)).size() == 1,
        "deletion fallback");
    check(
        ((List<?>) await("find", scope, "", "", "", System.currentTimeMillis() + 10000, "", 0))
            .isEmpty(),
        "date filter");
    var diff =
        Class.forName("slick.android.HistoryDiff")
            .getDeclaredMethod("between", String.class, String.class, boolean.class);
    diff.setAccessible(true);
    var spans = (android.text.Spanned) diff.invoke(null, "Hello world", "Hello team", false);
    check(
        spans.getSpans(0, spans.length(), android.text.style.StrikethroughSpan.class).length == 1
            && spans.getSpans(0, spans.length(), android.text.style.UnderlineSpan.class).length
                == 1,
        "word diff");
    check(Class.forName("slack.features.settings.SettingsActivity") != null, "native history host");
    for (String page : new String[] {"log", "revisions", "storage", "activity"})
      check(
          activity.getResources().getIdentifier("slick_" + page + "_title", "string", "com.Slack")
              != 0,
          "history title " + page);
    check(Boolean.TRUE.equals(await("forget", scope, "C1", "1")), "delete one message");
    check(
        ((List<?>) await("find", scope, "", "", "", 0L, "", 0)).size() == 1,
        "preserve other channel");
    check(
        Boolean.TRUE.equals(await("configure", scope, 7, 100, Collections.singleton("D2"))),
        "configure exclusions");
    archive("save", scope, "D2", "2", "U3", "Excluded", "Received", "");
    check(
        ((List<?>) await("find", scope, "", "", "", 0L, "", 0)).isEmpty(),
        "purge and block excluded channel");
    var db = (android.database.sqlite.SQLiteDatabase) archive("database");
    long now = System.currentTimeMillis();
    db.execSQL(
        "WITH RECURSIVE n(x) AS (SELECT 1 UNION ALL SELECT x+1 FROM n WHERE x<101) INSERT INTO"
            + " log(scope,channel,ts,user,text,status,recorded,thread) SELECT ?, 'C3', x,"
            + " 'U1','Saved','Deleted',?,'' FROM n",
        new Object[] {scope, now});
    db.execSQL(
        "WITH RECURSIVE n(x) AS (SELECT 1 UNION ALL SELECT x+1 FROM n WHERE x<1001) INSERT INTO"
            + " log(scope,channel,ts,user,text,status,recorded,thread) SELECT ?, 'C4', x,"
            + " 'U1','Buffer','Received',?,'' FROM n",
        new Object[] {scope, now});
    db.execSQL(
        "INSERT INTO log(scope,channel,ts,user,text,status,recorded,thread) VALUES(?,"
            + " 'C5','9','U1','Expired','Deleted',?,'')",
        new Object[] {scope, now - 8 * 86400000L});
    check(
        ((List<?>) await("find", scope, "", "C3", "", 0L, "Deleted", 50)).size() == 50,
        "independent changed message limit and pagination");
    check(
        ((List<?>) await("find", scope, "", "C4", "", 0L, "Received", 950)).size() == 50,
        "ordinary message budget");
    check(((List<?>) await("find", scope, "Expired", "", "", 0L, "", 0)).isEmpty(), "expiry");
    check(
        ((List<?>) await("find", other, "", "", "", 0L, "", 0)).size() == 1, "workspace isolation");
  }

  public static class Account {
    public String user = "U0001";
    public Object team;
  }

  private static EditText editor(View view) {
    if (view instanceof EditText) return (EditText) view;
    if (view instanceof android.view.ViewGroup) {
      var group = (android.view.ViewGroup) view;
      for (int i = 0; i < group.getChildCount(); i++) {
        EditText child = editor(group.getChildAt(i));
        if (child != null) return child;
      }
    }
    return null;
  }

  public static class EditRow {
    public Object messageHeaderBinder = this, loggedInUser, pmo, itemView;
    public TextView messageText;
    public boolean fromHiddenUser;
    public String channelId = "D123", splitPosition = "STANDALONE";
    public Object before, after;

    public String getChannel() {
      return channelId;
    }

    public Object getPreviousMessage() {
      return before;
    }

    public Object getMessage() {
      return after;
    }
  }

  private void inlineEdit(Activity activity, Account account) throws Exception {
    var prefs = activity.getSharedPreferences("slick_mod_settings", 0);
    prefs.edit().putBoolean("message_logger", true).apply();
    var holder = new EditRow();
    holder.loggedInUser = account;
    var make =
        Class.forName("slack.model.Message$Companion")
            .getMethod(
                "newPendingMessage",
                String.class,
                String.class,
                String.class,
                String.class,
                String.class,
                Class.forName("slack.model.blockkit.RichTextItem"));
    holder.before = make.invoke(null, "U123", "sample", "D123", "hello", null, null);
    holder.after = make.invoke(null, "U123", "sample", "D123", "explode", null, null);
    String ts = "1735000000.123456";
    for (Object msg : new Object[] {holder.before, holder.after}) {
      var time = msg.getClass().getField("ts");
      time.setAccessible(true);
      time.set(msg, ts);
    }
    var edited = holder.after.getClass().getField("edited");
    edited.setAccessible(true);
    edited.set(
        holder.after,
        edited
            .getType()
            .getConstructor(String.class, String.class)
            .newInstance("U123", "1735000001.123456"));
    var state = Class.forName("slick.android.Host").getDeclaredMethod("messageState", Object.class);
    state.setAccessible(true);
    var persisted =
        Class.forName("slick.android.InlineHistory")
            .getDeclaredMethod(
                "persistedMessage", Object.class, String.class, Object.class, String.class);
    persisted.setAccessible(true);
    holder.pmo =
        persisted.invoke(null, holder.after, "sample", state.invoke(null, holder.after), "D123");
    archive("begin", holder);
    archive("changed", holder);
    String scope = "T001:U0001";
    check(
        ((List<?>) await("find", scope, "hello", "D123", "U123", 0L, "Edited", 0)).size() == 1,
        "capture live edit event");
    // Own edits can reach the view without a MessageChangedEvent. Seed only the original.
    check(Boolean.TRUE.equals(await("forget", scope, "D123", ts)), "reset edit event");
    archive("displayed", scope, "D123", holder.before, false);
    check(
        ((List<?>) await("find", scope, "hello", "D123", "U123", 0L, "Received", 0)).size() == 1,
        "capture displayed original");
    var bind =
        Class.forName("slick.android.InlineEdits")
            .getMethod("bind", Object.class, Object.class, Object.class);
    var layout =
        Class.forName("slack.widgets.messages.MessageLayout")
            .getConstructor(Context.class, android.util.AttributeSet.class);
    var failure = new java.util.concurrent.atomic.AtomicReference<Throwable>();
    runOnMainSync(() -> {
      try {
        // The signed-out landing activity lacks Slack's authenticated row inflater.
        Context context =
            new android.view.ContextThemeWrapper(activity, activity.getTheme()) {
              android.view.LayoutInflater inflater;

              @Override
              public Object getSystemService(String name) {
                if (!LAYOUT_INFLATER_SERVICE.equals(name)) return super.getSystemService(name);
                if (inflater == null) {
                  inflater = android.view.LayoutInflater.from(activity).cloneInContext(this);
                  inflater.setFactory2(
                      new android.view.LayoutInflater.Factory2() {
                        public View onCreateView(
                            View parent, String tag, Context c, android.util.AttributeSet attrs) {
                          return onCreateView(tag, c, attrs);
                        }

                        public View onCreateView(
                            String tag, Context c, android.util.AttributeSet attrs) {
                          boolean extensions =
                              tag.equals("slack.widgets.messages.MessageHeader")
                                  || tag.equals("slack.widgets.messages.MessageContentFooter");
                          if (!extensions && !tag.equals("slack.libraries.emoji.view.EmojiView"))
                            return null;
                          try {
                            return (View)
                                Class.forName(tag)
                                    .getConstructors()[0]
                                    .newInstance(
                                        c, attrs, extensions ? Collections.emptySet() : null);
                          } catch (Exception e) {
                            throw new IllegalStateException(e);
                          }
                        }
                      });
                }
                return inflater;
              }
            };
        holder.itemView = layout.newInstance(context, null);
        holder.messageText = new TextView(activity);
        bind.invoke(null, holder, holder, holder);
      } catch (Throwable error) {
        failure.set(error);
      }
    });
    if (failure.get() != null) throw new AssertionError(failure.get());
    await("find", scope, "", "", "", 0L, "", 0);
    waitForIdleSync();
    var content = (LinearLayout) fieldValue(holder.itemView, "content");
    var history = (TextView) content.getChildAt(0);
    check(
        history.getVisibility() == View.VISIBLE
            && "hello (edited)".contentEquals(history.getText()),
        "previous text in Slack message layout");
    check(
        ((List<?>) await("find", scope, "explode", "D123", "U123", 0L, "Edited", 0)).size() == 1,
        "capture displayed edit without RTM");
    runOnMainSync(() -> {
      try {
        bind.invoke(null, holder, holder, holder);
        holder.fromHiddenUser = true;
        bind.invoke(null, holder, holder, holder);
      } catch (Exception e) {
        failure.set(e);
      }
    });
    await("find", scope, "", "", "", 0L, "", 0);
    waitForIdleSync();
    check(
        failure.get() == null && history.getVisibility() == View.GONE && history.length() == 0,
        "recycled holder drops stale history");
    prefs.edit().putBoolean("message_logger", false).apply();
  }

  private void profile(Activity activity) throws Exception {
    var prefs = activity.getSharedPreferences("slick_mod_settings", 0);
    Account account = new Account();
    Class<?> team = Class.forName("slack.foundation.identity.TeamId");
    account.team =
        java.lang.reflect.Proxy.newProxyInstance(
            team.getClassLoader(), new Class[] {team}, (p, m, a) -> "T001");
    inlineEdit(activity, account);
    var profile =
        Class.forName("slick.android.MessageActions")
            .getMethod("profile", View.class, String.class, Object.class);
    Class<?> type = Class.forName("slack.uikit.components.pageheader.SKToolbar");
    String key = "nickname:T001:U002";
    android.view.MenuItem[] item = new android.view.MenuItem[1];
    android.view.Menu[] menu = new android.view.Menu[1];
    try {
      prefs.edit().putBoolean("nicknames", true).apply();
      runOnMainSync(() -> {
        try {
          View toolbar =
              (View)
                  type.getConstructor(Context.class, android.util.AttributeSet.class)
                      .newInstance(activity, null);
          int resource =
              activity.getResources().getIdentifier("user_profile_menu", "menu", "com.Slack");
          type.getMethod("inflateMenu", int.class).invoke(toolbar, resource);
          menu[0] = (android.view.Menu) type.getMethod("getMenu").invoke(toolbar);
          int size = menu[0].size();
          profile.invoke(null, toolbar, "U002", account);
          profile.invoke(null, toolbar, "U002", account);
          check(menu[0].size() == size + 1, "single nickname action");
          for (int i = 0; i < menu[0].size(); i++) {
            var entry = menu[0].getItem(i);
            if ("Set nickname".equals(entry.getTitle())) item[0] = entry;
          }
          check(item[0] != null && item[0].isVisible(), "profile nickname action");
          menu[0].performIdentifierAction(item[0].getItemId(), 0);
        } catch (Exception e) {
          throw new RuntimeException(e);
        }
      });
      waitForIdleSync();
      runOnMainSync(() -> {
        var windows = android.view.inspector.WindowInspector.getGlobalWindowViews();
        View dialog = windows.get(windows.size() - 1);
        check(
            editor(dialog).getId()
                == activity.getResources().getIdentifier("name_entry", "id", "com.Slack"),
            "native Slack rename form");
        editor(dialog).setText("Test name");
        dialog.findViewById(android.R.id.button1).performClick();
      });
      waitForIdleSync();
      check("Test name".equals(prefs.getString(key, null)), "save nickname");
      check("Edit nickname".contentEquals(item[0].getTitle()), "edit nickname menu");
      runOnMainSync(() -> menu[0].performIdentifierAction(item[0].getItemId(), 0));
      waitForIdleSync();
      runOnMainSync(() -> {
        var windows = android.view.inspector.WindowInspector.getGlobalWindowViews();
        windows.get(windows.size() - 1).findViewById(android.R.id.button3).performClick();
      });
      waitForIdleSync();
      check(!prefs.contains(key), "remove nickname");
    } finally {
      prefs.edit().remove("nicknames").remove(key).apply();
    }
  }

  private static void choose(String label) {
    List<View> windows = android.view.inspector.WindowInspector.getGlobalWindowViews();
    ListView list = windows.get(windows.size() - 1).findViewById(android.R.id.list);
    if (list == null) list = findList(windows.get(windows.size() - 1));
    for (int i = 0; i < list.getCount(); i++) {
      if (label.equals(list.getItemAtPosition(i))) {
        list.performItemClick(null, i, i);
        return;
      }
    }
    throw new AssertionError(label);
  }

  private static ListView findList(View view) {
    if (view instanceof ListView) return (ListView) view;
    if (view instanceof android.view.ViewGroup) {
      var group = (android.view.ViewGroup) view;
      for (int i = 0; i < group.getChildCount(); i++) {
        ListView child = findList(group.getChildAt(i));
        if (child != null) return child;
      }
    }
    return null;
  }

  private void test(Activity a) throws Exception {
    SharedPreferences prefs = a.getSharedPreferences("slick_mod_settings", 0);
    String[] flags = {
      "counter", "clear_urls", "local_time", "nicknames", "copy_message", "copy_reacted"
    };
    Map<String, ?> saved = prefs.getAll();
    String alias = "nickname:U123:U123";
    try {
      for (String flag : flags) {
        prefs.edit().putBoolean(flag, true).apply();
        check(
            (boolean)
                Class.forName("slick.android.Settings")
                    .getMethod("enabled", String.class)
                    .invoke(null, flag),
            flag);
      }
      Class<?> composer = Class.forName("slick.android.Composer");
      Class<?> field = Class.forName("slack.services.slacktextview.SlackTextView");
      EditText input =
          (EditText)
              field
                  .getConstructor(Context.class, android.util.AttributeSet.class)
                  .newInstance(a, null);
      a.addContentView(input, new FrameLayout.LayoutParams(-1, -2));
      Class<?> style = Class.forName("androidx.compose.ui.text.TextStyle");
      var apply =
          Class.forName("slack.services.composer.widgets.v2.ComposerUiKt")
              .getMethod("applyStyle", field, style);
      Object defaultStyle = style.getField("Default").get(null);
      apply.invoke(null, input, defaultStyle);
      apply.invoke(null, input, defaultStyle);
      int bottom = input.getCompoundPaddingBottom();
      input.setText("Hi 🌎");
      check(input.getCompoundPaddingBottom() == bottom, "no extra counter row");
      var counter = input.getCompoundDrawablesRelative()[2];
      check(counter != null, "Compose input hook installed");
      var label = counter.getClass().getDeclaredField("label");
      label.setAccessible(true);
      check("4".equals(label.get(counter)), "Unicode count");
      input.measure(
          View.MeasureSpec.makeMeasureSpec(760, View.MeasureSpec.EXACTLY),
          View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
      input.layout(0, 0, input.getMeasuredWidth(), input.getMeasuredHeight());
      var visible =
          android.graphics.Bitmap.createBitmap(
              input.getWidth(), input.getHeight(), android.graphics.Bitmap.Config.ARGB_8888);
      var hidden =
          android.graphics.Bitmap.createBitmap(
              input.getWidth(), input.getHeight(), android.graphics.Bitmap.Config.ARGB_8888);
      input.draw(new android.graphics.Canvas(visible));
      counter.setAlpha(0);
      input.draw(new android.graphics.Canvas(hidden));
      int ink = 0;
      int left =
          input.getLayoutDirection() == View.LAYOUT_DIRECTION_RTL
              ? 0
              : input.getWidth() - input.getCompoundPaddingRight();
      for (int y = 0; y < input.getHeight(); y++) {
        for (int x = left; x < left + counter.getBounds().width() + input.getPaddingEnd(); x++)
          if (visible.getPixel(x, y) != hidden.getPixel(x, y)) ink++;
      }
      check(ink > 30, "counter pixels visible at end of draft: " + ink);
      input.setText("");
      check(input.getCompoundDrawablesRelative()[2] == null, "empty count hidden");
      ClipboardManager clip = a.getSystemService(ClipboardManager.class);
      String raw = "https://example.org/?q=a%20b&utm_source=test#ok";
      clip.setPrimaryClip(ClipData.newPlainText("test", raw));
      input.setSelection(0);
      input.onTextContextMenuItem(android.R.id.paste);
      check(
          input.getText().toString().equals("https://example.org/?q=a%20b#ok"),
          "paste: " + input.getText());
      check(
          clip.getPrimaryClip().getItemAt(0).getText().toString().equals(raw),
          "clipboard unchanged");
      var clean = composer.getDeclaredMethod("clean", String.class);
      clean.setAccessible(true);
      for (String url :
          new String[] {
            "https://example.org/?sig=a&utm_medium=1",
            "https://example.org/?si=a",
            "`" + raw + "`",
            "https://youtube.com/playlist?si=abc"
          }) check(url.equals(clean.invoke(null, url)), "preserve " + url);
      check(
          "https://youtu.be/X?t=13".equals(clean.invoke(null, "https://youtu.be/X?si=abc&t=13")),
          "YouTube");
      Row row = new Row();
      row.messageTime = new TextView(a);
      row.messageTime.setText("10:30");
      prefs.edit().putString(alias, "Test").apply();
      var header =
          Class.forName("slick.android.Features")
              .getMethod("header", Object.class, Object.class, Object.class);
      header.invoke(null, row, row, row);
      header.invoke(null, row, row, row);
      String text = row.messageTime.getText().toString();
      check(text.matches("10:30 · Test · .+"), "nickname and local time: " + text);
      prefs.edit().putBoolean("copy_message", false).apply();
      header.invoke(null, row, row, row);
      check(!row.messageTime.hasOnClickListeners(), "nicknames alone leave timestamps alone");
      prefs.edit().putBoolean("copy_message", true).apply();
      header.invoke(null, row, row, row);
      check(row.messageTime.hasOnClickListeners(), "message actions");
      row.messageTime.performClick();
      choose("Copy raw message");
      check(
          row.messageText.contentEquals(clip.getPrimaryClip().getItemAt(0).getText()),
          "copy raw message");
      row.messageTime.performClick();
      choose("Copy channel ID");
      check(
          row.channelId.contentEquals(clip.getPrimaryClip().getItemAt(0).getText()),
          "copy channel");
      Row otherTeam = new Row();
      otherTeam.id = "T456";
      row.loggedInTeam = otherTeam;
      header.invoke(null, row, row, row);
      check(
          !row.messageTime.getText().toString().contains("Test"), "nickname isolated to workspace");
      row.tz = java.time.ZoneId.systemDefault().getId();
      header.invoke(null, row, row, row);
      check("10:30".contentEquals(row.messageTime.getText()), "same timezone hidden");
      row.isHidden = true;
      header.invoke(null, row, row, row);
      check(
          "10:30".contentEquals(row.messageTime.getText())
              && !row.messageTime.hasOnClickListeners(),
          "recycled header");
      row.count = new TextView(a);
      FrameLayout chip = new FrameLayout(a);
      chip.addView(row.count);
      chip.setOnClickListener(v -> v.setSelected(true));
      var bind = Class.forName("slick.android.Reactors").getMethod("bind", Object.class);
      bind.invoke(null, row);
      check(row.count.isLongClickable(), "copy reacted");
      row.count.performClick();
      check(chip.isSelected(), "reaction tap preserved");
      row.count.performLongClick();
      choose("Copy Slack mentions");
      check(
          "<@U1> <@U2>".contentEquals(clip.getPrimaryClip().getItemAt(0).getText()),
          "copy unique reactors");
      row.reactions = Collections.emptyList();
      bind.invoke(null, row);
      check(!row.count.isClickable() && !row.count.isLongClickable(), "recycled count");
    } finally {
      var edit = prefs.edit();
      for (String flag : flags) {
        if (saved.containsKey(flag)) edit.putBoolean(flag, (boolean) saved.get(flag));
        else edit.remove(flag);
      }
      edit.putString(alias, (String) saved.get(alias)).commit();
    }
  }
}
