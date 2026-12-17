package app.aurorabackends.aurora

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableField.Companion.toMutable
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction10x
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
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

private val appInstallerGetPreferredFingerprint = Fingerprint(
    parameters = listOf("Z"),
    strings = listOf(
        "PREFERENCE_INSTALLER_ID",
        " installer unavailable, falling back to session installer",
    ),
)

private val canInstallSilentlyFingerprint = Fingerprint(
    returnType = "Z",
    parameters = listOf("I", "Landroid/content/Context;", "Ljava/lang/String;"),
    strings = listOf("PREFERENCE_INSTALLER_ID", "com.aurora.store"),
)

private val shizukuInstallVersionFingerprint = Fingerprint(
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "Ljava/lang/String;", "J"),
    strings = listOf("Received session install request for ", "install-commit"),
)

private val nativeInstallerInstallFingerprint = Fingerprint(
    returnType = "V",
    parameters = listOf("Lcom/aurora/store/data/room/download/Download;"),
    strings = listOf(
        "Received native install request for ",
        "android.intent.action.INSTALL_PACKAGE",
    ),
)

private val getAvailableInstallersInfoFingerprint = Fingerprint(
    returnType = "Ljava/util/List;",
    parameters = listOf("Landroid/content/Context;", "Z"),
    strings = listOf(
        "com.android.vending",
        "com.aurora.services",
        "io.github.muntashirakon.AppManager",
    ),
)

private val installationPreferenceScreenFingerprint = Fingerprint(
    returnType = "V",
    strings = listOf(
        "PREFERENCE_INSTALLER_ID",
        "com.android.vending",
        "com.aurora.services",
    ),
    custom = { method, _ ->
        method.parameterTypes.size == 3 && method.parameterTypes[2].toString() == "I"
    },
)

private val dhizukuResourcePatch = resourcePatch(
    name = "Dhizuku & native installer resources",
    default = true,
) {
    compatibleWith(COMPATIBILITY_AURORA_485)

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

            if (!hasNode("uses-permission", "name", "com.rosan.dhizuku.permission.API")) {
                manifestRoot.insertBefore(
                    element("uses-permission", mapOf("android:name" to "com.rosan.dhizuku.permission.API")),
                    application,
                )
            }

            val existingQueries = document.getElementsByTagName("queries")
            val queriesEl: Element = if (existingQueries.length > 0) {
                existingQueries.item(0) as Element
            } else {
                document.createElement("queries").also { manifestRoot.insertBefore(it, application) }
            }

            if (!hasNode("package", "name", "com.rosan.dhizuku")) {
                queriesEl.appendChild(element("package", mapOf("android:name" to "com.rosan.dhizuku")))
            }
            if (!hasNode("provider", "authorities", "com.rosan.dhizuku.server.provider")) {
                queriesEl.appendChild(
                    element("provider", mapOf("android:authorities" to "com.rosan.dhizuku.server.provider")),
                )
            }
            if (!hasNode("action", "name", "com.rosan.dhizuku.server.provider")) {
                queriesEl.appendChild(
                    document.createElement("intent").apply {
                        appendChild(element("action", mapOf("android:name" to "com.rosan.dhizuku.server.provider")))
                    },
                )
            }
            if (!hasNode("action", "name", "com.rosan.dhizuku.action.request.permission")) {
                queriesEl.appendChild(
                    document.createElement("intent").apply {
                        appendChild(
                            element("action", mapOf("android:name" to "com.rosan.dhizuku.action.request.permission")),
                        )
                    },
                )
            }
            if (!hasNode("action", "name", "android.intent.action.INSTALL_PACKAGE")) {
                queriesEl.appendChild(
                    document.createElement("intent").apply {
                        appendChild(element("action", mapOf("android:name" to "android.intent.action.INSTALL_PACKAGE")))
                        appendChild(element("data", mapOf("android:mimeType" to "application/vnd.android.package-archive")))
                    },
                )
            }
            if (!hasNode("action", "name", "android.intent.action.VIEW")) {
                queriesEl.appendChild(
                    document.createElement("intent").apply {
                        appendChild(element("action", mapOf("android:name" to "android.intent.action.VIEW")))
                        appendChild(element("data", mapOf("android:mimeType" to "application/vnd.android.package-archive")))
                    },
                )
            }
        }
    }
}

@Suppress("unused")
val dhizukuInstallerPatch = bytecodePatch(
    name = "Dhizuku & native installer picker",
    description = "Adds direct Dhizuku (Device Owner) installer with split APK & shared library support, silent background updates, and manual system installer picker (4.8.5 only — Dhizuku is built into Aurora Store 4.8.6+).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_AURORA_485)
    dependsOn(dhizukuResourcePatch)
    extendWith("extensions/extension.mpe")

    execute {
        ensureBridgeInitInAuroraApp()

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
                if (sup != null && sup.methods.any { it.name == "<init>" && it.parameterTypes == listOf("I") } &&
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

        // Inject dhizukuTick state + read/bump methods + Runnable interface onto AuroraApp
        if (auroraAppMutable.fields.none { it.name == "dhizukuTick" }) {
            auroraAppMutable.staticFields.add(
                ImmutableField(
                    "Lcom/aurora/store/AuroraApp;",
                    "dhizukuTick",
                    intStateImplClass.type,
                    AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
                    null,
                    emptySet(),
                    null,
                ).toMutable(),
            )
        }
        if (auroraAppMutable.methods.none { it.name == "readDhizukuTick" }) {
            val readMethod = ImmutableMethod(
                "Lcom/aurora/store/AuroraApp;",
                "readDhizukuTick",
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
                    sget-object v0, Lcom/aurora/store/AuroraApp;->dhizukuTick:${intStateImplClass.type}
                    if-nez v0, :has_tick
                    const/4 v0, 0x0
                    return v0
                    :has_tick
                    invoke-virtual {v0}, ${intStateImplClass.type}->getIntValue()I
                    move-result v0
                    return v0
                """.trimIndent(),
            )
            auroraAppMutable.methods.add(readMethod)
        }
        if (auroraAppMutable.methods.none { it.name == "bumpDhizukuTick" }) {
            val bumpMethod = ImmutableMethod(
                "Lcom/aurora/store/AuroraApp;",
                "bumpDhizukuTick",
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
                    sget-object v0, Lcom/aurora/store/AuroraApp;->dhizukuTick:${intStateImplClass.type}
                    if-nez v0, :has_tick_bump
                    return-void
                    :has_tick_bump
                    invoke-virtual {v0}, ${intStateImplClass.type}->getIntValue()I
                    move-result v1
                    add-int/lit8 v1, v1, 0x1
                    invoke-virtual {v0, v1}, ${intStateImplClass.type}->$intStateSetterName(I)V
                    return-void
                """.trimIndent(),
            )
            auroraAppMutable.methods.add(bumpMethod)
        }
        if (!auroraAppMutable.interfaces.contains("Ljava/lang/Runnable;")) {
            auroraAppMutable.interfaces.add("Ljava/lang/Runnable;")
        }
        if (auroraAppMutable.methods.none { it.name == "run" && it.parameterTypes.isEmpty() }) {
            val runMethod = ImmutableMethod(
                "Lcom/aurora/store/AuroraApp;",
                "run",
                emptyList(),
                "V",
                AccessFlags.PUBLIC.value,
                emptySet(),
                null,
                MutableMethodImplementation(1).apply {
                    addInstruction(BuilderInstruction10x(Opcode.RETURN_VOID))
                },
            ).toMutable()
            runMethod.replaceOrInit(
                """
                    invoke-static {}, Lcom/aurora/store/AuroraApp;->bumpDhizukuTick()V
                    return-void
                """.trimIndent(),
            )
            auroraAppMutable.methods.add(runMethod)
        }
        if (!hasMethodCall(auroraOnCreate, BRIDGE_CLASS, "setTickBumper")) {
            val superIdx = auroraOnCreate.instructions.indexOfFirst { insn ->
                insn.opcode == Opcode.INVOKE_SUPER
            }
            require(superIdx >= 0) { "invoke-super not found in AuroraApp.onCreate" }
            auroraOnCreate.addInstructions(
                superIdx + 1,
                """
                    const/4 v2, 0x0
                    new-instance v1, ${intStateImplClass.type}
                    invoke-direct {v1, v2}, ${intStateImplClass.type}-><init>(I)V
                    sput-object v1, Lcom/aurora/store/AuroraApp;->dhizukuTick:${intStateImplClass.type}
                    invoke-static {p0}, $BRIDGE_CLASS->setTickBumper(Ljava/lang/Runnable;)V
                """.trimIndent(),
            )
        }

        // 1. ShizukuInstaller & AppInstaller: route Dhizuku & silent updates
        val shizukuInstallMethod = shizukuInstallVersionFingerprint.method
        val shizukuInstallerClass = classDefBy(shizukuInstallMethod.definingClass)
        val installerBaseClass = classDefBy(shizukuInstallerClass.superclass!!)

        val appInstallerGetPreferred = appInstallerGetPreferredFingerprint.method
        val appInstallerClass = classDefBy(appInstallerGetPreferred.definingClass)
        val shizukuInstallerField = appInstallerClass.fields.first { it.type == shizukuInstallerClass.type }
        val appInstallerContextField = appInstallerClass.fields.first { it.type == "Landroid/content/Context;" }

        if (!hasBridgeHook(appInstallerGetPreferred)) {
            appInstallerGetPreferred.addInstructions(
                0,
                """
                    iget-object v0, p0, ${appInstallerContextField.definingClass}->${appInstallerContextField.name}:Landroid/content/Context;
                    invoke-static {v0}, $BRIDGE_CLASS->isDhizukuReady(Landroid/content/Context;)Z
                    move-result v0
                    if-eqz v0, :default_preferred_installer
                    iget-object v0, p0, ${shizukuInstallerField.definingClass}->${shizukuInstallerField.name}:${shizukuInstallerField.type}
                    return-object v0
                    :default_preferred_installer
                """.trimIndent(),
            )
        }

        val canInstallSilently = canInstallSilentlyFingerprint.method
        if (!hasBridgeHook(canInstallSilently)) {
            canInstallSilently.addInstructions(
                0,
                """
                    invoke-static {p1}, $BRIDGE_CLASS->isDhizukuReady(Landroid/content/Context;)Z
                    move-result v0
                    if-eqz v0, :default_can_silent
                    const/4 v0, 0x1
                    return v0
                    :default_can_silent
                """.trimIndent(),
            )
        }

        if (!hasBridgeHook(shizukuInstallMethod)) {
            val shizukuCtxField = shizukuInstallerClass.fields.first { it.type == "Landroid/content/Context;" }
            val getFilesMethod = installerBaseClass.methods.first {
                it.parameterTypes == listOf("Ljava/lang/String;", "Ljava/lang/String;", "J") &&
                    it.returnType == "Ljava/util/ArrayList;"
            }
            val getDownloadMethod = installerBaseClass.methods.first {
                it.parameterTypes.isEmpty() && it.returnType == "Lcom/aurora/store/data/room/download/Download;"
            }
            val onSuccessMethod = installerBaseClass.methods.first {
                it.parameterTypes.isEmpty() &&
                    it.returnType == "V" &&
                    it.implementation?.instructions?.any { insn ->
                        ((insn as? ReferenceInstruction)?.reference as? StringReference)?.string == "PREFERENCE_AUTO_DELETE"
                    } == true
            }
            val postErrorDequeueMethod = shizukuInstallerClass.methods.first {
                it.parameterTypes == listOf("Ljava/lang/String;", "Ljava/lang/String;", "Ljava/lang/String;") &&
                    it.returnType == "V"
            }
            val recordPlayMethod = canInstallSilentlyFingerprint.classDef.methods.first {
                it.parameterTypes == listOf("Landroid/content/Context;", "Ljava/lang/String;") &&
                    it.returnType == "V" &&
                    it.implementation?.instructions?.any { insn ->
                        ((insn as? ReferenceInstruction)?.reference as? StringReference)?.string == "PREFERENCE_PLAY_ATTRIBUTED_INSTALLS"
                    } == true
            }
            val downloadPkgMethod = classDefBy("Lcom/aurora/store/data/room/download/Download;").methods.first {
                it.parameterTypes.isEmpty() &&
                    it.returnType == "Ljava/lang/String;" &&
                    it.implementation?.instructions?.any { insn ->
                        val fr = (insn as? ReferenceInstruction)?.reference as? FieldReference
                        fr?.name == "packageName"
                    } == true
            }

            shizukuInstallMethod.addInstructions(
                0,
                """
                    move-object/from16 v0, p0
                    iget-object v1, v0, ${shizukuCtxField.definingClass}->${shizukuCtxField.name}:Landroid/content/Context;
                    invoke-static {v1}, $BRIDGE_CLASS->isDhizukuEnabled(Landroid/content/Context;)Z
                    move-result v2
                    if-eqz v2, :normal_shizuku_install
                    move-object/from16 v1, p1
                    move-object/from16 v2, p2
                    move-wide/from16 v3, p3
                    invoke-virtual/range {v0 .. v4}, ${installerBaseClass.type}->${getFilesMethod.name}(Ljava/lang/String;Ljava/lang/String;J)Ljava/util/ArrayList;
                    move-result-object v6
                    iget-object v1, v0, ${shizukuCtxField.definingClass}->${shizukuCtxField.name}:Landroid/content/Context;
                    move-object/from16 v2, p1
                    move-object/from16 v3, p2
                    invoke-static {v1, v2, v3, v6}, $BRIDGE_CLASS->installViaDhizuku(Landroid/content/Context;Ljava/lang/String;Ljava/lang/String;Ljava/util/List;)Ljava/lang/String;
                    move-result-object v4
                    invoke-virtual {v4}, Ljava/lang/String;->isEmpty()Z
                    move-result v5
                    if-eqz v5, :dhizuku_install_error
                    invoke-virtual {v0}, ${installerBaseClass.type}->${getDownloadMethod.name}()Lcom/aurora/store/data/room/download/Download;
                    move-result-object v4
                    if-eqz v4, :dhizuku_done
                    invoke-virtual {v4}, Lcom/aurora/store/data/room/download/Download;->${downloadPkgMethod.name}()Ljava/lang/String;
                    move-result-object v4
                    invoke-virtual {v2, v4}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
                    move-result v4
                    if-eqz v4, :dhizuku_done
                    invoke-static {v1, v2}, ${recordPlayMethod.definingClass}->${recordPlayMethod.name}(Landroid/content/Context;Ljava/lang/String;)V
                    invoke-virtual {v0}, ${installerBaseClass.type}->${onSuccessMethod.name}()V
                    :dhizuku_done
                    return-void
                    :dhizuku_install_error
                    const-string v5, "Dhizuku installation failed"
                    invoke-virtual {v0, v2, v5, v4}, ${shizukuInstallerClass.type}->${postErrorDequeueMethod.name}(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)V
                    return-void
                    :normal_shizuku_install
                """.trimIndent(),
            )
        }

        // 2. NativeInstaller: route APK intents via manual installer picker
        val nativeInstallerClass = mutableClassDefBy(nativeInstallerInstallFingerprint.classDef.type)
        val nativeStartActivityHelper = nativeInstallerClass.methods.first { m ->
            m.parameterTypes.size == 2 &&
                m.parameterTypes[1].toString() == "Landroid/content/Intent;" &&
                m.implementation?.instructions?.any { insn ->
                    val mr = (insn as? ReferenceInstruction)?.reference as? MethodReference
                    mr?.definingClass == "Landroid/content/Context;" && mr.name == "startActivity"
                } == true
        }
        if (!hasBridgeHook(nativeStartActivityHelper)) {
            val helperInsns = nativeStartActivityHelper.instructions
            val startActIdx = helperInsns.indexOfFirst { insn ->
                val mr = (insn as? ReferenceInstruction)?.reference as? MethodReference
                mr?.definingClass == "Landroid/content/Context;" && mr.name == "startActivity"
            }
            val startInsn = helperInsns[startActIdx] as Instruction35c
            nativeStartActivityHelper.replaceInstruction(
                startActIdx,
                "invoke-static {v${startInsn.registerC}, v${startInsn.registerD}}, $BRIDGE_CLASS->launchNativeIntentWithFallback(Landroid/content/Context;Landroid/content/Intent;)V",
            )
        }

        // 3. Available Installers List & Installer Screen UI
        val getAvailableMethod = getAvailableInstallersInfoFingerprint.method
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
        val sessionEnumField = installerEnumClass.fields.first { it.name == "SESSION" }
        val nativeEnumField = installerEnumClass.fields.first { it.name == "NATIVE" }
        val providerField = installerInfoClass.fields.first { it.type == "Ljava/lang/String;" }
        val installerGetter = installerInfoClass.methods.first { m ->
            m.parameterTypes.isEmpty() && m.returnType == installerEnumType
        }
        val sampleStrResId = getAvailInsns.firstNotNullOf { insn ->
            if (insn is NarrowLiteralInstruction && insn.narrowLiteral > 0x7f000000) {
                insn.narrowLiteral
            } else {
                null
            }
        }

        if (!hasBridgeHook(getAvailableMethod)) {
            val retIdx = getAvailInsns.indexOfLast { it.opcode == Opcode.RETURN_OBJECT }
            require(retIdx > 0) { "return-object not found in getAvailableInstallersInfo" }
            val retReg = (getAvailInsns[retIdx] as OneRegisterInstruction).registerA
            getAvailableMethod.addInstructions(
                retIdx,
                """
                    new-instance v1, $installerInfoType
                    const/16 v2, 0x309
                    sget-object v3, $installerEnumType->${sessionEnumField.name}:$installerEnumType
                    invoke-static {}, Ljava/util/Collections;->emptyList()Ljava/util/List;
                    move-result-object v4
                    const v5, $sampleStrResId
                    const v6, $sampleStrResId
                    const v7, $sampleStrResId
                    const-string v8, "__DHIZUKU__"
                    invoke-direct/range {v1 .. v8}, $installerInfoType-><init>(I${installerEnumType}Ljava/util/List;IIILjava/lang/String;)V
                    invoke-static {v$retReg, v1}, $BRIDGE_CLASS->appendDhizukuItem(Ljava/util/List;Ljava/lang/Object;)Ljava/util/List;
                    move-result-object v$retReg
                """.trimIndent(),
            )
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
        val itemReg = argRegister(lambdaInsns[callToListItemIdx], 1)
        val selectedReg = argRegister(lambdaInsns[callToListItemIdx], 2)
        val listItemMethodRef = (lambdaInsns[callToListItemIdx] as ReferenceInstruction).reference as MethodReference

        val providerGetter = installerInfoClass.methods.first { m ->
            m.parameterTypes.isEmpty() && m.returnType == "Ljava/lang/String;" &&
                m.implementation?.instructions?.any { insn ->
                    val fr = (insn as? ReferenceInstruction)?.reference as? FieldReference
                    fr?.name == providerField.name
                } == true
        }

        if (!hasBridgeHook(installerItemLambdaMethod)) {
            installerItemLambdaMethod.addInstructions(
                callToListItemIdx,
                """
                    invoke-static {}, Lcom/aurora/store/AuroraApp;->readDhizukuTick()I
                    invoke-virtual {v$itemReg}, $installerInfoType->${providerGetter.name}()Ljava/lang/String;
                    move-result-object v8
                    invoke-static {v8, v$selectedReg}, $BRIDGE_CLASS->resolveItemSelected(Ljava/lang/String;Z)Z
                    move-result v$selectedReg
                """.trimIndent(),
            )
        }

        val listItemMutable = mutableClassDefBy(listItemMethodRef.definingClass).methods.first {
            it.name == listItemMethodRef.name && it.parameterTypes == listItemMethodRef.parameterTypes
        }
        if (!hasBridgeHook(listItemMutable)) {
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
            val rDesc = argRegister(liInsns[uiListItemCallIdx], 3)
            val gz3CallIdx = liInsns.indexOfFirst { insn ->
                val mr = (insn as? ReferenceInstruction)?.reference as? MethodReference
                mr?.definingClass == installerInfoType
            }
            require(gz3CallIdx >= 0) { "Lgz3 call not found in InstallerListItem" }
            val gz3Reg = (liInsns[gz3CallIdx] as Instruction35c).registerC
            val insertBeforeUiIdx = (uiListItemCallIdx - 1 downTo 0).first { idx ->
                liInsns[idx].opcode == Opcode.MOVE_OBJECT &&
                    (liInsns[idx] as OneRegisterInstruction).registerA == rSub
            } + 1
            listItemMutable.addInstructions(
                insertBeforeUiIdx,
                """
                    invoke-virtual {v$gz3Reg}, $installerInfoType->${providerGetter.name}()Ljava/lang/String;
                    move-result-object v9
                    invoke-static {v9}, $BRIDGE_CLASS->isDhizukuSentinel(Ljava/lang/String;)Z
                    move-result v9
                    if-eqz v9, :check_native_subtitle
                    invoke-static {}, $BRIDGE_CLASS->getDhizukuTitle()Ljava/lang/String;
                    move-result-object v$rTitle
                    invoke-static {}, $BRIDGE_CLASS->getDhizukuSubtitle()Ljava/lang/String;
                    move-result-object v$rSub
                    invoke-static {}, $BRIDGE_CLASS->getDhizukuDescription()Ljava/lang/String;
                    move-result-object v$rDesc
                    goto :keep_installer_texts
                    :check_native_subtitle
                    invoke-virtual {v$gz3Reg}, $installerInfoType->${installerGetter.name}()$installerEnumType
                    move-result-object v9
                    sget-object v10, $installerEnumType->${nativeEnumField.name}:$installerEnumType
                    if-ne v9, v10, :keep_installer_texts
                    invoke-static {v$rSub}, $BRIDGE_CLASS->overrideNativeSubtitle(Ljava/lang/String;)Ljava/lang/String;
                    move-result-object v$rSub
                    :keep_installer_texts
                """.trimIndent(),
            )
        }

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
        if (!hasBridgeHook(clickInvokeMethod)) {
            val infoField = clickLambdaMutable.fields.first { it.type == installerInfoType }
            val clickInsns = clickInvokeMethod.instructions
            val lastSgetIdx = clickInsns.indexOfLast { it.opcode == Opcode.SGET_OBJECT }
            val unitRef = (clickInsns[lastSgetIdx] as ReferenceInstruction).reference as FieldReference
            clickInvokeMethod.addInstructions(
                0,
                """
                    iget-object v0, p0, $clickLambdaType->${infoField.name}:$installerInfoType
                    invoke-virtual {v0}, $installerInfoType->${providerGetter.name}()Ljava/lang/String;
                    move-result-object v1
                    invoke-static {v1}, $BRIDGE_CLASS->isDhizukuSentinel(Ljava/lang/String;)Z
                    move-result v1
                    if-eqz v1, :not_dhizuku_click
                    invoke-static {}, $BRIDGE_CLASS->onDhizukuItemClicked()V
                    sget-object v0, ${unitRef.definingClass}->${unitRef.name}:${unitRef.type}
                    return-object v0
                    :not_dhizuku_click
                    const/4 v1, 0x0
                    const/4 v2, 0x0
                    invoke-static {v1, v2}, $BRIDGE_CLASS->setDhizukuEnabled(Landroid/content/Context;Z)V
                    invoke-virtual {v0}, $installerInfoType->${installerGetter.name}()$installerEnumType
                    move-result-object v0
                    sget-object v1, $installerEnumType->${nativeEnumField.name}:$installerEnumType
                    if-ne v0, v1, :not_native_click
                    invoke-static {}, $BRIDGE_CLASS->showNativeInstallerPickerDialog()V
                    :not_native_click
                """.trimIndent(),
            )
        }

        // 4. InstallationPreferenceScreen: display active Dhizuku / Native picker summary
        val installPrefScreen = installationPreferenceScreenFingerprint.method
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
        if (!hasBridgeHook(tx3Render)) {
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
                    invoke-static {}, Lcom/aurora/store/AuroraApp;->readDhizukuTick()I
                    invoke-static {v$outReg}, $BRIDGE_CLASS->overrideInstallerSummary(Ljava/lang/String;)Ljava/lang/String;
                    move-result-object v$outReg
                """.trimIndent()
            } else {
                """
                    invoke-static {}, Lcom/aurora/store/AuroraApp;->readDhizukuTick()I
                    move-object/from16 v0, v$outReg
                    invoke-static {v0}, $BRIDGE_CLASS->overrideInstallerSummary(Ljava/lang/String;)Ljava/lang/String;
                    move-result-object v0
                    move-object/from16 v$outReg, v0
                """.trimIndent()
            }
            tx3Render.addInstructions(moveIdx + 1, overrideSmali)
        }
    }
}
