package app.euthopiar.patches.whatsapp

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.colorOption
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.listDecodableFiles
import app.morphe.patcher.patch.resourceXml
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.roundToInt

internal val COMPATIBILITY_WHATSAPP = Compatibility(
    name = "WhatsApp",
    packageName = "com.whatsapp",
    apkFileType = ApkFileType.APK,
    appIconColor = 0x25D366,
    // La patch tocca solo i colori, quindi non dipende dalla versione.
    targets = listOf(AppTarget(version = null, isExperimental = true)),
)

// Tono Material (luminosità L*) -> suffisso dei colori di sistema Android 12+.
internal val TONES = listOf(
    100 to "0", 99 to "10", 95 to "50", 90 to "100", 80 to "200", 70 to "300",
    60 to "400", 50 to "500", 40 to "600", 30 to "700", 20 to "800", 10 to "900", 0 to "1000",
)

internal val HEX_REGEX = Regex("#([0-9a-fA-F]{3}|[0-9a-fA-F]{4}|[0-9a-fA-F]{6}|[0-9a-fA-F]{8})")

/**
 * Cartella dove mettere i colori Material You per una cartella di colori dell'app:
 * values -> values-v31, values-night -> values-night-v31, values-v27 -> values-v31,
 * values-v34 -> values-v34. La versione resta sempre l'ultimo qualificatore.
 * Così i colori nuovi valgono solo da Android 12 in su e vincono su quelli originali.
 */
internal fun materialYouFolder(folder: String): String {
    val parts = folder.split("-").toMutableList()
    val version = parts.lastOrNull()?.takeIf { Regex("v\\d+").matches(it) }
    val api = version?.drop(1)?.toInt() ?: 0
    if (version != null) parts.removeAt(parts.lastIndex)
    parts += "v${max(api, 31)}"
    return parts.joinToString("-")
}

internal fun folderVersion(folder: String) =
    Regex("-v(\\d+)$").find(folder)?.groupValues?.get(1)?.toInt() ?: 0

internal class Argb(val a: Int, val r: Int, val g: Int, val b: Int) {
    private val rf = r / 255.0
    private val gf = g / 255.0
    private val bf = b / 255.0
    private val maxC = max(rf, max(gf, bf))
    private val minC = min(rf, min(gf, bf))

    val opaque get() = a == 255
    val chroma get() = maxC - minC
    val saturation get() = if (maxC == 0.0) 0.0 else chroma / maxC
    val lightness get() = (maxC + minC) / 2

    val hue: Double
        get() {
            if (chroma == 0.0) return 0.0
            val h = when (maxC) {
                rf -> ((gf - bf) / chroma).mod(6.0)
                gf -> (bf - rf) / chroma + 2
                else -> (rf - gf) / chroma + 4
            }
            return h * 60
        }

    /** Luminosità percepita CIELAB L* (0-100), la stessa scala dei toni Material. */
    val lStar: Double
        get() {
            fun lin(c: Double) = if (c <= 0.04045) c / 12.92 else ((c + 0.055) / 1.055).pow(2.4)
            val y = 0.2126 * lin(rf) + 0.7152 * lin(gf) + 0.0722 * lin(bf)
            return if (y > 216.0 / 24389) 116 * y.pow(1.0 / 3) - 16 else y * 24389 / 27
        }

    /** Il verde/verde acqua tipico di WhatsApp (header, pulsanti, bolle, spunte...). */
    val isBrandGreen get() = opaque && hue in 75.0..185.0 && chroma >= 0.08 && saturation >= 0.15

    /** Grigi e quasi-grigi (sfondi, superfici, testi secondari), compresi bianco e nero. */
    val isNeutral get() = opaque && chroma < 0.06

    /** Rossi e arancioni: errori, elimina, chiamate perse. Restano com'erano per non confondere. */
    val isWarning get() = hue < 30.0 || hue > 330.0

    /** Tutti gli altri colori accesi (blu dei link, ecc.). */
    val isOtherColor get() = opaque && !isNeutral && !isBrandGreen && !isWarning

    fun toHex() = "#%02X%02X%02X%02X".format(a, r, g, b)

    companion object {
        fun parse(value: String): Argb? {
            if (!HEX_REGEX.matches(value)) return null
            var hex = value.drop(1)
            if (hex.length <= 4) hex = hex.map { "$it$it" }.joinToString("")
            if (hex.length == 6) hex = "FF$hex"
            val v = hex.toLong(16)
            return Argb(
                ((v shr 24) and 0xFF).toInt(),
                ((v shr 16) and 0xFF).toInt(),
                ((v shr 8) and 0xFF).toInt(),
                (v and 0xFF).toInt(),
            )
        }

        fun fromHsl(alpha: Int, h: Double, s: Double, l: Double): Argb {
            val c = (1 - abs(2 * l - 1)) * s
            val x = c * (1 - abs((h / 60).mod(2.0) - 1))
            val m = l - c / 2
            val (r, g, b) = when {
                h < 60 -> Triple(c, x, 0.0)
                h < 120 -> Triple(x, c, 0.0)
                h < 180 -> Triple(0.0, c, x)
                h < 240 -> Triple(0.0, x, c)
                h < 300 -> Triple(x, 0.0, c)
                else -> Triple(c, 0.0, x)
            }
            fun ch(v: Double) = ((v + m) * 255).roundToInt().coerceIn(0, 255)
            return Argb(alpha, ch(r), ch(g), ch(b))
        }
    }
}

internal fun systemColor(
    palette: String,
    color: Argb,
    noPureWhiteOrBlack: Boolean = false,
    darken: Double = 0.0,
): String {
    var l = (color.lStar - darken).coerceAtLeast(0.0)
    // Senza bianco e nero puri: la scala 0-100 viene compressa in 10-95, così il bianco
    // diventa una tinta chiara, il nero una tinta scura e le sfumature restano distinte.
    if (noPureWhiteOrBlack) l = 10 + l * 0.85
    val tone = TONES.minBy { abs(it.first - l) }.second
    return "@android:color/system_${palette}_$tone"
}

@Suppress("unused")
val whatsAppColorsPatch = patch(
    name = "Material You colors",
    description = "Sostituisce il verde di WhatsApp con i colori del tuo sfondo (Material You, Android 12+) " +
        "oppure con un colore a scelta. Funziona anche con l'installazione montata (root).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_WHATSAPP)

    val materialYou by booleanOption(
        key = "materialYou",
        default = true,
        title = "Material You",
        description = "Usa i colori di sistema presi dallo sfondo (Android 12 o superiore). " +
            "Se lo disattivi viene usato il colore personalizzato qui sotto.",
    )

    val tintBackgrounds by booleanOption(
        key = "tintBackgrounds",
        default = true,
        title = "Colora tutto (anche bianco e nero)",
        description = "Anche sfondi, barre, testi, bianco, nero e gli altri colori (es. il blu dei link) " +
            "prendono la tinta del tuo tema. Restano solo i rossi di errore. " +
            "Disattiva per cambiare solo il verde.",
    )

    val customAccent by colorOption(
        key = "customAccent",
        default = "#7C4DFF",
        title = "Colore personalizzato",
        description = "Usato al posto del verde quando Material You è disattivato. " +
            "Le parti chiare e scure restano chiare e scure, cambia solo la tinta.",
    )

    execute {
        var changed = 0
        val withNeutrals = tintBackgrounds != false

        // Tutti i file dei colori dell'app (values, values-night, values-v27, ...), dal meno
        // al più specifico, così una cartella più specifica vince su una meno specifica.
        val colorFiles = listDecodableFiles("res/values*/colors.xml")
            .sortedWith(compareBy({ "night" in it }, { folderVersion(it.split("/")[1]) }))

        if (materialYou != false) {
            // Cartella di destinazione -> (nome colore -> colore di sistema).
            val targets = LinkedHashMap<String, LinkedHashMap<String, String>>()

            colorFiles.forEach { path ->
                val folder = path.split("/")[1]
                val isNight = "night" in folder.split("-")
                val target = targets.getOrPut(materialYouFolder(folder)) { LinkedHashMap() }

                resourceXml(path).use { colors ->
                    colors.root.children("color").forEach { element ->
                        val name = element.attribute("name") ?: return@forEach
                        val color = Argb.parse(element.text.trim()) ?: return@forEach
                        target[name] = when {
                            color.isBrandGreen -> systemColor(
                                "accent1", color,
                                noPureWhiteOrBlack = withNeutrals,
                                // Solo in tema chiaro: in tema scuro il verde resta luminoso.
                                darken = if (withNeutrals && !isNight) 15.0 else 0.0,
                            )
                            // neutral2 ha più tinta di neutral1, così il bianco non sembra bianco.
                            withNeutrals && color.isNeutral ->
                                systemColor("neutral2", color, noPureWhiteOrBlack = true)
                            withNeutrals && color.isOtherColor -> systemColor("accent2", color)
                            else -> return@forEach
                        }
                    }
                }
            }

            targets.forEach { (folder, colors) ->
                if (colors.isEmpty()) return@forEach
                // copy = false: aggiunge o sostituisce i colori senza toccare gli altri.
                resourceXml("res/$folder/colors.xml", copy = false).use { xml ->
                    colors.forEach { (name, value) ->
                        xml.root.appendChild("color") {
                            setAttribute("name", name)
                            text = value
                        }
                    }
                }
                changed += colors.size
            }
        } else {
            val target = customAccent?.trim()?.let(Argb::parse)
                ?: throw IllegalArgumentException("Colore personalizzato non valido: $customAccent")
            val targetHue = target.hue
            val targetSat = run {
                // Saturazione HSL del colore scelto.
                val l = target.lightness
                if (target.chroma == 0.0) 0.0 else target.chroma / (1 - abs(2 * l - 1))
            }

            colorFiles.forEach { path ->
                resourceXml(path).use { colors ->
                    colors.root.children("color").forEach { element ->
                        val color = Argb.parse(element.text.trim()) ?: return@forEach
                        val recolored = when {
                            color.isBrandGreen ->
                                Argb.fromHsl(color.a, targetHue, targetSat, color.lightness)
                            withNeutrals && color.isNeutral ->
                                // Grigi, bianco e nero: tinta leggera del colore scelto, mai bianco/nero puro.
                                Argb.fromHsl(color.a, targetHue, min(targetSat, 0.35), 0.06 + color.lightness * 0.89)
                            withNeutrals && color.isOtherColor ->
                                Argb.fromHsl(color.a, targetHue, targetSat * 0.6, color.lightness)
                            else -> return@forEach
                        }
                        element.text = recolored.toHex()
                        changed++
                    }
                }
            }
        }

        require(changed > 0) {
            "Nessun colore di WhatsApp trovato da cambiare (file dei colori trovati: ${colorFiles.size})."
        }
    }
}
