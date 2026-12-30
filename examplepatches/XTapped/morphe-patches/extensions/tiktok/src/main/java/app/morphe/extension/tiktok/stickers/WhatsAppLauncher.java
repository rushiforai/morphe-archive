package app.morphe.extension.tiktok.stickers;

import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;

/** Builds the regular-WhatsApp add-pack confirmation intent; never targets Business or a chooser. */
final class WhatsAppLauncher {
    static final int REQUEST_CODE = 200;

    private WhatsAppLauncher() {}

    static boolean isInstalled(Context context) {
        if (context == null) return false;
        try {
            context.getPackageManager().getPackageInfo(StickerContract.PACKAGE_WHATSAPP, 0);
            return true;
        } catch (PackageManager.NameNotFoundException error) {
            return false;
        } catch (Throwable error) {
            return false;
        }
    }

    static Intent addPackIntent(Context context, StickerStore.PackSummary pack) {
        Intent intent = new Intent(StickerContract.ACTION_ENABLE_STICKER_PACK);
        intent.setPackage(StickerContract.PACKAGE_WHATSAPP);
        intent.putExtra(StickerContract.EXTRA_PACK_ID, pack.id);
        intent.putExtra(StickerContract.EXTRA_PACK_AUTHORITY, StickerContract.authority(context));
        intent.putExtra(StickerContract.EXTRA_PACK_NAME, pack.name);
        return intent;
    }
}
