package com.inc.eleventh.patches.universal

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.patch.stringOption
import app.morphe.patcher.util.returnEarly
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import org.w3c.dom.Element

private const val PAIRIP_APP = "com.pairip.application.Application"
private const val PAIRIP_LICENSE_CLIENT = "Lcom/pairip/licensecheck/LicenseClient;"
private const val PAIRIP_LICENSE_CLIENT_V3 = "Lcom/pairip/licensecheck3/LicenseClientV3;"
private const val PAIRIP_VM_RUNNER = "Lcom/pairip/VMRunner;"
private const val PAIRIP_STARTUP_LAUNCHER = "Lcom/pairip/StartupLauncher;"
private const val PAIRIP_SIGNATURE_CHECK = "Lcom/pairip/SignatureCheck;"
private const val PLAY_STORE_PKG = "com.android.vending"
private const val INSTALLER_METHOD = "getInstallerPackageName"

internal val pairipManifestFixPatch = resourcePatch(
    name = "PairIP Manifest Fix",
    description = "Mengembalikan android:name ke Application asli dan " +
        "menghapus komponen PairIP dari manifest.",
    default = false
) {
    execute {
        document("AndroidManifest.xml").use { doc ->
            val app = doc.getElementsByTagName("application").item(0) as? Element
                ?: throw PatchException("AndroidManifest.xml tidak punya <application>")

            val currentName = app.getAttribute("android:name")
            if (currentName == PAIRIP_APP || currentName.contains("pairip", ignoreCase = true)) {
                val realApp = findRealApplicationClass() ?: "android.app.Application"
                app.setAttribute("android:name", realApp)
                println("[PairipBypass] android:name → $realApp (dari $currentName)")
            } else {
                println("[PairipBypass] android:name sudah bukan PairIP: $currentName")
            }

            val tags = listOf("activity", "service", "receiver", "provider")
            for (tag in tags) {
                val nodes = doc.getElementsByTagName(tag)
                val toRemove = mutableListOf<Element>()
                for (i in 0 until nodes.length) {
                    val el = nodes.item(i) as? Element ?: continue
                    val name = el.getAttribute("android:name")
                    if (name.contains("pairip", ignoreCase = true)) {
                        toRemove.add(el)
                    }
                }
                toRemove.forEach { el ->
                    val name = el.getAttribute("android:name")
                    el.parentNode.removeChild(el)
                    println("[PairipBypass] hapus <$tag android:name=$name>")
                }
            }
        }
    }
}

private fun findRealApplicationClass(): String? {
    return null
}

@Suppress("unused")
val universalPairipBypassPatch = bytecodePatch(
    name = "Universal PairIP Bypass",
    description = "Menonaktifkan PairIP: license check, VMRunner, " +
        "SignatureCheck, StartupLauncher, dan memalsukan installer Play Store.",
    default = false
) {
    dependsOn(pairipManifestFixPatch)

    val spoofInstaller by stringOption(
        key = "pairipSpoofInstaller",
        default = PLAY_STORE_PKG,
        title = "Installer Package",
        description = "Package name yang dilaporkan sebagai installer. " +
            "Default: $PLAY_STORE_PKG (Google Play).",
        required = true
    )

    execute {
        val installerPkg = spoofInstaller ?: PLAY_STORE_PKG
        var hooks = 0

        // 1. LicenseClient (v1 & v3)
        listOf(PAIRIP_LICENSE_CLIENT, PAIRIP_LICENSE_CLIENT_V3).forEach { className ->
            runCatching {
                val clazz = mutableClassDefBy(className)
                val voidMethods = listOf(
                    "checkLicense", "initializeLicenseCheck",
                    "connectToLicensingService", "retryOrThrow",
                    "performLocalInstallerCheck"
                )
                val boolMethods = listOf("isIsolated", "performLocalInstallerCheck")

                clazz.methods.forEach { method ->
                    if (method.name in voidMethods && method.returnType == "V") {
                        method.returnEarly()
                        hooks++
                        println("[PairipBypass] $className->${method.name} → return-void")
                    } else if (method.name in boolMethods && method.returnType == "Z") {
                        method.returnEarly(true)
                        hooks++
                        println("[PairipBypass] $className->${method.name} → true")
                    }
                }
            }.onFailure {
                println("[PairipBypass] $className tidak ditemukan (mungkin versi lain)")
            }
        }

        // 2. VMRunner.invoke → return null (manual, returnEarlyNull tidak ada)
        runCatching {
            val clazz = mutableClassDefBy(PAIRIP_VM_RUNNER)
            clazz.methods.filter { it.name == "invoke" }.forEach { method ->
                val impl = method.implementation ?: return@forEach
                method.removeInstructions(0, impl.instructions.size)
                method.addInstructions(
                    0,
                    """
                    const/4 p0, 0x0
                    return-object p0
                    """.trimIndent()
                )
                hooks++
                println("[PairipBypass] VMRunner.invoke → null")
            }
        }.onFailure {
            println("[PairipBypass] VMRunner tidak ditemukan")
        }

        // 3. StartupLauncher.launch → return-void
        runCatching {
            val clazz = mutableClassDefBy(PAIRIP_STARTUP_LAUNCHER)
            clazz.methods.filter { it.name == "launch" && it.returnType == "V" }.forEach { method ->
                method.returnEarly()
                hooks++
                println("[PairipBypass] StartupLauncher.launch → return-void")
            }
        }.onFailure {
            println("[PairipBypass] StartupLauncher tidak ditemukan")
        }

        // 4. SignatureCheck.verifyIntegrity → return-void
        runCatching {
            val clazz = mutableClassDefBy(PAIRIP_SIGNATURE_CHECK)
            clazz.methods.filter {
                it.name == "verifyIntegrity" && it.returnType == "V"
            }.forEach { method ->
                method.returnEarly()
                hooks++
                println("[PairipBypass] SignatureCheck.verifyIntegrity → return-void")
            }
        }.onFailure {
            println("[PairipBypass] SignatureCheck tidak ditemukan")
        }

        // 5. Spoof installer package — WAJIB pakai MutableMethod
        runCatching {
            classDefForEach { classDef ->
                // Ambil mutable class dulu agar method bertipe MutableMethod
                val mutableClass = mutableClassDefBy(classDef.type)
                mutableClass.methods.forEach { method ->
                    val impl = method.implementation ?: return@forEach
                    val insns = impl.instructions.toList()
                    for (i in insns.indices) {
                        val insn = insns[i]
                        if (insn.opcode == Opcode.INVOKE_VIRTUAL) {
                            val ref = (insn as? ReferenceInstruction)
                                ?.reference as? MethodReference
                            if (ref?.name == INSTALLER_METHOD &&
                                ref.definingClass == "Landroid/content/pm/PackageManager;"
                            ) {
                                var j = i + 1
                                while (j < insns.size) {
                                    val next = insns[j]
                                    if (next.opcode == Opcode.MOVE_RESULT_OBJECT) {
                                        val reg = (next as OneRegisterInstruction).registerA
                                        method.replaceInstruction(
                                            j,
                                            "const-string v$reg, \"$installerPkg\""
                                        )
                                        hooks++
                                        println(
                                            "[PairipBypass] getInstallerPackageName di " +
                                                "${classDef.type}->${method.name} → \"$installerPkg\""
                                        )
                                        break
                                    }
                                    j++
                                }
                            }
                        }
                    }
                }
            }
        }.onFailure {
            println("[PairipBypass] Gagal spoof installer: ${it.message}")
        }

        println("[PairipBypass] Total hook: $hooks")
        if (hooks == 0) {
            println("[PairipBypass] PERINGATAN: tidak ada hook terpasang. " +
                "Mungkin APK ini tidak menggunakan PairIP atau versi tidak dikenal.")
        }
    }
}