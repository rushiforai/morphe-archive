// patches/src/main/kotlin/app/zaxor/patches/messenger/setup/SpoofInstallSourcePatch.kt
// Kotlin / Morphe Patcher 2.7 / Register-safe installer package & source spoofing (0 LX/* pins, API 26 clean)

package app.zaxor.patches.messenger.setup

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.stringOption
import app.zaxor.patches.messenger.settings.messengerSettingsMenuPatch
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_SETUP
import app.zaxor.patches.messenger.shared.MessengerConstants.COMPATIBILITY_MESSENGER
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_FILE
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_PREFIX
import app.zaxor.patches.messenger.shared.MessengerConstants.SYSTEM_CALLS_CLASS
import app.zaxor.patches.messenger.shared.MessengerFeatureId
import app.zaxor.patches.messenger.shared.ensureMessengerLifecycleHooked
import app.zaxor.patches.messenger.shared.invokeRegisters
import app.zaxor.patches.messenger.shared.markMessengerFeatureApplied
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private val STRING_INSTALLER_GETTERS = setOf(
    "Landroid/content/pm/PackageManager;->getInstallerPackageName(Ljava/lang/String;)Ljava/lang/String;",
    "Landroid/content/pm/InstallSourceInfo;->getInitiatingPackageName()Ljava/lang/String;",
    "Landroid/content/pm/InstallSourceInfo;->getInstallingPackageName()Ljava/lang/String;",
    "Landroid/content/pm/InstallSourceInfo;->getOriginatingPackageName()Ljava/lang/String;",
    "Landroid/content/pm/InstallSourceInfo;->getUpdateOwnerPackageName()Ljava/lang/String;",
    "Landroid/content/pm/PackageInstaller\$SessionInfo;->getInstallerPackageName()Ljava/lang/String;",
    "Landroid/content/pm/PackageInstaller\$SessionInfo;->getInstallInitiatingPackageName()Ljava/lang/String;",
    "Landroid/content/pm/PackageInstaller\$SessionInfo;->getInstallOriginatingPackageName()Ljava/lang/String;",
)

private const val PKG_SOURCE_GETTER = "Landroid/content/pm/InstallSourceInfo;->getPackageSource()I"

@Suppress("unused")
val spoofInstallSourcePatch = bytecodePatch(
    name = "Spoof install source",
    description = "Reports Google Play Store (com.android.vending) as Messenger's installer package across PackageManager, InstallSourceInfo, and PackageInstaller checks. [Opt-in]",
    default = false,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_SETUP)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    val installerOption = stringOption(
        key = "installerPackageName",
        default = "com.android.vending",
        title = "Installer package name",
        description = "Store package name reported as install source (default com.android.vending).",
        required = true,
    ) { !it.isNullOrBlank() }

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.SPOOF_INSTALL_SOURCE)
        val pkg = installerOption.value?.trim() ?: "com.android.vending"
        val onCreate = ensureMessengerLifecycleHooked()
        onCreate.addInstructions(
            0,
            """
                const-string/jumbo v0, "$pkg"
                invoke-static {v0}, $SYSTEM_CALLS_CLASS->setSpoofedInstallerPackage(Ljava/lang/String;)V
            """.trimIndent(),
        )

        val candidateClasses = LinkedHashSet<String>()
        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            val hits = cls.methods.any { m ->
                m.implementation?.instructions?.any { ins ->
                    val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference
                    val sig = ref?.toString()
                    sig != null && (sig in STRING_INSTALLER_GETTERS || sig == PKG_SOURCE_GETTER)
                } == true
            }
            if (hits) candidateClasses.add(cls.type)
        }

        var patched = 0
        for (clsType in candidateClasses) {
            val mutCls = mutableClassDefBy(clsType)
            for (m in mutCls.methods) {
                val code = m.implementation?.instructions?.toList() ?: continue
                for (i in (code.size - 2) downTo 0) {
                    val ref = (code[i] as? ReferenceInstruction)?.reference as? MethodReference ?: continue
                    val sig = ref.toString()
                    val next = code[i + 1]
                    if (sig == "Landroid/content/pm/PackageManager;->getInstallerPackageName(Ljava/lang/String;)Ljava/lang/String;" &&
                        next.opcode == Opcode.MOVE_RESULT_OBJECT
                    ) {
                        val reg = (next as OneRegisterInstruction).registerA
                        val pkgReg = code[i].invokeRegisters().getOrNull(1)
                        if (pkgReg != null && pkgReg != reg && pkgReg < 16 && reg < 16) {
                            m.addInstructions(
                                i + 2,
                                """
                                    invoke-static {v$pkgReg, v$reg}, $SYSTEM_CALLS_CLASS->getSpoofedInstallerForPackage(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;
                                    move-result-object v$reg
                                """.trimIndent(),
                            )
                            patched++
                        }
                    } else if (sig in STRING_INSTALLER_GETTERS && next.opcode == Opcode.MOVE_RESULT_OBJECT) {
                        val reg = (next as OneRegisterInstruction).registerA
                        m.addInstructions(
                            i + 2,
                            """
                                invoke-static {}, $SYSTEM_CALLS_CLASS->getSpoofedInstaller()Ljava/lang/String;
                                move-result-object v$reg
                            """.trimIndent(),
                        )
                        patched++
                    } else if (sig == PKG_SOURCE_GETTER && next.opcode == Opcode.MOVE_RESULT) {
                        val reg = (next as OneRegisterInstruction).registerA
                        m.addInstructions(
                            i + 2,
                            """
                                invoke-static {}, $SYSTEM_CALLS_CLASS->getSpoofedPackageSource()I
                                move-result v$reg
                            """.trimIndent(),
                        )
                        patched++
                    }
                }
            }
        }
        if (patched == 0) {
            throw PatchException("Messenger spoofInstallSource: Found 0 installer source reads to spoof")
        }
    }
}
