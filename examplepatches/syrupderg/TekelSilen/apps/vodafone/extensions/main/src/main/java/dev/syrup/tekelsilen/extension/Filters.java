package dev.syrup.tekelsilen.extension;

import android.content.pm.ShortcutInfo;
import android.view.View;
import android.widget.LinearLayout;

import app.reseam.runtime.Export;

import com.netmera.NetmeraPushObject;
import com.netmera.data.NMCategoryPreference;
import com.vodafone.selfservis.core.model.squad.growth.profile.account.releatedmenu.ReleatedItem;
import com.vodafone.selfservis.core.ui.components.tray.model.BottomNavigationItem;
import com.vodafone.selfservis.core.ui.components.tray.model.SubItem;
import com.vodafone.selfservis.core.ui.components.tray.model.TrayModel;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

/** Called by the patched app to drop unwanted entries. */
@SuppressWarnings("unused")
public final class Filters {
    /** Id of the "Tarife ve paketler" category. The app itself relies on these ids for the icons. */
    private static final int TARIFF_CATEGORY = 2;

    /** The sections of the account menu in Turkish and English. */
    private static final String[][] MENU_SECTIONS = {
            {"Ayarlar", "Settings"},
            {"İzinler 2", "Permissions 2"},
            {"Güvenlik", "Security"},
    };

    @Export
    public static boolean isTariffNotification(NetmeraPushObject push) {
        if (!Settings.isOn("tariff_notifications")) return true;
        List<Integer> categories = push.getCategories();
        return categories != null && categories.contains(TARIFF_CATEGORY);
    }

    @Export
    public static List<NetmeraPushObject> tariffNotifications(List<NetmeraPushObject> pushes) {
        List<NetmeraPushObject> kept = new ArrayList<>();
        for (NetmeraPushObject push : pushes) {
            if (push != null && isTariffNotification(push)) kept.add(push);
        }
        return kept;
    }

    @Export
    public static List<NMCategoryPreference> tariffCategory(List<NMCategoryPreference> categories) {
        if (!Settings.isOn("tariff_notifications")) return categories;
        List<NMCategoryPreference> kept = new ArrayList<>();
        for (NMCategoryPreference category : categories) {
            Integer id = category.getCategoryId();
            if (id != null && id == TARIFF_CATEGORY) kept.add(category);
        }
        return kept;
    }

    @Export
    public static Integer[] tariffCategoryIds() {
        return new Integer[] {TARIFF_CATEGORY};
    }

    /** Removes "Dijital servisler". It is found by its link because the title depends on the language. */
    @Export
    public static List<SubItem> trayItems(List<SubItem> items) {
        if (items == null || !Settings.isOn("hide_digital_services")) return items;
        List<SubItem> kept = new ArrayList<>();
        for (SubItem item : items) {
            String link = item == null ? null : item.getDeeplink();
            if (link == null || !link.contains("app/ENTERTAINMENTHUB")) kept.add(item);
        }
        return kept;
    }

    /** Removes "Eğlence" (shortcut4) and "Bana ne var?" (shortcut3). */
    @Export
    public static List<ShortcutInfo> shortcuts(List<ShortcutInfo> shortcuts) {
        if (!Settings.isOn("clean_shortcuts")) return shortcuts;
        List<ShortcutInfo> kept = new ArrayList<>();
        for (ShortcutInfo shortcut : shortcuts) {
            String id = shortcut.getId();
            if (!id.equals("shortcut3") && !id.equals("shortcut4")) kept.add(shortcut);
        }
        return kept;
    }

    /**
     * Removes Yanımda Premium and Puanlar Yanımda from the account menu. Tiles are recognized by their link, because
     * the titles depend on the language. The rest of a link is tracking, which also mentions "premium" on other tiles.
     */
    @Export
    public static List<ReleatedItem> accountTiles(List<ReleatedItem> tiles) {
        if (tiles == null || !Settings.isOn("hide_account_promotions")) return tiles;
        List<ReleatedItem> kept = new ArrayList<>();
        for (ReleatedItem tile : tiles) {
            String link = tile == null ? null : tile.getLink();
            if (link == null || !link.contains("app/PREMIUM") && !link.contains("app/PUANLARYANIMDA")) kept.add(tile);
        }
        return kept;
    }

    /** Only hides the tab. The item stays in the list, because the app addresses tabs by position. */
    @Export
    public static void hideAdvantagesTab(List<BottomNavigationItem> items, TrayModel tray) {
        if (items == null || tray == null || !Settings.isOn("hide_advantages")) return;
        List<View> tabs = tray.getTabList();
        if (tabs == null) return;
        for (int i = 0; i < items.size() && i < tabs.size(); i++) {
            if (!"ADVANTAGES".equals(items.get(i).getType())) continue;
            View tab = tabs.get(i);
            tab.setVisibility(View.GONE);
            // Without a fixed sum of weights, the other tabs share the free space.
            if (tab.getParent() instanceof LinearLayout) ((LinearLayout) tab.getParent()).setWeightSum(-1);
        }
    }

    /** Whether an entry of the account menu belongs to the section with this title, in either language. */
    @Export
    public static boolean isMenuSection(Object name, Object title) {
        if (Objects.equals(name, title)) return true;
        for (String[] section : MENU_SECTIONS) {
            List<String> names = Arrays.asList(section);
            if (names.contains(name) && names.contains(title)) return true;
        }
        return false;
    }
}
