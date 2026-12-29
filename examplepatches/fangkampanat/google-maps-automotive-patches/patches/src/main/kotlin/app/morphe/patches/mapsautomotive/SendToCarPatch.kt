package app.morphe.patches.mapsautomotive

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderInstruction
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.builder.BuilderSwitchPayload
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ThreeRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import org.w3c.dom.Document
import org.w3c.dom.Element
import org.w3c.dom.Node
import java.util.logging.Logger

// Send to car, a separate patch on top of the core one. Phone Maps sends a trip through Google's
// notification service (Chime, "GnpSdk" in Maps) as a maps.app.goo.gl link; on the car Maps opens it
// as a route preview. Three things stood in the way with MicroG-RE 7.2.2:
// push actions under Google's names, the GnpSdk identity, and the short link, which Maps expands
// through Firebase Dynamic Links and MicroG-RE answers without data (MicroG-RE #329). The identity and
// the links follow the feature switch at run time (SendToCarLinks); the push routes are fixed.
// Required: a missing anchor, an ambiguity or an unknown layout fails the patch.

private const val SEND_TO_CAR_LINKS_CLASS = "Lapp/morphe/extension/mapsautomotive/patches/SendToCarLinks;"
private const val SEND_TO_CAR_START_CLASS = "Lapp/morphe/extension/mapsautomotive/patches/SendToCarStart;"
private const val SEND_TO_CAR_PUSH_CLASS = "Lapp/morphe/extension/mapsautomotive/patches/SendToCarPush;"
private const val CAR_NAME_CLASS = "Lapp/morphe/extension/mapsautomotive/patches/CarName;"
// Firebase's message service (unobfuscated: the manifest names it), whose intent handler takes each push.
private const val FIREBASE_MESSAGING_SERVICE = "Lcom/google/firebase/messaging/FirebaseMessagingService;"
// Maps' Send to car push handler asks for it before it opens a trip from the background.
private const val START_ACTIVITIES_FROM_BACKGROUND = "android.permission.START_ACTIVITIES_FROM_BACKGROUND"
private const val OBJECT = "Ljava/lang/Object;"
// Maps' name for a car whose make and model it does not know (DiLink reports neither).
private const val FALLBACK_VEHICLE_NAME = "Vehicle 1"
private const val LINK_TARGET_INTERFACE = "Lapp/morphe/extension/mapsautomotive/patches/SendToCarLinks\$Target;"
private const val OPEN_MAPS_LINK = "morpheOpenMapsLink"
private const val CLEAR_SENT_TRIP = "morpheClearSentTrip"
private const val MAPS_NAVIGATING = "morpheNavigating"
// The first line Maps' navigation manager writes into a dump, and the mode it holds while it navigates.
private const val NAVIGATION_MANAGER_DUMP = "NavigationManager:"
private const val GUIDED_NAV = "GUIDED_NAV"
private const val RUNNABLE = "Ljava/lang/Runnable;"
// Maps' two ways to open a route page: Start fills for 10 s and then starts, or it waits for a tap.
private const val START_TIMER_TO_NAVIGATE = 4
private const val START_WAITS = 1
private const val CHIME_PACKAGE = "chimePackage"
private const val EXTENSION_PREFIX = "Lapp/morphe/extension/"
private const val INTENT = "Landroid/content/Intent;"
private const val URI = "Landroid/net/Uri;"
private const val STRING = "Ljava/lang/String;"
private const val PATTERN = "Ljava/util/regex/Pattern;"
private const val GET_PACKAGE_NAME = "Landroid/content/Context;->getPackageName()Ljava/lang/String;"
private const val USER_SERIAL = "Landroid/os/UserManager;->getSerialNumberForUser(Landroid/os/UserHandle;)J"
private const val GSERVICES_KEY_ERROR = "Exception reading GServices key"
private const val GNP_TAG = "GnpSdk"
private const val DYNAMIC_LINK_REGISTRAR = "Lcom/google/firebase/dynamiclinks/internal/FirebaseDynamicLinkRegistrar;"
// Maps' own short-link pattern, as compiled in its URL pattern class.
private const val SHORT_LINK_PATTERN = "^https?://maps\\.app\\.goo\\.gl/.+"
private val sendToCarLogger = Logger.getLogger("app.morphe.patches.mapsautomotive.SendToCarPatch")

// MicroG-RE serves and sends push (GCM/FCM/IID) only under its own names, so Maps' token
// requests, the registration reply and the delivered messages need them too. Without them Chime never
// registers the car.
private const val PUSH_RECEIVE_ACTION = "com.google.android.c2dm.intent.RECEIVE"
private val pushActionRoutes = mapOf(
    "com.google.android.c2dm.intent.REGISTER" to "$C2DM_PACKAGE_NAME.intent.REGISTER",
    "com.google.android.c2dm.intent.REGISTRATION" to "$C2DM_PACKAGE_NAME.intent.REGISTRATION",
    PUSH_RECEIVE_ACTION to "$C2DM_PACKAGE_NAME.intent.RECEIVE",
    "com.google.android.c2dm.intent.UNREGISTER" to "$C2DM_PACKAGE_NAME.intent.UNREGISTER",
    "com.google.android.gcm.intent.SEND" to "$GMS_CORE_VENDOR_GROUP.android.gcm.intent.SEND",
    "com.google.iid.TOKEN_REQUEST" to "$GMS_CORE_VENDOR_GROUP.iid.TOKEN_REQUEST",
)
// The token request (two ways), the registration reply and message intake; UNREGISTER and
// gcm.intent.SEND are routed when present.
private val requiredPushActions = listOf(
    "com.google.android.c2dm.intent.REGISTER",
    "com.google.iid.TOKEN_REQUEST",
    "com.google.android.c2dm.intent.REGISTRATION",
    PUSH_RECEIVE_ACTION,
)

private val pushReceiverPatch = resourcePatch {
    dependsOn(manifestPatch)
    execute {
        document("AndroidManifest.xml").use { document ->
            routePushActions(document.documentElement)
            validatePushReceiver(document)
        }
    }
}

@Suppress("unused")
val sendToCarPatch = bytecodePatch(
    name = "Send to car",
    description = "Lets phone Maps send a trip to the head unit through Morphe MicroG (push routes, the notification " +
        "service identity and maps.app.goo.gl links). A sent trip opens on the display Maps is on, so Maps stays in " +
        "a launcher's map frame, and navigation starts by itself 10 seconds later. Adds a Send to car row in " +
        "Settings: a status check, the car's name in phone Maps (default \"Vehicle 1\") and the switch for that start.",
    default = true,
) {
    compatibleWith(compatibility)
    dependsOn(automotiveMicroGPatch, pushReceiverPatch)

    execute {
        routePushStrings()
        logPushArrivals()
        useOriginalPackageForChime()
        val sentTrips = expandSendToCarLinks()
        logTripPushes(sentTrips.helper)
        keepTripOnMapsDisplay(sentTrips.helper)
        startSentTrips(sentTrips)
        useCarName()
        IncludedFeatures.settingsRows += CAR_NAME_CLASS
        IncludedFeatures.features += "send_to_car"
    }
}

private fun routePushActions(node: Node) {
    if (node is Element && node.tagName == "action") {
        pushActionRoutes[node.getAttribute("android:name")]?.let { node.setAttribute("android:name", it) }
    }
    val children = node.childNodes
    for (index in 0 until children.length) routePushActions(children.item(index))
}

// The push receiver is protected by the (renamed) c2dm SEND permission and must now listen to
// MicroG-RE's RECEIVE action; no Google c2dm name may be left in the manifest.
private fun validatePushReceiver(document: Document) {
    val receivers = document.getElementsByTagName("receiver")
    var routed = 0
    for (index in 0 until receivers.length) {
        val receiver = receivers.item(index) as? Element ?: continue
        if (receiver.getAttribute("android:permission") != "$C2DM_PACKAGE_NAME.permission.SEND") continue
        val actions = receiver.getElementsByTagName("action")
        for (action in 0 until actions.length) {
            if ((actions.item(action) as Element).getAttribute("android:name") == pushActionRoutes[PUSH_RECEIVE_ACTION]) routed++
        }
    }
    if (routed != 1) throw PatchException("Expected one push receiver with MicroG-RE's RECEIVE action, found $routed")

    val stale = mutableListOf<String>()
    fun collect(node: Node) {
        if (node is Element) {
            val attributes = node.attributes
            for (index in 0 until attributes.length) {
                val value = attributes.item(index).nodeValue
                if (value.startsWith("com.google.android.c2dm.") || value in pushActionRoutes) stale += value
            }
        }
        val children = node.childNodes
        for (index in 0 until children.length) collect(children.item(index))
    }
    collect(document.documentElement)
    if (stale.isNotEmpty()) throw PatchException("Push names left unrouted in the manifest: ${stale.joinToString()}")
    sendToCarLogger.info("Push receiver routed to MicroG-RE's RECEIVE action")
}

// The same names in Maps' code. An unrecognized push layout (another mechanism, or none) fails
// instead of leaving Send to car broken.
private fun BytecodePatchContext.routePushStrings() {
    val routes = replaceStringLiterals { pushActionRoutes[it] }
    val missing = requiredPushActions.filter { it !in routes }
    if (missing.isNotEmpty()) throw PatchException("Push actions not found in Maps code: ${missing.joinToString()}")
    sendToCarLogger.info("Routed push actions to MicroG-RE: $routes")
}

// GnpSdk puts Context.getPackageName() into its registration and device-info requests, while MicroG-RE
// signs Maps in as SPOOFED_PACKAGE_NAME; Google rejects the mismatch, as it did for re-signed YouTube
// (morphe-patches #3481). These requests are the ones built next to the device identity GnpSdk sends: one GnpSdk
// class reads the GServices android ID and the user serial, and each builder takes both from it, directly or
// through a ()Long wrapper. The registration request calls such a builder of its own class. Each package read there
// passes through SendToCarLinks.chimePackage, which gives the original AAOS package while Send to car is on;
// GnpSdk's other reads (PackageManager lookups, intents, metrics) stay. A builder that takes only one of the two, or
// that reads no package name, is an unknown layout and fails the patch.
private fun BytecodePatchContext.useOriginalPackageForChime() {
    val mapsClasses = buildList { classDefForEach { if (!it.type.startsWith(EXTENSION_PREFIX)) add(it) } }

    val identityClasses = mapsClasses.filter { classDef ->
        classDef.isTagged(GNP_TAG) && classDef.methods.any { it.hasStringStarting(GSERVICES_KEY_ERROR) } &&
            classDef.methods.any { it.callsAny(setOf(USER_SERIAL)) }
    }
    val identity = identityClasses.singleOrNull()
        ?: throw PatchException("Expected one GnpSdk device identity class, found ${identityClasses.map { it.type }}")

    // One part of the identity: the class's methods that read it, those that call them, and the wrappers elsewhere.
    fun getters(reads: (Method) -> Boolean): Set<String> {
        val longs = identity.methods.filter { it.returnType == "J" }
        val readers = longs.filter(reads).map { it.key() }.toSet()
        val own = readers + longs.filter { it.callsAny(readers) }.map { it.key() }
        return own + mapsClasses.flatMap { classDef ->
            classDef.methods.filter {
                it.returnType == "Ljava/lang/Long;" && it.parameterTypes.isEmpty() && it.callsAny(own)
            }
        }.map { it.key() }
    }
    val androidId = getters { it.hasStringStarting(GSERVICES_KEY_ERROR) }
    val userSerial = getters { it.callsAny(setOf(USER_SERIAL)) }
    val identityGetters = androidId + userSerial

    val direct = mapsClasses.flatMap { classDef ->
        classDef.methods.filter { it.key() !in identityGetters && it.callsAny(identityGetters) }
    }
    direct.forEach {
        if (it.packageReads().isEmpty() || !it.callsAny(androidId) || !it.callsAny(userSerial)) {
            throw PatchException("Unknown use of GnpSdk's device identity: ${it.key()}")
        }
    }
    val directKeys = direct.map { it.key() }.toSet()
    val viaBuilder = mapsClasses.flatMap { classDef ->
        val ownBuilders = directKeys.filter { it.startsWith(classDef.type + "->") }.toSet()
        if (ownBuilders.isEmpty()) return@flatMap emptyList()
        classDef.methods.filter { it.key() !in directKeys && it.packageReads().isNotEmpty() && it.callsAny(ownBuilders) }
    }
    if (direct.isEmpty()) throw PatchException("GnpSdk device-info builders not found")
    if (viaBuilder.isEmpty()) throw PatchException("GnpSdk registration builder not found")

    requireExtensionMethod(SEND_TO_CAR_LINKS_CLASS, CHIME_PACKAGE, listOf(STRING), STRING)
    val builders = direct + viaBuilder
    var reads = 0
    builders.forEach { method ->
        val mutable = mutableMethodOf(method)
        val code = mutable.implementation!!.instructions
        // From the last read, so the earlier indices stay valid.
        mutable.packageReads().sortedDescending().forEach { index ->
            val result = code.getOrNull(index + 1)
            if (result?.opcode != Opcode.MOVE_RESULT_OBJECT) throw PatchException("Unexpected GnpSdk package read in $method")
            val register = result.registerA()
            mutable.addInstructions(
                index + 2,
                """
                    invoke-static/range { v$register .. v$register }, $SEND_TO_CAR_LINKS_CLASS->$CHIME_PACKAGE($STRING)$STRING
                    move-result-object v$register
                """.trimIndent(),
            )
            reads++
        }
    }
    sendToCarLogger.info(
        "GnpSdk identity: $reads package reads in ${builders.size} methods pass through $CHIME_PACKAGE: " +
            builders.joinToString { it.key() },
    )
}

// Firebase's message intake: the service's one (Intent)V method that checks the push RECEIVE action (routed
// above). Its start passes the intent to SendToCarPush.pushReceived, which logs when each push arrived against
// Google's send time (only times, nothing of the content); Maps' handling is unchanged.
private fun BytecodePatchContext.logPushArrivals() {
    requireExtensionMethod(SEND_TO_CAR_PUSH_CLASS, "pushReceived", listOf(INTENT), "V")
    val service = classDefByOrNull(FIREBASE_MESSAGING_SERVICE) ?: throw PatchException("Missing $FIREBASE_MESSAGING_SERVICE")
    val receive = pushActionRoutes.getValue(PUSH_RECEIVE_ACTION)
    // Either name, whichever view of the class this is (the literal was routed just before).
    val intakes = service.methods.filter { method ->
        method.returnType == "V" && method.parameterTypes.map { it.toString() } == listOf(INTENT) &&
            !AccessFlags.STATIC.isSet(method.accessFlags) &&
            method.implementation?.instructions?.any { it.stringLiteral() == receive || it.stringLiteral() == PUSH_RECEIVE_ACTION } == true
    }
    val intake = intakes.singleOrNull()
        ?: throw PatchException("Expected one push intake with $receive in $FIREBASE_MESSAGING_SERVICE, found ${intakes.map { it.key() }}")
    val mutable = mutableMethodOf(intake)
    if (mutable.implementation!!.instructions.first().location.labels.isNotEmpty()) {
        throw PatchException("The start of the push intake $intake is a branch target")
    }
    mutable.addInstructions(0, "invoke-static/range { p1 .. p1 }, $SEND_TO_CAR_PUSH_CLASS->pushReceived($INTENT)V")
    sendToCarLogger.info("Push arrivals: ${intake.key()} passes each intent to SendToCarPush.pushReceived")
}

// Maps' Send to car push handler: the one method outside the extension that both builds the trip's intent with
// the sent-trip helper (a helper call returning an Intent) and asks for START_ACTIVITIES_FROM_BACKGROUND, a
// (?, ?, Object)V payload callback. Its start asks SendToCarPush.tripPushReceived, and returns at once while Send to
// car is switched off (a push can still come then, from the registration made while it was on). It then calls one private
// (?, Z)V method of its class twice, with true before opening the trip at once and with false before posting
// only the notification; each call passes that boolean to SendToCarPush.tripShown first. A duplicate of the route
// on screen returns before either. Returns nothing; a missing or ambiguous anchor fails the patch.
private fun BytecodePatchContext.logTripPushes(helper: String) {
    requireExtensionMethod(SEND_TO_CAR_PUSH_CLASS, "tripPushReceived", emptyList(), "Z")
    requireExtensionMethod(SEND_TO_CAR_PUSH_CLASS, "tripShown", listOf("Z"), "V")
    val sites = mutableListOf<Method>()
    classDefForEach { classDef ->
        if (classDef.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
        classDef.methods.forEach { method ->
            val code = method.implementation?.instructions ?: return@forEach
            if (code.any { it.stringLiteral() == START_ACTIVITIES_FROM_BACKGROUND } && code.any { instruction ->
                    instruction.opcode == Opcode.INVOKE_VIRTUAL && ((instruction as ReferenceInstruction).reference as MethodReference)
                        .let { it.definingClass == helper && it.returnType == INTENT }
                }
            ) sites += method
        }
    }
    val handler = sites.singleOrNull()
        ?: throw PatchException("Expected one Send to car push handler (helper $helper), found ${sites.map { it.key() }}")
    if (handler.returnType != "V" || handler.parameterTypes.size != 3 || handler.parameterTypes.last().toString() != OBJECT ||
        AccessFlags.STATIC.isSet(handler.accessFlags)
    ) throw PatchException("Unexpected Send to car push handler ${handler.key()}")

    val mutable = mutableMethodOf(handler)
    val code = mutable.implementation!!.instructions
    val shows = code.indices.filter { index ->
        val instruction = code[index]
        instruction.opcode == Opcode.INVOKE_DIRECT && ((instruction as ReferenceInstruction).reference as MethodReference).let {
            it.definingClass == handler.definingClass && it.name != "<init>" && it.returnType == "V" &&
                it.parameterTypes.size == 2 && it.parameterTypes[1].toString() == "Z"
        }
    }
    val shown = shows.map { memberKey(code[it]) }.toSet()
    if (shows.size != 2 || shown.size != 1) {
        throw PatchException("Expected two calls of one (?, Z)V method in ${handler.key()}, found ${shows.size} of $shown")
    }
    if (code[0].location.labels.isNotEmpty()) throw PatchException("The start of ${handler.key()} is a branch target")
    val flags = shows.map { index ->
        // Inserted code before a branch target would be skipped by that branch.
        if (code[index].location.labels.isNotEmpty()) throw PatchException("The show call at $index in ${handler.key()} is a branch target")
        val call = code[index] as? FiveRegisterInstruction
            ?: throw PatchException("Unexpected show call at $index in ${handler.key()}")
        if (call.registerCount != 3) throw PatchException("Unexpected show call at $index in ${handler.key()}")
        index to call.registerE
    }
    // From the last, so the earlier indices stay valid.
    flags.sortedByDescending { it.first }.forEach { (index, flag) ->
        mutable.addInstructions(index, "invoke-static/range { v$flag .. v$flag }, $SEND_TO_CAR_PUSH_CLASS->tripShown(Z)V")
    }
    // v0 is one of the handler's own registers, and nothing is in it yet.
    if (mutable.implementation!!.registerCount <= handler.parameterTypes.size + 1) throw PatchException("No free register in ${handler.key()}")
    mutable.addInstructionsWithLabels(
        0,
        """
            invoke-static { }, $SEND_TO_CAR_PUSH_CLASS->tripPushReceived()Z
            move-result v0
            if-nez v0, :maps
            return-void
        """,
        ExternalLabel("maps", mutable.implementation!!.instructions[0]),
    )
    sendToCarLogger.info(
        "Send to car pushes: ${handler.key()} passes SendToCarPush.tripPushReceived, and tripShown before " +
            "${shown.single()} at ${flags.joinToString { "${it.first} (v${it.second})" }}",
    )
}

// Maps' legacy intent processor hands a maps.app.goo.gl link to FirebaseDynamicLinks.getDynamicLink(Intent)
// and continues, in the success listener, with its own Maps-URL handler (processor, Intent, Uri, URL).
// Before that call the processor asks SendToCarLinks, which follows the link's redirect itself and then
// calls the same handler through a bridge the processor gets here; Dynamic Links is then skipped. Any
// other link, or a "no" from the extension, takes Maps' Dynamic Links path as before.
private fun BytecodePatchContext.expandSendToCarLinks(): SentTrips {
    requireSendToCarExtension()
    val getter = dynamicLinkGetter()
    val pattern = shortLinkPatternField()

    val sites = mutableListOf<Pair<Method, Int>>()
    classDefForEach { classDef ->
        if (classDef.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
        classDef.methods.forEach { method ->
            method.implementation?.instructions?.forEachIndexed { index, instruction ->
                if (memberKey(instruction) == getter.key()) sites += method to index
            }
        }
    }
    val (site, call) = sites.singleOrNull()
        ?: throw PatchException("Expected one getDynamicLink call, found ${sites.joinToString { "${it.first}@${it.second}" }}")
    if (site.returnType != "Z" || site.parameterTypes.map { it.toString() } != listOf(INTENT, URI)) {
        throw PatchException("getDynamicLink is called from an unexpected method: $site")
    }
    val processor = site.definingClass

    val mutable = mutableMethodOf(site)
    val code = mutable.implementation!!.instructions
    val block = dynamicLinkBlock(code, call, getter, pattern, processor)
        ?: throw PatchException("Unexpected Dynamic Links block in $site at $call")
    val (open, url) = mapsUrlContinuation(block.listener, processor)
    if (site.implementation!!.instructions.none { memberKey(it) == open.key() }) {
        throw PatchException("$site does not call the Maps URL handler $open itself")
    }
    // On the extension's path the block's registers carry other values to the merge point.
    if (!mutable.deadFrom(call + 8, setOf(block.task, block.listenerRegister, block.failureRegister))) {
        throw PatchException("Registers of the Dynamic Links block are still used after it in $site")
    }

    val (tripHelper, clearTrip) = sentTripClear(processor, site)

    addOpenMapsLinkBridge(processor, url, open)
    addClearSentTripBridge(processor, tripHelper, clearTrip)
    mutable.addInstructionsWithLabels(
        call,
        """
            invoke-static { v${block.processor}, v${block.intent}, v${block.referrer} }, $SEND_TO_CAR_LINKS_CLASS->expand(Ljava/lang/Object;$INTENT$URI)Z
            move-result v${block.listenerRegister}
            if-eqz v${block.listenerRegister}, :morphe_dynamic_link
            const/4 v${block.listenerRegister}, 0x0
            goto/16 :morphe_short_link_expanded
        """.trimIndent(),
        ExternalLabel("morphe_dynamic_link", code[call]),
        ExternalLabel("morphe_short_link_expanded", code[call + 8]),
    )
    sendToCarLogger.info(
        "Send to car links: $site at $call (getDynamicLink $getter, pattern $pattern), " +
            "listener ${block.listener}, continuation $url + $open, sent-trip clear $tripHelper + $clearTrip",
    )
    return SentTrips(processor, open, tripHelper.type)
}

/** Maps' intent processor, its Maps-URL handler, and the type of its sent-trip helper. */
private class SentTrips(val processor: String, val open: MethodReference, val helper: String)

// A sent place or route opens with Start waiting for a tap; Home and Work open the same page object with Maps' own
// timer on Start. SendToCarStart gives a newly sent trip's page that timer while the owner has it switched on:
// - The Maps-URL handler asks the server with a callback that holds the intent. In the callback's run() one interface
//   call (Intent, answer) returns the page object, a Runnable for the main thread: opening gets it with the processor
//   and the intent.
// - The page object's run() reads its boolean for the timer, which picks mode 4 or 1 of the page call: timer gives the
//   value it goes on with.
// Both calls only read, and Maps' own value stays unless the extension answers otherwise.
private fun BytecodePatchContext.startSentTrips(trips: SentTrips) {
    requireExtensionMethod(SEND_TO_CAR_START_CLASS, "opening", listOf(OBJECT, INTENT, OBJECT), "V")
    requireExtensionMethod(SEND_TO_CAR_START_CLASS, "timer", listOf(OBJECT, "Z"), "Z")
    val processorClass = classDefByOrNull(trips.processor) ?: throw PatchException("Missing intent processor ${trips.processor}")
    val asks = processorClass.methods.single { it.key() == trips.open.key() }.implementation!!.instructions.toList()
    // The callback's intent is the handler's own: it makes and fetches no other.
    if (asks.any { instruction ->
            when (val reference = (instruction as? ReferenceInstruction)?.reference) {
                is TypeReference -> instruction.opcode == Opcode.NEW_INSTANCE && reference.type == INTENT
                is MethodReference -> reference.returnType == INTENT
                is FieldReference -> reference.type == INTENT
                else -> false
            }
        }
    ) throw PatchException("${trips.open.key()} uses another intent than its own")
    val callbacks = asks.filter { it.opcode == Opcode.NEW_INSTANCE }
        .mapNotNull { classDefByOrNull(((it as ReferenceInstruction).reference as TypeReference).type) }
        .filter { made ->
            RUNNABLE in made.interfaces && made.methods.any { init ->
                init.name == "<init>" && init.parameterTypes.map { it.toString() }.containsAll(listOf(trips.processor, INTENT))
            }
        }
    val callback = callbacks.singleOrNull()
        ?: throw PatchException("Expected one answer callback in ${trips.open.key()}, found ${callbacks.map { it.type }}")
    val opening = notePage(callback, trips.processor)
    val timer = askForTimer(trips.processor, processorClass)
    val navigating = addNavigatingBridge(trips.processor)
    sendToCarLogger.info("Sent trips: $opening passes SendToCarStart.opening, $timer SendToCarStart.timer; navigating: $navigating")
}

private fun ClassDef.runMethod(): Method =
    methods.singleOrNull { it.name == "run" && it.parameterTypes.isEmpty() && it.returnType == "V" && it.implementation != null }
        ?: throw PatchException("$type has no run()")

// The callback's run(): the one interface call (Intent, answer)Runnable, whose intent and the processor come unchanged
// from the callback's fields.
private fun BytecodePatchContext.notePage(callback: ClassDef, processor: String): String {
    val run = callback.runMethod()
    val mutable = mutableMethodOf(run)
    val code = mutable.implementation!!.instructions
    val calls = code.indices.filter { index ->
        code[index].opcode == Opcode.INVOKE_INTERFACE && ((code[index] as ReferenceInstruction).reference as MethodReference).let {
            it.returnType == RUNNABLE && it.parameterTypes.size == 2 && it.parameterTypes[0].toString() == INTENT
        }
    }
    val call = calls.singleOrNull() ?: throw PatchException("Expected one page call in ${run.key()}, found ${calls.size}")
    val result = code.getOrNull(call + 1)
    // The try range around the call ends after its result: a label there, but no way in from elsewhere.
    if (result?.opcode != Opcode.MOVE_RESULT_OBJECT || code[call + 1].location.labels.isNotEmpty() || code.jumpTo(call + 2)) {
        throw PatchException("Unexpected page call at $call in ${run.key()}")
    }
    val page = result.registerA()
    val intent = (code[call] as FiveRegisterInstruction).registerD
    // Written once before the call, from the callback's own field of that type.
    fun heldField(type: String): Int {
        val reads = (0 until call).filter { index ->
            code[index].opcode == Opcode.IGET_OBJECT && ((code[index] as ReferenceInstruction).reference as FieldReference).let {
                it.definingClass == callback.type && it.type == type
            }
        }
        val register = reads.singleOrNull()?.let { code[it].registerA() }
            ?: throw PatchException("Expected one $type read before the page call in ${run.key()}, found ${reads.size}")
        val writes = (0 until call).filter { code[it].writesRegister(register) }
        if (writes != reads) throw PatchException("v$register holds more than the $type before the page call in ${run.key()}")
        return register
    }
    if (heldField(INTENT) != intent) throw PatchException("The page call at $call in ${run.key()} does not take the callback's intent")
    val owner = heldField(processor)
    // invoke-static takes registers v0-v15; the page's register must not have replaced one of the two.
    if (listOf(owner, intent, page).any { it > 15 } || setOf(owner, intent, page).size != 3) {
        throw PatchException("Unexpected registers at the page call in ${run.key()}: v$owner, v$intent, v$page")
    }
    mutable.addInstructions(
        call + 2,
        "invoke-static { v$owner, v$intent, v$page }, $SEND_TO_CAR_START_CLASS->opening($OBJECT$INTENT$OBJECT)V",
    )
    return "${run.key()} at $call (v$page)"
}

// The page object: the one Runnable built with the processor and two booleans. Its run() ends in one call (route, mode, ?, ?)
// on one of the processor's own objects; "flag ? 4 : 1" makes the mode, and the flag is one of its boolean fields.
private fun BytecodePatchContext.askForTimer(processor: String, processorClass: ClassDef): String {
    val pages = mutableListOf<ClassDef>()
    classDefForEach { classDef ->
        if (RUNNABLE in classDef.interfaces && classDef.methods.any { init ->
                val parameters = init.parameterTypes.map { it.toString() }
                init.name == "<init>" && parameters.firstOrNull() == processor && parameters.count { it == "Z" } == 2
            }
        ) pages += classDef
    }
    val page = pages.singleOrNull() ?: throw PatchException("Expected one route page object of $processor, found ${pages.map { it.type }}")
    val run = page.runMethod()
    val mutable = mutableMethodOf(run)
    val code = mutable.implementation!!.instructions
    fun unexpected(what: String): Nothing = throw PatchException("Unexpected $what in ${run.key()}")

    val owned = processorClass.fields.map { it.type }.toSet()
    val call = code.indices.filter { index ->
        code[index].opcode == Opcode.INVOKE_VIRTUAL && ((code[index] as ReferenceInstruction).reference as MethodReference).let {
            it.definingClass in owned && it.parameterTypes.size == 4 && it.parameterTypes[1].toString() == "I"
        }
    }.singleOrNull() ?: unexpected("page calls")
    val mode = (code[call] as FiveRegisterInstruction).registerE
    fun literal(value: Int) = (0 until call).filter {
        code[it].opcode == Opcode.CONST_4 && code[it].registerA() == mode && (code[it] as NarrowLiteralInstruction).narrowLiteral == value
    }.singleOrNull() ?: unexpected("page modes")
    val timer = literal(START_TIMER_TO_NAVIGATE)
    val waits = literal(START_WAITS)
    val branch = code.getOrNull(timer - 1)
    if (branch?.opcode != Opcode.IF_EQZ || (branch as BuilderOffsetInstruction).target.location.index != waits ||
        waits != timer + 2 || code[timer + 1].opcode != Opcode.GOTO ||
        (code[timer + 1] as BuilderOffsetInstruction).target.location.index != waits + 1 ||
        (waits + 1 until call).any { code[it].writesRegister(mode) }
    ) unexpected("choice between the page modes")

    val flag = branch.registerA()
    val self = mutable.implementation!!.registerCount - 1
    val read = (0 until timer - 1).filter { code[it].writesRegister(flag) }.singleOrNull() ?: unexpected("writes of the timer flag")
    val field = (code[read] as? ReferenceInstruction)?.reference as? FieldReference
    if (code[read].opcode != Opcode.IGET_BOOLEAN || field?.definingClass != page.type ||
        (code[read] as TwoRegisterInstruction).registerB != self || (0 until read).any { code[it].writesRegister(self) }
    ) unexpected("read of the timer flag")
    if (code[read + 1].location.labels.isNotEmpty()) unexpected("branch to the timer flag")
    if (flag > 15 || self > 15) unexpected("registers (v$flag, v$self)")
    mutable.addInstructions(
        read + 1,
        """
            invoke-static { v$self, v$flag }, $SEND_TO_CAR_START_CLASS->timer(${OBJECT}Z)Z
            move-result v$flag
        """.trimIndent(),
    )
    return "${run.key()} (${field.key()} at $read)"
}

// SendToCarLinks.Target on the processor: morpheNavigating() gives its navigation manager's own answer. The manager is the
// one class with that dump line; its interface has one no-argument boolean method, which compares the manager's mode
// with GUIDED_NAV; the processor holds one field of that interface.
private fun BytecodePatchContext.addNavigatingBridge(processor: String): String {
    val managers = mutableListOf<ClassDef>()
    classDefForEach { classDef ->
        if (classDef.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
        if (classDef.methods.any { method -> method.implementation?.instructions?.any { it.stringLiteral() == NAVIGATION_MANAGER_DUMP } == true }) {
            managers += classDef
        }
    }
    val manager = managers.singleOrNull() ?: throw PatchException("Expected one navigation manager, found ${managers.map { it.type }}")
    val answers = manager.interfaces.mapNotNull { classDefByOrNull(it) }.flatMap { declared ->
        declared.methods.filter { it.parameterTypes.isEmpty() && it.returnType == "Z" }
    }
    val answer = answers.singleOrNull()
        ?: throw PatchException("Expected one navigating check of ${manager.type}, found ${answers.map { it.key() }}")
    // "mode == GUIDED_NAV": true kept at the branch, false after it.
    val check = manager.methods.single { it.name == answer.name && it.parameterTypes.isEmpty() && it.returnType == "Z" }
        .implementation?.instructions?.toList().orEmpty()
    val guided = check.indices.filter { index ->
        check[index].opcode == Opcode.SGET_OBJECT &&
            enumName((check[index] as ReferenceInstruction).reference as FieldReference) == GUIDED_NAV
    }.singleOrNull() ?: throw PatchException("${answer.key()} does not compare with $GUIDED_NAV")
    val equal = check.getOrNull(guided + 1)
    val falseAfter = check.getOrNull(guided + 2)
    if (equal?.opcode != Opcode.IF_EQ || equal.listedRegisters().none { it == check[guided].registerA() } ||
        falseAfter?.opcode != Opcode.CONST_4 || (falseAfter as NarrowLiteralInstruction).narrowLiteral != 0 ||
        check.getOrNull(guided + 3)?.opcode != Opcode.RETURN || check.lastIndex != guided + 3 ||
        check[guided + 3].registerA() != falseAfter.registerA() ||
        // The branch skips only the const/4.
        (equal as OffsetInstruction).codeOffset != equal.codeUnits + falseAfter.codeUnits ||
        check.take(guided).lastOrNull { it.writesRegister(falseAfter.registerA()) }.let {
            it?.opcode != Opcode.CONST_4 || (it as NarrowLiteralInstruction).narrowLiteral != 1
        }
    ) throw PatchException("Unexpected navigating check ${answer.key()} in ${manager.type}")

    val processorClass = mutableClassDefBy(processor)
    val holders = processorClass.fields.filter { it.type == answer.definingClass }
    val holder = holders.singleOrNull()
        ?: throw PatchException("Expected one ${answer.definingClass} in $processor, found ${holders.map { it.name }}")
    if (LINK_TARGET_INTERFACE !in processorClass.interfaces) throw PatchException("$processor is not a SendToCarLinks.Target yet")
    if (processorClass.methods.any { it.name == MAPS_NAVIGATING }) throw PatchException("$processor already has $MAPS_NAVIGATING")
    processorClass.methods.add(
        ImmutableMethod(
            processor,
            MAPS_NAVIGATING,
            emptyList(),
            "Z",
            AccessFlags.PUBLIC.value or AccessFlags.FINAL.value,
            null,
            null,
            MutableMethodImplementation(2),
        ).toMutable().apply {
            addInstructions(
                0,
                """
                    iget-object v0, p0, ${holder.key()}
                    invoke-interface { v0 }, ${answer.key()}
                    move-result v0
                    return v0
                """.trimIndent(),
            )
        },
    )
    return "${holder.key()} + ${answer.key()}"
}

/** The name an enum constant's field was made with, null when it is not one. */
private fun BytecodePatchContext.enumName(field: FieldReference): String? {
    val code = classDefByOrNull(field.definingClass)?.methods?.firstOrNull { it.name == "<clinit>" }?.implementation?.instructions?.toList()
        ?: return null
    val store = code.indexOfFirst { it.opcode == Opcode.SPUT_OBJECT && memberKey(it) == field.key() }
    return if (store < 0) null else code.take(store).mapNotNull { it.stringLiteral() }.lastOrNull()
}

// Phone Maps names this car (its vehicle chip and the Send to car list) with the name Maps puts into its
// vehicle-info upload to the account: built from the car's make and model, else "Vehicle 1". The one
// write of that name into the upload's proto passes through CarName.vehicleName, which gives the name
// chosen in the Settings row. The method is the only one with that literal; before it, it reads the
// make and model (two no-argument String calls on one interface) and the proto's default instance;
// after it, it writes one String field of that proto.
private fun BytecodePatchContext.useCarName() {
    requireExtensionMethod(CAR_NAME_CLASS, "vehicleName", listOf(STRING), STRING)
    val sites = mutableListOf<Method>()
    classDefForEach { classDef ->
        if (classDef.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
        classDef.methods.forEach { method ->
            if (method.implementation?.instructions?.any { it.stringLiteral() == FALLBACK_VEHICLE_NAME } == true) sites += method
        }
    }
    val site = sites.singleOrNull()
        ?: throw PatchException("Expected one method with \"$FALLBACK_VEHICLE_NAME\", found ${sites.joinToString()}")

    val mutable = mutableMethodOf(site)
    val code = mutable.implementation!!.instructions
    val literals = code.indices.filter { code[it].stringLiteral() == FALLBACK_VEHICLE_NAME }
    val literal = literals.singleOrNull()
        ?: throw PatchException("Expected one \"$FALLBACK_VEHICLE_NAME\" in $site, found ${literals.size}")

    val vehicleReads = code.take(literal).filter { it.opcode == Opcode.INVOKE_INTERFACE }
        .mapNotNull { (it as ReferenceInstruction).reference as? MethodReference }
        .filter { it.parameterTypes.isEmpty() && it.returnType == STRING }
    if (vehicleReads.size != 2 || vehicleReads[0].definingClass != vehicleReads[1].definingClass ||
        vehicleReads[0].name == vehicleReads[1].name
    ) throw PatchException("Expected the make and model reads before \"$FALLBACK_VEHICLE_NAME\" in $site, found ${vehicleReads.map { it.key() }}")

    // The proto's default instance, read and asked for its builder right away (no-argument call on it).
    val protos = (0 until literal).filter { index ->
        val read = code[index]
        val field = (read as? ReferenceInstruction)?.reference as? FieldReference
        val next = code.getOrNull(index + 1) as? FiveRegisterInstruction
        read.opcode == Opcode.SGET_OBJECT && field != null && field.type == field.definingClass &&
            next?.opcode == Opcode.INVOKE_VIRTUAL && next.registerCount == 1 && next.registerC == read.registerA()
    }.map { ((code[it] as ReferenceInstruction).reference as FieldReference).type }.toSet()
    val writes = code.indices.filter { index ->
        index > literal && code[index].opcode == Opcode.IPUT_OBJECT &&
            ((code[index] as ReferenceInstruction).reference as FieldReference).let { it.type == STRING && it.definingClass in protos }
    }
    val write = writes.singleOrNull()
        ?: throw PatchException("Expected one vehicle name write after \"$FALLBACK_VEHICLE_NAME\" in $site, found ${writes.size}")
    // Inserted code before a branch target would be skipped by that branch.
    if (code[write].location.labels.isNotEmpty()) throw PatchException("The vehicle name write in $site is a branch target")
    val field = (code[write] as ReferenceInstruction).reference as FieldReference
    val register = (code[write] as TwoRegisterInstruction).registerA
    // The write stores the name: the register the literal was loaded into, unchanged on every path from
    // the literal to the write.
    if (code[literal].registerA() != register) {
        throw PatchException("The vehicle name write in $site stores v$register, not the name's v${code[literal].registerA()}")
    }
    if (!mutable.reachesUnchanged(literal + 1, write, register)) {
        throw PatchException("\"$FALLBACK_VEHICLE_NAME\" in v$register does not reach the vehicle name write $write unchanged in $site")
    }

    mutable.addInstructions(
        write,
        """
            invoke-static/range { v$register .. v$register }, $CAR_NAME_CLASS->vehicleName($STRING)$STRING
            move-result-object v$register
        """.trimIndent(),
    )
    sendToCarLogger.info(
        "Car name: $site writes ${field.key()} from v$register at $write through CarName.vehicleName " +
            "(\"$FALLBACK_VEHICLE_NAME\" at $literal, make/model ${vehicleReads.joinToString { it.key() }})",
    )
}

// Maps keeps a sent trip and shows it again at each start until the route preview opened for it is
// destroyed. It watches for that only when it parses the intent itself, never for a link (its own
// Dynamic Links callback included), so on a car where every start is a cold start the trip came back
// each time. The processor's lifecycle observer clears it with one no-argument call on the processor's
// send-to-car helper and then unregisters itself; the bridge makes the same call once a link is open.
private fun BytecodePatchContext.sentTripClear(processor: String, site: Method): Pair<FieldReference, MethodReference> {
    val processorClass = classDefByOrNull(processor) ?: throw PatchException("Missing intent processor $processor")
    val observers = processorClass.methods.filter { it.name == "<init>" }.flatMap { init ->
        val code = init.implementation?.instructions?.toList().orEmpty()
        code.indices.mapNotNull { index ->
            if (code[index].opcode != Opcode.NEW_INSTANCE) return@mapNotNull null
            val type = ((code[index] as ReferenceInstruction).reference as TypeReference).type
            val constructor = code.getOrNull(index + 1)?.takeIf { it.opcode == Opcode.INVOKE_DIRECT }
                ?.let { (it as ReferenceInstruction).reference as MethodReference }
            type.takeIf {
                constructor?.definingClass == type && constructor.name == "<init>" &&
                    constructor.parameterTypes.map { parameter -> parameter.toString() } == listOf(processor)
            }
        }
    }.toSet()

    val found = observers.flatMap { observer ->
        (classDefByOrNull(observer)?.methods ?: emptyList()).mapNotNull { method ->
            val code = method.implementation?.instructions?.toList() ?: return@mapNotNull null
            val unregisters = code.any { instruction ->
                instruction.opcode == Opcode.INVOKE_VIRTUAL && (instruction as ReferenceInstruction).reference.let {
                    it is MethodReference && it.definingClass == processor && it.parameterTypes.isEmpty() && it.returnType == "V"
                }
            }
            val helpers = code.filter { it.opcode == Opcode.IGET_OBJECT }
                .map { (it as ReferenceInstruction).reference as FieldReference }
                .filter { it.definingClass == processor }
            val clears = code.filter { it.opcode == Opcode.INVOKE_VIRTUAL }
                .map { (it as ReferenceInstruction).reference as MethodReference }
                .filter { call -> call.parameterTypes.isEmpty() && call.returnType == "V" && helpers.any { it.type == call.definingClass } }
            val clear = clears.singleOrNull()
            if (!unregisters || clear == null) null else helpers.first { it.type == clear.definingClass } to clear
        }
    }.distinctBy { it.first.key() + it.second.key() }
    val (helper, clear) = found.singleOrNull()
        ?: throw PatchException("Expected one sent-trip clear in $processor's observers, found ${found.map { it.second.key() }}")
    // The helper is the one the processor asks about the intent (its send-to-car type) before Dynamic Links.
    if (site.implementation!!.instructions.none { instruction ->
            instruction.opcode == Opcode.INVOKE_VIRTUAL && (instruction as ReferenceInstruction).reference.let {
                it is MethodReference && it.definingClass == helper.type &&
                    it.parameterTypes.map { type -> type.toString() } == listOf(INTENT)
            }
        }
    ) throw PatchException("$site does not ask ${helper.type} about the intent")
    return helper to clear
}

// SendToCarLinks.Target on the processor: morpheClearSentTrip() makes Maps' own clear call.
private fun BytecodePatchContext.addClearSentTripBridge(processor: String, helper: FieldReference, clear: MethodReference) {
    val processorClass = mutableClassDefBy(processor)
    if (processorClass.methods.any { it.name == CLEAR_SENT_TRIP }) throw PatchException("$processor already has $CLEAR_SENT_TRIP")
    processorClass.methods.add(
        ImmutableMethod(
            processor,
            CLEAR_SENT_TRIP,
            emptyList(),
            "V",
            AccessFlags.PUBLIC.value or AccessFlags.FINAL.value,
            null,
            null,
            MutableMethodImplementation(2),
        ).toMutable().apply {
            addInstructions(
                0,
                """
                    iget-object v0, p0, ${helper.key()}
                    invoke-virtual { v0 }, ${clear.key()}
                    return-void
                """.trimIndent(),
            )
        },
    )
}

private fun BytecodePatchContext.requireSendToCarExtension() {
    val links = classDefByOrNull(SEND_TO_CAR_LINKS_CLASS)
        ?: throw PatchException("Missing extension class $SEND_TO_CAR_LINKS_CLASS")
    if (links.methods.none {
            it.name == "expand" && it.returnType == "Z" && AccessFlags.STATIC.isSet(it.accessFlags) &&
                it.parameterTypes.map { type -> type.toString() } == listOf("Ljava/lang/Object;", INTENT, URI)
        }
    ) throw PatchException("SendToCarLinks lacks expand")
    val target = classDefByOrNull(LINK_TARGET_INTERFACE)
        ?: throw PatchException("Missing extension interface $LINK_TARGET_INTERFACE")
    if (target.methods.none {
            it.name == OPEN_MAPS_LINK && it.returnType == "V" &&
                it.parameterTypes.map { type -> type.toString() } == listOf(INTENT, URI, STRING)
        }
    ) throw PatchException("SendToCarLinks.Target lacks $OPEN_MAPS_LINK")
    if (target.methods.none { it.name == CLEAR_SENT_TRIP && it.returnType == "V" && it.parameterTypes.isEmpty() }) {
        throw PatchException("SendToCarLinks.Target lacks $CLEAR_SENT_TRIP")
    }
    if (target.methods.none { it.name == MAPS_NAVIGATING && it.returnType == "Z" && it.parameterTypes.isEmpty() }) {
        throw PatchException("SendToCarLinks.Target lacks $MAPS_NAVIGATING")
    }
}

// FirebaseDynamicLinks: the abstract superclass, with a static getInstance(), of the implementation the
// (unobfuscated) registrar creates; its one abstract (Intent) method is getDynamicLink.
private fun BytecodePatchContext.dynamicLinkGetter(): MethodReference {
    val registrar = classDefByOrNull(DYNAMIC_LINK_REGISTRAR) ?: throw PatchException("Missing $DYNAMIC_LINK_REGISTRAR")
    val created = registrar.methods.flatMap { method ->
        method.implementation?.instructions?.filter { it.opcode == Opcode.NEW_INSTANCE }
            ?.map { ((it as ReferenceInstruction).reference as TypeReference).type }.orEmpty()
    }.toSet()
    val getters = created.mapNotNull { type ->
        val base = classDefByOrNull(type)?.superclass?.let { classDefByOrNull(it) } ?: return@mapNotNull null
        if (!AccessFlags.ABSTRACT.isSet(base.accessFlags)) return@mapNotNull null
        if (base.methods.none {
                it.name == "getInstance" && it.parameterTypes.isEmpty() && it.returnType == base.type &&
                    AccessFlags.STATIC.isSet(it.accessFlags)
            }
        ) return@mapNotNull null
        base.methods.filter {
            AccessFlags.ABSTRACT.isSet(it.accessFlags) && it.parameterTypes.map { type -> type.toString() } == listOf(INTENT)
        }.singleOrNull()
    }.distinctBy { it.key() }
    return getters.singleOrNull()
        ?: throw PatchException("Expected one FirebaseDynamicLinks.getDynamicLink, found ${getters.joinToString { it.key() }}")
}

// The static Pattern field that Maps' URL pattern class compiles from the short-link pattern.
private fun BytecodePatchContext.shortLinkPatternField(): FieldReference {
    val found = mutableListOf<FieldReference>()
    classDefForEach { classDef ->
        if (classDef.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
        val code = classDef.methods.firstOrNull { it.name == "<clinit>" }?.implementation?.instructions?.toList()
            ?: return@classDefForEach
        code.forEachIndexed { index, instruction ->
            if (instruction.stringLiteral() != SHORT_LINK_PATTERN) return@forEachIndexed
            val store = (index + 1 until minOf(code.size, index + 6)).firstOrNull { code[it].opcode == Opcode.SPUT_OBJECT }
                ?: throw PatchException("The short-link pattern is not stored in a static field in ${classDef.type}")
            val field = (code[store] as ReferenceInstruction).reference as FieldReference
            if (field.definingClass != classDef.type || field.type != PATTERN) {
                throw PatchException("Unexpected short-link pattern store $field")
            }
            found += field
        }
    }
    return found.singleOrNull() ?: throw PatchException("Expected one short-link pattern field, found $found")
}

private class DynamicLinkBlock(
    val processor: Int,
    val intent: Int,
    val referrer: Int,
    val task: Int,
    val listener: String,
    val listenerRegister: Int,
    val failureRegister: Int,
)

// The provider read, getDynamicLink(intent), new SuccessListener(processor, intent, uri),
// addOnSuccessListener, new FailureListener, addOnFailureListener; the short-link Pattern is the last one
// read before. Nothing in it may be a branch target and the registers must fit the inserted code.
private fun dynamicLinkBlock(
    code: List<BuilderInstruction>,
    call: Int,
    getter: MethodReference,
    pattern: FieldReference,
    processor: String,
): DynamicLinkBlock? {
    if (call < 1 || call + 8 > code.lastIndex) return null
    if ((call..call + 7).any { code[it].location.labels.isNotEmpty() }) return null
    val lastPattern = (call - 1 downTo maxOf(0, call - 40)).firstOrNull {
        code[it].opcode == Opcode.SGET_OBJECT && ((code[it] as ReferenceInstruction).reference as FieldReference).type == PATTERN
    } ?: return null
    if (memberKey(code[lastPattern]) != pattern.key()) return null

    val cast = code[call - 1]
    val dynamicLink = code[call] as? FiveRegisterInstruction ?: return null
    if (cast.opcode != Opcode.CHECK_CAST || ((cast as ReferenceInstruction).reference as TypeReference).type != getter.definingClass) return null
    if (dynamicLink.registerCount != 2 || cast.registerA() != dynamicLink.registerC) return null
    val intent = dynamicLink.registerD

    val result = code[call + 1]
    val newListener = code[call + 2]
    val initListener = code[call + 3] as? FiveRegisterInstruction ?: return null
    val addSuccess = code[call + 4] as? FiveRegisterInstruction ?: return null
    val newFailure = code[call + 5]
    val initFailure = code[call + 6]
    val addFailure = code[call + 7] as? FiveRegisterInstruction ?: return null
    if (result.opcode != Opcode.MOVE_RESULT_OBJECT || newListener.opcode != Opcode.NEW_INSTANCE ||
        initListener.opcode != Opcode.INVOKE_DIRECT || addSuccess.opcode != Opcode.INVOKE_VIRTUAL ||
        newFailure.opcode != Opcode.NEW_INSTANCE || initFailure.opcode != Opcode.INVOKE_DIRECT ||
        addFailure.opcode != Opcode.INVOKE_VIRTUAL
    ) return null
    val task = result.registerA()
    val listener = ((newListener as ReferenceInstruction).reference as TypeReference).type
    val listenerInit = (initListener as ReferenceInstruction).reference as MethodReference
    if (listenerInit.definingClass != listener || listenerInit.name != "<init>" ||
        listenerInit.parameterTypes.map { it.toString() } != listOf(processor, INTENT, URI) ||
        initListener.registerCount != 4 || initListener.registerC != newListener.registerA() ||
        initListener.registerE != intent
    ) return null
    for (add in listOf(addSuccess, addFailure)) {
        val reference = (add as ReferenceInstruction).reference as MethodReference
        if (reference.definingClass != getter.returnType || reference.parameterTypes.size != 1 || add.registerCount != 2 ||
            add.registerC != task
        ) return null
    }
    if (addSuccess.registerD != newListener.registerA() || addFailure.registerD != newFailure.registerA()) return null
    val block = DynamicLinkBlock(
        processor = initListener.registerD,
        intent = intent,
        referrer = initListener.registerF,
        task = task,
        listener = listener,
        listenerRegister = newListener.registerA(),
        failureRegister = newFailure.registerA(),
    )
    // invoke-static and const/4 take registers v0-v15.
    if (listOf(block.processor, block.intent, block.referrer, block.listenerRegister).any { it > 15 }) return null
    return block
}

// In the success listener: the URL source of the intent (one static (Intent) call) and the processor's
// Maps-URL handler (processor, source, Intent, Uri, String) it calls with the expanded link.
private fun BytecodePatchContext.mapsUrlContinuation(listener: String, processor: String): Pair<MethodReference, MethodReference> {
    val listenerClass = classDefByOrNull(listener) ?: throw PatchException("Missing Dynamic Links listener $listener")
    val handlers = listenerClass.methods.flatMap { method ->
        method.implementation?.instructions?.mapNotNull { instruction ->
            val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference ?: return@mapNotNull null
            val parameters = reference.parameterTypes.map { it.toString() }
            if (instruction.opcode == Opcode.INVOKE_VIRTUAL && reference.definingClass == processor && reference.returnType == "V" &&
                parameters.size == 4 && parameters.drop(1) == listOf(INTENT, URI, STRING)
            ) method to reference else null
        }.orEmpty()
    }
    val (method, open) = handlers.singleOrNull()
        ?: throw PatchException("Expected one Maps URL handler call in $listener, found ${handlers.map { it.second.key() }}")
    val sources = method.implementation!!.instructions.mapNotNull { instruction ->
        val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference ?: return@mapNotNull null
        reference.takeIf {
            instruction.opcode == Opcode.INVOKE_STATIC && it.parameterTypes.map { type -> type.toString() } == listOf(INTENT) &&
                it.returnType == open.parameterTypes.first().toString()
        }
    }.distinctBy { it.key() }
    val url = sources.singleOrNull()
        ?: throw PatchException("Expected one URL source call in $method, found ${sources.map { it.key() }}")
    return open to url
}

// SendToCarLinks.Target on the processor: morpheOpenMapsLink(intent, referrer, url) runs Maps' own
// continuation after Dynamic Links with the expanded link.
private fun BytecodePatchContext.addOpenMapsLinkBridge(processor: String, url: MethodReference, open: MethodReference) {
    val processorClass = mutableClassDefBy(processor)
    if (processorClass.methods.any { it.name == OPEN_MAPS_LINK }) throw PatchException("$processor already has $OPEN_MAPS_LINK")
    if (LINK_TARGET_INTERFACE !in processorClass.interfaces) processorClass.interfaces.add(LINK_TARGET_INTERFACE)
    processorClass.methods.add(
        ImmutableMethod(
            processor,
            OPEN_MAPS_LINK,
            listOf(INTENT, URI, STRING).map { ImmutableMethodParameter(it, null, null) },
            "V",
            AccessFlags.PUBLIC.value or AccessFlags.FINAL.value,
            null,
            null,
            MutableMethodImplementation(5),
        ).toMutable().apply {
            addInstructions(
                0,
                """
                    invoke-static { p1 }, ${url.key()}
                    move-result-object v0
                    invoke-virtual { p0, v0, p1, p2, p3 }, ${open.key()}
                    return-void
                """.trimIndent(),
            )
        },
    )
}

// Whether a branch or a switch case lands on [index]. A label alone does not say so: a try range ends with one too.
private fun List<BuilderInstruction>.jumpTo(index: Int): Boolean = any { instruction ->
    when (instruction) {
        is BuilderOffsetInstruction -> instruction.target.location.index == index
        is BuilderSwitchPayload -> instruction.switchElements.any { it.target.location.index == index }
        else -> false
    }
}

// Whether every path from [start] writes each of [registers] before reading it (bounded walk; a
// switch, a try range or too many steps count as "read").
private fun MutableMethod.deadFrom(start: Int, registers: Set<Int>): Boolean {
    val implementation = implementation!!
    val code = implementation.instructions
    val tries = implementation.tryBlocks.map { it.start.location.index until it.end.location.index }
    val seen = mutableSetOf<Pair<Int, Set<Int>>>()
    val work = ArrayDeque(listOf(start to registers))
    var steps = 0
    while (work.isNotEmpty()) {
        val (index, pending) = work.removeLast()
        if (pending.isEmpty() || !seen.add(index to pending)) continue
        if (++steps > 1000 || index !in code.indices || tries.any { index in it }) return false
        val instruction = code[index]
        if (pending.any { instruction.readsRegister(it) }) return false
        val left = pending.filterNot { instruction.writesRegister(it) }.toSet()
        val name = instruction.opcode.name
        when {
            name.startsWith("return") || instruction.opcode == Opcode.THROW -> Unit
            name.endsWith("switch") -> return false
            instruction is BuilderOffsetInstruction -> {
                work += instruction.target.location.index to left
                if (!name.startsWith("goto")) work += index + 1 to left
            }
            else -> work += index + 1 to left
        }
    }
    return true
}

// Whether every path from [start] reaches [target] before anything writes [register] (bounded walk; a
// switch, a try range, a return or throw, or too many steps count as "no").
private fun MutableMethod.reachesUnchanged(start: Int, target: Int, register: Int): Boolean {
    val implementation = implementation!!
    val code = implementation.instructions
    val tries = implementation.tryBlocks.map { it.start.location.index until it.end.location.index }
    val seen = mutableSetOf<Int>()
    val work = ArrayDeque(listOf(start))
    var steps = 0
    while (work.isNotEmpty()) {
        val index = work.removeLast()
        if (index == target || !seen.add(index)) continue
        if (++steps > 1000 || index !in code.indices || tries.any { index in it }) return false
        val instruction = code[index]
        if (instruction.writesRegister(register)) return false
        val name = instruction.opcode.name
        when {
            name.startsWith("return") || instruction.opcode == Opcode.THROW || name.endsWith("switch") -> return false
            instruction is BuilderOffsetInstruction -> {
                work += instruction.target.location.index
                if (!name.startsWith("goto")) work += index + 1
            }
            else -> work += index + 1
        }
    }
    return true
}

private fun Instruction.listedRegisters(): List<Int> = when (this) {
    is FiveRegisterInstruction -> listOf(registerC, registerD, registerE, registerF, registerG).take(registerCount)
    is RegisterRangeInstruction -> (startRegister until startRegister + registerCount).toList()
    is ThreeRegisterInstruction -> listOf(registerA, registerB, registerC)
    is TwoRegisterInstruction -> listOf(registerA, registerB)
    is OneRegisterInstruction -> listOf(registerA)
    else -> emptyList()
}

private fun Instruction.writesRegister(register: Int): Boolean {
    if (!opcode.setsRegister()) return false
    val target = (this as OneRegisterInstruction).registerA
    return register == target || opcode.setsWideRegister() && register == target + 1
}

// Conservative: a wide operand also reads the register after it.
private fun Instruction.readsRegister(register: Int): Boolean {
    val listed = listedRegisters()
    val read = when {
        !opcode.setsRegister() -> listed
        opcode.name.endsWith("/2addr") -> listed
        else -> listed.drop(1)
    }
    val wide = this !is FiveRegisterInstruction && this !is RegisterRangeInstruction &&
        listOf("wide", "long", "double").any { it in opcode.name }
    return register in read || wide && (register - 1) in read
}

private fun Instruction.registerA() = (this as OneRegisterInstruction).registerA

private fun MethodReference.key() = "$definingClass->$name${parameterTypes.joinToString("", "(", ")")}$returnType"

private fun FieldReference.key() = "$definingClass->$name:$type"

private fun Method.packageReads(): List<Int> =
    implementation?.instructions?.mapIndexedNotNull { index, instruction ->
        index.takeIf { memberKey(instruction) == GET_PACKAGE_NAME }
    }.orEmpty()

private fun Method.callsAny(keys: Set<String>) =
    implementation?.instructions?.any { memberKey(it) in keys } == true

private fun Method.hasStringStarting(prefix: String) =
    implementation?.instructions?.any { it.stringLiteral()?.startsWith(prefix) == true } == true

private fun ClassDef.isTagged(tag: String) =
    methods.firstOrNull { it.name == "<clinit>" }?.implementation?.instructions?.any { it.stringLiteral() == tag } == true

private fun Instruction.stringLiteral() = ((this as? ReferenceInstruction)?.reference as? StringReference)?.string
