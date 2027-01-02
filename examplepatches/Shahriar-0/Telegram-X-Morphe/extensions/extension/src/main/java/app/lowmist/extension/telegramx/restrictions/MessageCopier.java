package app.lowmist.extension.telegramx.restrictions;

import androidx.annotation.Nullable;

import org.drinkless.tdlib.TdApi;

/**
 * Creates a new message with the same content as a message that was received.
 */
final class MessageCopier {

    interface FileCopier {
        /**
         * @param name The name other people see, or null if the file has none.
         * @return A copy that Telegram sees as a new file.
         */
        TdApi.InputFile copy(TdApi.File file, @Nullable String name) throws Exception;
    }

    private static final int[] NO_STICKERS = {};

    private final FileCopier files;
    private final boolean removeCaption;

    MessageCopier(FileCopier files, boolean removeCaption) {
        this.files = files;
        this.removeCaption = removeCaption;
    }

    /**
     * Polls, games, giveaways, service messages and so on belong to the original chat, or need data the app does not have.
     */
    static boolean canCopy(TdApi.MessageContent content) {
        return content instanceof TdApi.MessageText
                || content instanceof TdApi.MessagePhoto
                || content instanceof TdApi.MessageVideo
                || content instanceof TdApi.MessageAnimation
                || content instanceof TdApi.MessageAudio
                || content instanceof TdApi.MessageDocument
                || content instanceof TdApi.MessageSticker
                || content instanceof TdApi.MessageVoiceNote
                || content instanceof TdApi.MessageVideoNote
                || content instanceof TdApi.MessageLocation
                || content instanceof TdApi.MessageVenue
                || content instanceof TdApi.MessageContact
                || content instanceof TdApi.MessageDice;
    }

    /**
     * @return The new content, or null if {@link #canCopy} is false.
     */
    @Nullable
    TdApi.InputMessageContent copy(TdApi.MessageContent content) throws Exception {
        if (content instanceof TdApi.MessageText text) {
            return new TdApi.InputMessageText(text.text, text.linkPreviewOptions, false);
        }
        if (content instanceof TdApi.MessagePhoto message) {
            TdApi.PhotoSize size = getLargest(message.photo.sizes);
            return new TdApi.InputMessagePhoto(
                    new TdApi.InputPhoto(
                            files.copy(size.photo, null), null, null, NO_STICKERS, size.width, size.height
                    ),
                    caption(message.caption), message.showCaptionAboveMedia, null, message.hasSpoiler
            );
        }
        if (content instanceof TdApi.MessageVideo message) {
            TdApi.Video video = message.video;
            return new TdApi.InputMessageVideo(
                    new TdApi.InputVideo(
                            files.copy(video.video, video.fileName), thumbnail(video.thumbnail), null,
                            message.startTimestamp, NO_STICKERS, video.duration, video.width, video.height,
                            video.supportsStreaming
                    ),
                    caption(message.caption), message.showCaptionAboveMedia, null, message.hasSpoiler
            );
        }
        if (content instanceof TdApi.MessageAnimation message) {
            TdApi.Animation animation = message.animation;
            return new TdApi.InputMessageAnimation(
                    new TdApi.InputAnimation(
                            files.copy(animation.animation, animation.fileName), thumbnail(animation.thumbnail),
                            NO_STICKERS, animation.duration, animation.width, animation.height
                    ),
                    caption(message.caption), message.showCaptionAboveMedia, message.hasSpoiler
            );
        }
        if (content instanceof TdApi.MessageAudio message) {
            TdApi.Audio audio = message.audio;
            return new TdApi.InputMessageAudio(
                    new TdApi.InputAudio(
                            files.copy(audio.audio, audio.fileName), thumbnail(audio.albumCoverThumbnail),
                            audio.duration, audio.title, audio.performer
                    ),
                    caption(message.caption)
            );
        }
        if (content instanceof TdApi.MessageDocument message) {
            TdApi.Document document = message.document;
            return new TdApi.InputMessageDocument(
                    // Without 'true' a video or photo that was sent as a file changes into a normal video or photo.
                    new TdApi.InputDocument(
                            files.copy(document.document, document.fileName), thumbnail(document.thumbnail), true
                    ),
                    caption(message.caption)
            );
        }
        if (content instanceof TdApi.MessageSticker message) {
            TdApi.Sticker sticker = message.sticker;
            return new TdApi.InputMessageSticker(
                    new TdApi.InputSticker(files.copy(sticker.sticker, null), null, sticker.width, sticker.height),
                    sticker.emoji
            );
        }
        if (content instanceof TdApi.MessageVoiceNote message) {
            TdApi.VoiceNote voiceNote = message.voiceNote;
            return new TdApi.InputMessageVoiceNote(
                    new TdApi.InputVoiceNote(files.copy(voiceNote.voice, null), voiceNote.duration, voiceNote.waveform),
                    caption(message.caption), null
            );
        }
        if (content instanceof TdApi.MessageVideoNote message) {
            TdApi.VideoNote videoNote = message.videoNote;
            return new TdApi.InputMessageVideoNote(
                    new TdApi.InputVideoNote(
                            files.copy(videoNote.video, null), thumbnail(videoNote.thumbnail),
                            videoNote.duration, videoNote.length
                    ),
                    null
            );
        }
        if (content instanceof TdApi.MessageLocation message) {
            return new TdApi.InputMessageLocation(message.location);
        }
        if (content instanceof TdApi.MessageVenue message) {
            return new TdApi.InputMessageVenue(message.venue);
        }
        if (content instanceof TdApi.MessageContact message) {
            return new TdApi.InputMessageContact(message.contact);
        }
        if (content instanceof TdApi.MessageDice message) {
            return new TdApi.InputMessageDice(message.emoji, false);
        }
        return null;
    }

    private TdApi.FormattedText caption(TdApi.FormattedText caption) {
        return removeCaption
                ? new TdApi.FormattedText("", new TdApi.TextEntity[0])
                : caption;
    }

    @Nullable
    private TdApi.InputThumbnail thumbnail(@Nullable TdApi.Thumbnail thumbnail) throws Exception {
        // Telegram only accepts JPEG here, and creates a thumbnail itself if there is none.
        if (thumbnail == null || !(thumbnail.format instanceof TdApi.ThumbnailFormatJpeg)) return null;

        return new TdApi.InputThumbnail(files.copy(thumbnail.file, null), thumbnail.width, thumbnail.height);
    }

    private static TdApi.PhotoSize getLargest(TdApi.PhotoSize[] sizes) {
        TdApi.PhotoSize largest = sizes[0];
        for (TdApi.PhotoSize size : sizes) {
            if ((long) size.width * size.height > (long) largest.width * largest.height) largest = size;
        }
        return largest;
    }
}
