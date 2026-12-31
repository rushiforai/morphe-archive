/*
 * Copyright 2026 HushGram contributors
 * https://github.com/SysAdminDoc/HushGram
 *
 * Modified for HushMessenger (Messenger), 2026.
 */
package app.hushmessenger.extension;

import android.graphics.drawable.Drawable;
import android.widget.TextView;

import java.util.Set;

/**
 * The red ! on a switch Meta can see (#345), after HushGram's MetaSees: a red line under its words led by the !, on a
 * category's page, in the long list and in search. A switch gets it only when its hook holds back, fakes
 * or adds something Messenger sends to Meta's servers. One that only changes what this phone shows (hiding rows, the
 * look, local copies of what's already loaded) gets nothing. The line claims no more than that: there are no reports of
 * Messenger accounts banned over these patches so far, so it says only that Meta can see the switch.
 */
final class MetaSees {
    /** The switches Meta can see, by key. Sub-switches count on their own. */
    static final Set<String> KEYS = Set.of(
        // Each holds back a read, delivered, typing, active or story-viewed signal Messenger would send.
        "hide_read_receipts", Settings.HIDE_DELIVERED, Settings.KEEP_SEEN_REPLY, Settings.KEEP_SEEN_REACT, "mark_read_locally", "typing", "appear_offline", "anonymous_stories",
        // The notice Messenger sends the other person when you screenshot protected media.
        "allow_screenshot",
        // Reports, IDs and scans Messenger would upload.
        "analytics_uploads", "attribution_uploads", "ad_events", "dwell_tracking", "mqtt_telemetry", "nearby_scans", "phone_id_sync",
        // A sign-in that leaves out the passkey Messenger would offer.
        "passkey_login",
        // Something stock Messenger wouldn't send, or sends without a tap for each one.
        "longer_notes", "view_once_anywhere", "original_photo", "original_video", "instant_gallery", "unsend_more", "auto_reply",
        "scheduled_messages", MarkAllRead.KEY,
        // A server answer changed, so Messenger asks Meta for what this account isn't given.
        "inbox_typing", "tab_people_show", "tab_instants_show", Settings.SHOW_SEARCH_TAB, "remove_contact", "recovery_code_row");

    private MetaSees() { }

    static boolean marked(String key) { return KEYS.contains(key); }

    /**
     * The red line under a marked switch's words, led by a small red ! as tall as its letters (HushGram's 2026-12-28 rows,
     * which have no leading icon). The notice's red, at half strength on a row that can't be used.
     */
    static TextView line(SettingsUi ui, String words, boolean usable) {
        int red = RiskNotice.red(ui);
        int shown = usable ? red : SettingsUi.half(red);
        TextView line = ui.text(words, SettingsUi.SUMMARY_SP, shown, false);
        line.setLineSpacing(0, 1);
        int size = Math.round(line.getTextSize());
        Drawable bang = new RiskNotice.Bang(shown, size);
        bang.setBounds(0, 0, size, size);
        line.setCompoundDrawablesRelative(bang, null, null, null);
        line.setCompoundDrawablePadding(ui.dp(6));
        return line;
    }
}
