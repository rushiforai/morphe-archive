/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
// patches/src/main/kotlin/app/zaxor/patches/gmail/shared/GmailDexUtils.kt
// Kotlin / Morphe Patcher 2.7 / DEX structural discovery, label-safe injection & MicroG-RE routing helpers for Gmail X0R
// Portions derived from https://github.com/bearinmindcat/morphe-patches (org.ungoogled.patches.gmail.GmailDex & shared, GPL-3.0).
// Modified by https://github.com/k4z3x0r/kazexor-patches

package app.zaxor.patches.gmail.shared

import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.BytecodePatch
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchBuilder
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.classDefByStrings
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.mutableClassDefByOrNull
import app.morphe.patcher.patch.stringOption
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patcher.util.smali.toInstructions
import app.zaxor.patches.gmail.shared.GmailConstants.HOOKS_CLASS
import app.zaxor.patches.gmail.shared.GmailConstants.RUNTIME_CLASS
import app.zaxor.patches.gmail.shared.GmailConstants.SETTINGS_CLASS
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import java.util.Locale
import kotlin.math.cos
import kotlin.math.sin

internal fun Instruction.gmailStringOrNull(): String? =
    if (opcode == Opcode.CONST_STRING || opcode == Opcode.CONST_STRING_JUMBO) {
        ((this as ReferenceInstruction).reference as StringReference).string
    } else {
        null
    }

internal fun MethodReference.gmailSignature(): String =
    parameterTypes.joinToString("", "(", ")") + returnType

internal class GmailFound(val classDef: ClassDef, val method: Method) {
    val type: String get() = classDef.type
}

internal fun isOwnGmailExtension(type: String): Boolean =
    type.startsWith("Lapp/zaxor/")

internal fun gmailMethodsUsing(wanted: Set<String>): Map<String, List<GmailFound>> {
    val found = HashMap<String, MutableList<GmailFound>>()
    for (string in wanted) {
        for (classDef in classDefByStrings(string, StringComparisonType.EQUALS)) {
            if (isOwnGmailExtension(classDef.type)) continue
            for (method in classDef.methods) {
                if (method.implementation?.instructions?.any { it.gmailStringOrNull() == string } == true) {
                    found.getOrPut(string) { mutableListOf() } += GmailFound(classDef, method)
                }
            }
        }
    }
    return found
}

internal fun gmailClassesLogging(string: String): List<ClassDef> =
    classDefByStrings(string, StringComparisonType.EQUALS).filter { c ->
        !isOwnGmailExtension(c.type) &&
            c.methods.firstOrNull { it.name == "<clinit>" }
                ?.implementation?.instructions?.any { it.gmailStringOrNull() == string } == true
    }

internal fun gmailClassLogging(string: String): ClassDef {
    val all = gmailClassesLogging(string)
    return all.singleOrNull() ?: throw PatchException("Gmail: expected one class logging as $string, found ${all.size}")
}

internal fun Map<String, List<GmailFound>>.gmailSingle(string: String, what: String): GmailFound {
    val all = this[string].orEmpty()
    return all.singleOrNull() ?: throw PatchException("Gmail $what: expected one method using \"$string\", found ${all.size}")
}

internal fun gmailMutable(found: GmailFound): MutableMethod =
    mutableClassDefBy(found.type).methods.single {
        it.name == found.method.name &&
            it.parameterTypes == found.method.parameterTypes &&
            it.returnType == found.method.returnType
    }

internal fun MutableMethod.gmailParamRegisterCount(): Int {
    var count = if (AccessFlags.STATIC.isSet(accessFlags)) 0 else 1
    for (p in parameterTypes) {
        val d = p.toString()
        count += if (d == "J" || d == "D") 2 else 1
    }
    return count
}

internal fun MutableMethod.gmailLocalRegisterCount(): Int {
    val impl = implementation ?: return 0
    return (impl.registerCount - gmailParamRegisterCount()).coerceAtLeast(0)
}

/**
 * Inserts straight-line [smali] so it executes on every path reaching [index], preserving branch labels
 * bound to the original instruction at [index].
 */
internal fun MutableMethod.addGmailInstructionsAtLabel(index: Int, smali: String) {
    val displaced = implementation!!.instructions[index]
    when (displaced.opcode) {
        Opcode.MOVE_RESULT, Opcode.MOVE_RESULT_WIDE, Opcode.MOVE_RESULT_OBJECT, Opcode.MOVE_EXCEPTION ->
            throw PatchException("Gmail: cannot insert in front of ${displaced.opcode}")
        else -> Unit
    }
    if (smali.lines().any { it.trim().startsWith(":") || Regex(",\\s*:\\w+\\s*$").containsMatchIn(it) }) {
        throw PatchException("Gmail: addGmailInstructionsAtLabel takes straight-line code only")
    }
    val compiled = smali.toInstructions(this)
    if (compiled.isEmpty()) throw PatchException("Gmail: nothing to insert")
    replaceInstruction(index, compiled.first())
    addInstructions(index + 1, compiled.drop(1) + displaced)
}

internal fun markGmailFeatureApplied(feature: GmailFeatureId) {
    val runtimeCls = mutableClassDefByOrNull(RUNTIME_CLASS) ?: return
    val target = runtimeCls.methods.firstOrNull {
        it.name == "onApplicationCreate" && it.parameterTypes.size == 1 && it.implementation != null
    } ?: return
    if (target.gmailLocalRegisterCount() < 1) return
    val escaped = feature.id.replace("\\", "\\\\").replace("\"", "\\\"")
    target.addInstructions(
        0,
        """
            const-string v0, "$escaped"
            invoke-static { v0 }, $SETTINGS_CLASS->markApplied(Ljava/lang/String;)V
        """.trimIndent(),
    )
}

internal fun hookGmailEarlyReturnVoid(method: MutableMethod, predicateMethod: String): Boolean {
    val impl = method.implementation ?: return false
    if (impl.instructions.isEmpty() || method.gmailLocalRegisterCount() < 1) return false
    val orig = method.getInstruction(0)
    method.addInstructionsWithLabels(
        0,
        """
            invoke-static {}, $HOOKS_CLASS->$predicateMethod()Z
            move-result v0
            if-eqz v0, :zaxor_gmail_continue
            return-void
        """.trimIndent(),
        ExternalLabel("zaxor_gmail_continue", orig),
    )
    return true
}

internal fun hookGmailEarlyReturnBool(method: MutableMethod, predicateMethod: String, returnValue: Boolean): Boolean {
    val impl = method.implementation ?: return false
    if (impl.instructions.isEmpty() || method.gmailLocalRegisterCount() < 1) return false
    val orig = method.getInstruction(0)
    val lit = if (returnValue) "0x1" else "0x0"
    method.addInstructionsWithLabels(
        0,
        """
            invoke-static {}, $HOOKS_CLASS->$predicateMethod()Z
            move-result v0
            if-eqz v0, :zaxor_gmail_continue
            const/4 v0, $lit
            return v0
        """.trimIndent(),
        ExternalLabel("zaxor_gmail_continue", orig),
    )
    return true
}

internal fun hookGmailEarlyReturnNull(method: MutableMethod, predicateMethod: String): Boolean {
    val impl = method.implementation ?: return false
    if (impl.instructions.isEmpty() || method.gmailLocalRegisterCount() < 1) return false
    val orig = method.getInstruction(0)
    method.addInstructionsWithLabels(
        0,
        """
            invoke-static {}, $HOOKS_CLASS->$predicateMethod()Z
            move-result v0
            if-eqz v0, :zaxor_gmail_continue
            const/4 v0, 0x0
            return-object v0
        """.trimIndent(),
        ExternalLabel("zaxor_gmail_continue", orig),
    )
    return true
}

/** MicroG-RE Play services package, permission, authority, and push routing tables (GPL-3.0). */
internal object GmailMicrogRe {
    const val PACKAGE = "app.revanced.android.gms"
    const val VENDOR = "app.revanced"
    const val C2DM = "$VENDOR.android.c2dm"
    const val KEEP_ICON_AND_NAME_KEY = "keepIconAndName"
    const val MICROG_PACKAGE_NAME_KEY = "packageName"
    private val PACKAGE_NAME_REGEX = Regex("^[a-zA-Z][a-zA-Z0-9_]*(\\.[a-zA-Z][a-zA-Z0-9_]*)+$")

    val PERMISSION_ROUTES = mapOf(
        "com.google.android.c2dm.permission.RECEIVE" to "$C2DM.permission.RECEIVE",
        "com.google.android.c2dm.permission.SEND" to "$C2DM.permission.SEND",
        "com.google.android.providers.gsf.permission.READ_GSERVICES" to "$VENDOR.android.providers.gsf.permission.READ_GSERVICES",
        "com.google.android.gms.permission.CAR_SPEED" to "$PACKAGE.permission.CAR_SPEED",
    )

    val PUSH_ACTION_ROUTES = mapOf(
        "com.google.android.c2dm.intent.REGISTER" to "$C2DM.intent.REGISTER",
        "com.google.android.c2dm.intent.REGISTRATION" to "$C2DM.intent.REGISTRATION",
        "com.google.android.c2dm.intent.UNREGISTER" to "$C2DM.intent.UNREGISTER",
        "com.google.android.c2dm.intent.RECEIVE" to "$C2DM.intent.RECEIVE",
        "com.google.android.gcm.intent.SEND" to "$VENDOR.android.gcm.intent.SEND",
        "com.google.iid.TOKEN_REQUEST" to "$VENDOR.iid.TOKEN_REQUEST",
    )

    val STRING_ROUTES = PERMISSION_ROUTES + mapOf(
        "com.google" to VENDOR,
        "subscribedfeeds" to "$VENDOR.subscribedfeeds",
        "com.google.android.gms" to PACKAGE,
        "com.google.android.gms.auth.accounts" to "$PACKAGE.auth.accounts",
        "com.google.android.gms.chimera" to "$PACKAGE.chimera",
        "com.google.android.gms.fonts" to "$PACKAGE.fonts",
        "com.google.android.gms.phenotype" to "$PACKAGE.phenotype",
    )

    val URI_ROUTES = listOf(
        "content://com.google.android.gms.phenotype" to "content://$PACKAGE.phenotype",
        "content://com.google.android.gsf.gservices" to "content://$VENDOR.android.gsf.gservices",
        "content://com.google.settings" to "content://$VENDOR.settings",
        "content://subscribedfeeds" to "content://$VENDOR.subscribedfeeds",
    )

    fun route(value: String): String? {
        STRING_ROUTES[value]?.let { return it }
        for ((from, to) in URI_ROUTES) if (value.startsWith(from)) return to + value.substring(from.length)
        return null
    }

    fun badgeVectorXml(): String {
        val cx = 68.5
        val cy = 68.5
        val disc = 13.5
        val outer = disc * 0.86
        val width = outer * 30 / 70
        val r = outer - width / 2
        fun f(v: Double) = String.format(Locale.ROOT, "%.2f", v)
        fun at(degrees: Int): String {
            val a = Math.toRadians(degrees.toDouble())
            return "${f(cx + r * cos(a))},${f(cy + r * sin(a))}"
        }
        val arcs = listOf(
            Triple(45, 120, "#E91E63"),
            Triple(120, 195, "#FF9800"),
            Triple(195, 240, "#CDDC39"),
            Triple(240, 315, "#009688"),
        )
        return buildString {
            append("<?xml version=\"1.0\" encoding=\"utf-8\"?>\n")
            append("<vector xmlns:android=\"http://schemas.android.com/apk/res/android\"\n")
            append("    android:width=\"108dp\" android:height=\"108dp\"\n")
            append("    android:viewportWidth=\"108\" android:viewportHeight=\"108\">\n")
            append("    <path android:fillColor=\"#FFFFFF\"\n")
            append("        android:pathData=\"M${f(cx - disc)},${f(cy)} a${f(disc)},${f(disc)} 0 1,0 ${f(2 * disc)},0 a${f(disc)},${f(disc)} 0 1,0 ${f(-2 * disc)},0z\" />\n")
            for ((from, to, colour) in arcs) {
                append("    <path android:strokeColor=\"$colour\" android:strokeLineCap=\"butt\" android:strokeWidth=\"${f(width)}\"\n")
                append("        android:pathData=\"M${at(from)} A${f(r)},${f(r)} 0 0,1 ${at(to)}\" />\n")
            }
            append("</vector>\n")
        }
    }

    fun PatchBuilder<*>.addKeepIconAndNameOption(app: String) = booleanOption(
        key = KEEP_ICON_AND_NAME_KEY,
        default = false,
        title = "Keep $app's icon and name",
        description = "No microG badge on the icon and no \"microG\" in the name. Still a separate app.",
    )

    fun keepsIconAndName(patch: BytecodePatch): Boolean =
        patch.options[KEEP_ICON_AND_NAME_KEY]?.value == true

    fun PatchBuilder<*>.addMicrogPackageNameOption(app: String, default: String, stock: String) = stringOption(
        key = MICROG_PACKAGE_NAME_KEY,
        default = default,
        title = "Package name",
        description = "The package microG $app installs under. $stock only on phones without built-in $app.",
        required = true,
    ) { it != null && it.matches(PACKAGE_NAME_REGEX) }

    fun resolvePackageName(patch: BytecodePatch, default: String, stock: String, stockAllowed: Boolean = true): String {
        val chosen = (patch.options[MICROG_PACKAGE_NAME_KEY]?.value as? String)?.trim().takeUnless { it.isNullOrEmpty() } ?: default
        if (!chosen.matches(PACKAGE_NAME_REGEX)) throw PatchException("\"$chosen\" is not a valid package name")
        if (chosen == stock && !stockAllowed) throw PatchException("the package name must differ from $stock")
        return chosen
    }
}
