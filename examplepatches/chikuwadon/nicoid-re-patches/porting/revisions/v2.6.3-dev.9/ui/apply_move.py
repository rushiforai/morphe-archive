#!/usr/bin/env python3
"""Carry verified metadata into old surviving registration on duplicate move."""
import re,sys
from pathlib import Path
p=Path(sys.argv[1])/'e/e/a/LocalPlaylistData.smali'
s=p.read_text(); inc=Path(__file__).with_name('move.smali.inc').read_text()
m=re.search(r'^\.method public move\(Ljava/util/Set;Ljava/lang/String;\)V.*?^\.end method',s,re.M|re.S)
assert m and 'HashSet;' in m[0] and '->remove(I)' in m[0] and '->hasFolder' in m[0] and '->videoId' not in m[0] and 'mergeMove9' not in s
p.write_text(s[:m.start()]+inc.rstrip()+s[m.end():])
