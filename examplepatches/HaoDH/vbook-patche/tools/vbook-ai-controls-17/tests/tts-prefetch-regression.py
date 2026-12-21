from pathlib import Path
import re,sys
root=Path(sys.argv[1])
def method(name,signature):
 p=next(root.glob('smali*/'+name+'.smali'))
 return next(m for m in re.findall(r'\.method .*?\.end method',p.read_text(),re.S) if signature in m.splitlines()[0])
native=method('l80','l(IILu24;)')
assert ':goto_2\n    const/4 v3, 0x4' in native
assert 'if-ne p2, p3,' in native and 'Ljava/util/HashSet;->contains' in native
for signature in ('i(Ljava/lang/String;','g(Ljava/lang/String;IJ'):
 code=method('q77',signature)
 assert code.count('Lhaodh/TtsBuffer;->ahead(I)I')==1
 assert 'Lq77;->H(' in code
code=method('q77','g(Ljava/lang/String;IJ')
assert 'iget v1, p5, Lf6j;->a:I\n    invoke-static {v1}, Lhaodh/TtsBuffer;->ahead(I)I\n    move-result v1\n    iput v1, p0, Lq77;->r:I' in code
source=method('m4d','s(II)')
assert '# 0.2' in source
for guard in ('Lpdk;->U:Z','Ljava/util/List;->size()I','Ljwd;-><init>(Lpdk;ILkotlin/coroutines/Continuation;)V'):assert guard in source
print('PASS native TTS lookahead, reordered plugin ABI, metadata buffer count and bounded next-chapter warmup')
