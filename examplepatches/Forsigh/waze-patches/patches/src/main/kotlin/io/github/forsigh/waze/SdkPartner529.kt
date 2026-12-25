package io.github.forsigh.waze

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

/**
 * Partner registration for Waze 5.29 and later.
 *
 * 5.28 exposed `com.waze.sdk.SdkConfiguration` with `PackageNames` / `AppNames` / `Scopes` arrays
 * plus an `appConfigs` map; both audio rows appended to those. 5.29 replaced that class with the
 * obfuscated `com.waze.sdk.aw`, which builds its partner map from a list of `com.waze.sdk.at`
 * descriptors:
 *
 *     aw.h : List<at>            // inputs, assembled once by aw.p()
 *     aw.d : Map<String, av>     // what the rest of the app reads, keyed by package
 *
 * `aw.p()` wraps that input list in `DesugarCollections.unmodifiableList`, so appending to it at
 * runtime throws. `aw.q()` is the method that walks `aw.h`, builds `aw.d` and writes the per-package
 * scopes into the `com.waze.sdk.scopes` preferences. The registration therefore makes a mutable
 * copy of `aw.h` at the top of `q()` and appends the descriptors to the copy: everything downstream
 * (map entry, scope preference, the render path) then behaves exactly as it does for a server-listed
 * partner, and nothing writes to Waze's own unmodifiable list.
 *
 * `at` is a public final class with a public constructor:
 *     at(String packageName, String appName, int scope, String extra)
 * `av` is built inside `q()` from the same fields, with the icon byte[] left null as Waze does for
 * server entries.
 */
private const val AW = "Lcom/waze/sdk/aw;"
private const val AT = "Lcom/waze/sdk/at;"
private const val AV = "Lcom/waze/sdk/av;"
private const val AUDIO_APPS = "Lio/github/forsigh/waze/extension/audioapps/AudioApps;"
private const val AT_CTOR = "(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)V"

/**
 * "Partner tested" scope bit. 5.29 gates its roster on `aw.t(scope, package)`, which returns true
 * when the scope carries this bit, and otherwise only for one server-flagged testing package. The
 * audio bit alone is not enough: entries registered without it are written to the scopes
 * preference and to the map, then dropped when `aw.h()` builds the list the audio player shows -
 * which is exactly what "the app is not detected" looks like.
 */
private const val SCOPE_PARTNER_TESTED = 0x10000000

/**
 * True when this build carries the 5.29 partner model.
 *
 * The `aw` name alone is not enough: 5.28 already ships a `Lcom/waze/sdk/aw;` of its own, so a
 * plain class-presence check sent 5.28 builds down the 5.29 path and aborted them. The model is
 * identified by the partner input list (`aw.h`) being read inside a method, which is what the
 * registration hooks.
 */
internal fun BytecodePatchContext.hasPartnerModel529(): Boolean {
    val aw = runCatching { mutableClassDefBy(AW) }.getOrNull() ?: return false
    return aw.methods.any { method ->
        method.implementation?.instructions?.any { instruction ->
            (instruction as? ReferenceInstruction)?.reference?.toString()
                ?.contains("$AW->h:Ljava/util/List;") == true
        } == true
    }
}

/**
 * Registers [partners] (package to display name) on 5.29's `aw.h` list, with the given scope.
 *
 * Returns false when the build has no `aw` class, so callers can fall back to the 5.28 path.
 * Throws when the class exists but the shape moved, rather than silently registering nothing.
 */
internal fun BytecodePatchContext.registerPartners529(partners: List<Pair<String, String>>, scope: Int): Boolean {
    if (!hasPartnerModel529()) return false
    if (partners.isEmpty()) throw PatchException("partner registration 5.29: no partners given")

    val aw = mutableClassDefBy(AW)
    val q = aw.methods.firstOrNull { method ->
        method.parameterTypes.isEmpty() && method.returnType == "V" &&
            method.implementation?.instructions?.any { instruction ->
                (instruction as? ReferenceInstruction)?.reference?.toString()
                    ?.contains("$AW->h:Ljava/util/List;") == true
            } == true
    } ?: throw PatchException(
        "partner registration 5.29: no method in $AW reads the partner input list - refusing to guess"
    )

    val implementation = q.implementation
        ?: throw PatchException("partner registration 5.29: ${q.name}() has no body")
    // The block owns v3-v8 and reuses v2, which holds the partner list at this point.
    if (implementation.registerCount < 9) throw PatchException(
        "partner registration 5.29: ${q.name}() has only ${implementation.registerCount} registers, " +
            "the registration block needs 9 (v2-v8) - refusing to emit code that would corrupt the method"
    )
    val instructions = implementation.instructions.toList()

    // Insert immediately before the loop that walks the partner list. Two reasons:
    //  - the null check on aw.h has already run there, so v2 is non-null without a branch of our own;
    //  - a later row inserting at the same anchor lands before this block, and each block ends by
    //    moving its copy into v2, so repeated registrations stack instead of overwriting each other.
    val insertIndex = instructions.indexOfFirst { instruction ->
        instruction.opcode == Opcode.INVOKE_INTERFACE &&
            (instruction as? ReferenceInstruction)?.reference?.toString() ==
            "Ljava/util/List;->iterator()Ljava/util/Iterator;"
    }
    if (insertIndex < 0) {
        throw PatchException(
            "partner registration 5.29: ${q.name}() no longer iterates the partner list - " +
                "refusing to guess"
        )
    }

    val tag = partners.joinToString("_") { it.first }.replace(Regex("[^A-Za-z0-9_]"), "_")
    val snippet = buildString {
        // No null guard here on purpose: q() checks the list itself before the loop
        // (`if-nez v2` -> build, null -> log and return), so this point is only reached with a
        // live list. Adding a branch of our own made the patcher resolve its label into the wrong
        // region when two rows inserted at the same anchor, which produced a jump into the middle
        // of an instruction - so the block stays branch-free.
        append("new-instance v3, Ljava/util/ArrayList;\n\n")
        append("invoke-direct {v3, v2}, Ljava/util/ArrayList;-><init>(Ljava/util/Collection;)V\n\n")
        for ((packageName, appName) in partners) {
            append("new-instance v4, $AT\n\n")
            append("const-string v5, \"$packageName\"\n\n")
            append("const-string v6, \"${appName.replace("\"", "\\\"")}\"\n\n")
            append("const v7, 0x${(scope or SCOPE_PARTNER_TESTED).toString(16)}\n\n")
            append("const-string v8, \"\"\n\n")
            append("invoke-direct {v4, v5, v6, v7, v8}, $AT-><init>$AT_CTOR\n\n")
            append("invoke-virtual {v3, v4}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z\n\n")
        }
        append("move-object v2, v3\n")
    }
    q.addInstructions(insertIndex, snippet)
    patchLog(
        "partner registration 5.29: ${partners.size} partner(s) appended in ${q.name}() " +
            "(${partners.joinToString { it.first }})"
    )

    // q() writes the map and the scopes preference, but the screen the user opens is built by
    // h(Context, boolean), which re-filters every entry: ConfigManager.y(), the audio-extension
    // SDK flag, t(scope, package), and av.g(context). The scopes preference proves our entries are
    // in the map, yet the list still came back without them on a real device. Append them to the
    // returned list, after the filter, so the row does what its name says.
    val visibleList = aw.methods.firstOrNull { method ->
        method.name == "h" &&
            method.parameterTypes.map { it.toString() } == listOf("Landroid/content/Context;", "Z") &&
            method.returnType == "Ljava/util/List;"
    } ?: throw PatchException(
        "partner registration 5.29: no h(Context, boolean) list builder in $AW - refusing to guess"
    )
    val listBody = visibleList.implementation
        ?: throw PatchException("partner registration 5.29: ${visibleList.name}() has no body")
    if (listBody.registerCount < 8) throw PatchException(
        "partner registration 5.29: ${visibleList.name}() has only ${listBody.registerCount} " +
            "registers, appending needs 8 (v1 list, v5/v6 scratch)"
    )
    val listInstructions = listBody.instructions.toList()
    val returnIndex = listInstructions.indexOfLast { it.opcode == Opcode.RETURN_OBJECT }
    if (returnIndex <= 0 || listInstructions[returnIndex - 1].opcode != Opcode.MONITOR_EXIT) {
        throw PatchException(
            "partner registration 5.29: ${visibleList.name}() no longer ends in monitor-exit + " +
                "return-object - refusing to guess where the list is returned"
        )
    }
    // Branch-free on purpose: this block is inserted into a method that the picker hooks also edit,
    // and label targets in a second insertion get re-based twice, which produced a VerifyError on
    // 5.29 (backwards branches landing in the prologue). The null/contains test lives in the
    // extension instead.
    val append = buildString {
        partners.forEach { (packageName, _) ->
            append("const-string v5, \"$packageName\"\n\n")
            append("invoke-static {v5}, $AW->c(Ljava/lang/String;)$AV\n\n")
            append("move-result-object v5\n\n")
            append("invoke-static { v1, v5 }, $AUDIO_APPS->addIfMissing(Ljava/util/List;Ljava/lang/Object;)V\n\n")
        }
    }
    visibleList.addInstructions(returnIndex - 1, append.trimEnd())
    patchLog(
        "partner registration 5.29: ${partners.size} partner(s) appended to ${visibleList.name}() " +
            "output (bypassing the visibility filter)"
    )
    return true
}
