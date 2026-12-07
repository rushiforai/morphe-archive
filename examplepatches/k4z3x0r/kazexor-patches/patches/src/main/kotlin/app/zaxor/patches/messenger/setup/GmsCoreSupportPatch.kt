// patches/src/main/kotlin/app/zaxor/patches/messenger/setup/GmsCoreSupportPatch.kt
// Kotlin / Morphe Patcher 2.7 / GmsCore / microG-RE compatibility for de-Googled devices (0 LX/* pins)

package app.zaxor.patches.messenger.setup

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringOption
import app.zaxor.patches.messenger.settings.messengerSettingsMenuPatch
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_SETUP
import app.zaxor.patches.messenger.shared.MessengerConstants.COMPATIBILITY_MESSENGER
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_FILE
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_PREFIX
import app.zaxor.patches.messenger.shared.MessengerConstants.SYSTEM_CALLS_CLASS
import app.zaxor.patches.messenger.shared.MessengerFeatureId
import app.zaxor.patches.messenger.shared.ensureManifestMetaData
import app.zaxor.patches.messenger.shared.ensureMessengerLifecycleHooked
import app.zaxor.patches.messenger.shared.ensureQueriesPackage
import app.zaxor.patches.messenger.shared.hookId
import app.zaxor.patches.messenger.shared.markMessengerFeatureApplied
import app.zaxor.patches.messenger.shared.parameterRegister
import app.zaxor.patches.messenger.shared.stringConstants
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import org.w3c.dom.Attr
import org.w3c.dom.Element

private const val GMS_PKG = "com.google.android.gms"
private const val C2DM_PREFIX = "com.google.android.c2dm"
private const val GSF_CONTENT = "content://com.google.android.gsf."
private const val GMS_CONTENT = "content://com.google.android.gms."
private const val SPOOFED_META_SHA1 = "8a3c4b262d721acd49a4bf97d5213199c86fa2b9"

private val GMS_PROVIDER_AND_PERM_PREFIXES = listOf(
    "com.google.android.gms.chimera",
    "com.google.android.gms.phenotype",
    "com.google.android.gms.fonts",
    "com.google.android.gms.auth_account",
    "com.google.android.gms.clearcut.public",
    "com.google.android.gms.permission.",
    "com.google.android.gms.auth.api.phone.",
)

private val COMPONENT_TAGS = setOf("activity", "activity-alias", "service", "receiver", "provider")

private fun rewriteGmsString(s: String, vendor: String): String? = when {
    s == GMS_PKG -> "$vendor.android.gms"
    s.startsWith("$C2DM_PREFIX.") -> "$vendor.android.c2dm." + s.removePrefix("$C2DM_PREFIX.")
    s.startsWith(GSF_CONTENT) -> "content://$vendor.android.gsf." + s.removePrefix(GSF_CONTENT)
    s.startsWith(GMS_CONTENT) -> "content://$vendor.android.gms." + s.removePrefix(GMS_CONTENT)
    GMS_PROVIDER_AND_PERM_PREFIXES.any { s.startsWith(it) } ->
        "$vendor.android.gms." + s.removePrefix("$GMS_PKG.")
    else -> null
}

@Suppress("unused")
val gmsCoreSupportPatch = patch(
    name = "GmsCore support",
    description = "Redirects Google Play Services, C2DM push, and CredentialManager availability checks to microG / GmsCore so Messenger runs on de-Googled devices without Play Services. [Opt-in]",
    default = false,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_SETUP)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    val vendorOption = stringOption(
        key = "gmsCoreVendorGroupId",
        default = "app.revanced",
        title = "GmsCore vendor group ID",
        description = "Package prefix of your installed GmsCore / microG provider (default app.revanced).",
        required = true,
    ) { !it.isNullOrBlank() && '.' in it }

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.GMSCORE_SUPPORT)
        val vendor = vendorOption.value?.trim() ?: "app.revanced"

        // Flag runtime helper that GmsCore routing is active with the configured vendor prefix
        val onCreate = ensureMessengerLifecycleHooked()
        onCreate.addInstructions(
            0,
            """
                const-string/jumbo v0, "$vendor"
                invoke-static {v0}, $SYSTEM_CALLS_CLASS->setGmscoreVendor(Ljava/lang/String;)V
                const/4 v0, 0x1
                invoke-static {v0}, $SYSTEM_CALLS_CLASS->setGmscoreBundled(Z)V
            """.trimIndent(),
        )

        // 1) Manifest rewrites (never rewrite component android:name classes or Android Auto car.application!)
        var manifestRewrites = 0
        document("AndroidManifest.xml").use { doc ->
            val elements = doc.getElementsByTagName("*")
            for (i in 0 until elements.length) {
                val el = elements.item(i) as? Element ?: continue
                val tag = el.tagName
                val attrs = el.attributes
                for (j in 0 until attrs.length) {
                    val attr = attrs.item(j) as? Attr ?: continue
                    if (attr.name == "android:name" && tag in COMPONENT_TAGS) continue
                    if (tag == "meta-data" && attr.value == "com.google.android.gms.car.application") continue
                    val replaced = rewriteGmsString(attr.value, vendor)
                    if (replaced != null) {
                        attr.value = replaced
                        manifestRewrites++
                    }
                }
            }
            doc.ensureQueriesPackage("$vendor.android.gms")
            doc.ensureManifestMetaData("$vendor.android.gms.SPOOFED_PACKAGE_SIGNATURE", SPOOFED_META_SHA1)
        }

        // 2) Structural hooks: Play Services availability + Android 14+ CredentialManager bypass + DEX string rewrites
        var gmsAvailTarget: Pair<String, String>? = null
        val credTargets = LinkedHashSet<Pair<String, String>>()
        val stringClasses = LinkedHashSet<String>()

        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            val hasCredField = cls.instanceFields.any { it.type == "Landroid/credentials/CredentialManager;" }
            var hasGmsStr = false

            for (m in cls.methods) {
                val impl = m.implementation ?: continue
                val strs = m.stringConstants()
                if (gmsAvailTarget == null &&
                    m.returnType == "I" &&
                    m.parameterTypes.map { it.toString() } == listOf("Landroid/content/Context;", "I") &&
                    "MetadataValueReader" in strs &&
                    GMS_PKG in strs
                ) {
                    gmsAvailTarget = cls.type to m.hookId()
                }
                if (hasCredField && m.name == "isAvailableOnDevice" && m.parameterTypes.isEmpty() && m.returnType == "Z") {
                    credTargets.add(cls.type to m.hookId())
                }
                if (!hasGmsStr && strs.any { rewriteGmsString(it, vendor) != null }) {
                    hasGmsStr = true
                }
            }
            if (hasGmsStr) stringClasses.add(cls.type)
        }

        var hooked = 0
        gmsAvailTarget?.let { (clsType, methodId) ->
            val m = mutableClassDefBy(clsType).methods.first { it.hookId() == methodId }
            val code = m.implementation!!.instructions.toList()
            for (retIdx in code.indices.filter { code[it].opcode == Opcode.RETURN }.sortedDescending()) {
                val resReg = (code[retIdx] as OneRegisterInstruction).registerA
                m.replaceInstruction(
                    retIdx,
                    "invoke-static/range {v$resReg .. v$resReg}, $SYSTEM_CALLS_CLASS->gmsAvailability(I)I",
                )
                m.addInstructions(
                    retIdx + 1,
                    """
                        move-result v$resReg
                        return v$resReg
                    """.trimIndent(),
                )
                hooked++
            }
        }

        for ((clsType, methodId) in credTargets) {
            val m = mutableClassDefBy(clsType).methods.first { it.hookId() == methodId }
            val code = m.implementation!!.instructions.toList()
            for (retIdx in code.indices.filter { code[it].opcode == Opcode.RETURN }.sortedDescending()) {
                val r = (code[retIdx] as OneRegisterInstruction).registerA
                m.replaceInstruction(
                    retIdx,
                    "invoke-static/range {v$r .. v$r}, $SYSTEM_CALLS_CLASS->shouldBypassPlatformCredentialManager(Z)Z",
                )
                m.addInstructions(
                    retIdx + 1,
                    """
                        move-result v$r
                        return v$r
                    """.trimIndent(),
                )
                hooked++
            }
        }

        var dexRewrites = 0
        for (clsType in stringClasses) {
            val mutCls = mutableClassDefBy(clsType)
            for (m in mutCls.methods) {
                val code = m.implementation?.instructions?.toList() ?: continue
                for (i in code.indices) {
                    val ins = code[i]
                    if (ins.opcode != Opcode.CONST_STRING && ins.opcode != Opcode.CONST_STRING_JUMBO) continue
                    val str = ((ins as ReferenceInstruction).reference as? StringReference)?.string ?: continue
                    val replaced = rewriteGmsString(str, vendor) ?: continue
                    val reg = (ins as OneRegisterInstruction).registerA
                    m.replaceInstruction(i, "const-string/jumbo v$reg, \"$replaced\"")
                    dexRewrites++
                }
            }
        }

        if (manifestRewrites == 0 || dexRewrites == 0 || hooked == 0) {
            throw PatchException("Messenger gmsCoreSupport: Incomplete match (manifest=$manifestRewrites, dex=$dexRewrites, hooks=$hooked)")
        }
    }
}
