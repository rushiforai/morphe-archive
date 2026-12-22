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

# First half from previous run
first_half = set(names[:56])

# Now test first quarter and second quarter of first half
quarter = len(first_half) // 2
first_q = set(list(first_half)[:quarter])
second_q = set(list(first_half)[quarter:])

print('Testing first quarter of first half: %d patches' % len(first_q))
gffc_first, text1 = test_subset(first_q)
print('First quarter + GFFC: %s' % ('FAIL' if gffc_first else 'PASS'))
for line in text1.split('\n'):
    if 'Failed:' in line or 'ERROR:' in line:
        print('  %s' % line.strip())
print()

print('Testing second quarter of first half: %d patches' % len(second_q))
gffc_second, text2 = test_subset(second_q)
print('Second quarter + GFFC: %s' % ('FAIL' if gffc_second else 'PASS'))
for line in text2.split('\n'):
    if 'Failed:' in line or 'ERROR:' in line:
        print('  %s' % line.strip())
