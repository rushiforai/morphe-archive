package app.morphe.extension.tiktok.stickers;

/** User-presentable failure from sticker preparation, with an internal cause kept for logs. */
class StickerException extends Exception {
    StickerException(String message) {
        super(message);
    }

    StickerException(String message, Throwable cause) {
        super(message, cause);
    }
}
