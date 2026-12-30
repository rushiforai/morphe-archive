import app.template.patches.actionlauncher.lock.ACTION_LAUNCHER
import app.template.patches.actionlauncher.lock.DESKTOP_LOCK_KEY
import app.template.patches.actionlauncher.lock.LOCK_AGAIN_METHOD
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Assumptions.assumeTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.File

class ActionLauncherDesktopSmokeTest {

    @TempDir
    lateinit var workDir: File

    @Test
    fun `the drawer keeps its position and an unlocked desktop locks again`() {
        assertEquals(false, app.template.patches.actionlauncher.drawer.keepAppDrawerPositionPatch.default, "Manager default")
        assertEquals(false, app.template.patches.actionlauncher.lock.lockDesktopAgainPatch.default, "Manager default")
        val root = repoRoot()
        val apk = File(root, "apks/actionlauncher/base.apk")
        assumeTrue(apk.exists(), "skipping: base.apk not present at ${apk.path}")

        val classes = applyPatches(
            apk = apk, workDir = workDir, pkg = "com.actionlauncher.playstore", version = "53.0",
            patchNames = setOf("Keep app drawer position", "Lock desktop when screen turns off", "Enable Premium", "Disable ads", "Disable telemetry"),
            allPatches = loadAllPatches(newestPatchBundle(root)),
        )

        // 1. The search listener: without search results it jumps over the scroll, everything else is stock.
        val listener = classes.theMethod("search listener") { it.name == "afterTextChanged" && "all_apps_search_query" in it.strings() }
        val stock = stockOf(listener).instructions()
        val scroll = stock.indices.single { i ->
            stock[i].methodRef()?.let { it.definingClass == "Lcom/android/launcher3/allapps/AllAppsRecyclerView;" && it.returnType == "V" } == true
        }
        val check = (1 until scroll).single { stock[it].opcode == Opcode.IF_EQZ && stock[it - 1].fieldRef()?.type == "Ljava/util/ArrayList;" }
        val results = stock[check].registerOf()
        assertEquals(results, stock[check - 1].registerOf(), "the register of the search results")
        assertEquals(scroll - 1, branchTargetOf(stock, check), "stock scrolls with and without results")
        assertInserted("search listener", listener, mapOf(check to listOf("if-eqz v$results")), takesJumps = false)
        assertEquals(scroll + 2, branchTargetOf(listener.instructions(), check), "without results it goes on behind the scroll")
        // What the scroll left out had set is not read behind it.
        val live = stockOf(listener).liveRegistersAt(scroll + 1)
        assertTrue(results !in live && stock[scroll - 1].registerOf() !in live, "registers in use behind the scroll: $live")

        // 2. The screen off branch ends with the new call on the launcher.
        val receiver = classes.theMethod("screen receiver") { method ->
            method.name == "onReceive" &&
                method.strings().containsAll(listOf("android.intent.action.SCREEN_OFF", "android.intent.action.USER_PRESENT")) &&
                method.instructions().any { it.methodRef()?.definingClass == "Lcom/android/launcher3/dragndrop/DragLayer;" }
        }
        val screen = stockOf(receiver).instructions()
        val end = screen.indices.single { screen[it].stringRef() == "android.intent.action.USER_PRESENT" } - 1
        assertEquals(Opcode.GOTO, screen[end].opcode, "the end of the screen off branch")
        assertEquals(Opcode.RETURN_VOID, screen[branchTargetOf(screen, end)].opcode, "nothing runs behind the screen off branch")
        val launcher = (screen[end - 1] as FiveRegisterInstruction).registerC
        assertInserted(
            "screen receiver", receiver,
            mapOf(end to listOf("check-cast v$launcher $ACTION_LAUNCHER", "invoke-virtual[$launcher] $ACTION_LAUNCHER->$LOCK_AGAIN_METHOD()V")),
            takesJumps = false,
        )

        // 3. The new method: toggles the lock only when its setting is saved and off.
        val table = resourceTable(apk)
        val messages = listOf("desktop_locked", "desktop_unlocked").map { table.getLocalResource("string", it)!!.resourceId }
        val activity = classes.single { it.type == ACTION_LAUNCHER }
        val toggle = activity.methods.single { method ->
            method.instructions().mapNotNull { (it as? NarrowLiteralInstruction)?.narrowLiteral }.containsAll(messages)
        }
        assertEquals(stockOf(toggle).code(), toggle.code(), "the lock switch changed")
        val fields = toggle.instructions().mapNotNull { it.fieldRef() }
        val settings = fields[1]
        val preferences = classes.single { it.type == settings.type }.fields.single { it.type == "Landroid/content/SharedPreferences;" }
        val lockAgain = activity.method(LOCK_AGAIN_METHOD)
        assertTrue(AccessFlags.PUBLIC.isSet(lockAgain.accessFlags) && !lockAgain.isStatic(), "$LOCK_AGAIN_METHOD is not public")
        assertEquals(
            listOf(
                "iget-object v0 v3 ${fields[0]}",
                "check-cast v0 ${settings.definingClass}",
                "iget-object v0 v0 $settings",
                "iget-object v0 v0 ${settings.type}->${preferences.name}:${preferences.type}",
                "const-string v1 $DESKTOP_LOCK_KEY",
                "const/4 v2 #1",
                "invoke-interface[0, 1, 2] Landroid/content/SharedPreferences;->getBoolean(Ljava/lang/String;Z)Z",
                "move-result v0",
                "if-nez v0",
                "invoke-virtual[3] $ACTION_LAUNCHER->${toggle.name}()V",
                "return-void",
            ),
            lockAgain.code(), LOCK_AGAIN_METHOD,
        )
        assertEquals(10, branchTargetOf(lockAgain.instructions(), 8), "a locked or never used lock is left alone")
    }
}
