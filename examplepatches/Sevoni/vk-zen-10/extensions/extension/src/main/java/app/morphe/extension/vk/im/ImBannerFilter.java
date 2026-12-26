package app.morphe.extension.vk.im;

import java.util.ArrayList;
import java.util.List;

/**
 * Filters promo/info banners from the chat list (dialogs list), e.g. "Подарок ко Дню хоккея".
 *
 * DialogsListAdapter is backed by AsyncDiffUtilDelegationAdapter (xsna.rp4 in 10.4, xsna.xo4 in
 * 10.0) and receives a list of dialog items (xsna.s2s). Banner items:
 *   xsna.qj40  - InfoBarItem (holidays/gifts/friends info bar at the top of chat list)
 *   xsna.aaz   - FriendsBirthdayItem
 *   xsna.qmc0  - MidscreenBannerItem (and subclasses qmc0$a, qmc0$b, ...)
 *   xsna.ncr0  - PromoLinkItem
 * Legacy 10.0 names (ad40/q4z/rdc0/g1r0) are kept as a fallback; the ViewType check below works
 * even when obfuscated class names change again.
 */
@SuppressWarnings("unused")
public final class ImBannerFilter {
    private ImBannerFilter() {
    }

    public static List<?> filterItems(List<?> items) {
        if (items == null || items.isEmpty()) return items;
        ArrayList<Object> filtered = null;
        for (int i = 0; i < items.size(); i++) {
            Object item = items.get(i);
            boolean remove = isBannerItem(item);
            if (remove) {
                if (filtered == null) {
                    filtered = new ArrayList<>(items.size());
                    for (int j = 0; j < i; j++) filtered.add(items.get(j));
                }
            } else if (filtered != null) {
                filtered.add(item);
            }
        }
        return filtered != null ? filtered : items;
    }

    private static boolean isBannerItem(Object item) {
        if (item == null) return false;
        String name = item.getClass().getName();
        if (name.equals("xsna.qj40")       // InfoBarItem (VK 10.4)
                || name.equals("xsna.aaz") // FriendsBirthdayItem (VK 10.4)
                || name.equals("xsna.qmc0") // MidscreenBannerItem (VK 10.4)
                || name.startsWith("xsna.qmc0$")
                || name.equals("xsna.ncr0") // PromoLinkItem (VK 10.4)
                || name.equals("xsna.ad40") // legacy VK 10.0 names
                || name.equals("xsna.q4z")
                || name.equals("xsna.rdc0")
                || name.startsWith("xsna.rdc0$")
                || name.equals("xsna.g1r0")) {
            return true;
        }
        if (name.equals("xsna.d2s") || name.equals("xsna.jyr")) return false; // DialogItem - regular chat row
        // Fallback: any other dialogs-list item whose view type is one of the top banner types.
        try {
            java.lang.reflect.Method viewTypeMethod = item.getClass().getMethod("i");
            Object viewType = viewTypeMethod.invoke(item);
            if (viewType != null) {
                String vt = viewType.toString();
                return vt.equals("INFOBAR")
                        || vt.equals("HOLIDAYS_BANNER")
                        || vt.equals("FRIENDS_BIRTHDAY_BANNER")
                        || vt.equals("ONE_FRIEND_BIRTHDAY_BANNER")
                        || vt.equals("MIDSCREEN_BANNER")
                        || vt.equals("PROMO_LINK")
                        || vt.equals("MAX_AD");
            }
        } catch (Throwable ignored) {
        }
        return false;
    }
}
