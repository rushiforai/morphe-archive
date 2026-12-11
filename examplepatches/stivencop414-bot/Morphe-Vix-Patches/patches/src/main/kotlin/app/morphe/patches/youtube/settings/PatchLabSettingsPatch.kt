package app.morphe.patches.youtube.settings

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.util.addInstructions
import app.morphe.util.addInstructionsWithLabels
import app.morphe.util.getReference
import app.morphe.util.indexOfFirstInstructionOrThrow
import app.morphe.util.indexOfFirstStringInstructionOrThrow
import app.morphe.util.requireLocalRegisters
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import org.w3c.dom.Element

private const val SETTINGS_ACTIVITY_DESCRIPTOR =
    "Lcom/google/android/apps/youtube/app/settings/SettingsActivity;"
private const val MAIN_ACTIVITY_DESCRIPTOR =
    "Lcom/google/android/apps/youtube/app/watchwhile/MainActivity;"
private const val PREFERENCE_DESCRIPTOR = "Landroidx/preference/Preference;"
private const val SETTINGS_CAIRO_XML_PATH = "res/xml/settings_fragment_cairo.xml"
private const val SETTINGS_LEGACY_XML_PATH = "res/xml/settings_fragment.xml"
private const val ANDROID_NS = "http://schemas.android.com/apk/res/android"
private const val APP_NS = "http://schemas.android.com/apk/res-auto"

internal object MainActivityOnCreateBootstrapFingerprint : Fingerprint(
    definingClass = MAIN_ACTIVITY_DESCRIPTOR,
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
)

internal object MainActivityOnResumeBootstrapFingerprint : Fingerprint(
    definingClass = MAIN_ACTIVITY_DESCRIPTOR,
    name = "onResume",
    returnType = "V",
    parameters = emptyList(),
)

/**
 * Registers an installed PatchLab feature key on MainActivity.onCreate using a zero-register
 * private static helper so MainActivity's local register frame is never clobbered.
 */
internal fun registerInstalledPatchKey(patchKey: String) {
    val cls = MainActivityOnCreateBootstrapFingerprint.classDef
    val helperName = "patchlab_reg_$patchKey"
    if (cls.methods.none { it.name == helperName }) {
        cls.methods.add(
            ImmutableMethod(
                cls.type,
                helperName,
                emptyList(),
                "V",
                AccessFlags.PRIVATE.value or AccessFlags.STATIC.value,
                null,
                null,
                MutableMethodImplementation(1),
            ).toMutable().apply {
                addInstructions(
                    0,
                    """
                        const-string v0, "$patchKey"
                        invoke-static { v0 }, $PATCHLAB_PREFS_DESCRIPTOR->registerPatch(Ljava/lang/String;)V
                        return-void
                    """.trimIndent(),
                )
            },
        )
        MainActivityOnCreateBootstrapFingerprint.method.addInstructions(
            0,
            "invoke-static {}, ${cls.type}->$helperName()V",
        )
    }
}

internal object SettingsActivityOnCreateFingerprint : Fingerprint(
    definingClass = SETTINGS_ACTIVITY_DESCRIPTOR,
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
)

internal object SettingsPreferenceKeyFingerprint : Fingerprint(
    definingClass = SETTINGS_ACTIVITY_DESCRIPTOR,
    returnType = "Z",
    parameters = listOf(PREFERENCE_DESCRIPTOR),
    strings = listOf("accessibility_hide_player_controls_setting_key"),
)

internal object SettingsPreferenceTreeClickFingerprint : Fingerprint(
    returnType = "Z",
    parameters = listOf(PREFERENCE_DESCRIPTOR),
    custom = { method, classDef ->

        classDef.methods.any { m ->
            m.implementation?.instructions?.any { insn ->
                insn.opcode == Opcode.CONST_STRING &&
                    (insn as? ReferenceInstruction)?.getReference<StringReference>()?.string ==
                        "android.settings.CAPTIONING_SETTINGS"
            } == true
        } &&
            method.implementation?.instructions?.any { insn ->
                insn.opcode == Opcode.INSTANCE_OF &&
                    (insn as? ReferenceInstruction)?.getReference<TypeReference>()?.type ==
                        SETTINGS_ACTIVITY_DESCRIPTOR
            } == true
    },
)

@Suppress("unused")
val patchLabSettingsPatch = patch(
    name = "PatchLab settings",
    description = "Adds an in-app PatchLab settings menu inside YouTube Settings to toggle SponsorBlock, Shorts hiding, ad blocking, downloads, RYD, audio, and player/privacy enhancements.",
    default = true,
) {
    category("Misc")
    compatibleWith(*AppCompatibilities.youtube())
    extendWith(::patchLabSettingsDex)

    execute {
        // 1. Initialize PatchLabBootstrap in MainActivity (onCreate/onResume) & SettingsActivity.
        MainActivityOnCreateBootstrapFingerprint.method.apply {
            val superIdx = indexOfFirstInstructionOrThrow {
                (opcode == Opcode.INVOKE_SUPER || opcode == Opcode.INVOKE_SUPER_RANGE) &&
                    getReference<MethodReference>()?.name == "onCreate"
            }
            addInstructions(
                superIdx + 1,
                "invoke-static/range { p0 .. p0 }, $PATCHLAB_BOOTSTRAP_DESCRIPTOR->onMainActivityCreate(Landroid/app/Activity;)V",
            )
        }
        MainActivityOnResumeBootstrapFingerprint.method.apply {
            addInstructions(
                0,
                "invoke-static/range { p0 .. p0 }, $PATCHLAB_BOOTSTRAP_DESCRIPTOR->onMainActivityResume(Landroid/app/Activity;)V",
            )
        }
        SettingsActivityOnCreateFingerprint.method.apply {
            val superIdx = indexOfFirstInstructionOrThrow {
                (opcode == Opcode.INVOKE_SUPER || opcode == Opcode.INVOKE_SUPER_RANGE) &&
                    getReference<MethodReference>()?.name == "onCreate"
            }
            addInstructions(
                superIdx + 1,
                "invoke-static/range { p0 .. p0 }, $PATCHLAB_BOOTSTRAP_DESCRIPTOR->onSettingsActivityCreate(Landroid/app/Activity;)V",
            )
        }

        // 2. Resolve the obfuscated Preference.key String field and intercept clicks on `patchlab_settings`.
        val prefKeyField = SettingsPreferenceKeyFingerprint.method.let { m ->
            val strIdx = m.indexOfFirstStringInstructionOrThrow("accessibility_hide_player_controls_setting_key")
            m.instructions.drop(strIdx + 1).firstNotNullOfOrNull { insn ->
                if (insn.opcode == Opcode.IGET_OBJECT) {
                    insn.getReference<FieldReference>()?.takeIf {
                        it.definingClass == PREFERENCE_DESCRIPTOR && it.type == "Ljava/lang/String;"
                    }
                } else {
                    null
                }
            } ?: throw PatchException("Could not resolve Preference key field on $PREFERENCE_DESCRIPTOR")
        }

        val treeClickMethod = SettingsPreferenceTreeClickFingerprint.method
        val activityGetter = treeClickMethod.instructions.let { insns ->
            val instOfIdx = insns.indexOfFirst {
                it.opcode == Opcode.INSTANCE_OF &&
                    it.getReference<TypeReference>()?.type == SETTINGS_ACTIVITY_DESCRIPTOR
            }
            (instOfIdx - 1 downTo 0).firstNotNullOfOrNull { idx ->
                if (insns[idx].opcode == Opcode.INVOKE_VIRTUAL) {
                    insns[idx].getReference<MethodReference>()?.takeIf { it.parameterTypes.isEmpty() }
                } else {
                    null
                }
            } ?: throw PatchException("Could not resolve FragmentActivity getter in ${treeClickMethod.name}")
        }

        treeClickMethod.requireLocalRegisters(2)
        treeClickMethod.addInstructionsWithLabels(
            0,
            """
                if-eqz p1, :patchlab_continue
                iget-object v0, p1, $PREFERENCE_DESCRIPTOR->${prefKeyField.name}:Ljava/lang/String;
                const-string v1, "patchlab_settings"
                invoke-virtual { v1, v0 }, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
                move-result v0
                if-eqz v0, :patchlab_continue
                invoke-virtual { p0 }, ${activityGetter.definingClass}->${activityGetter.name}()${activityGetter.returnType}
                move-result-object v0
                if-eqz v0, :patchlab_continue
                invoke-static/range { v0 .. v0 }, $PATCHLAB_MENU_DESCRIPTOR->show(Landroid/content/Context;)V
                const/4 v0, 0x1
                return v0
                :patchlab_continue
                nop
            """.trimIndent(),
        )

        // 3. Insert the PatchLab entry at the top of YouTube's Settings PreferenceScreen.
        // Note: In YouTube 21.49+ Cairo settings (`poh`), `poh.bg(removalList, pref)` populates
        // the list of preferences to REMOVE via `poh.bj(removalList)`. Because `"patchlab_settings"`
        // does not match any removal rule in `poh.bg`, it stays visible at the top and receives
        // native icon tinting automatically (never add it to `poh.bg`'s removal list!).
        fun injectSettingsEntry(xmlPath: String, useCairoCategory: Boolean, required: Boolean) {
            try {
                document(xmlPath).use { xml ->
                    val root = xml.documentElement
                    val pref = xml.createElement("Preference")
                    pref.setAttributeNS(ANDROID_NS, "android:icon", "@drawable/yt_outline_gear_vd_theme_24")
                    pref.setAttributeNS(ANDROID_NS, "android:persistent", "false")
                    pref.setAttributeNS(ANDROID_NS, "android:layout", "@layout/preference_with_icon")
                    pref.setAttributeNS(ANDROID_NS, "android:title", "Opciones de PatchLab")
                    pref.setAttributeNS(ANDROID_NS, "android:summary", "Descargas, Rendimiento, Reproductor, Audio, RYD, Smart Feed y más")
                    pref.setAttributeNS(ANDROID_NS, "android:key", "patchlab_settings")
                    pref.setAttributeNS(APP_NS, "app:iconSpaceReserved", "true")

                    val nodeToInsert: Element = if (useCairoCategory) {
                        xml.createElement("com.google.android.apps.youtube.app.settings.SettingsSectionHeaderCategory").apply {
                            setAttributeNS(ANDROID_NS, "android:persistent", "false")
                            setAttributeNS(ANDROID_NS, "android:layout", "@layout/preference_group_title")
                            setAttributeNS(ANDROID_NS, "android:title", "PatchLab")
                            setAttributeNS(ANDROID_NS, "android:key", "patchlab_category")
                            setAttributeNS(APP_NS, "app:iconSpaceReserved", "false")
                            appendChild(pref)
                        }
                    } else {
                        pref
                    }

                    val firstElem = (0 until root.childNodes.length)
                        .map { root.childNodes.item(it) }
                        .firstOrNull { it is Element }
                    if (firstElem != null) {
                        root.insertBefore(nodeToInsert, firstElem)
                    } else {
                        root.appendChild(nodeToInsert)
                    }
                }
            } catch (e: Exception) {
                if (required) throw e
            }
        }

        injectSettingsEntry(SETTINGS_CAIRO_XML_PATH, useCairoCategory = true, required = true)
        injectSettingsEntry(SETTINGS_LEGACY_XML_PATH, useCairoCategory = false, required = false)
    }
}
