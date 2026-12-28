# Schweizerle Patches für Morphe

Mit **Studio** kannst du das Aussehen von Beeper 4.64.0 anpassen. Das Projekt ist unabhängig von Beeper und Morphe. Die Oberfläche des Editors ist auf Deutsch.

Öffne in Beeper **Einstellungen → Schweizerle patches** unter „Labs“. Oben siehst du Beeper mit Beispieldaten, unten wählst du aus. Was du antippst, erscheint sofort in der Vorschau. Beeper selbst ändert sich erst mit **Übernehmen**.

![Das Studio](docs/design/studio/studio.webp)

| Hanami | Polarnacht | Sommernacht |
| --- | --- | --- |
| ![Hanami](docs/design/studio/hanami.webp) | ![Polarnacht](docs/design/studio/polarnacht.webp) | ![Sommernacht](docs/design/studio/sommernacht.webp) |
| **Regen** | **Nordlicht** | **Hanami, hell** |
| ![Regen](docs/design/studio/chat-regen.webp) | ![Nordlicht](docs/design/studio/chat-nordlicht.webp) | ![Hanami, hell](docs/design/studio/chat-hell.webp) |

## In Morphe patchen

1. Öffne im [Morphe Manager](https://github.com/MorpheApp/morphe-manager/blob/main/docs/patch-sources.md) die **Patch-Quellen**. Wähle **+ → Remote** und füge `github.com/Schweitzerle/schweizerle-studio` ein. Neue Versionen holt Morphe dann selbst. Danach patchst du Beeper neu, damit sie in der App ankommen. Eine einzelne `.mpp`-Datei fügst du über **+ → Lokal** hinzu. Aktiviere nur eine der beiden Quellen.
2. Wähle als Eingabe die unveränderte **Beeper 4.64.0** im Format **APKM**. Die acht empfohlenen Schweizerle-Patches sind vorausgewählt.
3. Für eine zweite Installation neben Beeper zusätzlich **Clone app** aus den Morphe-Patches und **Rename permission group** aus diesem Bundle aktivieren. **Change app name** ist optional und verwendet standardmäßig „Beeper Liquid“.
4. Zum Aktualisieren eines vorhandenen Klons müssen Paketname und Android-Signaturschlüssel passen. Ein in Morphe Desktop signierter Klon kann einen anderen Schlüssel als der Manager auf dem Handy haben. Bei Konflikten den bestehenden Klon installiert lassen. Die Bundle-Signatur ist unabhängig von der Android-App-Signatur.

## Das Studio

- Ein **Look** gilt immer für alles zusammen: Postfach, Chat und Menüs. Dreizehn sind dabei. **Sichern** legt deinen eigenen Stand als „Meins 1“ bis „Meins 3“ ab, ein langer Druck löscht ihn wieder.
- **Effekte** bestimmt, wie viel los ist: Ruhig, Normal oder Lebendig. Die Wahl bleibt, wenn du einen mitgelieferten Look antippst.
- **Postfach**, **Chat** und **Menüs** listen ihre Teile auf. Tippst du auf einen, siehst du die Auswahl dazu, Stärken liegen unter „Feinheiten“.
- Die Vorschau lässt sich anfassen: Wische durch die Liste, zieh im Chat am Datum oder an der untersten Nachricht. Tippst du auf ein Element, öffnet sich seine Auswahl. Hältst du die Vorschau, siehst du den Stand vor deinen Änderungen.
- Die Pfeile oben erscheinen nach der ersten Änderung und nehmen Schritte zurück oder wiederholen sie. Sonne und Mond wechseln zwischen Hell und Dunkel.
- Ein Doppeltipp setzt einen Regler auf seinen Startwert zurück. Die kleine Kerbe zeigt, wo der liegt.

### Postfach

**Hintergrund**, **Kopfzeile**, **Chatliste** und **Dekor** sind frei kombinierbar. Die Farben der Zeilen kommen aus den lokal gespeicherten Profilbildern. **Profilfarben** regelt, wie viel davon die Themefarbe ersetzt. Ungelesene Chats leuchten stärker, stummgeschaltete bleiben ruhig. Bei der Kopfzeile „Kontakt“ folgt das Licht den obersten sichtbaren Chats.

| Sakura | Glühwürmchen | Schnee |
| --- | --- | --- |
| ![Sakura](docs/design/studio/sakura.webp) | ![Glühwürmchen](docs/design/studio/gluehwuermchen.webp) | ![Schnee](docs/design/studio/schnee.webp) |
| **Glut** | **Riff** | **Astral** |
| ![Glut](docs/design/studio/glut.webp) | ![Riff](docs/design/studio/riff.webp) | ![Astral](docs/design/studio/astral.webp) |
| **Neon** | **Papier** | **Filz** |
| ![Neon](docs/design/studio/neon.webp) | ![Papier](docs/design/studio/papier.webp) | ![Filz](docs/design/studio/filz.webp) |

Ein Dekor ist ein einziges Bild, das hinter Kopfzeile und Chats durchläuft. Die Kopfzeile kann auch ein eigenes bekommen, dann gehen beide weich ineinander über.

Bei Sakura, Glühwürmchen, Schnee, Glut, Riff und Astral bewegt sich auch die Luft. Nahes ist größer, unscharf und zieht beim Scrollen weiter mit. Dein Finger schiebt es zur Seite, nur Glühwürmchen kommen zu ihm. **Dichte** und **Fingerkraft** regeln das, der Schalter **Partikel** stellt es ab.

### Chat

Als Hintergrund dient das Profilbild des Kontakts oder eine von sechs Szenen. Regentropfen und die Ränder der Blasen brechen, was dahinter liegt. Nachrichten und Berührungen schlagen Wellen. Beim Scrollen trägt das Datum das Licht der Uhrzeit, beim Antworten per Wischen wächst ein Glastropfen.

Der Patch nutzt das Bild im Chatkopf und sucht lokal nach einer höher aufgelösten Version. Nachrichtentexte verwendet er nicht, und nichts davon verlässt das Gerät. Explizite Blasenfarben in Beeper haben Vorrang.

### Menüs

Beepers Einstellungen und Dropdowns bekommen eigene Materialien. „Liste“ übernimmt den Zeilenstil deines Postfachs, „Beeper“ lässt den Bereich im Original. Eigene Popups einzelner Funktionen und Android-Systemmenüs können anders aussehen.

![Karten und Astral](docs/design/studio/karten-astral.webp)

### Voraussetzungen

Szenen, Glas und Dekor brauchen Android 13 oder höher. Sind Animationen in Android abgeschaltet, steht auch hier alles still.

## Lokal bauen und prüfen

- Mit eingerichtetem JDK, Android SDK und Morphe-Abhängigkeiten erzeugt `./gradlew buildAndroid` die Datei `patches/build/libs/patches-*.mpp`. Die Patches sind auf Beeper **4.64.0** abgestimmt. Andere Versionen sind ungeprüft.
- Die [Gestaltungsregeln](docs/design/README.md) gelten für jede Änderung am Aussehen.
- `tools/preview.sh` prüft die Einstellungen und baut `build/preview/studio.apk` aus demselben Menücode. Die separate Demo hat keine Netzwerkberechtigung und braucht kein Beeper-Konto. Sie verwendet einen lokalen Android-Debugschlüssel, JDK 17 oder neuer, SDK 36 und Build Tools 36.0.0.
- Für einen Testklon neben der Original-App mit Morphe Desktop zusätzlich „Clone app“ aus dem offiziellen Bundle sowie „Rename permission group“ und „Change app name“ aus diesem Bundle wählen. Der Klon heißt „Beeper Liquid“. Für ein Update des Klons denselben Signaturschlüssel behalten. Die [Release-Anleitung](docs/RELEASE.md) beschreibt die Signatur und die Einrichtung einer eigenen Quelle.

## Enthaltene Patches

<!-- PATCHES_START EXPANDED -->
> **Schweizerle Patches v1.4.0** · 11 Patches

<details open>
<summary>📦 Beeper&nbsp;&nbsp;•&nbsp;&nbsp;11 Patches</summary>
<br>

**Paket** `com.beeper.android`

**Unterstützte Versionen**

| 4.64.0 |
| :---: |

| Patch | Beschreibung | Optionen |
|----------|----------------|-----------|
| Avatar backdrop | Choose a local illustrated landscape or the blurred chat picture. Adjust grain, light and motion in settings. |  |
| Change app name | Changes the name shown in the launcher, so a patched clone can be told apart from the original. | • App name |
| Chat details | Reactions as beads of glass that spark when they arrive, liquid drops while somebody types, a thread of light from a reply to its message, voice messages with a swell, links on glass and soft light behind a message you hold. |  |
| Chat list glass | Inbox materials, interactive particles, preference tiles and dropdown menus. |  |
| Chat moments | A date capsule that carries the light of the hour while you scroll, a horizon above new messages, and a glass sign that grows while you pull a message to reply. |  |
| Glass bubbles | Bubbles of glass that bend the chat background at their rim, with a choice of tint and opacity. Explicit bubble colors in Beeper take precedence. |  |
| Messenger badge | Turns the messenger logo at the corner of each avatar into frosted glass, or hides it. The style is set in the patch settings. |  |
| Patch settings | Adds a "Schweizerle patches" entry to the settings of the app. |  |
| Rename permission group | Renames the permission group of the app so a clone can be installed next to the original. Enable it together with "Clone app". |  |
| Scale corner radius | Makes the corners of bubbles, cards, fields and buttons rounder or sharper. The amount is set in the patch settings. |  |
| Translucent surfaces | Makes bubbles, fields and cards see-through so the chat background shines through, like glass without the blur. The opacity is set in the patch settings. |  |

</details>

<details open>
<summary>📦 BeReal&nbsp;&nbsp;•&nbsp;&nbsp;2 Patches</summary>
<br>

**Paket** `com.bereal.ft`

**Unterstützte Versionen**

| 3.98.0 |
| :---: |

| Patch | Beschreibung | Optionen |
|----------|----------------|-----------|
| Change app name | Changes the name shown in the launcher, so a patched clone can be told apart from the original. | • App name |
| Rename permission group | Renames the permission group of the app so a clone can be installed next to the original. Enable it together with "Clone app". |  |

</details>

<!-- PATCHES_END -->

## Lizenz

[GNU General Public License v3.0](LICENSE) · [Hinweise](NOTICE)
