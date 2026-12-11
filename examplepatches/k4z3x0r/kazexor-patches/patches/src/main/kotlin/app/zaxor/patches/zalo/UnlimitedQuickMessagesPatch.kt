/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.patches.zalo

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.literal
import app.morphe.patcher.string
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

// Config key of the quick-message count limit (hrn.QUICK_MESSAGE_MAX_COUNT). Compile-time constant, so it is
// inlined as a const-string at every reader; this string is the stable anchor across obfuscation changes.
private const val QUICK_MESSAGE_MAX_COUNT_KEY = "QUICK_MESSAGE_MAX_COUNT"

private const val QUICK_MESSAGE_FEATURE_ENABLE_KEY = "QUICK_MESSAGE_FEATURE_ENABLE"

private const val UNLIMITED = "0x7fffffff"

// Local-only quick messages: the app's own create / update / delete / sync requests are located by their
// RequestPacket command ids (2086 create, 2087 update, 2088 delete, 2085 sync) and replaced by local work.
private object QuickMessageCreateFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "Ljava/lang/String;", "L"),
    filters = listOf(string("attachment"), string("sessionId"), literal(2086)),
)

private object QuickMessageUpdateFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("J", "L", "L"),
    filters = listOf(literal(2087)),
)

private object QuickMessageDeleteFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("J", "Ljava/lang/String;"),
    filters = listOf(literal(2088)),
)

private object QuickMessageSyncFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("J"),
    filters = listOf(literal(2085)),
)

private enum class SiteKind {
    /** No-arg method returning I whose body is the limit getter (both account branches): return unlimited. */
    LIMIT_GETTER,

    /** No-arg method returning Z that is the "list is full" check: never full. */
    FULL_CHECK,

    /** No-arg static method returning Z that is the feature-enabled gate (both branches): always true. */
    FEATURE_GATE,

    /** Larger method (display only): override the move-result of the non-business branch. */
    MOVE_RESULT,
}

private data class QuickMessageSite(
    val method: MutableMethod,
    val kind: SiteKind,
    val moveResultIndex: Int = -1,
    val register: Int = -1,
)

internal val unlimitedQuickMessagesPatch = patch {
    compatibleWith(ZALO_COMPATIBILITY)

    dependsOn(nativeSignaturePatch)
    extendWith(ZALO_EXTENSION_FILE)

    execute {
        registerApplied(PatchId.UNLIMITED_QUICK_MESSAGES)
        val sites = mutableListOf<QuickMessageSite>()

        fun mutableOf(classDef: com.android.tools.smali.dexlib2.iface.ClassDef, original: com.android.tools.smali.dexlib2.iface.Method) =
            mutableClassDefBy(classDef).methods.single {
                it.name == original.name &&
                    it.parameterTypes == original.parameterTypes &&
                    it.returnType == original.returnType
            }

        classDefForEach { classDef ->
            classDef.methods.forEach { original ->
                val instructions = original.implementation?.instructions?.toList() ?: return@forEach
                val noArgs = original.parameterTypes.isEmpty()

                instructions.forEachIndexed { index, instruction ->
                    if (instruction.opcode != Opcode.CONST_STRING) return@forEachIndexed
                    val key = (instruction as? ReferenceInstruction)?.reference.toString()

                    if (key == QUICK_MESSAGE_FEATURE_ENABLE_KEY) {
                        // ks10.d(): static ()Z, non-business: cfj.s(...), business: map.get(uid) >= 1.
                        if (noArgs && original.returnType == "Z" &&
                            AccessFlags.STATIC.isSet(original.accessFlags)
                        ) {
                            sites.add(QuickMessageSite(mutableOf(classDef, original), SiteKind.FEATURE_GATE))
                        }
                        return@forEachIndexed
                    }
                    if (key != QUICK_MESSAGE_MAX_COUNT_KEY) return@forEachIndexed

                    // Limit getter / full check: whole method is replaced so the business branch is covered too.
                    if (noArgs && original.returnType == "I") {
                        sites.add(QuickMessageSite(mutableOf(classDef, original), SiteKind.LIMIT_GETTER))
                        return@forEachIndexed
                    }
                    if (noArgs && original.returnType == "Z") {
                        sites.add(QuickMessageSite(mutableOf(classDef, original), SiteKind.FULL_CHECK))
                        return@forEachIndexed
                    }

                    // Reader: const-string KEY; ... invoke-static Lcfj;->t(ILjava/lang/String;Z)I; move-result vX
                    // (the writer calls cfj.s1(...)V and is deliberately skipped by the return-type check).
                    val window = (index + 1..minOf(index + 8, instructions.lastIndex))
                    val invokeIndex = window.firstOrNull { i ->
                        val ref = (instructions[i] as? ReferenceInstruction)?.reference as? MethodReference
                        instructions[i].opcode == Opcode.INVOKE_STATIC && ref != null &&
                            ref.returnType == "I" &&
                            ref.parameterTypes == listOf("I", "Ljava/lang/String;", "Z")
                    } ?: return@forEachIndexed
                    val moveResult = instructions.getOrNull(invokeIndex + 1) ?: return@forEachIndexed
                    if (moveResult.opcode != Opcode.MOVE_RESULT) return@forEachIndexed

                    sites.add(
                        QuickMessageSite(
                            mutableOf(classDef, original), SiteKind.MOVE_RESULT,
                            invokeIndex + 1, (moveResult as OneRegisterInstruction).registerA,
                        ),
                    )
                }
            }
        }

        // 26.11.01: ks10.c() limit getter, zfk.c() full check, ks10.d() feature gate, td2 display (2 sites in one
        // method, jadx duplicates) -> 3 whole-method sites + td2 move-result sites (counted per const-string hit).
        fun count(kind: SiteKind) = sites.count { it.kind == kind }
        check(count(SiteKind.LIMIT_GETTER) == 1) { "Expected 1 limit getter, found ${count(SiteKind.LIMIT_GETTER)}" }
        check(count(SiteKind.FULL_CHECK) == 1) { "Expected 1 full check, found ${count(SiteKind.FULL_CHECK)}" }
        check(count(SiteKind.FEATURE_GATE) == 1) { "Expected 1 feature gate, found ${count(SiteKind.FEATURE_GATE)}" }
        check(count(SiteKind.MOVE_RESULT) >= 1) { "Expected >=1 move-result limit reader, found 0" }

        sites.filter { it.kind != SiteKind.MOVE_RESULT }.forEach { site ->
            val impl = site.method.implementation!!
            // v0 must be a non-parameter register: registerCount minus parameter registers (incl. this) >= 1.
            val paramRegs = site.method.parameterTypes.size +
                if (AccessFlags.STATIC.isSet(site.method.accessFlags)) 0 else 1
            check(impl.registerCount - paramRegs >= 1) { "No free register in ${site.method}" }
            val code = when (site.kind) {
                SiteKind.LIMIT_GETTER -> "const v0, $UNLIMITED\nreturn v0"
                SiteKind.FULL_CHECK -> "const/4 v0, 0x0\nreturn v0"
                else -> "const/4 v0, 0x1\nreturn v0"
            }
            site.method.addInstructions(0, code)
        }

        // Process the later index first so earlier insertions in the same method do not shift it.
        sites.filter { it.kind == SiteKind.MOVE_RESULT }.sortedByDescending { it.moveResultIndex }.forEach { site ->
            site.method.addInstructions(
                site.moveResultIndex + 1,
                "const v${site.register}, $UNLIMITED",
            )
        }

        // ---- Local-only quick messages (bypass the server for create / edit / delete / sync) ----
        // Every obfuscated quick-message class, field, and method is resolved structurally from the
        // four unobfuscated RequestPacket command fingerprints (2085/2086/2087/2088) with zero R8 pins.
        val create = run {
            check(QuickMessageCreateFingerprint.matchAll(1..1).size == 1)
            QuickMessageCreateFingerprint.method
        }
        val update = run {
            check(QuickMessageUpdateFingerprint.matchAll(1..1).size == 1)
            QuickMessageUpdateFingerprint.method
        }
        val delete = run {
            check(QuickMessageDeleteFingerprint.matchAll(1..1).size == 1)
            QuickMessageDeleteFingerprint.method
        }
        val sync = run {
            check(QuickMessageSyncFingerprint.matchAll(1..1).size == 1)
            QuickMessageSyncFingerprint.method
        }

        val viewModelType = create.definingClass
        val requestBuilderType = delete.definingClass
        check(update.definingClass == viewModelType) { "Quick-message create/update owner mismatch: $viewModelType vs ${update.definingClass}" }
        check(sync.definingClass == requestBuilderType) { "Quick-message delete/sync owner mismatch: $requestBuilderType vs ${sync.definingClass}" }
        val attachBaseType = create.parameterTypes[2].toString()
        val itemType = update.parameterTypes[1].toString()
        check(update.parameterTypes[2].toString() == attachBaseType) { "Quick-message attachment base mismatch" }
        check(create.implementation!!.registerCount >= 12 && update.implementation!!.registerCount >= 13)
        check(delete.implementation!!.registerCount >= 9)

        val viewModelCls = classDefBy(viewModelType)
        val hasMediaChangedMethod = viewModelCls.methods.single {
            it.name == "n" && it.parameterTypes.isEmpty() && it.returnType == "Z"
        }

        // Resolve item text & media wrapper classes from item.<init>(J, I, String, TextObj, MediaWrapper, J, J)V.
        val itemCls = classDefBy(itemType)
        val itemCtor = itemCls.methods.single { m ->
            val p = m.parameterTypes.map(CharSequence::toString)
            m.name == "<init>" && m.returnType == "V" && p.size == 7 &&
                p[0] == "J" && p[1] == "I" && p[2] == "Ljava/lang/String;" &&
                p[3].startsWith("L") && p[4].startsWith("L") && p[5] == "J" && p[6] == "J"
        }
        val textObjType = itemCtor.parameterTypes[3].toString()
        val mediaWrapperType = itemCtor.parameterTypes[4].toString()
        val textObjCls = classDefBy(textObjType)
        val textToJsonCandidates = textObjCls.methods.filter {
            it.parameterTypes.isEmpty() && it.returnType == "Lorg/json/JSONObject;"
        }
        val textToJsonMethod = textToJsonCandidates.singleOrNull()
            ?: textToJsonCandidates.single { m ->
                val strings = (m.implementation?.instructions ?: emptyList())
                    .filter { it.opcode == Opcode.CONST_STRING }
                    .mapNotNull { ((it as ReferenceInstruction).reference as? com.android.tools.smali.dexlib2.iface.reference.StringReference)?.string }
                    .toSet()
                "title" in strings && "params" in strings
            }
        val mediaWrapperCls = classDefBy(mediaWrapperType)
        val mediaToJsonCandidates = mediaWrapperCls.methods.filter {
            it.parameterTypes.isEmpty() && it.returnType == "Lorg/json/JSONObject;"
        }
        val mediaToJsonMethod = mediaToJsonCandidates.singleOrNull()
            ?: mediaToJsonCandidates.single { m ->
                val insns = m.implementation?.instructions ?: emptyList()
                val hasPhotoId = insns.any {
                    it.opcode == Opcode.CONST_STRING &&
                        ((it as ReferenceInstruction).reference as? com.android.tools.smali.dexlib2.iface.reference.StringReference)?.string == "photoId"
                }
                val hasArrayList = insns.any {
                    it.opcode == Opcode.CHECK_CAST &&
                        ((it as ReferenceInstruction).reference as? TypeReference)?.type == "Ljava/util/ArrayList;"
                }
                hasPhotoId && hasArrayList
            }
        check(mediaWrapperCls.methods.any { m ->
            m.name == "<init>" && m.returnType == "V" &&
                m.parameterTypes.map(CharSequence::toString) == listOf("I", "Ljava/lang/String;", "Ljava/util/ArrayList;")
        }) { "Missing media wrapper constructor on $mediaWrapperType" }

        // Resolve request callback interface from requestBuilder.b and concrete callback class <init>(viewModel, I)V.
        val callbackField = classDefBy(requestBuilderType).fields.single { it.name == "b" }
        val callbackIfaceType = callbackField.type
        val callbackMethod = classDefBy(callbackIfaceType).methods.single {
            it.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/Object;") && it.returnType == "V"
        }

        fun isSubtypeOf(typeDesc: String, ancestor: String): Boolean {
            if (typeDesc == ancestor) return true
            val visited = mutableSetOf<String>()
            val queue = ArrayDeque<String>()
            queue.add(typeDesc)
            while (queue.isNotEmpty()) {
                val cur = queue.removeFirst()
                if (!visited.add(cur)) continue
                val def = classDefByOrNull(cur) ?: continue
                if (def.superclass == ancestor || ancestor in def.interfaces) return true
                def.superclass?.let { if (it != "Ljava/lang/Object;") queue.add(it) }
                queue.addAll(def.interfaces)
            }
            return false
        }

        // Resolve result callback class implementing callbackIfaceType with <init>(viewModelType, I)V,
        // plus static push facade (e/g/c + d()->store) and photo attachment wrapper/subtype.
        var resultCallbackType: String? = null
        var facadeClassDef: ClassDef? = null
        var storeType: String? = null
        var pushName: String? = null
        var pushUpdateName: String? = null
        var pushDeleteName: String? = null
        var storeGetterName: String? = null
        val photoWrapperCandidates = mutableListOf<Pair<String, String>>()

        val mediaCheckedTypes = (mediaToJsonMethod.implementation?.instructions ?: emptyList())
            .filter { it.opcode == Opcode.CHECK_CAST }
            .mapNotNull { ((it as ReferenceInstruction).reference as? TypeReference)?.type }
            .toSet()

        classDefForEach { cls ->
            if (callbackIfaceType in cls.interfaces && cls.methods.any { m ->
                    m.name == "<init>" &&
                        m.parameterTypes.map(CharSequence::toString) == listOf(viewModelType, "I") &&
                        m.returnType == "V"
                }
            ) {
                check(resultCallbackType == null) { "Multiple quick-message result callbacks: $resultCallbackType, ${cls.type}" }
                resultCallbackType = cls.type
            }

            // Static quick-message push facade has unique triplet (JJStringJSONObject)V, (JJSONObjectJJString)V, (JJStringArrayList)V.
            val pAdd = cls.methods.singleOrNull { m ->
                AccessFlags.STATIC.isSet(m.accessFlags) && m.returnType == "V" &&
                    m.parameterTypes.map(CharSequence::toString) == listOf("J", "J", "Ljava/lang/String;", "Lorg/json/JSONObject;")
            }
            val pUpd = cls.methods.singleOrNull { m ->
                AccessFlags.STATIC.isSet(m.accessFlags) && m.returnType == "V" &&
                    m.parameterTypes.map(CharSequence::toString) == listOf("J", "Lorg/json/JSONObject;", "J", "J", "Ljava/lang/String;")
            }
            val pDel = cls.methods.singleOrNull { m ->
                AccessFlags.STATIC.isSet(m.accessFlags) && m.returnType == "V" &&
                    m.parameterTypes.map(CharSequence::toString) == listOf("J", "J", "Ljava/lang/String;", "Ljava/util/ArrayList;")
            }
            if (pAdd != null && pUpd != null && pDel != null) {
                val getter = cls.methods.singleOrNull { m ->
                    AccessFlags.STATIC.isSet(m.accessFlags) && m.parameterTypes.isEmpty() &&
                        m.returnType.startsWith("L") &&
                        classDefByOrNull(m.returnType)?.fields?.any { f -> f.name == "a" && f.type == "J" } == true
                }
                if (getter != null) {
                    check(facadeClassDef == null) { "Multiple quick-message facades: ${facadeClassDef?.type}, ${cls.type}" }
                    facadeClassDef = cls
                    storeType = getter.returnType
                    pushName = pAdd.name
                    pushUpdateName = pUpd.name
                    pushDeleteName = pDel.name
                    storeGetterName = getter.name
                }
            }

            // Photo attachment wrapper: 1-arg <init>(PhotoAttach)V where PhotoAttach is a subtype of attachBaseType.
            cls.methods.forEach { m ->
                if (m.name == "<init>" && m.returnType == "V" && m.parameterTypes.size == 1) {
                    val paramType = m.parameterTypes[0].toString()
                    if (paramType != attachBaseType && paramType.startsWith("L") && isSubtypeOf(paramType, attachBaseType)) {
                        photoWrapperCandidates += cls.type to paramType
                    }
                }
            }
        }

        val resolvedResultCallback = checkNotNull(resultCallbackType) { "Quick-message result callback not found" }
        val facadeMutable = mutableClassDefBy(checkNotNull(facadeClassDef) { "Quick-message push facade not found" })
        val facadeType = facadeMutable.type
        val ver = checkNotNull(storeType)
        val storeGetter = checkNotNull(storeGetterName)
        val push = facadeMutable.methods.single {
            it.name == pushName && it.parameterTypes.map(CharSequence::toString) == listOf("J", "J", "Ljava/lang/String;", "Lorg/json/JSONObject;")
        }
        val pushUpdate = facadeMutable.methods.single {
            it.name == pushUpdateName && it.parameterTypes.map(CharSequence::toString) == listOf("J", "Lorg/json/JSONObject;", "J", "J", "Ljava/lang/String;")
        }
        val pushDelete = facadeMutable.methods.single {
            it.name == pushDeleteName && it.parameterTypes.map(CharSequence::toString) == listOf("J", "J", "Ljava/lang/String;", "Ljava/util/ArrayList;")
        }
        val (photoItemWrapperType, photoAttachType) = photoWrapperCandidates
            .filter { (wrapper, _) -> wrapper in mediaCheckedTypes }
            .distinct()
            .singleOrNull()
            ?: photoWrapperCandidates.distinct().singleOrNull()
            ?: error("Could not uniquely resolve photo attachment wrapper/subtype: $photoWrapperCandidates")

        // 1) Sync: the server fetch (cmd 2085) is never sent; the list comes from table_quick_message only.
        sync.addInstructions(0, "return-void")

        // 2) Server pushes (add / update / delete) are dropped unless a local operation is applying them.
        listOf(push, pushUpdate, pushDelete).forEach { method ->
            val first = method.implementation!!.instructions.first()
            val paramRegs = method.parameterTypes.sumOf { if (it.toString() == "J") 2 else 1 }
            check(method.implementation!!.registerCount - paramRegs >= 1) { "No free register in $method" }
            method.addInstructionsWithLabels(0, """
                invoke-static {}, $LOCAL_QUICK_MESSAGES->isLocalCall()Z
                move-result v0
                if-nez v0, :zaxor_local
                return-void
            """.trimIndent(), ExternalLabel("zaxor_local", first))
        }

        // 3) Create: viewModel.create(keyword, text, attachment). Build the server's "item" payload locally and feed push.
        create.addInstructionsWithLabels(0, """
            iget-boolean v0, p0, $viewModelType->x:Z
            if-nez v0, :zaxor_original
            const/4 v1, 0x0
            const/4 v6, 0x0
            instance-of v0, p3, $photoAttachType
            if-eqz v0, :zaxor_no_media
            check-cast p3, $photoAttachType
            new-instance v2, Ljava/util/ArrayList;
            invoke-direct {v2}, Ljava/util/ArrayList;-><init>()V
            new-instance v3, $photoItemWrapperType
            invoke-direct {v3, p3}, $photoItemWrapperType-><init>($photoAttachType)V
            invoke-virtual {v2, v3}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z
            new-instance v3, $mediaWrapperType
            const/4 v4, 0x1
            const-string v5, ""
            invoke-direct {v3, v4, v5, v2}, $mediaWrapperType-><init>(ILjava/lang/String;Ljava/util/ArrayList;)V
            invoke-virtual {v3}, $mediaWrapperType->${mediaToJsonMethod.name}()Lorg/json/JSONObject;
            move-result-object v1
            const/4 v6, 0x1
            :zaxor_no_media
            invoke-static {p1, p2, v1, v6}, $LOCAL_QUICK_MESSAGES->newItem(Ljava/lang/String;Ljava/lang/String;Lorg/json/JSONObject;I)Lorg/json/JSONObject;
            move-result-object v5
            invoke-static {}, $LOCAL_QUICK_MESSAGES->enter()V
            invoke-static {}, $facadeType->$storeGetter()$ver
            move-result-object v7
            iget-wide v0, v7, $ver->a:J
            move-wide v2, v0
            sget-object v4, Lcom/zing/zalocore/CoreUtility;->i:Ljava/lang/String;
            invoke-static/range {v0 .. v5}, $facadeType->${push.name}(JJLjava/lang/String;Lorg/json/JSONObject;)V
            invoke-static {}, $LOCAL_QUICK_MESSAGES->exit()V
            new-instance v0, $resolvedResultCallback
            const/4 v1, 0x0
            invoke-direct {v0, p0, v1}, $resolvedResultCallback-><init>(${viewModelType}I)V
            const/4 v1, 0x0
            invoke-virtual {v0, v1}, $resolvedResultCallback->${callbackMethod.name}(Ljava/lang/Object;)V
            return-void
        """.trimIndent(), ExternalLabel("zaxor_original", create.implementation!!.instructions.first()))

        // 4) Edit: viewModel.update(id, item, attachment) -> pushUpdate with the same id.
        update.addInstructionsWithLabels(0, """
            iget-boolean v0, p0, $viewModelType->y:Z
            if-nez v0, :zaxor_original
            iget-object v5, p3, $itemType->e:$mediaWrapperType
            iget v2, p3, $itemType->b:I
            invoke-virtual {p0}, $viewModelType->${hasMediaChangedMethod.name}()Z
            move-result v0
            if-eqz v0, :zaxor_keep
            instance-of v0, p4, $photoAttachType
            if-eqz v0, :zaxor_no_media
            check-cast p4, $photoAttachType
            new-instance v1, Ljava/util/ArrayList;
            invoke-direct {v1}, Ljava/util/ArrayList;-><init>()V
            new-instance v3, $photoItemWrapperType
            invoke-direct {v3, p4}, $photoItemWrapperType-><init>($photoAttachType)V
            invoke-virtual {v1, v3}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z
            new-instance v5, $mediaWrapperType
            const/4 v2, 0x1
            const-string v3, ""
            invoke-direct {v5, v2, v3, v1}, $mediaWrapperType-><init>(ILjava/lang/String;Ljava/util/ArrayList;)V
            goto :zaxor_keep
            :zaxor_no_media
            const/4 v2, 0x0
            const/4 v5, 0x0
            :zaxor_keep
            const/4 v4, 0x0
            iget-object v0, p3, $itemType->d:$textObjType
            if-eqz v0, :zaxor_no_message
            invoke-virtual {v0}, $textObjType->${textToJsonMethod.name}()Lorg/json/JSONObject;
            move-result-object v4
            :zaxor_no_message
            const/4 v1, 0x0
            if-eqz v5, :zaxor_media_done
            invoke-virtual {v5}, $mediaWrapperType->${mediaToJsonMethod.name}()Lorg/json/JSONObject;
            move-result-object v1
            :zaxor_media_done
            move-object v5, v1
            iget-object v3, p3, $itemType->c:Ljava/lang/String;
            iget-wide v6, p3, $itemType->f:J
            move-wide v0, p1
            invoke-static/range {v0 .. v7}, $LOCAL_QUICK_MESSAGES->updatedItem(JILjava/lang/String;Lorg/json/JSONObject;Lorg/json/JSONObject;J)Lorg/json/JSONObject;
            move-result-object v2
            invoke-static {}, $LOCAL_QUICK_MESSAGES->enter()V
            invoke-static {}, $facadeType->$storeGetter()$ver
            move-result-object v7
            iget-wide v3, v7, $ver->a:J
            move-wide v5, v3
            sget-object v7, Lcom/zing/zalocore/CoreUtility;->i:Ljava/lang/String;
            invoke-static/range {v0 .. v7}, $facadeType->${pushUpdate.name}(JLorg/json/JSONObject;JJLjava/lang/String;)V
            invoke-static {}, $LOCAL_QUICK_MESSAGES->exit()V
            new-instance v0, $resolvedResultCallback
            const/4 v1, 0x2
            invoke-direct {v0, p0, v1}, $resolvedResultCallback-><init>(${viewModelType}I)V
            const/4 v1, 0x0
            invoke-virtual {v0, v1}, $resolvedResultCallback->${callbackMethod.name}(Ljava/lang/Object;)V
            return-void
        """.trimIndent(), ExternalLabel("zaxor_original", update.implementation!!.instructions.first()))

        // 5) Delete: requestBuilder.delete(id, json) -> pushDelete, then notify callback field b.
        delete.addInstructionsWithLabels(0, """
            iget-object p3, p0, $requestBuilderType->b:$callbackIfaceType
            invoke-static {p1, p2}, $LOCAL_QUICK_MESSAGES->ids(J)Ljava/util/ArrayList;
            move-result-object v5
            invoke-static {}, $LOCAL_QUICK_MESSAGES->enter()V
            invoke-static {}, $facadeType->$storeGetter()$ver
            move-result-object v4
            iget-wide v0, v4, $ver->a:J
            move-wide v2, v0
            sget-object v4, Lcom/zing/zalocore/CoreUtility;->i:Ljava/lang/String;
            invoke-static/range {v0 .. v5}, $facadeType->${pushDelete.name}(JJLjava/lang/String;Ljava/util/ArrayList;)V
            invoke-static {}, $LOCAL_QUICK_MESSAGES->exit()V
            if-eqz p3, :zaxor_done
            const/4 v0, 0x0
            invoke-interface {p3, v0}, $callbackIfaceType->${callbackMethod.name}(Ljava/lang/Object;)V
            :zaxor_done
            return-void
        """.trimIndent())

        registerHooks(PatchId.UNLIMITED_QUICK_MESSAGES, *sites.map { it.method }.distinct().toTypedArray(),
            sync, push, pushUpdate, pushDelete, create, update, delete)
    }
}
