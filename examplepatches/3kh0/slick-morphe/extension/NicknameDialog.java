package slick.android;

import android.content.Context;
import android.view.MenuItem;

final class NicknameDialog {
  static void show(Context context, String key, MenuItem item) {
    String alias = Settings.preferences.getString(key, "");
    NativeDialogs.prompt(
        context,
        item.getTitle().toString(),
        "Only you can see this nickname in this workspace.",
        alias,
        32,
        "Save",
        alias.isEmpty() ? null : "Remove",
        value -> {
          MessageActions.save(key, item, value);
          return null;
        });
  }
}
