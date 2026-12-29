package app.template.extension.pdb;

import android.app.AlertDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.InputType;
import android.widget.EditText;
import android.widget.LinearLayout;

import app.template.extension.shared.settings.MorpheSettings;
import app.template.extension.shared.settings.MorpheSettingsActivity;
import app.template.extension.shared.settings.MorpheTheme;

/**
 * Pdb's native-styled Morphe settings screen, opened from the injected
 * "Morphe settings" row in Pdb's Settings screen and from the launcher
 * long-press shortcut. It uses the shared grouped-card settings chrome and
 * wears Pdb's own light/dark palette (Pdb has an in-app dark mode setting
 * read from MMKV that plain Activity themes do not follow).
 */
public final class PdbSettingsActivity extends MorpheSettingsActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        PdbMmkv.init(this);
        MorpheSettings.init(this, PdbSettings.definitions());
        super.onCreate(savedInstanceState);
    }

    @Override
    protected void onPause() {
        super.onPause();
        try {
            PdbStartup.applyDefaults(this);
        } catch (Throwable ignored) {
        }
    }

    @Override
    protected MorpheTheme theme() {
        boolean night = false;
        try {
            night = PdbUi.isNight(this);
        } catch (Throwable ignored) {
        }
        if (night) {
            return new MorpheTheme(
                0xFF0A0A0C, 0xFF1C1C20, 0xFF8D7CFF, 0xFFFFFFFF,
                0xFFF0F0F0, 0xFF9A9AA0);
        }
        return new MorpheTheme(
            0xFFFFFFFF, 0xFFF2F2F7, 0xFF5E4FD8, 0xFFFFFFFF,
            0xFF0F0F0F, 0xFF5F5F66);
    }

    @Override
    protected String appTitle() {
        return "Morphe settings";
    }

    @Override
    protected void buildContent(LinearLayout root) {
        section("Everyday");
        toggle(PdbSettings.IDS_EVERYWHERE, "Show profile IDs on names",
            "Appends #profileId and verification/pro/mod badges after profile names in Soul "
                + "cards, chat headers and lists. Decoration only; names refresh when a screen "
                + "rebuilds.",
            installed(PdbSettingsStatus.profileIds()), PdbSettings.defaultBool(PdbSettings.IDS_EVERYWHERE));
        toggle(PdbSettings.PRIVACY_RECEIPTS, "Disable read receipts",
            "Sets Pdb's disableIRLMarkRead preference so IRL stories are opened without "
                + "marking them read.",
            true, PdbSettings.defaultBool(PdbSettings.PRIVACY_RECEIPTS));
        toggle(PdbSettings.PRIVACY_SEE_MORE, "Ignore \u201csee more\u201d walls",
            "Sets Pdb's ignoreIRLMore preference to skip the IRL see-more prompt.",
            true, PdbSettings.defaultBool(PdbSettings.PRIVACY_SEE_MORE));
        toggle(PdbSettings.REMEMBER_AUTH, "Stay signed in",
            "Sets Pdb's rememberGoogleAuth preference so the remembered account is reused "
                + "after a sign-out/re-login.",
            true, PdbSettings.defaultBool(PdbSettings.REMEMBER_AUTH));
        if (installed(PdbSettingsStatus.visitorLimit())) {
            toggle(PdbSettings.NO_VISITOR_LIMIT, "No profile-visitor limit",
                "Lifts Pdb's client-side cap of 3 visitor views/card clicks per hour "
                    + "(the \u201cslow down\u201d sheet). Client-side only; server-side visitor and "
                    + "Soul limits remain.",
                true, PdbSettings.defaultBool(PdbSettings.NO_VISITOR_LIMIT));
        }
        if (installed(PdbSettingsStatus.soulHistory())) {
            toggle(PdbSettings.SOUL_HISTORY, "Record local Soul history",
                "Keeps a local on-device log of Soul profiles you see or like (capped at 200). "
                    + "Nothing is uploaded; the app's own vote request still runs.",
                true, PdbSettings.defaultBool(PdbSettings.SOUL_HISTORY));
            button("Open Soul history", () -> {
                try {
                    startActivity(new Intent(this, SoulHistoryActivity.class));
                } catch (Throwable failure) {
                    toast("Could not open Soul history");
                }
            });
        }

        section("Hidden app options");
        toggle(PdbSettings.FORCE_OFFER, "Force offer sheet (dev)",
            "Sets Pdb's hidden forceShowOffer preference to show the offer/paywall sheet.",
            true, false);
        toggle(PdbSettings.API_STAGING, "Use staging backend (dev)",
            "Sets apiIsStaging — sends requests to Pdb's staging backend. Off by default.",
            true, false);
        toggle(PdbSettings.SHOW_FULL_ERROR, "Show full error messages",
            "Sets showFullError for verbose in-app error dialogs.",
            true, false);
        toggle(PdbSettings.IM_CONNECT_TOAST, "Stream connect toast",
            "Sets imConnectToast to show a toast when the realtime IM socket connects.",
            true, false);
        toggle(PdbSettings.FORCE_ENGLISH, "Force English",
            "Sets forceEnglish to keep Pdb's UI in English regardless of device locale.",
            true, false);
        toggle(PdbSettings.ADVANCED_LOGGING, "Verbose file logging",
            "Sets fileLogLevel=4 (info). Turning this off removes the key and restores the "
                + "app default.",
            true, false);
        textRow("Mock feed country code", PdbSettings.GEO_COUNTRY, "e.g. US");
        textRow("Whitelist host", PdbSettings.WHITELIST_HOST, "host override");
        textRow("Mock bubble entrance URL", PdbSettings.BUBBLE_URL, "https://…");
        textRow("Mock latitude/longitude", PdbSettings.MOCK_LATLNG, "lat,lng");
        textRow("Debug instant-chat user id", PdbSettings.INSTANT_CHAT_USER, "profile id");
        note("Hidden options write Pdb's own developer preferences. Changes apply on the next "
            + "app start (the current screen refreshes the runtime flags when you leave).");

        section("Limits");
        button("Reset daily Soul/IRL counters", () -> showNotice(
            "Daily counters",
            PdbLimits.resetDailyCounters(this)));
        button("Counter report", () -> showNotice(
            "Client-side counters",
            PdbLimits.counterReport(this)));
        note("Only counters stored locally in Pdb's MMKV files can be reset. Server-side premium "
            + "Soul filters, coins, boosts and similar backend caps are not changed by any "
            + "client patch.");

        section("Always on in this build");
        note(builtInChanges());

        pauseControl();
        backupControls();
        aboutControls();
    }

    private String builtInChanges() {
        StringBuilder sb = new StringBuilder();
        if (PdbSettingsStatus.pairip()) {
            sb.append("\u2022 PairIP license check bypass (real pdb.app.App restored; "
                + "LicenseActivity/CHECK_LICENSE removed)\n");
        }
        if (PdbSettingsStatus.removeAds()) {
            sb.append("\u2022 Ad SDK auto-init disabled; isADLibDisabled written at startup\n");
        }
        if (PdbSettingsStatus.trackers()) {
            sb.append("\u2022 Google Analytics/AppMetrica components disabled; Firebase "
                + "Analytics/Performance/Crashlytics collection opted out; ad-ID permissions removed\n");
        }
        if (PdbSettingsStatus.firstPartyAnalytics()) {
            sb.append("\u2022 First-party metrics.personality-database.com uploads stopped\n");
        }
        if (PdbSettingsStatus.integrityGate()) {
            sb.append("\u2022 Local install-source/signature gate neutralised (server Play "
                + "Integrity still runs)\n");
        }
        if (PdbSettingsStatus.proUnlock()) {
            sb.append("\u2022 Mock Pro client flags: CLIENT-SIDE ONLY — server-gated premium "
                + "(Soul filters, coins/boosts, type unlocks, some AI limits) still applies\n");
        }
        if (sb.length() == 0) {
            sb.append("No static Pdb patches reported installed by this build.\n");
        }
        sb.append("Static changes stay installed while Pdb is paused.");
        return sb.toString();
    }

    private void textRow(String title, String key, String hint) {
        String current;
        try {
            current = MorpheSettings.effectiveString(key, "");
        } catch (Throwable failure) {
            current = "";
        }
        if (current == null) current = "";
        final String initial = current;
        optionRow(title, initial.isEmpty() ? "Not set" : initial, true,
            () -> showTextDialog(title, key, initial, hint));
    }

    private void showTextDialog(String title, String key, String current, String hint) {
        EditText input = new EditText(this);
        input.setHint(hint);
        input.setSingleLine(true);
        input.setInputType(InputType.TYPE_CLASS_TEXT);
        input.setText(current);
        int pad = dp(16);
        input.setPadding(pad, pad, pad, pad);
        new AlertDialog.Builder(this)
            .setTitle(title)
            .setView(input)
            .setPositiveButton("Save", (dialog, which) -> {
                try {
                    MorpheSettings.setString(key, input.getText().toString().trim());
                    toast("Saved \u2014 applies on next app start");
                    recreate();
                } catch (Throwable failure) {
                    toast("Could not save this setting");
                }
            })
            .setNeutralButton("Clear", (dialog, which) -> {
                try {
                    MorpheSettings.setString(key, "");
                    toast("Cleared");
                    recreate();
                } catch (Throwable failure) {
                    toast("Could not clear this setting");
                }
            })
            .setNegativeButton("Cancel", null)
            .show();
    }

    private void showNotice(String title, String body) {
        new AlertDialog.Builder(this)
            .setTitle(title)
            .setMessage(body == null ? "" : body)
            .setPositiveButton("Close", null)
            .show();
    }

    @Override
    protected void pauseControl() {
        section("Recovery");
        toggle(PdbSettings.PAUSE, "Pause Morphe",
            "Saved choices stay intact; runtime hooks use stock behavior until turned back on. "
                + "Pause is persisted and applied on the next app start; static patch-time "
                + "changes remain installed.",
            true, false);
        note("Runtime switches and the hidden app options are mirrored into Pdb's own "
            + "preferences at startup. Pausing removes those writes (stock behavior) without "
            + "clearing your saved choices.");
    }

    @Override
    protected String diagnosticsSnapshot() {
        StringBuilder sb = new StringBuilder(super.diagnosticsSnapshot());
        sb.append("\nPdb pause setting: ")
            .append(MorpheSettings.effectiveBoolean(PdbSettings.PAUSE, false));
        sb.append("\nInstalled Pdb patches:");
        sb.append(" pairip=").append(PdbSettingsStatus.pairip())
            .append(" ads=").append(PdbSettingsStatus.removeAds())
            .append(" proMock=").append(PdbSettingsStatus.proUnlock())
            .append(" trackers=").append(PdbSettingsStatus.trackers())
            .append(" firstPartyAnalytics=").append(PdbSettingsStatus.firstPartyAnalytics())
            .append(" integrityGate=").append(PdbSettingsStatus.integrityGate())
            .append(" profileIds=").append(PdbSettingsStatus.profileIds())
            .append(" soulHistory=").append(PdbSettingsStatus.soulHistory())
            .append(" visitorLimit=").append(PdbSettingsStatus.visitorLimit());
        try {
            SharedPreferences sp = PdbSettings.prefs(this);
            sb.append("\nPdb app preferences:");
            for (String key : PdbSettings.PDB_KEY_ORDER) {
                Object value = sp.getAll().get(key);
                sb.append("\n  ").append(key).append(" = ")
                    .append(value == null ? "(unset)" : value);
            }
        } catch (Throwable ignored) {
        }
        return sb.toString();
    }

    @Override
    protected String aboutText() {
        return "Morphe patches for Pdb\n"
            + "From-scratch support for Pdb 2.145.0: native Morphe settings row and launcher "
            + "shortcut (no main-screen FAB), runtime QoL switches, hidden developer options, "
            + "local Soul history, client-side visitor limit control, PairIP/ad/tracker/"
            + "first-party analytics cleanup and a local install/signature gate fix.\n\n"
            + "Mock Pro is client-side only: Pdb server-side entitlements (premium Soul "
            + "filters, coins/boosts, type unlocks, some AI limits) and Play Integrity "
            + "attestation stay server-authoritative. No fake server-side bypass is shipped.";
    }

    @Override
    protected void onQuickSetup(String name) {
        // Individual switches remain the primary interface.
    }

    private static boolean installed(boolean value) {
        return value;
    }
}
