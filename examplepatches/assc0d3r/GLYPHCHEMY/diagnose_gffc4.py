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
first_half = set(names[:56])
first_q = set(list(first_half)[:28])
first_eighth = set(list(first_q)[:14])

# List the first 14 patches
print('First 14 patches (alphabetically):')
for i, name in enumerate(sorted(first_eighth)):
    print('  %2d. %s' % (i+1, name))
print()

# Test first 7
first_7 = set(list(first_eighth)[:7])
second_7 = set(list(first_eighth)[7:])

print('Testing first 7 patches:')
gffc_first, text1 = test_subset(first_7)
print('First 7 + GFFC: %s' % ('FAIL' if gffc_first else 'PASS'))
for line in text1.split('\n'):
    if 'Failed:' in line or 'ERROR:' in line:
        print('  %s' % line.strip())
print()

print('Testing next 7 patches:')
gffc_second, text2 = test_subset(second_7)
print('Next 7 + GFFC: %s' % ('FAIL' if gffc_second else 'PASS'))
for line in text2.split('\n'):
    if 'Failed:' in line or 'ERROR:' in line:
        print('  %s' % line.strip())
