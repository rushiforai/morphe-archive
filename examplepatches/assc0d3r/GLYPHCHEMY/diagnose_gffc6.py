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

first_7 = set(list(first_eighth)[:7])
second_7 = set(list(first_eighth)[7:])

first_7_list = sorted(first_7)
second_7_list = sorted(second_7)

# Test first 7 + pairs from second 7
base = set(first_7)
for i in range(len(second_7_list)):
    for j in range(i+1, len(second_7_list)):
        test_set = base.copy()
        test_set.add(second_7_list[i])
        test_set.add(second_7_list[j])
        gffc_failed, text = test_subset(test_set)
        status = 'FAIL' if gffc_failed else 'PASS'
        if gffc_failed:
            print('First 7 + "%s" + "%s": %s' % (second_7_list[i], second_7_list[j], status))
            for line in text.split('\n'):
                if 'Failed:' in line or 'ERROR:' in line:
                    print('    %s' % line.strip())

print('Done testing pairs')
