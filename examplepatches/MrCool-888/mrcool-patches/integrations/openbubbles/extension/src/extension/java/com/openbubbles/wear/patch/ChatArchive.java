package com.openbubbles.wear.patch;

import android.util.JsonWriter;
import android.webkit.MimeTypeMap;

import com.localob.messaging.app.messaging.MessagePartsKt;
import com.localob.messaging.backend.db.Attachment;
import com.localob.messaging.backend.db.Attachment_;
import com.localob.messaging.backend.db.Chat;
import com.localob.messaging.backend.db.Chat_;
import com.localob.messaging.backend.db.Database;
import com.localob.messaging.backend.db.Message;
import com.localob.messaging.backend.db.Message_;
import com.localob.messaging.backend.domain.ContentRun;
import com.localob.messaging.backend.domain.LivePhotoMotion;
import com.localob.messaging.backend.domain.MessageContent;

import io.objectbox.query.Query;
import io.objectbox.query.QueryBuilder;

import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InterruptedIOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.Collections;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.zip.Deflater;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

/** Produces a portable archive from the selected chat's local history. */
final class ChatArchive {
    private ChatArchive() { }

    static final class Summary {
        int messages;
        int media;
        int unavailable;
    }

    static Summary write(String chatGuid, File cache, OutputStream output) throws IOException {
        Database database = Database.INSTANCE;
        Chat chat;
        try (Query<Chat> query = database.getChats().query()
                .equal(Chat_.guid, chatGuid, QueryBuilder.StringOrder.CASE_SENSITIVE)
                .isNull(Chat_.dateDeleted).build()) {
            chat = query.findUnique();
        }
        if (chat == null) throw new FileNotFoundException("The selected conversation is unavailable");

        long[] messageIds;
        long chatId = chat.getId();
        // Snapshot the order and membership without retaining message bodies or a long read transaction.
        try (Query<Message> query = database.getMessages().query()
                .equal(Message_.chatId, chatId).isNull(Message_.dateDeleted)
                .order(Message_.dateCreated).order(Message_.id).build()) {
            messageIds = query.findIds();
        }
        checkInterrupted();

        File transcript = File.createTempFile("chat-export-", ".json", cache);
        File mediaDirectory = database.getAttachmentsDir();
        Summary summary = new Summary();
        try (ZipOutputStream zip = new ZipOutputStream(new BufferedOutputStream(output))) {
            zip.setLevel(Deflater.NO_COMPRESSION);
            try (JsonWriter json = new JsonWriter(Files.newBufferedWriter(transcript.toPath(), StandardCharsets.UTF_8));
                 Query<Attachment> attachments = database.getAttachments().query()
                         .equal(Attachment_.messageId, 0).order(Attachment_.id).build()) {
                json.setIndent("  ");
                json.beginObject();
                json.name("formatVersion").value(1);
                json.name("chat").beginObject();
                json.name("id").value(chatGuid);
                json.name("name").value(chat.getDisplayName());
                json.endObject();
                json.name("messages").beginArray();
                for (long id : messageIds) {
                    checkInterrupted();
                    Message message = database.getMessages().get(id);
                    if (message == null || message.getDateDeleted() != null ||
                            message.getChat().getTargetId() != chatId) continue;
                    List<Attachment> linked = attachments.setParameter(Attachment_.messageId, id).find();
                    writeMessage(json, zip, message, linked, mediaDirectory, summary);
                    summary.messages++;
                }
                json.endArray();
                json.name("mediaFiles").value(summary.media);
                json.name("unavailableMediaFiles").value(summary.unavailable);
                json.endObject();
            }
            zip.setLevel(Deflater.DEFAULT_COMPRESSION);
            try (FileInputStream text = new FileInputStream(transcript)) {
                writeEntry(zip, "messages.json", text);
            }
        } finally {
            transcript.delete();
        }
        return summary;
    }

    private static void writeMessage(JsonWriter json, ZipOutputStream zip, Message message,
                                     List<Attachment> attachments, File mediaDirectory, Summary summary)
            throws IOException {
        String storedSummary = message.getDbMessageSummaryInfo();
        if (storedSummary != null) {
            // ObjectBox can restore the persisted summary without updating the row's retraction flow.
            message.setDbMessageSummaryInfo(storedSummary);
        }
        Set<Integer> retracted = message.getRetractedPartsFlow().getValue();
        if (retracted == null) retracted = Collections.emptySet();
        Set<String> visibleMedia = retracted.isEmpty() ? Collections.emptySet() : new HashSet<>();
        String text = visibleText(message, retracted, visibleMedia);

        json.beginObject();
        json.name("id").value(message.getGuid());
        Date created = message.getDateCreated();
        json.name("timestamp").value(created == null ? null : created.toInstant().toString());
        json.name("sender").value(message.getSender());
        json.name("fromMe").value(message.isFromMe());
        json.name("text").value(text);
        if (retracted.isEmpty() && message.getSubject() != null) json.name("subject").value(message.getSubject());
        if (message.getThreadOriginatorGuid() != null) json.name("replyTo").value(message.getThreadOriginatorGuid());
        if (message.getAssociatedMessageGuid() != null) {
            json.name("associatedMessage").beginObject();
            json.name("id").value(message.getAssociatedMessageGuid());
            json.name("type").value(message.getAssociatedMessageType());
            json.name("emoji").value(message.getAssociatedMessageEmoji());
            json.endObject();
        }
        json.name("attachments").beginArray();
        for (Attachment attachment : attachments) {
            checkInterrupted();
            if (retracted.isEmpty() || visibleMedia.contains(attachment.getGuid())) {
                writeAttachment(json, zip, attachment, mediaDirectory, summary);
            }
        }
        json.endArray();
        json.endObject();
    }

    private static String visibleText(Message message, Set<Integer> retracted, Set<String> visibleMedia) {
        if (retracted.isEmpty() && message.getText() != null) return message.getText();
        message.refreshContentFlow();
        MessageContent content = message.getContentFlow().getValue();
        if (content == null) return retracted.isEmpty() ? null : "Message unsent";
        List<List<ContentRun>> parts = MessagePartsKt.groupContentRuns(content.getRuns());
        boolean visible = false;
        StringBuilder result = new StringBuilder();
        for (int index = 0; index < parts.size(); index++) {
            if (retracted.contains(index)) continue;
            visible = true;
            for (ContentRun run : parts.get(index)) {
                if (run instanceof ContentRun.Text) {
                    result.append(((ContentRun.Text) run).getText());
                } else if (run instanceof ContentRun.Mention) {
                    result.append(((ContentRun.Mention) run).getDisplayText());
                } else if (run instanceof ContentRun.AttachmentRef && !retracted.isEmpty()) {
                    visibleMedia.add(((ContentRun.AttachmentRef) run).getAttachment().getGuid());
                }
            }
        }
        return visible || retracted.isEmpty() ? result.toString() : "Message unsent";
    }

    private static void writeAttachment(JsonWriter json, ZipOutputStream zip, Attachment attachment,
                                        File mediaDirectory, Summary summary) throws IOException {
        String name = attachment.getFileName();
        String mime = mediaMime(attachment.getMimeType(), name);
        if (mime == null) return;

        attachment.refreshFlows();
        File file = readableFile(mediaDirectory, attachment.getLocalPathFlow().getValue());
        if (file == null && attachment.getGuid() != null && BridgeOps.backend() != null) {
            if (Boolean.TRUE.equals(attachment.isDownloaded())) {
                // The stock downloader skips files flagged as cached, even when the file is missing.
                attachment.setDownloaded(false);
                attachment.refreshFlows();
            }
            download(attachment::download);
            attachment.refreshFlows();
            file = readableFile(mediaDirectory, attachment.getLocalPathFlow().getValue());
        }
        String prefix = "attachments/" + attachment.getId() + "-";
        writeMedia(json, zip, name, mime, prefix + "original-" + safeName(name, mime), file, summary);

        LivePhotoMotion motion = attachment.getLivePhoto();
        if (motion == null) return;
        File movie = readableFile(mediaDirectory, motion.getLocalPathFlow().getValue());
        if (movie == null && BridgeOps.backend() != null) {
            download(motion::download);
            movie = readableFile(mediaDirectory, motion.getLocalPathFlow().getValue());
        }
        writeMedia(json, zip, "Live Photo motion.mov", "video/quicktime", prefix + "live-photo.mov", movie, summary);
    }

    private static void writeMedia(JsonWriter json, ZipOutputStream zip, String name, String mime,
                                   String entry, File source, Summary summary) throws IOException {
        boolean saved = false;
        if (source != null) {
            FileInputStream input;
            try {
                input = new FileInputStream(source);
            } catch (FileNotFoundException disappeared) {
                input = null;
            }
            if (input != null) {
                try (FileInputStream media = input) {
                    writeEntry(zip, entry, media);
                }
                saved = true;
            }
        }
        json.beginObject();
        json.name("name").value(name);
        json.name("mimeType").value(mime);
        if (saved) {
            json.name("file").value(entry);
            summary.media++;
        } else {
            json.name("unavailable").value(true);
            summary.unavailable++;
        }
        json.endObject();
    }

    private static File readableFile(File root, String path) {
        if (path == null) return null;
        try {
            return CompanionMediaProvider.containedFile(root, new File(path));
        } catch (IOException missing) {
            return null;
        }
    }

    private static void download(BridgeOps.SuspendCall<Boolean> call) throws IOException {
        try {
            BridgeOps.Await.await(call, CompanionMediaProvider.DOWNLOAD_TIMEOUT_MS);
        } catch (InterruptedException cancelled) {
            Thread.currentThread().interrupt();
            checkInterrupted();
        } catch (Exception unavailable) {
            // The native backend may be offline or no longer have the media.
        }
        checkInterrupted();
    }

    private static String mediaMime(String mime, String name) {
        String value = mime == null ? "" : mime.toLowerCase(Locale.ROOT).trim();
        if (isMedia(value)) return value;
        int dot = name == null ? -1 : name.lastIndexOf('.');
        if (dot < 0) return null;
        String inferred = MimeTypeMap.getSingleton().getMimeTypeFromExtension(
                name.substring(dot + 1).toLowerCase(Locale.ROOT));
        return isMedia(inferred) ? inferred : null;
    }

    private static boolean isMedia(String mime) {
        return mime != null && (mime.startsWith("image/") || mime.startsWith("video/"));
    }

    private static String safeName(String name, String mime) {
        String safe = name == null ? "" : name.replaceAll("[^a-zA-Z0-9._ -]", "_").trim();
        int dot = safe.lastIndexOf('.');
        String extension = dot >= 0 ? safe.substring(dot + 1) : "";
        String base = dot >= 0 ? safe.substring(0, dot) : safe;
        base = base.replaceAll("^[. ]+|[. ]+$", "");
        if (base.isEmpty()) base = "media";
        if (!extension.matches("[a-zA-Z0-9]{1,10}")) {
            extension = MimeTypeMap.getSingleton().getExtensionFromMimeType(mime);
        }
        return base.substring(0, Math.min(base.length(), 96)) + (extension == null ? "" : "." + extension);
    }

    private static void writeEntry(ZipOutputStream zip, String name, FileInputStream input) throws IOException {
        zip.putNextEntry(new ZipEntry(name));
        byte[] buffer = new byte[64 * 1024];
        int read;
        while ((read = input.read(buffer)) != -1) {
            checkInterrupted();
            zip.write(buffer, 0, read);
        }
        zip.closeEntry();
    }

    static void checkInterrupted() throws InterruptedIOException {
        if (Thread.currentThread().isInterrupted()) throw new InterruptedIOException("Chat export cancelled");
    }
}
