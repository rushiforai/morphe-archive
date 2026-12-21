package io.github.wunderwungiel.patches.eduvulcan.runtime;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonNull;
import com.google.gson.JsonObject;

/**
 * Builds the app's message objects from a web list row and its details. Every method throws IllegalStateException when
 * a needed field is missing or the details belong to another message.
 */
public final class MessageMapper {
    private MessageMapper() { }

    /** @param reply the reply context, which alone names the sender's mailbox, or null for a withdrawn message */
    public static JsonObject received(JsonObject row, JsonObject details, String box, JsonObject reply) {
        JsonArray receivers = new JsonArray();
        receivers.add(contact(box, text(row, "skrzynka"), false));
        String senderKey = "";
        if (reply != null) {
            // The reply endpoint can return a different global key. Its numeric message ID and mailbox identify
            // the original, whereas the details endpoint independently verifies the list row's global key.
            if (!row.get("id").equals(reply.get("id")) ||
                !box.equals(text(reply, "uzytkownikSkrzynkaGlobalKey"))) throw new IllegalStateException("Wrong reply context");
            senderKey = text(reply, "nadawcaSkrzynkaGlobalKey");
        }
        return message(row, details, 1, contact(senderKey, text(details, "nadawca"), false), receivers);
    }

    /** @param readers every recipient with the time of reading, which the app counts in its list */
    public static JsonObject sent(JsonObject row, JsonObject details, JsonArray readers, String box) {
        JsonArray receivers = new JsonArray();
        for (JsonElement item : readers) {
            JsonObject reader = item.getAsJsonObject();
            JsonElement read = reader.get("dataPrzeczytania");
            if (read == null) throw new IllegalStateException("Missing dataPrzeczytania");
            receivers.add(contact("", text(reader, "nazwa"), !read.isJsonNull() && !read.getAsString().isEmpty()));
        }
        // The app reads the first recipient of a sent message without a check.
        if (receivers.size() == 0) throw new IllegalStateException("Missing recipients");
        return message(row, details, 2, contact(box, text(details, "nadawca"), false), receivers);
    }

    /**
     * Deleted messages can come from either folder. Unless the sender's key is the owner's mailbox, the app drops every
     * recipient with another key, and its preview fails without any recipient.
     */
    public static JsonObject deleted(JsonObject row, JsonObject details, String box) {
        String owner = text(row, "skrzynka");
        String sender = text(details, "nadawca");
        JsonArray receivers = new JsonArray();
        if (!sender.equals(owner)) {
            receivers.add(contact(box, owner, false));
            return message(row, details, 3, contact("", sender, false), receivers);
        }
        for (JsonElement name : array(details, "odbiorcy")) receivers.add(contact("", name.getAsString(), false));
        if (receivers.size() == 0) throw new IllegalStateException("Missing recipients");
        return message(row, details, 3, contact(box, sender, false), receivers);
    }

    private static JsonObject message(JsonObject row, JsonObject details, int folder, JsonObject sender, JsonArray receivers) {
        String key = text(row, "apiGlobalKey");
        if (key.isEmpty() || !key.equals(text(details, "apiGlobalKey"))) throw new IllegalStateException("Wrong details");
        String sent = text(details, "data");
        boolean withdrawn = flag(row, "wycofana");
        JsonElement body = details.get("tresc");
        JsonObject message = new JsonObject();
        message.addProperty("Id", key);
        message.addProperty("GlobalKey", key);
        // Preserve the inbox row key for the reply request. MessageSender resolves the web thread from its context.
        message.addProperty("ThreadKey", key);
        message.addProperty("Subject", text(details, "temat"));
        message.addProperty("Content", withdrawn && (body == null || body.isJsonNull()) ? "" : text(details, "tresc"));
        message.addProperty("Status", 1);
        message.addProperty("SentAt", sent);
        // The web does not say when a message was read. The app only checks whether this field is set and never shows it.
        if (flag(row, "przeczytana")) message.addProperty("ReadAt", sent);
        else message.add("ReadAt", JsonNull.INSTANCE);
        message.add("Sender", sender);
        message.add("Receiver", receivers);
        message.add("Attachments", AttachmentReader.links(array(details, "zalaczniki")));
        message.addProperty("Folder", folder);
        message.addProperty("Importance", flag(row, "wazna") ? 1 : 0);
        message.addProperty("Withdrawn", withdrawn);
        return message;
    }

    private static JsonObject contact(String key, String name, boolean read) {
        JsonObject contact = new JsonObject();
        contact.addProperty("Id", key);
        contact.addProperty("GlobalKey", key);
        contact.addProperty("Name", name);
        contact.addProperty("HasRead", read ? 1 : 0);
        return contact;
    }

    private static JsonArray array(JsonObject object, String name) {
        JsonElement value = object.get(name);
        if (value == null || !value.isJsonArray()) throw new IllegalStateException("Missing " + name);
        return value.getAsJsonArray();
    }

    static String text(JsonObject object, String name) {
        JsonElement value = object.get(name);
        if (value == null || !value.isJsonPrimitive() || !value.getAsJsonPrimitive().isString()) throw new IllegalStateException("Missing " + name);
        return value.getAsString();
    }

    static boolean flag(JsonObject object, String name) {
        JsonElement value = object.get(name);
        if (value == null || !value.isJsonPrimitive() || !value.getAsJsonPrimitive().isBoolean()) throw new IllegalStateException("Missing " + name);
        return value.getAsBoolean();
    }
}
