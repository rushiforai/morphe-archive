/*
 * PatchUtils: Hilfsfunktionen für Morphe-Patches (ab Patcher 2.3.0), alles in einer Datei.
 *
 * BEGRIFFE
 *   APK          Installationsdatei einer Android-App
 *   Patch        Kotlin-Anweisung, was an der APK geändert wird
 *   Fingerprint  Steckbrief, mit dem Morphe eine Methode wiederfindet
 *   Extension    dein eigener Java-Code, der in die App eingebaut wird
 *
 * VORGEHEN
 *   1. APK in JADX öffnen und die passende Methode suchen.
 *   2. Fingerprint bauen (Abschnitt 1) und mit showMatches prüfen.
 *   3. Methode ändern (Abschnitt 2 oder 3).
 *   4. Patch anwenden und die App testen.
 *
 * KOMPLETTES BEISPIEL (die com.example-Namen sind erfunden)
 *
 *   private const val JAVA = "at.libmatti.extension.ExamplePatches"
 *
 *   val examplePatch = patch(name = "Beispiel", description = "Zeigt PatchUtils.") {
 *       // hier noch compatibleWith(...) für deine App eintragen
 *       extendWith("extensions/extension.mpe")   // nur für eigenen Java-Code nötig
 *
 *       execute {
 *           val tracking = fingerprintByName("com.example.app.Analytics", "sendEvent")
 *           showMatches(tracking)
 *           skipMethod(tracking)
 *
 *           val start = fingerprintByName("com.example.app.MainActivity", "onCreate")
 *           runBefore(start, JAVA, "onAppStart")
 *
 *           setText("app_name", "Meine App")
 *       }
 *   }
 *
 * DAZU DER JAVA-CODE (eigene Datei im Extension-Modul)
 *
 *   package at.libmatti.extension;
 *
 *   public class ExamplePatches {
 *       public static void onAppStart() {
 *           android.util.Log.i("MeinPatch", "App gestartet");
 *       }
 *
 *       // für replaceWithJava: self ist das Objekt, danach die Originalparameter
 *       public static String greeting(Object self, String name) {
 *           return "Servus, " + name + "!";
 *       }
 *
 *       // für changeResult: altes Ergebnis rein, neues raus
 *       public static int limitColumns(int original) {
 *           return Math.min(original, 3);
 *       }
 *   }
 *
 * HÄUFIGE FEHLER
 *   Kein Treffer            Namen prüfen; verschleierte Apps über Texte suchen.
 *   Mehrere Treffer         Fingerprint genauer machen (parameters, returnType).
 *   Java-Methode fehlt      extendWith prüfen; R8-Regel: -keep class at.libmatti.extension.** { *; }
 *   App stürzt ab           mit "adb logcat" nach VerifyError oder NullPointerException suchen.
 */
package at.libmatti.morphe.patches.shared

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.deleteResource
import app.morphe.patcher.patch.listApkEntries
import app.morphe.patcher.patch.mutableClassDefByOrNull
import app.morphe.patcher.patch.resourceFile
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private fun log(message: String) = println("[PatchUtils] $message")

/* =====================================================================
 * 1) SUCHEN: Diese Funktionen liefern einen normalen Morphe-Fingerprint.
 *    Du kannst ihn an die Funktionen unten geben oder selbst benutzen
 *    (z.B. fingerprint.method).
 * ===================================================================== */

/**
 * Suche über Klasse und Methodenname.
 *
 * Wann? Die Namen sind in JADX lesbar (nicht verschleiert).
 * `parameters` nur angeben, wenn es den Namen mehrmals gibt.
 *
 *     val test = fingerprintByName("com.example.app.Home", "getGreeting", listOf("String"))
 */
fun fingerprintByName(
    className: String,
    methodName: String,
    parameters: List<String>? = null,
    returnType: String? = null,
) = Fingerprint(
    definingClass = toType(className),
    name = methodName,
    parameters = parameters?.map(::toType),
    returnType = returnType?.let(::toType),
)

/**
 * Suche über Texte, die in der Methode stehen.
 *
 * Wann? Die App ist verschleiert (Klassen heißen a, b, c). Log-Meldungen
 * bleiben über Updates oft gleich. Die Texte müssen exakt stimmen und in
 * genau dieser Reihenfolge vorkommen.
 *
 *     val test = fingerprintByText("Checking for update", returnType = "void")
 */
fun fingerprintByText(vararg texts: String, returnType: String? = null): Fingerprint {
    require(texts.isNotEmpty()) { "Mindestens ein Text nötig" }
    return Fingerprint(
        returnType = returnType?.let(::toType),
        filters = texts.map { string(it) },
    )
}

/**
 * Suche nach Methoden, die eine bestimmte andere Methode aufrufen.
 *
 * Wann? Du kennst eine Android- oder Bibliotheksfunktion, deren Name nicht
 * verschleiert wird, und willst wissen, wo die App sie benutzt.
 *
 *     val test = fingerprintByCall("android.webkit.WebView", "loadUrl")
 *     showMatches(test)
 */
fun fingerprintByCall(className: String, methodName: String) = Fingerprint(
    filters = listOf(methodCall(definingClass = toType(className), name = methodName)),
)

/**
 * Schreibt alle Treffer ins Log und ändert nichts. Immer zuerst benutzen!
 *
 * @return Anzahl der Treffer.
 */
fun showMatches(fingerprint: Fingerprint): Int {
    val matches = fingerprint.matchAllOrNull().orEmpty()
    log("${matches.size} Treffer")
    matches.forEach {
        val method = it.originalMethod
        log(
            "  ${javaName(method.returnType)} ${javaName(method.definingClass)}." +
                    "${method.name}(${method.parameterTypes.joinToString { p -> javaName(p.toString()) }})",
        )
    }
    return matches.size
}

/** Zeigt alle Methoden einer Klasse, z.B. showMethods("com.example.app.Home"). */
fun showMethods(className: String) {
    val clazz = classDefByOrNull(toType(className)) ?: error("Klasse nicht gefunden: $className")
    clazz.methods.forEach { method ->
        val params = method.parameterTypes.joinToString { javaName(it.toString()) }
        log("${javaName(method.returnType)} ${method.name}($params)")
    }
}

/* =====================================================================
 * 2) EINFACH: Methode liefert einen festen Wert (ganz ohne eigenen Code)
 *
 * Der Fingerprint muss genau EINE Methode treffen, sonst bricht der Patch ab.
 * ===================================================================== */

/**
 * Die Methode liefert immer `true`. Der Originalcode läuft nicht mehr.
 *
 * Wann? Ein versteckter Schalter, z.B. ein Debug-Menü oder ein Dark-Mode-Flag.
 *
 *     returnTrue(fingerprintByName("com.example.app.DebugConfig", "isDebugMenuEnabled"))
 */
fun returnTrue(fingerprint: Fingerprint) =
    fixedResult(fingerprint, setOf("Z"), "const/4 v0, 0x1\nreturn v0")

/**
 * Die Methode liefert immer `false`.
 *
 * Wann? Eine Abfrage wie "Soll der Bewertungs-Dialog erscheinen?".
 *
 *     returnFalse(fingerprintByName("com.example.app.RatingPrompt", "shouldShow"))
 */
fun returnFalse(fingerprint: Fingerprint) =
    fixedResult(fingerprint, setOf("Z"), "const/4 v0, 0x0\nreturn v0")

/**
 * Die Methode (Rückgabetyp `int`) liefert immer dieselbe Zahl.
 *
 *     returnNumber(fingerprintByName("com.example.app.FeedConfig", "getColumnCount"), 3)
 */
fun returnNumber(fingerprint: Fingerprint, value: Int) =
    fixedResult(fingerprint, setOf("I"), "const v0, $value\nreturn v0")

/**
 * Die Methode (Rückgabetyp `String` oder `CharSequence`) liefert immer denselben Text.
 *
 *     returnText(fingerprintByName("com.example.app.About", "getFooterText"), "Gepatcht von mir")
 */
fun returnText(fingerprint: Fingerprint, text: String) =
    fixedResult(
        fingerprint,
        setOf("Ljava/lang/String;", "Ljava/lang/CharSequence;"),
        "const-string v0, \"${smaliEscape(text)}\"\nreturn-object v0",
    )

/**
 * Die Methode liefert immer `null` (nur bei Objekten, nicht bei int, boolean usw.).
 *
 * Achtung: Wenn die App kein `null` erwartet, stürzt sie ab.
 *
 *     returnNull(fingerprintByName("com.example.app.PromoLoader", "loadBanner"))
 */
fun returnNull(fingerprint: Fingerprint) {
    val method = onlyMethod(fingerprint)
    check(isObject(method.returnType)) { "${method.name} liefert kein Objekt" }
    method.addInstructions(0, "const/4 v0, 0x0\nreturn-object v0")
    fingerprint.clearMatch()
    log("returnNull: ${method.name}")
}

/**
 * Eine `void`-Methode tut nichts mehr.
 *
 * Wann? Tracking, Logging oder ein störendes Popup abschalten.
 *
 *     skipMethod(fingerprintByName("com.example.app.Analytics", "sendEvent"))
 */
fun skipMethod(fingerprint: Fingerprint) =
    fixedResult(fingerprint, setOf("V"), "return-void")

private fun fixedResult(
    fingerprint: Fingerprint,
    allowedTypes: Set<String>,
    smali: String,
) {
    val method = onlyMethod(fingerprint)
    check(method.returnType in allowedTypes) {
        "${method.name} liefert ${javaName(method.returnType)}, erwartet: ${allowedTypes.map(::javaName)}"
    }
    method.addInstructions(0, smali)
    fingerprint.clearMatch()
    log("geändert: ${method.name}")
}

/* =====================================================================
 * 3) EIGENER JAVA-CODE
 *
 * Deine Java-Methode steht im Extension-Modul und muss `public static` sein.
 * Der Patch braucht: extendWith("extensions/extension.mpe")
 *
 * Parameter deiner Java-Methode (bei replaceWithJava und runBefore):
 *   - entweder gar keine,
 *   - oder alle: zuerst das Objekt selbst (entfällt, wenn die Originalmethode
 *     `static` ist), dann alle Originalparameter in gleicher Reihenfolge.
 * App-eigene Klassen kennt dein Java-Code nicht. Nimm dafür `Object`.
 * ===================================================================== */

/**
 * Ersetzt die ganze Methode durch deine Java-Methode.
 *
 * Wann? Ein fester Wert reicht nicht, du brauchst `if`, Schleifen usw.
 * Der Rückgabetyp muss zum Original passen (oder `Object` sein).
 *
 *     // App:  String getGreeting(String name)
 *     // Java: public static String greeting(Object self, String name)
 *     replaceWithJava(fingerprintByName("com.example.app.Home", "getGreeting"), JAVA, "greeting")
 */
fun replaceWithJava(fingerprint: Fingerprint, javaClass: String, javaMethod: String) {
    val method = onlyMethod(fingerprint)
    val java = findJavaMethod(javaClass, javaMethod)
    checkResultType(method.returnType, java.returnType)

    val call = callWithOriginalParameters(
        java, method.definingClass, method.parameterTypes.map { it.toString() },
        AccessFlags.STATIC.isSet(method.accessFlags),
    )
    val end = when (method.returnType) {
        "V" -> "return-void"
        "J", "D" -> "move-result-wide v0\nreturn-wide v0"
        else -> if (isObject(method.returnType)) {
            "move-result-object v0\n${cast(0, method.returnType, java.returnType)}return-object v0"
        } else {
            "move-result v0\nreturn v0"
        }
    }
    method.addInstructions(0, "$call\n$end")
    fingerprint.clearMatch()
    log("ersetzt: ${method.name} -> $javaClass.$javaMethod")
}

/**
 * Führt deinen Java-Code VOR der Originalmethode aus. Das Original läuft danach normal.
 *
 * Wann? Mitloggen, etwas vorbereiten, beim Start eine Meldung zeigen.
 * Deine Java-Methode muss `void` sein.
 *
 *     // Java: public static void onAppStart()
 *     runBefore(fingerprintByName("com.example.app.MainActivity", "onCreate"), JAVA, "onAppStart")
 */
fun runBefore(fingerprint: Fingerprint, javaClass: String, javaMethod: String) {
    val method = onlyMethod(fingerprint)
    val java = findJavaMethod(javaClass, javaMethod)
    check(java.returnType == "V") { "$javaMethod muss void sein" }

    val call = callWithOriginalParameters(
        java, method.definingClass, method.parameterTypes.map { it.toString() },
        AccessFlags.STATIC.isSet(method.accessFlags),
    )
    method.addInstructions(0, call)
    fingerprint.clearMatch()
    log("Hook vor: ${method.name}")
}

/**
 * Das Original läuft, danach darf dein Java-Code das Ergebnis verändern.
 *
 * Wann? Du willst nur etwas anpassen, z.B. Text anhängen oder eine Zahl begrenzen.
 * Deine Java-Methode hat genau EINEN Parameter (das alte Ergebnis) und liefert das neue.
 *
 *     // Java: public static int limit(int original) { return Math.min(original, 5); }
 *     changeResult(fingerprintByName("com.example.app.Feed", "getAdSlotCount"), JAVA, "limit")
 */
fun changeResult(fingerprint: Fingerprint, javaClass: String, javaMethod: String) {
    val method = onlyMethod(fingerprint)
    val java = findJavaMethod(javaClass, javaMethod)
    val type = method.returnType
    check(type != "V") { "${method.name} ist void und hat kein Ergebnis" }
    check(java.parameters.size == 1 && fits(java.parameters[0], type)) {
        "$javaMethod braucht genau einen Parameter vom Typ ${javaName(type)}"
    }
    checkResultType(type, java.returnType)

    val returns = setOf(Opcode.RETURN, Opcode.RETURN_WIDE, Opcode.RETURN_OBJECT)
    val instructions = method.implementation!!.instructions.toList()

    // Von hinten nach vorne, damit sich die noch offenen Positionen nicht verschieben.
    for (index in instructions.indices.reversed()) {
        if (instructions[index].opcode !in returns) continue
        val register = (instructions[index] as OneRegisterInstruction).registerA
        val last = if (type == "J" || type == "D") register + 1 else register
        val (move, ret) = when {
            type == "J" || type == "D" -> "move-result-wide" to "return-wide"
            isObject(type) -> "move-result-object" to "return-object"
            else -> "move-result" to "return"
        }
        val castLine = if (isObject(type)) cast(register, type, java.returnType) else ""

        // replaceInstruction behält Sprungziele, die auf das alte return zeigen.
        method.replaceInstruction(index, "invoke-static/range {v$register .. v$last}, ${java.reference}")
        method.addInstructions(index + 1, "$move v$register\n$castLine$ret v$register")
    }
    fingerprint.clearMatch()
    log("Ergebnis angepasst: ${method.name}")
}

/* ---------------------------------------------------------------------
 * TEXTE IM CODE AUSTAUSCHEN
 *
 * Ohne Fingerprint: in der GANZEN App (auch in Bibliotheken).
 * Mit Fingerprint:  nur in dieser einen Methode.
 * Es zählen nur Texte, die im Code stehen. Für strings.xml gibt es setText.
 * Jede Funktion liefert die Anzahl der Änderungen und bricht bei 0 ab.
 * --------------------------------------------------------------------- */

/**
 * Tauscht Texte aus, die GENAU `oldText` sind. "Hello World" bleibt bei "Hello" unverändert.
 *
 *     replaceString("Hello", "Hi")                       // überall
 *     replaceString("Hello", "Hi", fingerprintByName("com.example.app.Home", "getGreeting"))
 */
fun replaceString(oldText: String, newText: String, fingerprint: Fingerprint? = null): Int =
    transformStrings(fingerprint) { if (it == oldText) newText else it }

/**
 * Tauscht einen Teil innerhalb von Texten aus. Aus "Hello World" wird "Hi World".
 *
 * Vorsicht ohne Fingerprint: Kurze Teile treffen auch interne Schlüssel und Adressen.
 *
 *     replaceStringPart("http://old.example.com", "https://new.example.com")
 */
fun replaceStringPart(part: String, replacement: String, fingerprint: Fingerprint? = null): Int {
    require(part.isNotEmpty()) { "part darf nicht leer sein" }
    return transformStrings(fingerprint) { it.replace(part, replacement) }
}

/**
 * Tauscht per regulärem Ausdruck aus.
 *
 *     replaceStringRegex(Regex("(?i)hello"), "Hi")   // Groß-/Kleinschreibung egal
 */
fun replaceStringRegex(regex: Regex, replacement: String, fingerprint: Fingerprint? = null): Int =
    transformStrings(fingerprint) { regex.replace(it, replacement) }

/**
 * Tauscht mehrere Texte in einem Durchgang (jeweils exakter Treffer).
 *
 *     replaceStrings(mapOf("Hello" to "Hi", "Goodbye" to "Bye"))
 */
fun replaceStrings(replacements: Map<String, String>, fingerprint: Fingerprint? = null): Int =
    transformStrings(fingerprint) { replacements[it] ?: it }

/**
 * Wie [replaceString], aber in allen Methoden einer Klasse.
 *
 *     replaceStringInClass("com.example.app.Home", "Hello", "Hi")
 */
fun replaceStringInClass(className: String, oldText: String, newText: String): Int =
    transformStrings(null, className) { if (it == oldText) newText else it }

/**
 * Zeigt, wo Texte mit `part` im Code stehen. Ändert nichts. Vor dem Austauschen benutzen!
 *
 *     findStrings("Hello")
 */
fun findStrings(part: String): List<String> {
    val hits = mutableListOf<String>()
    classDefForEach { clazz ->
        clazz.methods.forEach { method ->
            method.implementation?.instructions?.forEach {
                val text = stringOf(it)
                if (text != null && part in text) {
                    hits += "${javaName(clazz.type)}.${method.name}: \"$text\""
                }
            }
        }
    }
    hits.forEach(::log)
    log("${hits.size} Fundstellen für '$part'")
    return hits
}

private fun stringOf(instruction: Instruction): String? =
    ((instruction as? ReferenceInstruction)?.reference as? StringReference)?.string

private fun transformStrings(
    fingerprint: Fingerprint?,
    className: String? = null,
    transform: (String) -> String,
): Int {
    val methods = if (fingerprint != null) {
        val matches = fingerprint.matchAllOrNull().orEmpty()
        check(matches.size == 1) { "Fingerprint braucht genau 1 Treffer, hat aber ${matches.size}: $fingerprint" }
        listOf(matches.single().method)
    } else {
        // Erst nur lesen und die betroffenen Klassen merken, dann ändern.
        val wantedType = className?.let(::toType)
        val types = mutableListOf<String>()
        classDefForEach { clazz ->
            if (wantedType != null && clazz.type != wantedType) return@classDefForEach
            val affected = clazz.methods.any { method ->
                method.implementation?.instructions?.any {
                    val text = stringOf(it)
                    text != null && transform(text) != text
                } == true
            }
            if (affected) types += clazz.type
        }
        types.flatMap { mutableClassDefByOrNull(it)!!.methods }
    }

    var changed = 0
    methods.forEach { method ->
        val instructions = method.implementation?.instructions?.toList() ?: return@forEach
        instructions.forEachIndexed { index, instruction ->
            val old = stringOf(instruction) ?: return@forEachIndexed
            val new = transform(old)
            if (new != old) {
                val register = (instruction as OneRegisterInstruction).registerA
                method.replaceInstruction(index, "const-string v$register, \"${smaliEscape(new)}\"")
                changed++
            }
        }
    }
    fingerprint?.clearMatch()
    check(changed > 0) { "Kein passender Text im Code gefunden (Tipp: findStrings)" }
    log("Texte im Code geändert: $changed")
    return changed
}

/* =====================================================================
 * 4) WERBUNG LADEN (AdMob): finden und abschalten
 * ===================================================================== */

private const val ADS = "Lcom/google/android/gms/ads/"
private val adClasses = setOf(
    "${ADS}AdView;", "${ADS}BaseAdView;",
    "${ADS}interstitial/InterstitialAd;", "${ADS}appopen/AppOpenAd;",
)

/** Schreibt nur ins Log, wo die App Banner, Interstitials und App-Open-Anzeigen lädt. */
fun logAdLoadCalls() = classDefForEach { clazz ->
    if (clazz.type.startsWith(ADS)) return@classDefForEach // SDK selbst überspringen
    clazz.methods.forEach { method ->
        method.implementation?.instructions?.forEach {
            val call = (it as? ReferenceInstruction)?.reference as? MethodReference
            if (call != null && call.definingClass in adClasses && call.name in setOf("load", "loadAd")) {
                log("Werbung: ${javaName(clazz.type)}.${method.name} ruft ${call.name} auf")
            }
        }
    }
}

/**
 * Entfernt die Ladeaufrufe für Vollbild-Werbung (Interstitial). Der Rest der Methode läuft weiter.
 *
 *     removeInterstitialLoading()
 *
 * @return Anzahl der entfernten Aufrufe (0, wenn die App keine findet oder die Namen verschleiert sind).
 */
fun removeInterstitialLoading(): Int {
    val target = "${ADS}interstitial/InterstitialAd;"
    val fingerprint = Fingerprint(
        filters = listOf(methodCall(definingClass = target, name = "load")),
        custom = { _, classDef -> !classDef.type.startsWith(ADS) },
    )
    var removed = 0
    fingerprint.matchAllOrNull().orEmpty().forEach { match ->
        val method = match.method
        method.implementation!!.instructions.toList().forEachIndexed { index, instruction ->
            val call = (instruction as? ReferenceInstruction)?.reference as? MethodReference
            if (call?.definingClass == target && call.name == "load") {
                method.replaceInstruction(index, "nop")
                removed++
            }
        }
    }
    fingerprint.clearMatch()
    log("Interstitial-Ladeaufrufe entfernt: $removed")
    return removed
}

/* =====================================================================
 * 5) TEXTE, BILDER UND DATEIEN
 * ===================================================================== */

/**
 * Ändert einen Text aus strings.xml.
 *
 * Ohne Sprachen: alle gefundenen Sprachen. Mit Sprachen: nur diese
 * ("en" ist der Standardordner `values`).
 *
 *     setText("app_name", "Meine App")               // überall
 *     setText("welcome", "Servus!", "de", "de-rAT")  // nur Deutsch
 */
fun setText(key: String, newText: String, vararg languages: String): Int {
    val paths = if (languages.isNotEmpty()) {
        languages.flatMap { languagePaths(it) }
    } else {
        // Sprachdateien stehen nicht unbedingt in der APK-Liste (sie stecken oft in
        // resources.arsc), darum werden übliche Sprachordner zusätzlich ausprobiert.
        val common = java.util.Locale.getISOLanguages().toList() +
                listOf("in", "iw", "de-rAT", "de-rCH", "en-rGB", "es-rUS", "pt-rBR", "zh-rCN", "zh-rTW")
        val listed = listApkEntries("res/").filter { it.matches(Regex("res/values[^/]*/strings\\.xml")) }
        listOf("res/values/strings.xml") + common.map { "res/values-$it/strings.xml" } + listed
    }.distinct()

    val regex = Regex(
        """(<string\b(?=[^>]*\bname="${Regex.escape(key)}")[^>]*(?<!/)>).*?(</string>)""",
        RegexOption.DOT_MATCHES_ALL,
    )
    val escaped = androidEscape(newText)
    var changed = 0
    paths.forEach { path ->
        val file = resourceFile(path)
        if (!file.exists()) return@forEach
        val old = file.readText()
        val matches = regex.findAll(old).count()
        if (matches > 0) {
            file.writeText(regex.replace(old) { "${it.groupValues[1]}$escaped${it.groupValues[2]}" })
            changed += matches
        }
    }
    check(changed > 0) { "Kein Text mit dem Namen '$key' gefunden" }
    log("setText($key): $changed Änderung(en)")
    return changed
}

/**
 * Schreibt eine Textdatei in die APK (neu oder überschrieben).
 *
 *     writeFile("assets/settings.json", """{"darkMode": true}""")
 */
fun writeFile(path: String, content: String) {
    resourceFile(path, false).writeText(content)
    log("geschrieben: $path")
}

/**
 * Löscht eine Datei aus der APK.
 *
 *     deleteFile("assets/promo_video.mp4")
 */
fun deleteFile(path: String) {
    deleteResource(path)
    log("gelöscht: $path")
}

/**
 * Kopiert eine Datei innerhalb der APK (auch Bilder).
 *
 *     copyFile("assets/theme_dark.json", "assets/theme_default.json")
 */
fun copyFile(source: String, target: String) {
    val input = resourceFile(source)
    check(input.exists()) { "Datei nicht gefunden: $source" }
    resourceFile(target, false).writeBytes(input.readBytes())
    log("kopiert: $source -> $target")
}

/**
 * Listet Dateien der originalen APK auf. Gut zum Erkunden.
 *
 *     listFiles("assets/", ".json")
 */
fun listFiles(prefix: String = "", suffix: String = ""): List<String> =
    listApkEntries(prefix).filter { it.endsWith(suffix) }.onEach { log("Datei: $it") }

/**
 * Überschreibt alle Dateien unter `res/`, die so heißen.
 *
 *     replaceAllFilesNamed("splash_logo.xml", "<vector ...>...</vector>")
 */
fun replaceAllFilesNamed(fileName: String, content: String): Int {
    val paths = listApkEntries("res/").filter { it.substringAfterLast('/') == fileName }
    check(paths.isNotEmpty()) { "Keine Datei namens $fileName gefunden" }
    paths.forEach { writeFile(it, content) }
    return paths.size
}

/* ---------------------------------------------------------------------
 * strings.xml IN ALLEN SPRACHEN
 *
 *   setTextAll  setzt EINEN Eintrag (über seinen Namen) in allen Sprachen
 *   setTexts    ersetzt ein Wort oder einen Textteil in EINER Sprache
 *   setTextsAll ersetzt ein Wort oder einen Textteil in ALLEN Sprachen
 * --------------------------------------------------------------------- */

/**
 * Setzt den Eintrag mit diesem Namen in jeder Sprache auf denselben Wert.
 *
 *     setTextAll("app_name", "Meine App")
 */
fun setTextAll(key: String, value: String): Int {
    val escaped = androidEscape(value)
    return editStrings(allStringFiles(), key) { escaped }
}

/**
 * Ersetzt in den angegebenen Sprachen alle Vorkommen in allen Einträgen.
 * Mehrere Sprachen mit Komma trennen. "en" ist der Standardordner `values`.
 * Beim Suchtext zählt die Groß- und Kleinschreibung.
 * Auch Wortteile werden getroffen: "test" steckt auch in "latest".
 *
 *     setTexts("test", "test1", "de")
 *     setTexts("test", "test1", "de,de-rAT,en")
 */
fun setTexts(oldText: String, newText: String, languages: String): Int {
    require(oldText.isNotEmpty()) { "oldText darf nicht leer sein" }
    val paths = languagePaths(languages)
    require(paths.isNotEmpty()) { "Keine Sprache angegeben" }
    paths.filterNot { resourceFile(it).exists() }.forEach { log("Sprachdatei fehlt: $it") }
    return editStrings(paths, null) { replaceInValue(it, oldText, newText) }
}

/**
 * Wie [setTexts], aber in allen Sprachen.
 *
 *     setTextsAll("test", "test1")
 */
fun setTextsAll(oldText: String, newText: String): Int {
    require(oldText.isNotEmpty()) { "oldText darf nicht leer sein" }
    return editStrings(allStringFiles(), null) { replaceInValue(it, oldText, newText) }
}

/** "de, de-rAt, en" -> Pfade zu den strings.xml. Auch "de-AT" wird verstanden. */
private fun languagePaths(languages: String): List<String> =
    languages.split(',').map { it.trim() }.filter { it.isNotEmpty() }.map { code ->
        val match = Regex("([a-zA-Z]{2,3})(?:-r?([a-zA-Z]{2}))?").matchEntire(code)
        val folder = if (match == null) {
            "values-$code" // Sonderfälle wie b+sr+Latn unverändert
        } else {
            val language = match.groupValues[1].lowercase()
            val region = match.groupValues[2].uppercase()
            when {
                region.isNotEmpty() -> "values-$language-r$region"
                language == "en" -> "values"
                else -> "values-$language"
            }
        }
        "res/$folder/strings.xml"
    }.distinct()

/** Alle Sprachordner, die der Patcher entpackt hat und die eine strings.xml enthalten. */
private fun allStringFiles(): List<String> {
    // Der erste Zugriff entpackt die Ressourcen, danach liegen die Sprachordner nebeneinander.
    val resFolder = resourceFile("res/values/strings.xml").parentFile?.parentFile
    return resFolder?.listFiles().orEmpty()
        .filter { it.name == "values" || it.name.startsWith("values-") }
        .filter { it.resolve("strings.xml").exists() }
        .map { "res/${it.name}/strings.xml" }
}

/** Ändert den Inhalt der Einträge. Ohne `key` werden alle Einträge bearbeitet. */
private fun editStrings(paths: List<String>, key: String?, transform: (String) -> String): Int {
    val entry = Regex("""(<string(?=\s)[^>]*(?<!/)>)(.*?)(</string>)""", RegexOption.DOT_MATCHES_ALL)
    var changed = 0
    paths.forEach { path ->
        val file = resourceFile(path)
        if (!file.exists()) return@forEach
        var changedHere = 0
        val result = entry.replace(file.readText()) { match ->
            val (open, content, close) = match.destructured
            if (key != null && !open.contains("name=\"$key\"")) return@replace match.value
            val newContent = transform(content)
            if (newContent != content) changedHere++
            open + newContent + close
        }
        if (changedHere > 0) {
            file.writeText(result)
            changed += changedHere
        }
    }
    check(changed > 0) { "Nichts geändert: kein passender Eintrag in ${paths.size} Datei(en)" }
    log("strings.xml: $changed Eintrag/Einträge geändert")
    return changed
}

/** Ersetzt nur im sichtbaren Text, nicht in Tags wie <b> und nicht in Verweisen (@string/...). */
private fun replaceInValue(content: String, oldText: String, newText: String): String {
    if (content.startsWith("@") || "<![CDATA[" in content) return content
    val tag = Regex("<[^>]*>")
    fun edit(part: String): String {
        val quoted = part.length >= 2 && part.startsWith("\"") && part.endsWith("\"") && !part.endsWith("\\\"")
        val plain = androidUnescape(if (quoted) part.substring(1, part.length - 1) else part)
        if (oldText !in plain) return part
        val result = androidEscape(plain.replace(oldText, newText))
        return if (quoted) "\"$result\"" else result
    }
    val result = StringBuilder()
    var position = 0
    tag.findAll(content).forEach {
        result.append(edit(content.substring(position, it.range.first))).append(it.value)
        position = it.range.last + 1
    }
    return result.append(edit(content.substring(position))).toString()
}

private fun androidUnescape(value: String): String {
    val xml = value.replace("&lt;", "<").replace("&gt;", ">").replace("&quot;", "\"")
        .replace("&apos;", "'").replace("&amp;", "&")
    return Regex("""\\(u[0-9a-fA-F]{4}|.)""").replace(xml) {
        val code = it.groupValues[1]
        when {
            code == "n" -> "\n"
            code == "t" -> "\t"
            code.length == 5 -> code.drop(1).toInt(16).toChar().toString()
            else -> code
        }
    }
}

/* =====================================================================
 * Intern – das musst du zum Benutzen nicht verstehen
 * ===================================================================== */

private val primitives = mapOf(
    "void" to "V", "boolean" to "Z", "byte" to "B", "short" to "S", "char" to "C",
    "int" to "I", "long" to "J", "float" to "F", "double" to "D",
)

/** "com.example.App" -> "Lcom/example/App;" */
private fun toType(name: String): String = when {
    name in primitives -> primitives.getValue(name)
    name in primitives.values -> name
    name.startsWith("[") || (name.startsWith("L") && name.endsWith(";")) -> name
    name.endsWith("[]") -> "[" + toType(name.dropLast(2))
    name == "String" -> "Ljava/lang/String;"
    else -> "L" + name.replace('.', '/') + ";"
}

/** "Lcom/example/App;" -> "com.example.App" */
private fun javaName(type: String): String = when {
    type.startsWith("[") -> javaName(type.drop(1)) + "[]"
    type.startsWith("L") -> type.drop(1).dropLast(1).replace('/', '.')
    else -> primitives.entries.firstOrNull { it.value == type }?.key ?: type
}

private fun isObject(type: String) = type.startsWith("L") || type.startsWith("[")

private fun onlyMethod(fingerprint: Fingerprint) = run {
    val matches = fingerprint.matchAllOrNull().orEmpty()
    if (matches.size != 1) showMatches(fingerprint)
    check(matches.size == 1) { "Fingerprint braucht genau 1 Treffer, hat aber ${matches.size}: $fingerprint" }
    matches.single().method.also {
        check(!it.name.startsWith("<")) { "Konstruktoren werden nicht unterstützt" }
        check(it.implementation != null) { "${it.name} hat keinen Code (abstract/native)" }
    }
}

private class JavaMethod(val reference: String, val parameters: List<String>, val returnType: String)

private fun findJavaMethod(javaClass: String, javaMethod: String): JavaMethod {
    val type = toType(javaClass)
    val clazz = classDefByOrNull(type)
        ?: error("Java-Klasse $javaClass fehlt. extendWith(...) vergessen?")
    val method = clazz.methods.singleOrNull {
        it.name == javaMethod &&
                AccessFlags.STATIC.isSet(it.accessFlags) &&
                AccessFlags.PUBLIC.isSet(it.accessFlags)
    } ?: error("$javaClass braucht genau eine 'public static' Methode namens $javaMethod")
    val params = method.parameterTypes.map { it.toString() }
    return JavaMethod(
        "$type->$javaMethod(${params.joinToString("")})${method.returnType}",
        params,
        method.returnType,
    )
}

private fun fits(javaType: String, appType: String) =
    javaType == appType || (javaType == "Ljava/lang/Object;" && isObject(appType))

private fun checkResultType(appType: String, javaType: String) {
    check(fits(javaType, appType)) {
        "Rückgabetyp passt nicht: App braucht ${javaName(appType)}, Java liefert ${javaName(javaType)}"
    }
}

private fun cast(register: Int, appType: String, javaType: String) =
    if (appType == javaType) "" else "check-cast v$register, $appType\n"

private fun callWithOriginalParameters(
    java: JavaMethod,
    classType: String,
    parameterTypes: List<String>,
    isStatic: Boolean,
): String {
    if (java.parameters.isEmpty()) return "invoke-static {}, ${java.reference}"

    val expected = (if (isStatic) emptyList() else listOf(classType)) + parameterTypes
    check(
        java.parameters.size == expected.size &&
                java.parameters.zip(expected).all { (j, a) -> fits(j, a) },
    ) { "Java-Parameter passen nicht. Erwartet: (${expected.joinToString { javaName(it) }})" }

    // long und double belegen zwei Register.
    val registers = expected.size + expected.count { it == "J" || it == "D" }
    return "invoke-static/range {p0 .. p${registers - 1}}, ${java.reference}"
}

private fun smaliEscape(value: String) =
    value.replace("\\", "\\\\").replace("\"", "\\\"")
        .replace("\n", "\\n").replace("\r", "\\r").replace("\t", "\\t")

private fun androidEscape(value: String): String {
    val escaped = value.replace("\\", "\\\\").replace("'", "\\'").replace("\"", "\\\"")
        .replace("\n", "\\n").replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
    return if (escaped.startsWith("@") || escaped.startsWith("?")) "\\$escaped" else escaped
}
