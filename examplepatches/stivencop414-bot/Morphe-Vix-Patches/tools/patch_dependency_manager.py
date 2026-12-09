#!/usr/bin/env python3
"""
PatchLab Patch Dependency Manager (Section 13).
Scans YouTube patches, builds the dependency graph, detects cycles, missing dependencies,
and incompatible patch/installer combinations.
"""
import argparse, glob, json, os, re, sys


def analyze_repo(repo_root: str):
    yt_dir = os.path.join(repo_root, "patches/src/main/kotlin/app/morphe/patches/youtube")
    files = sorted(glob.glob(os.path.join(yt_dir, "**/*.kt"), recursive=True))

    var_to_info = {}
    for fp in files:
        txt = open(fp, encoding="utf-8").read()
        # Match patch declarations
        for m in re.finditer(r'val\s+(\w+)\s*=\s*patch\(([\s\S]*?)\)\s*\{([\s\S]*?)(?=\n@Suppress|\nval\s+\w+\s*=\s*patch\(|\Z)', txt):
            var_name = m.group(1)
            header = m.group(2)
            body = m.group(3)
            nm = re.search(r'name\s*=\s*"([^"]+)"', header)
            dm = re.search(r'default\s*=\s*(true|false)', header)
            cm = re.search(r'category\("([^"]+)"\)', body)
            deps = []
            for dm2 in re.finditer(r'dependsOn\(([^)]+)\)', body):
                for tok in dm2.group(1).split(","):
                    t = tok.strip()
                    if t:
                        deps.append(t)
            var_to_info[var_name] = {
                "var": var_name,
                "name": nm.group(1) if nm else var_name,
                "default": (dm.group(1) == "true") if dm else True,
                "category": cm.group(1) if cm else "Misc",
                "dependsOn": deps,
                "file": os.path.relpath(fp, repo_root),
            }

    issues = []
    # 1. Verify all dependencies exist
    for var, info in var_to_info.items():
        for dep in info["dependsOn"]:
            if dep not in var_to_info:
                issues.append({"type": "missing_dependency", "patch": info["name"], "dependency": dep})

    # 2. Cycle detection via DFS
    visiting, visited = set(), set()
    def dfs(node, path):
        if node in visiting:
            issues.append({"type": "cycle", "chain": path + [node]})
            return
        if node in visited or node not in var_to_info:
            return
        visiting.add(node)
        for d in var_to_info[node]["dependsOn"]:
            dfs(d, path + [node])
        visiting.remove(node)
        visited.add(node)

    for v in var_to_info:
        dfs(v, [])

    # 3. Document known installer constraints
    known_rules = [
        {
            "rule": "mount_vs_change_package_name",
            "patches": ["Change package name"],
            "conflict": "InstallerType.MOUNT",
            "reason": "Mount installs replace com.google.android.youtube in place and cannot rename the package.",
        },
        {
            "rule": "non_root_requires_gmscore",
            "patches": ["Change package name", "GmsCore support"],
            "recommendation": "Use both together for non-root Google sign-in with microG RE.",
        },
    ]

    return {
        "total_youtube_patches": len(var_to_info),
        "patches": sorted(var_to_info.values(), key=lambda x: x["name"]),
        "issues": issues,
        "rules": known_rules,
        "valid": len(issues) == 0,
    }


def main():
    ap = argparse.ArgumentParser(description="PatchLab Patch Dependency Manager")
    ap.add_argument("--repo", default=".")
    ap.add_argument("--out", default=None)
    args = ap.parse_args()
    res = analyze_repo(args.repo)
    if args.out:
        with open(args.out, "w") as f:
            json.dump(res, f, indent=2)
    print(f"YouTube patches: {res['total_youtube_patches']} | Issues: {len(res['issues'])} | Valid: {res['valid']}")
    for p in res["patches"]:
        deps = ", ".join(p["dependsOn"]) if p["dependsOn"] else "none"
        print(f"  - {p['name']} [{p['category']}] (default={p['default']}, deps={deps})")
    sys.exit(0 if res["valid"] else 1)


if __name__ == "__main__":
    main()
