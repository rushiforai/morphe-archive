package app.template.patches.crexify

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.iface.Method
import app.template.patches.shared.Constants.COMPATIBILITY_CREXIFY_TV
import app.template.patches.shared.patching.removeByAndroidName
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.patch.rawResourcePatch
import java.security.MessageDigest
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import org.w3c.dom.Element
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction30t
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod


private fun field(i: Instruction) = (i as? ReferenceInstruction)?.reference as? FieldReference
private fun method(i: Instruction) = (i as? ReferenceInstruction)?.reference as? MethodReference
private fun str(i: Instruction) = ((i as? ReferenceInstruction)?.reference as? StringReference)?.string
private fun a(i: Instruction) = (i as? OneRegisterInstruction)?.registerA
private fun b(i: Instruction) = (i as? TwoRegisterInstruction)?.registerB
private fun branchTargeted(insns: List<Instruction>, indexes: List<Int>): Boolean {
    val pcs = insns.runningFold(0) { pc, x -> pc + x.codeUnits }
    val destinations = indexes.map { pcs[it] }.toSet()
    return insns.indices.any { i ->
        val branch = insns[i] as? OffsetInstruction
        branch != null && pcs[i] + branch.codeOffset in destinations
    }
}
private object Config : Fingerprint(
    definingClass = "Lq80;", name = "H", returnType = "Lza;",
    parameters = listOf("Landroid/content/Context;", "Lcom/crexify/tv/app/ProApplication;", "Lorg/json/JSONObject;")
)

// Build 12's Hello.app uses the original X.509 signer to derive its AES key. Re-signing
// invalidates both the startup self-test and the response decoder. This port is build-specific;
// its transform and key/IV were checked against the stock x86_64 JNI implementation.
// Keep the class initializer and encode() native: encode() is separately used by the app.
private object HelloInit : Fingerprint(definingClass = "Lcom/crexify/tv/utils/Hello;", name = "<clinit>", returnType = "V", parameters = emptyList())
private object HelloCheck : Fingerprint(definingClass = "Lcom/crexify/tv/utils/Hello;", name = "check", returnType = "V", parameters = listOf("Landroid/content/Context;"))
private object HelloDecode : Fingerprint(definingClass = "Lcom/crexify/tv/utils/Hello;", name = "app", returnType = "[B", parameters = listOf("Landroid/content/Context;", "Ljava/lang/String;"))
private object HelloEncode : Fingerprint(definingClass = "Lcom/crexify/tv/utils/Hello;", name = "encode", returnType = "Ljava/lang/String;", parameters = listOf("Ljava/lang/String;"))

/** Read-only handle on the class all four [HelloInit]/[HelloCheck]/[HelloDecode]/[HelloEncode] share. */
private const val HELLO_TYPE = "Lcom/crexify/tv/utils/Hello;"

private fun MutableMethod.fresh(owner: MutableClass, registers: Int, code: String): MutableMethod {
    val replacement = ImmutableMethod(definingClass, name, parameters, returnType,
        accessFlags and 0x0100.inv(), annotations, hiddenApiRestrictions,
        MutableMethodImplementation(registers)).toMutable()
    replacement.addInstructions(0, code.trimIndent())
    check(owner.methods.remove(this)) { "Missing Hello method." }
    check(owner.methods.add(replacement)) { "Duplicate Hello method." }
    return replacement
}

// Do not use this build-specific decoder if any of the universal APK's native bridges differ.
private val stockBridgeGuard = rawResourcePatch {
    execute {
        val expected = mapOf(
            "arm64-v8a" to "651b961f2dd07b6a6413783708786c9e8e8868e29d4722bda566904feaa571db",
            "armeabi-v7a" to "1b662a7ff3c26e40243f1b5865414f3ddb8f5895ca6bf706f26abf729aaaf45d",
            "x86" to "62420d44b451b281b6ebb4321cde78dc8473977d360eb55fb113645c29163234",
            "x86_64" to "6f1ad695a80cf634150e3f797bde0e8dbcb893004ac14cdc0c18e25023618768",
        )
        val paths = listApkEntries("lib/").filter { it.endsWith("/libnative-lib.so") }.toSet()
        check(paths == expected.keys.map { "lib/$it/libnative-lib.so" }.toSet()) { "Unexpected CrexiFy native architectures." }
        expected.forEach { (abi, digest) ->
            val bytes = get("lib/$abi/libnative-lib.so").readBytes()
            val actual = MessageDigest.getInstance("SHA-256").digest(bytes).joinToString("") { "%02x".format(it.toInt() and 0xff) }
            check(actual == digest) { "Unexpected CrexiFy native bridge for $abi." }
        }
    }
}

private val crexifySigningCompatibility = bytecodePatch {
    compatibleWith(COMPATIBILITY_CREXIFY_TV)
    dependsOn(stockBridgeGuard)
    execute {
        check(packageMetadata.packageName == "com.crexify.tv" && packageMetadata.versionName == "4.5" && packageMetadata.versionCode == "12") { "Unsupported CrexiFy version." }
        // Everything below keys on one obfuscated class, so it is read by name once, without
        // resolving a Fingerprint. `HelloInit.classDef` and friends mark the class mutable while
        // answering - which repackages its dex on every rerun even though the guard then returns -
        // and the five declarations would bind four more classes before the guard could speak.
        val helloClass = classDefByOrNull(HELLO_TYPE)
            ?: throw PatchException("Could not find CrexiFy's native bridge class.")
        fun helloMethod(name: String, ret: String, params: List<String>) : Method =
            helloClass.methods.firstOrNull {
                it.name == name && it.returnType == ret && it.parameterTypes.toList() == params
            } ?: throw PatchException("Could not find Hello.$name in CrexiFy.")
        val clinit = helloMethod("<clinit>", "V", emptyList())
            .implementation?.instructions?.toList() ?: emptyList()
        val roStartup = helloMethod("check", "V", listOf("Landroid/content/Context;"))
        val roDecoder = helloMethod("app", "[B", listOf("Landroid/content/Context;", "Ljava/lang/String;"))
        val roEncoder = helloMethod("encode", "Ljava/lang/String;", listOf("Ljava/lang/String;"))
        // Re-patching an output must no-op, not abort. After this patch has run, <clinit> no longer
        // loads native-lib and the bridge methods are no longer native, so the shape check below
        // would fail on work that is already done.
        val bridgeAlreadyPorted = clinit.none { i -> str(i) == "native-lib" } ||
            listOf(roStartup, roDecoder, roEncoder).any { it.accessFlags and 0x0100 == 0 }
        if (bridgeAlreadyPorted) return@execute
        // Guard passed: only now resolve the Fingerprints, which is what marks the class mutable.
        val owner = HelloInit.classDef
        val startup = HelloCheck.method
        val decoder = HelloDecode.method
        val encoder = HelloEncode.method
        check(clinit.size == 3 && clinit[0].opcode == Opcode.CONST_STRING && str(clinit[0]) == "native-lib" &&
            clinit[1].opcode == Opcode.INVOKE_STATIC && method(clinit[1])?.definingClass == "Ljava/lang/System;" && method(clinit[1])?.name == "loadLibrary" && clinit[2].opcode == Opcode.RETURN_VOID &&
            listOf(roStartup, roDecoder, roEncoder).all { it.accessFlags and 0x0108 == 0x0108 && it.implementation == null }) { "Unexpected CrexiFy native bridge." }
        startup.fresh(owner, 1, "return-void")
        val port = decoder.fresh(owner, 10, """
            if-eqz p0, :empty
            if-eqz p1, :empty
            const/4 v1, 0x0
            invoke-static {p1, v1}, Landroid/util/Base64;->decode(Ljava/lang/String;I)[B
            move-result-object v0
            array-length v2, v0
            const/4 v3, 0x0
            :swap_pairs
            add-int/lit8 v4, v3, 0x1
            if-ge v4, v2, :reverse
            aget-byte v5, v0, v3
            aget-byte v6, v0, v4
            aput-byte v6, v0, v3
            aput-byte v5, v0, v4
            add-int/lit8 v3, v3, 0x2
            goto :swap_pairs
            :reverse
            const/4 v3, 0x0
            add-int/lit8 v4, v2, -0x1
            :reverse_loop
            if-ge v3, v4, :decode_inner
            aget-byte v5, v0, v3
            aget-byte v6, v0, v4
            aput-byte v6, v0, v3
            aput-byte v5, v0, v4
            add-int/lit8 v3, v3, 0x1
            add-int/lit8 v4, v4, -0x1
            goto :reverse_loop
            :decode_inner
            invoke-static {v0, v1}, Landroid/util/Base64;->decode([BI)[B
            move-result-object v0
            const-string v1, "ST1FR1lUTG1Lc2lt"
            const-string v2, "UTF-8"
            invoke-virtual {v1, v2}, Ljava/lang/String;->getBytes(Ljava/lang/String;)[B
            move-result-object v1
            new-instance v3, Ljavax/crypto/spec/SecretKeySpec;
            const-string v4, "AES"
            invoke-direct {v3, v1, v4}, Ljavax/crypto/spec/SecretKeySpec;-><init>([BLjava/lang/String;)V
            const-string v1, "mP7K9x2vfLQ8b1w3"
            invoke-virtual {v1, v2}, Ljava/lang/String;->getBytes(Ljava/lang/String;)[B
            move-result-object v1
            new-instance v4, Ljavax/crypto/spec/IvParameterSpec;
            invoke-direct {v4, v1}, Ljavax/crypto/spec/IvParameterSpec;-><init>([B)V
            const-string v1, "AES/CBC/PKCS5Padding"
            invoke-static {v1}, Ljavax/crypto/Cipher;->getInstance(Ljava/lang/String;)Ljavax/crypto/Cipher;
            move-result-object v1
            const/4 v2, 0x2
            invoke-virtual {v1, v2, v3, v4}, Ljavax/crypto/Cipher;->init(ILjava/security/Key;Ljava/security/spec/AlgorithmParameterSpec;)V
            invoke-virtual {v1, v0}, Ljavax/crypto/Cipher;->doFinal([B)[B
            move-result-object v0
            return-object v0
            :caught
            move-exception v0
            :empty
            const/4 v0, 0x0
            new-array v0, v0, [B
            return-object v0
        """)
        val impl = port.implementation!!
        val handler = impl.instructions.size - 4
        check(impl.instructions[handler].opcode == Opcode.MOVE_EXCEPTION)
        impl.addCatch("Ljava/lang/Exception;", impl.newLabelForIndex(0), impl.newLabelForIndex(handler), impl.newLabelForIndex(handler))
    }
}

// The stock message cards render the server's generic message field in two surfaces.
// Leave the message and URL in configuration untouched, and hide only the existing views.
private val promoMessageViews = resourcePatch {
    compatibleWith(COMPATIBILITY_CREXIFY_TV)
    execute {
        check(packageMetadata.packageName == "com.crexify.tv" && packageMetadata.versionName == "4.5" && packageMetadata.versionCode == "12") { "Unsupported CrexiFy version." }
        val androidNs = "http://schemas.android.com/apk/res/android"
        listOf("res/layout/fragment_event.xml", "res/layout/activity_player.xml").forEach { path ->
            document(path).use { doc ->
                val cards = doc.getElementsByTagName("com.google.android.material.card.MaterialCardView")
                val matches = (0 until cards.length).map { cards.item(it) as Element }.filter { it.getAttributeNS(androidNs, "id") == "@id/message_card" }
                check(matches.size == 1) { "Expected one message card in $path." }
                val card = matches.single()
                // `visibility` is what this patch writes, so a value already there means the work
                // is done: no-op rather than abort when the bundle re-runs over its own output.
                if (card.hasAttributeNS(androidNs, "visibility")) return@use
                check(!card.hasAttributeNS(androidNs, "visibility") && card.getElementsByTagName("TextView").length == 1 &&
                    (card.getElementsByTagName("TextView").item(0) as Element).getAttributeNS(androidNs, "id") == "@id/message_txt") { "Unexpected message card in $path." }
                card.setAttributeNS(androidNs, "android:visibility", "gone")
                if (path.endsWith("fragment_event.xml")) {
                    val lists = doc.getElementsByTagName("androidx.recyclerview.widget.RecyclerView")
                    val eventLists = (0 until lists.length).map { lists.item(it) as Element }.filter { it.getAttributeNS(androidNs, "id") == "@id/event_type_rv" }
                    check(eventLists.size == 1 && eventLists.single().getAttributeNS(androidNs, "nextFocusUp") == "@id/message_card") { "Unexpected event focus path." }
                    // Do not force D-pad focus toward a hidden view; let Android choose the next visible target.
                    eventLists.single().removeAttributeNS(androidNs, "nextFocusUp")
                }
            }
        }
    }
}
/**
 * Whether to strip push notifications. Same key and default as the sibling TV apps.
 *
 * CrexiFy runs a genuine FCM listener at `com.crexify.tv.firebase.PushService`; `c(RemoteMessage)`
 * builds the notification and posts it. Nothing in this patch touched that path, so a patched
 * build still received the same promotions as stock.
 */
internal val removePushNotificationsOption = booleanOption(
    key = "removePushNotifications",
    default = true,
    title = "Remove push notifications",
    description = "Disables FCM push notifications and skips the notification permission prompt.",
)

private object TelegramPrompt : Fingerprint(definingClass = "Lb33;", name = "a", returnType = "V", parameters = listOf("Landroid/content/Context;", "Ljava/lang/String;"))
private object TelegramLayout : Fingerprint(definingClass = "Lb33;", name = "onCreate", returnType = "V", parameters = listOf("Landroid/os/Bundle;"))

/**
 * Matches `com.crexify.tv.firebase.PushService.c(RemoteMessage)V`, the FCM receive handler.
 *
 * Anchored on the payload keys it reads and the post it makes, not on the obfuscated
 * `RemoteMessage` type, which moves with every Firebase upgrade. This patch already pins the
 * exact version it runs against, so the class is named directly.
 */
private object PushServiceType : Fingerprint(
    definingClass = "Lcom/crexify/tv/firebase/PushService;",
    name = "c",
    returnType = "V",
    filters = listOf(
        string("title"),
        string("body"),
        string("imgUrl"),
        methodCall(definingClass = "Landroid/app/NotificationManager;", name = "notify"),
    ),
)

/**
 * Matches `PushService.d()V`, which registers the Firebase token. Must be skipped when the
 * Messaging component is removed from the manifest, or startup crashes.
 */
private object TokenRegistrationType : Fingerprint(
    definingClass = "Lcom/crexify/tv/firebase/PushService;",
    name = "d",
    returnType = "V",
    parameters = emptyList(),
)

/** Matches `SplashActivity.onCreate`, which carries the Android 13+ notification permission request. */
private object SplashOnCreateType : Fingerprint(
    definingClass = "Lcom/crexify/tv/activities/SplashActivity;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
    filters = listOf(
        string("player_called"),
        opcode(Opcode.IF_LT),
        string("android.permission.POST_NOTIFICATIONS", location = MatchAfterImmediately()),
    ),
)

/** Read-only handle on [TelegramPrompt]'s class, for the re-patch guard. */
private const val TELEGRAM_PROMPT_TYPE = "Lb33;"

/**
 * Manifest half of push removal: unregister the listener so no message is delivered.
 *
 * Components, in the order the sibling apps remove them:
 *  - `com.crexify.tv.firebase.PushService`, the app's own FCM override;
 *  - `com.google.firebase.messaging.FirebaseMessagingService`, the base class it extends;
 *  - `com.google.firebase.iid.FirebaseInstanceIdReceiver`, which routes a message to a service;
 *  - the two Messaging component registrars, so Firebase builds no Messaging component at all.
 *
 * `ComponentDiscoveryService` and every other registrar stay: RemoteConfig and Installations are
 * how the app fetches its config, and removing the component loader takes those down too.
 * POST_NOTIFICATIONS and C2DM RECEIVE go with the components - nothing can post, so nothing
 * needs to be allowed to.
 */
internal val crexifyPushRemoval = resourcePatch {
    compatibleWith(COMPATIBILITY_CREXIFY_TV)
    execute {
        check(packageMetadata.packageName == "com.crexify.tv" && packageMetadata.versionName == "4.5" && packageMetadata.versionCode == "12") { "Unsupported CrexiFy version." }
        if (removePushNotificationsOption.value != true) return@execute
        document("AndroidManifest.xml").use { manifest ->
            listOf(
                "uses-permission" to setOf(
                    "android.permission.POST_NOTIFICATIONS",
                    "com.google.android.c2dm.permission.RECEIVE",
                ),
                "service" to setOf(
                    "com.crexify.tv.firebase.PushService",
                    "com.google.firebase.messaging.FirebaseMessagingService",
                ),
                "receiver" to setOf("com.google.firebase.iid.FirebaseInstanceIdReceiver"),
                "meta-data" to setOf(
                    "com.google.firebase.components:com.google.firebase.messaging.FirebaseMessagingRegistrar",
                    "com.google.firebase.components:com.google.firebase.messaging.FirebaseMessagingKtxRegistrar",
                ),
            ).forEach { (tag, names) -> manifest.removeByAndroidName(tag, names) }
        }
    }
}

@Suppress("unused")
val removeCrexifyConfiguredAds = bytecodePatch(
    name = "Remove ads & restrictions",
    description = "Suppresses configured startup/banner ads, push notifications, the Telegram prompt and message ticker.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CREXIFY_TV)
    dependsOn(crexifySigningCompatibility, promoMessageViews, crexifyPushRemoval)

    // Surfaced here so it appears on the patch the user already ticks.
    val removePushNotifications by removePushNotificationsOption

    execute {
        check(packageMetadata.packageName == "com.crexify.tv" && packageMetadata.versionName == "4.5" && packageMetadata.versionCode == "12") { "Unsupported CrexiFy version." }
        // Read the prompt by name: `TelegramPrompt.method` would mark its class mutable before the
        // guard below can answer, repackaging dex on every rerun for nothing.
        val promptInsns = classDefByOrNull(TELEGRAM_PROMPT_TYPE)
            ?.methods
            ?.firstOrNull {
                it.name == "a" && it.returnType == "V" &&
                    it.parameterTypes.toList() == listOf("Landroid/content/Context;", "Ljava/lang/String;")
            }
            ?.implementation?.instructions?.toList()
            ?: throw PatchException("Could not find CrexiFy's Telegram prompt.")
        // This patch replaces the prompt body with `return-void`, so a one-instruction body means the
        // work is already done: no-op rather than abort when the bundle re-runs over its own output.
        if (promptInsns.size == 1 && promptInsns[0].opcode == Opcode.RETURN_VOID) return@execute
        // Guard passed: only now resolve the Fingerprints, which is what marks the classes mutable.
        val prompt = TelegramPrompt.method
        val dialogLayout = TelegramLayout.method.instructions.toList()
        check(prompt.accessFlags and 0x8 == 0x8 && prompt.implementation?.registerCount == 6 && promptInsns.size == 27 &&
            promptInsns[2].opcode == Opcode.CONST_STRING && str(promptInsns[2]) == "tg_dialog" &&
            promptInsns[11].opcode == Opcode.CONST_STRING && str(promptInsns[11]) == "is_tv" &&
            promptInsns[15].opcode == Opcode.NEW_INSTANCE &&
            method(promptInsns[16])?.let { it.definingClass == "Lb33;" && it.name == "<init>" } == true &&
            method(promptInsns[25])?.let { it.definingClass == "Landroid/app/Dialog;" && it.name == "show" && it.returnType == "V" } == true &&
            promptInsns[26].opcode == Opcode.RETURN_VOID && dialogLayout.any { field(it)?.let { f -> f.definingClass == "Lhe2;" && f.name == "dialog_telegram" } == true }) { "Unexpected Telegram prompt; refusing to patch." }
        prompt.fresh(TelegramPrompt.classDef, 2, "return-void")
        val m = Config.method
        val xs = m.instructions.toList()
        check(m.implementation?.registerCount == 8 && xs.size == 174) { "Unexpected CrexiFy configuration parser." }
        fun guard(index: Int, key: String, name: String, valueRegister: Int, apiName: String, argc: Int) {
            val load = xs[index - 3]; val invoke = xs[index - 2]; val result = xs[index - 1]; val store = xs[index]
            val invokeRef = method(invoke); val regs = invoke as? FiveRegisterInstruction; val f = field(store)
            check(load.opcode == Opcode.CONST_STRING && str(load) == key && a(load) == valueRegister &&
                  invoke.opcode == Opcode.INVOKE_VIRTUAL && invokeRef?.definingClass == "Lorg/json/JSONObject;" && invokeRef.name == apiName &&
                  regs?.registerCount == argc && regs.registerC == 7 && regs.registerD == valueRegister &&
                  result.opcode == Opcode.MOVE_RESULT_OBJECT && a(result) == valueRegister &&
                  store.opcode == Opcode.IPUT_OBJECT && a(store) == valueRegister && b(store) == 0 &&
                  f?.definingClass == "Lza;" && f.name == name && f.type == "Ljava/lang/String;") {
                "Unexpected $key parsing sequence; refusing to patch."
            }
        }
        guard(31, "start_ad", "j", 1, "optString", 3)
        guard(66, "banner_ad", "h", 6, "getString", 2)
        check(!branchTargeted(xs, listOf(31, 66))) { "Unexpected branch into ad field write." }
        // Keep the original JSON calls and all fields: only replace the values stored in the two ad fields.
        m.addInstructions(66, "const-string v6, \"no\"")
        m.addInstructions(31, "const-string v1, \"no\"")

        // Push removal, dex half.
        //
        // The manifest half above unregisters the listener. That alone is not enough for two
        // reasons, both of which have to be handled here:
        //
        //  1. `PushService.c(RemoteMessage)V` is the method that builds and posts the
        //     notification. Replacing its body with `return-void` means a message that somehow
        //     still arrives cannot post.
        //  2. `PushService.d()` asks Firebase for the registration token. With the Messaging
        //     component registrar gone from the manifest, that call throws and takes the process
        //     down with it, so it is skipped too. Leaving `d` alone would turn a clean build into
        //     a crash on the first service start.
        //
        // The Android 13+ permission request in SplashActivity.onCreate is skipped in the same
        // guard: the permission is no longer declared, and asking for it would be a prompt whose
        // only possible answer changes nothing.
        if (removePushNotifications == true) {
            val pushClass = PushServiceType.classDef
            PushServiceType.method.fresh(pushClass, 2, "return-void")
            TokenRegistrationType.method.fresh(pushClass, 1, "return-void")
            val splash = SplashOnCreateType.method
            val splashIfLtIdx = SplashOnCreateType.instructionMatches
                .first { splash.instructions[it.index].opcode == Opcode.IF_LT }.index
            splash.replaceInstruction(
                splashIfLtIdx,
                BuilderInstruction30t(
                    Opcode.GOTO_32,
                    (splash.instructions[splashIfLtIdx] as BuilderOffsetInstruction).target,
                ),
            )
        }
    }
}

private val startupPolicy = resourcePatch {
    compatibleWith(COMPATIBILITY_CREXIFY_TV)
    execute {
        check(packageMetadata.packageName == "com.crexify.tv" && packageMetadata.versionName == "4.5" && packageMetadata.versionCode == "12") { "Unsupported CrexiFy version." }
        val androidNs = "http://schemas.android.com/apk/res/android"
        val appNs = "http://schemas.android.com/apk/res-auto"
        document("res/layout/activity_player.xml").use { doc ->
            val nodes = doc.getElementsByTagName("androidx.media3.ui.PlayerView")
            val views = (0 until nodes.length).map { nodes.item(it) as Element }.filter { it.getAttributeNS(androidNs, "id") == "@id/player_view" }
            check(views.size == 1) { "Expected exactly one main player." }
            val view = views.single()
            // `auto_show` is this patch's own output flag, so "already false" is the re-patch
            // marker: a no-op rather than a refusal. Only the layout is a real invariant.
            check(view.getAttributeNS(appNs, "controller_layout_id") == "@layout/player_controller") { "Unexpected main player layout." }
            if (view.getAttributeNS(appNs, "auto_show") != "true") return@use
            view.setAttributeNS(appNs, "app:auto_show", "false")
        }
    }
}
private object Fullscreen : Fingerprint(definingClass = "Lcom/crexify/tv/activities/PlayerActivity;", name = "H", returnType = "V", parameters = emptyList())
private object Hide : Fingerprint(definingClass = "Landroidx/media3/ui/PlayerView;", name = "b", returnType = "V", parameters = emptyList())

/** Read-only handles for the re-patch guard; see the comment in the hide-controls `execute`. */
private const val PLAYER_VIEW_TYPE = "Landroidx/media3/ui/PlayerView;"
private const val PLAYER_ACTIVITY_TYPE = "Lcom/crexify/tv/activities/PlayerActivity;"
private const val TOGGLE_METHOD = "H"

@Suppress("unused")
val crexifyPlaybackControls = bytecodePatch(
    name = "Hide playback controls at stream open",
    description = "Keeps playback controls hidden when a stream opens or the player switches between embedded and fullscreen. The controls remain available.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CREXIFY_TV)
    dependsOn(startupPolicy, crexifySigningCompatibility)
    execute {
        check(packageMetadata.packageName == "com.crexify.tv" && packageMetadata.versionName == "4.5" && packageMetadata.versionCode == "12") { "Unsupported CrexiFy version." }
        // Read both methods by name before resolving anything: `Fingerprint.method` marks the class
        // mutable, so the "already done" guard below would repackage dex on every rerun even when it
        // answers yes. Only raw instructions are read here.
        val h = classDefByOrNull(PLAYER_VIEW_TYPE)
            ?.methods
            ?.firstOrNull { it.name == "b" && it.returnType == "V" && it.parameterTypes.isEmpty() }
            ?.implementation?.instructions?.toList()
            ?: throw PatchException("Could not find PlayerView.b() to hide playback controls.")
        val call = method(h.getOrNull(2) ?: error("Missing native hide."))
        check(h.size == 4 && h[0].opcode == Opcode.IGET_OBJECT && field(h[0])?.type == "Lg62;" &&
              h[1].opcode == Opcode.IF_EQZ && h[2].opcode == Opcode.INVOKE_VIRTUAL &&
              call?.definingClass == "Lg62;" && call.name == "f" && call.returnType == "V" && call.parameterTypes.isEmpty() &&
              h[3].opcode == Opcode.RETURN_VOID) { "Unexpected native controller hide method." }
        val xs = classDefByOrNull(PLAYER_ACTIVITY_TYPE)
            ?.methods
            ?.firstOrNull { it.name == TOGGLE_METHOD && it.returnType == "V" && it.parameterTypes.isEmpty() }
            ?.implementation?.instructions?.toList()
            ?: throw PatchException("Could not find PlayerActivity." + TOGGLE_METHOD + " to patch.")
        // This patch is what puts PlayerView.b() calls in this method and stock has none, so
        // finding one means the work is already done. No-op rather than abort: re-patching an
        // output to add another patch is the normal workflow.
        if (xs.any { x -> method(x)?.let { it.definingClass == "Landroidx/media3/ui/PlayerView;" && it.name == "b" } == true }) return@execute
        // Guard passed: only now is it safe to resolve the Fingerprint, which marks the class mutable.
        val m = Fullscreen.method
        check(m.implementation?.registerCount == 4 && xs.size == 58) { "Unexpected fullscreen toggle." }
        val state = field(xs[0])
        check(xs[0].opcode == Opcode.IGET_BOOLEAN && state?.definingClass == "Lcom/crexify/tv/activities/PlayerActivity;" && state.name == "o0" && state.type == "Z" && a(xs[0]) == 0 && b(xs[0]) == 3 && xs[2].opcode == Opcode.IF_EQZ && a(xs[2]) == 0) { "Unexpected fullscreen branch." }
        val returns = xs.indices.filter { xs[it].opcode == Opcode.RETURN_VOID }
        check(returns == listOf(34, 57) && returns.all { i ->
            val f = field(xs[i - 1]); xs[i-1].opcode == Opcode.IPUT_BOOLEAN && a(xs[i-1]) == 1 && b(xs[i-1]) == 3 && f?.definingClass == "Lcom/crexify/tv/activities/PlayerActivity;" && f.name == "o0" && f.type == "Z"
        }) { "Unexpected fullscreen exits." }
        val pcs = xs.runningFold(0) { pc, x -> pc + x.codeUnits }
        check(pcs[2] + ((xs[2] as? OffsetInstruction)?.codeOffset ?: Int.MIN_VALUE) == pcs[35] && !branchTargeted(xs, returns)) { "Unexpected fullscreen branch targets." }
        val loads = xs.filter { x -> val f=field(x); x.opcode == Opcode.IGET_OBJECT && f?.definingClass == "Lcom/crexify/tv/activities/PlayerActivity;" && f.name == "b0" && f.type == "Landroidx/media3/ui/PlayerView;" && a(x) == 0 && b(x) == 3 }
        val refs = xs.mapNotNull(::method)
        check(loads.size == 2 && refs.count { it.definingClass == "Landroid/app/Activity;" && it.name == "setRequestedOrientation" } == 2 && refs.count { it.definingClass == "Landroidx/media3/ui/PlayerView;" && it.name == "setResizeMode" } == 2 && refs.none { it.definingClass == "Landroidx/media3/ui/PlayerView;" && it.name == "b" }) { "Unexpected fullscreen operations." }
        returns.asReversed().forEach { i -> m.addInstructions(i, """
            iget-object v0, p0, Lcom/crexify/tv/activities/PlayerActivity;->b0:Landroidx/media3/ui/PlayerView;
            invoke-virtual {v0}, Landroidx/media3/ui/PlayerView;->b()V
        """) }
    }
}
