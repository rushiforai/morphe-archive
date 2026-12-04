# Kompatibilität & Update-Festigkeit – „Filter Notifications“

Stand: 2026-12-03.

## Unterstützte App-Versionen

| App-Version | Status | Grund |
|---|---|---|
| **2026.48.1** | **verifiziert** | Statisch analysiert, gebaut, Bytecode-Checks bestanden (`tests/integration`). Gerätetest: siehe `hardware-acceptance.md`. |
| jede andere Version | **best effort** (automatisch geprüft beim Patchen) | Der Patch deklariert ein „beliebige Version"-Ziel (`AppTarget(version = null)`) und prüft seine Eingriffspunkte zur Patch-Zeit selbst. |

Morphe lässt den Patch damit auch auf neueren Kleinanzeigen-Versionen zu. Er wird aber **nie
blind** angewandt: Jeder Eingriffspunkt wird vor der ersten Bytecode-Änderung validiert
(Prinzip „plan, dann mutieren"). Passt eine Stelle nicht mehr, greift ein Fallback oder der
Patch bricht mit klarer Meldung ab, statt eine kaputte App zu erzeugen.

## Drei-Schichten-Design (warum es Updates übersteht)

Der Patch setzt an drei Stellen an, von „präzise, aber app-spezifisch" bis „grob, aber stabil":

1. **App-Displayer** (`ebk.core.notifications.displayer…`, R8-obfuskiert)
   – Der *bevorzugte* Eingriff. Filtert kurz vor dem Anzeigen, **nach** Tracking, Ungelesen-
   Zählern und internem Event, d. h. ganz ohne Nebenwirkungen. Erkennung nur über stabile
   String-Literale (Channel-IDs, Intent-Extras) + `NotificationManagerCompat.notify`, nicht
   über obfuskierte Namen. Bricht die Erkennung (z. B. nach starker Umstrukturierung), wird
   dieser Teil übersprungen und Schicht 3 übernimmt.

2. **Braze-SDK** (`com.braze.push.BrazePushReceiver$Companion.handlePushNotificationPayload`)
   – SDK-Klassennamen sind nicht obfuskiert und über App-Updates stabil, solange die Braze-
   Version gleich bleibt. Setzt die POST_NOTIFICATIONS-Prüfung auf „verweigert", wodurch Braze
   seinen **eigenen** Skip-Pfad nimmt. Bricht die Erkennung, übernimmt Schicht 3 das Marketing-
   Blocken.

3. **Firebase-Einstieg** (`com.google.firebase.messaging.FirebaseMessagingService.handleIntent(Intent)`)
   – **Öffentliche, stabile SDK-API.** Durch sie läuft *jede* FCM-Nachricht, bevor die App sie
   verteilt – App-Pushes, Braze-Pushes und die Notification-Payloads, die das Firebase-SDK sonst
   im Hintergrund selbst anzeigt. Hier werden die FCM-Daten-Keys direkt gelesen
   (`activity`, `url`/`generic_url`, `_ab`, `gcm.n.e`) und unerwünschte Nachrichten früh
   per `return-void` verworfen.
   - **Immer aktiv** für den vom QA-Review gefundenen Firebase-Notification-Payload-Pfad
     (der sonst am Patch vorbei anzeigt – siehe unten).
   - **Fallback**: Fällt Schicht 1 oder 2 aus, filtert diese Schicht die betroffenen Typen für
     die ganze Nachricht. Preis: Die App-internen Empfangs-Nebenwirkungen (Tracking, Zähler)
     laufen für die unterdrückte Nachricht dann nicht – akzeptabel, weil nur im Ausnahmefall.

Nur über alle drei Schichten hinweg verlieren wir nicht die Anzeige **und** behalten im
Normalfall die Nebenwirkungen.

## Behebt einen Befund des QA-Reviews (Agent C)

Das unabhängige Review (`Kleinanzeigen_Analyse/AgentC_Review.md`, Mängel „Schwere Hoch" #1)
fand, dass das Firebase-SDK Notification-Payloads im Hintergrund direkt über
`FirebaseMessagingService.handleIntent` → `o.P()` anzeigt und dabei `onMessageReceived` und
damit die alte Displayer-/Braze-Logik **umgeht**. Schicht 3 setzt genau vor dieser Weiche an
und schließt die Lücke. Ob der Produktivserver solche Payloads überhaupt sendet, bleibt
**UNPROVEN** – aber der Pfad ist jetzt abgedeckt, falls ja.

## Grenzen / bewusst nicht unterstützt

- **Signatur**: Die gepatchte APK ist neu signiert und ersetzt die Play-Version nur nach
  Deinstallation (oder als umbenannte Zweit-App). FCM-/Login-/Integrity-Auswirkungen einer
  Fremdsignatur sind **UNPROVEN** (siehe `AgentC_Review.md` §8, `hardware-acceptance.md`).
- **Semantik einzelner Typen**: Dass `FOLLOW_AD` = Preisänderung und Empfehlungen =
  `GENERIC_PUSH` mit `/empfehlungen`, ist aus der Entwickler-Simulation plausibel, produktiv
  aber **UNPROVEN**. Deshalb sind diese per Option abschaltbar und `logNotificationTypes`
  erlaubt, echte Typen am Gerät mitzulesen.
- **Sprache**: Es wird **ausschließlich** über stabile, sprachunabhängige Typ-Strings und
  Daten-Keys gefiltert, nie über deutschen Anzeigetext (Vorgabe erfüllt).

## Nach einem Kleinanzeigen-Update – Checkliste

1. In Morphe Manager zeigt die App-Karte ein Update-Zeichen → neu patchen (gleicher Keystore,
   installiert drüber ohne Datenverlust, siehe `installation.md`).
2. Patch-Log prüfen: Die Zeile `Filter Notifications: displayer=…, braze=…, entry=…` zeigt,
   welche Schichten gegriffen haben. `displayer=false` heißt Fallback aktiv → funktioniert,
   aber App-Zähler/Tracking für unterdrückte Pushes entfallen; bitte melden, damit Schicht 1
   nachgezogen wird.
3. Mit `adb logcat -s MorpheNotifFilter` (bei aktiver Option `logNotificationTypes`) die echten
   Typ-Strings der nächsten Pushes gegen die Blockliste prüfen.
