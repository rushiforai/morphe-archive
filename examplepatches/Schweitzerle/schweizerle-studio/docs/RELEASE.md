# Schweizerle Patches veröffentlichen

Die lokale Datei `.mpp` funktioniert ohne GitHub. Eine automatische Quelle benötigt ein öffentlich abrufbares Manifest und den dazugehörigen Download. Ein privates Repository allein reicht dafür nicht. Siehe [Morphe Patch Sources](https://github.com/MorpheApp/morphe-manager/blob/main/docs/patch-sources.md) und die [Vorlage für Patch-Entwickler](https://github.com/MorpheApp/morphe-patches-template).

## Lokal vorbereiten

1. Verwende JDK 21, das Android SDK und Python 3 mit `cryptography`. Für die Morphe-Abhängigkeiten aus GitHub Packages liest Gradle `GITHUB_ACTOR` und `GITHUB_TOKEN` oder die persönlichen Gradle-Eigenschaften `gpr.user` und `gpr.key`. Zugangsdaten gehören ausschließlich in die lokale Benutzerkonfiguration.
2. Für Updates dieser Quelle wird der ursprüngliche private Bundle-Schlüssel benötigt. Sichere ihn getrennt vom Projekt. Der zugehörige öffentliche Schlüssel ist `morphe-signing.pub`. Bei einem eigenständigen Fork mit eigener Identität erzeugt `./gradlew :patches:generateSigningKey` das eigene Schlüsselpaar. Ersetze bei der Pflege einer bestehenden Quelle niemals den privaten Schlüssel durch einen neu erzeugten.
3. Setze `GITHUB_REPOSITORY` vor dem Build auf den vorgesehenen Wert `Besitzer/Repository`. Prüfe die Version in `gradle.properties`. Baue mit `./gradlew buildAndroid generatePatchesList` und prüfe mit `python3 tools/verify_bundle.py`. Teste das Bundle an der Original-APKM für Beeper 4.64.0.
4. `python3 tools/stage_release.py` erstellt unter `build/release/<Version>/` das geprüfte Bundle, die öffentlichen Metadaten, ein Quellarchiv und SHA-256-Prüfsummen. Der Befehl lädt nichts hoch. Das Manifest enthält bereits die Zieladresse. Diese funktioniert erst, wenn das zugehörige Release öffentlich verfügbar ist.

## Veröffentlichen

Die Entwicklung bleibt im privaten Repository. Morphe liest das öffentliche Repository `Schweitzerle/schweizerle-studio`. Es enthält nur den Inhalt des geprüften Quellarchivs, keinen Verlauf und keine Notizen. Der private Bundle-Schlüssel bleibt auf dem eigenen Rechner.

1. Version in `gradle.properties` erhöhen und in `CHANGELOG.md` beschreiben: Überschrift `## 1.2.0 (2026-12-27)`, Punkte `- **Beeper - Chat:** …`. Der Morphe Manager liest nur Überschriften mit Datum. Ein Update zeigt er nur an, wenn ein Punkt die App nennt. Ab Version 2.11 gilt das nicht für Quellen mit nur einer App, diese hier führt aber auch BeReal.
2. Wie oben bauen, prüfen und mit `tools/stage_release.py` bereitstellen.
3. `python3 tools/publish_release.py` legt den öffentlichen Stand unter `build/public/` an und lädt nichts hoch. Inhalt und Absender des Commits prüfen.
4. `python3 tools/publish_release.py --publish` veröffentlicht zuerst Tag und Download, danach das Manifest auf `main`.
5. Ohne Anmeldung prüfen, ob Manifest und Download abrufbar sind, und die Prüfsumme vergleichen.

Jede Version nur einmal verwenden. Veröffentliche keine Beeper-Dateien, lokalen Schlüssel oder Testaufnahmen vom Handy. Ein Push auf `dev` oder `main` im privaten Repository startet dort weiterhin den Workflow der Vorlage. Er wird für diesen Ablauf nicht gebraucht.
