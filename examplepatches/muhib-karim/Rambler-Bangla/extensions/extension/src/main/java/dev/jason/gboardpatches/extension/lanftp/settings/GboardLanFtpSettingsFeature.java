package dev.jason.gboardpatches.extension.lanftp.settings;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.net.Uri;
import android.provider.DocumentsContract;
import android.util.Log;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import dev.jason.gboardpatches.extension.R;
import dev.jason.gboardpatches.extension.lanftp.android.LanFtpRuntimeObserver;
import dev.jason.gboardpatches.extension.lanftp.android.LanFtpServerConfigSnapshot;
import dev.jason.gboardpatches.extension.lanftp.android.LanFtpServerController;
import dev.jason.gboardpatches.extension.lanftp.android.LanFtpServerState;
import dev.jason.gboardpatches.extension.lanftp.runtime.LanFtpCredentialPolicy;
import dev.jason.gboardpatches.extension.lanftp.runtime.LanFtpPortPolicy;
import dev.jason.gboardpatches.extension.lanftp.runtime.LanFtpSessionInfo;
import dev.jason.gboardpatches.extension.settings.GboardPatchesFeatureAvailability;
import dev.jason.gboardpatches.extension.settings.GboardPatchesIcons;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsContract;
import dev.jason.gboardpatches.extension.settings.GboardSettingsText;

/** Root-level management UI for the module-owned LAN FTP service. */
public final class GboardLanFtpSettingsFeature implements GboardPatchesSettingsContract.Feature {
    private static final String TAG = "GboardLanFtp";
    private static final String ROOT_PICKER_VALUE = "choose-folder";

    private final Context textContext;
    private final Object runtimeObserverLock = new Object();
    private LanFtpRuntimeObserver runtimeObserver;

    public GboardLanFtpSettingsFeature(Context context) { textContext = context; }
    public static GboardLanFtpSettingsFeature forTests() { return new GboardLanFtpSettingsFeature(null); }

    @Override public String getEntryTitle() { return text(R.string.gboard_patches_lan_ftp_title, "FTP Server"); }
    @Override public String getEntrySummary() { return text(R.string.gboard_patches_lan_ftp_summary, "Share phone files over local Wi-Fi FTP."); }
    @Override public int getEntryIcon() { return GboardPatchesIcons.LAN; }
    @Override public String getEntryTone() { return "teal"; }
    @Override public String getRootSectionKey() { return GboardPatchesSettingsContract.ROOT_SECTION_CLIPBOARD_SHARING; }
    @Override public boolean isAvailable(Context ctx) { return GboardPatchesFeatureAvailability.hasFeature(ctx, GboardPatchesFeatureAvailability.FEATURE_LAN_FTP); }

    @Override
    public String getEntryBadge(Context ctx) {
        if (ctx == null) return null;
        try { LanFtpServerState s = LanFtpServerController.from(ctx).requestState(); return s != null && s.active() ? "Running" : "Off"; }
        catch (Throwable ignored) { return null; }
    }

    @Override
    public void onVisible(GboardPatchesSettingsContract.FeatureHost host) {
        synchronized (runtimeObserverLock) {
            closeRuntimeObserverLocked();
            if (host == null || host.getContext() == null) return;
            runtimeObserver = new LanFtpRuntimeObserver(host.getContext(), () -> GboardPatchesSettingsContract.refresh(host));
            runtimeObserver.start();
        }
    }

    @Override public void onHidden(GboardPatchesSettingsContract.FeatureHost host) { synchronized (runtimeObserverLock) { closeRuntimeObserverLocked(); } }
    private void closeRuntimeObserverLocked() { if (runtimeObserver != null) { runtimeObserver.close(); runtimeObserver = null; } }

    @Override
    public GboardPatchesSettingsContract.Screen buildScreen(GboardPatchesSettingsContract.FeatureHost host) {
        try {
            if (host == null || host.getContext() == null) return errorScreen();
            LanFtpServerController controller = LanFtpServerController.from(host.getContext());
            LanFtpServerState state = controller.requestState();
            LanFtpServerConfigSnapshot settings = state.config();
            return buildScreenForState(host, settings, state, new Callbacks() {
                @Override public boolean setEnabled(boolean v) { return controller.applyConfig(settings.withEnabled(v)); }
                @Override public boolean setControlPort(int value) { return controller.applyConfig(settings.withControlPort(value)); }
                @Override public boolean setPassivePortRange(int s, int e) { return controller.applyConfig(settings.withPassivePortRange(s, e)); }
                @Override public boolean setRootTreeUri(String v) { return controller.applyConfig(settings.withRootTreeUri(v)); }
                @Override public boolean setReadOnly(boolean v) { return controller.applyConfig(settings.withReadOnly(v)); }
                @Override public boolean setAllowAnonymous(boolean v) { return controller.applyConfig(settings.withAllowAnonymous(v)); }
                @Override public boolean setPassword(String v) { return controller.setPassword(v); }
                @Override public String regeneratePassword() { return controller.regeneratePassword(); }
                @Override public boolean kickSession(String id) { return controller.kick(id); }
            });
        } catch (Throwable t) { logWarning("Failed to render LAN FTP settings", t); return errorScreen(); }
    }

    GboardPatchesSettingsContract.Screen buildScreenForState(GboardPatchesSettingsContract.FeatureHost host,
            LanFtpServerConfigSnapshot s, LanFtpServerState rt, Callbacks cb) {
        if (host == null || s == null || rt == null || cb == null) return errorScreen();
        boolean sharedRoot = s.isSharedStorageRoot(), interactive = s.enabled() || rt.active();
        String rootDisplay = s.rootTreeUri().isEmpty() ? text(R.string.gboard_patches_lan_ftp_root_unselected, "Not selected")
                : (sharedRoot ? "/sdcard" : friendlyRootName(s.rootTreeUri()));
        String endpoint = rt.endpoint().isEmpty() ? "FTP :" + s.controlPort() : rt.endpoint();
        String creds = s.allowAnonymous() ? "\nusername: " + LanFtpCredentialPolicy.ANONYMOUS_USERNAME + "\npassword: not required"
                : "\nusername: " + s.username() + "\npassword: " + s.password();
        String connDetails = endpoint + creds + "\npassive ports: " + s.passivePortStart() + "-" + s.passivePortEnd();
        String passRange = s.passivePortStart() + "-" + s.passivePortEnd();
        String portTitle = text(R.string.gboard_patches_lan_ftp_port_title, "Control port");
        String rangeTitle = text(R.string.gboard_patches_lan_ftp_passive_range_title, "Passive port range");
        String passTitle = text(R.string.gboard_patches_lan_ftp_password_title, "Password");

        List<GboardPatchesSettingsContract.Row> serverRows = new ArrayList<>(Arrays.asList(
                new GboardPatchesSettingsContract.ToggleRow(text(R.string.gboard_patches_lan_ftp_enabled_title, "Enabled"),
                        s.rootTreeUri().isEmpty() ? text(R.string.gboard_patches_lan_ftp_enabled_summary, "Select a root folder before starting the server.") : "",
                        !s.rootTreeUri().isEmpty(), s.enabled(), v -> applyEnabledWithPermission(host, cb, v, sharedRoot, rt.localNetworkAccess(), rt.allFilesAccess())).setMasterToggle(true),
                cmdRow(R.string.gboard_patches_lan_ftp_screen_off_title, "Keep connection when screen is off",
                        text(R.string.gboard_patches_lan_ftp_screen_off_summary, "If FTP disconnects after the screen turns off, set this app's battery policy to No restrictions."),
                        true, () -> safelyRun(() -> GboardPatchesSettingsContract.openBatteryOptimizationSettings(host, text(R.string.gboard_patches_lan_ftp_battery_settings_unavailable, "Battery optimization settings are unavailable.")))),
                selRow(portTitle, text(R.string.gboard_patches_lan_ftp_port_summary, "FTP clients connect to this port."), Integer.toString(s.controlPort()),
                        () -> safelyRun(() -> GboardPatchesSettingsContract.showPositiveIntegerDialog(host, portTitle, "1024–65535", s.controlPort(), val -> safelyRefresh(host, () -> cb.setControlPort(val))))),
                selRow(rangeTitle, text(R.string.gboard_patches_lan_ftp_passive_summary, "Each directory listing or file transfer uses one available data port. The default 10 ports already exceed this server's concurrency limits; a larger range does not increase transfer speed."), passRange,
                        () -> safelyRun(() -> GboardPatchesSettingsContract.showTextInputDialog(host, rangeTitle, "50000-50009 (maximum 32; larger ranges do not improve speed)", passRange, val -> applyPassiveRange(host, cb, s.controlPort(), val)))),
                selRow(text(R.string.gboard_patches_lan_ftp_root_title, "Root folder"), text(R.string.gboard_patches_lan_ftp_root_summary, "Only this folder and its contents are shared."), rootDisplay,
                        () -> safelyRun(() -> showRootChoice(host, cb, s.rootTreeUri()))),
                new GboardPatchesSettingsContract.ToggleRow(text(R.string.gboard_patches_lan_ftp_read_only_title, "Read-only access"),
                        text(R.string.gboard_patches_lan_ftp_read_only_summary, "Prevent FTP clients from changing files."), true, s.readOnly(), v -> safelyRefresh(host, () -> cb.setReadOnly(v)))));
        if (sharedRoot) {
            serverRows.add(5, cmdRow(R.string.gboard_patches_lan_ftp_all_files_title, "All files access",
                    rt.allFilesAccess() ? text(R.string.gboard_patches_lan_ftp_all_files_granted, "Granted for /sdcard") : text(R.string.gboard_patches_lan_ftp_all_files_required, "Required before the /sdcard server can start"),
                    true, () -> safelyRun(() -> GboardPatchesSettingsContract.openAllFilesAccessSettings(host, text(R.string.gboard_patches_lan_ftp_all_files_settings_unavailable, "All files access settings are unavailable.")))));
        }

        GboardPatchesSettingsContract.Section accountSec = new GboardPatchesSettingsContract.Section(text(R.string.gboard_patches_lan_ftp_section_account, "Account"), Arrays.asList(
                new GboardPatchesSettingsContract.ToggleRow(text(R.string.gboard_patches_lan_ftp_anonymous_title, "Allow anonymous login"),
                        text(R.string.gboard_patches_lan_ftp_anonymous_summary, "Clients can sign in as anonymous without a password."), true, s.allowAnonymous(), v -> safelyRefresh(host, () -> cb.setAllowAnonymous(v))),
                new GboardPatchesSettingsContract.DetailRow(text(R.string.gboard_patches_lan_ftp_username_title, "Username"), s.username(), true, true),
                selRow(passTitle, text(R.string.gboard_patches_lan_ftp_password_summary, "Tap to set exactly six lowercase letters."), s.password(),
                        () -> safelyRun(() -> GboardPatchesSettingsContract.showTextInputDialog(host, passTitle, text(R.string.gboard_patches_lan_ftp_password_hint, "Six lowercase letters"), s.password(), val -> applyPassword(host, cb, val)))),
                cmdRow(R.string.gboard_patches_lan_ftp_regenerate_title, "Regenerate password",
                        text(R.string.gboard_patches_lan_ftp_regenerate_summary, "Disconnects existing sessions when the server reloads."), true, () -> safelyRefresh(host, cb::regeneratePassword))));

        List<GboardPatchesSettingsContract.Row> statusRows = new ArrayList<>(Arrays.asList(
                new GboardPatchesSettingsContract.DetailRow(text(R.string.gboard_patches_lan_ftp_runtime_title, "Runtime status"), rt.status(), interactive),
                new GboardPatchesSettingsContract.DetailRow(text(R.string.gboard_patches_lan_ftp_endpoint_title, "Endpoint"), endpoint, interactive, true),
                cmdRow(R.string.gboard_patches_lan_ftp_copy_connection_title, "Copy connection details", connDetails, interactive, () -> copyConnectionDetails(host.getContext(), connDetails)),
                new GboardPatchesSettingsContract.DetailRow(text(R.string.gboard_patches_lan_ftp_clients_title, "Connected clients"), Integer.toString(rt.clientCount()), interactive)));
        for (LanFtpSessionInfo c : rt.clients()) {
            statusRows.add(new GboardPatchesSettingsContract.CommandRow(text(R.string.gboard_patches_lan_ftp_disconnect_client_title, "Disconnect client") + " " + c.peer(),
                    clientSummary(c), interactive, () -> safelyRefresh(host, () -> cb.kickSession(c.id()))));
        }
        return new GboardPatchesSettingsContract.Screen(getEntryTitle(), text(R.string.gboard_patches_header_badge, "Rambler Bangla"),
                getEntryTitle(), getEntrySummary(), Collections.emptyList(), Arrays.asList(
                new GboardPatchesSettingsContract.Section(text(R.string.gboard_patches_lan_ftp_section_server, "Server"), serverRows),
                new GboardPatchesSettingsContract.Section(text(R.string.gboard_patches_lan_ftp_section_status, "Status"), statusRows), accountSec),
                GboardPatchesSettingsContract.RefreshPolicy.none(), GboardPatchesSettingsContract.PanelStyle.FLAT);
    }

    private GboardPatchesSettingsContract.CommandRow cmdRow(int titleId, String fb, String summary, boolean enabled, Runnable onClick) {
        return new GboardPatchesSettingsContract.CommandRow(text(titleId, fb), summary, enabled, onClick);
    }
    private static GboardPatchesSettingsContract.SelectorRow selRow(String t, String sum, String val, Runnable onClick) {
        return new GboardPatchesSettingsContract.SelectorRow(t, sum, val, true, onClick);
    }

    private String clientSummary(LanFtpSessionInfo c) {
        StringBuilder sb = new StringBuilder(c.id())
                .append('\n').append(text(R.string.gboard_patches_lan_ftp_client_login_time_label, "Login time")).append(": ").append(LanFtpSettingsDisplayFormatter.formatTimestamp(c.loginTimeMillis()))
                .append('\n').append(text(R.string.gboard_patches_lan_ftp_client_last_activity_label, "Last activity")).append(": ").append(LanFtpSettingsDisplayFormatter.formatTimestamp(c.lastActivityMillis()))
                .append('\n').append("upload".equals(c.direction()) ? text(R.string.gboard_patches_lan_ftp_transfer_upload_label, "Uploading to phone")
                        : ("download".equals(c.direction()) ? text(R.string.gboard_patches_lan_ftp_transfer_download_label, "Downloading from phone")
                        : text(R.string.gboard_patches_lan_ftp_transfer_idle_label, "Idle")));
        if (!c.path().isEmpty()) sb.append(' ').append(c.fileName());
        sb.append(" • ").append(LanFtpSettingsDisplayFormatter.formatBytes(c.bytesTransferred()));
        if (c.totalBytes() >= 0L) sb.append(" / ").append(LanFtpSettingsDisplayFormatter.formatBytes(c.totalBytes())).append(" (").append(c.progressPercent()).append("%)");
        if (c.isTransferActive()) {
            sb.append(" • ").append(LanFtpSettingsDisplayFormatter.formatRate(c.bytesPerSecond()));
            if (c.totalBytes() < 0L) sb.append(" • ").append(text(R.string.gboard_patches_lan_ftp_transfer_total_unknown, "Total size unknown"));
        }
        return sb.toString();
    }

    private GboardPatchesSettingsContract.Screen errorScreen() {
        return new GboardPatchesSettingsContract.Screen(getEntryTitle(), text(R.string.gboard_patches_header_badge, "Gboard"), getEntryTitle(), getEntrySummary(),
                Collections.singletonList(new GboardPatchesSettingsContract.StatusBlock(text(R.string.gboard_patches_lan_ftp_error_title, "FTP settings unavailable"),
                        text(R.string.gboard_patches_lan_ftp_error_summary, "The server remains stopped because its settings could not be loaded safely."),
                        GboardPatchesSettingsContract.StatusTone.WARNING)), Collections.emptyList());
    }

    private String text(int id, String fb) { return text(textContext, id, fb); }
    private static String text(Context c, int id, String fb) { try { return GboardSettingsText.get(c, id); } catch (Throwable ignored) { return fb; } }
    private static void safelyRefresh(GboardPatchesSettingsContract.FeatureHost h, UnsafeAction a) { safelyRun(a); safelyRun(() -> { if (h != null) GboardPatchesSettingsContract.refresh(h); }); }
    private static void safelyRun(UnsafeAction a) { try { if (a != null) a.run(); } catch (Throwable t) { logWarning("LAN FTP settings callback failed", t); } }
    private static void logWarning(String m, Throwable t) { try { Log.w(TAG, m, t); } catch (Throwable ignored) {} }

    private static String friendlyRootName(String treeUri) {
        try {
            String docId = DocumentsContract.getTreeDocumentId(Uri.parse(treeUri));
            int sep = Math.max(docId.lastIndexOf(':'), docId.lastIndexOf('/'));
            String name = sep >= 0 ? docId.substring(sep + 1) : docId;
            return name.trim().isEmpty() ? "Selected folder" : name;
        } catch (Throwable ignored) { return "Selected folder"; }
    }

    private static void copyConnectionDetails(Context ctx, String details) {
        if (ctx == null || details == null) return;
        try { ClipboardManager cm = ctx.getSystemService(ClipboardManager.class); if (cm != null) cm.setPrimaryClip(ClipData.newPlainText("LAN FTP connection", details)); }
        catch (Throwable t) { logWarning("Could not copy LAN FTP connection details", t); }
    }

    private static void applyPassiveRange(GboardPatchesSettingsContract.FeatureHost host, Callbacks cb, int controlPort, String val) {
        try {
            if (val == null || !val.trim().matches("\\d{4,5}\\s*-\\s*\\d{4,5}")) throw new IllegalArgumentException("Invalid passive port range");
            String[] p = val.trim().split("\\s*-\\s*", 2);
            int s = Integer.parseInt(p[0]), e = Integer.parseInt(p[1]);
            LanFtpPortPolicy.requireValid(controlPort, s, e);
            if (!cb.setPassivePortRange(s, e)) throw new IllegalArgumentException("Passive port range could not be saved");
        } catch (Throwable t) {
            logWarning("Invalid LAN FTP passive port range", t);
            GboardPatchesSettingsContract.showMessage(host, t.getMessage() == null ? "Invalid passive port range" : t.getMessage());
        } finally { safelyRefresh(host, null); }
    }

    private static void applyPassword(GboardPatchesSettingsContract.FeatureHost host, Callbacks cb, String val) {
        if (!cb.setPassword(val)) GboardPatchesSettingsContract.showMessage(host, text(host.getContext(), R.string.gboard_patches_lan_ftp_password_invalid, "Password must contain exactly six lowercase letters."));
        safelyRefresh(host, null);
    }

    private static void applyEnabledWithPermission(GboardPatchesSettingsContract.FeatureHost host, Callbacks cb,
            boolean enabled, boolean sharedRoot, boolean localNet, boolean allFiles) {
        if (enabled && sharedRoot && !allFiles) {
            GboardPatchesSettingsContract.showMessage(host, text(host.getContext(), R.string.gboard_patches_lan_ftp_all_files_required_message, "All files access is required to share /sdcard."));
            safelyRun(() -> GboardPatchesSettingsContract.openAllFilesAccessSettings(host, text(host.getContext(),
                    R.string.gboard_patches_lan_ftp_all_files_settings_unavailable, "All files access settings are unavailable.")));
            safelyRefresh(host, null);
            return;
        }
        if (!enabled || localNet) { safelyRefresh(host, () -> cb.setEnabled(enabled)); return; }
        GboardPatchesSettingsContract.requestRuntimePermission(host, "android.permission.ACCESS_LOCAL_NETWORK", granted -> {
            if (granted) safelyRefresh(host, () -> cb.setEnabled(true));
            else { GboardPatchesSettingsContract.showMessage(host, "Local network permission is required to start LAN FTP"); safelyRefresh(host, null); }
        });
    }

    private void showRootChoice(GboardPatchesSettingsContract.FeatureHost host, Callbacks cb, String currentRoot) {
        String current = LanFtpServerConfigSnapshot.SHARED_STORAGE_ROOT_URI.equals(currentRoot) ? LanFtpServerConfigSnapshot.SHARED_STORAGE_ROOT_URI : ROOT_PICKER_VALUE;
        GboardPatchesSettingsContract.showChoiceDialog(host, text(R.string.gboard_patches_lan_ftp_root_title, "Root folder"),
                new String[]{text(R.string.gboard_patches_lan_ftp_root_shared, "Shared storage (/sdcard)"), text(R.string.gboard_patches_lan_ftp_root_choose, "Choose another folder…")},
                new String[]{LanFtpServerConfigSnapshot.SHARED_STORAGE_ROOT_URI, ROOT_PICKER_VALUE}, current, null, null,
                val -> {
                    if (ROOT_PICKER_VALUE.equals(val)) safelyRun(() -> GboardPatchesSettingsContract.openDocumentTree(host, currentRoot, sel -> safelyRefresh(host, () -> cb.setRootTreeUri(sel))));
                    else safelyRefresh(host, () -> cb.setRootTreeUri(val));
                });
    }

    @FunctionalInterface private interface UnsafeAction { void run() throws Throwable; }

    interface Callbacks {
        boolean setEnabled(boolean value); boolean setControlPort(int value); boolean setPassivePortRange(int start, int end);
        boolean setRootTreeUri(String value); boolean setReadOnly(boolean value); boolean setAllowAnonymous(boolean value);
        boolean setPassword(String value); String regeneratePassword(); boolean kickSession(String sessionId);
        static Callbacks noop() {
            return new Callbacks() {
                @Override public boolean setEnabled(boolean v) { return true; } @Override public boolean setControlPort(int v) { return true; }
                @Override public boolean setPassivePortRange(int s, int e) { return true; } @Override public boolean setRootTreeUri(String v) { return true; }
                @Override public boolean setReadOnly(boolean v) { return true; } @Override public boolean setAllowAnonymous(boolean v) { return true; }
                @Override public boolean setPassword(String v) { return true; } @Override public String regeneratePassword() { return ""; }
                @Override public boolean kickSession(String id) { return true; }
            };
        }
    }
}
