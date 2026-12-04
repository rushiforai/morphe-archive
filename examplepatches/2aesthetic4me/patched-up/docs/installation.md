# Installation, Teilen & Updates – „Filter Notifications"

Stand: 2026-12-03. Diese Anleitung gilt für die gepatchte Kleinanzeigen-App mit dem Patch
„Filter Notifications". **Ohne ausdrückliche Freigabe wird nichts auf einem Telefon installiert
oder deinstalliert** (Sicherheitsregel).

---

## 0. Wichtigster Punkt vorab: der Keystore

Jede gepatchte App wird neu signiert. Zwei Dinge hängen daran:

- **Updates ohne Datenverlust** gehen nur, wenn jede neue (gepatchte) Version mit **demselben
  Keystore** signiert ist. Morphe Manager erzeugt beim ersten Patchen automatisch einen
  festen Keystore und verwendet ihn danach immer wieder – Updates installieren sich dann
  einfach drüber, Login/Daten bleiben.
- **Über die Play-Version** lässt sich die gepatchte App **nicht** installieren (andere
  Signatur). Entweder Play-Version vorher deinstallieren **oder** die gepatchte App unter
  anderem Paketnamen parallel betreiben (Abschnitt 3).

> Keystore in **Morphe Manager → Einstellungen → Backup** exportieren und sichern. Geht der
> Keystore verloren (Morphe neu installiert / Daten gelöscht), ist **kein** nahtloses Update
> mehr möglich.

---

## 1. Empfohlener Weg: Morphe Manager (am Handy)

Morphe Manager (`app.morphe.manager`) ist auf deinem Gerät bereits installiert. Er baut die
APK direkt am Handy aus einem **Patch-Bundle** (`.mpp`). Es gibt zwei Arten, das Bundle
bereitzustellen:

### 1a. Als lokale Quelle (ohne GitHub) – für eine einmalige/manuelle Nutzung

1. Das gebaute Bundle `patches-1.10.0.mpp` aufs Handy bringen und in Morphe öffnen:
   **Sources → +  → Local → Datei wählen**. (Oder per ADB, siehe unten.)
2. Kleinanzeigen in der App-Liste wählen → **Expert mode**.
3. Original-APK der Version **2026.48.1** bereitstellen (Morphe fragt danach; gespeicherte
   Sicherung unter `Desktop\Kleinanzeigen_Original_APK\2026.48.1\`).
4. Patch **Filter Notifications** anhaken (ist standardmäßig an), Optionen prüfen (Abschnitt 4),
   patchen, installieren.

Nachteil: Lokale Quellen **aktualisieren sich nicht von selbst**. Bei einer neuen Bundle-Version
in Morphe **Update** auf der Quell-Karte tippen und die neue Datei wählen.

Bundle per ADB auf das Handy schieben und öffnen:
```
adb push patches-1.10.0.mpp /sdcard/Download/filter-notifications.mpp
adb shell content query --uri content://media/external/file \
  --projection _id:_display_name | grep filter-notifications
adb shell am start -a android.intent.action.VIEW -t application/vnd.ms-project \
  --grant-read-uri-permission -d content://media/external/file/<id> \
  -n app.morphe.manager/app.morphe.manager.MainActivity
```

### 1b. Als Remote-Quelle (GitHub) – für Auto-Updates und zum Teilen *(Freigabe nötig)*

Morphe kann ein Bundle direkt aus den **GitHub-Releases** eines Repos ziehen und hält es
automatisch aktuell. Das ist der sauberste Weg, auch für das Handy deiner Freundin
(Abschnitt 2). Dazu muss das Bundle in einem GitHub-Repo als Release liegen.

> Das Basis-Repo `docbt/patched-up` enthält diesen Patch (noch) **nicht** – er ist bislang
> nur lokal. Für den Remote-Weg müsste der Patch in **dein eigenes** GitHub-Repo veröffentlicht
> werden. **Das passiert erst nach deiner ausdrücklichen Freigabe** (Sicherheitsregel „keine
> Veröffentlichung auf GitHub ohne Freigabe"). Siehe Abschnitt 2 für die Optionen.

Nach dem Veröffentlichen fügt jeder die Quelle so hinzu:
**Sources → + → Remote →** `github.com/<dein-user>/<repo>` → **Add**. Morphe zeigt dann
künftige Patch-Updates automatisch an.

---

## 2. Bei deiner Freundin installieren

Drei Möglichkeiten, von „am bequemsten" bis „am einfachsten für dich":

| Weg | Was sie bekommt | Auto-Update | Voraussetzung |
|---|---|---|---|
| **A. Eigene GitHub-Patch-Quelle** | Sie fügt `github.com/<dein-user>/<repo>` in ihrem Morphe hinzu, patcht ihre eigene Kleinanzeigen-App | **Ja**, Morphe meldet neue Versionen | Deine GitHub-Freigabe (Abschnitt 1b) |
| **B. .mpp-Datei teilen** | Du schickst ihr `patches-1.10.0.mpp`, sie fügt es als *lokale* Quelle hinzu und patcht selbst | Nein (neue Datei manuell) | nichts – nur die Datei |
| **C. Fertige APK teilen** | Du schickst ihr die fertig gepatchte APK, sie installiert sie direkt | Nein | nichts |

Empfehlung: **A** (bequem + Updates) falls du veröffentlichen willst, sonst **B** (sie baut mit
ihrer eigenen, unveränderten Original-APK – sauberer als eine fertige APK weiterzugeben).

Wichtig bei **jedem** Weg:
- Sie muss ihre **Play-Version deinstallieren** (oder Parallel-Variante, Abschnitt 3). Ihre
  Suchaufträge, Favoriten und Nachrichten liegen an ihrem **Konto** und sind nach erneutem
  Login wieder da; rein lokale App-Einstellungen gehen verloren (`allowBackup=false`).
- Für **ihre** Updates ohne Datenverlust braucht sie einen **festen eigenen Keystore** in ihrem
  Morphe (Weg A/B: automatisch). Bei Weg C (fertige APK) kann sie nicht nahtlos updaten – dann
  müsstest du ihr jede Version mit **demselben** Keystore signiert schicken.
- **Kein Weitergeben deiner privaten Daten**: Teile nie deine eingeloggte/fertige APK **mit
  deinem Konto** – gib ihr das Bundle (B) oder die Quelle (A), damit sie sich selbst einloggt.

---

## 3. Parallel-Installation (Play-Version behalten)

Wer die originale App nicht deinstallieren will, kann die gepatchte Version unter anderem
Paketnamen danebenstellen – dafür zusätzlich den Patch **„Change package name"** (im Bundle
`docbt/patched-up` vorhanden) aktivieren.

- **Vorteil**: Original bleibt unangetastet, beide Apps nebeneinander.
- **Offenes Risiko (UNPROVEN)**: Ob FCM-Push in der umbenannten Kopie ankommt, ist nicht
  belegt – Firebase kann den Paketnamen prüfen. Erst am Gerät testbar. Wenn in der Kopie gar
  keine Pushes ankommen, ist der Filter zwar aktiv, aber wirkungslos, weil nichts kommt.

---

## 4. Optionen des Patches

Alle Optionen sind **standardmäßig an** (außer wo anders vermerkt) und einzeln abschaltbar
(Morphe: Patch-Auswahl → Zahnrad bei „Filter Notifications"):

| Option | Wirkung | Default |
|---|---|---|
| `blockSavedSearches` | Suchauftrags-Treffer (`SAVED_SEARCH`) | an |
| `blockPriceChanges` | Merkliste/Preisänderung (`FOLLOW_AD`) | an |
| `blockRecommendations` | Empfehlungen (`GENERIC_PUSH` mit `/empfehlungen`) | an |
| `blockMarketing` | Marketing über Braze-SDK | an |
| `blockFavoriteUpdates` | weitere Merklisten-Updates (`FOLLOW_AD_*`) | an |
| `blockFollowedUsers` | neue Anzeigen gefolgter Nutzer (`FOLLOW_USER`) | an |
| `additionalBlockedTypes` | zusätzliche Typen, kommagetrennt (exakter Match). Persönliche Nachrichten lassen sich **nicht** eintragen. | leer |
| `logNotificationTypes` | schreibt **nur** den Typ-String (kein Inhalt) nach Logcat `MorpheNotifFilter` – zum Identifizieren unbekannter Typen | an |

Persönliche Nachrichten (`CONVERSATION`, `CONVERSATION_RELOAD`), Sicherheit/2FA und unbekannte
Typen werden **nie** unterdrückt.

---

## 5. Build selbst reproduzieren (am PC)

```bash
cd patched-up
export JAVA_HOME=$TOOLS/jdk-17.0.21.1+2
export ANDROID_HOME=$TOOLS/android-sdk
export PATH=$JAVA_HOME/bin:$PATH
export GITHUB_ACTOR=<dein-gh-user> GITHUB_TOKEN=$(gh auth token)   # Token mit read:packages
./gradlew :patches:test :patches:buildAndroid
# Ergebnis: patches/build/libs/patches-1.10.0.mpp
```

Offline eine APK patchen (ohne Handy), zum Prüfen:
```bash
java21 -jar morphe-desktop-2.6.3-all.jar patch \
  -p patches/build/libs/patches-1.10.0.mpp \
  --exclusive -e "Filter Notifications" \
  -o out.apk  Kleinanzeigen_Original_APK/2026.48.1/base.apk
```
(`java21` = `%TOOLS%\jdk-21.0.13.1+2\bin\java`.) Zum Installieren danach signieren
lassen (Flag `--unsigned` weglassen) oder direkt über Morphe Manager am Handy patchen.

Siehe auch `rollback.md` (zurück zur Originalversion) und `hardware-acceptance.md` (Gerätetests).
