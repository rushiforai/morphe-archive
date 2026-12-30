package app.southstar21.extension.reddit.bar;

import android.content.Context;
import android.graphics.drawable.Drawable;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import app.southstar21.extension.reddit.Bridge;
import app.southstar21.extension.reddit.Res;
import app.southstar21.extension.shared.bar.BarIcon;
import app.southstar21.extension.shared.bar.BarTab;

/** Reddit's tabs as the floating bar shows them: its own icons, names and badges. */
final class TabIcons {
    /** The name of a tab in the code, its drawable, and its name's string for the previews. */
    private static final String[][] KNOWN = {
            {"Home", "icon_home_24", "label_home"},
            {"Communities", "icon_communities_24", "label_communities"},
            {"MyCommunities", "icon_communities_24", "label_my_communities"},
            {"Answers", "icon_answers_24", "label_answers"},
            {"Games", "icon_game_controller_24", "label_games"},
            {"Post", "icon_add", "label_post"},
            {"Chat", "icon_chat_24", "label_chat"},
            {"Inbox", "icon_notifications_24", "label_inbox"},
            {"UnifiedInbox", "icon_notifications_24", "label_inbox"},
            {"Profile", "icon_profile", "label_profile"},
    };
    private static final String[] PREVIEW = {"Home", "Communities", "Post", "UnifiedInbox", "Profile"};
    /** For a shortcut whose icon can't be found. */
    private static final String OTHER = "icon_topic";
    /** How deep an icon may lie in what composes it: Morphe's is right in it, or behind a wrapper or two. */
    private static final int DEEPEST = 3;

    private final Context context;
    private final Map<String, BarIcon> icons = new HashMap<>();

    TabIcons(Context context) {
        this.context = context;
    }

    /** Those of {@code tabs} for the floating bar, in order. */
    List<BarTab> of(Tabs tabs) {
        List<BarTab> out = new ArrayList<>();
        for (Tabs.Tab tab : tabs.all()) {
            BarTab one = new BarTab(tab.id(), tab.label, icon(tab));
            if ("Post".equals(tab.kind)) one = one.button();
            if (tab.spoken != null && !tab.spoken.isEmpty()) one = one.spoken(tab.spoken);
            int badge = tabs.badgeOf(tab);
            out.add(badge == 0 ? one : one.badge(badge < 0 ? BarTab.DOT : badge));
        }
        return out;
    }

    private BarIcon icon(Tabs.Tab tab) {
        if ("Profile".equals(tab.kind) && Avatar.icon() != null) return Avatar.icon();
        BarIcon icon = icons.get(tab.id());
        if (icon == null) {
            icon = tab.kind != null ? known(context, tab.kind) : shortcut(tab.icon);
            if (icon == null) icon = named(context, OTHER);
            if (icon == null) throw new IllegalStateException("No icon for a tab");
            icons.put(tab.id(), icon);
        }
        return icon;
    }

    private static BarIcon known(Context context, String kind) {
        for (String[] one : KNOWN) if (one[0].equals(kind)) return named(context, one[1]);
        return null;
    }

    private static BarIcon named(Context context, String drawable) {
        Drawable plain = Res.drawable(context, drawable);
        return plain == null ? null : BarIcon.of(plain, Res.drawable(context, drawable + "_fill"));
    }

    /** What Morphe Patches compose for a shortcut holds two of Reddit's icon objects: plain, then selected. */
    private BarIcon shortcut(Object content) {
        List<Integer> ids = new ArrayList<>();
        collect(content, DEEPEST, ids);
        if (ids.isEmpty()) return null;
        return BarIcon.resource(context, ids.get(0), ids.size() > 1 ? ids.get(1) : 0);
    }

    private static void collect(Object in, int deep, List<Integer> ids) {
        if (in == null || deep < 0 || ids.size() > 1) return;
        int id = Bridge.iconId(in);
        if (id != 0) {
            ids.add(id);
            return;
        }
        Class<?> type = in.getClass();
        if (type.isArray() || type.isEnum() || type.getName().startsWith("java.") || type.getName().startsWith("android.")) return;
        // By name, so "icon" comes before "selectedIcon" whatever order Android has them in.
        Field[] fields = type.getDeclaredFields();
        java.util.Arrays.sort(fields, (a, b) -> a.getName().compareTo(b.getName()));
        for (Field field : fields) {
            if (Modifier.isStatic(field.getModifiers()) || field.getType().isPrimitive()) continue;
            try {
                field.setAccessible(true);
                collect(field.get(in), deep - 1, ids);
            } catch (Exception | LinkageError e) {
                // Not to be read: the icon isn't in there, then.
            }
        }
    }

    /** What the previews show: Reddit's usual five, a person for the account's picture. */
    static List<BarTab> preview(Context context) {
        List<BarTab> out = new ArrayList<>();
        for (String kind : PREVIEW) {
            for (String[] one : KNOWN) {
                BarIcon icon = one[0].equals(kind) ? named(context, one[1]) : null;
                if (icon == null) continue;
                int label = Res.id(context, one[2], "string");
                BarTab tab = new BarTab(kind, label == 0 ? kind : context.getString(label), icon);
                out.add(kind.equals("Post") ? tab.button() : tab);
            }
        }
        return out;
    }
}
