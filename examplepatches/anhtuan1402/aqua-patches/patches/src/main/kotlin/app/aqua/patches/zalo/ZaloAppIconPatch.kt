package app.aqua.patches.zalo

import app.aqua.patches.shared.Constants.COMPATIBILITY_ZALO
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patcher.patch.stringOption
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import org.w3c.dom.Element
import java.io.ByteArrayOutputStream
import java.io.File
import java.util.zip.CRC32
import java.util.zip.DeflaterOutputStream

private const val PACKAGE_MANAGER = "Landroid/content/pm/PackageManager;"
private const val SET_COMPONENT_SIG = "(Landroid/content/ComponentName;II)V"

private fun Instruction.matchSetComponentEnabled(): MethodReference? {
    if (opcode != Opcode.INVOKE_VIRTUAL && opcode != Opcode.INVOKE_VIRTUAL_RANGE) return null
    val ref = (this as? ReferenceInstruction)?.reference as? MethodReference ?: return null
    if (ref.definingClass != PACKAGE_MANAGER || ref.name != "setComponentEnabledSetting") return null
    val actual = ref.parameterTypes.joinToString("", "(", ")") + ref.returnType
    return ref.takeIf { actual == SET_COMPONENT_SIG }
}

private fun formatGuardedCall(ins: Instruction): String {
    val staticSig = "$ZALO_APP_ICON->guardedSetComponentEnabledSetting($PACKAGE_MANAGER" +
        "Landroid/content/ComponentName;II)V"
    return if (ins is RegisterRangeInstruction) {
        val start = ins.startRegister
        val end = start + ins.registerCount - 1
        "invoke-static/range {v$start .. v$end}, $staticSig"
    } else {
        val fi = ins as FiveRegisterInstruction
        val regs = listOf(fi.registerC, fi.registerD, fi.registerE, fi.registerF, fi.registerG)
            .take(fi.registerCount)
            .joinToString(", ") { "v$it" }
        "invoke-static {$regs}, $staticSig"
    }
}

private object ZaloIcons {
    // The background fills any space outside the rounded artwork under the launcher's mask.
    val vectorPresets = mapOf(
        "ocean" to "#008CD9",
        "sunset" to "#FD664F",
        "midnight" to "#1F2460",
        "sakura" to "#FFAACF",
        "monochrome" to "#121214",
    )

    fun writeVectorIcon(key: String, background: String) {
        val name = "aqua_icon_$key"
        val ns = "http://schemas.android.com/apk/res/android"
        fun resource(dir: String) = resourceFile("res/$dir/$name.xml", copy = false).apply {
            parentFile?.mkdirs()
        }
        checkNotNull(javaClass.getResourceAsStream("/zalo/icons/$key.xml")) {
            "Missing Zalo launcher icon: $key"
        }.use { resource("drawable").writeBytes(it.readBytes()) }

        // Reuse the picker artwork on Android 7 and fit it into the 72dp viewport
        // of a 108dp adaptive icon layer on Android 8 and later.
        resource("mipmap").writeText(
            """<inset xmlns:android="$ns" android:drawable="@drawable/$name" android:inset="0dp" />"""
        )
        resource("mipmap-anydpi-v26").writeText(
            """
            <adaptive-icon xmlns:android="$ns">
                <background>
                    <shape><solid android:color="$background" /></shape>
                </background>
                <foreground>
                    <inset android:drawable="@drawable/$name" android:inset="16%" />
                </foreground>
            </adaptive-icon>
            """.trimIndent()
        )
    }

    /** Minimal pure-Kotlin PNG writer (Android-safe, no java.awt dependency). */
    fun solidRoundedIcon(size: Int, argbTop: Int, argbBottom: Int, glyphColor: Int, style: String): ByteArray {
        val raw = ByteArray(size * (1 + size * 4))
        val rTop = (argbTop ushr 16) and 0xFF
        val gTop = (argbTop ushr 8) and 0xFF
        val bTop = argbTop and 0xFF
        val rBot = (argbBottom ushr 16) and 0xFF
        val gBot = (argbBottom ushr 8) and 0xFF
        val bBot = argbBottom and 0xFF
        val gA = (glyphColor ushr 24) and 0xFF
        val gR = (glyphColor ushr 16) and 0xFF
        val gG = (glyphColor ushr 8) and 0xFF
        val gB = glyphColor and 0xFF

        val corner = size * 0.22f
        val innerMin = size * 0.28f
        val innerMax = size * 0.72f
        val stroke = size * 0.085f

        var p = 0
        for (y in 0 until size) {
            raw[p++] = 0 // filter type: None
            val t = y.toFloat() / (size - 1).coerceAtLeast(1)
            val bgR = (rTop + (rBot - rTop) * t).toInt().coerceIn(0, 255)
            val bgG = (gTop + (gBot - gTop) * t).toInt().coerceIn(0, 255)
            val bgB = (bTop + (bBot - bTop) * t).toInt().coerceIn(0, 255)
            for (x in 0 until size) {
                val dx = when {
                    x < corner -> corner - x
                    x > size - 1 - corner -> x - (size - 1 - corner)
                    else -> 0f
                }
                val dy = when {
                    y < corner -> corner - y
                    y > size - 1 - corner -> y - (size - 1 - corner)
                    else -> 0f
                }
                if (dx * dx + dy * dy > corner * corner) {
                    raw[p++] = 0; raw[p++] = 0; raw[p++] = 0; raw[p++] = 0
                    continue
                }

                // Draw crisp stylized "Z" glyph
                val inZTop = y >= innerMin && y <= innerMin + stroke && x >= innerMin && x <= innerMax
                val inZBot = y >= innerMax - stroke && y <= innerMax && x >= innerMin && x <= innerMax
                val diagX = innerMax - ((y - innerMin) / (innerMax - innerMin)) * (innerMax - innerMin)
                val inZDiag = y >= innerMin && y <= innerMax && kotlin.math.abs(x - diagX) <= stroke * 0.65f
                val isGlyph = inZTop || inZBot || inZDiag

                if (isGlyph) {
                    raw[p++] = gR.toByte()
                    raw[p++] = gG.toByte()
                    raw[p++] = gB.toByte()
                    raw[p++] = gA.toByte()
                } else if (style == "glitch" && (y / 8) % 5 == 0) {
                    raw[p++] = (bgR xor 0x24).toByte()
                    raw[p++] = bgG.toByte()
                    raw[p++] = (bgB xor 0x38).toByte()
                    raw[p++] = 0xFF.toByte()
                } else if (style == "pixel" && ((x / 12) + (y / 12)) % 2 == 0) {
                    raw[p++] = (bgR + 12).coerceAtMost(255).toByte()
                    raw[p++] = (bgG + 8).coerceAtMost(255).toByte()
                    raw[p++] = (bgB + 18).coerceAtMost(255).toByte()
                    raw[p++] = 0xFF.toByte()
                } else {
                    raw[p++] = bgR.toByte()
                    raw[p++] = bgG.toByte()
                    raw[p++] = bgB.toByte()
                    raw[p++] = 0xFF.toByte()
                }
            }
        }
        return encodePng(size, size, raw)
    }

    fun monoNotifIcon(size: Int): ByteArray {
        val raw = ByteArray(size * (1 + size * 4))
        val min = size * 0.2f
        val max = size * 0.8f
        val stroke = size * 0.13f
        var p = 0
        for (y in 0 until size) {
            raw[p++] = 0
            for (x in 0 until size) {
                val inTop = y >= min && y <= min + stroke && x >= min && x <= max
                val inBot = y >= max - stroke && y <= max && x >= min && x <= max
                val diagX = max - ((y - min) / (max - min)) * (max - min)
                val inDiag = y >= min && y <= max && kotlin.math.abs(x - diagX) <= stroke * 0.7f
                if (inTop || inBot || inDiag) {
                    raw[p++] = 0xFF.toByte()
                    raw[p++] = 0xFF.toByte()
                    raw[p++] = 0xFF.toByte()
                    raw[p++] = 0xFF.toByte()
                } else {
                    raw[p++] = 0; raw[p++] = 0; raw[p++] = 0; raw[p++] = 0
                }
            }
        }
        return encodePng(size, size, raw)
    }

    private fun encodePng(width: Int, height: Int, rawRgba: ByteArray): ByteArray {
        val out = ByteArrayOutputStream()
        out.write(byteArrayOf(137.toByte(), 80, 78, 71, 13, 10, 26, 10))
        val ihdr = ByteArrayOutputStream().apply {
            writeInt(width); writeInt(height)
            write(8) // bit depth
            write(6) // color type RGBA
            write(0); write(0); write(0)
        }.toByteArray()
        writeChunk(out, "IHDR", ihdr)
        val compressed = ByteArrayOutputStream().apply {
            DeflaterOutputStream(this).use { it.write(rawRgba) }
        }.toByteArray()
        writeChunk(out, "IDAT", compressed)
        writeChunk(out, "IEND", ByteArray(0))
        return out.toByteArray()
    }

    private fun writeChunk(out: ByteArrayOutputStream, type: String, data: ByteArray) {
        out.writeInt(data.size)
        val typeBytes = type.toByteArray(Charsets.US_ASCII)
        out.write(typeBytes)
        out.write(data)
        val crc = CRC32()
        crc.update(typeBytes)
        crc.update(data)
        out.writeInt(crc.value.toInt())
    }

    private fun ByteArrayOutputStream.writeInt(v: Int) {
        write((v ushr 24) and 0xFF)
        write((v ushr 16) and 0xFF)
        write((v ushr 8) and 0xFF)
        write(v and 0xFF)
    }
}

private val zaloAppIconResourcesPatch = patch {
    val customForeground = stringOption(
        key = "customForeground",
        title = "Biểu tượng tùy chỉnh · Lớp trước",
        description = "Đường dẫn ảnh PNG lớp trước 432 × 432. Đặt hình chính trong vùng giữa 288 × 288.",
    )
    val customNotification = stringOption(
        key = "customNotification",
        title = "Biểu tượng tùy chỉnh · Thông báo",
        description = "Đường dẫn ảnh PNG thanh trạng thái 96 × 96, hình trắng trên nền trong suốt.",
    )

    execute {
        val drawableDir = resourceFile("res/drawable-xxhdpi", copy = false).apply { mkdirs() }
        val pngPresets = listOf(
            Triple("nature", 0xFF43A047.toInt(), 0xFF1B5E20.toInt()),
            Triple("glitch", 0xFFFF1744.toInt(), 0xFF304FFE.toInt()),
            Triple("pixel", 0xFF7C4DFF.toInt(), 0xFF311B92.toInt()),
        )
        for ((key, top, bot) in pngPresets) {
            File(drawableDir, "aqua_icon_$key.png").writeBytes(
                ZaloIcons.solidRoundedIcon(192, top, bot, 0xFFFFFFFF.toInt(), key),
            )
        }
        for ((key, background) in ZaloIcons.vectorPresets) {
            ZaloIcons.writeVectorIcon(key, background)
        }

        val iconKeys = pngPresets.map { it.first } + ZaloIcons.vectorPresets.keys
        val notificationIcon = ZaloIcons.monoNotifIcon(96)
        for (key in iconKeys) {
            File(drawableDir, "aqua_notif_icon_$key.png").writeBytes(notificationIcon)
        }

        val customFgPath = customForeground.value?.trim().orEmpty()
        val hasCustom = customFgPath.isNotEmpty() && File(customFgPath).isFile
        if (hasCustom) {
            File(drawableDir, "aqua_icon_custom.png").writeBytes(File(customFgPath).readBytes())
            val customNotifPath = customNotification.value?.trim().orEmpty()
            val notifBytes = if (customNotifPath.isNotEmpty() && File(customNotifPath).isFile) {
                File(customNotifPath).readBytes()
            } else {
                notificationIcon
            }
            File(drawableDir, "aqua_notif_icon_custom.png").writeBytes(notifBytes)
        }

        document("AndroidManifest.xml").use { doc ->
            val app = doc.getElementsByTagName("application").item(0) as? Element ?: return@use
            val ns = "http://schemas.android.com/apk/res/android"
            val aliasKeys = if (hasCustom) iconKeys + "custom" else iconKeys

            val existingNames = mutableSetOf<String>()
            val existing = app.getElementsByTagName("activity-alias")
            for (i in 0 until existing.length) {
                val el = existing.item(i) as? Element ?: continue
                existingNames += el.getAttributeNS(ns, "name")
            }

            for (key in aliasKeys) {
                val aliasName = "com.zing.zalo.ui.Splash" + key.replaceFirstChar { it.uppercaseChar() }
                if (aliasName in existingNames) continue
                val type = if (key in ZaloIcons.vectorPresets) "mipmap" else "drawable"
                val iconRef = "@$type/aqua_icon_$key"
                val alias = doc.createElement("activity-alias")
                alias.setAttributeNS(ns, "android:name", aliasName)
                alias.setAttributeNS(ns, "android:targetActivity", "com.zing.zalo.ui.ZaloLauncherActivity")
                alias.setAttributeNS(ns, "android:enabled", "false")
                alias.setAttributeNS(ns, "android:exported", "true")
                alias.setAttributeNS(ns, "android:icon", iconRef)
                alias.setAttributeNS(ns, "android:roundIcon", iconRef)
                alias.setAttributeNS(ns, "android:label", "Zalo")

                val filter = doc.createElement("intent-filter")
                val action = doc.createElement("action")
                action.setAttributeNS(ns, "android:name", "android.intent.action.MAIN")
                val category = doc.createElement("category")
                category.setAttributeNS(ns, "android:name", "android.intent.category.LAUNCHER")
                filter.appendChild(action)
                filter.appendChild(category)
                alias.appendChild(filter)
                app.appendChild(alias)
            }
        }
    }
}

@Suppress("unused")
val zaloAppIconPatch = patch(
    name = "Đổi biểu tượng Zalo",
    description = "Chọn biểu tượng gốc, Thiên nhiên, Glitch, Pixel, Đại dương, Hoàng hôn, Đêm khuya, Hoa anh đào, Đơn sắc hoặc ảnh cá nhân. Đồng bộ biểu tượng màn hình mở và thông báo theo lựa chọn.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_ZALO)

    dependsOn(nativeSignaturePatch, zaloAppIconResourcesPatch)
    extendWith("extensions/extension.mpe")

    execute {
        // Guard Zalo's PackageManager.setComponentEnabledSetting calls so our selected icon stays active.
        val targets = mutableListOf<String>()
        classDefForEach { classDef ->
            if (classDef.type.startsWith("Lapp/aqua/")) return@classDefForEach
            if (classDef.methods.any { m ->
                    m.implementation?.instructions?.any { it.matchSetComponentEnabled() != null } == true
                }
            ) {
                targets += classDef.type
            }
        }
        for (type in targets) {
            val mutable = mutableClassDefBy(type)
            for (method in mutable.methods) {
                val insns = method.implementation?.instructions?.toList() ?: continue
                val sites = insns.withIndex().mapNotNull { (idx, ins) ->
                    ins.matchSetComponentEnabled()?.let { idx to ins }
                }
                for ((idx, ins) in sites.asReversed()) {
                    method.replaceInstruction(idx, formatGuardedCall(ins))
                }
            }
        }

        attachAquaSettings("attachAppIcon")
    }
}
