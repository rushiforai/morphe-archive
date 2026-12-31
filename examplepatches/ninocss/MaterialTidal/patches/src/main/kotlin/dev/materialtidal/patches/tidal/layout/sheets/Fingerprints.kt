package dev.materialtidal.patches.tidal.layout.sheets

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import com.android.tools.smali.dexlib2.Opcode

internal object BottomSheetDialogOnStartFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/material/bottomsheet/BottomSheetDialog;",
    name = "onStart",
    parameters = emptyList(),
    returnType = "V",
)

internal object ContextMenuAdapterOnBindFingerprint : Fingerprint(
    name = "onBindViewHolder",
    parameters = listOf("Landroidx/recyclerview/widget/RecyclerView\$ViewHolder;", "I"),
    returnType = "V",
    filters = listOf(
        fieldAccess(
            opcode = Opcode.SGET,
            definingClass = "Lcom/tidal/android/contextmenu/R\$dimen;",
            name = "context_menu_title_margin",
        ),
        fieldAccess(
            opcode = Opcode.SGET,
            definingClass = "Lcom/tidal/android/contextmenu/R\$dimen;",
            name = "context_menu_icon_margin",
        ),
    ),
    custom = { _, classDef ->
        classDef.superclass == "Landroidx/recyclerview/widget/ListAdapter;"
    },
)

internal object ListPopupWindowShowFingerprint : Fingerprint(
    definingClass = "Landroidx/appcompat/widget/ListPopupWindow;",
    name = "show",
    parameters = emptyList(),
    returnType = "V",
)

internal object MenuAdapterGetViewFingerprint : Fingerprint(
    definingClass = "Landroidx/appcompat/view/menu/MenuAdapter;",
    name = "getView",
    parameters = listOf("I", "Landroid/view/View;", "Landroid/view/ViewGroup;"),
    returnType = "Landroid/view/View;",
)

internal object AlertControllerInstallContentFingerprint : Fingerprint(
    definingClass = "Landroidx/appcompat/app/AlertController;",
    name = "installContent",
    parameters = emptyList(),
    returnType = "V",
)

internal object ComposeModalBottomSheetContentFingerprint : Fingerprint(
    definingClass = "Landroidx/compose/material3/ModalBottomSheetKt;",
    name = "ModalBottomSheetContent-IQkwcL4",
    returnType = "V",
)

internal object ComposeSheetBottomTokensClinitFingerprint : Fingerprint(
    definingClass = "Landroidx/compose/material3/tokens/SheetBottomTokens;",
    name = "<clinit>",
    parameters = emptyList(),
    returnType = "V",
)

internal object ComposeDropdownMenuContentFingerprint : Fingerprint(
    definingClass = "Landroidx/compose/material3/MenuKt;",
    name = "DropdownMenuContent-Qj0Zi0g",
    returnType = "V",
)

internal object ComposeMenuTokensClinitFingerprint : Fingerprint(
    definingClass = "Landroidx/compose/material3/tokens/MenuTokens;",
    name = "<clinit>",
    parameters = emptyList(),
    returnType = "V",
)

internal object ComposeMenuKtClinitFingerprint : Fingerprint(
    definingClass = "Landroidx/compose/material3/MenuKt;",
    name = "<clinit>",
    parameters = emptyList(),
    returnType = "V",
)

internal object ComposeAlertDialogContentFingerprint : Fingerprint(
    definingClass = "Landroidx/compose/material3/AlertDialogKt;",
    name = "AlertDialogContent-4hvqGtA",
    returnType = "V",
)

internal object ComposeModalBottomSheetDialogWrapperInitFingerprint : Fingerprint(
    definingClass = "Landroidx/compose/material3/ModalBottomSheetDialogWrapper;",
    name = "<init>",
    returnType = "V",
)

internal object ComposeDialogWrapperInitFingerprint : Fingerprint(
    definingClass = "Landroidx/compose/ui/window/DialogWrapper;",
    name = "<init>",
    returnType = "V",
)

internal object WaveSwitchImplFingerprint : Fingerprint(
    definingClass = "Lcom/tidal/wave/components/WaveSwitchKt;",
    returnType = "V",
    strings = listOf("com.tidal.wave.components.Switch (WaveSwitch.kt:64)"),
)

internal object WaveScaffoldFingerprint : Fingerprint(
    definingClass = "Lcom/tidal/wave/components/WaveScaffoldKt;",
    returnType = "V",
    strings = listOf("com.tidal.wave.components.WaveScaffold (WaveScaffold.kt:13)"),
)

internal object WaveTopAppBarAppBarFingerprint : Fingerprint(
    definingClass = "Lcom/tidal/wave/components/WaveTopAppBarKt;",
    returnType = "V",
    strings = listOf("com.tidal.wave.components.AppBar (WaveTopAppBar.kt:68)"),
)

internal object SettingsScreenContentLambdaFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    strings = listOf("com.aspiro.wamp.settings.compose.SettingsScreen.<anonymous> (SettingsScreen.kt:66)"),
)

internal object SettingsScreenBodyLambdaFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    strings = listOf("com.aspiro.wamp.settings.compose.SettingsScreen.<anonymous>.<anonymous> (SettingsScreen.kt:70)"),
)

internal object SettingsItemsListItemLambdaFingerprint : Fingerprint(
    returnType = "V",
    custom = { method, classDef ->
        method.parameterTypes.size == 4 &&
            classDef.type.startsWith("Lcom/aspiro/wamp/settings/compose/SettingsScreenKt\$SettingsItemsList") &&
            classDef.type.endsWith("\$4;")
    },
)

internal object SettingsItemTextRowFingerprint : Fingerprint(
    returnType = "V",
    strings = listOf("com.aspiro.wamp.settings.compose.SettingsItemTextRow (SettingsItemTextRow.kt:33)"),
)

internal object SettingsItemToggleRowInnerFingerprint : Fingerprint(
    returnType = "V",
    strings = listOf("com.aspiro.wamp.settings.compose.SettingsItemToggleRow (SettingsItemToggleRow.kt:52)"),
)

internal object SettingsItemSliderRowFingerprint : Fingerprint(
    returnType = "V",
    strings = listOf("com.aspiro.wamp.settings.compose.SettingsItemSliderRow (SettingsItemSliderRow.kt:12)"),
)

internal object SliderRowOuterFingerprint : Fingerprint(
    returnType = "V",
    strings = listOf("com.tidal.android.core.compose.components.SliderRow (SliderRow.kt:57)"),
)

internal object SettingsItemSectionRowFingerprint : Fingerprint(
    returnType = "V",
    strings = listOf("com.aspiro.wamp.settings.compose.SettingsItemSectionRow (SettingsItemSectionRow.kt:17)"),
)

internal object SettingsItemSpaceEntryFingerprint : Fingerprint(
    returnType = "V",
    strings = listOf("com.aspiro.wamp.settings.compose.SettingsItemSpaceEntry (SettingsItemSpace.kt:9)"),
)

internal object QualitySelectorBottomSheetFingerprint : Fingerprint(
    returnType = "V",
    strings = listOf("com.aspiro.wamp.settings.subpages.quality.common.QualitySelectorBottomSheet (QualitySelectorBottomSheet.kt:22)"),
)

internal object QualitySelectorScreenLambdaFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    strings = listOf("com.aspiro.wamp.settings.subpages.quality.common.QualitySelectorScreen.<anonymous> (QualitySelector.kt:74)"),
)

internal object QualitySelectorTopBarLambdaFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    strings = listOf("com.aspiro.wamp.settings.subpages.quality.common.QualitySelectorScreen.<anonymous>.<anonymous> (QualitySelector.kt:83)"),
)

internal object QualitySelectorBodyLambdaFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    strings = listOf("com.aspiro.wamp.settings.subpages.quality.common.QualitySelectorScreen.<anonymous>.<anonymous> (QualitySelector.kt:90)"),
)

internal object QualitySelectorContentFingerprint : Fingerprint(
    returnType = "V",
    strings = listOf("com.aspiro.wamp.settings.subpages.quality.common.QualitySelector (QualitySelector.kt:129)"),
    custom = { method, _ ->
        method.parameterTypes.size == 9
    },
)

internal object QualityRowFingerprint : Fingerprint(
    returnType = "V",
    strings = listOf("com.aspiro.wamp.settings.subpages.quality.common.QualityRow (QualitySelector.kt:192)"),
)

internal object LowQualityDropdownFingerprint : Fingerprint(
    returnType = "V",
    strings = listOf("com.aspiro.wamp.settings.subpages.quality.common.LowQualityDropdown (QualitySelector.kt:232)"),
)

internal object QualitySelectorDividerFingerprint : Fingerprint(
    returnType = "V",
    strings = listOf("com.aspiro.wamp.settings.subpages.quality.common.RowDivider (QualitySelector.kt:176)"),
)
