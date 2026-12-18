/*
 * Copyright (C) 2026 Wagg13
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.gpsspeedometer

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import org.w3c.dom.Element

private const val MAIN_ACTIVITY = "Lcom/wissemspeed/MainActivity;"

// O Android atual recusa instalar apps com alvo abaixo do SDK 24 (o original é 19). Subir o alvo
// para 34 obriga o app a cumprir regras novas, e cada linha abaixo cobre uma delas.
private val gpsSpeedometerManifestPatch = resourcePatch {
    compatibleWith(GPS_SPEEDOMETER_COMPATIBILITY)

    execute {
        document("AndroidManifest.xml").use { document ->
            val manifest = document.documentElement

            // Alvo 34 (o mínimo 8 continua igual, o código novo só roda no Android 6+).
            val usesSdk = document.getElementsByTagName("uses-sdk").item(0) as? Element
                ?: throw PatchException("uses-sdk não encontrado no manifesto")
            usesSdk.setAttribute("android:targetSdkVersion", "34")

            // Android 12+ exige pedir a localização aproximada junto com a precisa.
            val coarse = document.createElement("uses-permission")
            coarse.setAttribute("android:name", "android.permission.ACCESS_COARSE_LOCATION")
            manifest.insertBefore(coarse, manifest.firstChild)

            // Android 11+: sem isto o app não enxerga o motor de voz (TextToSpeech) do aparelho.
            val queries = document.createElement("queries")
            val intent = document.createElement("intent")
            val action = document.createElement("action")
            action.setAttribute("android:name", "android.intent.action.TTS_SERVICE")
            intent.appendChild(action)
            queries.appendChild(intent)
            manifest.insertBefore(queries, document.getElementsByTagName("application").item(0))

            // Android 9+ tirou a biblioteca HTTP antiga do Apache; o Google Analytics antigo
            // embutido no app ainda a usa e derrubaria o app sem esta linha.
            val application = document.getElementsByTagName("application").item(0) as Element
            val legacyHttp = document.createElement("uses-library")
            legacyHttp.setAttribute("android:name", "org.apache.http.legacy")
            legacyHttp.setAttribute("android:required", "false")
            application.insertBefore(legacyHttp, application.firstChild)

            // Alvo 31+: toda tela com intent-filter precisa declarar exported, senão não instala.
            val activities = document.getElementsByTagName("activity")
            for (i in 0 until activities.length) {
                val activity = activities.item(i) as Element
                if (activity.getAttribute("android:name") == "com.wissemspeed.MainActivity") {
                    activity.setAttribute("android:exported", "true")
                }
            }
        }
    }
}

@Suppress("unused")
val gpsSpeedometerModernizePatch = bytecodePatch(
    name = "Make it work on new Android",
    description = "Lets the app install and run on Android 16 and newer. Asks for location permission when it opens.",
    default = true,
) {
    compatibleWith(GPS_SPEEDOMETER_COMPATIBILITY)

    dependsOn(gpsSpeedometerManifestPatch)

    execute {
        val onCreate = MainActivityOnCreateFingerprint.method

        // Com alvo 23+ o app precisa PEDIR a permissão de localização em tempo de execução; do
        // contrário requestLocationUpdates lança SecurityException e o app fecha ao abrir.
        val instructions = onCreate.implementation!!.instructions.toList()
        val requestIndex = instructions.indexOfFirst {
            val ref = (it as? ReferenceInstruction)?.reference as? MethodReference
            ref != null && ref.name == "requestLocationUpdates" &&
                ref.definingClass == "Landroid/location/LocationManager;"
        }
        if (requestIndex < 0) throw PatchException("requestLocationUpdates não encontrado em MainActivity.onCreate")

        // Capturados ANTES de inserir: um aponta para a chamada original (caminho com permissão)
        // e o outro para a instrução seguinte (caminho que pula a chamada).
        val callOriginal = onCreate.getInstruction(requestIndex)
        val afterCall = onCreate.getInstruction(requestIndex + 1)

        // v6/v7/v9 estão livres aqui (adRequest, adView e SaveRecords já foram usados).
        // Android < 6 (SDK_INT < 23) segue direto para a chamada original, como antes.
        onCreate.addInstructionsWithLabels(
            requestIndex,
            """
                sget v6, Landroid/os/Build${'$'}VERSION;->SDK_INT:I
                const/16 v7, 0x17
                if-lt v6, v7, :perm_ok
                const-string v6, "android.permission.ACCESS_FINE_LOCATION"
                invoke-virtual {p0, v6}, $MAIN_ACTIVITY->checkSelfPermission(Ljava/lang/String;)I
                move-result v6
                if-eqz v6, :perm_ok
                const/4 v6, 0x2
                new-array v6, v6, [Ljava/lang/String;
                const/4 v7, 0x0
                const-string v9, "android.permission.ACCESS_FINE_LOCATION"
                aput-object v9, v6, v7
                const/4 v7, 0x1
                const-string v9, "android.permission.ACCESS_COARSE_LOCATION"
                aput-object v9, v6, v7
                invoke-virtual {p0, v6, v7}, $MAIN_ACTIVITY->requestPermissions([Ljava/lang/String;I)V
                goto :perm_done
            """,
            ExternalLabel("perm_ok", callOriginal),
            ExternalLabel("perm_done", afterCall),
        )

        // Resposta do pedido: se a localização precisa foi liberada, reabre a tela para o GPS
        // ligar; se não, avisa (sem a precisa o GPS não funciona).
        val resultMethod = MutableMethod(
            ImmutableMethod(
                MAIN_ACTIVITY,
                "onRequestPermissionsResult",
                listOf(
                    ImmutableMethodParameter("I", null, null),
                    ImmutableMethodParameter("[Ljava/lang/String;", null, null),
                    ImmutableMethodParameter("[I", null, null),
                ),
                "V",
                AccessFlags.PUBLIC.value,
                null,
                null,
                MutableMethodImplementation(6), // 2 locais + this + 3 parâmetros
            ),
        ).apply {
            addInstructionsWithLabels(
                0,
                """
                    array-length v0, p3
                    if-eqz v0, :done
                    const/4 v0, 0x0
                    aget v0, p3, v0
                    if-eqz v0, :granted
                    const-string v0, "Precise location is needed to show your speed."
                    const/4 v1, 0x1
                    invoke-static {p0, v0, v1}, Landroid/widget/Toast;->makeText(Landroid/content/Context;Ljava/lang/CharSequence;I)Landroid/widget/Toast;
                    move-result-object v0
                    invoke-virtual {v0}, Landroid/widget/Toast;->show()V
                    goto :done
                    :granted
                    invoke-virtual {p0}, $MAIN_ACTIVITY->recreate()V
                    :done
                    return-void
                """,
            )
        }
        mutableClassDefBy(classDefBy(MAIN_ACTIVITY)).methods.add(resultMethod)
    }
}
