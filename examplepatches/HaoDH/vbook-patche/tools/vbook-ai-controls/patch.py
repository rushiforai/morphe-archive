"""Scoped vi->vi editing hooks for the inspected vBook 1.3.1 build."""
from pathlib import Path
import re
import sys

ROOT = Path(__file__).resolve().parent
HOOKS = {
    'smali/agj.smali': ('.method public final A(Ljava/lang/String;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;', 9, '''
    iget-object v0, p0, Lagj;->X:Lm3h;
    invoke-virtual {v0}, Lm3h;->getValue()Ljava/lang/Object;
    move-result-object v0
    check-cast v0, Ljava/lang/String;
    iget-object v1, p0, Lagj;->h0:Lm3h;
    invoke-virtual {v1}, Lm3h;->getValue()Ljava/lang/Object;
    move-result-object v1
    check-cast v1, Liqi;
    invoke-virtual {v1}, Liqi;->c()Ljava/lang/String;
    move-result-object v1
    invoke-static {v0, p1, v1}, Lhaodh/EditingGate;->allow(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Z
    move-result v0
    if-eqz v0, :haodh_regular_gate
    sget-object v0, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;
    return-object v0
    :haodh_regular_gate
'''),
    'smali_classes3/rkj.smali': ('.method public final g(Ljava/lang/String;)Z', 7, '''
    iget-object v0, p0, Lrkj;->s:Ljava/lang/String;
    iget-object v1, p0, Lrkj;->j:Ljava/lang/String;
    invoke-static {v0, p1, v1}, Lhaodh/EditingGate;->allow(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Z
    move-result v0
    if-eqz v0, :haodh_regular_gate
    const/4 v0, 0x1
    return v0
    :haodh_regular_gate
''')}

def patch(decoded):
    edits=[]
    for relative,(signature,locals_count,hook) in HOOKS.items():
        path=decoded/relative
        text=path.read_text(encoding='utf-8')
        assert text.count(signature)==1 and 'Lhaodh/EditingGate;' not in text, relative
        method=text.split(signature,1)[1].split('.end method',1)[0]
        needle=f'    .locals {locals_count}\n'
        assert method.count(needle)==1, relative
        original=signature+method+'.end method'
        modified=original.replace(needle,needle+hook,1)
        edits.append((path,text.replace(original,modified,1)))
    helper=decoded/'smali/haodh/EditingGate.smali'
    assert not helper.exists()
    for path,text in edits:path.write_text(text,encoding='utf-8')
    helper.parent.mkdir(parents=True,exist_ok=True)
    helper.write_bytes((ROOT/'smali/haodh/EditingGate.smali').read_bytes())
    print('Added scoped same-language hooks to visual reader and TTS/export gates')

if __name__=='__main__':patch(Path(sys.argv[1]))
