package app.mcpengu.patches.sbrowser

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.string
import app.mcpengu.patches.sbrowser.Constants.SAMSUNG_BROWSER
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import java.io.BufferedInputStream
import java.io.File
import java.util.zip.ZipInputStream

private const val DEVTOOLS_MENU_INTEGRATOR =
    "Lapp/mcpengu/extension/sbrdevtools/DevToolsMenuIntegrator;"
private const val DEVTOOLS = "Lapp/mcpengu/extension/sbrdevtools/DevTools;"

/**
 * MoreMenuHandler.updateMenuItems() right after onPrepareOptionsMenu ran on a fully
 * populated Menu - the anchor the (removed) Extensions row used too.
 */
private val devToolsMenuUpdateFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/toolbar/MoreMenuHandler;",
    name = "updateMenuItems",
    accessFlags = listOf(AccessFlags.PRIVATE),
    returnType = "Z",
    parameters = listOf(),
    filters = listOf(
        methodCall(
            definingClass = "Lcom/sec/android/app/sbrowser/toolbar/MoreMenuInterface;",
            name = "onPrepareOptionsMenu"
        ),
        string("si__MoreMenuHandler"),
        string("No menu item.")
    )
)

/**
 * CustomizeMenuModel.menuInflate(): rebuilds Samsung's whole customizable menu from
 * R.menu.main_menu and then rebuilds the More-menu/toolbar lists from it. This is where the
 * "Developer tools" item is added into the model's Menu (secondary_menu_group, checked,
 * visible), which makes it a first-class item of "Layout and menus": it shows in the More
 * menu by default, can be dragged to the toolbar, hidden, reordered, and the arrangement is
 * persisted by Samsung's own CustomizeMenuHelper (via the name-mapping hooks below).
 * menuInflate() starts with mMenu.clear() so re-adding is idempotent.
 */
private val customizeMenuModelMenuInflateFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/common/customize_toolbar/CustomizeMenuModel;",
    name = "menuInflate",
    returnType = "V",
    parameters = listOf(),
    filters = listOf(
        methodCall(
            definingClass = "Landroid/view/MenuInflater;",
            name = "inflate"
        )
    )
)

/**
 * CustomizeMenuHelper.getItemIdFromResourceName(Menu, String): persistence LOAD maps the
 * saved resource name back to a menu id. Our item has a synthetic id (0x53424454) with no
 * resource entry, so this hook returns it for "sbx_devtools"; without it a customized
 * toolbar/menu arrangement containing Developer tools is silently dropped on load.
 */
private val getItemIdFromResourceNameFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/common/customize_toolbar/CustomizeMenuHelper;",
    name = "getItemIdFromResourceName",
    returnType = "I",
    parameters = listOf("Landroid/view/Menu;", "Ljava/lang/String;")
)

/**
 * CustomizeMenuHelper.getItemResourceNameFromId(int): persistence SAVE maps a menu id to the
 * resource name stored in the prefs. Counterpart of the hook above.
 */
private val getItemResourceNameFromIdFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/common/customize_toolbar/CustomizeMenuHelper;",
    name = "getItemResourceNameFromId",
    returnType = "Ljava/lang/String;",
    parameters = listOf("I")
)

/**
 * ToolbarEventHandler.performToolbarButtonClick(int, View): the funnel every toolbar button
 * click passes through before AppMenu.performMenuItem. A Developer tools toolbar button
 * (placed via "Layout and menus") carries our synthetic id, which AppMenuHandler.mMap only
 * learns about when a More menu was opened first - so this prologue handles it directly
 * (also registering the click into mMap) and returns true to consume it.
 */
private val performToolbarButtonClickFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/main_view/toolbar/ToolbarEventHandler;",
    name = "performToolbarButtonClick",
    returnType = "V",
    parameters = listOf("I", "Landroid/view/View;")
)

/**
 * Terrace.loadUrl(TerraceLoadUrlParams), the funnel every Java-initiated navigation passes
 * through: the omnibox, in-app links, bookmarks, history and VIEW intents. Samsung's
 * Chromium has no loader for the devtools: scheme, so this is where a navigation to the URL
 * the patch displays is turned into the frontend load it stands for.
 */
private val terraceLoadUrlFingerprint = Fingerprint(
    definingClass = "Lcom/sec/terrace/Terrace;",
    name = "loadUrl",
    returnType = "V",
    parameters = listOf("Lcom/sec/terrace/browser/TerraceLoadUrlParams;"),
    filters = listOf(
        methodCall(
            definingClass = "Lcom/sec/terrace/TerraceJni;",
            name = "get"
        )
    )
)

/**
 * UrlUtils.isWebUIUrl(String): the omnibox (LocationBarKeyEvent, SearchBar) loads typed text
 * as-is only when this is true, and otherwise loads the native autocomplete's top match - a
 * search for the text, as devtools: is an unknown scheme to it. The tab's own
 * shouldInvalidateTabContents check uses it too.
 */
private val urlUtilsIsWebUiUrlFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/common/utils/UrlUtils;",
    name = "isWebUIUrl",
    returnType = "Z",
    parameters = listOf("Ljava/lang/String;")
)

/**
 * UrlUtils.isForbiddenUri(Uri): IntentHandler drops a VIEW intent whose scheme is not in
 * UrlUtils.ACCEPTED_SCHEMES ("handleIntent, shouldIgnoreIntent", "Invalid web address").
 */
private val urlUtilsIsForbiddenUriFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/common/utils/UrlUtils;",
    name = "isForbiddenUri",
    returnType = "Z",
    parameters = listOf("Landroid/net/Uri;")
)

/**
 * Terrace.notifyDidStartNavigation(NavigationHandle), called for every primary main-frame
 * navigation before it commits: a navigation to a DevTools frontend URL that this process
 * cannot serve (a tab restored from a previous run, or the displayed devtools:// URL itself)
 * is re-issued against the live proxy here.
 */
private val devToolsNavigationStartedFingerprint = Fingerprint(
    definingClass = "Lcom/sec/terrace/Terrace;",
    name = "notifyDidStartNavigation",
    returnType = "V",
    parameters = listOf("Lorg/chromium/content_public/browser/NavigationHandle;")
)

/**
 * The DevTools server socket name, a single NUL-terminated literal in libterrace.so.
 *
 * The abstract unix socket {@code @Terrace_devtools_remote} is a GLOBAL name (netns-wide),
 * and SELinux scopes abstract sockets per uid: when the stock browser is running it OWNS
 * the name, and the clone (a different uid) is denied on both bind (EACCES) and connect.
 * DevTools then dies with "open failed: Permission denied" until stock is force-stopped.
 *
 * The fix renames the socket per build: {@code Terrace_devtools_remote} ->
 * {@code ssbrows_devtools_remote} - the SAME LENGTH (23 bytes), so every ADRP+ADD reference
 * stays valid (one reference site, 0x667b7d8, verified in 31.0.2.63 arm64). The Java
 * clients in the extension ({@code DevToolsSocket}/{@code SbxDevTools}) try the renamed
 * name first and fall back to the stock name / any {@code *_devtools_remote} scan.
 */
private val SOCKET_OLD = "Terrace_devtools_remote".toByteArray(Charsets.US_ASCII)
private val SOCKET_NEW = "ssbrows_devtools_remote".toByteArray(Charsets.US_ASCII)

/**
 * Serves the DevTools frontend for the browser's Chromium revision (what Chrome serves at
 * devtools://devtools/bundled/), crawled from chrome-devtools-frontend.appspot.com and
 * bundled with the patches. Copied to assets/sbdt-frontend/; DevToolsFrontend serves it
 * and downloads anything missing (or a different revision) on demand.
 */
private val bundleDevToolsFrontendPatch = resourcePatch {
    execute {
        val zip = object {}.javaClass.getResourceAsStream("/sbrowser/devtools-frontend.zip")
            ?: throw IllegalStateException("bundled DevTools frontend not found")
        val frontendDir = get("assets", copy = false).resolve("sbdt-frontend").apply { mkdirs() }
        val frontendCanon = frontendDir.canonicalPath + File.separator
        val buffer = ByteArray(65536)
        ZipInputStream(BufferedInputStream(zip, 65536)).use { entries ->
            generateSequence { entries.nextEntry }.filter { !it.isDirectory }.forEach { entry ->
                val name = entry.name
                require(!name.startsWith("/") && !name.contains('\\') && ".." !in name.split('/')) {
                    "bad frontend entry $name"
                }
                val outFile = frontendDir.resolve(name)
                require(outFile.canonicalPath.startsWith(frontendCanon)) {
                    "frontend entry escapes target directory: $name"
                }
                outFile.parentFile?.mkdirs()
                outFile.outputStream().use { out ->
                    while (true) {
                        val n = entries.read(buffer)
                        if (n < 0) break
                        out.write(buffer, 0, n)
                    }
                }
            }
        }
    }
}

/**
 * Renames the DevTools server's abstract socket so a patched clone never fights the stock
 * browser for the global name {@code @Terrace_devtools_remote} (see SOCKET_OLD/SOCKET_NEW).
 *
 * EVERY {@code lib/<abi>/libterrace.so} the APK ships is renamed. The literal is a plain
 * NUL-terminated ASCII string and the rewrite is same-length, so it is ABI-independent:
 * arm64 reaches it via ADRP+ADD (one site, 0x667b7d8/0x667b7dc, verified in 31.0.2.63),
 * arm32 would reach it via a literal pool / MOVW-MOVT — either way the address does not
 * move. Today Samsung ships the engine in arm64-v8a only (31.0.2.63; no 32-bit
 * libterrace.so), but a future 32-bit build is handled for free. Throws when NO shipped
 * lib contains the literal, or when it is ambiguous / not NUL-terminated in any lib, so
 * a changed build fails loudly.
 */
private val renameDevToolsSocketPatch = resourcePatch {
    execute {
        check(SOCKET_OLD.size == SOCKET_NEW.size) {
            "the DevTools socket rename must be a same-length replacement"
        }
        val targetAbis = setOf("arm64-v8a", "armeabi-v7a", "x86", "x86_64")
        val libs = listApkEntries("lib/")
            .mapNotNull { entryName ->
                if (!entryName.endsWith("/libterrace.so")) return@mapNotNull null
                val parts = entryName.split('/')
                if (parts.size != 3 || parts[1] !in targetAbis) return@mapNotNull null
                parts[1] to get(entryName, copy = true)
            }
            .filter { (_, lib) -> lib.isFile }
        if (libs.isEmpty()) {
            throw PatchException(
                "no libterrace.so found in the APK (no lib/<abi>/libterrace.so entry); " +
                    "cannot rename the DevTools socket.",
            )
        }
        for ((abi, lib) in libs) {
            val matches = NativeLibPatcher.findUpToTwoEach(lib, listOf(SOCKET_OLD, SOCKET_NEW))
            val oldMatches = matches[SOCKET_OLD] ?: emptyList()
            if (oldMatches.isEmpty()) {
                val newMatches = matches[SOCKET_NEW] ?: emptyList()
                if (newMatches.isNotEmpty()) continue // already renamed
                throw PatchException(
                    "DevTools socket name \"${SOCKET_OLD.toString(Charsets.US_ASCII)}\" not found in " +
                        "lib/$abi/libterrace.so; the native layout changed for this Samsung Browser version.",
                )
            }
            if (oldMatches.size > 1) {
                throw PatchException(
                    "DevTools socket name is not unique in lib/$abi/libterrace.so; refusing to patch.",
                )
            }
            val first = oldMatches[0]
            NativeLibPatcher.patchInPlace(lib) { ch ->
                val nul = NativeLibPatcher.readBytesAt(ch, first + SOCKET_OLD.size, 1)[0]
                if (nul != 0.toByte()) {
                    throw PatchException(
                        "DevTools socket name literal is not NUL-terminated in lib/$abi/libterrace.so; " +
                            "refusing to patch.",
                    )
                }
                NativeLibPatcher.writeAt(ch, first, SOCKET_NEW)
            }
        }
    }
}

@Suppress("unused")
val samsungDevToolsPatch = bytecodePatch(
    name = "Developer tools",
    description =
        "Adds a \"Developer tools\" item to Samsung's \"Layout and menus\" customization: " +
                "on by default in the More menu, hideable, reorderable, and draggable to the " +
                "toolbar as a button (the arrangement is saved by the browser itself). Opens " +
                "full Chrome DevTools (Elements, Console, Sources, Network, Performance, " +
                "Memory, Application, ...) for the current tab in a new " +
                "devtools://devtools/bundled/devtools_app.html tab. Also renames the browser's " +
                "DevTools socket so the patched app works alongside the stock Samsung Browser. " +
                "The frontend for Samsung Browser 31.0.2.63 is bundled and served locally.",
    default = true
) {
    compatibleWith(SAMSUNG_BROWSER)
    dependsOn(bundleDevToolsFrontendPatch)
    dependsOn(renameDevToolsSocketPatch)
    dependsOn(sharedExtensionPatch)

    execute {
        val method = devToolsMenuUpdateFingerprint.match().method
        val instructions = method.implementation!!.instructions.toList()

        val call = instructions.indexOfFirst { instruction ->
            instruction.opcode == Opcode.INVOKE_INTERFACE &&
                    ((instruction as ReferenceInstruction).reference as? MethodReference)?.let {
                        it.definingClass == "Lcom/sec/android/app/sbrowser/toolbar/MoreMenuInterface;" &&
                                it.name == "onPrepareOptionsMenu"
                    } == true
        }
        check(call >= 0) { "updateMenuItems insertion point not found" }
        val insertIndex =
            if (instructions.getOrNull(call + 1)?.opcode?.name?.startsWith("MOVE_RESULT") == true) {
                call + 2
            } else {
                call + 1
            }

        method.addInstructions(
            insertIndex,
            """
                invoke-static {p0}, $DEVTOOLS_MENU_INTEGRATOR->inject(Ljava/lang/Object;)V
            """.trimIndent()
        )

        // A devtools:// URL that is navigated to again - typed, from a bookmark, from a VIEW
        // intent - cannot be loaded by this Chromium, so the hook swallows the load and
        // issues the frontend load it stands for. Self-contained prologue, as the extensions
        // page's hook on the same method: the parameters sit above v15, hence the range call
        // and the move of the receiver, and getUrl() is a pure getter, so the original body
        // reading it again is harmless.
        // addInstructionsWithLabels, not addInstructions: a label compiled by the latter
        // resolves to an absolute instruction index, which is only correct when the block
        // is the first thing in the method. The extensions patch injects its own prologue
        // into this same method, so whichever patch ran second produced a branch into the
        // other's block - an infinite loop on the UI thread that hung the browser at
        // startup (devtools12). This API rebases the label onto the insertion index.
        terraceLoadUrlFingerprint.match().method.addInstructionsWithLabels(
            0,
            """
                invoke-virtual/range {p1 .. p1}, Lcom/sec/terrace/browser/TerraceLoadUrlParams;->getUrl()Ljava/lang/String;
                move-result-object v0
                move-object/from16 v1, p0
                invoke-static {v0, v1}, $DEVTOOLS->handleLoadUrl(Ljava/lang/String;Ljava/lang/Object;)Z
                move-result v1
                if-eqz v1, :sbdt_load_url_original
                return-void
                :sbdt_load_url_original
                nop
            """.trimIndent()
        )

        // The two filters above Terrace.loadUrl that turned the devtools:// URL into a search
        // (omnibox) or dropped it (VIEW intent) before the hook above could see it. Both admit
        // exactly the frontend URL DevTools.handleLoadUrl serves; renderer-initiated
        // navigations are unaffected (ExternalNavigationHandler.hasInternalScheme already
        // treats devtools: as internal before either is consulted). Label-bearing, hence
        // addInstructionsWithLabels; both methods have a local v0.
        urlUtilsIsWebUiUrlFingerprint.match().method.addInstructionsWithLabels(
            0,
            """
                invoke-static {p0}, $DEVTOOLS->isDevToolsUrl(Ljava/lang/String;)Z
                move-result v0
                if-eqz v0, :sbdt_web_ui_original
                return v0
                :sbdt_web_ui_original
                nop
            """.trimIndent()
        )
        urlUtilsIsForbiddenUriFingerprint.match().method.addInstructionsWithLabels(
            0,
            """
                invoke-static {p0}, $DEVTOOLS->isDevToolsUri(Landroid/net/Uri;)Z
                move-result v0
                if-eqz v0, :sbdt_forbidden_original
                const/4 v0, 0x0
                return v0
                :sbdt_forbidden_original
                nop
            """.trimIndent()
        )

        devToolsNavigationStartedFingerprint.match().method.addInstructions(
            0,
            """
                invoke-static {p1}, $DEVTOOLS->onNavigationStarted(Ljava/lang/Object;)V
            """.trimIndent()
        )

        // "Layout and menus" integration. The item is added into Samsung's CustomizeMenuModel
        // right AFTER migrateV29MenuIfNeeded() (which would otherwise persist our item
        // unchecked for migrating users) and right BEFORE updateMenuLists() (which builds the
        // More-menu/toolbar lists from the model menu and, for users who already customized,
        // persists new items checked via updateNewItemIfNeeded). This makes it a first-class
        // item of "Layout and menus": it shows in the More menu's secondary tail by default,
        // can be dragged to the toolbar, hidden, reordered, and the arrangement is persisted
        // by Samsung. menuInflate() starts with mMenu.clear() so re-adding is idempotent.
        // Single instruction, no labels - plain addInstructions at a computed index.
        val inflateMethod = customizeMenuModelMenuInflateFingerprint.match().method
        val inflateInstructions = inflateMethod.implementation!!.instructions.toList()
        val updateListsIndex = inflateInstructions.indexOfFirst { instruction ->
            instruction.opcode == Opcode.INVOKE_VIRTUAL &&
                    ((instruction as ReferenceInstruction).reference as? MethodReference)?.let {
                        it.definingClass == "Lcom/sec/android/app/sbrowser/common/customize_toolbar/CustomizeMenuModel;" &&
                                it.name == "updateMenuLists"
                    } == true
        }
        check(updateListsIndex > 0) { "menuInflate updateMenuLists call not found" }
        inflateMethod.addInstructions(
            updateListsIndex,
            """
                invoke-static {p0}, $DEVTOOLS_MENU_INTEGRATOR->addToMenuModel(Ljava/lang/Object;)V
            """.trimIndent()
        )

        // Persistence name mapping: Samsung saves customizable items as resource names and
        // loads them back with menu.findItem(id). Our synthetic id has no resource entry, so
        // both directions are taught the "sbx_devtools" name. Resource-side first: returning
        // the mapped name early means Samsung never queries Resources for the synthetic id
        // (which throws NotFoundException and would return null, dropping the item on save).
        getItemResourceNameFromIdFingerprint.match().method.addInstructionsWithLabels(
            0,
            """
                invoke-static {p0}, $DEVTOOLS_MENU_INTEGRATOR->resourceNameForId(I)Ljava/lang/String;
                move-result-object v0
                if-eqz v0, :sbdt_res_name_original
                return-object v0
                :sbdt_res_name_original
                nop
            """.trimIndent()
        )
        // Menu-side: customize-load resolves the saved name back to the item.
        getItemIdFromResourceNameFingerprint.match().method.addInstructionsWithLabels(
            0,
            """
                invoke-static {p1}, $DEVTOOLS_MENU_INTEGRATOR->idForName(Ljava/lang/String;)I
                move-result v0
                if-eqz v0, :sbdt_id_name_original
                return v0
                :sbdt_id_name_original
                nop
            """.trimIndent()
        )

        // A Developer tools toolbar button click (placed via "Layout and menus"): handled
        // directly, bypassing the double-click guard on the original body (opening DevTools
        // twice in quick succession is handled by DevTools itself - the menu reuses the open
        // tab). ToolbarEventHandler has a mContext field (read by the hook) and mAppMenu.
        performToolbarButtonClickFingerprint.match().method.addInstructionsWithLabels(
            0,
            """
                move/from16 v0, p1
                move-object/from16 v1, p0
                invoke-static {v1, v0}, $DEVTOOLS_MENU_INTEGRATOR->isDevToolsToolbarClick(Ljava/lang/Object;I)Z
                move-result v2
                if-eqz v2, :sbdt_toolbar_original
                return-void
                :sbdt_toolbar_original
                nop
            """.trimIndent()
        )
    }
}
