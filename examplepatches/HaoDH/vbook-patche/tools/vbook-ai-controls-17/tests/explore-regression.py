from pathlib import Path
import json
s=Path(__file__).resolve().parents[1]
plans=json.loads((s/'native-patches.json').read_text(encoding='utf-8'))
plan=next(p for p in plans if p['path'].endswith('/x3k.smali'))
code=''.join(''.join(e['new']) for e in plan['edits'])
assert 'Lx3k;->g0:Lquh;' in code, 'editor language must use g0, not discovery state h0'
assert 'Ladj;->c:Ljava/lang/String;' in code, 'removed language getters must use the native field'
assert 'instance-of v2, v1, Ladj;' in code, 'unknown startup state must fall back to native'
assert code.index('Lhaodh/BoundedAiQueue;->allowed') < code.index('Lx3k;->g0:'), 'ordinary engines must not inspect editor state'
text=(s/'java/haodh/NativeAiQueue.java').read_text(encoding='utf-8')
assert 'Arrays.asList(call(field(reader, "W")' in text, 'provider state is W in 1.3.3'
print('PASS discovery gate, editor provider/profile ABI and fallback ordering')
