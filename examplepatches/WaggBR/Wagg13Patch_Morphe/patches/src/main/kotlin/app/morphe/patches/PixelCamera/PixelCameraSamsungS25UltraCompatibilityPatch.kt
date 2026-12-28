// Ported from euthopiar-patches (GPL-3.0): app.euthopiar.patches.pixelcamera.PixelCameraUnknownDevicePatch.kt
package app.morphe.patches.pixelcamera

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

internal val COMPATIBILITY_PIXEL_CAMERA = Compatibility(
    name = "Pixel Camera",
    packageName = "com.google.android.GoogleCamera",
    apkFileType = ApkFileType.APK,
    appIconColor = 0x4285F4,
    targets = listOf(
        AppTarget(version = "11.3.038.1025013078.20"),
        AppTarget(version = null, isExperimental = true),
    ),
)

// Clone installato accanto alla fotocamera originale (pacchetto rinominato dalle patch di Akshayykadam).
internal val COMPATIBILITY_PIXEL_CAMERA_CLONE = Compatibility(
    name = "Pixel Camera (clone)",
    packageName = "com.google.android.GoogleCameraEng",
    apkFileType = ApkFileType.APK,
    appIconColor = 0x4285F4,
    targets = COMPATIBILITY_PIXEL_CAMERA.targets,
)

private const val GCAM_JNI = "Lcom/google/googlex/gcam/GcamModuleJNI;"
private const val ALLOW_UNKNOWN_DEVICES = "InitParams_allow_unknown_devices_set"
private const val VOP = "Lvop;"
private const val DEVICE_NOT_RECOGNIZED = "Device is not recognized or not supported"
private const val GCAM = "Lcom/google/googlex/gcam/Gcam;"

/** Indici delle chiamate che impostano InitParams.allow_unknown_devices. */
private fun Method.allowUnknownDevicesCalls() = implementation?.instructions
    ?.withIndex()
    ?.filter { (_, ins) ->
        val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference ?: return@filter false
        ref.definingClass == GCAM_JNI && ref.name == ALLOW_UNKNOWN_DEVICES
    }
    ?.map { it.index }
    .orEmpty()

/**
 * Registro del terzo argomento (il boolean). La firma è (long, InitParams, boolean):
 * il long occupa due registri, quindi il boolean è il quarto registro della chiamata.
 */
private fun booleanArgRegister(ins: Any): Int = when (ins) {
    is FiveRegisterInstruction -> {
        check(ins.registerCount == 4) { "Chiamata allow_unknown_devices inattesa (${ins.registerCount} registri)." }
        ins.registerF
    }
    is RegisterRangeInstruction -> ins.startRegister + 3
    else -> throw IllegalStateException("Chiamata allow_unknown_devices in un formato inatteso.")
}

@Suppress("unused")
val pixelCameraSamsungS25UltraCompatibilityPatch = patch(
    description = "Supporto di compatibilità Pixel Camera sul Samsung S25 Ultra (SM-S938B): " +
        "Fa avviare HDR+ anche sui telefoni non Pixel: quando non trova il profilo di tuning del " +
        "telefono, la libreria usa un profilo generico invece di fermarsi (come nelle build interne ENG di Google). " +
        "Risolve il crash all'avvio \"Gcam.g() on a null object reference\" / \"Unknown device code\". " +
        "Também neutraliza a checagem Java do GCA em ksv.<init> (\"Device is not recognized or not supported\") " +
        "quando a impressão digital do aparelho não está na lista de Pixels (ex.: Samsung SM-S938B). " +
        "Também força Gcam.g() (unicidade de sensor IDs) em mvu.a e mwt.b, que falham com sensor duplicado no perfil default. " +
        "Por fim, ignora a checagem de PIXEL_2019_EXPERIENCE no splash (ihv.onCreate) que chamava finish(). " +
        "Também evita o ynx \"Device is not recognizable. Aborting.\" em rrw.E() (tipo de dispositivo do EIS) " +
        "devolvendo noi.a. " +
        "Por fim, força aais.S() para true, para que a lente traseira de sensor menor que 6 mm (physical 6, 4000x3000) " +
        "receba aaew.d em vez de aaew.b: sem isso ela colide com a principal physical 5 (4080x3060) e o " +
        "Gcam_FindFirstCamera(aaew.b) devolve o StaticMetadata errado (4000x3000) para o RAW de 4080x3060.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PIXEL_CAMERA, COMPATIBILITY_PIXEL_CAMERA_CLONE)

    execute {
        // 1. Classi che chiamano InitParams_allow_unknown_devices_set (nella 11.3.038 è una sola).
        val owners = mutableListOf<String>()
        classDefForEach { classDef ->
            if (classDef.methods.any { it.allowUnknownDevicesCalls().isNotEmpty() }) owners += classDef.type
        }
        check(owners.isNotEmpty()) { "Impostazione allow_unknown_devices non trovata in questa versione." }

        // 2. Prima di ogni chiamata il boolean viene forzato a true.
        var patched = 0
        owners.forEach { type ->
            mutableClassDefBy(type).methods.forEach { method ->
                method.allowUnknownDevicesCalls().reversed().forEach { index ->
                    val register = booleanArgRegister(method.implementation!!.instructions.elementAt(index))
                    val const = if (register <= 15) "const/4 v$register, 0x1" else "const/16 v$register, 0x1"
                    method.addInstruction(index, const)
                    patched++
                }
            }
        }
        check(patched > 0) { "Nessuna chiamata allow_unknown_devices modificata." }

        // 3. Checagem Java do GCA (ksv.<init>): lança
        //    UnsupportedOperationException("Device is not recognized or not supported") quando
        //    vop.b(MANUFACTURER, DEVICE, FINGERPRINT).q() é falso (aparelho fora da lista de Pixels).
        //    Força o resultado de q() para true; o construtor segue pelo caminho de configuração genérica.
        //    Fonte da âncora: smali de base.apk 11.3.038.1025013078.20 (ksv.smali, classe smali_classes2/ksv).
        val javaOwners = mutableListOf<String>()
        classDefForEach { classDef ->
            val hasMessage = classDef.methods.any { method ->
                method.implementation?.instructions?.any {
                    ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == DEVICE_NOT_RECOGNIZED
                } == true
            }
            if (hasMessage) javaOwners += classDef.type
        }
        check(javaOwners.isNotEmpty()) { "Checagem Java de dispositivo (Device is not recognized...) não encontrada." }
        var javaPatched = 0
        javaOwners.forEach { type ->
            mutableClassDefBy(type).methods.forEach { method ->
                val instructions = method.implementation?.instructions?.toList() ?: return@forEach
                val messageIndex = instructions.indexOfFirst {
                    ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == DEVICE_NOT_RECOGNIZED
                }
                if (messageIndex < 0) return@forEach
                val qCallIndex = instructions.subList(0, messageIndex).indexOfLast {
                    val ref = (it as? ReferenceInstruction)?.reference as? MethodReference
                    ref?.definingClass == VOP && ref.name == "q" && ref.parameterTypes.isEmpty()
                }
                check(qCallIndex >= 0) { "Chamada vop.q() antes da checagem de dispositivo não encontrada." }
                val moveResult = instructions.getOrNull(qCallIndex + 1)
                check(moveResult?.opcode == Opcode.MOVE_RESULT && moveResult is OneRegisterInstruction) {
                    "move-result depois de vop.q() não encontrado."
                }
                val register = moveResult.registerA
                val const = if (register <= 15) "const/4 v$register, 0x1" else "const/16 v$register, 0x1"
                method.addInstruction(qCallIndex + 2, const)
                javaPatched++
            }
        }
        check(javaPatched > 0) { "Checagem Java de dispositivo não modificada." }

        // 4. Checagem nativa de unicidade de sensor IDs (Gcam.g() -> Gcam_AllSensorIdsUnique):
        //    no S25 Ultra a câmera principal e a tele 3x caem no mesmo aaew (kRearRegular) porque o
        //    perfil do aparelho é o default (desconhecido), então Gcam.g() retorna false depois de um
        //    Gcam_Create bem-sucedido. Os dois call sites do dex conferem g() com checkArgument
        //    (xzh.ai) e lançam IllegalArgumentException: mvu.a (ao criar o Gcam) e mwt.b (ao preparar
        //    AE results em ComputeAeResults). Força o resultado de g() para true em todos eles.
        //    Fonte da âncora: smali de base.apk 11.3.038.1025013078.20 (mvu.smali e mwt.smali, Gcam.g()).
        val gcamOwners = mutableListOf<String>()
        classDefForEach { classDef ->
            val callsG = classDef.methods.any { method ->
                method.implementation?.instructions?.any { ins ->
                    val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference
                    ref?.definingClass == GCAM && ref.name == "g" && ref.parameterTypes.isEmpty()
                } == true
            }
            if (callsG) gcamOwners += classDef.type
        }
        check(gcamOwners.isNotEmpty()) { "Checagem Gcam.g() (sensor IDs únicos) não encontrada." }
        var gcamPatched = 0
        gcamOwners.forEach { type ->
            mutableClassDefBy(type).methods.forEach { method ->
                val instructions = method.implementation?.instructions?.toList() ?: return@forEach
                val gCallIndices = instructions.withIndex().filter { (_, ins) ->
                    val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference
                    ref?.definingClass == GCAM && ref.name == "g" && ref.parameterTypes.isEmpty()
                }.map { it.index }.reversed()
                gCallIndices.forEach { gCallIndex ->
                    val moveResult = instructions.getOrNull(gCallIndex + 1)
                    check(moveResult?.opcode == Opcode.MOVE_RESULT && moveResult is OneRegisterInstruction) {
                        "move-result depois de Gcam.g() não encontrado."
                    }
                    val register = moveResult.registerA
                    val const = if (register <= 15) "const/4 v$register, 0x1" else "const/16 v$register, 0x1"
                    method.addInstruction(gCallIndex + 2, const)
                    gcamPatched++
                }
            }
        }

        // 5. Checagem de aparelho no splash (ihv.onCreate, superclasse de CameraActivity):
        //    chama finish() quando o sistema não declara a feature
        //    com.google.android.feature.PIXEL_2019_EXPERIENCE e vop.a também é falso (S25 Ultra não
        //    tem a feature e o perfil é desconhecido). O onCreate continua e abre a câmera, mas a
        //    activity já está finalizando e a task é fechada logo em seguida. Força o resultado de
        //    hasSystemFeature() para true, fazendo o fluxo pular direto para :cond_0.
        //    Fonte da âncora: smali de base.apk 11.3.038.1025013078.20 (ihv.smali, onCreate).
        val splashFeature = "com.google.android.feature.PIXEL_2019_EXPERIENCE"
        val splashOwners = mutableListOf<String>()
        classDefForEach { classDef ->
            val hasCheck = classDef.methods.any { method ->
                method.implementation?.instructions?.any {
                    ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == splashFeature
                } == true
            }
            if (hasCheck) splashOwners += classDef.type
        }
        check(splashOwners.isNotEmpty()) { "Checagem de PIXEL_2019_EXPERIENCE (ihv.onCreate) não encontrada." }
        var splashPatched = 0
        splashOwners.forEach { type ->
            mutableClassDefBy(type).methods.forEach { method ->
                val instructions = method.implementation?.instructions?.toList() ?: return@forEach
                val featureIndex = instructions.indexOfFirst {
                    ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == splashFeature
                }
                if (featureIndex < 0) return@forEach
                val callIndex = instructions.withIndex().firstOrNull { (i, ins) ->
                    i > featureIndex && ins.opcode == Opcode.INVOKE_VIRTUAL &&
                        (ins as? ReferenceInstruction)?.reference.let { ref ->
                            ref is MethodReference && ref.name == "hasSystemFeature"
                        }
                }?.index ?: return@forEach
                val moveResult = instructions.getOrNull(callIndex + 1)
                check(moveResult?.opcode == Opcode.MOVE_RESULT && moveResult is OneRegisterInstruction) {
                    "move-result depois de hasSystemFeature não encontrado."
                }
                val register = moveResult.registerA
                val const = if (register <= 15) "const/4 v$register, 0x1" else "const/16 v$register, 0x1"
                method.addInstruction(callIndex + 2, const)
                splashPatched++
            }
        }
        check(splashPatched > 0) { "Checagem de aparelho do splash (ihv.onCreate) não modificada." }

        // 6. Classificação de dispositivo para o EIS (rrw.E): lança ynx("Device is not recognizable.
        //    Aborting.") quando todos os flags do perfil vop são falsos (S25 Ultra). O retorno vai para
        //    tvx -> EisNative.createHandle(...) em lum.k (thread MicrovideoQSharedStartup). Devolve
        //    noi.a cedo, logo após o check-cast do vop.
        //    Fonte da âncora: smali de base.apk 11.3.038.1025013078.20 (rrw.smali, método E()).
        val deviceName = "Device is not recognizable. Aborting."
        val eisOwners = mutableListOf<String>()
        classDefForEach { classDef ->
            val hasThrow = classDef.methods.any { method ->
                method.implementation?.instructions?.any {
                    ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == deviceName
                } == true
            }
            if (hasThrow) eisOwners += classDef.type
        }
        check(eisOwners.isNotEmpty()) { "Checagem rrw.E (Device is not recognizable) não encontrada." }
        var eisPatched = 0
        eisOwners.forEach { type ->
            mutableClassDefBy(type).methods.forEach { method ->
                if (method.returnType != "Lnoi;") return@forEach
                val instructions = method.implementation?.instructions?.toList() ?: return@forEach
                val castIndex = instructions.indexOfFirst {
                    it.opcode == Opcode.CHECK_CAST &&
                        ((it as? ReferenceInstruction)?.reference as? TypeReference)?.type == VOP
                }
                check(castIndex >= 0) { "check-cast Lvop não encontrado em rrw.E()." }
                method.addInstruction(castIndex + 1, "sget-object p0, Lnoi;->a:Lnoi;")
                method.addInstruction(castIndex + 2, "return-object p0")
                eisPatched++
            }
        }
        check(eisPatched > 0) { "Checagem rrw.E não modificada." }

        // 7. Unicidade de sensor IDs no vetor StaticMetadata (aais.r / aais.S):
        //    no perfil desconhecido todos os flags de vop são false, então aais.S() devolve false.
        //    Com isso a physical 5 (6.3 mm, pixelArray 4080x3060) e a physical 6 (7.9 mm, 4000x3000)
        //    caem as duas em aaew.b (kRearRegular) e o HashSet de vkm.G() itera "6" antes de "5".
        //    O Gcam_FindFirstCamera(aaew.b) (mwt.b) devolve o StaticMetadata da physical 6 (4000x3000),
        //    que não bate com o RAW 4080x3060 da principal (libgcam CheckFrameDimensions:
        //    "Raw image dimensions (4080x3060) diverge ... pixel array size (4000x3000)").
        //    Forçar aais.S() a true faz a physical 6 (largura física 4.48 < 6 mm) receber aaew.d
        //    (kRearRegularRemosaicked), como nos aparelhos conhecidos que usam esse branch;
        //    a physical 5 fica com aaew.b e o metadata do shot passa a ser 4080x3060.
        //    Fonte da âncora: smali de base.apk 11.3.038.1025013078.20 (aais.smali, métodos r e S).
        val sensorIdOwners = mutableListOf<String>()
        classDefForEach { classDef ->
            val hasR = classDef.methods.any {
                it.name == "r" && it.returnType == "Laaew;" && it.parameterTypes.size == 2
            }
            if (hasR) sensorIdOwners += classDef.type
        }
        check(sensorIdOwners.isNotEmpty()) { "Método aais.r (sensor ID) não encontrado." }
        var sensorIdPatched = 0
        sensorIdOwners.forEach { type ->
            val classDef = mutableClassDefBy(type)
            val sMethod = classDef.methods.firstOrNull {
                it.name == "S" && it.parameterTypes.isEmpty() && it.returnType == "Z"
            } ?: return@forEach
            sMethod.addInstruction(0, "const/4 v0, 0x1")
            sMethod.addInstruction(1, "return v0")
            sensorIdPatched++
        }
        check(sensorIdPatched > 0) { "aais.S() não modificada." }
        check(gcamPatched > 0) { "Checagem Gcam.g() (sensor IDs únicos) não modificada." }
    }
}
