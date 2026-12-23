package sofabaton.lighting

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.*
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.Opcode.*
import com.android.tools.smali.dexlib2.builder.BuilderInstruction
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21t
import com.android.tools.smali.dexlib2.iface.instruction.*
import com.android.tools.smali.dexlib2.iface.reference.*

private const val DEVICE = "Lwww/romateck/com/x/ui/activity/device/"
private const val WIFI = "${DEVICE}add/wifi/"
private const val GOVEE = "${WIFI}GoveeActivity;"
private const val LIFX = "${WIFI}LifxActivity;"
private const val LIGHT = "${WIFI}LightMsgActivity;"
private const val WF = "${WIFI}WfDevicesActivity;"
private const val ID = "Lwww/romateck/com/x/R\$id;"
private const val POLICY = "Lorg/local/x2/FeaturePolicy;"
private const val CLICK = "onClick(Landroid/view/View;)V"
private const val SUCCESS = "onSuccess(Lcom/lzy/okgo/model/Response;)V"
private const val REQUEST = "Lcom/lzy/okgo/request/base/Request;"
private const val GET = "Lcom/lzy/okgo/OkGo;->get(Ljava/lang/String;)Lcom/lzy/okgo/request/GetRequest;"
private const val EXECUTE = "$REQUEST->execute(Lcom/lzy/okgo/callback/Callback;)V"
private const val ROUTE = "Ls00;->OooO0OO(Landroid/app/Activity;)Ls00;"
private const val DESTINATION = "Ls00;->OooO0OO:Ljava/lang/Class;"
private const val LAUNCH = "Ls00;->OooO0O0()V"
private const val EXTRA = "Ls00;->OooO0oo(Ljava/lang/String;Ljava/lang/String;)V"
private const val CLIENT = "Lokhttp3/OkHttpClient\$Builder;"

internal fun applyLighting() {
    hueDiscovery(WF)
    hueDiscovery("${DEVICE}edit/SetIpActivity;")
    method("Lq40;", SUCCESS).run {
        val hue = literal("hue")
        val http = literal("http://")
        val dispatch = twoWaySwitch("Hue callback")
        expect(hue < http && http < dispatch && instructions.count {
            it.calls("Lorg/greenrobot/eventbus/EventBus;->post(Ljava/lang/Object;)V")
        } == 2, "both Hue result arms")
        // Only callbacks from the two cloud requests. LAN events use handleEvent directly.
        guard(hue, "hue")
    }

    method("Lqj0;", CLICK).run {
        val dispatch = twoWaySwitch("vendor")
        val host = field(IGET_OBJECT, "Lqj0;->OooO0OO:$WF")
        val entries = mapOf(GOVEE to "govee", LIFX to "lifx").map { (activity, key) ->
            val destination = destination(activity)
            val factory = destination - 2
            expect(host < dispatch && factory > dispatch && instructions[factory].calls(ROUTE) &&
                args(factory).registerC == pair(host).registerA &&
                instructions[factory + 1].opcode == MOVE_RESULT_OBJECT &&
                reg(factory + 1) == pair(destination + 1).registerB &&
                instructions[destination + 2].calls(LAUNCH) &&
                args(destination + 2).registerC == reg(factory + 1), "$activity entry")
            factory to key
        }
        expect(entries.any { it.first == dispatch + 1 } &&
            entries.any { instructions[it.first].location.labels.isNotEmpty() }, "both vendor switch entries")
        entries.sortedByDescending { it.first }.forEach { (factory, key) ->
            guard(factory, key, args(factory).registerC)
        }
    }

    maskInput(GOVEE)
    maskInput(LIFX)
    goveeRequest()
    goveeResponse()
    lifxSetup()
    guardSave()
}

private fun hueDiscovery(owner: String) = method(owner, "initData(Landroid/os/Bundle;)V").run {
    val url = literal("https://discovery.meethue.com/")
    val get = call(GET)
    val callback = call("Lq40;-><init>(I)V")
    val execute = call(EXECUTE)
    expect(url + 1 == get && reg(url) == args(get).registerC &&
        get < callback && callback + 1 == execute && args(callback).registerC == args(execute).registerD &&
        instructions[execute + 1].opcode == RETURN_VOID, "terminal Hue discovery GET")
    val local = if (owner == WF) method(owner, "onResume()V") else this
    val nsd = local.call(
        "Landroid/net/nsd/NsdManager;->discoverServices(Ljava/lang/String;ILandroid/net/nsd/NsdManager\$DiscoveryListener;)V"
    )
    expect(local !== this || nsd < url, "LAN discovery outside cloud gate")
    guard(url, "hue")
}

private fun maskInput(owner: String) = method(owner, "bindUI(Landroid/view/View;)V").run {
    val id = field(SGET, "$ID->et_token:I")
    val store = field(IPUT_OBJECT, "$owner->OooO0O0:Landroid/widget/EditText;")
    val input = pair(store).registerA
    expect(id < store && instructions[store - 1].type(CHECK_CAST, "Landroid/widget/EditText;") &&
        reg(store - 1) == input, "vendor input binding")
    addInstructions(store + 1, """
        const/16 t0, 0x81
        invoke-virtual {v$input, t0}, Landroid/widget/TextView;->setInputType(I)V
        const/4 t0, 0x0
        invoke-virtual {v$input, t0}, Landroid/view/View;->setSaveEnabled(Z)V
    """.trimIndent())
}

private fun MutableMethod.guardVendorClicks(owner: String, key: String) {
    val activity = field(IGET_OBJECT, "$definingClass->OooO0OO:$owner")
    val dispatch = twoWaySwitch(key)
    expect(activity + 1 == dispatch && dispatch + 1 == field(IGET_OBJECT, "$owner->OooO0O0:Landroid/widget/EditText;"),
        "$key input and external launch")
    guard(dispatch, key, pair(activity).registerA)
}

private fun goveeRequest() = method("Lng;", CLICK).run {
    val empty = call("Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z")
    val url = literal("https://developer-api.govee.com/v1/devices")
    val header = literal("Govee-API-Key")
    val headers = call("$REQUEST->headers(Ljava/lang/String;Ljava/lang/String;)$REQUEST")
    val callback = call("Log;-><init>(${GOVEE}Landroid/app/Activity;Ljava/lang/String;)V")
    val execute = call(EXECUTE)
    val test = instructions[empty + 2] as? BuilderInstruction21t ?: mismatch("empty input branch")
    expect(instructions[empty + 1].opcode == MOVE_RESULT && test.opcode == IF_EQZ &&
        test.registerA == reg(empty + 1) && test.target.location.index == url &&
        url + 1 == call(GET) && url < header && header + 1 == headers &&
        args(headers).registerD == reg(header) && args(headers).registerE == args(empty).registerC &&
        headers < callback && callback + 1 == execute && args(callback).registerC == args(execute).registerD,
        "input validation, header and Govee dispatch")

    // Keep this request off the shared logging client. Install the client before attaching headers.
    val request = args(headers).registerC
    addInstructions(header, """
        new-instance t0, $CLIENT
        invoke-direct {t0}, $CLIENT-><init>()V
        const/4 t1, 0x0
        invoke-virtual {t0, t1}, $CLIENT->followRedirects(Z)$CLIENT
        invoke-virtual {t0}, $CLIENT->build()Lokhttp3/OkHttpClient;
        move-result-object t0
        invoke-virtual {v$request, t0}, $REQUEST->client(Lokhttp3/OkHttpClient;)$REQUEST
    """.trimIndent())

    // The client needs an additional local. Read the shifted parameter operands again.
    val text = args(empty).registerC
    val valid = reg(empty + 1)
    expect(text != valid, "distinct input and validation registers")
    replaceInstruction(empty + 2, BuilderInstruction21t(IF_NEZ, valid, test.target))
    replaceInstruction(empty, "invoke-virtual {v$text, v$valid}, Ljava/lang/String;->matches(Ljava/lang/String;)Z")
    addInstructions(empty, "const-string v$valid, \"[!-~]+\"")
    guardVendorClicks(GOVEE, "govee")
}

private fun goveeResponse() {
    method("Log;", "onError(Lcom/lzy/okgo/model/Response;)V").run {
        val report = call("Lcom/lzy/okgo/callback/AbsCallback;->onError(Lcom/lzy/okgo/model/Response;)V")
        expect(instructions[report].opcode == INVOKE_SUPER &&
            report < field(SGET, "Lwww/romateck/com/x/R\$string;->x_fail:I"), "generic Govee error")
        removeInstruction(report)
    }
    method("Log;", SUCCESS).run {
        val body = call("Lcom/lzy/okgo/model/Response;->body()Ljava/lang/Object;")
        val log = call("Ljm0;->OooOoOO(Ljava/lang/String;)V")
        val print = call("Ljava/lang/Throwable;->printStackTrace()V")
        expect(body < log && args(log).registerC == reg(body + 1) &&
            instructions[print - 2].opcode == MOVE_EXCEPTION &&
            instructions[print - 1].opcode == MOVE_OBJECT &&
            instructions[print + 1].opcode == RETURN_VOID, "response and exception redaction")
        val message = args(print).registerC
        replaceInstruction(print - 1, "sget v$message, Lwww/romateck/com/x/R\$string;->x_fail:I")
        replaceInstruction(print, "invoke-static {v$message}, Ljm0;->OooOoO(I)V")
        removeInstruction(log)
        tagSetup("govee")
        // Insert outside the response parser's try region.
        addInstructions(body, policyCheck("govee"))
    }
}

private fun lifxSetup() {
    for (signature in listOf("OooOoO(Ljava/lang/String;F)", "OooOoO0(Ljava/lang/String;Ljava/lang/String;)")) {
        method(LIFX, "${signature}Ljava/lang/String;").run {
            val log = call("Lll0;->OooO(Ljava/lang/String;)V")
            expect(instructions[log + 1].opcode == RETURN_OBJECT && reg(log + 1) == args(log).registerC,
                "LIFX command log before return")
            removeInstruction(log)
        }
    }
    method("Lkp;", CLICK).run {
        val cloud = literal("https://cloud.lifx.com")
        expect(cloud + 1 == call("Landroid/net/Uri;->parse(Ljava/lang/String;)Landroid/net/Uri;") &&
            cloud < call("Landroid/content/Context;->startActivity(Landroid/content/Intent;)V"), "LIFX browser")
        tagSetup("lifx")
        guardVendorClicks(LIFX, "lifx")
    }
}

private fun MutableMethod.tagSetup(key: String) {
    val keys = literal("keys")
    val put = call("Ls00;->OooO0oO(Ljava/lang/String;Ljava/io/Serializable;)V")
    val destination = destination(LIGHT)
    val route = args(put).registerC
    expect(call(ROUTE) + 2 == keys && instructions[keys - 1].opcode == MOVE_RESULT_OBJECT &&
        reg(keys - 1) == route && keys + 1 == put && reg(keys) == args(put).registerD &&
        put + 1 == destination && pair(destination + 1).registerB == route &&
        destination + 2 == call(LAUNCH) && args(destination + 2).registerC == route, "$key setup route")
    addInstructions(keys, """
        const-string t0, "vendorSetup"
        const-string t1, "$key"
        invoke-virtual {v$route, t0, t1}, $EXTRA
    """.trimIndent())
}

private fun guardSave() = method(LIGHT, CLICK).run {
    val next = field(SGET, "$ID->btn_next:I")
    val name = field(IGET_OBJECT, "$LIGHT->OooO0O0:Landroid/widget/EditText;")
    val save = destination("${DEVICE}add/ir/IrSynCodeMsgActivity;")
    val branch = instructions[name - 1] as? BuilderOffsetInstruction ?: mismatch("Next branch")
    expect(branch.opcode == IF_NE && next < name && pair(name - 1).registerB == reg(next) &&
        name < save && save < branch.target.location.index, "Next-only save to IrSynCodeMsgActivity")
    val activity = pair(name).registerB
    // Never accept a different preference key, even if that preference happens to be enabled.
    addInstructions(name, """
        invoke-virtual {v$activity}, Landroid/app/Activity;->getIntent()Landroid/content/Intent;
        move-result-object t0
        const-string t1, "vendorSetup"
        invoke-virtual {t0, t1}, Landroid/content/Intent;->getStringExtra(Ljava/lang/String;)Ljava/lang/String;
        move-result-object t0
        if-eqz t0, :blocked
        const-string t1, "govee"
        invoke-virtual {t0, t1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
        move-result t1
        if-nez t1, :check
        const-string t1, "lifx"
        invoke-virtual {t0, t1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
        move-result t1
        if-eqz t1, :blocked
        :check
        invoke-static {v$activity, t0}, $POLICY->allow(Landroid/content/Context;Ljava/lang/String;)Z
        move-result t0
        if-nez t0, :save
        :blocked
        return-void
        :save
    """.trimIndent())
}

private fun policyCheck(key: String, activity: Int? = null): String {
    val check = if (activity == null) {
        "invoke-static {t0}, $POLICY->enabled(Ljava/lang/String;)Z"
    } else {
        "invoke-static {v$activity, t0}, $POLICY->allow(Landroid/content/Context;Ljava/lang/String;)Z"
    }
    return """
        const-string t0, "$key"
        $check
        move-result t0
        if-nez t0, :allowed
        return-void
        :allowed
    """.trimIndent()
}

private fun MutableMethod.guard(index: Int, key: String, activity: Int? = null) {
    // SetIp's null-NSD jump and qj0's switch enter directly at the protected instruction.
    // Move only pre-existing labels; the new allowed branch must still reach the stock code.
    val original = instructions[index].location
    val incoming = original.labels.toList()
    addInstructions(index, policyCheck(key, activity))
    for (label in incoming) {
        original.labels.remove(label)
        instructions[index].location.labels.add(label)
    }
}

private fun method(owner: String, signature: String): MutableMethod {
    val matches = mutableClassDefByOrNull(owner)?.methods.orEmpty().filter {
        it.signature() == signature && it.implementation != null
    }
    return matches.singleOrNull() ?: throw PatchException("Lighting: $owner->$signature: ${matches.size} matches")
}

private fun MethodReference.signature() = "$name(${parameterTypes.joinToString("")})$returnType"
private val Instruction.ref get() = (this as? ReferenceInstruction)?.reference
private fun Instruction.calls(descriptor: String) = (ref as? MethodReference)?.let {
    "${it.definingClass}->${it.signature()}" == descriptor
} == true
private fun Instruction.type(op: Opcode, type: String) =
    opcode == op && (ref as? TypeReference)?.type == type
private fun Instruction.hasField(op: Opcode, descriptor: String) =
    opcode == op && (ref as? FieldReference)?.let { "${it.definingClass}->${it.name}:${it.type}" == descriptor } == true

private fun MutableMethod.mismatch(target: String): Nothing =
    throw PatchException("Lighting: $definingClass->${signature()}: expected $target")
private fun MutableMethod.expect(condition: Boolean, target: String) {
    if (!condition) mismatch(target)
}
private fun MutableMethod.unique(target: String, predicate: BuilderInstruction.() -> Boolean): Int {
    val matches = instructions.indices.filter { instructions[it].predicate() }
    return matches.singleOrNull() ?: mismatch("one $target, found ${matches.size}")
}
private fun MutableMethod.call(descriptor: String) = unique(descriptor) { calls(descriptor) }
private fun MutableMethod.literal(value: String) = unique(value) { (ref as? StringReference)?.string == value }
private fun MutableMethod.field(op: Opcode, descriptor: String) = unique(descriptor) { hasField(op, descriptor) }
private fun MutableMethod.twoWaySwitch(target: String): Int {
    val index = unique("$target switch") { opcode == PACKED_SWITCH }
    val branch = instructions[index] as BuilderOffsetInstruction
    val payload = branch.target.location.instruction as? SwitchPayload
    expect(payload?.switchElements?.size == 1, "$target switch with one case plus default")
    return index
}
private fun MutableMethod.destination(owner: String): Int {
    val index = unique(owner) { type(CONST_CLASS, owner) }
    val store = instructions[index + 1]
    expect(store.hasField(IPUT_OBJECT, DESTINATION) &&
        reg(index) == pair(index + 1).registerA, "$owner destination assignment")
    return index
}
private fun MutableMethod.reg(index: Int) = (instructions[index] as? OneRegisterInstruction)?.registerA
    ?: mismatch("register at $index")
private fun MutableMethod.pair(index: Int) = instructions[index] as? TwoRegisterInstruction
    ?: mismatch("two registers at $index")
private fun MutableMethod.args(index: Int) = instructions[index] as? FiveRegisterInstruction
    ?: mismatch("invoke registers at $index")
