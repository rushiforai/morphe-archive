/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.patches.locket.camera

import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction11x
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction21c
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction35c
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableStringReference
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class LocketVideoUploadSizeTest {
    private fun block(mime: String = "video/mp4", uploadArgument: Int = 0, mimeRegister: Int = 7): List<Instruction> {
        val uri = "Landroid/net/Uri;"
        return listOf(
            ImmutableInstruction35c(Opcode.INVOKE_STATIC, 1, 5, 0, 0, 0, 0,
                ImmutableMethodReference(uri, "fromFile", listOf("Ljava/io/File;"), uri)),
            ImmutableInstruction11x(Opcode.MOVE_RESULT_OBJECT, 0),
            ImmutableInstruction21c(Opcode.CONST_STRING, mimeRegister, ImmutableStringReference(mime)),
            ImmutableInstruction35c(Opcode.INVOKE_VIRTUAL, 3, 3, uploadArgument, 5, 0, 0,
                ImmutableMethodReference("Ltest/Storage;", "enqueue", listOf(uri, "Ltest/Metadata;"), "Ltest/Task;")),
        )
    }

    @Test fun selectsOnlyTheFileUsedByTheMp4Upload() {
        assertEquals(0 to 5, localVideoUriCall(block()))
        assertNull(localVideoUriCall(block(mime = "image/jpeg")))
        assertNull(localVideoUriCall(block(uploadArgument = 1)))
        assertNull(localVideoUriCall(block(mimeRegister = 0)))
        assertNull(localVideoUriCall(block() + block()))
    }

    @Test fun photoRequiresTheSameEnqueueClientAndAnIntactPhotoUri() {
        val enqueue = ImmutableMethodReference("Ltest/Storage;", "enqueue",
            listOf("Landroid/net/Uri;", "Ltest/Metadata;"), "Ltest/Task;")
        assertEquals(0 to 5, localPhotoUriCall(block(mime = "image/webp"), enqueue))
        assertNull(localPhotoUriCall(block(), enqueue))
        assertNull(localPhotoUriCall(block(mime = "image/webp", mimeRegister = 0), enqueue))
        assertNull(localPhotoUriCall(block(mime = "image/webp", uploadArgument = 1), enqueue))
        val other = ImmutableMethodReference("Ltest/Storage;", "other", enqueue.parameterTypes, enqueue.returnType)
        assertNull(localPhotoUriCall(block(mime = "image/webp"), other))
    }

}
