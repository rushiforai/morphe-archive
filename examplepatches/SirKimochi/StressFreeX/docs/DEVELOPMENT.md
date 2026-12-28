# Implementation and maintenance

## Summary

The two independent count patches use a common internal formatting dependency. Each clones only the transient statistics object passed into the drawer or full profile rendering path and hides one number by replacing its display value with a reserved sentinel. The common formatter renders the sentinel as an empty string. When both patches are selected, they compose on the same temporary statistics object: each preserves the other's field. The drawer receives the active account's statistics; in full profile headers, the existing isOwnProfile boolean gates the change. No username, user ID, or global cache is necessary. Labels and tap targets remain.

The badge patch modifies profile-header and user-summary display conditions, and filters the exact Follows you social context in user-list rows (including Followers you know). The shared XChat relationship text mapper blanks only the Follows you string after resolving it, retaining all other statuses and Compose group handling. The Spaces mini-profile badge and its spacer are skipped through the local presentation condition. X Payments is not patched. These edits do not alter relationship objects and do not require the count formatter.

## New versions

The code currently targets exact obfuscated methods and fields, validates method signatures, register layout, string/resource references and existing ownership-state anchor. On a new version, inspect the target APK locally, verify field and method meaning, update version and guards, recompile, and retest before claiming support. Never copy proprietary APKs or decompiled classes into this repository.

## Device checklist

- Test each patch on its own, then all together, then all disabled.
- Confirm that both count patches affect only your own active account, including when switching accounts.
- Check full profile opened directly from a post/search, without opening the drawer first.
- Check other users' counts, labels and tap targets.
- Verify the badge patch removes the label and icon in Followers you know, Followers, Following and user search where shown; other social context remains intact.
- Check XChat conversation and share-recipient pickers, and a Spaces participant mini-profile. Confirm other XChat labels (including mutual-follow status) are unchanged. A blank subtitle may remain where the XChat relationship label was previously displayed.
- Verify the badge patch changes only display; the actual follow relationship is unaffected.
- Verify drawer, timeline, light/dark theme, and existing Piko functionality.
- Repeat with a fresh stock APK + selected Piko patches and Stress Free X selected together.

## Automated build and bytecode checks

Use the exact compatible APK you own and the desktop and JADX JARs. Keep all outputs in a private folder outside the repository.

```bash
python tests/test_matrix.py /path/to/morphe-desktop-2.8.0-all.jar /path/to/X.apk /path/to/private-test-output
python tests/verify_matrix.py /path/to/jadx-1.5.7-all.jar /path/to/private-test-output
```

The seven non-empty patch selections were rebuilt successfully and checked in generated DEX. See validation.json in this directory for the result. These checks are not a substitute for device testing.
