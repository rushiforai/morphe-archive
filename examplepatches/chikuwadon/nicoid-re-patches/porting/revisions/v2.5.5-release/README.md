# nicoid Re v2.5.5 release payload

Reconstructed from the official v2.5.4 MPP with the audited source overlay in this directory. The exact formal output is locked in both the staging and immutable-release checks. The runtime source keeps the approved device candidate’s logic and replaces only its visible version labels.

The overlay contains the final installed DEX input for the glass-dialog and NG fixes. Review sources include the NG Java and the nested-glass transforms. The pinned Android/JVM Cast audit replacements accept the five explicitly listed new NG descriptors; all preceding stock, SDK, retired-descriptor and compiler-state checks remain intact. The corresponding Java source is included under `review/`; no original or modified APK is stored.

```sh
python3 porting/revisions/v2.5.5-release/restore.py patches-2.5.4.mpp patches-2.5.5.mpp --tools /path/to/pinned/smali
```

The release workflow requires successful verify-main, verify-release-mpp, and CodeQL runs on the exact main revision before it can publish the checked MPP. It updates the Morphe feed only after verifying the uploaded asset and its approved notes.
