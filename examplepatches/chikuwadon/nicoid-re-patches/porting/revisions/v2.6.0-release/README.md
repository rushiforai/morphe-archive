# v2.6.0 release preparation

Reconstruct the effective cumulative changes from the published v2.5.6 MPP and the device-verified v2.5.7-dev.46 candidate. The stable candidate changes only the displayed patch version. The overlay contains the final Smali differences for all executable payloads, exact host class/resource changes and package-member metadata. Unchanged entries come from the published base.

The published base SHA-256 is `e3dba2b36b6f605aaefaa5971e0325d13ec4fc16fd719f90ff220e3b46fa21b4`. The tested dev.46 MPP SHA-256 is `34b22f87c50df8443a7ef59a39b56dbcd5e1f9eb06c2a9cd2e576e0acc73d856`. The stable candidate and independent source reconstruction both have SHA-256 `69438668d5633b4468a18611fc350dbea679ccd4fc4c2e2b8a94824a5085b955`.

Concatenate the 23 ordered binary files in `overlay-parts/` into `cumulative-overlay.zip` and check SHA-256 `777cd50d94673cb30f013f8eaed6233bb52a8709f0a66e87b1f4939c4f18b67c`. Run `python3 reconstruct.py BASE.mpp OUTPUT.mpp DEX_TOOLS cumulative-overlay.zip` with the pinned smali 2.5.2 tooling. The build checks every archive member and the complete stable MPP hash. The audited APK difference contains only one version-reporting class. Neither the original APK nor user data is included.

The manual fixed release workflow requires verify-main, verify-release-mpp and CodeQL success on the exact main commit before publishing.
