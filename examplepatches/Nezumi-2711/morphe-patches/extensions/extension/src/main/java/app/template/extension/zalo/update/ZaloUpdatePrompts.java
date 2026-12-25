package app.template.extension.zalo.update;

import app.template.extension.zalo.buglog.Patch;
import app.template.extension.zalo.settings.NezumiPrefs;
import app.template.extension.zalo.shared.ZaloEnv;

/** "Hide update prompts": Zalo's own prompts to update itself. Updating by hand from Zalo's About page still works. */
@SuppressWarnings("unused")
public final class ZaloUpdatePrompts {
    private ZaloUpdatePrompts() { }

    public static boolean isHidden() {
        return NezumiPrefs.bool(ZaloEnv.appContext(Patch.HIDE_UPDATE_PROMPTS), NezumiPrefs.HIDE_ZALO_UPDATE_PROMPTS, true);
    }

    /** Null while prompts are hidden: Zalo's launcher then skips its Google Play update check. */
    public static Object playUpdateManager(Object manager) {
        return isHidden() ? null : manager;
    }
}
