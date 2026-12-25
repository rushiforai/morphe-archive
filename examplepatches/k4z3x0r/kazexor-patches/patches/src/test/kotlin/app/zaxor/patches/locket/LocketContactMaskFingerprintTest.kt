/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.patches.locket

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.zaxor.patches.locket.privacy.findContactRenderCalls
import app.zaxor.patches.locket.privacy.resolveContactRowFields
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableFieldReference
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull

class LocketContactMaskFingerprintTest {
    private val row = "Lfixture/ui/ProfileRow;"
    private val phone = ImmutableFieldReference(row, "PHONE_ITEM", row)
    private val email = ImmutableFieldReference(row, "EMAIL_ITEM", row)
    private val renderer = "Lfixture/ui/Profile;->render(${row}IFFLkotlin/jvm/functions/Function1;Ljava/lang/String;Ljava/lang/String;JZZLfixture/ui/Compose;II)V"

    private fun method(owner: String, name: String, returns: String, body: String) = ImmutableMethod(
        owner, name, emptyList(), returns, AccessFlags.STATIC.value, null, null, MutableMethodImplementation(24),
    ).toMutable().apply { addInstructions(0, body.trimIndent()) }

    @Test fun `selects the exact enum stores`() {
        val init = method(row, "<clinit>", "V", """
            const-string v1, "PHONE"
            invoke-direct {v0, v1, v2, v3}, $row-><init>(Ljava/lang/String;II)V
            sput-object v0, $row->PHONE_ITEM:$row
            const-string v1, "EMAIL"
            invoke-direct {v0, v1, v2, v3}, $row-><init>(Ljava/lang/String;II)V
            sput-object v0, $row->EMAIL_ITEM:$row
            return-void
        """)
        assertEquals(phone to email, resolveContactRowFields(init))
    }

    @Test fun `requires both distinct display sources passed to the same renderer`() {
        val calls = assertNotNull(findContactRenderCalls(render(), phone to email))
        assertEquals(listOf(8, 8), calls.map { it.first })
        assertEquals(listOf("number", "email"), calls.map { it.source.name })
        assertNull(findContactRenderCalls(render(emailSource = "number"), phone to email))
        assertNull(findContactRenderCalls(render(emailCall = renderer.replace("->render(", "->another(")), phone to email))
        assertNull(findContactRenderCalls(render(branch = "goto :phoneCall"), phone to email))
    }

    private fun render(branch: String = "nop", emailSource: String = "email", emailCall: String = renderer) = method(
        "Lfixture/ui/ProfileLambda;", "invoke", "Ljava/lang/Object;", """
            $branch
            sget-object v8, $row->PHONE_ITEM:$row
            iget-object v6, v7, Lfixture/Account;->number:Ljava/lang/String;
            move-object v13, v6
            :phoneCall
            invoke-static/range {v8 .. v21}, $renderer
            sget-object v8, $row->EMAIL_ITEM:$row
            iget-object v6, v7, Lfixture/Account;->$emailSource:Ljava/lang/String;
            move-object v13, v6
            invoke-static/range {v8 .. v21}, $emailCall
            return-object v0
        """,
    )
}
