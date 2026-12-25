package app.morphe.extension.vk.im;

import java.util.ArrayList;
import java.util.List;

/**
 * Filters promo/info banners from the chat list (dialogs list), e.g. "Подарок ко Дню хоккея".
 *
 * DialogsListAdapter is backed by AsyncDiffUtilDelegationAdapter (xsna.xo4) and receives a list of
 * dialog items (xsna.yyr). Banner items are:
 *   xsna.ad40  - InfoBarItem (holidays/gifts/friends info bar at the top of chat list)
 *   xsna.q4z   - FriendsBirthdayItem
 *   xsna.rdc0  - MidscreenBannerItem (and subclasses rdc0$a, rdc0$b, ...)
 *   xsna.g1r0  - PromoLinkItem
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
        if (name.equals("xsna.ad40")
                || name.equals("xsna.q4z")
                || name.equals("xsna.rdc0")
                || name.startsWith("xsna.rdc0$")
                || name.equals("xsna.g1r0")) {
            return true;
        }
        if (name.equals("xsna.jyr")) return false; // DialogItem - regular chat row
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
