package me.toidicakhia.patches.netmonster

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.*
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import me.toidicakhia.patches.shared.Constants.NETMONSTER_COMPATIBILITY
import me.toidicakhia.patches.shared.option.choiceOption
import org.w3c.dom.Document
import org.w3c.dom.Element

internal const val STOCK_GOOGLE_MAPS_PACKAGE_NAME = "com.google.android.apps.maps"
internal const val DEGOOGLED_MICROG_MAPS_PACKAGE_NAME = "org.ungoogled.android.apps.maps.microg"
internal const val DEGOOGLED_MAPS_PACKAGE_NAME = "org.ungoogled.android.apps.maps"

private val MAPS_INTENT_PREFIXES = listOf("google.navigation:q=", "geo:0,0?q=")

/**
 * Session state passed from the bytecode patch to its manifest dependency,
 * mirroring the G Navigation and TDTU notification manifest patches: Morphe
 * may hop dispatcher threads between execute and finalize, so the flag is
 * synchronized + volatile.
 */
private object NetMonsterDeGoogledMapsSession {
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

internal fun applyNetMonsterDeGoogledMapsManifest(doc: Document, targetPackageName: String) {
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

internal val netMonsterDeGoogledMapsManifestPatch = patch {
    compatibleWith(NETMONSTER_COMPATIBILITY)

    execute {
        NetMonsterDeGoogledMapsSession.reset()
    }

    finalize {
        try {
            val targetPackageName = NetMonsterDeGoogledMapsSession.consumeTargetPackageName() ?: return@finalize
            document("AndroidManifest.xml").use { manifest ->
                applyNetMonsterDeGoogledMapsManifest(manifest, targetPackageName)
            }
        } finally {
            NetMonsterDeGoogledMapsSession.reset()
        }
    }
}

private fun Method.hasExactStringLiteral(value: String): Boolean =
    implementation?.instructions?.any { instruction ->
        val opcode = instruction.opcode
        (opcode == Opcode.CONST_STRING || opcode == Opcode.CONST_STRING_JUMBO) &&
            (((instruction as? ReferenceInstruction)?.reference as? StringReference)?.string == value)
    } == true

/**
 * Sets an explicit package on every Intent returned by a map-intent factory
 * method in [method] and returns how many return sites were rewritten.
 *
 * NetMonster 5.5.0 builds both the Google Maps navigation deep link
 * (`google.navigation:q=lat,lng`) and the generic maps link (`geo:0,0?q=...`)
 * in two static methods of `Luadl` (`oqaaz` and `uysk`, three locals each).
 * They return an implicit ACTION_VIEW Intent, so the user gets a chooser or
 * stock Google Maps. Pinning the package redirects those links (and the
 * `szhibt` install probe, which queries the same Intent) to the selected
 * de-Googled Maps clone. v2 is dead at each return-object in those methods, so
 * it holds the package literal.
 */
internal fun rewriteMapsIntentPackage(method: MutableMethod, targetPackageName: String): Int {
    val implementation = method.implementation ?: return 0
    if (method.returnType != "Landroid/content/Intent;") return 0
    val parameterWords =
        (if (AccessFlags.STATIC.isSet(method.accessFlags)) 0 else 1) +
            method.parameterTypes.sumOf { type ->
                if (type.toString() == "J" || type.toString() == "D") 2 else 1
            }
    val localRegisterCount = implementation.registerCount - parameterWords
    val scratchRegister = 2
    if (localRegisterCount <= scratchRegister) {
        throw PatchException(
            "Maps intent factory ${method.definingClass}->${method.name} needs >= " +
                "${scratchRegister + 1} local registers (found $localRegisterCount).",
        )
    }

    val instructions = implementation.instructions.toList()
    val returnIndices = instructions.indices.filter { instructions[it].opcode == Opcode.RETURN_OBJECT }
    var rewritten = 0
    for (index in returnIndices.asReversed()) {
        val register = (instructions[index] as? OneRegisterInstruction)?.registerA
            ?: throw PatchException(
                "Maps intent factory ${method.definingClass}->${method.name} has a return-object without a register.",
            )
        if (register == scratchRegister) {
            throw PatchException(
                "Maps intent factory ${method.definingClass}->${method.name} returns the scratch register v$scratchRegister.",
            )
        }
        method.addInstructions(
            index,
            """
            const-string v$scratchRegister, "$targetPackageName"
            invoke-virtual {v$register, v$scratchRegister}, Landroid/content/Intent;->setPackage(Ljava/lang/String;)Landroid/content/Intent;
            move-result-object v$register
            """.trimIndent(),
        )
        rewritten++
    }
    return rewritten
}

@Suppress("unused")
val netMonsterDeGoogledMapsPatch = patch(
    name = "De-Googled Maps support",
    description = "Points NetMonster at the de-Googled Google Maps clone instead of stock Google Maps: " +
        "the navigation deep link and map-link intents target the selected clone package, and the clone is added " +
        "to the manifest queries so package visibility checks can see it. Requires that clone to be installed " +
        "(stock Google Maps may be disabled or absent). Leave off to keep using stock Google Maps.",
    default = false,
) {
    compatibleWith(NETMONSTER_COMPATIBILITY)

    dependsOn(netMonsterBypassPairIpPatch, netMonsterDeGoogledMapsManifestPatch)

    val mapsPackageName by choiceOption(
        key = "mapsPackageName",
        default = DEGOOGLED_MICROG_MAPS_PACKAGE_NAME,
        values = mapOf(
            "microG Maps ($DEGOOGLED_MICROG_MAPS_PACKAGE_NAME)" to DEGOOGLED_MICROG_MAPS_PACKAGE_NAME,
            "Ungoogled Maps ($DEGOOGLED_MAPS_PACKAGE_NAME)" to DEGOOGLED_MAPS_PACKAGE_NAME,
        ),
        title = "Maps package",
        description = "The de-Googled Maps clone package NetMonster should use in place of stock Google Maps.",
    )

    execute {
        val targetPackageName = mapsPackageName
        if (targetPackageName == STOCK_GOOGLE_MAPS_PACKAGE_NAME) {
            throw PatchException("De-Googled Maps support target must not be the stock Google Maps package.")
        }

        val targetTypes = ArrayList<String>()
        classDefForEach { classDef ->
            if (classDef.methods.any { method ->
                    method.returnType == "Landroid/content/Intent;" &&
                        MAPS_INTENT_PREFIXES.any { method.hasExactStringLiteral(it) }
                }
            ) {
                targetTypes.add(classDef.type)
            }
        }

        var intentMethods = 0
        var rewrittenSites = 0
        for (type in targetTypes) {
            val mutableClass = mutableClassDefBy(type)
            for (method in mutableClass.methods) {
                if (method.returnType != "Landroid/content/Intent;" ||
                    MAPS_INTENT_PREFIXES.none { method.hasExactStringLiteral(it) }
                ) {
                    continue
                }
                val rewritten = rewriteMapsIntentPackage(method, targetPackageName)
                if (rewritten > 0) {
                    intentMethods++
                    rewrittenSites += rewritten
                }
            }
        }

        // 5.5.0 carries two maps intent factories (oqaaz for
        // google.navigation: and uysk for geo:). Require both so a shape
        // change fails loudly instead of redirecting only navigation.
        if (intentMethods < 2 || rewrittenSites < 2) {
            throw PatchException(
                "De-Googled Maps support: expected 2 Google Maps intent factories, " +
                    "found $intentMethods methods / $rewrittenSites return sites.",
            )
        }

        NetMonsterDeGoogledMapsSession.configure(targetPackageName)
    }
}
