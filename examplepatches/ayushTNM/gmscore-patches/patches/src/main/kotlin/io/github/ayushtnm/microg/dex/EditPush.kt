package io.github.ayushtnm.microg.dex

import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.util.proxy.mutableTypes.MutableField
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction10t
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction10x
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction11x
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction12x
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21c
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21t
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction22c
import com.android.tools.smali.dexlib2.immutable.ImmutableField
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableFieldReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableTypeReference
import io.github.ayushtnm.microg.core.PUSH_REGISTER
import io.github.ayushtnm.microg.dex.CodeSites as Release

private const val REQUEST = Release.PUSH_REQUEST
private const val MCS = Release.MCS
private const val APP = "Lorg/microg/gms/gcm/GcmDatabase\$App;"
private const val DATABASE = "Lorg/microg/gms/gcm/GcmDatabase;"
private const val MAP = "Ljava/util/Map;"
private const val ITERATOR = "Ljava/util/Iterator;"
private const val OBJECT = "Ljava/lang/Object;"
private const val SENT_APP = "sentApp"

/**
 * Push for the [trustedClient] apps. Google registers the original app and signature and names that app in each
 * message. The registration database, settings and delivery keep the installed package.
 */
internal fun editPush() {
    val request = mutableClassDefBy(REQUEST)
    // The form reads the annotated fields right after prepare(). Send the name from an added field, so `app` stays.
    val app = request.fields.single { it.name == "app" }
    request.fields.add(MutableField(ImmutableField(REQUEST, SENT_APP, TEXT, PUBLIC, null, app.annotations.toSet(), null)))
    app.annotations.clear()
    request.addStatic("asOriginalApp", listOf(CONTEXT, REQUEST), "V", asOriginalApp(), PUBLIC)
    request.addStatic("originalApp", listOf(TEXT, TEXT), TEXT, originalApp(), PUBLIC)
    val original = { signature: Int, name: Int -> invoke(Opcode.INVOKE_STATIC, REQUEST, "originalApp", listOf(TEXT, TEXT), TEXT, signature, name) }
    listOf(
        get(0, 4, REQUEST, "appSignature", TEXT),
        get(1, 4, REQUEST, "app", TEXT),
        original(0, 1),
        BuilderInstruction11x(Opcode.MOVE_RESULT_OBJECT, 0),
        BuilderInstruction22c(Opcode.IPUT_OBJECT, 0, 4, ImmutableFieldReference(REQUEST, SENT_APP, TEXT)),
    ).forEachIndexed { index, instruction -> method(REQUEST, Release.PUSH_PREPARE).implementation!!.addInstruction(index, instruction) }

    method(Release.PUSH_MANAGER, Release.PUSH_COMPLETE).implementation!!
        .addInstruction(2, invoke(Opcode.INVOKE_STATIC, REQUEST, "asOriginalApp", listOf(CONTEXT, REQUEST), "V", 6, 9))
    // Google confirms a removal with the name it was sent.
    val response = method(Release.PUSH_MANAGER, Release.PUSH_RESPONSE).implementation!!
    for (index in listOf(56, 61)) response.replaceInstruction(index, get(7, 5, REQUEST, SENT_APP, TEXT))
    val unregister = method(Release.PUSH_MANAGER, Release.PUSH_UNREGISTER).implementation!!
    unregister.replaceInstruction(28, same(6, 3))
    unregister.addInstruction(28, BuilderInstruction11x(Opcode.MOVE_RESULT_OBJECT, 6))
    unregister.addInstruction(28, original(5, 4))

    val service = mutableClassDefBy(MCS)
    service.addStatic("installedApp", listOf(MCS, TEXT), TEXT, installedApp())
    service.addStatic("receiveAction", listOf(CONTEXT, TEXT), TEXT, receiveAction())
    val deliver = method(MCS, Release.PUSH_DELIVER).implementation!!
    deliver.replaceInstruction(11, invoke(Opcode.INVOKE_STATIC, MCS, "receiveAction", listOf(CONTEXT, TEXT), TEXT, 10, 0))
    deliver.addInstruction(12, BuilderInstruction11x(Opcode.MOVE_RESULT_OBJECT, 3))
    deliver.addInstruction(1, BuilderInstruction11x(Opcode.MOVE_RESULT_OBJECT, 0))
    deliver.addInstruction(1, invoke(Opcode.INVOKE_STATIC, MCS, "installedApp", listOf(MCS, TEXT), TEXT, 10, 0))

    // Morphe clients bind with the renamed action. v5 is the action, then the result of the original comparison.
    val bind = method(Release.PUSH_SERVICE, Release.PUSH_BIND).implementation!!
    bind.addInstruction(16, BuilderInstruction12x(Opcode.OR_INT_2ADDR, 5, 1))
    bind.addInstruction(14, BuilderInstruction11x(Opcode.MOVE_RESULT, 1))
    bind.addInstruction(14, same(1, 5))
    bind.addInstruction(14, text(1, PUSH_REGISTER))
}

/**
 * (context v4, request v5): the original signature selects the original name in [originalApp]. Without the original
 * app's Firebase login, Google rejects its installation ID, so register without one.
 */
private fun asOriginalApp() = assemble(6) {
    +get(0, 5, REQUEST, "app", TEXT)
    +trusted(4, 0)
    +BuilderInstruction11x(Opcode.MOVE_RESULT_OBJECT, 0)
    jump("end") { BuilderInstruction21t(Opcode.IF_EQZ, 0, it) }
    +text(1, YOUTUBE_SIGNATURE)
    +text(2, YOUTUBE)
    +same(2, 0)
    +BuilderInstruction11x(Opcode.MOVE_RESULT, 2)
    jump("sign") { BuilderInstruction21t(Opcode.IF_NEZ, 2, it) }
    +text(1, MUSIC_SIGNATURE)
    label("sign")
    +BuilderInstruction22c(Opcode.IPUT_OBJECT, 1, 5, ImmutableFieldReference(REQUEST, "appSignature", TEXT))
    +get(0, 5, REQUEST, "extraParams", MAP)
    for (name in listOf("X-appid", "X-gmp_app_id")) {
        +text(1, name)
        +invoke(Opcode.INVOKE_INTERFACE, MAP, "remove", listOf(OBJECT), OBJECT, 0, 1)
    }
    label("end")
    +BuilderInstruction10x(Opcode.RETURN_VOID)
}

/** (signature v2, app v3): the name Google knows. It needs no installed package, so removal works after uninstall. */
private fun originalApp() = assemble(4) {
    for ((signature, name) in listOf(YOUTUBE_SIGNATURE to YOUTUBE, MUSIC_SIGNATURE to MUSIC)) {
        +text(0, name)
        +text(1, signature)
        +same(1, 2)
        +BuilderInstruction11x(Opcode.MOVE_RESULT, 1)
        jump("known") { BuilderInstruction21t(Opcode.IF_NEZ, 1, it) }
    }
    +BuilderInstruction11x(Opcode.RETURN_OBJECT, 3)
    label("known")
    +BuilderInstruction11x(Opcode.RETURN_OBJECT, 0)
}

/** (push service v4, named app v5): the registered, installed client for that app, else the name itself. */
private fun installedApp() = assemble(6) {
    +get(0, 4, MCS, "database", DATABASE)
    +invoke(Opcode.INVOKE_VIRTUAL, DATABASE, "getAppList", listOf(), "Ljava/util/List;", 0)
    +BuilderInstruction11x(Opcode.MOVE_RESULT_OBJECT, 0)
    +invoke(Opcode.INVOKE_INTERFACE, "Ljava/util/List;", "iterator", listOf(), ITERATOR, 0)
    +BuilderInstruction11x(Opcode.MOVE_RESULT_OBJECT, 0)
    label("next")
    +invoke(Opcode.INVOKE_INTERFACE, ITERATOR, "hasNext", listOf(), "Z", 0)
    +BuilderInstruction11x(Opcode.MOVE_RESULT, 1)
    jump("end") { BuilderInstruction21t(Opcode.IF_EQZ, 1, it) }
    +invoke(Opcode.INVOKE_INTERFACE, ITERATOR, "next", listOf(), OBJECT, 0)
    +BuilderInstruction11x(Opcode.MOVE_RESULT_OBJECT, 1)
    +BuilderInstruction21c(Opcode.CHECK_CAST, 1, ImmutableTypeReference(APP))
    +get(1, 1, APP, "packageName", TEXT)
    +trusted(4, 1)
    +BuilderInstruction11x(Opcode.MOVE_RESULT_OBJECT, 2)
    jump("next") { BuilderInstruction21t(Opcode.IF_EQZ, 2, it) }
    +same(2, 5)
    +BuilderInstruction11x(Opcode.MOVE_RESULT, 2)
    jump("next") { BuilderInstruction21t(Opcode.IF_EQZ, 2, it) }
    +BuilderInstruction11x(Opcode.RETURN_OBJECT, 1)
    label("end")
    +BuilderInstruction11x(Opcode.RETURN_OBJECT, 5)
}

/** (context v1, installed package v2): the action its receiver listens to. */
private fun receiveAction() = assemble(3) {
    +trusted(1, 2)
    +BuilderInstruction11x(Opcode.MOVE_RESULT_OBJECT, 0)
    jump("trusted") { BuilderInstruction21t(Opcode.IF_NEZ, 0, it) }
    +text(0, "com.google.android.c2dm.intent.RECEIVE")
    jump("end") { BuilderInstruction10t(Opcode.GOTO, it) }
    label("trusted")
    +text(0, "app.revanced.android.c2dm.intent.RECEIVE")
    label("end")
    +BuilderInstruction11x(Opcode.RETURN_OBJECT, 0)
}

private fun trusted(
    context: Int,
    name: Int,
) = invoke(Opcode.INVOKE_STATIC, Release.AUTH_MANAGER, "trustedClient", listOf(CONTEXT, TEXT), TEXT, context, name)

private fun get(
    target: Int,
    holder: Int,
    owner: String,
    name: String,
    type: String,
) = BuilderInstruction22c(Opcode.IGET_OBJECT, target, holder, ImmutableFieldReference(owner, name, type))
