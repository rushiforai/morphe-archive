# v2.6.1 release source

The cumulative effective overlay is relative to the published v2.6.0 MPP.
The fixed candidate is derived from the device-tested v2.6.1-dev.18.
Reconstruct from the published base with the pinned smali tools using
`.github/scripts/prepare-v2.6.1-mpp.sh` (on main in GitHub Actions).
Parts concatenate in lexical order.

* Base SHA-256: `69438668d5633b4468a18611fc350dbea679ccd4fc4c2e2b8a94824a5085b955`
* Overlay SHA-256: `b76ef087cce94ebe208e5361365f72be8fd981b36c1b249b1995c1d8a7851af6`
* Official MPP SHA-256: `dc93be4ee4562886a41cc256eb482ece869b0099dbae184781d5788555f2adfd`

The release workflow requires successful verify-main, verify-release-mpp
and CodeQL runs on the exact main commit. The feed is advanced only
after publication and asset verification.
