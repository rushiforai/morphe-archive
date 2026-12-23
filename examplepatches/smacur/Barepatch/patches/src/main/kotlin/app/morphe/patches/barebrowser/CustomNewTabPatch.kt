package app.morphe.patches.barebrowser

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

private val createNewTabParams = listOf(
    "Lorg/chromium/content_public/browser/LoadUrlParams;",
    "Ljava/lang/String;",
    "I",
    "Lorg/chromium/chrome/browser/tab/Tab;",
    "I",
    "Landroid/content/Intent;",
    "Z",
)

internal object CreateNewTabFingerprint : Fingerprint(
    returnType = "Lorg/chromium/chrome/browser/tab/Tab;",
    parameters = createNewTabParams,
)

internal object HomepageSettingsOnCreateFingerprint : Fingerprint(
    definingClass = "Lorg/chromium/chrome/browser/homepage/settings/HomepageSettings;",
    strings = listOf("homepage_switch", "Settings.Homepage.Opened"),
)

internal object LoadUrlParamsResolveFingerprint : Fingerprint(
    definingClass = "Lorg/chromium/content_public/browser/LoadUrlParams;",
    strings = listOf("url"),
)

@Suppress("unused")
val customNewTabPatch = bytecodePatch(
    name = "Custom New Tab URL from Homepage",
    description = "Redirects new tabs to the custom homepage URL configured in Bare Browser settings.",
    default = false,
) {
    execute {
        val settingsClass = HomepageSettingsOnCreateFingerprint.classDef
        val onCreateMethod = HomepageSettingsOnCreateFingerprint.method
        val settingsFieldTypes = settingsClass.fields.map { it.type }.toSet()

        // 1. Wykryj singleton HomepageManager (np. ag7.d()) z HomepageSettings.onCreatePreferences
        var getInstanceRef: MethodReference? = null
        for (insn in onCreateMethod.instructions) {
            if (insn.opcode == Opcode.INVOKE_STATIC) {
                val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference ?: continue
                if (ref.parameterTypes.isEmpty() &&
                    ref.returnType == ref.definingClass &&
                    ref.returnType in settingsFieldTypes
                ) {
                    getInstanceRef = ref
                    break
                }
            }
        }
        val resolvedGetInstance = getInstanceRef
            ?: error("CustomNewTab: nie znaleziono getInstance() w HomepageSettings")
        val homepageType = resolvedGetInstance.definingClass

        // 2. Wykryj metodę sprawdzającą włączenie strony głównej (np. F0.j()) w onCreatePreferences
        var isEnabledRef: MethodReference? = null
        for (insn in onCreateMethod.instructions) {
            if (insn.opcode == Opcode.INVOKE_VIRTUAL) {
                val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference ?: continue
                if (ref.definingClass == homepageType &&
                    ref.parameterTypes.isEmpty() &&
                    ref.returnType == "Z"
                ) {
                    isEnabledRef = ref
                    break
                }
            }
        }
        val resolvedIsEnabled = isEnabledRef
            ?: error("CustomNewTab: nie znaleziono isEnabled() w $homepageType")

        // 3. Wykryj metodę zwracającą GURL (np. F0.f()) i pole String w GURL z metody ()Lorg/chromium/url/GURL; w HomepageSettings
        val gurlHelperMethod = settingsClass.methods.firstOrNull { method ->
            method.parameterTypes.isEmpty() && method.returnType == "Lorg/chromium/url/GURL;"
        } ?: error("CustomNewTab: nie znaleziono metody ()GURL w HomepageSettings")

        var getHomepageGurlRef: MethodReference? = null
        var gurlSpecFieldName = "a"
        val gurlInsns = gurlHelperMethod.implementation?.instructions ?: emptyList()
        for (insn in gurlInsns) {
            if (insn.opcode == Opcode.INVOKE_VIRTUAL && getHomepageGurlRef == null) {
                val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference ?: continue
                if (ref.definingClass == homepageType &&
                    ref.parameterTypes.isEmpty() &&
                    ref.returnType == "Lorg/chromium/url/GURL;"
                ) {
                    getHomepageGurlRef = ref
                }
            } else if (insn.opcode == Opcode.IGET_OBJECT) {
                val ref = (insn as? ReferenceInstruction)?.reference as? FieldReference ?: continue
                if (ref.definingClass == "Lorg/chromium/url/GURL;" && ref.type == "Ljava/lang/String;") {
                    gurlSpecFieldName = ref.name
                }
            }
        }
        val resolvedGetGurl = getHomepageGurlRef
            ?: error("CustomNewTab: nie znaleziono getHomepageGurl() w $homepageType")

        val tabCreatorClass = CreateNewTabFingerprint.classDef
        val tabCreatorType = tabCreatorClass.type

        val loadUrlParamsClass = runCatching { LoadUrlParamsResolveFingerprint.classDef }.getOrNull()
        val urlFieldName = loadUrlParamsClass?.fields
            ?.firstOrNull { it.type == "Ljava/lang/String;" && (it.accessFlags and AccessFlags.STATIC.value) == 0 }
            ?.name
            ?: "a"

        val overrideHelper = ImmutableMethod(
            tabCreatorType,
            "overrideNewTabUrl",
            listOf(
                ImmutableMethodParameter(
                    "Lorg/chromium/content_public/browser/LoadUrlParams;",
                    null,
                    "params",
                ),
            ),
            "V",
            AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
            null,
            null,
            ImmutableMethodImplementation(4, emptyList(), null, null),
        ).toMutable()

        overrideHelper.addInstructions(
            0,
            """
                if-eqz p0, :end
                iget-object v0, p0, Lorg/chromium/content_public/browser/LoadUrlParams;->$urlFieldName:Ljava/lang/String;
                if-eqz v0, :end
                const-string v1, "chrome-native://newtab"
                invoke-virtual { v0, v1 }, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z
                move-result v1
                if-nez v1, :do_override
                const-string v1, "chrome://newtab"
                invoke-virtual { v0, v1 }, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z
                move-result v1
                if-eqz v1, :end
                :do_override
                invoke-static {}, $homepageType->${resolvedGetInstance.name}()$homepageType
                move-result-object v0
                if-eqz v0, :end
                invoke-virtual { v0 }, $homepageType->${resolvedIsEnabled.name}()Z
                move-result v1
                if-eqz v1, :end
                invoke-virtual { v0 }, $homepageType->${resolvedGetGurl.name}()Lorg/chromium/url/GURL;
                move-result-object v0
                if-eqz v0, :end
                iget-object v0, v0, Lorg/chromium/url/GURL;->$gurlSpecFieldName:Ljava/lang/String;
                if-eqz v0, :end
                invoke-virtual { v0 }, Ljava/lang/String;->isEmpty()Z
                move-result v1
                if-nez v1, :end
                iput-object v0, p0, Lorg/chromium/content_public/browser/LoadUrlParams;->$urlFieldName:Ljava/lang/String;
                :end
                return-void
            """.trimIndent(),
        )

        tabCreatorClass.methods.add(overrideHelper)

        val createTabMethod = CreateNewTabFingerprint.method
        createTabMethod.addInstructions(
            0,
            """
                invoke-static/range { p1 .. p1 }, $tabCreatorType->overrideNewTabUrl(Lorg/chromium/content_public/browser/LoadUrlParams;)V
            """.trimIndent(),
        )
    }
}
