# AGENTS.md – Arbeitsweise für den Patch „Filter Notifications"

Dieses Repo ist ein Fork-Arbeitsstand von `docbt/patched-up` (Morphe/ReVanced-Patches, GPLv3).
Ergänzt wurde der Patch **Filter Notifications** für `com.ebay.kleinanzeigen`. Diese Datei regelt,
wie daran gearbeitet wird; projektweite Nutzerregeln (`~/.claude/CLAUDE.md`) gehen vor.

## Rollen

| Rolle | Wer | Aufgabe | Ablage |
|---|---|---|---|
| **A – Reverse Engineering** | Codex | App statisch analysieren, Eingriffspunkte & Typen belegen (Datei:Zeile), Gerätetest-Wege finden | `Kleinanzeigen_Analyse/AgentA_Befund.md`, `AgentA_devtest.md`, `docs/notification-analysis.md` |
| **B – Patch** | Claude | Patch bauen, Tests, Doku, Build | `patches/src/.../notifications/`, `docs/`, `tests/` |
| **C – QA** | AGY | Unabhängiges Review, nur lesend, nie behauptete Gerätetests | `Kleinanzeigen_Analyse/AgentC_Review.md` |
| Breite Suche | Explore (Haiku) | Datei-/Symbolsuche über viele Ordner | — |

## Verbindliche Regeln

1. **Belegpflicht**: Jede technische Aussage mit Datei:Zeile; sonst als *unbelegt/UNPROVEN*
   kennzeichnen. Testergebnisse strikt als **PASS / FAIL / UNPROVEN**.
2. **Keine erfundenen Gerätetests**: Ein Gerätetest gilt nur als durchgeführt, wenn er wirklich
   am Telefon lief. `docs/hardware-acceptance.md` führt den echten Stand.
3. **Minimal-invasiv**: So wenig Bytecode wie möglich; Nebenwirkungen (Tracking, Zähler,
   interne Events) erhalten. Unbekannte Typen **durchlassen**.
4. **Keine Klassifikation über deutschen Anzeigetext** – nur stabile Typ-Strings/Daten-Keys.
5. **Keine neuen Permissions, keine Datenweitergabe an Dritte.** Logcat-Option schreibt nur den
   Typ-String, nie Inhalte/Tokens.
6. **Robuste Fingerprints**: keine obfuskierten Namen; Eingriffspunkte zur Patch-Zeit
   validieren („plan, dann mutieren"), bei Nichttreffer Fallback oder klarer Abbruch.
7. **Keine Regression** bestehender Patches (Lauf: `tests/integration`, Bundle-Fall).

## Sicherheitsregeln des Nutzers (verbindlich)

- Keine automatische Deinstallation der bestehenden Kleinanzeigen-App.
- Keine Löschung von App-Daten.
- Keine Änderung von Kontoeinstellungen ohne Rücksprache.
- **Keine Veröffentlichung auf GitHub ohne ausdrückliche Freigabe.**
- Keine Speicherung/Veröffentlichung privater Nachrichten, Tokens oder Zugangsdaten.
- Original-APK unverändert gesichert, Hash dokumentiert (`brain.md`, `docs/rollback.md`).
- Installationen und irreversible Änderungen am Smartphone erst nach ausdrücklicher Freigabe.

## Dateien

- `brain.md` – Projektgedächtnis (Umgebung, Hashes, Erkenntnisse, Entscheidungen, Offenes).
- `docs/notification-analysis.md` – Analyse der Benachrichtigungspfade (Agent A/B).
- `docs/compatibility.md` – unterstützte Versionen, Update-Festigkeit (3-Schichten-Design).
- `docs/installation.md` – Installation, Teilen (auch bei Dritten), Updates, Keystore.
- `docs/hardware-acceptance.md` – Geräte-Testprotokoll (PASS/FAIL/UNPROVEN).
- `docs/rollback.md` – Rückweg zur Originalversion.
- `tests/` – Unit-Logik-Tests + Integrations-/Bytecode-Checks.

## Build & Test (Kurz)

```bash
export JAVA_HOME=$TOOLS/jdk-17.0.21.1+2 ANDROID_HOME=$TOOLS/android-sdk
export PATH=$JAVA_HOME/bin:$PATH GITHUB_ACTOR=<user> GITHUB_TOKEN=$(gh auth token)
./gradlew :patches:test :patches:buildAndroid
bash tests/integration/run-filter-notifications.sh \
  Kleinanzeigen_Original_APK/2026.48.1/base.apk
```
