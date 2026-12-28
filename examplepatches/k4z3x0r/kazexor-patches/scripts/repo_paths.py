"""Repository paths and explicit package selection shared by script entry points."""
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
BASELINE = ROOT / 'docs/compatibility/app-baseline.json'


def inventory_path(override=None, root=ROOT):
    if override:
        return root / override
    candidates = [root / folder / 'APK_INVENTORY.json'
                  for folder in ('rea', 'research/reports', 'engineering/omega')]
    return next((p for p in candidates if p.is_file()), candidates[0])


def exclusions(value):
    if not value:
        return set()
    result = {s.strip() for s in value.split(',')}
    if any(not s or '.' not in s for s in result):
        raise ValueError('Use comma-separated package IDs, e.g. com.booking,com.netflix.mediaclient')
    return result


def filtered(patches, excluded):
    if not excluded:
        return patches
    result = []
    for patch in patches:
        packages = patch.get('compatiblePackages')
        if not packages:
            result.append(patch)
            continue
        kept = [p for p in packages if p['packageName'] not in excluded]
        if kept:
            result.append(dict(patch, compatiblePackages=kept))
    return result
