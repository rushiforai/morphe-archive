package app.template.extension.brave;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;

/**
 * What "Choose long-press menu entries" offers, and the filter itself. An entry is known by the resource name of its menu
 * id ("contextmenu_copy_image"), never by its title. Entries without a choice here always stay.
 */
final class LongPressMenuChoices {
    private static final String PREFIX = "contextmenu_";

    /** One line of the list: a key that is saved, the text, and the menu entries it stands for (without the prefix). */
    static final class Choice {
        final String key;
        final String label;
        final String[] entries;

        Choice(String key, String label, String... entries) {
            this.key = key;
            this.label = label;
            this.entries = entries;
        }
    }

    /** The keys are saved on the device: never rename one. */
    static final Choice[] ALL = {
            new Choice("link_new_tab", "Link: open in new tab", "open_in_new_tab", "open_in_new_chrome_tab"),
            new Choice("link_group", "Link: open in tab group", "open_in_new_tab_in_group"),
            new Choice("link_private", "Link: open in private tab", "open_in_incognito_tab", "open_in_incognito_window",
                    "open_in_chrome_incognito_tab"),
            new Choice("link_window", "Link: open in another window", "open_in_other_window", "open_in_new_window"),
            new Choice("link_preview", "Link: preview page", "open_in_ephemeral_tab"),
            new Choice("link_copy", "Link: copy address", "copy_link_address"),
            new Choice("link_copy_clean", "Link: copy clean link", "copy_clean_link"),
            new Choice("link_copy_text", "Link: copy text", "copy_link_text"),
            new Choice("link_download", "Link: download", "save_link_as"),
            new Choice("link_share", "Link: share", "share_link"),
            new Choice("link_read_later", "Link: add to reading list", "read_later"),
            new Choice("image_open", "Picture: open", "open_image", "open_image_in_new_tab"),
            new Choice("image_preview", "Picture: preview", "open_image_in_ephemeral_tab"),
            new Choice("image_copy", "Picture: copy", "copy_image"),
            new Choice("image_download", "Picture: download", "save_image"),
            new Choice("image_share", "Picture: share", "share_image"),
            new Choice("image_search", "Picture: search the web for it", "search_by_image",
                    "search_image_with_google_lens", "shop_image_with_google_lens"),
            new Choice("video_download", "Video: download", "save_video"),
            new Choice("video_frame", "Video: copy or download frame", "copy_video_frame", "download_video_frame"),
            new Choice("video_pip", "Video: picture in picture", "picture_in_picture"),
            new Choice("contact", "Phone number or email: call, message, add to contacts", "call", "send_message",
                    "add_to_contacts"),
            new Choice("page_navigation", "Page: back, forward, reload", "back", "forward", "reload"),
            new Choice("page_save", "Page: download, share, print", "save_page", "share_page", "print_page"),
            new Choice("page_send", "Page: send to your device, QR code", "send_tab_to_self", "create_qr_code"),
            new Choice("page_read", "Page: reading mode, translate", "open_in_reading_mode", "translate"),
            new Choice("page_lens", "Page: search with Google Lens", "search_tab_with_google_lens"),
            new Choice("page_developer", "Page: view source, inspect", "view_page_source", "inspect_element"),
            new Choice("ai", "Ask Brave or Gemini", "ask_gemini", "ask_gemini_image", "ask_google_about_page",
                    "ask_google_about_image"),
    };

    /** Reads the resource name of a menu entry's id; null when it has none. */
    interface Names {
        String nameOf(Object entry);
    }

    private LongPressMenuChoices() { }

    static String[] labels() {
        String[] labels = new String[ALL.length];
        for (int i = 0; i < ALL.length; i++) labels[i] = ALL[i].label;
        return labels;
    }

    /** Ticked = shown. */
    static boolean[] shown(Set<String> hiddenKeys) {
        boolean[] shown = new boolean[ALL.length];
        for (int i = 0; i < ALL.length; i++) shown[i] = !hiddenKeys.contains(ALL[i].key);
        return shown;
    }

    static Set<String> hiddenKeys(boolean[] shown) {
        Set<String> keys = new HashSet<>();
        for (int i = 0; i < ALL.length; i++) if (!shown[i]) keys.add(ALL[i].key);
        return keys;
    }

    /** Resource names of the entries that are switched off. */
    static Set<String> hiddenNames(Set<String> hiddenKeys) {
        Set<String> names = new HashSet<>();
        for (Choice choice : ALL) {
            if (hiddenKeys.contains(choice.key)) for (String entry : choice.entries) names.add(PREFIX + entry);
        }
        return names;
    }

    /**
     * Takes the hidden entries out of the menu's groups. Nothing changes when none is hidden or when nothing would be
     * left: Brave does not open a menu without entries. A group that loses all its entries goes too, because Brave draws
     * a line before every group. All entries are looked at before the first one is taken out.
     */
    static List<Object> filter(List<Object> groups, Set<String> hiddenNames, Names names) {
        if (hiddenNames.isEmpty()) return groups;
        List<boolean[]> marks = new ArrayList<>();
        int hidden = 0;
        int left = 0;
        for (Object group : groups) {
            List<Boolean> drops = new ArrayList<>();
            for (Object entry : (Iterable<?>) group) {
                String name = names.nameOf(entry);
                boolean drop = name != null && hiddenNames.contains(name);
                drops.add(drop);
                if (drop) hidden++;
                else left++;
            }
            boolean[] mark = new boolean[drops.size()];
            for (int i = 0; i < mark.length; i++) mark[i] = drops.get(i);
            marks.add(mark);
        }
        if (hidden == 0 || left == 0) return groups;

        List<Object> result = new ArrayList<>();
        for (int g = 0; g < marks.size(); g++) {
            Object group = groups.get(g);
            boolean[] mark = marks.get(g);
            boolean keep = mark.length == 0;
            Iterator<?> entries = ((Iterable<?>) group).iterator();
            for (boolean drop : mark) {
                entries.next();
                if (drop) entries.remove();
                else keep = true;
            }
            if (keep) result.add(group);
        }
        return result;
    }
}
