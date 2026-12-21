from pathlib import Path
import re,sys
root=Path(sys.argv[1])
def method(name,signature):
 p=next(root.glob('smali*/'+name+'.smali'))
 return next(m for m in re.findall(r'\.method .*?\.end method',p.read_text(),re.S) if signature in m.splitlines()[0])
native=method('p80','l(IILd34;)')
assert ':goto_2\n    const/4 v3, 0x4' in native
assert 'if-ne p2, p3,' in native and 'Ljava/util/HashSet;->contains' in native
for signature in ('f(Ljava/lang/String;','z(IJLjava/lang/String;'):
 code=method('r77',signature)
 assert code.count('Lhaodh/TtsBuffer;->ahead(I)I')==1
 assert 'Lr77;->H(' in code
code=method('r77','z(IJLjava/lang/String;')
assert 'iget v1, p5, Lx7j;->a:I\n    invoke-static {v1}, Lhaodh/TtsBuffer;->ahead(I)I\n    move-result v1\n    iput v1, p0, Lr77;->r:I' in code
source=method('kxh','A(II)')
assert '# 0.2' in source
for guard in ('Ldfk;->U:Z','Ljava/util/List;->size()I','Ljxd;-><init>(Ldfk;ILkotlin/coroutines/Continuation;)V'):assert guard in source
print('PASS native TTS lookahead, reordered plugin ABI, metadata buffer count and bounded next-chapter warmup')
