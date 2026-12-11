package local.dialer.callrecording

import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference

internal const val COUNTRY_DISABLED = "Call recording is disabled in the current country"
internal const val FEATURE_ENABLED = "Call recording is enabled by call_recording_audio system feature"
internal const val FLAG_DISABLED = "Call recording is disabled by the call recording flag"
internal const val AUDIO_FEATURE = "com.google.android.apps.dialer.call_recording_audio"
internal val GATE_PROVENANCE = setOf(
    "com/android/dialer/callrecording/impl/canrecord/CanRecord", "CanRecord.java", "canRecordCall",
)

internal fun Method.signature() = "$definingClass->$name(${parameterTypes.joinToString("")})$returnType"
internal fun Instruction.stringValue() = ((this as? ReferenceInstruction)?.reference as? StringReference)?.string
internal fun Method.exactStrings() = implementation?.instructions?.mapNotNull { it.stringValue() }?.toSet().orEmpty()
