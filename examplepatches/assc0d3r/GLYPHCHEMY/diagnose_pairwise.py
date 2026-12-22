import json, subprocess

with open('patches-list.json') as f:
    data = json.load(f)

target = '18.8.3.1022711984-release-arm64-v8a'
GFFC = 'Gboard Flag Family Composer'

def test_subset(subset_names):
    args = ['java', '-Xmx6g', '-jar', 'libs\\morphe-cli.jar', 'patch',
            '-p', 'dist/patches-1.5.8.mpp',
            '--exclusive', '--continue-on-error', '--validate', '--unsigned',
            '-o', 'build/test-subset.apk',
            'rea-1883-release\\gboard-1883-release.apk']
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
    out = result.stdout + result.stderr
    ok = 'ERROR: Failed:' not in out
    return ok, out, included

first7 = [
    "Auto unblock microphone",
    "Candidate Emoji Vibrancy",
    "Close Proactive Suggestions",
    "Enter Key Tasker Event",
    "Gboard Flag Family Composer",
    "Gboard Pointer Owner Composer",
    "Glide Trail Customization",
]
next7 = [
    "Bigger Toolbar",
    "Clear Unpinned Clipboard Button",
    "Disable One-Handed Mode on Long-Press Enter",
    "Field adaptation",
    "G Logo on Spacebar",
    "Hide Long-Press Accents",
    "Inline Suggestions",
]

for name in next7:
    subset = set(first7 + [name, GFFC])
    ok, out, included = test_subset(subset)
    status = 'PASS' if ok else 'FAIL'
    print('first7 + %r + GFFC: %s  (%d patches)' % (name, status, len(included)))
    if not ok:
        for line in out.splitlines():
            if 'ERROR' in line or 'Failed' in line:
                print('    ', line)
