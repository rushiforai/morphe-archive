package io.github.jordanwoodson.patches.twitch.lists

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import com.android.tools.smali.dexlib2.Opcode

// OkHttp's RealCall running a request through its interceptors, for every caller: Twitch's own GraphQL client and
// React Native's fetch. Its one return gives the response; a cancelled call fails with "Canceled" instead.
internal object HttpCallFingerprint : Fingerprint(
    returnType = "L", parameters = emptyList(), strings = listOf("Canceled"),
    filters = listOf(
        methodCall(definingClass = "Ljava/util/ArrayList;", name = "<init>", parameters = emptyList()),
        methodCall(definingClass = "Ljava/util/ArrayList;", name = "add"),
        opcode(Opcode.RETURN_OBJECT),
        methodCall(definingClass = "Ljava/io/IOException;", name = "<init>", parameters = listOf("Ljava/lang/String;")),
    ),
)
