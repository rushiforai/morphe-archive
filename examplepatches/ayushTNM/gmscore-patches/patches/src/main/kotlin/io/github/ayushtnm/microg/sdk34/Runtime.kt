package io.github.ayushtnm.microg.sdk34

import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.util.proxy.mutableTypes.MutableField
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderInstruction
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction10t
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction10x
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction11n
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction11x
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction12x
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21c
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21ih
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21s
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21t
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction22t
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction23x
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction31i
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction35c
import com.android.tools.smali.dexlib2.immutable.ImmutableField
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableFieldReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableStringReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableTypeReference
import io.github.ayushtnm.microg.core.Version
import io.github.ayushtnm.microg.core.since19
import io.github.ayushtnm.microg.core.version
import io.github.ayushtnm.microg.dex.CodeObservation
import io.github.ayushtnm.microg.dex.fingerprint
import io.github.ayushtnm.microg.dex.memberKey
import io.github.ayushtnm.microg.dex.observeCode

private const val GMS = "Lorg/microg/gms/"
private const val NEARBY = "${GMS}nearby/exposurenotification/"
private const val NOTIFY = "${NEARBY}NotifyService;"
private const val SERVICE_TRIGGER = "${NEARBY}ServiceTrigger;"
private const val START_NEARBY = "startNearbyService"
private const val COMPONENT = "Landroid/content/ComponentName;"
private const val FRAGMENT = "${NEARBY}ui/ExposureNotificationsFragment"
private const val CONNECT = "android.permission.BLUETOOTH_CONNECT"
private const val FGS = "${GMS}common/ForegroundServiceContext;"
private const val RING = "${GMS}findmydevice/AlarmRingService"
private const val MCS = "${GMS}gcm/McsService;"
private const val TRIGGER = "${GMS}checkin/TriggerReceiver;"
private const val DEADLINE = "retryNotBeforeMs"
private const val CONTEXT = "Landroid/content/Context;"
private const val INTENT = "Landroid/content/Intent;"
private const val FILTER = "Landroid/content/IntentFilter;"
private const val TEXT = "Ljava/lang/String;"
private const val ALARM = "Landroid/app/AlarmManager;"
private const val RETRY = "scheduleIdleAlarm"
private val alarmParameters = listOf(ALARM, "I", "J", "Landroid/app/PendingIntent;")
private val nearbyParameters = listOf(FGS, INTENT)

private typealias Body = MutableMethodImplementation

private fun call(
    op: Opcode,
    owner: String,
    name: String,
    parameters: List<String>,
    result: String,
    vararg args: Int,
): BuilderInstruction35c {
    val r = args + IntArray(5 - args.size)
    return BuilderInstruction35c(op, args.size, r[0], r[1], r[2], r[3], r[4], ImmutableMethodReference(owner, name, parameters, result))
}

private fun Body.insert(
    at: Int,
    vararg instructions: BuilderInstruction,
) = instructions.forEachIndexed { index, instruction -> addInstruction(at + index, instruction) }

private fun register(
    context: Int,
    receiver: Int,
    filter: Int,
    flags: Int,
) = call(
    Opcode.INVOKE_STATIC,
    "Landroidx/core/content/ContextCompat;",
    "registerReceiver",
    listOf(CONTEXT, "Landroid/content/BroadcastReceiver;", FILTER, "I"),
    INTENT,
    context,
    receiver,
    filter,
    flags,
)

/** Fingerprint whole pre-edit bodies (including registers, branches, debug and try ranges) before taking mutable references. */
internal fun runtimePlan(view: CodeObservation = observeCode()): () -> Unit {
    val contextCompat = "Landroidx/core/content/ContextCompat;"
    val receiver = "registerReceiver(${CONTEXT}Landroid/content/BroadcastReceiver;${FILTER}I)$INTENT"
    require(fingerprint(view.method(contextCompat, receiver)!!) == "b27f1acffa145aa67adebac052f57cad1cb3b86e7b8f6976d8973be2aec37c40")
    require(view.method("Landroidx/core/app/NotificationManagerCompat;", "areNotificationsEnabled()Z") != null)
    val promote = "completeForegroundService(Landroid/app/Service;$INTENT$TEXT)V"
    require(fingerprint(view.method(FGS, promote)!!) == "ace71e42060cfda521a801cbd3d2c115223ad2e52ab5a0f43121c009d71e4e22")
    require(view.classDef(FGS)!!.methods.none { it.name == RETRY })
    val edits = mutableListOf<() -> Unit>()
    fun plan(
        owner: String,
        name: String,
        expected: String,
        edit: Body.() -> Unit,
    ) {
        val method = view.classDef(owner)!!.methods.single { it.name == name }
        require(fingerprint(method) == expected) { "Unexpected SDK site $owner->$name" }
        val key = memberKey(method)
        edits += { mutableClassDefBy(owner).methods.single { memberKey(it) == key }.implementation!!.edit() }
    }

    plan(
        "${GMS}gcm/ServiceInfoKt;",
        "sendToServiceInfoReceiver",
        since19("6a1d00e5d0c1d9f8951300217f3e47072d1ec68629effefdcd9cfaaa16c45f9e", "48024cf8026e23c5e3db74fcff96611670f475d15c8e9571276435e87df69c2f"),
    ) {
        // Since 0.3.19 upstream itself registers this receiver as not exported.
        if (version < Version.V0_3_19) {
            // v4 is dead after IntentFilter(String). The reply already targets context.packageName.
            replaceInstruction(12, register(6, 2, 3, 4))
            addInstruction(12, BuilderInstruction11n(Opcode.CONST_4, 4, 4))
        }
    }
    val start = view.method(FGS, "startService($INTENT)$COMPONENT")!!
    require(fingerprint(start) == "1519b71a5ca957b13e1d0f0759b6b7822d4622d1c52ef4652a046ace2b13cf7d") { "Unexpected Nearby start wrapper" }
    require(view.classDef(SERVICE_TRIGGER)!!.methods.none { it.name == START_NEARBY })
    plan(SERVICE_TRIGGER, "onReceive", "52234bc1453a228ffcc60d4530497444d3e833799e1a51ac76858c954e3e16e0") { isolateNearbyStarts() }
    plan(NOTIFY, "onCreate", "025aefcc10d26de82a6dcdb7870fa9188c14c27f174fc150a26a50e289ea9260") {
        // Only the three system actions can come from privileged non-system UIDs (e.g. Bluetooth).
        // Reuse the same trigger; the existing unregisterReceiver(trigger) removes both filters.
        replaceInstruction(13, BuilderInstruction11n(Opcode.CONST_4, 2, 4))
        replaceInstruction(14, register(3, 0, 1, 2))
        insert(
            11,
            BuilderInstruction11n(Opcode.CONST_4, 2, 2),
            register(3, 0, 1, 2),
            BuilderInstruction21c(Opcode.NEW_INSTANCE, 1, ImmutableTypeReference(FILTER)),
            call(Opcode.INVOKE_DIRECT, FILTER, "<init>", emptyList(), "V", 1),
        )
    }
    plan("${NEARBY}ui/ExposureNotificationsFragment;", "onRequestPermissionsResult", "e0ba9a6778a21082f0b82a6b9310a66448bd8f5587ec864f7da800366ab47119") {
        insert(
            13,
            call(Opcode.INVOKE_VIRTUAL, CONTEXT, "getPackageName", emptyList(), TEXT, 3),
            BuilderInstruction11x(Opcode.MOVE_RESULT_OBJECT, 0),
            call(Opcode.INVOKE_VIRTUAL, INTENT, "setPackage", listOf(TEXT), INTENT, 2, 0),
        )
    }
    plan(NOTIFY, "updateNotification", "94a00d5fe5f64809b10901bdc4a64b153439bd57aae245d3a03e85ccbab2368a") {
        // Guard just this ordinary post, not cancellation or mandatory foreground promotion. Keep the
        // package-bound immutable activity PendingIntent and the user's existing Self-Check permission UI.
        insert(
            177,
            call(Opcode.INVOKE_VIRTUAL, "Landroidx/core/app/NotificationManagerCompat;", "areNotificationsEnabled", emptyList(), "Z", 0),
            BuilderInstruction11x(Opcode.MOVE_RESULT, 1),
            BuilderInstruction21t(Opcode.IF_EQZ, 1, newLabelForIndex(181)),
        )
    }
    plan("${NEARBY}ExtensionsKt;", "enableAsync", "6d4d973462b6c77f32e442afff24b3f00ad83df844b0a862cb41273618afb6a5") { guardBluetoothEnable() }
    plan("${NEARBY}ui/ExposureNotificationsConfirmActivity;", "requestBluetoothViaIntent", "6b7245a45730bdb7eca85b34464f1b5fa6dd731f8b28b77f7de3467c5c99b52e") {
        bluetoothPrompt(fragment = false)
    }
    plan("$FRAGMENT\$onBindPreferences\$3\$1;", "invokeSuspend", "8c37e8991384d534020e72647d3159379003f2e637aaac5ed7b3cd62dbd9583a") {
        bluetoothPrompt(fragment = true)
    }
    plan(FGS, "buildForegroundNotification", "bff5f970d435b0868f885ddbef0f42c6eaffbe5221be6447fac8b0104ee8a752") {
        // IMPORTANCE_LOW, not NONE, on first creation only. Same channel ID, no reset of user choices.
        replaceInstruction(3, BuilderInstruction11n(Opcode.CONST_4, 3, 2))
        addInstruction(5, BuilderInstruction11n(Opcode.CONST_4, 3, 0))
    }
    plan("$RING\$Companion;", "startRing", "a2c567280d97ebc8ba2ac1e050108e56a3c9a4a60343765ce8de42707c770de6") {
        // Only on the SDK >=26 branch that actually calls startForegroundService.
        insert(
            10,
            BuilderInstruction21c(Opcode.CONST_STRING, 1, ImmutableStringReference("foreground")),
            BuilderInstruction11n(Opcode.CONST_4, 2, 1),
            call(Opcode.INVOKE_VIRTUAL, INTENT, "putExtra", listOf(TEXT, "Z"), INTENT, 0, 1, 2),
        )
    }
    plan("$RING;", "onStartCommand", "e991b3a05640a402cec2d7990b4a58ed7bf0d0838ffe6599e18549b98a99a54f") {
        // Private mediaPlayback service. The helper checks non-null Intent, foreground extra and API 26.
        insert(
            0,
            BuilderInstruction21c(Opcode.CONST_STRING, 2, ImmutableStringReference("AlarmRingService")),
            call(Opcode.INVOKE_STATIC, FGS, "completeForegroundService", listOf("Landroid/app/Service;", INTENT, TEXT), "V", 0, 1, 2),
        )
    }
    fun Body.alarm(
        at: Int,
        vararg registers: Int,
    ) = replaceInstruction(at, call(Opcode.INVOKE_STATIC, FGS, RETRY, alarmParameters, "V", *registers))

    // Four guarded callers only. The API outline itself is also used by Chromium and must not be changed.
    plan(MCS, "scheduleReconnect", "85bc57e378f2ea6b12e6eb105836934eefb5f2f201f146ee5351b841fb3c6803") { alarm(33, 0, 5, 3, 4, 7) }
    plan(MCS, "scheduleHeartbeat", "c8ff07cb5eefb6b0b84bcad94c4ff6f83a748f72ffd9e5bacb0a008bffcef60e") { alarm(31, 1, 0, 2, 3, 9) }
    plan("${NEARBY}AdvertiserService;", "scheduleRestartAdvertising", "8a24cfe230cf248a82514ed392b018d35afbb8e0d8e5056b9cc9bbee1431da96") { alarm(22, 1, 3, 4, 5, 0) }
    plan("${NEARBY}ScannerService;", "scheduleStartScan", "59b69a3228cea7cb6ef9cb58d893f0badf53d9959c5a96de75f09d7216a9cd24") { alarm(21, 0, 13, 1, 2, 11) }
    // Do not turn the currently misdirected alarm into a new start of an untyped service.
    val schedule = view.method("${GMS}checkin/CheckinService;", "schedule($CONTEXT)V")!!
    require(fingerprint(schedule) == "1cb3441e0d781d34ba2eede9ee96efd296057fb393a63c75cd227a44c08a663f") { "Unexpected check-in dispatch" }
    require(view.classDef(TRIGGER)!!.fields.none { it.name == DEADLINE })
    plan(TRIGGER, "onReceive", "caf5ad64d07d34fc91bb58b3cdf2a7625d9d75709e5d3223b94f2465255e4d36") { boundNetworkRetry() }
    return {
        edits.forEach { it() }
        check(mutableClassDefBy(TRIGGER).fields.add(MutableField(ImmutableField(TRIGGER, DEADLINE, "J", 0x100a, null, null, null))))
        check(mutableClassDefBy(FGS).methods.add(idleAlarm()))
        check(mutableClassDefBy(SERVICE_TRIGGER).methods.add(nearbyStart()))
    }
}

private fun sdk(register: Int) = BuilderInstruction21c(Opcode.SGET, register, ImmutableFieldReference("Landroid/os/Build\$VERSION;", "SDK_INT", "I"))

/** Four explicit Intents, no result consumers. Keep each gate and never retry inside this broadcast. */
internal fun Body.isolateNearbyStarts() {
    for (index in intArrayOf(27, 42, 60, 75)) {
        replaceInstruction(index, call(Opcode.INVOKE_STATIC, SERVICE_TRIGGER, START_NEARBY, nearbyParameters, "V", 8, if (index == 75) 0 else 1))
    }
}

/** A denied request owns no service lifecycle. Report it without stopping an already running instance. */
internal fun nearbyStart(): MutableMethod {
    val body = Body(5)
    val log = "Landroid/util/Log;"
    val obj = "Ljava/lang/Object;"
    val clazz = "Ljava/lang/Class;"
    fun equalsName() = call(Opcode.INVOKE_VIRTUAL, TEXT, "equals", listOf(obj), "Z", 1, 3)
    with(body) {
        // v2 identifies only the fixed local component, never the incoming broadcast or its extras.
        addInstruction(call(Opcode.INVOKE_VIRTUAL, INTENT, "getComponent", emptyList(), COMPONENT, 4))
        addInstruction(BuilderInstruction11x(Opcode.MOVE_RESULT_OBJECT, 2))
        addInstruction(call(Opcode.INVOKE_VIRTUAL, COMPONENT, "getClassName", emptyList(), TEXT, 2))
        addInstruction(BuilderInstruction11x(Opcode.MOVE_RESULT_OBJECT, 2))
        addInstruction(call(Opcode.INVOKE_VIRTUAL, FGS, "startService", listOf(INTENT), COMPONENT, 3, 4))
        addInstruction(BuilderInstruction11x(Opcode.MOVE_RESULT_OBJECT, 0))
        addInstruction(BuilderInstruction21c(Opcode.CONST_STRING, 1, ImmutableStringReference("NearbyStartNull")))
        addInstruction(call(Opcode.INVOKE_STATIC, log, "e", listOf(TEXT, TEXT), "I", 1, 2))
        addInstruction(BuilderInstruction10x(Opcode.RETURN_VOID))
        addInstruction(6, BuilderInstruction21t(Opcode.IF_NEZ, 0, newLabelForIndex(8)))

        // Catch only the wrapper invocation. Avoid linking API 31 exception types on min 19.
        addInstruction(BuilderInstruction11x(Opcode.MOVE_EXCEPTION, 0))
        addCatch("Ljava/lang/IllegalStateException;", newLabelForIndex(4), newLabelForIndex(5), newLabelForIndex(10))
        addInstruction(BuilderInstruction11x(Opcode.THROW, 0))
        addInstruction(BuilderInstruction21c(Opcode.CONST_STRING, 1, ImmutableStringReference("NearbyStartDenied")))
        addInstruction(call(Opcode.INVOKE_STATIC, log, "e", listOf(TEXT, TEXT, "Ljava/lang/Throwable;"), "I", 1, 2, 0))
        addInstruction(BuilderInstruction10x(Opcode.RETURN_VOID))
        val rethrow = newLabelForIndex(11)
        val denied = newLabelForIndex(12)
        insert(
            11,
            sdk(1),
            BuilderInstruction21s(Opcode.CONST_16, 3, 31),
            BuilderInstruction22t(Opcode.IF_LT, 1, 3, rethrow),
            call(Opcode.INVOKE_VIRTUAL, obj, "getClass", emptyList(), clazz, 0),
            BuilderInstruction11x(Opcode.MOVE_RESULT_OBJECT, 1),
            call(Opcode.INVOKE_VIRTUAL, clazz, "getName", emptyList(), TEXT, 1),
            BuilderInstruction11x(Opcode.MOVE_RESULT_OBJECT, 1),
            BuilderInstruction21c(Opcode.CONST_STRING, 3, ImmutableStringReference("android.app.ForegroundServiceStartNotAllowedException")),
            equalsName(),
            BuilderInstruction11x(Opcode.MOVE_RESULT, 4),
            BuilderInstruction21t(Opcode.IF_NEZ, 4, denied),
            BuilderInstruction21c(Opcode.CONST_STRING, 3, ImmutableStringReference("android.app.BackgroundServiceStartNotAllowedException")),
            equalsName(),
            BuilderInstruction11x(Opcode.MOVE_RESULT, 4),
            BuilderInstruction21t(Opcode.IF_NEZ, 4, denied),
        )
    }
    return MutableMethod(
        ImmutableMethod(SERVICE_TRIGGER, START_NEARBY, nearbyParameters.map { ImmutableMethodParameter(it, null, null) }, "V", 0x100a, null, null, body),
    )
}

private fun checkConnect(
    context: Int,
    permission: Int,
) = call(Opcode.INVOKE_VIRTUAL, CONTEXT, "checkSelfPermission", listOf(TEXT), "I", context, permission)

/** First entry only, after throwOnFailure. Don't register or await an impossible enable. Return the actual state, not success. */
internal fun Body.guardBluetoothEnable() {
    // v0 holds the continuation, so use v5/v6 before the filter is built. Resumption still unregisters normally.
    val state = newLabelForIndex(74)
    insert(
        41,
        sdk(5),
        BuilderInstruction21s(Opcode.CONST_16, 6, 33),
        BuilderInstruction22t(Opcode.IF_GE, 5, 6, state),
        BuilderInstruction21s(Opcode.CONST_16, 6, 31),
        BuilderInstruction22t(Opcode.IF_LT, 5, 6, newLabelForIndex(41)),
        BuilderInstruction21c(Opcode.CONST_STRING, 5, ImmutableStringReference(CONNECT)),
        checkConnect(8, 5),
        BuilderInstruction11x(Opcode.MOVE_RESULT, 5),
        BuilderInstruction21t(Opcode.IF_NEZ, 5, state),
    )
}

/** Only on the two existing Bluetooth-off clicks. REQUEST_ENABLE itself requires CONNECT at target 31+. */
internal fun Body.bluetoothPrompt(fragment: Boolean) {
    val at = if (fragment) 44 else 0
    val action = if (fragment) 0 else 1
    val context = if (fragment) 7 else 2
    // Both v0/v1 are dead here. Select the action before allocating the Intent; the constructor and result path stay intact.
    replaceInstruction(at, BuilderInstruction21c(Opcode.CONST_STRING, action, ImmutableStringReference("android.bluetooth.adapter.action.REQUEST_ENABLE")))
    replaceInstruction(at + 1, BuilderInstruction21c(Opcode.NEW_INSTANCE, if (fragment) 7 else 0, ImmutableTypeReference(INTENT)))
    val request = newLabelForIndex(at)
    val create = newLabelForIndex(at + 1)
    insert(
        at,
        sdk(0),
        BuilderInstruction21s(Opcode.CONST_16, 1, 31),
        BuilderInstruction22t(Opcode.IF_LT, 0, 1, request),
        BuilderInstruction21c(Opcode.CONST_STRING, 0, ImmutableStringReference(CONNECT)),
        checkConnect(context, 0),
        BuilderInstruction11x(Opcode.MOVE_RESULT, 0),
        BuilderInstruction21t(Opcode.IF_EQZ, 0, request),
        BuilderInstruction21c(Opcode.CONST_STRING, action, ImmutableStringReference("android.settings.BLUETOOTH_SETTINGS")),
        BuilderInstruction10t(Opcode.GOTO, create),
    )
    if (fragment) {
        // v7 is the fragment, even after coroutine resumption. Do not rely on a pre-suspension Context register.
        insert(at + 3, call(Opcode.INVOKE_VIRTUAL, "$FRAGMENT;", "requireContext", emptyList(), CONTEXT, 7), BuilderInstruction11x(Opcode.MOVE_RESULT_OBJECT, 7))
    }
}

/** Only the existing offline, non-forced API 23+ branch. Never infer UID connectivity or start eligibility from a callback. */
internal fun Body.boundNetworkRetry() {
    val done = newLabelForIndex(73)
    val deadline = ImmutableFieldReference(TRIGGER, DEADLINE, "J")
    // Same explicit mutable broadcast, fixed identity and request code; one delivery, tagged even without system extras.
    replaceInstruction(67, BuilderInstruction21ih(Opcode.CONST_HIGH16, 3, 0x48000000)) // ONE_SHOT | UPDATE_CURRENT
    addInstruction(67, call(Opcode.INVOKE_VIRTUAL, INTENT, "setAction", listOf(TEXT), INTENT, 2, 7))
    insert(
        57,
        BuilderInstruction21c(Opcode.CONST_STRING, 7, ImmutableStringReference("org.microg.gms.checkin.NETWORK_RETRY")),
        call(Opcode.INVOKE_VIRTUAL, INTENT, "getAction", emptyList(), TEXT, 9),
        BuilderInstruction11x(Opcode.MOVE_RESULT_OBJECT, 1),
        call(Opcode.INVOKE_VIRTUAL, TEXT, "equals", listOf("Ljava/lang/Object;"), "Z", 7, 1),
        BuilderInstruction11x(Opcode.MOVE_RESULT, 1),
        BuilderInstruction21t(Opcode.IF_NEZ, 1, done),
        // Also recognize an outstanding untagged system callback. Neither marker grants authority.
        BuilderInstruction21c(Opcode.CONST_STRING, 1, ImmutableStringReference("android.net.extra.NETWORK_REQUEST")),
        call(Opcode.INVOKE_VIRTUAL, INTENT, "hasExtra", listOf(TEXT), "Z", 9, 1),
        BuilderInstruction11x(Opcode.MOVE_RESULT, 1),
        BuilderInstruction21t(Opcode.IF_NEZ, 1, done),
        // Manifest receivers run serially on the main thread. Charge failed attempts too, without a sticky registered flag.
        call(Opcode.INVOKE_STATIC, "Landroid/os/SystemClock;", "elapsedRealtime", emptyList(), "J"),
        BuilderInstruction11x(Opcode.MOVE_RESULT_WIDE, 3),
        BuilderInstruction21c(Opcode.SGET_WIDE, 5, deadline),
        BuilderInstruction23x(Opcode.CMP_LONG, 1, 3, 5),
        BuilderInstruction21t(Opcode.IF_LTZ, 1, done),
        BuilderInstruction31i(Opcode.CONST_WIDE_32, 5, 60_000),
        BuilderInstruction12x(Opcode.ADD_LONG_2ADDR, 3, 5),
        BuilderInstruction21c(Opcode.SPUT_WIDE, 3, deadline),
    )
    // v9 (unused receiver) retains the incoming Intent before v11 is reused for freshness and connectivity.
    addInstruction(7, BuilderInstruction12x(Opcode.MOVE_OBJECT, 9, 11))
}

/** API 23+ only. Same wakeup type, elapsed deadline and PendingIntent; denial or revocation allows delay. */
private fun idleAlarm(): MutableMethod {
    val body = Body(7)
    fun schedule(name: String) = call(Opcode.INVOKE_VIRTUAL, ALARM, name, alarmParameters.drop(1), "V", 2, 3, 4, 5, 6)
    with(body) {
        addInstruction(schedule("setExactAndAllowWhileIdle"))
        addInstruction(BuilderInstruction10x(Opcode.RETURN_VOID))
        addInstruction(BuilderInstruction11x(Opcode.MOVE_EXCEPTION, 0))
        addInstruction(BuilderInstruction21c(Opcode.CONST_STRING, 0, ImmutableStringReference("IdleAlarm")))
        addInstruction(BuilderInstruction21c(Opcode.CONST_STRING, 1, ImmutableStringReference("Exact alarm unavailable; scheduling inexactly")))
        addInstruction(call(Opcode.INVOKE_STATIC, "Landroid/util/Log;", "w", listOf(TEXT, TEXT), "I", 0, 1))
        addInstruction(schedule("setAndAllowWhileIdle"))
        addInstruction(BuilderInstruction10x(Opcode.RETURN_VOID))
        insert(
            0,
            BuilderInstruction21c(Opcode.SGET, 0, ImmutableFieldReference("Landroid/os/Build\$VERSION;", "SDK_INT", "I")),
            BuilderInstruction21s(Opcode.CONST_16, 1, 31),
            BuilderInstruction22t(Opcode.IF_LT, 0, 1, newLabelForIndex(0)),
            call(Opcode.INVOKE_VIRTUAL, ALARM, "canScheduleExactAlarms", emptyList(), "Z", 2),
            BuilderInstruction11x(Opcode.MOVE_RESULT, 0),
            BuilderInstruction21t(Opcode.IF_EQZ, 0, newLabelForIndex(3)),
        )
        addCatch("Ljava/lang/SecurityException;", newLabelForIndex(3), newLabelForIndex(7), newLabelForIndex(8))
    }
    return MutableMethod(
        ImmutableMethod(FGS, RETRY, alarmParameters.map { ImmutableMethodParameter(it, null, null) }, "V", 0x1009, null, null, body),
    )
}
