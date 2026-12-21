package me.toidicakhia.patches.locket

import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction31i
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction35c
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction3rc
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction51l
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import me.toidicakhia.patches.locket.ui.findOledDarkLiteralIndices
import me.toidicakhia.patches.locket.ui.isDarkSurfaceLiteral
import me.toidicakhia.patches.locket.ui.isEligibleOledClass
import me.toidicakhia.patches.locket.ui.isLocketUiPackage
import me.toidicakhia.patches.locket.ui.locketOledBlackPatch

class LocketOledBlackPatchTest {
    private val composeColorRef = ImmutableMethodReference("Lzs2;", "d", listOf("J"), "J")
    private val unrelatedCallRef = ImmutableMethodReference("Ljava/lang/Math;", "max", listOf("J", "J"), "J")

    @Test
    fun `isDarkSurfaceLiteral matches opaque near-black neutral colors only`() {
        assertTrue(isDarkSurfaceLiteral(0x00000000_FF010101L))
        assertTrue(isDarkSurfaceLiteral(0x00000000_FF242424L))
        assertTrue(isDarkSurfaceLiteral(0x00000000_FF404040L))
        assertTrue(isDarkSurfaceLiteral(0x00000000_FF181410L))

        // Already pure black
        assertFalse(isDarkSurfaceLiteral(0x00000000_FF000000L))
        // Upper 32 bits non-zero
        assertFalse(isDarkSurfaceLiteral(0x00000001_FF242424L))
        // Non-opaque alpha
        assertFalse(isDarkSurfaceLiteral(0x00000000_80242424L))
        // Too bright
        assertFalse(isDarkSurfaceLiteral(0x00000000_FF414141L))
        // Too saturated (hi - lo > 0x10)
        assertFalse(isDarkSurfaceLiteral(0x00000000_FF301010L))
    }

    @Test
    fun `package scoping excludes third-party and platform libraries`() {
        val rejected = listOf("Lcom/google/android/gms/internal/Foo;", "Lcom/google/protobuf/WireFormat;",
            "Lokhttp3/internal/http2/Http2;", "Lio/sentry/SentryOptions;", "Lorg/bouncycastle/crypto/Foo;",
            "Landroidx/compose/ui/graphics/Color;", "Lkotlin/text/StringsKt;", "Lkotlinx/coroutines/Job;",
            "Landroid/graphics/Color;", "Lme/toidicakhia/extension/locket/ui/LocketOledTheme;",
            "Lcom/appsflyer/internal/AFa1ySDK;", "Lcom/amplitude/android/Configuration;",
            "Ljava/lang/Long;", "Ljavax/crypto/Cipher;")
        for (classType in rejected) {
            assertFalse(isEligibleOledClass(classType), "Expected third-party/platform class to be excluded: $classType")
        }

        assertTrue(isEligibleOledClass("Lcom/locket/ui/HomeScreen;"))
        assertTrue(isEligibleOledClass("Lcom/locket/app/MainActivity;"))
        assertTrue(isEligibleOledClass("Lej9;"))
        assertTrue(isLocketUiPackage("Lcom/locket/ui/ThemeKt;"))
        assertTrue(isLocketUiPackage("Lcom/locket/app/MainActivity;"))
        assertFalse(isLocketUiPackage("Lcom/locket/data/firebase/WidgetPushService;"))
    }

    @Test
    fun `findOledDarkLiteralIndices requires compose color factory outside Locket UI packages`() {
        val constDark = ImmutableInstruction51l(Opcode.CONST_WIDE, 0, 0x00000000_FF242424L)
        val constBright = ImmutableInstruction51l(Opcode.CONST_WIDE, 2, 0x00000000_FFFFFFFFL)
        val constNarrow = ImmutableInstruction31i(Opcode.CONST, 4, 0xFF242424.toInt())
        val callCompose = ImmutableInstruction35c(Opcode.INVOKE_STATIC, 2, 0, 1, 0, 0, 0, composeColorRef)
        val callComposeRange = ImmutableInstruction3rc(Opcode.INVOKE_STATIC_RANGE, 0, 2, composeColorRef)
        val callOther = ImmutableInstruction35c(Opcode.INVOKE_STATIC, 4, 0, 1, 2, 3, 0, unrelatedCallRef)

        // Third-party class ignored even if it calls Compose Color(J)
        assertEquals(emptyList(),
            findOledDarkLiteralIndices("Lcom/google/android/material/Colors;", listOf(constDark, callCompose)))
        assertEquals(emptyList(),
            findOledDarkLiteralIndices("Lokhttp3/internal/Frame;", listOf(constDark, callCompose)))
        assertEquals(emptyList(), findOledDarkLiteralIndices("Lio/sentry/Sentry;", listOf(constDark, callCompose)))

        // Obfuscated non-color method without Lzs2;->d(J)J must NOT be rewritten
        assertEquals(emptyList(), findOledDarkLiteralIndices("Labc;", listOf(constDark, callOther)))

        // Obfuscated method calling Lzs2;->d(J)J IS rewritten (only dark CONST_WIDE)
        assertEquals(listOf(0),
            findOledDarkLiteralIndices("Labc;", listOf(constDark, constBright, constNarrow, callCompose)))
        assertEquals(listOf(1), findOledDarkLiteralIndices("Labc;", listOf(constBright, constDark, callComposeRange)))

        // Locket UI package IS eligible directly
        assertEquals(listOf(0), findOledDarkLiteralIndices("Lcom/locket/ui/Palette;", listOf(constDark, constBright)))
        // Locket data/firebase package without Lzs2;->d(J)J is NOT rewritten
        assertEquals(emptyList(),
            findOledDarkLiteralIndices("Lcom/locket/data/firebase/WidgetPushService;", listOf(constDark, callOther)))

        // Patch metadata sanity
        assertEquals("Pure black for OLED screens", locketOledBlackPatch.name)
        assertFalse(locketOledBlackPatch.default)
    }
}
