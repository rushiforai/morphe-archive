package me.toidicakhia.patches.gnav.misc

import app.morphe.patcher.patch.*

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import me.toidicakhia.patches.gnav.GNAV_MAIN_ACTIVITY_DESCRIPTOR
import me.toidicakhia.patches.gnav.integrity.gnavBypassIntegrityPatch
import me.toidicakhia.patches.gnav.referencesString
import me.toidicakhia.patches.shared.Constants.GNAV_COMPATIBILITY
import me.toidicakhia.patches.shared.option.choiceOption
import org.w3c.dom.Document
import org.w3c.dom.Element

internal const val STOCK_GOOGLE_MAPS_PACKAGE_NAME = "com.google.android.apps.maps"
internal const val DEGOOGLED_MICROG_MAPS_PACKAGE_NAME = "org.ungoogled.android.apps.maps.microg"
internal const val DEGOOGLED_MAPS_PACKAGE_NAME = "org.ungoogled.android.apps.maps"

/**
 * Session state passed from the bytecode patch to its manifest dependency,
 * mirroring the TDTU notification fix: Morphe may hop dispatcher threads
 * between execute and finalize, so the flag is synchronized + volatile.
 */
private object DeGoogledMapsSession {
    private val lock = Any()

    @Volatile
    private var _targetPackageName: String? = null

    fun configure(targetPackageName: String) = synchronized(lock) {
        _targetPackageName = targetPackageName
    }

    fun consumeTargetPackageName(): String? = synchronized(lock) { _targetPackageName }

    fun reset() = synchronized(lock) {
        _targetPackageName = null
    }
}

internal fun applyDeGoogledMapsManifest(doc: Document, targetPackageName: String) {
    val root = doc.documentElement ?: throw PatchException("AndroidManifest.xml has no root <manifest> element.")
    val queries = doc.getElementsByTagName("queries").item(0) as? Element
        ?: doc.createElement("queries").also { root.appendChild(it) }
    val children = queries.childNodes
    for (i in 0 until children.length) {
        val child = children.item(i) as? Element ?: continue
        if (child.tagName == "package" && child.getAttribute("android:name") == targetPackageName) {
            return
        }
    }
    val pkg = doc.createElement("package")
    pkg.setAttribute("android:name", targetPackageName)
    queries.appendChild(pkg)
}

internal val gnavDeGoogledMapsManifestPatch = patch {
    compatibleWith(GNAV_COMPATIBILITY)

    execute {
        DeGoogledMapsSession.reset()
    }

    finalize {
        try {
            val targetPackageName = DeGoogledMapsSession.consumeTargetPackageName() ?: return@finalize
            document("AndroidManifest.xml").use { manifest ->
                applyDeGoogledMapsManifest(manifest, targetPackageName)
            }
        } finally {
            DeGoogledMapsSession.reset()
        }
    }
}

/**
 * Rewrites every const-string loading the stock Google Maps package name in
 * [method] to [replacement] and returns how many sites were rewritten.
 *
 * G Navigation uses that one literal for the Google Maps install check, the
 * navigation deep-link intent package, the Maps launch intent, the
 * notification-listener package filter, the notification parser and the
 * Maps drawable lookups (verified on 3.0, where eight literals cover all of
 * those paths and registers are reused between them). Rewriting the literal
 * everywhere therefore redirects the whole Google Maps integration at the
 * de-Googled clone instead of only silencing the "not installed" gate.
 */
internal fun rewriteStockMapsPackageLiterals(method: MutableMethod, replacement: String): Int {
    val instructions = method.implementation?.instructions?.toList() ?: return 0
    var rewritten = 0
    for (index in instructions.size - 1 downTo 0) {
        val instruction = instructions[index]
        if (instruction.opcode != Opcode.CONST_STRING && instruction.opcode != Opcode.CONST_STRING_JUMBO) {
            continue
        }
        val literal = ((instruction as? ReferenceInstruction)?.reference as? StringReference)?.string
        if (literal != STOCK_GOOGLE_MAPS_PACKAGE_NAME) continue
        val register = (instruction as? OneRegisterInstruction)?.registerA ?: continue
        method.replaceInstruction(index, "const-string v$register, \"$replacement\"")
        rewritten++
    }
    return rewritten
}

@Suppress("unused")
val gnavDeGoogledMapsSupportPatch = patch(
    name = "De-Googled Maps support",
    description = "Points G Navigation at the de-Googled Google Maps clone instead of stock Google Maps: " +
        "install detection, the navigation deep link and launch intent, notification reading and Maps icon " +
        "lookups all target the selected clone package, and the clone is added to the manifest queries " +
        "so package visibility checks can see it. Requires that clone to be installed (stock Google Maps " +
        "may be disabled or absent). Leave off to keep using stock Google Maps.",
    default = false,
) {
    compatibleWith(GNAV_COMPATIBILITY)

    dependsOn(gnavBypassIntegrityPatch, gnavDeGoogledMapsManifestPatch)

    val mapsPackageName by choiceOption(
        key = "mapsPackageName",
        default = DEGOOGLED_MICROG_MAPS_PACKAGE_NAME,
        values = mapOf(
            "microG Maps ($DEGOOGLED_MICROG_MAPS_PACKAGE_NAME)" to DEGOOGLED_MICROG_MAPS_PACKAGE_NAME,
            "Ungoogled Maps ($DEGOOGLED_MAPS_PACKAGE_NAME)" to DEGOOGLED_MAPS_PACKAGE_NAME,
        ),
        title = "Maps package",
        description = "The de-Googled Maps clone package G Navigation should use in place of stock Google Maps.",
    )

    execute {
        val targetPackageName = mapsPackageName
        if (targetPackageName == STOCK_GOOGLE_MAPS_PACKAGE_NAME) {
            throw PatchException("De-Googled Maps support target must not be the stock Google Maps package.")
        }

        val targetTypes = ArrayList<String>()
        classDefForEach { classDef ->
            if (classDef.methods.any { it.referencesString(STOCK_GOOGLE_MAPS_PACKAGE_NAME) }) {
                targetTypes.add(classDef.type)
            }
        }

        var rewrittenSites = 0
        var mainActivitySites = 0
        for (type in targetTypes) {
            val mutableClass = mutableClassDefBy(type)
            for (method in mutableClass.methods) {
                val rewritten = rewriteStockMapsPackageLiterals(method, targetPackageName)
                rewrittenSites += rewritten
                if (type == GNAV_MAIN_ACTIVITY_DESCRIPTOR) {
                    mainActivitySites += rewritten
                }
            }
        }

        // 3.0 carries eight stock-package literals across eight classes. Require a
        // MainActivity site plus a healthy total so a shape change fails loudly
        // instead of half-redirecting the install gate but not the launch or
        // notification paths.
        if (mainActivitySites < 1) {
            throw PatchException(
                "De-Googled Maps support: no stock Google Maps package literal found in " +
                    "$GNAV_MAIN_ACTIVITY_DESCRIPTOR.",
            )
        }
        if (rewrittenSites < 5) {
            throw PatchException(
                "De-Googled Maps support: expected at least 5 stock Google Maps package literals, " +
                    "found $rewrittenSites.",
            )
        }

        DeGoogledMapsSession.configure(targetPackageName)
    }
}