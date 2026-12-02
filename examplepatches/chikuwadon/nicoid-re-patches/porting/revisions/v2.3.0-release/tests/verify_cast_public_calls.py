from collections import Counter
from pathlib import Path
import re
import sys

root = Path(sys.argv[1])
sender = 'Lcom/sauzask/nicoid/NicoidChormecastSenderService'
contracts = (
    ('Lcom/google/android/gms/common/api/Status;', 'o()Z', 'isSuccess()Z',
     {sender+'$c$a;': 1, 'Le/d/b/b/e/n/r/b;': 1}),
    ('Lcom/google/android/gms/common/ConnectionResult;', 'l()I', 'getErrorCode()I',
     {sender+'$d;': 1}),
    ('Lcom/google/android/gms/cast/CastDevice;', 'b(Landroid/os/Bundle;)Lcom/google/android/gms/cast/CastDevice;',
     'getFromBundle(Landroid/os/Bundle;)Lcom/google/android/gms/cast/CastDevice;', {sender+';': 1})
)

def load(name):
    path = name[1:-1] + '.smali'
    found = sorted(root.glob('*/' + path))
    if len(found) != 1:
        raise AssertionError((name, found))
    return found[0].read_text()

def method_body(content, name):
    return re.search(r'(?ms)^\.method [^\n]* ' + re.escape(name) + r'\n(.*?)^\.end method', content)[1]

def normalized_code(body):
    return [ln.strip() for ln in body.splitlines() if ln.strip() and not ln.strip().startswith(('.line', '#'))]

for owner, legacy, public, callers in contracts:
    sdk = load(owner)
    assert normalized_code(method_body(sdk, legacy)) == normalized_code(method_body(sdk, public)), public
    for caller, count in callers.items():
        source = load(caller)
        assert source.count(owner + '->' + public) == count
        assert (owner + '->' + legacy) not in source
    print(f'PASS {public}, {sum(callers.values())} call site(s), implementation identical')

pending = Counter()
for prefix in ('e/d/b/b', 'com/google/android/gms'):
    for directory in root.glob('*/' + prefix):
        for path in directory.rglob('*.smali'):
            source = path.read_text()
            for method in re.findall(r'(?ms)^\.method [^\n]*\n.*?^\.end method', source):
                if 'Landroid/app/PendingIntent;->getActivity(' not in method:
                    continue
                assert 'Landroid/os/Build$VERSION;->SDK_INT:I' in method
                assert re.search(r'const/16 [vp]\d+, 0x17\s+if-lt ', method)
                assert '0xc000000' in method and '0x8000000' in method
                pending[path.name] += 1
assert pending == {'c.smali': 1, 'd.smali': 1, 'e2.smali': 1, 'z1.smali': 1}, pending
print('PASS four bundled GMS PendingIntent factories retain SDK-23 immutable flag branches')
