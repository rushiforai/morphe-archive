"""Bridge a guarded Git index to an authenticated GitHub connector, without a PAT."""
import json
from pathlib import Path
import sys
from snapshot import git


def snapshot():
    changes = []
    records = git("diff-index", "--cached", "--raw", "--no-abbrev", "--no-renames", "HEAD")
    for record in records.decode().splitlines():
        meta, path = record.split("\t", 1)
        _, mode, _, oid, status = meta.split()
        if path.startswith('"') or mode not in ("000000", "100644", "100755"):
            raise SystemExit("Unsupported path or file mode for connector backup")
        changes.append(dict(path=path, mode=mode, sha=None if status == "D" else oid))
    return dict(branch=git("symbolic-ref", "--short", "HEAD").decode().strip(),
                parent=git("rev-parse", "HEAD").decode().strip(),
                base_tree=git("rev-parse", "HEAD^{tree}").decode().strip(),
                tree=git("write-tree").decode().strip(), changes=changes)


plan = Path("../connector-plan.json")
local = snapshot()
if sys.argv[1] == "prepare":
    plan.write_text(json.dumps(local, indent=2) + "\n")
    print(f"Prepared {len(local['changes'])} paths in {plan}. Awaiting GitHub connector publication.")
elif sys.argv[1] == "verify":
    actual = json.load(sys.stdin)
    if (local != json.loads(plan.read_text()) or not local["changes"]
            or actual["commit"]["tree"]["sha"] != local["tree"]
            or [p["sha"] for p in actual["parents"]] != [local["parent"]]):
        raise SystemExit("GitHub readback does not match the prepared backup")
    print(f"Verified {actual['sha']} with tree {local['tree']}")
else:
    raise SystemExit("Unknown connector command")
