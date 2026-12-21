from pathlib import Path
import json
s=Path(__file__).resolve().parents[1]
plans=json.loads((s/'native-patches.json').read_text(encoding='utf-8'))
plan=next(p for p in plans if p['path'].endswith('/rel.smali'))
code=''.join(''.join(e['new']) for e in plan['edits'])
assert 'Lrel;->h0:Lw0j;' in code, 'editor language must use h0, not discovery state'
assert 'Lvmk;->c:Ljava/lang/String;' in code, 'removed language getters must use the native field'
assert 'instance-of v2, v1, Lvmk;' in code, 'unknown startup state must fall back to native'
assert code.index('Lhaodh/BoundedAiQueue;->allowed') < code.index('Lrel;->h0:'), 'ordinary engines must not inspect editor state'
text=(s/'java/haodh/NativeAiQueue.java').read_text(encoding='utf-8')
assert 'Arrays.asList(call(field(reader, "X")' in text, 'provider state is X in 1.4.0'
print('PASS discovery gate, editor provider/profile ABI and fallback ordering')
