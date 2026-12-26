package slick.android;

import android.app.Dialog;
import android.content.Context;
import android.content.DialogInterface;
import android.view.View;
import android.view.WindowManager;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.TextView;
import java.util.function.Function;

final class NativeDialogs {
  static Dialog show(
      Context context,
      String title,
      CharSequence message,
      String[] items,
      DialogInterface.OnClickListener selection,
      String positive,
      DialogInterface.OnClickListener confirm,
      String negative,
      DialogInterface.OnClickListener cancel) {
    return open(
        context, title, message, items, selection, positive, confirm, negative, cancel, null, null);
  }

  // Use Slack's complete rename layout. Only the callbacks and text belong to Slick.
  static void prompt(
      Context context,
      String title,
      String description,
      String value,
      int maxLength,
      String positive,
      String neutral,
      Function<String, String> submit) {
    View view =
        View.inflate(context, Settings.identifier(context, "rename_dialog", "layout"), null);
    EditText field = view.findViewById(Settings.identifier(context, "name_entry", "id"));
    TextView hint = view.findViewById(Settings.identifier(context, "rename_description", "id"));
    hint.setText(description);
    field.setFilters(
        new android.text.InputFilter[] {new android.text.InputFilter.LengthFilter(maxLength)});
    field.setText(value);
    field.setSelection(field.length());
    field.setImeOptions(EditorInfo.IME_ACTION_DONE);
    Dialog dialog =
        open(context, title, null, null, null, positive, null, "Cancel", null, view, neutral);
    View save = dialog.findViewById(android.R.id.button1);
    save.setOnClickListener(v -> {
      String error = submit.apply(field.getText().toString().trim());
      if (error == null) dialog.dismiss();
      else field.setError(error);
    });
    if (neutral != null)
      dialog
          .findViewById(android.R.id.button3)
          .setOnClickListener(v -> {
            field.setText("");
            save.performClick();
          });
    field.setOnEditorActionListener(
        (v, id, event) -> id == EditorInfo.IME_ACTION_DONE && save.performClick());
    dialog
        .getWindow()
        .setSoftInputMode(
            WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_VISIBLE
                | WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
    field.requestFocus();
    field.post(() ->
        context
            .getSystemService(android.view.inputmethod.InputMethodManager.class)
            .showSoftInput(field, 0));
  }

  private static Dialog open(
      Context context,
      String title,
      CharSequence message,
      String[] items,
      DialogInterface.OnClickListener selection,
      String positive,
      DialogInterface.OnClickListener confirm,
      String negative,
      DialogInterface.OnClickListener cancel,
      View content,
      String neutral) {
    try {
      Class<?> type =
          Class.forName("com.google.android.material.dialog.MaterialAlertDialogBuilder");
      int theme =
          content != null
              ? 0
              : Settings.identifier(context, "ThemeOverlay.SlackKit.M3.Dialog.Alert", "style");
      Object builder = type.getConstructor(Context.class, int.class).newInstance(context, theme);
      Object p = Host.get(builder, "P");
      Object[] fields = {
        "mTitle",
        title,
        "mMessage",
        message,
        "mItems",
        items,
        "mOnClickListener",
        selection,
        "mPositiveButtonText",
        positive,
        "mPositiveButtonListener",
        confirm,
        "mNegativeButtonText",
        negative,
        "mNegativeButtonListener",
        cancel
      };
      for (int i = 0; i < fields.length; i += 2) Host.set(p, (String) fields[i], fields[i + 1]);
      if (content != null) Host.set(p, "mView", content);
      if (neutral != null) Host.set(p, "mNeutralButtonText", neutral);
      Dialog d = (Dialog) type.getMethod("create").invoke(builder);
      d.show();
      return d;
    } catch (ReflectiveOperationException | RuntimeException e) {
      android.util.Log.e("Slick", "Native dialog unavailable", e);
      // Keep settings/restart accessible if a retained host contract fails.
      android.app.AlertDialog.Builder b =
          new android.app.AlertDialog.Builder(context)
              .setTitle(title)
              .setPositiveButton(positive, confirm)
              .setNegativeButton(negative, cancel);
      if (content != null) return b.setView(content).setNeutralButton(neutral, null).show();
      return (items != null ? b.setItems(items, selection) : b.setMessage(message)).show();
    }
  }
}
