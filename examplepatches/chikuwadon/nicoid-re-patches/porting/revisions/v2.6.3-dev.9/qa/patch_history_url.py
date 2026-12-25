"""Minimal HistoryRules.watchUrl malformed-suffix fix. Input and output are actual disassembled class .smali."""
import sys,re
from pathlib import Path
src,dst=map(Path,sys.argv[1:]);s=src.read_text()
m=re.search(r'(?ms)^\.method static watchUrl\(Ljava/lang/String;Z\)Z\n.*?^\.end method',s);assert m
old='''    add-int/lit8 p1, p1, 0x13

    .line 42
    invoke-static {p0, p1, v0}, Le/e/a/HistoryRules;->videoIdAt(Ljava/lang/String;IZ)Ljava/lang/String;'''
new='''    .line 42
    invoke-static {p0}, Le/e/a/HistoryLimit120;->localId252(Ljava/lang/String;)Ljava/lang/String;'''
assert m[0].count(old)==1
t=s[:m.start()]+m[0].replace(old,new)+s[m.end():]
dst.parent.mkdir(parents=True,exist_ok=True);dst.write_text(t)
