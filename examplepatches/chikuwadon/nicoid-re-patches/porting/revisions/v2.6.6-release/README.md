# 2.6.6 release preparation

This is a private, unapproved preparation. The development parent is 2.6.6-dev.3
at 00491ddbef3030caab3897324d72657b8be2d1fa. Its public input is 2.6.5.
No private binary is needed to rebuild either stage.

From the repository root use the following commands with a temporary directory
in WORK, JDK 21 and Python 3.11+:

    r=porting/revisions/v2.6.6-release
    python3 -B "$r/build-parent.py" "$WORK/cache" "$WORK/dev.mpp"
    python3 -B "$r/reproduce.py" --cache "$WORK/cache" --base-dev3 "$WORK/dev.mpp" --output "$WORK/patches-2.6.6.mpp"
    python3 -B "$r/verify.py" --cache "$WORK/cache" "$WORK/dev.mpp" "$WORK/patches-2.6.6.mpp"
    python3 -B "$r/test_manager_dex.py" "$WORK/patches-2.6.6.mpp"
    python3 -B "$r/online-metadata.py" --dry --output "$WORK/feed"

The optional verifier flag --applied takes the dev and stable APKs from the
same Patcher host. Keep both APKs private. Only the version class may change.
The prior release feed must remain in place until the published asset is verified.
Approval of the notes and publication is separate. Keep the notes contract
disabled until explicit approval, update the JST date, note hash and CHANGELOG
together if the release date changes, and verify the exact main commit.
