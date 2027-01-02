package app.lowmist.extension.telegramx.names;

import android.app.Activity;
import android.app.AlertDialog;
import android.text.InputType;
import android.view.WindowManager;
import android.widget.EditText;
import android.widget.FrameLayout;

import androidx.annotation.Nullable;

import app.lowmist.extension.telegramx.tdlib.ChatStore;
import app.lowmist.extension.telegramx.tdlib.ChatStore.ChatInfo;
import app.morphe.extension.shared.ResourceUtils;
import app.morphe.extension.shared.ui.Dim;

final class CustomNameDialog {

    private CustomNameDialog() {
    }

    /**
     * @param onChanged Called after the user changed the name.
     */
    static void show(Activity activity, long chatId, @Nullable Runnable onChanged) {
        String customName = CustomNames.get(chatId);
        String originalName = getOriginalName(chatId);

        EditText input = new EditText(activity);
        input.setSingleLine(true);
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
        input.setHint(originalName);
        input.setText(customName != null ? customName : originalName);
        input.setSelection(0, input.length());

        FrameLayout layout = new FrameLayout(activity);
        layout.setPadding(Dim.dp(20), Dim.dp(8), Dim.dp(20), 0);
        layout.addView(input);

        AlertDialog.Builder builder = new AlertDialog.Builder(activity)
                .setTitle(ResourceUtils.getString("lowmist_custom_name"))
                .setMessage(ResourceUtils.getString("lowmist_custom_name_message"))
                .setView(layout)
                .setNegativeButton(android.R.string.cancel, null)
                .setPositiveButton(android.R.string.ok, (dialog, button) -> {
                    String name = input.getText().toString().trim();
                    // Saving the original name would keep it after the channel changes its name.
                    save(chatId, name.equals(originalName) ? "" : name, onChanged);
                });

        if (customName != null) {
            builder.setNeutralButton(
                    ResourceUtils.getString("lowmist_custom_name_remove"),
                    (dialog, button) -> save(chatId, "", onChanged)
            );
        }

        AlertDialog dialog = builder.create();
        if (dialog.getWindow() != null) {
            dialog.getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_VISIBLE);
        }
        dialog.show();
        input.requestFocus();
    }

    private static void save(long chatId, String name, @Nullable Runnable onChanged) {
        CustomNames.set(chatId, name);
        if (onChanged != null) onChanged.run();
    }

    private static String getOriginalName(long chatId) {
        for (int clientId : ChatStore.getClientsWithChat(chatId)) {
            ChatInfo chat = ChatStore.get(clientId, chatId);
            if (chat != null) return chat.title;
        }
        return "";
    }
}
