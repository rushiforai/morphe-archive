/*
 * Copyright 2026 Hushfacebook contributors
 * https://github.com/SysAdminDoc/Hushfacebook
 * Adapted for PDB's shared extension payload.
 */
package app.template

import com.android.tools.smali.dexlib2.Opcodes
import com.android.tools.smali.dexlib2.dexbacked.DexBackedDexFile
import com.android.tools.smali.dexlib2.iface.ClassDef
import java.nio.ByteBuffer

/** The extension DEX carried by the current patch resources, not merely its Java sources. */
internal object ExtensionDex {
    private const val PAYLOAD = "extensions/extension.mpe"

    private val dex: DexBackedDexFile by lazy {
        val bytes = ExtensionDex::class.java.classLoader.getResourceAsStream(PAYLOAD)?.use { it.readBytes() }
            ?: throw AssertionError("$PAYLOAD is not on the test classpath")
        DexBackedDexFile(Opcodes.getDefault(), ByteBuffer.wrap(bytes))
    }

    fun classDef(type: String): ClassDef =
        dex.classes.firstOrNull { it.type == type } ?: throw AssertionError("$PAYLOAD holds no $type")

    fun classes(): List<ClassDef> = dex.classes.toList()
}
