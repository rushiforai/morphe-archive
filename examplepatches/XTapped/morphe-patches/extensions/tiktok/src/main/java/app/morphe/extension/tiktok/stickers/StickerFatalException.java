package app.morphe.extension.tiktok.stickers;

/** An error that must not be replaced by the offline snapshot fallback. */
final class StickerFatalException extends StickerException {
    StickerFatalException(String message) {
        super(message);
    }

    StickerFatalException(String message, Throwable cause) {
        super(message, cause);
    }
}
