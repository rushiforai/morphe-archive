#!/usr/bin/env python3
"""Regression test for PR #5 — nested Android manifest property handling:
discovery AND removal.

PR #5 reworks RemoveAdTrackingPermissionsPatch.kt in three ways:

  1. DISCOVERY: <property> elements are found with
     document.getElementsByTagName("property") (a recursive, document-wide
     search) instead of only iterating the direct children of <manifest>. The
     reason: android.adservices.AD_SERVICES_CONFIG is declared as a <property>
     inside <application>, not as a direct child of <manifest>, so the old
     direct-child scan would never find it.
  2. PERMISSION VARIANTS: permissions may be <uses-permission> or
     <uses-permission-sdk-23>; attribute names may surface with or without the
     bound android: namespace prefix, so the code reads android:name first and
     falls back to the namespace-qualified lookup.
  3. REMOVAL: each matched node is removed from its ACTUAL parent via
     node.parentNode?.removeChild(node). The pre-fix code
     (toRemove.forEach(manifest::removeChild)) throws DOMException(NOT_FOUND_ERR)
     for any matched node that is not a direct child of <manifest> — i.e. for
     every nested <property> — which would abort the whole patch.

This test models that algorithm in Python with the standard-library DOM parser
(xml.dom.minidom) and executes REAL DOM mutations (not merely discovery).

HONEST SCOPE: this is a behavioural model of the algorithm the PR ships — it
runs the same node-selection rules and the same DOM API call sequence
(parentNode.removeChild) against the same DOM structures, but it does NOT
execute the compiled Kotlin patch itself (that requires the Morphe Gradle
plugin / read:packages PAT, see the PR description). It proves the algorithm
is correct as specified; the compiled artefact is validated by the Gradle
build when credentials permit.

Run:  python3 test_manifest_property_nesting.py
Exit 0 = all 13 assertions pass; non-zero = regression.
"""
import sys
from xml.dom import minidom
from xml.dom import NotFoundErr  # the SPECIFIC DOMException minidom raises on removeChild-of-non-child

ANDROID_NS = "http://schemas.android.com/apk/res/android"
TARGET_PROP = "android.adservices.AD_SERVICES_CONFIG"
TARGET_PERM = "android.permission.ACCESS_ADSERVICES_AD_ID"  # also in PERMISSION_NAMES
# The production permission set, mirrored verbatim from the PR:
PERMISSION_NAMES = {
    "android.permission.ACCESS_ADSERVICES_AD_ID",
    "android.permission.ACCESS_ADSERVICES_ATTRIBUTION",
    "android.permission.ACCESS_ADSERVICES_TOPICS",
    "com.google.android.gms.permission.AD_ID",
    "com.google.android.finsky.permission.BIND_GET_INSTALL_REFERRER_SERVICE",
    "android.permission.READ_BASIC_PHONE_STATE",
    "com.huawei.appmarket.service.commondata.permission.GET_COMMON_DATA",
}
PROPERTY_NAMES = {TARGET_PROP}
PERMISSION_TAGS = {"uses-permission", "uses-permission-sdk-23"}
KEEP_PERM = "android.permission.INTERNET"          # must survive every removal
KEEP_PROP = "com.example.app.UNRELATED_PROPERTY"   # must survive every removal

MANIFEST_NESTED = f"""<?xml version="1.0" encoding="utf-8"?>
<manifest xmlns:android="{ANDROID_NS}" package="com.opera.browser">
    <uses-permission android:name="{TARGET_PERM}" />
    <application>
        <property android:name="{TARGET_PROP}" />
    </application>
</manifest>"""

MANIFEST_DIRECT_CHILD = f"""<?xml version="1.0" encoding="utf-8"?>
<manifest xmlns:android="{ANDROID_NS}" package="com.opera.browser">
    <uses-permission android:name="{TARGET_PERM}" />
    <property android:name="{TARGET_PROP}" />
</manifest>"""

MANIFEST_NONE = f"""<?xml version="1.0" encoding="utf-8"?>
<manifest xmlns:android="{ANDROID_NS}" package="com.opera.browser">
    <uses-permission android:name="{TARGET_PERM}" />
    <application />
</manifest>"""

# Two TARGET matches nested under DIFFERENT parents (<application> and
# <service>), plus an unrelated property that must survive.
MANIFEST_MULTI_NESTED = f"""<?xml version="1.0" encoding="utf-8"?>
<manifest xmlns:android="{ANDROID_NS}" package="com.opera.browser">
    <uses-permission android:name="{TARGET_PERM}" />
    <application>
        <property android:name="{TARGET_PROP}" />
        <property android:name="{KEEP_PROP}" />
        <service android:name="com.opera.some.Service">
            <property android:name="{TARGET_PROP}" />
        </service>
    </application>
</manifest>"""

# One TARGET match as a direct child of <manifest> AND one nested under
# <application>; both permission tag variants present; unrelated permission
# and property that must survive.
MANIFEST_MIXED = f"""<?xml version="1.0" encoding="utf-8"?>
<manifest xmlns:android="{ANDROID_NS}" package="com.opera.browser">
    <uses-permission android:name="{TARGET_PERM}" />
    <uses-permission-sdk-23 android:name="com.google.android.gms.permission.AD_ID" />
    <uses-permission android:name="{KEEP_PERM}" />
    <property android:name="{TARGET_PROP}" />
    <application>
        <property android:name="{TARGET_PROP}" />
        <property android:name="{KEEP_PROP}" />
    </application>
</manifest>"""

# Namespace-prefix variation: the android namespace URI is bound to the
# prefix `a:` instead of `android:`, and attributes are written a:name="...".
# getAttribute("android:name") returns "" here, so the code's namespace-
# qualified fallback (getAttributeNS(ANDROID_NS, "name")) is what must find
# the values — mirroring the Kotlin .ifBlank { getAttributeNS(...) }.
MANIFEST_NS_PREFIX = f"""<?xml version="1.0" encoding="utf-8"?>
<manifest xmlns:a="{ANDROID_NS}" package="com.opera.browser">
    <uses-permission a:name="{TARGET_PERM}" />
    <uses-permission a:name="{KEEP_PERM}" />
    <application>
        <property a:name="{TARGET_PROP}" />
    </application>
</manifest>"""


def _name(node):
    """Mirror of the PR's name lookup: android:name first, then the
    namespace-qualified fallback."""
    return node.getAttribute("android:name") or node.getAttributeNS(ANDROID_NS, "name")


def _count_named(doc, tag, value):
    """Structural count: elements with this tagName whose resolved name equals
    value (namespace-aware)."""
    nodes = doc.getElementsByTagName(tag)
    return sum(1 for i in range(nodes.length) if _name(nodes.item(i)) == value)


def _attached(node):
    """Structural check: the node still has a parent and is in parent.childNodes."""
    return node.parentNode is not None and node in node.parentNode.childNodes


def run_patch(manifest_xml):
    """Faithful mirror of the PR's execute{} algorithm:

      1. permission scan — DIRECT children of <manifest> only, tag in
         {uses-permission, uses-permission-sdk-23}, name in PERMISSION_NAMES;
      2. property scan — document.getElementsByTagName("property") (recursive),
         name in PROPERTY_NAMES;
      3. removal — node.parentNode.removeChild(node) for every matched node
         (the PR's node.parentNode?.removeChild(node); in Python the parent is
         always present for matched elements).

    Returns (doc, removed_names) with the mutations applied to the live DOM.
    """
    doc = minidom.parseString(manifest_xml)
    manifest = doc.documentElement
    to_remove = []
    removed_names = []

    children = manifest.childNodes
    for i in range(children.length):
        node = children.item(i)
        if node.nodeType != node.ELEMENT_NODE:
            continue
        name = _name(node)
        if node.tagName in PERMISSION_TAGS and name in PERMISSION_NAMES:
            to_remove.append(node)
            removed_names.append(name)

    properties = doc.getElementsByTagName("property")
    for i in range(properties.length):
        node = properties.item(i)
        if node.nodeType != node.ELEMENT_NODE:
            continue
        name = _name(node)
        if name in PROPERTY_NAMES:
            to_remove.append(node)
            removed_names.append(name)

    for node in to_remove:
        node.parentNode.removeChild(node)
    return doc, removed_names


def find_properties_pre_pr(manifest_xml):
    """The PRE-PR discovery: direct children of <manifest> only."""
    doc = minidom.parseString(manifest_xml)
    root = doc.documentElement
    found = []
    for i in range(root.childNodes.length):
        node = root.childNodes[i]
        if node.nodeType != node.ELEMENT_NODE:
            continue
        if node.tagName == "property" and _name(node) == TARGET_PROP:
            found.append(node)
    return found


def find_properties_post_pr(manifest_xml):
    """The POST-PR discovery: document-wide getElementsByTagName."""
    doc = minidom.parseString(manifest_xml)
    found = []
    props = doc.getElementsByTagName("property")
    for i in range(props.length):
        node = props.item(i)
        if _name(node) == TARGET_PROP:
            found.append(node)
    return found


def main():
    failures = []

    # ---- discovery ----
    pre = find_properties_pre_pr(MANIFEST_NESTED)
    post = find_properties_post_pr(MANIFEST_NESTED)
    if len(pre) == 0 and len(post) == 1:
        print("PASS  1. nested <property> under <application>: pre-PR misses it, PR finds it")
    else:
        failures.append(f"nested property: pre={len(pre)} post={len(post)}")
        print(f"FAIL  1. nested <property>: pre={len(pre)} post={len(post)}")

    pre = find_properties_pre_pr(MANIFEST_DIRECT_CHILD)
    post = find_properties_post_pr(MANIFEST_DIRECT_CHILD)
    if len(pre) == 1 and len(post) == 1:
        print("PASS  2. <property> direct child of <manifest>: both find it")
    else:
        failures.append(f"direct-child property: pre={len(pre)} post={len(post)}")
        print(f"FAIL  2. direct-child property: pre={len(pre)} post={len(post)}")

    pre = find_properties_pre_pr(MANIFEST_NONE)
    post = find_properties_post_pr(MANIFEST_NONE)
    perms = _count_named(minidom.parseString(MANIFEST_NONE), "uses-permission", TARGET_PERM)
    if len(pre) == 0 and len(post) == 0 and perms == 1:
        print("PASS  3. no property present: neither finds it; permission scan still works")
    else:
        failures.append(f"no-property: pre={len(pre)} post={len(post)} perms={perms}")
        print(f"FAIL  3. no property present: pre={len(pre)} post={len(post)} perms={perms}")

    post = find_properties_post_pr(f"""<?xml version="1.0" encoding="utf-8"?>
<manifest xmlns:android="{ANDROID_NS}" package="com.opera.browser">
    <application>
        <property android:name="{KEEP_PROP}" />
    </application>
</manifest>""")
    if len(post) == 0:
        print("PASS  4. unrelated nested <property> is not swept (name-gated)")
    else:
        failures.append(f"unrelated property swept: {len(post)}")
        print(f"FAIL  4. unrelated nested <property> swept: {len(post)}")

    # ---- removal execution with STRUCTURAL verification ----
    # 5. Single nested property removed via parentNode.removeChild; the removed
    #    node is detached (parentNode is None); application element and the
    #    permission survive (structurally, not just substring-wise).
    doc, removed = run_patch(MANIFEST_NESTED)
    out = doc.toxml()
    # MANIFEST_NESTED declares both a matching permission and a nested
    # matching property, so the patch removes both.
    ok = (
        removed == [TARGET_PERM, TARGET_PROP]
        and _count_named(doc, "property", TARGET_PROP) == 0
        and TARGET_PROP not in out
        and len(doc.getElementsByTagName("application")) == 1
        and len(doc.getElementsByTagName("manifest")) == 1
    )
    if ok:
        print("PASS  5. nested removal via parentNode.removeChild: property gone (structural), document intact")
    else:
        failures.append(f"nested removal: removed={removed}")
        print(f"FAIL  5. nested removal: removed={removed}, structure checks failed")

    # 6. The historical defect: manifest.removeChild(nestedNode) raises
    #    NotFoundErr — caught SPECIFICALLY (not a bare except). The DOM must
    #    be UNCHANGED afterwards (a failed removeChild removes nothing).
    doc2 = minidom.parseString(MANIFEST_NESTED)
    root2 = doc2.documentElement
    nested_node = None
    props2 = doc2.getElementsByTagName("property")
    for i in range(props2.length):
        if _name(props2.item(i)) == TARGET_PROP:
            nested_node = props2.item(i)
            break
    caught = None
    if nested_node is not None:
        try:
            root2.removeChild(nested_node)
        except NotFoundErr as e:
            caught = e
        except Exception as e:  # any other type = wrong failure mode
            caught = f"WRONG-TYPE:{type(e).__name__}"
    if isinstance(caught, NotFoundErr):
        still_there = _count_named(doc2, "property", TARGET_PROP) == 1 and _attached(nested_node)
        if still_there:
            print("PASS  6. old manifest.removeChild(nestedNode) raises NotFoundErr specifically; DOM unchanged")
        else:
            failures.append("NotFoundErr raised but DOM mutated")
            print("FAIL  6. NotFoundErr raised but DOM was mutated")
    else:
        failures.append(f"old removeChild raised {caught!r} instead of NotFoundErr")
        print(f"FAIL  6. old manifest.removeChild raised {caught!r} (expected xml.dom.NotFoundErr)")

    # 7. Combined removal (the real patch scenario): direct-child permission +
    #    nested property removed in one pass; both gone structurally; manifest
    #    and application elements intact.
    doc3, removed3 = run_patch(MANIFEST_NESTED)
    ok3 = (
        sorted(removed3) == sorted([TARGET_PERM, TARGET_PROP])
        and _count_named(doc3, "property", TARGET_PROP) == 0
        and _count_named(doc3, "uses-permission", TARGET_PERM) == 0
        and len(doc3.getElementsByTagName("application")) == 1
        and doc3.documentElement.tagName == "manifest"
    )
    if ok3:
        print("PASS  7. combined removal: permission + nested property both gone (structural), document intact")
    else:
        failures.append(f"combined removal: removed={removed3}")
        print(f"FAIL  7. combined removal: removed={removed3}, structure checks failed")

    # 8. MULTIPLE matching nested properties under DIFFERENT parents
    #    (<application> and <service>): every match removed, none left.
    doc4, removed4 = run_patch(MANIFEST_MULTI_NESTED)
    ok4 = (
        removed4 == [TARGET_PERM, TARGET_PROP, TARGET_PROP]
        and _count_named(doc4, "property", TARGET_PROP) == 0
        and len(doc4.getElementsByTagName("service")) == 1
        and _count_named(doc4, "property", KEEP_PROP) == 1
    )
    if ok4:
        print("PASS  8. multiple matching nested properties (application + service): all removed; unrelated kept")
    else:
        failures.append(f"multi-nested removal: removed={removed4}")
        print(f"FAIL  8. multi-nested removal: removed={removed4}, structure checks failed")

    # 9. MIXED root-level + nested matching properties: BOTH removed.
    doc5, removed5 = run_patch(MANIFEST_MIXED)
    ok5 = (
        sorted(removed5) == sorted([
            TARGET_PERM,                       # uses-permission variant
            "com.google.android.gms.permission.AD_ID",  # uses-permission-sdk-23 variant
            TARGET_PROP,                       # root-level property
            TARGET_PROP,                       # nested property
        ])
        and _count_named(doc5, "property", TARGET_PROP) == 0
    )
    if ok5:
        print("PASS  9. mixed root-level + nested matching properties: both removed (2 matches)")
    else:
        failures.append(f"mixed removal: removed={removed5}")
        print(f"FAIL  9. mixed removal: removed={removed5}, structure checks failed")

    # 10. Unrelated PROPERTY preserved after actual removal — structural:
    #     still attached to its parent, still findable, name intact.
    keeper = None
    props5 = doc5.getElementsByTagName("property")
    for i in range(props5.length):
        if _name(props5.item(i)) == KEEP_PROP:
            keeper = props5.item(i)
            break
    if keeper is not None and _attached(keeper):
        print("PASS  10. unrelated property preserved after removal: attached to parent, findable, name intact")
    else:
        failures.append("unrelated property lost or detached after removal")
        print("FAIL  10. unrelated property lost or detached after removal")

    # 11. Unrelated PERMISSION preserved after actual removal — structural.
    keep_perm_count = _count_named(doc5, "uses-permission", KEEP_PERM)
    if keep_perm_count == 1:
        print("PASS  11. unrelated permission preserved after removal: INTERNET still declared")
    else:
        failures.append(f"unrelated permission count after removal: {keep_perm_count}")
        print(f"FAIL  11. unrelated permission count after removal: {keep_perm_count} (expected 1)")

    # 12. BOTH permission tag variants matched and removed (uses-permission and
    #     uses-permission-sdk-23) — structural zero counts afterwards.
    ok12 = (
        _count_named(doc5, "uses-permission", TARGET_PERM) == 0
        and _count_named(doc5, "uses-permission-sdk-23", "com.google.android.gms.permission.AD_ID") == 0
        and _count_named(doc5, "uses-permission", KEEP_PERM) == 1
    )
    if ok12:
        print("PASS  12. both permission tag variants removed; unrelated permission kept")
    else:
        failures.append("permission tag variants not fully removed or over-removed")
        print("FAIL  12. permission tag variants not fully removed or over-removed")

    # 13. Namespace-prefix variation: android URI bound to prefix `a:` — the
    #     namespace-qualified fallback must find and remove both matches.
    doc6, removed6 = run_patch(MANIFEST_NS_PREFIX)
    ok13 = (
        sorted(removed6) == sorted([TARGET_PERM, TARGET_PROP])
        and _count_named(doc6, "property", TARGET_PROP) == 0
        and _count_named(doc6, "uses-permission", TARGET_PERM) == 0
        and _count_named(doc6, "uses-permission", KEEP_PERM) == 1
    )
    if ok13:
        print("PASS  13. namespace-prefix variation (a:name without android: prefix): fallback resolves, matches removed")
    else:
        failures.append(f"ns-prefix variation: removed={removed6}")
        print(f"FAIL  13. ns-prefix variation: removed={removed6}, structure checks failed")

    if failures:
        print("\n" + str(len(failures)) + " regression(s):")
        for f in failures:
            print("  -", f)
        sys.exit(1)
    print("\nAll 13 assertions pass. PR #5 nested-property discovery + removal is correct.")
    sys.exit(0)


if __name__ == "__main__":
    main()
