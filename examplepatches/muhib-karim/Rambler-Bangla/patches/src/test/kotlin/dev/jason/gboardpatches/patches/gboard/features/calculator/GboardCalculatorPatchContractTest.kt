package dev.jason.gboardpatches.patches.gboard.features.calculator

import dev.jason.gboardpatches.patches.gboard.shared.generated.GboardTargetAdmission
import dev.jason.gboardpatches.patches.gboard.shared.repoPath
import dev.jason.gboardpatches.patches.gboard.shared.repoText
import dev.jason.gboardpatches.patches.gboard.shared.runtimeabi.RuntimeAbiCatalog
import dev.jason.gboardpatches.patches.gboard.shared.runtimeabi.RuntimeCallId
import java.nio.charset.StandardCharsets
import java.nio.file.Files
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class GboardCalculatorPatchContractTest {
    @Test
    fun targetSpecificDetailsStayInTheDedicatedTargetAndDelegateFiles() {
        val target = repoText("${BASE}GboardCalculatorTargets.kt", false)
        val lifecycle = repoText("${BASE}GboardCalculatorLifecyclePatch.kt", false)
        listOf("classType = \"Lphr;\"", "name = \"i\"", "name = \"onStartInputView\"", "name = \"onUpdateSelection\"", "name = \"onWindowHidden\"")
            .forEach { assertTrue(target.contains(it)) }
        assertTrue(lifecycle.contains("SELECTION_HELPER_NAME") && lifecycle.contains("p0, p3, p4"))
        Files.list(repoPath("extensions/calculator/src/main/java/dev/jason/gboardpatches/extension/calculator")).use { files ->
            files.filter { Files.isRegularFile(it) }.forEach { file ->
                val contents = Files.readString(file, StandardCharsets.UTF_8)
                assertFalse(file.toString(), contents.contains("Lphr;") || contents.contains("onUpdateSelection"))
            }
        }
    }

    @Test
    fun runtimeAbiAndAdmissionContainTheCompleteLifecycle() {
        assertEquals(setOf("simple_calculator.lifecycle"), GboardTargetAdmission.admittedContributionIdsByFeature["simple_calculator"])
        assertEquals("(Ljava/lang/Object;)V", RuntimeAbiCatalog.abi(RuntimeCallId.CALCULATOR_RUNTIME_ON_INPUT_VIEW_STARTED).descriptor)
        assertTrue(RuntimeAbiCatalog.abi(RuntimeCallId.CALCULATOR_RUNTIME_ON_INPUT_VIEW_STARTED).owner.endsWith("/GboardCalculatorLifecycleRuntime;"))
        assertEquals("(Ljava/lang/Object;Landroid/view/View;II)V", RuntimeAbiCatalog.abi(RuntimeCallId.CALCULATOR_RUNTIME_ON_SELECTION_UPDATED).descriptor)
        assertEquals("()V", RuntimeAbiCatalog.abi(RuntimeCallId.CALCULATOR_RUNTIME_ON_INPUT_WINDOW_HIDDEN).descriptor)
    }

    @Test
    fun frameLayoutCompatibilityIsCheckedAtBuildTime() {
        val hierarchy = mapOf("Linput/View;" to "Lintermediate/View;", "Lintermediate/View;" to "Landroid/widget/FrameLayout;", "Lwrong/View;" to "Landroid/view/View;")
        assertTrue(isCalculatorHostCompatible("Linput/View;") { hierarchy[it] })
        assertFalse(isCalculatorHostCompatible("Lwrong/View;") { hierarchy[it] })
        assertFalse(isCalculatorHostCompatible("Lmissing/View;") { hierarchy[it] })
    }

    private companion object {
        const val BASE = "patches/src/main/kotlin/dev/jason/gboardpatches/patches/gboard/features/calculator/"
    }
}
