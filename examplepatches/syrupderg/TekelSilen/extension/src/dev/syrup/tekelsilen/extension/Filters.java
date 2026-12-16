package dev.syrup.tekelsilen.extension;

import android.content.pm.ShortcutInfo;

import com.netmera.NetmeraPushObject;
import com.netmera.data.NMCategoryPreference;
import com.vodafone.selfservis.core.ui.components.tray.model.SubItem;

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

    public static boolean isTariffNotification(NetmeraPushObject push) {
        if (!Settings.isOn("tariff_notifications")) return true;
        List<Integer> categories = push.getCategories();
        return categories != null && categories.contains(TARIFF_CATEGORY);
    }

    public static List<NetmeraPushObject> tariffNotifications(List<NetmeraPushObject> pushes) {
        List<NetmeraPushObject> kept = new ArrayList<>();
        for (NetmeraPushObject push : pushes) {
            if (push != null && isTariffNotification(push)) kept.add(push);
        }
        return kept;
    }

    public static List<NMCategoryPreference> tariffCategory(List<NMCategoryPreference> categories) {
        if (!Settings.isOn("tariff_notifications")) return categories;
        List<NMCategoryPreference> kept = new ArrayList<>();
        for (NMCategoryPreference category : categories) {
            Integer id = category.getCategoryId();
            if (id != null && id == TARIFF_CATEGORY) kept.add(category);
        }
        return kept;
    }

    public static Integer[] tariffCategoryIds() {
        return new Integer[] {TARIFF_CATEGORY};
    }

    /** Removes "Dijital servisler". It is found by its link because the title depends on the language. */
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
    public static List<ShortcutInfo> shortcuts(List<ShortcutInfo> shortcuts) {
        if (!Settings.isOn("clean_shortcuts")) return shortcuts;
        List<ShortcutInfo> kept = new ArrayList<>();
        for (ShortcutInfo shortcut : shortcuts) {
            String id = shortcut.getId();
            if (!id.equals("shortcut3") && !id.equals("shortcut4")) kept.add(shortcut);
        }
        return kept;
    }

    /** Whether an entry of the account menu belongs to the section with this title, in either language. */
    public static boolean isMenuSection(Object name, Object title) {
        if (Objects.equals(name, title)) return true;
        for (String[] section : MENU_SECTIONS) {
            List<String> names = Arrays.asList(section);
            if (names.contains(name) && names.contains(title)) return true;
        }
        return false;
    }
}
