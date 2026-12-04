# Notification-Analyse – Kleinanzeigen 2026.48.1

Stand: 2026-12-03. Quelle der statischen Analyse: Original-`base.apk` 2026.48.1 (SHA-256 `57efb473…5dc44`,
siehe `brain.md`), dekompiliert mit JADX 1.5.7 und Apktool 3.0.3. Ausführlicher Befund mit allen Smali-Zeilen:
`Desktop\Kleinanzeigen_Analyse\AgentA_Befund.md` (Agent A, Codex). Gerätebeobachtungen: Galaxy S23, Android 17.

Klassennamen wie `displayer.f` sind R8-obfuskiert und gelten nur für diesen Build. Der Patch verwendet sie nicht.

## 1. Reicht Android allein? – Nein

Kanäle der App auf dem Gerät (`dumpsys notification`):

| Kanal-ID | Name | Inhalt |
|---|---|---|
| `NOTIFICATION_CHANNEL_ID_PUSH_2FA` | Sicherheitswarnungen | 2FA-/Guardian-Challenges |
| `NOTIFICATION_CHANNEL_ID_DEFAULT` | Kleinanzeigen Benachrichtigungen | **alle** App-Pushes: Chat, Suchaufträge, Favoriten, … |
| `NOTIFICATION_CHANNEL_ID_LOW_PRIO` | Ruhezeit Benachrichtigungen | dieselben Pushes während der App-Ruhezeit |

Chat und Suchaufträge teilen sich `DEFAULT` bzw. `LOW_PRIO`; die Kanalwahl hängt nur an der Ruhezeit, nicht am Typ
(Displayer, AgentA_Befund §4). Über Android-Kanaleinstellungen ist die gewünschte Trennung daher nicht möglich.
Die App-eigenen Push-Einstellungen wurden bewusst nicht verändert (Kontoeinstellungen, Sicherheitsregel).

## 2. Empfangspfade

```
FCM → ebk.core.notifications.MessageReceiver.onMessageReceived  (einziger App-MESSAGING_EVENT-Service)
      ├─ 1. Braze:  isBrazePushNotification ("_ab"=="true") → BrazePushReceiver → notify(tag "appboy_notification")
      ├─ 2. 2FA:    Push2FaNotificationHandler → eigener Kanal PUSH_2FA, Tag "push_2fa_challenge"
      └─ 3. App:    PushNotificationHandler (k.a) → Displayer (displayer.f.a) → NotificationManagerCompat.notify(tag = activity)
```

- Reihenfolge belegt in Smali `h.invokeSuspend` (AgentA B2).
- Das Firebase-SDK könnte reine *Notification-Payloads* im Hintergrund selbst anzeigen (AgentA §6). Es würde dafür bei
  fehlender Manifest-Konfiguration den Kanal `fcm_fallback_notification_channel` anlegen. **Dieser Kanal existiert auf dem
  Gerät nicht** → auf diesem Gerät wurde der SDK-Pfad bisher nie benutzt. Der Server sendet also (zumindest bisher)
  data-only-Pushes. Statisch nicht ausschließbar, daher als Restrisiko in `brain.md` geführt.

## 3. Unterscheidungsmerkmal: `activity`

Der App-Handler liest aus den FCM-Daten den Key `activity` und übernimmt ihn **unverändert** als Typ ins Modell
(`PushNotification.activity`); der Displayer verwendet ihn als Notification-Tag. Belegt doppelt:

- statisch: `iget-object p2, p2, …displayer/b;->b` direkt vor `NotificationManagerCompat.a(tag, id, notification)`;
- am Gerät: aktive Notifications mit `tag=SAVED_SEARCH` (ohne Actions) und `tag=CONVERSATION` (mit Antwort-Action),
  beide im Kanal DEFAULT. (Nur Metadaten ausgewertet; der Roh-Dump wurde sofort gelöscht.)

Vollständige Typliste (Entwickleroptionen-Enum `ebk.ui.developer_options.push_notification.model.b`; dieselben Strings
werden bei der FCM-Registrierung ans Backend gemeldet):

| activity | Bedeutung (Anzeigename im Enum) | Patch |
|---|---|---|
| `CONVERSATION` | Message/Conversation | **nie blockierbar** |
| `CONVERSATION_RELOAD` | Message Reload | **nie blockierbar** |
| `SAVED_SEARCH` | Saved Search | Option „saved search“ |
| `FOLLOW_AD` | Follow Ad (Merkliste, u. a. Preisänderung) | Option „price change“ |
| `FOLLOW_AD_LIVE_SINCE_14_DAYS` / `_DESCRIPTION_CHANGED` / `_IMAGE_ADDED` | Merklisten-Updates | Option „other favorite updates“ |
| `FOLLOW_USER` | Follow User | Option „followed users“ |
| `TRANSACTION_RATING_REVIEW` | Transaction Feedback | durchlassen |
| `GENERIC_PUSH` | Generic Push (Deeplink) | durchlassen, außer Empfehlung (s. u.) |
| alles andere / `null` | unbekannt | durchlassen |

Einschränkung: Dass `FOLLOW_AD` konkret die *Preisänderung* ist, ist plausibel (Merklisten-Push), aber nicht
wortwörtlich belegt → Gerätetest T3.

**Empfehlungen:** kein eigener Typ. Die Entwickler-Push-Simulation (`…/push_notification/model/a.java`) erzeugt
„Recommendations“ als `GENERIC_PUSH` mit `generic_url = https://www.kleinanzeigen.de/empfehlungen?source=push`.
Der Patch blockiert daher nur `GENERIC_PUSH`, deren Ziel-URL `/empfehlungen` enthält. Ob der Produktivserver
genauso sendet, ist UNPROVEN (Gerätetest T4, Logcat).

**Marketing:** kein Typ im App-Pfad; Marketing-Kampagnen laufen über Braze (`_ab`), das eine eigene Anzeige hat.
`_ab` belegt die Herkunft Braze, nicht zwingend „Werbung“. Konto- und Sicherheitsmeldungen laufen belegt über den
App-Pfad bzw. 2FA, nicht über Braze; dass Kleinanzeigen nie Servicemeldungen über Braze schickt, ist UNPROVEN.

## 4. Nebenwirkungen, die erhalten bleiben müssen

Im Handler `k.a` passieren **vor** dem Displayer: Empfangstracking, `alertCounter` → Ungelesen-Zähler (nur Chat),
Notification-Center-Zähler; **nach** dem Displayer: internes `ReceivedPush`-Event (`l.d(activity, map)`), auf das die
UI hört. Der Patch greift deshalb nicht in `k.a` ein, sondern erst im Displayer kurz vor `notify`, nach dem
Chat-Callback. Übersprungen werden nur Ton/LED-Setup und der `notify`-Aufruf.

## 5. Gewählte Eingriffspunkte

1. **Displayer** (Fingerprint: Strings `NOTIFICATION_CHANNEL_ID_LOW_PRIO`, `NOTIFICATION_CHANNEL_ID_DEFAULT`,
   `notification_tracking_data`, `utm_map`, Context-Parameter, Aufruf `NotificationManagerCompat.(String,int,Notification)V`).
   Vor dem Lesen von `activity`: exakter Vergleich gegen die Sperrliste; bei Treffer Sprung hinter `notify`.
   Ein vorhandenes Sprungziel auf dieser Stelle (`:cond_8`, Fall ohne Chat-Callback) bleibt über ein `nop` erhalten.
   Scratch-Register werden zur Patch-Zeit als tot nachgewiesen (keine Referenz im Rest der Methode, keine
   Rückwärtssprünge, kein Try-Block), sonst bricht der Patch ab.
2. **Braze** (`com.braze.push.BrazePushReceiver$Companion.handlePushNotificationPayload`, SDK-Name nicht obfuskiert,
   Strings `appboy_notification`, `android.permission.POST_NOTIFICATIONS`): Ergebnis der Berechtigungsprüfung wird auf
   `PERMISSION_DENIED` gesetzt → Braze überspringt selbst die Anzeige (vorhandener SDK-Zweig), Received-Broadcast und
   Metadaten laufen weiter. `wakeScreenIfAppropriate` wird entfernt, damit der Bildschirm nicht ohne Notification angeht.
3. **2FA** wird nicht berührt.
