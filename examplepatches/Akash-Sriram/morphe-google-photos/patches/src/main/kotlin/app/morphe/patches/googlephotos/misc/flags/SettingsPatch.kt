package app.morphe.patches.googlephotos.misc.flags

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resource.hasResourceId
import app.morphe.patcher.resource.resourceId
import app.morphe.patches.googlephotos.misc.extension.sharedExtensionPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.mapping.resourceMappingPatch
import app.morphe.util.returnEarly
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import org.w3c.dom.Element
import java.util.logging.Logger

private val settingsThemeResourcePatch = resourcePatch {
    execute {
        document("AndroidManifest.xml").use { doc ->
            val activities = doc.getElementsByTagName("activity")
            for (i in 0 until activities.length) {
                val activity = activities.item(i) as? Element ?: continue
                val activityName = activity.getAttribute("android:name")
                if (activityName == "com.google.android.apps.photos.settings.InternalActivity" ||
                    activityName == ".settings.InternalActivity"
                ) {
                    activity.setAttribute("android:theme", "@style/Theme.Photos")
                    break
                }
            }
        }
    }
}

@Suppress("unused")
val settingsPatch = bytecodePatch(
    name = "Morphe settings",
    description = "Adds the in-app Morphe Settings hub inside Google Photos Settings, " +
        "including diagnostics, session logs, and shared settings screens for other Morphe patches.",
    default = true,
) {
    compatibleWith(AppCompatibilities.GOOGLE_PHOTOS)
    dependsOn(
        sharedExtensionPatch,
        resourceMappingPatch,
        settingsThemeResourcePatch,
    )

    execute {
        SettingsActivityV2OnCreateFingerprint.method.addInstruction(
            0,
            "invoke-static {p0}, Lapp/morphe/extension/shared/patches/PhenotypeFlagManager;->injectSettingsCardBoth(Landroid/app/Activity;)V",
        )

        // Resolve resource IDs at patch time (eliminating hardcoded ->r:L and hex literals)
        val internalStrId = if (hasResourceId(ResourceType.STRING, "photos_settings_internal")) {
            resourceId(ResourceType.STRING, "photos_settings_internal")
        } else {
            null
        }
        val tuneIconId = when {
            hasResourceId(ResourceType.DRAWABLE, "quantum_gm_ic_tune_vd_theme_24") ->
                resourceId(ResourceType.DRAWABLE, "quantum_gm_ic_tune_vd_theme_24")
            hasResourceId(ResourceType.DRAWABLE, "gs_discover_tune_vd_theme_24") ->
                resourceId(ResourceType.DRAWABLE, "gs_discover_tune_vd_theme_24")
            else -> null
        }

        // Bind Settings resource IDs directly into PhenotypeFlagManager at patch time
        mutableClassDefBy("Lapp/morphe/extension/shared/patches/PhenotypeFlagManager;").apply {
            if (internalStrId != null) {
                methods.firstOrNull { it.name == "getBoundInternalStringResId" }?.returnEarly(internalStrId.toInt())
            }
            if (tuneIconId != null) {
                methods.firstOrNull { it.name == "getBoundTuneIconResId" }?.returnEarly(tuneIconId.toInt())
            }
            if (hasResourceId(ResourceType.ID, "action_bar_container")) {
                val actionBarId = resourceId(ResourceType.ID, "action_bar_container").toInt()
                methods.firstOrNull { it.name == "getBoundActionBarContainerId" }?.returnEarly(actionBarId)
            }
        }

        // 1 & 2. Dynamically locate the Internal Settings menu item field via photos_settings_internal in <clinit>
        val clinitFp = internalStrId?.let { settingsMenuBuilderClinitFingerprint(it) }
        val clinitMethod = clinitFp?.methodOrNull
        var internalItemFieldRef: String? = null
        if (clinitMethod != null) {
            val clinitInstructions = clinitMethod.implementation?.instructions?.toList()
            if (clinitInstructions != null) {
                val strIdx = clinitInstructions.indexOfFirst { ins ->
                    ins is NarrowLiteralInstruction && ins.narrowLiteral.toLong() == internalStrId
                }
                if (strIdx != -1) {
                    val sputIdx = ((strIdx + 1) until minOf(clinitInstructions.size, strIdx + 15)).firstOrNull { i ->
                        clinitInstructions[i].opcode == Opcode.SPUT_OBJECT &&
                            (clinitInstructions[i] as? ReferenceInstruction)?.reference is FieldReference
                    }
                    if (sputIdx != null) {
                        val fr = (clinitInstructions[sputIdx] as ReferenceInstruction).reference as FieldReference
                        internalItemFieldRef = "${fr.definingClass}->${fr.name}:${fr.type}"
                    }

                    // Replace the Internal item icon drawable right before photos_settings_internal with tune icon
                    if (tuneIconId != null) {
                        val drawableTypeMask = tuneIconId and 0xffff0000L
                        for (i in (strIdx - 1) downTo maxOf(0, strIdx - 15)) {
                            val ins = clinitInstructions[i]
                            if (ins is NarrowLiteralInstruction &&
                                ins is OneRegisterInstruction &&
                                (ins.narrowLiteral.toLong() and 0xffff0000L) == drawableTypeMask
                            ) {
                                clinitMethod.replaceInstruction(i, "const v${ins.registerA}, 0x${tuneIconId.toString(16)}")
                                break
                            }
                        }
                    }
                }
            }
        }

        // Unconditionally enable the Internal (Morphe) item in the Settings Compose list
        val menuBuilderMethod = clinitFp?.let { settingsMenuBuilderFingerprint(it).methodOrNull }
        if (menuBuilderMethod != null && internalItemFieldRef != null) {
            val instructions = menuBuilderMethod.implementation?.instructions?.toList()
            if (instructions != null) {
                val itemAddIdx = instructions.indexOfFirst {
                    it is ReferenceInstruction && it.reference.toString() == internalItemFieldRef
                }
                if (itemAddIdx > 0) {
                    for (i in (itemAddIdx - 1) downTo 0) {
                        val op = instructions[i].opcode
                        if (op == Opcode.IF_EQZ || op == Opcode.IF_NEZ) {
                            menuBuilderMethod.replaceInstruction(i, "nop")
                            Logger.getLogger("SettingsPatch").info(
                                "Bound Settings menu item ($internalItemFieldRef in ${menuBuilderMethod.definingClass}->${menuBuilderMethod.name})",
                            )
                            break
                        }
                    }
                }
            }
        }

        // 2. Intercept Compose stringResource to display "Morphe" for the 7th settings item
        val stringMethod = StringResourceResolverFingerprint.methodOrNull
        if (stringMethod != null) {
            stringMethod.addInstructions(
                0,
                """
                invoke-static {p0}, Lapp/morphe/extension/shared/patches/PhenotypeFlagManager;->resolveSettingsString(I)Ljava/lang/String;
                move-result-object v0
                if-eqz v0, :cond_morphe_str
                return-object v0
                :cond_morphe_str
                nop
                """.trimIndent(),
            )
        }

        // 3. Hook InternalActivity.onCreate to host MorpheSettingsScreen immediately after super.onCreate
        val internalMethod = InternalActivityOnCreateFingerprint.methodOrNull
        if (internalMethod != null) {
            internalMethod.addInstructions(
                1,
                """
                invoke-static {p0}, Lapp/morphe/extension/shared/patches/PhenotypeFlagManager;->hookInternalActivity(Landroid/app/Activity;)V
                return-void
                """.trimIndent(),
            )
        }

        // 4. Hook About activity
        if (PhotosAboutSettingsActivityV2OnCreateFingerprint.methodOrNull != null) {
            PhotosAboutSettingsActivityV2OnCreateFingerprint.method.addInstruction(
                0,
                "invoke-static {p0}, Lapp/morphe/extension/shared/patches/PhenotypeFlagManager;->hookAboutActivity(Landroid/app/Activity;)V",
            )
        }
    }
}
