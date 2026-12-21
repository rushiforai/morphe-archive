package io.github.wunderwungiel.patches.eduvulcan.runtime;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.LinkedHashMap;
import java.util.Map;

/** Maps the portal's mailbox-scoped address books to the app's contact list. */
public final class ContactsMapper {
    private ContactsMapper() { }

    /** Fetches the employees, pupils and guardians that this mailbox may write to. */
    public static JsonArray addressBook(WebSession session, String box) throws Exception {
        String query = "?globalKeySkrzynka=" + PortalSite.encode(box);
        return map(session.get("api/Pracownicy" + query).getAsJsonArray(), session.get("api/Uczniowie" + query).getAsJsonArray(),
            session.get("api/Opiekunowie" + query).getAsJsonArray());
    }

    /** The app's groups are P for employees, U for pupils and O for guardians. */
    public static JsonArray map(JsonArray employees, JsonArray pupils, JsonArray guardians) {
        Map<String, JsonObject> contacts = new LinkedHashMap<>();
        add(contacts, employees, "P");
        add(contacts, pupils, "U");
        add(contacts, guardians, "O");
        JsonArray answer = new JsonArray();
        for (JsonObject contact : contacts.values()) answer.add(contact);
        // One odd row is skipped, but a list without a single usable one means that the portal has changed.
        if (answer.size() == 0 && employees.size() + pupils.size() + guardians.size() > 0) throw new IllegalStateException("No usable contact");
        return answer;
    }

    private static void add(Map<String, JsonObject> contacts, JsonArray rows, String group) {
        for (JsonElement item : rows) {
            if (!item.isJsonObject()) continue;
            JsonObject row = item.getAsJsonObject();
            String key = optional(row, "skrzynkaGlobalKey");
            String name = optional(row, "nazwa");
            // The same person can be listed under two classes or roles. The first entry wins.
            if (key.trim().isEmpty() || name.trim().isEmpty() || contacts.containsKey(key)) continue;
            JsonObject contact = new JsonObject();
            contact.addProperty("Id", key);
            contact.addProperty("GlobalKey", key);
            String pseudonym = optional(row, "pseudonim");
            contact.addProperty("Name", pseudonym.isEmpty() ? name : name + " (" + pseudonym + ")");
            // The app itself sets owner, partition and initials.
            contact.addProperty("Group", group);
            contact.addProperty("Header", false);
            String displayedClass = optional(row, "oddzial");
            if (!displayedClass.isEmpty()) {
                JsonObject extras = new JsonObject();
                extras.addProperty("DisplayedClass", displayedClass);
                contact.add("Extras", extras);
            }
            contacts.put(key, contact);
        }
    }

    private static String optional(JsonObject row, String name) {
        JsonElement value = row.get(name);
        return value == null || !value.isJsonPrimitive() ? "" : value.getAsString();
    }
}
