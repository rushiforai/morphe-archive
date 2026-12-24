package fr.josselinonduty.snapchat.tools;

import fr.josselinonduty.snapchat.Loc;
import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.text.InputType;
import android.view.Gravity;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import fr.josselinonduty.snapchat.Prefs;
import fr.josselinonduty.snapchat.ui.Ui;

/**
 * Experimental native chat sender: sends a text message through Snapchat's own
 * ConversationManager instead of Snap Web. Needs (1) the ConversationManager hook captured (open a
 * chat / chat list once) and (2) the recipient's conversation title learned from the chat list.
 */
public final class NativeSendDialog extends Dialog {
    private final Activity activity;
    private EditText recipientField;
    private EditText messageField;
    private TextView status;

    public NativeSendDialog(Activity activity) {
        super(activity, android.R.style.Theme_Translucent_NoTitleBar);
        this.activity = activity;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        Window window = getWindow();
        if (window != null) {
            window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            window.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            window.setGravity(Gravity.CENTER);
            window.addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
            WindowManager.LayoutParams lp = window.getAttributes();
            lp.dimAmount = 0.6f;
            window.setAttributes(lp);
            window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
        }
        buildUi();
        refreshStatus();
    }

    private EditText field(Context c, String hint, String value, int lines) {
        EditText e = new EditText(c);
        e.setHint(Loc.t(hint));
        e.setText(value == null ? Loc.t("") : value);
        e.setHintTextColor(Ui.textSecondary(c));
        e.setTextColor(Ui.textPrimary(c));
        e.setTextSize(android.util.TypedValue.COMPLEX_UNIT_SP, 14f);
        e.setInputType(InputType.TYPE_CLASS_TEXT | (lines > 1 ? InputType.TYPE_TEXT_FLAG_MULTI_LINE : 0));
        e.setSingleLine(lines <= 1);
        e.setMinLines(lines);
        e.setBackground(Ui.rounded(Ui.themeMode() == 0 ? 0x18000000 : 0x1AFFFFFF, Ui.dpf(c, 12f), Ui.stroke(c), Ui.dpf(c, 1f)));
        e.setPadding(Ui.dp(c, 12f), Ui.dp(c, 10f), Ui.dp(c, 12f), Ui.dp(c, 10f));
        return e;
    }

    private void buildUi() {
        Context c = getContext();
        FrameLayout outer = new FrameLayout(c);
        int pad = Ui.dp(c, 12f);
        outer.setPadding(pad, pad, pad, pad);

        LinearLayout panel = Ui.vertical(c);
        panel.setBackground(Ui.panelBackground(c));
        panel.setPadding(Ui.dp(c, 16f), Ui.dp(c, 14f), Ui.dp(c, 16f), Ui.dp(c, 14f));
        panel.setElevation(Ui.dpf(c, 16f));

        LinearLayout header = Ui.horizontal(c);
        LinearLayout titles = Ui.vertical(c);
        titles.addView(Ui.title(c, "Native chat sender", 20f, Ui.textPrimary(c)));
        TextView sub = Ui.text(c, "Experimental · sends text via Snapchat's own ConversationManager (no Snap Web)", 11.5f, Ui.textSecondary(c), 0);
        sub.setPadding(0, Ui.dp(c, 3f), 0, 0);
        titles.addView(sub);
        header.addView(titles, Ui.lp(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView close = Ui.button(c, "Close", false);
        close.setOnClickListener(v -> dismiss());
        header.addView(close);
        panel.addView(header);

        TextView explain = Ui.text(c, "Recipient = a chat title Snapchat showed in your chat list (SnapTweaks learns titles as rows bind; open the chat list and scroll to that chat once). Text messages only, no snaps. The message goes through Snapchat's native send pipeline on your logged-in session.", 11.5f, Ui.textSecondary(c), 0);
        explain.setLineSpacing(Ui.dpf(c, 2f), 1.08f);
        explain.setPadding(0, Ui.dp(c, 8f), 0, Ui.dp(c, 8f));
        panel.addView(explain);

        recipientField = field(c, "Recipient chat title (e.g. the Friend or group name)", Prefs.getString(Prefs.AUTO_RECIPIENTS, "").split(",")[0].trim(), 1);
        panel.addView(recipientField, Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        messageField = field(c, "Message", Prefs.getString(Prefs.AUTO_MESSAGE, ""), 2);
        panel.addView(messageField, Ui.margins(Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT), 0, Ui.dp(c, 8f), 0, 0));

        TextView send = Ui.button(c, "Send via native app", true);
        send.setOnClickListener(v -> send());
        panel.addView(send, Ui.margins(Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, Ui.dp(c, 40f)), 0, Ui.dp(c, 10f), 0, 0));

        status = Ui.text(c, "", 12f, Ui.textSecondary(c), 0);
        status.setLineSpacing(Ui.dpf(c, 2f), 1.08f);
        status.setPadding(0, Ui.dp(c, 8f), 0, 0);
        panel.addView(status);

        outer.addView(panel, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        setContentView(outer);
    }

    private void refreshStatus() {
        String manager = NativeSender.isReady()
                ? "ConversationManager: captured"
                : "ConversationManager: not captured yet (open a chat or the chat list in Snapchat)";
        status.setText(manager + Loc.t("\n") + NativeSender.knownConversationsHint());
    }

    private void send() {
        String recipient = recipientField.getText() == null ? "" : recipientField.getText().toString().trim();
        String msg = messageField.getText() == null ? "" : messageField.getText().toString().trim();
        if (recipient.isEmpty()) {
            status.setText(Loc.t("Enter a recipient chat title."));
            return;
        }
        if (msg.isEmpty()) {
            status.setText(Loc.t("Enter a message."));
            return;
        }
        status.setText(Loc.t("Sending via native ConversationManager…"));
        String error = NativeSender.sendText(recipient, msg, new NativeSender.Listener() {
            @Override
            public void onResult(final boolean ok, final String message) {
                if (!isShowing()) return;
                status.setText((ok ? "OK: " : "Error: ") + message);
            }
        });
        if (error != null) {
            status.setText(Loc.t("Error: ") + error);
        }
    }
}
