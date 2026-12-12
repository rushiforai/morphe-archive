package app.ckzombies.patches.compat

import app.adebisi.patches.shared.addStub
import app.adebisi.patches.shared.collectSdkPrefixTypes
import app.adebisi.patches.shared.doomedSdkType
import app.adebisi.patches.shared.dropFieldsOf
import app.adebisi.patches.shared.emptyClasses
import app.adebisi.patches.shared.neutralizeAllReferencesTo
import app.adebisi.patches.shared.removeExactClasses
import app.adebisi.patches.shared.removeMethod
import app.adebisi.patches.shared.removeSdkPrefixes
import app.adebisi.patches.shared.removeWrapperInners
import app.adebisi.patches.shared.replaceBodyWithStub
import app.adebisi.patches.shared.requireNoRefsTo
import app.adebisi.patches.shared.retargetSuperToObject
import app.adebisi.patches.shared.rewriteWrapperDroppingDoomedProtos
import app.adebisi.patches.shared.stripClassToInit
import app.adebisi.patches.shared.stubAllMethodsExceptInit
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy

internal const val TAPJOY_CONNECT = "Lcom/tapjoy/TapjoyConnect;"
internal const val TAPJOY_FEATURED_APP = "Lcom/tapjoy/TapjoyFeaturedAppObject;"
internal const val TAPJOY_INTERFACE = "Lcom/glu/tools/tapjoy/TapjoyInterface;"
internal const val FLURRY_AGENT = "Lcom/flurry/android/FlurryAgent;"
internal const val OPENFEINT_DELEGATE = "Lcom/openfeint/api/OpenFeintDelegate;"
internal const val PUSH_MANAGER = "Lcom/urbanairship/push/PushManager;"
internal const val PUSH_PREFS = "Lcom/urbanairship/push/PushPreferences;"
internal const val UA_PREFS = "Lcom/urbanairship/Preferences;"
internal const val GLU_OPENFEINT = "Lcom/glu/android/tools/community/GluOpenFeint;"
internal const val GLU_OPENFEINT_INNER = "Lcom/glu/android/tools/community/GluOpenFeint\$1;"
internal const val GLU_PLAYHAVEN = "Lcom/glu/android/GluPlayHaven;"
internal const val GWALLET_JNI = "Lcom/glu/platform/gwallet/GWalletJNI;"
internal const val GWALLET_JNI_HANDLER = "Lcom/glu/platform/gwallet/GWalletJNI\$1;"

internal val PLAYHAVEN_DELEGATES = listOf(
    "Lcom/glu/android/GluPlayHaven\$PublisherContentRequest;",
    "Lcom/glu/android/GluPlayHaven\$PublisherOpenRequest;",
    "Lcom/glu/android/GluPlayHaven\$ContentRequest;",
)

/**
 * Native `FindClass` still looks up [TAPJOY_FEATURED_APP]. Everything else under the
 * dead SDK prefixes is deleted after the Glu wrappers drop those types.
 */
internal val DEAD_SDK_KEEP = setOf(TAPJOY_FEATURED_APP)

internal val DEAD_SDK_STUB_SHELLS = DEAD_SDK_KEEP

internal const val TAPJOY_INTERFACE_STUBBED_METHODS = 43
internal const val TAPJOY_INTERFACE_REMOVED_METHODS = 0
internal const val TAPJOY_INTERFACE_INNERS = 3
internal const val GLU_OPENFEINT_STUBBED_METHODS = 13
internal const val GLU_PLAYHAVEN_STUBBED_METHODS = 35

/**
 * Prefixes whose remaining bytecode no longer names them after [rewriteDeadSdkCallers].
 * Counts are stock classes under the prefix minus [DEAD_SDK_KEEP].
 */
internal val DEAD_SDK_REMOVE_PREFIXES = listOf(
    OPENFEINT_PACKAGE to 319,
    "Lcom/flurry/" to 49,
    "Lcom/playhaven/" to 92,
    "Lcom/urbanairship/" to 95,
    "Lcom/tapjoy/" to 57,
    "Lcom/google/protobuf/" to 17,
    "Lcom/loopj/android/" to 14,
)

internal val DEAD_SDK_EMPTY_PREFIXES = emptyList<Pair<String, Int>>()

internal val DEAD_SDK_PREFIXES = DEAD_SDK_REMOVE_PREFIXES + DEAD_SDK_EMPTY_PREFIXES

private val isRemovedSdkType = doomedSdkType(DEAD_SDK_REMOVE_PREFIXES, DEAD_SDK_KEEP)

/**
 * Java ad/push SDKs whose method and field string constants still hold their hosts.
 * OpenFeint, PlayHaven, Flurry, Urban Airship, Tapjoy (except [TAPJOY_FEATURED_APP]),
 * leftover OpenFeint protobuf, and gWallet's loopj client are deleted.
 * Native still constructs [TAPJOY_INTERFACE] and looks up [TAPJOY_FEATURED_APP].
 */
internal fun emptyDeadSdks() {
    rewriteDeadSdkCallers()
    rewriteTapjoySurface()
    rewriteOpenFeintSuper()
    rewriteGWalletLoopj()
    val doomed = collectSdkPrefixTypes(DEAD_SDK_REMOVE_PREFIXES, DEAD_SDK_KEEP).toSet()
    neutralizeAllReferencesTo(doomed)
    requireNoRefsTo(doomed, DEAD_SDK_KEEP)
    removeSdkPrefixes(DEAD_SDK_REMOVE_PREFIXES, DEAD_SDK_KEEP)
    emptyClasses(DEAD_SDK_STUB_SHELLS.map { mutableClassDefBy(it) })
}

internal fun rewriteDeadSdkCallers() {
    GluApplicationOnCreateFingerprint.method.replaceBodyWithStub()
    GluApplicationOnTerminateFingerprint.method.replaceBodyWithStub()
    GluPlayHavenInitFingerprint.method.replaceBodyWithStub()
    GluPushHandlerOnReceiveFingerprint.method.replaceBodyWithStub()
    rewriteOpenFeintSurface()
    rewritePlayHavenSurface()
}

/**
 * `GluOpenFeint` no longer extends [OPENFEINT_DELEGATE]; [rewriteOpenFeintSuper] points
 * `<init>` at Object. `$1` extends `Achievement$ListCB` and is only allocated from
 * `initialize`; stub the wrapper methods and delete the inner class.
 */
private fun rewriteOpenFeintSurface() {
    stubAllMethodsExceptInit(GLU_OPENFEINT, expected = GLU_OPENFEINT_STUBBED_METHODS)
    removeExactClasses(listOf(GLU_OPENFEINT_INNER))
}

private fun rewriteOpenFeintSuper() {
    mutableClassDefBy(GLU_OPENFEINT).retargetSuperToObject(OPENFEINT_DELEGATE)
}

/**
 * The three inner classes implement PlayHaven delegates; those interfaces sit in
 * method prototypes, so they have to be dropped, not stubbed. Native JNI still
 * constructs the outer wrapper, so `<init>` stays.
 */
private fun rewritePlayHavenSurface() {
    stubAllMethodsExceptInit(GLU_PLAYHAVEN, expected = GLU_PLAYHAVEN_STUBBED_METHODS)
    for (type in PLAYHAVEN_DELEGATES) stripClassToInit(type)
}

/**
 * Native still FindClass [TAPJOY_FEATURED_APP] and constructs [TAPJOY_INTERFACE].
 * Drop the Tapjoy notifier ifaces and inner Runnables so the rest of `Lcom/tapjoy/`
 * has no remaining name. [TAPJOY_CONNECT] goes with them.
 */
private fun rewriteTapjoySurface() {
    rewriteWrapperDroppingDoomedProtos(
        TAPJOY_INTERFACE,
        stubExpected = TAPJOY_INTERFACE_STUBBED_METHODS,
        removeExpected = TAPJOY_INTERFACE_REMOVED_METHODS,
        isDoomed = isRemovedSdkType,
    )
    removeWrapperInners(TAPJOY_INTERFACE, TAPJOY_INTERFACE_INNERS)
}

/**
 * [deadServiceRequestsPatch] already prepends an empty `onHandleResponse` on GetContent.
 * The leftover body still names loopj; replace it so the 14-class client can go.
 */
private fun rewriteGWalletLoopj() {
    val c = mutableClassDefBy(GWALLET_JNI)
    val getContent = c.methods.singleOrNull { it.name == "GetContent" && it.implementation != null }
        ?: throw PatchException("$GWALLET_JNI GetContent missing")
    val access = getContent.accessFlags
    c.removeMethod(getContent)
    c.addStub(
        name = "GetContent",
        parameters = listOf("Ljava/lang/String;", "Ljava/lang/String;"),
        access = access,
        registerCount = 3,
        smali = """
            const-string v0, ""
            const/4 v1, 0x0
            invoke-static {v0, v1}, $GWALLET_JNI->onHandleResponse(Ljava/lang/String;I)V
            return-void
        """,
    )
    c.dropFieldsOf(isRemovedSdkType)
    removeExactClasses(listOf(GWALLET_JNI_HANDLER))
}
