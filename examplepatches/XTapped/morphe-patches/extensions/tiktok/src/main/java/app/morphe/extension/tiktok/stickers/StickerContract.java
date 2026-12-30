package app.morphe.extension.tiktok.stickers;

import android.content.Context;

/** Constants shared by the sticker UI, store and WhatsApp provider. */
final class StickerContract {
    static final String PACKAGE_TIKTOK = "com.zhiliaoapp.musically";
    static final String PACKAGE_WHATSAPP = "com.whatsapp";

    static final String PROVIDER_SUFFIX = ".stickercontentprovider";
    static final String FALLBACK_AUTHORITY = PACKAGE_TIKTOK + PROVIDER_SUFFIX;

    static final String ACTION_ENABLE_STICKER_PACK = "com.whatsapp.intent.action.ENABLE_STICKER_PACK";
    static final String EXTRA_PACK_ID = "sticker_pack_id";
    static final String EXTRA_PACK_AUTHORITY = "sticker_pack_authority";
    static final String EXTRA_PACK_NAME = "sticker_pack_name";
    static final String EXTRA_VALIDATION_ERROR = "validation_error";
    static final String EXTRA_ADD_SUCCESSFUL = "add_successful";
    static final String EXTRA_ALREADY_ADDED = "already_added";

    static final String PUBLISHER = "Saved TikTok Stickers";
    static final String DEFAULT_EMOJI = "\uD83D\uDE00";
    static final String PACK_NAME_PREFIX = "TikTok Stickers ";

    static final int MIN_STICKERS_PER_PACK = 3;
    static final int MAX_STICKERS_PER_PACK = 30;
    static final int TRAY_SIZE = 96;
    static final int MAX_TRAY_BYTES = 50 * 1024;

    static final int WEBP_SIDE = 512;
    static final int MAX_ANIMATED_WEBP_BYTES = 500_000;
    static final int MIN_FRAME_DURATION_MS = 8;
    static final int MAX_TOTAL_DURATION_MS = 10_000;
    static final int STATIC_FRAME_DURATION_MS = 3_000;

    static final int PAGE_SIZE = 200;
    static final int MAX_PAGES = 50;
    static final int MAX_FAVORITES = PAGE_SIZE * MAX_PAGES;
    static final long PAGE_TIMEOUT_MS = 25_000L;

    private StickerContract() {}

    static String authority(Context context) {
        if (context != null) {
            String packageName = context.getPackageName();
            if (packageName != null && !packageName.isEmpty()) return packageName + PROVIDER_SUFFIX;
        }
        return FALLBACK_AUTHORITY;
    }

    /** Deterministic, balanced split: ceil(N/30) packs, first N%P packs one larger. */
    static int[] splitPackCounts(int total) {
        if (total < MIN_STICKERS_PER_PACK) return null;
        int packs = (total + MAX_STICKERS_PER_PACK - 1) / MAX_STICKERS_PER_PACK;
        int base = total / packs;
        int extra = total % packs;
        int[] counts = new int[packs];
        for (int i = 0; i < packs; i++) counts[i] = base + (i < extra ? 1 : 0);
        return counts;
    }

    /** Opaque, stable, account-scoped pack identifier; contains no raw account id. */
    static String packId(String salt, String uid, int packIndex) {
        String digest = StickerUtil.sha256Hex(
                "tiktok-stickers-pack\n" + salt + "\n" + uid + "\n" + packIndex);
        return "tks_" + digest.substring(0, 24);
    }

    /** Opaque account scope used for on-disk snapshots and generation metadata. */
    static String accountScope(String salt, String uid) {
        String digest = StickerUtil.sha256Hex(
                "tiktok-stickers-account\n" + salt + "\n" + uid);
        return digest.substring(0, 24);
    }
}
