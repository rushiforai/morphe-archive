package fr.josselinonduty.snapchat.tools;

import fr.josselinonduty.snapchat.Loc;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.graphics.Color;
import android.text.InputType;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import fr.josselinonduty.snapchat.ui.BC;

/** Per-conversation native actions dialog: clear history, inspect vault, inspect chat id. */
public final class ConversationToolboxDialog {
    private ConversationToolboxDialog() {}

    public static void show(final Activity activity) {
        if (activity == null || activity.isFinishing()) return;
        Context c = activity;
        LinearLayout box = BC.vertical(c);
        box.setPadding(BC.dp(c, 18f), BC.dp(c, 10f), BC.dp(c, 18f), BC.dp(c, 4f));
        TextView hint = BC.text(c, NativeSender.knownConversationsHint(), 11.5f, BC.dim());
        hint.setMaxLines(4);
        box.addView(hint);
        final EditText input = new EditText(c);
        input.setHint(Loc.t("Chat name from your chat list"));
        input.setSingleLine(true);
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
        input.setTextColor(BC.text());
        input.setHintTextColor(BC.faint());
        input.setPadding(BC.dp(c, 12f), BC.dp(c, 10f), BC.dp(c, 12f), BC.dp(c, 10f));
        box.addView(input, BC.margins(BC.lp(ViewGroup.LayoutParams.MATCH_PARENT, BC.dp(c, 44f)), 0, BC.dp(c, 10f), 0, 0));
        TextView note = BC.text(c, "Clear chat calls ConversationManager.clearConversationHistory natively. Message vault opens the local log viewer.", 11.5f, BC.faint());
        note.setPadding(0, BC.dp(c, 2f), 0, 0);
        box.addView(note);
        AlertDialog dialog = new AlertDialog.Builder(activity, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setTitle(Loc.t("Conversation toolbox"))
                .setView(box)
                .setPositiveButton(Loc.t("Clear chat"), null)
                .setNeutralButton(Loc.t("Message vault"), null)
                .setNegativeButton(Loc.t("Cancel"), null)
                .create();
        dialog.setOnShowListener(d -> {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
                String name = input.getText().toString().trim();
                if (name.isEmpty()) {
                    Toast.makeText(activity, Loc.t("Enter a chat name"), Toast.LENGTH_SHORT).show();
                    return;
                }
                String immediate = NativeSender.clearChat(name, (ok, msg) -> {
                    try {
                        activity.runOnUiThread(() -> Toast.makeText(activity,
                                ok ? Loc.t("Cleared ") + name : Loc.t("Failed: ") + msg, Toast.LENGTH_LONG).show());
                    } catch (Throwable ignored) {
                    }
                });
                if (immediate != null) {
                    Toast.makeText(activity, Loc.t(immediate), Toast.LENGTH_LONG).show();
                } else {
                    Toast.makeText(activity, Loc.t("Clear requested for ") + name, Toast.LENGTH_SHORT).show();
                    dialog.dismiss();
                }
            });
            dialog.getButton(AlertDialog.BUTTON_NEUTRAL).setOnClickListener(v -> {
                dialog.dismiss();
                try {
                    new MessageVaultDialog(activity).show();
                } catch (Throwable ignored) {
                }
            });
        });
        dialog.show();
    }
}
