package dev.materialtidal.patches.tidal.performance.cache

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

internal object CacheAppOnCreateFingerprint : Fingerprint(
    definingClass = "Lcom/aspiro/wamp/App;",
    name = "onCreate",
    parameters = emptyList(),
    returnType = "V",
)

internal object MainDatadogOkHttpBuilderFingerprint : Fingerprint(
    parameters = emptyList(),
    returnType = "Ljava/lang/Object;",
    filters = listOf(
        methodCall(definingClass = "Lokhttp3/OkHttpClient\$Builder;", name = "cache"),
        methodCall(definingClass = "Lokhttp3/OkHttpClient\$Builder;", name = "build"),
    ),
    custom = { method, _ ->
        method.implementation?.instructions?.any { insn ->
            insn.opcode == Opcode.NEW_INSTANCE &&
                ((insn as? ReferenceInstruction)?.reference as? TypeReference)?.type ==
                "Lcom/datadog/android/okhttp/DatadogInterceptor\$a;"
        } == true
    },
)

internal object OAuthCachedOkHttpBuilderFingerprint : Fingerprint(
    name = "get",
    parameters = emptyList(),
    returnType = "Ljava/lang/Object;",
    filters = listOf(
        methodCall(definingClass = "Lokhttp3/OkHttpClient;", name = "newBuilder"),
        methodCall(definingClass = "Lokhttp3/OkHttpClient\$Builder;", name = "cache"),
        methodCall(definingClass = "Lokhttp3/OkHttpClient\$Builder;", name = "build"),
    ),
    custom = { method, _ ->
        val insns = method.implementation?.instructions
        insns != null &&
            insns.none { it.opcode == Opcode.CONST_STRING } &&
            insns.none {
                it.opcode == Opcode.INVOKE_VIRTUAL &&
                    ((it as? ReferenceInstruction)?.reference as? MethodReference)?.name == "addInterceptor"
            } &&
            insns.count() <= 24
    },
)

internal object HomepageV2OkHttpBuilderFingerprint : Fingerprint(
    name = "invoke",
    parameters = emptyList(),
    returnType = "Ljava/lang/Object;",
    filters = listOf(
        string("homepageV2"),
        methodCall(definingClass = "Lokhttp3/OkHttpClient\$Builder;", name = "cache"),
        methodCall(definingClass = "Lokhttp3/OkHttpClient\$Builder;", name = "build"),
    ),
)

internal object ProfileV2OkHttpBuilderFingerprint : Fingerprint(
    name = "invoke",
    parameters = emptyList(),
    returnType = "Ljava/lang/Object;",
    filters = listOf(
        string("profileV2"),
        methodCall(definingClass = "Lokhttp3/OkHttpClient\$Builder;", name = "cache"),
        methodCall(definingClass = "Lokhttp3/OkHttpClient\$Builder;", name = "build"),
    ),
)

internal object DynamicPageRepoGetAlbumFingerprint : Fingerprint(
    name = "getAlbumPage",
    parameters = listOf("I", "Ljava/lang/String;"),
    returnType = "Lio/reactivex/Observable;",
    custom = { _, classDef ->
        classDef.fields.any { it.type == "Lcom/aspiro/wamp/dynamicpages/repository/DynamicPageService;" }
    },
)

internal object DynamicPageRepoGetArtistFingerprint : Fingerprint(
    name = "getArtistPage",
    parameters = listOf("I", "Ljava/lang/String;"),
    returnType = "Lio/reactivex/Observable;",
    custom = { _, classDef ->
        classDef.fields.any { it.type == "Lcom/aspiro/wamp/dynamicpages/repository/DynamicPageService;" }
    },
)

internal object DynamicPageRepoGetMixFingerprint : Fingerprint(
    name = "getMixPage",
    parameters = listOf("Ljava/lang/String;", "Ljava/lang/String;"),
    returnType = "Lio/reactivex/Observable;",
    custom = { _, classDef ->
        classDef.fields.any { it.type == "Lcom/aspiro/wamp/dynamicpages/repository/DynamicPageService;" }
    },
)

internal object DynamicPageRepoGetPageFingerprint : Fingerprint(
    name = "getPage",
    parameters = listOf("Ljava/lang/String;", "Ljava/lang/String;"),
    returnType = "Lio/reactivex/Observable;",
    custom = { _, classDef ->
        classDef.fields.any { it.type == "Lcom/aspiro/wamp/dynamicpages/repository/DynamicPageService;" }
    },
)

internal object GetPlaylistItemsFingerprint : Fingerprint(
    definingClass = "Lcom/aspiro/wamp/playlist/usecase/GetPlaylistItems;",
    name = "get",
    parameters = listOf("I", "I"),
    returnType = "Lrx/Observable;",
)

internal object TopPlaylistItemsPagerFingerprint : Fingerprint(
    definingClass = "Lcom/aspiro/wamp/playlist/usecase/TopPlaylistItemsPager;",
    name = "get",
    parameters = listOf("I", "I"),
    returnType = "Lrx/Observable;",
)

internal object Rx1ObservableDoOnNextFingerprint : Fingerprint(
    definingClass = "Lrx/Observable;",
    name = "doOnNext",
    returnType = "Lrx/Observable;",
    custom = { method, _ -> method.parameterTypes.size == 1 },
)

internal object Rx2ObservableDoOnNextFingerprint : Fingerprint(
    definingClass = "Lio/reactivex/Observable;",
    name = "doOnNext",
    returnType = "Lio/reactivex/Observable;",
    custom = { method, _ -> method.parameterTypes.size == 1 },
)

internal object FragmentNavigatorNavigateFingerprint : Fingerprint(
    parameters = listOf("Landroid/os/Bundle;", "Landroid/content/Intent;", "Z"),
    returnType = "V",
    filters = listOf(
        string("key:fragmentClass"),
        string("key:tag"),
        string("Fragment tag missing in arguments"),
        string("Missing class while trying to instantiate Fragment"),
    ),
)

internal object CoilImageLoaderOptionsInitFingerprint : Fingerprint(
    name = "<init>",
    parameters = emptyList(),
    returnType = "V",
    custom = { _, classDef ->
        classDef.fields.count { it.type == "Z" } == 3 &&
            classDef.fields.any { it.type == "Lcoil/decode/ExifOrientationPolicy;" }
    },
)

internal object HomeViewModelOnEventFingerprint : Fingerprint(
    definingClass = "Lcom/tidal/android/feature/home/ui/HomeScreenViewModel;",
    returnType = "Ljava/lang/Object;",
    custom = { method, _ ->
        method.parameterTypes.size == 2 &&
            method.parameterTypes[0].toString().startsWith("Lcom/tidal/android/feature/home/ui/")
    },
)
