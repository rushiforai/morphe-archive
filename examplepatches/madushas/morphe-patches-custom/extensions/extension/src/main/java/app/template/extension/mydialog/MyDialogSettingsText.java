package app.template.extension.mydialog;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * The settings menu's section layout and static note texts, kept as pure data so
 * the shipped UI can never drift from what the patches actually do (pinned by
 * MyDialogSettingsTextTest).
 */
public final class MyDialogSettingsText {

    private MyDialogSettingsText() {
    }

    /** Section order on the MyDialog-themed settings screen. */
    public static List<String> sectionTitles() {
        return Collections.unmodifiableList(Arrays.asList(
                "Privacy",
                "Permissions",
                "Data viewer",
                "Appearance",
                "Built-in changes"));
    }

    /** Informational panel for the patch-time permission strip (no toggles: see test). */
    public static String permissionsNote() {
        return "Removed at patch time: the advertising id permission (AD_ID), the four "
                + "Privacy Sandbox permissions (ACCESS_ADSERVICES_AD_ID, _ATTRIBUTION, "
                + "_CUSTOM_AUDIENCE, _TOPICS), the Play install-referrer binding, and "
                + "Firebase Analytics / Google Analytics ad-id collection. "
                + "Feature permissions are kept — SMS, phone state, calendar, location "
                + "and notification dialogs still work. This strip cannot be toggled: "
                + "changing it needs re-patching the app.";
    }

    /** Empty-state text for the data viewer. */
    public static String dataViewerEmpty() {
        return "No account payloads captured yet. Open the app's balance, usage, "
                + "plan or device screens — the last "
                + "responses appear here. Tokens and passwords are removed before "
                + "anything is stored; nothing leaves the device.";
    }

    /** The static-change note beside the privacy switches. */
    public static String builtInNote() {
        return "Security checks, SSL pinning, signature spoofing, traffic inspection, "
                + "hidden feature flags, AI assistant removal and PairIP compatibility "
                + "are patch-time changes and are not runtime switches. The Morphe "
                + "settings entry lives at the top of the app's own settings page and "
                + "in the launcher long-press shortcut.";
    }
}