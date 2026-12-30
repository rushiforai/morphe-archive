# PatchUtils: Anleitung

`PatchUtils.kt` enthält Hilfsfunktionen für Morphe-Patches. Du suchst eine Methode, prüfst den Treffer und änderst sie. Smali musst du nicht schreiben.

## 1. Begriffe

| Begriff | Bedeutung |
|---|---|
| APK | Installationsdatei einer Android-App |
| Patch | Kotlin-Anweisung, was an der APK geändert wird |
| Methode | ein Stück Programmcode, das eine Aufgabe erledigt |
| Fingerprint | Steckbrief, mit dem Morphe eine Methode wiederfindet |
| Extension | dein eigener Java-Code, der in die App eingebaut wird |
| Verschleierung | Namen sind zu `a`, `b`, `c` gekürzt und ändern sich mit Updates |

## 2. Ablauf

1. `PatchUtils.kt` in dein Patch-Projekt legen (Paket `at.libmatti.morphe.patches.shared`).
2. Die APK in JADX öffnen und die passende Stelle suchen.
3. Fingerprint bauen und mit `showMatches` prüfen.
4. Ändern, Patch anwenden, App testen.

```kotlin
val examplePatch = patch(name = "Beispiel", description = "Zeigt PatchUtils.") {
    // hier compatibleWith(...) für deine App eintragen
    extendWith("extensions/extension.mpe") // nur für eigenen Java-Code
 
    execute {
        val tracking = fingerprintByName("com.example.app.Analytics", "sendEvent")
        showMatches(tracking)
        skipMethod(tracking)
 
        replaceString("Hello", "Hi")
        setText("app_name", "Meine App")
    }
}
```

Alle `com.example`-Namen sind erfunden. Ersetze sie durch die Namen deiner App.

## 3. Methoden suchen

| Funktion | Wann? |
|---|---|
| `fingerprintByName(klasse, methode, parameters?, returnType?)` | Namen sind lesbar |
| `fingerprintByText(vararg texte, returnType?)` | verschleierte App, aber bekannte Texte |
| `fingerprintByCall(klasse, methode)` | die Methode ruft eine bekannte Funktion auf |
| `showMatches(fingerprint)` | Treffer anzeigen, ändert nichts |
| `showMethods(klasse)` | alle Methoden einer Klasse anzeigen |

```kotlin
val a = fingerprintByName("com.example.app.Home", "getGreeting", listOf("String"))
val b = fingerprintByText("Checking for update", returnType = "void")
val c = fingerprintByCall("android.webkit.WebView", "loadUrl")
```

Bei `fingerprintByText` müssen die Texte exakt stimmen und in dieser Reihenfolge vorkommen.

## 4. Feste Rückgabewerte

Diese Funktionen brauchen einen Fingerprint mit **genau einem** Treffer.

| Funktion | Ergebnis |
|---|---|
| `returnTrue(fp)` / `returnFalse(fp)` | immer `true` oder `false` |
| `returnNumber(fp, 3)` | immer diese `int`-Zahl |
| `returnText(fp, "...")` | immer dieser Text |
| `returnNull(fp)` | immer `null` (kann die App abstürzen lassen) |
| `skipMethod(fp)` | eine `void`-Methode tut nichts mehr |

## 5. Eigener Java-Code

| Funktion | Wirkung |
|---|---|
| `replaceWithJava(fp, JAVA, "name")` | deine Methode ersetzt das Original |
| `runBefore(fp, JAVA, "name")` | deine Methode läuft vorher, danach das Original |
| `changeResult(fp, JAVA, "name")` | deine Methode verändert das Ergebnis |

`JAVA` ist der Klassenname, z.B. `"at.libmatti.extension.ExamplePatches"`. Deine Methoden müssen `public static` sein.

Bei `replaceWithJava` und `runBefore` hat deine Methode **keine** Parameter oder **alle**: zuerst das Objekt selbst (nicht bei `static`), dann die Originalparameter.

```java
package at.libmatti.extension;
 
public class ExamplePatches {
    // App: String getGreeting(String name)
    public static String greeting(Object self, String name) {
        return "Servus, " + name + "!";
    }
 
    // für changeResult: altes Ergebnis rein, neues raus
    public static int limitColumns(int original) {
        return Math.min(original, 3);
    }
}
```

## 6. Texte im Code austauschen

Ohne Fingerprint wird **überall** getauscht, mit Fingerprint **nur in dieser Methode**.

| Funktion | Beispiel | Aus `"Hello World"` wird |
|---|---|---|
| `replaceString` | `replaceString("Hello", "Hi")` | unverändert (nur exakte Treffer) |
| `replaceStringPart` | `replaceStringPart("Hello", "Hi")` | `"Hi World"` |
| `replaceStringRegex` | `replaceStringRegex(Regex("(?i)hello"), "Hi")` | `"Hi World"` |
| `replaceStrings` | `replaceStrings(mapOf("Hello World" to "Hi"))` | `"Hi"` |
| `replaceStringInClass` | `replaceStringInClass("com.example.app.Home", "Hello", "Hi")` | unverändert (nur exakte Treffer) |

```kotlin
findStrings("Hello") // zuerst nachsehen, wo der Text steht
 
val greeting = fingerprintByName("com.example.app.Home", "getGreeting")
replaceString("Hello", "Hi", greeting) // nur in dieser Methode
```

- Tausche möglichst mit Fingerprint. Überall zu tauschen trifft auch Bibliotheken und deinen Java-Code und kann interne Schlüssel kaputt machen.
- Nicht gefunden werden Texte aus `strings.xml`, vom Server, aus nativen Bibliotheken oder aus Dateien.
- Zusammengesetzte Texte (`"Hello " + name`) stehen oft nur in Teilen im Code. Nimm dann `replaceStringPart`.

## 7. Werbung laden (AdMob)

- `logAdLoadCalls()` schreibt ins Log, wo Banner, Interstitials und App-Open-Anzeigen geladen werden.
- `removeInterstitialLoading()` entfernt die Ladeaufrufe für Interstitials.

## 8. Texte, Bilder und Dateien

| Funktion | Beispiel |
|---|---|
| `setText(name, text, vararg sprachen)` | `setText("welcome", "Servus!", "de")` |
| `writeFile(pfad, inhalt)` | `writeFile("assets/config.json", "{}")` |
| `deleteFile(pfad)` | `deleteFile("assets/promo.mp4")` |
| `copyFile(quelle, ziel)` | `copyFile("assets/a.json", "assets/b.json")` |
| `listFiles(anfang, ende)` | `listFiles("assets/", ".json")` |
| `replaceAllFilesNamed(name, inhalt)` | `replaceAllFilesNamed("splash_logo.xml", xml)` |

Bei `setText` ist der erste Wert der Name aus `strings.xml`, nicht der alte Text.

## 9. Häufige Fehler

| Meldung oder Problem | Lösung |
|---|---|
| 0 Treffer | Namen prüfen; innere Klassen heißen `"Aussen\$Innen"` |
| mehrere Treffer | `parameters` oder `returnType` angeben |
| Java-Klasse fehlt | `extendWith(...)` prüfen |
| Java-Methode fehlt | R8-Regel: `-keep class at.libmatti.extension.** { *; }` |
| App stürzt ab | mit `adb logcat` nach `VerifyError` oder `NullPointerException` suchen |

## 10. Extension einrichten (`setup_extension.py`)

Das Script in den Projektordner legen (neben `settings.gradle.kts`) und starten:

```sh
python setup_extension.py          # nur Dateien anlegen
python setup_extension.py --build  # anlegen und bauen
```

Es legt `extensions/extension/` mit `build.gradle.kts`, Manifest und `ExamplePatches.java` an und trägt die R8-Regel ein. Vorhandene Dateien bleiben unverändert. Mit `--package`, `--name` und `--class` änderst du die Namen.

Voraussetzungen: Python 3.8+, ein Projekt aus der Morphe-Vorlage, JDK, Android SDK und eine GitHub-Anmeldung für Gradle (das Script weist darauf hin, wenn sie fehlt).
 
