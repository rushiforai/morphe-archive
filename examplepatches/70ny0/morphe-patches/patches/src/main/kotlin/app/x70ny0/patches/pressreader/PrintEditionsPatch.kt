package app.x70ny0.patches.pressreader

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.x70ny0.patches.shared.accessesField
import app.x70ny0.patches.shared.callsMethod
import app.x70ny0.patches.shared.loadsString
import app.x70ny0.patches.shared.method
import com.android.tools.smali.dexlib2.AccessFlags
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

private const val ISSUES = "Lapp/x70ny0/extension/pressreader/Issues;"
private const val EXTENSION = "extensions/pressreader.mpe"

// The print edition reader only opens dates the anonymous account is granted. The newest two
// days come free; older days are refused by the issue list, but the activation and page services
// serve them anyway when the app asks for that exact issue id. The app's own issue lookup is
// patched so a missing date gets a local record cloned from a known issue, with the licence URLs
// pointed at the requested date. The download service then activates and downloads it like any
// granted issue. A unique id per date keeps the download service and the per-item downloader map
// from sharing entries between two issues.
//
// Jornal de Notícias never grants an anonymous account any issue. The JN app therefore registers
// the O Jogo anonymous device service in its own process (register-device returns the same
// service/account for the same device), requests the O Jogo trial licence while spoofing the
// O Jogo client application id and User-Agent for that service only, and finally clones the
// O Jogo template with the JN issue id and service name. JN works on its own with no O Jogo app.

@Suppress("unused")
val printEditionsPatch = patch(
    name = "Print editions",
    description = "Opens every print edition of the newspaper, not only the newest ones the anonymous account is granted.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_OJOGO, COMPATIBILITY_JN)

    extendWith(EXTENSION)

    execute {
        // The issue record's licence URL list and progress counter are final in the app. The
        // extension writes a fresh list and counter into a cloned record for each missing date.
        val record = Fingerprint(
            definingClass = "Lzm/o0;",
            name = "<init>",
            returnType = "V",
            parameters = emptyList(),
        ).classDef
        listOf("d", "e").forEach { name ->
            val field = record.instanceFields.firstOrNull { it.name == name }
                ?: throw PatchException("No field $name in zm.o0")
            val flags = field.getAccessFlags()
            if (AccessFlags.FINAL.isSet(flags)) {
                field.setAccessFlags(flags and 0x10.inv())
            }
        }

        // Issue lookup: The stock lookup is replaced by the extension, which returns a known
        // record when there is one and a local copy for a missing date otherwise.
        method("Lzm/i0;", "e", "Lzm/o0;", "Ljava/lang/String;", "Ljava/util/Date;").addInstructions(
            0,
            """
                invoke-static { p0, p1, p2 }, $ISSUES->lookup(Lzm/i0;Ljava/lang/String;Ljava/util/Date;)Lzm/o0;
                move-result-object v0
                return-object v0
            """.trimIndent(),
        )

        // The download service only queues an issue over a mobile connection when it thinks it is
        // on Wi-Fi. Reporting Wi-Fi means a phone on mobile data downloads the edition instead of
        // stopping at the "download over the mobile network" dialog.
        method("Lqk/g0;", "d", "Z").addInstructions(0, "const/4 v0, 0x1\nreturn v0")

        // Arm the date the user opened, so only that date is allowed to get a synthetic record.
        // Everywhere else that looks dates up (the grid binding, background sync, order helpers)
        // gets null on a miss, which keeps the download service from fetching every edition.
        val h2f = method(
            "Lgp/h2;", "f", "V",
            "Ldj/p;", "Lgp/m2\$b;", "Lcom/braze/ui/inappmessage/views/e;", "Ljava/lang/String;",
        )
        h2f.addInstructions(0, "invoke-static { p0 }, $ISSUES->rememberActivity(Ljava/lang/Object;)V")
        armOnLookup(h2f, "h2.f")

        // When the publication detail screen receives its catalog data, start the newest issue
        // order/download in the background once if no licence record exists yet. That makes the
        // trial licence message arrive on first open, instead of requiring the user to open a
        // recent edition manually before older dates can be synthesised.
        method("Lcs/r;", "invoke", "Ljava/lang/Object;", "Ljava/lang/Object;").addInstructions(
            0,
            """
                invoke-static { p0, p1 }, $ISSUES->seedLatest(Ljava/lang/Object;Ljava/lang/Object;)V
            """.trimIndent(),
        )
        val h2c = method(
            "Lgp/h2;", "c", "V",
            "Ldj/p;", "Lcom/newspaperdirect/pressreader/android/mylibrary/NewspaperInfo;", "Z", "Z",
        )
        h2c.addInstructions(0, "invoke-static { p0 }, $ISSUES->rememberActivity(Ljava/lang/Object;)V")
        armOnLookup(h2c, "h2.c")
        val h2e = method(
            "Lgp/h2;", "e", "V",
            "Landroid/app/Activity;", "Lcom/newspaperdirect/pressreader/android/mylibrary/NewspaperInfo;",
            "Ljava/lang/Runnable;", "Ljava/lang/String;",
        )
        h2e.addInstructions(0, "invoke-static { p0 }, $ISSUES->rememberActivity(Ljava/lang/Object;)V")
        armOnLookup(h2e, "h2.e")

        // JN hub open: seed the O Jogo anonymous trial template inside the JN process so JN
        // never depends on the O Jogo app being installed or opened.
        method(
            "Lcom/newspaperdirect/pressreader/android/publications/fragment/PublicationsHubFragment;",
            "onCreateView", "Landroid/view/View;",
            "Landroid/view/LayoutInflater;", "Landroid/view/ViewGroup;", "Landroid/os/Bundle;",
        ).addInstructions(
            0,
            "invoke-static { p0 }, $ISSUES->seedOjogoForHub(Ljava/lang/Object;)V",
        )

        // For O Jogo service requests made from the JN app, spoof the O Jogo client application
        // id, default-service-name and User-Agent. The server checks these and returns an empty
        // get-issues response for the JN app user-agent even with the O Jogo activation number.
        val a3k = method(
            "Ldn/a3;", "k", "V",
            "Lcom/newspaperdirect/pressreader/android/core/Service;",
            "Ljava/lang/String;", "I", "I",
        )
        val uaString = a3k.instructions.indexOfFirst { it.loadsString("User-Agent") }
        if (uaString < 0) throw PatchException("No User-Agent string in dn/a3.k")
        val uaSet = (uaString until a3k.instructions.size).firstOrNull {
            a3k.instructions[it].callsMethod("setRequestProperty", "Ljava/net/URLConnection;")
        } ?: throw PatchException("No User-Agent setRequestProperty in dn/a3.k")
        a3k.addInstructions(
            uaSet,
            """
                invoke-static { p1, v11 }, $ISSUES->spoofUserAgent(Ljava/lang/Object;Ljava/lang/String;)Ljava/lang/String;
                move-result-object v11
            """.trimIndent(),
        )
        val write = a3k.instructions.indexOfFirst {
            it.callsMethod("write", "Ljava/io/Writer;")
        }
        if (write < 0) throw PatchException("No request body write in dn/a3.k")
        a3k.addInstructions(
            write,
            """
                invoke-static { p1, v8 }, $ISSUES->spoofClientInfo(Ljava/lang/Object;Ljava/lang/String;)Ljava/lang/String;
                move-result-object v8
            """.trimIndent(),
        )

        // The issue list returns IssueBuyingRequired for old dates. The order helper and the
        // request builder both parse the response map; marking it AccessGrant makes the client
        // treat the date as granted so the normal download and open flow runs for it. The server
        // still refuses get-issues, but activate3 and the content services work for the date id.
        forceIssueGrant()
    }
}

private const val GET_ISSUES_RESPONSE = "Lcom/newspaperdirect/pressreader/android/core/GetIssuesResponse;"
private const val ORDER_HELPER = "Lqk/p1;"
private const val ORDER_REQUEST = "Lqk/l0;"

private fun forceIssueGrant() {
    // OrderHelper.e: after the response map is read, overwrite the result fields.
    val helper = method(
        ORDER_HELPER, "e", "V",
        GET_ISSUES_RESPONSE,
        "Lcom/newspaperdirect/pressreader/android/core/net/exception/ResponseException;",
    )
    val responseField = helper.instructions.indexOfFirst {
        it.accessesField(GET_ISSUES_RESPONSE, "b")
    }
    if (responseField < 0) throw PatchException("No get-issues map read in OrderHelper.e")
    val mapSplit = (responseField + 1 until helper.instructions.size).firstOrNull { index ->
        val reference = (helper.instructions[index] as? ReferenceInstruction)?.reference as? FieldReference
            ?: return@firstOrNull false
        reference.definingClass == ORDER_HELPER && reference.name == "a" && reference.type == "Lqk/p1\$e;"
    } ?: throw PatchException("No order request read in OrderHelper.e")
    helper.addInstructionsWithLabels(
        mapSplit,
        """
            if-eqz v9, :grant_done
            const-string v10, "result"
            const-string v11, "0"
            invoke-virtual { v9, v10, v11 }, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
            const-string v10, "request-access-result"
            const-string v11, "1"
            invoke-virtual { v9, v10, v11 }, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
            const-string v10, "result-description"
            invoke-virtual { v9, v10 }, Ljava/util/HashMap;->remove(Ljava/lang/Object;)Ljava/lang/Object;
            const-string v10, "result-full-description"
            invoke-virtual { v9, v10 }, Ljava/util/HashMap;->remove(Ljava/lang/Object;)Ljava/lang/Object;
            const-string v10, "issue-title"
            invoke-virtual { v9, v10 }, Ljava/util/HashMap;->remove(Ljava/lang/Object;)Ljava/lang/Object;
            :grant_done
        """.trimIndent(),
    )

    // A second branch in the same handler shows an account dialog when the description is
    // missing. Make it take the skip path.
    val statusId = helper.instructions.indexOfFirst {
        (it as? NarrowLiteralInstruction)?.narrowLiteral == 0x7f120022
    }
    if (statusId < 0) throw PatchException("No account status check in OrderHelper.e")
    helper.addInstructions(statusId + 1, "const/4 v2, 0x1")

    // Request builder: the map is built earlier, mark it granted before it is read.
    val request = method(ORDER_REQUEST, "call", "Ljava/lang/Object;")
    val responseWrite = request.instructions.indexOfFirst {
        it.opcode == Opcode.IPUT_BOOLEAN && it.accessesField(GET_ISSUES_RESPONSE, "i")
    }
    if (responseWrite < 0) throw PatchException("No get-issues response build in l0.call")
    request.addInstructions(
        responseWrite + 1,
        """
            const-string v3, "result"
            const-string v4, "0"
            invoke-virtual { v1, v3, v4 }, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
            const-string v3, "request-access-result"
            const-string v4, "1"
            invoke-virtual { v1, v3, v4 }, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
            const-string v3, "result-description"
            const-string v4, "AccessGrant"
            invoke-virtual { v1, v3, v4 }, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
            const-string v3, "result-full-description"
            const-string v4, "Access granted"
            invoke-virtual { v1, v3, v4 }, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
            const-string v3, "status"
            const-string v4, "0"
            invoke-virtual { v1, v3, v4 }, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
            const-string v3, "issue-title"
            invoke-virtual { v1, v3 }, Ljava/util/HashMap;->remove(Ljava/lang/Object;)Ljava/lang/Object;
        """.trimIndent(),
    )
}

// Inserts Issues.arm(cid, date) right before the first zm.i0.e lookup in the method.
private fun armOnLookup(target: MutableMethod, what: String) {
    val index = target.instructions.indexOfFirst { it.callsMethod("e", "Lzm/i0;") }
    if (index < 0) throw PatchException("No zm.i0.e lookup in $what")
    val registers = target.getInstruction<FiveRegisterInstruction>(index)
    val cid = registers.registerD
    val date = registers.registerE
    target.addInstructions(
        index,
        "invoke-static { v$cid, v$date }, $ISSUES->arm(Ljava/lang/String;Ljava/util/Date;)V",
    )
}
