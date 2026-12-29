/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.ContextWrapper;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.Nullable;
import app.hushtelegram.extension.shared.L10n;
import app.hushtelegram.extension.shared.ToastText;
import app.hushtelegram.extension.shared.Utils;
import app.hushtelegram.extension.shared.diagnostics.HookStatus;
import app.hushtelegram.extension.telegram.settings.FamilyNames;
import app.hushtelegram.extension.telegram.settings.PatchFamily;
import app.hushtelegram.extension.telegram.settings.Settings;
import app.hushtelegram.extension.telegram.settings.SettingsEntry;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Administrators (#143): the menu on a group's or channel's profile gets Administrators, with how
 * many there are once Telegram has said. It lists the chat's admins the way Telegram answers
 * channels.getParticipants with the admins filter, which it also answers for members who aren't
 * admins, in groups that hide their member list too. Each admin shows their title (their own, or
 * Owner or Admin), and a tap shows the admin rights Telegram reports for them, labeled the way
 * Telegram's own admin screen labels them. A basic group lists the admins Telegram already loaded
 * with their titles only, since Telegram sends no rights for those. Off by default, under Show user
 * and chat IDs, whose profile menu hook the row rides.
 */
public final class AdminList {
    private AdminList() {}

    /** One request's worth of admins; Telegram allows a chat 50 or so, bots included. */
    static final int LIMIT = 200;

    /** Telegram's refusal when only a chat's admins may read its admin list. */
    static final String ADMIN_REQUIRED = "CHAT_ADMIN_REQUIRED";
    private static final String FLOOD_WAIT = "FLOOD_WAIT_";
    private static final int MAX_CODE = 64;

    /** The admin right fields of TL_chatAdminRights, in the order Telegram's admin screen lists them. */
    static final String[] RIGHTS = {"change_info", "post_messages", "edit_messages", "delete_messages", "ban_users",
            "invite_users", "pin_messages", "post_stories", "edit_stories", "delete_stories", "manage_direct_messages",
            "manage_topics", "manage_ranks", "manage_call", "anonymous", "add_admins"};

    /**
     * A right as Telegram's admin screen labels it in a channel or a group, with Telegram's
     * translations; a right this doesn't know yet shows under its field name.
     */
    static String rightLabel(String field, boolean broadcast) {
        switch (field) {
            case "change_info": return L10n.t(broadcast ? "Change Channel Info" : "Change Group Info");
            case "post_messages": return L10n.t("Post Messages");
            case "edit_messages": return L10n.t("Edit Messages of Others");
            case "delete_messages": return L10n.t(broadcast ? "Delete Messages of Others" : "Delete Messages");
            case "ban_users": return L10n.t("Ban Users");
            case "invite_users": return L10n.t(broadcast ? "Add Users" : "Invite Users via Link");
            case "pin_messages": return L10n.t("Pin Messages");
            case "post_stories": return L10n.t("Post Stories");
            case "edit_stories": return L10n.t("Edit Stories of Others");
            case "delete_stories": return L10n.t("Delete Stories of Others");
            case "manage_direct_messages": return L10n.t("Manage Direct Messages");
            case "manage_topics": return L10n.t("Manage topics");
            case "manage_ranks": return L10n.t("Edit Member Tags");
            case "manage_call": return L10n.t("Manage Live Streams");
            case "anonymous": return L10n.t("Remain Anonymous");
            case "add_admins": return L10n.t("Add New Admins");
            default: return field.replace('_', ' ');
        }
    }

    /** Fields of TL_chatAdminRights that aren't rights of their own. */
    private static final List<String> NOT_RIGHTS = Arrays.asList("flags", "other");

    /** How many admins each chat had when its list last loaded, by account and chat, for the row's count. */
    private static final Map<String, Integer> COUNTS = Collections.synchronizedMap(new LinkedHashMap<String, Integer>(16, 0.75f, true) {
        @Override protected boolean removeEldestEntry(Map.Entry<String, Integer> eldest) {
            return size() > 64;
        }
    });

    /** One admin as the list shows them. */
    static final class Admin {
        final long userId;
        final String name;
        final String title;
        final boolean owner;
        /** The rights Telegram reports, in its admin screen's order, or null when it sent none. */
        @Nullable final List<String> rights;

        Admin(long userId, String name, String title, boolean owner, @Nullable List<String> rights) {
            this.userId = userId;
            this.name = name;
            this.title = title;
            this.owner = owner;
            this.rights = rights;
        }
    }

    /** Whether the switch is on, HushTelegram isn't paused and the patch wrote the stubs. */
    static boolean on() {
        try {
            return Utils.settingsReady() && Settings.ADMIN_LIST.get() && PatchFamily.Capability.ADMIN_LIST.installed();
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.SHOW_LOCAL_IDS, "administrators switch", failure);
            return false;
        }
    }

    /** Called by {@link LocalIds#addToProfile}: the Administrators row on a group's or channel's profile. */
    static void addToProfile(View menu, long userId, long chatId) {
        if (menu == null || userId != 0 || chatId <= 0) return;
        try {
            if (!on()) return;
            int account = Accounts.selected();
            Object chat = chat(account, chatId);
            if (chat == null) return;
            View row = LocalIds.nativeAddRow(menu, label(menu.getContext(), count(account, chatId, chat)));
            if (row == null) return;
            row.setOnClickListener(clicked -> {
                try {
                    LocalIds.nativeDismiss(menu);
                    if (on()) open(clicked.getContext(), account, chatId);
                } catch (Throwable failure) {
                    HookStatus.threw(FamilyNames.SHOW_LOCAL_IDS, "administrators list", failure);
                }
            });
            // A switch change, Pause or safe mode hides an already built menu before its next draw.
            row.getViewTreeObserver().addOnPreDrawListener(() -> {
                int visibility = on() ? View.VISIBLE : View.GONE;
                if (row.getVisibility() != visibility) row.setVisibility(visibility);
                return true;
            });
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.SHOW_LOCAL_IDS, "administrators row", failure);
        }
    }

    /** "Administrators", with the count after it once it's known. */
    static String label(Context context, int count) {
        String title = L10n.t(context, "Administrators");
        return count > 0 ? L10n.f(context, "%1$s (%2$s)", title, Integer.toString(count)) : title;
    }

    /** How many admins the chat has: as last loaded, as its full details say, or -1 when nothing has said. */
    static int count(int account, long chatId, Object chat) {
        Integer loaded = COUNTS.get(account + ":" + chatId);
        if (loaded != null) return loaded;
        Object full = chatFull(account, chatId);
        if (full == null) return -1;
        if (isChannel(chat)) {
            Object stated = read(full, "admins_count");
            return stated instanceof Integer && (Integer) stated > 0 ? (Integer) stated : -1;
        }
        List<Admin> admins = basicGroup(account, full);
        return admins == null ? -1 : admins.size();
    }

    /** Opens the list over the screen the row was chosen on, filling it once Telegram answers. */
    static void open(Context context, int account, long chatId) {
        Activity activity = activityOf(context);
        if (activity == null || activity.isFinishing()) {
            ToastText.show(context, L10n.t(context, "Couldn't complete that action. Try again."), Toast.LENGTH_SHORT);
            return;
        }
        Object chat = chat(account, chatId);
        boolean broadcast = Boolean.TRUE.equals(read(chat, "broadcast"));
        Shown shown = new Shown(activity, broadcast);
        if (chat == null) {
            shown.refused(refusal(null));
            return;
        }
        if (!isChannel(chat)) {
            List<Admin> admins = basicGroup(account, chatFull(account, chatId));
            if (admins == null) shown.refused(refusal(null));
            else loaded(account, chatId, admins, shown);
            return;
        }
        try {
            Object request = request(account, chatId);
            if (request == null || !sendRequest(account, request, callback(requestDelegate(), account, chatId, broadcast, shown))) {
                shown.refused(refusal(null));
                return;
            }
            HookStatus.counted(FamilyNames.SHOW_LOCAL_IDS, "administrators asked for");
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.SHOW_LOCAL_IDS, "administrators request", failure);
            shown.refused(refusal(null));
        }
    }

    /** Telegram's request callback, answering on the main thread. */
    static Object callback(Class<?> delegate, int account, long chatId, boolean broadcast, Shown shown) {
        if (delegate == null) throw new IllegalStateException("Telegram's request callback isn't patched in");
        return Proxy.newProxyInstance(delegate.getClassLoader(), new Class<?>[]{delegate}, (proxy, method, args) -> {
            if (method.getDeclaringClass() == Object.class) {
                switch (method.getName()) {
                    case "equals": return proxy == args[0];
                    case "hashCode": return System.identityHashCode(proxy);
                    default: return "HushTelegram administrators";
                }
            }
            Object response = args != null && args.length > 0 ? args[0] : null;
            Object error = args != null && args.length > 1 ? args[1] : null;
            String code = error == null ? null : errorText(error);
            List<Admin> admins = error == null && response != null ? fromResponse(response, broadcast) : null;
            Utils.runOnMainThread(() -> {
                try {
                    if (admins == null) shown.refused(refusal(code));
                    else loaded(account, chatId, admins, shown);
                } catch (Throwable failure) {
                    HookStatus.threw(FamilyNames.SHOW_LOCAL_IDS, "administrators answer", failure);
                }
            });
            return null;
        });
    }

    private static void loaded(int account, long chatId, List<Admin> admins, Shown shown) {
        COUNTS.put(account + ":" + chatId, admins.size());
        shown.fill(admins);
        HookStatus.counted(FamilyNames.SHOW_LOCAL_IDS, "administrators shown");
    }

    /** The admins in Telegram's answer to channels.getParticipants, the owner first. */
    static List<Admin> fromResponse(Object response, boolean broadcast) {
        Map<Long, Object> users = new HashMap<>();
        for (Object user : list(read(response, "users"))) {
            Object id = read(user, "id");
            if (id instanceof Long) users.put((Long) id, user);
        }
        List<Admin> admins = new ArrayList<>();
        for (Object participant : list(read(response, "participants"))) {
            long id = userIdOf(participant);
            if (id <= 0) continue;
            boolean owner = participant.getClass().getSimpleName().contains("Creator");
            Object rank = read(participant, "rank");
            String title = rank instanceof String && !((String) rank).isEmpty() ? (String) rank : role(owner);
            Object rights = read(participant, "admin_rights");
            Admin admin = new Admin(id, name(users.get(id), id), title, owner, rights == null ? null : rights(rights, broadcast));
            if (owner) admins.add(0, admin);
            else admins.add(admin);
        }
        return admins;
    }

    /** A basic group's owner and admins from the members Telegram loaded, titles only; null when it has none loaded. */
    @Nullable
    static List<Admin> basicGroup(int account, @Nullable Object full) {
        Object members = read(full, "participants");
        if (members == null) return null;
        List<Admin> admins = new ArrayList<>();
        for (Object member : list(read(members, "participants"))) {
            String kind = member.getClass().getSimpleName();
            boolean owner = kind.contains("Creator");
            if (!owner && !kind.contains("Admin")) continue;
            Object id = read(member, "user_id");
            if (!(id instanceof Long) || (Long) id <= 0) continue;
            Admin admin = new Admin((Long) id, name(user(account, (Long) id), (Long) id), role(owner), owner, null);
            if (owner) admins.add(0, admin);
            else admins.add(admin);
        }
        return admins;
    }

    /** The rights turned on in a TL_chatAdminRights, labeled as Telegram's admin screen labels them. */
    static List<String> rights(Object rights, boolean broadcast) {
        List<String> on = new ArrayList<>();
        List<String> known = Arrays.asList(RIGHTS);
        for (String right : RIGHTS) {
            if (Boolean.TRUE.equals(read(rights, right))) on.add(rightLabel(right, broadcast));
        }
        // A right a newer Telegram adds still shows, under its field name.
        for (Field field : rights.getClass().getFields()) {
            if (field.getType() != boolean.class || Modifier.isStatic(field.getModifiers())) continue;
            if (known.contains(field.getName()) || NOT_RIGHTS.contains(field.getName())) continue;
            if (Boolean.TRUE.equals(read(rights, field.getName()))) on.add(rightLabel(field.getName(), broadcast));
        }
        return on;
    }

    /** What the detail dialog says under an admin's name. */
    static String details(Admin admin) {
        StringBuilder text = new StringBuilder(admin.title).append("\n\n");
        if (admin.rights == null) text.append(L10n.t("Telegram doesn't list this admin's rights."));
        else if (admin.rights.isEmpty()) text.append(L10n.t("No admin rights are turned on."));
        else text.append(String.join("\n", admin.rights));
        return text.toString();
    }

    /** What the list says in place of the admins when Telegram didn't send them. */
    static String refusal(@Nullable String code) {
        if (code == null || code.isEmpty()) return L10n.t("Couldn't complete that action. Try again.");
        if (ADMIN_REQUIRED.equals(code)) return L10n.t("Telegram only shows this chat's administrators to its admins.");
        if (AccountGuard.POWERED_OFF_TEXT.equals(code)) return L10n.t("This account is powered off.");
        if (code.startsWith(FLOOD_WAIT)) return L10n.f("Wait %1$s seconds, then try again.", code.substring(FLOOD_WAIT.length()));
        return L10n.f("Telegram refused it: %1$s", code.length() > MAX_CODE ? code.substring(0, MAX_CODE) : code);
    }

    private static String role(boolean owner) {
        return L10n.t(owner ? "Owner" : "Admin");
    }

    /** A person's or bot's name as Telegram shows it, else their @username, else their ID. */
    static String name(@Nullable Object user, long id) {
        StringBuilder name = new StringBuilder();
        for (String part : new String[]{"first_name", "last_name"}) {
            Object value = read(user, part);
            if (value instanceof String && !((String) value).trim().isEmpty()) {
                if (name.length() > 0) name.append(' ');
                name.append(((String) value).trim());
            }
        }
        if (name.length() > 0) return name.toString();
        Object username = read(user, "username");
        if (username instanceof String && !((String) username).isEmpty()) return "@" + username;
        if (Boolean.TRUE.equals(read(user, "deleted"))) return L10n.t("Deleted Account");
        return L10n.f("User ID %1$s", Long.toString(id));
    }

    private static long userIdOf(Object participant) {
        Object peer = read(participant, "peer");
        Object id = peer != null ? read(peer, "user_id") : read(participant, "user_id");
        return id instanceof Long ? (Long) id : 0;
    }

    /** Whether Telegram keeps the chat as a channel or supergroup rather than a basic group. */
    static boolean isChannel(@Nullable Object chat) {
        return chat != null && chat.getClass().getSimpleName().startsWith("TL_channel");
    }

    @Nullable
    private static Object read(@Nullable Object owner, String name) {
        if (owner == null) return null;
        try {
            return owner.getClass().getField(name).get(owner);
        } catch (ReflectiveOperationException | RuntimeException absent) {
            return null;
        }
    }

    private static List<?> list(@Nullable Object value) {
        return value instanceof List ? (List<?>) value : Collections.emptyList();
    }

    @Nullable
    private static Activity activityOf(@Nullable Context context) {
        for (Context each = context; each != null; each = each instanceof ContextWrapper ? ((ContextWrapper) each).getBaseContext() : null) {
            if (each instanceof Activity) return (Activity) each;
            if (!(each instanceof ContextWrapper)) break;
        }
        return SettingsEntry.inFront();
    }

    /** The list dialog: a line while Telegram answers, then the admins or why there are none. */
    static final class Shown {
        final Activity activity;
        final boolean broadcast;
        final AlertDialog dialog;
        final TextView status;
        final ListView list;

        Shown(Activity activity, boolean broadcast) {
            this.activity = activity;
            this.broadcast = broadcast;
            int pad = (int) (20 * activity.getResources().getDisplayMetrics().density);
            // The rows are built with the dialog's own theme, so their words read on it.
            AlertDialog.Builder builder = Utils.dialogBuilder(activity);
            Context themed = builder.getContext();
            LinearLayout content = new LinearLayout(themed);
            content.setOrientation(LinearLayout.VERTICAL);
            status = new TextView(themed);
            status.setPadding(pad, pad / 2, pad, pad / 2);
            status.setText(L10n.t(activity, "Loading..."));
            list = new ListView(themed);
            list.setVisibility(View.GONE);
            content.addView(status, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            content.addView(list, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            dialog = builder
                    .setTitle(L10n.t(activity, "Administrators"))
                    .setView(content)
                    .setPositiveButton(L10n.t(activity, "Close"), null)
                    .show();
        }

        void refused(String why) {
            status.setText(why);
            status.setVisibility(View.VISIBLE);
            list.setVisibility(View.GONE);
        }

        void fill(List<Admin> admins) {
            dialog.setTitle(label(activity, admins.size()));
            if (admins.isEmpty()) {
                refused(L10n.t(activity, "No administrators to show."));
                return;
            }
            status.setVisibility(View.GONE);
            list.setVisibility(View.VISIBLE);
            list.setAdapter(new ArrayAdapter<Admin>(list.getContext(), android.R.layout.simple_list_item_2, android.R.id.text1, admins) {
                @Override public View getView(int position, @Nullable View convertView, ViewGroup parent) {
                    View row = super.getView(position, convertView, parent);
                    Admin admin = getItem(position);
                    ((TextView) row.findViewById(android.R.id.text1)).setText(admin.name);
                    ((TextView) row.findViewById(android.R.id.text2)).setText(admin.title);
                    return row;
                }
            });
            list.setOnItemClickListener((parent, view, position, id) -> {
                Admin admin = admins.get(position);
                Utils.dialogBuilder(activity)
                        .setTitle(admin.name)
                        .setMessage(details(admin))
                        .setPositiveButton(L10n.t(activity, "Close"), null)
                        .show();
                HookStatus.counted(FamilyNames.SHOW_LOCAL_IDS, "administrator rights shown");
            });
        }
    }

    static void resetForTests() {
        COUNTS.clear();
    }

    // Stubs. The patch writes their bodies.

    /** Telegram's stored chat for the id on the account. Replaced when patching. */
    public static Object chat(int account, long id) { return null; }

    /** Telegram's loaded full chat for the id on the account, or null. Replaced when patching. */
    public static Object chatFull(int account, long id) { return null; }

    /** Telegram's stored user for the id on the account. Replaced when patching. */
    public static Object user(int account, long id) { return null; }

    /** A channels.getParticipants for the chat's admins, up to {@link #LIMIT}. Replaced when patching. */
    public static Object request(int account, long chatId) { return null; }

    /** Telegram's request callback type. Replaced when patching. */
    public static Class<?> requestDelegate() { return null; }

    /** {@code ConnectionsManager.getInstance(account).sendRequest(request, callback, 0)}, true once it's sent. Replaced when patching. */
    public static boolean sendRequest(int account, Object request, Object callback) { return false; }

    /** The text of Telegram's error, like CHAT_ADMIN_REQUIRED. Replaced when patching. */
    public static String errorText(Object error) { return null; }
}
