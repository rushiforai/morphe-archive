package app.aurorabackends.aurora

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableField.Companion.toMutable
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction10x
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction35c
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import com.android.tools.smali.dexlib2.immutable.ImmutableField
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import org.w3c.dom.Element

private const val SHEVERY_BRIDGE_CLASS = "Lapp/sheverybridge/aurora/AuroraSheveryBridge;"
private const val SHEVERY_TICK_CALLBACK_CLASS = "Lapp/sheverybridge/aurora/SheveryTickCallback;"

private val auroraShizukuExecPmFingerprint = Fingerprint(
    returnType = "Ljava/io/Serializable;",
    parameters = listOf("Ljava/io/File;", "Ljava/util/List;"),
    strings = listOf("pm exited "),
)

private val auroraShizukuGetPkgFingerprint = Fingerprint(
    returnType = "Ljava/lang/String;",
    parameters = listOf("Landroid/content/Context;"),
    strings = listOf("moe.shizuku.manager.permission.API_V23"),
)

private val auroraHasShizukuPermFingerprint = Fingerprint(
    returnType = "Z",
    parameters = listOf("Landroid/content/Context;"),
    strings = listOf("moe.shizuku.manager.permission.API_V23"),
)

private val auroraShizukuRequestPermFingerprint = Fingerprint(
    returnType = "Ljava/lang/Object;",
    strings = listOf("Requesting permission for shizuku"),
)

private val auroraAvailableInstallersFingerprint = Fingerprint(
    returnType = "Ljava/util/List;",
    parameters = listOf("Landroid/content/Context;", "Z"),
    strings = listOf(
        "com.android.vending",
        "com.aurora.services",
        "io.github.muntashirakon.AppManager",
    ),
)

private val auroraInstallPrefScreenFingerprint = Fingerprint(
    returnType = "V",
    strings = listOf(
        "com.android.vending",
        "com.aurora.services",
    ),
    custom = { method, _ ->
        method.parameterTypes.size == 3 && method.parameterTypes[2].toString() == "I"
    },
)

private val sheveryResourcePatch = resourcePatch(
    name = "Shevery API manifest resources",
    default = true,
) {
    compatibleWith(COMPATIBILITY_AURORA)

    execute {
        document("AndroidManifest.xml").use { document ->
            val manifestRoot = document.documentElement
            val application = document.getElementsByTagName("application").item(0) as Element

            fun element(tag: String, attributes: Map<String, String> = emptyMap()) =
                document.createElement(tag).apply {
                    attributes.forEach { (name, value) -> setAttributeNS(ANDROID_NS, name, value) }
                }

            fun hasNode(tag: String, attrName: String, attrValue: String): Boolean {
                val list = document.getElementsByTagName(tag)
                for (i in 0 until list.length) {
                    val el = list.item(i) as? Element ?: continue
                    if (el.getAttributeNS(ANDROID_NS, attrName) == attrValue ||
                        el.getAttribute("android:$attrName") == attrValue
                    ) {
                        return true
                    }
                }
                return false
            }

            if (!hasNode("uses-permission", "name", "com.hamondev.shevery.permission.PRIVILEGED_API")) {
                manifestRoot.insertBefore(
                    element("uses-permission", mapOf("android:name" to "com.hamondev.shevery.permission.PRIVILEGED_API")),
                    application,
                )
            }

            val existingQueries = document.getElementsByTagName("queries")
            val queriesEl: Element = if (existingQueries.length > 0) {
                existingQueries.item(0) as Element
            } else {
                document.createElement("queries").also { manifestRoot.insertBefore(it, application) }
            }
            if (!hasNode("package", "name", "com.hamondev.shevery")) {
                queriesEl.appendChild(element("package", mapOf("android:name" to "com.hamondev.shevery")))
            }

            if (!hasNode("meta-data", "name", "com.hamondev.shevery.client.PRIVILEGED_API_SUPPORT")) {
                application.appendChild(
                    element(
                        "meta-data",
                        mapOf(
                            "android:name" to "com.hamondev.shevery.client.PRIVILEGED_API_SUPPORT",
                            "android:value" to "true",
                        ),
                    ),
                )
            }

            if (!hasNode("provider", "name", "com.hamondev.shevery.api.SheveryProvider")) {
                application.appendChild(
                    element(
                        "provider",
                        mapOf(
                            "android:name" to "com.hamondev.shevery.api.SheveryProvider",
                            "android:authorities" to "com.aurora.store.shevery",
                            "android:multiprocess" to "false",
                            "android:enabled" to "true",
                            "android:exported" to "true",
                        ),
                    ),
                )
            }
        }
    }
}

@Suppress("unused")
val sheverySupportPatch = bytecodePatch(
    name = "Shevery API support",
    description = "Adds native Shevery API support (bypassing the Shizuku stub) with automatic Shevery-first detection and manual switch back to standard Shizuku API.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_AURORA)
    dependsOn(sheveryResourcePatch)
    extendWith("extensions/extension.mpe")

    execute {
        val auroraAppMutable = mutableClassDefBy("Lcom/aurora/store/AuroraApp;")
        val auroraOnCreate = auroraAppMutable.methods.first { it.name == "onCreate" }

        // Resolve SnapshotMutableIntState class dynamically via PREFERENCE_THEME_STYLE Compose screen
        val uiPrefMethod = classDefByStrings("PREFERENCE_THEME_STYLE").firstNotNullOf { cls ->
            cls.methods.firstOrNull { m ->
                m.parameterTypes.size == 3 &&
                    m.implementation?.instructions?.any { insn ->
                        val mr = (insn as? ReferenceInstruction)?.reference as? MethodReference
                        mr?.definingClass == "Landroid/view/View;" && mr.name == "isInEditMode"
                    } == true
            }
        }
        val intStateImplClass = uiPrefMethod.implementation!!.instructions.firstNotNullOf { insn ->
            if (insn.opcode == Opcode.NEW_INSTANCE) {
                val t = ((insn as ReferenceInstruction).reference as TypeReference).type
                val cls = classDefBy(t)
                val sup = cls.superclass?.let { classDefBy(it) }
                if (sup != null &&
                    sup.methods.any { it.name == "<init>" && it.parameterTypes == listOf("I") } &&
                    sup.methods.any { it.name == "getIntValue" }
                ) {
                    sup
                } else {
                    null
                }
            } else {
                null
            }
        }
        val intStateSetterName = intStateImplClass.methods.first { m ->
            m.parameterTypes == listOf("I") && m.returnType == "V" && m.name != "<init>"
        }.name

        // Independent Compose invalidation tick for Shevery API UI updates
        if (auroraAppMutable.fields.none { it.name == "sheveryTick" }) {
            auroraAppMutable.staticFields.add(
                ImmutableField(
                    "Lcom/aurora/store/AuroraApp;",
                    "sheveryTick",
                    intStateImplClass.type,
                    AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
                    null,
                    emptySet(),
                    null,
                ).toMutable(),
            )
        }
        if (auroraAppMutable.methods.none { it.name == "readSheveryTick" }) {
            val readMethod = ImmutableMethod(
                "Lcom/aurora/store/AuroraApp;",
                "readSheveryTick",
                emptyList(),
                "I",
                AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
                emptySet(),
                null,
                MutableMethodImplementation(2).apply {
                    addInstruction(BuilderInstruction10x(Opcode.RETURN_VOID))
                },
            ).toMutable()
            readMethod.replaceOrInit(
                """
                    sget-object v0, Lcom/aurora/store/AuroraApp;->sheveryTick:${intStateImplClass.type}
                    if-nez v0, :has_shevery_tick
                    const/4 v0, 0x0
                    return v0
                    :has_shevery_tick
                    invoke-virtual {v0}, ${intStateImplClass.type}->getIntValue()I
                    move-result v0
                    return v0
                """.trimIndent(),
            )
            auroraAppMutable.methods.add(readMethod)
        }
        if (auroraAppMutable.methods.none { it.name == "bumpSheveryTick" }) {
            val bumpMethod = ImmutableMethod(
                "Lcom/aurora/store/AuroraApp;",
                "bumpSheveryTick",
                emptyList(),
                "V",
                AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
                emptySet(),
                null,
                MutableMethodImplementation(3).apply {
                    addInstruction(BuilderInstruction10x(Opcode.RETURN_VOID))
                },
            ).toMutable()
            bumpMethod.replaceOrInit(
                """
                    sget-object v0, Lcom/aurora/store/AuroraApp;->sheveryTick:${intStateImplClass.type}
                    if-nez v0, :has_shevery_tick_bump
                    return-void
                    :has_shevery_tick_bump
                    invoke-virtual {v0}, ${intStateImplClass.type}->getIntValue()I
                    move-result v1
                    add-int/lit8 v1, v1, 0x1
                    invoke-virtual {v0, v1}, ${intStateImplClass.type}->$intStateSetterName(I)V
                    return-void
                """.trimIndent(),
            )
            auroraAppMutable.methods.add(bumpMethod)
        }

        // Wire SheveryTickCallback.run() -> AuroraApp.bumpSheveryTick()
        val tickCallbackMutable = mutableClassDefBy(SHEVERY_TICK_CALLBACK_CLASS)
        val tickCallbackRun = tickCallbackMutable.methods.first { it.name == "run" && it.parameterTypes.isEmpty() }
        if (!hasMethodCall(tickCallbackRun, "Lcom/aurora/store/AuroraApp;", "bumpSheveryTick")) {
            tickCallbackRun.addInstructions(
                0,
                "invoke-static {}, Lcom/aurora/store/AuroraApp;->bumpSheveryTick()V",
            )
        }

        // 0. Initialize AuroraSheveryBridge & sheveryTick in AuroraApp.onCreate()
        if (!hasMethodCall(auroraOnCreate, SHEVERY_BRIDGE_CLASS, "init")) {
            val superIdx = auroraOnCreate.instructions.indexOfFirst { it.opcode == Opcode.INVOKE_SUPER }
            require(superIdx >= 0) { "invoke-super not found in AuroraApp.onCreate" }
            auroraOnCreate.addInstructions(
                superIdx + 1,
                """
                    const/4 v2, 0x0
                    new-instance v1, ${intStateImplClass.type}
                    invoke-direct {v1, v2}, ${intStateImplClass.type}-><init>(I)V
                    sput-object v1, Lcom/aurora/store/AuroraApp;->sheveryTick:${intStateImplClass.type}
                    new-instance v1, $SHEVERY_TICK_CALLBACK_CLASS
                    invoke-direct {v1}, $SHEVERY_TICK_CALLBACK_CLASS-><init>()V
                    invoke-static {v1}, $SHEVERY_BRIDGE_CLASS->setTickBumper(Ljava/lang/Runnable;)V
                    invoke-static {p0}, $SHEVERY_BRIDGE_CLASS->init(Landroid/content/Context;)V
                """.trimIndent(),
            )
        }

        // 1. Intercept ShizukuInstaller.execPm(File, List) -> run via Shevery API when preferred/available
        val execPmMethod = auroraShizukuExecPmFingerprint.method
        if (!hasMethodCall(execPmMethod, SHEVERY_BRIDGE_CLASS, "maybeExecPmViaShevery")) {
            val execInsns = execPmMethod.instructions
            val resultFailureInit = execInsns.asReversed().firstNotNullOfOrNull { insn ->
                val mr = (insn as? ReferenceInstruction)?.reference as? MethodReference
                if (mr != null && mr.name == "<init>" && mr.parameterTypes == listOf("Ljava/lang/Throwable;")) {
                    mr
                } else {
                    null
                }
            } ?: error("Kotlin Result\$Failure constructor not found in ShizukuInstaller.execPm")
            val failureType = resultFailureInit.definingClass
            execPmMethod.addInstructions(
                0,
                """
                    invoke-static {p1, p2}, $SHEVERY_BRIDGE_CLASS->maybeExecPmViaShevery(Ljava/io/File;Ljava/util/List;)Ljava/lang/Object;
                    move-result-object v0
                    if-eqz v0, :use_standard_shizuku_exec
                    instance-of v1, v0, Ljava/lang/Throwable;
                    if-eqz v1, :shevery_exec_ok
                    check-cast v0, Ljava/lang/Throwable;
                    new-instance v1, $failureType
                    invoke-direct {v1, v0}, $failureType-><init>(Ljava/lang/Throwable;)V
                    return-object v1
                    :shevery_exec_ok
                    return-object v0
                    :use_standard_shizuku_exec
                """.trimIndent(),
            )
        }

        // 2. Hook ShizukuInstaller.getShizukuPackage(Context) -> report com.hamondev.shevery when preferred
        val getShizukuPkgMethod = auroraShizukuGetPkgFingerprint.method
        val getPkgIsStatic = AccessFlags.STATIC.isSet(getShizukuPkgMethod.accessFlags)
        val getPkgCtxReg = if (getPkgIsStatic) "p0" else "p1"
        if (!hasMethodCall(getShizukuPkgMethod, SHEVERY_BRIDGE_CLASS, "getPreferredPackageOverride")) {
            getShizukuPkgMethod.addInstructions(
                0,
                """
                    invoke-static {$getPkgCtxReg}, $SHEVERY_BRIDGE_CLASS->getPreferredPackageOverride(Landroid/content/Context;)Ljava/lang/String;
                    move-result-object v0
                    if-eqz v0, :default_shizuku_pkg
                    return-object v0
                    :default_shizuku_pkg
                """.trimIndent(),
            )
        }

        // 3. Hook hasShizukuPermission(Context) -> check Shevery grant when Shevery is active
        val hasPermMethod = auroraHasShizukuPermFingerprint.method
        val hasPermIsStatic = AccessFlags.STATIC.isSet(hasPermMethod.accessFlags)
        val hasPermCtxReg = if (hasPermIsStatic) "p0" else "p1"
        if (!hasMethodCall(hasPermMethod, SHEVERY_BRIDGE_CLASS, "checkEffectivePermissionOverride")) {
            hasPermMethod.addInstructions(
                0,
                """
                    invoke-static {$hasPermCtxReg}, $SHEVERY_BRIDGE_CLASS->checkEffectivePermissionOverride(Landroid/content/Context;)I
                    move-result v0
                    if-ltz v0, :default_shizuku_perm
                    return v0
                    :default_shizuku_perm
                """.trimIndent(),
            )
        }

        // 4. Hook hasShizuku(Context) if present (4.8.6) -> expose installer even without Shizuku stub
        val getPkgDefiningClass = getShizukuPkgMethod.definingClass
        val getPkgName = getShizukuPkgMethod.name
        val hasShizukuCandidate = classDefBy(hasPermMethod.definingClass).methods.firstOrNull { m ->
            m.returnType == "Z" &&
                m.parameterTypes == listOf("Landroid/content/Context;") &&
                m.implementation?.instructions?.any { insn ->
                    val mr = (insn as? ReferenceInstruction)?.reference as? MethodReference
                    mr?.definingClass == getPkgDefiningClass && mr.name == getPkgName
                } == true
        }
        if (hasShizukuCandidate != null) {
            val hasShizukuMutable = mutableClassDefBy(hasShizukuCandidate.definingClass).methods.first {
                it.name == hasShizukuCandidate.name && it.parameterTypes == hasShizukuCandidate.parameterTypes
            }
            if (!hasMethodCall(hasShizukuMutable, SHEVERY_BRIDGE_CLASS, "shouldExposeShevery")) {
                val ctxReg = if (AccessFlags.STATIC.isSet(hasShizukuMutable.accessFlags)) "p0" else "p1"
                hasShizukuMutable.addInstructions(
                    0,
                    """
                        invoke-static {$ctxReg}, $SHEVERY_BRIDGE_CLASS->shouldExposeShevery(Landroid/content/Context;)Z
                        move-result v0
                        if-eqz v0, :default_has_shizuku
                        const/4 v0, 0x1
                        return v0
                        :default_has_shizuku
                    """.trimIndent(),
                )
            }
        }

        // 5. Hook InstallerViewModel requestPermission & isShizukuAlive getter
        val reqPermMethod = auroraShizukuRequestPermFingerprint.method
        val reqInsns = reqPermMethod.instructions
        val reqStrIdx = reqInsns.indexOfFirst { insn ->
            ((insn as? ReferenceInstruction)?.reference as? StringReference)?.string == "Requesting permission for shizuku"
        }
        require(reqStrIdx >= 0) { "Requesting permission string not found" }
        val vmClass = classDefBy(reqPermMethod.definingClass).fields.firstNotNullOfOrNull { f ->
            val cls = classDefByOrNull(f.type)
            if (cls != null && cls.fields.any { it.name == "isShizukuAlive" && it.type == "Z" }) cls else null
        }
        if (vmClass != null) {
            val aliveGetter = vmClass.methods.firstOrNull { m ->
                m.returnType == "Z" &&
                    m.parameterTypes == listOf(vmClass.type) &&
                    m.implementation?.instructions?.any { insn ->
                        val fr = (insn as? ReferenceInstruction)?.reference as? FieldReference
                        fr?.name == "isShizukuAlive"
                    } == true
            }
            if (aliveGetter != null) {
                val aliveMutable = mutableClassDefBy(vmClass.type).methods.first {
                    it.name == aliveGetter.name && it.parameterTypes == aliveGetter.parameterTypes
                }
                if (!hasMethodCall(aliveMutable, SHEVERY_BRIDGE_CLASS, "resolveEffectiveAlive")) {
                    aliveMutable.addInstructions(
                        0,
                        """
                            iget-boolean v0, p0, ${vmClass.type}->isShizukuAlive:Z
                            invoke-static {v0}, $SHEVERY_BRIDGE_CLASS->resolveEffectiveAlive(Z)Z
                            move-result v0
                            return v0
                        """.trimIndent(),
                    )
                    // Replace original trailing iget-boolean/return by removing dead instructions after our return?
                    // Dalvik verifier allows unreachable instructions cleanly; keep minimal & safe.
                }
            }

            if (!hasMethodCall(reqPermMethod, SHEVERY_BRIDGE_CLASS, "maybeRequestSheveryPermission")) {
                val unitRef = reqInsns.asReversed().firstNotNullOfOrNull { insn ->
                    if (insn.opcode == Opcode.SGET_OBJECT) {
                        (insn as ReferenceInstruction).reference as FieldReference
                    } else {
                        null
                    }
                }
                // Insert right after Log.i(...) / awaitingShizukuGrant (before Shizuku.requireService().requestPermission()).
                // Zero-arg call avoids referencing p0, which R8 may reuse for the Log tag String in coroutine bodies.
                val reqCallIdx = (reqStrIdx + 1 until reqInsns.size).firstOrNull { idx ->
                    val mr = (reqInsns[idx] as? ReferenceInstruction)?.reference as? MethodReference
                    mr != null && mr.parameterTypes.isEmpty() && mr.returnType != "V" &&
                        reqInsns.getOrNull(idx + 2)?.let { next ->
                            val nr = (next as? ReferenceInstruction)?.reference as? MethodReference
                            nr?.parameterTypes?.isEmpty() == true && nr.returnType == "V"
                        } == true
                }
                if (unitRef != null && reqCallIdx != null) {
                    reqPermMethod.addInstructions(
                        reqCallIdx,
                        """
                            invoke-static {}, $SHEVERY_BRIDGE_CLASS->maybeRequestSheveryPermission()Z
                            move-result v0
                            if-eqz v0, :use_std_shizuku_perm
                            sget-object v0, ${unitRef.definingClass}->${unitRef.name}:${unitRef.type}
                            return-object v0
                            :use_std_shizuku_perm
                        """.trimIndent(),
                    )
                }
            }
        }

        // 6. Hook InstallerListItem, clickLambda, and InstallationPreferenceScreen summary
        val getAvailableMethod = auroraAvailableInstallersFingerprint.method
        val getAvailInsns = getAvailableMethod.instructions
        val installerInfoInitRef = getAvailInsns.firstNotNullOf { insn ->
            val mr = (insn as? ReferenceInstruction)?.reference as? MethodReference
            if (mr != null && mr.name == "<init>" && mr.parameterTypes.size == 7 &&
                mr.parameterTypes[0].toString() == "I" &&
                mr.parameterTypes[2].toString() == "Ljava/util/List;" &&
                mr.parameterTypes[6].toString() == "Ljava/lang/String;"
            ) {
                mr
            } else {
                null
            }
        }
        val installerInfoType = installerInfoInitRef.definingClass
        val installerInfoClass = classDefBy(installerInfoType)
        val installerEnumType = installerInfoInitRef.parameterTypes[1].toString()
        val installerEnumClass = classDefBy(installerEnumType)
        val shizukuEnumField = installerEnumClass.fields.first { it.name == "SHIZUKU" }
        val installerGetter = installerInfoClass.methods.first { m ->
            m.parameterTypes.isEmpty() && m.returnType == installerEnumType
        }

        val installerItemLambdaClass = mutableClassDefBy { cls ->
            cls.methods.any { m ->
                m.parameterTypes.size == 4 &&
                    m.parameterTypes.all { it.toString() == "Ljava/lang/Object;" } &&
                    m.returnType == "Ljava/lang/Object;" &&
                    m.implementation?.instructions?.any { insn ->
                        val mr = (insn as? ReferenceInstruction)?.reference as? MethodReference
                        mr?.definingClass == installerInfoType && mr.returnType == installerEnumType
                    } == true
            }
        }
        val installerItemLambdaMethod = installerItemLambdaClass.methods.first { m ->
            m.parameterTypes.size == 4 && m.returnType == "Ljava/lang/Object;"
        }
        val lambdaInsns = installerItemLambdaMethod.instructions
        val callToListItemIdx = lambdaInsns.indexOfFirst { insn ->
            val mr = (insn as? ReferenceInstruction)?.reference as? MethodReference
            mr != null && mr.parameterTypes.size == 6 &&
                mr.parameterTypes[1].toString() == installerInfoType &&
                mr.parameterTypes[2].toString() == "Z"
        }
        require(callToListItemIdx > 0) { "InstallerListItem call not found inside LazyColumn item lambda" }
        val listItemMethodRef = (lambdaInsns[callToListItemIdx] as ReferenceInstruction).reference as MethodReference

        // Read sheveryTick inside LazyColumn item lambda so API mode changes recompose immediately
        if (!hasMethodCall(installerItemLambdaMethod, "Lcom/aurora/store/AuroraApp;", "readSheveryTick")) {
            installerItemLambdaMethod.addInstructions(
                callToListItemIdx,
                "invoke-static {}, Lcom/aurora/store/AuroraApp;->readSheveryTick()I",
            )
        }

        // Override Shizuku row title & subtitle right before UI ListItem call (where v10 & v11 are reset to 0 right after)
        val listItemMutable = mutableClassDefBy(listItemMethodRef.definingClass).methods.first {
            it.name == listItemMethodRef.name && it.parameterTypes == listItemMethodRef.parameterTypes
        }
        if (!hasMethodCall(listItemMutable, SHEVERY_BRIDGE_CLASS, "overrideShizukuSubtitle")) {
            val liInsns = listItemMutable.instructions
            val uiListItemCallIdx = liInsns.indexOfFirst { insn ->
                val mr = (insn as? ReferenceInstruction)?.reference as? MethodReference
                mr != null && mr.parameterTypes.size >= 14 &&
                    mr.parameterTypes[1].toString() == "Ljava/lang/String;" &&
                    mr.parameterTypes[2].toString() == "Ljava/lang/String;" &&
                    mr.parameterTypes[3].toString() == "Ljava/lang/String;"
            }
            require(uiListItemCallIdx > 10) { "UI ListItem call not found inside InstallerListItem" }
            val rTitle = argRegister(liInsns[uiListItemCallIdx], 1)
            val rSub = argRegister(liInsns[uiListItemCallIdx], 2)
            val infoCallIdx = liInsns.indexOfFirst { insn ->
                val mr = (insn as? ReferenceInstruction)?.reference as? MethodReference
                mr?.definingClass == installerInfoType
            }
            require(infoCallIdx >= 0) { "InstallerInfo call not found in InstallerListItem" }
            val infoReg = (liInsns[infoCallIdx] as Instruction35c).registerC
            // Insert right before the first `const/4 v9..v15, 0` block right before uiListItemCallIdx
            val insertIdx = (uiListItemCallIdx - 1 downTo 0).first { idx ->
                liInsns[idx].opcode == Opcode.MOVE_OBJECT &&
                    (liInsns[idx] as OneRegisterInstruction).registerA == rSub
            } + 1
            listItemMutable.addInstructions(
                insertIdx,
                """
                    invoke-virtual {v$infoReg}, $installerInfoType->${installerGetter.name}()$installerEnumType
                    move-result-object v10
                    sget-object v11, $installerEnumType->${shizukuEnumField.name}:$installerEnumType
                    if-ne v10, v11, :keep_shizuku_texts
                    invoke-static {v$rTitle}, $SHEVERY_BRIDGE_CLASS->overrideShizukuTitle(Ljava/lang/String;)Ljava/lang/String;
                    move-result-object v$rTitle
                    invoke-static {v$rSub}, $SHEVERY_BRIDGE_CLASS->overrideShizukuSubtitle(Ljava/lang/String;)Ljava/lang/String;
                    move-result-object v$rSub
                    :keep_shizuku_texts
                """.trimIndent(),
            )
        }

        // Hook clickLambda: show API selector dialog on Shizuku tap (Auto / Shevery / Standard Shizuku)
        val clickLambdaType = lambdaInsns.firstNotNullOf { insn ->
            if (insn.opcode == Opcode.NEW_INSTANCE) {
                val t = ((insn as ReferenceInstruction).reference as TypeReference).type
                val cls = classDefByOrNull(t)
                if (cls != null && cls.fields.any { it.type == installerInfoType }) t else null
            } else {
                null
            }
        }
        val clickLambdaMutable = mutableClassDefBy(clickLambdaType)
        val clickInvokeMethod = clickLambdaMutable.methods.first {
            it.parameterTypes.isEmpty() && it.returnType == "Ljava/lang/Object;"
        }
        if (!clickLambdaMutable.interfaces.contains("Ljava/lang/Runnable;")) {
            clickLambdaMutable.interfaces.add("Ljava/lang/Runnable;")
        }
        if (clickLambdaMutable.methods.none { it.name == "run" && it.parameterTypes.isEmpty() }) {
            val runMethod = ImmutableMethod(
                clickLambdaType,
                "run",
                emptyList(),
                "V",
                AccessFlags.PUBLIC.value,
                emptySet(),
                null,
                MutableMethodImplementation(2).apply {
                    addInstruction(BuilderInstruction10x(Opcode.RETURN_VOID))
                },
            ).toMutable()
            runMethod.replaceOrInit(
                """
                    invoke-virtual {p0}, $clickLambdaType->${clickInvokeMethod.name}()Ljava/lang/Object;
                    return-void
                """.trimIndent(),
            )
            clickLambdaMutable.methods.add(runMethod)
        }
        if (!hasMethodCall(clickInvokeMethod, SHEVERY_BRIDGE_CLASS, "onShizukuItemClicked")) {
            val infoField = clickLambdaMutable.fields.first { it.type == installerInfoType }
            val clickInsns = clickInvokeMethod.instructions
            val lastSgetIdx = clickInsns.indexOfLast { it.opcode == Opcode.SGET_OBJECT }
            val unitRef = (clickInsns[lastSgetIdx] as ReferenceInstruction).reference as FieldReference
            clickInvokeMethod.addInstructions(
                0,
                """
                    iget-object v0, p0, $clickLambdaType->${infoField.name}:$installerInfoType
                    invoke-virtual {v0}, $installerInfoType->${installerGetter.name}()$installerEnumType
                    move-result-object v1
                    sget-object v2, $installerEnumType->${shizukuEnumField.name}:$installerEnumType
                    if-ne v1, v2, :not_shizuku_click
                    invoke-virtual {v1}, Ljava/lang/Enum;->ordinal()I
                    move-result v1
                    invoke-static {p0, v1}, $SHEVERY_BRIDGE_CLASS->onShizukuItemClicked(Ljava/lang/Runnable;I)Z
                    move-result v1
                    if-eqz v1, :not_shizuku_click
                    sget-object v0, ${unitRef.definingClass}->${unitRef.name}:${unitRef.type}
                    return-object v0
                    :not_shizuku_click
                """.trimIndent(),
            )
        }

        // Hook InstallationPreferenceScreen summary to display active Shevery / Shizuku API
        val installPrefScreen = auroraInstallPrefScreenFingerprint.method
        val installPrefHelperRef = installPrefScreen.instructions.firstNotNullOf { insn ->
            val mr = (insn as? ReferenceInstruction)?.reference as? MethodReference
            if (mr != null && mr.definingClass == installPrefScreen.definingClass && mr.parameterTypes.size == 6) mr else null
        }
        val installPrefHelper = classDefBy(installPrefHelperRef.definingClass).methods.first {
            it.name == installPrefHelperRef.name && it.parameterTypes == installPrefHelperRef.parameterTypes
        }
        val by3Type = installPrefHelper.implementation!!.instructions.firstNotNullOf { insn ->
            if (insn.opcode == Opcode.NEW_INSTANCE) {
                val t = ((insn as ReferenceInstruction).reference as TypeReference).type
                val cls = classDefByOrNull(t)
                if (cls != null && cls.methods.any { m ->
                        m.name == "<init>" && m.parameterTypes.size == 6 &&
                            m.parameterTypes[0].toString() == "I" && m.parameterTypes[5].toString() == "Z"
                    }
                ) t else null
            } else null
        }
        val dy3Type = classDefBy(by3Type).methods.firstNotNullOf { m ->
            m.implementation?.instructions?.firstNotNullOfOrNull { insn ->
                if (insn.opcode == Opcode.NEW_INSTANCE) {
                    val t = ((insn as ReferenceInstruction).reference as TypeReference).type
                    val cls = classDefByOrNull(t)
                    if (cls != null && cls.methods.any { cm ->
                            cm.name == "<init>" && cm.parameterTypes.size == 6 &&
                                cm.parameterTypes[0].toString() == "I" && cm.parameterTypes[5].toString() == "Z"
                        }
                    ) t else null
                } else null
            }
        }
        val qx3Type = classDefBy(dy3Type).methods.firstNotNullOf { m ->
            m.implementation?.instructions?.firstNotNullOfOrNull { insn ->
                if (insn.opcode == Opcode.NEW_INSTANCE) {
                    val t = ((insn as ReferenceInstruction).reference as TypeReference).type
                    val cls = classDefByOrNull(t)
                    if (cls != null && cls.methods.any { cm ->
                            cm.name == "<init>" && cm.parameterTypes.size == 2 && cm.parameterTypes[0].toString() == "I"
                        }
                    ) t else null
                } else null
            }
        }
        val tx3Type = classDefBy(qx3Type).methods.firstNotNullOf { m ->
            m.implementation?.instructions?.firstNotNullOfOrNull { insn ->
                if (insn.opcode == Opcode.NEW_INSTANCE) {
                    val t = ((insn as ReferenceInstruction).reference as TypeReference).type
                    val cls = classDefByOrNull(t)
                    if (cls != null && cls.methods.any { cm ->
                            cm.name == "<init>" && cm.parameterTypes == listOf("I")
                        }
                    ) t else null
                } else null
            }
        }
        val tx3Render = mutableClassDefBy(tx3Type).methods.first { it.name != "<init>" && it.parameterTypes.size == 2 }
        if (!hasMethodCall(tx3Render, SHEVERY_BRIDGE_CLASS, "overrideShizukuSummary")) {
            val insns = tx3Render.instructions
            val strResIdx = insns.indexOfFirst { insn ->
                val mr = (insn as? ReferenceInstruction)?.reference as? MethodReference
                mr != null && mr.parameterTypes.size == 2 &&
                    mr.parameterTypes[1].toString() == "I" && mr.returnType == "Ljava/lang/String;"
            }
            require(strResIdx >= 0) { "stringResource call not found in InstallationPreference subtitle lambda" }
            val moveIdx = strResIdx + 1
            val outReg = (insns[moveIdx] as OneRegisterInstruction).registerA
            val overrideSmali = if (outReg <= 15) {
                """
                    invoke-static {}, Lcom/aurora/store/AuroraApp;->readSheveryTick()I
                    invoke-static {v$outReg}, $SHEVERY_BRIDGE_CLASS->overrideShizukuSummary(Ljava/lang/String;)Ljava/lang/String;
                    move-result-object v$outReg
                """.trimIndent()
            } else {
                """
                    invoke-static {}, Lcom/aurora/store/AuroraApp;->readSheveryTick()I
                    move-object/from16 v0, v$outReg
                    invoke-static {v0}, $SHEVERY_BRIDGE_CLASS->overrideShizukuSummary(Ljava/lang/String;)Ljava/lang/String;
                    move-result-object v0
                    move-object/from16 v$outReg, v0
                """.trimIndent()
            }
            tx3Render.addInstructions(moveIdx + 1, overrideSmali)
        }
    }
}
