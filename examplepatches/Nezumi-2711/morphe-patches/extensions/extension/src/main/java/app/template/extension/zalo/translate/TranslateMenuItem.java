package app.template.extension.zalo.translate;

import android.app.Activity;
import android.content.Context;

import java.util.ArrayList;
import java.util.Arrays;

import app.template.extension.zalo.buglog.NezumiLog;
import app.template.extension.zalo.buglog.Patch;
import app.template.extension.zalo.chat.ComposerMenu;
import app.template.extension.zalo.lock.LockChoiceDialog;
import app.template.extension.zalo.shared.ZaloEnv;
import app.template.extension.zalo.ui.ZaloUi;
import app.template.extension.zalo.update.UpdateChecker;

/** "Translation language" in the composer's more menu: the language of this chat, shown while the main switch is on. */
public final class TranslateMenuItem {
    private TranslateMenuItem() { }

    private static final Patch PATCH = TranslateSettings.PATCH;
    private static final String TAG = "TranslateMenuItem";

    private static String name(boolean vi) {
        return vi ? "Ngôn ngữ dịch" : "Translation language";
    }

    /** End of {@code m64.e(kind, ...)}, the items of the more menu. Not for official accounts and My Documents. */
    public static void addItem(ArrayList<Object> items, Object kind, boolean myDocuments) {
        try {
            Context context = ZaloEnv.appContext(PATCH);
            if (context == null || !TranslateSettings.isOn(context) || myDocuments || items == null || items.isEmpty()
                || "OA".equals(String.valueOf(kind))) return;
            ComposerMenu.add(context, items, ComposerMenu.TRANSLATION_LANGUAGE, "nezumi_ic_menu_translate",
                name(ZaloEnv.isVietnamese(PATCH, context)));
        } catch (RuntimeException | LinkageError failure) {
            NezumiLog.swallowedOnce(PATCH, TAG, "more menu item not added", failure);
        }
    }

    /** Start of {@code g82.k(id, item)}. True: it was our item. */
    public static boolean onItem(Object menu, int id) {
        if (id != ComposerMenu.TRANSLATION_LANGUAGE) return false;
        try {
            String chatId = ComposerMenu.chatId(menu);
            Activity activity = UpdateChecker.resumedActivity();
            if (activity != null && chatId != null) choose(activity, chatId);
        } catch (RuntimeException | LinkageError failure) {
            NezumiLog.e(PATCH, TAG, "language choice not opened", failure);
        }
        return true;
    }

    private static void choose(Activity activity, String chatId) {
        boolean vi = ZaloEnv.isVietnamese(PATCH, activity);
        String[] names = TranslateSettings.languageNames(vi);
        String[] labels = new String[names.length + 1];
        labels[0] = (vi ? "Mặc định (" : "Default (")
            + TranslateSettings.languageName(TranslateSettings.target(activity), vi) + ")";
        System.arraycopy(names, 0, labels, 1, names.length);
        // Not found is -1: the default row.
        int selected = Arrays.asList(TranslateSettings.LANGUAGES).indexOf(TranslateSettings.chatLanguage(activity, chatId)) + 1;
        LockChoiceDialog.show(activity, ZaloUi.isDarkMode(activity), name(vi), null, labels, selected, index -> {
            TranslateSettings.setChatLanguage(activity, chatId, index == 0 ? null : TranslateSettings.LANGUAGES[index - 1]);
            MessageTranslator.onLanguageChanged(chatId);
        });
    }
}
