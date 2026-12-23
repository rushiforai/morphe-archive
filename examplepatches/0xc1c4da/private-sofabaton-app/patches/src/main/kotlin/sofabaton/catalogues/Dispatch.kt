package sofabaton.catalogues

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.*
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.reference.StringReference

internal const val BT_BRANDS = "${BT}BtBrandsActivity;"
internal const val BT_DEVICE = "${BT}x2/BtDeviceActivity;"
internal const val IR_CHECK = "${IR}IrCheckCodeActivity;"
internal const val EMITTER = "${IR}IREmitterSettingsEActivity;"
internal const val LEARN_TYPE = "${LEARN}LearnChooseTypeActivity;"
internal const val SHARE = "${X}ui/activity/share/ShareCodeActivity;"
internal const val TEC_TEST = "${TEC}TecTestActivity;"
internal const val DECODE = "api/decode_keys/"
private const val URLS = "Lwww/thl/mvp/base/Urls;"
private const val GET = "$GO->get($STRING)Lcom/lzy/okgo/request/GetRequest;"
private const val POST = "$GO->post($STRING)Lcom/lzy/okgo/request/PostRequest;"

internal fun applyCatalogues() {
    bindAdapter()
    fixedRequests()
    remoteRequests()
    gateMatching()
    downloads()
    repair()
}

/** Match endpoint -> typed request builder -> dispatch in each arm, in order. */
internal fun MutableMethod.dispatches(vararg endpoints: String): List<Int> {
    val calls = sites(EXECUTE)
    check(calls.size == endpoints.size) {
        "Catalogues: $this expected ${endpoints.size} dispatches, found ${calls.size}"
    }
    var start = 0
    for ((i, endpoint) in endpoints.withIndex()) {
        val end = calls[i]
        val get = endpoint == DECODE || endpoint == "GetServerTimestamp"
        val builder = sites(if (get) GET else POST).filter { it in start until end }
            .unique("$this: $endpoint builder")
        if (definingClass != REMOTE) {
            for (name in endpoint.split('|')) {
                val anchor = if (name == DECODE) {
                    code.indices.filter { (code[it].ref as? StringReference)?.string?.endsWith(DECODE) == true }
                        .unique("$this: decode endpoint")
                } else site("$URLS->$name:$STRING")
                check(anchor in start until builder &&
                    (get || (code[anchor].opcode == Opcode.SGET_OBJECT && code[anchor].a == code[builder].args.single()))
                ) { "Catalogues: $this unexpected $name request source" }
            }
        }
        check(code[builder].opcode == Opcode.INVOKE_STATIC && code[end].opcode == Opcode.INVOKE_VIRTUAL)
        start = end + 1
    }
    return calls
}

private fun MutableMethod.fixed(feature: String, vararg endpoints: String) {
    val wrapper = if (feature == "bt") "executeBt" else "executeIr"
    for (index in dispatches(*endpoints)) {
        val (request, callback) = code[index].args
        replaceInstruction(index, "invoke-static {v$request, v$callback}, $CAT->$wrapper($REQUEST$CALLBACK)V")
    }
}

private fun fixedRequests() {
    for ((screen, url) in listOf(BT_BRANDS to "GETBRANDSBYTYPE", BT_DEVICE to "GETBT")) {
        method(screen, INIT).apply {
            fixed("bt", url)
            active("bt")
        }
    }
    method("LoOOO00Oo;", "OooO00o($ACTIVITY${X}bean/BrandBean;)V").apply {
        fixed("bt", "GETBTCODEID")
        gate(0, "bt", "p1")
    }
    method("Ld30;", "OooO00o()V").apply {
        fixed("ir", "GETALLBRANDS|GETALLXBRANDS")
        check(classDefBy(definingClass).superclass == "Lpl0;")
        before(0, """
            invoke-virtual {p0}, Lpl0;->getV()Lpj;
            move-result-object t0
            check-cast t0, ${IR}SelectBrandActivity;
            const-string t1, "ir"
            invoke-static {t0, t1}, $CAT->active($ACTIVITY$STRING)Z
            move-result t1
            if-nez t1, :allowed
            return-void
            :allowed
        """)
    }
    for ((screen, urls) in listOf(
        "${IR}SelectModelActivity;" to arrayOf("GETALLMODELS"),
        "${IR}IrTestChooseTypeActivity;" to arrayOf("GETTYPESBYBRANDID"),
        IR_CHECK to arrayOf(DECODE, "GETCODEMSG"),
        SHARE to arrayOf("GETTYPES", "GETALLBRANDS"),
    )) {
        method(screen, INIT).apply {
            fixed("ir", *urls)
            active("ir")
        }
    }
    method(LEARN_TYPE, INIT).apply {
        fixed("ir", "GETTYPES")
        offlineLearning()
    }
    method("${X}utils/DialogUtils;", "showTypesDialog($ACTIVITY${X}utils/DialogUtils\$OptionsSelectListener;)V").apply {
        fixed("ir", "GETTYPES")
        gate(0, "ir", "p0")
    }
    method("Lh50;", CLICK).guardNavigation(SHARE, "ir")
    for (picker in listOf("SelectDeviceMethodActivity", "SelectDeviceMethod2Activity")) {
        method("$IR$picker;", CLICK).apply {
            destination(LEARN_TYPE)
            guardNavigation("${IR}SelectBrandActivity;", "ir")
            guardNavigation("${TEC}ChooseRegionActivity;", "ir")
        }
    }
    method("${ADD}SelectDeviceTypeActivity;", CLICK).apply {
        guardNavigation(BT_BRANDS, "bt")
        guardNavigation(BT_DEVICE, "bt")
    }
}

private fun remoteRequests() {
    val search = "InteractiveSearch($ACTIVITY$STRING$TEC_CB)V"
    val prepare = "PrepareInteractiveSearch($ACTIVITY$TEC_CB)V"
    val master = "GetMasterKey(${ACTIVITY}Z$TEC_CB)V"
    val loaders = mapOf("ChooseRegion" to "Region", "ChooseDeviceType" to "Device", "ChooseBrand" to "Brand")
    for ((screen, kind) in loaders) {
        val signature = "GetSupported$kind($TEC_CB)V"
        method(REMOTE, signature).fixed("ir", "GetSupported$kind")
        method("$TEC${screen}Activity;", INIT).apply {
            site("$REMOTE->$signature")
            active("ir")
        }
    }
    for (signature in listOf(master, search, prepare, "GetServerTimestamp()V", "UserRegister($STRING$STRING$STRING)V")) {
        method(REMOTE, signature).fixed("ir", signature.substringBefore('('))
    }
    method(TEC_TEST, INIT).apply {
        site("$REMOTE->$search")
        active("ir")
    }
    fun MutableMethod.guardCalls(signature: String, expected: Int = 1, late: Boolean = false) {
        val calls = sites("$REMOTE->$signature")
        check(calls.size == expected) { "Catalogues: $this -> $signature expected $expected, found ${calls.size}" }
        for (index in calls.asReversed()) gate(index, "ir", "v${code[index].args.first()}", late)
    }
    method(TEC_TEST, CLICK).guardCalls(search)
    method("Laa0;", CLICK).guardCalls(search, expected = 2) // both choices share the listener
    method("Lo50;", CLICK).guardCalls(prepare)
    method("Lo000O00O;", CLICK).guardCalls(master)
    method("Li20;", "onSuccess($OBJ)V").guardCalls(master, late = true)
}
