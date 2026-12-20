# Patches

> Generated from `patches-list.json` — **v1.3.0** (`main`) · **10 patches** across **1 app** · back to [README](README.md)

---

## Deliveries (de.orrs.deliveries)

**Supported versions:** `6.0.2`

| Patch | Details |
|---|---|
| **Add Vinted Go** | Adds the Vinted Go carrier. Its deliveries are not synchronized with the deliveries.orrs.de site, which does not know this carrier. |
| **Estimated date field** | Adds an estimated delivery date field to the delivery form, below the category. |
| **Fix Amazon sign in** | Fixes the sign in of Amazon accounts, which Amazon changed to a two step sign in. |
| **Fix Amazon tracking** | Fixes the tracking of the packages of Amazon orders, whose tracking links no longer have an itemId. |
| **Fix Colis Privé tracking** | Fixes the tracking of Colis Privé parcels, whose history the app no longer reads. |
| **Fix DPD France tracking** | Fixes the tracking of DPD France parcels, whose site is now behind a Cloudflare challenge. The tracking page opens in a dialog, so these parcels only update on a manual refresh. |
| **Fix settings lost on restart** | Saves settings to disk before the app restarts itself. Without this, a setting that restarts the app (such as developer logging) is lost when the restart confirmation dialog was dismissed with "Do not show again". |
| **Show past estimated dates** | Shows the estimated date in the delivery list also when it is past, as a negative value. |
| **Sort by last status** | With the "By last status" sort, also sorts the deliveries without status after the others: by estimated date (nearest first in descending order), then by creation. |
| **Sort categories alphabetically** | Sorts the category list in alphabetical order, with accented letters next to their letter. |

---
