# Vault Backups & Project Backup Structure

- **In-App Vault Backups:** Manual & incremental ZIP archives with `_patchlab_manifest.json` SHA-256 integrity hashes, optional AES-256-GCM encryption, integrity verification prior to restore, and selective file restoration (`JAVA-UT-01..04`, `E2E-PAT-06 PASS`).
- **Project Backups in Google Drive:** Stored under authorized folder `1Ovb9l-6dzKATNylU-UggCiQ-JOIVvPHr` (`PatchLab_Backup_2026-12-04/PatchLab-Obsidian/00-PROJECT-STATE..13-FINAL-DELIVERY`), excluding secrets and avoiding duplicate copies of `Obsidian_1.15.1.xapk`.
