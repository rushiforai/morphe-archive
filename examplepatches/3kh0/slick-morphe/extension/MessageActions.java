package slick.android;

import android.app.AlertDialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.WeakHashMap;

public final class MessageActions {
  private static final Map<View, Boolean> targets = new WeakHashMap<>();
  private static final Map<View, Boolean> counts = new WeakHashMap<>();

  static void reset(TextView time) {
    if (targets.remove(time) != null) {
      time.setOnClickListener(null);
      time.setClickable(false);
    }
  }

  static String bind(TextView time, Object metadata, Object binding, Object user)
      throws ReflectiveOperationException {
    boolean names = Settings.enabled("nicknames"), copy = Settings.enabled("copy_message");
    if (!names && !copy) return "";
    String id = Host.string(user, "id");
    if (id.isEmpty()) id = Host.string(metadata, "userId");
    String team = Host.string(Host.get(binding, "loggedInTeam"), "id");
    String key = names && !team.isEmpty() && !id.isEmpty() ? "nickname:" + team + ":" + id : null;
    String alias = key == null ? "" : Settings.preferences.getString(key, "");
    Map<String, String> options = new LinkedHashMap<>();

    if (copy) {
      options.put("Copy raw message", Host.string(metadata, "messageText"));
      options.put("Copy user ID", id);
      options.put("Copy channel ID", Host.string(metadata, "channelId"));
      options.put("Copy message timestamp", Host.string(metadata, "ts"));
      options.put("Copy thread timestamp", Host.string(metadata, "threadTs"));
      options.values().removeIf(""::equals);
    }
    if (!options.isEmpty() && !time.hasOnClickListeners()) {
      targets.put(time, true);
      time.setOnClickListener(v -> {
        Context context = v.getContext();
        String[] labels = options.keySet().toArray(new String[0]);
        new AlertDialog.Builder(context)
            .setItems(labels, (d, i) -> copy(context, options.get(labels[i])))
            .show();
      });
    }
    return alias.isEmpty() ? "" : " · " + alias;
  }

  private static final int NICKNAME = View.generateViewId();

  public static void profile(View toolbar, String user, Object account) {
    if (!Settings.enabled("nicknames") || user == null || user.isEmpty()) return;
    try {
      String team = Accounts.scope(account).split(":", 2)[0];
      String key = "nickname:" + team + ":" + user;
      Menu menu = (Menu) toolbar.getClass().getMethod("getMenu").invoke(toolbar);
      Context context = toolbar.getContext();
      MenuItem copy = menu.findItem(Settings.identifier(context, "action_copy_display_name", "id"));
      if (menu.findItem(NICKNAME) != null) menu.removeItem(NICKNAME);
      MenuItem item =
          menu.add(
              copy == null ? Menu.NONE : copy.getGroupId(),
              NICKNAME,
              copy == null ? Menu.NONE : copy.getOrder(),
              title(key));
      item.setShowAsAction(MenuItem.SHOW_AS_ACTION_NEVER);
      item.setOnMenuItemClickListener(clicked -> {
        NicknameDialog.show(context, key, clicked);
        return true;
      });
    } catch (ReflectiveOperationException | RuntimeException e) {
      android.util.Log.e("Slick", "Cannot add profile nickname action", e);
    }
  }

  private static String title(String key) {
    return Settings.preferences.contains(key) ? "Edit nickname" : "Set nickname";
  }

  static void save(String key, MenuItem item, String value) {
    Settings.preferences.edit().putString(key, value.isEmpty() ? null : value).apply();
    item.setTitle(title(key));
  }

  static void reactions(TextView count, java.util.Set<String> ids) {
    Boolean forward = counts.remove(count);
    if (forward != null) {
      if (forward) {
        count.setOnClickListener(null);
        count.setClickable(false);
      }
      count.setOnLongClickListener(null);
      count.setLongClickable(false);
    }
    if (!Settings.enabled("copy_reacted") || ids.isEmpty() || count.isLongClickable()) return;
    // Long-clickable children consume taps too. Preserve the parent chip's ordinary action.
    boolean relay = !count.isClickable() && !count.hasOnClickListeners();
    counts.put(count, relay);
    if (relay)
      count.setOnClickListener(v -> {
        android.view.ViewParent parent = v.getParent();
        while (parent instanceof View) {
          View chip = (View) parent;
          if (chip.isClickable()) {
            if (chip.isEnabled()) chip.performClick();
            return;
          }
          parent = parent.getParent();
        }
      });
    count.setOnLongClickListener(v -> {
      Context context = v.getContext();
      new AlertDialog.Builder(context)
          .setTitle("Reaction participants")
          .setItems(
              new String[] {"Copy user IDs", "Copy Slack mentions"},
              (d, i) ->
                  copy(
                      context,
                      i == 0 ? String.join(", ", ids) : "<@" + String.join("> <@", ids) + ">"))
          .show();
      return true;
    });
  }

  private static void copy(Context context, String text) {
    context
        .getSystemService(ClipboardManager.class)
        .setPrimaryClip(ClipData.newPlainText("Slack", text));
  }
}
