package app.morphe.patches.miuicamera

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patches.miuicamera.MiuiCameraCompatibility.MIUI_CAMERA
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

// ============================================================================
// Roda a câmera da Xiaomi em aparelhos que não são Xiaomi. Versão 6.7.000500.0 (670005000).
//
// O que a análise estática do dex mostrou:
//  - O app JÁ tem um caminho "outros aparelhos": Av.c.k() procura a classe de configuração do
//    aparelho (com.mi.device.<codinome>); se não achar e NÃO for MIUI, cai em C1259 (config
//    genérica, o4() = false) e a fábrica x6.f escolhe o adaptador "Common" (C7569c), que só usa
//    LENS_FACING (primeiro BACK = principal, primeiro FRONT = frontal). Por isso o miolo do patch
//    é PEQUENO: remover suposições de "região China" via defaults do funil de sysprops.
//  - Toda leitura de propriedade de sistema "customizada" passa por UM funil: Vr.g (reflexão em
//    android.os.SystemProperties). Aqui o valor padrão (2º parâmetro) de b/c/e/f é trocado por um
//    valor "de compatibilidade" quando a chave está na tabela da extensão. Como é só o padrão, uma
//    propriedade que o aparelho realmente tenha (ex.: um Xiaomi de verdade) continua valendo.
//    Vr.g.d chama Vr.g.b por dentro, então já fica coberta.
//  - NÃO se deve forjar ro.mi.os.version.code / ro.miui.ui.version.code: Fe.c.t() (que lê essas
//    chaves direto em android.os.SystemProperties, fora do funil) decide se o app usa as APIs ocultas
//    do Camera2 (CameraMetadataNative.getAllVendorKeys / setupGlobalVendorTagDescriptor). Fora do
//    Xiaomi elas não existem; com t() == false o app usa a API pública
//    (getAvailableCaptureRequestKeys). Forjar a chave só pelo funil deixaria os dois lados
//    inconsistentes.
//  - Cada chave pedida é registrada UMA vez no logcat (tag MiuiCamPort), para depuração por adb.
//
// Compatibilidade de plataforma (provado no Moto G6 Play, Android 13/API 33):
//  - O app (targetSdk 36) chama java.util.stream.Stream.toList() (Java 16) em caminhos de
//    startup (ex.: j6.f.d via asyncInflater) — NoSuchMethodError em API < 34. Este patch
//    reescreve TODAS as chamadas invoke-interface para Stream.toList() para a extensão
//    StreamCompat (collect(Collectors.toList()), equivalente desde a API 24). O move-result
//    seguinte não muda (o retorno continua List).
//  - Painel de beleza (fragment.Y.initView): em modo Retrato com a câmera traseira, sem a
//    tag de vendor da Xiaomi (C4745g.c2 = false no Moto), ComponentRunningShine adiciona o
//    item "1" (beleza 3D v1, j0.w()). A switch de Y não tem case "1" e BeautyUtils.e("1")
//    é false (só cenas HAL nomeadas), então o default lançava
//    RuntimeException("unknown beauty type: 1") e matava o app ao tocar no ícone de pessoa.
//    O patch tem quatro camadas: (1) filtra tipos numéricos sem case na lista gravada por
//    ComponentRunningShine.f0 (BeautyCompat), mantendo lista de dados e de fragmentos
//    alinhadas por índice (Y.mt assume esse alinhamento — sem ele, get(0) em lista vazia);
//    (2) troca o if-eqz do e(str) em Y.initView por salto para o fim do loop, como rede
//    para qualquer produtor que escape do filtro; (3) Y.getHeight() retorna 0 quando a
//    lista filtrada fica vazia, em vez de dereferenciar w(currentItem) sem itens;
//    (4) o adapter h.w(pos) retorna null fora da faixa e o callback de animação do painel
//    é pulado sem fragmento atual — vários callers de Y assumem lista não-vazia
//    (getHeight, onContainerAnimationUpdate, Hh). (Goto dentro do bloco de throw não
//    funciona: alvos de branch são rebasados para além da instrução inserida, e no athrow
//    o registrador do `this` já foi sobrescrito pela RuntimeException — VerifyError e
//    throw persistente, ambos vistos no aparelho.)
//
// Descritores: Vr.g.b(String,String)String; c(String,Z)Z; e(String,I)I; f(String,J)J, todos
// "public static" com .locals 4 (conferido no smali/jadx). Inserir no índice 0 só reescreve o
// parâmetro padrão, sem registrador extra, sem rótulo e sem mexer nos blocos try/catch.
// ============================================================================

private const val PROPS = "Lapp/morphe/extension/miuicamera/PortProps;"
private const val STREAM_COMPAT = "Lapp/morphe/extension/miuicamera/StreamCompat;"
private const val CANVAS_COMPAT = "Lapp/morphe/extension/miuicamera/CanvasCompat;"
private const val SAFE_KEYS = "Lapp/morphe/extension/miuicamera/SafeKeys;"
private const val CAM_PROFILE_COMPAT = "Lapp/morphe/extension/miuicamera/CamProfileCompat;"
private const val BEAUTY_COMPAT = "Lapp/morphe/extension/miuicamera/BeautyCompat;"
private const val CHARS = "Landroid/hardware/camera2/CameraCharacteristics;"
private const val CHARS_KEY = "Landroid/hardware/camera2/CameraCharacteristics\$Key;"
private const val SYSPROPS_HELPER = "LVr/g;"
private const val STR = "Ljava/lang/String;"
private const val STREAM = "Ljava/util/stream/Stream;"
private const val LIST = "Ljava/util/List;"

private object PropStringFingerprint : Fingerprint(
    definingClass = SYSPROPS_HELPER,
    name = "b",
    returnType = STR,
    parameters = listOf(STR, STR),
)

private object PropBooleanFingerprint : Fingerprint(
    definingClass = SYSPROPS_HELPER,
    name = "c",
    returnType = "Z",
    parameters = listOf(STR, "Z"),
)

private object PropIntFingerprint : Fingerprint(
    definingClass = SYSPROPS_HELPER,
    name = "e",
    returnType = "I",
    parameters = listOf(STR, "I"),
)

private object PropLongFingerprint : Fingerprint(
    definingClass = SYSPROPS_HELPER,
    name = "f",
    returnType = "J",
    parameters = listOf(STR, "J"),
)

// Beauty panel (class name is not obfuscated in this build). The unknown-type throw lives
// in its initView switch default; see the header comment.
private object BeautyInitViewFingerprint : Fingerprint(
    definingClass = "Lcom/android/camera/fragment/Y;",
    name = "initView",
    returnType = "V",
    parameters = listOf("Landroid/view/View;"),
)

// ComponentRunningShine.f0(mode, items, selected): stores the panel's item list.
// Filtering here keeps that list index-aligned with the fragments Y.initView builds.
private object ShineSetItemsFingerprint : Fingerprint(
    definingClass = "Lw2/j0;",
    name = "f0",
    returnType = "V",
    parameters = listOf("I", "Ljava/util/List;", STR),
)

// Y.getHeight() dereferences adapter.w(currentItem) whenever the adapter exists; with
// every type filtered out the fragment list is empty and w(0) throws. registers=4,
// ins=1 (this=v3), so v0 is a free local at entry.
private object BeautyGetHeightFingerprint : Fingerprint(
    definingClass = "Lcom/android/camera/fragment/Y;",
    name = "getHeight",
    returnType = "I",
    parameters = listOf(),
)

// Pager adapter get(pos): jadx C3423h.w is dex h.w (confirmed in stack traces).
private object BeautyAdapterGetFingerprint : Fingerprint(
    definingClass = "Lcom/android/camera/fragment/h;",
    name = "w",
    returnType = "Landroidx/fragment/app/Fragment;",
    parameters = listOf("I"),
)

private object BeautyAnimUpdateFingerprint : Fingerprint(
    definingClass = "Lcom/android/camera/fragment/Y;",
    name = "onContainerAnimationUpdate",
    returnType = "V",
    parameters = listOf("I", "I"),
)

private fun Method.instrList() = implementation?.instructions?.toList().orEmpty()

private fun Instruction.streamToListReplacement(): String? {
    if (opcode != Opcode.INVOKE_INTERFACE && opcode != Opcode.INVOKE_INTERFACE_RANGE) return null
    val ref = (this as? ReferenceInstruction)?.reference as? MethodReference ?: return null
    if (ref.definingClass != STREAM || ref.name != "toList" ||
        ref.parameterTypes.isNotEmpty() || ref.returnType != LIST
    ) {
        return null
    }
    return if (this is RegisterRangeInstruction) {
        val first = startRegister
        "invoke-static/range { v$first .. v$first }, $STREAM_COMPAT->toList($STREAM)$LIST"
    } else {
        val five = this as FiveRegisterInstruction
        "invoke-static { v${five.registerC} }, $STREAM_COMPAT->toList($STREAM)$LIST"
    }
}

private fun Instruction.safeCharsGetReplacement(): String? {
    if (opcode != Opcode.INVOKE_VIRTUAL && opcode != Opcode.INVOKE_VIRTUAL_RANGE) return null
    val ref = (this as? ReferenceInstruction)?.reference as? MethodReference ?: return null
    if (ref.definingClass != CHARS || ref.name != "get" ||
        ref.parameterTypes.size != 1 || ref.parameterTypes[0].toString() != CHARS_KEY
    ) {
        return null
    }
    return if (this is RegisterRangeInstruction) {
        val first = startRegister
        "invoke-static/range { v$first .. v${first + 1} }, $SAFE_KEYS->get($CHARS$CHARS_KEY)Ljava/lang/Object;"
    } else {
        val five = this as FiveRegisterInstruction
        "invoke-static { v${five.registerC}, v${five.registerD} }, $SAFE_KEYS->get($CHARS$CHARS_KEY)Ljava/lang/Object;"
    }
}

private fun Instruction.camProfileReplacement(): String? {
    if (opcode != Opcode.INVOKE_STATIC && opcode != Opcode.INVOKE_STATIC_RANGE) return null
    val ref = (this as? ReferenceInstruction)?.reference as? MethodReference ?: return null
    if (ref.definingClass != "Landroid/media/CamcorderProfile;") return null
    val params = ref.parameterTypes.map { it.toString() }
    val helper = when {
        ref.name == "hasProfile" && params == listOf("I", "I") && ref.returnType == "Z" -> "hasProfile"
        ref.name == "get" && params == listOf("I", "I") &&
            ref.returnType == "Landroid/media/CamcorderProfile;" -> "get"
        ref.name == "get" && params == listOf("I") &&
            ref.returnType == "Landroid/media/CamcorderProfile;" -> "get1"
        else -> return null
    }
    val suffix = if (helper == "get1") "(I)Landroid/media/CamcorderProfile;" else "(II)Landroid/media/CamcorderProfile;"
    val sig = if (helper == "hasProfile") "(II)Z" else suffix
    return if (this is RegisterRangeInstruction) {
        val first = startRegister
        val last = if (helper == "get1") first else first + 1
        "invoke-static/range { v$first .. v$last }, $CAM_PROFILE_COMPAT->$helper$sig"
    } else {
        val five = this as FiveRegisterInstruction
        if (helper == "get1") {
            "invoke-static { v${five.registerC} }, $CAM_PROFILE_COMPAT->$helper$sig"
        } else {
            "invoke-static { v${five.registerC}, v${five.registerD} }, $CAM_PROFILE_COMPAT->$helper$sig"
        }
    }
}

@Suppress("unused")
val miuiCameraPortToOtherPhonesPatch = bytecodePatch(
    name = "Run on any phone",
    description = "Lets the Xiaomi camera app run on phones that are not made by Xiaomi.",
    default = true,
) {
    compatibleWith(MIUI_CAMERA)
    extendWith("extensions/extension.mpe")

    execute {
        PropStringFingerprint.method.addInstructions(
            0,
            """
                invoke-static {p0, p1}, $PROPS->str(${STR}${STR})$STR
                move-result-object p1
            """,
        )
        PropBooleanFingerprint.method.addInstructions(
            0,
            """
                invoke-static {p0, p1}, $PROPS->bool(${STR}Z)Z
                move-result p1
            """,
        )
        PropIntFingerprint.method.addInstructions(
            0,
            """
                invoke-static {p0, p1}, $PROPS->integer(${STR}I)I
                move-result p1
            """,
        )
        PropLongFingerprint.method.addInstructions(
            0,
            """
                invoke-static {p0, p1, p2}, $PROPS->lng(${STR}J)J
                move-result-wide p1
            """,
        )

        // Beauty panel, source filter: drop numeric types Y.initView has no case for
        // (e.g. "1") from the stored item list, keeping data/fragment indexes aligned.
        // f0 is an instance method: p0=this, p1=mode, p2=list, p3=selected.
        ShineSetItemsFingerprint.method.addInstructions(
            0,
            """
                invoke-static {p2}, $BEAUTY_COMPAT->filterItems(Ljava/util/List;)Ljava/util/List;
                move-result-object p2
            """,
        )

        // Beauty panel, empty-list guard: getHeight() must not dereference w(currentItem)
        // when every type was filtered out. Null adapter keeps the original path (which
        // already returns 0 for it); count==0 returns 0 here.
        BeautyGetHeightFingerprint.method.apply {
            addInstructionsWithLabels(
                0,
                """
                    iget-object v0, p0, Lcom/android/camera/fragment/Y;->k:Lcom/android/camera/fragment/h;
                    if-eqz v0, :morphe_beauty_orig
                    invoke-virtual {v0}, Lcom/android/camera/fragment/h;->getItemCount()I
                    move-result v0
                    if-gtz v0, :morphe_beauty_orig
                    return v0
                """.trimIndent(),
                ExternalLabel("morphe_beauty_orig", getInstruction(0)),
            )
        }

        // Beauty panel, adapter guard: h.w(pos) returns null out of range instead of
        // throwing IndexOutOfBounds (several Y callers already null/instanceof-check the
        // result; the two that dereference unguarded are getHeight above and the
        // animation callback below). The inserted return makes the original body dead
        // code, which still verifies coherently.
        BeautyAdapterGetFingerprint.method.addInstructions(
            0,
            """
                invoke-static {p0, p1}, $BEAUTY_COMPAT->fragmentAt(Ljava/lang/Object;I)Ljava/lang/Object;
                move-result-object v0
                check-cast v0, Landroidx/fragment/app/Fragment;
                return-object v0
            """.trimIndent(),
        )

        // Beauty panel, animation guard: skip the callback when there is no current
        // fragment (empty filtered list). registers=4, ins=3 (this=v1), so v0 is a free
        // local at entry; present-fragment flow falls through to the original body.
        BeautyAnimUpdateFingerprint.method.apply {
            addInstructionsWithLabels(
                0,
                """
                    invoke-static {p0}, $BEAUTY_COMPAT->hasCurrentFragment(Ljava/lang/Object;)Z
                    move-result v0
                    if-nez v0, :morphe_beauty_orig2
                    return-void
                """.trimIndent(),
                ExternalLabel("morphe_beauty_orig2", getInstruction(0)),
            )
        }

        // Beauty panel: skip unknown beauty types instead of throwing (see header).
        // Layout in this build (dexdump): if-eqz on the BeautyUtils.e() result branches to
        // the throw block (which clobbers the `this` register with the RuntimeException);
        // the fall-through is the default-case List.add followed by goto/16 to the loop
        // tail. Replacing that if with if-eqz -> loop tail (and nop-ing the original) sends
        // unknown types straight to the loop tail with registers untouched; known HAL
        // scenes fall through to the add as before. A goto placed inside the throw block
        // does not work: branch targets rebase past inserted instructions, and by the
        // athrow the clobbered registers fail ART verification at the merge (both observed
        // on device).
        BeautyInitViewFingerprint.method.apply {
            val instructions = instrList()
            val stringIndex = instructions.indexOfFirst { instr ->
                ((instr as? ReferenceInstruction)?.reference as? StringReference)
                    ?.string?.startsWith("unknown beauty type") == true
            }
            if (stringIndex < 0) {
                throw PatchException("Xiaomi Camera: beauty unknown-type string not found in Y.initView (wrong app version?)")
            }
            val athrowIndex = (stringIndex + 1 until minOf(instructions.size, stringIndex + 13))
                .firstOrNull { instructions[it].opcode == Opcode.THROW }
                ?: throw PatchException("Xiaomi Camera: athrow not found after beauty unknown-type string")
            // Locate the BeautyUtils.e(str) call just before the throw string, then the
            // if-eqz on its result. Fall-through after that if is the default-case
            // ArrayList.add, followed by an unconditional goto to the loop tail: that
            // goto's target is where unknown types must land.
            val eInvokeIndex = (maxOf(0, stringIndex - 40) until stringIndex).lastOrNull { instr ->
                val ref = (instructions[instr] as? ReferenceInstruction)?.reference as? MethodReference
                ref != null && ref.definingClass == "LF1/p0;" && ref.name == "e" &&
                    ref.parameterTypes.map { it.toString() } == listOf(STR) && ref.returnType == "Z"
            } ?: throw PatchException("Xiaomi Camera: BeautyUtils.e() call not found before beauty string at $stringIndex")
            val condIndex = eInvokeIndex + 2
            val cond = instructions.getOrNull(condIndex)
            val condReg = (cond as? OneRegisterInstruction)?.registerA
            val addIndex = condIndex + 1
            val addRef = (instructions.getOrNull(addIndex) as? ReferenceInstruction)?.reference as? MethodReference
            val gotoIndex = addIndex + 1
            val gotoInstr = instructions.getOrNull(gotoIndex)
            if (cond?.opcode != Opcode.IF_EQZ || condReg == null ||
                addRef == null || addRef.name != "add" ||
                (addRef.definingClass != LIST && addRef.definingClass != "Ljava/util/ArrayList;") ||
                gotoInstr?.opcode !in setOf(Opcode.GOTO, Opcode.GOTO_16, Opcode.GOTO_32)
            ) {
                throw PatchException(
                    "Xiaomi Camera: unexpected beauty block shape (e=$eInvokeIndex, condOpcode=${cond?.opcode}, " +
                        "add=${addRef?.definingClass}->${addRef?.name}, gotoOpcode=${gotoInstr?.opcode})"
                )
            }
            // Resolve the goto's target instruction index via code-unit addresses.
            val gotoOffset = (gotoInstr as? OffsetInstruction)?.codeOffset
                ?: throw PatchException("Xiaomi Camera: beauty goto has no code offset")
            var addr = 0
            var gotoAddr = -1
            for (i in 0 until gotoIndex) {
                addr += instructions[i].codeUnits
            }
            gotoAddr = addr
            val targetAddr = gotoAddr + gotoOffset
            var targetIndex = -1
            addr = 0
            for (i in instructions.indices) {
                if (addr == targetAddr) {
                    targetIndex = i
                    break
                }
                addr += instructions[i].codeUnits
            }
            if (targetIndex < 0 || !(condIndex < athrowIndex && athrowIndex < targetIndex)) {
                throw PatchException(
                    "Xiaomi Camera: beauty loop-tail target not found (throw=$athrowIndex, targetAddr=$targetAddr)"
                )
            }
            // Insert if-eqz -> loop tail at the original if's slot, then nop the original
            // (now shifted by the one inserted instruction). e(str)==false jumps straight
            // to the loop tail with registers untouched; e(str)==true falls through the
            // nop to the add, exactly as before.
            addInstructionsWithLabels(
                condIndex,
                "if-eqz v$condReg, :morphe_skip_unknown_beauty",
                ExternalLabel("morphe_skip_unknown_beauty", getInstruction(targetIndex)),
            )
            replaceInstruction(condIndex + 1, "nop")
        }

        // Stream.toList() does not exist below API 34: rewrite every call site to the
        // extension (same pattern as the universal screenshot patch: collect targets first,
        // rewrite back-to-front into the mutable copies).
        val targets = mutableListOf<Pair<String, Method>>()
        var sites = 0
        classDefForEach { classDef ->
            if (classDef.type.startsWith("Lapp/morphe/extension/miuicamera/")) return@classDefForEach
            classDef.methods.forEach { method ->
                val hits = method.instrList().count { it.streamToListReplacement() != null }
                if (hits > 0) {
                    targets += classDef.type to method
                    sites += hits
                }
            }
        }
        if (sites == 0) {
            throw PatchException("Xiaomi Camera: no Stream.toList() call sites found (wrong app version?)")
        }
        targets.forEach { (type, original) ->
            val mutable = mutableClassDefBy(type).methods.first {
                it.name == original.name && it.returnType == original.returnType &&
                    it.parameterTypes == original.parameterTypes
            }
            val instructions = mutable.instrList()
            for (index in instructions.indices.reversed()) {
                val replacement = instructions[index].streamToListReplacement() ?: continue
                mutable.replaceInstruction(index, replacement)
            }
        }

        // The camera resolves CameraCharacteristics constants by reflection (p133dq.a);
        // on stock Android 13 those fields do not exist, the Key objects stay null, and
        // characteristics.get(nullKey) NPEs inside Camera2DataContainer init. Rewrite every
        // CameraCharacteristics.get(Key) call to the null-safe extension helper (callers
        // already null-check the result, as get() returns null for absent keys anyway).
        val safeTargets = mutableListOf<Pair<String, Method>>()
        var safeSites = 0
        classDefForEach { classDef ->
            if (classDef.type.startsWith("Lapp/morphe/extension/miuicamera/")) return@classDefForEach
            classDef.methods.forEach { method ->
                val hits = method.instrList().count { it.safeCharsGetReplacement() != null }
                if (hits > 0) {
                    safeTargets += classDef.type to method
                    safeSites += hits
                }
            }
        }
        if (safeSites == 0) {
            throw PatchException("Xiaomi Camera: no CameraCharacteristics.get(Key) call sites found (wrong app version?)")
        }
        safeTargets.forEach { (type, original) ->
            val mutable = mutableClassDefBy(type).methods.first {
                it.name == original.name && it.returnType == original.returnType &&
                    it.parameterTypes == original.parameterTypes
            }
            val instructions = mutable.instrList()
            for (index in instructions.indices.reversed()) {
                val replacement = instructions[index].safeCharsGetReplacement() ?: continue
                mutable.replaceInstruction(index, replacement)
            }
        }

        // CamcorderProfile.hasProfile(cameraId, quality) is called with Xiaomi-private
        // quality constants / logical camera ids; on stock Android the native
        // MediaProfiles implementation segfaults for such values (observed entering
        // short-video mode on LineageOS). Route every call through the extension helper,
        // which logs each pair and blocks out-of-public-range values.
        val profileTargets = mutableListOf<Pair<String, Method>>()
        var profileSites = 0
        classDefForEach { classDef ->
            if (classDef.type.startsWith("Lapp/morphe/extension/miuicamera/")) return@classDefForEach
            classDef.methods.forEach { method ->
                val hits = method.instrList().count { it.camProfileReplacement() != null }
                if (hits > 0) {
                    profileTargets += classDef.type to method
                    profileSites += hits
                }
            }
        }
        if (profileSites == 0) {
            throw PatchException("Xiaomi Camera: no CamcorderProfile.hasProfile call sites found (wrong app version?)")
        }
        profileTargets.forEach { (type, original) ->
            val mutable = mutableClassDefBy(type).methods.first {
                it.name == original.name && it.returnType == original.returnType &&
                    it.parameterTypes == original.parameterTypes
            }
            val instructions = mutable.instrList()
            for (index in instructions.indices.reversed()) {
                val replacement = instructions[index].camProfileReplacement() ?: continue
                mutable.replaceInstruction(index, replacement)
            }
        }

        // MIUI-only hidden Canvas methods (Canvas.saveUnclippedLayer /
        // restoreUnclippedLayer(count, Paint)) do not exist on stock Android; the
        // SideFading layouts resolve them by reflection (lazy Methods in
        // com.android.camera.ui.b$b) and crash in dispatchDraw with
        // NoSuchMethodException. Replace each reflective Method.invoke(canvas, args) call
        // site inside those dispatchDraw methods with a direct extension call that unpacks
        // the same boxed args array. A save's result is cast to Integer (the save count)
        // right after the invoke; a restore's result is discarded — that tells them apart.
        val fadingClasses = setOf(
            "Lcom/android/camera/ui/SideFadingLayout;",
            "Lcom/android/camera/ui/SideFadingSpringBackLayout;",
            "Lcom/android/camera/ui/SideFadingMiuiRecyclerView;",
        )
        val fadingTargets = mutableListOf<Pair<String, Method>>()
        classDefForEach { classDef ->
            if (classDef.type !in fadingClasses) return@classDefForEach
            classDef.methods.forEach { method ->
                if (method.name == "dispatchDraw" &&
                    method.parameterTypes == listOf("Landroid/graphics/Canvas;") &&
                    method.returnType == "V"
                ) {
                    fadingTargets += classDef.type to method
                }
            }
        }
        if (fadingTargets.size != fadingClasses.size) {
            throw PatchException(
                "Xiaomi Camera: expected dispatchDraw in ${fadingClasses.size} SideFading classes, " +
                    "found ${fadingTargets.map { it.first }.distinct()}"
            )
        }
        var saves = 0
        var restores = 0
        fadingTargets.forEach { (type, original) ->
            val mutable = mutableClassDefBy(type).methods.first {
                it.name == original.name && it.returnType == original.returnType &&
                    it.parameterTypes == original.parameterTypes
            }
            val instructions = mutable.instrList()
            var getters = 0
            for (index in instructions.indices.reversed()) {
                val instr = instructions[index]
                val ref = (instr as? ReferenceInstruction)?.reference as? MethodReference
                if (ref != null && ref.definingClass == "Lcom/android/camera/ui/b\$b;" &&
                    (ref.name == "a" || ref.name == "b") &&
                    ref.returnType == "Ljava/lang/reflect/Method;"
                ) {
                    // Evaluating this getter triggers the lazy reflective lookup of the hidden
                    // Canvas method, which throws on stock Android before the invoke is reached.
                    mutable.replaceInstruction(
                        index,
                        "invoke-static {}, $CANVAS_COMPAT->unusedMethod()Ljava/lang/Object;",
                    )
                    getters++
                    continue
                }
                if (ref == null || ref.definingClass != "Ljava/lang/reflect/Method;" ||
                    ref.name != "invoke"
                ) {
                    continue
                }
                // A save's result is cast to Integer (the save count); a restore's result is
                // discarded. That is the reliable discriminator in these methods.
                val isSave = (index + 1 until minOf(instructions.size, index + 6)).any { j ->
                    val next = instructions[j]
                    next.opcode == Opcode.CHECK_CAST &&
                        ((next as? ReferenceInstruction)?.reference as? TypeReference)?.type ==
                        "Ljava/lang/Integer;"
                }
                val helper = if (isSave) {
                    saves++
                    "saveUnclippedLayer"
                } else {
                    restores++
                    "restoreUnclippedLayer"
                }
                val call = if (instr is RegisterRangeInstruction) {
                    val first = instr.startRegister + 1
                    "invoke-static/range { v$first .. v${first + 1} }, " +
                        "$CANVAS_COMPAT->$helper(Landroid/graphics/Canvas;[Ljava/lang/Object;)Ljava/lang/Object;"
                } else {
                    val five = instr as FiveRegisterInstruction
                    "invoke-static { v${five.registerD}, v${five.registerE} }, " +
                        "$CANVAS_COMPAT->$helper(Landroid/graphics/Canvas;[Ljava/lang/Object;)Ljava/lang/Object;"
                }
                mutable.replaceInstruction(index, call)
            }
            if (getters == 0) {
                throw PatchException("Xiaomi Camera: no reflective Method getters in $type.dispatchDraw")
            }
        }
        if (saves == 0 || restores == 0) {
            throw PatchException("Xiaomi Camera: reflective Canvas layer calls not fully found (saves=$saves, restores=$restores)")
        }
    }
}
