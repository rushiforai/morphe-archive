package app.lowmist.extension.telegramx.restrictions;

import androidx.annotation.Nullable;

import org.drinkless.tdlib.TdApi;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import app.lowmist.extension.telegramx.downloads.SaveFilesPatch;
import app.lowmist.extension.telegramx.tdlib.TdlibHook;
import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.ResourceUtils;
import app.morphe.extension.shared.Utils;

/**
 * Sends messages of a restricted chat to another chat.
 * <p>
 * Telegram rejects forwarding these messages, and also rejects sending a file again if it recognizes the file. So the
 * files are downloaded, copied, and uploaded as if the user picked them. The new messages have no link to the original.
 */
final class RestrictedForwarder {

    /**
     * The same as the user starting a download in a chat.
     */
    private static final int DOWNLOAD_PRIORITY = 32;
    private static final int DOWNLOAD_TIMEOUT_MINUTES = 120;
    private static final int REQUEST_TIMEOUT_MINUTES = 2;
    /**
     * Enough to upload large files, and to send a message again after it failed.
     */
    private static final long KEEP_COPIES_MILLISECONDS = 2 * 24 * 60 * 60 * 1000L;

    /**
     * A single thread, so messages are always sent in the order the user forwarded them.
     */
    private static final ExecutorService executor = Executors.newSingleThreadExecutor();

    private final int clientId;
    private final TdApi.ForwardMessages request;
    private final MessageCopier copier;

    private RestrictedForwarder(int clientId, TdApi.ForwardMessages request) {
        this.clientId = clientId;
        this.request = request;
        this.copier = new MessageCopier(this::copyFile, request.removeCaption);
    }

    static void forward(int clientId, TdApi.ForwardMessages request) {
        executor.execute(() -> {
            try {
                new RestrictedForwarder(clientId, request).run();
            } catch (Exception ex) {
                Logger.printInfo(() -> "Could not forward", ex);
                showFailed(request.messageIds.length, ex.getMessage());
            }
        });
    }

    private void run() throws Exception {
        deleteOldCopies();

        TdApi.Messages result = (TdApi.Messages) send(new TdApi.GetMessages(request.fromChatId, request.messageIds));

        Utils.showToastShort(ResourceUtils.getString("lowmist_forward_started"));

        int failed = 0;
        String reason = null;
        for (List<TdApi.Message> album : groupAlbums(result.messages)) {
            List<TdApi.InputMessageContent> contents = new ArrayList<>();
            for (TdApi.Message message : album) {
                try {
                    TdApi.InputMessageContent content = message != null && RestrictedContentPatch.canUnlock(message)
                            ? copier.copy(message.content)
                            : null;
                    if (content == null) {
                        failed++;
                    } else {
                        contents.add(content);
                    }
                } catch (IOException ex) {
                    Logger.printInfo(() -> "Could not copy message", ex);
                    failed++;
                    reason = ex.getMessage();
                }
            }

            try {
                sendCopies(contents);
            } catch (IOException ex) {
                Logger.printInfo(() -> "Could not send copies", ex);
                failed += contents.size();
                reason = ex.getMessage();
            }
        }

        if (failed > 0) showFailed(failed, reason);
    }

    private void sendCopies(List<TdApi.InputMessageContent> contents) throws Exception {
        if (contents.isEmpty()) return;

        TdApi.MessageSendOptions options = getOptions(request.options, request.messageIds.length, contents.size());
        if (contents.size() == 1) {
            send(new TdApi.SendMessage(request.chatId, request.topicId, null, options, null, contents.get(0)));
        } else {
            send(new TdApi.SendMessageAlbum(
                    request.chatId, request.topicId, null, options, contents.toArray(new TdApi.InputMessageContent[0])
            ));
        }
    }

    /**
     * Some people only accept messages that are paid for with Stars. The app asks the user to pay for all of the
     * messages at once, but each request must have the price of only its own messages.
     */
    @Nullable
    static TdApi.MessageSendOptions getOptions(@Nullable TdApi.MessageSendOptions options, int totalMessages, int messages) {
        if (options == null || options.paidMessageStarCount == 0) return options;

        return new TdApi.MessageSendOptions(
                options.suggestedPostInfo, options.disableNotification, options.fromBackground, options.protectContent,
                options.allowPaidBroadcast, options.paidMessageStarCount / totalMessages * messages,
                options.updateOrderOfInstalledStickerSets, options.schedulingState, options.effectId, options.sendingId,
                options.onlyPreview
        );
    }

    /**
     * @return The messages in the same order. Photos and videos that are shown together are in the same list.
     */
    static List<List<TdApi.Message>> groupAlbums(TdApi.Message[] messages) {
        List<List<TdApi.Message>> groups = new ArrayList<>();
        long lastAlbumId = 0;
        for (TdApi.Message message : messages) {
            long albumId = message == null ? 0 : message.mediaAlbumId;
            if (albumId == 0 || albumId != lastAlbumId) groups.add(new ArrayList<>());
            groups.get(groups.size() - 1).add(message);
            lastAlbumId = albumId;
        }
        return groups;
    }

    private TdApi.Object send(TdApi.Function<?> function) throws IOException, InterruptedException {
        return send(function, REQUEST_TIMEOUT_MINUTES);
    }

    private TdApi.Object send(TdApi.Function<?> function, int timeoutMinutes) throws IOException, InterruptedException {
        TdApi.Object result = TdlibHook.requestAndWait(clientId, function, timeoutMinutes);
        if (result instanceof TdApi.Error error) throw new IOException(error.message);
        return result;
    }

    private TdApi.InputFile copyFile(TdApi.File file, @Nullable String name) throws IOException, InterruptedException {
        // Returns immediately if the file is already downloaded.
        TdApi.File downloaded = (TdApi.File) send(
                new TdApi.DownloadFile(file.id, DOWNLOAD_PRIORITY, 0, 0, true), DOWNLOAD_TIMEOUT_MINUTES
        );
        if (!downloaded.local.isDownloadingCompleted) throw new IOException("Download was stopped");

        File source = new File(downloaded.local.path);

        // The name of the file is the name that others see, so use a folder to make the path unique.
        File folder = new File(getCopiesFolder(), UUID.randomUUID().toString());
        if (!folder.mkdirs()) throw new IOException("Cannot create folder");

        File copy = new File(folder, new File(Utils.isNotEmpty(name) ? name : source.getName()).getName());
        try (InputStream input = new FileInputStream(source); OutputStream output = new FileOutputStream(copy)) {
            SaveFilesPatch.copy(input, output);
        }
        return new TdApi.InputFileLocal(copy.getPath());
    }

    private static File getCopiesFolder() {
        return new File(Utils.getContext().getCacheDir(), "lowmist_forward");
    }

    private static void deleteOldCopies() {
        File[] folders = getCopiesFolder().listFiles();
        if (folders == null) return;

        final long now = System.currentTimeMillis();
        for (File folder : folders) {
            if (now - folder.lastModified() < KEEP_COPIES_MILLISECONDS) continue;

            File[] files = folder.listFiles();
            if (files != null) {
                for (File file : files) Utils.deleteQuietly(file);
            }
            Utils.deleteQuietly(folder);
        }
    }

    private static void showFailed(int count, @Nullable String reason) {
        String message = String.format(ResourceUtils.getString("lowmist_forward_failed"), count);
        Utils.showToastLong(reason == null ? message : message + "\n" + reason);
    }
}
