// SPDX-FileCopyrightText: 2026 JoanComasFdz
// SPDX-License-Identifier: GPL-3.0-only

package io.github.joancomasfdz.patches.baconreader.layout.wiki

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.util.indexOfFirstInstructionReversedOrThrow
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import io.github.joancomasfdz.patches.baconreader.misc.extension.EXTENSION_PACKAGE
import io.github.joancomasfdz.patches.baconreader.misc.extension.sharedExtensionPatch
import io.github.joancomasfdz.patches.shared.Constants.COMPATIBILITY_BACONREADER
import io.github.joancomasfdz.patches.shared.Constants.COMPATIBILITY_BACONREADER_PREMIUM

private const val EXTENSION_CLASS_DESCRIPTOR = "$EXTENSION_PACKAGE/wiki/SubredditWikisPatch;"

private const val LINKSET_KEY_DESCRIPTOR = "Lcom/onelouder/baconreader/data/LinksetKey;"

/**
 * Adds the wiki icon to the app's resources, a white open book in 24 dp, which the extension tints like the icons
 * next to it. The extension finds it by name.
 */
private val wikiIconResourcePatch = resourcePatch {
    execute {
        get("res/drawable/baconreader_patches_wiki.xml", copy = false).apply {
            parentFile?.mkdirs()
            writeText(
                """
                <vector xmlns:android="http://schemas.android.com/apk/res/android"
                    android:width="24dp"
                    android:height="24dp"
                    android:viewportWidth="24"
                    android:viewportHeight="24">
                    <path
                        android:fillColor="#00000000"
                        android:strokeColor="#FFFFFFFF"
                        android:strokeWidth="2"
                        android:strokeLineCap="round"
                        android:strokeLineJoin="round"
                        android:pathData="M12,6C10,4.7 7,4 3,4V18C7,18 10,18.7 12,20C14,18.7 17,18 21,18V4C17,4 14,4.7 12,6Z M12,6V20" />
                </vector>
                """.trimIndent(),
            )
        }
    }
}

/**
 * The find bar's field and its count of matches are made in code: these ids, added to the app's ids, name them, so the
 * e2e tests find them. The extension finds them by name.
 */
private val wikiFindIdsResourcePatch = resourcePatch {
    execute {
        document("res/values/ids.xml").use { ids ->
            val resources = ids.getElementsByTagName("resources").item(0)
            listOf(
                "baconreader_patches_wiki_find_field",
                "baconreader_patches_wiki_find_count",
            ).forEach { name ->
                resources.appendChild(
                    ids.createElement("item").apply {
                        setAttribute("type", "id")
                        setAttribute("name", name)
                    },
                )
            }
        }
    }
}

// BaconReader has no way to a subreddit's wiki. It opens links to one in its own browser, where Reddit's website
// shows wikis without a login. Reddit's API serves them only to a login with the wikiread scope, which BaconReader's
// login doesn't ask for, and Reddit refuses its pages' JSON without a login.
@Suppress("unused")
val subredditWikisPatch = bytecodePatch(
    name = "Subreddit wikis",
    description = "Adds Wiki to a subreddit's sidebar and \"View Wiki\" to the post list's menu, which open the " +
        "subreddit's wiki in BaconReader's browser. Links in a wiki open as they do in a comment, and " +
        "\"Find in page\" finds a text in the wiki.",
) {
    compatibleWith(COMPATIBILITY_BACONREADER, COMPATIBILITY_BACONREADER_PREMIUM)

    dependsOn(sharedExtensionPatch, wikiIconResourcePatch, wikiFindIdsResourcePatch)

    execute {
        MainActivityOnPrepareOptionsMenuFingerprint.method.addInstructions(
            0,
            """
                iget-object v0, p0, $MAIN_ACTIVITY_DESCRIPTOR->linksetKey:$LINKSET_KEY_DESCRIPTOR
                invoke-static { p1, v0 }, $EXTENSION_CLASS_DESCRIPTOR->addWikiItem(Landroid/view/Menu;Ljava/lang/Object;)V
            """,
        )

        MainActivityOnOptionsItemSelectedFingerprint.method.apply {
            addInstructionsWithLabels(
                0,
                """
                    iget-object v0, p0, $MAIN_ACTIVITY_DESCRIPTOR->linksetKey:$LINKSET_KEY_DESCRIPTOR
                    invoke-static { p0, p1, v0 }, $EXTENSION_CLASS_DESCRIPTOR->onMenuItem(Landroid/app/Activity;Landroid/view/MenuItem;Ljava/lang/Object;)Z
                    move-result v0
                    if-eqz v0, :original
                    return v0
                """,
                ExternalLabel("original", getInstruction(0)),
            )
        }

        // The app prepares its menu again only on rotation: View Wiki follows the feed that opens and Random's
        // subreddit, which is known once its posts load.
        listOf(MainActivityOpenLinksetFingerprint, MainActivityOnFirstLinkFingerprint).forEach { fingerprint ->
            fingerprint.method.addInstruction(
                0,
                "invoke-static { p0 }, $EXTENSION_CLASS_DESCRIPTOR->refreshMenu(Landroid/app/Activity;)V",
            )
        }

        // Wiki goes under Moderators and Multireddits, once the subreddit has loaded.
        SidebarFragmentInitSubredditFingerprint.method.addInstructions(
            0,
            """
                iget-object v0, p0, $SIDEBAR_FRAGMENT_DESCRIPTOR->multireddits:Landroid/view/View;
                invoke-static { v0, p1 }, $EXTENSION_CLASS_DESCRIPTOR->addWikiButton(Landroid/view/View;$SUBREDDIT_DESCRIPTOR)V
            """,
        )

        // Reddit's website moves between its pages with JavaScript, which the WebView client doesn't see: a script
        // on each wiki page hands taps on Reddit links to the extension, through an object the WebView gets before
        // its first page.
        BrowserBaseConstructorFingerprint.method.apply {
            addInstructions(
                indexOfFirstInstructionReversedOrThrow(Opcode.RETURN_VOID),
                """
                    iget-object v0, p0, $BROWSER_BASE_DESCRIPTOR->webView:Lcom/onelouder/baconreader/PSWebView;
                    invoke-static { v0 }, $EXTENSION_CLASS_DESCRIPTOR->setUpBrowser(Landroid/webkit/WebView;)V
                """,
            )
        }
        BrowserClientOnPageFinishedFingerprint.method.addInstruction(
            0,
            "invoke-static { p1, p2 }, $EXTENSION_CLASS_DESCRIPTOR->onPageFinished(Landroid/webkit/WebView;Ljava/lang/String;)V",
        )

        BrowserClientShouldOverrideUrlLoadingFingerprint.method.apply {
            addInstructionsWithLabels(
                0,
                """
                    invoke-static { p1, p2 }, $EXTENSION_CLASS_DESCRIPTOR->openFromWiki(Landroid/webkit/WebView;Ljava/lang/String;)Z
                    move-result v0
                    if-eqz v0, :original
                    return v0
                """,
                ExternalLabel("original", getInstruction(0)),
            )
        }

        // Reddit's website has no search inside a page, and wiki pages are long: "Find in page", in the browser's
        // menu on a wiki page, opens a find bar under the toolbar.
        // The call takes the return's place, so the branches that jump to the return also reach it.
        BrowserActivityOnCreateOptionsMenuFingerprint.method.apply {
            val returnIndex = indexOfFirstInstructionReversedOrThrow(Opcode.RETURN)
            val resultRegister = getInstruction<OneRegisterInstruction>(returnIndex).registerA
            replaceInstruction(
                returnIndex,
                "invoke-static { p0, p1 }, $EXTENSION_CLASS_DESCRIPTOR->addFindItem(Landroid/app/Activity;Landroid/view/Menu;)V",
            )
            addInstruction(returnIndex + 1, "return v$resultRegister")
        }
        BrowserActivityOnOptionsItemSelectedFingerprint.method.apply {
            addInstructionsWithLabels(
                0,
                """
                    invoke-static { p0, p1 }, $EXTENSION_CLASS_DESCRIPTOR->onBrowserMenuItem(Landroid/app/Activity;Landroid/view/MenuItem;)Z
                    move-result v0
                    if-eqz v0, :original
                    return v0
                """,
                ExternalLabel("original", getInstruction(0)),
            )
        }
        // Back closes the find bar before the browser goes back a page.
        BrowserActivityOnKeyDownFingerprint.method.apply {
            addInstructionsWithLabels(
                0,
                """
                    invoke-static { p0, p1 }, $EXTENSION_CLASS_DESCRIPTOR->onBrowserKeyDown(Landroid/app/Activity;I)Z
                    move-result v0
                    if-eqz v0, :original
                    return v0
                """,
                ExternalLabel("original", getInstruction(0)),
            )
        }
    }
}
