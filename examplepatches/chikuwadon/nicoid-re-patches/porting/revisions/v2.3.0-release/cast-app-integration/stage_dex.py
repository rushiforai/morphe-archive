"""Stage app and SDK smali in distinct, correctly numbered DEX directories."""
import argparse
import json
from pathlib import Path
import re

CLASS = re.compile(r'(?m)^\.class (?:[^\n]+ )?(L[^;]+;)$')
TYPE = re.compile(r'L[^;<>\s,"{}]+;')
QUOTED = re.compile(r'"(?:[^"\\]|\\.)*"')
ABI = re.compile(r'(?m)^\.(?:class|super|implements|method|field) .+$')
LEGACY = ('Le/d/b/b/', 'Lcom/google/android/gms/')
PRIVATE = ('Landroidx/', 'Landroid/support/', 'Lkotlin/', 'Lkotlinx/')
VENDOR = 'Lapp/nicoid/castvendor/'
SERVICE = 'Lcom/sauzask/nicoid/NicoidChormecastSenderService'
CALLBACKS = {f'{SERVICE}${suffix};' for suffix in ('b', 'c', 'c$a', 'd')}
SHARED = 'Lcom/google/common/util/concurrent/ListenableFuture;'
DEX = re.compile(r'classes(?:(\d+))?')


def index(root):
    result = {}
    for path in sorted(root.rglob('*.smali')):
        raw = path.read_text()
        match = CLASS.search(raw)
        if not match or match[1] in result:
            raise ValueError(f'Malformed or duplicate class: {path}')
        result[match[1]] = path.relative_to(root), raw
    return result


def dex_number(directory):
    match = DEX.fullmatch(directory)
    if not match:
        raise ValueError(f'Invalid input DEX directory: {directory}')
    number = int(match[1] or '1')
    if match[1] and (number < 2 or str(number) != match[1]):
        raise ValueError(f'Invalid input DEX sequence: {directory}')
    return number


def stage(app, donor, ports, out):
    app_classes, sdk_classes, replacements = map(index, (app, donor, ports))
    if not app_classes or not sdk_classes or not replacements:
        raise ValueError('App, SDK and replacements must each have class definitions')
    collisions = sorted(app_classes.keys() & sdk_classes.keys())
    removed = {name for name in app_classes if name.startswith(LEGACY)}
    if not removed or CALLBACKS - app_classes.keys():
        raise ValueError('Expected legacy Cast classes are absent')
    active = {name: pair for name, pair in app_classes.items() if name not in removed | CALLBACKS}
    for name, (_, new) in replacements.items():
        path, original = active[name]
        if original == new:
            raise ValueError(f'Redundant replacement: {name}')
        active[name] = path, new
    if SHARED in collisions:
        if ABI.findall(active[SHARED][1]) != ABI.findall(sdk_classes[SHARED][1]):
            raise ValueError('Incompatible shared ListenableFuture interface')
        del sdk_classes[SHARED]
    moved = {name: VENDOR + name[1:] for name in sdk_classes if name.startswith(PRIVATE)}
    names = {name[1:-1].replace('/', '.'): target[1:-1].replace('/', '.') for name, target in moved.items()}
    sdk_types = {moved.get(name, name) for name in sdk_classes}
    conflict = active.keys() & sdk_types
    if conflict:
        raise ValueError(f'Unresolved SDK class-name collision: {sorted(conflict)}')
    all_types = active.keys() | sdk_types
    part_numbers = {dex_number(path.parts[0]) for path, _ in active.values()}
    first_sdk = max(part_numbers) + 1
    if part_numbers != set(range(1, first_sdk)):
        raise ValueError('App DEX numbers must be contiguous')
    scopes = (*LEGACY, VENDOR, 'Lapp/nicoid/castmigration/')
    unresolved = {}
    out.mkdir(parents=True, exist_ok=False)

    def write(name, data, part, scope):
        code = QUOTED.sub('', data)
        missing = {token for token in TYPE.findall(code) if token.startswith(scope) and token not in all_types}
        missing.update(token for token in TYPE.findall(code) if token in CALLBACKS)
        if missing:
            unresolved[name] = sorted(missing)
        folder = 'classes' if part == 1 else f'classes{part}'
        path = out / folder / (name[1:-1] + '.smali')
        path.parent.mkdir(parents=True, exist_ok=True)
        with path.open('x') as file:
            file.write(data)

    for name, (path, data) in active.items():
        write(name, data, dex_number(path.parts[0]), scopes)
    for offset, (name, (_, data)) in enumerate(sdk_classes.items()):
        relocated = TYPE.sub(lambda m: moved.get(m[0], m[0]), data)
        relocated = QUOTED.sub(lambda m: '"' + names.get(m[0][1:-1], m[0][1:-1]) + '"', relocated)
        write(moved.get(name, name), relocated, first_sdk + offset % 3, (*scopes, *PRIVATE))

    plan = {
        'app_classes': len(app_classes), 'combined_classes': len(all_types),
        'sdk_classes_added': len(sdk_types), 'sdk_first_dex': first_sdk,
        'removed_legacy_sdk': sorted(removed), 'removed_legacy_callbacks': sorted(CALLBACKS),
        'replaced_app_classes': sorted(replacements), 'original_collisions': collisions,
        'relocated_sdk_types': moved, 'unresolved_types': unresolved,
    }
    (out / 'class-plan.json').write_text(json.dumps(plan, indent=2) + '\n')
    if unresolved:
        raise ValueError(f'Unresolved type references in {len(unresolved)} classes')


if __name__ == '__main__':
    parser = argparse.ArgumentParser(description=__doc__)
    for option in ('app', 'donor', 'ports', 'out'):
        parser.add_argument(option, type=Path)
    args = parser.parse_args()
    stage(args.app, args.donor, args.ports, args.out)
