package dev.roa.patches.github.webbridge

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import dev.roa.patches.github.misc.extension.sharedExtensionPatch
import dev.roa.patches.github.misc.settings.addSetting
import dev.roa.patches.github.misc.settings.settingsPatch
import dev.roa.patches.shared.Constants.COMPATIBILITY_GITHUB

private const val EXTENSION_CLASS = "Ldev/roa/extension/github/WebBridgeExtension;"
private const val NATIVE_MENUS_CLASS = "Ldev/roa/extension/github/RoaNativeMenus;"

internal object WebViewActivityOnCreateFingerprint : Fingerprint(
    definingClass = "Lcom/github/android/activities/WebViewActivity;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
)

internal object RepoMenuCreateFingerprint : Fingerprint(
    definingClass = "Lipw;",
    name = "B1",
    returnType = "V",
    parameters = listOf("Landroid/view/Menu;", "Landroid/view/MenuInflater;"),
)

internal object RepoMenuItemSelectedFingerprint : Fingerprint(
    definingClass = "Lipw;",
    name = "N",
    returnType = "Z",
    parameters = listOf("Landroid/view/MenuItem;"),
)

internal object FileMenuCreateFingerprint : Fingerprint(
    definingClass = "Lcom/github/android/repository/file/RepositoryFileFragment;",
    name = "B1",
    returnType = "V",
    parameters = listOf("Landroid/view/Menu;", "Landroid/view/MenuInflater;"),
)

internal object FileMenuItemSelectedFingerprint : Fingerprint(
    definingClass = "Lcom/github/android/repository/file/RepositoryFileFragment;",
    name = "N",
    returnType = "Z",
    parameters = listOf("Landroid/view/MenuItem;"),
)

@Suppress("unused")
val webBridgePatch = patch(
    name = "Browser Features Bridge",
    description = "Integrates web-only tools (github.dev, Actions/CI, Insights, Network, Repo Settings, DeepWiki, Star History, Blame, clone, ZIP, raw URL) natively into Repository and File overflow menus, and enhances GitHub's built-in WebView with Catppuccin Mocha / system24 CSS and desktop UA toggle.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GITHUB)

    dependsOn(sharedExtensionPatch, settingsPatch)

    execute {
        addSetting("roa_web_bridge_enabled")

        // 1. Enhance native WebViewActivity.
        WebViewActivityOnCreateFingerprint.method.addInstructions(
            0,
            "invoke-static { p0 }, $EXTENSION_CLASS->enhanceWebViewActivity(Landroid/app/Activity;)V",
        )

        // 2. Populate native RepositoryDetailFragment overflow menu (ipw.B1).
        val repoCreate = RepoMenuCreateFingerprint.method
        val repoCreateInsns = repoCreate.instructions
        val repoInflateIdx = repoCreateInsns.indexOfFirst { insn ->
            insn is ReferenceInstruction &&
                insn.reference is MethodReference &&
                (insn.reference as MethodReference).name == "inflate"
        }
        if (repoInflateIdx == -1) {
            throw PatchException("Could not locate MenuInflater.inflate in ipw.B1")
        }
        val repoMenuReg = (repoCreateInsns[repoInflateIdx] as FiveRegisterInstruction).registerE
        repoCreate.addInstructions(
            repoInflateIdx + 1,
            "invoke-static { v$repoMenuReg }, $NATIVE_MENUS_CLASS->populateRepoMenu(Landroid/view/Menu;)V",
        )

        // 3. Handle clicks on injected Repository menu items (ipw.N).
        val repoSelect = RepoMenuItemSelectedFingerprint.method
        val repoSelectInsns = repoSelect.instructions
        val repoGetIdIdx = repoSelectInsns.indexOfFirst { insn ->
            insn is ReferenceInstruction &&
                insn.reference is MethodReference &&
                (insn.reference as MethodReference).name == "getItemId"
        }
        val repoFragInsn = repoSelectInsns.firstOrNull { insn ->
            insn.opcode == Opcode.IGET_OBJECT &&
                insn is ReferenceInstruction &&
                insn.reference is FieldReference &&
                (insn.reference as FieldReference).type == "Lcom/github/android/repository/RepositoryDetailFragment;"
        } as? TwoRegisterInstruction
        val repoUrlInsn = repoSelectInsns.firstOrNull { insn ->
            insn.opcode == Opcode.IGET_OBJECT &&
                insn is ReferenceInstruction &&
                insn.reference is FieldReference &&
                (insn.reference as FieldReference).let { f ->
                    f.definingClass == "Lf3w;" && f.name == "s"
                }
        } as? TwoRegisterInstruction
        if (repoGetIdIdx == -1 || repoFragInsn == null || repoUrlInsn == null || repoGetIdIdx + 2 >= repoSelectInsns.size) {
            throw PatchException("Could not locate required registers in ipw.N")
        }
        val repoItemIdReg = (repoSelectInsns[repoGetIdIdx + 1] as OneRegisterInstruction).registerA
        val repoNextInsn = repoSelectInsns[repoGetIdIdx + 2]
        val repoScratchReg = (repoNextInsn as OneRegisterInstruction).registerA
        val repoFragReg = repoFragInsn.registerA
        val repoUrlReg = repoUrlInsn.registerA
        repoSelect.addInstructionsWithLabels(
            repoGetIdIdx + 2,
            """
                invoke-static { v$repoItemIdReg }, $NATIVE_MENUS_CLASS->isRoaRepoMenuId(I)Z
                move-result v$repoScratchReg
                if-eqz v$repoScratchReg, :continue_repo_menu
                invoke-virtual { v$repoFragReg }, Lndi;->g3()Landroid/content/Context;
                move-result-object v$repoScratchReg
                invoke-static { v$repoScratchReg, v$repoUrlReg, v$repoItemIdReg }, $NATIVE_MENUS_CLASS->handleRepoMenuClick(Landroid/content/Context;Ljava/lang/String;I)V
                const/4 v$repoScratchReg, 0x1
                return v$repoScratchReg
            """.trimIndent(),
            ExternalLabel("continue_repo_menu", repoNextInsn),
        )

        // 4. Populate native RepositoryFileFragment overflow menu.
        val fileCreate = FileMenuCreateFingerprint.method
        val fileCreateInsns = fileCreate.instructions
        val fileInflateIdx = fileCreateInsns.indexOfFirst { insn ->
            insn is ReferenceInstruction &&
                insn.reference is MethodReference &&
                (insn.reference as MethodReference).name == "inflate"
        }
        if (fileInflateIdx == -1) {
            throw PatchException("Could not locate MenuInflater.inflate in RepositoryFileFragment.B1")
        }
        val fileMenuReg = (fileCreateInsns[fileInflateIdx] as FiveRegisterInstruction).registerE
        fileCreate.addInstructions(
            fileInflateIdx + 1,
            "invoke-static { v$fileMenuReg }, $NATIVE_MENUS_CLASS->populateFileMenu(Landroid/view/Menu;)V",
        )

        // 5. Handle clicks on injected File menu items (RepositoryFileFragment.N).
        val fileSelect = FileMenuItemSelectedFingerprint.method
        val fileSelectInsns = fileSelect.instructions
        val fileGetIdIdx = fileSelectInsns.indexOfFirst { insn ->
            insn is ReferenceInstruction &&
                insn.reference is MethodReference &&
                (insn.reference as MethodReference).name == "getItemId"
        }
        if (fileGetIdIdx == -1 || fileGetIdIdx + 2 >= fileSelectInsns.size) {
            throw PatchException("Could not locate MenuItem.getItemId in RepositoryFileFragment.N")
        }
        val fileItemIdReg = (fileSelectInsns[fileGetIdIdx + 1] as OneRegisterInstruction).registerA
        val fileNextInsn = fileSelectInsns[fileGetIdIdx + 2]
        val fileScratchReg = (fileNextInsn as OneRegisterInstruction).registerA
        val fileFragReg = (fileSelectInsns.first() as TwoRegisterInstruction).registerA
        val fileUrlScratch = fileScratchReg + 1
        fileSelect.addInstructionsWithLabels(
            fileGetIdIdx + 2,
            """
                invoke-static { v$fileItemIdReg }, $NATIVE_MENUS_CLASS->isRoaFileMenuId(I)Z
                move-result v$fileScratchReg
                if-eqz v$fileScratchReg, :continue_file_menu
                invoke-virtual { v$fileFragReg }, Lndi;->g3()Landroid/content/Context;
                move-result-object v$fileScratchReg
                invoke-virtual { v$fileFragReg }, Lcom/github/android/repository/file/RepositoryFileFragment;->L3()Lryw;
                move-result-object v$fileUrlScratch
                invoke-virtual { v$fileUrlScratch }, Lryw;->s()Ljava/lang/String;
                move-result-object v$fileUrlScratch
                invoke-static { v$fileScratchReg, v$fileUrlScratch, v$fileItemIdReg }, $NATIVE_MENUS_CLASS->handleFileMenuClick(Landroid/content/Context;Ljava/lang/String;I)V
                const/4 v$fileScratchReg, 0x1
                return v$fileScratchReg
            """.trimIndent(),
            ExternalLabel("continue_file_menu", fileNextInsn),
        )
    }
}
