# Zalo contact search with Hidden Chat Shield

Target: stock Zalo 26.12.01 (261201901), Android API 32+. In the indexed base APK, the typed search producer `Lfcm;->c` constructs `SearchedContact` (`Ltbn;`) for friend results. Its primary constructor writes the same `ContactProfile` argument to both `a` (`0006`) and `p` (`002e`). The old reader rejected every two-field row as ambiguous, so with Hidden Chat Shield enabled it could drop ordinary contacts while message results followed a separate owner lookup.

The reader now accepts aliases only if every profile reference is the same object. Missing, contradictory, or partly initialized identities are still filtered when the shield requires a verified owner. No new data source, permission or history write was added. Regression tests cover a visible contact, a locked contact, two different profiles and a null alias under active shielding.

Acceptance on device: search the same known person from global search with the shield on and off, and confirm a separately locked sample is excluded when on. Also check that message results and profile navigation remain unchanged. No runtime observation or support for 26.12.02 is inferred from this source fix.

Related triage: the Video Call Beauty studio is already listed in the video-call suite; this does not establish working filters for timeline or gallery video. Smart Call Shield currently manages its blocklist in Aurora settings and can request native decline; it does not control the remote caller's wording. No new Liquid Glass styling is part of this change.
