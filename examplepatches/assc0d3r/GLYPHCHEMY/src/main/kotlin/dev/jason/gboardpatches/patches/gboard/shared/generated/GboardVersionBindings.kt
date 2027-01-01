package dev.jason.gboardpatches.patches.gboard.shared.generated

import dev.jason.gboardpatches.patches.gboard.shared.GboardFieldTarget
import dev.jason.gboardpatches.patches.gboard.shared.GboardMethodTarget
import dev.jason.gboardpatches.patches.gboard.shared.GboardTypeTarget

internal object GboardVersionBindings {
    const val targetVersion = "18.8.3"
    const val profileVersion = "1.8.1"
    const val projectionSha256 = "18.8.3-profile-1.8.1"
    const val sourceSha256 = "18.8.3-profile-1.8.1"

    val `apCatalogCopy` = GboardMethodTarget(
        classType = "Lxaf;",
        name = "n",
        parameterTypes = listOf("Ljava/util/Collection;"),
        returnType = "Lxaf;",
    )

    val `apControllerOrderField` = GboardFieldTarget(
        classType = "Lmyf;",
        name = "g",
        type = "Lmxq;",
    )

    val `apDescriptorAction` = GboardMethodTarget(
        classType = "Lmuy;",
        name = "q",
        parameterTypes = listOf("Ljava/lang/Runnable;"),
        returnType = "V",
    )

    val `apDescriptorActions` = GboardFieldTarget(
        classType = "Lmuy;",
        name = "e",
        type = "Lwze;",
    )

    val `apDescriptorBuild` = GboardMethodTarget(
        classType = "Lmuy;",
        name = "a",
        parameterTypes = emptyList(),
        returnType = "Lmvd;",
    )

    val `apDescriptorFactory` = GboardMethodTarget(
        classType = "Lmvd;",
        name = "c",
        parameterTypes = emptyList(),
        returnType = "Lmuy;",
    )

    val `apDescriptorIcon` = GboardMethodTarget(
        classType = "Lmuy;",
        name = "i",
        parameterTypes = listOf("I"),
        returnType = "V",
    )

    val `apDescriptorLabel` = GboardFieldTarget(
        classType = "Lmuy;",
        name = "d",
        type = "Ljava/lang/String;",
    )

    val `apDescriptorRegister` = GboardMethodTarget(
        classType = "Lmyf;",
        name = "g",
        parameterTypes = listOf("Lmvd;", "Z"),
        returnType = "V",
    )

    val `apDescriptorToken` = GboardMethodTarget(
        classType = "Lmuy;",
        name = "l",
        parameterTypes = listOf("Ljava/lang/String;"),
        returnType = "V",
    )

    val `apMasterCatalogSet` = GboardFieldTarget(
        classType = "Lmxq;",
        name = "b",
        type = "Lxaf;",
    )

    val `calculatorHidden` = GboardMethodTarget(
        classType = "Lpki;",
        name = "onWindowHidden",
        parameterTypes = emptyList(),
        returnType = "V",
    )

    val `calculatorInputStart` = GboardMethodTarget(
        classType = "Lpki;",
        name = "onStartInputView",
        parameterTypes = listOf("Landroid/view/inputmethod/EditorInfo;", "Z"),
        returnType = "V",
    )

    val `calculatorInputView` = GboardFieldTarget(
        classType = "Lpki;",
        name = "k",
        type = "Lcom/google/android/libraries/inputmethod/inputview/InputView;",
    )

    val `calculatorSelection` = GboardMethodTarget(
        classType = "Lpki;",
        name = "onUpdateSelection",
        parameterTypes = listOf("I", "I", "I", "I", "I", "I"),
        returnType = "V",
    )

    val `clipboardAdapterContext` = GboardFieldTarget(
        classType = "Lfsc;",
        name = "e",
        type = "Landroid/content/Context;",
    )

    val `clipboardAdapterItems` = GboardFieldTarget(
        classType = "Lfsc;",
        name = "n",
        type = "Ljava/util/List;",
    )

    val `clipboardAdapterRecycler` = GboardFieldTarget(
        classType = "Lfsc;",
        name = "j",
        type = "Landroid/support/v7/widget/RecyclerView;",
    )

    val `clipboardCleanupCursor` = GboardMethodTarget(
        classType = "Lfsl;",
        name = "B",
        parameterTypes = listOf("Landroid/database/Cursor;"),
        returnType = "V",
    )

    val `clipboardClipId` = GboardFieldTarget(
        classType = "Lfqz;",
        name = "d",
        type = "J",
    )

    val `clipboardClipModel` = GboardFieldTarget(
        classType = "Lfqz;",
        name = "g",
        type = "Lfrb;",
    )

    val `clipboardClipTimestamp` = GboardFieldTarget(
        classType = "Lfqz;",
        name = "e",
        type = "Lj$/time/Instant;",
    )

    val `clipboardColumns` = GboardMethodTarget(
        classType = "Lcom/google/android/apps/inputmethod/libs/clipboard/ClipboardKeyboard;",
        name = "l",
        parameterTypes = emptyList(),
        returnType = "I",
    )

    val `clipboardDelete` = GboardMethodTarget(
        classType = "Lfsg;",
        name = "h",
        parameterTypes = listOf("Landroid/content/Context;", "Ljava/util/List;"),
        returnType = "V",
    )

    val `clipboardGridManagerConstructor` = GboardMethodTarget(
        classType = "Lfst;",
        name = "<init>",
        parameterTypes = listOf("Lcom/google/android/apps/inputmethod/libs/clipboard/ClipboardKeyboard;", "I", "Landroid/support/v7/widget/RecyclerView;"),
        returnType = "V",
    )

    val `clipboardHolderText` = GboardFieldTarget(
        classType = "Lfsa;",
        name = "t",
        type = "Landroid/widget/TextView;",
    )

    val `clipboardIsPinned` = GboardMethodTarget(
        classType = "Lfqz;",
        name = "n",
        parameterTypes = emptyList(),
        returnType = "Z",
    )

    val `clipboardIsSensitive` = GboardMethodTarget(
        classType = "Lfqz;",
        name = "m",
        parameterTypes = emptyList(),
        returnType = "Z",
    )

    val `clipboardIsSpecial` = GboardMethodTarget(
        classType = "Lfqz;",
        name = "o",
        parameterTypes = emptyList(),
        returnType = "Z",
    )

    val `clipboardItemBind` = GboardMethodTarget(
        classType = "Lfsc;",
        name = "p",
        parameterTypes = listOf("Lku;", "I"),
        returnType = "V",
    )

    val `clipboardKeyboardAdapter` = GboardFieldTarget(
        classType = "Lcom/google/android/apps/inputmethod/libs/clipboard/ClipboardKeyboard;",
        name = "c",
        type = "Lfsc;",
    )

    val `clipboardKeyboardContext` = GboardFieldTarget(
        classType = "Lcom/google/android/libraries/inputmethod/keyboard/impl/AbstractKeyboard;",
        name = "y",
        type = "Landroid/content/Context;",
    )

    val `clipboardLayoutBuilt` = GboardMethodTarget(
        classType = "Lcom/google/android/apps/inputmethod/libs/clipboard/ClipboardKeyboard;",
        name = "e",
        parameterTypes = listOf("Landroid/view/inputmethod/EditorInfo;", "Ljava/lang/Object;"),
        returnType = "V",
    )

    val `clipboardLoader` = GboardMethodTarget(
        classType = "Lfrc;",
        name = "call",
        parameterTypes = emptyList(),
        returnType = "Ljava/lang/Object;",
    )

    val `clipboardLoaderContext` = GboardFieldTarget(
        classType = "Lfrd;",
        name = "b",
        type = "Landroid/content/Context;",
    )

    val `clipboardLoaderOwner` = GboardFieldTarget(
        classType = "Lfrc;",
        name = "a",
        type = "Lfrd;",
    )

    val `clipboardModelSensitive` = GboardFieldTarget(
        classType = "Lfrb;",
        name = "h",
        type = "Z",
    )

    val `clipboardModelText` = GboardFieldTarget(
        classType = "Lfrb;",
        name = "a",
        type = "Ljava/lang/String;",
    )

    val `clipboardModelType` = GboardFieldTarget(
        classType = "Lfrb;",
        name = "c",
        type = "I",
    )

    val `clipboardNotifyRemoved` = GboardMethodTarget(
        classType = "Ljx;",
        name = "n",
        parameterTypes = listOf("I"),
        returnType = "V",
    )

    val `clipboardPinnedCount` = GboardFieldTarget(
        classType = "Lfsc;",
        name = "z",
        type = "I",
    )

    val `clipboardPinnedHeader` = GboardFieldTarget(
        classType = "Lfqz;",
        name = "b",
        type = "Lfqz;",
    )

    val `clipboardPreferences` = GboardMethodTarget(
        classType = "Lqzm;",
        name = "I",
        parameterTypes = listOf("Landroid/content/Context;"),
        returnType = "Lqzm;",
    )

    val `clipboardPrimaryTimestamp` = GboardMethodTarget(
        classType = "Lfsl;",
        name = "a",
        parameterTypes = listOf("Landroid/content/Context;"),
        returnType = "J",
    )

    val `clipboardPrune` = GboardMethodTarget(
        classType = "Lfsl;",
        name = "h",
        parameterTypes = emptyList(),
        returnType = "V",
    )

    val `clipboardPruneContext` = GboardFieldTarget(
        classType = "Lfsl;",
        name = "b",
        type = "Landroid/content/Context;",
    )

    val `clipboardPruneCount` = GboardFieldTarget(
        classType = "Lfsl;",
        name = "f",
        type = "Ljava/util/concurrent/atomic/AtomicInteger;",
    )

    val `clipboardPruneDisabled` = GboardFieldTarget(
        classType = "Lfsl;",
        name = "e",
        type = "Z",
    )

    val `clipboardQuery` = GboardMethodTarget(
        classType = "Lfsg;",
        name = "j",
        parameterTypes = listOf("Landroid/content/Context;", "Ljava/lang/String;", "[Ljava/lang/String;", "Ljava/lang/String;"),
        returnType = "Lwyx;",
    )

    val `clipboardQueryType` = GboardMethodTarget(
        classType = "Lfsl;",
        name = "A",
        parameterTypes = listOf("Landroid/net/Uri;", "I"),
        returnType = "Landroid/database/Cursor;",
    )

    val `clipboardReadTimestamp` = GboardMethodTarget(
        classType = "Lcgm;",
        name = "m",
        parameterTypes = listOf("I", "J"),
        returnType = "J",
    )

    val `clipboardRecentCount` = GboardFieldTarget(
        classType = "Lfsc;",
        name = "o",
        type = "I",
    )

    val `clipboardRecentHeader` = GboardFieldTarget(
        classType = "Lfqz;",
        name = "a",
        type = "Lfqz;",
    )

    val `clipboardRecyclerManager` = GboardFieldTarget(
        classType = "Landroid/support/v7/widget/RecyclerView;",
        name = "l",
        type = "Lkd;",
    )

    val `clipboardRefresh` = GboardMethodTarget(
        classType = "Lfsc;",
        name = "R",
        parameterTypes = emptyList(),
        returnType = "V",
    )

    val `clipboardSetSpan` = GboardMethodTarget(
        classType = "Landroid/support/v7/widget/StaggeredGridLayoutManager;",
        name = "O",
        parameterTypes = listOf("I"),
        returnType = "V",
    )

    val `clipboardSpanCount` = GboardFieldTarget(
        classType = "Landroid/support/v7/widget/StaggeredGridLayoutManager;",
        name = "a",
        type = "I",
    )

    val `clipboardSpecialHeader` = GboardFieldTarget(
        classType = "Lfqz;",
        name = "c",
        type = "Lfqz;",
    )

    val `clipboardTrim` = GboardMethodTarget(
        classType = "Lfsc;",
        name = "F",
        parameterTypes = emptyList(),
        returnType = "V",
    )

    val `clipboardUri` = GboardMethodTarget(
        classType = "Lfsg;",
        name = "d",
        parameterTypes = listOf("Landroid/content/Context;", "I", "J"),
        returnType = "Landroid/net/Uri;",
    )

    val `clipboardWriteTimestamp` = GboardMethodTarget(
        classType = "Lcgm;",
        name = "s",
        parameterTypes = listOf("I", "J"),
        returnType = "V",
    )

    val `cursorResourcePreference` = GboardMethodTarget(
        classType = "Lchu;",
        name = "x",
        parameterTypes = listOf("I", "Z"),
        returnType = "Z",
    )

    val `cursorStringPreference` = GboardMethodTarget(
        classType = "Lrgy;",
        name = "am",
        parameterTypes = listOf("Ljava/lang/String;", "Z", "Z"),
        returnType = "Z",
    )

    val `customSymbolsAdapterBind` = GboardMethodTarget(
        classType = "Ljiu;",
        name = "p",
        parameterTypes = listOf("Lku;", "I"),
        returnType = "V",
    )

    val `customSymbolsAdapterConstructor` = GboardMethodTarget(
        classType = "Ljiu;",
        name = "<init>",
        parameterTypes = listOf("Landroid/content/Context;", "Ljjm;", "Ljava/util/function/Consumer;", "I", "I"),
        returnType = "V",
    )

    val `customSymbolsAdapterCreate` = GboardMethodTarget(
        classType = "Ljiu;",
        name = "d",
        parameterTypes = listOf("Landroid/view/ViewGroup;", "I"),
        returnType = "Lku;",
    )

    val `customSymbolsAdapterViewType` = GboardMethodTarget(
        classType = "Ljx;",
        name = "b",
        parameterTypes = listOf("I"),
        returnType = "I",
    )

    val `customSymbolsBodyReady` = GboardMethodTarget(
        classType = "Lcom/google/android/apps/inputmethod/libs/search/emoticon/EmoticonKeyboardM2;",
        name = "fb",
        parameterTypes = listOf("Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;", "Lcom/google/android/libraries/inputmethod/metadata/KeyboardViewDef;"),
        returnType = "V",
    )

    val `customSymbolsCategoryBind` = GboardMethodTarget(
        classType = "Lcom/google/android/apps/inputmethod/libs/search/emoticon/EmoticonKeyboardM2;",
        name = "E",
        parameterTypes = listOf("Lcom/google/android/apps/inputmethod/libs/search/emoticon/EmoticonRecyclerView;", "Ljava/lang/String;"),
        returnType = "V",
    )

    val `customSymbolsCategoryChange` = GboardMethodTarget(
        classType = "Lcom/google/android/apps/inputmethod/libs/search/emoticon/EmoticonKeyboardM2;",
        name = "G",
        parameterTypes = listOf("I", "I"),
        returnType = "V",
    )

    val `customSymbolsCategoryName` = GboardMethodTarget(
        classType = "Lcom/google/android/apps/inputmethod/libs/search/emoticon/EmoticonKeyboardM2;",
        name = "l",
        parameterTypes = listOf("I"),
        returnType = "Ljava/lang/String;",
    )

    val `customSymbolsCorpus` = GboardMethodTarget(
        classType = "Lgzo;",
        name = "a",
        parameterTypes = listOf("Landroid/view/inputmethod/EditorInfo;", "Z"),
        returnType = "Lwyx;",
    )

    val `customSymbolsCorpusItemExtension` = GboardFieldTarget(
        classType = "Lojs;",
        name = "g",
        type = "Ljava/lang/Class;",
    )

    val `customSymbolsCorpusItemKeyboard` = GboardFieldTarget(
        classType = "Lojs;",
        name = "c",
        type = "Lqge;",
    )

    val `customSymbolsFooterClick` = GboardMethodTarget(
        classType = "Lgzs;",
        name = "accept",
        parameterTypes = listOf("Ljava/lang/Object;"),
        returnType = "V",
    )

    val `customSymbolsHeaderCallback` = GboardMethodTarget(
        classType = "Lght;",
        name = "accept",
        parameterTypes = listOf("Ljava/lang/Object;"),
        returnType = "V",
    )

    val `customSymbolsHeaderGuard` = GboardMethodTarget(
        classType = "Lcom/google/android/apps/inputmethod/libs/expression/header/ConstraintHeaderViewImpl;",
        name = "n",
        parameterTypes = listOf("Lgrj;"),
        returnType = "V",
    )

    val `customSymbolsHistoryCase` = GboardFieldTarget(
        classType = "Ljht;",
        name = "${'$'}cid",
        type = "I",
    )

    val `customSymbolsHistoryConsumer` = GboardMethodTarget(
        classType = "Ljht;",
        name = "accept",
        parameterTypes = listOf("Ljava/lang/Object;"),
        returnType = "V",
    )

    val `customSymbolsHistoryReceiver` = GboardFieldTarget(
        classType = "Ljht;",
        name = "a",
        type = "Ljava/lang/Object;",
    )

    val `customSymbolsHistorySink` = GboardMethodTarget(
        classType = "Lgsv;",
        name = "b",
        parameterTypes = listOf("Ljava/lang/String;"),
        returnType = "V",
    )

    val `customSymbolsIdentityFactory` = GboardMethodTarget(
        classType = "Lqev;",
        name = "q",
        parameterTypes = listOf("Ljava/lang/Object;"),
        returnType = "Lqge;",
    )

    val `customSymbolsKeyboardReady` = GboardMethodTarget(
        classType = "Lpep;",
        name = "a",
        parameterTypes = listOf("Lpnp;", "Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;", "Lqge;"),
        returnType = "V",
    )

    val `customSymbolsM2Constructor` = GboardMethodTarget(
        classType = "Lcom/google/android/apps/inputmethod/libs/search/emoticon/EmoticonKeyboardM2;",
        name = "<init>",
        parameterTypes = listOf("Landroid/content/Context;", "Lpnq;", "Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;", "Lcom/google/android/libraries/inputmethod/metadata/ImeDef;", "Lqge;"),
        returnType = "V",
    )

    val `customSymbolsM2HistoryField` = GboardFieldTarget(
        classType = "Lcom/google/android/apps/inputmethod/libs/search/emoticon/EmoticonKeyboardM2;",
        name = "b",
        type = "Lgsv;",
    )

    val `customSymbolsMetrics` = GboardMethodTarget(
        classType = "Lijt;",
        name = "b",
        parameterTypes = listOf("Lqge;"),
        returnType = "Lxso;",
    )

    val `customSymbolsNavigation` = GboardMethodTarget(
        classType = "Lcom/google/android/apps/inputmethod/libs/expression/navbar/ScrollableNavigationView;",
        name = "a",
        parameterTypes = listOf("Landroid/view/inputmethod/EditorInfo;", "Lqge;", "Z", "Ljava/util/function/Consumer;", "Landroid/os/Parcelable;", "Ljava/util/function/Supplier;", "Ljava/util/function/Supplier;"),
        returnType = "V",
    )

    val `customSymbolsProviderBefore` = GboardMethodTarget(
        classType = "Lpnx;",
        name = "b",
        parameterTypes = listOf("Lqge;", "Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;"),
        returnType = "Lpnp;",
    )

    val `customSymbolsProviderCreated` = GboardMethodTarget(
        classType = "Lpnx;",
        name = "a",
        parameterTypes = listOf("Lqge;", "Lpnp;", "Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;"),
        returnType = "V",
    )

    val `customSymbolsProviderValid` = GboardMethodTarget(
        classType = "Lpnx;",
        name = "c",
        parameterTypes = listOf("Lqge;"),
        returnType = "Z",
    )

    val `customSymbolsRecyclerAttach` = GboardMethodTarget(
        classType = "Lcom/google/android/apps/inputmethod/libs/search/emoticon/EmoticonRecyclerView;",
        name = "aK",
        parameterTypes = listOf("Ljjm;", "Ljava/util/function/Consumer;"),
        returnType = "V",
    )

    val `customSymbolsSelectedIndex` = GboardMethodTarget(
        classType = "Lcom/google/android/apps/inputmethod/libs/search/emoticon/EmoticonKeyboardM2;",
        name = "k",
        parameterTypes = listOf("Lwyx;"),
        returnType = "I",
    )

    val `customSymbolsViewTransform` = GboardMethodTarget(
        classType = "Ltrw;",
        name = "i",
        parameterTypes = listOf("Landroid/graphics/Matrix;", "Landroid/view/View;", "Landroid/view/View;"),
        returnType = "Landroid/view/View;",
    )

    val `customThemeFragmentPeerField` = GboardFieldTarget(
        classType = "Lcom/google/android/apps/inputmethod/libs/theme/listing/ThemeListingFragment;",
        name = "a",
        type = "Lkhk;",
    )

    val `customThemeLauncherLaunch` = GboardMethodTarget(
        classType = "Lnyp;",
        name = "x",
        parameterTypes = listOf("Landroid/content/Intent;", "I", "Landroid/os/Bundle;"),
        returnType = "V",
    )

    val `customThemePeerContextField` = GboardFieldTarget(
        classType = "Lkhk;",
        name = "b",
        type = "Landroid/content/Context;",
    )

    val `customThemePeerLauncherField` = GboardFieldTarget(
        classType = "Lkhk;",
        name = "t",
        type = "Lnyp;",
    )

    val `customThemePeerResultHandler` = GboardMethodTarget(
        classType = "Lkhk;",
        name = "j",
        parameterTypes = listOf("Landroid/content/Intent;"),
        returnType = "V",
    )

    val `customThemePlusHandler` = GboardMethodTarget(
        classType = "Lkhp;",
        name = "f",
        parameterTypes = listOf("Lkhk;", "Lkhs;", "I"),
        returnType = "V",
    )

    val `customThemeResultHandler` = GboardMethodTarget(
        classType = "Lcom/google/android/apps/inputmethod/libs/theme/listing/ThemeListingFragment;",
        name = "X",
        parameterTypes = listOf("I", "I", "Landroid/content/Intent;"),
        returnType = "V",
    )

    val `customThemeValidator` = GboardMethodTarget(
        classType = "Lrsu;",
        name = "h",
        parameterTypes = listOf("Ljava/io/File;"),
        returnType = "Z",
    )

    val `dynamicDarkPaletteConstructor` = GboardMethodTarget(
        classType = "Lrgr;",
        name = "<init>",
        parameterTypes = listOf("Landroid/content/Context;", "Z"),
        returnType = "V",
    )

    val `dynamicDarkPaletteIsLightField` = GboardFieldTarget(
        classType = "Lrgr;",
        name = "a",
        type = "Z",
    )

    val `dynamicDarkPaletteSurfaceContainerField` = GboardFieldTarget(
        classType = "Lrgr;",
        name = "Q",
        type = "I",
    )

    val `dynamicDarkPaletteSurfaceContainerLowField` = GboardFieldTarget(
        classType = "Lrgr;",
        name = "R",
        type = "I",
    )

    val `dynamicDarkPaletteSurfaceContainerLowestField` = GboardFieldTarget(
        classType = "Lrgr;",
        name = "S",
        type = "I",
    )

    val `dynamicDarkPaletteSurfaceDimField` = GboardFieldTarget(
        classType = "Lrgr;",
        name = "P",
        type = "I",
    )

    val `editingAccessPointsApController` = GboardMethodTarget(
        classType = "Lmyf;",
        name = "<init>",
        parameterTypes = listOf("Landroid/content/Context;", "Lmzl;"),
        returnType = "V",
    )

    val `editingAccessPointsApOrderFactory` = GboardMethodTarget(
        classType = "Lmwr;",
        name = "m",
        parameterTypes = listOf("Landroid/content/Context;", "Lnki;", "Loam;", "Lxaf;", "Lxaf;"),
        returnType = "Lmwr;",
    )

    val `editingApOndestroy` = GboardMethodTarget(
        classType = "Lpki;",
        name = "onDestroy",
        parameterTypes = emptyList(),
        returnType = "V",
    )

    val `editingApOnfinishinput` = GboardMethodTarget(
        classType = "Lpki;",
        name = "onFinishInput",
        parameterTypes = emptyList(),
        returnType = "V",
    )

    val `editingApOnfinishinputview` = GboardMethodTarget(
        classType = "Lpki;",
        name = "onFinishInputView",
        parameterTypes = listOf("Z"),
        returnType = "V",
    )

    val `editingApOnstartinput` = GboardMethodTarget(
        classType = "Lpki;",
        name = "onStartInput",
        parameterTypes = listOf("Landroid/view/inputmethod/EditorInfo;", "Z"),
        returnType = "V",
    )

    val `editingApOnstartinputview` = GboardMethodTarget(
        classType = "Lpki;",
        name = "onStartInputView",
        parameterTypes = listOf("Landroid/view/inputmethod/EditorInfo;", "Z"),
        returnType = "V",
    )

    val `editingApOnwindowhidden` = GboardMethodTarget(
        classType = "Lpki;",
        name = "onWindowHidden",
        parameterTypes = emptyList(),
        returnType = "V",
    )

    val `flagBoolGetter` = GboardMethodTarget(
        classType = "Lomn;",
        name = "g",
        parameterTypes = emptyList(),
        returnType = "Ljava/lang/Object;",
    )

    val `flagNameField` = GboardFieldTarget(
        classType = "Lomn;",
        name = "a",
        type = "Ljava/lang/String;",
    )

    val `frostedConfigure` = GboardMethodTarget(
        classType = "Lpki;",
        name = "onConfigureWindow",
        parameterTypes = listOf("Landroid/view/Window;", "Z", "Z"),
        returnType = "V",
    )

    val `frostedHidden` = GboardMethodTarget(
        classType = "Lpki;",
        name = "onWindowHidden",
        parameterTypes = emptyList(),
        returnType = "V",
    )

    val `frostedNavApply` = GboardMethodTarget(
        classType = "Lrvz;",
        name = "g",
        parameterTypes = listOf("Landroid/view/Window;", "Lrvy;"),
        returnType = "V",
    )

    val `frostedNavBody` = GboardFieldTarget(
        classType = "Lrvy;",
        name = "c",
        type = "Lj$/util/OptionalInt;",
    )

    val `frostedNavColor` = GboardFieldTarget(
        classType = "Lrvy;",
        name = "a",
        type = "I",
    )

    val `frostedNavDivider` = GboardFieldTarget(
        classType = "Lrvy;",
        name = "b",
        type = "I",
    )

    val `frostedNavHeader` = GboardFieldTarget(
        classType = "Lrvy;",
        name = "d",
        type = "Lj$/util/OptionalInt;",
    )

    val `frostedNavLight` = GboardFieldTarget(
        classType = "Lrvy;",
        name = "e",
        type = "Z",
    )

    val `frostedNavParamsConstructor` = GboardMethodTarget(
        classType = "Lrvy;",
        name = "<init>",
        parameterTypes = listOf("I", "I", "Lj$/util/OptionalInt;", "Lj$/util/OptionalInt;", "Z"),
        returnType = "V",
    )

    val `frostedShown` = GboardMethodTarget(
        classType = "Lpki;",
        name = "onWindowShown",
        parameterTypes = emptyList(),
        returnType = "V",
    )

    val `gestureDispatch` = GboardMethodTarget(
        classType = "Lqmd;",
        name = "f",
        parameterTypes = listOf("Lqmf;", "Lqdz;", "Lqey;", "Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;", "J", "Z", "Z", "I", "Z", "J", "I"),
        returnType = "V",
    )

    val `gestureDispatcherType` = GboardTypeTarget("Lqch;")

    val `gestureStockDelegateField` = GboardFieldTarget(
        classType = "Lqmd;",
        name = "n",
        type = "Lqmb;",
    )

    val `gestureStockDispatch` = GboardMethodTarget(
        classType = "Lqmb;",
        name = "h",
        parameterTypes = listOf("Lqmf;", "Lqdz;", "Lqey;", "Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;", "J", "Z", "Z", "I", "Z", "J", "I"),
        returnType = "V",
    )

    val `incognitoDictationFlag` = GboardFieldTarget(
        classType = "Lesx;",
        name = "v",
        type = "Z",
    )

    val `incognitoModeToggleApController` = GboardMethodTarget(
        classType = "Lmyf;",
        name = "<init>",
        parameterTypes = listOf("Landroid/content/Context;", "Lmzl;"),
        returnType = "V",
    )

    val `incognitoModeToggleApOrderFactory` = GboardMethodTarget(
        classType = "Lmwr;",
        name = "m",
        parameterTypes = listOf("Landroid/content/Context;", "Lnki;", "Loam;", "Lxaf;", "Lxaf;"),
        returnType = "Lmwr;",
    )

    val `keyboardCompletionCallbackType` = GboardTypeTarget("Lpnr;")

    val `keyboardDefinitionType` = GboardTypeTarget("Lqge;")

    val `keyboardExtensionManager` = GboardMethodTarget(
        classType = "Lokc;",
        name = "c",
        parameterTypes = listOf("Lqge;"),
        returnType = "Lpns;",
    )

    // 18.8.3: the emoticon extension provider (Ljip; -> IEmoticonExtension) implements Lpns;
    // and takes the KeyboardProviderReceiverWrapper (Lpnr;) as its final argument.
    val `keyboardProviderRequest` = GboardMethodTarget(
        classType = "Ljip;",
        name = "J",
        parameterTypes = listOf("Landroid/content/Context;", "Lpnq;", "Lcom/google/android/libraries/inputmethod/metadata/ImeDef;", "Lqge;", "Ljava/lang/String;", "Lysr;", "Lpnr;"),
        returnType = "V",
    )

    val `languageModelsBakedGetter` = GboardMethodTarget(
        classType = "Lomn;",
        name = "d",
        parameterTypes = emptyList(),
        returnType = "Ljava/lang/Object;",
    )

    val `languageModelsDecoderAddEngine` = GboardMethodTarget(
        classType = "Lcom/google/android/keyboard/client/delight5/Decoder;",
        name = "addEngine",
        parameterTypes = listOf("Lzat;"),
        returnType = "V",
    )

    val `languageModelsDecoderDump` = GboardMethodTarget(
        classType = "Lcom/google/android/keyboard/client/delight5/Decoder;",
        name = "dump",
        parameterTypes = listOf("Landroid/util/Printer;", "Z"),
        returnType = "V",
    )

    val `languageModelsDecoderLoad` = GboardMethodTarget(
        classType = "Lcom/google/android/keyboard/client/delight5/Decoder;",
        name = "loadLanguageModel",
        parameterTypes = listOf("Lzio;"),
        returnType = "Z",
    )

    val `languageModelsDecoderRemoveEngine` = GboardMethodTarget(
        classType = "Lcom/google/android/keyboard/client/delight5/Decoder;",
        name = "removeEngine",
        parameterTypes = listOf("Lzat;"),
        returnType = "V",
    )

    val `languageModelsDecoderReset` = GboardMethodTarget(
        classType = "Lcom/google/android/keyboard/client/delight5/Decoder;",
        name = "createOrResetDecoder",
        parameterTypes = listOf("Lzfo;"),
        returnType = "Z",
    )

    val `languageModelsDecoderUnload` = GboardMethodTarget(
        classType = "Lcom/google/android/keyboard/client/delight5/Decoder;",
        name = "unloadLanguageModel",
        parameterTypes = listOf("Lzio;"),
        returnType = "Z",
    )

    val `languageModelsDescriptor` = GboardFieldTarget(
        classType = "Lzio;",
        name = "c",
        type = "Lzin;",
    )

    val `languageModelsEngineModelFile` = GboardFieldTarget(
        classType = "Lziq;",
        name = "c",
        type = "Ljava/lang/String;",
    )

    val `languageModelsEngineModelVersion` = GboardFieldTarget(
        classType = "Lziq;",
        name = "d",
        type = "J",
    )

    val `languageModelsEngineModels` = GboardFieldTarget(
        classType = "Lzat;",
        name = "d",
        type = "Laaxu;",
    )

    val `languageModelsEngineType` = GboardFieldTarget(
        classType = "Lzat;",
        name = "c",
        type = "I",
    )

    val `languageModelsHmmEnroll` = GboardMethodTarget(
        classType = "Lhmg;",
        name = "d",
        parameterTypes = listOf("Ljava/lang/String;", "Lcom/google/android/apps/inputmethod/libs/hmm/DataManagerImpl;"),
        returnType = "Z",
    )

    val `languageModelsHmmPack` = GboardFieldTarget(
        classType = "Lhmg;",
        name = "d",
        type = "Ljava/io/File;",
    )

    val `languageModelsHmmProvider` = GboardFieldTarget(
        classType = "Lhmg;",
        name = "a",
        type = "Lhkr;",
    )

    val `languageModelsHmmVersion` = GboardFieldTarget(
        classType = "Lhkr;",
        name = "b",
        type = "I",
    )

    val `languageModelsModelCountry` = GboardFieldTarget(
        classType = "Lzin;",
        name = "j",
        type = "Ljava/lang/String;",
    )

    val `languageModelsModelFile` = GboardFieldTarget(
        classType = "Lzin;",
        name = "f",
        type = "Ljava/lang/String;",
    )

    val `languageModelsModelLanguage` = GboardFieldTarget(
        classType = "Lzin;",
        name = "i",
        type = "Ljava/lang/String;",
    )

    val `languageModelsModelType` = GboardFieldTarget(
        classType = "Lzin;",
        name = "e",
        type = "I",
    )

    val `languageModelsModelVersion` = GboardFieldTarget(
        classType = "Lzin;",
        name = "l",
        type = "J",
    )

    val `languageModelsNwpManagerFactory` = GboardMethodTarget(
        classType = "Lfxz;",
        name = "a",
        parameterTypes = listOf("Landroid/content/Context;"),
        returnType = "Lfxz;",
    )

    val `languageModelsNwpOpen` = GboardMethodTarget(
        classType = "Lfxw;",
        name = "j",
        parameterTypes = listOf("Ljava/util/Locale;", "Ljava/lang/String;"),
        returnType = "Lfyw;",
    )

    val `languageModelsPackMetadata` = GboardMethodTarget(
        classType = "Lfyw;",
        name = "a",
        parameterTypes = emptyList(),
        returnType = "Lulo;",
    )

    val `languageModelsPackParent` = GboardMethodTarget(
        classType = "Lulo;",
        name = "e",
        parameterTypes = emptyList(),
        returnType = "Luld;",
    )

    val `languageModelsParentVersion` = GboardMethodTarget(
        classType = "Luld;",
        name = "a",
        parameterTypes = emptyList(),
        returnType = "I",
    )

    val `latinGlobeFactory` = GboardMethodTarget(
        classType = "Lcom/google/android/apps/inputmethod/libs/latin5/LatinIme;",
        name = "N",
        parameterTypes = emptyList(),
        returnType = "Lzcv;",
    )

    val `latinGlobeIntervalField` = GboardFieldTarget(
        classType = "Lzcv;",
        name = "h",
        type = "F",
    )

    val `longPressQuickActionsInputEvent` = GboardMethodTarget(
        classType = "Lpki;",
        name = "ay",
        parameterTypes = listOf("Lojj;"),
        returnType = "Z",
    )

    val `manualIncognitoClipboard` = GboardMethodTarget(
        classType = "Lfsl;",
        name = "onPrimaryClipChanged",
        parameterTypes = emptyList(),
        returnType = "V",
    )

    val `manualIncognitoDictation` = GboardMethodTarget(
        classType = "Lsyz;",
        name = "b",
        parameterTypes = listOf("Lesx;", "Z", "Z"),
        returnType = "Lkxh;",
    )

    val `manualIncognitoHide` = GboardMethodTarget(
        classType = "Lpki;",
        name = "onWindowHidden",
        parameterTypes = emptyList(),
        returnType = "V",
    )

    val `manualIncognitoPredicate` = GboardMethodTarget(
        classType = "Leva;",
        name = "I",
        parameterTypes = emptyList(),
        returnType = "Z",
    )

    val `manualIncognitoStart` = GboardMethodTarget(
        classType = "Lpki;",
        name = "onStartInput",
        parameterTypes = listOf("Landroid/view/inputmethod/EditorInfo;", "Z"),
        returnType = "V",
    )

    val `manualIncognitoStartView` = GboardMethodTarget(
        classType = "Lpki;",
        name = "onStartInputView",
        parameterTypes = listOf("Landroid/view/inputmethod/EditorInfo;", "Z"),
        returnType = "V",
    )

    val `manualIncognitoVoice` = GboardMethodTarget(
        classType = "Lvki;",
        name = "aH",
        parameterTypes = listOf("Landroid/content/Context;", "Landroid/view/inputmethod/EditorInfo;", "Z"),
        returnType = "Z",
    )

    val `menuBodyProviderSelect` = GboardMethodTarget(
        classType = "Lpxy;",
        name = "f",
        parameterTypes = listOf("I"),
        returnType = "V",
    )

    val `menuControllerBind` = GboardMethodTarget(
        classType = "Lnib;",
        name = "k",
        parameterTypes = listOf("Lned;"),
        returnType = "V",
    )

    val `menuControllerOpen` = GboardMethodTarget(
        classType = "Lnib;",
        name = "F",
        parameterTypes = emptyList(),
        returnType = "V",
    )

    val `menuDragInflate` = GboardMethodTarget(
        classType = "Lcom/google/android/libraries/inputmethod/accesspoint/impl/AccessPointDragPopupView;",
        name = "onFinishInflate",
        parameterTypes = emptyList(),
        returnType = "V",
    )

    val `menuDragSetup` = GboardMethodTarget(
        classType = "Lnih;",
        name = "y",
        parameterTypes = listOf("Ljava/lang/String;", "Z"),
        returnType = "V",
    )

    val `menuNativeView` = GboardMethodTarget(
        classType = "Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;",
        name = "F",
        parameterTypes = listOf("Lcom/google/android/libraries/inputmethod/metadata/KeyboardViewDef;", "Lpxh;"),
        returnType = "Lpxi;",
    )

    val `ocrConfigAvailability` = GboardMethodTarget(
        classType = "Laauc;",
        name = "g",
        parameterTypes = emptyList(),
        returnType = "Z",
    )

    val `ocrConfigLabel` = GboardMethodTarget(
        classType = "Laauc;",
        name = "b",
        parameterTypes = emptyList(),
        returnType = "Ljava/lang/String;",
    )

    val `ocrConfigLanguageHint` = GboardMethodTarget(
        classType = "Laauc;",
        name = "c",
        parameterTypes = emptyList(),
        returnType = "Ljava/lang/String;",
    )

    val `ocrConfigLoggingLibrary` = GboardMethodTarget(
        classType = "Laauc;",
        name = "d",
        parameterTypes = emptyList(),
        returnType = "Ljava/lang/String;",
    )

    val `ocrConfigModuleId` = GboardMethodTarget(
        classType = "Laauc;",
        name = "f",
        parameterTypes = emptyList(),
        returnType = "Ljava/lang/String;",
    )

    val `ocrConfigOptionalModule` = GboardMethodTarget(
        classType = "Laauc;",
        name = "e",
        parameterTypes = emptyList(),
        returnType = "Ljava/lang/String;",
    )

    val `ocrManagerRequest` = GboardMethodTarget(
        classType = "Laatx;",
        name = "a",
        parameterTypes = emptyList(),
        returnType = "[Llrf;",
    )

    val `ocrOptionalRequest` = GboardMethodTarget(
        classType = "Lzws;",
        name = "a",
        parameterTypes = listOf("Laatd;"),
        returnType = "[Llrf;",
    )

    val `ocrThinInit` = GboardMethodTarget(
        classType = "Laatq;",
        name = "a",
        parameterTypes = emptyList(),
        returnType = "V",
    )

    val `pointerCancel` = GboardMethodTarget(
        classType = "Lqmf;",
        name = "u",
        parameterTypes = listOf("J"),
        returnType = "V",
    )

    val `pointerFinish` = GboardMethodTarget(
        classType = "Lqmf;",
        name = "t",
        parameterTypes = listOf("J", "I"),
        returnType = "V",
    )

    val `pointerOwner` = GboardMethodTarget(
        classType = "Lqmf;",
        name = "D",
        parameterTypes = listOf("Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;", "F", "F", "J", "I"),
        returnType = "V",
    )

    val `pointerOwnerType` = GboardTypeTarget("Lqck;")

    val `pointerPreReset` = GboardMethodTarget(
        classType = "Lqmf;",
        name = "ad",
        parameterTypes = emptyList(),
        returnType = "V",
    )

    val `pointerReset` = GboardMethodTarget(
        classType = "Lqmf;",
        name = "E",
        parameterTypes = emptyList(),
        returnType = "V",
    )

    val `ramblerSelectorCreate` = GboardMethodTarget(
        classType = "Lcom/google/android/apps/inputmethod/latin/preference/VoiceSettingsFragment;",
        name = "e",
        parameterTypes = listOf("Landroid/os/Bundle;"),
        returnType = "V",
    )

    val `ramblerSelectorDefault` = GboardMethodTarget(
        classType = "Lfiu;",
        name = "if",
        parameterTypes = emptyList(),
        returnType = "V",
    )

    val `ramblerSelectorLayout` = GboardMethodTarget(
        classType = "Lcom/google/android/apps/inputmethod/latin/preference/VoiceSettingsFragment;",
        name = "aD",
        parameterTypes = emptyList(),
        returnType = "I",
    )

    val `ramblerSelectorRead` = GboardMethodTarget(
        classType = "Lndi;",
        name = "a",
        parameterTypes = listOf("Landroid/content/Context;"),
        returnType = "Z",
    )

    val `ramblerSelectorSetup` = GboardMethodTarget(
        classType = "Lcom/google/android/apps/inputmethod/latin/preference/VoiceSettingsFragment;",
        name = "ab",
        parameterTypes = emptyList(),
        returnType = "V",
    )

    val `ramblerSelectorWrite` = GboardMethodTarget(
        classType = "Lcom/google/android/apps/inputmethod/latin/preference/VoiceSettingsFragment;",
        name = "aF",
        parameterTypes = listOf("Z", "Lqzm;", "Lcom/google/android/libraries/inputmethod/preferencewidgets/CustomSelectorWithWidgetPreference;", "Lcom/google/android/libraries/inputmethod/preferencewidgets/CustomSelectorWithWidgetPreference;"),
        returnType = "V",
    )

    val `roundedKeyboardAdmission` = GboardMethodTarget(
        classType = "Lrrh;",
        name = "b",
        parameterTypes = listOf("Landroid/content/Context;"),
        returnType = "Z",
    )

    val `roundedKeyboardRadiiConstructor` = GboardMethodTarget(
        classType = "Lruq;",
        name = "<init>",
        parameterTypes = listOf("F", "F", "F", "F"),
        returnType = "V",
    )

    val `roundedKeyboardRadiiType` = GboardTypeTarget("Lruq;")

    val `roundedKeyboardRadiiValuesField` = GboardFieldTarget(
        classType = "Lruq;",
        name = "a",
        type = "[F",
    )

    val `roundedKeyboardRadiiWrapperFirstParameterField` = GboardFieldTarget(
        classType = "Lrtq;",
        name = "b",
        type = "Ljava/lang/Float;",
    )

    val `roundedKeyboardRadiiWrapperParameterizedConstructor` = GboardMethodTarget(
        classType = "Lrtq;",
        name = "<init>",
        parameterTypes = listOf("Lruq;", "F", "F"),
        returnType = "V",
    )

    val `roundedKeyboardRadiiWrapperRadiiField` = GboardFieldTarget(
        classType = "Lrtq;",
        name = "a",
        type = "Lruq;",
    )

    val `roundedKeyboardRadiiWrapperSecondParameterField` = GboardFieldTarget(
        classType = "Lrtq;",
        name = "c",
        type = "Ljava/lang/Float;",
    )

    val `roundedKeyboardRadiiWrapperSimpleConstructor` = GboardMethodTarget(
        classType = "Lrtq;",
        name = "<init>",
        parameterTypes = listOf("Lruq;"),
        returnType = "V",
    )

    val `roundedKeyboardRadiiWrapperType` = GboardTypeTarget("Lrtq;")

    val `roundedKeyboardStyleResolver` = GboardMethodTarget(
        classType = "Lrrw;",
        name = "b",
        parameterTypes = listOf("Ljava/lang/String;", "Ljava/util/List;"),
        returnType = "Ljava/util/List;",
    )

    val `settingsHomepageMode` = GboardFieldTarget(
        classType = "Ldsu;",
        name = "a",
        type = "I",
    )

    val `settingsHomepageOnCreate` = GboardMethodTarget(
        classType = "Lcom/google/android/apps/inputmethod/latin/preference/SettingsActivity;",
        name = "onCreate",
        parameterTypes = listOf("Landroid/os/Bundle;"),
        returnType = "V",
    )

    val `settingsHomepageSelector` = GboardMethodTarget(
        classType = "Ldsu;",
        name = "a",
        parameterTypes = listOf("Landroid/content/Context;"),
        returnType = "Z",
    )

    val `signatureCheck` = GboardMethodTarget(
        classType = "Lslk;",
        name = "a",
        parameterTypes = listOf("Landroid/content/Context;", "Ljava/lang/String;"),
        returnType = "Z",
    )

    val `softKeyBind` = GboardMethodTarget(
        classType = "Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;",
        name = "s",
        parameterTypes = listOf("Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;", "J"),
        returnType = "Z",
    )

    val `softKeyMetadataType` = GboardTypeTarget("Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;")

    val `softKeyViewType` = GboardTypeTarget("Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;")

    val `splitAccessPointName` = GboardFieldTarget(
        classType = "Lmvh;",
        name = "c",
        type = "Ljava/lang/String;",
    )

    val `splitDeviceEligibility` = GboardMethodTarget(
        classType = "Lpvr;",
        name = "w",
        parameterTypes = emptyList(),
        returnType = "Z",
    )

    val `splitEligibility` = GboardMethodTarget(
        classType = "Lptv;",
        name = "ax",
        parameterTypes = emptyList(),
        returnType = "Z",
    )

    val `splitModeAttach` = GboardMethodTarget(
        classType = "Lptv;",
        name = "F",
        parameterTypes = listOf("Lpss;", "Lpho;", "Lpmq;", "Z"),
        returnType = "V",
    )

    val `splitModeCurrent` = GboardMethodTarget(
        classType = "Lptv;",
        name = "H",
        parameterTypes = emptyList(),
        returnType = "I",
    )

    val `splitModeManual` = GboardMethodTarget(
        classType = "Lptv;",
        name = "X",
        parameterTypes = emptyList(),
        returnType = "V",
    )

    val `splitModeReload` = GboardMethodTarget(
        classType = "Lptv;",
        name = "S",
        parameterTypes = emptyList(),
        returnType = "V",
    )

    val `splitModeRestore` = GboardMethodTarget(
        classType = "Lptv;",
        name = "Q",
        parameterTypes = emptyList(),
        returnType = "V",
    )

    val `splitModeTransition` = GboardMethodTarget(
        classType = "Lptv;",
        name = "ai",
        parameterTypes = listOf("I", "Z", "Z"),
        returnType = "Z",
    )

    val `splitOrder` = GboardMethodTarget(
        classType = "Lmxq;",
        name = "c",
        parameterTypes = emptyList(),
        returnType = "Lwyx;",
    )

    val `splitState` = GboardMethodTarget(
        classType = "Lmvh;",
        name = "b",
        parameterTypes = listOf("I"),
        returnType = "V",
    )

    val `splitWidthEligibility` = GboardMethodTarget(
        classType = "Lpvr;",
        name = "q",
        parameterTypes = listOf("Landroid/content/Context;", "I", "Z"),
        returnType = "Z",
    )

    val `swipeDismissHeaderDispatch` = GboardMethodTarget(
        classType = "Lcom/google/android/libraries/inputmethod/keyboard/impl/KeyboardViewHolder;",
        name = "dispatchTouchEvent",
        parameterTypes = listOf("Landroid/view/MotionEvent;"),
        returnType = "Z",
    )

    val `symbolFooterCorpus` = GboardMethodTarget(
        classType = "Lgzo;",
        name = "a",
        parameterTypes = listOf("Landroid/view/inputmethod/EditorInfo;", "Z"),
        returnType = "Lwyx;",
    )

    // Advanced Voice chain: retargeted to 18.8.1 by shape, because ProposeRetarget can only offer
    // same-name candidates and every class here was renamed. The 18.6.3 descriptor is kept above
    // each entry as the shape that was matched, not as a fallback: 18.6.3's Lsmi; is, for instance,
    // an unrelated class on 18.8.1, and its a()Z is now (Ljava/lang/Object;)Lavvx;.
    //
    // 18.6.3: Lsmz;-><init>(Context, ..., Set)V - 23 parameters, the Set last.
    val `voiceEligibilityConstructor` = GboardMethodTarget(
        classType = "Lsyv;",
        name = "<init>",
        parameterTypes = listOf("Landroid/content/Context;", "Llhc;", "Lvet;", "Labso;", "Lucg;", "Lucg;", "Ltip;", "Lucg;", "Labso;", "Labso;", "Llhc;", "Labso;", "Labso;", "Lvki;", "Ltfc;", "Ltjc;", "Labso;", "Labso;", "Lszj;", "Lsyi;", "Labso;", "Ladci;", "Ljava/util/Set;"),
        returnType = "V",
    )

    // 18.6.3: Lsgm;-><init>(Locale, Leqn;, Lsta;, I, Z, Lsgp;, Lsyp;, Luya;, Executor;)V - the only
    // 18.8.1 constructor that takes a Locale first and an Executor last with I, Z at 3 and 4.
    val `voiceFormatterConstructor` = GboardMethodTarget(
        classType = "Lssm;",
        name = "<init>",
        parameterTypes = listOf("Ljava/util/Locale;", "Letd;", "Ltev;", "I", "Z", "Lssp;", "Ltkn;", "Lvki;", "Ljava/util/concurrent/Executor;"),
        returnType = "V",
    )

    // The model-download class is Lsdx; (18.8.1 Lakzk;); the next parameter is only its second
    // constructor argument (18.5.x: Lsjt;(Context, Lsju;, Lsjo;, Laclu;)). The 18.8.1 class holds the
    // manager at e, not d: it gained a static field, so the fields after b moved down one letter.
    // 18.6.3: Lsdx;-><init>(Context, Lsdy;, Lsdr;, Lacdy;)V
    val `voiceMddConstructor` = GboardMethodTarget(
        classType = "Lspq;",
        name = "<init>",
        parameterTypes = listOf("Landroid/content/Context;", "Lspr;", "Lspl;", "Ladci;"),
        returnType = "V",
    )

    // 18.6.3: Lsdx;->d:Lacdy;
    val `voiceMddManagerField` = GboardFieldTarget(
        classType = "Lakzk;",
        name = "e",
        type = "Lbete;",
    )

    // The single static (manager, int, callback, int) getter in 18.8.1; 18.6.3: Labue;->bJ.
    val `voiceMddRequest` = GboardMethodTarget(
        classType = "Lbffa;",
        name = "e",
        parameterTypes = listOf("Lbete;", "I", "Lbeld;", "I"),
        returnType = "Lavvx;",
    )

    // One of three (downloader, Locale, x) constructors implementing the callback interface; this is
    // the one carrying MddDataProvider's download request and its log strings (18.6.3: Lsdw;).
    val `voiceZhTwCallbackConstructor` = GboardMethodTarget(
        classType = "Lakzj;",
        name = "<init>",
        parameterTypes = listOf("Lakzk;", "Ljava/util/Locale;", "Lbeio;"),
        returnType = "V",
    )

    // 18.6.3: Lsmi;->a()Z, the only ()Z that reads its own static holder, unboxes a Boolean and
    // also consults a config gate. 18.8.1 has exactly one such method.
    val `voiceNativeReadiness` = GboardMethodTarget(
        classType = "Lsye;",
        name = "a",
        parameterTypes = emptyList(),
        returnType = "Z",
    )

    // 18.6.3: Lsmi;->b:Lwbb;
    val `voiceFlagHolderField` = GboardFieldTarget(
        classType = "Lalyi;",
        name = "b",
        type = "Latta;",
    )

    // 18.6.3: Lwbb;->get()Ljava/lang/Object;
    val `voiceFlagGetter` = GboardMethodTarget(
        classType = "Latta;",
        name = "get",
        parameterTypes = emptyList(),
        returnType = "Ljava/lang/Object;",
    )

    // 18.5.x exposed these as Letg;->c:Leta; / Leta;->a / Leta;->H; 18.6.3 renamed
    // the settings holder (Leqn;) and its configuration class (Leqh;), field names unchanged.
    // 18.8.1 kept the field names and only renamed the classes (Liee; / Lidr;), which is what makes
    // the gate resolvable at all: it is the 18th boolean in alphabetical order, not named H anywhere.
    val `voiceConfigField` = GboardFieldTarget(
        classType = "Liee;",
        name = "c",
        type = "Lidr;",
    )

    val `voiceConfigSingleton` = GboardFieldTarget(
        classType = "Lidr;",
        name = "a",
        type = "Lidr;",
    )

    val `voiceConfigGate` = GboardFieldTarget(
        classType = "Lidr;",
        name = "H",
        type = "Z",
    )

    val `webClipboardCreate` = GboardMethodTarget(
        classType = "Lpsx;",
        name = "onCreate",
        parameterTypes = emptyList(),
        returnType = "V",
    )

    val `writingOfficialPreference` = GboardMethodTarget(
        classType = "Lcgm;",
        name = "x",
        parameterTypes = listOf("I", "Z"),
        returnType = "Z",
    )

    val `zhuyinTogglePopupAction` = GboardMethodTarget(
        classType = "Lcom/google/android/libraries/inputmethod/popup/BasicPopupView;",
        name = "b",
        parameterTypes = listOf("Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;", "Landroid/view/View;", "F", "F", "Lcom/google/android/libraries/inputmethod/metadata/ActionDef;", "[I", "Z"),
        returnType = "Lqmg;",
    )

    val `zhuyinTogglePopupTarget` = GboardMethodTarget(
        classType = "Lcom/google/android/libraries/inputmethod/popup/BasicPopupView;",
        name = "b",
        parameterTypes = listOf("Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;", "Landroid/view/View;", "F", "F", "Lcom/google/android/libraries/inputmethod/metadata/ActionDef;", "[I", "Z"),
        returnType = "Lqmg;",
    )

    val `zhuyinTogglePreferenceFactory` = GboardMethodTarget(
        classType = "Lrgy;",
        name = "I",
        parameterTypes = listOf("Landroid/content/Context;"),
        returnType = "Lrgy;",
    )

    val `zhuyinTogglePreferenceWrite` = GboardMethodTarget(
        classType = "Lrgy;",
        name = "f",
        parameterTypes = listOf("Ljava/lang/String;", "Z"),
        returnType = "V",
    )

    val `zhuyinToggleReset` = GboardMethodTarget(
        classType = "Lpsx;",
        name = "at",
        parameterTypes = listOf("Z"),
        returnType = "V",
    )
}

