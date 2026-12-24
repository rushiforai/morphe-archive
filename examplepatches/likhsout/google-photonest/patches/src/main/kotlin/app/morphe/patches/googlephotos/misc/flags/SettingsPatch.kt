package app.morphe.patches.googlephotos.misc.flags

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.resource.*
import app.morphe.patches.googlephotos.misc.extension.sharedExtensionPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.mapping.resourceMappingPatch
import app.morphe.util.returnEarly
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.*
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import org.w3c.dom.Element
import java.util.logging.Logger

private const val FLAG_MANAGER = "Lapp/morphe/extension/shared/patches/PhenotypeFlagManager;"

private val settingsThemeResourcePatch = resourcePatch {
    execute {
        document("AndroidManifest.xml").use { doc ->
            val activities = doc.getElementsByTagName("activity")
            for (i in 0 until activities.length) {
                val el = activities.item(i) as? Element ?: continue
                val name = el.getAttribute("android:name")
                if (name == "com.google.android.apps.photos.settings.InternalActivity" || name == ".settings.InternalActivity") {
                    el.setAttribute("android:theme", "@style/Theme.Photos")
                    break
                }
            }
        }
    }
}

@Suppress("unused")
val settingsPatch = bytecodePatch(
    name = "Morphe settings",
    description = "Adds the in-app Morphe Settings hub inside Google Photos Settings, including diagnostics, session logs, and shared settings screens for other Morphe patches.",
    default = true,
) {
    compatibleWith(AppCompatibilities.GOOGLE_PHOTOS)
    dependsOn(sharedExtensionPatch, resourceMappingPatch, settingsThemeResourcePatch)

    execute {
        SettingsActivityV2OnCreateFingerprint.method.addInstruction(0, "invoke-static {p0}, $FLAG_MANAGER->injectSettingsCardBoth(Landroid/app/Activity;)V")

        val internalStrId = if (hasResourceId(ResourceType.STRING, "photos_settings_internal")) resourceId(ResourceType.STRING, "photos_settings_internal") else null
        val tuneIconId = listOf("quantum_gm_ic_tune_vd_theme_24", "gs_discover_tune_vd_theme_24")
            .firstOrNull { hasResourceId(ResourceType.DRAWABLE, it) }
            ?.let { resourceId(ResourceType.DRAWABLE, it) }

        mutableClassDefBy(FLAG_MANAGER).apply {
            internalStrId?.let { id -> methods.firstOrNull { it.name == "getBoundInternalStringResId" }?.returnEarly(id.toInt()) }
            tuneIconId?.let { id -> methods.firstOrNull { it.name == "getBoundTuneIconResId" }?.returnEarly(id.toInt()) }
            if (hasResourceId(ResourceType.ID, "action_bar_container")) {
                val abId = resourceId(ResourceType.ID, "action_bar_container").toInt()
                methods.firstOrNull { it.name == "getBoundActionBarContainerId" }?.returnEarly(abId)
            }
        }

        val clinitFp = internalStrId?.let(::settingsMenuBuilderClinitFingerprint)
        var internalItemFieldRef: String? = null
        clinitFp?.methodOrNull?.let { clinitMethod ->
            val insns = clinitMethod.implementation?.instructions?.toList() ?: return@let
            val strIdx = insns.indexOfFirst { it is NarrowLiteralInstruction && it.narrowLiteral.toLong() == internalStrId }
            if (strIdx != -1) {
                ((strIdx + 1) until minOf(insns.size, strIdx + 15)).firstOrNull {
                    insns[it].opcode == Opcode.SPUT_OBJECT && (insns[it] as? ReferenceInstruction)?.reference is FieldReference
                }?.let { sputIdx ->
                    val fr = (insns[sputIdx] as ReferenceInstruction).reference as FieldReference
                    internalItemFieldRef = "${fr.definingClass}->${fr.name}:${fr.type}"
                }
                if (tuneIconId != null) {
                    val mask = tuneIconId and 0xffff0000L
                    for (i in (strIdx - 1) downTo maxOf(0, strIdx - 15)) {
                        val ins = insns[i]
                        if (ins is NarrowLiteralInstruction && ins is OneRegisterInstruction && (ins.narrowLiteral.toLong() and 0xffff0000L) == mask) {
                            clinitMethod.replaceInstruction(i, "const v${ins.registerA}, 0x${tuneIconId.toString(16)}")
                            break
                        }
                    }
                }
            }
        }

        val menuBuilderMethod = clinitFp?.let { settingsMenuBuilderFingerprint(it).methodOrNull }
        if (menuBuilderMethod != null && internalItemFieldRef != null) {
            val insns = menuBuilderMethod.implementation?.instructions?.toList()
            val itemAddIdx = insns?.indexOfFirst { it is ReferenceInstruction && it.reference.toString() == internalItemFieldRef } ?: -1
            if (itemAddIdx > 0 && insns != null) {
                for (i in (itemAddIdx - 1) downTo 0) {
                    if (insns[i].opcode == Opcode.IF_EQZ || insns[i].opcode == Opcode.IF_NEZ) {
                        menuBuilderMethod.replaceInstruction(i, "nop")
                        Logger.getLogger("SettingsPatch").info("Bound Settings menu item ($internalItemFieldRef in ${menuBuilderMethod.definingClass}->${menuBuilderMethod.name})")
                        break
                    }
                }
            }
        }

        StringResourceResolverFingerprint.methodOrNull?.addInstructions(
            0,
            """
                invoke-static {p0}, $FLAG_MANAGER->resolveSettingsString(I)Ljava/lang/String;
                move-result-object v0
                if-eqz v0, :cond_morphe_str
                return-object v0
                :cond_morphe_str
                nop
            """.trimIndent(),
        )
        InternalActivityOnCreateFingerprint.methodOrNull?.addInstructions(
            1,
            "invoke-static {p0}, $FLAG_MANAGER->hookInternalActivity(Landroid/app/Activity;)V\nreturn-void",
        )
        PhotosAboutSettingsActivityV2OnCreateFingerprint.methodOrNull?.addInstruction(
            0,
            "invoke-static {p0}, $FLAG_MANAGER->hookAboutActivity(Landroid/app/Activity;)V",
        )
    }
}
