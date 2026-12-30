package app.southstar21.extension.pinterest.bar;

import android.content.Context;
import android.graphics.drawable.Drawable;
import android.widget.ImageView;

import app.southstar21.extension.pinterest.Res;
import app.southstar21.extension.shared.bar.BarIcon;
import app.southstar21.extension.shared.bar.BarTab;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Pinterest's tabs as the floating bar shows them: its own icons, names and the account's picture. */
final class TabIcons {
    private final Context context;
    private final Map<String, BarIcon> icons = new HashMap<>();
    /** The account's picture, while the bar has one. */
    private ImageView avatarView;
    private BarIcon avatar;

    TabIcons(Context context) {
        this.context = context;
    }

    /**
     * {@code tabs} for the floating bar, in order. A tab this version doesn't know shows the icon Pinterest
     * has for it now; one without an icon can't be shown and is left out.
     */
    List<BarTab> of(List<PinterestBar.Tab> tabs) {
        List<BarTab> out = new ArrayList<>();
        for (PinterestBar.Tab tab : tabs) {
            BarIcon icon = icon(tab);
            if (icon == null) continue;
            BarTab one = new BarTab(tab.id(), tab.label(), icon);
            if (tab.kind == PinterestBar.Kind.CREATE) one = one.button();
            out.add(tab.hasBadge() ? one.badge(BarTab.DOT) : one);
        }
        return out;
    }

    private BarIcon icon(PinterestBar.Tab tab) {
        ImageView shown = tab.icon();
        if (tab.kind == PinterestBar.Kind.PROFILE && shown != null && tab.isAvatar(shown)) {
            if (avatarView != shown) {
                avatarView = shown;
                // Follows the view: the picture may still be loading.
                avatar = BarIcon.live(shown, true);
            }
            return avatar;
        }
        boolean inbox = tab.kind == PinterestBar.Kind.NOTIFICATIONS && isInbox(context, tab.label());
        String key = tab.id() + inbox;
        BarIcon icon = icons.get(key);
        if (icon != null) return icon;
        icon = tab.kind == null ? null : of(context, tab.kind, inbox);
        if (icon == null && shown != null && shown.getDrawable() != null) icon = BarIcon.of(shown.getDrawable(), null);
        if (icon != null) icons.put(key, icon);
        return icon;
    }

    /** Some accounts have an Inbox where others have Notifications, on the same view. */
    static boolean isInbox(Context context, CharSequence label) {
        int id = Res.id(context, "nav_bar_tab_label_inbox", "string");
        return id != 0 && label != null && context.getString(id).contentEquals(label);
    }

    /** Pinterest's drawables for a kind of tab, outlined and filled, or null if they're gone. */
    static BarIcon of(Context context, PinterestBar.Kind kind, boolean inbox) {
        Drawable plain = drawable(context, inbox ? "ic_speech_ellipsis_nonpds" : kind.icon);
        if (plain == null) return null;
        return BarIcon.of(plain, drawable(context, inbox ? "ic_speech_ellipsis_selected_nonpds" : kind.selectedIcon));
    }

    private static Drawable drawable(Context context, String name) {
        int id = name == null ? 0 : Res.id(context, name, "drawable");
        return id == 0 ? null : context.getDrawable(id);
    }

    /** What the previews show, and the bar until Pinterest has made its own: the same kinds of tabs as the live bar, a person for the account's picture. */
    static List<BarTab> preview(Context context, List<PinterestBar.Kind> kinds, boolean inbox) {
        List<BarTab> out = new ArrayList<>();
        for (PinterestBar.Kind kind : kinds) {
            boolean asInbox = inbox && kind == PinterestBar.Kind.NOTIFICATIONS;
            BarIcon icon = of(context, kind, asInbox);
            if (icon == null) continue;
            int label = Res.id(context, "nav_bar_tab_label_" + (asInbox ? "inbox" : kind.label), "string");
            BarTab tab = new BarTab(kind.name(), label == 0 ? "" : context.getString(label), icon);
            out.add(kind == PinterestBar.Kind.CREATE ? tab.button() : tab);
        }
        return out;
    }
}
