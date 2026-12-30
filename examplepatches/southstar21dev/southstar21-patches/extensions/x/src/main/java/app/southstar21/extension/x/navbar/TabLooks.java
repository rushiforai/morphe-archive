package app.southstar21.extension.x.navbar;

import android.content.Context;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import app.southstar21.extension.shared.bar.BarIcon;
import app.southstar21.extension.shared.bar.BarTab;
import app.southstar21.extension.x.compat.PikoTabs;

/** X's tabs as our bar shows them: X's own icons, names and badges, or what Piko put in their place. */
final class TabLooks {
    private final Context context;
    private final Map<Long, BarIcon> icons = new HashMap<>();

    TabLooks(Context context) {
        this.context = context;
    }

    /** Changes whenever something about the tabs would look different. */
    String key(List<XTab> tabs) {
        StringBuilder key = new StringBuilder();
        for (XTab tab : tabs) {
            Object other = PikoTabs.icon(tab.tab);
            key.append(tab).append(other == null ? "" : ">" + Bridge.iconId(other))
                    .append(PikoTabs.hidesBadge(tab.tab) ? "-" : "").append(',');
        }
        return key.toString();
    }

    List<BarTab> of(List<XTab> tabs) {
        List<BarTab> out = new ArrayList<>(tabs.size());
        for (XTab tab : tabs) {
            Object other = PikoTabs.icon(tab.tab);
            String name = context.getString(Bridge.label(tab.tab));
            BarTab one;
            if (other != null) {
                // Opens another page over this one, so it's never the open tab.
                int id = Bridge.iconId(other);
                one = new BarTab(tab.id, PikoTabs.label(tab.tab, name), icon(id, id)).button();
            } else {
                one = new BarTab(tab.id, name, icon(plain(tab), selected(tab)));
            }
            boolean quiet = PikoTabs.hidesBadge(tab.tab);
            out.add(quiet ? one : one.badge(tab.dot ? BarTab.DOT : tab.badge));
        }
        return out;
    }

    /** For the previews: the tabs X has now without what's on them, or its usual ones. */
    static List<BarTab> preview(Context context, List<XTab> now) {
        TabLooks looks = new TabLooks(context);
        List<BarTab> out = new ArrayList<>(now.size());
        for (XTab tab : now) {
            out.add(new BarTab(tab.id, context.getString(Bridge.label(tab.tab)), looks.icon(plain(tab), selected(tab))));
        }
        return out;
    }

    private static int plain(XTab tab) {
        return tab.isGrok() ? Bridge.grokIcon() : Bridge.icon(tab.tab);
    }

    private static int selected(XTab tab) {
        return tab.isGrok() ? Bridge.grokIcon() : Bridge.selectedIcon(tab.tab);
    }

    private BarIcon icon(int id, int selectedId) {
        long key = (long) id << 32 | selectedId & 0xFFFFFFFFL;
        BarIcon icon = icons.get(key);
        if (icon == null) {
            icon = BarIcon.resource(context, id, selectedId);
            icons.put(key, icon);
        }
        return icon;
    }
}
