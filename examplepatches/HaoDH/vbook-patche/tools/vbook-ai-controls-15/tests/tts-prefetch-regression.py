from pathlib import Path
import re,sys
r=Path(sys.argv[1])
def method(name,signature):
    p=next(r.glob('smali*/'+name+'.smali'))
    return next(m[0] for m in re.finditer(r'\.method .*?\.end method',p.read_text(encoding='utf-8'),re.S) if signature in m[0].splitlines()[0])
native=method('e80','l(IILb24;)')
assert ':goto_2\n    const/4 v3, 0x4' in native, 'Native TTS should queue current + three following segments'
assert 'if-ne p2, p3, :cond_b' in native, 'Keep native generation guard'
assert 'Ljava/util/HashSet;->contains' in native, 'Keep duplicate suppression'
for signature in ('i(Ljava/lang/String;','g(Ljava/lang/String;IJ'):
    code=method('z57',signature)
    assert code.count('Lhaodh/TtsBuffer;->ahead(I)I')==1, signature
    assert 'Lz57;->H(' in code, 'Keep stock provider splitter/cache keys'
source=method('pzg','K(II)')
assert '# 0.2' in source, 'Prepare next chapter from 20%, not 70%'
for guard in ('Lgak;->T:Z','Ljava/util/List;->size()I','Lrsd;-><init>(Lgak;ILkotlin/coroutines/Continuation;)V'):
    assert guard in source, guard
print('PASS native three-segment lookahead, plugin bounded policy, early next-chapter warmup and stock guards')
