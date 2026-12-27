package io.github.wunderwungiel.patches.niagara

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstructions
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.registersUsed
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

/**
 * The approach and the places to hook come from https://github.com/heval99/Heval-Morphe-Patches
 * (GPL-3.0, commit df4d1e3); rewritten for this build on 2026-12-24.
 */
internal object WeatherEdits {
    /**
     * On the fetch coroutine's first step, asks Open-Meteo before Niagara checks for an account. An answer
     * takes the place of the server's body, so Niagara parses, caches and reports errors as usual. Without an
     * answer or an account, Niagara gets the error for an unreachable server: it then waits for a connection and
     * retries, instead of waiting for the next refresh.
     */
    fun useOpenMeteo() {
        val matches = FetchWeatherFingerprint.instructionMatches
        val language = matches[2].fieldReference
        val locationType = matches[3].instruction.getReference<TypeReference>()
        val location = matches[4].fieldReference
        val step = matches[5]
        val repository = matches[6]
        val latitude = matches[7].fieldReference
        val longitude = matches[9].fieldReference
        val answer = matches[11].getInstruction<OneRegisterInstruction>().registerA
        val store = matches[12]
        val noAccountMessage = matches[14]
        val (error, code, none, message) = matches[16].instruction.registersUsed
        val coroutine = step.getInstruction<TwoRegisterInstruction>().registerB

        FetchWeatherFingerprint.method.apply {
            // throw new NoWeatherDataException(5, new ServerUnreachableException(3, null, null), null)
            // instead of NoWeatherDataException(6, null, "st missing").
            removeInstructions(noAccountMessage.index, 3)
            addInstructions(
                noAccountMessage.index,
                """
                    new-instance v$message, $SERVER_UNREACHABLE_TYPE
                    const/4 v$code, 0x3
                    invoke-direct { v$message, v$code, v$none, v$none }, $SERVER_UNREACHABLE_TYPE-><init>(ILjava/lang/String;Ljava/lang/Throwable;)V
                    const/4 v$code, 0x5
                    invoke-direct { v$error, v$code, v$message, v$none }, $NO_WEATHER_DATA_TYPE-><init>(ILjava/lang/Exception;Ljava/lang/String;)V
                """,
            )
            addInstructions(
                repository.index + 1,
                """
                    iget t0, v$coroutine, ${step.fieldReference}
                    if-nez t0, :original
                    iget-object t0, v$coroutine, $location
                    check-cast t0, $locationType
                    iget t1, t0, $latitude
                    iget t2, t0, $longitude
                    iget-object t3, v$coroutine, $language
                    check-cast t3, Ljava/lang/String;
                    invoke-static { t1, t2, t3 }, $RUNTIME_PACKAGE/OpenMeteo;->forecast(FFLjava/lang/String;)Ljava/lang/String;
                    move-result-object v$answer
                    if-nez v$answer, :store
                    :original
                    nop
                """,
                ExternalLabel("store", store.index),
            )
        }
    }

    /** Lets the helper change the OpenWeather intent just before Niagara starts it. */
    fun preferBreezy() {
        val launch = LongPressWeatherFingerprint.instructionMatches.last()
        val (intent, context) = launch.instruction.registersUsed
        LongPressWeatherFingerprint.method.addInstruction(
            launch.index,
            "invoke-static { v$intent, v$context }, " +
                "$RUNTIME_PACKAGE/WeatherApp;->preferBreezy(Landroid/content/Intent;Landroid/content/Context;)V",
        )
    }

    private const val SERVER_UNREACHABLE_TYPE = "Lbitpit/launcher/util/exception/ServerUnreachableException;"
}
