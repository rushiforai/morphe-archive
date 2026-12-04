# Rollback – zurück zur Original-Kleinanzeigen-App

Stand: 2026-12-03. Ziel: jederzeit sicher zur unveränderten Play-Store-Version zurück.
Es werden **keine** App-Daten ohne Rücksprache gelöscht; die folgenden Schritte führst **du**
am Handy aus, nachdem du zugestimmt hast.

## Original-Sicherung (unverändert, mit Hash)

Die unveränderte Original-APK liegt gesichert unter
`Desktop\Kleinanzeigen_Original_APK\2026.48.1\` samt `SHA256SUMS.txt`:

```
57efb473b6b08167467df9d4adf7abbb9f21c57c877b52a9f79eecd84125dc44  base.apk
4cc1bea9d49652c6fe32af079fba0ba66a680a9af7644a0aa33298610ea0f5e7  split_config.arm64_v8a.apk
88e1449c7f5857118e0c3ab6c3ca89764d79899fb9ceeab592a6ecc311e27fc6  split_config.xxhdpi.apk
```

Vor einer Wiederherstellung die Hashes prüfen:
```bash
cd Kleinanzeigen_Original_APK/2026.48.1 && sha256sum -c SHA256SUMS.txt
```

## Weg 1 – über den Play Store (einfachster Weg)

1. Gepatchte App deinstallieren (Einstellungen → Apps → Kleinanzeigen → Deinstallieren).
2. Play Store öffnen → Kleinanzeigen → Installieren.
3. Anmelden. Suchaufträge, Favoriten, Nachrichten sind kontoseitig wieder da.

## Weg 2 – gesicherte Original-APK (ohne Play Store)

Die App besteht aus mehreren Split-APKs; alle zusammen installieren:
```
adb install-multiple base.apk split_config.arm64_v8a.apk split_config.xxhdpi.apk
```
(Die gepatchte App vorher deinstallieren – andere Signatur.)

## Hinweise

- `allowBackup=false`: rein lokale App-Einstellungen gehen beim Wechsel verloren; Konto-Daten
  nicht. Das gilt in **beide** Richtungen (Original ↔ gepatcht).
- Wurde die Parallel-Variante („Change package name") benutzt, bleibt die Original-App ohnehin
  installiert – dann nur die umbenannte Kopie deinstallieren, fertig.
- Der Keystore (für erneutes nahtloses Patchen) bleibt in Morphe Manager erhalten; ein Rollback
  löscht ihn nicht.
