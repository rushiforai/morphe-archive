package dev.jason.gboardpatches.extension.clipboard;

import android.content.*;
import dev.jason.gboardpatches.extension.R;
import dev.jason.gboardpatches.extension.settings.*;
import dev.jason.gboardpatches.extension.webclipboard.*;
import java.text.SimpleDateFormat;
import java.util.*;

final class GboardClipboardSyncSettingsSection {
    private static final int MAX_BLOCKED_SOURCE_LINES = 20;
    private final Context context;
    private final String headerBadge, entryTitle, entrySummary, titleClients, clientsFeatureSummary;
    private final GboardPatchesSettingsContract.Feature connectedClientsFeature = new GboardPatchesSettingsContract.Feature() {
        @Override public String getEntryTitle() { return titleClients; }
        @Override public String getEntrySummary() { return clientsFeatureSummary; }
        @Override public GboardPatchesSettingsContract.Screen buildScreen(GboardPatchesSettingsContract.FeatureHost host) { return buildConnectedClientsScreen(host); }
    };

    GboardClipboardSyncSettingsSection(Context context) {
        this.context = context;
        this.headerBadge = t(R.string.gboard_patches_header_badge, "Gboard");
        this.entryTitle = t(R.string.gboard_patches_web_clipboard_title, "Web Clipboard");
        this.entrySummary = t(R.string.gboard_patches_web_clipboard_summary,
                "Zero-install clipboard sharing hosted by this phone. Open the same LAN page on multiple devices to keep your phone and browsers in sync. Recommended: turn on Quick Settings Tile.");
        this.titleClients = t(R.string.gboard_patches_web_clipboard_clients_title, "Connected clients");
        this.clientsFeatureSummary = t(R.string.gboard_patches_web_clipboard_clients_feature_summary, "View connected Web Clipboard clients and kick browser sessions.");
    }

    static GboardClipboardSyncSettingsSection forTests() { return new GboardClipboardSyncSettingsSection(null); }

    private String t(int id, String en, Object... args) {
        if (context == null) return args.length == 0 ? en : String.format(Locale.US, en, args);
        return args.length == 0 ? GboardSettingsText.get(context, id) : GboardSettingsText.format(context, id, args);
    }

    String getEntryTitle() { return entryTitle; }
    String getEntrySummary() { return entrySummary; }
    String getEntrySummary(Context context, SharedPreferences prefs) { return t(R.string.gboard_patches_web_clipboard_entry_summary, "Hosted on this phone at %1$s when enabled.", firstUrl(WebClipboardPreferences.getPort(prefs))); }

    GboardPatchesSettingsContract.Screen buildHomeScreen(GboardPatchesSettingsContract.FeatureHost host, SharedPreferences prefs) {
        Context hostCtx = host.getContext(); WebClipboardPreferences.ensureDefaults(prefs);
        int port = WebClipboardPreferences.getPort(prefs); boolean enabled = WebClipboardPreferences.isEnabled(prefs), pairingRequired = WebClipboardPreferences.isPairingRequired(prefs);
        String pairingCode = WebClipboardPreferences.getPairingCode(prefs);
        List<ClipboardSyncWebPortal.ConnectedClientSnapshot> clients = ClipboardSyncService.getConnectedClientSnapshots();
        String titlePort = t(R.string.gboard_patches_web_clipboard_port_title, "Web server port"), titlePairing = t(R.string.gboard_patches_web_clipboard_pairing_code_title, "Pairing code");

        List<GboardPatchesSettingsContract.Row> generalRows = Collections.singletonList(
                new GboardPatchesSettingsContract.ToggleRow(t(R.string.gboard_patches_web_clipboard_enable_title, "Enable Web Clipboard"), "", true, enabled, v -> applyEnabledWithPermission(host, v)));
        List<GboardPatchesSettingsContract.Row> securityRows = Arrays.asList(
                new GboardPatchesSettingsContract.ToggleRow(t(R.string.gboard_patches_web_clipboard_pairing_title, "Require pairing code"),
                        t(R.string.gboard_patches_web_clipboard_pairing_summary, "Default is on. Desktop browsers must enter the pairing code before they can sync unless you turn this off."),
                        enabled, pairingRequired, v -> { WebClipboardTileController.applyPairingRequired(hostCtx, v); GboardPatchesSettingsContract.refresh(host); }),
                new GboardPatchesSettingsContract.SelectorRow(titlePairing,
                        pairingRequired ? t(R.string.gboard_patches_web_clipboard_pairing_code_summary_on, "Desktop users enter this code or open a URL that includes ?code=%1$s. You can set your own code with 4 to 20 letters or digits.", pairingCode)
                                : t(R.string.gboard_patches_web_clipboard_pairing_code_summary_off, "Pairing is off; this code is only used after you enable the switch."),
                        pairingCode, enabled, () -> GboardPatchesSettingsContract.showTextInputDialog(host, titlePairing, pairingCode, pairingCode, v -> {
                            String code = v == null ? "" : v.trim();
                            if (!WebClipboardPreferences.isValidPairingCode(code)) throw new IllegalArgumentException(t(R.string.gboard_patches_web_clipboard_pairing_error, "Enter 4 to 20 letters or digits."));
                            WebClipboardTileController.applyPairingCode(hostCtx, code); GboardPatchesSettingsContract.refresh(host);
                        })),
                new GboardPatchesSettingsContract.CommandRow(t(R.string.gboard_patches_web_clipboard_regenerate_code_title, "Regenerate pairing code"),
                        t(R.string.gboard_patches_web_clipboard_regenerate_code_summary, "Create a new 4-digit code and restart the portal if it is running."), enabled,
                        () -> { WebClipboardTileController.regeneratePairingCode(hostCtx); GboardPatchesSettingsContract.refresh(host); }),
                new GboardPatchesSettingsContract.DetailRow(t(R.string.gboard_patches_web_clipboard_pairing_lockout_title, "Wrong code limit"),
                        t(R.string.gboard_patches_web_clipboard_pairing_lockout_summary, "After 5 wrong pairing codes, that IP address is blocked for 1 minute. Turning Web Clipboard off and on again clears all blocks."), true),
                new GboardPatchesSettingsContract.DetailRow(t(R.string.gboard_patches_web_clipboard_pairing_blocked_title, "Blocked IP addresses (last 24 hours)"),
                        blockedSourcesDetail(WebClipboardPreferences.getPairingBlockHistory(prefs, System.currentTimeMillis()), ClipboardSyncService.getActivePairingBlocks()), true, true));
        List<GboardPatchesSettingsContract.Row> networkRows = Arrays.asList(
                new GboardPatchesSettingsContract.SelectorRow(titlePort, t(R.string.gboard_patches_web_clipboard_port_summary, "Choose the port used by the phone-hosted web UI."),
                        Integer.toString(port), true, () -> GboardPatchesSettingsContract.showPositiveIntegerDialog(host, titlePort,
                                t(R.string.gboard_patches_web_clipboard_port_hint_default, "%1$s", WebClipboardPreferences.DEFAULT_PORT), port, v -> WebClipboardTileController.applyPort(hostCtx, v))),
                new GboardPatchesSettingsContract.DetailRow(t(R.string.gboard_patches_web_clipboard_urls_title, "Current URLs"), String.join("\n", portalUrls(port)), enabled, true));
        String clientsSummary = clients.isEmpty() ? t(R.string.gboard_patches_web_clipboard_no_clients, "No browser clients are connected.")
                : t(R.string.gboard_patches_web_clipboard_clients_summary, "Tap to view and kick browser clients.");
        List<GboardPatchesSettingsContract.Row> clientsRows = Collections.singletonList(new GboardPatchesSettingsContract.NavigationRow(
                titleClients, clientsSummary, Integer.toString(clients.size()), enabled, () -> GboardPatchesSettingsContract.openFeature(host, connectedClientsFeature)));

        return new GboardPatchesSettingsContract.Screen(entryTitle, headerBadge, entryTitle, entrySummary, Collections.emptyList(), Arrays.asList(
                new GboardPatchesSettingsContract.Section(t(R.string.gboard_patches_clipboard_section_general, "General"), generalRows),
                new GboardPatchesSettingsContract.Section(t(R.string.gboard_patches_web_clipboard_section_security, "Security"), securityRows),
                new GboardPatchesSettingsContract.Section(t(R.string.gboard_patches_web_clipboard_section_network, "Network"), networkRows),
                new GboardPatchesSettingsContract.Section(t(R.string.gboard_patches_web_clipboard_section_connected_clients, "Connected clients"), clientsRows)),
                GboardPatchesSettingsContract.RefreshPolicy.liveStatusOnly(1_000L));
    }

    private GboardPatchesSettingsContract.Screen buildConnectedClientsScreen(GboardPatchesSettingsContract.FeatureHost host) {
        List<ClipboardSyncWebPortal.ConnectedClientSnapshot> clients = ClipboardSyncService.getConnectedClientSnapshots();
        List<GboardPatchesSettingsContract.Row> rows = new ArrayList<>(); List<GboardPatchesSettingsContract.StatusBlock> status = new ArrayList<>();
        if (clients.isEmpty()) status.add(new GboardPatchesSettingsContract.StatusBlock(titleClients + ": 0", t(R.string.gboard_patches_web_clipboard_no_clients, "No browser clients are connected."), GboardPatchesSettingsContract.StatusTone.INFO));
        for (ClipboardSyncWebPortal.ConnectedClientSnapshot client : clients) {
            String browser = isBlank(client.browser) ? t(R.string.gboard_patches_web_clipboard_client_browser_fallback, "Browser") : client.browser;
            String title = t(R.string.gboard_patches_web_clipboard_client_title, "%1$s %2$s", browser, client.label);
            String agent = isBlank(client.agent) ? t(R.string.gboard_patches_web_clipboard_client_agent_fallback, "Unknown agent") : client.agent;
            rows.add(new GboardPatchesSettingsContract.DangerRow(t(R.string.gboard_patches_web_clipboard_kick_title, "Kick %1$s", title),
                    t(R.string.gboard_patches_web_clipboard_client_detail, "IP: %1$s\nClient agent: %2$s", client.address, agent), true,
                    () -> { ClipboardSyncService.kickConnectedClient(client.id); GboardPatchesSettingsContract.refresh(host); },
                    t(R.string.gboard_patches_web_clipboard_kick_confirm_title, "Kick connected client"),
                    t(R.string.gboard_patches_web_clipboard_kick_confirm_message, "Disconnect %1$s from Web Clipboard?", title)));
        }
        return new GboardPatchesSettingsContract.Screen(titleClients, headerBadge, titleClients,
                t(R.string.gboard_patches_web_clipboard_connected_summary, "Browser clients currently connected to the Web Clipboard portal."),
                status, rows.isEmpty() ? Collections.emptyList() : Collections.singletonList(new GboardPatchesSettingsContract.Section(titleClients, rows)),
                GboardPatchesSettingsContract.RefreshPolicy.liveStatusOnly(1_000L));
    }

    private String firstUrl(int port) { List<String> u = WebClipboardEndpointResolver.resolveUrls(port); return u.isEmpty() ? "http://<phone LAN IP>:" + port : trimTrailingSlash(u.get(0)); }
    private List<String> portalUrls(int port) { List<String> out = new ArrayList<>(); for (String u : WebClipboardEndpointResolver.resolveUrls(port)) out.add(trimTrailingSlash(u)); return out; }
    private static boolean isBlank(String s) { return s == null || s.trim().isEmpty(); }
    private static String trimTrailingSlash(String url) { return !isBlank(url) && url.endsWith("/") ? url.substring(0, url.length() - 1) : url; }

    String blockedSourcesDetail(List<WebClipboardPairingBlockHistory.Entry> history, List<WebClipboardPairingGuard.ActiveBlock> activeBlocks) {
        Map<String, Integer> activeSeconds = new HashMap<>();
        if (activeBlocks != null) for (WebClipboardPairingGuard.ActiveBlock b : activeBlocks) activeSeconds.put(b.source, b.remainingSeconds());
        List<String> lines = new ArrayList<>(); SimpleDateFormat timeFormat = new SimpleDateFormat("MM-dd HH:mm", Locale.US);
        int total = history == null ? 0 : history.size();
        for (int i = 0; i < total && lines.size() < MAX_BLOCKED_SOURCE_LINES; i++) {
            WebClipboardPairingBlockHistory.Entry e = history.get(i);
            StringBuilder line = new StringBuilder(timeFormat.format(new Date(e.lastBlockedAtMs))).append("  ").append(e.source).append("  \u00d7").append(e.blockCount);
            Integer rem = activeSeconds.remove(e.source);
            if (rem != null && rem > 0) line.append("  ").append(t(R.string.gboard_patches_web_clipboard_pairing_blocked_active, "blocked, %1$d s left", rem));
            lines.add(line.toString());
        }
        for (Map.Entry<String, Integer> a : activeSeconds.entrySet()) {
            if (a.getValue() > 0 && lines.size() < MAX_BLOCKED_SOURCE_LINES) lines.add(a.getKey() + "  " + t(R.string.gboard_patches_web_clipboard_pairing_blocked_active, "blocked, %1$d s left", a.getValue()));
        }
        if (lines.isEmpty()) return t(R.string.gboard_patches_web_clipboard_pairing_blocked_none, "No IP address was blocked in the last 24 hours.");
        if (total > lines.size()) lines.add("\u2026 +" + (total - lines.size()));
        return String.join("\n", lines);
    }

    private static void applyEnabledWithPermission(GboardPatchesSettingsContract.FeatureHost host, boolean enabled) {
        Context context = host.getContext();
        if (!enabled || WebClipboardLocalNetworkPermission.isGranted(context)) { WebClipboardTileController.applyEnabled(context, enabled); GboardPatchesSettingsContract.refresh(host); return; }
        GboardPatchesSettingsContract.requestRuntimePermission(host, WebClipboardLocalNetworkPermission.NAME, granted -> {
            if (granted) WebClipboardTileController.applyEnabled(context, true);
            else GboardPatchesSettingsContract.showMessage(host, "Local network permission is required to start Web Clipboard");
            GboardPatchesSettingsContract.refresh(host);
        });
    }
}
