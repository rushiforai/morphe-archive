package app.zdrgon.patches.goatlas.misc

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructionsOrNull
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.AvailabilityResolver
import app.morphe.patcher.patch.InstallerType
import app.morphe.patcher.patch.PatchAvailability
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.zdrgon.patches.goatlas.shared.Constants.COMPATIBILITY_GOATLAS
import app.zdrgon.patches.goatlas.shared.Strings
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import java.util.logging.Logger
import org.w3c.dom.Element

private object GoogleSignInDispatchFingerprint : Fingerprint(
    definingClass = "Leb/l;",
    name = "c",
    returnType = "V",
    parameters = listOf("Ljava/lang/Object;", "LO3/r;"),
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    strings = listOf(
        Strings.MICROG_PARAMS_STRING,
        Strings.MICROG_SERVER_CLIENT_ID_STRING,
        Strings.MICROG_NO_PROVIDER_STRING,
    ),
)

private val microgManifestPatch = resourcePatch(
    description = Strings.MICROG_MANIFEST_DESCRIPTION,
) {
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        document("AndroidManifest.xml").use { manifest ->
            fun all(tag: String) = manifest.getElementsByTagName(tag).let { nodes ->
                (0 until nodes.length).map { nodes.item(it) as Element }
            }
            val root = manifest.documentElement ?: throw PatchException(Strings.MICROG_SHAPE_MISMATCH)
            var retargeted = 0
            for (element in all("*")) {
                val attrs = element.attributes
                for (j in 0 until attrs.length) {
                    val attr = attrs.item(j)
                    if (attr.nodeValue.contains("com.google.android.c2dm")) {
                        attr.nodeValue = attr.nodeValue.replace("com.google.android.c2dm", "app.revanced.android.c2dm")
                        retargeted++
                    }
                }
            }
            logger.info("GoAtlas microG: $retargeted c2dm attribute(s) retargeted.")
            val queries = all("queries").firstOrNull { it.parentNode == root }
                ?: manifest.createElement("queries").also { root.insertBefore(it, root.firstChild) }
            val visible = queries.getElementsByTagName("package").let { nodes ->
                (0 until nodes.length).any {
                    (nodes.item(it) as Element).getAttribute("android:name") == Strings.MICROG_PACKAGE
                }
            }
            if (!visible) {
                queries.appendChild(manifest.createElement("package").apply {
                    setAttribute("android:name", Strings.MICROG_PACKAGE)
                })
            }
            val applications = all("application")
            if (applications.size != 1) throw PatchException(Strings.MICROG_SHAPE_MISMATCH)
            val application = applications.single()
            fun meta(name: String, value: String) {
                application.appendChild(manifest.createElement("meta-data").apply {
                    setAttribute("android:name", name)
                    setAttribute("android:value", value)
                })
            }
            meta(Strings.MICROG_SPOOFED_PACKAGE_NAME, Strings.MICROG_STOCK_PACKAGE)
            meta(Strings.MICROG_SPOOFED_PACKAGE_SIGNATURE, Strings.MICROG_STOCK_CERT_SHA1)
            meta(Strings.MICROG_PACKAGE_NAME_VENDOR, Strings.MICROG_PACKAGE)
            meta(Strings.MICROG_PACKAGE_NAME_GMS, Strings.MICROG_PACKAGE)
            logger.info(Strings.MICROG_MANIFEST_LOG)
        }
    }
}

@Suppress("unused")
val googleSignInMicrogPatch = bytecodePatch(
    name = Strings.MICROG_PATCH_NAME,
    description = Strings.MICROG_PATCH_DESCRIPTION,
    default = true,
) {
    compatibleWith(COMPATIBILITY_GOATLAS)
    extendWith("extensions/extension.mpe")
    availability(AvailabilityResolver { installer, _ ->
        if (installer == InstallerType.MOUNT) PatchAvailability.UNAVAILABLE else PatchAvailability.ENABLED
    })
    dependsOn(microgManifestPatch)

    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val method = GoogleSignInDispatchFingerprint.method
        if (method.implementation!!.instructions.size != 488) {
            throw PatchException(Strings.MICROG_SHAPE_MISMATCH)
        }
        method.addInstructions(
            0,
            """
                move-object/from16 v6, p0
                move-object/from16 v7, p1
                move-object/from16 v8, p2
                iget v0, v6, Leb/l;->a:I
                const/4 v1, 0x1
                if-eq v0, v1, :goatlas_microg_get_credential
                const/4 v1, 0x2
                if-eq v0, v1, :goatlas_microg_unit_2
                const/4 v1, 0x3
                if-eq v0, v1, :goatlas_microg_unit_0
                const/4 v1, 0x0
                if-eq v0, v1, :goatlas_microg_original
                const/4 v1, 0x4
                if-eq v0, v1, :goatlas_microg_original
                const/4 v1, 0x3
                goto :goatlas_microg_unit
                :goatlas_microg_unit_2
                const/4 v1, 0x2
                goto :goatlas_microg_unit
                :goatlas_microg_unit_0
                const/4 v1, 0x0
                :goatlas_microg_unit
                new-instance v0, Leb/k;
                invoke-direct { v0, v8, v1 }, Leb/k;-><init>(LO3/r;I)V
                const-class v1, Lmb/t;
                invoke-static { v0, v1 }, Lapp/template/extension/goatlas/GmsCoreSignIn;->completeUnit(Ljava/lang/Object;Ljava/lang/Class;)V
                return-void
                :goatlas_microg_get_credential
                check-cast v7, Ljava/util/List;
                const/4 v0, 0x0
                invoke-interface { v7, v0 }, Ljava/util/List;->get(I)Ljava/lang/Object;
                move-result-object v0
                check-cast v0, Leb/h;
                iget-object v1, v0, Leb/h;->c:Ljava/lang/String;
                iget-boolean v2, v0, Leb/h;->a:Z
                iget-object v3, v0, Leb/h;->b:Leb/g;
                iget-boolean v3, v3, Leb/g;->a:Z
                iget-object v0, v6, Leb/l;->b:Leb/q;
                iget-object v0, v0, Leb/q;->e:Lg2/A;
                check-cast v0, Landroid/app/Activity;
                new-instance v4, Leb/k;
                const/4 v5, 0x4
                invoke-direct { v4, v8, v5 }, Leb/k;-><init>(LO3/r;I)V
                const-class v5, Leb/j;
                const-class v6, Leb/e;
                const-class v7, Lmb/t;
                invoke-static/range { v0 .. v7 }, Lapp/template/extension/goatlas/GmsCoreSignIn;->getCredential(Landroid/app/Activity;Ljava/lang/String;ZZLjava/lang/Object;Ljava/lang/Class;Ljava/lang/Class;Ljava/lang/Class;)V
                return-void
                :goatlas_microg_original
                nop
            """,
        )
        val replacements = mapOf(
            "com.google.android.gms" to "app.revanced.android.gms",
            "com.google.android.c2dm.permission.RECEIVE" to "app.revanced.android.c2dm.permission.RECEIVE",
            "com.google.android.c2dm.permission.SEND" to "app.revanced.android.c2dm.permission.SEND",
            "com.google.android.c2dm.intent.RECEIVE" to "app.revanced.android.c2dm.intent.RECEIVE",
            "com.google.android.c2dm.intent.REGISTER" to "app.revanced.android.c2dm.intent.REGISTER",
            "com.google.android.c2dm.intent.UNREGISTER" to "app.revanced.android.c2dm.intent.UNREGISTER",
            "com.google.android.gcm.intent.SEND" to "app.revanced.android.gcm.intent.SEND",
            "com.google.iid.TOKEN_REQUEST" to "app.revanced.iid.TOKEN_REQUEST",
        )
        var rewritten = 0
        classDefForEach { classDef ->
            val hasTarget = classDef.methods.any { method ->
                method.instructionsOrNull?.any { insn ->
                    val ref = (insn as? ReferenceInstruction)?.reference as? StringReference
                    ref != null && replacements.containsKey(ref.string)
                } == true
            }
            if (!hasTarget) return@classDefForEach
            mutableClassDefBy(classDef).methods.forEach { method ->
                val insns = method.instructionsOrNull?.toList() ?: return@forEach
                insns.forEachIndexed { index, insn ->
                    if (insn.opcode != Opcode.CONST_STRING && insn.opcode != Opcode.CONST_STRING_JUMBO) {
                        return@forEachIndexed
                    }
                    val ref = (insn as? ReferenceInstruction)?.reference as? StringReference ?: return@forEachIndexed
                    val newValue = replacements[ref.string] ?: return@forEachIndexed
                    val register = (insn as OneRegisterInstruction).registerA
                    val opcode = if (insn.opcode == Opcode.CONST_STRING) "const-string" else "const-string/jumbo"
                    method.replaceInstruction(index, "$opcode v$register, \"$newValue\"")
                    rewritten++
                }
            }
        }
        logger.info("GoAtlas microG: rewrote $rewritten Google services string(s) to MicroG-RE.")
        logger.info(Strings.MICROG_LOG_INSTALLED)
    }
}
