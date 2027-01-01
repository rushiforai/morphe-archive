# Benson's Patches

Eine Sammlung inoffizieller [Morphe](https://morphe.software)-Patches für Android-Apps.
Dieses Repo enthält keine Teile der Apps: Die Patches ändern die APK erst beim Patchen auf deinem Gerät.

<!-- PATCHES_START -->
> **[v1.6.0](https://github.com/Bensonheimer992/Morphe-Patches/releases/tag/v1.6.0)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**18 patches** across **4 apps**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | [**360° online 2.0**](PATCHES.md#360-online-20-dedegenerclicklearnforms) | 4 | `25.2.9` | [`de.degener.clicklearn.forms`](https://play.google.com/store/apps/details?id=de.degener.clicklearn.forms) |
| 2 | [**3CX**](PATCHES.md#3cx-comtcxsipphone14) | 2 | `20.8.0` | [`com.tcx.sipphone14`](https://play.google.com/store/apps/details?id=com.tcx.sipphone14) |
| 3 | [**Fully Kiosk Browser**](PATCHES.md#fully-kiosk-browser-deozerovfully) | 5 | `62` | [`de.ozerov.fully`](https://play.google.com/store/apps/details?id=de.ozerov.fully) |
| 4 | [**School Planner**](PATCHES.md#school-planner-daldevandroidgradehelper) | 7 | `9.1.0` | [`daldev.android.gradehelper`](https://play.google.com/store/apps/details?id=daldev.android.gradehelper) |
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

### 3CX

Package `com.tcx.sipphone14`, Version **20.8.0**. Andere Versionen sind experimentell. Google Play liefert 3CX nur als
Split-APKs aus, Morphe nimmt sie als `.xapk`, `.apkm` oder `.apks` und fügt sie zusammen. Die Patches ändern nur Farben
bzw. die Firebase-Konfiguration. Lizenz, Login und Anrufe bleiben unverändert. Du kannst beide Patches einzeln oder
zusammen verwenden.

| Patch | Was er tut |
|---|---|
| **AMOLED black theme** | Setzt im Dunkelmodus den Hintergrund der Hauptansicht, der Chats, der Titelleiste, der unteren Tab-Leiste und des Seitenmenüs auf echtes Schwarz (`#000000`). AMOLED-Displays schalten diese Pixel aus. Der Patch ist standardmäßig an. |
| **Custom Firebase configuration** | Ersetzt das Firebase-Projekt der App (`cx-firebase-push` von 3CX) durch das einer `google-services.json`: die acht Strings, die das google-services-Plugin daraus erzeugt (`google_app_id`, `gcm_defaultSenderId`, `google_api_key`, `project_id`, …). Standardmäßig aus. Option **google-services.json** (Pflicht): die Datei deines Firebase-Projekts, mit einer Android-App für `com.tcx.sipphone14`. |

#### AMOLED black theme

- Wähle in 3CX unter Einstellungen → „Application Theme“ die Option „Dark“ oder bei dunklem Android-Design
  „System Default“. Das helle Theme bleibt unverändert.
- Dialoge, Panels, die Chat-Eingabe und der aktive Anruf sind standardmäßig dunkelgrau (`#121212`). Mit der Option
  **Black surfaces** werden auch diese Flächen schwarz. Die Option ist standardmäßig aus und in Morphe Manager
  nur im Expert-Modus sichtbar.
- Texte, Icons, Akzent- und Statusfarben, Chat-Blasen, Knöpfe, Bilder und Videos bleiben unverändert. Das gilt auch
  für den Startbildschirm, die Farbverläufe bei eingehenden Anrufen, im Einrichtungsassistenten und im
  QR-Fehlerdialog, die Aufnahme- und Emoji-Leiste im Chat, den Bildzuschnitt und „Credits“.
- Der Patch wurde mit Unit-Tests und gepatchten APKs geprüft, auch zusammen mit „Custom Firebase configuration“.
  Ein Test auf einem Gerät steht noch aus.

#### Custom Firebase configuration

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

### Fully Kiosk Browser

Für `de.ozerov.fully`, Version **62** (Build 101551). Verwende die
[Standard-APK des Herstellers](https://www.fully-kiosk.com/files/2026/12/Fully-Kiosk-Browser-v62.apk).
Die EMM-Variante und andere Versionen sind nicht getestet.

| Patch | Standard | Wirkung |
|---|---|---|
| **Local PLUS** | An | Blendet das Wasserzeichen, Testhinweise und den Hinweis auf die aktuelle PIN aus. Geräteinfo, JavaScript, Remote Admin und MQTT melden PLUS. |
| **Disable crash reporting** | Aus | Überspringt die Einrichtung des Sentry-Absturzberichts in Fully. |
| **Block third-party cookies** | Aus | Sperrt Drittanbieter-Cookies in WebViews. Eingebettete Anmeldungen können dadurch scheitern. |
| **Require tap for media** | Aus | Medien starten erst nach einer Nutzeraktion. Für automatisch abspielende Displays ausgeschaltet lassen. |
| **Restrict local file pages** | Aus | Schränkt den Zugriff lokaler Webseiten auf andere Dateien und fremde Quellen ein. Das kann Offline-Dashboards beeinträchtigen. |

Die gewünschten PLUS-Funktionen schaltest du in Fully selbst ein. Die Lizenzprüfung und der Zugriff auf
Fully Cloud bleiben unverändert. **Vor der Installation die Einstellungen exportieren und die Kiosk-PIN
sicher aufbewahren.** Der PIN-Hinweis entfällt mit Local PLUS.

Beide Varianten (Standardeinstellungen und alle fünf Patches) wurden anhand der APK-Signaturen und des
erzeugten Bytecodes geprüft. Ein Test auf einem Android-Gerät steht noch aus.

### School Planner

Für `daldev.android.gradehelper`, Version **9.1.0** (Build 720). Verwende das vollständige
[XAPK von APKPure](https://apkpure.net/school-planner/daldev.android.gradehelper/download/9.1.0).
Morphe fügt die Basis-APK mit den Sprach-, Bildschirm- und Prozessorvarianten zusammen.

| Patch | Standard | Wirkung |
|---|---|---|
| **Prevent Play Store redirect** | An | Deaktiviert die Installationsprüfung beim Start, die bei einer gepatchten App zum Play Store weiterleiten kann. |
| **Remove ads and Premium prompts** | An | Stoppt das Laden und Anzeigen von Vollbildwerbung und überspringt die Abfrage zur Werbeeinwilligung. Blendet die Premium-Angebote auf der Startseite, im Seitenmenü, im Konto und bei Cloud Sync aus. |
| **Hide rating prompt** | An | Unterdrückt die Aufforderung, die App bei Google Play zu bewerten. |
| **Hide iOS and Mac promotion** | An | Entfernt den Hinweis auf die iOS- und Mac-Version aus dem Seitenmenü. |
| **Local and WebDAV backups** | Aus | Ergänzt lokale Dateisicherungen und eine automatische WebDAV-Synchronisierung mit Ordnerauswahl, einem Sender und schreibgeschützten Empfängern. |
| **Disable Firebase Analytics** | Aus | Deaktiviert die Datenerfassung durch Firebase Analytics. |
| **Disable automatic crash reports** | Aus | Schaltet das automatische Hochladen von Absturzberichten über Firebase Crashlytics aus. Berichte können lokal gespeichert bleiben. |

Die Anmeldung und die Verwaltung bestehender Käufe bleiben zugänglich. Kostenpflichtige Funktionen erfordern
weiterhin Premium. **Sichere deine Daten vor der Deinstallation des Originals.** Durch die geänderte Signatur
kann die Google-Anmeldung in der gepatchten App scheitern.

#### Lokale Sicherung und WebDAV-Synchronisierung

Aktiviere beim Patchen **Local and WebDAV backups**. Öffne in der App **Einstellungen → Sicherung und
Wiederherstellung**. Unter **Dieses Gerät** kannst du deine Planer als Datei exportieren oder eine
`backup-db.realm` wiederherstellen, die du zum Beispiel aus Google Drive heruntergeladen hast.
Ältere `.db`-Sicherungen werden nicht unterstützt.

**Exportiere zuerst alle Daten, die du behalten möchtest.** Beim Wiederherstellen und auf Empfängern
ersetzt die App die gesamte lokale Planerdatenbank. Änderungen werden nicht zusammengeführt.
Die Synchronisierung überschreibt immer dieselbe Serverdatei. Bewahre separate Sicherungen auf.

1. Öffne auf dem Gerät mit den aktuellen Daten **WebDAV sync → Sync settings** und wähle **Sender**.
   Gib unter **WebDAV root URL** die HTTPS-Adresse deines WebDAV-Verzeichnisses ein, etwa
   `https://cloud.example.org/remote.php/dav/files/anna/`. Trage Benutzername und App-Passwort ein.
2. Öffne **Browse folders**, navigiere zum gewünschten Ordner und tippe auf **Use folder**.
   Du kannst den Pfad auch direkt unter **Folder** eingeben, etwa `/Schule/Planer`. Mit `/` wählst du
   das Stammverzeichnis. Der Ordner muss bereits existieren. Prüfe den Dateinamen unter **File name**
   (Vorgabe `sync.realm`), tippe auf **Save** und bestätige den Upload. Verwende nur einen Sender pro Datei.
3. Warte auf die erste erfolgreiche Synchronisierung. Wähle auf den weiteren Geräten **Receiver**
   und stelle dort denselben Ordner und Dateinamen ein. Bestätige einmalig, dass die Serverdaten
   die lokalen Planer ersetzen dürfen. Empfänger laden nur herunter und zeigen offline die letzte
   erfolgreiche Kopie an. Bearbeite die Planer auf dem Sender.
4. Wähle pro Gerät unter **Background sync** ein Intervall von 15 oder 30 Minuten, 1, 3, 6 oder
   12 Stunden, täglich oder **Off**. Android kann Hintergrundaufträge verzögern. Auf dem Sender
   schaltest du mit **Sync after edits** das Hochladen kurz nach Änderungen unabhängig davon ein oder aus.
   Bei aktiver Rolle synchronisiert die App auch beim Öffnen und über **Sync now**.
5. Mit **This device → Off** beendest du die Synchronisierung, löschst die gespeicherten Zugangsdaten
   und kannst den aktuellen lokalen Stand wieder bearbeiten oder eine Datei importieren.

Beim Update bleiben bisherige Dateiadressen erhalten. Der Ordner der bisherigen Datei wird als
**WebDAV root URL** übernommen. Bei einem Ordnerwechsel bleibt die alte Serverdatei erhalten.
Stelle auch alle Empfänger auf die neue Datei um. Ändert sich die Stammadresse oder der Benutzername,
gib das App-Passwort erneut ein. Die App speichert es mit einem Schlüssel aus dem Android Keystore
nur auf diesem Gerät.

Die Serverdatei enthält persönliche Daten und ist durch den Patch nicht zusätzlich verschlüsselt.
Der Server muss HTTP Basic über HTTPS, HEAD, GET, bedingte PUT-Anfragen und starke ETags unterstützen.
**Browse folders** verwendet zusätzlich `PROPFIND` mit `Depth: 1`. Wenn der Server das Auflisten
von Ordnern blockiert, verwende die manuelle Pfadeingabe.
Die Datei darf maximal 128 MiB groß sein. Wenn ein anderes Gerät die Datei ersetzt oder löscht,
stoppt der Sender den Upload. Prüfe den Serverstand, bevor du den Upload über **Sync settings → Save**
erneut bestätigst.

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

Bei 360° online 2.0 und 3CX sind andere App-Versionen als „experimentell“ markiert. Die Patches für
Fully Kiosk Browser sind auf die Standard-APK der Version 62 beschränkt, die für School Planner auf 9.1.0 (Build 720).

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
./gradlew :patches:test         # Tests von LZ4, Assembly-Store, IL-Edit, google-services.json und AMOLED-Theme
```

Anwenden am PC mit [Morphe Desktop](https://github.com/MorpheApp/morphe-desktop):
`java -jar morphe-desktop-<version>-all.jar patch -p patches/build/libs/patches-1.0.0.mpp 360online.apk`
(Option z. B. mit `-e "Portrait question layout" -O pictureHeight=300`).

Optional kannst du beide Fully-Varianten mit der Original-APK und Morphe Desktop prüfen.
Das Skript prüft die Prüfsumme der Eingabe, die APK-Signaturen und die betroffenen DEX-Anweisungen.
Es löscht die beiden Test-APKs anschließend wieder.

```sh
version=$(awk '$1 == "version" {print $NF}' gradle.properties)
./scripts/fully/verify.sh morphe-desktop-2.7.0-all.jar "patches/build/libs/patches-$version.mpp" Fully-Kiosk-Browser-v62.apk
```

Für School Planner prüft das folgende Skript die Standardeinstellung, den Startpatch allein, zwei Kombinationen
ohne Startpatch, den Sicherungspatch allein und alle sieben Patches zusammen. Es vergleicht den Bytecode mit
der Original-APK und prüft Signaturen, Startkomponenten, Sicherungsfunktionen, die WebDAV-Ordnerauswahl,
den geschützten WebDAV-Dienst, die Schreibsperre der Empfänger und die Firebase-Einstellungen.

```sh
version=$(awk '$1 == "version" {print $NF}' gradle.properties)
./scripts/schoolplanner/verify.sh morphe-desktop-2.7.0-all.jar "patches/build/libs/patches-$version.mpp" School-Planner-9.1.0.xapk
```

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
