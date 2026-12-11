package app.v1b3harshal.patches.vpngate.usability

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.addMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.v1b3harshal.patches.vpngate.shared.Constants.COMPATIBILITY_VPN_GATE
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

/**
 * Marks servers that have already been used.
 *
 * The app writes every connection to DATA-HISTORY as JSON, including the
 * full ListServersData. The helper scans that string for the server's
 * hostname and prefixes its description with a star, which the list row
 * already renders as "location ~ description". Because the marker comes
 * from the app's own history it survives reloads, and it disappears with
 * app data, like the rest of the local state.
 *
 * The mark is applied when loadListServers() builds the list. That method
 * runs on first open and on every list reload.
 */
@Suppress("unused")
val markUsedServersPatch = bytecodePatch(
    name = "Mark used servers",
    description = "Adds a ★ to servers you have connected to before, based on the app's " +
        "local history. The mark stays after reloading the server list.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_VPN_GATE)

    execute {
        val screenServersClass = mutableClassDefBy(
            "Lcom/giamping/sevpn/ScreenServersViewModel;",
        ) as MutableClass

        screenServersClass.addMethod(
            "markUsedServers",
            listOf(AccessFlags.PRIVATE, AccessFlags.STATIC, AccessFlags.FINAL),
            "V",
            listOf("Landroid/content/Context;", "Ljava/util/List;"),
            """
                if-eqz p1, :ret

                invoke-interface {p1}, Ljava/util/List;->isEmpty()Z
                move-result v0
                if-nez v0, :ret

                sget-object v0, Lcom/giamping/sevpn/Utils;->INSTANCE:Lcom/giamping/sevpn/Utils;
                const-string v1, "DATA-HISTORY"
                const-string v2, "[]"
                invoke-virtual {v0, p0, v1, v2}, Lcom/giamping/sevpn/Utils;->loadPrefs(Landroid/content/Context;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;
                move-result-object v0

                invoke-virtual {v0}, Ljava/lang/String;->length()I
                move-result v1
                const/4 v2, 0x2
                if-le v1, v2, :ret

                invoke-interface {p1}, Ljava/util/List;->iterator()Ljava/util/Iterator;
                move-result-object v1

                :loop
                invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z
                move-result v2
                if-eqz v2, :done

                invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;
                move-result-object v2
                check-cast v2, Lcom/giamping/sevpn/ui/ext/ListServersData;

                invoke-virtual {v2}, Lcom/giamping/sevpn/ui/ext/ListServersData;->getDescription()Ljava/lang/String;
                move-result-object v3

                const-string v4, "★ "
                invoke-virtual {v3, v4}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z
                move-result v5
                if-eqz v5, :check
                goto :loop

                :check
                invoke-virtual {v2}, Lcom/giamping/sevpn/ui/ext/ListServersData;->getHostname()Ljava/lang/String;
                move-result-object v4
                invoke-virtual {v4}, Ljava/lang/String;->isEmpty()Z
                move-result v5
                if-nez v5, :next

                new-instance v5, Ljava/lang/StringBuilder;
                invoke-direct {v5}, Ljava/lang/StringBuilder;-><init>()V
                const-string v6, "\"hostname\":\""
                invoke-virtual {v5, v6}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;
                invoke-virtual {v5, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;
                const-string v6, "\""
                invoke-virtual {v5, v6}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;
                invoke-virtual {v5}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;
                move-result-object v5

                invoke-virtual {v0, v5}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z
                move-result v5
                if-eqz v5, :next

                new-instance v4, Ljava/lang/StringBuilder;
                invoke-direct {v4}, Ljava/lang/StringBuilder;-><init>()V
                const-string v5, "★ "
                invoke-virtual {v4, v5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;
                invoke-virtual {v4, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;
                invoke-virtual {v4}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;
                move-result-object v3
                invoke-virtual {v2, v3}, Lcom/giamping/sevpn/ui/ext/ListServersData;->setDescription(Ljava/lang/String;)V

                :next
                goto :loop

                :done
                :ret
                return-void
            """,
        )

        /*
         * loadListServers() returns through a label the compiler jumps to, so
         * injecting next to its last return is skipped on the normal path.
         * Mark the list at both call sites instead: the synthetic accessor
         * used by the reload coroutine, and initialize(), which builds the
         * first list when the screen opens.
         */
        val viewModelClass = mutableClassDefBy(
            "Lcom/giamping/sevpn/ScreenServersViewModel;",
        ) as MutableClass

        val accessor = viewModelClass.methods.first { it.name == "access\$loadListServers" }
        accessor.addInstructions(
            accessor.implementation!!.instructions.count() - 1,
            "invoke-static {p1, p0}, Lcom/giamping/sevpn/ScreenServersViewModel;->markUsedServers(Landroid/content/Context;Ljava/util/List;)V",
        )

        val initialize = viewModelClass.methods.first { it.name == "initialize" }
        val callIndex = initialize.implementation!!.instructions.indexOfFirst { instruction ->
            val reference = (instruction as? ReferenceInstruction)?.reference
            reference is MethodReference && reference.name == "loadListServers"
        }
        require(callIndex >= 0) { "loadListServers call not found in initialize()" }
        initialize.addInstructions(callIndex, "move-object p2, p1")
        initialize.addInstructions(
            callIndex + 3,
            "invoke-static {p2, p1}, Lcom/giamping/sevpn/ScreenServersViewModel;->markUsedServers(Landroid/content/Context;Ljava/util/List;)V",
        )
    }
}
