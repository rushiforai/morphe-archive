package app.hushmessenger.extension;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.PopupWindow;
import android.widget.TextView;
import android.widget.Toast;
import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Mark all as read (#433). Pressing and holding Chats in the bar at the bottom opens a small menu with two rows. Mark
 * all as read marks every unread chat the chat list shows read, through the same two calls Messenger's own Mark as read
 * in a chat's menu makes: the menu row's check of whether the chat can be marked read, then the read manager's mark, so
 * each sender sees Seen just as they would after Mark as read on that one chat. With Mark as read stays on this phone
 * on, its gate holds each mark back from Meta the same way it holds back the single one. Clear the unread number takes
 * whatever Messenger counts right now off the number on Chats and on the app icon, for a count that stays up with
 * nothing unread in the list (a chat Messenger counts but doesn't list); new messages count from there.
 *
 * <p>The patch writes the read manager's mark, the menu row's check, the home screen's account getter and the chat
 * summary's folder field into {@link HostScreens#markReadRoute} as "mark|check|account|folder". The chat list's rows
 * come from Hide chosen chats' list hook, the press from the frame Swipe between tabs puts around the home screen, and
 * the count from the badge hook the read-here switches use.
 */
public final class MarkAllRead {
    static final String KEY = "mark_all_read";
    /** The count Clear the unread number took off, lowered whenever Messenger's own count drops under it. */
    static final String FLOOR = "mark_all_read_floor";
    /** Messenger's name for Chats in its bottom bar's tab enum, and for the chat list's folder in its folder enum. */
    static final String INBOX = "INBOX";
    private static final int MENU_WIDTH_DP = 300;
    /** The chats the chat list showed last, as Messenger's chat summaries, top to bottom. */
    private static volatile List<Object> listed = Collections.emptyList();
    private static volatile Route route;
    /** A route a test hands over in place of the patched stub's. */
    static volatile String routeForTests;
    private static WeakReference<PopupWindow> menu = new WeakReference<>(null);

    private MarkAllRead() {}

    /** Whether the switch is on, asked on every press, so turning it off stops the long press at once. */
    static boolean on() {
        return Settings.wouldUse(KEY);
    }

    /** Whether [tab] is Chats, from the tab enum the bar is built from. */
    static boolean isChats(Object tab) {
        return tab instanceof Enum && INBOX.equals(((Enum<?>) tab).name());
    }

    /**
     * The rows a chat list is about to show, handed back untouched. They're kept when any chat among them files under
     * Chats, so a list of archived chats or message requests never stands in for the chat list.
     */
    static Object listed(Object rows) {
        if (!(rows instanceof List) || ((List<?>) rows).isEmpty() || !on()) return rows;
        try {
            Route target = route();
            if (target == null) return rows;
            List<Object> chats = new ArrayList<>();
            boolean inbox = false;
            for (Object row : (List<?>) rows) {
                if (!target.summary().isInstance(row)) continue;
                chats.add(row);
                if (!inbox && INBOX.equals(target.folderOf(row))) inbox = true;
            }
            if (inbox) listed = chats;
        } catch (ReflectiveOperationException | RuntimeException error) {
            Settings.hookFailedPrivately(KEY, "Can't read the chat list", error);
        }
        return rows;
    }

    /**
     * Marks every chat the chat list showed last read, when it files under Chats and Messenger's own Mark as read row
     * would show for it, with the account the [home] screen is signed in with. Answers how many it marked.
     */
    static int markAll(Object home) throws Throwable {
        Route target = route();
        if (target == null) throw new IllegalStateException("No Mark all as read route");
        Object session = call(target.account, home);
        if (session == null) throw new IllegalStateException("The home screen has no account yet");
        Object manager = target.mark.getDeclaringClass().getConstructor(target.account.getReturnType()).newInstance(session);
        int marked = 0;
        for (Object chat : listed) {
            if (!INBOX.equals(target.folderOf(chat))) continue;
            if (!Boolean.TRUE.equals(call(target.check, session, chat))) continue;
            call(target.mark, chat, manager, true);
            marked++;
        }
        return marked;
    }

    static Route route() throws ReflectiveOperationException {
        Route known = route;
        if (known != null) return known;
        String text = routeForTests != null ? routeForTests : HostScreens.markReadRoute();
        // The extension alone, or a patch that didn't prove the route, leaves the long press out.
        if (text == null || text.isEmpty()) return null;
        known = Route.of(text, MarkAllRead.class.getClassLoader());
        route = known;
        return known;
    }

    /** The four members the patch proved, bound to Messenger's classes. */
    static final class Route {
        final Method mark;
        final Method check;
        final Method account;
        final Field folder;

        private Route(Method mark, Method check, Method account, Field folder) {
            this.mark = mark;
            this.check = check;
            this.account = account;
            this.folder = folder;
        }

        static Route of(String text, ClassLoader loader) throws ReflectiveOperationException {
            String[] parts = text.split("\\|", -1);
            if (parts.length != 4) throw new IllegalStateException("The Mark all as read route doesn't name four members");
            Field folder = field(parts[3], loader);
            if (!folder.getType().isEnum()) throw new IllegalStateException("The chat's folder isn't an enum");
            return new Route(member(parts[0], loader), member(parts[1], loader), member(parts[2], loader), folder);
        }

        Class<?> summary() {
            return folder.getDeclaringClass();
        }

        /** The folder a chat files under, by the name Messenger gives it (INBOX, PENDING, ARCHIVED...), or null. */
        String folderOf(Object chat) throws IllegalAccessException {
            if (!summary().isInstance(chat)) return null;
            Object value = folder.get(chat);
            return value instanceof Enum ? ((Enum<?>) value).name() : null;
        }
    }

    /** A static method from its id, "Lowner;->name(parameters)answer". */
    static Method member(String id, ClassLoader loader) throws ReflectiveOperationException {
        int arrow = id.indexOf("->"), open = id.indexOf('(', arrow), close = id.indexOf(')', open);
        if (arrow <= 0 || open < 0 || close < 0) throw new IllegalStateException("The Mark all as read route isn't made of methods");
        Class<?> owner = type(id.substring(0, arrow), loader);
        List<Class<?>> parameters = new ArrayList<>();
        String list = id.substring(open + 1, close);
        for (int at = 0; at < list.length(); ) {
            int end = list.charAt(at) == 'L' ? list.indexOf(';', at) + 1 : at + 1;
            if (end <= at) throw new IllegalStateException("The Mark all as read route has a broken parameter");
            parameters.add(type(list.substring(at, end), loader));
            at = end;
        }
        Method method = owner.getDeclaredMethod(id.substring(arrow + 2, open), parameters.toArray(new Class<?>[0]));
        if (!Modifier.isStatic(method.getModifiers())) throw new IllegalStateException("The Mark all as read route names an instance method");
        if (!type(id.substring(close + 1), loader).equals(method.getReturnType())) throw new NoSuchMethodException(id);
        method.setAccessible(true);
        return method;
    }

    /** An instance field from its id, "Lowner;->name:Ltype;". */
    static Field field(String id, ClassLoader loader) throws ReflectiveOperationException {
        int arrow = id.indexOf("->"), colon = id.indexOf(':', arrow);
        if (arrow <= 0 || colon < 0) throw new IllegalStateException("The Mark all as read route has no folder field");
        Field field = type(id.substring(0, arrow), loader).getDeclaredField(id.substring(arrow + 2, colon));
        if (Modifier.isStatic(field.getModifiers()) || !type(id.substring(colon + 1), loader).equals(field.getType())) {
            throw new NoSuchFieldException(id);
        }
        field.setAccessible(true);
        return field;
    }

    private static Class<?> type(String descriptor, ClassLoader loader) throws ClassNotFoundException {
        switch (descriptor) {
            case "V": return void.class;
            case "Z": return boolean.class;
            case "I": return int.class;
            case "J": return long.class;
            default:
                if (descriptor.length() < 3 || descriptor.charAt(0) != 'L' || !descriptor.endsWith(";"))
                    throw new IllegalStateException("The Mark all as read route names a type it can't use");
                return Class.forName(descriptor.substring(1, descriptor.length() - 1).replace('/', '.'), false, loader);
        }
    }

    private static Object call(Method method, Object... arguments) throws Throwable {
        try {
            return method.invoke(null, arguments);
        } catch (InvocationTargetException error) {
            throw error.getCause() != null ? error.getCause() : error;
        }
    }

    // ---- The badge ----

    /**
     * The count the badge shows, given what Messenger counted after chats read here came off it: what's above the floor
     * Clear the unread number left. A count that drops under the floor lowers it, so the floor never hides a chat that
     * comes in after the clear. With the switch off the floor goes.
     */
    static int aboveFloor(int counted) {
        try {
            SharedPreferences prefs = Settings.preferences;
            if (prefs == null) return counted;
            int floor = prefs.getInt(FLOOR, 0);
            if (floor <= 0) return counted;
            if (!on()) {
                prefs.edit().remove(FLOOR).apply();
                return counted;
            }
            if (counted < floor) {
                floor = Math.max(0, counted);
                if (floor == 0) prefs.edit().remove(FLOOR).apply();
                else prefs.edit().putInt(FLOOR, floor).apply();
            }
            if (floor > 0) Settings.enabled(KEY);
            return counted - floor;
        } catch (RuntimeException error) {
            Settings.hookFailed(KEY, "Can't take the cleared count off the badge", error);
            return counted;
        }
    }

    /** Takes what Messenger counts now off the badge. False when there's nothing counted to take off. */
    static boolean clearNumber() {
        int counted = UnreadBadge.lastCounted();
        SharedPreferences prefs = Settings.preferences;
        if (counted <= 0 || prefs == null) return false;
        prefs.edit().putInt(FLOOR, counted).apply();
        UnreadBadge.recount();
        Settings.enabled(KEY);
        return true;
    }

    // ---- The menu ----

    /** The menu above the finger at [x], [y] on screen, over the [frame] around the [home] screen. */
    static void showMenu(View frame, int x, int y, Object home) {
        Context context = frame.getContext();
        SettingsText text = new SettingsText(context);
        boolean night = (context.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
        int surface = night ? 0xFF242526 : 0xFFFFFFFF;
        int primary = night ? 0xFFE4E6EB : 0xFF050505;
        int secondary = night ? 0xFFB0B3B8 : 0xFF65676B;
        float density = context.getResources().getDisplayMetrics().density;
        LinearLayout card = new LinearLayout(context);
        card.setOrientation(LinearLayout.VERTICAL);
        int gap = Math.round(6 * density);
        card.setPadding(0, gap, 0, gap);
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(surface);
        shape.setCornerRadius(14 * density);
        card.setBackground(shape);
        PopupWindow popup = new PopupWindow(card, ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, true);
        popup.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        popup.setOutsideTouchable(true);
        popup.setElevation(8 * density);
        boolean here = Settings.wouldUse(Settings.LOCAL_MARK_KEY);
        card.addView(row(context, text.get("mark_all_read_row"), text.get(here ? "mark_all_read_row_here" : "mark_all_read_row_seen"),
            primary, secondary, () -> {
                popup.dismiss();
                markAllNow(context, home, text, here);
            }), new LinearLayout.LayoutParams(-1, -2));
        card.addView(row(context, text.get("mark_all_read_clear_row"), text.get("mark_all_read_clear_row_detail"), primary, secondary,
            () -> {
                popup.dismiss();
                toast(context, text.get(clearNumber() ? "mark_all_read_cleared" : "mark_all_read_nothing_counted"));
            }), new LinearLayout.LayoutParams(-1, -2));
        int screen = frame.getRootView().getWidth();
        int margin = Math.round(16 * density);
        int width = Math.min(Math.round(MENU_WIDTH_DP * density), Math.max(1, screen - 2 * margin));
        card.measure(View.MeasureSpec.makeMeasureSpec(width, View.MeasureSpec.EXACTLY), View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
        popup.setWidth(width);
        int left = Math.max(margin, Math.min(x - width / 2, screen - width - margin));
        int top = Math.max(margin, y - card.getMeasuredHeight() - Math.round(24 * density));
        popup.showAtLocation(frame, Gravity.NO_GRAVITY, left, top);
        menu = new WeakReference<>(popup);
    }

    /** The menu on screen, or null. Tests read it. */
    static PopupWindow menuShown() {
        PopupWindow shown = menu.get();
        return shown != null && shown.isShowing() ? shown : null;
    }

    private static View row(Context context, String title, String detail, int primary, int secondary, Runnable tapped) {
        float density = context.getResources().getDisplayMetrics().density;
        LinearLayout row = new LinearLayout(context);
        row.setOrientation(LinearLayout.VERTICAL);
        row.setPadding(Math.round(18 * density), Math.round(10 * density), Math.round(18 * density), Math.round(10 * density));
        TypedValue ripple = new TypedValue();
        if (context.getTheme().resolveAttribute(android.R.attr.selectableItemBackground, ripple, true) && ripple.resourceId != 0) {
            row.setBackgroundResource(ripple.resourceId);
        }
        TextView name = new TextView(context);
        name.setText(title);
        name.setTextColor(primary);
        name.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        row.addView(name);
        TextView line = new TextView(context);
        line.setText(detail);
        line.setTextColor(secondary);
        line.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        row.addView(line);
        row.setContentDescription(title + ". " + detail);
        row.setClickable(true);
        row.setFocusable(true);
        row.setOnClickListener(view -> tapped.run());
        return row;
    }

    private static void markAllNow(Context context, Object home, SettingsText text, boolean here) {
        try {
            int marked = markAll(home);
            Settings.enabled(KEY);
            toast(context, marked == 0 ? text.get("mark_all_read_none") : text.count(here ? "mark_all_read_here" : "mark_all_read_done", marked));
        } catch (Throwable error) {
            Settings.hookFailed(KEY, "Can't mark your chats read", error);
            toast(context, text.get("mark_all_read_failed"));
        }
    }

    private static void toast(Context context, String message) {
        Context app = context.getApplicationContext();
        Toast.makeText(app != null ? app : context, message, Toast.LENGTH_SHORT).show();
    }

    /** Forgets the chat list, the route and the menu, for the tests. */
    static void resetForTests() {
        listed = Collections.emptyList();
        route = null;
        routeForTests = null;
        PopupWindow shown = menu.get();
        if (shown != null) shown.dismiss();
        menu = new WeakReference<>(null);
    }
}
