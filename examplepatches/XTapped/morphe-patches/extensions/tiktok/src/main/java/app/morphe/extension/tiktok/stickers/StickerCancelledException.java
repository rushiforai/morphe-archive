package app.morphe.extension.tiktok.stickers;

/** Preparation was cancelled because the page went away or the account changed. */
final class StickerCancelledException extends Exception {
    StickerCancelledException() {
        super("cancelled");
    }
}
