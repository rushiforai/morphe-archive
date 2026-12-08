package app.czyeru.patches.simpletimetracker

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.AccessFlags

/**
 * Simple Time Tracker keeps its class and method names unobfuscated, so these fingerprints match by name.
 */

object GetImagesFingerprint : Fingerprint(
    definingClass = "Lcom/example/util/simpletimetracker/core/repo/IconImageRepo;",
    name = "getImages",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Ljava/util/Map;",
    parameters = listOf("I")
)

object SetImageIconFingerprint : Fingerprint(
    definingClass = "Lcom/example/util/simpletimetracker/feature_views/IconView;",
    name = "setImageIcon",
    accessFlags = listOf(AccessFlags.PRIVATE, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("I")
)

object SetTextIconFingerprint : Fingerprint(
    definingClass = "Lcom/example/util/simpletimetracker/feature_views/IconView;",
    name = "setTextIcon",
    accessFlags = listOf(AccessFlags.PRIVATE, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("Ljava/lang/String;")
)

object BindIconSelectionItemFingerprint : Fingerprint(
    definingClass = "Lcom/example/util/simpletimetracker/feature_icon_selection/adapter/" +
        "IconSelectionAdapterDelegateKt\$createIconSelectionAdapterDelegate\$2;",
    name = "invoke",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf(
        "Lcom/example/util/simpletimetracker/feature_icon_selection/databinding/ItemIconSelectionLayoutBinding;",
        "Lcom/example/util/simpletimetracker/feature_base_adapter/ViewHolderType;",
        "Ljava/util/List;"
    )
)

object ToIconAlphaFingerprint : Fingerprint(
    definingClass = "Lcom/example/util/simpletimetracker/core/mapper/ColorMapper;",
    name = "toIconAlpha",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "F",
    parameters = listOf(
        "Lcom/example/util/simpletimetracker/feature_views/viewData/RecordTypeIcon;",
        "Z"
    )
)

object IconImageInitFingerprint : Fingerprint(
    definingClass = "Lcom/example/util/simpletimetracker/domain/icon/IconImage;",
    name = "<init>",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR),
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "I", "Ljava/lang/String;")
)

object ThemeManagerClinitFingerprint : Fingerprint(
    definingClass = "Lcom/example/util/simpletimetracker/core/manager/ThemeManager;",
    name = "<clinit>",
    accessFlags = listOf(AccessFlags.STATIC, AccessFlags.CONSTRUCTOR),
    returnType = "V",
    parameters = emptyList()
)

object DarkenColorByFactorFingerprint : Fingerprint(
    definingClass = "Lcom/example/util/simpletimetracker/feature_views/ColorUtils;",
    name = "darkenColorByFactor",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "I",
    parameters = listOf("I")
)

object InitLibrariesFingerprint : Fingerprint(
    definingClass = "Lcom/example/util/simpletimetracker/TimeTrackerApp;",
    name = "initLibraries",
    accessFlags = listOf(AccessFlags.PRIVATE, AccessFlags.FINAL),
    returnType = "V",
    parameters = emptyList()
)

object SettingsRatingExecuteFingerprint : Fingerprint(
    definingClass = "Lcom/example/util/simpletimetracker/feature_settings/interactor/SettingsRatingViewDataInteractor;",
    name = "execute",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Ljava/util/List;",
    parameters = listOf("Z")
)

object ResourceRepoGetColorFingerprint : Fingerprint(
    definingClass = "Lcom/example/util/simpletimetracker/core/repo/ResourceRepo;",
    name = "getColor",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "I",
    parameters = listOf("I")
)

object ColorMapperClinitFingerprint : Fingerprint(
    definingClass = "Lcom/example/util/simpletimetracker/core/mapper/ColorMapper;",
    name = "<clinit>",
    accessFlags = listOf(AccessFlags.STATIC, AccessFlags.CONSTRUCTOR),
    returnType = "V",
    parameters = emptyList()
)

private const val FEATURE_VIEWS = "Lcom/example/util/simpletimetracker/feature_views/"

/** setItemColor(I)V of the card views that keep their text colors in layout XML. */
class SetCardColorFingerprint(view: String) : Fingerprint(
    definingClass = "$FEATURE_VIEWS$view;",
    name = "setItemColor",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("I")
)

object RecordTypeSetItemColorFingerprint : Fingerprint(
    definingClass = "${FEATURE_VIEWS}RecordTypeView;",
    name = "setItemColor",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("${FEATURE_VIEWS}viewData/ColorStyle;")
)

/** setItemIconColor(I)V tints both the name text and the icon of RecordTypeView and CategoryView. */
class SetItemIconColorFingerprint(view: String) : Fingerprint(
    definingClass = "$FEATURE_VIEWS$view;",
    name = "setItemIconColor",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("I")
)

object ThemeManagerSetThemeFingerprint : Fingerprint(
    definingClass = "Lcom/example/util/simpletimetracker/core/manager/ThemeManager;",
    name = "setTheme",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("Landroidx/activity/ComponentActivity;")
)

object ResourceRepoGetThemedAttrFingerprint : Fingerprint(
    definingClass = "Lcom/example/util/simpletimetracker/core/repo/ResourceRepo;",
    name = "getThemedAttr",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "I",
    parameters = listOf("I", "Z")
)

object SettingsRatingOnRateClickFingerprint : Fingerprint(
    definingClass = "Lcom/example/util/simpletimetracker/feature_settings/viewModel/delegate/SettingsRatingViewModelDelegate;",
    name = "onRateClick",
    accessFlags = listOf(AccessFlags.PRIVATE, AccessFlags.FINAL),
    returnType = "V",
    parameters = emptyList()
)
