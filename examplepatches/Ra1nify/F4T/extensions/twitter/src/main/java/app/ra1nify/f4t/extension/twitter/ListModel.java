package app.ra1nify.f4t.extension.twitter;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Parsed view of a host Twitter List item captured from ALL_SUBSCRIBED_LISTS,
 * LIST_MANAGEMENT, or SUGGESTED_LISTS streams.
 */
public final class ListModel {

    public String id = "";
    public String name = "";
    public String description = "";
    public String ownerHandle = "";
    public String bannerUrl = "";
    public int memberCount = -1;
    public int subscriberCount = -1;
    public boolean isPrivate;
    public boolean isOwned;
    public boolean muted;
    public boolean following;

    public ListModel() {
    }

    static ListModel fromItem(Object item) {
        if (item == null) return null;
        String raw;
        try {
            raw = item.toString();
        } catch (Throwable ignored) {
            return null;
        }
        if (raw == null || (!raw.contains("List(") && !raw.contains("TwitterList")
                && !raw.contains("listId="))) {
            return null;
        }
        String listName = extractField(raw, "name");
        String listId = extractField(raw, "listId");
        if (listId.isEmpty()) listId = extractField(raw, "id");
        if (listName.isEmpty() && listId.isEmpty()) return null;

        ListModel model = new ListModel();
        model.id = listId;
        model.name = listName.isEmpty() ? "list" : listName;
        model.description = extractField(raw, "description");
        model.ownerHandle = extractField(raw, "screenName");
        String mode = extractField(raw, "mode");
        model.isPrivate = "private".equalsIgnoreCase(mode)
                || "true".equalsIgnoreCase(extractField(raw, "isPrivate"));
        model.isOwned = "true".equalsIgnoreCase(extractField(raw, "isOwned"))
                || "true".equalsIgnoreCase(extractField(raw, "isOwner"));
        return model;
    }

    static List<ListModel> fromItems(List<Object> items) {
        List<ListModel> out = new ArrayList<>();
        if (items == null) return out;
        for (Object item : items) {
            ListModel parsed = fromItem(item);
            if (parsed != null) out.add(parsed);
        }
        return out;
    }

    private static String extractField(String raw, String field) {
        Matcher m = Pattern.compile("\\b" + Pattern.quote(field) + "=([^,\\)\\]]+)").matcher(raw);
        if (!m.find()) return "";
        String value = m.group(1).trim();
        return "null".equals(value) ? "" : value;
    }
}
