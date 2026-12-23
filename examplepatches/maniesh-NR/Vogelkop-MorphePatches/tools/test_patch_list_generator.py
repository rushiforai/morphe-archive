#!/usr/bin/env python3
"""Regression test for PR #5 — versioned patch-bundle selection and manifest
version validation (PatchListGenerator.kt).

PR #5 reworks util/PatchListGenerator.kt so that:

  1. SELECTION: it constructs build/libs/patches-$version.mpp explicitly from
     the -DpatchVersion system property. The PRE-PR code took
     `listFiles { !javadoc && !sources && endsWith(".mpp") }!!.first()` —
     i.e. the FIRST match in File.listFiles() order, which is
     FILESYSTEM-DEPENDENT AND UNSPECIFIED (ext4 readdir, NTFS, overlayfs all
     differ; Gradle does not sort). With several versioned bundles in
     build/libs (stale builds left without `clean`, snapshot variants), the
     pre-PR generator could therefore load a stale or wrong-version bundle —
     nondeterministically.
  2. VALIDATION: it reads the bundle's JAR manifest Version attribute and
     rejects a mismatch against the requested version (pre-PR: no check; it
     silently generated a list for whatever bundle happened to be picked).

This test models both algorithms in Python using the standard library zipfile
module (a .mpp is a JAR/ZIP) with real META-INF/MANIFEST.MF entries. It does
NOT impose an enumeration order on the pre-PR model: listFiles() order is
modelled explicitly as a parameter and exercised under multiple simulated
orders, because asserting a single deterministic wrong pick would itself be
an enumeration-order assumption.

HONEST SCOPE: this is a behavioural model of the algorithm the PR ships; it
does not execute the compiled Kotlin generator (that requires the Morphe
Gradle plugin / read:packages PAT, see the PR description).

Assertions:
  1. Correct version-matched .mpp selected when several are present.
  2. A manifest Version mismatch is rejected.
  3. A missing bundle for the requested version is rejected.
  4. A bundle with no Version manifest attribute is rejected.
  5. The pre-PR filter excludes javadoc/sources jars (models the real
     listFiles filter — the PR description's "sources jar" risk is already
     covered by the pre-PR filter; the REAL defect is version/order below).
  6. The pre-PR "first match in enumeration order" is NOT GUARANTEED to pick
     the requested version: across simulated orders (filesystem-natural,
     alphabetical, reverse, adversarial) at least one order picks a bundle
     whose Version != requested, while the post-PR selection returns the
     identical version-matched file under every order (it does not enumerate
     at all).
  7. An empty build/libs is rejected.

Run:  python3 test_patch_list_generator.py
Exit 0 = all 7 assertions pass; non-zero = regression.
"""
import os
import sys
import tempfile
import zipfile

REQUESTED = "1.3.0"


def _make_mpp(path, version=None):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with zipfile.ZipFile(path, "w", zipfile.ZIP_DEFLATED) as z:
        if version is not None:
            manifest = f"Manifest-Version: 1.0\nVersion: {version}\n"
        else:
            manifest = "Manifest-Version: 1.0\n"
        z.writestr("META-INF/MANIFEST.MF", manifest)
        z.writestr("placeholder.txt", "synthetic mpp for testing\n")


def _read_manifest_version(mpp_path):
    with zipfile.ZipFile(mpp_path) as z:
        try:
            mf = z.read("META-INF/MANIFEST.MF").decode("utf-8")
        except KeyError:
            return None
    for line in mf.splitlines():
        if line.strip().startswith("Version:"):
            return line.split(":", 1)[1].strip()
    return None


def _pre_pr_filter(name):
    """Mirror of the pre-PR File.listFiles filename filter:
    !contains("javadoc") && !contains("sources") && endsWith(".mpp")."""
    return "javadoc" not in name and "sources" not in name and name.endswith(".mpp")


def select_pre_pr(build_libs, enumeration_order):
    """Mirror of the pre-PR selection: the FIRST filter match in the given
    enumeration order. `enumeration_order` models File.listFiles() order
    explicitly — the real order is filesystem-dependent and unspecified."""
    matches = [n for n in enumeration_order if _pre_pr_filter(n)]
    if not matches:
        return None
    return os.path.join(build_libs, matches[0])


def select_post_pr(build_libs, version):
    """Mirror of the post-PR selection: explicit path construction + version
    validation. Order-independent by construction (it never enumerates)."""
    patch_file = os.path.join(build_libs, f"patches-{version}.mpp")
    if not os.path.isfile(patch_file):
        raise FileNotFoundError(
            f"Compiled patch bundle not found for version {version}: {patch_file}"
        )
    manifest_version = _read_manifest_version(patch_file)
    if manifest_version is None:
        raise ValueError(
            f"Compiled patch bundle has no Version manifest attribute: {patch_file}"
        )
    if manifest_version != version:
        raise ValueError(
            f"Patch bundle version mismatch: expected {version}, "
            f"found {manifest_version} in {patch_file}"
        )
    return patch_file, manifest_version


def main():
    failures = []
    tmp = tempfile.mkdtemp(prefix="plg_")
    build_libs = os.path.join(tmp, "build", "libs")
    os.makedirs(build_libs)

    _make_mpp(os.path.join(build_libs, "patches-1.2.9.mpp"), version="1.2.9")   # stale
    _make_mpp(os.path.join(build_libs, "patches-1.3.0.mpp"), version="1.3.0")   # requested
    _make_mpp(os.path.join(build_libs, "patches-1.3.0-sources.mpp"), version="1.3.0")
    _make_mpp(os.path.join(build_libs, "patches-1.3.0-javadoc.mpp"), version="1.3.0")

    # 1. Correct version-matched selection
    path, mv = select_post_pr(build_libs, REQUESTED)
    if path.endswith("patches-1.3.0.mpp") and mv == "1.3.0":
        print("PASS  1. version-matched selection: patches-1.3.0.mpp selected, manifest Version matches")
    else:
        failures.append(f"version-matched selection picked {path} mv={mv}")
        print(f"FAIL  1. version-matched selection picked {path} mv={mv}")

    # 2. Mismatched manifest version is rejected
    _make_mpp(os.path.join(build_libs, "patches-9.9.9.mpp"), version="0.0.0-mismatch")
    try:
        select_post_pr(build_libs, "9.9.9")
        failures.append("mismatched manifest version was NOT rejected")
        print("FAIL  2. mismatched manifest version was NOT rejected")
    except ValueError as e:
        if "mismatch" in str(e).lower():
            print("PASS  2. mismatched manifest version rejected")
        else:
            failures.append(f"mismatched version rejected for wrong reason: {e}")
            print(f"FAIL  2. mismatched version rejected for wrong reason: {e}")

    # 3. Missing bundle for the requested version is rejected
    try:
        select_post_pr(build_libs, "8.8.8")
        failures.append("missing bundle was NOT rejected")
        print("FAIL  3. missing bundle was NOT rejected")
    except FileNotFoundError:
        print("PASS  3. missing bundle rejected")
    except Exception as e:
        failures.append(f"missing bundle raised {type(e).__name__}")
        print(f"FAIL  3. missing bundle raised {type(e).__name__}")

    # 4. Bundle with no Version manifest attribute is rejected
    _make_mpp(os.path.join(build_libs, "patches-7.7.7.mpp"), version=None)
    try:
        select_post_pr(build_libs, "7.7.7")
        failures.append("bundle with no Version attribute was NOT rejected")
        print("FAIL  4. bundle with no Version attribute was NOT rejected")
    except ValueError as e:
        if "no Version" in str(e):
            print("PASS  4. bundle with no Version manifest attribute rejected")
        else:
            failures.append(f"no-Version rejected for wrong reason: {e}")
            print(f"FAIL  4. no-Version rejected for wrong reason: {e}")

    # 5. The pre-PR filter excludes javadoc/sources jars (models the real
    #    listFiles filter — checked under EVERY simulated order below).
    all_names = sorted(os.listdir(build_libs))
    def _pick(order):
        p = select_pre_pr(build_libs, order)
        return os.path.basename(p) if p else None

    excluded_everywhere = all(
        _pick(o) not in {"patches-1.3.0-sources.mpp", "patches-1.3.0-javadoc.mpp"}
        for o in ([all_names, list(reversed(all_names))]
                  + [[n] for n in all_names])  # each name first, one at a time
    )
    if excluded_everywhere:
        print("PASS  5. pre-PR filter excludes sources/javadoc jars under every simulated order")
    else:
        failures.append("pre-PR model did not exclude a sources/javadoc jar")
        print("FAIL  5. pre-PR model did not exclude a sources/javadoc jar")

    # 6. The pre-PR "first match in enumeration order" is NOT GUARANTEED to
    #    pick the requested version. Exercise it under several simulated
    #    orders (File.listFiles() order is unspecified — do not assume one):
    #    the selection must NOT be the requested bundle in at least one order,
    #    while the post-PR selection is identical under every order.
    orders = {
        "filesystem-natural (os.listdir)": os.listdir(build_libs),
        "alphabetical": all_names,
        "reverse-alphabetical": list(reversed(all_names)),
        "adversarial (stale first)": ["patches-1.2.9.mpp"] + [n for n in all_names if n != "patches-1.2.9.mpp"],
        "adversarial (mismatch first)": ["patches-9.9.9.mpp"] + [n for n in all_names if n != "patches-9.9.9.mpp"],
    }
    picks = {label: os.path.basename(select_pre_pr(build_libs, order) or "")
             for label, order in orders.items()}
    wrong_orders = {label: p for label, p in picks.items() if p != f"patches-{REQUESTED}.mpp"}
    post_picks = {select_post_pr(build_libs, REQUESTED)[0] for _ in orders}
    if wrong_orders and post_picks == {os.path.join(build_libs, f"patches-{REQUESTED}.mpp")}:
        sample = sorted(wrong_orders.items())[0]
        print(f"PASS  6. pre-PR selection is order-dependent and not guaranteed: "
              f"{sample[0]} picks {sample[1]}; post-PR returns patches-{REQUESTED}.mpp under every order")
    else:
        failures.append(f"pre-PR picks: {picks}; post-PR picks: {post_picks}")
        print(f"FAIL  6. pre-PR picks: {picks}")

    # 7. Empty build/libs is rejected
    empty = tempfile.mkdtemp(prefix="plg_empty_")
    os.makedirs(os.path.join(empty, "build", "libs"))
    try:
        select_post_pr(os.path.join(empty, "build", "libs"), REQUESTED)
        failures.append("empty build/libs was NOT rejected")
        print("FAIL  7. empty build/libs was NOT rejected")
    except FileNotFoundError:
        print("PASS  7. empty build/libs rejected")

    if failures:
        print("\n" + str(len(failures)) + " failure(s):")
        for f in failures:
            print("  -", f)
        sys.exit(1)
    print("\nAll 7 assertions pass. PR #5 versioned-selection algorithm is correct.")
    sys.exit(0)


if __name__ == "__main__":
    main()
