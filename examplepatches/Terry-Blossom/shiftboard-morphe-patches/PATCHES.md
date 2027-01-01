# Patches

> Generated from `patches-list.json` — **v1.0.5** (`main`) · **1 patch** across **1 app** · back to [README](README.md)

---

## シフトボード (jp.co.recruit.shiftboard)

**Supported versions:** `6.4.1` `5.96.0`

| Patch | Details |
|---|---|
| **CSV export of shift history** | Adds a "シフト履歴をCSVエクスポート" row to the Settings screen. Exports all locally stored shifts (transactions.db / TS_SHIFT_DATA) to Downloads/ShiftBoard/shiftboard_shifts_*.csv and workplaces to Downloads/ShiftBoard/shiftboard_workplaces_*.csv with the same timestamp. Workplaces come from shop.db / WorkPlace, the in-memory GroupDto list and a SharedPreferences salary-settings snapshot saved whenever the salary screen's group-list API response arrives (resolved from the current salary term); shift-history names are the last fallback. Login and existing features are not modified. |

---
