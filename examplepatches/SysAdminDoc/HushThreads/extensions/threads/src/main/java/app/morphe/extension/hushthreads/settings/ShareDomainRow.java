/*
 * Copyright 2026 HushThreads contributors
 * https://github.com/SysAdminDoc/HushThreads
 */
package app.morphe.extension.hushthreads.settings;

import android.app.AlertDialog;
import android.content.Context;
import android.os.Bundle;
import android.preference.EditTextPreference;
import android.text.InputType;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;

import app.morphe.extension.hushthreads.misc.ShareDomain;
import app.morphe.extension.shared.L10n;
import app.morphe.extension.shared.Utils;

/**
 * The website post links open on when you copy or share them, right under the switch that cleans
 * those links. Its summary follows its text, whoever sets it: the person, the shared page syncing
 * it from the setting, or an import.
 */
@SuppressWarnings("deprecation")
final class ShareDomainRow extends EditTextPreference {
    private ShareDomainRow(Context context) {
        super(context);
    }

    /** The row, keyed by the setting that holds the website. */
    static ShareDomainRow create(Context context) {
        ShareDomainRow row = new ShareDomainRow(context);
        row.setKey(ShareDomain.DOMAIN.key);
        row.setIcon(SettingsIcons.icon(context, SettingsIcons.SHARE, ScreenColors.DEFAULT.heading));
        row.setTitle(L10n.t("Website for shared links"));
        row.setDialogTitle(L10n.t("Website for shared links"));
        row.setDialogMessage(L10n.t("Type a website that can show Threads posts, and the post links you copy or "
                + "share open there. That website sees every post opened through it. Put threads.com back in a "
                + "link to get the original. Links in Threads chats, on Instagram and in your WhatsApp status "
                + "stay on Threads. Leave it empty to keep Threads' address everywhere."));
        row.setPositiveButtonText(L10n.t("Save"));
        row.setNegativeButtonText(L10n.t("Cancel"));
        EditText field = row.getEditText();
        field.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_URI);
        // An example address, not one of the catalog's rows, so it's set apart as a folder name is.
        field.setHint(L10n.isolate("example.com"));
        row.setText(ShareDomain.DOMAIN.savedValue());
        row.setOnPreferenceChangeListener((preference, typed) -> {
            String raw = typed == null ? "" : typed.toString();
            String host = ShareDomain.clean(raw);
            if (host.isEmpty() && !raw.trim().isEmpty()) {
                Utils.showToastShort(L10n.t("That isn't a website address."));
                return false;
            }
            // Threads' own address is the same as none.
            if (ShareDomain.isThreads(host)) host = "";
            if (host.equals(raw)) return true;
            // Keeps the bare host in place of what was typed, as the save folder's row does.
            ((ShareDomainRow) preference).setText(host);
            return false;
        });
        return row;
    }

    /** What the row says for the website in [text]. */
    static String summary(String text) {
        String host = ShareDomain.clean(text);
        return host.isEmpty()
                ? L10n.t("Post links you copy or share keep Threads' address. Type a website to use instead.")
                : L10n.f("Post links you copy or share open on %1$s instead of Threads.", L10n.isolate(host));
    }

    @Override
    public void setText(String text) {
        super.setText(text);
        setSummary(summary(text));
    }

    @Override
    protected void onBindView(View view) {
        super.onBindView(view);
        HushThreadsPreferenceFragment.showAllText(view);
        ScreenColors.row(view, this);
        view.setAccessibilityDelegate(new HushThreadsPreferenceFragment.RowSemantics(this, Button.class));
    }

    /** Its dialog takes the screen's colours, as the other rows' dialogs do. */
    @Override
    protected void showDialog(Bundle state) {
        super.showDialog(state);
        if (getDialog() instanceof AlertDialog) ScreenColors.dialog((AlertDialog) getDialog());
        SaveSettingsRows.fitAboveKeyboard(getDialog());
    }
}
