/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.patches.netflix

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.zaxor.patches.netflix.shared.createNetflixBootstrap
import app.zaxor.patches.netflix.setup.rewriteNetflixManifest
import javax.xml.parsers.DocumentBuilderFactory
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.test.assertTrue
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class NetflixStartupTest {
    @Test fun `clone keeps external queries and original class identities`() {
        val xml = """<manifest xmlns:android="http://schemas.android.com/apk/res/android" package="com.example">
            <permission android:name="com.example.READ"/>
            <permission android:name="com.partner.PRIVATE"/>
            <uses-permission android:name="com.partner.PRIVATE"/>
            <uses-permission android:name="com.example.EXTERNAL"/>
            <queries><provider android:authorities="external.api"/></queries>
            <application android:name=".App" android:appComponentFactory="Factory" android:zygotePreloadName=".Preload">
                <provider android:name=".Files" android:authorities="com.example.files;legacy" android:readPermission="com.example.READ"/>
                <activity android:name="Main" android:parentActivityName=".Parent"/>
            </application></manifest>"""
        val doc = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(xml.byteInputStream())
        fun attr(tag: String, key: String, index: Int = 0) = doc.getElementsByTagName(tag).item(index)
            .attributes.getNamedItem("android:$key").nodeValue
        assertFailsWith<PatchException> { rewriteNetflixManifest(doc, "com.example") }
        assertFailsWith<PatchException> { rewriteNetflixManifest(doc, "com.bad-id") }
        rewriteNetflixManifest(doc, "com.clone")
        assertEquals("com.clone.com.partner.PRIVATE", attr("permission", "name", 1))
        assertEquals("com.clone.com.partner.PRIVATE", attr("uses-permission", "name"))
        assertEquals("com.example.EXTERNAL", attr("uses-permission", "name", 1))
        assertEquals("external.api", attr("provider", "authorities"))
        assertEquals("com.clone.files;com.clone.legacy", attr("provider", "authorities", 1))
        assertEquals("com.clone.READ", attr("provider", "readPermission", 1))
        assertEquals("com.example.Factory", attr("application", "appComponentFactory"))
        assertEquals("com.example.Preload", attr("application", "zygotePreloadName"))
        assertEquals("com.example.Parent", attr("activity", "parentActivityName"))
    }

    @Test fun `arm64 guard load segments support 16 KiB pages without writable executable mappings`() {
        val bytes = checkNotNull(javaClass.getResourceAsStream("/netflix/native/arm64-v8a/libkxguard.so")).use { it.readBytes() }
        val elf = ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN)
        assertEquals(2, elf.get(4).toInt())
        assertEquals(1, elf.get(5).toInt())
        val start = Math.toIntExact(elf.getLong(32))
        val stride = elf.getShort(54).toInt()
        var loads = 0
        repeat(elf.getShort(56).toInt()) { i ->
            val at = start + i * stride
            if (elf.getInt(at) != 1) return@repeat
            loads++
            assertTrue(elf.getLong(at + 48) >= 16384L)
            assertEquals(elf.getLong(at + 8) % 16384L, elf.getLong(at + 16) % 16384L)
            assertTrue((elf.getInt(at + 4) and 3) != 3)
        }
        assertTrue(loads > 0)
    }

    private fun application(body: String, registers: Int = 20) = ImmutableMethod(
        "Ltest/App;", "onCreate", emptyList(), "V", AccessFlags.PUBLIC.value,
        null, null, MutableMethodImplementation(registers),
    ).toMutable().apply { addInstructions(0, body.trimIndent()) }

    @Test fun `both range branches initialize after super without using host locals`() {
        val host = application("""
            const/4 v0, 0x0
            if-eqz v0, :normal
            invoke-super/range {p0 .. p0}, Ltest/Base;->onCreate()V
            return-void
            :normal
            const/4 v0, 0x2
            invoke-super/range {p0 .. p0}, Ltest/Base;->onCreate()V
            return-void
        """)
        val bootstrap = createNetflixBootstrap(host)
        assertEquals(listOf(Opcode.CONST_4, Opcode.IF_EQZ, Opcode.INVOKE_SUPER_RANGE, Opcode.INVOKE_STATIC_RANGE,
            Opcode.RETURN_VOID, Opcode.CONST_4, Opcode.INVOKE_SUPER_RANGE, Opcode.INVOKE_STATIC_RANGE,
            Opcode.RETURN_VOID), host.instructions.map { it.opcode })
        val calls = host.instructions.filter { it.opcode == Opcode.INVOKE_STATIC_RANGE }
        assertEquals(listOf(19, 19), calls.map { (it as RegisterRangeInstruction).startRegister })
        assertEquals(3, (bootstrap.instructions.first() as RegisterRangeInstruction).startRegister)
        assertEquals(4, bootstrap.implementation?.registerCount)
        assertEquals(listOf(Opcode.INVOKE_STATIC_RANGE, Opcode.RETURN_VOID), bootstrap.instructions.map { it.opcode })
    }

    @Test fun `compact super is supported and unrelated calls fail closed`() {
        val host = application("""
            invoke-super {p0}, Ltest/Base;->onCreate()V
            return-void
        """, registers = 2)
        createNetflixBootstrap(host)
        assertEquals(Opcode.INVOKE_STATIC_RANGE, host.instructions[1].opcode)
        val missing = application("""
            invoke-super/range {p0 .. p0}, Ltest/Base;->onStart()V
            return-void
        """)
        assertFailsWith<PatchException> { createNetflixBootstrap(missing) }
        assertEquals(2, missing.instructions.size)
    }
}
