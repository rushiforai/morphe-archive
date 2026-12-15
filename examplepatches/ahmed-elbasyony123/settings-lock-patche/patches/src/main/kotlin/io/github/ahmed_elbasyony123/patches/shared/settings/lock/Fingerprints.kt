package io.github.ahmed_elbasyony123.patches.shared.settings.lock

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode

internal const val HOOKS_CLASS =
    "Lapp/morphe/extension/shared/settings/lock/SettingsLockHooks;"

internal const val ABSTRACT_PREF_FRAGMENT_CLASS =
    "Lapp/morphe/extension/shared/settings/preference/AbstractPreferenceFragment;"

internal const val DEBOUNCED_LIST_VIEW_CLASS =
    $$"Lapp/morphe/extension/shared/settings/preference/AbstractPreferenceFragment$DebouncedListView;"

internal const val DEBOUNCED_ITEM_CLICK_LISTENER_CLASS =
    $$"Lapp/morphe/extension/shared/settings/preference/AbstractPreferenceFragment$DebouncedItemClickListener;"

internal const val BASE_SEARCH_VIEW_CONTROLLER_CLASS =
    "Lapp/morphe/extension/shared/settings/search/BaseSearchViewController;"

internal const val SEARCH_RESULTS_ADAPTER_CLASS =
    "Lapp/morphe/extension/shared/settings/search/SearchResultsAdapter;"

internal const val YOUTUBE_PREF_FRAGMENT_CLASS =
    "Lapp/morphe/extension/youtube/settings/preference/YouTubePreferenceFragment;"

internal const val REDDIT_MISC_CATEGORY_CLASS =
    "Lapp/morphe/extension/reddit/settings/preference/categories/MiscellaneousPreferenceCategory;"

internal object AbstractPreferenceFragmentOnCreateFingerprint : Fingerprint(
    definingClass = ABSTRACT_PREF_FRAGMENT_CLASS,
    name = "onCreate",
    parameters = listOf("Landroid/os/Bundle;")
)

internal object AbstractPreferenceFragmentOnCreateViewFingerprint : Fingerprint(
    definingClass = ABSTRACT_PREF_FRAGMENT_CLASS,
    name = "onCreateView",
    parameters = listOf("Landroid/view/LayoutInflater;", "Landroid/view/ViewGroup;", "Landroid/os/Bundle;")
)

internal object AbstractPreferenceFragmentOnDestroyFingerprint : Fingerprint(
    definingClass = ABSTRACT_PREF_FRAGMENT_CLASS,
    name = "onDestroy",
    parameters = emptyList()
)

internal object AbstractPreferenceFragmentOnPreferenceTreeClickFingerprint : Fingerprint(
    definingClass = ABSTRACT_PREF_FRAGMENT_CLASS,
    name = "onPreferenceTreeClick",
    parameters = listOf("Landroid/preference/PreferenceScreen;", "Landroid/preference/Preference;")
)

internal object AbstractPreferenceFragmentShowImportExportFingerprint : Fingerprint(
    definingClass = ABSTRACT_PREF_FRAGMENT_CLASS,
    name = "showImportExportTextDialog",
    parameters = emptyList()
)

internal object AbstractPreferenceFragmentImportSettingsTextFingerprint : Fingerprint(
    definingClass = ABSTRACT_PREF_FRAGMENT_CLASS,
    name = "importSettingsText",
    parameters = listOf("Ljava/lang/String;"),
    filters = listOf(
        methodCall(
            definingClass = ABSTRACT_PREF_FRAGMENT_CLASS,
            name = "prepareImportedSettings",
            parameters = listOf("Ljava/lang/String;")
        )
    )
)

internal object DebouncedListViewPerformItemClickFingerprint : Fingerprint(
    definingClass = DEBOUNCED_LIST_VIEW_CLASS,
    name = "performItemClick",
    parameters = listOf("Landroid/view/View;", "I", "J")
)

internal object DebouncedItemClickListenerOnItemClickFingerprint : Fingerprint(
    definingClass = DEBOUNCED_ITEM_CLICK_LISTENER_CLASS,
    name = "onItemClick",
    parameters = listOf("Landroid/widget/AdapterView;", "Landroid/view/View;", "I", "J"),
    filters = listOf(
        fieldAccess(
            opcode = Opcode.IGET_OBJECT,
            definingClass = DEBOUNCED_ITEM_CLICK_LISTENER_CLASS,
            type = $$"Landroid/widget/AdapterView$OnItemClickListener;"
        )
    )
)

internal object BaseSearchViewControllerOpenSearchFingerprint : Fingerprint(
    definingClass = BASE_SEARCH_VIEW_CONTROLLER_CLASS,
    name = "openSearch",
    parameters = emptyList()
)

internal object BaseSearchViewControllerShowLanguageDialogFingerprint : Fingerprint(
    definingClass = BASE_SEARCH_VIEW_CONTROLLER_CLASS,
    name = "showLanguageDialog",
    parameters = emptyList(),
    filters = listOf(
        methodCall(
            definingClass = ABSTRACT_PREF_FRAGMENT_CLASS,
            name = "performClick",
            parameters = listOf("Landroid/preference/Preference;", "Landroid/preference/PreferenceScreen;")
        )
    )
)

internal object SearchResultsAdapterSetupPreferenceViewFingerprint : Fingerprint(
    definingClass = SEARCH_RESULTS_ADAPTER_CLASS,
    name = "setupPreferenceView",
    parameters = listOf(
        "Landroid/view/View;",
        "Landroid/widget/TextView;",
        "Landroid/widget/TextView;",
        "Landroid/preference/Preference;",
        "Ljava/lang/Runnable;",
        "Ljava/lang/Runnable;"
    )
)

internal object SearchResultsAdapterNavigateToTargetScreenFingerprint : Fingerprint(
    definingClass = SEARCH_RESULTS_ADAPTER_CLASS,
    name = "navigateToTargetScreen",
    parameters = listOf("Lapp/morphe/extension/shared/settings/search/BaseSearchResultItem;"),
    filters = listOf(
        methodCall(
            definingClass = SEARCH_RESULTS_ADAPTER_CLASS,
            name = "handlePreferenceClick",
            parameters = listOf("Landroid/preference/Preference;")
        )
    )
)

internal object YouTubePreferenceFragmentInitializeFingerprint : Fingerprint(
    definingClass = YOUTUBE_PREF_FRAGMENT_CLASS,
    name = "initialize",
    parameters = emptyList(),
    filters = listOf(
        methodCall(
            name = "performClick",
            parameters = listOf("Landroid/preference/Preference;", "Landroid/preference/PreferenceScreen;")
        )
    )
)

internal object RedditMiscAddPreferencesFingerprint : Fingerprint(
    definingClass = REDDIT_MISC_CATEGORY_CLASS,
    name = "addPreferences",
    parameters = listOf("Landroid/content/Context;"),
    filters = listOf(
        string("morphe_pref_import_export_summary"),
        methodCall(
            definingClass = "Landroid/preference/PreferenceGroup;",
            name = "addPreference",
            parameters = listOf("Landroid/preference/Preference;")
        )
    )
)
