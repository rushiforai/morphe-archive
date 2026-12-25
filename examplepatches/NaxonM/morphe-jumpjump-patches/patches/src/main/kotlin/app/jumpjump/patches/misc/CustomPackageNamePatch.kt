package app.jumpjump.patches.misc

import app.jumpjump.patches.shared.Constants.COMPATIBILITY_JUMPJUMP_365
import app.jumpjump.patches.shared.Constants.PACKAGE_NAME
import app.jumpjump.patches.shared.encodeAdrp
import app.jumpjump.patches.shared.hexToBytes
import app.jumpjump.patches.shared.patchBytesChecked
import app.jumpjump.patches.shared.stringRefValue
import app.jumpjump.patches.shared.writeUInt32LE
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patcher.patch.stringOption
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import org.w3c.dom.Element

private const val DEFAULT_MOD_PACKAGE = "app.jumpjumpvpn.mod"
private const val DEFAULT_MOD_APP_NAME = "JumpJumpVPN"
private val PACKAGE_REGEX = Regex("^[a-z][a-z0-9_]*(\\.[a-z0-9_]+)+$")

private const val GET_PKG_FN_VA = 0x312BE10L
private const val GET_PKG_FN_FO = 0x3127E10
private const val GET_PKG_PAD_VA = 0xAA7C90L
private const val GET_PKG_PAD_FO = 0xAA7C90
private const val GET_PKG_ORIG_PROLOGUE_16 = "900b40f9ff6330ebe9020054fe0f1ef8"

@Suppress("unused")
val customPackageNamePatch = patch(
    name = "Custom package name",
    description = "Renames the app package (default: app.jumpjumpvpn.mod) so it installs side-by-side with the original app while keeping the original launcher label (JumpJumpVPN) unless customized, updates provider authorities and internal intent strings, and returns the original package name in libgojni.so for backend compatibility.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_JUMPJUMP_365)

    val packageNameOption = stringOption(
        key = "packageName",
        default = DEFAULT_MOD_PACKAGE,
        title = "Package name",
        description = "Android application ID used for side-by-side installation.",
        required = true,
    ) { value ->
        value != null && PACKAGE_REGEX.matches(value)
    }

    val appNameOption = stringOption(
        key = "appName",
        default = DEFAULT_MOD_APP_NAME,
        title = "App name",
        description = "Launcher label shown under the app icon.",
        required = true,
    ) { value ->
        !value.isNullOrBlank()
    }

    execute {
        val newPkg = packageNameOption.value?.trim() ?: DEFAULT_MOD_PACKAGE
        val newAppName = appNameOption.value?.trim() ?: DEFAULT_MOD_APP_NAME
        require(PACKAGE_REGEX.matches(newPkg)) { "Invalid package name: $newPkg" }
        require(newAppName.isNotEmpty()) { "App name must not be blank" }

        // 1. Update AndroidManifest.xml package, labels, authorities, and custom permissions.
        document("AndroidManifest.xml").use { doc ->
            val root = doc.documentElement
            if (newPkg != PACKAGE_NAME) {
                root.setAttribute("package", newPkg)
            }

            fun updateElement(el: Element) {
                when (el.tagName) {
                    "permission", "uses-permission" -> {
                        if (newPkg != PACKAGE_NAME) {
                            val name = el.getAttribute("android:name")
                            if (name.startsWith("$PACKAGE_NAME.")) {
                                el.setAttribute("android:name", newPkg + name.removePrefix(PACKAGE_NAME))
                            }
                        }
                    }

                    "application" -> {
                        if (newAppName != DEFAULT_MOD_APP_NAME) {
                            el.setAttribute("android:label", newAppName)
                        }
                    }

                    "service" -> {
                        if (newAppName != DEFAULT_MOD_APP_NAME &&
                            el.getAttribute("android:name") == "$PACKAGE_NAME.vpn.service.V2RayVpnService"
                        ) {
                            el.setAttribute("android:label", newAppName)
                        }
                    }

                    "provider" -> {
                        if (newPkg != PACKAGE_NAME) {
                            val authorities = el.getAttribute("android:authorities")
                            if (authorities.isNotEmpty() && authorities.contains(PACKAGE_NAME)) {
                                el.setAttribute("android:authorities", authorities.replace(PACKAGE_NAME, newPkg))
                            }
                        }
                    }
                }

                val children = el.childNodes
                for (i in 0 until children.length) {
                    val child = children.item(i)
                    if (child is Element) {
                        updateElement(child)
                    }
                }
            }

            updateElement(root)
        }

        if (newPkg == PACKAGE_NAME) {
            return@execute
        }

        // 2. Rewrite hardcoded package/authority/action string literals inside app classes (keep class names intact).
        val appClassTypes = mutableListOf<String>()
        classDefForEach { classDef ->
            if (classDef.type.startsWith("Lapp/jumpjumpvpn/jumpjumpvpn/")) {
                appClassTypes.add(classDef.type)
            }
        }

        val contentPrefix = "content://$PACKAGE_NAME."
        var replacedStrings = 0
        for (type in appClassTypes) {
            val mut = mutableClassDefBy(type)
            for (method in mut.methods) {
                val impl = method.implementation ?: continue
                val insns = impl.instructions.toList()
                for (i in insns.indices) {
                    val insn = insns[i]
                    if (insn.opcode != Opcode.CONST_STRING && insn.opcode != Opcode.CONST_STRING_JUMBO) {
                        continue
                    }
                    val str = insn.stringRefValue() ?: continue
                    val updated = when {
                        str == PACKAGE_NAME -> newPkg
                        str.startsWith("$PACKAGE_NAME.") -> newPkg + str.removePrefix(PACKAGE_NAME)
                        str.startsWith(contentPrefix) -> "content://$newPkg." + str.removePrefix(contentPrefix)
                        else -> null
                    } ?: continue

                    val reg = (insn as OneRegisterInstruction).registerA
                    val opName = if (insn.opcode == Opcode.CONST_STRING_JUMBO) "const-string/jumbo" else "const-string"
                    method.replaceInstruction(i, "$opName v$reg, \"$updated\"")
                    replacedStrings++
                }
            }
        }
        check(replacedStrings >= 8) {
            "Expected at least 8 package string updates in app classes, updated $replacedStrings"
        }

        // 3. Patch x_sdk/utils.getPackageName in libgojni.so so X-Nl-Device keeps reporting the original package name.
        val soFile = resourceFile("lib/arm64-v8a/libgojni.so")
        val so = soFile.readBytes()

        val origPkgBytes = PACKAGE_NAME.toByteArray(Charsets.US_ASCII)
        patchBytesChecked(
            so,
            GET_PKG_PAD_FO,
            ByteArray(origPkgBytes.size),
            origPkgBytes,
            "libgojni.so getPackageName NUL slot",
        )

        val adrpOff = (GET_PKG_PAD_VA and 0xFFFL).toInt()
        val stub = ByteArray(16)
        writeUInt32LE(stub, 0, encodeAdrp(0, GET_PKG_FN_VA, GET_PKG_PAD_VA))
        writeUInt32LE(stub, 4, 0x91000000.toInt() or ((adrpOff and 0xFFF) shl 10))
        writeUInt32LE(stub, 8, 0x52800000.toInt() or ((origPkgBytes.size and 0xFFFF) shl 5) or 1)
        writeUInt32LE(stub, 12, 0xD65F03C0.toInt())

        patchBytesChecked(
            so,
            GET_PKG_FN_FO,
            hexToBytes(GET_PKG_ORIG_PROLOGUE_16),
            stub,
            "libgojni.so x_sdk/utils.getPackageName",
        )

        soFile.writeBytes(so)
    }
}
