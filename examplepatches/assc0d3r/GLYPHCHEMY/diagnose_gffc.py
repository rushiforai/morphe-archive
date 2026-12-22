import json, subprocess

with open('patches-list.json') as f:
    data = json.load(f)

target = '18.8.3.1022711984-release-arm64-v8a'

def test_subset(subset_names):
    args = ['java', '-Xmx6g', '-jar', 'libs\\morphe-cli.jar', 'patch', '-p', 'dist/patches-1.5.8.mpp',
            '--exclusive', '--continue-on-error', '--validate', '--unsigned',
            '-o', 'build/test-subset.apk', 'rea-1883-release\\gboard-1883-release.apk']
    included = []
    for p in data['patches']:
        if p['name'] not in subset_names:
            continue
        comp = p.get('compatiblePackages', {})
        for pkg, versions in comp.items():
            if target in versions:
                args.extend(['-e', p['name']])
                included.append(p['name'])
                break
    result = subprocess.run(args, capture_output=True, text=True, timeout=300)
    text = result.stdout + result.stderr
    gffc_failed = 'Failed: Gboard Flag Family Composer' in text
    return gffc_failed, text

all_names = set()
for p in data['patches']:
    comp = p.get('compatiblePackages', {})
    for pkg, versions in comp.items():
        if target in versions:
            all_names.add(p['name'])
            break

names = sorted(all_names)
print('Total patches targeting %s: %d' % (target, len(names)))

half = len(names) // 2
first_half = set(names[:half])
second_half = set(names[half:])

print('First half size: %d' % len(first_half))
print('Second half size: %d' % len(second_half))

gffc_first, text1 = test_subset(first_half)
print('First half + GFFC: %s' % ('FAIL' if gffc_first else 'PASS'))
for line in text1.split('\n'):
    if 'Failed:' in line or 'ERROR:' in line:
        print('  %s' % line.strip())

print()

gffc_second, text2 = test_subset(second_half)
print('Second half + GFFC: %s' % ('FAIL' if gffc_second else 'PASS'))
for line in text2.split('\n'):
    if 'Failed:' in line or 'ERROR:' in line:
        print('  %s' % line.strip())
