package app.morphe.patches.reddit.customclients.sync.syncforreddit.settings

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.reddit.customclients.sync.syncforreddit.extension.sharedExtensionPatch
import app.morphe.patches.util.requireExtensionMethods
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val EXTENSION_CLASS_DESCRIPTOR =
    "Lapp/morphe/extension/syncforreddit/settings/SettingsSearch;"

private const val XML_METHOD = "xmlFor(Ljava/lang/String;)I"

private const val MODE_METHOD = "modeFor(Ljava/lang/String;)I"

private const val ICON_METHOD = "iconFor(Ljava/lang/String;)I"

private const val EMPTIED_METHOD = "emptied(Ljava/lang/String;)Ljava/util/ArrayList;"

private const val FOUND_METHOD = "found(Ljava/lang/String;)Ljava/util/ArrayList;"

/** The prefix Sync drops from its index, and the one it drops whatever the subscription says. */
private const val KEPT_BACK = "ultra_"

private const val KEPT_BACK_ALWAYS = "ultra_disabled"

/**
 * Sync's own filter on the search index, which is the only method on the fragment that holds
 * the search to take a key and answer whether it belongs there.
 *
 * <p>Matched on the two prefixes it tests rather than on its name, which is the minifier's. Both
 * are whole strings of the method, which is what a fingerprint string has to be.
 */
private val searchIndexFilterFingerprint = Fingerprint(
    parameters = listOf("Ljava/lang/String;"),
    returnType = "Z",
    strings = listOf(KEPT_BACK, KEPT_BACK_ALWAYS),
)

/** How a screen's rows are read into a list: `(xml id, the list to fill)`. */
private const val READS_A_SCREEN = "(ILjava/util/ArrayList;)V"

/** How a list is searched: `(query, the screen's name, the list, icon, screen, dark)`. */
private const val SEARCHES_A_LIST =
    "(Ljava/lang/String;Ljava/lang/String;Ljava/util/ArrayList;IIZ)V"

/**
 * Has the settings search reach the screens this bundle wrote, and the two of Sync's own it put
 * rows on.
 *
 * <p><b>Sync's search reads a fixed list of twenty-five screens.</b> The fragment that holds it
 * names each one in turn as it is built, reading that screen's rows into a list of its own, and
 * searches each of those lists on every keystroke. Every screen this bundle adds is missing from
 * that list, and so are `cat_other` and `cat_analytics` -- which between them carry the client
 * credentials, the row that offers to report a problem, and *Log out on exit*. Measured on a
 * device across every group of rows this bundle adds: the ones on screens Sync indexes are all
 * found, and not one row on any other screen is.
 *
 * <p>So each screen asked for is named once more in each of those two places. Nothing here is
 * resolved at patch time: a resource this bundle adds has no id until the table is rebuilt, so
 * the extension looks every one of them up by name on the device.
 *
 * <p><b>Both injections are anchored on the last of Sync's own calls, not on a return.</b> The
 * method that builds the index has one return reached by branches from the middle, and the one
 * that searches has an early return for a query too short to bother with -- so a call placed in
 * front of a return is either jumped over or reached when it should not be. The instruction
 * after the last of Sync's own calls is reached by exactly the paths that did the work.
 *
 * <p><b>The registers are read off those calls rather than worked out.</b> Whatever Sync's own
 * call used, it is finished with the moment the call returns, so taking the same registers needs
 * nothing known about how many the method has or which of them are still parameters -- which is
 * what has gone wrong here before.
 */
internal val settingsSearchPatch = bytecodePatch(
    description = "Lets the settings search reach the screens these patches add.",
) {
    dependsOn(sharedExtensionPatch, searchedRowPatch)

    // Read once every patch has had its say, so no patch has to depend on this one in order to
    // be found, and the order they are declared in does not matter.
    finalize {
        val wanted = GatheredSettings.searchableScreens()

        // **The keys this bundle is the reason a reader can reach**, read off what the patches
        // declared they unlock rather than written down a second time here.
        val letThrough = GatheredSettings.asked()
            .flatMap { group -> group.unlocks }
            .filter { key -> key.startsWith(KEPT_BACK) && !key.startsWith(KEPT_BACK_ALWAYS) }
            .distinct()

        if (wanted.isEmpty() && letThrough.isEmpty()) {
            return@finalize
        }

        requireExtensionMethods(
            "$EXTENSION_CLASS_DESCRIPTOR->$XML_METHOD",
            "$EXTENSION_CLASS_DESCRIPTOR->$MODE_METHOD",
            "$EXTENSION_CLASS_DESCRIPTOR->$ICON_METHOD",
            "$EXTENSION_CLASS_DESCRIPTOR->$EMPTIED_METHOD",
            "$EXTENSION_CLASS_DESCRIPTOR->$FOUND_METHOD",
        )

        val search = searchIndexFilterFingerprint.originalClassDef
        val holder = search.type

        fun theOneCalled(shape: String): String =
            search.methods
                .filter { method ->
                    method.parameters.joinToString("", "(", ")") + method.returnType == shape
                }
                .map { method -> method.name }
                .distinct()
                .singleOrNull()
                ?: throw PatchException(
                    "The settings search has no single method shaped $shape to stand beside",
                )

        // **The filter, for the handful of keys this bundle is the reason a reader has.**
        // Sync drops every key beginning `ultra_` from the index unless the copy is paid for,
        // and this bundle now puts two of them where a reader can reach them -- *Show website
        // previews* under Link styles, and *Log out on exit* on Privacy. Searching for either
        // was answered with nothing at all.
        //
        // **Never a blanket answer.** Answering the question wholesale hands back the cloud
        // rows this bundle hides on purpose, which was tried once and reverted: searching
        // `cloud` offered three rows that need servers that no longer answer. So each key is
        // named, and the names are read off what the patches declared they unlock rather than
        // written down a second time here -- a key added to an `unlocks` list is let through
        // without anybody saying so, and one that is not unlocked stays hidden.
        if (letThrough.isNotEmpty()) {
            val filter = searchIndexFilterFingerprint.method
            val spare = searchIndexFilterFingerprint.originalMethod.let { method ->
                // The key is the one parameter, so the first register below them is free.
                method.implementation!!.registerCount - method.parameters.size - 1 - 1
            }
            if (spare < 0) {
                throw PatchException("The search filter has no register to spare")
            }

            // **Asked of the constant, never of the key.** Sync's own test is
            // `StringUtils.startsWith`, which answers a null key without complaint, and a
            // category carries no key at all -- so `key.equals(...)` threw a
            // `NullPointerException` on the first category of the first screen indexed, which
            // is every settings screen there is. Measured on a device: the search screen took
            // the app down the moment it was opened.
            letThrough.reversed().forEachIndexed { which, key ->
                filter.addInstructionsWithLabels(
                    0,
                    """
                        const-string        v$spare, "$key"
                        invoke-virtual      { v$spare, p1 }, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
                        move-result         v$spare
                        if-eqz              v$spare, :sync_up_asks_sync_$which
                        const/4             v$spare, 0x1
                        return              v$spare
                    """,
                    ExternalLabel(
                        "sync_up_asks_sync_$which",
                        filter.getInstruction<Instruction>(0),
                    ),
                )
            }
        }

        val readsAScreen = theOneCalled(READS_A_SCREEN)
        val searchesAList = theOneCalled(SEARCHES_A_LIST)

        /**
         * @return The method on that class holding the most calls to [called], which is the one
         *         that names every screen in turn, together with the index of the last of them.
         */
        fun whereItNamesEveryScreen(called: String): Pair<String, Int> {
            val found = search.methods.mapNotNull { method ->
                val instructions = method.implementation?.instructions?.toList()
                    ?: return@mapNotNull null
                val at = instructions.indexOfLast { instruction ->
                    instruction.getReference<MethodReference>()?.let { reference ->
                        reference.definingClass == holder && reference.name == called
                    } == true
                }
                if (at < 0) null else Triple(method.name, at, instructions.count { it.getReference<MethodReference>()?.name == called })
            }
            val most = found.maxByOrNull { it.third }
                ?: throw PatchException("Nothing in the settings search calls $called")
            return most.first to most.second
        }

        val (buildsTheIndex, lastRead) = whereItNamesEveryScreen(readsAScreen)
        val (searchesTheIndex, lastSearch) = whereItNamesEveryScreen(searchesAList)

        // Sync's own call is finished with its registers the moment it returns, so they are the
        // ones to borrow -- two for reading a screen, and the whole run of seven for searching
        // one, which has to be a run because that is how the call is made.
        val reader = search.methods.single { it.name == buildsTheIndex && it.implementation != null }
        val readCall = reader.implementation!!.instructions.toList()[lastRead]
        val (id, list) = (readCall as FiveRegisterInstruction)
            .let { it.registerD to it.registerE }

        val searcher =
            search.methods.single { it.name == searchesTheIndex && it.implementation != null }
        val searchCall = searcher.implementation!!.instructions.toList()[lastSearch]
        val first = (searchCall as RegisterRangeInstruction).startRegister
        if (searchCall.registerCount != 7) {
            throw PatchException(
                "The settings search is made with ${searchCall.registerCount} registers, not 7",
            )
        }

        if (wanted.isEmpty()) {
            return@finalize
        }

        mutableClassDefBy(holder).methods.let { methods ->
            val fill = methods.single { it.name == buildsTheIndex && it.implementation != null }
            val ask = methods.single { it.name == searchesTheIndex && it.implementation != null }

            // Backwards, so that each insertion leaves the index of the next alone and the
            // screens come out in the order they were asked for.
            wanted.reversed().forEach { screen ->
                fill.addInstructions(
                    lastRead + 1,
                    """
                        const-string        v$id, "${screen.xml}"
                        invoke-static       { v$id }, $EXTENSION_CLASS_DESCRIPTOR->$XML_METHOD
                        move-result         v$id
                        const-string        v$list, "${screen.xml}"
                        invoke-static       { v$list }, $EXTENSION_CLASS_DESCRIPTOR->$EMPTIED_METHOD
                        move-result-object  v$list
                        invoke-virtual      { p0, v$id, v$list }, $holder->$readsAScreen$READS_A_SCREEN
                    """,
                )

                ask.addInstructions(
                    lastSearch + 1,
                    """
                        move-object         v$first, p0
                        move-object         v${first + 1}, p1
                        const-string        v${first + 2}, "${screen.title}"
                        const-string        v${first + 3}, "${screen.xml}"
                        invoke-static       { v${first + 3} }, $EXTENSION_CLASS_DESCRIPTOR->$FOUND_METHOD
                        move-result-object  v${first + 3}
                        const-string        v${first + 4}, "${screen.icon}"
                        invoke-static       { v${first + 4} }, $EXTENSION_CLASS_DESCRIPTOR->$ICON_METHOD
                        move-result         v${first + 4}
                        const-string        v${first + 5}, "${screen.reference}"
                        invoke-static       { v${first + 5} }, $EXTENSION_CLASS_DESCRIPTOR->$MODE_METHOD
                        move-result         v${first + 5}
                        const/4             v${first + 6}, 0x0
                        invoke-virtual/range { v$first .. v${first + 6} }, $holder->$searchesAList$SEARCHES_A_LIST
                    """,
                )
            }
        }
    }
}
