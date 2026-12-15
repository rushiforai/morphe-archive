# Benson's Patches

Eine Sammlung inoffizieller [Morphe](https://morphe.software)-Patches für Android-Apps.
Dieses Repo enthält keine Teile der Apps: Die Patches ändern die APK erst beim Patchen auf deinem Gerät.

<!-- PATCHES_START -->
> **[v1.1.1](https://github.com/Bensonheimer992/Morphe-Patches/releases/tag/v1.1.1)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**5 patches** across **2 apps**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | [**360° online 2.0**](PATCHES.md#360-online-20-dedegenerclicklearnforms) | 4 | `25.2.9` | [`de.degener.clicklearn.forms`](https://play.google.com/store/apps/details?id=de.degener.clicklearn.forms) |
| 2 | [**3CX**](PATCHES.md#3cx-comtcxsipphone14) | 1 | `20.8.0` | [`com.tcx.sipphone14`](https://play.google.com/store/apps/details?id=com.tcx.sipphone14) |
<!-- PATCHES_END -->

## Apps

### 360° online 2.0 (Fahrschul-Lern-App)

Package `de.degener.clicklearn.forms`, Version **25.2.9**. Die Patches machen die App im **Hochformat** benutzbar.
Sie ändern ausschließlich Bildschirmausrichtung und Anzeige-Layout, nichts an Lizenz, Login, Inhalten oder Daten.

| Patch | Was er tut |
|---|---|
| **Allow portrait orientation** | Hebt die Querformat-Sperre auf (Manifest: `sensorLandscape` → `fullUser`). Die App dreht sich mit dem Gerät und respektiert „Automatisch drehen“. |
| **Portrait start page layout** | Startseite im Hochformat: Die Kacheln („Lernen nach Themen“, „Prüfungssimulation“, …) stehen untereinander und scrollen senkrecht. Logo und Titelleiste bleiben oben. Im Querformat bleibt die Startseite wie im Original. |
| **Portrait question filter layout** | Seite „Fragenfilter“ im Hochformat: Die Kacheln („Verkehrszeichen“, „falsche Fragen“, …) stehen untereinander und scrollen senkrecht. Im Querformat bleibt die Seite wie im Original. |
| **Portrait question layout** | Fragenseite (Lernen nach Themen, Prüfungssimulation) im Hochformat: Fragetext oben, darunter Bild bzw. Video in voller Breite, darunter die Antworten. Im Querformat bleibt die Seite wie im Original. Option **Picture height in portrait** (Standard 250 dp): Höhe des Bildes im Hochformat. |

Jeder Patch lässt sich in Morphe Manager einzeln an- und abschalten. Die drei Layout-Patches wirken nur
zusammen mit „Allow portrait orientation“, sonst kommt die App nie ins Hochformat.

### 3CX (eigenes Firebase-Projekt)

Package `com.tcx.sipphone14`, Version **20.8.0**. Andere Versionen sind experimentell. Google Play liefert 3CX nur als
Split-APKs aus, Morphe nimmt sie als `.xapk`, `.apkm` oder `.apks` und fügt sie zusammen. Der Patch ändert nur die
Firebase-Konfiguration, nichts an Lizenz, Login oder Anrufen.

| Patch | Was er tut |
|---|---|
| **Custom Firebase configuration** | Ersetzt das Firebase-Projekt der App (`cx-firebase-push` von 3CX) durch das einer `google-services.json`: die acht Strings, die das google-services-Plugin daraus erzeugt (`google_app_id`, `gcm_defaultSenderId`, `google_api_key`, `project_id`, …). Standardmäßig aus. Option **google-services.json** (Pflicht): die Datei deines Firebase-Projekts, mit einer Android-App für `com.tcx.sipphone14`. |

- **Danach kommen keine Pushes der 3CX-Anlage mehr an.** Die App meldet der Anlage nur ihr FCM-Token. Ein Token
  deines Projekts kann nur mit den Zugangsdaten deines Projekts beliefert werden, 3CX sendet aber immer mit seinen
  eigenen (die Einstellung für ein eigenes Firebase-Projekt hat 3CX mit V16 Update 8 entfernt). Der Patch nützt also
  nur, wenn etwas anderes die Pushes mit deinem Firebase-Projekt sendet. Ohne Push in 3CX „Keep active“ einschalten,
  damit die App verbunden bleibt.
- Der Patch bricht ab, wenn die Datei kein JSON ist, `project_number`, `project_id`, `mobilesdk_app_id` oder
  `api_key` fehlen, die App-ID nicht zur Projektnummer passt oder kein Client für `com.tcx.sipphone14` darin steht.
- Morphe Manager zeigt die Datei-Option nur im Expert-Modus. Er reicht dem Patch einen Pfad weiter, keine Kopie der
  Datei. Dafür in den Einstellungen „Custom file picker“ einschalten und den Zugriff auf alle Dateien erlauben.
- Am PC: `java -jar morphe-desktop-<version>-all.jar patch -p patches-<version>.mpp -e "Custom Firebase configuration" -O googleServicesJson=/pfad/google-services.json 3cx.xapk`
- Auf einem Gerät getestet: Der Patch lässt sich anwenden und funktioniert. Nicht getestet: Push-Zustellung über ein
  eigenes Firebase-Projekt (siehe oben). Außerdem geprüft: Unit-Tests und eine gepatchte APK, in der sich nur die acht
  Firebase-Strings vom Original unterscheiden.

## Patch-Quelle in Morphe Manager hinzufügen

1. Morphe Manager öffnen → **Patch-Quellen** → **Add patch source** → **Remote** (Adresse statt lokaler Datei).
2. Als Adresse eintragen: `https://github.com/Bensonheimer992/Morphe-Patches`
   Alternativ auf dem Handy diesen Link öffnen:
   [Zu Morphe hinzufügen](https://morphe.software/add-source?github=Bensonheimer992/Morphe-Patches)
3. Der Manager lädt das neueste Release (`patches-<version>.mpp`) und meldet künftige Releases von selbst als Update.
   Du musst keine `.mpp`-Datei mehr aufs Handy kopieren.

## Patchen

1. Die Original-APK der gewünschten App in der passenden Version bereithalten (z. B. von deinem eigenen Gerät
   gesichert). Die unterstützte Version steht in der Tabelle oben, bei 360° online 2.0 ist es **25.2.9**.
2. In Morphe Manager die App wählen, die APK auswählen, die gewünschten Patches anhaken und bei Bedarf die
   Bildhöhe einstellen, dann patchen und installieren.
3. Die gepatchte App ist anders signiert als die Play-Store-Version. Deshalb vorher das Original deinstallieren
   (lokale App-Daten gehen dabei verloren). Es gibt danach keine Play-Updates mehr: Eine neue App-Version muss
   neu gepatcht werden.

Andere App-Versionen sind als „experimentell“ markiert. Jeder Patch sucht genau die Stellen, die er ändert, und
bricht mit einer Fehlermeldung ab, wenn er sie nicht eindeutig findet. Er ändert dann nichts falsch.

## Fehlersuche

Stürzt die App ab oder sieht eine Seite falsch aus:

1. **Verursacher finden:** In Morphe Manager neu patchen und dabei einen Layout-Patch abwählen, z. B. zuerst
   „Portrait question filter layout“, dann „Portrait question layout“, dann „Portrait start page layout“. Nur
   „Allow portrait orientation“ allein ändert lediglich das Manifest.
2. **Log aufzeichnen** (USB-Debugging an, [Android-Plattform-Tools](https://developer.android.com/tools/releases/platform-tools)):
   ```sh
   adb logcat -c
   # App starten und den Fehler auslösen, dann:
   adb logcat -d > log.txt
   grep -iE "fatal|exception|mono-rt|monodroid|xamarin" log.txt
   ```
   Typische Hinweise: `XamlParseException` (Fehler im eingefügten XAML-Style), `StaticResource not found for key
   ContentViews/FrageView.xaml`, `ContentPages/HauptmenuXamlPage.xaml` bzw. `ContentPages/FragenFilterXamlPage.xaml`
   (Style fehlt), `ArgumentNullException` mit `targetObject` (ein benanntes Element fehlt).
3. Ein Issue in diesem Repo anlegen, mit Log, Handy-Modell, Android-Version und den gewählten Patches.

## Repo auf GitHub einrichten (einmalig)

Das Repo ist unter https://github.com/Bensonheimer992/Morphe-Patches angelegt (öffentlich, damit Morphe Manager
Releases ohne Anmeldung lesen kann). Hochladen:

```sh
git remote add origin git@github.com:Bensonheimer992/Morphe-Patches.git
git push -u origin main
```

Der Push startet unter **Actions** den Workflow **Release**. Er baut die Patches und legt das Release `v1.0.0`
mit `patches-1.0.0.mpp` an. Danach committet er `patches-bundle.json` (Download-Adresse für Morphe Manager),
`patches-list.json`, `PATCHES.md`, `CHANGELOG.md` und die Patch-Liste in dieser README. Bricht er beim Pushen
mit 403 ab: Settings → Actions → General → Workflow permissions → „Read and write permissions“.
Danach die Patch-Quelle in Morphe Manager hinzufügen (siehe oben).

**Neue Version veröffentlichen:** Änderungen mit einer Commit-Nachricht nach
[Conventional Commits](https://www.conventionalcommits.org/de/) pushen: `fix: …` ergibt 1.0.**1**, `feat: …`
ergibt 1.**1**.0, `chore: …` erzeugt kein Release. Releases nie von Hand anlegen und die erzeugten Dateien
(`patches-bundle.json`, `patches-list.json`, `PATCHES.md`, `CHANGELOG.md`) nicht von Hand ändern.

Optional lassen sich Releases signieren (Morphe Manager lehnt dann ausgetauschte Dateien ab):
`./gradlew generateSigningKey`, `morphe-signing.pub` committen, den Inhalt von `morphe-signing.key` als
Repository-Secret `MORPHE_SIGNING_KEY` hinterlegen und die Datei löschen.

## Selbst bauen

Voraussetzungen: JDK 17 oder neuer, Git, Internet (Gradle Plugin Portal, Maven Central, Google Maven, JitPack, GitHub).
Ein GitHub-Token ist nicht nötig.

```sh
./scripts/bootstrap-deps.sh     # klont Morphe Patcher v2.8.2 und das Gradle-Plugin v2.1.2 nach deps/
./gradlew buildAndroid          # → patches/build/libs/patches-<version>.mpp
./gradlew :patches:test         # Tests von LZ4, Assembly-Store, IL-Edit und google-services.json
```

Anwenden am PC mit [Morphe Desktop](https://github.com/MorpheApp/morphe-desktop):
`java -jar morphe-desktop-<version>-all.jar patch -p patches/build/libs/patches-1.0.0.mpp 360online.apk`
(Option z. B. mit `-e "Portrait question layout" -O pictureHeight=300`).

**Warum aus den Quellen statt aus GitHub Packages?** Das Morphe-Template lädt Gradle-Plugin und Patcher aus der
GitHub-Packages-Registry von MorpheApp. Die verlangt auch zum Lesen ein Token, lokal ein persönliches, in Actions
ein `GITHUB_TOKEN` mit Zugriff auf diese Registry. Beide Projekte sind aber öffentlich auf GitHub, und ihre
übrigen Abhängigkeiten liegen in öffentlichen Repositories. `scripts/bootstrap-deps.sh` klont die festen Tags
(Commit-Hashes werden geprüft), Gradle baut sie per `includeBuild` mit. So läuft der Build lokal und in GitHub
Actions auf demselben Weg und hängt nicht von Token-Rechten ab. Beim Aktualisieren des Patchers Tag und Commit im
Skript und `morphe-patcher` in `gradle/libs.versions.toml` gemeinsam ändern.

## Wie die Layout-Patches funktionieren

Die App ist mit Xamarin.Forms 5 gebaut. Ihre Logik steckt in `assemblies/assemblies.blob` (Xamarin-Assembly-Store,
Einträge LZ4-komprimiert). Startseite, Fragenfilter und Fragenseite (`HauptmenuXamlPage`, `FragenFilterXamlPage`,
`FrageView` in `ClickLearn.Mobile.Forms.dll`) sind per XamlC zu IL kompiliert. Nur `App.xaml` mit den globalen Styles liegt als Text vor und wird zur Laufzeit
gelesen. Beim Patchen passiert Folgendes:

- Die Patches entpacken die Assembly aus dem Store und ändern einzelne IL-Befehle **in gleicher Länge**: Die Seite
  lädt einen eigenen Style statt `PageDefault`. Zuweisungen, die der Style übernimmt, werden durch `pop` ersetzt.
  Die unbenannten Kachel-Container der Startseite werden unter den Namen von vier Kacheln registriert. Auf der
  Fragenfilter-Seite registrieren die Befehle, die die Ausrichtung der Container setzten, stattdessen deren Namen.
  Weil das erst nach dem Style geschieht, wartet ihr Trigger zusätzlich, bis die Seite ihren Inhalt hat. Vorher
  prüfen die Patches, dass genau die erwarteten Befehle dort stehen.
- In `App.xaml` werden die Kommentare entfernt und an ihrer Stelle die neuen Styles eingefügt. Die Ressource behält
  ihre Länge, Datei und Metadaten verschieben sich nicht.
- Die Styles schalten über `DataTrigger` auf `Device.Info.CurrentOrientation`: Hochformat → neues Layout,
  Querformat → Werte der Original-App. Die App setzt diesen Wert bei jeder Drehung.
- Die Assembly wird neu LZ4-komprimiert (mit Kontroll-Entpacken) und im Store ersetzt. Die Datei bleibt in der APK
  unkomprimiert gespeichert, wie Xamarin es verlangt.

Code: [`patches/src/main/kotlin/app/degener/patches`](patches/src/main/kotlin/app/degener/patches).

## Lizenz

GPLv3, siehe [LICENSE](LICENSE), dazu der [NOTICE](NOTICE) des Morphe-Patches-Templates, auf dem dieses Repo beruht.
„360° online“ und „Degener“ gehören ihren Inhabern. Dieses Projekt steht in keiner Verbindung zu ihnen oder zum
Morphe-Projekt.
