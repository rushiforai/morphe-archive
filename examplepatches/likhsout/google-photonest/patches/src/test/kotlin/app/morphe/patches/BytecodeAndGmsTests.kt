package app.morphe.patches

import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableField.Companion.toMutable
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patches.all.misc.transformation.IMethodCall
import app.morphe.patches.all.misc.transformation.fromMethodReference
import app.morphe.patches.googlephotos.branding.customBrandingPatch
import app.morphe.patches.googlephotos.misc.backup.creationDownloaderPatch
import app.morphe.patches.googlephotos.misc.backup.dcimAndBackupControlPatch
import app.morphe.patches.googlephotos.misc.backup.timelineFilterPatch
import app.morphe.patches.googlephotos.misc.engine.aiModelSeederPatch
import app.morphe.patches.googlephotos.misc.engine.storyFontsAndMemoriesPatch
import app.morphe.patches.googlephotos.misc.extras.backupHealthPatch
import app.morphe.patches.googlephotos.misc.extras.fullSpeedNetworkPatch
import app.morphe.patches.googlephotos.misc.extras.libraryPowerPatch
import app.morphe.patches.googlephotos.misc.features.pixelXlBuildInfo
import app.morphe.patches.googlephotos.misc.features.spoofFeaturesPatch
import app.morphe.patches.googlephotos.misc.flags.floatingTabBarPatch
import app.morphe.patches.googlephotos.misc.flags.phenotypeFlagsPatch
import app.morphe.patches.googlephotos.misc.flags.settingsPatch
import app.morphe.patches.googlephotos.misc.flags.toolkitBindingsPatch
import app.morphe.patches.googlephotos.misc.gms.findDeadLowRegistersAt
import app.morphe.patches.googlephotos.misc.gms.gmsCoreSupportPatch
import app.morphe.patches.googlephotos.misc.privacy.photosPrivacyPatch
import app.morphe.patches.googlephotos.misc.privacy.photosTelemetryPatch
import app.morphe.patches.googlephotos.misc.theme.amoledDarkThemePatch
import app.morphe.patches.googlephotos.misc.usbscanner.usbMediaScannerPatch
import app.morphe.patches.shared.misc.hex.Replacement
import app.morphe.util.ReturnVoidSafety
import app.morphe.util.cloneMutable
import app.morphe.util.containsLiteralInstruction
import app.morphe.util.indexOfFirstLiteralInstruction
import app.morphe.util.injectHideViewCall
import app.morphe.util.insertLiteralOverride
import app.morphe.util.removeFlags
import app.morphe.util.returnEarly
import app.morphe.util.returnLate
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction35c
import com.android.tools.smali.dexlib2.immutable.ImmutableExceptionHandler
import com.android.tools.smali.dexlib2.immutable.ImmutableField
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import com.android.tools.smali.dexlib2.immutable.ImmutableTryBlock
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction10t
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction10x
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction11n
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction11x
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction21c
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction21t
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction22c
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction23x
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction31i
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction31t
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction35c
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction3rc
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutablePackedSwitchPayload
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableSwitchElement
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableFieldReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class BytecodeAndGmsTests {

    private fun makeMethod(
        returnType: String,
        registerCount: Int,
        insns: List<com.android.tools.smali.dexlib2.iface.instruction.Instruction>,
        tryBlocks: List<ImmutableTryBlock> = emptyList(),
    ) = ImmutableMethod(
        "LTest;",
        "target",
        listOf(ImmutableMethodParameter("I", null, null)),
        returnType,
        AccessFlags.PUBLIC.value,
        null,
        null,
        ImmutableMethodImplementation(registerCount, insns, tryBlocks, null),
    ).toMutable()

    @Test
    fun `HexPatch Replacement rejects oversized replacement and pads shorter bytes`() {
        assertThrows(IllegalArgumentException::class.java) {
            Replacement(byteArrayOf(1, 2), byteArrayOf(1, 2, 3), "lib/arm64-v8a/libx.so")
        }
        val valid = Replacement(byteArrayOf(10, 20, 30, 40), byteArrayOf(99, 100), "lib/arm64-v8a/libx.so")
        assertArrayEquals(byteArrayOf(99, 100, 0, 0), valid.replacementBytesPadded)
    }

    @Test
    fun `injectHideViewCall uses invoke-static range for registers 16 and above`() {
        val method = makeMethod(
            "V",
            20,
            listOf(ImmutableInstruction10x(Opcode.RETURN_VOID)),
        )
        method.injectHideViewCall(0, 18, "LHelper;", "hide")
        assertEquals(Opcode.INVOKE_STATIC_RANGE, method.instructions.first().opcode)

        val lowMethod = makeMethod(
            "V",
            8,
            listOf(ImmutableInstruction10x(Opcode.RETURN_VOID)),
        )
        lowMethod.injectHideViewCall(0, 5, "LHelper;", "hide")
        assertEquals(Opcode.INVOKE_STATIC, lowMethod.instructions.first().opcode)
    }

    @Test
    fun `returnEarly enforces return types and escapes string literals`() {
        val voidNull = makeMethod("[I", 2, listOf(ImmutableInstruction10x(Opcode.RETURN_VOID)))
        voidNull.returnEarly(null as Void?)
        assertEquals(Opcode.RETURN_OBJECT, voidNull.instructions[1].opcode)

        val intRejectsNull = makeMethod("I", 2, listOf(ImmutableInstruction10x(Opcode.RETURN_VOID)))
        assertThrows(IllegalStateException::class.java) {
            intRejectsNull.returnEarly(null as Void?)
        }

        val dblMethod = makeMethod("D", 4, listOf(ImmutableInstruction10x(Opcode.RETURN_VOID)))
        dblMethod.returnEarly(3.5)
        assertEquals(Opcode.RETURN_WIDE, dblMethod.instructions[1].opcode)

        val strMethod = makeMethod("Ljava/lang/String;", 2, listOf(ImmutableInstruction10x(Opcode.RETURN_VOID)))
        strMethod.returnEarly("a\"b\\c\nd")
        assertEquals(Opcode.CONST_STRING, strMethod.instructions[0].opcode)
        assertEquals(Opcode.RETURN_OBJECT, strMethod.instructions[1].opcode)
    }

    @Test
    fun `MutableField removeFlags strips multiple flags via bitwise OR`() {
        val field = ImmutableField(
            "LTest;",
            "f",
            "I",
            AccessFlags.PRIVATE.value or AccessFlags.FINAL.value or AccessFlags.STATIC.value,
            null,
            null,
            null,
        ).toMutable()

        field.removeFlags(AccessFlags.PRIVATE, AccessFlags.FINAL)
        assertFalse(AccessFlags.PRIVATE.isSet(field.accessFlags))
        assertFalse(AccessFlags.FINAL.isSet(field.accessFlags))
        assertTrue(AccessFlags.STATIC.isSet(field.accessFlags))
    }

    @Test
    fun `findDeadLowRegistersAt respects branches catch handlers and wide pairs`() {
        // Code layout (pc offsets):
        // 0 (pc=0): nop                   [1 cu]
        // 1 (pc=1): if-eqz v0, +4 (->pc=5)[2 cu] -> reads v0
        // 2 (pc=3): const/4 v1, 0         [1 cu] -> overwrites v1 (def v1)
        // 3 (pc=4): return v1             [1 cu] -> reads v1
        // 4 (pc=5): add-long v2, v2, v4   [2 cu] -> catch block target reads v2,v3 & v4,v5!
        // 5 (pc=7): return v2             [1 cu]
        val insns = listOf(
            ImmutableInstruction10x(Opcode.NOP),
            ImmutableInstruction21t(Opcode.IF_EQZ, 0, 4), // 2 codeUnits -> pc=1 + 4 = pc=5 (idx 4)
            ImmutableInstruction11n(Opcode.CONST_4, 1, 0),
            ImmutableInstruction11x(Opcode.RETURN, 1),
            ImmutableInstruction23x(Opcode.ADD_LONG, 2, 2, 4),
            ImmutableInstruction11x(Opcode.RETURN, 2),
        )
        val tryBlock = ImmutableTryBlock(1, 4, listOf(ImmutableExceptionHandler("Ljava/lang/Throwable;", 5)))
        val impl = ImmutableMethodImplementation(18, insns, listOf(tryBlock), null)

        val deadAtIf = findDeadLowRegistersAt(impl, 1)
        assertFalse("v0 read by if-eqz must be live", 0 in deadAtIf)
        assertTrue("v1 is redefined before use so must be dead at startIndex=1", 1 in deadAtIf)
        assertFalse("v2 read on branch/catch path must be live", 2 in deadAtIf)
        assertFalse("v3 is upper half of wide v2 and must be live", 3 in deadAtIf)
        assertFalse("v4 read by add-long must be live", 4 in deadAtIf)
        assertFalse("v5 is upper half of wide v4 and must be live", 5 in deadAtIf)
        assertTrue("unused low register v6 must be dead", 6 in deadAtIf)
        assertTrue("high registers >= 16 must never be returned", deadAtIf.all { it in 0..15 })
    }

    @Test
    fun `findDeadLowRegistersAt preserves catch-live registers across throwing instructions and handles loops and switches`() {
        // 1. Throwing instruction inside try-block:
        // pc=0: nop
        // pc=1: iget-object v1, v0, LTest;->f:Ljava/lang/Object; (inside try [1..3), defs v1 on normal exit ONLY)
        // pc=3: return-void
        // pc=4: return-object v1 (catch handler target reads v1 — if iget-object throws, v1 still holds pre-call value!)
        val fieldRef = ImmutableFieldReference("LTest;", "f", "Ljava/lang/Object;")
        val tryInsns = listOf(
            ImmutableInstruction10x(Opcode.NOP),
            ImmutableInstruction22c(Opcode.IGET_OBJECT, 1, 0, fieldRef),
            ImmutableInstruction10x(Opcode.RETURN_VOID),
            ImmutableInstruction11x(Opcode.RETURN_OBJECT, 1),
        )
        val tryBlock = ImmutableTryBlock(1, 2, listOf(ImmutableExceptionHandler("Ljava/lang/Throwable;", 4)))
        val tryImpl = ImmutableMethodImplementation(4, tryInsns, listOf(tryBlock), null)
        val deadAtTry = findDeadLowRegistersAt(tryImpl, 1)
        assertFalse("v1 read by catch handler must stay live at throwing iget-object", 1 in deadAtTry)
        assertFalse("v0 read by iget-object must stay live", 0 in deadAtTry)
        assertTrue("v2 unused must be dead (and registerCount < 16 respected)", deadAtTry == listOf(2, 3))

        // 2. Out-of-bounds startIndex returns emptyList
        assertTrue(findDeadLowRegistersAt(tryImpl, -1).isEmpty())
        assertTrue(findDeadLowRegistersAt(tryImpl, 99).isEmpty())

        // 3. Loop back-edge & PACKED_SWITCH:
        // 0 (pc=0): const/4 v0, 0           [1 cu]
        // 1 (pc=1): packed-switch v0, +5 (->pc=6) [3 cu]
        // 2 (pc=4): goto -4 (->pc=0)         [1 cu] -> back-edge to 0, where switch target or loop reads v2
        // 3 (pc=5): return v2                [1 cu] -> switch target (offset 5 - 1 = +4) reads v2
        // 4 (pc=6): packed-switch-payload    [7 cu] -> case 0 -> offset +4 (pc=1+4=5)
        val switchPayload = ImmutablePackedSwitchPayload(
            listOf(ImmutableSwitchElement(0, 4)),
        )
        val switchInsns = listOf(
            ImmutableInstruction11n(Opcode.CONST_4, 0, 0),
            ImmutableInstruction31t(Opcode.PACKED_SWITCH, 0, 5),
            ImmutableInstruction10t(Opcode.GOTO, -4),
            ImmutableInstruction11x(Opcode.RETURN, 2),
            switchPayload,
        )
        val switchImpl = ImmutableMethodImplementation(4, switchInsns, emptyList(), null)
        val deadAtSwitch = findDeadLowRegistersAt(switchImpl, 1)
        assertFalse("v2 read on packed-switch target must be live", 2 in deadAtSwitch)
        assertTrue("v3 unused in switch method must be dead", 3 in deadAtSwitch)
    }

    @Test
    fun `HexPatch Replacement string pattern constructor and replacePattern work and fail when missing`() {
        @Suppress("DEPRECATION")
        val rep = Replacement("de ad be ef", "ca fe", "lib/arm64-v8a/libfoo.so")
        val haystack = byteArrayOf(0x01, 0x02, 0xDE.toByte(), 0xAD.toByte(), 0xBE.toByte(), 0xEF.toByte(), 0x7F)
        rep.replacePattern(haystack)
        assertArrayEquals(
            byteArrayOf(0x01, 0x02, 0xCA.toByte(), 0xFE.toByte(), 0x00, 0x00, 0x7F),
            haystack,
        )

        assertThrows(PatchException::class.java) {
            rep.replacePattern(byteArrayOf(0x01, 0x02, 0x03))
        }
        assertThrows(PatchException::class.java) {
            @Suppress("DEPRECATION")
            Replacement("zz", "00", "lib/x.so")
        }
    }

    @Test
    fun `BytecodeUtils returnEarly and returnLate cover primitive types and empty removeFlags`() {
        val voidMethod = makeMethod("V", 2, listOf(ImmutableInstruction10x(Opcode.NOP)))
        voidMethod.returnEarly()
        assertEquals(Opcode.RETURN_VOID, voidMethod.instructions.first().opcode)

        val boolMethod = makeMethod("Z", 2, listOf(ImmutableInstruction10x(Opcode.RETURN_VOID)))
        boolMethod.returnEarly(true)
        assertEquals(Opcode.CONST_4, boolMethod.instructions[0].opcode)
        assertEquals(Opcode.RETURN, boolMethod.instructions[1].opcode)

        val floatMethod = makeMethod("F", 2, listOf(ImmutableInstruction10x(Opcode.RETURN_VOID)))
        floatMethod.returnEarly(1.5f)
        assertEquals(Opcode.CONST, floatMethod.instructions[0].opcode)
        assertEquals(Opcode.RETURN, floatMethod.instructions[1].opcode)

        val intLate = makeMethod(
            "I",
            2,
            listOf(
                ImmutableInstruction11n(Opcode.CONST_4, 0, 1),
                ImmutableInstruction11x(Opcode.RETURN, 0),
            ),
        )
        intLate.returnLate(42)
        assertEquals(Opcode.CONST_4, intLate.instructions[0].opcode)
        assertEquals(Opcode.CONST, intLate.instructions[1].opcode)
        assertEquals(Opcode.RETURN, intLate.instructions[2].opcode)

        val emptyFlagsField = ImmutableField(
            "LTest;",
            "f2",
            "I",
            AccessFlags.PUBLIC.value,
            null,
            null,
            null,
        ).toMutable()
        emptyFlagsField.removeFlags()
        assertEquals(AccessFlags.PUBLIC.value, emptyFlagsField.accessFlags)
    }

    @Test
    fun `BytecodeUtils literal lookup override and cloneMutable additionalRegisters`() {
        val targetCall = ImmutableMethodReference("LFoo;", "check", emptyList(), "Z")
        val method = makeMethod(
            "Z",
            6,
            listOf(
                ImmutableInstruction31i(Opcode.CONST, 0, 45678901),
                ImmutableInstruction35c(Opcode.INVOKE_STATIC, 0, 0, 0, 0, 0, 0, targetCall),
                ImmutableInstruction11x(Opcode.MOVE_RESULT, 1),
                ImmutableInstruction11x(Opcode.RETURN, 1),
            ),
        )
        assertTrue(method.containsLiteralInstruction(45678901L))
        assertEquals(0, method.indexOfFirstLiteralInstruction(45678901L))
        method.insertLiteralOverride(45678901L, true)
        assertEquals(Opcode.CONST, method.instructions[3].opcode)
        assertEquals(1, (method.instructions[3] as OneRegisterInstruction).registerA)

        // Instance method with (I, J)V and 4 original registers -> +3 additionalRegisters shifts parameter copy moves
        val orig = ImmutableMethod(
            "LTest;",
            "instanceWork",
            listOf(
                ImmutableMethodParameter("I", null, null),
                ImmutableMethodParameter("J", null, null),
            ),
            "V",
            AccessFlags.PUBLIC.value,
            null,
            null,
            ImmutableMethodImplementation(4, listOf(ImmutableInstruction10x(Opcode.RETURN_VOID)), null, null),
        )
        val cloned = orig.cloneMutable(additionalRegisters = 3)
        assertEquals(7, cloned.implementation!!.registerCount)
        assertEquals(Opcode.MOVE_OBJECT_FROM16, cloned.instructions[0].opcode)
        assertEquals(Opcode.MOVE_FROM16, cloned.instructions[1].opcode)
        assertEquals(Opcode.MOVE_WIDE_FROM16, cloned.instructions[2].opcode)
        assertEquals(Opcode.RETURN_VOID, cloned.instructions[3].opcode)
    }

    private enum class SampleMethodCall(
        override val definedClassName: String,
        override val methodName: String,
        override val methodParams: Array<String>,
        override val returnType: String,
    ) : IMethodCall {
        SET_FLAGS("Landroid/view/Window;", "setFlags", arrayOf("I", "I"), "V"),
    }

    @Test
    fun `MethodCall fromMethodReference and replaceInvokeVirtualWithExtension rewrite 35c call`() {
        val windowSetFlags = ImmutableMethodReference(
            "Landroid/view/Window;",
            "setFlags",
            listOf("I", "I"),
            "V",
        )
        val matched = fromMethodReference<SampleMethodCall>(windowSetFlags)
        assertNotNull(matched)

        val otherRef = ImmutableMethodReference("Landroid/view/Window;", "other", emptyList(), "V")
        assertNull(fromMethodReference<SampleMethodCall>(otherRef))

        val invoke35c = ImmutableInstruction35c(Opcode.INVOKE_VIRTUAL, 3, 0, 1, 2, 0, 0, windowSetFlags)
        val method = makeMethod("V", 4, listOf(invoke35c, ImmutableInstruction10x(Opcode.RETURN_VOID)))
        matched!!.replaceInvokeVirtualWithExtension("LExt;", method, method.instructions[0] as Instruction35c, 0)
        assertEquals(Opcode.INVOKE_STATIC, method.instructions[0].opcode)
        val rewrittenRef = (method.instructions[0] as Instruction35c).reference as MethodReference
        assertEquals("LExt;", rewrittenRef.definingClass)
        assertEquals(listOf("Landroid/view/Window;", "I", "I"), rewrittenRef.parameterTypes.map { it.toString() })
    }

    @Test
    fun `SpoofBuildInfoPatch defines expected Pixel XL build profile`() {
        assertEquals("google", pixelXlBuildInfo.brand)
        assertEquals("Google", pixelXlBuildInfo.manufacturer)
        assertEquals("marlin", pixelXlBuildInfo.device)
        assertEquals("Pixel XL", pixelXlBuildInfo.model)
    }

    @Test
    fun `Unbundled patches expose expected names defaults options and dependencies`() {
        val patches = listOf(
            gmsCoreSupportPatch,
            amoledDarkThemePatch,
            customBrandingPatch,
            settingsPatch,
            phenotypeFlagsPatch,
            floatingTabBarPatch,
            dcimAndBackupControlPatch,
            timelineFilterPatch,
            creationDownloaderPatch,
            aiModelSeederPatch,
            storyFontsAndMemoriesPatch,
            spoofFeaturesPatch,
            toolkitBindingsPatch,
            photosPrivacyPatch,
            photosTelemetryPatch,
            usbMediaScannerPatch,
        )
        assertEquals(16, patches.size)
        assertEquals(16, patches.map { it.name }.toSet().size)

        val extraPatches = listOf(fullSpeedNetworkPatch, backupHealthPatch, libraryPowerPatch)
        assertEquals(3, extraPatches.size)
        assertEquals(3, extraPatches.map { it.name }.toSet().size)
        extraPatches.forEach { patch ->
            assertFalse("Expected ${patch.name} default=false", patch.default)
        }

        // Every patch defaults to true except opt-in Custom branding and Auto-download AI models
        assertFalse(customBrandingPatch.default)
        assertFalse(aiModelSeederPatch.default)
        patches.filter { it !== customBrandingPatch && it !== aiModelSeederPatch }.forEach { patch ->
            assertTrue("Expected ${patch.name} default=true", patch.default)
        }

        // Standalone patches do not pull in Morphe settings
        assertFalse(settingsPatch in spoofFeaturesPatch.dependencies)
        assertFalse(settingsPatch in gmsCoreSupportPatch.dependencies)
        assertFalse(settingsPatch in dcimAndBackupControlPatch.dependencies)
        assertFalse(settingsPatch in storyFontsAndMemoriesPatch.dependencies)
        assertFalse(settingsPatch in floatingTabBarPatch.dependencies)

        val profileOption = spoofFeaturesPatch.options["default-profile"]
        assertNotNull(profileOption)
        assertEquals("hybrid-4k-ai", profileOption.default)
        assertEquals(
            setOf("auto", "hybrid-4k-ai", "pixel-xl", "pixel-5", "original"),
            profileOption.values?.values?.toSet(),
        )

        // Custom branding offers two icon styles; Photonest Original is the default
        val iconStyleOption = customBrandingPatch.options["icon-style"]
        assertNotNull(iconStyleOption)
        assertEquals("photonest", iconStyleOption.default)
        assertEquals(setOf("photonest", "morphe"), iconStyleOption.values?.values?.toSet())
        listOf("", "photonest/").forEach { style ->
            listOf("mdpi", "hdpi", "xhdpi", "xxhdpi", "xxxhdpi").forEach { d ->
                val res = "app/morphe/patches/googlephotos/branding/${style}mipmap-$d/adaptiveproduct_photos_2025_foreground_color_108.png"
                assertNotNull("Missing $res", javaClass.classLoader.getResource(res))
            }
        }

        // Package name option lives on MicroG support (not Custom branding)
        assertFalse("package-name" in customBrandingPatch.options)
        val pkgOption = gmsCoreSupportPatch.options["package-name"]
        assertNotNull(pkgOption)
        assertEquals("app.morphe.android.apps.photos", pkgOption.default)
        assertEquals(
            setOf(
                "app.morphe.android.apps.photos",
                "com.google.android.apps.photos",
                "app.morphe.android.apps.photos.clone",
            ),
            pkgOption.values?.values?.toSet(),
        )
        // Free-text override: no presets, empty by default so the preset stays in charge
        val customPkgOption = gmsCoreSupportPatch.options["custom-package-name"]
        assertNotNull(customPkgOption)
        assertEquals("", customPkgOption.default)
        assertNull(customPkgOption.values)

        // GMS / MicroG provider selection defaults to legacy app.revanced and supports Morphe MicroG 8.0+ (app.morphe)
        val gmsProviderOpt = gmsCoreSupportPatch.options["gms-provider"]
        assertNotNull(gmsProviderOpt)
        assertEquals("app.revanced", gmsProviderOpt.default)
        assertEquals(setOf("app.revanced", "app.morphe"), gmsProviderOpt.values?.values?.toSet())

        // Auto-download AI models exposes bypass-auto-download option defaulting to false
        assertEquals("Auto-download AI models", aiModelSeederPatch.name)
        val aiBypassOpt = aiModelSeederPatch.options["bypass-auto-download"]
        assertNotNull(aiBypassOpt)
        assertEquals(false, aiBypassOpt.default)

        // Floating tab bar exposes default-mode option defaulting to stock
        val barModeOpt = floatingTabBarPatch.options["default-mode"]
        assertNotNull(barModeOpt)
        assertEquals("stock", barModeOpt.default)
        assertEquals(
            setOf("stock", "compact", "icon_only"),
            barModeOpt.values?.values?.toSet(),
        )

        // Phenotype flag manager defaults to applying curated presets on startup (opt-out)
        val curatedOpt = phenotypeFlagsPatch.options["apply-curated-presets"]
        assertNotNull(curatedOpt)
        assertEquals(true, curatedOpt.default)

        // DCIM & backup folder control includes Upload photos only (toggle-off) and Decouple DCIM folders (true)
        val decoupleDcimOpt = dcimAndBackupControlPatch.options["decouple-dcim"]
        assertNotNull(decoupleDcimOpt)
        assertEquals(true, decoupleDcimOpt.default)

        val photosOnlyOpt = dcimAndBackupControlPatch.options["photos-only-backup"]
        assertNotNull(photosOnlyOpt)
        assertEquals("toggle-off", photosOnlyOpt.default)
        assertEquals(
            setOf("toggle-off", "toggle-on", "disabled"),
            photosOnlyOpt.values?.values?.toSet(),
        )

        // UI/settings patches depend on Morphe settings
        val settingsDependents = listOf(
            phenotypeFlagsPatch,
            timelineFilterPatch,
            creationDownloaderPatch,
            aiModelSeederPatch,
            toolkitBindingsPatch,
            photosPrivacyPatch,
            usbMediaScannerPatch,
        )
        settingsDependents.forEach { patch ->
            assertTrue("Expected ${patch.name} to depend on Morphe settings", settingsPatch in patch.dependencies)
        }
    }

    @Test
    fun `ReturnVoidSafety detects clobbered parameter registers at return sites`() {
        // Instance method: 3 locals (v0..v2) + 2 params (p0=v3, p1=v4) => registerCount=5
        // p1 (v4) is overwritten with const/4 before RETURN_VOID at index 1.
        val clobbered = makeMethod(
            "V",
            5,
            listOf(
                ImmutableInstruction11n(Opcode.CONST_4, 4, 0),
                ImmutableInstruction10x(Opcode.RETURN_VOID),
            ),
        )
        assertFalse(ReturnVoidSafety.isParameterSafeAt(clobbered, 1, 1))
        assertTrue(ReturnVoidSafety.isParameterSafeAt(clobbered, 1, 0))
        assertTrue(ReturnVoidSafety.findSafeReturnIndices(clobbered, Opcode.RETURN_VOID, 1).isEmpty())
        assertEquals(listOf(1), ReturnVoidSafety.findSafeReturnIndices(clobbered, Opcode.RETURN_VOID, 0))

        // Clean method: only touches v0 before RETURN_VOID
        val clean = makeMethod(
            "V",
            5,
            listOf(
                ImmutableInstruction11n(Opcode.CONST_4, 0, 1),
                ImmutableInstruction10x(Opcode.RETURN_VOID),
            ),
        )
        assertTrue(ReturnVoidSafety.isParameterSafeAt(clean, 1, 1))
        assertEquals(listOf(1), ReturnVoidSafety.findSafeReturnIndices(clean, Opcode.RETURN_VOID, 1))

        // Wide register clobber at v3 (p0=v3, p1=v4) via CONST_WIDE_16/CONST_4 on v3 also clobbers v4 if wide!
        val wideClobbered = makeMethod(
            "V",
            5,
            listOf(
                com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction21s(Opcode.CONST_WIDE_16, 3, 0),
                ImmutableInstruction10x(Opcode.RETURN_VOID),
            ),
        )
        assertFalse(ReturnVoidSafety.isParameterSafeAt(wideClobbered, 1, 1))
    }
}
