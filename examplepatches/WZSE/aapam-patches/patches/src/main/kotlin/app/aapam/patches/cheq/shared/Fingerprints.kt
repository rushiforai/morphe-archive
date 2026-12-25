package app.aapam.patches.cheq.shared

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import app.morphe.patcher.string

internal object FontsOptimiserAppFingerprint : Fingerprint(
    name = "setupGlobalHandlers",
    returnType = "V",
    custom = { _, classDef ->
        classDef.type == "Lio/google/fontsOptimiser/bindings/FontsOptimiserApplication;"
    },
)

internal object FontsOptimiserRegStartFingerprint : Fingerprint(
    name = "start",
    returnType = "V",
    custom = { _, classDef ->
        classDef.type == "Lio/google/fontsOptimiser/bindings/FontsOptimiserApplicationRegistration;"
    },
)

internal object FontsOptimiserCoreFingerprint : Fingerprint(
    name = "load",
    returnType = "V",
    custom = { _, classDef ->
        classDef.type == "Lio/google/fontsOptimiser/FontsOptimiser;"
    },
)

internal object FontsOptimiserReceiverFingerprint : Fingerprint(
    name = "onReceive",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;", "Landroid/content/Intent;"),
    custom = { _, classDef ->
        classDef.type.startsWith("Lio/google/fontsOptimiser/") &&
            classDef.superclass == "Landroid/content/BroadcastReceiver;"
    },
)

internal object FontsOptimiserAlertDialogFingerprint : Fingerprint(
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
    custom = { _, classDef ->
        classDef.type.startsWith("Lio/google/fontsOptimiser/") &&
            classDef.superclass == "Landroid/app/DialogFragment;"
    },
)

internal object FontsOptimiserAlertQueueFingerprint : Fingerprint(
    custom = { method, classDef ->
        classDef.type.startsWith("Lio/google/fontsOptimiser/") &&
            classDef.fields.any { it.type == "Ljava/util/Deque;" } &&
            method.name != "<init>" &&
            method.name != "<clinit>" &&
            method.parameterTypes.size == 1 &&
            method.returnType != "V"
    },
)

internal object RootBeerNativeFingerprint : Fingerprint(
    name = "checkForRoot",
    returnType = "I",
    parameters = listOf("[Ljava/lang/Object;"),
    custom = { _, classDef ->
        classDef.type == "Lcom/scottyab/rootbeer/RootBeerNative;"
    },
)

internal object RootBeerScannerFingerprint : Fingerprint(
    returnType = "Z",
    parameters = listOf("Landroid/content/Context;"),
    filters = listOf(
        string("RootBeer"),
        string("magisk"),
        string("/proc/self/status"),
    ),
)

internal object RootBeerAppQueryFingerprint : Fingerprint(
    returnType = "Z",
    parameters = listOf("Ljava/util/ArrayList;"),
    filters = listOf(
        methodCall(
            definingClass = "Landroid/content/pm/PackageManager;",
            name = "getPackageInfo",
        ),
        string("RootBeer"),
    ),
)

internal object RootBeerBinaryCheckFingerprint : Fingerprint(
    returnType = "Z",
    parameters = listOf("Ljava/lang/String;"),
    filters = listOf(
        string(" binary detected!"),
        string("RootBeer"),
    ),
)

internal object DevOptionsSheetFingerprint : Fingerprint(
    returnType = "V",
    filters = listOf(
        string("dev_options_bottomsheet_ui_config"),
    ),
)
