// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.behaviour.syncforreddit.app;

import app.edbfi.behaviour.app.AppField;
import app.edbfi.behaviour.app.AppMethod;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/** What Enable Sync Ultra changes, calls or reads in Sync for Reddit v23.06.30-13:39, beside {@link SyncMembers}. */
public final class UltraMembers {
    private UltraMembers() {}

    // Unlocking

    /** The check every Ultra feature asks, which only returns {@link #HAS_PURCHASE}. */
    public static final AppMethod IS_ULTRA = AppMethod.from("UltraHelper.java", "Luc/b;->j()Z");

    /** Whether the app holds a Play purchase token for Ultra. */
    public static final AppMethod HAS_PURCHASE = AppMethod.from("UltraHelper.java", "Luc/b;->l()Z", "UltraHelper");

    /** The Manage card's request for the subscription, a Firebase function on Sync's servers. */
    public static final AppMethod SUBSCRIPTION_REQUEST = AppMethod.from("UltraManagePreference.java",
            "Lcom/laurencedawson/reddit_sync/ui/preferences/custom/ultra/UltraManagePreference;->U0()V", "getSubscriptionInformationCallable");

    // Settings

    private static final String PREFERENCE = "Landroidx/preference/Preference;";

    /** Sets up the Ultra page, whose rows are looked up by key. */
    public static final AppMethod SET_UP_ULTRA =
            AppMethod.from("PreferencesUltraFragment.java", "Lpa/l1;->s4()V", "ultra_manage_preference", "ultra_removed");

    /** The key of the Ultra page's debug Reset button, which revokes a purchase. */
    public static final AppField RESET_KEY =
            new AppField("Lcom/laurencedawson/reddit_sync/ui/preferences/custom/ultra/UltraResetPreference;->d0:Ljava/lang/String;");

    /** {@code PreferenceFragmentCompat.findPreference(CharSequence)}. */
    public static final AppMethod FIND_PREFERENCE =
            AppMethod.from("PreferenceFragmentCompat.java", "Landroidx/preference/d;->y(Ljava/lang/CharSequence;)" + PREFERENCE);

    /** {@code Preference.setVisible(boolean)}. */
    public static final AppMethod SET_VISIBLE = AppMethod.from("Preference.java", PREFERENCE + "->H0(Z)V");

    /** {@code Preference.isVisible()}: the flag {@link #SET_VISIBLE} writes. */
    public static final AppMethod IS_VISIBLE = AppMethod.from("Preference.java", PREFERENCE + "->L()Z");

    /** {@code Preference.getKey()}. */
    public static final AppMethod GET_KEY = AppMethod.from("Preference.java", PREFERENCE + "->r()Ljava/lang/String;");

    /** {@code Preference.getParent()}. */
    public static final AppMethod GET_GROUP =
            AppMethod.from("Preference.java", PREFERENCE + "->u()Landroidx/preference/PreferenceGroup;");

    /** {@code Preference.setOnPreferenceClickListener(OnPreferenceClickListener)}. */
    public static final AppMethod SET_CLICK_LISTENER =
            AppMethod.from("Preference.java", PREFERENCE + "->A0(Landroidx/preference/Preference$d;)V");

    /**
     * Sets up the backup screen: the local backup's rows, then the cloud backup's, which it looks up after them, and
     * {@link #CHECK_CLOUD_BACKUP}.
     */
    public static final AppMethod SET_UP_BACKUP = AppMethod.from("PreferencesBackupFragment.java",
            "Lpa/q;->C3(Landroid/os/Bundle;Ljava/lang/String;)V", "backup_restore", "ultra_backup_all");

    /** Asks Sync's servers whether a cloud backup exists, also on a backup status event. */
    public static final AppMethod CHECK_CLOUD_BACKUP =
            AppMethod.from("PreferencesBackupFragment.java", "Lpa/q;->o4()V", "backupExistsCallable");

    /**
     * Reads one settings screen into Settings Search: each row of the screen and of its categories, whether shown or
     * not.
     */
    public static final AppMethod INDEX_SCREEN =
            AppMethod.from("SearchPreferencesFragment.java", "Lpa/o1;->O3(ILjava/util/ArrayList;)V");

    /** Whether Search lists the row with this key: with Ultra, every key but the {@code ultra_disabled} promotions. */
    public static final AppMethod IS_SEARCHABLE =
            AppMethod.from("SearchPreferencesFragment.java", "Lpa/o1;->N3(Ljava/lang/String;)Z", "ultra_disabled");

    /** Reads every setting into Sync's copy of them, again when one changes or another account is used. */
    public static final AppMethod LOAD_SETTINGS = AppMethod.from("SettingsSingleton.java",
            "Lcom/laurencedawson/reddit_sync/singleton/SettingsSingleton;->p(Landroid/content/Context;)Lcom/laurencedawson/reddit_sync/singleton/SettingsSingleton$Settings;",
            "ultra_website_previews");

    // Translate and Extract text

    /**
     * {@code CustomBottomSheetDialogFragment.isLive()}: whether the sheet's dialog shows and it has an activity. Every
     * Sync sheet extends that class.
     */
    public static final AppMethod IS_LIVE = AppMethod.from("CustomBottomSheetDialogFragment.java", "Ls9/f;->e4()Z");

    /** {@code Fragment.getView()}: null once a sheet is dismissed or recreated by a rotation. */
    public static final AppMethod GET_VIEW =
            AppMethod.from("Fragment.java", "Landroidx/fragment/app/Fragment;->q1()Landroid/view/View;");

    /** {@code BottomSheetDialogFragment.dismiss()}, which closes a sheet. */
    public static final AppMethod DISMISS = AppMethod.from(
            "BottomSheetDialogFragment.java", "Lcom/google/android/material/bottomsheet/BottomSheetDialogFragment;->x3()V");

    /** Shows a toast. */
    public static final AppMethod TOAST = AppMethod.from("StaticToast.java", "Lgb/p;->d(Ljava/lang/String;)V");

    /** The comment and the post format of a translation, which end it with Sync's "Translated by Google" badge. */
    public static final List<AppMethod> TRANSLATION_FORMATS = Collections.unmodifiableList(Arrays.asList(
            AppMethod.from("TranslationHelper.java",
                    "Lt7/p0;->b(Lxa/d;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;", "\n\n-----\n"),
            AppMethod.from("TranslationHelper.java",
                    "Lt7/p0;->e(Lxa/d;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;", "\n\n-----\n")));

    private static final String TRANSLATE = "TranslateAsyncAlertDialogBottomSheet.java";

    /** Save a comment's and a post's translation, then close Translate's sheet. */
    public static final List<AppMethod> SAVE_TRANSLATION = Collections.unmodifiableList(Arrays.asList(
            AppMethod.from(TRANSLATE, "Lda/d;->C4(Ljava/lang/String;Ljava/lang/String;)V", "body_raw", "body_processed"),
            AppMethod.from(TRANSLATE, "Lda/d;->E4(Ljava/lang/String;Ljava/lang/String;)V", "selftext_raw", "selftext_processed")));

    /**
     * Translate's listener for a detected language. Its branch for none shows "Could not detect language", opens the
     * "Translate from" picker and closes the sheet.
     */
    public static final AppMethod LANGUAGE_DETECTED = AppMethod.from(TRANSLATE, "Lda/d$b;->a(Ljava/lang/String;)V", "und");

    /** That listener's constructor, which takes the sheet and the text to translate. */
    public static final AppMethod LANGUAGE_LISTENER = AppMethod.from(TRANSLATE, "Lda/d$b;-><init>(Lda/d;Ljava/lang/String;)V");
    public static final AppField LANGUAGE_LISTENER_SHEET = new AppField("Lda/d$b;->b:Lda/d;");
    public static final AppField LANGUAGE_LISTENER_TEXT = new AppField("Lda/d$b;->a:Ljava/lang/String;");

    /** Closes Translate's sheet with "Error detecting language". */
    public static final AppMethod LANGUAGE_DETECTION_FAILED =
            AppMethod.from(TRANSLATE, "Lda/d$a;->n(Ljava/lang/Exception;)V", "Error detecting language");
    public static final AppField LANGUAGE_DETECTION_FAILED_SHEET = new AppField("Lda/d$a;->a:Lda/d;");

    /**
     * Translates Translate all's next comment, or after the last saves them all and closes with "Translation complete".
     */
    public static final AppMethod TRANSLATE_NEXT =
            AppMethod.from("TranslateAllAsyncAlertDialogBottomSheet.java", "Lda/b;->B4(ILjava/lang/String;)V", "ERROR: (");

    /** The translations it saves. */
    public static final AppField TRANSLATIONS = new AppField("Lda/b;->Q0:[Landroid/content/ContentValues;");

    private static final String EXTRACT_TEXT = "ExtractTextAsyncAlertDialogBottomSheet.java";

    /** Recognizes the text of the image Glide loaded for Extract text's sheet. */
    public static final AppMethod RECOGNIZE_TEXT = AppMethod.from(EXTRACT_TEXT, "Lt9/l0;->I4(Landroid/graphics/Bitmap;)V");

    /** Shows the text recognized, or closes the sheet with "No text found". */
    public static final AppMethod TEXT_RECOGNIZED =
            AppMethod.from(EXTRACT_TEXT, "Lt9/l0$c;->a(Lcom/google/mlkit/vision/text/Text;)V", "No text found");
    public static final AppField TEXT_RECOGNIZED_SHEET = new AppField("Lt9/l0$c;->a:Lt9/l0;");

    /** What Extract text says when it fails, and what the patches make it say when its image doesn't load. */
    public static final String EXTRACTION_FAILED = "Error extracting text";

    /** Closes the sheet with {@link #EXTRACTION_FAILED}. */
    public static final AppMethod TEXT_RECOGNITION_FAILED =
            AppMethod.from(EXTRACT_TEXT, "Lt9/l0$b;->n(Ljava/lang/Exception;)V", EXTRACTION_FAILED);
    public static final AppField TEXT_RECOGNITION_FAILED_SHEET = new AppField("Lt9/l0$b;->a:Lt9/l0;");

    /**
     * Extract text's private close, which only shows a {@link #TOAST} of the message, then {@link #DISMISS}es the
     * sheet.
     */
    public static final AppMethod CLOSE_EXTRACT_TEXT = AppMethod.from(EXTRACT_TEXT, "Lt9/l0;->J4(Ljava/lang/String;)V");

    /** The way the sheet's listeners reach that close. The extension, in another package, can't call it. */
    public static final AppMethod CLOSE_ACCESSOR = AppMethod.from(EXTRACT_TEXT, "Lt9/l0;->H4(Lt9/l0;Ljava/lang/String;)V");

    /** The sheet, in the Glide target it loads its image into, which only handles success. */
    public static final AppField IMAGE_TARGET_SHEET = new AppField("Lt9/l0$a;->q:Lt9/l0;");

    /** Glide's {@code BaseTarget.onLoadFailed(Drawable)}, which does nothing unless a target overrides it. */
    public static final AppMethod LOAD_FAILED = AppMethod.from("BaseTarget.java", "Lu3/a;->f(Landroid/graphics/drawable/Drawable;)V");

    private static final String PLAY_SERVICES = "Lcom/google/android/gms/common/GoogleApiAvailability;";

    /**
     * The methods the runtime's {@code MlKitSheets} calls by these names, as runtime/stubs/syncforreddit declares them.
     * The patches look each up, since a missing one would only fail in the patched app.
     */
    public static final List<AppMethod> ML_KIT_CALLS = Collections.unmodifiableList(Arrays.asList(
            AppMethod.from("com.google.android.gms:play-services-base@@18.1.0", PLAY_SERVICES + "->q()" + PLAY_SERVICES),
            AppMethod.from("com.google.android.gms:play-services-base@@18.1.0", PLAY_SERVICES + "->i(Landroid/content/Context;)I"),
            AppMethod.from("com.google.mlkit:common@@18.5.0", "Lcom/google/mlkit/common/MlKitException;->a()I"),
            AppMethod.from("RedditApplication.java",
                    "Lcom/laurencedawson/reddit_sync/RedditApplication;->f()Landroid/content/Context;"),
            AppMethod.kept("Lcom/google/android/gms/tasks/OnSuccessListener;->onSuccess(Ljava/lang/Object;)V")));
}
