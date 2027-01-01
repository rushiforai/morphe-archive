/*
 * Copyright (C) 2026 toidicakhia
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package me.toidicakhia.extension.locket.chat;

import java.io.IOException;
import java.io.Writer;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

final class LocketChatTranscript {
    enum Format {
        TXT("text/plain", ".txt"),
        JSON("application/json", ".json");

        final String mimeType;
        final String suffix;

        Format(String mimeType, String suffix) {
            this.mimeType = mimeType;
            this.suffix = suffix;
        }
    }

    static final class Reaction {
        final String senderId;
        final String emoji;
        final Instant sentAt;

        Reaction(String senderId, String emoji, Instant sentAt) {
            this.senderId = senderId;
            this.emoji = emoji;
            this.sentAt = sentAt;
        }

        String senderId() { return senderId; }
        String emoji() { return emoji; }
        Instant sentAt() { return sentAt; }
    }

    static final class Message {
        final String id;
        final String senderId;
        final Instant sentAt;
        final String text;
        final String kind;
        final String momentId;
        final String caption;
        final List<Reaction> reactions;

        Message(String id, String senderId, Instant sentAt, String text, String kind,
                String momentId, String caption, List<Reaction> reactions) {
            this.id = id;
            this.senderId = senderId;
            this.sentAt = sentAt;
            this.text = text;
            this.kind = kind;
            this.momentId = momentId;
            this.caption = caption;
            this.reactions = reactions;
        }

        String id() { return id; }
        String senderId() { return senderId; }
        Instant sentAt() { return sentAt; }
        String text() { return text; }
        String kind() { return kind; }
        String momentId() { return momentId; }
        String caption() { return caption; }
        List<Reaction> reactions() { return reactions; }
    }

    final String conversationId;
    final String type;
    final String title;
    final List<Message> messages;

    LocketChatTranscript(String conversationId, String type, String title, List<Message> messages) {
        this.conversationId = conversationId;
        this.type = type;
        this.title = title;
        Map<String, Message> byId = new LinkedHashMap<>();
        for (Message message : messages) {
            byId.merge(message.id(), message,
                    (existing, candidate) -> candidate.sentAt().isAfter(existing.sentAt()) ? candidate : existing);
        }
        List<Message> ordered = new ArrayList<>(byId.values());
        ordered.sort(Comparator.comparing(Message::sentAt));
        this.messages = List.copyOf(ordered);
    }

    void write(Writer out, Format format) throws IOException, JSONException {
        if (format == Format.TXT) {
            writeText(out);
            return;
        }
        // Write one message at a time so large exports do not need a second in-memory log.
        JSONObject header = new JSONObject()
                .put("version", 1)
                .put("conversationId", conversationId)
                .put("type", type)
                .put("title", title);
        String metadata = header.toString();
        out.write(metadata.substring(0, metadata.length() - 1));
        out.write(",\"messages\":[");
        String separator = "\n";
        for (Message message : messages) {
            out.write(separator);
            out.write(messageJson(message).toString());
            separator = ",\n";
        }
        out.write("\n]}\n");
    }

    private void writeText(Writer out) throws IOException {
        out.write("Locket Chat · " + (title.isBlank() ? conversationId : title) + "\n");
        out.write("Conversation: " + conversationId + " (" + type + ")\n\n");
        for (Message message : messages) {
            out.write("[" + message.sentAt() + "] " + message.senderId() + ": ");
            if (!"text".equals(message.kind())) {
                out.write("[" + message.kind());
                if (message.momentId() != null) out.write(" " + message.momentId());
                out.write("] ");
            }
            out.write(message.text());
            out.write("\n");
            if (message.caption() != null && !message.caption().isEmpty()) {
                out.write("  Caption: " + message.caption() + "\n");
            }
            for (Reaction reaction : message.reactions()) {
                out.write("  Reaction: " + reaction.emoji() + " · " + reaction.senderId()
                        + " · " + reaction.sentAt() + "\n");
            }
            out.write("\n");
        }
    }

    private static JSONObject messageJson(Message message) throws JSONException {
        JSONArray reactions = new JSONArray();
        for (Reaction reaction : message.reactions()) {
            reactions.put(new JSONObject()
                    .put("senderId", reaction.senderId())
                    .put("emoji", reaction.emoji())
                    .put("sentAt", reaction.sentAt().toString()));
        }
        return new JSONObject()
                .put("id", message.id())
                .put("senderId", message.senderId())
                .put("sentAt", message.sentAt().toString())
                .put("type", message.kind())
                .put("text", message.text())
                .put("momentId", message.momentId() == null ? JSONObject.NULL : message.momentId())
                .put("caption", message.caption() == null ? JSONObject.NULL : message.caption())
                .put("reactions", reactions);
    }
}
