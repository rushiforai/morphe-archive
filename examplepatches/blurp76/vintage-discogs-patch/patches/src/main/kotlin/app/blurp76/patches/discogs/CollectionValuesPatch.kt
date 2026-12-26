package app.blurp76.patches.discogs

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableField
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.MethodParameter
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableField
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

private const val VALUES = "Lapp/blurp76/extension/collection/CollectionValues;"
private const val BRIDGE = "Lapp/blurp76/extension/collection/NetworkBridge;"
private const val SYNC = "Lcom/discogs/app/misc/synchronizing/SyncService;"
private const val BACKGROUND = "Lcom/discogs/app/misc/synchronizing/SyncBackgroundService;"
private const val IDENTITY = "Lcom/discogs/app/database/realm/objects/profile/user/Identity;"
private const val PROFILE = "Lcom/discogs/app/database/realm/objects/profile/user/Profile;"
private const val CONTEXT = "Landroid/content/Context;"
private const val STRING = "Ljava/lang/String;"
private const val MAP = "Ljava/util/Map;"

private object ForegroundCollection : Fingerprint(definingClass = SYNC, name = "syncCollection", returnType = "V")
private object BackgroundCollection : Fingerprint(definingClass = BACKGROUND, name = "syncCollection", returnType = "V")

private fun MutableClass.valueMethod(
    name: String, parameters: List<String>, result: String, flags: Int, registers: Int, body: String,
) {
    val old = methods.singleOrNull {
        it.name == name && it.parameterTypes.map(CharSequence::toString) == parameters && it.returnType == result
    }
    if (old != null && !methods.remove(old)) throw PatchException("Could not replace $type->$name")
    val params: Iterable<MethodParameter> = parameters.map { ImmutableMethodParameter(it, emptySet(), null) }
    val method = MutableMethod(ImmutableMethod(
        type, name, params, result, flags, emptySet(), emptySet(),
        ImmutableMethodImplementation(registers, emptyList(), emptyList(), emptyList()),
    ))
    if (!methods.add(method)) throw PatchException("Could not add $type->$name")
    method.addInstructions(0, body)
}

private fun MutableClass.addValueState() {
    val cancelled = fields.singleOrNull { it.name == "cancelled" && it.type == "Z" }
        ?: throw PatchException("Missing cancellation state in $type")
    cancelled.accessFlags = cancelled.accessFlags or 0x40
    if (fields.any { it.name == "morpheCollectionValues" }) {
        throw PatchException("Collection value state already exists in $type")
    }
    if (!fields.add(MutableField(ImmutableField(
            type, "morpheCollectionValues", MAP, 2, null, emptySet(), emptySet(),
        )))
    ) throw PatchException("Could not add collection value state to $type")
    valueMethod("morpheValueSyncCancelled", emptyList(), "Z", 1, 2,
        """
        iget-boolean v0, p0, $type->cancelled:Z
        return v0
        """,
    )
}

private fun MutableMethod.patchCollectionPages(service: String, first: Int, next: Int) {
    val instructions = implementation?.instructions ?: throw PatchException("Missing collection sync body")
    val entry = instructions.firstOrNull() as? TwoRegisterInstruction
    if (entry?.opcode != Opcode.MOVE_OBJECT_FROM16 || entry.registerA != 1 ||
        entry.registerB != implementation!!.registerCount - 1
    ) throw PatchException("Unexpected collection sync entry in $service")
    val calls = instructions.indices.filter { index ->
        val ref = (instructions[index] as? ReferenceInstruction)?.reference as? MethodReference
        ref?.definingClass == service && ref.name == "getData" &&
            ref.parameterTypes.map(CharSequence::toString) == listOf(STRING) && ref.returnType == STRING
    }
    if (calls.size != 2) throw PatchException("Expected two collection page requests in $service")
    calls.forEachIndexed { index, call ->
        val invoke = instructions[call] as? FiveRegisterInstruction
        val result = instructions.getOrNull(call + 1) as? OneRegisterInstruction
        if (invoke?.opcode != Opcode.INVOKE_DIRECT || invoke.registerC != 1 || invoke.registerCount != 2 ||
            result?.opcode != Opcode.MOVE_RESULT_OBJECT || result.registerA != if (index == 0) first else next
        ) throw PatchException("Unexpected collection page request in $service")
    }

    addInstructions(calls[1] + 2,
        """
        iget-object v0, v1, $service->morpheCollectionValues:$MAP
        invoke-static {v$next, v0}, $VALUES->enrich($STRING$MAP)$STRING
        move-result-object v$next
        ${if (service == BACKGROUND) "iget-object v0, v1, $service->gson:Lcom/google/gson/Gson;" else ""}
        """,
    )
    addInstructions(calls[0] + 2,
        """
        iget-object v0, v1, $service->morpheCollectionValues:$MAP
        invoke-static {v$first, v0}, $VALUES->enrich($STRING$MAP)$STRING
        move-result-object v$first
        """,
    )
    addInstructions(1,
        """
        const-string v2, "Fetching collection values"
        const/4 v3, 0x0
        invoke-direct {v1, v2, v3, v3}, $service->publishUpdate(${STRING}II)V
        iget-object v0, v1, $service->identity:$IDENTITY
        iget-object v2, v1, $service->profile:$PROFILE
        invoke-static {v1, v0, v2}, $BRIDGE->prepare($CONTEXT$IDENTITY$PROFILE)$MAP
        move-result-object v0
        iput-object v0, v1, $service->morpheCollectionValues:$MAP
        iget-boolean v2, v1, $service->cancelled:Z
        if-eqz v2, :value_not_cancelled
        return-void
        :value_not_cancelled
        if-nez v0, :value_loaded
        const-string v2, "Collection values unavailable; continuing sync"
        new-instance v3, Lcom/discogs/app/objects/Message;
        invoke-direct {v3, v2}, Lcom/discogs/app/objects/Message;-><init>($STRING)V
        invoke-direct {v1, v3}, $service->publishMessage(Lcom/discogs/app/objects/Message;)V
        const/4 v3, 0x0
        invoke-direct {v1, v2, v3, v3}, $service->publishUpdate(${STRING}II)V
        :value_loaded
        """,
    )
}

private fun MutableClass.patchNetworkBridge() {
    valueMethod("prepare", listOf(CONTEXT, IDENTITY, PROFILE), MAP, 9, 6,
        """
        if-eqz p1, :missing
        if-eqz p2, :missing
        invoke-virtual {p1}, $IDENTITY->getId()I
        move-result v0
        invoke-virtual {p1}, $IDENTITY->getUsername()$STRING
        move-result-object v1
        invoke-virtual {p2}, $PROFILE->getCurr_abbr()$STRING
        move-result-object v2
        invoke-static {p0, v0, v1, v2}, $VALUES->fetch(${CONTEXT}I$STRING$STRING)$MAP
        move-result-object v0
        return-object v0
        :missing
        const-string v0, "DiscogsValueSync"
        const-string v1, "Value sync failed: identity or profile unavailable"
        invoke-static {v0, v1}, Landroid/util/Log;->e($STRING$STRING)I
        const/4 v0, 0x0
        return-object v0
        """,
    )
    valueMethod("isCancelled", listOf(CONTEXT), "Z", 9, 2,
        """
        instance-of v0, p0, $SYNC
        if-eqz v0, :background
        check-cast p0, $SYNC
        invoke-virtual {p0}, $SYNC->morpheValueSyncCancelled()Z
        move-result v0
        return v0
        :background
        instance-of v0, p0, $BACKGROUND
        if-eqz v0, :unknown
        check-cast p0, $BACKGROUND
        invoke-virtual {p0}, $BACKGROUND->morpheValueSyncCancelled()Z
        move-result v0
        return v0
        :unknown
        const/4 v0, 0x1
        return v0
        """,
    )
    valueMethod("post", listOf(CONTEXT, "I", STRING), STRING, 9, 9,
        """
        const-string v1, "application/json; charset=utf-8"
        invoke-static {v1}, Lbi/u;->h($STRING)Lbi/u;
        move-result-object v1
        invoke-static {v1, p2}, Lbi/y;->d(Lbi/u;$STRING)Lbi/y;
        move-result-object v1
        new-instance v2, Lbi/x${'$'}a;
        invoke-direct {v2}, Lbi/x${'$'}a;-><init>()V
        const-string v3, "https://api.discogs.com/graphql"
        invoke-virtual {v2, v3}, Lbi/x${'$'}a;->q($STRING)Lbi/x${'$'}a;
        const-string v3, "User-Agent"
        const-string v4, "Discogs/2.39.8"
        invoke-virtual {v2, v3, v4}, Lbi/x${'$'}a;->h($STRING$STRING)Lbi/x${'$'}a;
        const-string v3, "Accept"
        const-string v4, "application/json"
        invoke-virtual {v2, v3, v4}, Lbi/x${'$'}a;->h($STRING$STRING)Lbi/x${'$'}a;
        const-string v3, "Discogs-Authenticated-User-ID"
        invoke-static {p1}, Ljava/lang/String;->valueOf(I)$STRING
        move-result-object v4
        invoke-virtual {v2, v3, v4}, Lbi/x${'$'}a;->h($STRING$STRING)Lbi/x${'$'}a;
        invoke-virtual {v2, v1}, Lbi/x${'$'}a;->l(Lbi/y;)Lbi/x${'$'}a;
        invoke-virtual {v2}, Lbi/x${'$'}a;->b()Lbi/x;
        move-result-object v1
        invoke-static {p0}, Lcom/discogs/app/misc/network/OkHttpSingleton;->getInstance($CONTEXT)Lokhttp3/OkHttpClient;
        move-result-object v2
        invoke-virtual {v2, v1}, Lokhttp3/OkHttpClient;->newCall(Lbi/x;)Lokhttp3/a;
        move-result-object v1
        invoke-static {v1}, Lcom/google/firebase/perf/network/FirebasePerfOkHttpClient;->execute(Lokhttp3/a;)Lbi/z;
        move-result-object v0
        invoke-virtual {v0}, Lbi/z;->e()I
        move-result v1
        const/16 v2, 0xc8
        if-lt v1, v2, :http_error
        const/16 v2, 0x12c
        if-ge v1, v2, :http_error
        invoke-virtual {v0}, Lbi/z;->a()Lbi/a0;
        move-result-object v1
        if-eqz v1, :body_error
        invoke-virtual {v1}, Lbi/a0;->k()$STRING
        move-result-object v1
        invoke-virtual {v0}, Lbi/z;->close()V
        return-object v1
        :http_error
        invoke-virtual {v0}, Lbi/z;->close()V
        new-instance v1, Ljava/io/IOException;
        const-string v2, "GraphQL HTTP error"
        invoke-direct {v1, v2}, Ljava/io/IOException;-><init>($STRING)V
        throw v1
        :body_error
        new-instance v1, Ljava/io/IOException;
        const-string v2, "GraphQL response body missing"
        invoke-direct {v1, v2}, Ljava/io/IOException;-><init>($STRING)V
        throw v1
        """,
    )
}

@Suppress("unused")
val collectionValuesPatch = patch(
    name = "Restore collection value sorting",
    description = "Fetches collection sales statistics for the existing value display and sort options.",
    default = false,
) {
    compatibleWith(discogsCompatibility)
    dependsOn(collectionInstanceIdPatch)
    extendWith("extensions/collection-values.mpe")
    execute {
        ForegroundCollection.classDef.addValueState()
        BackgroundCollection.classDef.addValueState()
        mutableClassDefBy(BRIDGE).patchNetworkBridge()
        ForegroundCollection.method.patchCollectionPages(SYNC, 6, 5)
        BackgroundCollection.method.patchCollectionPages(BACKGROUND, 7, 15)
    }
}
